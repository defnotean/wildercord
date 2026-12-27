package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import org.joml.Vector3f;

/** Harbour pilots sail the small course inshore of the ferry. Both
 * boats keep their bow on the tangent through the turn. */
public final class LanternCutter {
    private LanternCutter(){}
    static final int PLANK=0x793429, NIGHT=0x231735, OAK=0xab5e34, SILK=0xffefc2;
    public record Pose(double x,double z,double yaw,double heel){}
    public static Pose course(int s,double t){
        double a=PI*2*(t/(s>0?563:649.)+(s>0?.07:.394));
        double x=905.125+5.625*cos(a);
        double z=s*(51.95+19.875*sin(a));
        double yaw=atan2(-5.625*sin(a),s*19.875*cos(a));
        return new Pose(x,z,yaw,.044*sin(.083*t)-s*.067*pow(sin(a),6));
    }
    static void boat(FairPaint d,int s,double t,boolean close,boolean night){
        int paint=s>0?RUBY:TEAL,line=s>0?HOT:SEA;
        d.push(0,.071*sin(.071*t),0).tip(.038*cos(.052*t));
        hull(d,s,t,close,paint,line);
        rig(d,s,t,close,paint,line);
        deck(d,s,t,close,night,paint,line);
        d.pop();
    }
    private static double width(double f){
        double v=(f-.493)*2;
        return .148+1.725*pow(max(0,1-v*v),.67);
    }
    private static double sheer(double f){
        return 1.239+.807*pow(2*f-1,4)+.653*pow(f,12);
    }
    private static void hull(FairPaint d,int s,double t,boolean close,int ink,int line){
        int n=close?24:14;
        for(int i:BOTH){
            for(int j=0;j<n;j++){
                double f=j/(double)n,g=(j+1.)/n;
                double z=12.74*f-6.37,q=12.74*g-6.37;
                double a=width(f)*i,b=width(g)*i,y=sheer(f),v=sheer(g);
                var p=d.pos(a,y,z);
                var r=d.pos(b,v,q);
                var u=d.pos(a*.992,y-.376,z);
                var w=d.pos(b*.992,v-.376,q);
                var h=d.pos(a*.881,.179,z);
                var k=d.pos(b*.881,.179,q);
                var low=d.pos(a*.531,-.491,z);
                var next=d.pos(b*.531,-.491,q);
                d.panel(p,r,w,u,j%3==0?line:ink);
                d.panel(u,w,k,h,j%2==0?PLANK:tone(PLANK,239));
                d.panel(h,k,next,low,NIGHT);
                d.thread(p,r,.087,GOLD);
                d.thread(u,w,.042,SILK);
                d.thread(h,k,.059,line);
                d.panel(p,r,d.pos(b*.821,1.014,q),d.pos(a*.821,1.014,z),OXIDE);
                d.panel(d.pos(a*.821,1.014,z),d.pos(b*.821,1.014,q),
                    d.pos(0,1.014,q),d.pos(0,1.014,z),j%4==1?RUSSET:OAK);
                if(close && j%3==1){
                    rod(d,OXIDE,.108,a*.913,.298,z,a,y+.203,z);
                    d.box(a,y+.222,z,.141,.169,.148,GOLD);
                    d.box(a*1.021,y-.143,z,.128,.114,.379,STAR);
                }
            }
            int color=i>0?GOLD:COPPER;
            rod(d,NIGHT,.211,0,.14,6.147*i,0,sheer(.5+i*.5)+.271,6.452*i);
            rod(d,color,.146,0,.139,6.272*i,0,sheer(.5+i*.5)+.342,6.568*i);
            if(i>0)for(int j=-1;j<=1;j++)d.box(0,1.211,j*2.234,3.131,.18,.614,PLANK);
            // Winged fish over the bowsprit.
            d.push(i*.241,2.346,6.321).lean(-.626*i);
            for(int j=0;j<4;j++){
                double u=.934+.195*j;
                beam(d,j==3?GOLD:line,.177,.362,0,0,0,.186*i,u,.419*j-.703);
            }
            d.pop();
        }
        bend(d,ink,.346,0,1.877,6.181,0,2.871,6.597,0,3.247,7.068,0,3.062,7.443);
        oval(d,GOLD,0,3.116,7.234,.218,.251,.316,8);
        for(int i:BOTH){
            oval(d,SKY,i*.203,3.172,7.26,.094,.099,.092,6);
            rod(d,GOLD,.123,i*.154,3.246,7.289,i*.398,3.674,6.942);

        }
    }
    // Water holds its own level while the boat heels and pitches.
    static void wake(FairPaint d,double t,boolean close){
        for(int i:BOTH){
            for(int j=0;j<(close?17:8);j++){
                double u=(t*.0181+j*.6241)%1;
                double a=6.034-15.221*u;
                double spread=1.989*(1-pow(1-u,5))+u*u*1.427;
                d.push(i*spread,-.071-.019*sin(4*u+t*.057),a).yaw(-i*(.239+.222*u));
                d.box(0,0,0,.066+.113*(1-u),.037,.746*(1-u)+.067,j%3==2?SKY:CHALK);
                if(close)d.box(i*.329,.014,-.181,.053,.037,.41*(1-u),WAKE_INK);
                d.pop();
            }
        }
    }
    private static final int WAKE_INK=0xbbffff;

