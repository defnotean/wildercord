package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.rod;
import static java.lang.Math.*;

/** A hammered piece of the dragon's gold, about a finger and a half
 * across. The missing crescent is cut out of the right edge, so the
 * same nick reads from either side while Elva turns. */
final class MoonPin {
    private MoonPin(){}
    private static final int INK=0x792f18, AMBER=0xd56616, LEAF=0xffb62b, FLASH=0xffed90;
    private static final int DENIM=0x122658, TIDE=0x1d6bd0, LIGHT=0x65e7ff;

    // Stamped rows, right to left from the raised crown to the point.
    private static final int[] LEFT={-3,-5,-6,-7,-7,-7,-7,-6,-5,-4,-3,-1};
    private static final int[] RIGHT={3,5,6,4,3,3,4,6,5,4,3,1};
    static void stamp(FairPaint d,boolean fine,double glint){
        if(!fine){
            d.box(0,.14,0,1.38,1.12,.29,LEAF);
            d.box(0,-.5,0,.75,.47,.25,AMBER);
            return;
        }
        for(int j=0;j<LEFT.length;j++){
            int l=LEFT[j],r=RIGHT[j];
            double y=(5.5-j)*.14;
            d.box((l+r)*.064,y,0,(r-l)*.128,.141,.188,j>8?INK:AMBER);
            if(j==11)continue;
            int colour=j<3?FLASH:j==7?AMBER:LEAF;
            d.box((l+r)*.064,y,0,(r-l-2)*.128,.141,.241,colour);
        }
        d.box(-.157,.17,0,.254,.871,.318,glint>.5?0xfffad2:FLASH);
        d.box(-.157,-.37,0,.18,.3,.298,LEAF);
        d.box(-.616,.119,0,.126,.248,.283,FLASH);
        d.box(.351,-.264,0,.137,.185,.273,INK);
        d.box(0,.529,0,.244,.208,.355,INK);
        d.box(0,.77,0,.116,.53,.406,LEAF);
    }

    private static void tail(FairPaint d,int side,double t,double pace,boolean fine){
        int count=fine?7:4;
        double length=(side>0?5.74:4.43)/count;
        d.push(side*.26,0,0);
        double before=0;
        for(int i=0;i<count;i++){
            double u=(i+.5)/count;
            double angle=side*(.334-.392*u)+(.168+.278*pace)*sin(t*.194-4*u+side);
            d.lean(angle-before).tip(-(.374+.247*sin(t*.214-2*u+side))/count);
            double w=.605*(1-.203*u);
            if(i==count-1)w*=.68;
            d.box(0,-length*.5,0,w,length+.055,.139,(i&3)==2?0x2455ac:TIDE);
            if(fine){
                d.box(w*-.412,-length*.5,0,.103,length+.055,.156,DENIM);
                d.box(w*.391,-length*.5,0,.082,length+.055,.162,LIGHT);
                if(i==count-1)d.box(0,-length+.162,0,w+.07,.144,.168,LEAF);
            }
            before=angle;
            d.push(0,-length,0);
        }
        for(int i=0;i<=count;i++)d.pop();
    }
    // Kavi saved the unworn ivory satin from the wedding coat.
    // A dove in the margin of her cuff matches the one over the ear.
    static void dove(FairPaint d,boolean fine){
        int silk=0xfff5d3,fold=0xd5aec1;
        d.box(.079,-.068,0,1.384,.527,.306,fold);
        d.box(.192,.013,-.09,1.441,.418,.287,silk);
        d.push(.772,.216,0).lean(.21);
        d.box(0,0,0,.627,.688,.393,silk);
        d.box(.462,.054,0,.337,.167,.143,LEAF);
        if(fine)d.box(.093,.098,-.204,.156,.159,.084,0x301c39);
        d.pop();
        for(int i=0;i<(fine?3:1);i++){
            d.push(-.062-.338*i,.341-.193*i,-.104+.031*i).lean(.839+.251*i);
            d.box(0,.458,0,.493,1.3-i*.165,.227,fold);
            d.box(-.057,.52,-.122,.311,1.121-i*.143,.095,silk);
            d.pop();
        }
        d.push(-.831,-.147,0).lean(-.46);
        d.box(-.074,-.024,0,.824,.372,.217,silk);
        if(fine)d.box(-.138,-.148,-.079,.689,.067,.191,0xe4b891);
        d.pop();
        if(fine)d.box(.248,-.226,-.234,.414,.159,.086,LEAF);
    }
    static void braid(FairPaint d,boolean ribbon,double time,float stride,boolean fine){
        double lean=.17*sin(.213*time)+.11*stride;
        d.push(3.857,4.374,-3.216).yaw(-.344).lean(.161);
        rod(d,INK,.212,-1.142,.35,1.059,.029,.087,-.197);
        rod(d,LEAF,.093,-1.179,.317,.883,.08,.078,-.287);
        if(ribbon){
            tail(d,-1,time,stride,fine);tail(d,1,time,stride,fine);
            for(int side=-1;side<=1;side+=2){
                d.push(side*.678,.147,-.018).lean(side*.344);
                d.box(0,0,0,.776,.764,.298,DENIM);
                d.box(0,.072,-.094,.748,.527,.295,TIDE);
                d.box(.2*side,.22,-.243,.264,.158,.107,LIGHT);
                d.pop();
            }
            d.box(0,0,-.16,.638,.684,.53,TIDE);
        }
        d.push(.083,-.691,-.631).lean(lean).yaw(.221*sin(.24*time)).scale(1.163);
        stamp(d,fine,cos(.246*time));
        d.pop();d.pop();
    }
}
