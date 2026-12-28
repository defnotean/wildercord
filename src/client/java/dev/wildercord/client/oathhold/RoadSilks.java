package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SunBearer;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** A parade coat worn over the citizen's own clothes. Its cuffs track
 * the hand bones, the tails the stride and the plume the sight line.
 * All dimensions are in the citizen rig's sixteenths. */
final class RoadSilks {
    static final int NAVY=0x192448,BLUECOAT=0x27365d,IVORY=0xffeab6,CLASP=0xffb22b;
    private RoadSilks(){}
    static void uniform(FairPaint d,LampHands p,SunBearer f,Vector3f hi,Vector3f lo,int detail){
        var spine=p.spine();
        double t=p.t(),st=p.speed()*cos(p.stride());
        int silk=MenuCarving.glaze(f.dish()),shade=MenuCarving.cup(f.dish());
        int coat=f.lantern()?NAVY:0x143b4a;
        d.push(0,11.4+p.lift(),0).rotate(spine);
        // Cropped jacket, vertical braid, waist sash and brass studs.
        d.box(0,5.862,-.08,8.66,10.82,6.75,coat);
        d.box(0,5.814,-3.61,4.226,10.561,.709,BLUECOAT);
        d.box(0,1.004,-.11,9.538,2.443,7.398,shade);
        d.box(0,1.182,-.11,9.693,1.454,7.542,silk);
        d.box(0,1.172,-4.271,2.064,1.866,.947,GOLD);
        for(int s:SIDE){
            d.box(s*1.912,6.494,-4.048,.317,8.946,.426,CLASP);
            d.box(s*4.228,10.362,-.11,3.181,1.451,7.041,shade);
            d.box(s*4.322,10.891,-.28,3.293,.624,7.32,GOLD);
            d.push(s*2.162,1.429,2.948).lean(-s*(.161+.086*st)).tip(-.184-.18*p.speed()+s*st*.211);
            d.box(0,-4.262,1.198,4.61,8.328,1.841,coat);
            d.box(0,-7.884,1.276,4.731,.467,2.034,CLASP);
            d.pop();
            if(detail>0){
                d.box(s*4.679,8.238,-2.217,.466,4.12,1.24,silk);
                d.box(s*4.663,6.287,-2.187,.573,.92,1.516,GOLD);
                for(int i=0;i<3;i++)
                    d.box(s*(3.316+i*.973),9.852,-3.738,.36,1.61+.308*i,.734,CANDLE);
                for(int i=0;i<3;i++)
                    d.box(s*1.521,3.538+i*2.411,-4.442,.664,.613,.618,IVORY);
            }
        }
        for(int i=0;i<3;i++)
            d.box(0,3.537+i*2.411,-4.048,4.954,.394,.472,GOLD);
        d.pop();
        // The visor swings with the joint above the neck. Cancel
        // the body's rotation, retaining the shift of the socket.
        var pivot=spine.transform(new Vector3f(0,11.85F,0));
        d.push(pivot.x,11.4+p.lift()+pivot.y,pivot.z).rotate(p.gaze());
        d.push(0,8.274,-.21).lean(f.lantern()?.069:-.055).tip(.067);
        d.box(0,2.761,0,10.363,6.21,9.809,coat);
        d.box(0,5.266,0,10.658,.773,10.126,shade);
        d.box(0,5.672,0,10.827,.434,10.284,CLASP);
        d.box(0,.443,-.207,10.592,1.38,10.288,GOLD);
        d.box(0,-.237,-4.134,9.383,.625,4.914,NAVY);
        d.box(0,-.263,-6.608,9.581,.213,.384,CLASP);
        d.push(0,2.671,-5.148).lean(.785);
        d.box(0,0,0,2.725,2.725,.661,GOLD);
        d.box(0,0,-.36,1.991,1.991,.525,silk);
        if(detail>0)d.box(0,0,-.63,.874,.874,.449,IVORY);
        d.pop();
        if(detail>0)for(int s:SIDE){
            d.box(s*4.209,3.212,-4.843,.336,3.979,.488,GOLD);
            d.box(s*3.357,2.529,-5.058,.297,2.864,.298,shade);
            d.box(s*5.257,1.191,-2.504,.338,1.864,1.67,CLASP);
        }
        int side=f.lantern()?-1:1;
        d.push(4.508*side,3.337,-4.538).lean(side*(.367+.069*p.breath())).tip(.087*st);
        turn(d,7,GOLD,-.61,.39,1,.701,2,.396);
        d.push(0,1.613,0).lean(-side*.243);
        for(int j=0;j<(detail>0?3:1);j++){
            double len=8.847-j*1.73;
            double x=(4.774-j*2.839)*side, y=1.48-.341*j;
            double sway=.354*st+.148*sin(t*.21);
            plume(d,j==1?silk:SNOWCAP,CLASP,0,0,.141*j,
                x+sway,len*.281,-.36+j*.29,2.142,side*.22,detail>1);
            plume(d,j==1?silk:IVORY,CLASP,x+sway,len*.281,-.36+j*.29,
                x*1.47+1.83*side+sway,y-2.924-j*.941,-.223+j*.342,2.132,-side*.405,detail>1);
        }
        d.pop();d.pop();d.pop();d.pop();
        // White gloves always use the reachable, IK-limited targets.
        cuff(d,hi,silk);
        cuff(d,lo,shade);
    }
    private static void cuff(FairPaint d,Vector3f h,int c){
        d.push(h.x,h.y,h.z);
        d.box(0,.702,.24,2.692,1.084,2.719,c);
        d.box(0,.986,.143,2.786,.412,2.91,GOLD);
        d.box(0,-.309,-.236,2.534,1.754,2.683,IVORY);
        d.pop();
    }
}
