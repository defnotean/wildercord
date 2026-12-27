package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** An assistant has a clear strip between the two hatches. The stevedores
 * use the outer edges of the raised east pavement. A missed shift rejoins
 * on foot after a conversation, customer or alarm. */
public final class ServingShift extends Goal {
    public record Step(double dx,double dz,float yaw){}
    private final OathholdCitizen actor;
    private final CrewSeat seat;
    ServingShift(OathholdCitizen actor,CrewSeat seat){
        this.actor=actor;
        this.seat=seat;
        setFlags(EnumSet.of(Flag.LOOK,Flag.MOVE));
    }
    public static double phase(CrewSeat r,double t){
        int length=switch(r.job()){
            case COOK->192;
            case GUEST,MATE->256;
            case PORTER->312;
            case BAKER->160;
            case QUAY->528;
            case PUPPETEER->276+7*r.boat();
        };
        // The other end of the oar gets the reply half a beat later.
        return (t+r.boat()*71+(r.job()==CrewSeat.Job.MATE?43:0))*(2*PI/length);
    }
    public static Step step(CrewSeat r,double t){
        var s=r.side();
        double a=phase(r,t),c=cos(a),w=sin(a);
        return switch(r.job()){
            case PORTER, QUAY->{
                boolean pier=r.job()==CrewSeat.Job.QUAY;
                int sign=r.boat()<2?1:-1;
                double travel=pier?10.6:5.1;
                double z=sign*(travel*c+(pier?0:5.1));
                double x=pier?-.26*s*(1-w):s*(.21+.38*w);
                yield new Step(x,z,(float)toDegrees(atan2(s*.15,-sign*w)));
            }
            case COOK->new Step(s*(.512+.308*c),1.298+.334*w,(float)(-s*90-17*s+14*w));
            case GUEST->new Step(s*(.43+.37*c),.59*w,(float)(-s*90-38*w));
            case MATE->new Step(s*(-.08+.10*c),.82*w,(float)(s*90+23*w));
            case PUPPETEER->{
                // Turn from the stage to show the visitor the puppet.
                double turn=min(1,max(0,1.327*w));
                yield new Step(-s*(.32+.67*c),.816*w,(float)(-s*(168-121*turn)+12*c));
            }
            case BAKER->new Step(.03+.17*w,.73*c,(float)(90+29*w));
        };
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        actor.tableDuty(false);
        actor.getNavigation().stop();
    }
    @Override public void tick(){
        var home=Vec3.atBottomCenterOf(actor.workplace());
        var at=step(seat,actor.level().getGameTime());
        var target=home.add(at.dx,0,at.dz);
        var d=target.subtract(actor.position());
        if(abs(d.y)>.46 || home.subtract(actor.position()).horizontalDistanceSqr()>13*13){
            actor.tableDuty(false);
            if(actor.getNavigation().isDone() || actor.tickCount%43==0)
                actor.getNavigation().moveTo(home.x,home.y,home.z,.55);
            return;
        }
        actor.tableDuty(true);
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        var dist=d.horizontalDistance();
        var f=min(1,.142/max(.0001,dist));
        actor.move(MoverType.SELF,new Vec3(d.x*f,0,d.z*f));
        float look=dist>1.13?(float)toDegrees(atan2(-d.x,d.z)):at.yaw;
        var yaw=Mth.rotLerp(.24F,actor.getYRot(),look);
        actor.setYRot(yaw);
        actor.setYBodyRot(yaw);
        actor.setYHeadRot(yaw);
    }
}
