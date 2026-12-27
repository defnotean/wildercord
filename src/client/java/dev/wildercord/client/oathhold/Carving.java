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
}
