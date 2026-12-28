package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.MoonScale;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The bead at the nose leads. The spine curves into the stroke,
 * then the tail goes past straight while the big fins fold. */
final class MoonCarp {
    private MoonCarp(){}
    private static final int PEARL=0xeaffff,ICE=0x56edff,AMBER=0xff6935,PLUMAGE=0x7138c5;
    private static final int[] BASE={PEARL,0xff4823,0x201443,0xc8335a,0xff9d15};
    private static final int[] PAINT={ICE,0xffb524,0xee471a,0xf582ce,0x932b13};
    // Sections from the peduncle to the mouth.
    private static final double[] Z={-.447,-.354,-.235,-.118,0,.105,.202,.284,.35,.383};
    private static final double[] W={.017,.053,.086,.114,.126,.133,.115,.089,.05,.015};
    private static final double[] H={.044,.076,.105,.142,.154,.153,.136,.096,.056,.016};
    static void swim(FairPaint d,int s,int i,double t,int k){
        Vec3 p=MoonScale.fish(s,i,t);
        Vec3 v=MoonScale.fish(s,i,t+1.5).subtract(MoonScale.fish(s,i,t-1.5));
        d.push(p.x,p.y,p.z).yaw(atan2(v.x,v.z)).tip(-.87*atan2(v.y,hypot(v.x,v.z)));
        d.scale(i==0?1.43:1.032-(i-1)*.094);
        model(d,s,i,t,k,0,false);
        d.pop();
    }
    private static double bendAt(double k,double q){return .189*k*k*sin(q-2.845*k);}
    private static double riseAt(double k,double q){return .068*k*k*cos(.58*q-2*k);}
    static void model(FairPaint d,int s,int i,double t,int k,int marks,boolean crown){
        double q=t*(i==0?.281:.33)+i*2.346;
        int shell=BASE[i],paint=i==0 && s>0?0xff8eac:PAINT[i],lip=i==0?GOLD:i==2?CORAL:LIGHT;
        int n=k>=2?12:8;
        glow(d);
        d.preserveFaces();
        d.push(0,0,0).lean(.174*sin(q*.52));
        var a=new Vector3f[n];
        var b=new Vector3f[n];
        for(int j=0;j<Z.length;j++){
            double flex=max(0,-Z[j]/.447),x=bendAt(flex,q),y=riseAt(flex,q);
            for(int r=0;r<n;r++){
                double angle=2*PI*r/n;
                b[r]=d.pos(x+W[j]*cos(angle),y+H[j]*sin(angle),Z[j]);
            }
            if(j>0)for(int r=0;r<n;r++){
                int next=(r+1)%n;
                double sun=sin(2*PI*(r+.5)/n);
                boolean spot=(j==5 && sun>.25 || j==7 && sun>.6 || j==3 && sun<.76 && sun>-.5);
                int ink=spot?paint:sun<-.48?SILK:shell;
                int tone=tone(ink,(int)(211+39*sun));
                if(j==9)tone=lip;
                if(j==4 && crown && sun>0)tone=GOLD;
                d.panel(a[r],a[next],b[next],b[r],tone);
            }
            var temp=b;b=a;a=temp;
        }
        double tx=bendAt(1,q),ty=riseAt(1,q);
        d.push(tx,ty,-.418).yaw(-.691*sin(q-3.086)).tip(.209*cos(.387*q));
        for(int dir:SIDE){
            double sweep=sin(q-3.721+dir*.23);
            shard(d,paint,lip,0,0,0,.116*sweep,dir*.185+.078*cos(q-4),-.301,.136,.049,k>=2);
            if(i==0){
                double px=.085*sweep,py=dir*.147+.051*cos(q-4);
                bend(d,PEARL,.022,0,0,0,px,py,-.213,px+.144*cos(q-2.4),py+dir*.094,-.406,
                    -.135*sin(q-1),py-.051*cos(q)+dir*.084,-.559);
            }
        }
        d.pop();
        for(int dir:SIDE){
            double beat=sin(q-.41);
            d.push(dir*.119,-.028,.089).lean(dir*(.244+.491*beat));
            shard(d,paint,lip,0,0,0,dir*(.182+.059*beat),.016,-.226+.042*beat,.114,.029,k==2);
            d.pop();
            d.box(dir*.093,.033,.265,.032,.063,.066,lip);
            d.box(dir*.109,.04,.265,.018,.041,.047,LEAD);
            if(k>0){
                d.box(dir*.119,.055,.278,.012,.017,.018,PEARL);
                bend(d,lip,.011,dir*.043,-.022,.352,dir*.113,-.026,.364,
                    dir*.16,-.057+.021*beat,.321);
                if(i==0)for(int b1=0;b1<marks;b1++){
                    double z=.114-.064*b1;
                    d.push(dir*(.112-.007*b1),.071,z).lean(dir*-.43).tip(.785);
                    d.box(0,0,0,.026,.042,.042,GOLD);
                    d.pop();
                }
            }
        }
        d.box(0,-.009,.372,.045,.031,.019,AMBER);
        shard(d,paint,lip,.01,.105,.048,.01,.245,-.138,.166,.051,k>=2);
        if(crown){
            d.push(0,.124,.181).tip(.31);
            turn(d,8,GOLD,0,.068,.068,.09,.072,.057);
            for(int e:SIDE)shard(d,LIGHT,GOLD,e*.053,.061,0,e*.091,.134,0,.051,.028,true);
            shard(d,PLUMAGE,LIGHT,0,.068,.081,0,.154,.096,.043,.016,true);
            d.pop();
        }
        d.pop();
    }
}
