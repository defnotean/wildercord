package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** The ice gate once carried a lantern as a second moon. The stag
 * lifts his muzzle towards it and tips the outer tines with each breath. */
final class SilverHart {
    private SilverHart(){}
    static final int ICE=0xb5e5ff, GLASS=0x6d9eee, CAPE=0x1c48cf, WHITE=0xf4ffff;

    static void draw(FairPaint d,double t,boolean fine,boolean night,double cheer){
        double breath=sin(t*.041),lift=.5+.5*cos(t*.024);
        // The mantle follows the stone piers in two deep folds.
        oval(d,INDIGO,0,12.04,.61,2.87,3.89,2.21,12);
        for(int s:SIDE){
            for(int i=0;i<5;i++){
                double q=i*.25;
                plume(d,i%2==1?BLUE:CAPE,HONEY,.41*s,15.38,.12,(7.73-3.21*q)*s,8.18-1.16*q,
                    1.92+1.65*q,3.87-1.65*q,-s*.79,true);
            }
            stem(d,HONEY,1,7,.31*s,14.84,1.11,.04,3.2*s,11.42,2.62,.194,5.4*s,10.34,2.64,.145,7.72*s,8.18,2.3,0);
            if(fine){
                d.push(4.26*s,10.03,3.17).lean(.32*s);
                flake(d,1.05);
                d.pop();
            }
            for(int i=0;i<3;i++){
                double y=14.931-i*.88;
                plume(d,i==0?ICE:WHITE,BRASS,s*1.17,y,2.8,s*(3.15-.36*i),y-3.61,3.3,1.59,-s*.32,fine);
            }
        }
        stem(d,WHITE,1.06,12,0,8.66,2,0,0,10.5,1.9,1.89,-.45,13.87,1.86,2.41,-.48,15.57,1.92,1.52,0,16.1,1.93,.06);
        for(int i=-3;i<=3;i++){
            double y=13.28+.33*abs(i);
            plume(d,i%2==0?WHITE:ICE,GLASS,i*.483,y,3.61,i*.832,8.48+.838*abs(i),4.249,1.37,-i*.239,fine);
        }
        d.push(0,10,4.31).lean(.11*breath);
        stone(d,SKY,0,0,0,2.19,3.4);
        d.push(0,0,.32);
        flake(d,.89);
        d.pop();
        d.pop();
        // Skull and antlers share a joint, with a small extra yaw at the nose.
        d.push(-.38,15.396+.148*breath,2.381).lean(.05*breath-.04).tip(.087-.08*lift-.08*cheer);
        for(int s:SIDE)rack(d,s,fine);
        d.yaw(.744+.147*lift+.075*sin(t*.035));
        oval(d,WHITE,0,.052,.088,1.823,2.031,1.94,14);
        for(int s:SIDE){
            plume(d,ICE,BRASS,1.13*s,.615,.438,4.244*s,1.16+.16*breath,-.018,1.533,.15*s,true);
            plume(d,INDIGO,CAPE,1.47*s,.615,.874,3.74*s,.993+.16*breath,.275,.83,.113*s,false);
            for(int i=0;i<3;i++){
                plume(d,i==0?WHITE:ICE,GLASS,1.26*s,-.08,.621*i-.41,(2.28-.19*i)*s,-2.63+.155*i,
                    1.121*i-.321,1.14,-.39*s,fine);
            }
            d.push(1.544*s,.13,1.175).yaw(s*.96).lean(s*.19);
            oval(d,INDIGO,0,0,0,.672,.371,.211,9);
            double blink=1-.959*span(t%106,0,1,2,4);
            oval(d,SKY,0,.012,.107,.417,blink*.304,.195,8);
            if(blink>.41)d.box(.106,.105,.311,.121,.121,.052,WHITE);
            plume(d,ICE,HONEY,-.692*s,.223,0,1.033*s,.466,.062,.48,.09*s,true);
            d.pop();
        }
        d.push(0,0,.626).tip(.102-.14*lift).scale(1,1,.892);
        stem(d,INDIGO,1,7,-.252,-.21,.582,.43,.048,-.151,2.036,.61,.131,-.206,3.392,.19);
        oval(d,ICE,0,-.331,2.139,.973,.651,1.778,11);
        oval(d,WHITE,0,-.437,2.843,.832,.467,1.312,10);
        d.push(0,0,0).tip(PI*.5).scale(1,1,.794);
        turn(d,11,ICE,0,1.425,1.82,1.087,3.734,.832,4.05,.02);
        d.pop();
        for(int s:SIDE){
            plume(d,WHITE,BRASS,0,1.075,.351,.541*s,.51,3.88,.947,s*.162,true);
            stem(d,INDIGO,1,6,1.143*s,-.314,1.732,.011,.946*s,-.292,2.41,.082,
                .821*s,-.238,3.265,.075,.561*s,-.296,4.118,.014);
            plume(d,WHITE,HONEY,1.222*s,-.287,1.412,.794*s,-.074,3.416,.623,.281*s,true);
        }
        oval(d,INDIGO,0,.153,3.824,.813,.461,.53,10);
        for(int s:SIDE)oval(d,LEAD,.392*s,.22,4.177,.194,.147,.096,6);
        d.pop();
        stone(d,SKY,0,1.11,1.48,.817,1.233);
        d.pop();
        glow(d);
        d.push(0,21.69+.17*sin(t*.025),1.88).lean(.153+.078*breath);
        moon(d,1.945);
        if(fine)for(int i=0;i<6;i++){
            double a=i*2.4+t*.013;
            glint(d,2.3*cos(a),2.24*sin(a),.198*sin(a),.131+.1*cos(t*.09+i),LIGHT);
        }
        d.pop();
        d.stallLight(night);
    }
    private static void rack(FairPaint d,int s,boolean fine){
        double x=1.00*s;
        stem(d,ICE,1,8,x,.77,-.25,.13,1.78*x,1.41,-.32,.433,3.011*x,1.983,-.512,.393,
            5.044*x,2.189,-.719,.388,7.29*x,3.046,-.891,.307,8.08*x,4.133,-.824,.24,
            8.096*x,5.83,-.31,.153,7.53*x,7.055,.094,0);
        stem(d,WHITE,1,7,6.53*x,2.79,-.8,.238,8.656*x,3.69,-.164,.186,9.319*x,4.316,-.11,.138,9.788*x,5.87,.213,0);
        stem(d,WHITE,1,7,7.942*x,4.247,-.629,.194,6.498*x,5.061,-.421,.16,5.612*x,6.734,-.17,.061,4.48*x,7.43,-.021,0);
        for(int i=0;i<4;i++){
            double u=2.14+i*1.193,y=i<2?1.651+i*.4:1.576+i*.272,h=1.396+(.83+.47*(i%2))*i;
            stem(d,WHITE,1,7,x*u,y,-.24,.23,x*(u+.57),y+.633,-.18,.221,
                x*(u+.487),y+h*.673,.081,.135,x*(u-.366),y+h,.075,0);
            if(fine){
                stem(d,ICE,1,6,x*(u+.508),y+.727,-.131,.134,x*(u-.074),y+.967,.08,.092,
                    x*(u-.438),y+.966+.34*h,.188,0);
                glint(d,x*(u-.352),y+h,.096,.234,LIGHT);
            }
        }
        if(fine){
            stem(d,LIGHT,1,5,1.98*x,1.494,.191,0,3.202*x,1.824,-.044,.063,5.147*x,2.057,-.271,.067,7.539*x,3.04,-.543,0);
            for(int i=0;i<3;i++){
                double u=3.75+i*2.236,y=i==0?1.977:i==1?2.456:3.693;
                rod(d,HONEY,.039,x*u,y,-.42,x*u,y-1.355-.291*i,-.42);
                stone(d,BLUE,x*u,y-1.35-.29*i,-.42,.314,.64);
            }
        }
    }

