package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

import static dev.wildercord.client.oathhold.PilotGlass.*;
import org.joml.Vector3f;

/** Swimming broadside to the street at the top of the arch. Left,
 * right and the trailing edge lag the body. The whip continues the
 * stroke through the turn, even seen through the floor upstairs. */
final class SunReef {
    private SunReef(){}

    static void draw(FairPaint d,double t,boolean close,boolean dark){
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int i=0;i<3;i++){
            double h=t*(i==0?.016:i==1?-.032:.023)+2.313*i;
            double w=i==0?7.782:8.4,r=i==0?2.289:1.68;
            double x=w*sin(h),z=r*cos(h);
            double y=(i==0?20.532:i==1?31.397:18.664)+.259*sin(t*.079+i*7);
            d.push(x,y,z).yaw(atan2(w*cos(h),-r*sin(h))+(i==1?PI:0))
                .lean(.117*cos(h)).scale(i==0?.977:i==1?.656:.501);
            ray(d,t*1.3+i*25,i==1,close);
            d.pop();
        }
        if(close){
            for(int i=0;i<31;i++){
                double a=t*.034+2*PI*i*.618;
                double x=10.572*sin(a),z=3.642*cos(a);
                double y=i<12?30.674+sin(a+i):18.22+.785*sin(a+5*i);
                d.push(x,y,z).yaw(atan2(10.572*cos(a),-3.642*sin(a))).scale(.71+.33*(i%4));
                fry(d,t+i*8,i%3==0?HOT:CANDLE);
                d.pop();
            }
            for(int j=0;j<89;j++){
                double h=(j*37%79+t*.614)%79/79;
                double x=9.317*sin(4.351*j)+.54*sin(h*5+j);
                double y=17.622+4.156*h;
                double z=4.523*cos(1.58*j)+.19*cos(h*8+3*j);
                double w=.047+.018*(j%4);
                d.box(x,y,z,w,w,w,j%2==0?SKY:CHALK);
            }
        }
        for(int s:BOTH){
            d.push(0,17.236,s*7.786).yaw(s<0?PI:0).tip(.138);
            dial(d,1.764,t,close);
            d.pop();
            for(int u:BOTH){
                // The arch carries a matched pair of carved gold
                // rays. Their tails continue the cable of the crown.
                d.push(u*6.518,19.186,s*8.26).yaw(s<0?PI:0)
                    .lean(.382*u*s).tip(PI*.418).yaw(-.23).scale(1.097);
                ray(d,47,true,close);
                d.pop();
                d.push(s*12.627,11.856,u*8.765).yaw(u<0?PI:0).scale(.932,1.36,.884);
                reef(d,0,0,0,1,close);
                d.push(-1,.15,.72).yaw(.227).scale(-.769,.649,.799);
                reef(d,0,0,0,2,false);
                d.pop();
                d.pop();
                d.push(s*9.535,8.318,u*7.672).yaw(u<0?PI:0).scale(.536,.853,.618);
                reef(d,0,0,0,2,false);
                d.pop();
                d.push(s*16.932,u<0?46.861:41.85,u*11.03).yaw(s<0?0:PI);
                burgee(d,t+34*s+11*u,4.231,CARMINE,CANDLE);
                d.pop();
            }
        }
    }

    private static void reef(FairPaint d,double x,double y,double z,int k,boolean near){
        int pink=k==1?0xff6874:0xe83564;
        d.push(x,y,z);
        for(int i=0;i<4;i++){
            double u=i*1.619;
            double v=1.94*i;
            double s=i%2==0?1:-1;
            double a=sin(u)*.372;
            double b=sin(u+1.619)*.372;
            rod(d,pink,1.293-i*.213,a,v,0,b,v+2.087,0);
            oval(d,pink,b,v+1.908,0,.495,.514,.516,7);
            double q=s*(2.811-i*.336),h=v+2.325;
            bend(d,pink,.574,a,v,0,q,h-.9,.19,q,h+1,.232);
            oval(d,0xffac86,q,h+1,.232,.29,.328,.289,7);
            bend(d,0xff856f,.378,q,h,.234,q+s*.963,h+.571,.519,q+s*.977,h+1.617,.678);
            if(near){
                bend(d,0xff8765,.436,b,v+1,.11,b-.875*s,v+1.962,.314,b-.954*s,v+3.134,.419);
                for(int j=0;j<3;j++){
                    double ix=b+j*.516;
                    d.push(ix,v+.716,.617).lean((j-1)*.5);
                    oval(d,0xffbd98,0,0,0,.189,.211,.201,6);
                    oval(d,0xa62454,0,0,.104,.131,.137,.129,6);
                    d.pop();
                }
            }
        }
        d.pop();
    }
    private static void fry(FairPaint d,double t,int ink){
        d.box(0,0,.009,.096,.171,.366,ink);
        d.box(0,0,.056,.102,.181,.064,CHALK);
        d.push(0,0,-.14).yaw(sin(t*.315)*.681);
        d.box(0,0,-.063,.042,.213,.149,ink);
        d.pop();
        for(int s:BOTH)d.box(.057*s,.045,.13,.021,.041,.042,INK);
    }

    static void ray(FairPaint d,double t,boolean gold,boolean close){
        int back=gold?0xfca716:0x1f75ae,belly=gold?0xffe981:0xcffffd;
        double ph=t*(gold?.128:.088);
        int cuts=close?15:9;
        for(int s:BOTH){
            var a=new Vector3f[14];
            var b=new Vector3f[14];
            for(int i=0;i<=cuts;i++){
                double f=i/(double)cuts;
                double lead=1.792-2.674*pow(f,1.53)+.18*sin(PI*f);
                double trail=-1.811+.986*sin(PI*f*.675)-.23*sin(2.2*PI*f);
                for(int j=0;j<7;j++){
                    double u=j/6.;
                    double x=(3.486*f-.145*sin(u*PI)*f)*s;
                    double thick=.034+.331*pow(1-f,2)*sin(PI*u);
                    double wave=ph-3.1*f-1.071*u;
                    double y=.142*sin(ph)+f*f*.971*sin(wave)-.17*f-.186*pow(u,3)+.186*sin(u*PI);
                    double z=lead*(1-u)+trail*u;
                    b[j]=d.pos(x,y+thick,z);
                    b[j+7]=d.pos(x,y-.62*thick,z);
                }
                if(i>0){
                    for(int j=0;j<6;j++){
                        int coat=j==0?CANDLE:j==5?TEAL:(i+j*3)%8==0?SKY:i%4==0?brighten(back,27):back;
                        if(gold && j==5)coat=RUBY;
                        int chest=j==0 || i==cuts?CANDLE:i<3 && j==3?CHALK:belly;
                        face(d,s,a[j],b[j],b[j+1],a[j+1],coat);
                        face(d,-s,a[j+7],b[j+7],b[j+8],a[j+8],chest);
                    }
                    face(d,-s,a[0],b[0],b[7],a[7],STAR);
                    face(d,s,a[6],b[6],b[13],a[13],back);
                    if(close && i%2==1){
                        var p=b[i%3+1];
                        d.thread(p,a[i%3+1],.048,STAR);
                    }
                }
                var temp=a;a=b;b=temp;
            }
            for(int j=0;j<6;j++)face(d,s,a[j],a[j+7],a[j+8],a[j+1],STAR);
            d.push(.581*s,.147*sin(ph),1.31);
            oval(d,back,0,.104,0,.248,.207,.449,8);
            oval(d,GOLD,.185*s,.132,.211,.121,.12,.151,8);
            oval(d,INK,.241*s,.134,.269,.092,.092,.109,7);
            d.box(.306*s,.169,.348,.044,.043,.037,CHALK);
            bend(d,belly,.159,0,-.08,.226,.204*s,-.28,.628,.131*s,-.156,1.143);
            rod(d,CANDLE,.104,.131*s,-.151,1.128,-.026*s,.068,1.234);
            d.pop();
            for(int g=0;g<4;g++){
                double h=.142*sin(ph);
                rod(d,DEEP,.043,.121*s,h-.092,.66-.19*g,.557*s,h-.087,.83-.19*g);
            }
        }
        var p=d.pos(0,-.104,-1.666);
        for(int j=1;j<=11;j++){
            double f=j/11.;
            var q=d.pos(.346*f*sin(ph*.62+4*f),-.128+.32*f*sin(ph-3*f),-1.666-f*2.193);
            d.thread(p,q,.093-f*.061,j>9?CANDLE:back);
            p=q;
        }
    }
    private static void face(FairPaint d,int sign,Vector3f a,Vector3f b,Vector3f c,Vector3f e,int ink){
        if(sign>0)d.panel(a,b,c,e,ink);
        else d.panel(e,c,b,a,ink);
    }
}
