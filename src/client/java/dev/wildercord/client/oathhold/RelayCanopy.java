package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.PostHouse;

/** Stretched cloth with a loose edge. The upper edge of each scallop
 * follows the end of its own roof panel, including when the wind lifts it. */
final class RelayCanopy {
    private RelayCanopy(){}
    static void draw(FairPaint d,PostHouse h,int dye,boolean desk,int lod,double t,boolean night){
        int w=desk?3:2;
        int n=w*4+3;
        double half=w+.972,span=half*2/n;
        for(int s:SIDE){
            double x=s*w;
            d.box(x,3.479,2,1.047,1.052,1.067,RIM);
            d.box(x,3.5,2,1.087,.193,1.086,GOLD);
            d.box(x,.894,2,1.064,.22,1.064,COPPER);
            d.box(x,1.941,2,1.032,1.751,1.032,0x663328);
            d.box(x,1.94,2.539,.307,1.721,.131,BRASS);
            stone(d,dye,x,3.501,2.534,.621,.8);
            rod(d,OXIDE,.211,x,2.751,2.264,x,4.706,3.312);
            d.box(x,4.461,2.631,.231,.319,1.624,RUSSET);
            if(lod>0){
                d.box(x-s*.635,4.142,2.418,.198,.493,.332,GOLD);
                stem(d,COPPER,.871,5,x,2.88,2.519,.071,x-.252*s,3.35,2.613,.102,
                    x-.753*s,3.868,2.533,.078,x-1.07*s,4.22,2.42,.073);
            }
        }
        // Cross section from ridge to bar. Keep the stone and wood
        // scaffold entirely beneath the slope on both ends.
        for(int end:SIDE){
            d.push(0,0,0).scale(1,1,end);
            for(int i=0;i<n;i++){
                int c=(i&1)==0?dye:SNOWCAP;
                double x=-half+span*i,up=.063*sin(t*.082+i*.26+end);
                var a=d.pos(x,6.829,0);
                var b=d.pos(x+span,6.829,0);
                for(int j=1;j<=5;j++){
                    double z=switch(j){case 1->.885;case 2->1.56;case 3->2.074;case 4->2.577;default->3.341;};
                    double y=switch(j){case 1->6.469;case 2->6.062;case 3->5.611;case 4->5.056;default->4.812;};
                    y+=j==5?up*.293:0;
                    var lo=d.pos(x,y,z);
                    var hi=d.pos(x+span,y,z);
                    d.panel(a,b,hi,lo,tone(c,256-j*13));
                    if(lod>0)d.thread(a,lo,.022,tone(c,164));
                    a=lo;b=hi;
                }
                double y=4.812+up*.293;
                double near=3.379+up;
                var mid=d.pos(x+span*.5,y-.756-.036*cos(i),near+.037);
                var lo=d.pos(x,y-.564,near);
                var hi=d.pos(x+span,y-.564,near);
                d.panel(a,b,hi,lo,c);
                d.panel(lo,hi,mid,mid,tone(c,218));
                d.thread(lo,mid,.039,HONEY);
                d.thread(mid,hi,.039,HONEY);
                if(lod>0 && i%2==0)d.box(x+span*.5,y-.794,near+.043,.112,.178,.119,GOLD);
            }
            d.box(0,4.799,3.342,half*2+.144,.119,.111,BRASS);
            d.pop();
        }
        d.box(0,6.841,0,half*2+.192,.131,.156,GOLD);
        // Small gilt scrolls on the gables and a weather vane.
        for(int s:SIDE){
            d.push(s*half,0,0).yaw(s*PI/2);
            var a=d.pos(-3.34,4.814,0);
            var b=d.pos(3.34,4.814,0);
            for(int k:SIDE){
                var apex=d.pos(0,6.815,0);
                var first=d.pos(1.556*k,6.047,0);
                var corner=d.pos(2.569*k,5.036,0);
                var e=d.pos(0,4.8,0);
                d.panel(apex,first,corner,e,dye);
                d.panel(e,corner,k<0?a:b,k<0?a:b,dye);
                d.thread(apex,first,.051,GOLD);d.thread(first,corner,.051,GOLD);
                d.thread(corner,k<0?a:b,.049,GOLD);
            }
            d.box(0,4.769,.039,6.731,.123,.163,GOLD);
            if(lod>0){
                d.push(0,5.576,.068);
                if(desk)EnvelopeRack.envelope(d,.943,h.ordinal()%2==0?VERMILION:PEACOCK,true);
                else OatCart.drop(d,.616);
                d.pop();
            }
            d.pop();
        }
        d.box(0,7.169,0,.089,1.391,.097,BRASS);
        d.push(0,7.625,0).yaw(.449+.223*sin(t*.034+h.ordinal()));
        if(desk){
            plume(d,HONEY,GOLD,-.184,0,0,.923,.494,.061,.425,.194,lod>0);
            plume(d,HONEY,GOLD,-.184,0,0,-.774,.331,.012,.326,-.284,lod>0);
            d.box(.279,-.043,.04,1.681,.073,.075,HONEY);
        }else glint(d,0,0,0,.418,CANDLE);
        d.pop();
        d.stallLight(night);
    }
}
