package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

import static dev.wildercord.client.oathhold.PilotGlass.*;
import org.joml.Vector3f;

/** The envelope is sewn from two thicknesses of decorated silk. The
 * fins have separate leading edges, rays and trailing hems. All trim
 * on a fin moves on its own surface, including the little gold tips. */
final class SilkComet {
    private SilkComet(){}
    private static final int TOMATO=0xef211b,VERMILION=0xc81321,OCHRE=0xe88720;
    private static final double[] Y={1.067,2.114,3.549,4.878,6.336,7.449,8.317,9.046,
        9.449,9.564,9.467,9.236,8.676,7.96,6.957,5.912,4.28,2.273,.526};
    private record Gore(Vector3f[][] verts,int[][] paint){
        void sew(FairPaint d){
            for(int i=0;i<paint.length;i++)for(int j=0;j<paint[i].length;j++){
                d.panel(verts[i][j],verts[i][j+1],verts[i+1][j+1],verts[i+1][j],paint[i][j]);
            }
        }
    }
    private static double loft(double h){
        double s=clamp(h,0,1)*18;
        int k=min((int)s,17);
        return Y[k]+(Y[k+1]-Y[k])*(s-k);
    }
    private static Vector3f side(double h,double v,double extra){
        double r=loft(h)+extra;
        return new Vector3f((float)(-13.619+h*33.476),
            (float)(41.637+cos(v)*r+(h-.5)*2.04),(float)(-3+sin(v)*r*.766));
    }
    private static Gore silk(boolean fine){
        int m=fine?44:26,n=fine?46:26;
        var verts=new Vector3f[m+1][n+1];
        var paint=new int[m][n];
        for(int i=0;i<=m;i++)for(int j=0;j<=n;j++){
            double h=i/(double)m,v=j*(2*PI/n);
            double radius=j%2==0?.058:0;
            double lip=sin(v*7+h*24);
            verts[i][j]=side(h,v,radius+.036*lip);
            if(i==m || j==n)continue;
            double f=(i+.5)/m,w=(j+.5)*2*PI/n;
            double flank=abs(atan2(sin(w),cos(w)));
            double a=cos(f*31+1.594*sin(w*4))+cos(f*8-5.16*w)*.57+.51*cos(f*47+w*8)+.4*sin(f*44-4*w);
            double light=.556*cos(w)+.423*sin(w-1.024)+.18*cos(h*16);
            int hue;
            if(f>.879)hue=flank<.872?TOMATO:PEARL;
            else if(flank>2.119+.17*a)hue=flank>2.387?0xf5c17f:PEARL;
            else if(a>.043 || f<.231 && flank<1.238)hue=a>1.018?TOMATO:VERMILION;
            else if(a>-.164)hue=0xff6236;
            else hue=j%4==2?0xffeac7:CHALK;
            if(j==0 || j==n-1)hue=0xb02025;
            int k=(int)clamp(218+44*light+8*lip,150,255);
            paint[i][j]=brighten(tone(hue,k),(int)(8+42*pow(max(0,cos(w-1.062)),12)));
        }
        return new Gore(verts,paint);
    }
    private static final Gore NEAR=silk(true),FAR=silk(false);
    static void draw(FairPaint d,double t,boolean close,boolean dark){
        // The hull stays fixed at the gangway. The rig turns with the wind.
        fish(d,t,close);
        if(close)hold(d,t);
        for(int s:BOTH){
            for(int j:BOTH){
                int x=s*9;
                d.line(x,25,-3+j*4,x*.796,36,-3+j*5,.092,OXIDE);
                d.line(x,25,-3+j*4,x*.803+1.34*s,36,-3+j*5.753,.068,COPPER);
                d.line(5*s,20.518,-3+j*5.973,5*s,36,-3+j*5.168,.072,OXIDE);
                d.line(5*s+.1,20.518,-3+j*5.973,5*s+.1,36,-3+j*5.168,.024,GOLD);
                // Four propellers outside the railings.
                d.push(s*13.876,20.147,-3+j*5.03).yaw(j<0?PI:0);
                airscrew(d,s*j*t*.171,close);
                d.pop();
            }
            d.push(0,17.241,-3+6.648*s).yaw(s<0?PI:0);
            dial(d,1.923,t,close);
            for(int i=0;i<2;i++)for(int j:BOTH){
                d.line(j*2.15,i*.27-.25,-.293,j*9.783,i*.27-.25,-.417,.117,i==1?GOLD:OXIDE);
                d.line(j*9.783,i*.27-.25,-.417,j*13.394,i*.27+.959,-3.363,.117,i==1?GOLD:OXIDE);
            }
            d.pop();
            d.push(s*17,s>0?33.243:42.241,s>0?-9:6).yaw(s>0?PI:0);
            burgee(d,t+s*22,6.019,CARMINE,GOLD);
            d.pop();
            d.push(s*6.812,31.62,-3);
            lamp(d,3.19,.594,dark);
            d.pop();
        }
        d.push(10.177,21.534,-3).yaw(-PI*.5);
        DeepBrass.wheel(d,OXIDE,.169*sin(.04*t));
        d.pop();
    }


