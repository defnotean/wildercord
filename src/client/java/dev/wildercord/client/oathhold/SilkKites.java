package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairPitch;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;

/** The two kite shops build different frames. Each paper wing hangs
 * from the crossbeam, with jointed ribbons streaming beneath it. */
final class SilkKites {
    private SilkKites(){}
    private static final int IVORY=0xffedcd,ROSE=0xc3283c,DARK=0x731933,
        SKY=0x2a609d,SEAFOAM=0x19a69e,WOOD=0x975232;

    static void kites(FairPaint d,int side,double t,boolean north){
        int blue=north?SKY:SEAFOAM;
        for(int i=-1;i<=1;i++){
            boolean bird=(i==0)==north;
            int fabric=bird?ROSE:blue;
            double wave=t*PI/120+i*.732;
            d.push(i*3.691,5.126,1.63).lean(.148*sin(wave)+i*.111);
            d.line(0,.12,-.176,0,.041,-1.612,.048,WOOD);
            d.line(0,0,0,0,-1.317,0,.027,0xf4d694);
            d.push(0,-1.35,0).scale(i==0?1.032:.706).yaw(.342*sin(wave*.75)+i*.19);
            if(bird)swallow(d,t);
            else diamond(d,t,side<0?fabric:DARK);
            d.pop();d.pop();
        }
        d.box(0,5.223,.795,8.657,.166,.214,WOOD);
        d.box(0,5.183,.912,8.662,.056,.039,HONEY);
        for(int i=-3;i<=2;i++){
            int shade=i==2?SKY:i%2==0?IVORY:i%3==0?ROSE:SEAFOAM;
            d.push(i*.883,0,-.09).scale(.481+.101*floorMod(i+side,3));
            spool(d,shade);
            d.pop();
        }
    }

    private static void diamond(FairPaint d,double t,int shade){
        d.push(0,0,0).lean(.364);
        for(int i=-10;i<=10;i++){
            double y=i*.132;
            d.box(0,y,0,(11-abs(i))*.214,.139,.081,i==0?GOLD:i%3==0?brighten(shade,26):shade);
            for(int s:BOTH)d.box(s*(10-abs(i))*.113,y,.044,.176,.142,.059,abs(i)>7?HONEY:IVORY);
        }
        d.box(0,0,-.068,2.592,.071,.089,WOOD);
        d.box(0,0,-.079,.079,3.036,.086,WOOD);
        for(int j=0;j<8;j++){
            d.push(0,0,.075).lean(j*PI*.25);
            d.box(0,.321,.012,.089,j%2==0?.897:.436,.059,HONEY);
            d.box(0,.291,.074,.188,.304,.041,LIGHT);
            d.pop();
        }
        d.box(0,0,.172,.208,.223,.071,IVORY);
        d.push(0,-1.354,0);
        ribbon(d,t,shade,1);
        d.pop();d.pop();
    }

    private static void swallow(FairPaint d,double t){
        d.push(0,0,0).lean(-.121);
        d.box(0,0,0,3.449,.073,.113,WOOD);
        d.box(0,-.024,0,.077,1.568,.097,WOOD);
        for(int s:BOTH){
            for(int i=0;i<12;i++){
                double x=.182+i*.131;
                double y=-.071+pow(i/11.,2)*.936;
                double h=1.1*(1-i/11.)+.145;
                d.box(s*x,y,.097,.144,h,.068,i%4==1?0xe04338:ROSE);
                d.box(s*x,y-h/2,.161,.144,.173,.05,DARK);
                d.box(s*x,y+.091,.151,.144,.135,.063,IVORY);
                d.box(s*x,y+.21,.149,.142,.081,.061,HONEY);
            }
            d.push(s*.149,-.465,0).lean(s*.667);
            d.box(0,-.435,.142,.194,.831,.071,ROSE);
            d.box(0,-.747,.145,.154,.619,.081,DARK);
            d.box(0,-.8,.199,.072,.376,.051,HONEY);
            d.push(0,-.931,.172).lean(-s*.625);
            ribbon(d,t,ROSE,s);
            d.pop();d.pop();
        }
        d.box(0,0,.161,.572,1.462,.189,IVORY);
        d.box(0,.702,.193,.437,.437,.177,ROSE);
        d.box(0,.964,.183,.126,.291,.143,HONEY);
        for(int s:BOTH)d.box(s*.148,.75,.293,.078,.093,.05,COAL);
        Theatre.star(d,0,.092,.311,.369,GOLD);
        d.pop();
    }

    private static void ribbon(FairPaint d,double t,int color,int side){
        for(int i=0;i<7;i++){
            d.push(0,i==0?0:-.273,0).lean(.167*sin(t*PI/60-.787*i+side)+.074*side).tip(-.11);
            d.box(0,-.146,0,.082,.31,.058,i%2==0?GOLD:IVORY);
            if(i%2==0){
                for(int s:BOTH)d.box(s*.094,-.126,0,.162,.118,.084,color);
                d.box(0,-.167,.076,.095,.101,.045,LIGHT);
            }
        }
        for(int i=0;i<7;i++)d.pop();
    }

    private static void spool(FairPaint d,int shade){
        d.box(0,.129,0,.993,.218,.935,WOOD);
        d.box(0,.55,0,.777,.792,.804,shade);
        d.box(0,1.004,0,.982,.136,.943,0xc2874e);
        d.box(0,1.136,0,.251,.212,.279,HONEY);
        for(int i=0;i<3;i++)d.box(0,.32+i*.192,0,.8,.048,.828,brighten(shade,32));
    }

    static void dress(FairPaint d,int sign,double t){
        int shade=sign>0?SKY:ROSE,fold=sign>0?0x203c6a:DARK;
        d.box(0,.093,0,1.972,.184,.817,WOOD);
        d.box(0,1.913,0,.217,3.712,.258,WOOD);
        d.box(0,2.837,0,3.128,.169,.224,0xc16e37);
        d.box(0,3.713,0,.342,.238,.379,HONEY);
        d.box(0,2.533,0,1.384,1.355,.616,shade);
        for(int i=0;i<7;i++){
            double w=1.309+i*.243;
            d.box(0,1.754-i*.219,0,w,.224,.633+i*.027,i==6?HONEY:shade);
            d.box(-w*.19,1.754-i*.219,.076,w*.11,.226,.554+i*.027,fold);
            d.box(w*.26,1.754-i*.219,.076,w*.23,.225,.554+i*.027,fold);
        }
        for(int s:BOTH){
            d.push(.587*s,2.865,0).lean(s*(1.031+.094*sin(t*PI/60)));
            d.box(0,-.634,0,.708,1.552,.593,shade);
            d.box(0,-1.301,0,.796,.261,.629,IVORY);
            d.box(0,-1.508,0,.825,.158,.674,GOLD);
            d.pop();
            d.push(.396*s,3.179,.388).lean(-s*.554);
            d.box(0,-.363,0,.229,.906,.101,IVORY);
            d.pop();
            d.push(2.162*s,0,0).scale(.671);
            spool(d,sign*s>0?IVORY:SEAFOAM);
            d.pop();
        }
        d.box(0,2.093,0,1.469,.326,.67,fold);
        Theatre.star(d,0,2.066,.396,.323,HONEY);
    }
}
