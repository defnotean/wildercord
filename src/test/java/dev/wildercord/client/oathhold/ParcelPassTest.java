package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ParcelPassTest {
    @Test void neighboursAgreeAboutTheRibbonEvenWhenOneIsTaller(){
        for(int yaw=-180;yaw<180;yaw+=15)for(double d:new double[]{1.46,1.81,2.07}){
            double x=-d*sin(toRadians(yaw)),z=d*cos(toRadians(yaw));
            for(double t:new double[]{1.11,1.199,1.2,1.25}){
                double a=yaw+2.93,b=yaw+178.96;
                double[] first=center(x,.05,z,a,t,.87);
                double[] second=center(-x,-.05,-z,b,t,1.069);
                assertEquals(first[0],x+second[0],1e-6);
                assertEquals(first[1],.05+second[1],1e-6);
                assertEquals(first[2],z+second[2],1e-6);
            }
        }
        assertEquals(0,ParcelPass.meet(0,0,2,0,0).weight());
        assertEquals(0,ParcelPass.meet(2,0,0,-90,2.21).weight());
    }
    private double[] center(double dx,double dy,double dz,double yaw,double t,double scale){
        var p=ParcelPass.meet(dx,dy,dz,yaw,t);
        double tilt=p.lean(1.17*scale,-.726*scale);
        assertTrue(abs(tilt)<=.17);
        double u=scale/16.;
        double off=p.pull(16,1/u)*u;
        double x=p.pull(0,p.right()/u)*u;
        double y=p.pull(17,(p.height()*cos(tilt)+p.forward()*sin(tilt)-.057)/u)*u+.057*off;
        double z=p.pull(-13,(p.height()*sin(tilt)-p.forward()*cos(tilt)+.113)/u)*u-.113*off;
        double h=y*cos(tilt)+z*sin(tilt),f=z*cos(tilt)-y*sin(tilt);
        double a=toRadians(180-yaw);
        return new double[]{cos(a)*x+sin(a)*f,h,-sin(a)*x+cos(a)*f};
    }
}