    private static void hold(FairPaint d,double t){
        // Out of the wind, an open chart with the route picked out
        // in chain stitch. The last bend is the island's hook.
        d.push(-9,21.019,-3).yaw(PI*.5);
        d.box(0,0,0,1.363,.021,.816,PEARL);
        for(int s:BOTH){
            d.push(s*.663,.043,0).tip(PI*.5);
            turn(d,9,PEARL,-.414,0,-.414,.061,.413,.061,.413,0);
            d.pop();
        }
        for(int k=0;k<9;k++)d.box(-.428+k*.104,.019,.136*sin(1.01*k),.062,.021,.054,RUBY);
        d.box(-.467,.019,.221,.194,.028,.163,TEAL);
        d.box(.473,.019,.079,.097,.033,.261,TEAL);
        d.pop();
        d.push(-8,21.006,-5).yaw(.173);
        LaneStock.volume(d,CARMINE,.771);
        d.pop();
        for(int s=0;s<3;s++){
            d.push(-6.207+.188*s,21,-5.024+.126*s).lean(.208-s*.131);
            LaneStock.paper(d);
            d.pop();
        }
        d.push(-7,21,-5);
        d.box(0,.134,0,.945,.274,.517,OXIDE);
        d.box(0,.317,0,.961,.092,.553,RUSSET);
        d.box(0,.247,.278,.128,.131,.054,GOLD);
        for(int s:BOTH)d.box(s*.319,.181,0,.062,.382,.577,GOLD);
        d.pop();
        d.push(-7,21,-1);
        d.box(-.386,.108,0,2.154,.212,.856,CARMINE);
        d.box(.809,.143,0,.774,.284,.846,PEARL);
        d.box(.026,.15,0,.109,.21,.874,GOLD);
        d.pop();
        for(int x=2;x<=4;x+=2){
            d.push(x,21,.05);
            LaneStock.basket(d);
            LaneStock.apples(d,CARMINE);
            d.pop();
        }
        for(int i=0;i<35;i++){
            double up=(t*.421+i*23)%78/78;
            double x=sin(1.794*i)*2.616+up*1.064;
            double z=cos(4.388*i)*2.134-6.865-up*1.872;
            d.push(x,25.871-5.764*up,z).yaw(.144*t+i).lean(1.235*i+.073*t);
            d.box(0,0,0,.086,.139,.048,i%2==0?0xffb1c5:0xff758e);
            d.pop();
        }
        for(int j=0;j<11;j++){
            double x=sin(1.791*j)*2.731,z=-6.965+cos(3.758*j)*1.665;
            double h=24.746+(j%3)*.231;
            d.push(x,h,z).lean(.174*sin(t*.094+j));
            d.line(0,-.32,0,0,1.61,0,.025,OXIDE);
            for(int s:BOTH){
                d.line(0,.136,0,s*.148,-.198,0,.014,OXIDE);
                oval(d,CARMINE,s*.146,-.208,0,.141,.149,.146,7);
                d.box(s*.129,-.156,.118,.059,.057,.038,PEARL);
            }
            d.pop();
        }
    }

    private static void fish(FairPaint d,double t,boolean close){
        (close?NEAR:FAR).sew(d);
        for(int s:BOTH){
            var p=side(.126,s*2.14,.097);
            for(int i=1;i<=36;i++){
                double h=.126+.772*i/36;
                var next=side(h,s*(2.037+.114*sin(h*20)),.161);
                d.thread(p,next,.139,OCHRE);
                p=next;
            }
            if(close){
                // Scallops laid over three courses between the gold seams.
                for(int k=0;k<3;k++)for(int i=0;i<12;i++){
                    double h=.209+i*.044+(k%2)*.022;
                    double v=.888+.321*k;
                    var a=side(h,s*v,.125);
                    for(int j=1;j<=5;j++){
                        double q=PI*j/5;
                        var b=side(h-.025*sin(q),s*(v+.14*(1-cos(q))),.119);
                        d.thread(a,b,.046,(i+2*k)%3==0?PEARL:GOLD);
                        a=b;
                    }
                }
            }
            d.push(14.762,43.984,-3+s*4.561).yaw(s==1?.446:PI-.446);
            d.push(0,0,-.269).tip(PI*.5);
            turn(d,24,OXIDE,-1.358,0,-.318,1.942,.222,1.97,.564,1.494,.541,0);
            turn(d,24,GOLD,.331,1.838,.521,1.814,.796,1.528,.898,1.264,.779,1.131,.412,1.092);
            rim(d,.471,1.89,.228,.056,CANDLE,24);
            turn(d,20,INK,.731,1.261,.959,1.011,1.177,.581,1.202,0);
            d.pop();
            oval(d,CHALK,-.469,.388,.859,.274,.295,.17,9);
            oval(d,CANDLE,.547,-.435,.826,.095,.116,.057,7);
            d.pop();
            var jaw=d.pos(19.934,42.664,-3);
            for(int i=1;i<12;i++){
                double f=i/11.;
                var q=d.pos(19.992-2.845*f,42.598-.921*sin(PI*f)-.48*f,-3+s*3.448*sqrt(f));
                d.thread(jaw,q,.142,OXIDE);
                jaw=q;
            }
            double x=18.5,z=-3+s*2.67,y=42.14;
            for(int i=1;i<=24;i++){
                double f=i/24.;
                double u=18.5+1.282*sin(f*5)-6.382*f*f;
                double v=42.14-4.624*sin(f*2.356)-2.871*f+.423*sin(t*.08+5*f)*f;
                double w=-3+s*(2.67+5.171*f+.454*sin(t*.062-i*.219));
                rod(d,i<8?GOLD:OCHRE,.198-.103*f,x,y,z,u,v,w);
                x=u;y=v;z=w;
            }
            // Side fins sweep aft below the upper gold line.
            d.push(7.921,41.19,-3+6.884*s).tip(s*.331*sin(t*.057));
            fin(d,t,0,s,close);
            d.pop();
            d.push(-12.991,40.99,-3).yaw(.163*sin(t*.046));
            fin(d,t,1,s,close);
            d.pop();
        }
        d.push(8.515,50.115,-3);
        fin(d,t,2,1,close);
        d.pop();
        d.push(19.285,42.709,-3).yaw(PI*.5);
        oval(d,PEARL,0,.576,0,1.21,.865,.861,12);
        oval(d,CRUST,0,-.454,0,1.105,.353,.703,8);
        oval(d,OXIDE,0,-.1,.572,1.036,.114,.232,8);
        d.pop();
    }
    private static final int CRUST=0xffb858;

