package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellHouse;

/** Cup, waist, lip and interior are a single turned profile. The
 * clapper hangs on its own pivot. The lip crosses the clapper before
 * the two settle back below the headstock. */
final class SoundBow {
    private SoundBow(){}
    static void cast(FairPaint d,BellHouse b,int lod,double time,double stroke){
        int n=lod==2?16:lod==1?12:8;
        double swing=.018*sin(.036*time+b.ordinal())+.174*stroke;
        int metal=switch(b){case WREN->0xba6734;case HERON->0x62aeac;case LILY->0xf5b745;case MOTH->0xc28762;};
        d.box(0,.025,0,1.96,.238,.317,OXIDE);
        for(int s:SIDE){
            d.box(s*.897,.026,0,.159,.29,.344,GOLD);
            d.box(s*.518,.053,0,.182,.284,.347,DARK);
            d.box(s*.285,-.14,0,.082,.448,.103,HONEY);
        }
        d.push(0,-.048,0).lean(swing);
        turn(d,n,metal,-1.726,.916,-1.571,.882,-1.281,.648,-.612,.531,-.468,.453,-.407,.229,-.317,.175,-.294,.001);
        turn(d,n,tone(metal,99),-.377,.017,-.515,.362,-.628,.439,-1.321,.558,-1.624,.796,-1.726,.792);
        band(d,-1.726,.792,-1.726,.916,CANDLE,n);
        rim(d,-1.637,.939,.133,.072,GOLD,n);
        rim(d,-1.424,.788,.063,.064,RIM,n);
        rim(d,-.564,.563,.094,.06,HONEY,n);
        if(lod>0){
            rim(d,-.762,.594,.076,.042,b.dye,n);
            rim(d,-1.302,.706,.101,.073,b.dye,n);
            for(int i=0;i<n;i++){
                d.push(0,0,0).yaw(2*PI*i/n);
                d.box(0,-1.389,.74,.072,.067,.083,HONEY);
                if(lod>1){
                    d.push(0,-1.012,.626).lean(PI/4);
                    d.box(0,0,0,.112,.112,.061,b.silk);
                    d.pop();
                }
                d.pop();
            }
            d.push(0,-.998,.63).tip(.134);
            oval(d,DARK,0,0,0,.383,.367,.043,10);
            d.push(0,0,.046).scale(.352);
            BellBadge.face(d,b,1);
            d.pop();d.pop();
        }
        d.push(0,-.454,0).lean(-swing*2.119);
        d.box(0,-.729,0,.078,1.478,.082,STEEL);
        oval(d,BRASS,0,-1.408,0,.178,.223,.176,8);
        d.pop();d.pop();
    }
    static void rose(FairPaint d,BellHouse b,double t,int lod){
        int sides=lod>0?16:10;
        d.push(0,0,0).tip(PI/2);
        turn(d,sides,LEAD,-.098,.021,-.093,1.065,.034,1.057,.068,.017);
        turn(d,sides,b.dye,.069,.92,.088,.002);
        rim(d,.072,1.049,.084,.056,GOLD,sides);
        d.pop();
        if(lod>0){
            d.push(0,0,.12);
            halo(d,.916,.036,sides);
            d.pop();
        }
        d.push(0,0,.144).scale(.857);
        BellBadge.face(d,b,lod);
        d.pop();
        if(lod>0)for(int k=0;k<12;k++){
            d.push(0,0,-.043).lean(k*PI/6);
            int ink=k%3==0?HONEY:b.silk;
            plume(d,ink,GOLD,.02,.987,0,.024,k%3==0?1.573:1.293,.04,.276,.26,lod>=2 && k%3==0);
            if(k%3==0)glint(d,0,1.046,.187,.083+.069*(.5+.5*cos(t*.131+k)),LIGHT);
            d.pop();
        }
    }
    static void light(FairPaint d,BellHouse b,int lod,double sway){
        d.push(0,0,0).lean(sway);
        d.box(0,-.195,0,.044,.43,.044,HONEY);
        turn(d,6,b.dye,-1.048,.05,-.989,.34,-.931,.248,-.434,.248,-.44,.312,-.268,.09);
        turn(d,6,CANDLE,-.903,.257,-.669,.28,-.454,.258);
        if(lod>0)for(int k=0;k<6;k++){
            d.push(0,0,0).yaw(k*PI/3);
            d.box(0,-.699,.255,.041,.536,.051,GOLD);
            d.pop();
        }
        if(lod>0)tassel(d,b.silk,0,-1.03,0,.536,-sway*1.548);
        d.pop();
    }
}
