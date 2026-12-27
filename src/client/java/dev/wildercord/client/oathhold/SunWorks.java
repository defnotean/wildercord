package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;


/** A moving sky above the roof, and an independent rotating
 * instrument downstairs. Planet orbits are inclined to each other. */
final class SunWorks {
    private SunWorks(){}
    static final int LAPIS=0x203487,BLUE=0x446adb,CLOUD=0xeff8ff,
        NAVY=0x141735,LIME=0x68b071,EMBER=0xff6425;
    private static final int[] BOTH={-1,1};
    private static final double[] RADII={1.812,1.12,1.495,.94,1.674,.691};
    private static final int[] GLASS={0x156ea0,0xa6372c,0xeaa85d,0x6f61bf,0x228278,0xff7128};
    private static final int[] HAZE={0x98eeee,0xff8857,0xffffbb,0xaebfff,0x81e39c,0xffc357};

    static void day(FairPaint d,double t,boolean near,boolean dark){
        if(near)scope(d,t);
        d.push(0,44.17,0);
        int n=near?72:44;
        // A fixed cradle joins the plinth to the axis. A complete
        // vertical hoop passes through both pivots.
        d.push(0,-14.27,0);
        turn(d,24,GOLD,-.63,.52,.034,.884,.714,.925,1.393,.493,1.491,.43);
        d.pop();
        hoop(d,14.161,.69,n,true);
        for(int s:BOTH){
            d.push(s*14.14,0,0).lean(s*PI/2);
            turn(d,20,GOLD,-1.31,0,-1.087,.683,-.34,.987,.34,.964,.935,.513,1,.215);
            d.pop();
        }
        d.push(0,0,0).yaw((t%920)*2*PI/920).tip(.214);
        hoop(d,12.617,.454,n,false);
        d.pop();
        d.push(0,0,0).yaw(-(t%1540)*2*PI/1540).tip(-.391);
        hoop(d,11.625,.517,n,false);
        d.pop();
        d.push(0,0,0).lean(-.497).tip(1.408);
        hoop(d,13.424,.28,n,false);
        d.pop();
        d.push(0,0,0).tip(PI/2+.251);
        hoop(d,10.814,.271,n,false);
        d.pop();
        // Two distinct orbital planes, with bead tracks at the equator.
        for(int s:BOTH){
            double r=s>0?16.62:9.408;
            d.push(0,0,0).lean(s*.387).tip(s*.227);
            rim(d,0,r,.123,.143,GOLD,n);
            for(int i=0;i<3;i++){
                int j=i*2+(s>0?0:1);
                double seconds=s>0?1977:1258;
                double angle=2*PI*((t%seconds)/seconds+i/3.)*s;
                d.push(sin(angle)*r,0,cos(angle)*r).lean(-s*.312).yaw(t*.011+i);
                planet(d,j,near);
                d.pop();
            }
            d.pop();
        }
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        d.push(0,0,0).yaw(.193*sin(t*.016));
        // Both faces of the dial. The rays turn around the face,
        // allowing the eyes to follow the telescope below.
        for(int i=0;i<2;i++){
            d.push(0,0,0).yaw(i*PI);
            face(d,t,n,i==1);
            d.pop();
        }
        d.pop();
        d.stallLight(dark);
        d.pop();
    }

    private static void hoop(FairPaint d,double r,double w,int n,boolean marks){
        d.push(0,0,0).tip(PI/2);
        turn(d,n,OXIDE,-w,r-w,-w*.31,r-w,w*.31,r-w,w,r-w);
        turn(d,n,GOLD,-w,r-w,-w,r-.18,-w*.46,r,w*.46,r,w,r-.18,w,r-w);
        rim(d,w*.958,r*.997-w*.48,.171,.119,CANDLE,n);
        rim(d,-w*.958,r*.997-w*.48,.171,.119,CANDLE,n);
        if(marks)for(int i=0;i<72;i++){
            d.push(0,0,0).yaw(i*PI/36);
            boolean big=i%6==0;
            d.box(0,0,r-.27,big?.538:.126,2.179*w,big?.846:.411,big?COPPER:OXIDE);
            if(big){
                d.push(0,0,r-.258).tip(PI/2).lean(PI/4);
                d.box(0,0,0,.521,.521,2.33*w,LAPIS);
                d.box(0,0,0,.202,.202,2.39*w,CLOUD);
                d.pop();
            }
            d.pop();
        }
        d.pop();
    }

