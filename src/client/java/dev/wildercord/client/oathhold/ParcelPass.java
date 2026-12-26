package dev.wildercord.client.oathhold;

import static java.lang.Math.*;

/** Shared position halfway between two people in the model frame of the
 * person carrying the parcel. Distances are in blocks until draw time. */
record ParcelPass(double right,double forward,double height,double weight) {
    static double ease(double t){
        double u=Math.clamp(t,0,1);
        return u*u*(3-2*u);
    }
    static ParcelPass meet(double dx,double dy,double dz,double yaw,double t){
        double a=toRadians(yaw);
        return new ParcelPass(-.5*(dx*cos(a)+dz*sin(a)),.5*(dz*cos(a)-dx*sin(a)),
            1.143+.5*dy,ease((t-.584)/.501)*ease((1.867-t)/.53));
    }
    double lean(double y,double z){
        // Tip over the forward edge of the foot until the palm reaches
        // the ribbon on our side. The reaching pose supplies most of it.
        double gap=forward-.169+z;
        return weight*asin(Math.clamp(gap/max(.69,y),-.036,.168));
    }
    double pull(double from,double to){return from+weight*(to-from);}
}
