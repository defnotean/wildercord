package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WheelClock.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Wait by the turnstile. No ticket item, commands or extra permissions
 * are needed. Dismounting and rejoining mid-turn both use the exit. */
final class GreatWheel {
    private GreatWheel(){}
    private static final AttachmentType<BlockPos> LINE=AttachmentRegistry.create(Wildercord.id("wheel_queue"),b->{});
    private static final AttachmentType<BlockPos> RETURN=AttachmentRegistry.create(Wildercord.id("wheel_landing"),
        b->b.persistent(BlockPos.CODEC));

    static void init(){
        HourCoach.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var exit=p.getAttached(RETURN);
                if(exit!=null && !(p.getVehicle() instanceof HourCoach))recover(p,exit,false);
                var yard=p.getAttached(LINE);
                if(yard!=null)waitFor(p,yard);
            }
        });
    }

    static boolean working(ServerLevel level,BlockPos yard){
        var gate=yard.offset(2,2,7);
        return level.dimension()==Level.OVERWORLD && level.hasChunkAt(gate) && level.hasChunkAt(yard) &&
            level.getBlockState(gate).is(LODESTONE) && level.getBlockState(gate.below()).is(GOLD_BLOCK)
            && level.getBlockState(yard.above(23)).is(SEA_LANTERN);
    }

    private static boolean ready(ServerPlayer p,BlockPos click){
        return click.closerToCenterThan(p.position(),5.4) && p.isAlive() && !p.isSpectator() &&
            !p.isPassenger() && !p.isVehicle() && !p.isSleeping() && !p.isFallFlying() &&
            !OathholdJustice.isImprisoned(p) && !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p);
    }

    static InteractionResult board(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator())return InteractionResult.PASS;
        var level=p.level();
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null)return InteractionResult.PASS;
        var show=FairDay.WHEEL;
        var yard=new BlockPos(city.originX()+show.x,city.baseY(),city.originZ()+show.z);
        if(!pos.equals(yard.offset(2,2,7)) || !working(level,yard))return InteractionResult.PASS;
        if(!ready(p,pos))return InteractionResult.FAIL;
        if(p.getAttached(LINE)==null){
            p.setAttached(LINE,yard);
            p.sendOverlayMessage(Component.literal("Hedda   ·   Wait here for the next pair of seats."));
            level.playSound(null,pos,SoundEvents.CHAIN_PLACE,SoundSource.BLOCKS,.61F,1.182F);
        }
        return InteractionResult.SUCCESS;
    }

    private static void waitFor(ServerPlayer p,BlockPos yard){
        var level=p.level();
        if(!ready(p,yard.offset(2,2,7)) || !working(level,yard)){
            p.removeAttached(LINE);
            return;
        }
        long now=level.getGameTime();
        if(Math.floorMod(now,BEAT)!=0)return;
        var cars=level.getEntitiesOfClass(HourCoach.class,new AABB(yard).inflate(3,5,3),
            seat->seat.departure()==now && seat.yard().equals(yard));
        HourCoach seat;
        if(cars.isEmpty())seat=HourCoach.arrive(level,yard,now);
        else{
            seat=cars.getFirst();
            if(seat.getPassengers().size()>=2){
                p.sendOverlayMessage(Component.literal("Hedda   ·   Two in that one. Next one's yours."));
                return;
            }
        }
        p.removeAttached(LINE);
        if(seat==null || !headroom(p,seat) || !p.startRiding(seat,false,true)){
            if(seat!=null && !seat.isVehicle())seat.discard();
            p.sendOverlayMessage(Component.literal("Hedda   ·   The gate's caught. Give it another turn."));
            return;
        }
        seat.positionRider(p);
        p.setAttached(RETURN,yard);
        p.resetFallDistance();
        level.playSound(null,yard,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.434F,1.227F);
        Daybreak.say(p,"Hedda   ·   You get one full turn. Mind your hat. Dismount whenever you want to get off.");
    }

    static boolean headroom(ServerPlayer p,HourCoach seat){
        var pos=seat.getPassengerRidingPosition(p);
        var volume=new AABB(pos.x-.32,seat.getY(),pos.z-.33,pos.x+.32,seat.getY()+2.12,pos.z+.33);
        return p.level().noCollision(p,volume);
    }
    static void top(ServerPlayer p){
        Daybreak.say(p,"Hedda   ·   You can see right over the wall from here. Two little dots all the way out there. That's how I remember her.");
    }

    /** Leave in the protected yard. A broken floor or a changed city
     * must never put a returning passenger inside a block. */
    static Vec3 landing(Level level,BlockPos yard){
        for(int k:new int[]{-6,-5,-4,5,6,10})for(int x:new int[]{0,1,-1,2,-2}){
            var target=yard.offset(x,2,k);
            if(level.hasChunkAt(target) && level.getBlockState(target.below()).isFaceSturdy(level,target.below(),Direction.UP)
                && level.getBlockState(target).isAir() && level.getBlockState(target.above()).isAir())
                return Vec3.atBottomCenterOf(target);
        }
        return Vec3.atBottomCenterOf(yard.above(2));
    }

    static void leave(ServerPlayer p,HourCoach seat,boolean finished){
        if(p.getVehicle()!=seat)return;
        p.stopRiding();
        recover(p,seat.yard(),finished);
    }

    private static void recover(ServerPlayer p,BlockPos yard,boolean finished){
        var l=p.level();
        if(!p.isAlive() || l.dimension()!=Level.OVERWORLD || p.isPassenger() ||
                OathholdJustice.isImprisoned(p) || Math.abs(p.getX()-yard.getX())>23 ||
                Math.abs(p.getZ()-yard.getZ())>11 || p.getY()<yard.getY()-2 || p.getY()>yard.getY()+47){
            p.removeAttached(RETURN);
            return;
        }
        if(!l.hasChunkAt(yard))return;
        p.removeAttached(RETURN);
        p.resetFallDistance();
        var dock=landing(l,yard);
        if(!l.noCollision(p,p.getBoundingBox().move(dock.subtract(p.position())))){
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,260,0,false,false,false));
            return;
        }
        p.teleportTo(l,dock.x,dock.y,dock.z,Set.of(),p.getYRot(),0,false);
        if(finished){
            l.playSound(null,p.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.45F,1.51F);
            p.sendOverlayMessage(Component.literal("Hedda   ·   Step out on the north side, please."));
        }
    }
}
