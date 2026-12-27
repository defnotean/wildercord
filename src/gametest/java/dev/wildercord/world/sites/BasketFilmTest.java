package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static java.lang.Math.*;

/** Each cat at its own window. Start on a known part of the trip by
 * waiting for the actual server clock, then follow it one tick at a time. */
public final class BasketFilmTest extends BasketWalkTest {
    @Override protected int fieldOfView(){return 53;}
    private void follow(long now,double u,double y,double v,double tx,double ty,double tz){
        var f=lane.facing();
        int x=f.getStepX(),z=f.getStepZ();
        angle(now,lane.x()+x*v+z*u,y,lane.z()+z*v-x*u,
            lane.x()+x*tz+z*tx,ty,lane.z()+z*tz-x*tx);
    }
    static final int[] LENGTH={145,106,117,106,125,114,159,122};
    static final int[] BEGIN={3,48,83,184,0,216,4,106};
    @Override protected void record(){
        for(var a:CatInTheBasket.ALL){
            open(a);
            int k=a.ordinal(),h=lane.hand();
            watch("roof",.143,3.634,12.356,0,6.786,5.944);
            watch("follow",0,4.921,7.813,0,4.428,4);
            waitAt(a,BEGIN[k]);
            roll("whisker"+k,LENGTH[k],(i,t)->{
                var ride=a.ride(t);
                double f=(double)i/(LENGTH[k]-1),s=sin(PI*f),u=ride.along(),v=ride.lift()+.68;
                switch(k){
                    case 0->follow(t,.47*h*s,3.04+1.718*s,12.213-5.441*f,.67*u,v*.786+.961,3.79);
                    case 1->follow(t,(.259+f*.699)*h,4.992-1.322*f,7.41-.671*f,u,v,4);
                    case 2->follow(t,(.42+s*.83)*h,3.437+.34*s,8.239-2.114*f,.814*u,v,4);
                    case 3->follow(t,(1.49-1.832*f)*h,3.056+.477*s,6.461+.812*f,u,v,4);
                    case 4->follow(t,u*.621-.378*h,5.971-.477*f,6.133+.634*s,u,v,4);
                    case 5->follow(t,(.251+.989*s)*h,2.796+2.725*f,7.514+.86*s,.859*u,v,4);
                    case 6->follow(t,u*.46,4.492-1.241*f,7.417-.968*f,u,v-.14,4);
                    default->follow(t,(.973-.842*f)*h,3.41-.679*s,6.304+5.977*f,
                        u*(1-f),v+(1.002+.681*f)*f,4-4*f);
                }
            });
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
