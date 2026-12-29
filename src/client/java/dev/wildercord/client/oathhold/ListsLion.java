package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** The tournament armourers' sign has overlapping, chased plates.
 * When the shutters open the light of the forge is visible in the
 * eyes, the mouth and the gaps behind the cheek guards. */
final class ListsLion {
    private ListsLion(){}
    private static final int VELVET=0x781122, BRONZE=0xaa5521, LIGHT=0xffb539, HOT=0xff6621;
    static void roar(FairPaint d,GuildLane l,double t,int k){
        double cycle=t%197;
        double open=span(cycle,26,39,58,81),shiver=open*sin(cycle*.77);
        int heat=brighten(HOT,(int)(164*open));
        // Eight layers of the underside come to a point below the chin.
        oval(d,0x66301d,0,-.037,-.139,1.862,1.761,.562,k>0?12:8);
        for(int i=0;i<5;i++){
            double f=.19*i;
            plate(d,i%2==0?0xe9881c:BRONZE,0,-.78+.106*i,-.279+.109*i,
                0,-2.582+f*1.812,.019+i*.114,1.731-.119*i,.246,k>1);
        }
        // A row of riveted scales, then a second row opening out.
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            for(int i=0;i<12;i++){
                double a=.04+i*.245,b=a+.129;
                double r=2.142+.349*sin(2*a)*sin(2*a)+(i%2==0?.026:.24)+.051*open;
                double u=r*sin(b),v=r*cos(b);
                plate(d,i%2==0?0xc36d20:0x954c1c,.681*sin(a),.698*cos(a),-.425,
                    u,v,-.192,.945,.36,false);
            }
            for(int i=0;i<10;i++){
                double a=.136+i*.298,b=a+.02+.108*sin(a)+open*.042;
                double r=1.913+.239*pow(sin(a*2),2)+(i%2==0?.173:.035)+.024*shiver;
                double u=r*sin(b),v=r*cos(b);
                plate(d,i%3==1?0xf49822:0xe48525,.553*sin(a),.631*cos(a),.082,
                    u,v,(i%2==0?.126:.017),.911,.252,k>1);
            }
            d.pop();
        }
        d.push(0,.041,.337).tip(-open*.087+.007*shiver);
        oval(d,BRONZE,0,0,-.063,1.178,1.33,.576,k>0?10:8);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            for(int j=0;j<5;j++){
                double a=.928+j*.397;
                plate(d,j%2==0?LIGHT:0xd47825,.59*sin(a),.737*cos(a),.096,
                    1.651*sin(a+.33),1.66*cos(a+.33),.216,.614,.183,k>1);
            }
            // The ears fold over the edge of the mane.
            oval(d,GOLD,1.061,.802,.028,.408,.399,.237,8);
            oval(d,OXIDE,1.086,.823,.142,.313,.304,.181,8);
            plate(d,0xc6732e,.84,.605,.462,1.271,1.011,.26,.274,.14,false);
            // Face plates turn inward toward the nose.
            plate(d,0xc66a24,.179,.248,.196,1.087,.814,.053,1.17,.466,false);
            plate(d,0xec8820,.661,.288,.332,.75,-.613,.474,.882,.267,false);
            plate(d,0xf7ab36,.938,.08,.496,.342,-.448,.721,.376,.177,false);
            d.push(.465,.271,.58).lean(.277);
            oval(d,0x581e18,0,0,0,.352,.22,.127,8);
            oval(d,HOT,.008,-.023,.079,.253,.144,.083,7);
            oval(d,heat,.009,-.012,.14,.164,.122,.055,7);
            d.box(.013,.004,.203,.082+open*.063,.171,.036,0xfffcca);
            if(k>0)glint(d,.011,.002,.231,.057+.141*open,LEMON);
            d.pop();
            var b=.26+.058*open;
            stem(d,0xf99b27,1.04,5,.018,b+.378,.532,.044,.201,b+.26,.628,.194,
                .403,b+.239,.603,.215,.72,b+.284,.494,.209,1.042,b+.489,.149,.022);
            bend(d,BRIGHT,.047,.234,b+.149,.801,.42,b+.142,.762,.728,b+.179,.639,.986,b+.428,.247);
            d.pop();
        }
        // Receding cheeks, lit cavity and sliding lower jaw.
        oval(d,INK,0,-.526,.659,.559,.323,.241,8);
        oval(d,heat,0,-.489,.748,.467,.197,.174,8);
        d.push(0,-.642-.224*open+.016*shiver,.768).tip(.192*open);
        plate(d,0xe58c2c,0,.212,-.018,0,-.564,.009,.935,.339,k>1);
        oval(d,0xffc156,0,-.071,.106,.488,.239,.244,8);
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            stem(d,LEMON,.74,6,.349,-.282,1.002,.088,.37,-.501,1.026,.067,.324,-.692,.982,.005);
            oval(d,0xffb74f,.277,-.312,.82,.351,.247,.281,8);
            if(k>0)for(int j=0;j<3;j++)
                d.box(.217+j*.116,-.266-.025*j,1.109-j*.019,.035,.048,.021,OXIDE);
            d.pop();
        }
        stem(d,0xffb043,.74,6,0,.674,.354,.091,0,.331,.578,.259,0,.009,.91,.274,0,-.143,.987,.216);
        stem(d,0x401d1a,.661,6,0,-.289,1.138,0,0,-.149,1.098,.266,0,-.045,1.08,.308,0,-.004,1.056,.213,0,.01,1.067,0);
        d.box(0,-.387,1.073,.049,.24,.068,0x63221a);
        crown(d,l,k);
        d.pop();
        if(k>0){
            d.push(0,0,-.613).yaw(PI);
            sun(d,1.361,15);
            jewel(d,0,0,.379,.291,.502,stripe(l,0),VELVET);
            d.pop();
        }
    }

    private static void crown(FairPaint d,GuildLane l,int k){
        d.push(0,1.035,.357).tip(-.114);
        for(int i=-2;i<=2;i++){
            d.push(0,-.18,-.598).yaw(i*.418);
            d.box(0,.285,1.001,.436,.359,.143,VELVET);
            d.box(0,.129,1.015,.467,.074,.184,GOLD);
            d.box(0,.471,1.016,.468,.087,.181,BRIGHT);
            d.box(0,.097,1.072,.464,.036,.044,LEMON);
            double height=i==0?.915:i%2==0?.702:.562;
            plate(d,GOLD,0,.246,.943,0,height,1.101,.492,.156,false);
            jewel(d,0,i==0?.419:.31,1.106,i==0?.286:.134,i==0?.457:.192,
                stripe(l,i+2),VELVET);
            if(k>0)glint(d,0,height+.007,1.139,.083,CANDLE);
            d.pop();
        }
        d.pop();
    }

    /** Face out at the ridge and leave a dark bevel along either edge. */
    private static void plate(FairPaint d,int c,double x,double y,double z,double u,double v,double w,
                              double width,double thick,boolean cut){
        double dx=u-x,dy=v-y,h=hypot(dx,dy);
        d.push(x,y,z).lean(-atan2(dx,dy)).tip(atan2(w-z,h)).scale(width,hypot(h,w-z),thick);
        var root=d.pos(0,-.081,0);
        var tip=d.pos(0,1,.31);
        var ridge=d.pos(0,.41,1);
        var base=d.pos(0,.46,-.721);
        for(int s:PAIR){
            var a=d.pos(.463*s,.203,.081);
            var b=d.pos(.415*s,.57,-.08);
            var far=s==1?ridge:base;
            var back=s==1?base:ridge;
            int ink=s>0?tone(c,183):c;
            d.panel(root,a,far,far,ink);
            d.panel(a,b,far,far,brighten(ink,41));
            d.panel(b,tip,far,far,brighten(ink,72));
            d.panel(a,root,back,back,tone(c,138));
            d.panel(b,a,back,back,tone(c,154));
            d.panel(tip,b,back,back,ink);
            if(cut && s==1){
                d.thread(a,b,.016,GOLD);
                d.thread(ridge,tip,.023,CANDLE);
            }
        }
        d.pop();
    }
}
