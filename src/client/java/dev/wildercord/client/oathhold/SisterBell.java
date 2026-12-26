package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Bell, yoke and clapper turn on two distinct bearings. */
final class SisterBell {
    private SisterBell(){}
    static void draw(FairPaint d,double wind,double age,boolean near){
        double decay=span(age,0,7,36,180)*exp(-max(0,age)*.009);
        double swing=.003*sin(wind*PI/50)+.312*decay*sin(age*PI/21);
        double knock=.411*decay*sin(age*PI/21-1.65);
        d.push(0,19.43,4).tip(swing);
        d.box(0,-.31,0,6.06,.67,.8,OXIDE);
        d.box(0,-.08,0,5.98,.12,.899,GOLD);
        for(int s=-1;s<=1;s+=2){
            d.box(2*s,-.41,0,.67,1.09,1.08,STEEL);
            d.box(2*s,-.38,.584,.427,.427,.268,GOLD);
            d.box(2.99*s,-.331,0,.194,.891,1.032,COPPER);
            d.box(1.164*s,-1.117,0,.34,1.725,.824,OXIDE);
            d.box(1.178*s,-1.029,.442,.13,1.49,.123,CANDLE);
            d.push(1.682*s,-1.394,0).lean(s*.39);
            d.box(0,0,0,.311,1.842,.422,COPPER);
            d.pop();
        }
        d.box(0,-1.252,0,1.09,1.478,1.134,COPPER);
        d.box(0,-1.404,0,1.242,.31,1.283,CANDLE);
        cast(d,near?32:16,near);
        d.push(0,-2.74,0).tip(knock);
        turn(d,12,RUSSET,-8.621,.258,-7.77,.183,-1.07,.249,-.93,.59,.073,.896);
        for(int k=0;k<5;k++)rim(d,-1.855-k*1.451,.326,.205,.15,COPPER,12);
        turn(d,12,DARK,-10.43,0,-10.163,.337,-9.33,.37,-8.47,.151,-1.1,.116,0,.471);
        turn(d,12,COPPER,-9.93,.36,-9.54,.768,-9.174,.844,-8.472,.4,-8.421,.184);
        rim(d,-9.376,.865,.24,.138,GOLD,12);
        rim(d,-10.14,.414,.237,.121,GOLD,12);
        d.pop();
        d.pop();
        if(near){
            coals(d,wind);
            if(age>10 && age<140)shard(d,age-10);
        }
    }

    private static void cast(FairPaint d,int n,boolean near){
        turn(d,n,OXIDE,-9.72,4.32,-9.447,4.29,-9.22,4.121,-8.7,3.786,-8.3,3.574);
        turn(d,n,COPPER,-8.3,3.574,-7.4,3.312,-6.3,3.063,-4.2,2.808,-3.484,2.762,
            -3.191,2.644,-2.61,2.406,-2.32,2.026,-2.138,1.378,-1.935,.87,-1.857,0);
        turn(d,n,DARK,-2.69,0,-2.923,1.94,-3.61,2.191,-7,2.654,-8.266,3.014);
        turn(d,n,OXIDE,-8.266,3.014,-8.604,3.228,-8.964,3.398);
        turn(d,n,RUSSET,-8.964,3.398,-9.084,3.451);
        turn(d,n,DARK,-9.084,3.451,-9.531,3.75,-9.68,3.868);
        turn(d,n,OXIDE,-9.68,3.868,-9.844,3.96,-9.846,4.198,-9.72,4.32);
        rim(d,-9.564,4.431,.515,.255,GOLD,n);
        rim(d,-9.221,4.195,.113,.106,CANDLE,n);
        rim(d,-8.794,3.942,.16,.145,COPPER,n);
        rim(d,-8.211,3.679,.214,.159,GOLD,n);
        rim(d,-7.835,3.573,.179,.166,GOLD,n);
        rim(d,-4.354,2.944,.261,.171,GOLD,n);
        rim(d,-4.018,2.922,.136,.151,CANDLE,n);
        rim(d,-3.353,2.905,.419,.326,GOLD,n);
        rim(d,-2.341,2.171,.302,.399,COPPER,n);
        // Sun seals slant to follow the wall instead of floating vertically.
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            d.push(0,-6.123,3.093).tip(-.144);
            sun(d,1.52,near?16:8);
            d.pop();
            d.pop();
        }
        if(!near)return;
        for(int i=0;i<32;i++){
            d.push(0,0,0).yaw(i*PI/16);
            d.push(0,-3.65,2.777).lean(PI/4);
            d.box(0,0,0,.345,.345,.096,i%2==0?OXIDE:GOLD);
            d.pop();
            d.push(0,-8.69,3.88).tip(-.521).lean(PI/4);
            d.box(0,0,0,.46,.46,.137,COPPER);
            d.box(0,0,.031,.286,.286,.17,DARK);
            d.box(0,0,.098,.171,.171,.146,GOLD);
            d.pop();
            if(i%8==4){
                d.push(0,-6.128,3.104).tip(-.147);
                d.box(0,0,0,.131,3.04,.149,OXIDE);
                d.box(0,0,.111,.056,2.831,.093,GOLD);
                Theatre.star(d,0,0,.171,.652,CANDLE);
                d.pop();
            }
            if(i%4==0){
                d.push(0,-2.43,2.109).tip(-.926);
                d.box(0,0,0,.322,1.863,.185,OXIDE);
                d.box(0,0,.113,.13,1.98,.131,GOLD);
                d.pop();
            }
            d.pop();
        }
    }

    // The last fragment of the original mould rattles loose, bounces
    // on the inlay and cools in the ring of light.
    private static void shard(FairPaint d,double a){
        double h=a<14?7.37*(1-a*a/196):a<24?1.32*sin((a-14)*PI/10):a<30?.424*sin((a-24)*PI/6):0;
        double size=span(a,0,5,94,130);
        d.push(.74+step(a,0,30)*1.09,1.351+h,4+step(a,0,29)*4.091)
            .scale(size).yaw(min(33,a)*.212).lean(min(a,28)*.337);
        d.box(0,0,0,.738,.473,.532,a<42?0xee5421:RUSSET);
        d.box(.181,.128,0,.423,.381,.473,GOLD);
        Theatre.star(d,-.084,0,.249,.203,CANDLE);
        d.pop();
        for(int i=0;i<28;i++){
            double u=(a-13-i*.252)/26;
            if(u<0 || u>=1)continue;
            double r=u*(2.667+i%4);
            d.box(1.5+sin(i*2.733)*r,1.131+u*(1-u)*(4+i%8),6.704+cos(i*2.733)*r,
                .061,.198,.061,i%2==0?GOLD:0xff5412);
        }
    }

    private static void coals(FairPaint d,double t){
        for(int i=0;i<32;i++){
            double u=(t/60+i*.321)%1;
            d.box(12*(i%2==0?1:-1)+1.548*sin(i*25+.28*cos(u*5)),2.574+3.96*u,2.942+.542*sin(u*6+i),
                .055,.117,.055,u<.34?CANDLE:u<.66?0xffaa12:0xff4110);
        }
    }
}
