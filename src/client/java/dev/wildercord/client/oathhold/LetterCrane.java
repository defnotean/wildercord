package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** The flock was folded above the ferry office. The big crane's wrist
 * uncurls after its elbow. Each primary has a slightly different lag. */
final class LetterCrane {
    private LetterCrane(){}
    private static final int BONE=0xfff8e6, PEARL=0xe8dff3, ROSE=0xffa4cc;

    static void draw(FairPaint d,double t,boolean fine,boolean night,double cheer){
        double beat=sin(t*.046),up=cheer*.95;
        for(int s:SIDE){
            stem(d,BRASS,1,7,.752*s,14,1.1,.169,.923*s,11.65,1.06,.132,
                1.116*s,10.96,1.12,.157,1.827*s,8.931,1.96,.088,2.982*s,6.91,2.38,.063,
                3.04*s,5.96,2.368,0);
            bend(d,LIGHT,.059,.752*s,14,1.272,.923*s,11.65,1.177,1.116*s,10.96,1.263,
                1.827*s,8.931,2.052,2.982*s,6.91,2.439);
        }
        d.push(0,14.902+.179*beat+up*.188,1.393).lean(.065*sin(t*.023));
        for(int s:SIDE)wing(d,t,s,fine,up);
        for(int i=0;i<9;i++){
            double q=i*.125;
            plume(d,i<3?INDIGO:PEARL,HONEY,.388-i*.274,-.02,.44,
                -1.59-4.53*q,-6.77+2.92*q,-.975+.91*q,1.31-.38*q,.62,fine);
        }
        d.push(.062,-.337,.2).lean(.381);
        oval(d,BONE,0,0,0,3.13,1.692,1.65,13);
        for(int i=0;i<5;i++){
            plume(d,i%2==0?BONE:PEARL,BRASS,1.642,.731-.311*i,.975,
                -3.027+.081*i,-.334-.393*i,1.331-.172*abs(i-2),1.234,.561,true);
        }
        d.pop();

        // S-shaped neck laid in two ribbons, a black nape and gold piping.
        d.push(.833,.115,.636).lean(.052*beat+.146*up);
        stem(d,BONE,1,12,-.282,-.5,0,1.133,.566,.085,.064,1.263,1.262,1.311,.058,1.071,
            1.56,2.925,.148,.762,1.306,4.289,.327,.676,.713,5.389,.604,.553,
            -.331,6.28,.831,.544,-1.638,6.62,.96,.561,-2.482,6.47,1.07,.401);
        stem(d,INDIGO,1,8,1.85,2.791,.15,.021,1.62,4.431,.421,.234,
            1.05,5.61,.653,.286,.047,6.522,.838,.341,-.961,6.893,.993,.411,-1.967,6.71,1.138,.381);
        bend(d,RIM,.054,.411,.086,1.334,1.261,1.29,1.157,1.55,2.938,.912,1.296,4.313,1.006,
            .682,5.407,1.202,-.314,6.311,1.386,-1.684,6.631,1.534);
        d.push(-1.985,6.498,1.142).lean(.831+.079*beat-.104*up).yaw(.245+.104*sin(t*.033));
        oval(d,BONE,0,0,0,1.532,.876,.814,13);
        oval(d,CLARET,-.181,.583,0,1.076,.413,.521,10);
        for(int i=0;i<6;i++){
            plume(d,CORAL,HONEY,-.946+i*.243,.682,.226,.025+i*.395,
                1.065+.099*beat+i*.118,.245,.413,.28,fine);
        }
        plume(d,BRASS,RIM,-.937,.044,0,-3.718,.01,.194,.419,.077,true);
        plume(d,HONEY,INDIGO,-.91,-.133,0,-3.718,.01-.077*beat,.194,.267,.117,true);
        for(int s:SIDE){
            d.push(-.399,.086,.687*s).yaw(s<0?PI:0);
            oval(d,INDIGO,0,0,0,.319,.234,.144,9);
            d.box(-.052*s,.053,.144,.118,.112,.018,LIGHT);
            d.pop();
            plume(d,HONEY,RIM,.021,.464,.492*s,3.427,1.145+.117*s,.541*s,.248,.184,true);
        }
        d.pop();
        d.pop();
        for(int i=0;i<3;i++){
            d.push(-.87+i*.722,.25-.67*sin(i*1.72),1.886).lean(.087*beat+i*.89);
            flower(d,(1-.244*i),fine);
            d.pop();
        }
        d.pop();
        if(fine){
            for(int i=0;i<9;i++){
                double a=2.51*i+t*.013,dy=.327*sin(i+.113*t);
                d.push(10.22*sin(a),17.31+5.136*cos(i*4.32)+dy,
                    2.6+6.97*cos(a)).yaw(PI*.5-a).scale(.52+.21*abs(sin(i*1.23)));
                paper(d,t+i*31,i%2==1?ROSE:BONE);
                d.pop();
            }
        }
    }

