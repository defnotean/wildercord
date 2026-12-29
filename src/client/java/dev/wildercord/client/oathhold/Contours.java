package dev.wildercord.client.oathhold;

import org.joml.Vector3f;

import static dev.wildercord.client.oathhold.FairPaint.brighten;
import static dev.wildercord.client.oathhold.FairPaint.tone;

/** Solid cross-sections for small curved forms in a FairPaint batch.
 * +Y runs along the section, +Z faces the light. Lengths are full widths.
 * A single animal reuses two rings of vertices across all its moving parts. */
final class Contours {
    private static final float[] X={-.55F,.55F,1,1,.55F,-.55F,-1,-1};
    private static final float[] Z={1,1,.55F,-.55F,-1,-1,-.55F,.55F};
    private static final int[] SHADE={256,237,202,186,165,177,218,248};
    private final FairPaint d;
    private Vector3f[] a=new Vector3f[8],b=new Vector3f[8];
    private Vector3f origin,across,up,forward;
    private int color;

    Contours(FairPaint d){
        this.d=d;
        for(int i=0;i<8;i++){
            a[i]=new Vector3f();
            b[i]=new Vector3f();
        }
    }

    Contours start(int dye,double x,double y,double z,double width,double depth){
        origin=d.pos(0,0,0);
        across=d.pos(1,0,0).sub(origin);
        up=d.pos(0,1,0).sub(origin);
        forward=d.pos(0,0,1).sub(origin);
        color=dye;
        ring(a,x,y,z,width,depth);
        int ink=tone(color,161);
        for(int i=0;i<3;i++)d.panel(a[i],a[7-i],a[6-i],a[i+1],ink);
        return this;
    }

    private void ring(Vector3f[] points,double x,double y,double z,double w,double h){
        for(int i=0;i<8;i++){
            points[i].set(origin).fma((float)(x+X[i]*w*.5),across)
                .fma((float)y,up).fma((float)(z+Z[i]*h*.5),forward);
        }
    }

    Contours dye(int ink){
        color=ink;
        return this;
    }

    Contours to(double x,double y,double z,double width,double depth){
        ring(b,x,y,z,width,depth);
        for(int i=0;i<8;i++){
            int j=(i+1)&7;
            d.panel(a[i],a[j],b[j],b[i],tone(color,SHADE[i]));
        }
        var old=a;
        a=b;
        b=old;
        return this;
    }

    void end(double x,double y,double z,double width,double depth){
        to(x,y,z,width,depth);
        int ink=brighten(color,21);
        for(int i=0;i<3;i++)d.panel(a[i],a[i+1],a[6-i],a[7-i],ink);
    }
}
