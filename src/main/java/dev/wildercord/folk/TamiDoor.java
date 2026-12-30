package dev.wildercord.folk;

import dev.wildercord.world.sites.Sites;
import dev.wildercord.world.sites.travel.WayfarerInnPiece;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.TamiLatch.*;

/** Use the Wayfarer Inn's actual room plan. No search in unloaded terrain,
 * no front-door rewrite and no need to regenerate an existing inn. */
final class TamiDoor {
    private TamiDoor(){}
    static void init(){
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || level.dimension()!=Level.OVERWORLD || !tools(who))
                return InteractionResult.PASS;
            var plan=read(who);
            if(plan==null || plan.live())return InteractionResult.PASS;
            var inn=plan.inn().orElse(null);
            if(inn==null || inn.both())return InteractionResult.PASS;
            var at=hit.getBlockPos();
            if(!inn.here(at) && !inn.here(at.below()))return InteractionResult.PASS;
            var leaf=level.getBlockState(at);
            if(!leaf.is(Blocks.SPRUCE_DOOR))return InteractionResult.PASS;
            if(who instanceof ServerPlayer p)inspect(p,plan,inn.door(),hit);
            return InteractionResult.SUCCESS;
        });
    }
    static boolean tools(Player who){
        var wool=who.getOffhandItem();
        return !who.isSpectator() && !who.isCreative() && who.isSecondaryUseActive()
            && who.getMainHandItem().is(Items.FEATHER) && wool.is(Items.WOOL.pink()) && wool.getComponentsPatch().isEmpty();
    }

    private static boolean has(ServerLevel level,BlockPos at,Block block){
        return level.isLoaded(at) && level.getBlockState(at).is(block);
    }
    static @Nullable Direction into(ServerLevel level,BlockPos door){
        if(!has(level,door,Blocks.SPRUCE_DOOR) || !has(level,door.above(),Blocks.SPRUCE_DOOR))return null;
        var low=level.getBlockState(door);
        var high=level.getBlockState(door.above());
        if(low.getValue(DoorBlock.HALF)!=DoubleBlockHalf.LOWER ||
            high.getValue(DoorBlock.HALF)!=DoubleBlockHalf.UPPER ||
            high.getValue(DoorBlock.FACING)!=low.getValue(DoorBlock.FACING))return null;
        Direction face=low.getValue(DoorBlock.FACING);
        var side=face.getClockWise();
        if(!has(level,door.relative(side),Blocks.STRIPPED_SPRUCE_LOG) ||
                !has(level,door.relative(side.getOpposite()),Blocks.STRIPPED_SPRUCE_LOG))return null;
        for(var inside:new Direction[]{face,face.getOpposite()}){
            if(!has(level,door.relative(inside,10),Blocks.CAMPFIRE))continue;
            var hall=door.relative(inside,2);
            if(has(level,hall.relative(side,3),Blocks.LECTERN) ||
                has(level,hall.relative(side.getOpposite(),3),Blocks.LECTERN))return inside;
        }
        return null;
    }
    /** An older resident may lack the engine's home restriction. Ask the
     * same site index as the travel journal, only during a requested visit.
     * A lookalike doorway alone cannot stand in for a missing assignment. */
    private static @Nullable BlockPos historical(Mob resident,ServerLevel level){
        var at=resident.blockPosition();
        if(!level.isLoaded(at))return null;
        var start=level.structureManager().getStructureWithPieceAt(at,Sites.ALL_SITES);
        if(!start.isValid())return null;
        for(var piece:start.getPieces())if(piece instanceof WayfarerInnPiece inn){
            var door=inn.localPosition(11,1,6);
            if(at.distSqr(door)<=196 && into(level,door)!=null)return door;
        }
        return null;
    }
    static @Nullable BlockPos by(Mob courier,ServerLevel level){
        if(!courier.hasHome())return historical(courier,level);
        var porch=courier.getHomePosition();
        for(var in:Direction.Plane.HORIZONTAL){
            var door=porch.relative(in,2);
            if(courier.blockPosition().distSqr(door)<=196 && into(level,door)==in)return door;
        }
        return null;
    }

    static boolean staff(Mob host,WayRole job,ServerLevel level,BlockPos door){
        if(host.blockPosition().distSqr(door)>196)return false;
        var in=into(level,door);
        if(in==null)return false;
        // Keep the ledger on the opposite side to the serving staff in every rotation.
        Direction right=has(level,door.relative(in,2).relative(in.getClockWise(),3),Blocks.LECTERN)
            ?in.getCounterClockWise():in.getClockWise();
        var counter=switch(job){
            case COOK -> door.relative(in,9).relative(right,2);
            case EMISSARY -> door.relative(in,3).relative(right,2);
            case STABLEMASTER -> door.relative(in.getOpposite(),4).relative(right,5);
            default -> null;
        };
        if(counter==null)return false;
        if(host.hasHome())return counter.equals(host.getHomePosition());
        return host.blockPosition().distSqr(counter)<=64 && door.equals(historical(host,level));
    }
    /** A courier greets travellers by the front steps. Once the
     * exchange is over the doorway has to be passable in either
     * direction. Work in porch coordinates for all four inn plans. */
    static boolean obstructs(Direction in,Vec3 feet,BlockPos door){
        var d=feet.subtract(Vec3.atBottomCenterOf(door));
        double depth=d.x*in.getStepX()+d.z*in.getStepZ();
        double across=d.x*in.getStepZ()-d.z*in.getStepX();
        return Math.abs(d.y)<.64 && depth>=-3.25 && depth<=1.45 && Math.abs(across)<1.04;
    }
    static @Nullable BlockPos aside(Mob courier,ServerLevel level){
        var door=by(courier,level);
        if(door==null)return null;
        var in=into(level,door);
        if(in==null || !obstructs(in,courier.position(),door))return null;
        var right=in.getClockWise();
        var delta=courier.position().subtract(Vec3.atBottomCenterOf(door));
        boolean inside=delta.x*in.getStepX()+delta.z*in.getStepZ()>.33;
        if(delta.x*right.getStepX()+delta.z*right.getStepZ()<0)right=right.getOpposite();
        for(int row:new int[]{2,1,3})for(var across:new Direction[]{right,right.getOpposite()}){
            var space=door.relative(inside?in:in.getOpposite(),row).relative(across,2);
            if(!level.hasChunkAt(space) || !level.getFluidState(space).isEmpty()
                || !level.getBlockState(space.below()).isFaceSturdy(level,space.below(),Direction.UP))continue;
            var box=courier.getBoundingBox().move(Vec3.atBottomCenterOf(space).subtract(courier.position()));
            if(!level.noCollision(courier,box) ||
                !level.getEntities(courier,box.inflate(.16),e->e instanceof net.minecraft.world.entity.LivingEntity
                    && e.isAlive() && !e.isSpectator()).isEmpty())continue;
            var path=courier.getNavigation().createPath(space,0);
            if(path!=null && path.canReach() && path.getNodeCount()<=8)return space;
        }
        return null;
    }
    static int side(Direction in,Vec3 feet,BlockPos door){
        var delta=feet.subtract(Vec3.atBottomCenterOf(door));
        double depth=delta.x*in.getStepX()+delta.z*in.getStepZ();
        double across=delta.x*in.getStepZ()-delta.z*in.getStepX();
        if(Math.abs(delta.y)>.6 || Math.abs(across)>1.18 || Math.abs(depth)<.72 || Math.abs(depth)>3.6)return 0;
        return depth<0?1:2;
    }
    private static void inspect(ServerPlayer p,TamiRecord plan,BlockPos door,BlockHitResult hit){
        var level=p.level();
        if(!eligible(p) || !proof(p,plan.pattern()) || !NumberNineCompass.reachable(p,hit))return;
        var in=into(level,door);
        if(in==null){p.sendSystemMessage(line("posts"));return;}
        int side=side(in,p.position(),door);
        if(!p.onGround() || side==0 || level.getBlockState(door).getValue(DoorBlock.OPEN)){
            p.sendSystemMessage(line("stand"));return;
        }
        var next=plan.tap(door,side,level.getGameTime());
        if(next==plan){p.sendSystemMessage(line("twice"));return;}
        save(p,next);
        var point=hit.getLocation();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.WOOL.pink().defaultBlockState()),
            point.x,point.y,point.z,5,.055,.095,.055,.014);
        level.playSound(null,door,SoundEvents.WOOL_PLACE,SoundSource.BLOCKS,.48F,side==1?.82F:1.12F);
        if(next.inn().orElseThrow().both()){
            p.sendSystemMessage(line("both",line("role."+plan.pattern().id())));return;
        }
        p.sendSystemMessage(line(side==1?"outside":"inside"));
    }
}
