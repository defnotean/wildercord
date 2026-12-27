package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.RiverHand;
import dev.wildercord.world.sites.oathhold.Towline;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static java.lang.Math.*;

/** Ride beside the channel, then hold by the pearl as the animal
 * crosses the corner. One unbroken rising and falling arc per animal.
 * The server advances one tick per exposure. */
public final class LeapingRiverTest extends FourBellsTest {
    @Override protected int fieldOfView(){return 55;}
    private void camera(long stamp,double u,double y,double v,double tx,double ty,double tz){
        var base=here(0,0,0);
        int x0=RiverHand.x(bend,1,0),x1=RiverHand.x(bend,0,1);
        int z0=RiverHand.z(bend,1,0),z1=RiverHand.z(bend,0,1);
        angle(stamp,base.getX()+x0*u+x1*v,y,base.getZ()+z0*u+z1*v,
            base.getX()+x0*tx+x1*tz,ty,base.getZ()+z0*tx+z1*tz);
    }
    private double phase(long t){
        return (t+91*bend)*PI*2/(403+41*bend);
    }
    private double along(long t){return 42.14*sin(phase(t));}
    private void bend(int k){
        street(k);
        if(k==3)time(22920);
        stand("pier",39.823,3.197,36.501,22,3.343,28);
        int length=403+k*41;
        client.waitFor(mc->{
            long clock=mc.level.getGameTime();
            double q=along(clock+74);
            return abs(q)<.96;
        },length);
        roll("river"+k,162,(i,t)->{
            double f=i/161.;
            double u=along(t),w=cos(phase(t));
            var current=Towline.point(u,1.504*w+.417*sin(t*.068));
            double h=max(0,1-pow(u/(17.736-.682*k),2));
            double ripple=u*signum(w);
            double hop=max(0,1-pow((ripple-27.8)/8.57,2));
            double s=abs(u),r=1-max(0,min(1,(s-15)/28));
            double side=u<0?-1:1;
            double a=(k==0 || k==3?13.12:10.618)+2.634*sin(PI*f);
            double margin=side*(1-r)*(s-12)*.993;
            double x=26+a+min(0,margin),z=26+a-max(0,margin);
            double y=(k%2==0?5.199:4.574)+(k==0?-2.128:f*2.697)*sin(f*PI);
            double level=1.438+h*h*(4.876+.33*k)+1.174*hop*hop;
            // Keep the viewer on the water side of the lanterns.
            if(s>15){
                double sweep=1-r*r;
                if(side<0)z+=(37.08-z)*sweep;
                else x+=(37.08-x)*sweep;
            }
            camera(t,x,y,z,current.x(),level,current.z());
        });
    }
    @Override protected void record(){
        for(int k=0;k<4;k++)bend(k);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
