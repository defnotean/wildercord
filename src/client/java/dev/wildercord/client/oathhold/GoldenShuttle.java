package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;


/** A peacock perches on a cloth beam. Its train becomes the weave
 * halfway to the intake drum, and a canopy over the shop door below.
 * Each eye follows the same folding surface as its feather. */
final class GoldenShuttle {
    private GoldenShuttle(){}
    private static final int[] BOTH={-1,1};
    private static final int NIGHT=0x141342,INK=0x140d25,TURQUOISE=0x1be8d5,
        MIST=0xe7ffdf,BLUE=0x163cb1,ROYAL=0x074891,JADE=0x007b89,SKY=0x2aa0ff;
    private static final int[] BORDER={CANDLE,0xe1872e,NIGHT,0xe7963a,CANDLE};
    private static final int[] SILKS={ROYAL,JADE,0x095194,0x0b99ae,0x097789,0x163cb1,ROYAL};
    static void draw(FairPaint d,double t,boolean near,boolean dark){
        loom(d,t,near);
        train(d,t,near);
        peacock(d,t,near);
        if(near)counter(d,t);
    }

    private static void loom(FairPaint d,double t,boolean near){
        double stride=sin(.055*t);
        for(int s:BOTH){
            d.push(s*11.114,22.613,4.412);
            d.box(0,0,0,.861,18.68,1.207,OXIDE);
            d.box(0,0,.669,.456,18.942,.261,GOLD);
            for(int h=0;h<4;h++){
                double y=-7.7+4.468*h;
                d.push(0,y,.67);
                d.box(.48*s,0,.02,2.871,.865,.746,COPPER);
                d.push(1.891*s,0,.358).tip(PI/2);
                rim(d,.05,1.561,.608,.163,GOLD,16);
                d.pop();
                d.push(1.891*s,0,.402).lean(stride*(h%2==0?.39:-.39));
                sun(d,1.491,12);
                d.pop();d.pop();
            }
            d.pop();
            for(int k=0;k<13;k++){
                double a=k*.124;
                d.push(s*12.94*cos(a),28.12+12.8*sin(a),3.682).lean(s*a);
                d.box(0,0,0,.513,1.91,.271,OXIDE);
                d.box(0,0,.157,.184,1.846,.267,GOLD);
                d.push(0,0,.34).lean(.785);
                d.box(0,0,0,.55,.55,.23,CANDLE);
                d.box(0,0,.174,.304,.304,.24,JADE);
                d.pop();d.pop();
            }
        }
        for(int h=0;h<3;h++){
            double y=15.64+h*6.185;
            double z=h==2?5.841:h==1?3.883:4.47;
            d.push(0,y,z).lean(PI/2).yaw(stride*.23);
            turn(d,20,h==2?GOLD:COPPER,-13,.02,-12.57,.56,-10.29,.552,10.29,.552,12.57,.56,13,.02);
            for(int s:BOTH){
                for(double u:new double[]{9.382,11.032,12.11})rim(d,s*u,.987,.517,.152,CANDLE,14);
                for(int i=0;i<7;i++){
                    d.push(0,s*11,.02).yaw(i*2*PI/7);
                    d.box(0,0,1.096,.38,.446,.339,COPPER);
                    d.pop();
                }
            }
            d.pop();
        }
        int n=near?36:18;
        for(int i=-n;i<=n;i++){
            double x=9.28*i/n;
            int color=i%3==0?CANDLE:i%2==0?GOLD:0x89e8da;
            double z=4.38+stride*(i%2==0?1:-1)*.61;
            d.line(x,27.92,5.491,x,21.613,z,.034,color);
            d.line(x,21.613,z,x,15.64,4.471,.034,color);
        }
        d.push(7.981*stride,20.23,5.472).lean(.047*sin(.1*t));
        d.box(0,0,0,4.92,.465,.739,NIGHT);
        d.box(0,.23,0,3.35,.521,.713,COPPER);
        d.box(0,.23,.411,2.87,.229,.203,CANDLE);
        d.pop();
    }

