package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CourtGuest;
import dev.wildercord.world.sites.oathhold.Petition;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Keeps the rolled petition, the tray and the usher's long staff
 * between actual wrists. Units follow the human rig, 16 per block. */
final class CourtTools {
    private static final int PAPER=0xffe5b4, INK=0x241b36, ROSE=0xff4551, WOOD=0x763328;
    private static final int[] SIDES={-1,1};
    private CourtTools(){}

    static void draw(FairPaint d,CourtGuest g,Vector3f hi,Vector3f lo,Vector3f mid,
                     double t,int side,int detail,double work,double lift,LampHands pose,float sleeve){
        int c=g.colour();
        boolean close=detail==2;
        double slant=atan2((hi.y-lo.y)*side,abs(hi.x-lo.x));
        double span=hi.distance(lo);
        regalia(d,g,pose,sleeve,detail);
        HearingHands.knot(d,g,pose.settlement(),mid,slant,span,t);
        switch(g.task()){
            case CLOTH -> {
                d.push(mid.x,mid.y,mid.z-.513).lean(slant).yaw(PI).scale(span*.927);
                HouseCloth.hang(d,g.hearing().road.tokens.get(1),t,1.12+.268*work,253,detail==2?1:0,false);
                d.pop();
            }
            case TOKEN -> {
                d.push(mid.x,mid.y+.55,mid.z).lean(slant);
                d.box(0,0,0,9.044,.615,5.394,WOOD);
                for(int s:SIDES){
                    d.box(0,.35,2.52*s,9.21,.716,.46,GOLD);
                    d.box(s*4.43,.35,0,.483,.718,5.29,GOLD);
                    d.box(s*3.652,.343,-2.8,.665,.991,.341,c);
                }
                d.push(0,.38,0).yaw(PI+.237*sin(t*.067+g.id()));
                object(d,g.hearing(),t,c,detail);
                HearingHands.tray(d,g,pose.settlement(),detail);
                d.pop();
                d.pop();
            }
            case STAFF -> {
                // Project through both hands. The pole never leaves the
                // grip, even when the step and the salute overlap.
                var axis=new Vector3f(hi).sub(lo).normalize();
                var foot=new Vector3f(lo).fma(-11.31F,axis);
                var head=new Vector3f(hi).fma(15.38F,axis);
                rod(d,WOOD,1.22,foot.x,foot.y,foot.z,head.x,head.y,head.z);
                d.push(foot.x,foot.y,foot.z);
                d.box(0,0,0,1.73,2.056,1.68,GOLD);
                d.pop();
                d.push(head.x,head.y,head.z).lean(-atan2(axis.x,axis.y)).yaw(PI+.341*sin(t*.03));
                d.box(0,-.91,0,2.36,3.308,2.473,c);
                rim(d,.647,1.856,.787,.156,GOLD,7);
                if(detail>0)tassel(d,ROSE,0,-1.627,1.029,7.01,.193*cos(t*.167));
                d.push(0,3.671,0);
                if(close)sun(d,3.68,10);
                else{
                    d.lean(PI*.25);
                    d.box(0,0,0,4.795,4.791,.6,GOLD);
                    d.box(0,0,0,2.385,2.388,1.11,c);
                }
                d.pop();
                for(int s:SIDES){
                    d.push(0,1.09,0).lean(s*1.127);
                    d.box(0,4.39,0,.927,9.047,.91,GOLD);
                    for(int k=0;k<3;k++){
                        d.push(-s*(.347+k*.237),4.06+k*1.743,0).lean(s*-.774);
                        d.box(0,1.89,0,1.289,3.871+k*.853,.667,k==1?c:PAPER);
                        d.pop();
                    }
                    d.pop();
                }
                d.pop();
            }
            case INK,SEAL -> {
                d.push(lo.x,lo.y+.43,lo.z).tip(.154);
                d.box(0,0,0,7.688,.983,5.495,c);
                d.box(0,.53,0,6.895,.44,4.694,PAPER);
                for(int i=0;i<3;i++)d.box(0,.818,i-1,4.26-i*.436,.123,.273,INK);
                d.pop();
                d.push(hi.x,hi.y+.744,hi.z);
                if(g.task()==CourtGuest.Task.SEAL){
                    turn(d,7,WOOD,-2.321,.935,-1,.462,1.35,.549,2.39,1.106,3.11,.43);
                    rim(d,-1.95,1.633,.84,.19,GOLD,7);
                    d.box(0,-2.426,0,1.98,.242,1.91,ROSE);
                }else{
                    d.lean(-side*.661).tip(-.141);
                    d.box(0,1.412,0,.375,8.857,.375,WOOD);
                    for(int i=0;i<4;i++){
                        d.push(0,2.734+1.092*i,0).lean(side*.503);
                        d.box(0,0,0,1.891-.32*i,1.621,.275,i==3?GOLD:PAPER);
                        d.pop();
                    }
                }
                d.pop();
            }
            case WAX -> {
                d.push(hi.x,hi.y-.57,hi.z);
                lamp(d,t,c,detail);
                d.pop();
                d.push(lo.x,lo.y,lo.z);
                d.box(0,1.3,0,1.069,4.983,1.128,ROSE);
                rim(d,.578,.861,.542,.15,GOLD,7);
                d.pop();
            }
            case SPOOL,SCROLL -> {
                d.push(mid.x,mid.y,mid.z).lean(slant);
                for(int s:SIDES){
                    double x=s*span*.5;
                    d.box(x,0,0,.867,6.67,.867,WOOD);
                    d.box(x,0,0,1.267,4.657,1.256,g.task()==CourtGuest.Task.SPOOL?c:PAPER);
                    if(detail>0)for(int j:SIDES)d.box(x,2.88*j,0,1.048,.591,1.038,GOLD);
                }
                if(g.task()==CourtGuest.Task.SCROLL){
                    d.box(0,0,0,span,4.822,.35,PAPER);
                    for(int i=-1;i<3;i++)d.box(0,i-.593,-.181,5.872-.361*i,.181,.128,i==2?ROSE:INK);
                }else for(int i=-1;i<2;i++){
                    double droop=-1.34+.52*cos(t*.151+i*.633)*work;
                    for(int s:SIDES)rod(d,i==0?GOLD:c,.373,s*span*.5,1.48*i,0,0,droop+1.48*i,.12);
                }
                d.pop();
            }
        }
    }

