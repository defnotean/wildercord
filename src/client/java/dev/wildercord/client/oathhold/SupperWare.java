package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

/** The same scale at the hatch and in a pair of hands. Coordinates
 * here are in blocks, with y=0 on the counter, not the bowl's centre. */
final class SupperWare {
    private SupperWare(){}
    static final int CRESS=0x43952c,LIME=0xb1ea48,ROOT=0xc51e5b,RYE=0xc6662a,
        BURNT=0x612439, PARCHMENT=0xffddb8, CRUMB=0xffaf43,CAST=0x35223b;
    static int livery(int n){
        return switch(n){
            case 0->0xf3a620;
            case 1->CORAL;
            case 2->0x73cde9;
            case 3->0x3cb27f;
            case 4->0x825bd3;
            default->0xf15023;
        };
    }

    static void loaf(FairPaint d,double x,double y,double z,double size,double spin,boolean fine){
        d.push(x,y,z).yaw(spin).scale(size);
        oval(d,RYE,0,.097,0,.261,.121,.142,7);
        if(fine)for(int j=-1;j<=1;j++){
            d.push(.101*j,.196-.014*abs(j),0).yaw(-.351);
            d.box(0,0,0,.047,.052,.152,CRUMB);
            d.box(.012,.03,0,.024,.012,.109,PARCHMENT);
            d.pop();
        }
        d.pop();
    }

    static int crop(int n){return n==0?0xff7a1c:n==1?ROOT:LIME;}
    static void vegetable(FairPaint d,int plant,double x,double y,double z,double size,boolean fine){
        d.push(x,y,z).scale(size);
        if(plant==2){
            d.tip(.45);
            turn(d,6,PARCHMENT,-.109,0,-.053,.047,.141,.032);
            d.box(0,.16,0,.077,.133,.07,LIME);
        }else{
            oval(d,crop(plant),0,.009,0,plant==0?.169:.107,.119,plant==0?.149:.101,7);
            if(plant==0 && fine)for(int i=0;i<6;i++){
                d.yaw(PI/3);
                d.box(.131,.02,0,.077,.166,.079,i%2==0?CRUMB:FIRE);
            }
            d.box(0,.155,0,.046,.088,.05,CRESS);
        }
        if(fine)for(int s:SIDE){
            plume(d,s<0?CRESS:LIME,MOSS,0,.14,0,.083*s,plant==2?.393:.243,.032*s,.11,-.18*s,false);
        }
        d.pop();
    }

    static void still(FairPaint d,double t,double width,double h){
        // Two corkscrews rise, break apart and thin independently.
        for(int side:SIDE){
            double a=t*.167+side;
            for(int j=0;j<5;j++){
                double f=(t*.033+j*.2+side*.32+1)%1;
                double r=width*(1-.74*f)*.178;
                d.push(width*(side*.36+.134*sin(a+f*6)),h*f,width*.193*cos(a*.62+f*5)).lean(a*.219+f);
                d.box(0,0,0,r,r*1.44,r,side>0?SNOWCAP:PARCHMENT);
                d.pop();
            }
        }
    }

    static void bowl(FairPaint d,int color,boolean fine){
        int n=fine?10:7;
        turn(d,n,color,0,0,0,.072,.044,.079,.077,.121,.142,.153);
        turn(d,n,PARCHMENT,.142,.153,.154,.152,.155,.137,.119,.127);
        turn(d,n,0xef6322,.128,.131,.132,0);
        if(fine){
            rim(d,.123,.149,.017,.006,HONEY,n);
            d.box(-.053,.139,0,.066,.028,.046,LIME);
            d.box(.037,.14,.051,.05,.032,.063,SILK);
            d.box(.034,.138,-.057,.074,.027,.034,ROOT);
        }
    }

    static void tureen(FairPaint d,int color,double t,boolean fine){
        int n=fine?14:9;
        turn(d,n,CAST,0,0,.017,.24,.077,.261);
        turn(d,n,color,.066,.225,.123,.312,.247,.366,.356,.342);
        turn(d,n,COPPER,.356,.342,.38,.367,.391,.328,.324,.305);
        turn(d,n,CRUMB,.332,.312,.343,0);
        for(int s:SIDE){
            bend(d,GOLD,.057,s*.318,.305,0,s*.451,.37,0,s*.454,.284,0,s*.334,.213,0);
        }
        if(fine){
            rim(d,.371,.373,.046,.013,HONEY,n);
            rim(d,.109,.31,.043,.014,BRASS,n);
            rim(d,.262,.372,.029,.008,CANDLE,n);
            for(int j=0;j<7;j++){
                double a=j*PI*2/7+t*.066;
                d.push(.203*cos(a),.349+.012*sin(t*.129+j),.202*sin(a)).yaw(a);
                d.box(0,0,0,.072,.043,.062,crop(j%3));
                d.pop();
            }
            d.push(0,.421,0);
            still(d,t,.362,.689);
            d.pop();
        }
    }
    static void wicker(FairPaint d,double t,boolean fine,boolean bread,int type){
        turn(d,8,RYE,0,0,0,.163,.224,.219);
        turn(d,8,BURNT,.224,.219,.224,.194,.186,.189,.186,0);
        rim(d,.217,.224,.034,.008,CRUMB,8);
        if(fine){
            for(int j=0;j<4;j++)rim(d,.043+j*.041,.177+.01*j,.017,.006,CRUMB,8);
        }
        for(int j=0;j<3;j++){
            double x=.103*sin(j*2.094),z=.098*cos(j*2.094);
            if(bread)loaf(d,x,.18+j*.029,z,.63,j*1.67,fine);
            else vegetable(d,(j+type)%3,x,.246,z,.748,fine);
        }
    }
}
