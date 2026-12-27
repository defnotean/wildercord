package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Enamel.glow;

/** A four-sided signal, notched drums and shutters. The amber
 * flashes break into a single green one each turn. */
final class GlassSignal {
    private GlassSignal(){}
    static void rotate(FairPaint d,double t,boolean close,boolean night){
        double a=t*(PI/211);
        int n=close?32:16;
        d.push(0,0,0).yaw(a);
        turn(d,n,STEEL,-6.58,2.66,-6.28,3.74,-5.69,3.74,-4.934,1.38,-4.594,1.41);
        turn(d,n,RUSSET,4.611,1.525,5.314,2.096,6.12,1.235,7.518,1.251);
        oval(d,night?CANDLE:GOLD,0,0,0,2.081,3.7,2.081,10);
        for(int j:BOTH){
            double h=4.8*j;
            turn(d,n,DEEP,h-.34,1.132,h-.282,4.758,h+.23,4.755,h+.323,1.237);
            rim(d,h,4.884,.688,.054,TEAL,n);
            rim(d,h+.28,4.962,.127,.076,GOLD,n);
            rim(d,h-.28,4.962,.127,.076,GOLD,n);
            int teeth=close?32:16;
            for(int i=0;i<teeth;i++){
                d.push(0,h,0).yaw(2*PI*i/teeth);
                d.box(0,0,4.961,i%4==0?.562:.183,.368,.254,i%4==0?GOLD:SEA);
                d.pop();
            }
        }
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            boolean sea=i==3;
            int dye=sea?0x27cead:0xff8d21;
            int light=sea?0xb4ffe2:0xfff6b1;
            for(int j:BOTH){
                d.box(j*2.87,0,2.89,.36,9.46,.384,GOLD);
                d.box(j*2.89,0,3.014,.494,1.13,.455,OXIDE);
                if(close){
                    d.box(j*2.891,0,3.287,.36,.51,.372,light);
                    d.box(j*2.891,0,3.506,.221,.314,.12,dye);
                }
                rod(d,OXIDE,.253,j*2.73,4.294,2.95,j*1.408,2.937,3.63);
                rod(d,OXIDE,.253,j*2.73,-4.294,2.95,j*1.408,-2.937,3.63);
            }
            d.push(0,0,3.686).scale(1,1.48,1).tip(PI/2);
            int m=close?18:12;
            turn(d,m,STEEL,-.674,0,-.561,2.461,-.25,2.552,.061,2.533);
            rim(d,.119,2.65,.476,.115,GOLD,m);
            glow(d);
            turn(d,m,dye,.117,2.46,.464,2.018,.713,1.26,.784,0);
            turn(d,m,light,.713,1.26,.981,.713,1.049,0);
            d.stallLight(night);
            rim(d,.472,2.068,.166,.048,OXIDE,m);
            rim(d,.74,1.28,.164,.057,GOLD,m);
            if(close){
                rim(d,.611,1.753,.125,.023,light,m);
                rim(d,.898,.906,.103,.025,light,m);
            }
            d.pop();
            d.push(0,0,4.752).lean(-a*1.8);
            PilotGlass.star(d,1.162,sea?TEAL:RUSSET);
            d.pop();
            // The shutter over each colour is hinged at the rim.
            double u=.535+.408*sin(t*.067+1.683*i);
            for(int j:BOTH){
                d.push(0,4.374*j,3.62).tip(-j*u);
                d.box(0,-j*.619,0,3.451,1.24,.282,TEAL);
                d.box(0,-j*1.286,.035,2.513,.292,.29,GOLD);
                d.box(0,0,0,5.14,.168,.489,RUSSET);
                d.pop();
            }
            d.pop();
        }
        d.pop();
    }
}
