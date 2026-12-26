package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Turn a pair of rings with the same seam. Steep flares, inside faces,
 * bevels and casting ridges are all strips of a single closed surface. */
final class TurnedMetal {
    private TurnedMetal(){}
    static final int DARK=0x452534,OXIDE=0x713323,RUSSET=0xa9582d,COPPER=0xd58236,
        GOLD=0xffbb42,CANDLE=0xffec92,STEEL=0x2a2636;

    static void band(FairPaint d,double y,double r,double top,double radius,int color,int steps){
        var a=d.pos(0,y,r);
        var b=d.pos(0,top,radius);
        for(int i=0;i<steps;i++){
            double t=(i+1)*2*PI/steps,s=sin(t),c=cos(t);
            var p=d.pos(r*s,y,r*c);
            var q=d.pos(radius*s,top,radius*c);
            double v=t-PI/steps;
            double glint=pow(max(0,cos(v+.49)),22)+.78*pow(max(0,cos(v-1.42)),83);
            int shade=(int)min(255,191+45*cos(v+.47)+11*cos(v*7));
            d.panel(a,p,q,b,brighten(tone(color,shade),(int)(glint*80)));
            a=p;b=q;
        }
    }

    /** Alternating height and radius. Internal skins run in reverse. */
    static void turn(FairPaint d,int steps,int color,double...profile){
        for(int i=2;i<profile.length;i+=2)
            band(d,profile[i-2],profile[i-1],profile[i],profile[i+1],color,steps);
    }

    static void rim(FairPaint d,double y,double r,double height,double bevel,int color,int n){
        double h=height*.5;
        band(d,y-h,r-bevel,y-h*.51,r,tone(color,164),n);
        band(d,y-h*.51,r,y+h*.51,r,color,n);
        band(d,y+h*.51,r,y+h,r-bevel,brighten(color,98),n);
    }

    static void sun(FairPaint d,double r,int rays){
        d.push(0,0,0).scale(r);
        for(int i=0;i<rays;i++){
            double h=i%2==1?.81:1;
            d.push(0,0,0).lean(i*2*PI/rays);
            d.box(0,h*.496,0,.074,h*.846,.08,GOLD);
            d.box(0,h*.348,.04,.132,h*.374,.088,COPPER);
            d.box(0,h*.368,.091,.067,h*.344,.038,CANDLE);
            d.box(0,h*.963,.013,.057,.106,.062,CANDLE);
            d.pop();
        }
        d.push(0,0,.08).tip(PI/2);
        turn(d,12,OXIDE,-.11,.213,.04,.236,.09,.226);
        turn(d,12,GOLD,.09,.226,.127,.177,.155,.077);
        turn(d,12,CANDLE,.155,.078,.201,0);
        d.pop();
        d.pop();
    }
}
