package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** A knocker the size of a house. Two forepaws keep a syncopated
 * rhythm. Each drum skin dents on contact and the cheeks uncurl. */
final class DrumLion {
    private DrumLion(){}
    private static final int MANE=0xc5141a, RUST=0x770c29, WHISKER=0xffedc2, EYE=0x16ddca;

    static void draw(FairPaint d,double t,boolean fine,boolean night,double cheer){
        double a=t*PI/24;
        double roar=pow(max(0,sin(a*.251)),3)+cheer*.83;
        d.push(-2.197,17.36,-2.991).lean(t*.0036);
        glow(d);
        halo(d,6.23,.874,fine?54:26);
        int count=fine?32:16;
        for(int i=0;i<count;i++){
            d.lean(2*PI/count);
            double hi=i%2==0?2:1.216;
            plume(d,i%2==0?HONEY:BRASS,LIGHT,0,6.45,0,0,6.45+hi,0,.554,.22,false);
            if(fine)stone(d,VERMILION,0,6.23,.529,.336,.486);
        }
        d.pop();
        d.stallLight(night);
        for(int s:SIDE){
            double beat=a+s*1.973;
            double tap=pow(max(0,cos(beat)),6);
            double kick=pow(.5-.5*cos(beat),1.59);
            drum(d,s,tap,fine);
            d.push(4.893*s,15.876,.711).lean(s*(.306+.28*kick));
            oval(d,SILK,0,-1.488,0,1.456,2.568,1.676,10);
            for(int i=0;i<4;i++)
                plume(d,i%2==0?MANE:VERMILION,HONEY,-.611*s,.539-.717*i,.55,
                    s*(3.864-.429*i),1.34-.913*i,1.2,1.705,-s*.644,true);
            d.pop();
            d.push(5.888*s,12.74+kick*.917-tap*.148,1.324+.21*kick).tip(-kick*.28);
            turn(d,13,WHISKER,-.772,1.381,.451,1.414,1.683,1.153);
            rim(d,.864,1.47,.453,.14,GOLD,15);
            oval(d,SILK,0,0,.847,1.823,.923,1.761,12);
            for(int i=-1;i<=1;i++){
                double x=1.14*i;
                oval(d,WHISKER,x,-.051,1.912-abs(i)*.32,.659,.81,.712,10);
                stem(d,HONEY,1,7,x,-.103,2.12-.32*abs(i),.364,
                    x+.053*s,-.19,2.841-.32*abs(i),.226,x+.102*s,-.926,2.799-.32*abs(i),0);
            }
            d.pop();
        }
        d.push(-.69,16.569+.157*sin(a*.51),.396).lean(.077*sin(a*.373));
        oval(d,RUST,0,0,.02,5.426,4.036,2.762,15);
        for(int i=0;i<14;i++){
            double q=i*PI/7;
            d.push((i==0?6.245:5.572)*cos(q),3.77*sin(q),2.06+.477*sin(i*4.53))
                .lean(q+.18*sin(a+i)+.08*roar).scale(1.95+.49*sin(i*3.38));
            curl(d,i%2==1?MANE:VERMILION,fine);
            d.pop();
        }
        for(int s:SIDE){
            for(int i=0;i<3;i++){
                double y=i*1.371-1.734;
                d.push(4.611*s,y+.07*sin(a+i),1.82).lean(s*(-1.67+.251*i+.074*sin(a+i)));
                plume(d,i%2==0?VERMILION:MANE,HONEY,0,-1,0,-.38*s,3.772,.766,2.632,-s*.761,true);
                stem(d,HONEY,1,7,.441*s,-.24,.368,.219,-.02*s,1.166,.654,.211,.058*s,2.5,.724,.133,.798*s,3.593,.831,0);
                d.pop();
            }
            tassel(d,VERMILION,3.812*s,-2.075,2.19,4.432,s*.073+.141*sin(a*.41+s));
            stone(d,EYE,3.831*s,-2.141,2.442,.913,1.413);
            stem(d,GOLD,1,7,4.146*s,-1.63,2.241,.139,2.682*s,-3.249,2.811,.156,0,-4.061,2.93,.124);
        }
        d.push(0,-4.008,3.098).lean(.108*sin(a*.411));
        halo(d,1.214,.327,19);
        sun(d,1.2,9);
        d.pop();
        // The muzzle lifts as the lower teeth swing away.
        d.push(1.181,.441,2.959).yaw(.391+.135*sin(t*.027)).tip(.517-.094*roar);
        face(d,t,fine,roar);
        d.pop();
        d.pop();
    }