    private static void face(FairPaint d,double t,int n,boolean reverse){
        d.push(0,0,0).lean((reverse?-1:1)*t*.009);
        for(int j=0;j<24;j++){
            d.push(0,0,0).lean(j*PI/12);
            double h=j%2==0?7.353:5.971;
            for(int s:BOTH){
                var a=d.pos(s*.525,3.337,0);
                var b=d.pos(0,3.652,1.031);
                var c=d.pos(0,h,.094);
                var e=d.pos(s*.372,4.855,.531);
                int color=s>0?CANDLE:0xff9025;
                if(s<0)d.panel(a,b,c,e,color);
                else d.panel(e,c,b,a,color);
                d.line(s*.41,3.719,.061,0,h,.073,.059,COPPER);
            }
            d.box(0,h+.14,.083,.166,.217,.167,CANDLE);
            d.pop();
        }
        d.pop();
        d.push(0,0,0).tip(PI/2);
        turn(d,n,0xe57009,-.05,3.972,.557,3.932,.896,3.612,1.122,3.51);
        rim(d,1.076,3.446,.218,.216,0xffe957,n);
        turn(d,n,0xffb332,.965,3.33,1.231,3.12,1.577,2.39,1.716,1.311,1.816,0);
        d.pop();
        for(int s:BOTH){
            double u=s*1.316;
            d.box(u,.634,1.671,1.177,.163,.247,0x933627);
            d.box(u+s*.489,.839,1.567,.327,.243,.241,OXIDE);
            d.box(u,.217,1.738,.727,.171,.236,sin(t*.025)>.43?0xfffbaa:0x913416);
            d.box(u+s*.275,-.448,1.513,.812,.231,.163,0xff672b);
            d.box(u+s*.182,-.458,1.591,.518,.094,.173,0xff914d);
            d.box(.916*s,-1.011,1.656,.343,.227,.202,0xb04718);
        }
        d.box(0,-.151,1.849,.32,.845,.357,CANDLE);
        d.box(.047,-.43,2.003,.748,.176,.317,0xff8421);
        d.box(0,-1.201,1.727,1.61,.212,.226,0x9b3515);
        d.box(0,-1.507,1.615,.683,.15,.213,CANDLE);
    }

    private static void planet(FairPaint d,int i,boolean near){
        int n=near?18:12;
        d.scale(RADII[i]);
        for(int k=0;k<9;k++){
            double a=PI*(k/9.-.5),b=a+PI/9;
            band(d,sin(a),cos(a),sin(b),cos(b),(k+i*3)%5==1?HAZE[i]:GLASS[i],n);
        }
        if(i==0 || i==4){
            for(int j=0;j<16;j++){
                double th=j*PI*.125,alt=sin(j*1.21+i);
                d.push(0,0,0).yaw(th).tip(alt*.72);
                d.box(0,0,.966,.401,.241+.172*alt,.119,j%4==0?CLOUD:LIME);
                d.pop();
            }
        }
        if(i==2 || i==3){
            rim(d,0,1.527,.08,.237,i==2?GOLD:BLUE,n);
            rim(d,0,1.881,.037,.116,CANDLE,n);
        }
    }

    private static void scope(FairPaint d,double t){
        d.push(0,14.632,0).yaw(.41+.834*sin(t*.018));
        for(int i=0;i<3;i++){
            d.push(0,0,0).yaw(i*PI*2/3);
            d.line(0,0,0,0,-3.57,2,.191,OXIDE);
            d.line(.141,-.891,.506,.134,-3.35,1.907,.046,GOLD);
            d.box(0,-3.463,1.977,.557,.372,.548,COPPER);
            d.pop();
        }
        turn(d,16,GOLD,-.237,.28,-.194,.593,.372,.648,.599,.207);
        d.push(0,.751,0).tip(PI*.571+.109*sin(.017*t));
        turn(d,24,NAVY,-3.402,0,-3.374,.253,-1.412,.439,-1.389,.691,1.482,.814,3.52,.913);
        for(double y:new double[]{-3.361,-2.341,-1.492,.928,2.932,3.374})
            rim(d,y,y< -1.6?.336:y<0?.647:y<2?.823:.994,.329,.178,GOLD,24);
        turn(d,24,BLUE,3.502,.908,3.623,.641,3.781,0);
        d.pop();
        d.pop();
    }
}
