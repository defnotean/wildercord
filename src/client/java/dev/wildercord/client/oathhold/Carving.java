package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;


/** A solid beam, with its end faces always normal to the beam.
 * Unlike a ribbon or a thread it has a silhouette from every view. */
final class Carving {
    private Carving(){}
    static void rod(FairPaint d,int ink,double r,double x,double y,double z,double u,double v,double w){
        beam(d,ink,r,r,x,y,z,u,v,w);
    }
    static void beam(FairPaint d,int ink,double r,double h,double x,double y,double z,double u,double v,double w){
        double dx=u-x,dy=v-y,dz=w-z;
        double n=hypot(dx,dz);
        d.push((x+u)*.5,(y+v)*.5,(z+w)*.5).yaw(atan2(dx,dz)).tip(-atan2(dy,n));
        d.box(0,0,0,r,h,hypot(dy,n)+min(r,h)*.39,ink);
        d.pop();
    }
    static void bend(FairPaint d,int ink,double r,double... xyz){
        for(int i=3;i<xyz.length;i+=3){
            rod(d,ink,r,xyz[i-3],xyz[i-2],xyz[i-1],xyz[i],xyz[i+1],xyz[i+2]);
        }
    }

    /** A chased oval. Use a coarser setting for a bead or a petal. */
    static void oval(FairPaint d,int ink,double x,double y,double z,double w,double h,double r,int sides){
        d.push(x,y,z).scale(w,h,r);
        if(sides>9){
            turn(d,sides,tone(ink,183),-1,0,-.86,.53,-.51,.872);
            turn(d,sides,ink,-.51,.872,-.19,.988,.16,1,.59,.849);
            turn(d,sides,brighten(ink,35),.59,.849,.871,.531,1,0);
        }else{
            turn(d,sides,tone(ink,201),-1,0,-.66,.81);
            turn(d,sides,ink,-.66,.81,.1,1,.78,.69);
            turn(d,sides,brighten(ink,49),.78,.69,1,0);
        }
        d.pop();
    }

    static void tassel(FairPaint d,int ink,double x,double y,double z,double len,double sway){
        d.push(x,y,z).lean(sway).scale(len);
        turn(d,7,GOLD,-.51,.043,-.33,.129,-.25,.109,-.16,.041,-.15,.019,0,.019);
        turn(d,8,ink,-1,0,-.951,.123,-.534,.079,-.403,.055);
        rim(d,-.5,.093,.073,.028,CANDLE,8);
        d.pop();
    }
}
