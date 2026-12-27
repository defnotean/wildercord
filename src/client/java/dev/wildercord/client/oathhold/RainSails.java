package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** A spanwise wave drives the leading edge. A second, delayed wave
 * twists the trailing silk. The ribs, seams and tips are evaluated
 * from those same moving surfaces, including at full bank. */
final class RainSails {
    private RainSails(){}
    private static final int RUBY=0xb61d33,FIRE=0xfb4227,JAM=0xe62b21,CORAL=0xff7060,
        INK=0x195975,SKIN=0x46c7cc,DEW=0x8bf8ed,HONEY=0xffca66;
    private static final int[] DYES={0x308793,0x3caba6,0x42c8bf,0x4bcdbb,0x5bced2,0x40b4c3,0x1f8298};
    private static final int[] SCARLET={0xb61528,0xcb282b,0xf53525,0xff4533,0xc92924,0xda282a,0xf8492b};
    private static final double[] RIBS={.15,.302,.443,.579,.72,.871};
    private record Feather(FairPaint d,double t,int side,double heel,boolean fork){
        Vector3f point(double a,double b){
            if(fork){
                double w=.833*pow(max(0,sin(a*PI)),1.496)*(.63+.61*a);
                double mid=.024+.993*pow(a,.82)+.152*sin(PI*a);
                double x=(mid+(b-.5)*w)*side+heel+.628*a*sin(t*.177-3.038-a*2.904-b*.39);
                double y=.681+.281*a+.354*a*cos(t*.153-4.763*a-b*1.061)
                    +.146*sin(PI*b)*sin(PI*a)+.141*a*a;
                double z=-1.813-2.442*a+.368*cos(2.911*b)*a*(1-a);
                return d.pos(x,y,z);
            }
            double width=.34+1.225*pow(max(0,sin(a*PI)),.861)+.129*sin(PI*a);
            width*=1-step(a,.723,1);
            double x=.467+3.599*a-.311*sin(a*PI)*(b-.451);
            double z=.726-.643*a-.756*a*a-.47*sin(a*PI)-width*(b-.5);
            double flap=t*.161-.918*a-.411*b;
            double y=.614+.93*a*sin(flap)+.426*a*a-.499*side*heel*a
                +.277*sin(PI*a)*sin(PI*b)+.22*a*a*a;
            return d.pos(side*x,y,z);
        }
        void inlay(double a,double b,double u,double v,int steps,double r,int mat){
            var p=point(a,b);
            for(int i=1;i<=steps;i++){
                double s=i/(double)steps;
                double h=s*s*(3-2*s);
                var q=point(a+(u-a)*s,b+(v-b)*h);
                d.thread(p,q,r,mat);
                p=q;
            }
        }
        void scroll(double x,double y,double w,double h,double angle,int ink){
            Vector3f prev=null;
            for(int j=0;j<=14;j++){
                double q=j/14.,a=q*PI*2.073+angle,r=1-.87*q;
                var p=point(x+r*w*cos(a),y+r*h*sin(a));
                if(prev!=null)d.thread(prev,p,.028-.014*q,ink);
                prev=p;
            }
        }
        void sail(int n,boolean close,boolean storm){
            int m=close?10:6;
            var a=new Vector3f[m+1];
            var b=new Vector3f[m+1];
            for(int j=0;j<=n;j++){
                double f=(double)j/n;
                for(int k=0;k<=m;k++)b[k]=point(f,k/(double)m);
                if(j!=0)for(int k=0;k<m;k++){
                    boolean slide=f>.74+.032*cos(k*1.78);
                    int ink=fork?SCARLET[(j+3*k)%7]:
                        k==0||k==m-1||slide?((j+k)%4==1?FIRE:slide?JAM:RUBY):DYES[(j/2+k*2)%7];
                    if(k==1 && j%3!=0 && fork)ink=CORAL;
                    int lit=storm?brighten(ink,55):ink;
                    boolean dorsal=fork?side>0:side<0;
                    int underside=tone(lit,224);
                    d.panel(a[k],a[k+1],b[k+1],b[k],dorsal?lit:underside);
                    d.panel(a[k+1],a[k],b[k],b[k+1],dorsal?underside:lit);
                }
                if(j!=0){
                    d.thread(a[0],b[0],.034,fork?HONEY:JAM);
                    d.thread(a[m],b[m],.026,fork?HONEY:RUBY);
                }
                var temp=a;a=b;b=temp;
            }
            inlay(.023,.436,.994,.156,n,.026,storm?DEW:HONEY);
            inlay(.293,.369,.849,.656,n/2,.019,HONEY);
            if(!fork){
                inlay(.011,.54,.689,.106,n/2,.022,HONEY);
                for(double begin:RIBS){
                    double rib=begin*.802;
                    inlay(rib*.791,.34-.192*rib,rib+.104,.93,close?9:4,.016,HONEY);
                }
            }
            if(close){
                scroll(.78,.337,.062,.237,-.38,HONEY);
                scroll(.713,.601,.042,.193,PI+.26,HONEY);
                if(fork)scroll(.452,.421,.109,.219,.713,HONEY);
            }
        }
    }
    static void wing(FairPaint d,double t,int side,double bank,boolean storm,boolean near){
        new Feather(d,t,side,bank,false).sail(near?19:10,near,storm);
    }
    static void tail(FairPaint d,double t,int side,boolean near,double wave){
        new Feather(d,t,side,wave,true).sail(near?17:9,near,false);
    }
    static void ribbon(FairPaint d,double t,int s,double bend){
        Vector3f a=null,b=null;
        for(int j=0;j<=27;j++){
            double u=j/27.,r=.072+.06*cos(10*u);
            double x=s*(.228+1.267*u+sin(5.612*u)*.19)+bend+u*.309*sin(t*.207-5*u);
            double y=.508+.284*u*sin(t*.246-u*11+s*2.166);
            double z=-1.536-3.261*u;
            var c=d.pos(x,y,z);
            var e=d.pos(x+s*r*.798*cos(u*7.122),y+r*sin(u*6.387+.74),z);
            if(j!=0){
                int ink=j%3==0?SKIN:DEW;
                d.panel(a,b,e,c,ink);
                d.panel(b,a,c,e,tone(ink,194));
                d.thread(b,e,.009,HONEY);
            }
            if(j%7==6){
                oval(d,INK,x,y-.091,z,.079,.074,.077,7);
                oval(d,SKIN,x,y-.084,z-.031,.073,.073,.074,7);
                d.box(x+.031,y-.043,z-.096,.037,.039,.026,DEW);
            }
            a=c;b=e;
        }
    }
}
