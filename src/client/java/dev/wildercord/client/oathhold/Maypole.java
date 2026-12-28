package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.ButtonFolk;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** Gilt rosettes on the mast and the two slippers at each meeting
 * point. A guest sees their own partner's thread. Everyone can see
 * the eight glass tears open and close when the dancers cross. */
final class Maypole {
    private static final int[] SIDES={-1,1};
    private Maypole(){}

    static void feather(FairPaint d,double t){
        d.push(.137,.112,.19).lean(-.423-.046*sin(t*.056)).scale(.914);
        int blue=0x146599;
        double x=0;
        for(int i=0;i<=15;i++){
            double u=i/15.;
            double at=1.473*u*u+.274*u*sin(t*.092-.243*i);
            double y=.408*i;
            rod(d,i<8?GOLD:SILK,.092-u*.046,x,y-.408,0,at,y,0);
            if(i>=3){
                double w=.111+1.166*pow(sin(PI*(i-2)/14.),.82);
                for(int s:SIDES){
                    double span=w*(s<0?.72:1)+(i%5==2?-.103:.018);
                    double end=at+span*s;
                    int dye=i<5?blue:i<9?0x65ced2:i<14?SILK:CANDLE;
                    beam(d,i%5==2?blue:dye,.286,.254,at,y-.15,.01,end,y+1.171-u*.63,.011*s);
                    if(i%3==0)beam(d,s<0?GOLD:0x1194be,.118,.117,at,y-.162,.181,at+.54*s*span,y+.251,.192);
                }
            }
            x=at;
        }
        d.pop();
    }

    private static void flower(FairPaint d,int ink,double t,double spread){
        int shadow=tone(ink,143);
        for(int k=0;k<6;k++){
            d.push(0,0,0).tip(PI*.08).lean(k*PI/3);
            double reach=.193+.119*spread;
            d.push(0,reach,0).tip(-.131-.466*(1-spread)).lean(.368);
            d.box(0,0,0,.265,.366,.086,shadow);
            d.box(0,.026,.051,.223,.309,.061,ink);
            d.box(-.071,.089,.085,.048,.144,.046,SILK);
            d.pop();d.pop();
        }
        d.push(0,0,.117).lean(t*.046).tip(PI*.25);
        d.box(0,0,0,.221,.243,.247,GOLD);
        d.pop();
    }

    static void around(FairPaint d,double t,boolean evening,boolean close,EighthTurn.Circle guest){
        double pass=pow(sin(PI*t/54.),8);
        int current=guest==null?8:guest.now((long)floor(t));
        var f=guest==null?null:guest.partner();
        int silk=f==null?0:f.colour();
        for(int j=0;j<8;j++){
            double a=j*PI/4;
            int ink=ButtonFolk.get(j+49).colour();
            double wave=sin(.117*t-j);
            d.push(0,0,0).yaw(a);
            d.push(0,4.09+.036*wave,.765+.138*pass).scale(j%2==0?.714:.641);
            if(close)flower(d,ink,t,pass);
            else d.box(0,0,0,.54,.56,.27,ink);
            d.pop();
            double tip=5.1+.113*cos(.137*t+j)-.253*pass;
            rod(d,GOLD,.053,0,6.22,5.657,.161*wave,tip,5.657);
            d.push(.161*wave,tip,5.657).lean(-wave*.214).yaw(.047*t);
            turn(d,6,GOLD,-.41,.019,-.11,.227,.165,.173,.227,.034);
            turn(d,6,pass>.68?CANDLE:ink,-.36,.056,-.126,.256,.108,.223,.179,.125);
            d.box(0,-.417,0,.092,.141,.081,SILK);
            d.pop();
            if(evening || guest!=null){
                double k=t*.071+j*2.43;
                for(int petal=0;petal<(close?6:2);petal++){
                    double u=t/89+j*.418+petal*.316;
                    u-=floor(u);
                    double v=k-1.886*petal;
                    double w=.03+.084*sin(PI*u);
                    d.push(sin(v),5.317-4.282*u+.192*cos(v),1.22+4.999*u).yaw(k).lean(v);
                    d.box(0,0,0,w,w*.655,w*.472,petal%2==0?ink:CANDLE);
                    d.pop();
                }
            }
            d.pop();
        }
        if(current<8){
            int n=min(7,current+(guest.hit(current)?1:0));
            for(int j=0;j<8;j++){
                d.push(0,0,0).yaw(guest.angle(j));
                if(guest.hit(j)){
                    d.push(0,.061,5.991).tip(-PI*.5).scale(.583);
                    flower(d,silk,t,.903);d.pop();
                }else if(j==n){
                    double left=guest.due(j)-t;
                    boolean live=abs(left)<=EighthTurn.GRACE;
                    double rise=clamp(1-max(0,left)/42.,0,1);
                    d.push(0,0,5.991).yaw(PI*.5*f.way());
                    int light=live?0x9affed:CANDLE;
                    for(int s:SIDES){
                        shoe(d,t,s,silk,light,rise);
                        double a=sin(t*.244+s*1.289);
                        d.push(.669*s,1.072+.429*a,.601).yaw(-.071*t).scale(.23+.061*a);
                        flower(d,light,t,rise);
                        d.pop();
                    }
                    d.pop();
                    d.push(0,1.291+.31*sin(t*.251),6.848).yaw(PI-.353*sin(t*.134)).scale(.749);
                    flower(d,silk,t,rise);d.pop();
                    double dy=3.737-1.91*rise;
                    for(int i=0;i<11;i++){
                        double u=i/10.;
                        double x=.152*sin(9*u+t*.079);
                        d.push(x,dy+.204*i,6.848+.087*i).lean(.79).yaw(t*.157);
                        double size=.157-.082*u;
                        d.box(0,0,0,size,size,.079,i%2==0?light:silk);
                        d.pop();
                    }
                }
                d.pop();
            }
        }
    }

    private static void shoe(FairPaint d,double t,int s,int ink,int light,double rise){
        double lift=.108*(1-rise)*max(0,s*sin(t*.164));
        d.push(s*.317,.058+lift,s*.138).yaw(s*.219);
        d.box(0,.021,0,.42,.069,.811,GOLD);
        d.box(0,.091,-.084,.41,.133,.713,ink);
        d.box(0,.094,.347,.282,.148,.157,ink);
        d.box(0,.085,.151,.274,.145,.353,OXIDE);
        d.box(0,.119,-.413,.313,.173,.216,ink);
        for(int i:SIDES){
            d.push(i*.069,.218,-.143).yaw(i*.712);
            d.box(0,0,0,.318,.074,.102,light);
            d.pop();
        }
        d.box(0,.258,-.159,.112,.113,.113,CANDLE);
        d.pop();
    }
}
