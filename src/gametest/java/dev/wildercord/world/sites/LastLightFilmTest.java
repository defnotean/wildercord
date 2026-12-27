package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.Sounding;
import static java.lang.Math.*;

/** An uninterrupted, tick-locked take of the performance earned by
 * solving the four rooms. The only moving fixture is the spectator. */
public class LastLightFilmTest extends LastPassengerTest {
    private static double smooth(double f){
        double u=clamp(f,0,1);
        return u*u*(3-2*u);
    }

    @Override protected void show(){
        roll("light",476,(frame,tick)->{
            double a=tick-(Sounding.breach(user())>>1);
            double h;
            if(frame<93){
                double r=smooth((a-8)/108);
                double q=frame/93.;
                h=15+29.481*r;
                angle(tick,x-4*q,4.87+17*q*q,z+17.8+12*q,x-3.4*sin(r*PI),h+1,z-6);
            }else if(frame<171){
                double q=(frame-93)/78.;
                angle(tick,x+6.4+16.5*q,36.4+6.4*q,z+31-15*q,x-3+4*q,43.6-q*2,z-4);
            }else if(frame<236){
                double q=(frame-171)/65.;
                double t=smooth((a-134)/166);
                angle(tick,x-29+6*q,45-5*q,z+9+13*q,x-8,44-8.683*sin(PI*t),z-4+5*t);
            }else if(frame<316){
                double q=(frame-236)/80.;
                double t=smooth((a-134)/166);
                h=44.481-8.683*sin(PI*t);
                angle(tick,x+8.4+7*q,h+9.8-4.7*q,z+15.2-4*q,x-4.6*sin(t*PI)+6*q,h+5.93-1.1*q,z+2);
            }else if(frame<384){
                double q=(frame-316)/68.;
                double t=smooth((a-327)/167);
                angle(tick,x-8.4+13*q,22+6*q,z+34,x+6*t,40+34*t,z-2);
            }else{
                double q=(frame-384)/92.;
                double t=smooth((a-327)/167);
                h=44.481+37*t;
                angle(tick,x+15-12*q,h-4.3-11*q,z+28-20*q,x+9*t,h,z+1-4*t);
            }
        });
        client.waitTicks(30);
    }
}
