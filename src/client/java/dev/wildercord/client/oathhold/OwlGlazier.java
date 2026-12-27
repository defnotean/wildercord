package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import dev.wildercord.world.sites.oathhold.GlassRoad;

/** The great owl. Each flight feather is a separate cut, pinned to
 * the gold elbow above it. The inner coverts lag the primaries. */
final class OwlGlazier {
    private OwlGlazier(){}
    private static final int BLUE=0x285cca,NIGHT=0x161a47,VIOLET=0xc344ff;
    // Quill root and tip on the unfolded wing.
    private static final double[][] FAN={
        {8.9,4.4,15.8,7.54},{9,4.2,15.64,5.77},{8.8,4.1,15.08,4.2},
        {8.5,3.81,14.23,2.8},{8,3.56,13.15,1.29},{7.49,3.1,12.01,.02},
        {6.77,2.48,10.66,-.92},{5.98,2.01,9.15,-1.53},{4.98,1.53,7.52,-1.86},
        {3.92,1.2,5.82,-2.02},{2.64,.6,4.1,-1.89},{1.8,.99,2.64,-1.57}
    };
    private static final int[] GLASS={BLUE,PLUM,0x6939e8,PLUM,VIOLET,0xaa32dd,VIOLET,0x9742fb,PLUM,0x623fff,BLUE,0x2658ae};

    static void bird(FairPaint d,double t,boolean fine,int lamps){
        int n=Integer.bitCount(lamps);
        double lift=sin(t*.041),blink=span(t%103,0,2.6,4,6.9);
        d.push(0,18.4,0);
        for(int s:SIDE){
            d.push(1.52*s,1.27,-.458).yaw(s*(.112+.064*sin(t*.047))).lean(s*(.051*lift+.007*n));
            wing(d,s,t,fine,lamps);
            d.pop();
        }
        d.push(0,-.022,0).scale(1,1+.018*sin(t*.15),1);
        oval(d,NIGHT,0,.84,0,2.72,3.446,2.238,fine?16:9);
        for(int k=0;k<(fine?11:7);k++){
            d.push(0,0,0).yaw(k*2*PI/(fine?11:7));
            shard(d,k%2==0?BLUE:INDIGO,BRASS,0,1.45,1.91,0,-2.14,1.44,1.636,1.074,fine);
            if(fine)shard(d,k%2==0?SKY:NIGHT,HONEY,0,2.55,1.54,0,-.38,2.41,1.568,.85,true);
            d.pop();
        }
        for(int s:SIDE){
            shard(d,BLUE,HONEY,0,2.41,2.13,1.93*s,.55,1.902,.994,.847,fine);
            shard(d,SKY,HONEY,0,2.51,2.26,1.17*s,.113,2.365,.871,.672,fine);
        }
        shard(d,0x3472ff,HONEY,0,2.55,2.366,0,-.566,2.495,1.48,.74,true);
        stone(d,JADE,0,1.64,2.84,.91,.92);
        d.pop();
        for(int s:SIDE){
            d.push(s*1.19,-2.205,1.02).yaw(s*.174);
            oval(d,RIM,0,.328,0,.807,.724,.761,7);
            for(int i=-1;i<=1;i++){
                double x=i*.545;
                oval(d,HONEY,x,.267,.646,.337,.444,.908,6);
                shard(d,GOLD,RIM,x,.396,1.197,x*1.103,-.627,1.394,.548,.767,fine);
            }
            d.pop();
        }
        d.push(0,4.56,.215).yaw(.314*sin(t*.023)+.16*sin(t*.013)).lean(.082*lift).tip(.285+.096*sin(t*.076));
        oval(d,INDIGO,0,0,0,2.96,2.606,2.579,fine?16:9);
        for(int s:SIDE){
            d.push(1.20*s,.045,1.593).yaw(s*.192);
            oval(d,RIM,0,0,.07,1.66,1.93,.78,10);
            for(int k=0;k<(fine?16:9);k++){
                d.push(0,0,.681).lean(k*2*PI/(fine?16:9));
                shard(d,k%3==1?LIGHT:HONEY,RIM,0,.33,.1,0,k%2==1?1.9:1.692,.006,fine?.82:1.25,.606,false);
                d.pop();
            }
            d.push(0,.153,1.075).scale(1,1-.95*blink,1);
            oval(d,LEAD,0,0,0,.903,.922,.434,12);
            oval(d,0xff890e,0,0,.223,.726,.777,.306,10);
            oval(d,HONEY,0,-.036,.355,.589,.638,.266,9);
            oval(d,0x100c20,-.047*s,.043,.566,.407,.496,.227,9);
            d.box(-.211,.23,.727,.229,.226,.144,0xfffdee);
            d.box(.237,-.11,.759,.106,.12,.091,LIGHT);
            d.pop();
            for(int j=0;j<3;j++){
                double y=1.01+j*.387;
                shard(d,j==0?BRASS:HONEY,RIM,-1.08*s,.616,.95,(2.4-.238*j)*s,y+.857,.22-j*.144,.766,.766,fine);
            }
            d.pop();
            shard(d,BLUE,BRASS,.406*s,1.16,2.055,s*3.45,3.066,.177,1.428,1.364,fine);
            shard(d,HONEY,RIM,.33*s,1.16,2.297,s*3.266,3.176,.647,.572,.608,fine);
            shard(d,BLUE,BRASS,.201*s,.622,2.59,s*2.009,2.239,1.42,.956,.828,fine);
        }
        shard(d,NIGHT,BRASS,0,.425,2.723,0,2.716,.36,1.375,.879,fine);
        shard(d,HONEY,RIM,0,.51,2.878,0,-1.43,3.188,.991,1.076,true);
        stone(d,SKY,0,1.079,2.848,.582,.582);
        d.pop();
        d.pop();
    }

