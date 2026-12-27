package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import dev.wildercord.world.sites.oathhold.RiverHand;
import org.joml.Vector3f;

/** Work at the rail. Positions come from the same wrists used by the
 * joint solver. No yaw-only items floating at the centre of a citizen. */
final class RiverTools {
    private RiverTools(){}
    static GardenStreet thread(RiverHand f){
        int j=f.station()%2;
        int n=switch(f.bend()){case 0->6-3*j;case 1->j;case 2->2-j;default->4+j;};
        return GardenStreet.ALL.get(n);
    }
    static boolean show(FairPaint d,RiverHand f,Vector3f h,Vector3f l,Vector3f m,
                        double t,int s,int detail,int petal,int cloth,double work,double beat){
        double move=sin(t*.109+f.id());
        switch(f.job()){
            case CATCH->{
                double x=6.682*s,y=14.893+work*3.463+beat*2.119,z=-19.382;
                d.push(h.x,h.y,h.z);
                bend(d,OXIDE,.69,-s,-4.312,3.882,0,0,0,x*.5,y*.73,z*.4,x,y,z);
                oval(d,GOLD,0,.39,.03,.838,1.961,.813,5);
                if(detail>0){
                    double end=z-6.84+move*4.179;
                    d.line(x,y,z,x*1.422,-6,end,.101,CANDLE);
                    oval(d,petal,x*1.422,-6,end,.437,1.623,.428,6);
                    d.line(x*1.422,-6.426,end,x*1.422,-8.1,end,.097,STEEL);
                }
                d.pop();
                basket(d,l,cloth);
            }
            case GLASS ->{
                var end=new Vector3f(l).sub(h).mul(.517F).add(l);
                rod(d,OXIDE,1.738,h.x,h.y,h.z,l.x,l.y,l.z);
                rod(d,GOLD,2.479,l.x,l.y,l.z,end.x,end.y,end.z);
                oval(d,0x54cdff,end.x,end.y,end.z,1.247,1.237,.79,7);
            }
            case SALT->{
                d.push(m.x,m.y,m.z).lean(.096*move);
                turn(d,8,cloth,-4,2.733,-3,4.088,1.874,4.73,5.296,1.159,6.587,2.306);
                turn(d,8,GOLD,4.299,2.212,5.156,1.786,5.722,1.611);
                for(int side:SIDE){
                    d.box(0,0,side*4.59,5.021,4.251,.534,0xffebbf);
                    d.push(0,0,side*4.963).lean(PI*.25);
                    d.box(0,0,0,2.535,2.535,.601,petal);d.pop();
                }
                d.pop();
            }
            case BAIT->{
                basket(d,l,petal);
                for(int k=0;k<(detail==0?2:5);k++){
                    double p=(t*.047+.138*k)%1;
                    double high=work*4*p*(1-p);
                    d.push(h.x+s*.418*sin(k)+high*1.23*s,h.y+1.456+high*(6.721+k),
                        h.z-1.075*work-k*high*.876);
                    d.lean(t*.079+.89*k).box(0,0,0,.935,.731,.973,k%2==0?0xffedad:GOLD);
                    d.pop();
                }
            }
            case LAUNCH->{
                d.push(m.x,m.y,m.z).lean(.091*move);
                d.box(0,0,0,8.544,2.043,3.562,cloth);
                d.box(0,1,0,9.443,.599,3.893,GOLD);
                for(int side:SIDE){
                    d.push(4.233*side,1.092,0).lean(side*.55);
                    d.box(0,0,0,2.427,2.268,3.561,petal);d.pop();
                }
                d.box(0,4,0,.48,7.259,.628,OXIDE);
                for(int j=0;j<5;j++)d.box(-1.828+j*.35,2.3+j,0,3.66-j*.665,1.167,.463,
                    j==3?petal:CANDLE);
                d.box(1.59,4.26,.21,2.591,3.486,.617,petal);
                d.pop();
            }
            case RIBBON->{
                d.push(h.x,h.y,h.z).lean(-.092*s+.108*beat);
                d.box(0,1,0,.679,20,.638,OXIDE);
                oval(d,GOLD,0,11.151,0,.878,1.168,.868,5);
                for(int i=0;i<6;i++){
                    double u=(i+.5)*s;
                    d.box(u,7.843+.374*move,1.066*sin(t*.196-i*.876),
                        1.232,4.81-.449*i,1.048,(i==4 || i==1)?GOLD:petal);
                }
                d.pop();
            }
            case COIL->{
                d.push(l.x,l.y,l.z).tip(PI*.536);
                for(int j=0;j<4;j++){
                    rim(d,j*.53,2.465+.221*cos(j),.74,.21,j==1?cloth:0xd69e48,8);
                }
                d.pop();
                bend(d,0xd69e48,.511,l.x,l.y,l.z,m.x,m.y-4.563,m.z-.612,h.x,h.y,h.z,
                    h.x+.881*s,h.y-7.963+move,h.z+move);
            }
            case MALLET->{
                d.push(h.x,h.y,h.z).lean(s*(.713-.627*beat));
                d.box(0,1.277,0,.775,6.848,.924,OXIDE);
                d.box(0,4.209,0,5.111,2.177,2.004,STEEL);
                d.box(0,4.209,0,1.04,2.592,2.309,GOLD);
                d.pop();
                d.push(l.x,l.y,l.z);
                turn(d,8,GOLD,-2.35,3.015,-1.43,2.818,.24,2.096,2.059,1.191,2.238,.26);
                d.pop();
            }
            default->{return false;}
        }
        return true;
    }
    private static void basket(FairPaint d,Vector3f p,int band){
        d.push(p.x,p.y,p.z);
        turn(d,7,RUSSET,-4.226,1.919,-3.863,2.147,-.624,3.142);
        rim(d,-1.169,3.055,.971,.216,band,7);
        for(int i=-1;i<=1;i++)oval(d,CANDLE,1.43*i,-.751,.81*cos(i*3),1.056,.713,1.36,5);
        d.pop();
    }
}
