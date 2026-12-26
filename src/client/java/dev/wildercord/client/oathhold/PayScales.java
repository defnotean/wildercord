package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.world.sites.oathhold.WorkshopDay.*;
import dev.wildercord.world.sites.oathhold.WorkshopDay;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** The bars rotate about the bolt. The pans hang from the ends and
 * settle behind the arm, with the contents held in their own frame. */
final class PayScales {
    private PayScales(){}
    private static double angle(int n){return clamp(difference(n)*.057,-.222,.222);}

    static void draw(FairPaint d,WorkshopDay w,long now,float partial,boolean near){
        double t=now-w.weighed()+partial;
        int n=w.display(now);
        int from=t>=600?w.load():w.before();
        double u=t>=600?t-600:max(0,t);
        double spring=u>42?0:cos(u*.298)*exp(-u*.141);
        double kick=u>42?0:sin(u*.24)*exp(-u*.103);
        double slope=angle(n)+(angle(from)-angle(n))*spring;
        d.push(0,5,7.441);
        turn(d,16,OXIDE,-.065,1.379,.466,1.221,.89,.792,1.01,.752,3,.575,11,.399,12.834,.526);
        turn(d,16,COPPER,12.834,.526,13.371,.346,14.824,.244,16.65,.135,16.983,0);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            d.line(0,1.11,.779,0,3.116,.572,.119,COPPER);
            d.line(0,3.116,.572,0,11.361,.428,.067,GOLD);
            d.pop();
        }
        rim(d,.29,1.391,.4,.242,GOLD,16);
        rim(d,.91,.94,.26,.212,GOLD,16);
        rim(d,1.49,.904,.539,.228,CANDLE,16);
        rim(d,3.21,.792,.711,.276,GOLD,16);
        rim(d,4.131,.669,.254,.199,GOLD,16);
        rim(d,10.599,.654,.297,.243,CANDLE,16);
        rim(d,11.112,.792,.641,.413,GOLD,16);
        d.push(0,12.29,.525).lean(slope);
        for(int s=-1;s<=1;s+=2){
            beam(d,s);
            d.push(6.37*s,0,0).lean(-slope+.071*kick);
            bowl(d,s<0?gold(n):iron(n),s<0,n,near);
            d.pop();
        }
        bolt(d,.99);
        d.pop();
        d.push(0,14.616,.813);
        sun(d,3.612,near?26:14);
        d.pop();
        // The needle comes to rest on the fixed diamond.
        d.push(0,12.29,1.37).lean(slope);
        d.box(0,1.44,0,.084,1.941,.139,0x224597);
        d.push(0,2.368,0).lean(PI/4);
        d.box(0,0,0,.45,.45,.159,n!=0 && difference(n)==0?0x59ffb3:0x214780);
        d.pop();
        d.pop();
        d.pop();
        if(near){
            for(int s=-1;s<=1;s+=2)for(int k=0;k<3;k++){
                d.push(13*s+.313*(k-1),2.1+.155*(k==1?1:0),13.03).yaw(.49);
                ingot(d,0,0,0,.228,s>0);
                d.pop();
            }
        }
    }

    private static void bolt(FairPaint d,double scale){
        d.push(0,0,.021).scale(scale).tip(PI/2);
        turn(d,12,OXIDE,-.542,.902,.331,.939,.519,.836);
        turn(d,12,GOLD,.519,.836,.664,.72,.66,0);
        turn(d,8,STEEL,.67,.532,.71,0);
        turn(d,8,CANDLE,.73,.358,.842,.203,.842,0);
        d.pop();
    }

    private static void beam(FairPaint d,int sign){
        for(int i=0;i<5;i++){
            double y=i<2?.574:i==2?.42:i==3?.189:0;
            double next=i==0?.574:i==1?.42:i==2?.189:0;
            double x=sign*(.12+1.25*(i+.5));
            double h=(y+next)*.5;
            d.push(x,h,0).lean(atan2(next-y,1.25)*sign);
            d.box(0,0,0,1.356,.642,.52,OXIDE);
            d.box(0,.254,.016,1.344,.211,.637,GOLD);
            d.box(0,-.232,.019,1.345,.197,.647,COPPER);
            d.box(0,-.296,.111,1.327,.059,.523,CANDLE);
            d.pop();
        }
        d.line(0,-.593,0,2.076*sign,.452,0,.149,GOLD);
        d.line(0,-.573,.13,2.076*sign,.481,.131,.071,CANDLE);
        d.push(1.802*sign,.166,.315);
        Theatre.star(d,0,0,0,.447,CANDLE);
        d.pop();
        d.push(6.37*sign,0,0);
        bolt(d,.702);
        d.pop();
    }

    private static void bowl(FairPaint d,int amount,boolean gold,int n,boolean near){
        d.box(0,-.628,0,.271,1.096,.29,RUSSET);
        d.box(0,-1.163,0,.562,.518,.537,GOLD);
        for(int i=0;i<3;i++){
            d.push(0,0,0).yaw(.231+2*PI*i/3);
            d.line(0,-1.154,0,0,-7.954,2.791,.125,OXIDE);
            d.push(0,-1.164,0).tip(-.389);
            for(int j=0;j<14;j++){
                double y=-j*.521;
                if(near){
                    d.push(0,y,0).yaw(j%2*PI/2);
                    for(int s=-1;s<=1;s+=2){
                        d.box(s*.117,0,0,.093,.597,.145,GOLD);
                        d.box(0,s*.263,0,.282,.088,.169,COPPER);
                    }
                    d.pop();
                }else d.box(0,y,0,.169,.57,.215,COPPER);
            }
            d.pop();
            d.pop();
        }
        d.push(0,-8.084,0);
        int steps=near?24:12;
        turn(d,steps,OXIDE,-1.709,0,-1.432,.832,-1.13,1.693,-.879,2.083,-.413,2.652,-.061,2.962,.11,3.012);
        turn(d,steps,RUSSET,.11,3.012,.139,2.779,-.362,2.24,-.63,1.864,-.695,0);
        rim(d,-1.437,1.001,.297,.41,COPPER,steps);
        rim(d,-1.031,1.986,.212,.254,COPPER,steps);
        rim(d,-.617,2.543,.313,.353,COPPER,steps);
        rim(d,-.094,3.084,.32,.343,n!=0 && difference(n)==0?0x8dffda:GOLD,steps);
        if(near){
            for(int i=0;i<16;i++){
                d.push(0,0,0).yaw(i*PI/8);
                d.line(0,-1.38,.971,0,-.61,2.531,.082,COPPER);
                d.line(0,-.61,2.531,0,-.176,2.963,.101,GOLD);
                d.pop();
            }
        }
        // The tally base and loose additions use the same orientation
        // at any displacement. The concealed hour is a small sealed purse.
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)ingot(d,i*1.34,-.331,j*.817,1,gold);
        for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k+=2)ingot(d,.668*k,.219,j*.798,.971,gold);
        for(int j=-1;j<=1;j++)ingot(d,0,.77,j*.789,.969,gold);
        if(!gold){
            d.push(1.082,.5,1.005);
            turn(d,8,RUSSET,-.15,.26,.15,.47,.49,.285,.56,.14,.826,.28,.839,0);
            rim(d,.552,.232,.113,.094,GOLD,8);
            Theatre.star(d,0,.197,.466,.202,CANDLE);
            d.pop();
        }
        for(int i=0;i<amount;i++){
            d.push(0,1.291+i*.532,-.054).yaw((i%2)*PI/2);
            ingot(d,0,0,0,.953,gold);
            d.pop();
            // Four recesses on the lip show the live count from below.
            d.push(0,0,0).yaw((i-1.5)*.217);
            d.box(0,-.417,2.867,.47,.43,.173,DARK);
            Theatre.star(d,0,-.408,2.998,.213,gold?CANDLE:0xd9f7ff);
            d.pop();
        }
        d.pop();
    }

    private static void ingot(FairPaint d,double x,double y,double z,double size,boolean gold){
        d.push(x,y,z).scale(size);
        d.box(0,0,0,1.198,.449,.753,gold?0xf29910:0x85889d);
        d.box(0,.225,0,1.061,.176,.662,gold?0xffd127:0xb6bdce);
        d.box(0,.313,0,.911,.081,.606,gold?0xffed87:0xf4fbfa);
        d.box(-.38,.073,.39,.134,.221,.067,gold?0xffdb4d:0xd2d9e2);
        d.pop();
    }
}
