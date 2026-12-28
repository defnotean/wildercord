package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.FeatherFolk;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import static java.lang.Math.*;

/** One unbroken turn of the spindle and a second trip at eye level
 * with the porter. Both cameras move through the running fair. */
public final class BlueFeathersTest extends FeatherFairTest {
    @Override protected int fieldOfView(){return 63;}
    private double ramp(double frame,double from,double to){
        double u=max(0,min(1,(frame-from)/(to-from)));
        return u*u*(3-2*u);
    }
    @Override protected void record(){
        ready();unfold(320,327);
        roll("fan",331,(j,t)->{
            double a=PI*j/330;
            double climb=ramp(j,69,153)-ramp(j,203,313);
            double turn=ramp(j,0,135),drop=ramp(j,211,330);
            double x=487.917+1.587*sin(a)-1.966*climb;
            double y=2.702+6.86*climb;
            double z=-256+11.405*cos(a)*(.988-.247*sin(a));
            double tx=485.787-4.294*turn+2.183*drop;
            double ty=5.38+4.176*climb-.63*drop;
            angle(t,x,y,z,tx,ty,-256.069+.271*cos(a));
        });
        time(12166);
        var f=FeatherFolk.get(3);
        client.waitFor(mc->f.local(mc.level.getGameTime())<.018,426);
        double[] moved={Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY};
        roll("porter",183,(j,t)->{
            var a=level.getEntitiesOfClass(OathholdCitizen.class,reader().getBoundingBox().inflate(21,15,21),m->m.atFairDesk()==f);
            check(a.size()==1,"Jasper Mile");
            double x=a.getFirst().getX();
            moved[0]=min(x,moved[0]);moved[1]=max(x,moved[1]);
            // Lead with the camera then let the porter catch up at the counter.
            double along=ramp(j,25,116),swing=ramp(j,85,182);
            angle(t,486.282+5.424*along-2.154*swing,2.415+.257*swing,
                -255.253+.224*along,483.563+6.51*along+.337*swing,2.293,-257.916-.42*swing);
        });
        check(moved[1]-moved[0]>6.35,"stack stayed still "+moved[0]+" to "+moved[1]);
        System.out.println("BOOKFAIR crossing "+(moved[1]-moved[0]));
    }
}