    private static double width(double u){
        return 1.19+5.37*step(u,-.14,.83);
    }
    private static double centre(double u){
        return -1.16-3.17*sin(PI*u)+1.83*step(u,.28,.95);
    }
    private static double drop(double u){
        return 30.696-18.81*step(u,0,1)-.68*u;
    }
    private static double forward(double u,double x,double t){
        return 6.694+.839*sin(PI*u)+6.271*pow(u,4)
            +.302*sin(5*x+u*8-.043*t)+.158*cos(x*8-u*11+.037*t);
    }
    private static org.joml.Vector3f cloth(FairPaint d,double u,double v,double t,double offset){
        double x=v*width(u);
        return d.pos(centre(u)+x,drop(u)+.12*cos(3*v),forward(u,v,t)+offset);
    }
    private static void train(FairPaint d,double t,boolean near){
        int m=near?28:14,n=near?32:18;
        var a=new org.joml.Vector3f[n+1];
        var b=new org.joml.Vector3f[n+1];
        for(int j=0;j<=m;j++){
            double u=(double)j/m;
            for(int i=0;i<=n;i++)b[i]=cloth(d,u,2.*i/n-1,t,0);
            if(j>0)for(int i=0;i<n;i++){
                int stripe=min(i,n-1-i);
                int color=stripe<2?BORDER[stripe]:SILKS[7*i/n];
                if(j>m-2)color=j==m?GOLD:NIGHT;
                int shade=(int)(212+39*cos(u*8+10.*i/n-.043*t));
                d.panel(a[i],b[i],b[i+1],a[i+1],tone(color,shade));
            }
            var c=a;a=b;b=c;
        }
        for(int k=0;k<=6;k++){
            var point=cloth(d,0,(k-3)*.264,t,.077);
            for(int j=1;j<=m;j++){
                var next=cloth(d,(double)j/m,(k-3)*.264,t,.077);
                d.thread(point,next,.038+abs(k-3)*.015,k%2==0?GOLD:TURQUOISE);
                point=next;
            }
        }
        for(int j=0;j<6;j++)for(int i=0;i<5;i++){
            if(i==4 && (j&1)==0)continue;
            double u=.16+.126*j,v=(i-2+((j&1)==0?.5:0))*.298;
            double x=centre(u)+v*width(u);
            double z=forward(u,v,t)+.244;
            d.push(x,drop(u),z).lean(-.676+.241*j+v*.254).scale(.574+.106*j);
            feather(d,near);
            d.pop();
        }
        for(int j=-10;j<=10;j++){
            double v=j/10.;
            tassel(d,j%2==0?GOLD:JADE,centre(1)+v*width(1),drop(1),forward(1,v,t),
                1.49+.369*cos(j*1.39),.11*sin(.076*t+.3*j));
        }
    }
    private static void feather(FairPaint d,boolean near){
        d.push(0,-.01,0).scale(.741,1.171,1);
        oval(d,ROYAL,0,0,.02,1,.998,.132,8);
        oval(d,TURQUOISE,0,-.093,.154,.86,.853,.08,8);
        oval(d,GOLD,0,-.165,.226,.71,.643,.116,8);
        oval(d,NIGHT,0,-.223,.316,.461,.422,.112,8);
        d.box(.041,-.333,.429,.58,.31,.086,BLUE);
        d.box(.16,-.152,.475,.218,.164,.077,MIST);
        if(near)for(int j=-1;j<=1;j++)for(int s:BOTH)
            d.line(.56*s,.83-.32*j,.06,1.116*s,.17-.346*j,.154,.046,CANDLE);
        d.pop();
    }

