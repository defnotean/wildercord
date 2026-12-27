package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Enamel.glow;
import org.joml.Vector3f;

/** Pelagic ray. Span and chord are separate coordinates, so the
 * stroke runs from shoulder to tip and the trailing edge follows
 * the leading edge. Spots and seams ride the same moving surfaces.
 * Local +Z is the nose. */
final class SpottedRay {
    private SpottedRay(){}
    static final int VIOLET=0x24205a, LAPIS=0x2154ae, REEF=0x12b4c5, WAKE=0x90ecff;
    private static Vector3f point(FairPaint d,int s,double f,double c,double phase){
        double lead=1.369-1.67*pow(f,1.48);
        double tail=-1.737+1.367*pow(f,.795)-.21*sin(PI*f);
        double roll=phase-f*2.55-c*1.286*(1-f*f);
        double stroke=1.423*sin(roll)+.328*f*sin(2*roll+.37);
        double y=f*stroke+.104*(1-f)+.187*(1-f)*sin(PI*c)-f*.166;
        double x=.54+3.58*f-.393*f*abs(stroke)-.285*pow(c,4)*(1-f);
        double z=lead+(tail-lead)*c-.118*(lead-tail)*f*sin(PI*c);
        return d.pos(s*x,y,z);
    }
    private static void pearl(FairPaint d,Vector3f p,double radius,int color){
        float r=(float)radius;
        var left=new Vector3f(p).add(-r,.018F,0);
        var right=new Vector3f(p).add(r,.018F,0);
        d.panel(left,new Vector3f(p).add(0,.016F,-r*1.42F),right,
            new Vector3f(p).add(0,.016F,r*1.42F),color);
        d.thread(left,right,r*.473,color);
    }
    static void ray(FairPaint d,double t,boolean close,boolean night,int side){
        double phase=t*.105;
        int blue=side>0?VIOLET:DEEP;
        int stripe=side>0?0xfc8840:REEF;
        int belly=0xfff1c7;
        for(int s:BOTH){
            int n=close?13:8;
            var a=point(d,s,0,0,phase);
            var b=point(d,s,0,.159,phase);
            var c=point(d,s,0,.381,phase);
            var e=point(d,s,0,.887,phase);
            var g=point(d,s,0,1,phase);
            for(int j=1;j<=n;j++){
                double u=j/(double)n;
                var h=point(d,s,u,0,phase);
                var i=point(d,s,u,.159,phase);
                var k=point(d,s,u,.381,phase);
                var m=point(d,s,u,.887,phase);
                var o=point(d,s,u,1,phase);
                int color=tone(blue,(int)(191+59*cos(1.027+phase-2.7*u)));
                int r=(j==n || j==1)?stripe:tone(side>0?LAPIS:REEF,229);
                d.panel(a,b,i,h,r);
                d.panel(b,c,k,i,color);
                d.panel(c,e,m,k,j==n?stripe:blue);
                d.panel(e,g,o,m,side>0?RUBY:TEAL);
                d.thread(a,h,.034,GOLD);
                d.thread(g,o,.023,WAKE);
                if(close && j%2==0)d.thread(i,m,.012,side>0?LAPIS:REEF);
                if(j<n && (close || (j&1)==1)){
                    glow(d);
                    double spot=.086-u*.032;
                    pearl(d,k,spot,STAR);
                    float q=(j%2==0?.374F:.678F);
                    var w=new Vector3f(k).lerp(m,q);
                    pearl(d,w,spot*.76,WAKE);
                    d.stallLight(night);
                }
                a=h;b=i;c=k;e=m;g=o;
            }
        }
        // Broad head, pale mouth and double curled cephalic fins.
        int n=close?14:9;
        oval(d,belly,0,-.069,-.08,.876,.318,1.694,n);
        oval(d,blue,0,.083,-.158,.906,.347,1.821,n);
        for(int i:BOTH){
            d.push(i*.319,.38,-.051).yaw(i*.15);
            d.box(0,0,0,.028,.031,1.24,TEAL);
            d.pop();
        }
        oval(d,TEAL,0,.15,1.15,.852,.288,.534,n);
        oval(d,DEEP,0,.11,1.521,.483,.146,.184,7);
        rod(d,belly,.064,-.416,.104,1.672,.416,.104,1.672);
        for(int i:BOTH){
            oval(d,OXIDE,i*.815,.235,1.311,.196,.168,.211,8);
            glow(d);
            oval(d,GOLD,i*.848,.259,1.366,.166,.149,.186,8);
            oval(d,INK,i*.912,.278,1.463,.095,.116,.116,7);
            oval(d,CHALK,i*.954,.343,1.538,.048,.046,.051,6);
            d.stallLight(night);
            double w=.092*sin(phase+.46*i);
            bend(d,stripe,.158,.566*i,.119,1.48,.81*i,.093+w,1.78,
                .789*i,.273+w,2.161,.702*i,.411+w,2.264);
            rod(d,GOLD,.089,.702*i,.411+w,2.264,.486*i,.467+w,2.152);
            if(close)for(int k=0;k<5;k++)
                d.line(.19*i,-.363,1.081-k*.207,.691*i,-.23,.926-k*.223,.026,INK);
        }
        for(int i=0;i<4;i++){
            double f=i/4.;
            d.push(0,.427-.043*cos(2*PI*f),.966-.633*i).lean(PI*.25).tip(PI*.5);
            d.box(0,0,0,.16-i*.018,.136-i*.014,.21,i==0?STAR:GOLD);
            d.pop();
        }
        for(int i:BOTH){
            var a=d.pos(.155*i,.22,-.773);
            var b=d.pos(.084*i,.652,-1.449);
            var c=d.pos(.115*i,.236,-1.77);
            d.panel(a,b,c,c,TEAL);
            d.thread(a,b,.03,GOLD);
        }
        double x=0,y=.085,z=-1.451;
        for(int j=1;j<=13;j++){
            double u=j/13.,v=phase*.68-4.871*u;
            double a=.66*u*sin(v),b=.058+u*(.383*cos(v)-.306),c=-1.451-u*3.719;
            rod(d,j>=11?GOLD:blue,.138-.097*u,x,y,z,a,b,c);
            x=a;y=b;z=c;
        }
        glow(d);
        oval(d,STAR,x,y,z,.077,.089,.244,6);
        d.stallLight(night);
    }
}
