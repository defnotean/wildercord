package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** No summon or invisible passenger for the cart. The keeper's hands
 * position the shafts. Server travel and client footsteps use the same
 * pivot. The sale needs the right visitor, on time, within reach. */
final class BarrowShift extends Goal {
    private final OathholdCitizen actor;
    final BarrowFolk role;
    BarrowShift(OathholdCitizen actor,BarrowFolk role){
        this.actor=actor;
        this.role=role;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        actor.getNavigation().stop();
        actor.stepOut(false);
    }
    private boolean paved(double x,double y,double z){
        int a=Mth.floor(x),b=Mth.floor(z);
        var level=actor.level();
        if(!level.getChunkSource().hasChunk(a>>4,b>>4))return false;
        var tile=new BlockPos(a,Mth.floor(y-1),b);
        var road=level.getBlockState(tile);
        if(!road.getFluidState().isEmpty() || !road.isCollisionShapeFullBlock(level,tile))return false;
        for(int i=1;i<=2;i++){
            var above=tile.above(i);
            var state=level.getBlockState(above);
            if(!state.getFluidState().isEmpty() || !state.getCollisionShape(level,above).isEmpty())return false;
        }
        return true;
    }
    private void greet(long now,BarrowFolk.Step mark){
        var friend=role.person(mark.guest());
        var p=role.post();
        var q=friend.post();
        var home=actor.workplace().offset(q.lx()-p.lx(),0,q.lz()-p.lz());
        var guest=friend.step(now);
        var position=Vec3.atBottomCenterOf(home).add(guest.dx(),0,guest.dz());
        for(var other:actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(2.64,.56,2.64),
            c->c.barrow()==friend && c.workplace().equals(home) && c.freeForWork() && c.onRound())){
            if(other.distanceToSqr(position)>.078 || !other.hasLineOfSight(actor))continue;
            actor.ring(now);
            other.ring(now);
            break;
        }
    }
    @Override public void tick(){
        var origin=actor.workplace();
        var home=Vec3.atBottomCenterOf(origin);
        long now=actor.level().getGameTime();
        var mark=role.step(now);
        Vec3 offset=actor.position().subtract(home);
        if(abs(offset.y)>.196 || offset.horizontalDistance()>role.post().tether()+1){
            actor.stepOut(false);
            if(actor.getNavigation().isDone() || actor.tickCount%26==0)actor.getNavigation().moveTo(home.x,home.y,home.z,.53);
            return;
        }
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        double x=mark.dx()-offset.x,z=mark.dz()-offset.z;
        double length=hypot(x,z);
        boolean moving=true;
        if(length>.002){
            double scale=min(1,.193/length),toe=scale+.344/length;
            moving=paved(actor.getX()+x*toe,home.y,actor.getZ()+z*toe);
            if(moving)actor.move(MoverType.SELF,new Vec3(x*scale,0,z*scale));
        }
        actor.stepOut(moving);
        float target=(float)(length>.54?toDegrees(atan2(-x,z)):mark.yaw());
        float yaw=Mth.rotLerp(role.seller() && length<.37?.84F:.39F,actor.getYRot(),target);
        actor.setYRot(yaw);
        actor.setYHeadRot(yaw);
        actor.setYBodyRot(yaw);
        if(role.seller() && moving && mark.local()==BarrowFolk.SALE && length<.22)greet(now,mark);
    }
}
