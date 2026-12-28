package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import net.minecraft.core.Direction;

/** Embossed devices on the two long standards and the boss of the arch.
 * Each has a different silhouette in the dark as well as a different dye. */
final class HighBadges {
    private HighBadges(){}
    record Silk(int dye,int silk,int stone,int glass,int shade){}
    private static final Silk SOLAR=new Silk(0x9f082c,0xffe8b1,0xec092f,0xff9120,0x34193c);
    private static final Silk MANE=new Silk(0xd34c21,0x233d63,0x18ddec,0xff7021,0x431b28);
    private static final Silk TIDE=new Silk(0x046784,0xb2f5e5,0x01e2c7,0x49eae5,0x20255b);
    private static final Silk PEAL=new Silk(0x49348e,0xf1d1ff,0xda4dd5,0xffbf49,0x2a1648);
    static Silk livery(Direction way){
        return switch(way){
            case SOUTH -> SOLAR;
            case WEST -> MANE;
            case NORTH -> PEAL;
            case EAST -> TIDE;
            default -> throw new IllegalArgumentException("street");
        };
    }
    static void badge(FairPaint d,Direction way,double radius,double t,int lod){
        d.push(0,0,0).scale(radius);
        switch(way){
            case SOUTH -> king(d,t,lod);
            case WEST -> lion(d,lod);
            case EAST -> marlin(d,t,lod);
            case NORTH -> chime(d,t,lod);
            default -> {}
        }
        d.pop();
    }

    private static void king(FairPaint d,double t,int lod){
        int n=lod==0?12:16;
        for(int i=0;i<n;i++){
            double h=i%2==0?1.048:.806;
            d.push(0,0,0).lean(2*PI*i/n);
            shard(d,i%2==0?HONEY:BRASS,CANDLE,0,.268,.03,0,h,.038,.157,.077,lod>1);
            d.pop();
        }
        if(lod>0)halo(d,.395,.066,16);
        oval(d,HONEY,0,0,.061,.36,.36,.154,12);
        if(lod==0)return;
        for(int s:SIDE){
            d.push(s*.147,.028,.211).lean(-s*.12);
            d.box(0,.03,0,.144,.028,.034,RIM);
            d.box(-s*.026,-.014,0,.036,.078,.039,LEAD);
            d.box(0,.111,-.013,.183,.041,.041,BRASS);
            d.pop();
        }
        d.box(0,-.008,.219,.049,.119,.045,CANDLE);
        d.box(0,-.137,.207,.116,.027,.034,RIM);
        d.box(0,-.16,.205,.07,.016,.032,SILK);
        if(lod>1)glint(d,.261,.261,.151,.059+.034*cos(t*.119),LIGHT);
    }

    private static void lion(FairPaint d,int lod){
        for(int i=-4;i<=4;i++){
            d.push(0,0,0).lean(i*.43);
            double h=1-.036*abs(i);
            shard(d,i%2==0?BRASS:0xff8b18,GOLD,0,-.375,0,0,-h,.059,.356,.187,lod>1);
            d.pop();
        }
        for(int s:SIDE){
            oval(d,RUSSET,s*.524,.327,.041,.294,.293,.126,8);
            oval(d,HONEY,s*.524,.327,.167,.247,.219,.047,7);
            oval(d,BRASS,s*.329,-.08,.09,.328,.452,.155,8);
        }
        oval(d,GOLD,0,.023,.19,.49,.616,.128,10);
        for(int s:SIDE){
            d.push(s*.235,.097,.302).lean(s*.33);
            d.box(0,0,.02,.298,.095,.061,RIM);
            d.box(-.054*s,-.046,.03,.071,.151,.076,LEAD);
            d.pop();
            oval(d,CANDLE,s*.144,-.271,.314,.207,.178,.089,7);
            if(lod>0)shard(d,LIGHT,GOLD,s*.184,-.377,.341,s*.119,-.552,.316,.105,.096,false);
        }
        oval(d,OXIDE,0,-.191,.424,.137,.095,.059,7);
        d.box(0,.567,.174,1.037,.166,.191,GOLD);
        for(int j=-1;j<=1;j++)
            shard(d,CANDLE,GOLD,.302*j,.578,.181,.467*j,.972-.131*abs(j),.124,.279,.164,lod==2);
        if(lod>0)stone(d,JADE,0,.548,.285,.18,.254);
    }

    private static void marlin(FairPaint d,double t,int lod){
        for(int s:SIDE){
            double tail=.07*sin(.099*t);
            plume(d,GOLD,LIGHT,-.56,-.127,.132,-.904,.317*s-.111+tail,.054,.309,.176*s,lod>0);
        }
        int n=lod==0?2:4;
        for(int j=0;j<n;j++){
            double r=j*.142;
            plume(d,j%2==0?SNOWCAP:HONEY,GOLD,.037,-.117,.051,-.674+r,
                .481+.127*j,.048,.262,.521,lod>0);
        }
        oval(d,BRASS,0,-.094,.159,.637,.263,.179,10);
        shard(d,CANDLE,GOLD,.46,-.053,.243,1.19,.213,.147,.171,.103,lod>0);
        oval(d,LIGHT,.035,-.18,.196,.554,.168,.153,9);
        oval(d,INDIGO,.363,-.048,.326,.066,.066,.049,7);
        if(lod>0){
            plume(d,SKY,LIGHT,.183,-.103,.351,-.394,-.441,.376,.243,.247,true);
            for(int j=0;j<2;j++)
                stem(d,j==0?HONEY:JADE,.73,5,
                    -.912,-.537-.152*j,.083,.01,-.44,-.432-.189*j,.071,.064,
                    .143,-.582-.172*j,.096,.08,.647,-.414-.218*j,.091,.054,.747,-.306-.221*j,.086,.004);
        }
    }

    private static void chime(FairPaint d,double t,int lod){
        d.push(0,.587,0).lean(.119*sin(t*.097));
        oval(d,HONEY,0,-1.262,.065,.166,.175,.148,8);
        int n=lod>0?12:8;
        turn(d,n,BRASS,-1.204,0,-1.202,.681,-1.098,.745,-.912,.529,-.449,.457,-.265,.387,-.111,.151,-.092,0);
        rim(d,-1.108,.736,.116,.037,CANDLE,n);
        rim(d,-.364,.473,.084,.027,HONEY,n);
        if(lod>0){
            rim(d,-.956,.604,.071,.024,CANDLE,n);
            d.push(0,-.628,.467).scale(.733);
            stone(d,PLUM,0,0,0,.273,.44);
            d.pop();
        }
        d.pop();
        for(int s:SIDE){
            plume(d,HONEY,GOLD,.014*s,.648,.13,.789*s,.803,.111,.257,.189*s,lod>0);
            if(lod>0)for(int j=0;j<2;j++){
                d.push(s*(.814+.139*j),-.015,.058).lean(s*.24);
                d.box(0,0,0,.046,.424-.091*j,.064,CANDLE);
                d.pop();
            }
        }
    }
}
