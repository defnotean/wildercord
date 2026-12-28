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

/** The moon and sun share an axis. Both the long glass and the
 * little brass sky in the other tower follow the overworld day. */
final class WatchGlass {
    private WatchGlass(){}
    static double dial(double sky){
        return 2*PI*(sky%24000)/24000;
    }
    private static void mounting(FairPaint d,int lod){
        int n=lod>0?16:8;
        turn(d,n,WALNUT,0,.404,.131,.663,.251,.639,.33,.439,.42,.234,.636,.225,.771,.301,.849,.244);
        rim(d,.232,.646,.074,.029,GOLD,n);
        rim(d,.473,.267,.117,.022,BRASS,n);
        rim(d,.786,.298,.052,.021,HONEY,n);
    }
    static void model(FairPaint d,double angle,boolean dark,int lod){
        mounting(d,lod);
        int n=lod==2?24:14;
        d.push(0,1.976,0).lean(-.313);
        halo(d,1.287,.077,n);
        d.push(0,0,0).tip(.478).yaw(.973);
        halo(d,1.257,.051,n);
        d.pop();
        d.push(0,0,0).tip(1.233);
        halo(d,1.33,.058,n);
        for(int i=0;i<16;i++){
            d.push(0,0,0).lean(i*PI/8);
            d.box(0,1.334,0,.042,i%4==0?.282:.113,.106,CANDLE);
            d.pop();
        }
        d.pop();
        d.box(0,0,0,.047,2.878,.047,GOLD);
        oval(d,0x103d81,0,0,0,.463,.463,.463,lod>0?12:8);
        d.push(0,0,0).yaw(angle);
        for(int i=0;i<9;i++){
            d.push(0,0,0).yaw(i*2.398).tip(.376*sin(3.192*i));
            oval(d,i%3==0?MOSS:0x6bb48a,0,0,.432,.157,.121,.055,6);
            d.pop();
        }
        d.pop();
        d.push(0,0,0).lean(angle);
        d.box(0,0,0,2.148,.046,.053,BRASS);
        glow(d);
        oval(d,GOLD,1.097,0,0,.196,.196,.196,8);
        oval(d,0xcaf1ff,-1.059,0,0,.134,.134,.134,8);
        if(lod>0){
            for(int i=0;i<9;i++){
                d.push(1.097,0,0).lean(i*2*PI/9);
                shard(d,HONEY,LIGHT,0,.155,0,0,.321,0,.073,.042,false);
                d.pop();
            }
            d.box(-1.081,.042,.116,.062,.064,.047,SNOWCAP);
        }
        WatchCabinet.lamplight(d,dark);
        d.pop();d.pop();
    }
    static void scope(FairPaint d,double a,Silk m,int lod){
        mounting(d,lod);
        int n=lod>0?14:8;
        d.push(0,1.089,0).yaw(.962+.345*cos(a));
        for(int s:SIDE){
            d.push(.51*s,-.089,0).yaw(.5*PI);
            halo(d,.291,.139,12);
            d.box(0,-.263,0,.179,.627,.184,BRASS);
            rod(d,HONEY,.143,0,-.561,0,0,-.593,-s*.481);
            d.pop();
        }
        d.tip(.412+.188*abs(sin(a))).tip(-PI/2);
        turn(d,n,BRASS,-1.484,.182,-1.377,.206,-1.308,.152,-.957,.144,-.902,.223,-.692,.232);
        turn(d,n,m.shade(),-.69,.238,-.629,.265,.439,.357,.576,.437,1.778,.437);
        for(double y:new double[]{-.618,-.297,.119,.489,.731,1.511}){
            double r=y>.474?.453:.354+.127*y;
            rim(d,y,r,.118,.033,GOLD,n);
        }
        rim(d,1.759,.466,.219,.032,HONEY,n);
        rim(d,-1.497,.198,.093,.016,INK,n);
        band(d,-1.555,0,-1.555,.147,SKY,n);
        band(d,1.847,.444,1.847,0,PEACOCK,n);
        oval(d,JADE,0,1.856,0,.379,.058,.379,9);
        oval(d,SNOWCAP,.129,1.909,.076,.117,.016,.075,6);
        if(lod>0)for(int i=0;i<9;i++){
            d.push(0,0,0).yaw(i*2*PI/9);
            shard(d,m.dye(),HONEY,0,.781,.442,0,1.426,.456,.185,.061,true);
            d.pop();
        }
        d.pop();
    }
    /** A different constellation is pinned to the sky at each gate. */
    static void map(FairPaint d,GateQuarters q,double t,boolean dark,int lod){
        double phase=q.gate().face().ordinal()*.937+(q.gate().outer()?1.17:0);
        d.box(0,0,0,4.761,3.884,.139,0x151637);
        for(int s:SIDE){
            d.box(2.39*s,0,.074,.084,3.851,.088,HONEY);
            d.box(0,1.898*s,.074,4.813,.103,.118,GOLD);
        }
        d.push(0,0,.12);
        halo(d,1.688,.052,24);
        d.pop();
        double x=-1.727,y=.237;
        glow(d);
        for(int i=1;i<=11;i++){
            double u=-1.727+.314*i,v=.818*sin(i*.892+phase)+.125*cos(i*5)+.16;
            d.line(x,y,.162,u,v,.162,.023,0x658ac7);
            glint(d,u,v,.196,.116+.046*sin(t*.064+i),i%3==0?GOLD:SNOWCAP);
            x=u;y=v;
        }
        if(lod>0)for(int i=0;i<69;i++){
            double u=2.229*cos(i*2.378+phase),v=1.762*sin(i*3.893);
            double w=.035+.019*cos(i*1.49+.077*t);
            d.box(u,v,.091,w,w,.049,i%5==0?GOLD:0x7587ce);
        }
        WatchCabinet.lamplight(d,dark);
    }
    static void draw(FairPaint d,GateQuarters q,Silk m,int rug,double t,double sky,boolean dark,int lod){
        GuardRooms.rug(d,0,-2,4.543,4.531,rug,lod);
        GuardRooms.rug(d,0,3,1.747,5.017,m.shade(),lod);
        d.push(0,3.469,-7.327);
        map(d,q,t,dark,lod);
        d.pop();
        d.push(0,2.016,-2);
        if(q.archive())model(d,dial(sky),dark,lod);
        else scope(d,dial(sky),m,lod);
        d.pop();
        for(int s:SIDE){
            d.push(s*3,4.714,-5.482);
            WatchOffice.pennant(d,q,m,lod,t+13*s);
            d.pop();
            d.push(s*5.479,0,0).yaw(-s*PI/2);
            for(int j=-3;j<=3;j++){
                d.push(j,.471,0);
                drawer(d,.926,.816,lod);
                d.pop();
            }
            d.push(0,1.03,-.472);
            if(q.archive())rolls(d,5,lod);
            else stack(d,0,0,0,m.dye());
            d.pop();
            WatchOffice.lamp(d,s*-1.396,1.021,-.449,dark,lod);
            d.pop();
            d.push(s*5,0,-3.501).scale(.56,.774,.8);
            bookcase(d,4,s*3+q.gate().face().ordinal(),lod);
            d.pop();
            d.push(-1.618*s,1.017,-6.89);
            rolls(d,5,lod);
            d.pop();
        }
    }
}
