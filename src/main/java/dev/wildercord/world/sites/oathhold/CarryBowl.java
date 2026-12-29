package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** A runner walks one section only. A path across stairs follows the
 * collisions underfoot and never teleports to a new height. The shared
 * motion of a handoff starts only if both neighbours really made it. */
final class CarryBowl extends Goal {
    final OathholdCitizen actor;
    final BowlRoad leg;
    private final LandingRun stair;
    CarryBowl(OathholdCitizen actor,BowlRoad r){
        this.actor=actor;
        leg=r;
        stair=LandingTurn.on(r)?new LandingRun(actor):null;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse() || stair!=null && LandingTurn.talking(actor);}
    @Override public void stop(){
        if(stair!=null)stair.stop();
        actor.carrying(false);
        actor.getNavigation().stop();
    }
    private void pass(long now){
        var another=BowlRoad.link(leg.number()+1);
        if(another==null)return;
        var p=leg.post();
        var q=another.post();
        var expected=actor.workplace().offset(q.lx()-p.lx(),q.ly()-p.ly(),q.lz()-p.lz());
        var other=actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(1.9,.62,1.9),
            c->c.runner()==another && c.workplace().equals(expected) && c.onBowlRoad() && c.freeForWork());
        for(var mate:other){
            var delta=mate.position().subtract(actor.position());
            if(abs(delta.y)>.26 || abs(delta.x-.728*(leg.dx()+another.dx()))>.14
                || abs(delta.z-.728*(leg.dz()+another.dz()))>.14 || !mate.hasLineOfSight(actor))continue;
            actor.exchange(now);
            mate.exchange(now);
            if(stair!=null)stair.meet(mate,now);
            break;
        }
    }
    // Check the leading foot in the next block before committing the
    // stride. An old city may end in the middle of this leg. Do not
    // load the next chunk or assume there is a street under a marker.
    private static boolean paved(Level level,double x,double y,double z){
        int a=Mth.floor(x),b=Mth.floor(z);
        return level.getChunkSource().hasChunk(a>>4,b>>4) && footing(level,a,y,b);
    }

    static boolean footing(BlockGetter level,int a,double y,int b){
        var tile=new BlockPos.MutableBlockPos();
        // A runner may be at the very top of a descending stair while
        // the leading foot is already over the next half-step.
        for(int i=Mth.floor(y-.001),end=Mth.floor(y-1.875);i>=end;i--){
            tile.set(a,i,b);
            var state=level.getBlockState(tile);
            if(!state.getFluidState().isEmpty())return false;
            var shape=state.getCollisionShape(level,tile);
            if(!shape.isEmpty() && shape.max(Direction.Axis.Y)+i>=y-1.875)return true;
        }
        return false;
    }

    @Override public void tick(){
        var home=Vec3.atBottomCenterOf(actor.workplace());
        long now=actor.level().getGameTime();
        if(stair!=null && stair.pause(now))return;
        var mark=leg.beat(now);
        var post=leg.post();
        double x=actor.getX()-home.x,z=actor.getZ()-home.z;
        double u=x*leg.dx()+z*leg.dz();
        double across=x*leg.dz()-z*leg.dx();
        double v=actor.getY()-home.y;
        if(abs(across)>1.04 || u< -1.53 || u>leg.length() || v<min(leg.to().deck()-leg.from().deck(),0)-1.76
                || v>max(leg.to().deck()-leg.from().deck(),0)+1.76){
            actor.carrying(false);
            if(actor.getNavigation().isDone() || actor.tickCount%29==0)
                actor.getNavigation().moveTo(home.x,home.y,home.z,.47);
            return;
        }
        actor.carrying(true);
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        double dx=mark.x()-post.lx()-x,dz=mark.z()-post.lz()-z;
        double length=hypot(dx,dz);
        double scale=min(1,.181/max(.0001,length));
        if(length>.002){
            double toe=scale+.366/length;
            if(paved(actor.level(),actor.getX()+dx*toe,actor.getY(),actor.getZ()+dz*toe)){
                actor.move(MoverType.SELF,new Vec3(dx*scale,0,dz*scale));
            }else{
                // Keep looking down the closed road. Wait without
                // walking in place or signalling an exchange.
                actor.carrying(false);
            }
        }
        var bearing=length>.57?toDegrees(atan2(-dx,dz)):mark.angle();
        float yaw=Mth.rotLerp(.37F,actor.getYRot(),(float)bearing);
        actor.setYRot(yaw);
        actor.setYHeadRot(yaw);
        actor.setYBodyRot(yaw);
        if(!mark.up() && mark.local()==BowlRoad.MEET && length<.14 && actor.onBowlRoad())pass(now);
    }
}
