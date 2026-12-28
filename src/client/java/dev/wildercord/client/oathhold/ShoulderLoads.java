package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Roundsman;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** Work carried in the hands, over the shoulder, or on a frame.
 * The far silhouettes survive without stitching and chased metal.
 * A break replaces both the burden and the working pose. */
final class ShoulderLoads {
    private ShoulderLoads(){}
    private static final int[] CLOTH={0xe13d39,0x116875,0xc82669,0x3159b5,0x6c3c9b,0x943013,0x278240,0xe18016};
    private static final int BAMBOO=0xb76326,WICKER=0xe9ac48,REED=0xffd685,JADITE=0x4be2bf;
    static double bow(Roundsman f,double t,double w,boolean rest){
        if(rest)return -.072+.05*sin(t*.1);
        double base=switch(f.load()){
            case GEARS,ROLLS,PAPERS,REELS -> .257;
            case SHELLS,HERBS,FRUIT,FISH,COALS -> .116;
            case KITES,BIRDS,RAIN -> -.069;
            default -> .026;
        };
        return base+(.034*sin(t*.24+f.id())-base-.082)*w;
    }
    static Vector3f hand(LampHands p,Roundsman f,int side,boolean lead){
        double a=p.t()*.207+f.phase();
        double w=p.work(),swing=cos(p.stride())*p.speed(),palm=w*(.5+.5*cos(a));
        double x=6.06,y=14.19,z=-2.49+side*2.241*swing;
        if(p.resting()){
            double sip=pow(.5+.5*sin(.069*p.t()+f.id()),3);
            if(lead){x=3.629-1.864*sip;y=17.74+6.014*sip;z=-6.85;}
            else{x=5.29;y=14.464;z=-3.155;}
        }else switch(f.load()){
            case KETTLE -> {x=5.08;y=16.837+.952*w;z=-7.16;}
            case GEARS -> {if(lead){x=4.903;y=19.116;z=-4.951;}else{y=14.125+6.1*palm;z-=2.77*palm;}}
            case FORK -> {x=lead?8.07:3.765;y=lead?21.14:16.788+3.76*palm;z=lead?-4.39:-7.21;}
            case COALS -> {if(lead){x=8.79;y=19.585+1.16*w;z=-4.974;}}
            case HERBS,FRUIT -> {x=7.834;y=21.9+side*.58*swing;z=-3.374;}
            case PAPERS -> {x=lead?3.249:3.101;y=lead?21.909+.6*palm:16.4;z=-6.631-(lead?.404:0);}
            case BIRDS -> {if(lead){x=8.972+.861*w;y=19.186+3.201*w;z=-5.786;}}
            case LAMPS -> {if(lead){x=8.572;y=19.765+2.16*w;z=-4.116;}}
            case ROLLS -> {if(lead){x=4.76;y=17.471+3.366*palm;z=-6.437;}}
            case KITES -> {x=lead?8.491:3.092;y=lead?19.919+3*w:16.211;z=lead?-4.103:-6.785;}
            case REELS -> {x=lead?5.821:3.93;y=lead?19.336+1.77*palm:16.935;z=-6.453;}
            case FISH -> {if(lead){x=7.319;y=21.196+w;z=-3.849;}else{y=16.211;z=-5.38;}}
            case FLOATS -> {if(lead){x=6.465;y=18.231;z=-5.969;}else{x=3.73;y=17.074+2.88*palm;z=-6.57;}}
            case RAIN -> {x=lead?7.872:4.572;y=lead?20.402:16.709;z=lead?-3.526:-6.25;}
            case SHELLS -> {x=4.01;y=17.705+w*2.06;z=-7.255;}
        }
        return new Vector3f((float)(side*x),(float)(y+p.lift()+.185*p.breath()),(float)z);
    }
    static void draw(FairPaint d,LampHands p,Roundsman f,Vector3f h,Vector3f b,Vector3f m,
                     int lead,int detail,int light){
        double t=p.t(),a=.184*t+f.id(),lift=p.lift(),s=lead;
        double sway=.145*p.speed()*sin(p.stride())+.041*cos(a),w=p.work();
        int ink=CLOTH[f.dye()];
        boolean fine=detail>1;
        d.push(-s*4.22,21.118+lift,-.842).lean(s*.19);
        d.box(0,0,0,3.85,1.71,5.483,ink);
        d.box(0,.41,-2.906,2.432,.903,.584,REED);
        d.box(.06,-2.81,-2.762,1.92,4.21,.465,ink);
        if(fine)tassel(d,ink,0,-4.8,-2.72,3.66,sway);
        d.pop();
        if(p.resting()){
            d.push(h.x,h.y+.71,h.z).tip(.14*max(0,h.y-19));
            turn(d,9,ink,-1,0,-.91,1.185,.83,1.59);
            rim(d,.851,1.62,.335,.144,GOLD,9);
            band(d,.71,1.511,.74,0,OXIDE,9);
            d.pop();
            return;
        }
        switch(f.load()){
            case KETTLE -> tea(d,m,ink,sway,t,detail);
            case GEARS -> {
                d.push(0,19.557+lift,6.358).lean(.041*sway);
                d.box(0,-2,-1.69,12.308,14.53,2.411,DARK);
                for(int j:SIDE)d.box(j*5.64,-2,-.244,1.62,15.44,1.715,ink);
                gear(d,0,.86,0,8.112,.018*t,14,GOLD,detail);
                if(detail>0)gear(d,-4.983,-6.541,1.314,4.458,-.032*t,8,COPPER,detail);
                d.pop();
                rod(d,DARK,.89,h.x,h.y,h.z,5.7*s,23.19+lift,3.681);
                rod(d,GOLD,.59,b.x,b.y,b.z,b.x-1.2*s,b.y+4.3,b.z-.2);
            }
            case FORK -> {
                d.push(h.x,h.y,h.z).lean(sway);
                d.box(0,0,0,1.162,8.066,1.162,OXIDE);
                d.box(0,3.78,0,2.447,1.008,2.447,GOLD);
                turn(d,12,COPPER,-8.66,4.82,-7.163,3.673,-2.286,2.638,-1.321,.66);
                rim(d,-8.514,4.892,1.421,.453,GOLD,12);
                if(detail>0){
                    rim(d,-4,3.033,.695,.163,ink,12);
                    band(d,-8.405,4.64,-8.38,0,OXIDE,12);
                    oval(d,DARK,0,-9.4,.35,1.142,1.423,1.142,7);
                }
                d.pop();
                double u=h.x-4.883*s,v=h.y-6.41;
                rod(d,RUSSET,1.173,b.x,b.y,b.z,u,v,h.z-1);
                oval(d,ink,u,v,h.z-1,1.319,1.22,1.352,6);
            }
            case COALS -> {
                d.push(h.x,h.y,h.z).tip(sway);
                d.box(0,0,0,.894,5.342,.894,STEEL);
                for(int j:SIDE)rod(d,COPPER,.496,0,-2,0,j*3.24,-7,0);
                turn(d,8,STEEL,-11.323,0,-11.162,2.14,-7.13,3.794);
                rim(d,-7.02,3.733,.958,.34,ink,8);
                glow(d);
                band(d,-7.126,3.524,-7.105,0,CORAL,8);
                for(int i=0;i<(fine?8:3);i++){
                    double y=(i*.407+t*.033)%1;
                    d.box(sin(i*7.315)*2.1,-6.931+y*5.61,cos(i*4.36)*1.91,.558,.913-y*.46,.558,i%2==1?GOLD:VERMILION);
                }
                d.lit(light);
                d.pop();
            }
            case HERBS,FRUIT -> garden(d,h,b,m,ink,sway,detail,f.load()==Roundsman.Load.HERBS);
            case PAPERS -> {
                int k=0;
                for(int i:SIDE){
                    d.push(0,15.23+lift,6.28).lean(.08*i);
                    d.box(0,3.83*k,0,11.91,6.22,4.707,k==0?ink:PEACOCK);
                    for(int j:SIDE)d.box(3.243*j,3.83*k,2.394,.945,6.352,.364,REED);
                    d.pop();k++;
                }
                d.push(m.x,b.y,m.z-2.056);
                for(int i=0;i<3;i++){
                    d.push(0,i*1.737,0).yaw(.115*cos(1.602*i));
                    d.box(0,0,0,8.25,1.747,5.939,i==1?CLARET:ink);
                    d.box(.362,.054,-.055,7.968,.992,6.049,SILK);
                    d.box(-3.58,0,-3.025,.438,1.592,.239,GOLD);
                    d.pop();
                }
                d.pop();
                rod(d,STEEL,.638,h.x,h.y,h.z,h.x+s*2.76,h.y+5.644,h.z);
                if(detail>0)oval(d,SNOWCAP,h.x+s*2.43,h.y+5.43,h.z,.736,2.11,.496,6);
            }
            case BIRDS -> pigeon(d,h,lift,s,ink,t,w,detail);
            case LAMPS -> streetLight(d,h,ink,t,s,sway,detail,light);
            case ROLLS -> {
                basket(d,0,18.75+lift,7.124,5.11,ink,detail);
                for(int i=-1;i<=1;i++){
                    d.push(2.933*i,19.471+lift,7.311).lean(-.442*i);
                    loaf(d,13.76-abs(i)*2,detail);
                    d.pop();
                }
                d.push(h.x,h.y-1.2,h.z).lean(-s*.347+sway);
                loaf(d,8.64,detail);
                d.pop();
            }
            case KITES -> fishKite(d,h,b,t,s,ink,detail);
            case REELS -> silks(d,h,b,s,ink,lift,a,sway,detail);
            case FISH -> catchOfDay(d,h,b,s,ink,sway,detail);
            case FLOATS -> floats(d,h,b,lift,s,ink,sway,detail);
            case RAIN -> rain(d,h,b,s,ink,sway,detail);
            case SHELLS -> pearl(d,m,s,ink,t,detail);
        }
    }

