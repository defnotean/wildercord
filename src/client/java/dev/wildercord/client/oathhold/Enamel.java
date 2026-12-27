package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import net.minecraft.util.LightCoordsUtil;

/** Continuous tapered branches, feather vanes and the convex edge of
 * the four lock arches. The plane of a profile is the face of the lock. */
final class Enamel {
    private Enamel(){}
    static final int SNOWCAP=0xfff9ed, SILK=0xffe7bb, ASH=0xbaadd0, CORAL=0xfc3654,
        CLARET=0xa00f31, VERMILION=0xe52116, MOSS=0x26958b, BLUE=0x3863dc, PEACOCK=0x06516a;
    static void glow(FairPaint d){d.lit(LightCoordsUtil.FULL_BRIGHT);}

    /** x, y, z, radius. The fillet follows the bend without gaps when
     * the width changes. One profile can curve all the way back on itself. */
    static void stem(FairPaint d,int ink,double depth,int sides,double... path){
        var a=new org.joml.Vector3f[sides];
        var b=new org.joml.Vector3f[sides];
        for(int i=0;i<path.length;i+=4){
            int j=max(0,i-4), k=min(path.length-4,i+4);
            double dx=path[k]-path[j],dy=path[k+1]-path[j+1];
            double len=max(.0001,hypot(dx,dy)),r=path[i+3];
            for(int f=0;f<sides;f++){
                double rad=2*PI*f/sides;
                double u=sin(rad)*r/len;
                b[f]=d.pos(path[i]+dy*u,path[i+1]-dx*u,path[i+2]+depth*r*cos(rad));
            }
            if(i>0)for(int f=0;f<sides;f++){
                int g=(f+1)%sides;
                double t=2*PI*(f+.5)/sides;
                double s=(dy*.52+dx*.83)/len;
                double v=cos(t)*.58-sin(t)*s;
                int c=v>.74?brighten(ink,65):tone(ink,(int)min(255,192+79*v));
                d.panel(a[f],a[g],b[g],b[f],c);
            }
            var tmp=a;a=b;b=tmp;
        }
    }

    /** A mostly flat, fluted plate. Fold-down along each edge leaves
     * a darker lower half, with pointed tips and a raised central wire. */
    static void plume(FairPaint d,int ink,int edge,double x,double y,double z,double u,double v,double w,
            double width,double sweep,boolean wire){
        double dx=u-x,dy=v-y,dz=w-z;
        double h=hypot(dx,dy),len=hypot(h,dz);
        d.push(x,y,z).lean(-atan2(dx,dy)).tip(atan2(dz,h)).scale(width,len,width);
        var r=d.pos(0,0,0);
        var m=d.pos(sweep*.31,.46,.116);
        var b=d.pos(sweep*.31,.46,-.116);
        var t=d.pos(sweep,1,0);
        for(int sign:SIDE){
            var l=d.pos(.443*sign+.181*sweep,.29,-.019);
            var p=d.pos(.32*sign+.56*sweep,.696,-.019);
            int c=sign==1?ink:tone(ink,197);
            var a=sign==1?m:b;
            var f=sign==1?b:m;
            d.panel(r,l,a,a,c);
            d.panel(l,p,a,a,brighten(c,18));
            d.panel(p,t,a,a,brighten(c,60));
            d.panel(l,r,f,f,tone(c,179));
            d.panel(p,l,f,f,c);
            d.panel(t,p,f,f,c);
            if(wire){
                d.thread(r,l,.024,edge);
                d.thread(l,p,.024,edge);
                d.thread(p,t,.024,edge);
            }
        }
        if(wire){
            d.thread(r,m,.021,edge);
            d.thread(m,t,.014,edge);
        }
        d.pop();
    }

    static void halo(FairPaint d,double r,double w,int count){
        d.push(0,0,0).tip(PI*.5);
        turn(d,count,RIM,-w*.48,r-w*.52,-w*.69,r,-w*.44,r+w*.51);
        turn(d,count,HONEY,-w*.44,r+w*.51,w*.31,r+w*.51,w*.53,r+w*.316);
        turn(d,count,BRASS,w*.53,r+w*.316,w*.51,r-w*.32,w*.28,r-w*.52,-w*.48,r-w*.52);
        rim(d,w*.536,r+.303*w,.132*w,.05*w,LIGHT,count);
        rim(d,w*.536,r-.317*w,.13*w,.051*w,HONEY,count);
        d.pop();
    }

    static void glint(FairPaint d,double x,double y,double z,double r,int ink){
        d.push(x,y,z).scale(r);
        d.box(0,0,0,.114,2,.118,ink);
        d.box(0,0,0,1.4,.121,.114,ink);
        d.lean(PI*.25);
        d.box(0,0,0,.458,.458,.316,0xfffef2);
        d.pop();
    }
}
