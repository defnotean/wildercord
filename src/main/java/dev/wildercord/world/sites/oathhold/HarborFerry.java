package dev.wildercord.world.sites.oathhold;

import dev.wildercord.ServerState;
import dev.wildercord.net.ServerDisconnects;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.CrossingPier.*;

/** Ring for a crossing. The pilot is the first passenger, so the server
 * rows the boat. Vanilla buoyancy, collision and dismount still apply. */
final class HarborFerry {
    private static final String SERVICE="wildercord.two_bells";
    private static final Map<OathholdOrigin.Origin,Trip> UNDERWAY=new HashMap<>();
    private static final Set<Entity> CHECK=new HashSet<>();
    private HarborFerry(){}

    /** Pull away from the tall ships before turning under the bridge. */
    static double channel(double z){
        double t=Math.clamp((Math.abs(z)-19)/65,0,1);
        return 879.5+(X-879)*t*t*(3-2*t);
    }

    static double speed(double toGo,int elapsed){
        double approach=Math.clamp(toGo/16,.14,.65);
        return Math.min(approach,Math.min(.65,.09+elapsed*.019));
    }

    static boolean isPilot(OathholdCitizen person){
        return person.isTemporaryCrew() && person.entityTags().contains(SERVICE);
    }

    static void init(){
        ServerState.resetOnStop(UNDERWAY);
        ServerLifecycleEvents.SERVER_STOPPED.register(server->CHECK.clear());
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer rider) ||
                !rider.getMainHandItem().isEmpty() || rider.isSpectator() || !rider.isAlive()
                || !world.getBlockState(hit.getBlockPos()).is(Blocks.BELL))return InteractionResult.PASS;
            if(OathholdJustice.isImprisoned(rider))return InteractionResult.PASS;
            return board(rider,hit.getBlockPos());
        });
        ServerEntityEvents.ENTITY_LOAD.register((e,level)->{
            if((e instanceof Boat || e instanceof OathholdCitizen) && e.entityTags().contains(SERVICE))CHECK.add(e);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,level)->{
            if(!CHECK.isEmpty())CHECK.remove(e);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(!CHECK.isEmpty()){
                // An interrupted save may have serialized a temporary boat.
                // Only parts of this service carry the tag.
                for(var e:new ArrayList<>(CHECK)){
                    if(UNDERWAY.values().stream().noneMatch(t->t.boat==e || t.pilot==e) && !e.isRemoved())e.discard();
                }
                CHECK.clear();
            }
            if(!UNDERWAY.isEmpty())UNDERWAY.values().removeIf(Trip::step);
        });
        ServerDisconnects.register((handler,server)->{
            if(UNDERWAY.isEmpty())return;
            UNDERWAY.values().removeIf(t->t.rider==handler.getPlayer() && t.end(false));
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{
            for(var t:UNDERWAY.values())t.end(false);
            UNDERWAY.clear();
        });
    }

    private static InteractionResult refuse(ServerPlayer player,String msg){
        player.sendOverlayMessage(Component.literal(msg).withStyle(ChatFormatting.GOLD));
        return InteractionResult.FAIL;
    }

    private static InteractionResult board(ServerPlayer rider,BlockPos pos){
        var level=rider.level();
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null || pos.getX()-city.originX()!=X || pos.getY()-city.baseY()!=3 ||
            Math.abs(pos.getZ()-city.originZ())!=BELL_AT || !level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK))
            return InteractionResult.PASS;
        if(!pos.closerToCenterThan(rider.position(),5.6) || rider.isPassenger() || rider.isVehicle() || rider.isSleeping())
            return refuse(rider,"Stand on the pier beside the bell to board.");
        if(UNDERWAY.containsKey(city))return refuse(rider,"The boat is crossing. Listen for the landing bell.");
        int dir=Integer.signum(city.originZ()-pos.getZ());
        var from=new BlockPos(pos.getX(),city.baseY(),city.originZ()-(END-3)*dir);
        if(!level.hasChunkAt(from) || !level.getBlockState(from.below()).is(Blocks.WATER)
            || !level.noCollision(new AABB(from).inflate(.57,.0,.57).expandTowards(0,2,0)))
            return refuse(rider,"The berth is blocked.");
        var boat=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
        var pilot=OathholdContent.CITIZEN.create(level,EntitySpawnReason.EVENT);
        if(boat==null || pilot==null)return InteractionResult.FAIL;
        float yaw=dir==1?0:180;
        boat.addTag(SERVICE);
        dev.wildercord.compat.McEntities.setPermanentlyInvulnerable(boat,true);
        boat.setInitialPos(from.getX()+.5,from.getY()-.17,from.getZ()+.5);
        boat.setYRot(yaw);
        pilot.configure(OathholdCitizenRules.Archetype.FISHMONGER_SAILOR,X,2,-dir*END,pos,2);
        pilot.markTemporaryCrew(true);
        pilot.setCustomName(Component.literal(dir>0?"Senn":"Hol"));
        pilot.setNoAi(true);
        dev.wildercord.compat.McEntities.setPermanentlyInvulnerable(pilot,true);
        pilot.addTag(SERVICE);
        pilot.snapTo(boat.getX(),boat.getY(),boat.getZ(),yaw,0);
        if(!level.addFreshEntity(boat) || !level.addFreshEntity(pilot) ||
            !pilot.startRiding(boat,true,true) || !rider.startRiding(boat,false,true)){
            pilot.discard();
            boat.discard();
            return refuse(rider,"Give the pilot a moment before ringing again.");
        }
        UNDERWAY.put(city,new Trip(city,dir,rider,level,pilot,boat));
        ((BellBlock)Blocks.BELL).attemptToRing(rider,level,pos,Direction.NORTH);
        rider.sendOverlayMessage(Component.literal(dir>0?"Senn  ·  Southbound for the sail loft":"Hol  ·  Northbound for the net tower")
            .withStyle(ChatFormatting.AQUA));
        return InteractionResult.SUCCESS;
    }

    private static final class Trip {
        private final OathholdOrigin.Origin city;
        private final int dir;
        private final ServerPlayer rider;
        private final ServerLevel level;
        private final OathholdCitizen pilot;
        private final Boat boat;
        private int ticks,stuck;
        private double previous;

        Trip(OathholdOrigin.Origin city,int dir,ServerPlayer rider,ServerLevel level,OathholdCitizen pilot,Boat boat){
            this.city=city;
            this.dir=dir;
            this.rider=rider;
            this.level=level;
            this.pilot=pilot;
            this.boat=boat;
            this.previous=boat.getZ();
        }

        boolean step(){
            if(!rider.isAlive() || rider.level()!=level || rider.getVehicle()!=boat ||
                !pilot.isAlive() || boat.isRemoved() || boat.getFirstPassenger()!=pilot || ++ticks>1200)
                return end(false);
            double z=boat.getZ()-city.originZ()-.5;
            double toGo=END-2.45-z*dir;
            if(toGo<=0)return end(true);
            if((boat.getZ()-previous)*dir<.015)stuck++;
            else stuck=0;
            previous=boat.getZ();
            if(stuck>55 || Math.abs(boat.getY()-city.baseY())>3 || Math.abs(city.originX()+channel(z)-boat.getX())>4){
                rider.sendOverlayMessage(Component.literal("The passage is blocked. Follow the lanterns to shore."));
                return end(false);
            }
            double dz=speed(toGo,ticks)*dir;
            double dx=Math.clamp((city.originX()+channel(z+dz*4)-boat.getX())/4,-.24,.24);
            float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
            boat.setYRot(yaw);
            pilot.setYHeadRot(yaw);
            pilot.setYBodyRot(yaw);
            boat.setDeltaMovement(dx,boat.getDeltaMovement().y,dz);
            boat.setPaddleState(true,true);
            if(ticks%19==0)level.playSound(null,boat.blockPosition(),SoundEvents.BOAT_PADDLE_WATER,
                SoundSource.NEUTRAL,.72F,.85F+.1F*(ticks%3));
            if(ticks==130)caption(dir>0?"My mother kept a lamp in that tower. Just below the glass.":"They used to count the boats from that arch.");
            if(ticks==290)caption(dir>0?"Hear the change in the echo under the stone?":"You can hear the whole city breathe under here.");
            if(ticks==445)caption(dir>0?"Look west for the wheels. The seventh boat is between them.":"The roof like green ice is Herring Hall. My sister works upstairs.");
            return false;
        }

        private void caption(String line){
            rider.sendSystemMessage(Component.literal((dir>0?"Senn  ·  ":"Hol  ·  ")+line).withStyle(ChatFormatting.AQUA));
        }

        boolean end(boolean arrive){
            if(rider.getVehicle()==boat){
                rider.stopRiding();
                if(arrive && rider.level()==level && rider.isAlive()){
                    var step=new BlockPos(city.originX()+X,city.baseY()+2,city.originZ()+dir*(END+1));
                    if(level.hasChunkAt(step) && level.getBlockState(step.below()).isFaceSturdy(level,step.below(),Direction.UP)
                        && level.getBlockState(step).isAir() && level.getBlockState(step.above()).isAir()){
                        rider.teleportTo(level,step.getX()+.5,step.getY(),step.getZ()+.5,Set.of(),rider.getYRot(),0,false);
                        var bell=step.offset(0,1,dir*2);
                        if(level.getBlockState(bell).is(Blocks.BELL))
                            ((BellBlock)Blocks.BELL).attemptToRing(level,bell,Direction.SOUTH);
                    }
                }
            }
            if(!pilot.isRemoved())pilot.discard();
            if(!boat.isRemoved())boat.discard();
            return true;
        }
    }
}
