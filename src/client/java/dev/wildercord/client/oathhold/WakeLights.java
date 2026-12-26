package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Daybreak;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Polychrome glass over a cut gold-leaf wave. The lanterns sit on
 * real stone shelves. Each folded boat throws a different silhouette. */
final class WakeLights {
    private WakeLights(){}
    private static final int[] BOTH={-1,1};
    private static final int[] WATER={0x214a84,0x2367ae,0x327fbb,0x1865a1};
    private static final int[] PAINT={0xe56229,0xd0974b,0xf3bb44,0xe59033,0xd67042,0xee8a29,0xdb9d3a};
    private static final int EVENING=0x142654,MILK=0xfff4c9;
    static void show(FairPaint d,double t,int pages,boolean near){
        d.push(0,0,-6.468);
        glass(d,near);
        d.pop();
        for(int i=-3;i<=3;i++){
            d.push(i*2,4.006,-5.014);
            votive(d,i,t,i!=0 || (pages&Daybreak.WAKE)!=0,near);
            d.pop();
        }
    }
    private static void flight(FairPaint d,double x,double y,double r,double angle){
        d.push(x,y,.164).lean(angle).scale(r);
        for(int s:BOTH){
            d.panel(d.pos(0,-.156,0),d.pos(s*.4,.164,0),d.pos(s*.32,.312,0),d.pos(0,.078,0),MILK);
            d.panel(d.pos(s*.4,.164,0),d.pos(s,.271,0),d.pos(s,.305,0),d.pos(s*.32,.312,0),WAX);
        }
        d.pop();
    }
    private static void glass(FairPaint d,boolean near){
        d.box(0,6.273,.018,15,4.478,.049,EVENING);
        for(int i=-7;i<=7;i++){
            d.box(i,7.714,.046,.95,1.316,.031,i%2==0?0x1a3064:0x253873);
            d.box(i,6.479,.046,.951,1.092,.034,i%3==0?BLUE:0x1e4082);
            d.box(i,5.287,.045,.958,1.174,.035,0x1d428a);
            if(near)for(int j=0;j<5;j++){
                double h=7.531+cos(i*61+j*11.9)*.737;
                double r=.039+.034*cos(i*5+j*13);
                d.box(i+.18*(j-2),h,.092,r,r,.038,j%2==0?GOLD:SILVER);
            }
        }
        // The sun is hidden by successive ridges of blue, teal and foam.
        d.push(0,5.791,.099);
        for(int i=-8;i<=8;i++){
            d.push(0,0,0).lean(i*.167);
            double h=i%2==0?2.47:2.066;
            d.box(0,h*.711,0,.049,h*.531,.018,i%2==0?GOLD:ASH);
            if(i%2==0)d.box(0,h-.052,.01,.106,.178,.022,MILK);
            d.pop();
        }
        d.tip(PI/2);
        turn(d,36,GOLD,.017,1.432,.034,1.432,.041,.067,.041,0);
        turn(d,36,CANDLE,.045,1.36,.046,0);
        d.pop();
        for(int j=0;j<4;j++){
            double y=0;
            for(int i=-60;i<60;i++){
                double x=i*.126;
                double v=6.36-.331*j+.178*sin(x*1.971+j)+.162*cos(x*1.72+j*.73)
                    +.455*pow(cos(x*.763+j*.61),10)-.934*exp(-x*x*.279);
                if(i>-60){
                    double z=.192+j*.043;
                    d.panel(d.pos(x-.126,4.439,z),d.pos(x,4.439,z),d.pos(x,v,z),d.pos(x-.126,y,z),WATER[j]);
                    d.line(x-.126,y,z+.012,x,v,z+.012,.027,j==3?MILK:j==0?0xd8b481:0xa5d2fa);
                }
                y=v;
            }
        }
        flight(d,-4.431,7.423,.619,-.4);flight(d,-3.328,7.852,.375,.21);
        flight(d,4.024,7.313,.495,.347);flight(d,5.002,7.952,.327,-.068);
        for(int s:BOTH){
            d.box(9*s,5.956,.976,.957,3.878,.064,EVENING);
            d.box(9*s,5.956,1.052,.055,3.63,.038,GOLD);
            for(int i=0;i<6;i++)for(int u:BOTH){
                double y=4.48+i*.539;
                d.line(9*s,y,1.076,9*s+.341*u,y+.45,1.076,.054,WAX);
            }
        }
        for(int i=-3;i<=3;i++){
            d.box(2*i,6.248,.358,.043,4.361,.079,OXIDE);
            d.box(2*i+.019,6.248,.401,.021,4.356,.021,GOLD);
            if(near)for(int s:BOTH)d.line(2*i,7.652,.411,2*i+s*.296,8.376,.411,.033,COPPER);
        }
        for(double h:new double[]{4.331,8.389})d.box(0,h,.42,14.971,.086,.078,GOLD);
    }

