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
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import static dev.wildercord.world.sites.oathhold.WakeCourse.*;

/** A two-person wake of the whale. The server moves the carrier,
 * including its clearances. The guide supplies the look direction
 * and brake. On logout no route or driver is restored. */
public final class EchoWhale extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("whale_wake"));
    public static final EntityType<EchoWhale> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<EchoWhale>of(EchoWhale::new,MobCategory.MISC)
            .sized(1.846F,1.262F).noLootTable().noSummon().fireImmune()
            .updateInterval(1).clientTrackingRange(9).build(KEY));
    private static final EntityDataAccessor<Integer> GUIDE=SynchedEntityData.defineId(EchoWhale.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SEA=SynchedEntityData.defineId(EchoWhale.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SWIM=SynchedEntityData.defineId(EchoWhale.class,EntityDataSerializers.INT);

    private EchoWhale(EntityType<? extends EchoWhale> type,Level world){
        super(type,world);
        setNoGravity(true);
    }
    static void init(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){
        data.define(GUIDE,-1);
        data.define(SEA,false);
        data.define(SWIM,0);
    }
    private int guide(){return getEntityData().get(GUIDE);}
    public boolean deep(){return getEntityData().get(SEA);}
    public float effort(){return getEntityData().get(SWIM)*.01F;}

    private static boolean clear(ServerLevel level,Entity self,Vec3 at,Vec3 delta,boolean deep){
        var hull=space(at).expandTowards(delta);
        if(hull.minY<level.getMinY() || hull.maxY>level.getMaxY()+1 ||
                !level.getWorldBorder().isWithinBounds(hull) ||
                !level.hasChunksAt(BlockPos.containing(hull.minX,hull.minY,hull.minZ),
                    BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ)))return false;
        if(!level.noCollision(self,hull))return false;
        var end=at.add(delta);
        if(delta.horizontalDistanceSqr()>.0001){
            // Stop before the nose meets a wall. Test the actual forward
            // axis in short sections so a diagonal turn can still clear a pier.
            var front=Vec3.directionFromRotation(0,self.getYRot());
            for(int i=1;i<=3;i++){
                var face=end.add(front.scale(i*.916)).add(0,.564,0);
                var nose=AABB.ofSize(face,1.218,.991,1.218);
                if(!level.getWorldBorder().isWithinBounds(nose) ||
                   !level.hasChunksAt(BlockPos.containing(nose.minX,nose.minY,nose.minZ),
                       BlockPos.containing(nose.maxX,nose.maxY,nose.maxZ)) || !level.noCollision(self,nose))return false;
            }
        }
        if(deep && !level.getFluidState(BlockPos.containing(end.add(0,.296,0))).is(FluidTags.WATER))return false;
        for(var block:BlockPos.betweenClosed(BlockPos.containing(hull.minX,hull.minY,hull.minZ),
                BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ))){
            if(level.getFluidState(block).is(FluidTags.LAVA))return false;
        }
        return true;
    }

    static boolean embark(ServerPlayer p,boolean deep){
        var level=p.level();
        if(!clear(level,p,p.position(),Vec3.ZERO,deep)){
            Daybreak.say(p,deep?"She needs room to dive. Find open water with space above your head.":
                "Give her room to open her fins. Try a clearing with four blocks of headroom.");
            return false;
        }
        var seat=new EchoWhale(TYPE,level);
        seat.getEntityData().set(GUIDE,p.getId());
        seat.getEntityData().set(SEA,deep);
        seat.setPos(p.position());
        seat.setYRot(p.getYRot());
        seat.setOldPosAndRot();
        if(!level.addFreshEntity(seat))return false;
        if(!p.startRiding(seat,false,true)){
            seat.discard();
            Daybreak.say(p,"Steady. Give yourself a moment after getting off before you ride again.");
            return false;
        }
        seat.breath(p);
        level.playSound(null,p.blockPosition(),SoundEvents.DOLPHIN_JUMP,SoundSource.PLAYERS,.874F,.64F);
        Daybreak.say(p,"Look where you want to go. Hold back to stop. A friend can join from beside you. Dismount to leave.");
        return true;
    }

    private static boolean fit(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !p.isFallFlying() &&
            !OathholdJustice.isImprisoned(p);
    }
    static boolean ready(ServerPlayer p){
        return fit(p) && !p.isPassenger() && !p.isVehicle() && !p.isInLava() &&
            !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p);
    }

    @Override public boolean isPickable(){return true;}
    @Override public InteractionResult interact(Player who,InteractionHand hand,Vec3 hit){
        if(!who.getItemInHand(hand).isEmpty())return InteractionResult.PASS;
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!ready(p) || p.distanceToSqr(this)>20.25 || !p.hasLineOfSight(this) ||
            !isVehicle() || getFirstPassenger().getId()!=guide() || !canAddPassenger(p) ||
            !clear(p.level(),this,position(),Vec3.ZERO,deep()) || !p.startRiding(this,false,true))
            return InteractionResult.FAIL;
        breath(p);
        Daybreak.say(p,"Take the second seat. She'll keep you safe if you let go.");
        return InteractionResult.SUCCESS;
    }

    private void breath(ServerPlayer p){
        p.resetFallDistance();
        if(deep()){
            p.setAirSupply(p.getMaxAirSupply());
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,560,0,false,false,true));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,500,0,false,false,true));
        }else p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,440,0,false,false,true));
    }

    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel level))return;
        int left=span(deep())-tickCount;
        if(!(getFirstPassenger() instanceof ServerPlayer p) || p.getId()!=guide() || !fit(p) || left<=0){
            for(var r:getPassengers())if(r instanceof ServerPlayer guest && guest.isAlive())breath(guest);
            ejectPassengers();
            discard();
            return;
        }
        setYRot(steer(getYRot(),p.getYRot()));
        var delta=step(getYRot(),p.getXRot(),deep(),p.getLastClientInput().backward(),tickCount);
        boolean blocked=false;
        if(delta.lengthSqr()>.00001){
            if(!clear(level,this,position(),delta,deep())){
                // Slide along a surface. A dive, climb or turn still
                // works from a standstill against a sea cliff.
                var flat=delta.multiply(1,0,1);
                var rise=delta.multiply(0,1,0);
                if(Math.abs(delta.y)>.01 && clear(level,this,position(),rise,deep()))delta=rise;
                else if(flat.lengthSqr()>.0001 && clear(level,this,position(),flat,deep()))delta=flat;
                else{blocked=true;delta=Vec3.ZERO;}
            }
            setPos(position().add(delta));
        }
        int stroke=delta.lengthSqr()>.001?100:0;
        int current=getEntityData().get(SWIM);
        if(stroke!=current)getEntityData().set(SWIM,current<stroke?Math.min(stroke,current+5):Math.max(stroke,current-5));
        for(var r:getPassengers())if(r instanceof ServerPlayer guest){
            if(!fit(guest)){guest.stopRiding();continue;}
            guest.resetFallDistance();
            if(tickCount%40==1 || left==1)breath(guest);
            if(tickCount%20==2){
                String action=left<=120?"Find a landing":blocked?deep()?"Find deeper water":"Turn or look up":"";
                String name=deep()?"Deepwater":"Skywake";
                guest.sendOverlayMessage(Component.literal(name+"   ·   "+(left+19)/20+"s"+(action.isEmpty()?"":"   ·   "+action)));
            }
        }
        if(tickCount%3==0){
            var wake=position().add(Vec3.directionFromRotation(0,getYRot()).scale(-1.886));
            level.sendParticles(deep()?ParticleTypes.BUBBLE:ParticleTypes.END_ROD,wake.x,wake.y+.485,wake.z,2,.47,.116,.467,.011);
        }
    }

    @Override protected boolean canAddPassenger(Entity p){
        return p instanceof Player && getPassengers().size()<2 && (isVehicle() || p.getId()==guide());
    }
    @Override public Vec3 getPassengerRidingPosition(Entity rider){
        return perch(position(),getYRot(),rider.getId()==guide());
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){
        return getPassengerRidingPosition(rider);
    }
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource damage,float amount){return false;}
    @Override protected void readAdditionalSaveData(ValueInput in){getEntityData().set(SEA,in.getBooleanOr("SeaRoad",false));}
    @Override protected void addAdditionalSaveData(ValueOutput out){out.putBoolean("SeaRoad",deep());}
}
