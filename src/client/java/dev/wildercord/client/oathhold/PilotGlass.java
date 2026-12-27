package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;


/** Brass fittings, watch lamps and swallowtails used by the coastal pilots. */
final class PilotGlass {
    private PilotGlass(){}
    static final int[] BOTH={-1,1};
    static final int PEARL=0xffefcd,CHALK=0xfffbef,CARMINE=0xd21a2b,
        RUBY=0x891831,HOT=0xff6343,INK=0x231536,DEEP=0x10325c,
        TEAL=0x03627b,SEA=0x09afba,SKY=0x5ef7f4,STAR=0xfff2ac;

    static void lamp(FairPaint d,double len,double r,boolean night){
        d.box(0,-len*.5,0,.066,len,.066,STEEL);
        d.push(0,-len,0).scale(r);
        turn(d,8,OXIDE,-.03,0,-.13,.21,-.26,.83,-.4,.91,-.45,0);
        turn(d,8,night?STAR:GOLD,-1.76,0,-1.7,.51,-1.55,.682,-.42,.703,-.38,0);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            d.box(0,-.958,.666,.113,1.273,.116,RUSSET);
            d.pop();
        }
        rim(d,-1.56,.765,.188,.046,OXIDE,8);
        rim(d,-.414,.934,.165,.062,GOLD,8);
        rim(d,-1.76,.523,.177,.088,GOLD,8);
        oval(d,CANDLE,0,-1.991,0,.127,.189,.129,6);
        d.pop();
    }

    /** A flag bends about its sewn edge. Top and bottom folds travel
     * at slightly different speeds. The two tails come to a point. */
    static void burgee(FairPaint d,double t,double length,int color,int stripe){
        int n=18;
        var a=d.pos(0,0,0);
        var b=d.pos(0,-1,0);
        var c=d.pos(0,-2,0);
        for(int i=1;i<=n;i++){
            double f=i/(double)n;
            double z=f*.441*sin(f*8-.105*t);
            double y=f*(.232*sin(f*9-t*.089)-.13);
            double x=f*length;
            var e=d.pos(x,y,z);
            var g=d.pos(x-1.242*step(f,.697,1),y-.956,z-.083*f);
            var h=d.pos(x+.121*f,y-1.962,z-.163*f);
            int ink=tone(i==2 || i==3 || i==9?stripe:color,
                (int)(213+42*sin(f*8+1.8-.105*t)));
            d.panel(a,b,g,e,ink);
            d.panel(e,g,b,a,ink);
            d.panel(b,c,h,g,ink);
            d.panel(g,h,c,b,ink);
            d.thread(a,e,.046,GOLD);
            d.thread(c,h,.046,GOLD);
            a=e;b=g;c=h;
        }
    }

    static void star(FairPaint d,double radius,int ink){
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI/4).scale(radius*(i%2==0?1:.715));
            var a=d.pos(0,1,0);
            var b=d.pos(-.143,.139,0);
            var c=d.pos(0,.021,.078);
            var e=d.pos(.143,.139,0);
            d.panel(a,b,c,c,brighten(ink,69));
            d.panel(c,e,a,a,tone(ink,185));
            d.pop();
        }
        oval(d,STAR,0,0,.061*radius,.135*radius,.135*radius,.089*radius,9);
    }
    static void dial(FairPaint d,double r,double t,boolean close){
        d.push(0,0,0).scale(r);
        d.push(0,0,0).tip(PI/2);
        turn(d,32,OXIDE,-.095,.86,-.084,1,.055,1,.087,.879,.042,.84,-.095,.86);
        rim(d,.024,1.026,.072,.018,GOLD,32);
        rim(d,.021,.887,.055,.027,GOLD,32);
        d.pop();
        for(int i=0;i<32;i++){
            d.push(0,0,.09).lean(i*PI/16);
            if(i%4==0){
                d.box(0,.97,0,.066,.275,.051,GOLD);
                d.box(0,1.088,0,.088,.084,.092,CANDLE);
                d.box(0,1.096,.057,.053,.049,.029,CARMINE);
            }else if(close)d.box(0,.937,0,.027,i%2==0?.119:.055,.049,STAR);
            d.pop();
        }
        d.push(0,0,.081).lean(.134*sin(t*.024));
        star(d,.837,GOLD);
        d.pop();
        d.pop();
    }
}
