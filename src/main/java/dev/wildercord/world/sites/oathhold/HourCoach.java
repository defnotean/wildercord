package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WheelClock.*;

/** A transient two-place seat. Empty coaches cost no entity ticks.
 * Both sides follow the same city clock as the ironwork in the scene. */
public final class HourCoach extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("hour_coach"));
    public static final EntityType<HourCoach> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<HourCoach>of(HourCoach::new,MobCategory.MISC)
            .sized(.25F,.1F).noLootTable().noSummon().fireImmune()
            .updateInterval(2).clientTrackingRange(7).build(KEY));
    private static final EntityDataAccessor<BlockPos> HUB=SynchedEntityData.defineId(HourCoach.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(HourCoach.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> SECOND=SynchedEntityData.defineId(HourCoach.class,EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> PASS=SynchedEntityData.defineId(HourCoach.class,EntityDataSerializers.INT);

    static void init(){}
    public int guest(){return getEntityData().get(PASS);}
    public long firstTick(){return departure();}
    void reserve(ServerPlayer p){
        if(PennyPost.inCompany(p))getEntityData().set(PASS,(PennyPost.pages(p)&PennyPost.LOUD)!=0?2:1);
    }
    private HourCoach(EntityType<? extends HourCoach> type,Level level){
        super(type,level);
        setNoGravity(true);
        noPhysics=true;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder data){
        data.define(HUB,BlockPos.ZERO);
        data.define(START,-1L);
        data.define(SECOND,-1);
        data.define(PASS,0);
    }

    BlockPos yard(){return getEntityData().get(HUB);}
    long departure(){return getEntityData().get(START);}

    static HourCoach arrive(ServerLevel level,BlockPos at,long start){
        var seat=new HourCoach(TYPE,level);
        seat.getEntityData().set(HUB,at);
        seat.getEntityData().set(START,start);
        seat.follow(level.getGameTime());
        seat.setOldPosAndRot();
        return level.addFreshEntity(seat)?seat:null;
    }

    private void follow(long now){
        var yard=yard();
        double a=phase(now,next(departure()));
        setPos(yard.getX()+.5+x(a),yard.getY()+floorY(a),yard.getZ()+.5);
    }

    @Override public void tick(){
        super.tick();
        if(departure()<0){
            // A player save can include the vehicle. A restored seat
            // returns its rider to the platform without resuming mid-air.
            if(level() instanceof ServerLevel){
                for(var rider:getPassengers())if(rider instanceof ServerPlayer p)
                    GreatWheel.leave(p,this,false);
                discard();
            }
            return;
        }
        long now=level().getGameTime();
        follow(now);
        if(!(level() instanceof ServerLevel level))return;
        long age=now-departure();
        boolean clear=age>=0 && age<ROUND && isVehicle() && GreatWheel.working(level,yard());
        if(clear && guest()==2 && (age==12 || age==ROUND/2-12 || age==ROUND-92)){
            var point=position().add(0,1,0);
            var onlookers=new net.minecraft.world.phys.AABB(yard()).inflate(21,7,21);
            for(var resident:level.getEntitiesOfClass(OathholdCitizen.class,onlookers)){
                if(resident.freeForWork())resident.watchBout(point,3);
            }
        }
        for(var rider:getPassengers()){
            if(!(rider instanceof ServerPlayer passenger))continue;
            if(clear && passenger.isAlive() && !passenger.isSpectator()
                    && !OathholdJustice.isImprisoned(passenger)
                    && GreatWheel.headroom(passenger,this)){
                passenger.resetFallDistance();
                if(age==ROUND/2)PennyPost.above(passenger,guest()!=0);
            }else GreatWheel.leave(passenger,this,age==ROUND);
        }
        if(!isVehicle())discard();
    }

    @Override protected boolean canAddPassenger(Entity e){
        return e instanceof Player && getPassengers().size()<(guest()==0?2:1);
    }
    @Override protected void addPassenger(Entity e){
        super.addPassenger(e);
        if(level() instanceof ServerLevel && getPassengers().size()==2)getEntityData().set(SECOND,e.getId());
    }
    @Override public Vec3 getPassengerRidingPosition(Entity rider){
        double offset=rider.getId()==getEntityData().get(SECOND)?.88:-.88;
        return position().add(offset,.67,0);
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger){
        var here=yard();
        if(here.equals(BlockPos.ZERO) || !here.closerToCenterThan(position(),52))return position();
        return GreatWheel.landing(level(),here);
    }

    @Override public boolean hurtServer(ServerLevel l,DamageSource d,float damage){return false;}
    // Vehicles must be serializable to accept riders. Only retain
    // the boarding address. The clock of this outing ends on logout.
    @Override protected void readAdditionalSaveData(ValueInput in){
        getEntityData().set(HUB,in.read("WheelYard",BlockPos.CODEC).orElse(BlockPos.ZERO));
    }
    @Override protected void addAdditionalSaveData(ValueOutput out){
        out.store("WheelYard",BlockPos.CODEC,yard());
    }
}
