package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** The bakery on one side uses the hoist to send rolls to the guild.
 * Distances in blocks from the centre of the lane. A rope segment
 * from each axle ends on the wheel of the travelling basket. */
final class BasketRope {
    private BasketRope(){}
    private static final int RYE=0x942b16, HUSK=0xcf5614, HONEYCRUST=0xfb9612, DOUGH=0xffc456,
        WHEAT=0xffeb92, SALT=0xffffef, OAK=0x783925, BARK=0x3d1b2c, ROSE=0xe22919,
        MULBERRY=0x8f1530, LIME=0x7cad30, LEAF=0x237241;
    static void show(FairPaint d,double time,int k){
        double t=time%269;
        double run=span(t,32,111,156,238);
        double xx=3.532-7.845*run;
        double y=7.829-1.147*sin(run*PI);
        double dip=span(t,4,15,23,32)+span(t,112,128,142,156);
        double shake=.075*sin(t*.182)*sin(run*PI);
        pretzel(d,time,k);
        for(int s:SIDE){
            double x=s>0?3.41:-4.96;
            beam(d,BARK,.085,.074,x,8.146,.064,xx,y,0);
            beam(d,GOLD,.034,.031,x,8.174,.001,xx,y+.041,-.034);
        }
        d.push(xx,y,0);
        d.push(0,0,0).lean(run*PI*6);
        for(int s:SIDE){
            d.push(0,0,.14*s).tip(s*PI*.5);
            rim(d,0,.343,.124,.042,GOLD,12);
            d.pop();
        }
        d.box(0,0,0,.19,.19,.51,OXIDE);
        for(int j=0;j<3;j++){
            d.push(0,0,0).lean(PI*j/3);
            d.box(0,0,0,.065,.608,.111,COPPER);
            d.pop();
        }
        d.pop();
        d.lean(shake);
        double low=2.274+dip*1.166;
        for(int s:SIDE)rod(d,HONEY,.056,0,0,s*.223,s*.518,-low+.332,0);
        d.push(0,-low,0).yaw(shake*2);
        basket(d,k);
        d.pop();d.pop();

        for(int j=0;j<3;j++){
            int z=j==0?-4:j==1?3:8;
            for(int i=0;i<9;i++){
                double a=i/8.;
                double x=-5.041+9.271*a;
                double v=7.099-1.084*sin(PI*a);
                double b=(i+1)/8.;
                if(i!=8)rod(d,OXIDE,.04,x,v,z,-5.041+9.271*b,7.099-1.084*sin(PI*b),z);
                d.push(x,v,z).tip(sin(time*.063+j*4-i*.9)*.134);
                double length=i%2==0?.93:1.171;
                int hue=(i+j)%2==0?ROSE:DOUGH;
                d.box(0,-.475*length,0,.707,length,.038,hue);
                for(int h:SIDE)d.box(h*.233,-.988*length,0,.233,.251,.046,hue);
                d.box(0,-.07,0,.797,.096,.073,WHEAT);
                if(k>1)d.box(0,-.53,0,.22,.211,.063,i%2==0?DOUGH:ROSE);
                d.pop();
            }
            for(int s:SIDE){
                d.box(s*5-.352,6.883,z,1.171,.197,.213,OXIDE);
                d.box(s*5-.352,7.092,z,.159,.597,.168,GOLD);
            }
        }
        if(k==0)return;
        for(int s:SIDE){
            int z=s*5;
            counter(d,z,k);
            d.push(-4,2.011,z);
            sheaf(d,k,s);d.pop();
            for(int j=-1;j<=1;j++){
                flowers(d,4.085,6.327,z+j,.382*sin(z+j),k);
            }
        }
        for(int z:new int[]{-7,0,8}){
            d.push(-5.313,5.041,z).scale(.817);sheaf(d,k,1);d.pop();
            d.push(-4.004,3.411,z);
            for(int i=0;i<2;i++)rim(d,i==0?-.421:.42,.262,.113,.031,HONEY,8);
            d.pop();
        }
    }
    // The tails return over the outside of the knot. The near strand
    // crosses the other one in depth at the very centre of the sign.
    private static void pretzel(FairPaint d,double t,int k){
        d.push(-2.317,6.232,-7).yaw(.102*sin(t*.061));
        for(int s:SIDE){
            rod(d,STEEL,.094,s*1.063,1.966,0,s*1.063,.778,0);
            d.box(s*1.063,1.41,0,.223,.248,.194,BRASS);
        }
        double[] x={-1.38,-.764,-.257,.367,.827,1.355,1.74,1.829,1.635,1.297,.781,0,
            -.781,-1.297,-1.635,-1.829,-1.74,-1.355,-.827,-.367,.257,.764,1.38};
        double[] y={-.667,-.419,.128,.796,.991,.95,.662,.192,-.412,-.826,-1.031,-1.094,
            -1.031,-.826,-.412,.192,.662,.95,.991,.796,.128,-.419,-.667};
        double[] z={-.33,-.217,-.146,-.09,0,0,0,0,0,.006,0,0,0,0,0,0,0,.031,.17,.317,.362,.306,.331};
        for(int i=0;i<x.length-1;i++){
            double a=x[i],b=y[i],c=z[i],u=x[i+1],v=y[i+1],w=z[i+1];
            double side=i<4 || i>17?.356:.462;
            beam(d,0xe96916,side+.035,side,a,b-.063,c,u,v-.063,w);
            beam(d,0xffb424,side+.079,side+.092,a,b,c,u,v,w);
            beam(d,0xffdd6a,side*.967,side*.327,a,b+.19,c,u,v+.19,w);
            if(k==0)continue;
            for(int s:SIDE){
                double r=(i%3==0?.37:.71);
                d.push(a+(u-a)*r,b+(v-b)*r+.067*cos(i),c+(w-c)*r+s*(side*.5+.052)).lean(i*.486);
                d.box(0,0,0,.111,.162,.131,SALT);
                d.box(.108,-.091,0,.073,.085,.099,WHEAT);
                d.pop();
            }
        }
        d.pop();
    }
    private static void basket(FairPaint d,int k){
        int n=k==0?8:14;
        turn(d,n,OAK,-.373,.447,-.284,.487,.277,.626,.332,.547,.093,.501);
        for(int j=0;j<5;j++)
            rim(d,-.274+j*.126,.522+.026*j,.084,.02,j%2==0?COPPER:HUSK,n);
        if(k>0)for(int j=0;j<10;j++){
            d.push(0,-.043,0).yaw(.2*PI*j);
            rod(d,DOUGH,.071,0,-.212,.543,0,.277,.668);
            d.pop();
        }
        rim(d,.327,.683,.103,.025,DOUGH,n);
        for(int i=-1;i<=1;i++){
            d.push(i*.273,.305,.122*sin(i*2)).lean(-i*.285);
            baguette(d,1.042+.119*cos(i*4),k);
            d.pop();
        }
        for(int s:SIDE)bun(d,0,.393,s*.345,.28,k);
    }
    private static void counter(FairPaint d,int z,int k){
        for(int j=-1;j<=1;j++){
            for(int s:SIDE)d.box(3+s*.464,1.953,z+j,.136,.146,1.003,HONEY);
            d.box(3,2.012,z+j,1,.078,1,0xe3a058);
            double tint=j*.094;
            d.push(3,2.164,z+j).yaw(-PI*.5+tint);
            tray(d,j==0?.93:.85);
            if(j!=0){
                for(int s:SIDE)bun(d,s*.182,.163,.132,.204,k);
                bun(d,0,.176,-.201,.224,k);
                bun(d,0,.392,.083,.204,k);
            }else for(int s=-1;s<2;s++){
                d.push(.267*s,.092,-.079).lean(-s*.115).tip(.489);
                baguette(d,.949+s*.138,k);d.pop();
            }
            d.pop();
            d.push(4.716,2.037,z+j);
            for(int s:SIDE)bun(d,0,.187,s*.227,.211,k);
            d.pop();
        }
    }
    private static void tray(FairPaint d,double w){
        d.box(0,-.069,0,w,.093,w,BARK);
        for(int s:SIDE){
            d.box(s*(w-.064)*.5,0,0,.071,.198,w,COPPER);
            d.box(0,0,s*(w-.064)*.5,w,.198,.069,BRASS);
            d.box(0,.108,s*(w-.064)*.5,w,.04,.078,DOUGH);
        }
    }
    static void baguette(FairPaint d,double h,int k){
        d.box(0,h*.5,0,.224,h,.225,HUSK);
        d.box(0,h*.546,0,.263,h*.77,.269,HONEYCRUST);
        d.box(0,h*.945,0,.199,.128,.193,DOUGH);
        if(k==0)return;
        for(int i=0;i<3;i++){
            d.push(0,h*(.321+i*.198),0).lean(.328);
            d.box(0,0,0,.192,.053,.289,WHEAT);d.pop();
        }
    }
    static void bun(FairPaint d,double x,double y,double z,double r,int k){
        d.push(x,y,z).scale(r);
        if(k>0){
            int m=k==1?7:10;
            turn(d,m,HUSK,-.646,0,-.64,.621,-.315,.913);
            turn(d,m,HONEYCRUST,-.315,.913,.149,.944,.49,.711);
            turn(d,m,DOUGH,.49,.711,.664,.432,.715,0);
            for(int j=-1;j<=1;j++){
                d.push(j*.428,.632-.081*abs(j),0).lean(-.285*j).yaw(-.365);
                d.box(0,0,0,.136,.161,.944,WHEAT);
                d.box(-.071,.048,0,.081,.124,.76,HUSK);
                d.pop();
            }
            if(k>1)for(int i=0;i<7;i++){
                d.push(0,0,0).yaw(.16+2*PI*i/7);
                d.box(0,.285+.056*sin(i),.867,.097,.075,.067,SALT);
                d.pop();
            }
            d.pop();return;
        }
        d.box(0,-.283,0,1.581,.704,1.762,HUSK);
        d.box(0,0,0,1.738,.799,1.457,HONEYCRUST);
        d.box(0,.37,0,1.27,.59,1.39,DOUGH);
        d.pop();
    }

