package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GateLivery;
import static dev.wildercord.client.oathhold.HighBadges.*;

/** A pair at each end of the vault and another under each stone bracket.
 * The joint stays at the socket. The glass, shades, cap and chain all
 * swing together, with a short delay for the fringe. */
final class ProcessionalLights {
    private ProcessionalLights(){}
    static void hang(FairPaint d,GateLivery g,Silk m,double time,boolean dark,int lod){
        for(int side:SIDE){
            double p=time*.021+side*1.391;
            for(int end:SIDE){
                boolean stair=g.stair() && end<0;
                double r=end<0?.847:.719;
                d.push(side*6,18.04,5*end);
                pendulum(d,m,(stair?4.19:end<0?7.63:6.516),r,p+end*.211,dark,lod);
                d.pop();
            }
            if(g.stair())continue;
            int s=side*9;
            d.box(s,16.693,-8.937,.422,.477,2.249,STEEL);
            d.box(s,16.907,-8.919,.236,.124,2.274,COPPER);
            beam(d,HONEY,.248,.26,s,16.479,-9.784,s,15.274,-8.082);
            d.box(s,16.693,-10.049,.57,.59,.552,GOLD);
            d.push(s,16.48,-9.821);
            pendulum(d,m,6.738,1.135,p+.918,dark,lod);
            d.pop();
        }
    }

    private static void pendulum(FairPaint d,Silk dye,double drop,double r,double t,boolean dark,int lod){
        d.stallLight(dark);
        d.push(0,0,0).tip(.018*cos(t*.815)).lean(.033*sin(t));
        double chain=drop-2.363*r;
        d.box(0,-chain*.5,0,.092,chain+.083,.084,BRASS);
        if(lod==2){
            int n=(int)ceil(chain/.397);
            for(int i=0;i<n;i++){
                d.push(0,-(i+.5)*chain/n,0).yaw(i%2==0?0:PI*.5);
                for(int s:SIDE)d.box(.096*s,0,0,.052,chain/n,.066,HONEY);
                d.box(0,chain/n*.5,0,.227,.076,.088,COPPER);
                d.pop();
            }
        }else if(lod>0)for(double h=.145;h<chain;h+=.467)d.box(0,-h,0,.194,.149,.194,CANDLE);
        d.push(0,-drop,0).scale(r).yaw(.111+.098*cos(t*.44));
        int n=8;
        turn(d,n,STEEL,-1.83,0,-1.601,.281,-1.142,.847,-.991,.91);
        turn(d,n,GOLD,.978,1.124,1.167,1.124,1.245,.894);
        turn(d,n,dye.shade(),1.237,.92,1.392,.895,1.833,.337,1.888,.314,1.963,.172);
        turn(d,n,BRASS,1.944,.19,2.158,.213,2.253,.173,2.467,.048,2.535,0);
        if(lod>0){
            rim(d,1.331,.944,.068,.031,CANDLE,n);
            rim(d,-1.509,.504,.119,.049,BRASS,n);
        }
        // Hot cores remain bright after sunset. The deep rails are lit
        // by the street so the shape stays legible against the sun.
        glow(d);
        double flare=.54+.46*cos(t*6.183);
        turn(d,n,dye.glass(),-1.06,.793,-.4,.829,.559,.832,1.087,.794);
        for(int i=0;i<n;i++){
            d.push(0,0,0).yaw(i*PI/4);
            if(lod>0){
                rod(d,BRASS,.056,0,1.307,.949,0,1.832,.38);
                rod(d,GOLD,.063,0,-1.613,.296,0,-1.128,.911);
            }
            d.box(0,0,.861,.132,2.183,.164,OXIDE);
            if(lod>0)d.box(0,.02,.955,.076,2.043,.028,CANDLE);
            d.yaw(PI/8);
            double h=.513+.116*flare;
            d.box(0,-.426,.775,.476,1.119,.038,brighten(dye.glass(),146));
            if(lod>0){
                d.push(0,.188,.812).scale(1,1.41,1).lean(PI/4);
                d.box(0,0,0,.406,.406,.05,BRASS);
                d.box(0,0,.044,.231,.231,.065,LIGHT);
                d.pop();
                d.box(0,-.612,.811,.298,h,.062,SNOWCAP);
                d.box(0,.772,.747,.095,.44,.106,BRASS);
            }
            d.pop();
        }
        d.stallLight(dark);
        rim(d,-1.065,1.034,.221,.044,GOLD,n);
        turn(d,n,HONEY,-1.851,.138,-1.765,.241,-1.642,.24,-1.571,.351);
        if(lod>0){
            rim(d,1.031,1.14,.077,.027,CANDLE,n);
            rim(d,-.978,1.027,.061,.027,CANDLE,n);
        }
        if(lod>0)tassel(d,dye.dye(),0,-1.776,0,1.715,.16*sin(t-.34));
        else d.box(0,-2.57,0,.212,1.648,.212,dye.dye());
        d.pop();d.pop();
    }
}
