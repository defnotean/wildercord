package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.OpenHouses;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

/** A guild mark is a small moving sculpture, visible on the way home
 * as well as on the way out. The hooks and scrolled brackets project
 * at right angles to the upper storeys of the house. */
final class SignMaker {
    private SignMaker(){}
    static final int DUSK=0x281127, SUN=0xffcc3e, MARIGOLD=0xff8711, SHELL=0xfff2b8,
        LACQUER=0xd41b38, MALT=0x944022, MINT=0x3bffc3, TEAL=0x026770, SEA=0x0769cc;
    static void hang(FairPaint d,OpenHouses h,double t,int k){
        d.push(3.031,5.436,1.433).yaw(-PI*.5);
        d.box(.573,.026,0,1.637,.116,.138,OXIDE);
        d.box(.574,.089,0,1.63,.049,.157,SUN);
        d.box(.081,-.218,0,.141,.757,.273,GOLD);
        d.box(.081,-.211,0,.16,.572,.213,MALT);
        rod(d,GOLD,.091,.136,-.437,0,.848,.023,0);
        if(k>0){
            ring(d,0,.474,-.117,0,.13,.023,10,GOLD);
            ring(d,0,.224,-.266,0,.092,.028,9,SUN);
            ring(d,0,1.29,-.023,0,.118,.026,10,GOLD);
            d.box(1.28,-.024,0,.143,.139,.156,MARIGOLD);
        }
        d.pop();
        double wind=.037*sin(t*.048+h.id())+.023*sin(.124*t);
        double length=switch(h.job()){
            case 0->.764;
            case 1->.658;
            case 2->.49;
            case 3->.648;
            case 4->.969;
            case 5->.677;
            case 6->.584;
            case 7->.885;
            default->.975;
        };
        d.push(3.031,5.401,1.992).lean(wind).yaw(PI*.5+.277*sin(.029*t)+.112*h.face());
        double drop=1.279;
        double size=.717+.021*h.colour();
        double line=drop-length*size;
        if(k>0){
            for(int i=0;i<4;i++){
                d.push(0,-(i+.5)*line/4,0).yaw(PI*.5*i).scale(.073,line*.194,.073);
                ring(d,0,0,0,0,.891,.206,8,i%2==0?GOLD:MARIGOLD);
                d.pop();
            }
        }else d.box(0,-.5*line,0,.066,line,.066,GOLD);
        d.push(0,-drop,0).scale(size);
        // Double bridle on the hollow knots, the curled tail and
        // the moon. There is no material directly under those hooks.
        if(h.job()==0 || h.job()==4){
            double w=h.job()==0?.332:.239;
            for(int s:PAIR)rod(d,GOLD,.033,0,length+.016,0,s*w,h.job()==0?.596:s<0?.489:.813,0);
        }
        dot(d,SUN,0,length,0,.064);
        emblem(d,h.job(),t,k);
        d.pop();d.pop();
    }
    static void emblem(FairPaint d,int i,double t,int k){
        switch(i){
            case 0->BakeSign.pretzel(d,t,k);
            case 1->BakeSign.scissors(d,t,k);
            case 2->BakeSign.snail(d,t,k);
            case 3->ForgeSign.boar(d,t,k);
            case 4->ForgeSign.squirrel(d,t,k);
            case 5->ForgeSign.globe(d,t,k);
            case 6->MoneySign.carp(d,t,k);
            case 7->MoneySign.scales(d,t,k);
            case 8->MoneySign.moon(d,t,k);
            default->throw new IllegalArgumentException("Unknown shop");
        }
    }
    // A closed ring with an inside wall, in the plane of the sign.
    static void ring(FairPaint d,double lean,double x,double y,double z,double r,double w,int n,int ink){
        d.push(x,y,z).lean(lean).tip(PI*.5);
        turn(d,n,ink,-w,r-w*.61,-w,r+w*.56,-w*.46,r+w,w*.46,r+w,w,r+.47*w,
            w,r-.49*w,.39*w,r-w,-w*.48,r-w,-w,r-w*.61);
        d.pop();
    }
    static void dot(FairPaint d,int ink,double x,double y,double z,double r){
        d.push(x,y,z).lean(PI/4);
        d.box(0,0,0,r*1.41,r*1.41,r*1.41,ink);
        d.pop();
    }
    static void bead(FairPaint d,double x,double y,double z,double r,int k){
        d.push(x,y,z);
        if(k==0)d.box(0,0,0,r*1.41,r*1.77,r,DUSK);
        else{
            oval(d,DUSK,0,0,0,r,r*1.12,r*.689,7);
            for(int s:PAIR)d.box(-.15*r,r*.391,s*.557*r,.526*r,.534*r,.291*r,SNOWCAP);
        }
        d.pop();
    }
    static void drop(FairPaint d,double x,double y,double z,double s,double t,int k){
        d.push(x,y,z).lean(.109*sin(.139*t)).scale(s);
        d.box(0,-.37,0,.052,.779,.059,GOLD);
        for(int i=0;i<(k==0?2:4);i++){
            d.push(0,-.796,0).lean(PI*i/(k==0?2:4));
            d.box(0,0,0,i%2==0?.118:.093,i%2==0?.737:.544,.094+i*.018,i%2==0?SUN:SHELL);
            d.pop();
        }
        d.pop();
    }
}
