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
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SkiffCourse.*;

/** A lifeboat in a feather. The server owns the descent and both
 * seats. A loaded hull with no pilot puts everyone down and folds.
 * Save the hull with its passengers so a rescued pet can survive a
 * chunk unload, but never restore a driver's authority or air time. */
public final class RescueWing extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("twelfth_boat"));
    public static final EntityType<RescueWing> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<RescueWing>of(RescueWing::new,MobCategory.MISC)
            .sized(1.718F,1.054F).noLootTable().noSummon().fireImmune()
            .updateInterval(1).clientTrackingRange(10).build(KEY));
    private static final EntityDataAccessor<Integer> PILOT=SynchedEntityData.defineId(RescueWing.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DYES=SynchedEntityData.defineId(RescueWing.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SAIL=SynchedEntityData.defineId(RescueWing.class,EntityDataSerializers.INT);
    private static final AttachmentType<Long> READY=AttachmentRegistry.create(Wildercord.id("kingfisher_next_flight"),
        b->b.persistent(Codec.LONG).copyOnDeath());

    private SkiffCourse course;
    private int landing=-1,limit;
    private long launchTime;
    private boolean served;
    private float lastRoll,lastSpread;

    private RescueWing(EntityType<? extends RescueWing> type,Level level){
        super(type,level);
        setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){
        data.define(PILOT,-1);
        data.define(DYES,0);
        data.define(SAIL,0);
    }
    public int colour(){return getEntityData().get(DYES);}
    public float bank(){return (short)(getEntityData().get(SAIL)>>16)/100F;}
    public float spread(){return (getEntityData().get(SAIL)&1023)/1000F;}
    public float bank(float pct){return lastRoll+(bank()-lastRoll)*pct;}
    public float spread(float pct){return lastSpread+(spread()-lastSpread)*pct;}
    public boolean ashore(){return (getEntityData().get(SAIL)&1024)!=0;}
    public int driver(){return getEntityData().get(PILOT);}
    public static long rest(ServerPlayer p){
        return remaining(p.getAttachedOrElse(READY,0L),p.level().getGameTime());
    }
    private void setCourse(SkiffCourse next){
        course=next;
        setYRot(next.heading());
        setXRot(next.pitch());
        getEntityData().set(SAIL,(round(next.roll()*100)<<16)|round(next.spread()*1000)|(landing>=0?1024:0));
    }

    static void init(){
        UseItemCallback.EVENT.register((who,world,hand)->{
            if(!(who instanceof ServerPlayer p) || hand!=InteractionHand.MAIN_HAND ||
                !p.getMainHandItem().is(Items.FEATHER) || p.onGround() || p.isPassenger() ||
                p.fallDistance<.48 || p.getAbilities().flying || p.isInWater() || p.onClimbable() ||
                !EchoWhale.ready(p) || !Tailwind.read(p).built() ||
                !ItemStack.isSameItemSameComponents(p.getMainHandItem(),new ItemStack(Items.FEATHER)))
                return InteractionResult.PASS;
            long wait=rest(p);
            if(wait>0){
                Daybreak.say(p,"Wings drying   ·   "+((wait+19)/20)+"s");
                return InteractionResult.FAIL;
            }
            return launch(p)?InteractionResult.SUCCESS:InteractionResult.FAIL;
        });
    }
    private static boolean launch(ServerPlayer p){
        var level=p.level();
        var start=begin(p.getYRot(),p.getDeltaMovement().horizontalDistance());
        if(!clear(level,p,p.position(),Vec3.ZERO,start.heading())){
            Daybreak.say(p,"The keel needs room. Turn along the valley or find a wider drop.");
            return false;
        }
        var hull=new RescueWing(TYPE,level);
        hull.setPos(p.position());
        hull.setCourse(start);
        hull.setOldPosAndRot();
        hull.limit=span(WalkersBook.read(p).trades());
        hull.launchTime=level.getGameTime();
        hull.getEntityData().set(PILOT,p.getId());
        hull.getEntityData().set(DYES,Tailwind.read(p).livery(GuildLetters.read(p),FisherVoice.heard(p))|LastBasket.read(p).panniers());
        if(!level.addFreshEntity(hull))return false;
        if(!p.startRiding(hull,false,true)){
            hull.discard();
            return false;
        }
        p.resetFallDistance();
        p.setAttached(READY,level.getGameTime()+REST);
        hull.call(level,SoundEvents.PARROT_FLY,.626F);
        level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+.23,p.getZ(),21,.41,.09,.56,.028);
        Daybreak.say(p,"Look to steer   ·   Dip to dive   ·   Lift to flare   ·   Hold back to wait");
        hull.rescue(level,p);
        return true;
    }
    private void call(ServerLevel l,net.minecraft.sounds.SoundEvent event,float pitch){
        l.playSound(null,blockPosition(),event,SoundSource.PLAYERS,.671F,pitch);
    }
    private static boolean free(ServerLevel l,Entity hull,AABB box){
        return box.minY>=l.getMinY() && box.maxY<=l.getMaxY()+1 && l.getWorldBorder().isWithinBounds(box) &&
            l.hasChunksAt(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)) &&
            l.noCollision(hull,box);
    }
    private static boolean clear(ServerLevel l,Entity hull,Vec3 pos,Vec3 move,float yaw){
        var swept=room(pos).expandTowards(move);
        if(!free(l,hull,swept))return false;
        var f=forward(yaw);
        for(int side=-1;side<=1;side+=2){
            var cap=pos.add(f.scale(side*1.438)).add(0,.632,0);
            if(!free(l,hull,AABB.ofSize(cap,1.04,1.11,1.04).expandTowards(move)))return false;
        }
        for(var tile:BlockPos.betweenClosed(BlockPos.containing(swept.minX,swept.minY,swept.minZ),
                BlockPos.containing(swept.maxX,swept.maxY,swept.maxZ))){
            if(l.getFluidState(tile).is(FluidTags.LAVA))return false;
        }
        return true;
    }
    private boolean spanClear(ServerLevel l){
        var right=forward(course.heading()+90);
        var ahead=forward(course.heading()).scale(course.speed()*1.78);
        for(int side=-1;side<=1;side+=2)for(int j=1;j<=3;j++){
            var at=position().add(right.scale(side*(.672+j*.966))).add(0,.918+.161*j,0);
            if(!free(l,this,AABB.ofSize(at,1.298,1.396,1.298).expandTowards(ahead)))return false;
        }
        return true;
    }
    @Override public boolean isPickable(){return true;}
    @Override public InteractionResult interact(Player who,InteractionHand hand,Vec3 hit){
        if(!who.getItemInHand(hand).isEmpty())return InteractionResult.PASS;
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!EchoWhale.ready(p) || !canAddPassenger(p) || p.distanceToSqr(this)>20.25 ||
                !p.hasLineOfSight(this) || !clear(p.level(),this,position(),Vec3.ZERO,getYRot()) ||
                !p.startRiding(this,false,true))return InteractionResult.FAIL;
        p.resetFallDistance();
        call(p.level(),SoundEvents.AMETHYST_BLOCK_CHIME,1.441F);
        Daybreak.say(p,"The baker saved you a seat. Dismount whenever you like.");
        return InteractionResult.SUCCESS;
    }
    private boolean catchable(ServerPlayer p,TamableAnimal pet){
        return pet.isAlive() && !pet.isSpectator() && !pet.isPassenger() && !pet.isVehicle() &&
               pet.isOwnedBy(p) && !pet.isOrderedToSit() && !pet.isLeashed() &&
               pet.getBbWidth()<=1 && pet.getBbHeight()<1.78 && !pet.onGround() && pet.fallDistance>.71 &&
               !pet.isInWater() && !pet.isInLava() && pet.getDeltaMovement().y<-.093 &&
               pet.distanceToSqr(this)<9 && pet.hasLineOfSight(this);
    }
    private void rescue(ServerLevel l,ServerPlayer p){
        if(getPassengers().size()!=1 || landing>=0)return;
        TamableAnimal nearest=null;
        for(var animal:l.getEntitiesOfClass(TamableAnimal.class,getBoundingBox().inflate(3),a->catchable(p,a)))
            if(nearest==null || animal.distanceToSqr(this)<nearest.distanceToSqr(this))nearest=animal;
        if(nearest==null || !nearest.startRiding(this,false,true))return;
        nearest.resetFallDistance();
        call(l,SoundEvents.AMETHYST_BLOCK_CHIME,1.751F);
        Daybreak.say(p,"Caught "+nearest.getName().getString()+" in the second seat.");
    }
    @Override protected boolean canAddPassenger(Entity guest){
        if(!isVehicle())return guest instanceof ServerPlayer && guest.getId()==driver();
        return landing<0 && getPassengers().size()==1 && getFirstPassenger() instanceof ServerPlayer p &&
            p.getId()==driver() && (guest instanceof ServerPlayer friend && EchoWhale.ready(friend) ||
            guest instanceof TamableAnimal pet && catchable(p,pet));
    }
    @Override public Vec3 getPassengerRidingPosition(Entity rider){
        return seat(position(),getYRot(),getXRot(),rider.getId()==driver());
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){
        return getPassengerRidingPosition(rider);
    }
    private boolean berth(LivingEntity passenger){
        if(landing<0)return false;
        // A narrow pier can stop the bow while the aft seat is still
        // over a drop. Check the ground under each actual passenger.
        var feet=getPassengerRidingPosition(passenger);
        var down=AABB.ofSize(feet.add(0,-1.1,0),.44,2.2,.44);
        if(level().getBlockCollisions(passenger,down).iterator().hasNext())return true;
        return level().getFluidState(BlockPos.containing(feet.add(0,-1,0))).is(FluidTags.WATER);
    }
    @Override protected void removePassenger(Entity rider){
        super.removePassenger(rider);
        if(level() instanceof ServerLevel && rider instanceof LivingEntity passenger && passenger.isAlive()){
            passenger.resetFallDistance();
            if(!berth(passenger))passenger.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                canopy(getY()+1,level().getMinY()),0,false,false,true));
        }
    }
    private void fold(){
        ejectPassengers();
        discard();
    }
    private boolean water(ServerLevel level){
        var feet=position().add(0,-.102,0);
        var pos=BlockPos.containing(feet);
        var fluid=level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && feet.y<pos.getY()+fluid.getHeight(level,pos);
    }
    private void settle(ServerLevel level,boolean wet){
        landing=0;
        call(level,wet?SoundEvents.BOAT_PADDLE_WATER:SoundEvents.WOOL_FALL,.74F);
        level.sendParticles(wet?ParticleTypes.SPLASH:ParticleTypes.CLOUD,getX(),getY()+.175,getZ(),28,.754,.074,.44,.063);
    }
    /** One portion in the other seat per flight. The passenger may
     * change, but the basket only refills on a new launch. */
    private void supper(ServerLevel level,ServerPlayer pilot,Entity rider){
        if(served || rider==pilot || (colour()&0x60000)==0 || !rider.isAlive())return;
        if(rider instanceof ServerPlayer friend && friend.getFoodData().getFoodLevel()<20){
            friend.getFoodData().eat(6,.72F);
            Daybreak.say(friend,"Warm bread and fish   ·   Herring Hall");
        }else if(rider instanceof TamableAnimal pet && pet.isOwnedBy(pilot) && pet.getHealth()<pet.getMaxHealth()){
            pet.heal(8);
            Daybreak.say(pilot,pet.getName().getString()+" found the baker's basket.");
        }else return;
        served=true;
        call(level,SoundEvents.GENERIC_EAT.value(),1.13F);
        level.sendParticles(ParticleTypes.HEART,rider.getX(),rider.getEyeY()+.249,rider.getZ(),4,.27,.086,.231,.035);
    }
    @Override public void tick(){
        lastRoll=bank();
        lastSpread=spread();
        super.tick();
        if(!(level() instanceof ServerLevel level))return;
        // Vehicles with a player aboard keep ticking when the world
        // is paused. Their flight and cooldown share the world clock.
        if(!level.tickRateManager().runsNormally())return;
        int active=duration(launchTime,level.getGameTime());
        if(course==null || !(getFirstPassenger() instanceof ServerPlayer p) || p.getId()!=driver() ||
            !p.isAlive() || p.isSpectator() || p.isSleeping() || OathholdJustice.isImprisoned(p) ||
            active>=limit || landing>=BEACH || !clear(level,this,position(),Vec3.ZERO,getYRot())){
            fold();
            return;
        }
        boolean brake=p.getLastClientInput().backward();
        var next=course.step(p.getYRot(),p.getXRot(),brake,landing<0 && spanClear(level),landing>=0);
        var step=next.drift(landing>=0);
        if(landing>=0)landing++;
        if(!clear(level,this,position(),step,next.heading())){
            var drop=new Vec3(0,step.y,0);
            next=next.stop(getYRot());
            if(landing<0 && clear(level,this,position(),drop,next.heading()))step=drop;
            else{
                if(landing<0)settle(level,false);
                step=Vec3.ZERO;
            }
        }
        setPos(position().add(step));
        if(landing<0 && water(level))settle(level,true);
        setCourse(next);
        if(active==9)call(level,SoundEvents.PARROT_FLY,.861F);
        if(active%2==0)rescue(level,p);
        for(var rider:getPassengers()){
            if(rider instanceof ServerPlayer guest && (!guest.isAlive() || guest.isSpectator() || OathholdJustice.isImprisoned(guest))){
                guest.stopRiding();
                continue;
            }
            rider.resetFallDistance();
            if(active>=32 && active%4==0)supper(level,p,rider);
            if(active%10==0 && rider instanceof ServerPlayer player){
                String text=landing>=0?"Coming alongside":(limit-active+19)/20+"s   ·   "+
                    (brake?"Braking":next.spread()<.7?"Folding in":next.pitch()>9?"Diving":next.pitch()<-5?"Flaring":"Gliding");
                player.sendOverlayMessage(Component.literal("The Twelfth Boat   ·   "+text));
            }
        }
        if(landing<0 && spread()>.71 && active%3==1){
            var tip=forward(next.heading()+90).scale(2.931*spread());
            var tail=position().subtract(forward(next.heading()).scale(1.04));
            for(int s=-1;s<=1;s+=2){
                var wake=tail.add(tip.scale(s));
                level.sendParticles(ParticleTypes.END_ROD,wake.x,wake.y+1.167,wake.z,1,.062,.052,.061,.005);
            }
        }
    }
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource damage,float amount){return false;}
    @Override protected void readAdditionalSaveData(ValueInput in){}
    @Override protected void addAdditionalSaveData(ValueOutput out){}
}
