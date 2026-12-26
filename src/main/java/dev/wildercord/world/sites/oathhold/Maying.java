package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.Act.*;
import static java.lang.Math.*;

/** Eight supper guests and two dancers use the same clock. Seats are
 * real half-slabs. The dancers step through collisions like other walkers.
 * Stopping either partner for a trade lets them rejoin after the turn. */
public record Maying(int side,int place) {
    static @Nullable Maying at(int x,int y,int z){
        if(abs(x)==2 && y==1 && z==685)return new Maying(Integer.signum(x),0);
        if(abs(x)==8 && y==2 && z>=682 && z<=694 && (z-682)%4==0)
            return new Maying(Integer.signum(x),1+(z-682)/4);
        return null;
    }
    static @Nullable Maying read(int id){
        return id==0 || id>5 || id< -5?null:new Maying(Integer.signum(id),abs(id)-1);
    }
    int code(){return side*(1+place);}
    public boolean dancing(){return place==0;}
    public static final int REEL=240;
    static double blend(double t,double a,double b){
        double r=clamp((t-a)/(b-a),0,1);
        return r*r*(3-2*r);
    }
    public static float time(long tick,float part){return (floorMod(tick,REEL)+part)/20F;}
    public record Mark(double x,double z,float yaw){}
    public static Mark step(int sign,double t){
        // Bow from the two ends, meet, turn in a closed circle and
        // separate with a travelling turn in opposite directions.
        double first=blend(t,22,38),second=blend(t,41,56);
        double breakOff=blend(t,147,177);
        double r=2-.58*first-.76*second+.34*blend(t,60,78)+1.619*breakOff-.619*blend(t,188,212);
        double a=2*PI*blend(t,57,151);
        double offset=.386*sin(2*PI*blend(t,19,56))+.517*sin(2*PI*blend(t,158,201));
        double x=sign*(r*cos(a)+offset*sin(a)),z=sign*(r*sin(a)-offset*cos(a));
        double in=toDegrees(a)+sign*90;
        double turn=sign*360*blend(t,144,192);
        double glance=sign*23*sin(2*PI*blend(t,25,61))-sign*60*(blend(t,192,211)-blend(t,222,240));
        return new Mark(x,z,(float)(in+turn+glance));
    }

    static final class Call extends Goal {
        private final OathholdCitizen mob;
        Call(OathholdCitizen mob){
            this.mob=mob;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean canUse(){
            return mob.witness==DawnWitness.NESSA && mob.freeForWork()
                && mob.level().getBlockState(mob.workplace().below()).is(Blocks.GOLD_BLOCK);
        }
        @Override public void tick(){
            var stage=Vec3.atBottomCenterOf(mob.workplace());
            if(mob.position().distanceToSqr(stage)>.42){
                if(mob.getNavigation().isDone() || mob.tickCount%23==0)
                    mob.getNavigation().moveTo(stage.x,stage.y,stage.z,.47);
            }else{
                mob.getNavigation().stop();
                double sway=sin((mob.level().getGameTime()%440)*PI/220);
                mob.getLookControl().setLookAt(stage.x+sway*6,stage.y-3.6,stage.z+14,11,12);
                mob.setYRot(Mth.rotLerp(.29F,mob.getYRot(),(float)(-14*sway)));
                mob.setYBodyRot(mob.getYRot());
            }
        }
        @Override public void stop(){mob.getNavigation().stop();}
    }

    static final class Supper extends Goal {
        private final OathholdCitizen mob;
        private @Nullable OathholdCitizen partner;
        private long nextSearch;
        Supper(OathholdCitizen mob){
            this.mob=mob;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public boolean canUse(){
            var member=mob.supper;
            if(member==null || !mob.freeForWork())return false;
            var home=mob.workplace();
            var floor=member.dancing()?home.offset(-2*member.side,-1,4):home.offset(member.side,0,0);
            var level=mob.level();
            if(!level.hasChunkAt(floor))return false;
            return level.getBlockState(floor).is(member.dancing()?Blocks.OCHRE_FROGLIGHT:Blocks.SPRUCE_SLAB);
        }
        private void mark(float yaw){
            float to=Mth.wrapDegrees(yaw);
            mob.setYRot(to);
            mob.setYBodyRot(to);
            mob.setYHeadRot(to);
        }
        private void dance(BlockPos home,long now,int side){
            if(partner==null || !partner.isAlive() || partner.isRemoved() || partner.level()!=mob.level()
                    || mob.distanceToSqr(partner)>225){
                if(now>=nextSearch){
                    nextSearch=now+27;
                    var other=home.offset(-side*4,0,0);
                    partner=mob.level().getEntitiesOfClass(OathholdCitizen.class,mob.getBoundingBox().inflate(13,4,13),
                        q->q.supper!=null && q.supper.dancing() && q.workplace().equals(other))
                        .stream().findFirst().orElse(null);
                }else partner=null;
            }
            if(partner==null || !partner.freeForWork()){
                mob.playStep(0);
                if(approach(Vec3.atBottomCenterOf(home)))mark(90*side);
                return;
            }
            int t=floorMod(now,REEL);
            var step=step(side,t);
            Vec3 goal=Vec3.atBottomCenterOf(home).add(step.x-2*side,0,step.z);
            var delta=goal.subtract(mob.position());
            double distance=delta.horizontalDistance();
            if(abs(delta.y)>.22 || distance>2.1){
                mob.playStep(0);
                if(mob.getNavigation().isDone() || mob.tickCount%17==0)
                    mob.getNavigation().moveTo(goal.x,goal.y,goal.z,.62);
                return;
            }
            mob.getNavigation().stop();
            mob.setXxa(0);
            mob.setZza(0);
            double speed=distance>.191?.191/distance:1;
            mob.move(MoverType.SELF,new Vec3(delta.x*speed,0,delta.z*speed));
            mark(step.yaw);
            mob.playStep(side);
        }

        private boolean approach(Vec3 there){
            double distance=hypot(mob.getX()-there.x,mob.getZ()-there.z);
            if(abs(mob.getY()-there.y)<.21 && distance<.155){
                mob.getNavigation().stop();
                return true;
            }
            if(distance<1.768 && abs(mob.getY()-there.y)<.771){
                mob.getNavigation().stop();
                mob.getMoveControl().setWantedPosition(there.x,there.y,there.z,.334);
            }else if(mob.getNavigation().isDone() || mob.tickCount%38==0)
                mob.getNavigation().moveTo(there.x,there.y,there.z,.45);
            return false;
        }

        @Override public void tick(){
            var q=mob.supper;
            if(q==null)return;
            long now=mob.level().getGameTime();
            int s=q.side;
            var home=mob.workplace();
            if(q.dancing()){
                dance(home,now,s);
                return;
            }
            long local=now+q.place*127+s*83;
            int t=floorMod(local,664);
            boolean food=floorMod(floorDiv(local,664)+q.place+s,3)!=0;
            var origin=Vec3.atBottomCenterOf(home);
            if(t>=536){
                mob.walkAbout(0);
                if(approach(origin))mark(90*s);
                return;
            }
            if(approach(origin.add(1.241*s,.5,0))){
                mark(-90*s);
                var action=t<518?(food?BREAK:SIP):RISE;
                if(act(mob.walkAbout())!=action)
                    mob.walkAbout(cue(now,action,food?Lane.Use.BAKERS:Lane.Use.TACKLE,0,false));
            }else mob.walkAbout(0);
        }
        @Override public void stop(){
            mob.walkAbout(0);
            mob.playStep(0);
            mob.getNavigation().stop();
        }
    }
}