    private static void tea(FairPaint d,Vector3f m,int ink,double sway,double time,int detail){
        d.push(m.x,m.y,m.z-1.712).lean(.156*sway).scale(1,1,.694);
        turn(d,12,DARK,-.55,0,-.45,6.478,.15,6.98,.18,0);
        rim(d,.018,6.937,.541,.271,GOLD,12);
        d.pop();
        d.push(m.x,m.y+.198,m.z-1.858).lean(.156*sway);
        turn(d,10,ink,0,1.768,.953,2.788,2.54,2.683,3.491,1.417,3.62,0);
        bend(d,GOLD,.931,2,1.606,0,3.267,2.086,0,3.862,3.318,0,4.776,3.54,0);
        bend(d,OXIDE,.587,-2.327,2,0,-2.304,5.129,0,0,6.341,0,2.52,5.129,0,2.327,2,0);
        rim(d,3.448,1.769,.563,.199,GOLD,8);
        if(detail>0)for(int i:SIDE){
            d.push(3.49*i,0,-2.18);
            turn(d,8,SNOWCAP,0,.709,1.583,1.236);
            band(d,1.315,1.088,1.321,0,RUSSET,8);
            d.pop();
        }
        if(detail>1)for(int k=0;k<3;k++){
            double v=(time*.026+k/3.)%1;
            d.box(4.725+.383*cos(6.283*v),3.671+v*4.863,-.251,.491-.31*v,.761,.42,SILK);
        }
        d.pop();
    }
    private static void gear(FairPaint d,double x,double y,double z,double r,double angle,int n,int ink,int detail){
        d.push(x,y,z).lean(angle);
        for(int i=0;i<n;i++){
            double a=2*PI*i/n;
            d.push(0,0,0).lean(a);
            d.box(0,.85*r,0,r*6.314/n,r*.188,1.52,ink);
            if(detail>0 || i%2==0)d.box(0,r,0,r*3.014/n,r*.228,1.405,brighten(ink,39));
            if(i%2==0)d.box(0,.412*r,0,r*.156,r*.828,1.1,OXIDE);
            d.pop();
        }
        d.box(0,0,0,r*.621,r*.621,2.553,STEEL);
        d.box(0,0,1.367,r*.309,r*.309,.67,REED);
        d.pop();
    }
    private static void basket(FairPaint d,double x,double y,double z,double r,int ink,int detail){
        d.push(x,y,z).scale(r);
        turn(d,8,BAMBOO,-1.401,0,-1.39,.68,-.34,.937,0,1);
        rim(d,-.627,.889,.356,.094,ink,8);
        rim(d,-.032,1.056,.163,.077,REED,8);
        band(d,-.14,.98,-.151,0,OXIDE,8);
        if(detail>1){
            for(int i=0;i<8;i++){
                d.push(0,0,0).yaw(PI*i*.25);
                rod(d,WICKER,.057,.68,-1.379,0,.99,-.074,0);
                d.pop();
            }
            rim(d,-1.084,.789,.117,.051,WICKER,8);
        }
        d.pop();
    }
    private static void garden(FairPaint d,Vector3f h,Vector3f b,Vector3f m,int ink,double sway,int detail,boolean petals){
        double angle=atan2(h.y-b.y,h.x-b.x);
        if(h.x<b.x)angle-=PI;
        d.push(m.x,m.y,m.z).lean(angle);
        d.box(0,0,0,17.711,.851,1.34,BAMBOO);
        for(int s:SIDE){
            rod(d,BAMBOO,.931,s*8.512,0,0,s*12.264,-.763,0);
            d.push(s*12.164,-.632,0).lean(-angle+.38*sway).tip(-sway);
            for(int j:SIDE)rod(d,REED,.267,0,0,0,0,-7.352,j*3.113);
            basket(d,0,-7.437,0,3.174,ink,detail);
            for(int j=0;j<(detail==0?3:6);j++){
                double a=j*2.438+s*1.701;
                double x=2.071*sin(a),z=2.071*cos(a);
                if(petals){
                    double y=-5.309+j%3;
                    if(detail>0)rod(d,MOSS,.382,0,-9,0,x,y,z);
                    int petal=s*j%3==0?SNOWCAP:j%2==0?0xf6458a:0xffb817;
                    d.box(x,y,z,1.89,1.06,1.723,petal);
                    d.box(x,y,z,1.237,1.773,1.341,petal);
                    if(detail>1)oval(d,GOLD,x,y+.88,z,.499,.284,.486,5);
                }else{
                    double y=-7.539+j%3*.587;
                    if(detail==0)d.box(x,y,z,2,1.96,2,0xe77612);
                    else oval(d,j%2==0?0xe77612:0xffa913,x,y,z,1.156,1.16,1.176,6);
                    d.box(x+.406,y+1.131,z,1.453,.315,.734,0x648622);
                }
            }
            d.pop();
        }
        d.pop();
    }
    private static void pigeon(FairPaint d,Vector3f h,double lift,double s,int ink,double time,double w,int detail){
        d.push(0,lift+15.36,6.25);
        d.box(0,-.563,0,11.81,1.94,6.36,OXIDE);
        for(int i:SIDE){
            for(int j:SIDE)d.box(5.311*i,4.6,j*2.204,.767,9.389,.871,WICKER);
            d.push(2.63*i,10,0).lean(-i*.434);
            d.box(0,0,0,7.53,1.727,7.364,ink);
            d.pop();
        }
        d.box(0,11.696,0,1.319,1.741,8.174,GOLD);
        if(detail>0){
            for(int i=-3;i<=3;i++)d.box(1.255*i,4.387,2.36,.264,9,1,REED);
            d.box(-1.264,1.91,0,4.881,3.168,3.939,ASH);
            d.box(.778,4.219,0,2.464,2.561,2.561,PEACOCK);
        }
        d.pop();
        d.push(h.x,h.y+1.812,h.z).yaw(-s*(1.025+.346*sin(time*.17)));
        d.box(0,.527,0,3.38,2.863,5.851,SILK);
        d.box(0,.594,3.382,4.283,.615,3.82,BLUE);
        d.box(0,2.148,-1.501,2.194,2.387,2.17,MOSS);
        d.box(0,3.367,-2.056,2.47,2.553,2.47,ASH);
        d.box(0,3.071,-3.61,1.112,.829,1.216,GOLD);
        double flap=.266+.05*sin(time*.306)+w*(.586+.55*sin(time*.87));
        for(int i:SIDE){
            d.box(1.233*i,3.69,-2.501,.215,.479,.462,DARK);
            d.push(1.16*i,1.066,0).lean((flap-.79)*i);
            d.box(1.29*i,0,0,2.773,.866,4.934,ASH);
            d.box(3.251*i,-.04,.391,1.473,.687,4.61,PEACOCK);
            if(detail>0)for(int j=0;j<3;j++)d.box((4.285-.288*j)*i,0,-.85+j*1.402,1.981,.412,1.116,SILK);
            d.pop();
        }
        d.pop();
    }
    private static void streetLight(FairPaint d,Vector3f h,int ink,double t,double s,double sway,int detail,int light){
        d.push(h.x,h.y,h.z).lean(.054*s+.217*sway);
        d.box(0,.74,0,1.058,25,1.058,OXIDE);
        d.box(0,13.504,0,10.171,.967,1.365,GOLD);
        d.box(0,14.73,0,2.486,2.33,2.428,ink);
        for(int i:SIDE){
            d.push(4.281*i,13.153,0).lean(-sway+.076*sin(.096*t+i));
            double y=i*s>0?-5.073:-2.86;
            rod(d,GOLD,.35,0,0,0,0,y,0);
            d.push(0,y,0);
            turn(d,8,ink,-6,.45,-5.349,1.91);
            turn(d,8,ink,-.911,2.57,-.161,.57);
            glow(d);
            turn(d,8,i>0?0xffad37:0x65fff3,-5.515,1.12,-4.323,2.174,-2.366,2.14,-.811,1.3);
            d.lit(light);
            rim(d,-5.202,1.823,.879,.241,GOLD,8);
            if(detail>0)tassel(d,ink,0,-5.432,0,4.552,-sway);
            d.pop();d.pop();
        }
        d.pop();
    }

