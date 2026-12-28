package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.LanceClock;

/** Embroidered housing on the same joints the post horses use.
 * Chestnut with split red and blue silk, or a grey with a swallow
 * crest. The reins run down from the actual moving cheek pieces. */
final class Trapper {
    private Trapper(){}
    static final int ROYAL=0x14309b,AZUR=0x225bca,QUILL=0xf4dbce,INK=0x25182d,CRIMSON=0xd92137,SLATE=0x434e77;
    static int cloth(int s){return s<0?CRIMSON:ROYAL;}
    static int crest(int s){return s<0?HONEY:JADE;}
    static int seam(int s){return s<0?INDIGO:PEACOCK;}
    static void mask(FairPaint d,int s,double beat,int k){
        int gem=crest(s),base=cloth(s);
        for(int dir:SIDE){
            d.push(dir*.257,.022,-.038).yaw(dir*PI*.5);
            d.push(0,0,0).tip(PI*.5);
            turn(d,8,INK,0,.094,.019,.117);
            turn(d,8,GOLD,.019,.117,.042,.086,.047,.062);
            turn(d,7,gem,.047,.062,.069,0);
            d.pop();
            if(k>1)for(int i=0;i<6;i++){
                d.push(0,0,.06).lean(i*PI/3);
                d.box(0,.066,0,.018,.042,.016,LIGHT);
                d.pop();
            }
            d.pop();
            // Face plates end before the nostrils. No plate over the eye.
            bend(d,GOLD,.039,dir*.263,.057,-.082,dir*.267,.217,.079,dir*.211,.194,.311,
                dir*.189,.155,.493,dir*.174,.128,.622);
            bend(d,ROYAL,.057,dir*.243,.038,-.082,dir*.204,.051,.284,dir*.187,.094,.461);
            bend(d,GOLD,.025,dir*.221,.012,.093,dir*.181,.019,.432,dir*.179,.101,.541);
            if(k>0){
                tassel(d,gem,dir*.21,-.04,.551,.311,.093*sin(beat));
                for(int i=0;i<4;i++){
                    double z=.121*i-.13;
                    oval(d,gem,dir*.252,.215-.05*i,z,.027,.026,.029,5);
                }
            }
        }
        shard(d,SLATE,GOLD,0,.271,.102,0,.166,.648,.346,.061,k>0);
        shard(d,gem,LIGHT,0,.25,.134,0,.199,.411,.136,.046,false);
        d.push(0,.197,-.073);
        turn(d,8,GOLD,0,.102,.123,.094,.137,.063);
        for(int i=0;i<5;i++){
            double length=.671+i*.107;
            int colour=i<2?s<0?ROYAL:MOSS:i<4?base:gem;
            stem(d,colour,.72,5,0,.076,0,.041,.023*i,.237+i*.039,-.074,.081,
                .019*i,.514+.037*i,-.217,.096,.021*i,.589+.037*i,-.463,.114,
                .046*sin(i+beat),.532+i*.039,-.751,.088,.076*sin(i+beat),.131+.12*i,
                -length+.041*sin(i+beat),.012);
        }
        d.pop();
    }
    static void cloth(FairPaint d,int s,double beat,int detail){
        int gem=crest(s);
        for(int dir:SIDE){
            for(int j=0;j<6;j++){
                double a=-.924+j*.206,b=a+.206;
                for(int row=0;row<3;row++){
                    double h=.342-.272*row;
                    int col=(row+j)%2==0?cloth(s):s<0?0x182680:0xd0e7ed;
                    panel(d,dir,beat,h,h-.273,a,b,col);
                }
                panel(d,dir,beat,-.474,-.547,a,b,BRASS);
                if(detail>0)panel(d,dir,beat,-.512,-.531,a,b,LIGHT);
            }
            d.push(.501*dir,.164,-.241).yaw(dir*PI*.5);
            for(int k=0;k<2;k++)bend(d,k==0?GOLD:LIGHT,k==0?.061:.021,
                -.495,.125,.017*k,.07,-.069,.014+.017*k,.57,.151,.041+.017*k);
            for(int j=0;j<4;j++){
                double x=-.413+j*.294,y=-.092+.314*abs(x);
                tassel(d,GOLD,x,y,.079,.293+.082*sin(j),.084*sin(beat+j*.8));
            }
            d.pop();
            bend(d,GOLD,.044,dir*.451,.233,.173,dir*.371,-.029,.736,dir*.175,-.093,.948);
            shard(d,cloth(s),gem,dir*.371,.036,.716,dir*.379,-.386,.791,.263,.091,detail>1);
        }
        d.push(0,-.119,1.014).scale(.119);
        lion(d,s,beat,true,detail);
        d.pop();
    }
    private static void panel(FairPaint d,int dir,double beat,double top,double low,double a,double b,int ink){
        var v1=corner(d,dir,beat,top,a);
        var v2=corner(d,dir,beat,low,a);
        var v3=corner(d,dir,beat,low,b);
        var v4=corner(d,dir,beat,top,b);
        d.panel(v1,v2,v3,v4,tone(ink,dir>0?153:252));
        d.panel(v4,v3,v2,v1,tone(ink,dir>0?252:153));
    }
    private static org.joml.Vector3f corner(FairPaint d,int dir,double beat,double h,double z){
        double loose=(.343-h)*(.343-h);
        double q=beat+3.409*z;
        return d.pos(dir*(.472+loose*(.068+.063*sin(q))),h+loose*.057*cos(q),z-.139*loose);
    }
    /** Blinking enamel animal on the breastplate, the three locks
     * in the lowered rail, the horse cloth and the old gate. */
    static void lion(FairPaint d,int s,double t,boolean eyes,int k){
        int bright=eyes?LIGHT:BRASS;
        d.preserveFaces();
        d.push(0,0,0).tip(PI*.5);
        turn(d,k>0?12:8,INK,-.173,.83,.023,1,.062,.893,.063,0);
        turn(d,k>0?12:8,bright,.073,.897,.094,.948,.123,.889,.128,.792);
        d.pop();
        for(int i=0;i<(k>0?12:8);i++){
            d.push(0,0,.11).lean(i*2*PI/(k>0?12:8));
            shard(d,i%2==0?COPPER:cloth(s),GOLD,0,.396,.007,0,.951,0,.377,.207,false);
            d.pop();
        }
        oval(d,GOLD,0,.068,.256,.516,.534,.194,8);
        for(int dir:SIDE){
            oval(d,RIM,dir*.413,.373,.246,.176,.187,.094,6);
            d.push(dir*.211,.145,.441).lean(.432*dir);
            d.box(0,0,0,.276,.174,.071,INK);
            d.box(0,0,.047,.199,eyes?.125:.024,.041,eyes?JADE:BRASS);
            if(k>0 && eyes)d.box(.037,.036,.094,.072,.074,.027,SNOWCAP);
            d.pop();
            oval(d,SILK,dir*.127,-.179,.438,.171,.126,.083,6);
            if(k>0)shard(d,LIGHT,GOLD,dir*.189,-.228,.429,dir*.134,-.374,.438,.096,.055,false);
        }
        d.box(0,-.092,.526,.187,.103,.064,INK);
        d.box(0,-.373,.351,.243,.136,.075,eyes?VERMILION:RIM);
        if(k>0){
            shard(d,crest(s),GOLD,0,.227,.434,0,.611,.397,.173,.099,true);
            if(eyes)glint(d,.598,.651,.297,.149+.079*cos(.243*t),LIGHT);
        }
    }
}
