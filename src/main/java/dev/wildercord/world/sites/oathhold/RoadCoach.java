package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.CoachRoad.*;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

/** The timetable runs without loading terrain or ticking empty
 * vehicles. Each occupied window gets one seat for this journey. */
public final class RoadCoach extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("road_coach"));
    public static final EntityType<RoadCoach> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<RoadCoach>of(RoadCoach::new,MobCategory.MISC).sized(.24F,.12F)
        .noLootTable().noSummon().fireImmune().updateInterval(1).clientTrackingRange(7).build(KEY));
    private static final EntityDataAccessor<BlockPos> HUB=SynchedEntityData.defineId(RoadCoach.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> NUMBER=SynchedEntityData.defineId(RoadCoach.class,EntityDataSerializers.INT);
    private record Ticket(BlockPos home,CoachRoad line,int from,int way,long until){
        BlockPos platform(){return home.offset(line.platform(from,way));}
    }
    private static final AttachmentType<Ticket> WAIT=AttachmentRegistry.create(Wildercord.id("coach_queue"),b->{});
    private static final String[] DRIVE={"Rush","Milo","Nettle","Cove","Tulip","Ash","Copper","Topaz"};
    private long last;
    private int direction;
    private int owner=-1;

    static void init(){
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var ticket=p.getAttached(WAIT);
                if(ticket!=null)call(p,ticket);
            }
        });
    }

    private RoadCoach(EntityType<? extends RoadCoach> type,Level level){
        super(type,level);
        noPhysics=true;
        setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){
        data.define(HUB,BlockPos.ZERO);
        data.define(NUMBER,-1);
    }
    public static boolean waiting(ServerPlayer p){return p.getAttached(WAIT)!=null;}
    public int code(){return entityData.get(NUMBER);}
    private int window(){return code()&1;}
    private BlockPos city(){return entityData.get(HUB);}
    private static void say(ServerPlayer p,String text){p.sendOverlayMessage(Component.literal(text));}
    private static boolean ready(ServerPlayer p,BlockPos tile){
        return tile.closerToCenterThan(p.position(),4.37) && !p.isSleeping() && !p.isPassenger() && !p.isVehicle()
            && !p.isFallFlying() && !p.getAbilities().flying && SeventhPane.valid(p);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos tile){
        if(!p.getMainHandItem().isEmpty() || p.isSpectator())return InteractionResult.PASS;
        var l=p.level();
        var city=OathholdLaw.findContainingCity(l,tile).orElse(null);
        if(city==null || city.baseY()!=tile.getY())return InteractionResult.PASS;
        var home=new BlockPos(city.originX(),city.baseY(),city.originZ());
        var here=tile.subtract(home);
        if(Math.abs(Math.max(Math.abs(here.getX()),Math.abs(here.getZ()))-935)!=3)return InteractionResult.PASS;
        for(var road:ALL)for(int i=0;i<road.count();i++)for(int way:new int[]{-1,1}){
            if(!road.platform(i,way).equals(here))continue;
            if(!ready(p,tile))return InteractionResult.FAIL;
            var old=p.getAttached(WAIT);
            if(old!=null && tile.equals(old.platform())){
                p.removeAttached(WAIT);
                say(p,"I'll give your seat to the next traveller.");
                return InteractionResult.SUCCESS;
            }
            if(!road.serves(i,way)){
                say(p,"Last stop. Cross to the other lodestone for the return trip.");
                return InteractionResult.SUCCESS;
            }
            int wait=road.waitTicks(l.getGameTime(),i,way);
            p.setAttached(WAIT,new Ticket(home,road,i,way,l.getGameTime()+road.gap()+STOP));
            say(p,road.stations().get(i).direction(way)+"   ·   "+(wait==0?"Boarding":"Stay here for "+((wait+19)/20)+" s")+
                "   ·   Tap again to cancel");
            l.playSound(null,tile,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.39F,1.51F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    private static void call(ServerPlayer p,Ticket ticket){
        var l=p.level();
        var tile=ticket.platform();
        long now=l.getGameTime();
        if(!ready(p,tile) || !l.hasChunkAt(tile) || !l.getBlockState(tile).is(LODESTONE) || now>ticket.until){
            p.removeAttached(WAIT);
            return;
        }
        var line=ticket.line;
        int car=line.present(now,ticket.from,ticket.way);
        if(car<0 || p.isShiftKeyDown()){
            if(now%20==0){
                int eta=line.waitTicks(now,ticket.from,ticket.way);
                say(p,p.isShiftKeyDown()?"Stand up to board":DRIVE[line.id()]+"   ·   "+
                    line.stations().get(ticket.from).direction(ticket.way)+" in "+((eta+19)/20)+" s");
            }
            return;
        }
        int number=line.id()*16+car*2;
        int phase=line.phase(now,car);
        var point=line.sample(line.length(phase,0));
        int taken=0;
        for(var cab:l.getEntitiesOfClass(RoadCoach.class,new AABB(tile).inflate(5)))
            if((cab.code()&~1)==number && cab.isVehicle())taken|=1<<cab.window();
        for(int side=0;side<2;side++){
            if((taken&1<<side)!=0)continue;
            var v=bench(ticket.home,point,side);
            if(!clear(l,p,v))continue;
            var cab=new RoadCoach(TYPE,l);
            cab.entityData.set(HUB,ticket.home);
            cab.entityData.set(NUMBER,number+side);
            cab.direction=ticket.way;
            cab.owner=p.getId();
            cab.last=now;
            cab.setPos(v);
            cab.setYRot((float)-Math.toDegrees(point.yaw()));
            cab.setOldPosAndRot();
            if(!l.addFreshEntity(cab))break;
            if(!p.startRiding(cab,false,true)){
                cab.discard();
                return;
            }
            p.removeAttached(WAIT);
            cab.positionRider(p);
            // Look down the street past the driver's shoulder. Leave
            // the camera free to turn for the rest of the journey.
            double window=side==0?1.31:-1.31;
            p.lookAt(Anchor.EYES,v.add(point.fx()*8+point.fz()*window,1.39,point.fz()*8-point.fx()*window));
            say(p,DRIVE[line.id()]+"   ·   Next stop, "+line.stations().get(ticket.from+ticket.way).sign().mark+". Crouch to get off.");
            l.playSound(null,tile,SoundEvents.CHAIN_PLACE,SoundSource.BLOCKS,.54F,1.047F);
            return;
        }
        p.removeAttached(WAIT);
        say(p,"The windows are taken or blocked. Try the next coach.");
    }
    private static Vec3 bench(BlockPos city,Spot frame,int side){
        double k=side==0?.433:-.433;
        return frame.place(city).add(frame.fz()*k,.79,-frame.fx()*k);
    }
    private static boolean clear(ServerLevel l,Entity entity,Vec3 next){
        if(!StreetStep.paved(l,next.x,next.y-.79,next.z))return false;
        var box=new AABB(next.x-.381,next.y-.778,next.z-.381,next.x+.381,next.y+1.98,next.z+.381);
        var low=BlockPos.containing(box.minX,box.minY,box.minZ);
        var high=BlockPos.containing(box.maxX,box.maxY,box.maxZ);
        if(!l.getWorldBorder().isWithinBounds(box) || !l.hasChunksAt(low,high) || !l.noCollision(entity,box))return false;
        for(var q:BlockPos.betweenClosed(low,high))if(!l.getFluidState(q).isEmpty())return false;
        return true;
    }

    private void close(){
        ejectPassengers();
        if(!isRemoved())discard();
    }
    @Override public void tick(){
        super.tick();
        int code=code();
        boolean server=level() instanceof ServerLevel;
        // A seat restored with a player never resumes an old timetable.
        if(code<0 || code>=ALL.size()*16){
            if(server)close();
            return;
        }
        var road=ALL.get(code/16);
        long now=level().getGameTime();
        int phase=road.phase(now,code%16/2);
        var point=road.sample(road.length(phase,0));
        var pos=bench(city(),point,window());
        if(!(level() instanceof ServerLevel l)){
            setPos(pos);
            return;
        }
        if(!(getFirstPassenger() instanceof ServerPlayer p) || p.getId()!=owner || p.isRemoved() || !p.isAlive()
            || p.isSpectator() || p.isSleeping() || OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p)
            || OathholdJustice.isPersecuted(p) || now-last>2 || now<last || p.level()!=l || tickCount>road.count()*BEAT){
            close();return;
        }
        last=now;
        p.resetFallDistance();
        if(direction!=road.way(phase) || distanceToSqr(pos)>2.5 || !clear(l,this,pos)){
            say(p,"Road closed. We'll stop here.");
            close();return;
        }
        setPos(pos);
        int at=road.index(phase);
        boolean end=!road.serves(at,direction);
        if(phase%BEAT==0){
            var f=road.stations().get(at);
            l.playSound(null,blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.4F,end?.95F:1.29F);
            say(p,f.sign().mark+"   ·   "+f.name()+(end?"   ·   Last stop":"   ·   Crouch to get off"));
            if(end){close();return;}
        }
        if(phase%BEAT==STOP-7 && !end){
            var next=road.stations().get(at+direction);
            say(p,next.direction(direction)+" to "+next.sign().mark+"   ·   "+next.name());
        }
        if(phase%BEAT>STOP && phase%11==0)l.playSound(null,blockPosition(),SoundEvents.HORSE_STEP,
            SoundSource.NEUTRAL,.28F,phase%2==0?.91F:1.157F);
    }
    @Override public Vec3 getPassengerRidingPosition(Entity passenger){return position();}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){
        if(level() instanceof ServerLevel l && clear(l,this,position()))return position().add(0,-.79,0);
        return position();
    }
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource damage,float amount){return false;}
    @Override protected void readAdditionalSaveData(ValueInput in){}
    @Override protected void addAdditionalSaveData(ValueOutput out){}
}
