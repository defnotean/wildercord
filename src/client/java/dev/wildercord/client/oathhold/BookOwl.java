package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;

/** Abbey Road. A reader of tides, with one talon over each cover.
 * The loose leaf swings round the book spine and the eyes follow it. */
final class BookOwl {
    private BookOwl(){}
    private static final int CHALK=0xfdf3ff, DOWN=0xd2c8ff, WISTERIA=0x987adf, NIGHT=0x422877;
    static void study(FairPaint d,GuildLane l,double t,int k){
        double leaf=step(t%153,65,94);
        int silk=stripe(l,0);
        for(int i=-5;i<=5;i++){
            double a=i*.16;
            double bottom=-2.003+.029*i*i;
            plume(d,i%2==0?CHALK:DOWN,WISTERIA,.49*a,-.783,-.142,1.536*a,bottom,-.341,.512,a*.27,k>1);
        }
        oval(d,DOWN,0,-.393,-.122,1.062,1.289,.627,k>0?12:8);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            d.push(.428,.049,-.141).lean(.045*cos(t*.042+s*.572));
            wing(d,silk,k);
            d.pop();
            if(k>0)for(int j=0;j<5;j++){
                double a=j*.138;
                plume(d,CHALK,DOWN,.142+a,.175-.11*j,.427,.16+a,-.551-.134*j,.493,.461,-.44,false);
            }
            pendants(d,s,t,k);
            d.pop();
        }
        d.push(0,-1.073,.721).tip(.416);
        covers(d,silk,t,k);
        if(k>0){
            d.push(0,0,-.213).yaw(.297+leaf*2.548);
            d.box(.556,.009,0,1.091,1.077,.04,0xffe9b8);
            d.box(.723,.043,.009,.658,.974,.027,SNOWCAP);
            d.pop();
        }
        d.pop();
        double read=sin(t*.048);
        d.push(0,.557,.143).yaw(.104*read-.093*(2*leaf-1)).tip(.068+.089*sin(t*.061));
        oval(d,DOWN,0,0,-.087,1.135,.933,.749,k>0?14:9);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            oval(d,CHALK,.482,-.041,.216,.671,.783,.51,9);
            for(int j=0;j<9;j++){
                double a=.74+j*.251;
                plume(d,j%2==0?CHALK:0xebddfe,DOWN,.502+.341*sin(a),.366*cos(a),.671,
                    .486+.766*sin(a),.794*cos(a),.412,.327,.273,k>1);
            }
            // A black bevel keeps the open eye readable from a distance.
            double blink=1-.855*span(t%113,11,14,15,19);
            d.push(.476,-.025,.689).lean(.177).scale(1,blink,1);
            oval(d,NIGHT,0,.013,0,.376,.36,.17,9);
            oval(d,INK,0,0,.077,.336,.319,.159,10);
            oval(d,0xe3660f,0,-.016,.147,.281,.272,.127,10);
            oval(d,0xffbf23,0,-.068,.201,.256,.219,.111,10);
            double u=-.014+s*(.052*read-.043*leaf);
            oval(d,INK,u,.026,.258,.187,.203,.093,10);
            oval(d,CHALK,u-s*.078,.133,.342,.063,.064,.026,6);
            d.box(u+.087,-.077,.357,.064,.056,.036,0xffe2cd);
            d.pop();
            // A horn of swept feathers and a fine rim of spectacles.
            plume(d,DOWN,CHALK,.01,.091,.742,1.15,.793,.17,.417,.339,k>0);
            plume(d,CHALK,CHALK,.039,.051,.817,1.296,.661,.321,.275,.136,false);
            plume(d,CHALK,DOWN,.042,.277,.678,.786,.931,.164,.552,.246,false);
            if(k>0){
                d.push(.364,-.357,.952).yaw(.287);
                halo(d,.264,.044,k>1?18:11);
                d.pop();
                bend(d,GOLD,.037,.611,-.363,.877,.903,-.251,.684,1.051,.076,.32);
            }
            d.pop();
        }
        stem(d,0x7a381a,.967,6,0,.104,.746,.121,0,-.136,.86,.174,0,-.271,.898,.137,0,-.526,.953,0);
        stem(d,0xffaf22,.69,5,0,.037,.804,.046,0,-.126,.947,.128,0,-.234,1.018,.084,0,-.46,.992,0);
        bend(d,BRIGHT,.044,-.11,-.316,1.028,0,-.251,1.03,.104,-.316,1.028);
        d.pop();
    }

    private static void wing(FairPaint d,int dye,int k){
        int count=k==0?8:13;
        for(int i=count;i>=0;i--){
            double f=1.*i/count;
            double x=.17+1.707*f,y=.243+1.041*f*f,z=-.053-.387*f;
            double u=.786+2.036*sin(f*1.57),v=-.92+.867*f+1.677*f*f*f;
            plume(d,i%2==0?WISTERIA:dye,DOWN,x,y,z,u,v,z-.008,.624,.014,k>1);
            plume(d,i%2==0?0x5353bb:0x626bce,CHALK,x,y+.179,z+.102,u-.082,v+.283,z+.069,.624,-.147,false);
        }
        stem(d,DOWN,.99,6,-.124,.002,0,.183,.582,.271,.01,.247,1.477,.803,-.139,.244,2.093,1.263,-.21,.158,
            2.794,2.069,-.284,0);
        for(int i=0;i<=10;i++){
            double f=i*.1;
            double x=.019+1.922*f,y=.207+1.158*f*f,z=.237-.436*f;
            plume(d,i%2==0?CHALK:DOWN,CHALK,x,y,z,.692+2.073*f,-.386+.936*f+1.24*f*f,z-.111,.471,.222,k>1);
            plume(d,CHALK,DOWN,x,y,z+.043,.64+1.862*f,.247+1.53*f*f,z+.081,.362,-.114,false);
        }
    }
    private static void covers(FairPaint d,int ink,double t,int k){
        d.box(0,0,.104,.239,1.127,.268,NIGHT);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1).yaw(.306).lean(.127);
            d.box(.635,0,0,1.163,1.104,.243,0xe2ad73);
            d.box(.638,.05,-.016,1.111,1.052,.247,0xffeac4);
            d.box(.639,-.038,.168,1.204,1.151,.133,NIGHT);
            d.box(.639,-.066,.241,1.112,.946,.045,ink);
            for(int f:PAIR){
                d.box(.636+f*.518,-.052,.275,.032,1.039,.046,GOLD);
                d.box(.636,-.052+.496*f,.273,1.055,.032,.044,GOLD);
                if(k>0)for(int g:PAIR)jewel(d,.638+.482*f,-.059+.444*g,.304,.063,.081,LEMON,GOLD);
            }
            glint(d,.64,-.043,.334,.314,BRIGHT);
            if(k>0){
                glint(d,.357,.226,.317,.082,BRIGHT);
                glint(d,.961,-.288,.318,.071,BRIGHT);
            }
            for(int j=0;j<3;j++){
                double a=.347+.191*j;
                stem(d,GOLD,1,6,a-.041,.488,-.31,.092,a,.69,-.092,.086,a+.032,.586,.198,.073,
                    a+.047,.451,.313,.067,a+.061,.344,.289,0);
            }
            d.pop();
        }
        d.push(0,-.55,.173).lean(.112*sin(.084*t));
        rod(d,GOLD,.049,0,0,0,0,-.62,0);
        jewel(d,0,-.641,0,.147,.269,BRIGHT,GOLD);
        d.pop();
    }

    private static void pendants(FairPaint d,int sign,double t,int k){
        for(int j=0;j<2;j++){
            if(k==0 && j!=0)continue;
            double x=j==0?2.252:2.899,y=j==0?.713:1.015;
            double drop=j==0?1.38:1.91;
            d.push(x,y,.337).lean(.071*sin(t*.05+j+sign*.689));
            rod(d,GOLD,.046,0,.104,0,0,-drop,0);
            if(k>0)for(int i=1;i<7;i++)d.box(0,-drop*i/7,0,.079,.098,.076,i%2==0?CANDLE:COPPER);
            d.push(0,-drop,0);
            if(sign<0 && j==0){
                for(int i=0;i<3;i++){
                    d.push(0,0,0).lean(.38+i*1.043).yaw(.723*sin(t*.046)+.53*i);
                    halo(d,.402+.06*i,.041,k>0?14:9);
                    d.pop();
                }
                oval(d,GOLD,0,0,0,.189,.189,.175,7);
                glint(d,0,0,.152,.214,LEMON);
            }else{
                jewel(d,0,0,0,.081,.133,LEMON,GOLD);
                glint(d,0,-.29,.013,.318,GOLD);
                if(k>0)glint(d,0,-.976,-.024,.132,BRIGHT);
                rod(d,COPPER,.021,0,-.27,-.018,0,k>0?-.976:-.46,-.023);
            }
            d.pop();d.pop();
        }
    }
}