    private static void sheaf(FairPaint d,int k,int s){
        int n=k==1?5:9;
        for(int i=0;i<n;i++){
            d.push(0,0,0).yaw(i*2.41).tip(.161+.116*sin(i*3.881));
            double h=1.574+sin(i*7+s)*.226;
            d.box(0,h*.5,0,.061,h,.069,DOUGH);
            for(int j=0;j<4;j++){
                int r=j%2==0?-1:1;
                d.push(.052*r,h-.484+j*.133,0).lean(-r*.537);
                d.box(0,0,0,.089,.261,.133,j==3?WHEAT:j==0?HONEYCRUST:DOUGH);
                d.pop();
            }
            d.pop();
        }
        rim(d,.37,.227,.139,.031,ROSE,9);
        rim(d,.28,.234,.077,.014,MULBERRY,9);
    }
    private static void flowers(FairPaint d,double x,double y,double z,double swing,int k){
        d.push(x,y,z).yaw(-PI*.5);
        int v=k>1?7:3;
        int w=k>1?9:4;
        for(int i=0;i<v;i++)d.box(.38*sin(i*4),.683*swing+.314*cos(i*5),.17*sin(i*1.4),.398,.399,.362,i%2==0?LEAF:LIME);
        for(int i=0;i<w;i++){
            d.push(.41*sin(i*3.771),swing+.27*sin(i*8),.391).lean(sin(i));
            int color=i%3==0?SALT:i%3==1?ROSE:WHEAT;
            d.box(0,0,0,.166,.067,.109,color);d.box(0,0,.012,.074,.176,.109,color);
            d.box(0,0,.064,.066,.063,.089,HONEYCRUST);d.pop();
        }
        d.pop();
    }
}
