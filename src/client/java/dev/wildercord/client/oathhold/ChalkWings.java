package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Chalk on old wood and the copy made by the painters. Both versions
 * have a telltale finger on the left, like the picture on Miri's slate. */
final class ChalkWings {
    private ChalkWings(){}
    private static final int MILK=0xfff2be,BLUSH=0xff7748,TEAL=0x199798,SKY=0x71e4ff,INK=0x181c34;
    private static final int[] SIDES={-1,1};
    private static void path(FairPaint d,int color,double w,double...v){
        for(int i=2;i<v.length;i+=2)d.line(v[i-2],v[i-1],.05,v[i],v[i+1],.05,w,color);
    }

    static void keel(FairPaint d){
        d.push(0,-.172,.021).tip(PI/2);
        d.box(0,0,0,6.061,2.076,.141,0x69301c);
        d.box(0,0,.076,5.892,1.971,.031,0x361c25);
        d.push(0,0,.088);
        for(int s:SIDES){
            for(int j=-1;j<=1;j+=2)d.box(s*2.825,j*.862,.061,.063,.062,.033,GOLD);
            d.push(2.369*s,.067,.044).lean(.19*s);
            path(d,MILK,.034,-.351,.02,.419,.02,.133,-.218,-.163,-.218,-.351,.02);
            path(d,MILK,.036,-.13,.082,-.13,.443,.285,.089);
            path(d,SKY,.029,-.42,-.423,-.238,-.334,.061,-.435,.287,-.328,.39,-.391);
            d.pop();
        }
        face(d,false,true,.033);
        d.pop();
        d.pop();
    }
    private static void face(FairPaint d,boolean joke,boolean slate,double pen){
        int color=slate?MILK:joke?GOLD:INK;
        int ink=slate || joke?MILK:INK;
        for(int s:SIDES){
            int wing=slate?SKY:joke?0x5ad6e7:MILK;
            if(joke){
                // Four spread fingertips over the brow and a sideways thumb at
                // the moustache turn the portrait into Tob's hand puppet.
                for(int j=0;j<2;j++){
                    double x=(.135+j*.269)*s,h=1.39-.242*j+(s>0?.06:0);
                    path(d,ink,pen,x-.104,.58,x-.106,h-.098,x-.039,h,x+.044,h,x+.1,h-.098,x+.114,.578);
                }
                if(s<0)path(d,ink,pen,-.567,.218,-.916,.047,-1.16,.109,-1.24,.043,-1.141,-.131,
                    -.926,-.279,-.534,-.35);
                path(d,wing,pen,1.22*s,.389,1.548*s,.552);
                path(d,wing,pen,1.39*s,.123,1.894*s,.192);
                path(d,wing,pen,1.312*s,-.269,1.647*s,-.37);
            }else for(int i=0;i<4;i++){
                double y=.374-i*.141,x=1.826-.138*i;
                path(d,wing,pen,.643*s,y-.18,x*s,y+.321,(x-.221)*s,y-.026,.641*s,y-.341);
            }
            path(d,color,pen,s*.085,.672,s*.418,.563,s*.619,.291,s*.655,.037,
                s*.501,-.387,s*.295,-.604,0,-.657);
            if(!joke)for(int i=0;i<=2;i++){
                double x=s*(.047+.134*i);
                path(d,color,pen,x,.601-.07*i,x+.137*s,.901-.064*i,x+.227*s,.703-.065*i);
            }
            path(d,ink,pen*1.14,.367*s,.105,.292*s,.205,.218*s,.207,.121*s,.135);
            path(d,ink,pen*1.68,.0,-.154,.229*s,-.182,.456*s,-.239,.718*s,-.229,.829*s,-.096);
            if(s<0 && !joke)path(d,BLUSH,pen*1.36,-.726,-.39,-.867,-.317,-.822,-.206);
            path(d,slate?BLUSH:MILK,pen,s*.183,-.34,0,-.451);
        }
        path(d,ink,pen,.062,.123,.061,.031,-.043,-.048,.127,-.067);
    }

    static void banner(FairPaint d,double now,double age,boolean joke){
        double progress=step(age,0,61),t=now*.073;
        double x=-12.56+progress*(1.237+.79*sin(t*.625)),y=18.93+progress*(4.364+.49*sin(t));
        double z=8.487+progress*(5.157+.809*cos(t*.8));
        var anchor=d.pos(-12.624,17.981,8);
        d.push(x,y,z).yaw(PI+.33*cos(t*.613)).lean(.188*sin(t)).tip(.257+.145*sin(t*.587));
        double amount=.32+.68*step(age,0,25);
        d.scale(amount);
        var tie=d.pos(0,-1.244,.129);
        d.thread(anchor,tie,.026,MILK);
        for(int s:SIDES)d.thread(d.pos(.431*s,-.883,.081),tie,.035,GOLD);
        var top=d.pos(0,2.071,0);
        var bottom=d.pos(0,-2.271,0);
        var center=d.pos(0,0,.049);
        for(int s:SIDES){
            var edge=d.pos(s*2.35,0,0);
            int tone=joke?s<0?0x10598c:0x246bc4:s<0?0xe04d1d:0xf68323;
            d.panel(edge,top,center,center,tone);
            d.panel(center,edge,bottom,bottom,FairPaint.tone(tone,208));
            d.thread(edge,top,.067,GOLD);
            d.thread(edge,bottom,.064,GOLD);
            if(!joke)d.thread(edge,d.pos(s*1.601,0,.039),.025,MILK);
            var tail=bottom;
            for(int j=1;j<=13;j++){
                double k=j/13.;
                var next=d.pos(k*(s*.617+.758*sin(k*6-t)), -2.252-2.123*k,.173*sin(k*9+t*.831));
                d.thread(tail,next,.043,s<0?GOLD:SKY);
                tail=next;
            }
        }
        d.push(0,0,.128);
        face(d,joke,false,.061);
        d.pop();
        d.pop();
    }
}