    /** Breast fastening on the outside of each garment at the upper
     * seam. The three narrow sailor coats and the heavy oilskin have
     * distinct depths even though they share the same occupation. */
    static double facing(CourtGuest g,double shoulder){
        double depth= switch(g.post().archetype()){
            case BLACKSMITH,ALCHEMIST_HERBALIST->.591;
            case BAKER_COOK,JEWELER_BANKER,CITY_WATCHMAN->.652;
            case FISHMONGER_SAILOR->shoulder>5?.649:shoulder>4.72?.801:shoulder>4.58?.563:.588;
            case SCHOLAR_SCRIBE->.609;
            case STREET_SWEEPER->.701;
            default->.752;
        };
        return depth*shoulder+.126;
    }
    private static void regalia(FairPaint d,CourtGuest g,LampHands pose,float sleeve,int detail){
        // Stay on the collar as the speaker bows. The coat already
        // supplies a waist and sleeves, so the court adds just its chain,
        // bright enamel pin and a short loop in the road's second colour.
        double radius=sleeve>0?sleeve:4.09;
        double x=radius*.47,z=-facing(g,radius);
        double y=21.86;
        int c=g.colour();
        int trim=g.hearing()==null?PAPER:g.hearing().road.tokens.get(g.drill()?0:1).rgb;
        d.push(0,14.18+pose.lift(),0).rotate(pose.spine());
        d.push(0,-14.18,0);
        rod(d,c,.438,radius*.677,23.63,-radius*.493,x,y,z);
        rod(d,GOLD,.193,radius*.281,23.652,-radius*.517,x,y,z);
        d.push(x,y,z);
        d.push(0,0,-.069).lean(PI*.25);
        d.box(0,0,0,1.124,1.124,.392,GOLD);
        d.box(0,0,-.229,.818,.818,.227,c);
        d.pop();
        if(detail>0){
            d.box(.027,.049,-.414,.405,.454,.157,trim);
            for(int j:new int[]{-1,1}){
                d.push(j*.147,-.461,.014).lean(j*.186+.051*sin(.101*pose.t()+g.id()));
                d.box(0,-.51,0,.326,1.137,.182,j==1?trim:c);
                d.box(0,-.951,-.115,.341,.211,.133,GOLD);
                d.pop();
            }
        }
        d.pop();d.pop();d.pop();
    }

