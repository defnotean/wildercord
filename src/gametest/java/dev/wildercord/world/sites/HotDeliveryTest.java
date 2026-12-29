package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Every exposure advances one real game tick. The second pass follows
 * the iron while it is hot, then catches the courier at the forge. */
public final class HotDeliveryTest extends FourTradesTest {
    private int sent,back;
    private void dolly(GuildLane l,long t,double a,double y,double b,double u,double dy,double v){
        angle(t,l.east(a,b)-.5,y,l.south(a,b)-.5,l.east(u,v)-.5,dy,l.south(u,v)-.5);
    }
    private static double ease(double f){
        double u=clamp(f,0.,1.);
        return .5-.5*cos(PI*u);
    }
    @Override protected void record(){
        var tailors=GuildLane.ALL.get(0);
        prepare(tailors,"first_door");
        time(12195);
        shot(tailors,"entry",10.213,2.645,.133,20,5.211,0);
        roll("cloth",213,(i,t)->{
            double w=ease(i/212.);
            double v=ease((i-61)/151.);
            dolly(tailors,t,9.607+7.667*w,2.629+1.216*v,.134-.219*sin(2*PI*w),
                20.512,4.579+2.497*v,-.177);
        });
        var forge=GuildLane.ALL.get(14);
        prepare(forge,"hot_iron");
        time(12731);
        shot(forge,"bar",15.42,2.833,-2.483,17,2.421,-2.4);
        var smith=BenchHand.get(85);
        check(smith.lane()==forge && smith.job()==BenchHand.Craft.SMITH,"anvil");
        client.waitFor(mc->{
            double q=smith.phase(mc.level.getGameTime());
            return q>61 && q<69;
        },487);
        roll("hammer",269,(i,t)->{
            double w=ease(i/158.);
            double r=ease((i-92)/89.);
            double v=ease((i-133)/74.);
            double s=ease((i-220)/48.);
            dolly(forge,t,15.427+.37*w+2.142*v+1.06*s,2.837-.416*w+.147*v+.152*s,
                -2.512+.449*w+1.828*r+.342*s,17+.776*v+.696*s,2.249+.152*w,-2.412+.41*r);
            if(smith.holding(t,true)==smith.holding(t-1,true))return;
            var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(
                forge.x(17,-2),170,forge.z(17,-2),forge.x(17,-2)+1,172,forge.z(17,-2)+1).inflate(2.5));
            var a=people.stream().filter(e->e.atBench()==smith).findFirst().orElseThrow();
            var b=people.stream().filter(e->e.atBench()==smith.colleague(t)).findFirst().orElseThrow();
            check(smith.together(a,t) && b.atBench().together(b,t),"out of reach "+a.position()+" "+b.position());
            check(smith.holding(t,true)!=b.atBench().holding(t,true),"case count");
            if(smith.holding(t,true))sent++;else back++;
            System.out.println("BENCH handover frame "+i+" smith "+smith.holding(t,true)+" gap "+a.distanceTo(b));
        });
        check(sent==1 && back==1,"one sample handed over and returned");
    }
}