    private static void peacock(FairPaint d,double t,boolean near){
        for(int s:BOTH){
            rod(d,OXIDE,.326,1.441+s*.818,28.47,5.88,1.161+s*.694,30.143,6.341);
            for(int j=-1;j<2;j++)
                rod(d,GOLD,.191,1.441+s*.818,28.644,5.782,1.441+s*.818+j*.312,28.216,6.865);
        }
        double nod=.119*sin(t*.047)+.183*pow(1-step(t%286,71,93),2)*step(t%286,49,67);
        d.push(1.43,30.742,6.412).lean(.033*sin(.061*t));
        oval(d,BLUE,0,0,0,3.572,1.854,1.724,16);
        oval(d,JADE,-1.746,.144,0,2.749,1.315,1.893,14);
        for(int s:BOTH){
            d.push(-1.235,.402,1.573*s).lean(.236).tip(-.228*s);
            oval(d,ROYAL,0,-.247,0,3.221,1.377,.74,12);
            for(int j=0;j<3;j++)for(int i=0;i<5;i++){
                int paint=j==0?0xffab47:j==1?JADE:BLUE;
                double x=1.783-i*.926-j*.412,y=.827-j*.754-.038*i*i;
                d.push(x,y,(.664-abs(i-2)*.031-.036*j)*s).lean(.47+.14*j);
                oval(d,j==1?TURQUOISE:GOLD,0,0,0,.964,.503,.203,8);
                oval(d,paint,.113,-.028,.115*s,.819,.429,.204,8);
                if(near)d.box(-.202,-.016,.328*s,.723,.114,.069,j==1?MIST:CANDLE);
                d.pop();
            }
            d.pop();
        }
        // The neck moves at its base and again at the poll. Turn the head
        // a little farther than the body before looking down at the floor.
        d.push(2.013,.237,0).lean(.207-nod*.46);
        turn(d,18,ROYAL,-1.401,0,-.653,1.136,.237,1.329,.981,1.267,2.611,.777,4.452,.622);
        for(int s:BOTH){
            bend(d,SKY,.173,.79,-.412,.93*s,.648,1.145,.998*s,.441,2.748,.544*s,.373,4.294,.515*s);
            for(int i=0;i<6;i++){
                d.push(-.954,.366*i+.371,.729*s).lean(.516);
                d.box(-.402,0,0,.937,.268,.255,i%2==0?JADE:TURQUOISE);
                d.pop();
            }
        }
        for(int i=0;i<3;i++)rim(d,1.2+i*.211,1.262-i*.058,.171,.047,i==1?COPPER:CANDLE,20);
        d.push(.47,1.031,1.163).lean(-.252);
        sun(d,.784,10);
        d.pop();
        d.push(.171,4.284,0).lean(-.163-nod).yaw(-.372-.311*sin(t*.043));
        oval(d,BLUE,.079,0,0,1.488,1.184,1.046,16);
        for(int s:BOTH){
            d.push(.42,.069,.958*s);
            oval(d,MIST,-.196,0,0,.941,.447,.153,10);
            oval(d,INK,.031,-.009,.123*s,.382,.398,.107,10);
            d.box(.144,.148,.239*s,.172,.171,.069,MIST);
            rod(d,JADE,.173,-.984,.064,0,-1.696,-.233,-.217*s);
            d.pop();
        }
        d.push(1.241,-.02,0).lean(-1.73);
        turn(d,10,CANDLE,-.23,.391,.22,.48,1.308,.02);
        d.pop();
        d.push(1.133,-.346,0).lean(-1.711-.124*sin(.166*t));
        turn(d,8,COPPER,0,.322,1.169,0);
        d.pop();
        for(int j=-2;j<=2;j++){
            double x=-.544+.661*j;
            double y=2.971-.162*abs(j);
            rod(d,GOLD,.116,-.616,.863,0,x,y,0);
            oval(d,CANDLE,x,y,0,.287,.415,.312,8);
            oval(d,JADE,x,y+.09,.194,.204,.274,.214,8);
        }
        d.pop();d.pop();d.pop();
    }

    private static void counter(FairPaint d,double t){
        for(int i=-1;i<=1;i++){
            int c=i==0?SKY:i>0?0xe52142:GOLD;
            d.push(3*i,14.5,-3.066);
            for(int j=-3;j<=3;j++)
                d.line(.082*j,.029,.033,.116*j,-.733,1.366,.021,c);
            d.push(0,.077,0).lean(PI/2);
            turn(d,12,COPPER,-.912,0,-.818,.158,.818,.158,.912,0);
            turn(d,12,c,-.426,.178,-.351,.302,.351,.302,.426,.178);
            d.pop();
            d.push(sin(t*.072+i)*.245,-.649,1.039);
            d.box(0,0,0,.731,.117,.232,GOLD);
            d.box(0,.109,0,.452,.104,.144,c);
            d.pop();d.pop();
        }
    }
}