    private static void moon(FairPaint d,double r){
        // Corresponding angles of two intersecting circles. No black occluder.
        d.scale(r);
        for(int i=0;i<32;i++){
            double a=-1.986+i*3.972/32,b=a+3.972/32;
            double u=-1.269+i*2.538/32,v=u+2.538/32;
            for(int s:SIDE){
                var p=d.pos(-cos(a),sin(a),.153*s);
                var q=d.pos(-cos(b),sin(b),.153*s);
                var h=d.pos(.689-.958*cos(u),.958*sin(u),.153*s);
                var j=d.pos(.689-.958*cos(v),.958*sin(v),.153*s);
                int ink=i%4==2?HONEY:0xffdf60;
                if(s>0)d.panel(p,h,j,q,ink);else d.panel(q,j,h,p,ink);
                d.thread(p,q,.069,LIGHT);
                d.thread(h,j,.056,LIGHT);
            }
            d.panel(d.pos(-cos(a),sin(a),-.153),d.pos(-cos(a),sin(a),.153),
                d.pos(-cos(b),sin(b),.153),d.pos(-cos(b),sin(b),-.153),BRASS);
            d.panel(d.pos(.689-.958*cos(u),.958*sin(u),.153),d.pos(.689-.958*cos(u),.958*sin(u),-.153),
                d.pos(.689-.958*cos(v),.958*sin(v),-.153),d.pos(.689-.958*cos(v),.958*sin(v),.153),HONEY);
        }
        glint(d,.516,.083,.074,.324,LIGHT);
    }

    static void flake(FairPaint d,double r){
        d.push(0,0,0).scale(r);
        for(int i=0;i<6;i++){
            d.lean(PI/3);
            d.box(0,.48,0,.082,1,.073,WHITE);
            for(int s:SIDE)rod(d,ICE,.089,0,.405,0,.25*s,.715,0);
        }
        d.pop();
    }
}
