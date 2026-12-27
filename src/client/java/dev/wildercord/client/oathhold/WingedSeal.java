package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;


/** The winged envelope at each striped roof marks the lamp below.
 * A pair of doves unrolls a gold ribbon before the mail departs. */
final class WingedSeal {
    private WingedSeal(){}
    private static final int[] BOTH={-1,1};
    private static final int RED=0xaf2138,WAX=0xfb5048,IVORY=0xffefbe;

    static void draw(FairPaint d,double now,double trip,boolean near,boolean dark){
        d.push(-7,6,14.8);
        turn(d,12,STEEL,0,.29,.141,.213,.33,.084,.59,.091);
        d.push(0,1.117,0).yaw(.182*sin(now*.041));
        for(int s:BOTH){
            d.push(s*.729,.012,0).lean(s*.315);
            for(int i=0;i<5;i++){
                double length=1.158-.128*i;
                d.push(s*length*.5,.168-i*.142,.012*i).lean(s*(.412-i*.077));
                d.box(0,0,0,length+.13,.198,.143,OXIDE);
                d.box(0,.051,0,length+.072,.151,.159,i%2==0?GOLD:COPPER);
                d.box(0,.108,0,length,.031,.197,CANDLE);
                d.pop();
            }
            d.pop();
        }
        d.box(0,0,0,1.688,1.137,.281,STEEL);
        d.box(0,0,0,1.611,1.058,.296,GOLD);
        d.box(0,0,0,1.511,.914,.327,IVORY);
        for(int s:BOTH){
            d.line(-.74,.439,s*.176,0,-.124,s*.176,.04,RUSSET);
            d.line(.74,.439,s*.176,0,-.124,s*.176,.04,RUSSET);
        }
        d.box(0,-.107,0,.424,.426,.453,RED);
        d.box(0,-.114,0,.338,.337,.484,WAX);
        d.box(0,-.059,0,.156,.16,.536,GOLD);
        d.pop();
        d.pop();
        if(!near)return;
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int i=0;i<10;i++){
            double t=(now*.019+i*.1)%1;
            double rad=.36*(1-.38*t);
            d.box(-8+rad*sin(2*PI*t),3.322+.817*t,15+rad*cos(2*PI*t),
                .032,.069,.038,i%3==0?GOLD:CANDLE);
        }
        if(trip>=0 && trip<52){
            for(int i=0;i<2;i++){
                double angle=PI*i+trip*.136,fly=1.817+trip*.034;
                double y=3.6+.092*trip+.978*sin(angle);
                d.push(-7+sin(angle)*fly,y,17.506+cos(angle)*fly)
                    .yaw(angle+PI/2).lean(.261).tip(-.42);
                BlackBirds.bird(d,8+3*i,1,sin(trip*.64));
                for(int j=0;j<9;j++){
                    double u=j/8.;
                    d.box(.152*sin(u*6+angle),-.137*u,-.471-u,.063,.037,.184,j%2==0?GOLD:CANDLE);
                }
                d.pop();
            }
        }
        d.stallLight(dark);
    }
}
