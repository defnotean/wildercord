package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** The cook's sign hangs from the two copper bolts above the road.
 * Windows see the same cords as the street, down to the washing pegs. */
final class CoralLamp {
    private CoralLamp(){}
    static final int INK=0x171945,NAVY=0x0d3965,JADE=0x007e86,TIMBER=0x5b2730,
        BRICK=0xa33423,SAFFRON=0xff9929,CREAM=0xffe4a8,CRAB=0xff3229;

    static void crest(FairPaint d,double x,double y,double z,double size,int k){
        d.push(x,y,z).scale(size);
        for(int j=-2;j<=2;j++){
            d.push(0,-.386,0).lean(j*.401);
            double h=.836-.052*j*j;
            d.box(0,h*.5,0,.108,h,.035,GOLD);
            if(k>0){
                d.box(0,h*.739,0,.207,h*.554,.083,GOLD);
                d.box(-.052,h*.839,.048,.061,.179,.034,CANDLE);
            }
            d.pop();
        }
        d.box(0,-.403,0,.436,.107,.097,GOLD);
        d.pop();
    }
    static void coral(FairPaint d,double x,double y,double z,double w,int k){
        d.push(x,y,z).scale(w);
        bend(d,CORAL,.081,0,-.462,0,.05,-.011,0,-.131,.172,0,.014,.444,0);
        for(int s:new int[]{-1,1}){
            bend(d,CORAL,.071,0,-.214,0,s*.313,-.093,0,s*.361,.226,0);
            if(k==2)bend(d,CRAB,.051,s*.314,-.044,0,s*.492,.063,0,s*.493,.184,0);
        }
        d.pop();
    }
    static void globe(FairPaint d,int i,double t,int k){
        d.push(0,0,0).lean(.144*sin(.049*t+i*1.767)).tip(.16*cos(.052*t+i));
        int n=k==0?7:k==1?10:13;
        int c=i%3==1?CREAM:0xff4929,b=i%3==1?GOLD:BRICK;
        d.box(0,-.133,0,.031,.307,.043,TIMBER);
        d.push(0,-.513,0);
        turn(d,n,c,-.32,.13,-.196,.246,-.073,.301,.076,.301,.208,.259,.322,.116);
        for(int s:new int[]{-1,1}){
            band(d,s*.304,.144,s*.354,.124,GOLD,n);
            d.box(0,s*.372,0,.211,.046,.233,INK);
            if(k>0){
                band(d,s*.064,.306,s*.081,.305,b,n);
                band(d,s*.195,.268,s*.21,.268,b,n);
            }
        }
        if(k==2){
            for(int a=0;a<6;a++){
                d.push(0,0,0).yaw(a*PI/3);
                bend(d,b,.013,0,-.314,.123,0,-.196,.247,0,-.064,.307,
                    0,.076,.309,0,.211,.263,0,.313,.13);
                d.pop();
            }
        }
        d.box(0,-.469,0,.065,.182,.051,GOLD);
        if(i%2==0)d.box(0,-.578,0,.079,.192,.072,b);
        d.pop();d.pop();
    }
    private static double sag(double x){return 7.418+.178*x*x;}
    static void cord(FairPaint d,int i,double t,int k){
        glow(d);
        double w=t*.046+i;
        for(int j=-5;j<5;j++){
            double a=j*.5,b=a+.5;
            rod(d,j%3==0?COPPER:TIMBER,.057,a,sag(a),0,b,sag(b),0);
            if(k>0 && j%2==0)d.box(a,sag(a),0,.082,.085,.089,GOLD);
        }
        for(int j=-2;j<=2;j++){
            d.push(j*.862,sag(j*.862),0).scale(1.126-.278*(j%2==0?0:1));
            globe(d,3+j+i,t,k);
            d.pop();
        }
        for(int s:new int[]{-1,1}){
            d.box(2.497*s,8.526,.537,.783,.709,.126,TIMBER);
            d.box(2.497*s,8.526,.606,.531,.529,.092,COPPER);
            d.box(2.497*s,8.526,.667,.307,.286,.074,GOLD);
        }
        if(i<1 || k==0)return;
        d.push(0,2.987,-.457).lean(.177*(i==3?1:-1));
        for(int j=-4;j<4;j++){
            double a=j*.623,b=a+.623;
            rod(d,TIMBER,.026,a,sag(a),0,b,sag(b),0);
        }
        for(int j=-3;j<4;j++){
            double x=.588*j;
            int p=(j+4+i)%3;
            d.push(x,sag(x),0).lean(.057*cos(.611*j+w)).tip(.127*sin(w+j*.747));
            double h=p==1?1.482:p==0?.883:1.122;
            int c=p==0?JADE:p==1?SILK:0x333375;
            d.box(0,-.241,0,.482,.491,.036,c);
            d.push(0,-.468,0).tip(.257*sin(w+j*.702));
            d.box(0,.227-h*.501,0,.484,h-.453,.036,c);
            for(int s:new int[]{-1,1})d.box(0,.536-h,.021*s,.482,.044,.012,p==1?BRICK:GOLD);
            d.pop();
            for(int s:new int[]{-1,1})d.box(.164*s,-.022,.009,.051,.117,.059,GOLD);
            d.pop();
        }
        d.pop();
    }
    static void hung(FairPaint d,double t,int k){
        glow(d);
        d.box(0,9.358,0,5.317,.343,.352,TIMBER);
        d.box(0,9.596,0,5.162,.154,.376,0x943828);
        for(int side:new int[]{-1,1}){
            d.push(0,0,0).yaw(side>0?0:PI);
            d.box(2.494,8.86,0,.237,2.238,1.167,TIMBER);
            d.box(2.494,8.807,.594,.322,1.991,.144,COPPER);
            d.box(2.494,8.791,.681,.114,1.718,.061,CANDLE);
            for(double a:new double[]{0,.118}){
                double r=a==0?.211:.058;
                bend(d,a==0?TIMBER:GOLD,r,2.382,7.985,a,1.997,8.461,a,1.802,8.65,a,
                    1.332,8.778,a,.962,9.234,a);
            }
            for(int j=0;j<3;j++)d.box(1.954+j*.094,9.394,-.012,.053,.561,.456,GOLD);
            d.push(.521*side,0,0);
            for(int i=-2;i<=2;i++){
                double h=.575-.079*i*i;
                d.box(.374*i,9.599,.242,.456,h*2+.142,.137,GOLD);
                d.box(.374*i,9.599,.329,.396,h*2,.089,NAVY);
            }
            crest(d,0,9.612,.437,.789,k);
            for(int s:new int[]{-1,1})coral(d,.59*s,9.582,.415,.46,k);
            d.pop();d.pop();
        }
        double u=.067*sin(t*.037);
        // Chains share the pivot with the lantern and keep their bottom
        // links on the shell as the sign swings toward the street.
        d.push(.521,9.112,0).tip(u);
        for(int s:new int[]{-1,1}){
            double x=.813*s;
            rod(d,STEEL,.049,x,.115,0,.537*s,-1.704,0);
            if(k>0)for(int j=0;j<11;j++){
                double q=j/10.;
                d.push(x-.266*s*q,-1.632*q,0).yaw(PI/2*(j%2)).lean(-s*.114);
                d.box(-.057,0,0,.032,.139,.032,j%3==2?GOLD:DARK);
                d.box(.057,0,0,.032,.139,.032,COPPER);
                for(int h:new int[]{-1,1})d.box(0,.082*h,0,.115,.038,.037,STEEL);
                d.pop();
            }
        }
        d.push(0,-2.011+.042*sin(t*.073),0);
        RedOctopus.body(d,t,k);
        d.pop();d.pop();
    }
}
