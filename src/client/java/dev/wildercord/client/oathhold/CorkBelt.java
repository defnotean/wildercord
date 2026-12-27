package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import org.joml.Vector3f;


/** A floating belt for each throw. After a catch it hangs on the
 * south post of that particular slip and stays there for its angler. */
final class CorkBelt {
    private CorkBelt(){}
    static final int ORANGE=0xff601a;
    static double phase(long mark,int i,double t){
        return mark<0 || (mark&3)!=i?1:clamp((t-(mark>>2))/28.,0.,1.);
    }
    static net.minecraft.world.phys.Vec3 position(int i,double t,double f){
        var p=Lifeline.cork(i,t);
        double u=f*f*(3-2*f);
        return p.lerp(new net.minecraft.world.phys.Vec3(920.116,3.186,Lifeline.station(i)+4.501),u)
            .add(0,sin(f*PI)*3.364,0);
    }

    static void show(FairPaint d,int i,double t,double f,boolean hit,boolean near,boolean night){
        double sway=.071*sin(.137*t+i*3);
        int paint=hit?0xffcd2d:f==1?SEA:ORANGE;
        d.push(0,0,0).yaw(PI*.5*f).tip(PI*.5*f+sway*(1-f)).lean(-.081*cos(t*.081+i)*(1-f));
        d.scale((1-.611*f)*(hit?1.651+.125*sin(.47*t):1.63));
        d.yaw(PI*(f+f*f*2)+sin(t*.024+i)*.317*(1-f));
        Kingfisher.belt(d,1,near?20:12,paint,hit?CHALK:PEARL);
        d.pop();
        if(f>0){
            if(f<1)for(int k=0;k<12;k++){
                double a=k*2.4;
                double r=.31+1.047*abs(sin(6*a));
                double y=-3.1*abs(sin(f*PI+k))*(1-f);
                d.box(r*cos(a),y,r*sin(a),.09,.211,.09,k%4==0?SKY:CHALK);
            }
            return;
        }
        // A little code flag at the back edge leaves the bull's-eye
        // unobstructed from the pier. Its cut identifies the station.
        d.push(-1.321,.042,0).lean(sway).tip(.11*sin(.072*t+i));
        rod(d,DEEP,.065,0,-.417,0,0,1.772,0);
        oval(d,hit || night?STAR:GOLD,0,1.801,0,.123,.136,.118,6);
        int ink=i==0?CARMINE:i==1?TEAL:0x4a48a7;
        for(int k=0;k<7;k++){
            double h=.815-.092*abs(k-(i==1?3:0));
            if(i==0)h=.638;
            double x=.079*sin(.926*k-.22*t);
            d.box(x,1.226,-.071-k*.126,.103,h,.154,hit?GOLD:k==1 || i==1 && k==2?PEARL:ink);
        }
        d.pop();
        for(int k=0;k<(near?16:8);k++){
            double a=k*2*PI/(near?16:8);
            double r=2.734+.121*sin(t*.119+3*a);
            d.push(0,-.011,0).yaw(a+.03*sin(.037*t));
            d.box(0,.043*sin(.274*t+k),r,.432,.053,.068,hit?STAR:SKY);
            if(hit){
                double height=.21+.433*abs(cos(.173*t-a));
                d.box(0,height*.47,r-.061,.047,height,.074,CHALK);
                d.box(0,height+.11,r-.091,.074,.079,.077,GOLD);
            }
            d.pop();
        }
    }
}
