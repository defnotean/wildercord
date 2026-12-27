package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** Folded brass swallow. +Z to the front. Two hinged spars can tuck
 * the primary feathers under the shoulder when the bird is at rest. */
final class BrassWing {
    private BrassWing(){}
    private static final int INK=0x211738,LOW=0x873929,BRASS=0xf89929,EDGE=0xffdd68,
        HIGH=0xfff9c9,SKY=0x57fafa;
    static void bird(FairPaint d,int color,double t,double lift,boolean letter,int detail){
        int shade=tone(color,138);
        double slow=cos(.117*t);
        int n=detail==2?12:detail==1?8:5;
        oval(d,shade,0,.012,-.044,.197,.209,.516,n);
        oval(d,BRASS,0,-.052,-.003,.182,.176,.373,n);
        oval(d,HIGH,0,-.069,.166,.175,.143,.274,n);
        for(int s:SIDE){
            d.push(s*.119,.078,.069).yaw(s*PI*.5);
            oval(d,LOW,0,0,.011,.172,.174,.083,n);
            oval(d,EDGE,0,0,.038,.143,.146,.074,n);
            oval(d,INK,0,0,.052,.116,.117,.071,n);
            if(detail>0){
                d.push(0,0,.122).lean(t*.097);
                int spokes=detail==1?4:8;
                for(int i=0;i<spokes;i++){
                    d.lean(2*PI/spokes);
                    d.box(.073,0,0,.126,.033,.029,BRASS);
                }
                d.pop();
                oval(d,SKY,0,0,.122,.032,.032,.047,5);
            }
            d.pop();
        }
        // The head stays fairly level, even when the rest is pitching.
        d.push(0,.111,.291).yaw(.317*(1-lift)*sin(t*.121)).tip(.122*cos(t*.104)-.122*lift);
        oval(d,color,0,0,.061,.184,.179,.223,n);
        oval(d,BRASS,0,-.076,.082,.16,.121,.189,n);
        for(int s:SIDE){
            d.push(.114*s,.011,.159).yaw(.956*s);
            oval(d,EDGE,0,0,.026,.091,.093,.051,n);
            oval(d,INK,0,.002,.046,.071,.071,.048,n);
            oval(d,SKY,0,.001,.076,.045,.045,.032,n);
            if(detail>0){
                oval(d,HIGH,-.014*s,.024,.098,.019,.021,.017,5);
                d.push(s*.086,.074,-.088).lean(s*.682).tip(.69);
                d.box(0,0,-.103,.054,.037,.256,EDGE);
                d.pop();
            }
            d.pop();
        }
        d.push(0,-.043,.218).tip(1.764);
        turn(d,6,EDGE,0,.09,.119,.057,.221,0);
        d.pop();
        d.push(0,-.087,.21).tip(1.847+.134*slow);
        turn(d,5,LOW,0,.067,.163,0);
        d.pop();
        d.pop();
        for(int s:SIDE){
            d.push(s*.043,.048,-.381).yaw(-s*(.333+.122*slow+.291*(1-lift))).tip(.056*slow);
            d.box(0,0,-.26,.087,.044,.587,EDGE);
            d.box(0,0,-.558,.065,.041,.286,color);
            d.push(0,0,-.649).yaw(s*.223);
            d.box(0,0,-.145,.038,.039,.373,BRASS);
            d.pop();d.pop();
            d.push(s*.082,-.144,.013).tip(.58*lift);
            rod(d,LOW,.021,0,0,0,0,-.108,-.049);
            rod(d,EDGE,.019,0,-.108,-.049,0,-.103,.073);
            d.pop();
            d.push(.133*s,.119,.091).scale(s,1,s);
            wing(d,color,s,t,lift,detail);
            d.pop();
        }
        if(letter)note(d,color,.799);
    }
    private static void wing(FairPaint d,int c,int s,double t,double lift,int detail){
        double beat=t*.471;
        double rise=sin(beat-.15*s);
        double lag=sin(beat-.96);
        double fold=1-lift;
        double tip=.281+.127*rise;
        // The negative side uses the same positive scale handedness
        // by reversing the fore-aft offsets, including the sweep angle.
        d.lean(lift*(.833*rise+.144)+.092*fold).yaw(s*(1.088*fold-.233*lift));
        d.box(.227,0,0,.441,.061,.081,BRASS);
        int count=detail==0?3:5;
        for(int i=0;i<count;i++){
            double f=(i+.5)/count;
            d.push(.438*f,-.014-.033*f,0).yaw(-s*(.285+.284*f));
            double h=(.328-.106*f)*(1-.31*fold);
            d.box(0,0,-s*h*.5,.511/count,.042,h,(i%2)==0?c:tone(c,196));
            d.box(0,.004,-s*(h-.023),.506/count,.049,.058,EDGE);
            if(detail>0)d.box(0,.018,-s*h*.5,.015,.019,h,BRASS);
            d.pop();
        }
        d.push(.413,0,0).lean(lift*(lag-rise)*.747-tip).yaw(s*(.451+.289*lift-.993*fold));
        oval(d,EDGE,0,0,0,.093,.061,.094,6);
        d.box(.239,0,0,.511,.042,.046,EDGE);
        int group=detail==0?4:detail==1?6:8;
        for(int i=0;i<group;i++){
            double f=(i+.41)/group;
            double length=.426+.321*f;
            d.push(.476*f,0,0).yaw(s*(.115+f*.903)).tip(-s*lift*lag*.212);
            double w=(.483+.252*f)/group;
            d.box(0,0,-s*length*.421,w,.041,.86*length,i%2==0?c:tone(c,177));
            d.box(0,.009,-s*length*.842,w,.044,.077,BRASS);
            d.box(0,0,-s*length*.916,w*.696,.03,.132,EDGE);
            if(detail>0){
                d.box(0,.021,-s*length*.444,.019,.009,.841*length,HIGH);
                d.box(0,-.021,-s*length*.256,w*.72,.008,.091,BRASS);
            }
            d.pop();
        }
        d.pop();
    }
    static void note(FairPaint d,int color,double scale){
        d.push(0,-.295,.022).scale(scale);
        d.box(0,0,0,.486,.104,.221,HIGH);
        d.box(0,0,0,.073,.117,.229,color);
        d.box(0,0,0,.493,.109,.043,BRASS);
        oval(d,0xc31f28,0,-.054,0,.062,.047,.052,6);
        d.pop();
    }
}
