package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellHouse;

/** The painted mark on the bronze is also cut into the window above
 * each door. These are reliefs built up from individual enamel plates. */
final class BellBadge {
    private BellBadge(){}
    static void face(FairPaint d,BellHouse b,int level){
        boolean fine=level>=2;
        switch(b){
            case WREN -> bird(d,false,fine);
            case HERON -> bird(d,true,fine);
            case MOTH -> moth(d,fine);
            case LILY -> lily(d,fine);
        }
    }
    private static void moth(FairPaint d,boolean fine){
        for(int s:SIDE){
            plume(d,0x56209a,HONEY,.034*s,.023,0,.67*s,-.66,.062,.6,-.09*s,fine);
            plume(d,0xf04471,SNOWCAP,.045*s,-.048,.037,.924*s,.611,.008,.669,s*.072,fine);
            plume(d,0xffad86,HONEY,.084*s,-.137,.043,.781*s,.343,.128,.255,.089*s,false);
            oval(d,LEAD,s*.527,.278,.176,.141,.128,.053,7);
            oval(d,JADE,s*.527,.285,.221,.082,.076,.048,6);
            if(fine){
                glint(d,.406*s,-.344,.184,.154,HONEY);
                bend(d,HONEY,.024,0,.321,.041,.068*s,.57,.046,.358*s,.627,.053);
            }
        }
        oval(d,HONEY,0,-.067,.211,.081,.498,.089,7);
        oval(d,LIGHT,0,.366,.211,.121,.119,.106,7);
    }
    private static void lily(FairPaint d,boolean fine){
        for(int s:SIDE){
            plume(d,MOSS,HONEY,0,-.651,0,.896*s,-.337,.041,.401,.32*s,fine);
            plume(d,JADE,LIGHT,0,-.42,.069,.925*s,.113,.012,.568,s*.273,fine);
            plume(d,0xffb259,HONEY,0,-.391,.097,.551*s,.672,.024,.375,.19*s,fine);
        }
        plume(d,SNOWCAP,GOLD,0,-.426,.186,0,.876,0,.56,.019,fine);
        for(int s:SIDE)plume(d,SILK,LIGHT,0,-.477,.287,s*.536,.236,.22,.368,.015,fine);
        oval(d,GOLD,0,-.273,.316,.153,.198,.098,8);
        if(fine)glint(d,0,-.211,.421,.139,SNOWCAP);
    }
    private static void bird(FairPaint d,boolean longNeck,boolean fine){
        int coat=longNeck?0x1b62be:0xed5424;
        int feather=longNeck?0x03cece:0xffab2c;
        for(int k=0;k<3;k++){
            plume(d,k==0?coat:feather,GOLD,-.11,-.167,.016,-.918+.139*k,
                (longNeck?-.393:.378)-.124*k,.006*k,.158,-.037,fine);
        }
        oval(d,coat,-.044,-.141,.04,.487,.316,.105,9);
        oval(d,longNeck?SILK:feather,.106,-.193,.133,.33,.231,.072,7);
        if(longNeck){
            stem(d,SNOWCAP,.166,5,.27,-.146,.133,.21,.156,.177,.144,.113,
                .117,.462,.161,.086,.31,.577,.148,.089);
            plume(d,JADE,STEEL,.224,.627,.143,-.184,.674,.059,.113,.026,false);
        }else oval(d,coat,.291,.054,.087,.221,.226,.164,8);
        double y=longNeck?.581:.189;
        oval(d,longNeck?SNOWCAP:coat,.38,y,.169,.211,.192,.083,8);
        oval(d,LEAD,.435,y+.054,.264,.074,.083,.038,7);
        if(fine)oval(d,SNOWCAP,.456,y+.076,.312,.026,.029,.023,5);
        plume(d,HONEY,LEAD,.534,y,.17,longNeck?1.012:.789,y-.082,.196,.121,0,false);
        for(int k=0;k<4;k++){
            plume(d,k%2==0?feather:coat,HONEY,.104,-.234,.266+.041*k,-.716+.161*k,
                .259+.17*k,.285+.025*k,.212+.027*k,-.111,fine);
        }
        if(fine)for(int s:SIDE)rod(d,GOLD,.041,.166*s,-.373,.038,.131*s,-.617,.043);
    }
}