    private static Vector3f sail(FairPaint d,double t,int kind,int s,double f,double u){
        double wave=sin(.089*t-4.548*f-2.031*u),tip=f*f;
        double length=1-.117*pow(sin(3.23*PI*u),2)-.257*u;
        double drop=sin(PI*f);
        double x,y,z;
        if(kind==0){
            x=-1.72*u-12.456*f*length;
            y=-.573*u+(1.399-4.154*u)*drop-6.064*f+tip*1.368*wave;
            z=s*(6.787*f+1.453*drop-1.474*tip*u);
        }else if(kind==1){
            x=-12.16*length*f;
            y=s*(.736*(1-u)+6.753*f*(1-u)+drop*(3.177-1.061*u))+.733*tip*wave;
            z=tip*(2.669*wave+1.413*s)+.722*s*drop;
        }else{
            x=-3.29*u-14.811*length*f;
            y=.431-5.969*f*f+drop*(6.297-4.648*u);
            z=(.141+f)*wave;
        }
        return d.pos(x,y,z);
    }
    private static void fin(FairPaint d,double t,int kind,int s,boolean close){
        int n=close?18:11,m=close?15:9;
        var a=new Vector3f[m+1];
        var b=new Vector3f[m+1];
        for(int i=0;i<=n;i++){
            for(int j=0;j<=m;j++)b[j]=sail(d,t,kind,s,i/(double)n,j/(double)m);
            if(i>0){
                for(int j=0;j<m;j++){
                    int color=j==0 || i==n?CANDLE:j==1 || i==n-1?PEARL:
                        (j+i/5)%6==0?HOT:j>m*.68?VERMILION:TOMATO;
                    if(kind==0 && j<4)color=PEARL;
                    if(kind==1 && j>m*.64)color=j%3==0?GOLD:RUBY;
                    d.panel(a[j],a[j+1],b[j+1],b[j],color);
                    d.panel(b[j],b[j+1],a[j+1],a[j],color);
                    if(j%3==0)d.thread(a[j],b[j],.153-.106*i/n,j==0?GOLD:HOT);
                }
                d.thread(a[m],b[m],.058,OXIDE);
            }
            var temp=a;a=b;b=temp;
        }
    }
    private static void airscrew(FairPaint d,double t,boolean close){
        d.push(0,0,-1).tip(PI*.5);
        turn(d,14,OXIDE,-3.21,0,-3.21,.44,-.1,.648,.314,.803,.713,.621,.891,0);
        rim(d,.32,.837,.202,.052,GOLD,14);
        d.pop();
        d.push(0,0,-.319).lean(t);
        for(int i=0;i<5;i++){
            d.push(0,.641,0).lean(.142).tip(.061);
            bend(d,OXIDE,.184,0,0,0,0,1.116,0,-.36,2.094,0);
            d.push(0,.88,0).lean(.274).yaw(.684);
            oval(d,HONEY_GOLD,-.239,.626,0,.457,1.185,.142,close?10:6);
            rod(d,CANDLE,.113,0,-.531,.081,-.128,1.57,.127);
            d.pop();
            d.pop();
            d.lean(2*PI/5);
        }
        oval(d,GOLD,0,0,.06,.607,.606,.401,10);
        oval(d,CANDLE,0,0,.364,.34,.34,.247,8);
        d.pop();
    }
    private static final int HONEY_GOLD=0xf19b27;
}
