package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The seats already built into the city's stonework. An empty bench
 * has no ticker, entity or save record. No change to existing blocks. */
public final class StreetSeat extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,
        Wildercord.id("street_seat"));
    public static final EntityType<StreetSeat> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<StreetSeat>of(StreetSeat::new,MobCategory.MISC)
            .sized(.21F,.09F).noLootTable().noSummon().fireImmune()
            .updateInterval(30).clientTrackingRange(5).build(KEY));
    static void init(){}

    private @Nullable BlockPos place;
    private @Nullable Direction front;
    private boolean restored;

    private StreetSeat(EntityType<? extends StreetSeat> type,Level level){
        super(type,level);
        setNoGravity(true);
        noPhysics=true;
    }

    static final class Place {
        static @Nullable Direction facing(BlockState state){
            if(!(state.getBlock() instanceof StairBlock) ||
                state.getValue(StairBlock.HALF)!=Half.BOTTOM || state.getValue(StairBlock.WATERLOGGED) ||
                state.getValue(StairBlock.SHAPE)!=StairsShape.STRAIGHT)return null;
            return state.getValue(StairBlock.FACING).getOpposite();
        }

        static boolean row(BlockState seat,BlockState neighbour){
            return seat.getBlock()==neighbour.getBlock() && facing(seat)!=null && facing(seat)==facing(neighbour);
        }

        static Vec3 on(BlockPos step,Direction face){
            return Vec3.atBottomCenterOf(step).add(face.getStepX()*.234,.523,face.getStepZ()*.234);
        }
    }

    private static boolean headroom(Level level,BlockPos p){
        return level.getBlockState(p).getCollisionShape(level,p).isEmpty() &&
            level.getFluidState(p).isEmpty();
    }
    private static boolean stands(Level level,BlockPos p){
        return level.hasChunkAt(p) && headroom(level,p) && headroom(level,p.above()) &&
            level.getBlockState(p.below()).isFaceSturdy(level,p.below(),Direction.UP);
    }
    private static boolean clear(Level level,BlockPos p,Direction face){
        if(!level.hasChunkAt(p) || !level.hasChunkAt(p.relative(face.getClockWise()))
            || !level.hasChunkAt(p.relative(face.getCounterClockWise()))
            || !headroom(level,p.above()) || !headroom(level,p.above(2)))return false;
        var state=level.getBlockState(p);
        if(!state.is(BlockTags.WOODEN_STAIRS) || face!=Place.facing(state))return false;
        var up=p.relative(face.getOpposite()).above();
        if(!level.hasChunkAt(up) || Place.facing(level.getBlockState(up))==face)return false;
        return Place.row(state,level.getBlockState(p.relative(face.getClockWise()))) ||
               Place.row(state,level.getBlockState(p.relative(face.getCounterClockWise())));
    }

    static boolean vacant(LivingEntity person,BlockPos at,Direction face){
        var l=person.level();
        if(!clear(l,at,face) || !stands(l,at.relative(face)))return false;
        return vacant(person,Place.on(at,face));
    }
    private static boolean vacant(LivingEntity person,Vec3 here){
        var l=person.level();
        var volume=new AABB(here.x-.39,here.y-.46,here.z-.39,here.x+.39,here.y+1.32,here.z+.39);
        return l.getEntities(person,volume,e->e.isAlive() && !e.isSpectator() &&
            (e instanceof LivingEntity || e instanceof StreetSeat)).isEmpty();
    }
    static InteractionResult trySit(ServerPlayer player,BlockPos at,BlockState state){
        Direction f=Place.facing(state);
        if(f==null || player.isPassenger() || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty() ||
            player.isSecondaryUseActive() || !player.isWithinBlockInteractionRange(at,0) ||
            !Knock.peaceful(player) || player.isFallFlying() || player.isSwimming() ||
            player.isVehicle() || !player.onGround())return InteractionResult.PASS;
        var l=player.level();
        if(!clear(l,at,f) || !stands(l,at.relative(f)) ||
            OathholdLaw.findContainingCity(l,at).isEmpty() || OathholdLaw.isWanted(player))return InteractionResult.PASS;
        var here=Place.on(at,f);
        Vec3 approach=player.position().subtract(here);
        if(approach.horizontalDistanceSqr()>2.9*2.9 || Math.abs(approach.y)>1.25 ||
            approach.x*f.getStepX()+approach.z*f.getStepZ()<-.02)return InteractionResult.PASS;
        var hit=l.clip(new ClipContext(player.getEyePosition(),here,ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,player));
        if(hit.getType()!=HitResult.Type.MISS && !hit.getBlockPos().equals(at))return InteractionResult.PASS;
        if(!vacant(player,here))return InteractionResult.FAIL;
        var chair=new StreetSeat(TYPE,l);
        chair.place=at.immutable();
        chair.front=f;
        chair.setPos(here);
        chair.setOldPosAndRot();
        if(!l.addFreshEntity(chair))return InteractionResult.FAIL;
        if(!player.startRiding(chair,false,true)){
            chair.discard();return InteractionResult.FAIL;
        }
        chair.positionRider(player);
        player.resetFallDistance();
        return InteractionResult.SUCCESS;
    }

    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        if(!(getFirstPassenger() instanceof ServerPlayer p)){
            discard();return;
        }
        if(restored || place==null || front==null || !p.isAlive() || p.isSpectator() || p.hurtTime>0 ||
           !clear(l,place,front) || position().distanceToSqr(Place.on(place,front))>.04 || OathholdLaw.isWanted(p)){
            p.stopRiding();discard();return;
        }
        p.resetFallDistance();
    }
    @Override protected boolean canAddPassenger(Entity entity){return entity instanceof Player && !isVehicle();}
    @Override public Vec3 getPassengerRidingPosition(Entity rider){return position();}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){
        if(place==null || front==null || !place.closerToCenterThan(position(),1.1))return position();
        BlockPos out=place.relative(front);
        for(BlockPos q:new BlockPos[]{out,out.relative(front.getClockWise()),out.relative(front.getCounterClockWise()),place.above()}){
            if(!stands(level(),q))continue;
            Vec3 spot=Vec3.atBottomCenterOf(q);
            if(level().noCollision(p,p.getBoundingBox().move(spot.subtract(p.position()))))return spot;
        }
        return super.getDismountLocationForPassenger(p);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){}
    @Override public boolean hurtServer(ServerLevel level,DamageSource source,float damage){return false;}
    @Override protected void readAdditionalSaveData(ValueInput in){
        // Vehicles may be part of the player's logout save. A detached
        // or restored seat never resurrects an appointment.
        place=in.read("Bench",BlockPos.CODEC).orElse(null);
        front=in.read("Front",Direction.CODEC).orElse(null);
        restored=true;
    }
    @Override protected void addAdditionalSaveData(ValueOutput out){
        if(place!=null)out.store("Bench",BlockPos.CODEC,place);
        if(front!=null)out.store("Front",Direction.CODEC,front);
    }
}