    private static void wing(FairPaint d,int s,double t,boolean fine,int lamps){
        for(int i=0;i<FAN.length;i++){
            var a=FAN[i];
            double u=a[0]*s,v=a[1],x=a[2]*s,y=a[3]+.175*sin(t*.088+i*.617);
            double z=.24-i*.06;
            int c=i<8 && (lamps&(1<<i))!=0?GlassRoad.ROUTES.get(i).colour:GLASS[i];
            shard(d,c,BRASS,u,v,z,x,y,z-.569,2.808,.828,fine);
            if(fine)shard(d,i%2==1?PLUM:BLUE,HONEY,u,v,z+.155,.25*u+.71*x,.26*v+.74*y,z-.019,1.884,.661,true);
        }
        for(int i=0;i<9;i++){
            var a=FAN[i+3];
            double x=a[0]*s,y=a[1],u=a[2]*s,v=a[3];
            shard(d,i%2==1?0x108ddd:JADE,LEAD,x,y+.2,.61,.264*x+.721*u,.27*y+.699*v,.177,1.987,.829,fine);
        }
        shard(d,JADE,LEAD,8*s,4,.564,s*13.14,6.345,.4,1.995,.781,fine);
        shard(d,SKY,HONEY,8*s,4,.566,12.932*s,4.611,.554,1.778,.65,fine);
        bend(d,BRASS,.41,0,0,.708,4*s,1.31,.819,9*s,5.18,.794,15.593*s,7.623,-.104);
        bend(d,LIGHT,.128,0,.212,.889,4*s,1.592,1.02,9*s,5.36,.978,15.593*s,7.623,.096);
        for(int k=0;k<5;k++){
            double x=(1.012+k*1.84)*s;
            double y=k<2?abs(x)*.35:1.31+(abs(x)-4)*.792;
            shard(d,k%2==0?BLUE:PLUM,BRASS,x-1.93*s,y-.97,1.015,x+1.48*s,y+.565,1.074,1.552,.495,fine);
            if(fine)stone(d,JADE,x,y,1.172,.438,.438);
        }
        stone(d,PLUM,8.875*s,5.098,1.151,1.294,1.294);
    }
}
