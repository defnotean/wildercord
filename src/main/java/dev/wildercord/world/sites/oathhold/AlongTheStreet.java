package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static java.lang.Math.*;

/**
 * A planned walk is a sequence of real steps, including the corners
 * of stairs. Only ask the general pathfinder for a short detour if the
 * way has changed or a traveller has been displaced.
 */
final class AlongTheStreet {
    enum Progress { WALKING, ARRIVED, BLOCKED, UNLOADED }
    private final net.minecraft.world.entity.PathfinderMob actor;
    private CivicRoads.@Nullable Walk using;
    private int index,step,stuck,tired;
    private BlockPos latch;
    private long closeAt;
    private double best=Double.POSITIVE_INFINITY;
    private int detour;
    private boolean back;
    AlongTheStreet(net.minecraft.world.entity.PathfinderMob actor){this.actor=actor;}
    int index(){return index;}
    int stuck(){return stuck;}
    void loseWay(){
        using=null;
        stuck=tired=detour=0;
        best=Double.POSITIVE_INFINITY;
    }
    void close(long now){
        if(latch==null || now<closeAt || !(actor.level() instanceof ServerLevel l))return;
        var p=latch;
        if(!l.hasChunkAt(p)){latch=null;return;}
        var b=l.getBlockState(p);
        if(b.getBlock() instanceof DoorBlock door && door.type().canOpenByHand() &&
                !b.getValue(DoorBlock.POWERED) && door.isOpen(b)){
            if(!l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new AABB(p).expandTowards(0,1,0).inflate(.235,0,.235)).isEmpty()){
                if(now-closeAt>112)latch=null;
                return;
            }
            door.setOpen(actor,l,b,p,false);
        }
        latch=null;
    }
    private void open(BlockPos at){
        var l=actor.level();
        var b=l.getBlockState(at);
        if(!(b.getBlock() instanceof DoorBlock door) || !door.type().canOpenByHand()
                || door.isOpen(b) || b.getValue(DoorBlock.HALF)!=DoubleBlockHalf.LOWER
                || b.getValue(DoorBlock.POWERED))return;
        if(at.distToCenterSqr(actor.getX(),actor.getY()+.5,actor.getZ())>2.42)return;
        door.setOpen(actor,l,b,at,true);
        latch=at.immutable();closeAt=l.getGameTime()+13;
    }
    private void next(int k){
        step=k;
        best=Double.POSITIVE_INFINITY;
        stuck=0;
    }
    void look(double dx,double dz,float rate){
        if(dx*dx+dz*dz<.0001)return;
        float aim=(float)toDegrees(atan2(-dx,dz));
        float pose=Mth.rotLerp(rate,actor.getYRot(),aim);
        actor.setYRot(pose);
        actor.setYBodyRot(pose);
        actor.setYHeadRot(aim);
    }
    private boolean recover(BlockPos target){
        var nav=actor.getNavigation();
        nav.setCanOpenDoors(true);
        if(!nav.moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,.415))return false;
        detour=46;
        return true;
    }
    Progress go(BlockPos base,CivicRoads.Walk route,boolean returning,double speed){
        if(route!=using || back!=returning){
            using=route;back=returning;
            index=route.nearest(base,actor.getX(),actor.getY(),actor.getZ());
            next(index);detour=tired=0;
            actor.getNavigation().stop();
        }
        int end=returning?0:route.last();
        int sign=returning?-1:1;
        if(detour>0){
            if(--detour>0 && !actor.getNavigation().isDone())return Progress.WALKING;
            actor.getNavigation().stop();
            int near=route.nearest(base,actor.getX(),actor.getY(),actor.getZ());
            if((near-step)*sign>0){next(near);tired=0;}
        }
        var l=actor.level();
        for(int attempt=0;attempt<2;attempt++){
            var target=CivicRoads.at(base,route.step(step));
            if(!l.hasChunkAt(target))return Progress.UNLOADED;
            double dx=target.getX()+.5-actor.getX(),dz=target.getZ()+.5-actor.getZ();
            double r=hypot(dx,dz),dy=target.getY()-actor.getY();
            boolean level=abs(dy)<.242 || (route.stair(step) || route.slab(step)) && abs(dy)<.61;
            if(r<.117 && level){
                index=step;tired=0;
                if(step==end)return Progress.ARRIVED;
                next(step+sign);
                continue;
            }
            if(r>13 || abs(dy)>4)return Progress.BLOCKED;
            double score=r+.7*abs(dy);
            if(score+.021<best){best=score;stuck=0;}
            else stuck++;
            if(stuck>=27 || r>2.44 || abs(dy)>1.6){
                if(tired>=3)return Progress.BLOCKED;
                if(stuck==0 || stuck>=27 && stuck%16==11){
                    ++tired;
                    int ahead=clamp(step+sign*(tired-1)*2,0,route.last());
                    var point=CivicRoads.at(base,route.step(ahead));
                    if(l.hasChunkAt(point) && recover(point))return Progress.WALKING;
                }
                if(stuck>76)return Progress.BLOCKED;
            }
            if(route.door(step))open(target);
            if(r<.0001)return Progress.WALKING;
            look(dx,dz,.413F);
            actor.setXxa(0);actor.setZza(0);
            if(actor.onGround() && dy>.617 && dy<=1.16 && r<1.13 && !route.stair(step) && !route.slab(step))
                actor.getJumpControl().jump();
            // Test the floor before the leading foot crosses the edge.
            // Never step into a player's excavation or a flooded doorway.
            if(r<1.56){
                var floor=l.getBlockState(target.below());
                if(floor.getCollisionShape(l,target.below()).isEmpty() ||
                    !l.getFluidState(target).isEmpty())return Progress.BLOCKED;
            }
            double facing=cos(toRadians(Mth.wrapDegrees(actor.getYRot()-actor.getYHeadRot())));
            double stride=min(r,speed*clamp(facing+.225,.32,1.0))/r;
            actor.move(MoverType.SELF,new Vec3(dx*stride,0,dz*stride));
            return Progress.WALKING;
        }
        return Progress.WALKING;
    }
}
