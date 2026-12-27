package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;


/** Two sugar swans bow until their necks make a heart. The bakery
 * bakes the building itself in three tiers. Each gets a different
 * rhythm of candles, paper flowers and piped buttercream. */
final class WeddingSwans {
    private WeddingSwans(){}
    private static final int CREAM=0xfff7d9,PEARL=0xffecc0,ROSE=0xff8397,
        BERRY=0xb92956,LEAF=0x42835c,PINK=0xffb5ae,INK=0x301627,CORAL=0xf55064;
    private static final int[] BOTH={-1,1};
    static void draw(FairPaint d,double t,boolean near,boolean dark){
        for(int i=0;i<3;i++)edge(d,t,i,near,dark);
        d.push(0,26.183,-.171);
        for(int s:BOTH){
            d.push(0,0,0).yaw(s<0?PI:0);
            swan(d,t,near);
            d.pop();
        }
        d.pop();
        if(near)counter(d,t,dark);
    }
    private static void swan(FairPaint d,double t,boolean near){
        double beat=sin(t*.043);
        d.push(5.26,.024,0);
        turn(d,14,GOLD,-.457,.021,-.126,2.588,.421,2.144,1.591,1.234,1.77,1.418);
        oval(d,PEARL,0,2.136,0,3.49,1.778,2.397,14);
        oval(d,CREAM,-.42,2.513,0,3.391,1.791,2.445,16);
        for(int j=0;j<3;j++){
            d.push(2.867,2.344,(j-1)*1.16).lean(.393+abs(j-1)*.2);
            oval(d,j==1?GOLD:PEARL,1.723,0,0,3.225,.76,.717,9);
            d.pop();
        }
        for(int s:BOTH){
            d.push(0,3.03,1.46*s).lean(.411+beat*.098).tip(s*(.198+.082*beat));
            for(int j=0;j<8;j++){
                double h=4.11+j*.64;
                d.push(.421-j*.237,0,0).lean(j*.179-.426);
                oval(d,GOLD,h*.51,0,s*.049,h*.519,.744,.424,8);
                oval(d,CREAM,h*.482,.079,s*.226,h*.49,.596,.434,8);
                if(near)rod(d,PEARL,.171,.093,0,s*.561,h*.934,.029,.432*s);
                d.pop();
            }
            for(int j=0;j<7;j++){
                d.push(-.09,0,s*.53).lean(j*.211-.471);
                oval(d,j%2==0?GOLD:CANDLE,2.23,-.173,s*.03,2.14,.667,.393,8);
                oval(d,j%2==0?PEARL:CREAM,2.117,-.132,s*.301,2.066,.538,.314,8);
                d.pop();
            }
            oval(d,CREAM,.027,.037,s*.774,1.723,1.091,.918,12);
            d.pop();
        }
        d.pop();
        double draw=step(.5+.5*sin(t*.033),.04,.923);
        double x=0,y=0;
        for(int i=0;i<=20;i++){
            double q=i/20.;
            x=2.89+2.652*sin(PI*q)-.941*q+1.146*q*(1-draw);
            y=2.628+6.608*q+2.119*pow(sin(PI*q*.757),2)+(.86-draw)*q*q;
            double w=.664+.41*pow(1-q,3);
            oval(d,CREAM,x,y,0,w,.91,w,near?10:7);
        }
        d.push(x,y,0).lean(draw*.463);
        oval(d,CREAM,-.142,.038,0,1.616,1.109,1.026,14);
        for(int s:BOTH){
            oval(d,INK,-.476,.051,s*.934,.39,.453,.186,10);
            d.box(-.549,.19,s*1.127,.205,.199,.123,CREAM);
        }
        d.push(-1.294,-.298,0).lean(1.832);
        turn(d,10,COPPER,-.452,.436,.224,.537,.426,.45,1.177,.052);
        d.pop();
        d.push(.184,1,0).lean(-.166);
        turn(d,10,GOLD,-.1,.667,.37,.642,.521,.777);
        for(int i=0;i<5;i++){
            d.push(0,0,0).yaw(i*PI*2/5);
            rod(d,GOLD,.169,0,.238,.54,0,.955,.811);
            d.box(0,1.031,.819,.344,.337,.351,CANDLE);
            d.pop();
        }
        d.pop();d.pop();
    }

