package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.LanternPets.*;

/** The front paws reach together, the hind pair kick a moment
 * later. The hammer lags its belt on the way down. */
final class ForgeCub {
    private ForgeCub(){}
    private static final int COAT=0xd74212, FACE=0xef5420, FIRE=0xff7413, MALT=0xffbc43,
        FANG=0xffe5b3, DARK_RED=0x89182a, METAL=0x28243c;
    static void draw(FairPaint d,double t,int k,double greet){
        double run=.197*t, step=sin(run);
        d.push(0,.069*step,0).tip(.126*cos(run));
        tail(d,t,k);
        d.push(0,-.031,-.274).tip(PI*.5);
        turn(d,8,COAT,-.563,0,-.482,.218,-.341,.303,.07,.296,.412,.364,.564,.196,.607,0);
        turn(d,8,OXIDE,-.157,.296,-.157,.326,.009,.32,.013,.296);
        rim(d,-.143,.33,.035,.007,GOLD,8);
        d.pop();
        oval(d,SUGAR,0,-.166,-.242,.237,.208,.394,7);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            paw(d,run,s,false,k);
            paw(d,run,s,true,k);
            d.push(.328,-.019,-.345).yaw(PI*.5);
            d.box(0,0,0,.189,.171,.092,OXIDE);
            d.push(0,.02,.062).scale(.087);
            jewel(d,0,0,0,.996,1.008,AMBER,METAL);d.pop();
            if(s>0){
                d.push(0,.004,.124).lean(.527*sin(run-.74)-.41);
                d.box(0,-.16,0,.044,.378,.044,AMBER);
                d.box(0,-.351,0,.201,.106,.109,METAL);
                for(int i:PAIR)d.box(.072*i,-.367,.004,.043,.13,.128,GOLD);
                d.pop();
            }
            d.pop();
            d.pop();
        }
        d.push(0,.018,.271).tip(.085*step).yaw(.161*cos(t*.079)+.244*greet);
        d.push(0,.242,.064).lean(.068*sin(.146*t)+.13*greet);
        mane(d,t,k);
        face(d,t,k,greet);
        d.pop();
        d.push(0,-.228,.251).tip(-.199);
        heart(d,t,.179,k);d.pop();d.pop();
        d.pop();
    }
    private static void paw(FairPaint d,double run,int s,boolean front,int k){
        double beat=run+(front?0:-1.671)+s*.309;
        double squeeze=.5+.5*sin(beat), reach=front?.56:.475;
        d.push(.233,front?-.083:-.069,front?.094:-.588).scale(1,1,front?1:-1);
        d.tip((front?.604:.58)+.358*sin(beat+.163));
        d.box(.006,-.024,.139,.199,.223,.341,COAT);
        d.push(.01,-.029,.232).tip(.763*(squeeze-.51));
        d.box(0,0,.156,.184,.201,.382,FACE);
        d.box(0,.014,.279,.239,.244,.076,DARK_RED);
        d.box(0,.015,.298,.244,.255,.031,GOLD);
        d.push(.005,0,reach-.156).tip(.187-.357*squeeze);
        d.box(0,-.009,.051,.237,.204,.243,FANG);
        if(k>0)for(int i:PAIR)d.box(i*.041,-.021,.172,.014,.148,.024,OXIDE);
        d.pop();d.pop();d.pop();
    }
    private static void mane(FairPaint d,double t,int k){
        d.push(0,.011,-.025).tip(PI*.5);
        turn(d,12,0xc42d0c,-.394,0,-.292,.36,-.066,.558,.144,.46,.209,0);
        d.pop();
        if(k>0)for(int j=0;j<9;j++){
            d.push(0,0,0).lean(j*2*PI/9);
            leaf(d,j%2==0?FIRE:0xdc4412,GOLD,-.033,.127,-.277,.041,.483,-.316,.211,.47,1);
            d.pop();
        }
        for(int j=0;j<13;j++){
            double a=2*PI*j/13;
            double v=.038*cos(t*.182+2*j);
            double r=.623+.071*cos(a)+v;
            d.push(0,0,0).lean(a);
            stem(d,j%2==0?GOLD:0xff8b14,.731,5,
                -.021,.234,.151,.048,
                -.023,.424,.083,.153,
                .016,r-.087,-.037,.12,
                .102+v,r,-.162,.065,
                .124+v,r+.026,-.248,0);
            if(k>0)leaf(d,0xffce39,LIT,-.064,.316,.199,.077,r+.009,-.114,.132,-.061,0);
            d.pop();
        }
    }
    private static void face(FairPaint d,double t,int k,double greet){
        gem(d,FACE,0,.008,.152,.388,.354,.273);
        double mouth=.039+.062*greet+.019*cos(t*.146);
        d.box(0,-.194,.388,.291,.193,.178,WINE);
        d.box(0,-.244-mouth,.432,.263,.11,.174,FANG);
        d.box(0,-.188-mouth,.462,.18,.046,.104,ROSE_TONGUE);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            d.push(.366,.193,.128).yaw(.421).lean(-.443);
            gem(d,MALT,0,0,0,.152,.168,.086);
            gem(d,DARK_RED,0,0,.072,.097,.098,.024);
            d.pop();
            d.push(.189,.024,.413).yaw(.339);
            eye(d,t,.084,GILT,k);
            d.pop();
            d.push(.189,.127,.414).lean(.303).yaw(.258);
            d.box(0,0,0,.231,.041,.068,0x7c161c);
            d.pop();
            gem(d,FANG,.112,-.098,.433,.132,.097,.094);
            if(k>0)leaf(d,FLASH,SILK,.132,-.144,.502,.11,-.241-mouth,.512,.043,.162,0);
            d.pop();
        }
        d.push(0,-.077,.535).lean(PI*.25);
        d.box(0,0,0,.113,.113,.078,DARK_RED);
        d.pop();
        d.push(0,.277,.411).lean(PI*.25);
        d.box(0,0,0,.229,.229,.082,METAL);
        d.box(0,0,.047,.157,.157,.024,0x554762);
        d.pop();
        d.box(0,.278,.36,.568,.114,.125,METAL);
        for(int s:PAIR)d.box(.227*s,.279,.437,.056,.067,.065,AMBER);
    }
    private static final int ROSE_TONGUE=0xf43f4c;
    private static void tail(FairPaint d,double t,int k){
        double sw=.151*sin(t*.151),u=.686+.089*cos(t*.217);
        d.push(-.074,.092,-.667).yaw(1.168+sw);
        stem(d,COAT,.996,5,0,0,0,.066,.364,.039,0,.059,.532,.218,0,.048,
            .376,.389,.071,.051,.446,u-.166,.081,.046,.709,u,.046,.041);
        d.push(.721,u,.047).lean(sw-.464);
        for(int j=-1;j<=1;j++)
            leaf(d,j==0?AMBER:FIRE,SUGAR,0,-.091,0,.124*j,.287+sw*.187-.111*abs(j),-.076*j,
                .191,.263*j,k);
        d.pop();d.pop();
    }
}