    private static void curl(FairPaint d,int ink,boolean fine){
        oval(d,ink,0,0,0,1,1,.91,8);
        stem(d,BRASS,1,6,.304,.911,.183,.134,.968,.227,.348,.233,.704,-.606,.586,.249,
            -.171,-.787,.693,.18,-.708,-.059,.767,.149,-.368,.478,.827,.123,.251,.382,.856,.109,
            .381,.011,.941,.076,.035,-.229,.941,0);
        if(fine)stem(d,LIGHT,1,5,.812,-.459,.713,.042,.214,-.854,.889,.062,
            -.268,-.743,.856,.053,-.732,-.132,.936,.021);
    }

    private static void drum(FairPaint d,int s,double tap,boolean fine){
        d.push(s*5.993,10.041,.472);
        turn(d,16,CLARET,-.213,1.707,.176,2.065,.989,2.234,1.579,2.016);
        rim(d,.229,2.139,.275,.078,BRASS,16);
        rim(d,1.603,2.121,.339,.083,HONEY,16);
        turn(d,16,SILK,1.723,2.01,1.786,1.897,1.822-.22*tap,0);
        for(int i=0;i<16;i++){
            d.yaw(PI/8);
            d.box(0,1.252,2.181,.139,.151,.122,LIGHT);
            if(fine)d.box(0,.894,2.221,.097,.78,.112,RIM);
        }
        d.pop();
    }

    private static void face(FairPaint d,double t,boolean fine,double roar){
        oval(d,SILK,0,.572,0,3.806,2.716,2.788,15);
        for(int s:SIDE){
            d.push(2.994*s,2.373,-.783).lean(-.732*s);
            oval(d,HONEY,0,0,0,1.19,1.631,.727,9);
            oval(d,RUST,0,0,.367,.882,1.192,.532,9);
            d.pop();
            d.push(2.194*s,1.379,2.246).yaw(.429*s).lean(s*.34);
            oval(d,INDIGO,0,0,0,1.274,1.021,.658,11);
            oval(d,EYE,0,-.013,.386,1.033,.798,.54,10);
            oval(d,LEAD,-.106*s,0,.816,.476,.552,.292,9);
            d.box(-.226*s,.193,1.082,.302,.306,.127,LIGHT);
            stem(d,HONEY,1,8,-1.414*s,.142,.534,.269,.691*s,1.066,.508,.443,
                1.861*s,1.166,.312,.419,2.402*s,1.946,.152,0);
            plume(d,WHISKER,HONEY,-.876*s,.711,.516,2.34*s,2.223,.351,.781,-s*.674,true);
            d.pop();
        }
        d.push(0,2.648,1.527).scale(1.72);
        d.push(0,.23,.72);
        stone(d,JADE,0,0,.179,.468,.764);
        d.pop();
        curl(d,MANE,fine);
        d.pop();
        oval(d,0x390e22,0,-1.015,2.281,2.36,1.994+.421*roar,1.616,12);
        d.push(0,-1.153,1.551).tip(.199+.295*roar);
        oval(d,WHISKER,0,-.998,1.332,2.292,.996,1.777,13);
        oval(d,CLARET,0,-.632,1.826,2.042,.607,1.481,11);
        oval(d,CORAL,0,-.291,2.113,1.366,.407,1.192,10);
        for(int i=-3;i<=3;i++){
            double x=i*.564;
            double z=3.227-.11*i*i;
            d.push(x,-.693,z);
            turn(d,7,SNOWCAP,0,.323,.387,.236,abs(i)==3?1.255:.582,.03);
            d.pop();
            plume(d,WHISKER,BRASS,x,-.726,z-.146,x*1.3,-2.297-.228*cos(2*i),z-.182,.924,i*.21,fine);
        }
        d.pop();
        for(int s:SIDE){
            oval(d,WHISKER,s*.998,.125,3.124,1.609,.949,1.415,12);
            for(int i=0;i<3;i++){
                d.push(s*(.311+.567*i),-.231,4.204-.131*i);
                turn(d,7,SNOWCAP,-.749,.073,-.49,.287,0,.33);
                d.pop();
                stem(d,HONEY,1,6,1.828*s,.038-.246*i,3.616,.111,3.296*s,.533-.591*i,3.126,.146,
                    4.332*s,.329-.659*i,2.616,.136,5.496*s,.785-.752*i,2.403,0);
            }
            stem(d,SNOWCAP,1,8,1.841*s,-.147,3.173,.518,1.971*s,-.973,3.357,.341,1.342*s,-1.961,3.809,0);
        }
        oval(d,LEAD,0,.714,3.995,1.186,.613,.837,12);
        oval(d,RIM,0,1.182,4.073,.71,.201,.32,8);
        for(int s:SIDE)oval(d,RUST,.531*s,.669,4.731,.269,.236,.185,6);
    }
}