    private static Vector3f canvas(FairPaint d,double u,double v,double t,int side){
        double bend=sin(PI*u)*(.399+.642*sin(PI*v));
        double ripple=sin(7.269*u+v*5.191-.097*t)*.131;
        double x=side*(.277+(1-u)*1.116+bend+ripple*(1-u));
        double y=3.248+(1-v)*.618*(1-u)+v*(10.253+u*1.081)-.543*sin(PI*u);
        double z=-6.343+v*1.994+(8.004-1.827*v)*u+.179*(1-u)*sin(v*5+t*.071);
        return d.pos(x,y,z);
    }
    private static int crest(int side,double u,double v){
        double a=(u-.5)*2.031,b=(v-.523)*2.841;
        double r=hypot(a,b),q=atan2(a,b);
        if(min(u,1-u)<.055 || min(v,1-v)<.044)return GOLD;
        if(min(u,1-u)<.1 || min(v,1-v)<.08)return side<0?DEEP:RUBY;
        if(abs(v-.149)<.023 || abs(v-.874)<.023)return SILK;
        if(side>0){
            if(r<.172)return RUBY;
            if(r<.376)return STAR;
            if(r<.453+.315*pow(max(0,cos(q*8)),2))return GOLD;
            if(r<.819 && r>.756)return SILK;
            return v>.613?CARMINE:0xe73221;
        }
        if(hypot(a-.177,b-.119)<.476){
            double x=abs(a-.227),y=abs(b-.151);
            if(max(x,y)<.275 && (x+y<.179 || min(x,y)<.044))return STAR;
            return DEEP;
        }
        if(r<.577)return CHALK;
        if(r<.636)return SKY;
        if(abs(b+.749+.082*sin(a*11))<.05)return STAR;
        return v<.314?SEA:TEAL;
    }
    private static void rig(FairPaint d,int s,double t,boolean close,int paint,int line){
        d.box(0,8.403,1.817,.244,14.915,.236,OXIDE);
        for(int i=0;i<=4;i++)d.box(0,3.279+i*2.76,1.817,.296,.271,.314,GOLD);
        for(int i:BOTH){
            rod(d,PLANK,.051,0,14.957,1.814,i*1.638,1.389,1.764);
            rod(d,PLANK,.036,0,14.091,1.791,i*1.533,1.392,-3.324);
        }
        d.push(0,15.767,1.819).yaw(PI*.39).scale(.659);
        PilotGlass.burgee(d,t,6.173,paint,GOLD);
        d.pop();
        int nx=close?32:19,ny=close?38:24;
        var p=new Vector3f[nx+1];
        for(int i=0;i<=nx;i++)p[i]=canvas(d,i/(double)nx,0,t,s);
        for(int j=1;j<=ny;j++){
            Vector3f left=null;
            for(int i=0;i<=nx;i++){
                var q=canvas(d,i/(double)nx,j/(double)ny,t,s);
                if(i>0){
                    double u=(i-.5)/nx,v=(j-.5)/ny;
                    int c=crest(s,u,v);
                    double fold=sin(8*u+5.191*v-.097*t);
                    d.panel(left,p[i],q,p[i-1],tone(c,(int)(224+24*fold+(j%4==0?6:0))));
                    if(j==ny || j%(ny/4)==0)d.thread(p[i-1],q,j==ny?.083:.033,OXIDE);
                    if(j==1)d.thread(left,p[i],.082,RUSSET);
                }
                if(i==0 || i==nx)d.thread(p[i],q,.057,SILK);
                left=p[i];p[i]=q;
            }
        }
        // A bleached foresail. Rigging holds every corner.
        var fore=d.pos(0,2.673,6.517);
        var peak=d.pos(0,14.94,1.824);
        var foot=d.pos(0,3.384,2.121);
        d.thread(peak,fore,.061,DARK);
        for(int j=0;j<10;j++){
            double u=j*.1;
            var a=new Vector3f(fore).lerp(peak,(float)u);
            var b=new Vector3f(foot).lerp(peak,(float)u);
            var f=new Vector3f(fore).lerp(peak,(float)u+.1F);
            var g=new Vector3f(foot).lerp(peak,(float)u+.1F);
            var m=new Vector3f(a).lerp(b,.486F).add((float)(s*.681*(1-u)),0,0);
            var n=new Vector3f(f).lerp(g,.486F).add((float)(s*.681*(.9-u)),0,0);
            int color=j==1 || j==7?line:j==2?GOLD:SILK;
            d.panel(a,m,n,f,color);d.panel(m,b,g,n,tone(color,223));
        }
        for(int h:BOTH){
            var end=canvas(d,0,h>0?1:0,t,s);
            d.thread(end,d.pos(0,h>0?14.449:2.194,h>0?1.82:-6.271),.051,GOLD);
            d.thread(canvas(d,1,h>0?1:0,t,s),d.pos(0,h>0?14.947:3.174,1.817),.066,GOLD);
        }
    }
    private static void deck(FairPaint d,int s,double t,boolean close,boolean night,int paint,int line){
        for(int i:BOTH){
            rod(d,OXIDE,.142,i*.826,1.188,-4.74,i*.896,3.093,-4.636);
            d.push(i*.929,3.097,-4.566);
            PilotGlass.lamp(d,.319,.395,night);
            d.pop();
            d.box(i*.704,1.476,.426,.936,.621,.906,i==1?RUSSET:OXIDE);
            d.box(i*.704,1.681,.426,.969,.107,.931,COPPER);
            if(close)for(int j=0;j<4;j++){
                double f=i*.341+(j-2)*.183;
                d.push(i*1.617,1.181,f+.341).lean(i*.24);
                d.box(0,0,0,.311,.846,.118,GOLD);
                d.pop();
            }
        }
        d.box(0,3.211,-4.693,2.467,.169,1.233,paint);
        d.box(0,3.346,-4.693,1.958,.173,1.04,line);
        d.box(0,3.497,-4.693,1.306,.194,.922,GOLD);
        // The tiller follows the quartermaster's hands.
        double oar=.461*sin(t*.064);
        rod(d,OXIDE,.128,-s*.846,1.978,-3.143,-s*1.813,-.36,-7.127+oar);
        d.push(-s*1.798,-.26,-7.053+oar).tip(-.608);
        d.box(0,0,0,.263,1.134,.619,OXIDE);
        d.pop();
        d.push(-s*.419,1.147,-3.683).yaw(-s*.383);
        pilot(d,s,t,paint,close,true);
        d.pop();
        d.push(-s*.471,1.093,3.082).yaw(s*.687);
        pilot(d,-s,t+33,line,close,false);
        d.pop();
    }
    private static void pilot(FairPaint d,int s,double t,int paint,boolean close,boolean steering){
        int skin=s>0?0x9c5337:0xffbf94;
        double work=.131*sin(t*.064);
        d.push(0,0,0).tip(work);
        for(int i:BOTH)d.box(i*.15,.251,0,.227,.538,.266,NIGHT);
        d.box(0,.861,0,.583,.748,.444,paint);
        d.box(0,.673,0,.618,.14,.487,GOLD);
        d.box(0,1.424,0,.493,.494,.512,skin);
        d.box(0,1.671,0,.826,.091,.78,RUSSET);
        d.box(0,1.747,0,.538,.155,.496,steering?SILK:paint);
        for(int k:BOTH){
            d.box(k*.112,1.481,.263,.061,.084,.046,STEEL);
            double height=steering?.799+work*k:1.421+work;
            rod(d,paint,.166,k*.283,1.118,0,k*.412,.871,.148);
            rod(d,skin,.122,k*.412,.871,.148,k*.193,height,.413);
            d.box(k*.192,height,.416,.17,.181,.181,skin);
        }
        if(!steering && close){
            d.box(0,1.442+work,.733,.213,.184,.683,STEEL);
            d.box(0,1.442+work,1.047,.292,.301,.153,GOLD);
        }
        d.pop();
    }
}
