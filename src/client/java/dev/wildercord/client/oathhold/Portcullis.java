package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GateQuarters;
import dev.wildercord.client.oathhold.HighBadges.Silk;
import static dev.wildercord.client.oathhold.WatchCabinet.*;

/** Two winding rooms. One wall carries hawsers on a wooden drum.
 * The other uses a pair of meshing wheels and two travelling weights. */
final class Portcullis {
    private Portcullis(){}
    static double travel(double t){
        return 1.371*sin(t*.021);
    }

    static void wheel(FairPaint d,int teeth,double r,double angle,int lod){
        d.push(0,0,0).lean(angle).scale(r);
        int n=lod==0?12:teeth;
        int wood=teeth>=20?BEAD:STEEL;
        for(int i=0;i<teeth;i++){
            d.push(0,0,0).lean(2*PI*i/teeth);
            d.box(0,.991,0,2.74/teeth,2.22/teeth,.263,wood);
            if(lod>0)d.box(0,1.026,.128,2.38/teeth,1.523/teeth,.064,BRASS);
            if(i%3==0){
                d.box(0,.516,0,.126,.781,.158,wood);
                d.box(0,.526,.085,.053,.754,.031,BRASS);
                if(lod>0)d.box(0,.83,.106,.064,.073,.087,CANDLE);
            }
            d.pop();
        }
        d.push(0,0,-.013).tip(PI/2);
        rim(d,0,.836,.283,.076,wood,n);
        rim(d,.107,.908,.085,.057,GOLD,n);
        turn(d,n,BRASS,-.236,.31,.174,.295,.237,.215,.246,0);
        if(lod>0)rim(d,.207,.237,.075,.021,HONEY,n);
        d.pop();
        d.box(0,0,.249,.226,.226,.113,INK);
        d.pop();
    }
    private static void rope(FairPaint d,double travel,int s,int lod){
        d.push(s*1.35,0,-5.611);
        d.box(0,4.941,0,.098,3.952,.098,BEAD);
        double y=2.646+travel*s;
        d.box(0,(y+6.826)*.5,.141,.094,6.826-y,.119,HONEY);
        if(lod>0)for(int i=0;i<18;i++){
            double pitch=y+.374*i;
            if(pitch>6.33)break;
            d.push(0,pitch,.132).yaw(PI/2*i).scale(.108,.149,.078);
            halo(d,1,.304,6);
            d.pop();
        }
        d.push(0,y-.596,.157);
        turn(d,9,STEEL,-.51,0,-.444,.31,.295,.298,.511,.121,.613,.079);
        for(int j:SIDE)rim(d,.343*j-.027,.31,.128,.031,GOLD,9);
        d.box(0,-.009,.291,.212,.254,.046,BRASS);
        if(lod>0)d.box(0,-.009,.319,.139,.158,.021,HONEY);
        d.pop();d.pop();
    }
    private static void spool(FairPaint d,double travel,int lod){
        d.push(0,2.626,-5.692).lean(PI/2).yaw(travel);
        int n=lod>0?14:8;
        turn(d,n,BURL,-1.857,.192,-1.467,.191,-1.467,.659,1.434,.659,1.434,.224,1.867,.214);
        for(int s:SIDE){
            rim(d,1.458*s,1.002,.133,.095,GOLD,n);
            band(d,s*1.473,s<0?1.008:.19,s*1.473,s<0?.19:1.008,BURL,n);
            for(int i=0;i<6;i++){
                d.push(0,1.491*s,0).yaw(i*PI/3);
                d.box(0,0,.514,.127,.09,.889,COPPER);
                d.pop();
            }
        }
        for(int i=-8;i<=8;i++){
            double r=.716+.072*cos(i*.573);
            rim(d,i*.169,r,.168,.068,i%3==0?COPPER:0xd49950,n);
        }
        d.pop();
        for(int i=-2;i<=2;i++){
            double x=.488*i;
            rod(d,BEAD,.153,x,2.635,-6.356,x,6.952,-6.264);
            if(lod>0)for(int j=0;j<6;j++){
                double y=3.836+.392*j+travel*.382;
                d.push(x,y,-6.269).lean(.427);
                d.box(0,0,0,.164,.093,.176,HONEY);
                d.pop();
            }
        }
    }
    static void draw(FairPaint d,GateQuarters q,Silk m,int rug,double t,boolean dark,int lod){
        GuardRooms.rug(d,0,.931,2.583,10.671,rug,lod);
        double wind=travel(t);
        if(q.archive()){
            spool(d,wind,lod);
            for(int s:SIDE){
                d.push(1.911*s,2.665,-5.397).scale(.776);
                wheel(d,12,.996,wind,lod);
                d.pop();
            }
        }else{
            d.push(-.344,2.829,-6.107);
            wheel(d,24,1.276,wind,lod);
            d.pop();
            d.push(1.124,4.057,-6.135);
            wheel(d,12,.638,PI/12-2*wind,lod);
            d.pop();
            for(int s:SIDE)rope(d,wind,s,lod);
        }
        for(int s:SIDE){
            d.push(3*s,1.022,0).yaw(-s*PI/2);
            for(int j=-1;j<=1;j++){
                d.push(j,-.551,.519);
                drawer(d,.919,.856,lod);
                d.pop();
            }
            if(q.archive()){
                for(int j=-1;j<=1;j++){
                    d.push(j*.868,0,0);
                    turn(d,7,BURL,0,.302,.126,.279,.156,.216,.721,.21,.73,.281,.857,.273,.866,0);
                    for(int i=0;i<6;i++)rim(d,.169+.092*i,.259,.096,.029,
                        j==0?m.dye():j*s<0?SILK:COPPER,8);
                    d.pop();
                }
            }else{
                d.push(0,-1,0);
                WatchArms.hammer(d,-.531,.094,.51);
                d.pop();
                d.push(.487,.118,.051).tip(-PI/2);
                wheel(d,12,.356,.31,lod);
                d.pop();
            }
            d.pop();
            d.push(s*2.39,5.739,-5.511).scale(.701);
            WatchOffice.pennant(d,q,m,lod,t+s*14);
            d.pop();
        }
    }
}
