package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

import static dev.wildercord.client.oathhold.PilotGlass.*;

/** Curved plates outside the walkable pressure vessel. The two open
 * sectors of the skirt line up with the doors all the way through it. */
final class DeepBrass {
    private DeepBrass(){}
    private static final int HOT_COPPER=0xd5753c,EDGE=0x632a27,HONEY=0xffb444;
    private static final int[] COPPERS={0x8e3f2d,0xc15e33,0xcb6643,0x9a432c,0xd67a45};

    static void draw(FairPaint d,double t,boolean close,boolean dark){
        d.push(0,0,-3);
        turn(d,48,EDGE,3.862,10.589,4.618,11.824,6.072,11.729,6.772,11.412,7.013,10.834);
        for(double y:new double[]{4.318,6.134,22.938})
            rim(d,y,y>21?11.523:11.941,.632,.153,GOLD,48);
        plates(d,close);
        turn(d,48,HOT_COPPER,22.256,11.617,24.847,10.86,27.764,8.616,29.72,6.058,30.553,3.399,31.023,0);
        rim(d,27.719,8.849,.313,.1,GOLD,48);
        rim(d,30.528,3.609,.431,.117,GOLD,24);
        for(int i=0;i<16;i++){
            d.push(0,0,0).yaw(i*PI/8);
            bend(d,OXIDE,.257,0,30.614,3.028,0,29.811,5.939,0,27.78,8.649,0,24.914,10.769,0,22.53,11.566);
            if(i%2==0){
                d.push(0,26,10.087).tip(-.561);
                glass(d,1.427,true,close);
                d.pop();
            }
            d.pop();
        }
        for(int s:BOTH){
            d.push(0,8.656,s*11.891).yaw(s<0?PI:0);
            d.push(0,.348,0);
            dial(d,1.425,t,close);
            d.pop();
            for(int dir:BOTH){
                var p=d.pos(dir*1.274,.378,0);
                for(int i=1;i<=18;i++){
                    double u=i/18.;
                    double x=dir*(1.274+5.342*u),y=.378+sin(2*PI*u)*.588-.532*u;
                    var q=d.pos(x,y,-x*x*.044);
                    d.thread(p,q,.137,GOLD);
                    p=q;
                }
            }
            d.pop();
            d.push(0,16.932,s*11.449).yaw(s<0?PI:0);
            glass(d,5.933,false,close);
            d.pop();
            d.push(s*11.271,18.145,0).yaw(s*PI*.5);
            glass(d,2.996,false,close);
            d.pop();
            for(int j:BOTH){
                d.push(s*12.2,34.515,j*9.014);
                lamp(d,3.2,.852,dark);
                d.pop();
                chain(d,s*6,35.195,j*9,s*5.42,27.503,j*5.732,close);
                d.push(0,0,0).yaw(atan2(s,j));
                crest(d);
                d.pop();
            }
        }
        d.push(0,31.012,0);
        turn(d,20,OXIDE,-.187,0,-.183,2.746,.726,2.567,.963,0);
        rim(d,.736,2.823,.485,.091,GOLD,24);
        LaneStock.hoop(d,0,2.66,0,2.522,.581,GOLD);
        d.pop();
        d.pop();
        // A brass wheel on each pressure column, above the actual taps.
        if(close){
            for(int i=-1;i<=1;i++){
                d.push(4*i,10.233,-7.285);
                wheel(d,i==0?GOLD:i>0?HOT:SKY,.039*sin(.046*t+2*i));
                d.pop();
            }
            for(int j=0;j<42;j++){
                double a=2*PI*j*.38197;
                double x=sin(a)*11.46;
                double f=(t*.793+j*67)%83/83.;
                double z=cos(a)*11.46-3;
                if(abs(z)<3 || (z<9 && z>0 && abs(x)<7))continue;
                d.push(x+.181*sin(f*6),4.155+f*1.365,z+.205*cos(f*9)).yaw(a);
                d.box(0,0,0,.115+.687*(1-f),.093*(1-f),.081,SKY);
                d.pop();
            }
        }
    }

