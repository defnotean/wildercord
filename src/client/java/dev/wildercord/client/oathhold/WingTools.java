package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.WingMaker;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

final class WingTools {
    private WingTools(){}
    static boolean wear(FairPaint d,WingMaker f,Vector3f h,Vector3f l,Vector3f m,
                        double t,int s,int detail,double work,double breath,double lift){
        int c=f.job().colour.petal,ink=tone(c,107);
        double p=.266*t+f.id();
        boolean hot=f.job()==WingMaker.Job.TOOL || f.job()==WingMaker.Job.BLADE || f.job()==WingMaker.Job.FILE;
        // Apron and the pins on its left strap.
        d.push(0,13.474+lift,-2.526);
        d.box(0,.547,0,7.52,7.277,.796,hot?OXIDE:ink);
        d.box(0,-3.421,-.126,8.073,2.024,.769,hot?RUSSET:c);
        d.box(0,-2.971,-.642,8.051,.49,.371,hot?GOLD:CANDLE);
        d.box(0,1.395,-.513,5.56,3.144,.368,hot?RUSSET:tone(c,164));
        for(int a:SIDE){
            rod(d,hot?RUSSET:c,1.024,a*2.014,3,-.092,a*3.132,7.847,.119);
            d.box(a*2.36,4.26,-.617,.883,1.217,.318,GOLD);
        }
        if(detail>0){
            d.push(.033,1.836,-.777).lean(.778);
            d.box(0,0,0,1.951,1.96,.213,GOLD);
            d.box(0,0,-.196,1.22,1.219,.212,c);
            d.pop();
        }
        d.pop();
        switch(f.job()){
            case TENDER->{
                d.push(h.x,h.y+.617,h.z).yaw(PI+.581*s+.189*breath);
                d.box(0,0,0,3.774,.842,4.641,OXIDE);
                for(int a:SIDE)rod(d,GOLD,.349,a*.691,.397,0,a*.859,1.831,-.171);
                d.push(0,2.479,-.318).scale(5.99);
                BrassWing.bird(d,tone(c,223),t+f.id()*57,.13+.791*work,false,detail>0?1:0);
                d.pop();d.pop();
                d.push(l.x,l.y,l.z);
                turn(d,7,RUSSET,-3,.84,-2,1.795,.77,1.436,1,1.738);
                d.box(0,.899,0,2.688,.361,2.622,GOLD);
                d.pop();
            }
            case GRAIN->{
                d.push(m.x,m.y,m.z);
                turn(d,9,OXIDE,-2,2.881,-1,4.532,1,4.846,2.412,4.074);
                turn(d,9,BRASS,1.72,4.66,2.597,4.185,2.861,3.712);
                turn(d,9,HONEY,2.75,3.677,3.44,2.646,3.676,.1);
                for(int j=0;j<(detail==0?3:12);j++){
                    double a=j*2.398,r=sqrt(j)*.881;
                    oval(d,j%2==0?CANDLE:GOLD,r*cos(a),3.707-r*.14,r*sin(a),.466,.324,.512,4);
                }
                d.pop();
            }
            case LANTERN->{
                d.push(h.x,h.y,h.z);
                d.box(0,-1.4,0,.684,10.466,.694,OXIDE);
                for(int a:SIDE)rod(d,GOLD,.466,0,3.111,0,1.68*a,4.684,0);
                turn(d,7,BRASS,3.539,1.361,4.427,2.14,4.716,2.106);
                glow(d);
                turn(d,7,CANDLE,4.61,1.932,6.499,1.38,7.841,.071);
                d.pop();
            }
            case NOTE->{
                d.push(m.x,m.y,m.z-.27).lean(-.154*s+.161*work*breath).tip(-.431);
                for(int k=-4;k<=4;k++){
                    double len=6.921-k*.728;
                    d.box(k,2-len/2,0,.877,len,1,k%2==0?BRASS:GOLD);
                    d.box(k,2,.017,.95,.592,1.067,SILK);
                }
                d.box(0,-.637,-.042,9.022,1.42,1.479,ink);
                d.box(0,-.728,-.738,9.083,.326,.437,c);
                d.pop();
            }
            case COIL->{
                int n=detail>0?40:19;
                double x0=h.x,y0=h.y,z0=h.z;
                for(int j=1;j<=n;j++){
                    double u=j/(double)n,q=u*10*PI+p;
                    double r=1.96*sin(u*PI);
                    double x=h.x+(l.x-h.x)*u,y=h.y+(l.y-h.y)*u+r*cos(q),z=h.z+(l.z-h.z)*u+r*sin(q);
                    rod(d,j%3==0?CANDLE:GOLD,.368,x0,y0,z0,x,y,z);
                    x0=x;y0=y;z0=z;
                }
                oval(d,BRASS,h.x,h.y,h.z,1.446,1.816,1.468,6);
            }
            case GLASS->{
                d.push(l.x,l.y,l.z);
                oval(d,ink,0,0,0,2.78,2.911,2.783,7);
                oval(d,JADE,0,.475,-.536,2.48,2.581,2.583,7);
                oval(d,LEAD,.14,.336,-2.584,1.273,1.363,.823,6);
                oval(d,SNOWCAP,.679,.913,-3.106,.464,.464,.446,5);
                d.pop();
                rod(d,OXIDE,.614,h.x,h.y,h.z,l.x,l.y+2.632,l.z);
                oval(d,SKY,l.x,l.y+2.614,l.z,.581,.623,.577,5);
            }
            case BLADE,TOOL,FILE->{
                d.push(l.x,l.y+.586,l.z).yaw(s*.412);
                d.box(s*1.77,0,0,8.123,.623,1.641,STEEL);
                int metal=f.job()==WingMaker.Job.BLADE?GOLD:f.job()==WingMaker.Job.FILE?0xc5d3f2:COPPER;
                for(int j=0;j<4;j++){
                    d.push((2.341+.906*j)*s,.417,-.247).yaw(-s*(.418+.079*j));
                    d.box(0,0,-1.267,.892,.526,4.739-.673*j,metal);
                    d.box(0,.196,-1.404,.342,.243,4.252-.651*j,CANDLE);
                    d.pop();
                }
                d.pop();
                if(f.job()==WingMaker.Job.FILE){
                    d.push(h.x,h.y,h.z).yaw(.881*s);
                    d.box(0,0,0,1.314,.628,9.038,STEEL);
                    for(int j=-3;j<4;j++)d.box(0,.285,j,1.424,.196,.233,ASH);
                    d.pop();
                }else{
                    d.push(h.x,h.y,h.z).lean(-s*(.263+.596*work*sin(p))).tip(-.617+.36*work*cos(p));
                    d.box(0,.67,0,.983,8.137,1.03,RUSSET);
                    d.box(0,4,0,5.743,2.128,2.387,STEEL);
                    d.box(.01,4,0,1.831,2.417,2.594,BRASS);
                    d.box(-s*2.738,4,0,.872,2.734,2.917,ASH);
                    d.pop();
                    if(work>.76 && sin(p)<-.937)
                        glint(d,l.x+4*s,l.y+1.568,l.z-1.146,.827,CANDLE);
                }
            }
            default->{return false;}
        }
        return true;
    }
}
