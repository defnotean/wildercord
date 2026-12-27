package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;

/** A passenger boat with ordinary steering, drag, water and collision
 * physics. The permission follows the pilot. No placeable item, cargo,
 * permanent vehicle or unattended passengers remain after dismount. */
public final class PaperLaunch extends Boat {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("paper_launch"));
    public static final EntityType<PaperLaunch> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<PaperLaunch>of(PaperLaunch::new,MobCategory.MISC).sized(1.456F,.618F)
            .noLootTable().noSummon().clientTrackingRange(10).updateInterval(2).build(KEY));
    private static final EntityDataAccessor<Integer> TRIM=SynchedEntityData.defineId(PaperLaunch.class,EntityDataSerializers.INT);
    private int pilot=-1;

    private PaperLaunch(EntityType<? extends PaperLaunch> type,Level level){super(type,level,()->Items.AIR);}
    static void init(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder d){
        super.defineSynchedData(d);
        d.define(TRIM,0);
    }
    public int trim(){return getEntityData().get(TRIM);}
    public int oars(){return trim()&7;}
    public boolean night(){return (trim()&8)!=0;}
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean canBeLeashed(){return false;}
    @Override public boolean mayBeLeashed(){return false;}
    @Override protected boolean canAddPassenger(Entity e){
        return e instanceof Player guest && (!isVehicle()?guest.getId()==pilot:guest instanceof ServerPlayer p && EchoWhale.ready(p))
            && super.canAddPassenger(e);
    }
    @Override public void destroy(ServerLevel level,Item item){fold();}
    @Override protected void destroy(ServerLevel level,DamageSource cause){fold();}

    private void fold(){
        if(isRemoved())return;
        ejectPassengers();
        if(level() instanceof ServerLevel l)
            l.sendParticles(ParticleTypes.END_ROD,getX(),getY()+.236,getZ(),21,.54,.142,.48,.071);
        discard();
    }

    private void keepWatch(Player passenger){
        if(night())passenger.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,475,0,false,false,true));
        else passenger.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,920,0,false,false,true));
    }
    @Override public void tick(){
        if(!level().isClientSide() && (!(getFirstPassenger() instanceof ServerPlayer p) ||
                p.getId()!=pilot || !SeventhPane.valid(p) || (card(p)&NAME)==0)){
            fold();
            return;
        }
        super.tick();
        if(isRemoved() || !(level() instanceof ServerLevel l))return;
        for(var rider:getPassengers()){
            if(!(rider instanceof ServerPlayer guest) || !SeventhPane.valid(guest))rider.stopRiding();
            else if(tickCount%40==1)keepWatch(guest);
        }
        if(tickCount%5==0 && isInWater() && getDeltaMovement().horizontalDistanceSqr()>.021){
            var wake=position().subtract(Vec3.directionFromRotation(0,getYRot()).scale(1.31));
            l.sendParticles(ParticleTypes.SPLASH,wake.x,wake.y+.22,wake.z,4,.36,.04,.36,.053);
        }
    }

    private static boolean open(ServerLevel l,ServerPlayer p,BlockPos at){
        var pos=Vec3.atBottomCenterOf(at.above());
        var space=AABB.ofSize(pos.add(0,1.041,0),2.163,2.08,2.163);
        if(space.maxY>l.getMaxY()+1 || !l.getWorldBorder().isWithinBounds(space) ||
            !l.hasChunksAt(at.offset(-1,0,-1),at.offset(1,3,1)) || !l.noCollision(p,space))return false;
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            var b=at.offset(dx,0,dz);
            if(!l.getFluidState(b).is(FluidTags.WATER) || !l.getFluidState(b.above()).isEmpty() ||
                !l.getBlockState(b).getCollisionShape(l,b).isEmpty())return false;
        }
        return true;
    }

    static int launch(ServerPlayer p){
        int bits=card(p);
        if((bits&NAME)==0){
            say(p,"Bring all four sails to Ada Hole by the carp before you launch.");
            return 0;
        }
        if(!EchoWhale.ready(p) || !SeventhPane.valid(p) || p.hurtTime>0 || (!p.onGround() && !p.isInWater())){
            say(p,"Stand at the water's edge or swim on the surface, clear of combat.");
            return 0;
        }
        var l=p.level();
        if(!(p.pick(5.05,1,true) instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK ||
                !open(l,p,hit.getBlockPos())){
            say(p,"Look down at open water within five blocks. Leave one water block clear on every side.");
            return 0;
        }
        var boat=new PaperLaunch(TYPE,l);
        boat.pilot=p.getId();
        boat.getEntityData().set(TRIM,gilded(bits)|((bits&LIGHTS)!=0?8:0));
        var spot=Vec3.atBottomCenterOf(hit.getBlockPos().above());
        boat.setInitialPos(spot.x,spot.y,spot.z);
        boat.setYRot(p.getYRot());
        boat.setOldPosAndRot();
        if(!l.addFreshEntity(boat))return 0;
        if(!p.startRiding(boat,false,true)){
            boat.discard();
            say(p,"Give yourself a moment after dismounting, then try again.");
            return 0;
        }
        boat.keepWatch(p);
        l.playSound(null,p.blockPosition(),SoundEvents.BOAT_PADDLE_WATER,SoundSource.PLAYERS,.74F,1.136F);
        say(p,(boat.night()?"Watchlight   ·   Night vision":"All Aboard   ·   Water breathing")+
            " for both seats. Paddle as usual. The boat folds up when you leave.");
        return 1;
    }
}