    private static void flower(FairPaint d,double size,int paint,boolean near){
        d.push(0,0,0).scale(size);
        for(int j=0;j<6;j++){
            d.push(0,0,0).lean(j*PI/3);
            d.box(.252,1.022,-.111,.642,.919,.307,LEAF);
            oval(d,paint,0,.689,.161,.497,.612,.311,7);
            if(near)d.box(0,.465,.514,.218,.461,.132,PINK);
            d.pop();
        }
        oval(d,GOLD,0,0,.427,.476,.492,.416,8);
        d.pop();
    }

    private static void edge(FairPaint d,double t,int i,boolean near,boolean dark){
        double radius=15-i*4+1.716;
        int n=16-4*i;
        d.push(0,9.31+i*8,0);
        for(int j=0;j<n;j++){
            double a=2*PI*(j+.5)/n;
            d.push(0,0,0).yaw(a);
            d.push(0,.174,radius);
            flower(d,1.102,j%3==0?CORAL:ROSE,near);
            if(near)for(int s:BOTH){
                d.push(0,0,0).lean(s*.36);
                d.box(.284*s,-1.486,-.19,.526,2.211,.318,BERRY);
                d.box(.284*s,-1.375,.021,.291,2.122,.186,ROSE);
                d.pop();
            }
            d.pop();
            if(j%2==i%2 && (i>0 || j!=7 && j!=8))candle(d,t+j*71,radius-1.552,near,dark);
            d.pop();
            for(int h=0;h<2;h++){
                int m=near?10:6;
                var last=d.pos(radius*sin(a),-.18-h*.411,radius*cos(a));
                for(int k=1;k<=m;k++){
                    double u=(double)k/m;
                    double at=a+u*2*PI/n;
                    double y=-.18-h*.411-(.939+.453*h)*sin(PI*u);
                    var next=d.pos(radius*sin(at),y,radius*cos(at));
                    d.thread(last,next,h==0?.326:.193,h==0?CREAM:PINK);
                    if(near && h==1 && k%2==1)
                        d.box(radius*sin(at),y-.373,radius*cos(at),.249,.256,.256,GOLD);
                    last=next;
                }
            }
        }
        d.pop();
    }

    private static void candle(FairPaint d,double t,double z,boolean near,boolean dark){
        d.push(0,.299,z);
        turn(d,10,COPPER,-.317,.751,.412,.833,.968,.571);
        turn(d,10,CREAM,.856,.598,3.807,.612,3.81,.01);
        rim(d,1.214,.678,.34,.091,GOLD,12);
        d.box(0,3.731,0,.106,.832,.136,INK);
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        d.push(0,3.952,0).lean(.17*sin(t*.12)).scale(1,1+.104*cos(t*.19),1);
        turn(d,8,0xf98e17,0,0,.396,.382,1.811,.031);
        oval(d,CANDLE,-.02,.633,.157,.308,.659,.218,8);
        d.pop();d.stallLight(dark);
        d.pop();
    }

    private static void counter(FairPaint d,double t,boolean dark){
        for(int s:BOTH){
            d.push(3*s,3.456,5);
            for(int j=0;j<2;j++){
                double r=.421-.116*j;
                turn(d,12,j==1?CREAM:ROSE,.255*j,r,.291+.255*j,r,.31+.255*j,.01);
                rim(d,.304+.255*j,r+.019,.071,.022,j==0?CREAM:PINK,12);
            }
            for(int i=0;i<6;i++){
                double a=i*PI/3;
                d.push(.229*sin(a),.576,.229*cos(a)).yaw(a);
                flower(d,.063,i%2==1?BERRY:ROSE,false);
                d.pop();
            }
            d.pop();
        }
        for(int s:BOTH){
            d.push(s*.99,27.481,2.031);
            flower(d,.314+.03*sin(t*.074),CORAL,true);
            d.pop();
        }
    }
}