    static void flower(FairPaint d,double r,boolean fine){
        d.push(0,0,0).scale(r);
        for(int i=0;i<5;i++){
            d.lean(PI*.4);
            plume(d,i%2==1?0xff70a1:ROSE,BONE,0,0,0,0,1.07,.173,.784,.03,fine);
            if(fine)d.box(0,.311,.168,.115,.293,.057,CLARET);
        }
        oval(d,HONEY,0,0,.242,.261,.268,.158,7);
        d.pop();
    }

    private static void wing(FairPaint d,double t,int s,boolean fine,double up){
        double joint=.038+.112*sin(t*.046-.716*s)+.148*up;
        d.push(1.028*s,.078,-.272).lean(s*joint);
        double a=t*.046-.721*s;
        stem(d,HONEY,1,8,0,0,0,.1,1.922*s,.884,.032,.64,3.91*s,2.457,.367,.48,
            5.13*s,2.85,.724,.19);
        d.push(3.386*s,1.726,.089).lean(s*(.109*sin(a-1.116)+.16*up));
        for(int i=0;i<=12;i++){
            double q=i/12.,r=sin(.7*q*PI);
            double dy=.257*sin(a-.116*i);
            double h=-4.319+q*4.23+7.343*q*q+dy;
            plume(d,i<2?SILK:i%2==0?BONE:PEARL,BRASS,(q*3.46-1.43)*s,.025+1.09*q,.096,
                (1.366+r*5.388)*s,h,-1.74+q*1.981,1.711+.176*r,s*(q-.749)*1.46,fine||i%2==0);
        }
        for(int i=0;i<8;i++){
            double q=i/7.,k=sin(q*1.76);
            plume(d,i%2==0?PEARL:BONE,HONEY,-.624*s+.887*q*s,.684*q,.486,(.728+3.91*k)*s,
                -3.378+6.225*q,-.178+.423*q,1.376,-s*.541,true);
        }
        d.pop();
        for(int i=0;i<8;i++){
            double q=i/7.;
            plume(d,i%2==0?BONE:SILK,BRASS,(1.04+2.71*q)*s,1.446*q,.561,
                (2+3.533*q)*s,-1.934+q*4.76,.59+.347*q,1.489,-.441*s,true);
        }
        bend(d,HONEY,.111,.137*s,.182,.81,1.423*s,.986,.967,3.935*s,2.607,.98,4.414*s,3.171,.887);
        d.pop();
    }

    static void paper(FairPaint d,double t,int ink){
        double rise=sin(.19*t)*.81;
        for(int s:SIDE){
            plume(d,ink,HONEY,0,0,0,1.126*s,rise+.247,-.368,.801,.41*s,false);
        }
        d.box(0,0,0,.187,.242,.953,ink);
        rod(d,ink,.086,0,0,.371,0,.403,.624);
        rod(d,BRASS,.063,0,.403,.624,0,.248,.821);
        plume(d,SILK,BRASS,0,.032,-.326,0,.439,-1.09,.207,.03,false);
    }
}