    private static void loaf(FairPaint d,double len,int detail){
        d.push(0,0,0).scale(1,len/10,1);
        turn(d,8,0xcf651a,0,.686,.456,1.29,7.51,1.51,9.131,1.242,10,.271);
        if(detail>0)for(int i=0;i<3;i++){
            d.push(0,4.366+i*1.66,0).lean(.237);
            d.box(0,0,0,2.83,.446,2.873,REED);
            d.pop();
        }
        d.pop();
    }
    private static void fishKite(FairPaint d,Vector3f h,Vector3f b,double t,double s,int ink,int detail){
        d.push(b.x,b.y,b.z).tip(.47);
        d.box(0,0,0,.892,5.616,.892,OXIDE);
        turn(d,8,WICKER,-1.787,1.914,-1.449,1.242,1.449,1.242,1.787,1.914);
        d.pop();
        double y=h.y+15;
        double z=h.z+1.762*sin(t*.184);
        rod(d,BAMBOO,.638,h.x,h.y-4,h.z,h.x,y,z);
        rod(d,SILK,.151,h.x,y,z,b.x,b.y,b.z);
        d.push(h.x,y,z).tip(-.15+.146*cos(t*.224)).yaw(.284*sin(.132*t));
        for(int i=0;i<5;i++){
            double r=3.19-i*.383;
            d.yaw(.291*sin(t*.198-i*.611));
            d.box(0,0,1.663,r*1.342,r*1.757,3.461,i==0?ink:i%2==0?SILK:CORAL);
            if(i==0){
                for(int j:SIDE){
                    d.box(2.174*j,.528,1.277,.468,2.186,2.064,SNOWCAP);
                    d.box(2.294*j,.528,1.077,.487,1.23,1.21,DARK);
                }
                d.box(0,0,-.249,4.737,5.955,.793,GOLD);
                d.box(0,0,-.687,3.687,4.919,.312,CLARET);
            }
            if(detail>0 && i>0)d.box(0,r*.881,1.429,.624,1.344,2.982,ink);
            d.push(0,0,3.226);
        }
        for(int j:SIDE){
            d.push(0,0,0).tip(.523*j);
            d.box(0,0,2.62,.86,2.42,5.619,ink);
            d.box(0,0,5.177,.81,2.446,.641,GOLD);
            d.pop();
        }
        for(int i=0;i<6;i++)d.pop();
    }
    private static void silks(FairPaint d,Vector3f h,Vector3f b,double s,int ink,double lift,double a,double sway,int detail){
        for(int i=-1;i<=1;i++){
            d.push(i*3.886,18.622+lift,6.095).lean(-i*.219);
            d.box(0,0,0,1.388,18.71,1.264,GOLD);
            int shade=i==0?ink:i==1?JADITE:CORAL;
            turn(d,7,shade,-7.671,0,-7.533,2.116,8.132,2.116,8.269,0);
            for(int j:SIDE)rim(d,j*6.186,2.296,.903,.215,WICKER,7);
            if(detail>0){
                d.push(0,7.28,2.382).tip(-.18+sway*.48);
                for(int k=0;k<4;k++){
                    d.tip(.241*cos(a-k));
                    d.box(0,-2.02,0,2.984,4.18,.324,k==3?GOLD:shade);
                    d.push(0,-4,0);
                }
                for(int k=0;k<5;k++)d.pop();
            }
            d.pop();
        }
        rod(d,GOLD,.439,b.x,b.y,b.z,h.x,h.y,h.z);
        d.push(h.x,h.y,h.z).lean(-.144*s);
        d.box(0,0,0,.924,6.717,.924,STEEL);
        turn(d,7,ink,-1.69,1.714,2.281,1.714);
        rim(d,2.073,1.877,.43,.161,GOLD,7);
        d.pop();
    }
    private static void catchOfDay(FairPaint d,Vector3f h,Vector3f b,double s,int ink,double sway,int detail){
        d.push(h.x,h.y,h.z).tip(-.129+sway*.386);
        d.box(0,0,1.688,1.113,.936,22.393,BAMBOO);
        for(int j:SIDE){
            d.push(0,0,1.64+9.325*j).tip(-sway*1.273);
            for(int k=0;k<(detail==0?1:2);k++){
                d.push(1.375*s*k,0,k*1.646).yaw(.401*s-k*.671);
                rod(d,OXIDE,.277,0,0,0,0,-5.14-k,0);
                d.push(0,-4.958-k,0).tip(.258*(j+k));
                int colour=k==0?MOSS:CORAL;
                d.box(0,-3.882,0,2.079,6.08,3.07,colour);
                d.box(0,-4.499,.423,2.211,4.62,2.381,SILK);
                d.box(0,-6.151,0,2.356,2.113,3.43,PEACOCK);
                d.box(0,-.593,0,1.07,1.853,4.109,colour);
                if(detail>0)for(int i:SIDE)d.box(i*1.185,-6.171,.344,.384,.878,.752,REED);
                d.pop();d.pop();
            }
            d.pop();
        }
        d.pop();
        d.push(b.x,b.y,b.z).lean(sway);
        tassel(d,ink,0,0,0,6.888,.011);
        d.pop();
    }
    private static void floats(FairPaint d,Vector3f h,Vector3f b,double lift,double s,int ink,double sway,int detail){
        d.push(0,17.929+lift,5.619).lean(-s*.28);
        for(int i=0;i<10;i++){
            d.lean(PI*.2);
            d.box(0,6.752,0,4.781,2.477,3.46,BAMBOO);
            if(detail>0)d.box(0,6.464,1.725,4.781,.676,.76,REED);
            if(i%2==0)d.box(0,5.671,1.927,2.892,3.741,2.73,i%4==0?ink:GOLD);
        }
        d.pop();
        for(int i=0;i<=6;i++){
            double x=i/6.;
            double y=h.y*(1-x)+b.y*x-6.977*sin(PI*x);
            double u=h.x*(1-x)+b.x*x,z=h.z*(1-x)+b.z*x+1.994*sway;
            if(i>0){
                double j=(i-1)/6.;
                rod(d,RUSSET,.635,u,y,z,h.x*(1-j)+b.x*j,h.y*(1-j)+b.y*j-6.977*sin(PI*j),h.z*(1-j)+b.z*j);
            }
            if(i%2==1)oval(d,i==3?CORAL:WICKER,u,y,z,1.176,1.48,1.24,7);
        }
    }
    private static void rain(FairPaint d,Vector3f h,Vector3f b,double s,int ink,double sway,int detail){
        double x=h.x-5.846*s;
        rod(d,OXIDE,1.02,h.x+s*1.016,h.y-3.23,h.z,x,h.y+17.95,.085);
        d.push(x,h.y+17.512,.085).lean(.073*s+sway*.348);
        int n=detail==0?8:14;
        for(int i=0;i<n;i++){
            double a=i*PI*2/n,c=(i+1)*PI*2/n;
            var start=d.pos(.1*sin(a),.02,.1*cos(a));
            var v=d.pos(13.934*sin(a),-4.422,13.934*cos(a));
            var u=d.pos(13.934*sin(c),-4.422,13.934*cos(c));
            var end=d.pos(.1*sin(c),.02,.1*cos(c));
            int cloth=i%2==0?ink:brighten(ink,44);
            d.panel(start,v,u,end,cloth);
            d.panel(end,u,v,start,tone(cloth,171));
            if(detail>0)rod(d,WICKER,.263,0,.11,0,13.998*sin(a),-4.414,13.998*cos(a));
            rod(d,REED,.641,13.936*sin(a),-4.482,13.936*cos(a),13.936*sin(c),-4.482,13.936*cos(c));
        }
        turn(d,9,GOLD,-.585,2.382,1.553,.421,2.728,0);
        d.pop();
        d.push(b.x,b.y,b.z).lean(-s*.126);
        d.box(.732*s,0,-.214,6.673,3.419,4.321,0xe7a819);
        d.box(0,0,-.215,1.35,3.687,4.453,OXIDE);
        d.pop();
    }
    private static void pearl(FairPaint d,Vector3f m,double s,int ink,double t,int detail){
        d.push(m.x,m.y,m.z-.573).yaw(s*.214);
        turn(d,10,ink,-2.21,0,-1.724,2.716,.205,4.529,.42,4.587);
        band(d,.234,4.329,.211,0,0xffbbc2,10);
        rim(d,.389,4.633,.45,.139,SILK,10);
        for(int i=-3;i<=3;i++){
            d.push(0,.17,2.579).lean(.271*i).tip(.229+.173*sin(t*.116));
            d.box(0,2.292,0,1.755,4.819,.78,i%2==0?0xf98c72:0xffe7cd);
            d.box(0,4.758,0,1.359,.432,.96,GOLD);
            d.pop();
        }
        oval(d,SNOWCAP,0,1.495,-.95,1.727,1.736,1.697,detail==2?12:6);
        if(detail>0)glint(d,1.031,2.641,-1.986,.66+.29*cos(.155*t),JADITE);
        d.pop();
    }
}