    private static void votive(FairPaint d,int i,double t,boolean burning,boolean close){
        int color=PAINT[i+3];
        int n=close?14:8;
        turn(d,n,OXIDE,-.019,.335,.046,.325,.066,.215,.213,.19,.24,.284);
        rim(d,.206,.264,.06,.025,GOLD,n);
        turn(d,n,COPPER,.22,.321,.28,.23,.28,0);
        for(int k:BOTH){
            d.box(.369*k,.572,-.187,.061,.953,.086,STEEL);
            d.box(.369*k,.566,-.154,.023,.793,.043,GOLD);
        }
        d.box(0,.417,0,.197,.286,.179,MILK);
        if(burning){
            double v=sin(t*.42+i*37)*.048;
            d.push(0,.557,0).lean(v*2.41);
            turn(d,7,0xf26621,0,.053,.112,.116,.298+v,.015,.338+v,0);
            turn(d,7,CANDLE,.028,.08,.117,.136,.229,.03);
            if(close)for(int m=0;m<8;m++){
                double a=m*PI/4;
                d.line(.169*cos(a),.14+.17*sin(a),.091,.237*cos(a),.14+.221*sin(a),.109,.016,GOLD);
            }
            d.pop();
        }else d.box(0,.584,0,.033,.143,.026,STEEL);
        d.push(0,.985,-.121);
        // Distinct folds in the six paper boats. The seventh keeps
        // the red triangle torn from a borrowed shirt.
        for(int side:BOTH){
            for(int j=0;j<2;j++){
                int a=side*(2*j-1);
                int shade=a<0?color:GOLD;
                var p=d.pos(side*.52,0,0);
                var q=d.pos(side*.901,.454+.077*(i%2),0);
                var u=d.pos(0,.256,a*.339);
                var v=d.pos(0,-.094,a*.181);
                d.panel(p,q,u,v,shade);
                d.panel(u,q,q,d.pos(0,.392,0),tone(shade,179));
                d.thread(u,q,.029,CANDLE);
                d.thread(p,q,.012,WAX);
            }
        }
        d.box(0,.46,-.026,.036,.92,.061,COPPER);
        double r=1.349-.083*(3-abs(i));
        if(i<0 || i==2){
            d.panel(d.pos(-.026,.347,.071),d.pos(-.626,.502,.071),d.pos(-.026,r,.071),d.pos(-.026,r,.071),WAX);
            d.panel(d.pos(.04,.337,.01),d.pos(.581,.52,.01),d.pos(.09,r-.236,.01),d.pos(.04,r-.236,.01),GOLD);
        }else{
            d.panel(d.pos(-.455,.491,0),d.pos(0,.249,.059),d.pos(0,r,.066),d.pos(0,r,.066),GOLD);
            d.panel(d.pos(.53,.47,0),d.pos(0,.249,.059),d.pos(0,r,.066),d.pos(0,r,.066),CANDLE);
        }
        d.panel(d.pos(0,r,0),d.pos(.37,r-.113,0),d.pos(0,r-.179,0),d.pos(0,r-.179,0),i==0?RED:COPPER);
        if(i%2==0)d.box(0,.257,.336,.107,.41,.046,i==0?RED:ASH);
        d.pop();
        if(close){
            // Echo the hull number on the stone the player touches.
            d.box(0,-1.51,.517,.807,.627,.076,GOLD);
            d.box(0,-1.51,.566,.706,.51,.044,DEEP);
            if(burning){
                d.push(0,-1.51,.601);
                sun(d,.194,6);d.pop();
            }else d.box(0,-1.516,.617,.404,.103,.072,SILVER);
        }
    }
}
