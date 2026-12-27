package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

import static dev.wildercord.client.oathhold.PilotGlass.*;
import org.joml.Vector3f;

/** Chambered shell. Radius shrinks on a logarithmic spiral. Each
 * successive chamber twists up towards the light, while the last rib
 * flares almost vertically into a room large enough for the compass. */
final class Nautilus {
    private Nautilus(){}
    private static final int CRUST=0xf8c485;
    private record Skin(Vector3f[][] rows,int[][] hue){
        void paint(FairPaint d,boolean inside){
            for(int i=0;i<hue.length;i++)for(int k=0;k<hue[i].length;k++){
                var a=rows[i][k];
                var b=rows[i+1][k];
                var c=rows[i+1][k+1];
                var e=rows[i][k+1];
                if(inside)d.panel(e,c,b,a,hue[i][k]);
                else d.panel(a,b,c,e,hue[i][k]);
            }
        }
    }
    private static Vector3f whorl(double u,double v,double scale){
        double r=16.26*exp(-u*.224);
        double a=cos(u),b=sin(u);
        double depth=6.29-9.379*(1-exp(-1.18*u))+12.179*step(u,.59,6.247);
        double lift=1.184*exp(-1.172*u);
        double w=r*(.615+.097*step(u,1.019,3.157))*scale;
        double x=w*cos(v);
        double y=w*sin(v)*sin(lift);
        double z=w*sin(v)*cos(lift)*(1+.115*step(u,0,3));
        return new Vector3f((float)(-6.842+(r+x)*a-y*b),(float)(29.105+(r+x)*b*.924+y),(float)(depth+z));
    }
    private static Skin clay(boolean fine,boolean inside){
        int n=inside?17:(fine?179:102), m=fine?36:19;
        var rows=new Vector3f[n+1][m+1];
        var hue=new int[n][m];
        for(int i=0;i<=n;i++){
            double f=i/(double)n;
            double u=inside?1.56*f:15.05*(f*.513+.487*f*f);
            for(int j=0;j<=m;j++){
                double v=2*PI*j/m;
                double stripe=u*2.035+.207*sin(v-.325)+.082*sin(v*3)+.026*sin(7*v+u);
                double step=stripe-floor(stripe);
                double edge=min(1-step,step);
                double growth=pow(max(0,cos(stripe*4*PI)),2.2);
                double r=inside?.909-.461*f*f:1+.034*growth+.018*sin(8*v+u)+.007*cos(21*v)+.011*cos(14*u+3*v);
                rows[i][j]=whorl(u,v,r);
                if(i==n || j==m)continue;
                double s=sin(v),c=cos(v);
                double light=.43*s+.53*c*sin(u-.327)+.084*cos(v*14)+.1*cos(u*6.18);
                int k=inside?(int)(238-162*f+11*s):(int)(187+58*light+17*growth);
                int color=inside?i%4==0?CRUST:i%4==1?0xe29059:0xbb6135:
                    edge<.145?(edge>.107?0xed442b:CARMINE):edge<.192?GOLD:
                    step<.224?CRUST:cos(11*v)+sin(5*v+u)>.908?0xffdeb0:PEARL;
                int bright=inside?0:(int)(32*max(0,light)+39*growth*max(0,s));
                hue[i][j]=brighten(tone(color,clamp(k,65,255)),bright);
            }
        }
        return new Skin(rows,hue);
    }
    private static final Skin FINE=clay(true,false),FAR=clay(false,false),MOUTH=clay(true,true);
    static void draw(FairPaint d,double t,boolean close,boolean dark){
        // A chamber wall runs between the coils. The tighter turn at
        // the crown closes against this wall even from the side aisle.
        d.push(-6.941,29.171,4.084).tip(PI*.5);
        turn(d,36,CRUST,-6.54,0,-5.424,5.528,-2.354,6.239,.267,5.479,.734,3.623,1.22,0);
        for(int i=0;i<3;i++)rim(d,.489+i*.459,4.896-i*.966,.364,.06,i==1?CARMINE:GOLD,36);
        d.pop();
        (close?FINE:FAR).paint(d,false);
        d.push(-6.661,29.205,10.162);
        LaneStock.hoop(d,0,0,0,1.041,.396,GOLD);
        oval(d,OXIDE,0,0,-.026,.884,.894,.415,12);
        d.push(0,0,.461);
        star(d,.761,CANDLE);
        d.pop();
        d.pop();
        MOUTH.paint(d,true);
        var inner=MOUTH.rows[0];
        var lip=FINE.rows[0];
        for(int i=0;i<36;i++){
            d.panel(lip[i],lip[i+1],inner[i+1],inner[i],i%3==0?CHALK:PEARL);
            d.thread(lip[i],lip[i+1],.167,CRUST);
            d.thread(inner[i],inner[i+1],.214,GOLD);
            if(i%3==0 && close){
                var a=inner[i];
                oval(d,i%6==0?CANDLE:PEARL,a.x,a.y,a.z,.233,.211,.243,9);
            }
        }
        // Gold wires follow the growth rings all the way into the spire.
        if(close){
            for(int j=1;j<24;j++){
                Vector3f prev=null;
                for(int i=0;i<=17;i++){
                    double v=PI*i/17;
                    double u=(j+.168-.207*sin(v-.325)-.082*sin(v*3))/2.035;
                    var a=whorl(u,v,1.036);
                    if(prev!=null)d.thread(prev,a,.115*exp(-.212*u),GOLD);
                    prev=a;
                }
            }
            for(int i=0;i<6;i++){
                double u=1.347+.287*i;
                var a=whorl(u,1.672,1.062);
                d.push(a.x,a.y,a.z).yaw(-.14).scale(.944-i*.017);
                d.box(0,0,-.563,1.747,2.639,2.003,OXIDE);
                skylight(d,dark);
                d.pop();
            }
        }
        // A brass astrolabe in the mouth of the shell turns in the breeze.
        d.push(9.51,28.896,6.664).yaw(.346*sin(t*.019));
        dial(d,5.389,t,close);
        for(int s:BOTH){
            d.line(s*3.719,3.584,0,s*4.26,9.56,0,.061,OXIDE);
            d.line(s*3.72,3.584,.07,s*4.26,9.56,.07,.029,GOLD);
            d.push(0,0,0).yaw(s*(.63+.376*sin(t*.023))).tip(.69).tip(PI*.5);
            turn(d,38,GOLD,-.072,3.787,-.072,3.986,.072,3.986,.072,3.787,-.072,3.787);
            d.pop();
        }
        d.push(0,0,0).tip(.819).yaw(t*.019);
        turn(d,24,TEAL,-1.82,0,-1.717,.722,-1.392,1.204,-.7,1.691,0,1.805,.741,1.643,1.386,1.19,1.726,.601,1.832,0);
        for(int i=-1;i<=1;i++){
            rim(d,.756*i,i==0?1.85:1.703,.117,.038,GOLD,24);
            d.push(0,0,0).yaw(i*PI/3).tip(PI*.5);
            rim(d,0,1.845,.128,.069,BRONZE,24);
            d.pop();
        }
        d.pop();
        d.pop();
        // Lamplight and the silk of the two signal stations.
        for(int j=0;j<6;j++){
            int x=-15+2*j;
            d.push(x,18.17+min(5-j,j)*.817,12.518);
            lamp(d,.541,.392,dark);
            d.pop();
        }
        for(int s:BOTH){
            d.push(-10+s*4.792,18.487,12.781);
            d.box(0,-2.426,0,1.391,4.6,.126,TEAL);
            d.box(0,-4.633,0,1.431,.174,.154,GOLD);
            for(int j:BOTH){
                d.box(j*.738,-2.42,0,.104,4.7,.142,GOLD);
                tassel(d,GOLD,j*.61,-4.774,0,.495,.192*sin(t*.082+j));
            }
            d.push(0,-2.472,.114);
            star(d,.628,CANDLE);
            d.pop();
            d.pop();
        }
        d.push(-10,19.171,12.812);
        dial(d,1.354,t,close);
        d.pop();
        d.push(-15,44.841,-13);
        burgee(d,t+32,7,TEAL,GOLD);
        d.pop();
        d.push(16,22.46,6).yaw(PI);
        burgee(d,t,5.19,TEAL,GOLD);
        d.pop();
    }

    private static final int BRONZE=0xd58531;
    private static void skylight(FairPaint d,boolean dark){
        d.box(0,0,0,1.891,2.724,1.166,OXIDE);
        d.box(0,.026,.602,1.573,2.424,.132,dark?CANDLE:SEA);
        d.box(0,0,.753,1.619,.121,.098,GOLD);
        d.box(0,0,.733,.129,2.471,.073,GOLD);
        for(int s:BOTH){
            d.box(.893*s,0,.584,.202,2.738,.311,COPPER);
            rod(d,GOLD,.286,s*1.236,1.222,.583,0,2.173,.584);
            rod(d,OXIDE,.283,s*1.136,1.101,.584,0,2.028,.584);
        }
        d.box(0,-1.389,.52,2.241,.224,.652,GOLD);
        d.box(0,1.437,.483,1.246,.553,.389,COPPER);
    }
}