    /** Each person brought the thing they talked about. */
    static void object(FairPaint d,Petition q,double t,int c,int detail){
        switch(q){
            case KILN -> {
                for(int k:SIDES){
                    oval(d,0xe4883d,k*1.64,1.125,0,1.693,1.18,1.71,7);
                    d.box(k*1.64,2.218,0,.836,.15,1.061,0x873623);
                }
            }
            case PASS -> {
                for(int k:SIDES){
                    d.push(k*1.56,0,0).lean(-.18*k);
                    d.box(0,1.966,0,2.266,3.473,2.373,c);
                    d.box(0,3.724,0,1.724,.631,2.136,c);
                    d.box(k*1.282,1.892,0,.937,1.846,1.783,c);
                    d.box(0,.572,0,2.522,.941,2.462,PAPER);
                    d.box(0,1.464,1.233,1.818,.369,.225,GOLD);
                    d.pop();
                }
            }
            case QUARRY -> {
                for(int k:SIDES){
                    d.box(k*2.159,2.432,0,1.145,4.893,1.217,0x716681);
                    for(int y=1;y<=3;y+=2)d.box(k*2.159,y,.62,1.32,.212,.316,GOLD);
                }
                d.box(0,4.58,0,5.712,1.114,1.573,0x9d94b5);
                d.push(1.664,0,0).yaw(.711+.424*sin(t*.083));
                d.box(-1.677,2.211,0,3.32,4.056,.336,WOOD);
                d.box(-2.858,2.105,.214,.485,.493,.46,GOLD);
                d.pop();
            }
            case FALLS -> {
                d.box(0,.625,0,5.442,1.209,2.269,WOOD);
                for(int k:SIDES){
                    d.push(k*2.977,.93,0).lean(k*.697);
                    d.box(0,0,0,1.814,1.113,2.112,COPPER);
                    d.pop();
                    d.box(0,1.195,k*1.056,6.116,.448,.248,GOLD);
                }
                d.box(-.32,2.51,0,.426,4.839,.468,WOOD);
                for(int i=0;i<3;i++)d.box(.972-i*.339,1.966+i*.794,0,2.256-i*.651,.927,.259,PAPER);
            }
            case ROOTS -> {
                turn(d,8,WOOD,0,1.116,2,1.69,2.36,1.743,2.36,0);
                rim(d,1.96,1.87,.459,.091,GOLD,8);
                for(int k:SIDES){
                    rod(d,0x498342,.347,0,2.12,0,k*1.174,4.02,0);
                    d.push(k*1.63,3.954+k*.293,0).lean(.314*k);
                    d.box(0,0,0,2.377,1.072,1.556,k>0?c:0x51ba71);
                    d.pop();
                }
                if(detail>0)oval(d,0xff9aa1,.11,5.627,0,.991,.923,.932,6);
            }
            case DIAL -> {
                for(int k:SIDES){
                    d.box(0,1.681+k*.17,0,5.223,1.648,2.846,c);
                    d.push(0,1.328,k*1.644).tip(PI/2);
                    rim(d,0,1.398,.45,.127,GOLD,8);
                    d.box(0,0,0,.234,.371,2.984,WOOD);
                    d.box(0,0,0,2.984,.36,.234,WOOD);
                    d.pop();
                }
                rod(d,WOOD,.474,2.5,1.626,0,4.067,3.459,0);
            }
            case SKY -> lamp(d,t,c,detail);
            case CHOIR -> {
                turn(d,9,c,0,1.362,1.71,2.028,2.438,1.769,3.048,1.081,3.427,1.242,3.433,.824);
                rim(d,3.339,1.393,.572,.126,GOLD,9);
                d.box(0,3.355,0,1.632,.127,1.626,0x6adaee);
                bend(d,GOLD,.431,1.291,2.891,0,2.689,2.632,0,2.791,1.44,0,1.481,.331,0);
            }
        }
    }
    static void lamp(FairPaint d,double t,int c,int detail){
        turn(d,7,c,0,1.552,.64,1.953,.863,1.661,.864,0);
        double h=1.898+.192*sin(t*.262);
        d.box(0,.814+h*.5,0,1.244,h,1.24,CANDLE);
        for(int k:SIDES)d.box(k*1.417,2.46,0,.313,3.569,.341,GOLD);
        turn(d,7,GOLD,4.126,1.946,4.875,.826,5.386,.247);
        if(detail>0)rim(d,.917,1.756,.264,.052,GOLD,7);
    }
}
