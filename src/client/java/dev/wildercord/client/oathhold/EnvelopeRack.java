package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.PostHouse;

/** In the public view the boxes on the counter rock from one end of
 * the beam to the other. Both trays swing from the actual moving eyes. */
final class EnvelopeRack {
    private EnvelopeRack(){}
    static void envelope(FairPaint d,double w,int seal,boolean fine){
        d.push(0,0,0).scale(w);
        d.box(0,0,0,1,.649,.072,0xffd790);
        d.box(0,.011,.023,.984,.593,.053,SNOWCAP);
        for(int s:SIDE){
            beam(d,0x954620,.033,.035,s*.472,.281,.058,0,-.052,.059);
            if(fine)beam(d,0xd6a362,.019,.022,s*.433,-.283,.057,0,-.012,.053);
        }
        if(fine)oval(d,seal,0,-.058,.094,.117,.128,.064,7);
        else d.box(0,-.058,.094,.203,.217,.06,seal);
        d.pop();
    }
    static void packet(FairPaint d,double x,double y,double z,double w,double h,double angle,int silk,boolean fine){
        d.push(x,y,z).yaw(angle).scale(w,h,w);
        d.box(0,.504,0,1,1,.82,0xeeb665);
        d.box(0,.991,0,1.045,.091,.866,SILK);
        d.box(0,.513,0,.086,1.096,.881,silk);
        d.box(0,.519,0,1.069,1.089,.086,silk);
        if(fine){
            d.box(0,1.082,0,.144,.088,.188,BRASS);
            d.push(.246,.652,.423).lean(.1);
            envelope(d,.273,CLARET,false);
            d.pop();
        }
        d.pop();
    }

    private static void balance(FairPaint d,double t,int ink,int lod){
        int n=lod>1?10:6;
        d.push(1.487,1.054,2.132);
        turn(d,n,GOLD,0,.257,.041,.247,.092,.219,.134,.091,.188,.074,.259,.032,1.073,.026);
        d.box(0,.197,0,.169,.094,.164,RIM);
        oval(d,HONEY,0,1.072,0,.094,.123,.108,7);
        double a=.187*sin(.082*t)+.046*cos(.188*t);
        d.push(0,1.064,.106).lean(a);
        d.box(0,0,0,1.483,.059,.086,HONEY);
        d.box(0,.071,0,.064,.356,.081,GOLD);
        for(int s:SIDE){
            d.push(s*.657,0,0).lean(-a+.043*sin(.154*t-.81));
            if(lod>0)oval(d,GOLD,0,.022,0,.068,.066,.073,6);
            for(int i=0;i<3;i++){
                double v=2*PI*i/3;
                d.line(0,0,0,.206*cos(v),-.638,.206*sin(v),.012,GOLD);
            }
            turn(d,n,COPPER,-.739,0,-.69,.154,-.649,.213,-.603,.228,-.61,0);
            rim(d,-.621,.233,.031,.011,CANDLE,n);
            if(s<0)packet(d,0,-.591,0,.264,.223,.14,ink,lod==2);
            else turn(d,6,STEEL,-.6,.089,-.455,.082,-.429,.049,-.378,.047,-.364,0);
            d.pop();
        }
        d.pop();d.pop();
    }

    static void draw(FairPaint d,PostHouse h,int ink,int lod,double t,boolean night){
        int wax=h==PostHouse.SUN?VERMILION:h==PostHouse.LION?BLUE:h==PostHouse.BELL?PLUM:PEACOCK;
        d.box(0,1.02,2,5.22,.094,1.157,0x904427);
        d.box(0,.953,2.552,5.322,.096,.116,HONEY);
        d.box(0,.497,2.531,1.702,.917,.05,ink);
        for(int s:SIDE)d.box(.847*s,.496,2.549,.052,.952,.052,GOLD);
        d.push(0,.489,2.58);
        envelope(d,.949,wax,lod>0);
        d.pop();
        // Rows of pigeonholes, including the open slot above the scale.
        d.box(0,1.911,-1.451,4.87,2.467,.176,0x351d24);
        for(int i=0;i<4;i++)d.box(0,.711+.793*i,-1.287,5.111,.102,.513,COPPER);
        for(int j=-2;j<=2;j++){
            d.box(1.016*j,.344,-1.303,.918,.431,.192,RUSSET);
            d.box(1.016*j,.341,-1.172,.19,.097,.118,HONEY);
            for(int i=0;i<3;i++){
                if(j==1 && i==1)continue;
                d.push(1.013*j,1.105+.793*i,-1.179).tip(-.163).lean(.082*sin(i*4+j));
                envelope(d,.83,(i*4+j+3+h.ordinal())%4==0?GOLD:wax,lod>1);
                d.pop();
            }
        }
        for(int j=0;j<=5;j++)d.box((j-2.5)*1.013,1.914,-1.235,.084,2.49,.474,0x974926);
        d.push(0,3.429,-1.298);
        HighBadges.badge(d,h.gate.face(),.64,t,lod);
        d.pop();
        for(int j=0;j<4;j++){
            packet(d,-1.898+.057*j,1.071+.31*j,2,.523,.296,-.137+.091*j,ink,lod>0);
            packet(d,-5.181+j%2,1.044+j/2*.682,.934,.821,.642,.127-.142*j,ink,lod==2);
        }
        if(lod>0){
            balance(d,t,ink,lod);
            // An ink pot with the counterfoil and pen left out.
            d.push(-.904,1.069,2.043);
            turn(d,8,INDIGO,0,.106,.183,.141,.244,.076,.28,.081);
            rim(d,.277,.099,.055,.017,HONEY,8);
            plume(d,SNOWCAP,HONEY,0,.165,0,-.315,.899,.047,.253,-.527,lod==2);
            d.pop();
            d.push(-.374,1.137,2.108).yaw(-.144).tip(-PI/2);
            envelope(d,.655,wax,true);
            d.pop();
        }
        d.box(3.021,1.041,0,1.107,.13,2.981,0xc38244);
        d.box(3.541,.972,0,.081,.077,3.001,HONEY);
        // A smaller sorting rack turns to the pavement.
        d.push(3.013,1.178,-.519).yaw(PI/2);
        d.box(0,.628,0,1.71,1.387,.174,0x573228);
        for(int i=0;i<2;i++)for(int j:SIDE){
            d.push(.396*j,.353+.577*i,.162);
            envelope(d,.679,wax,lod>1);
            d.pop();
        }
        for(int i=0;i<3;i++)d.box(0,.031+.58*i,.171,1.711,.059,.22,COPPER);
        d.pop();
        packet(d,3.119,1.11,.856,.583,.416,.152,ink,lod>0);
        d.stallLight(night);
    }
}