    private static void plates(FairPaint d,boolean close){
        for(int i=0;i<64;i++){
            double step=PI/32;
            double a=i*step;
            int li=(i+4)%8;
            boolean front=abs(sin(a))<.575;
            boolean entry=abs(cos(a))<.402;
            for(int j=0;j<8;j++){
                double y=7.035+j*1.945;
                if(entry && j<3)continue;
                if(front && hypot(11.141*sin(a),y-16.159)<5.325)continue;
                if(hypot(11.141*cos(a),y-17)<2.65)continue;
                double r=11.581+.071*sin(j*5+i*.3191);
                int ink=COPPERS[floorMod(i+(i/3)*7+j*j+1,5)];
                double light=.64*pow(max(0,cos(a-.532)),16)+.31*pow(max(0,cos(a+1.51)),88);
                bandPanel(d,r,y,y+1.952,a,step,brighten(ink,(int)(light*98)));
                if(close && li%2==0){
                    d.push(0,0,0).yaw(a-step*.5);
                    d.box(0,y+.956,r,.049,1.965,.072,EDGE);
                    if(j%2==0)d.box(.145,y+.198,r+.059,.127,.135,.149,GOLD);
                    d.pop();
                }
            }
        }
    }
    private static void bandPanel(FairPaint d,double r,double low,double high,double a,double span,int ink){
        double b=a-span*.501,c=a+span*.501;
        double x=r*sin(b),z=r*cos(b),u=r*sin(c),v=r*cos(c);
        d.panel(d.pos(x,low,z),d.pos(u,low,v),d.pos(u,high,v),d.pos(x,high,z),ink);
    }

    private static void crest(FairPaint d){
        d.push(0,9.216,11.419);
        for(int s:BOTH){
            var a=d.pos(0,.383,0);
            for(int i=1;i<=14;i++){
                double f=i/14.;
                double h=2*PI*f;
                double x=(1.676-(1.664-1.35*f)*cos(h))*s;
                double y=.383+(1.392-1.19*f)*sin(h);
                var b=d.pos(x,y,-x*x*.042);
                d.thread(a,b,.139-f*.056,GOLD);
                a=b;
            }
        }
        d.box(0,1.162,0,.186,2.687,.234,OXIDE);
        star(d,1.262,CANDLE);
        d.pop();
    }

    private static void glass(FairPaint d,double r,boolean filled,boolean close){
        d.push(0,0,0).scale(r);
        d.push(0,0,0).tip(PI*.5);
        int n=close?32:20;
        turn(d,n,EDGE,-.427,.812,-.321,1.184,-.094,1.217,.07,1.082,.069,.836,-.441,.81);
        turn(d,n,HONEY,-.039,1.1,.079,1.092,.195,1.017,.222,.929,.188,.81,.088,.793,-.146,.818);
        rim(d,.14,1.08,.087,.025,GOLD,n);
        rim(d,.189,.849,.082,.027,STAR,n);
        if(filled)turn(d,n,SEA,.089,.832,.165,.678,.216,.419,.246,0);
        d.pop();
        for(int j=0;j<16;j++){
            d.push(0,0,0).lean(j*PI/8);
            d.box(0,.972,.231,.089,.093,.064,OXIDE);
            d.box(0,.974,.259,.067,.071,.049,j%2==0?CANDLE:COPPER);
            if(close)d.box(0,.974,.284,.041,.015,.009,EDGE);
            d.pop();
        }
        for(int s:BOTH){
            for(int i=0;i<7;i++){
                double a=i*.152+s*.187;
                double b=a+.14;
                double r0=s<0?.712:.588;
                double z=s<0?.202:.246;
                d.line(-r0*cos(a),r0*sin(a),z,-r0*cos(b),r0*sin(b),z,.026,filled?SKY:CHALK);
            }
            if(filled)d.box(s*.484,.084,.166,.062,.963,.087,STAR);
        }
        d.pop();
    }

    private static void chain(FairPaint d,double x,double y,double z,double a,double b,double c,boolean close){
        double len=hypot(hypot(x-a,z-c),y-b);
        d.push(x,y,z).yaw(atan2(a-x,c-z)).tip(-atan2(hypot(x-a,z-c),y-b));
        for(int j=0;j<=13;j++){
            d.push(0,-len*j/13,0).yaw((j%2)*PI/2+.32).scale(1,1.489,1);
            if(close)LaneStock.hoop(d,0,0,0,.418,.151,j%3==0?OXIDE:STEEL);
            else d.box(0,0,0,.671,.686,.193,STEEL);
            d.pop();
        }
        d.pop();
    }

    static void wheel(FairPaint d,int ink,double a){
        d.push(0,0,.031).lean(a);
        LaneStock.hoop(d,0,0,0,.869,.121,ink);
        for(int j=0;j<6;j++){
            d.push(0,0,0).lean(j*PI/3);
            d.box(0,.482,0,.097,1.132,.102,GOLD);
            d.box(0,1.114,0,.141,.389,.146,OXIDE);
            d.box(0,1.212,0,.167,.093,.166,COPPER);
            d.pop();
        }
        oval(d,ink,0,0,0,.244,.239,.168,9);
        oval(d,CANDLE,0,0,.169,.12,.116,.067,8);
        d.pop();
    }
}
