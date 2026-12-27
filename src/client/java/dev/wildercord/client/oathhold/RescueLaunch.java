package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import org.joml.Vector3f;

/** The rescue launch goes round the practice buoys. Two half circles
 * joined to two tangents keep speed constant through the turn. Each
 * seat has a different reach. Both hands follow the pivot of its oar. */
public final class RescueLaunch {
    private RescueLaunch(){}
    private static final double R=2.91,RUN=31,TURN=R*PI,LAP=2*(RUN+TURN);
    public static final int PERIOD=592;
    private static final int BLAZE=0xf46824,BURGUNDY=0x842332,BRIGHT=0xf9d895;
    private static final int[] SKINS={0x9b5532,0xffb678,0x64341f,0xc78448,0xf0b183,0x945439};
    private static final int[] HAIR={0x481f12,0xa34418,0xe4e1d5,0x251614,0x281916,0x734631};
    public record Position(double x,double z,double heading,double turn){}
    public static Position course(double t){
        double f=t/PERIOD;
        double q=(f-floor(f))*LAP;
        double side=1;
        if(q>=RUN+TURN){q-=RUN+TURN;side=-1;}
        double yaw=side>0?0:PI;
        double a=min(PI,max(0,(q-RUN)/R));
        double z=164.5+side*(min(RUN,q)-RUN/2+R*sin(a));
        double x=902.34-side*R*cos(a);
        double fade=clamp(min(q,RUN-q)/4.38,0.,1.);
        return new Position(x,z,yaw+a,1-fade*fade*(3-2*fade));
    }
    static void boat(FairPaint d,double t,boolean close,boolean night){
        Position p=course(t);
        double stride=t*PI/18.5;
        double pitch=.017*cos(stride)-.008*sin(2*stride);
        double water=.071*cos(.139*t)-.012;
        d.push(0,water,0).tip(pitch).lean(.016*cos(stride-.783)-.032*p.turn());
        hull(d,close);
        for(int j=-1;j<=1;j++){
            double z=j*1.943;
            d.box(0,.782,z+.375,2.477,.126,.49,0xa6602e);
            for(int s:BOTH)row(d,s,j,stride+.124*j+.061*s,p.turn(),close);
        }
        helm(d,t,p.turn(),close,night);
        d.pop();
        for(int s:BOTH)for(int k=0;k<(close?14:7);k++){
            double f=(k*.638+t*.026)%1;
            double z=4.519-11.27*f;
            double x=s*(.442+1.099*(1-pow(1-f,8))+f*.814)+p.turn()*(z<0?z*z*.06:0);
            d.push(x,-.091+sin(11*f)*.021,z).yaw(-s*.273);
            d.box(0,0,0,.069,.027,.426*(1-f)+.091,CHALK);
            d.pop();
        }
    }
    private static void hull(FairPaint d,boolean close){
        int n=close?24:14;
        for(int s:BOTH){
            Vector3f lip=null,strip=null,water=null,keel=null,seat=null,middle=null;
            for(int k=0;k<=n;k++){
                double a=k/(double)n*2-1,z=a*5.254;
                double x=(.039+1.299*(1-pow(abs(a),3.7)))*s;
                double y=.939+.724*pow(a,4)+.331*pow(max(0,a),6);
                var b=d.pos(x,y,z);
                var e=d.pos(.993*x,y-.273,z);
                var f=d.pos(.873*x,.149,z);
                var g=d.pos(.245*x,-.721,z);
                var h=d.pos(.859*x,.48,z);
                var m=d.pos(0,.48,z);
                if(k>0){
                    d.panel(lip,b,e,strip,k%2==0?BLAZE:0xed5f1a);
                    d.panel(strip,e,f,water,abs(a)<.63?PEARL:BURGUNDY);
                    d.panel(water,f,g,keel,DEEP);
                    d.panel(lip,b,h,seat,OXIDE);
                    d.panel(seat,h,m,middle,k%2==0?RUSSET:0x87432b);
                    d.thread(lip,b,.057,GOLD);
                    d.thread(water,f,.06,TEAL);
                    if(close && k%2==0){
                        d.thread(b,f,.04,DARK);
                        d.thread(b,h,.043,GOLD);
                    }
                }
                lip=b;strip=e;water=f;keel=g;seat=h;middle=m;
            }
            rod(d,OXIDE,.233,0,-.631,5.142*s,0,1.98+s*.322,5.288*s);
            d.push(.56*s,.964,3.654).yaw(s*.594).tip(PI/2);
            Kingfisher.belt(d,.536,12,BLAZE,PEARL);
            d.pop();
            if(close)beam(d,TEAL,.173,.337,.11*s,1.781,5.169,.824*s,1.35,4.083);
            oval(d,GOLD,.458*s,1.034,4.836,.158,.168,.147,6);
        }
        // Figurehead. The beak points along the keel.
        d.push(0,2.058,5.207);
        oval(d,TEAL,0,.032,0,.362,.37,.391,8);
        for(int i:BOTH){
            d.box(.274*i,.112,.199,.117,.143,.154,GOLD);
            beam(d,SEA,.102,.106,.176*i,.317,-.073,.31*i,.508,-.546);
        }
        d.push(0,0,.226).tip(1.701);
        turn(d,6,GOLD,0,.187,.88,.022);
        d.pop();
        d.pop();
        d.box(0,1.084,3.671,1.548,.133,.93,WOOD);
        d.box(0,1.248,3.773,.825,.265,.426,TEAL);
        d.box(0,1.416,3.773,.201,.121,.453,GOLD);
    }
    private static final int WOOD=0x63322b;

    private static void row(FairPaint d,int s,int j,double a,double turn,boolean close){
        int index=2*(j+1)+(s>0?1:0),skin=SKINS[index];
        double z=j*1.943;
        double hit=tanh(3.151*sin(a));
        double reach=cos(a)*(1.218+.178*s*turn);
        double rise=.888-.426*hit;
        double spread=s*sqrt(2.491*2.491-rise*rise-reach*reach);
        double x=1.338*s;
        double y=1.036;
        rod(d,GOLD,.089,x,.872,z,x,1.128,z);
        rod(d,WOOD,.095,x-.399*spread,y+.399*rise,z-.399*reach,x+spread,y-rise,z+reach);
        // The blade feathers on the way back.
        beam(d,TEAL,.156-.067*hit,.172+.093*hit,
            x+.718*spread,y-.718*rise,z+.718*reach,x+spread,y-rise,z+reach);
        beam(d,BRIGHT,.176-.067*hit,.183+.093*hit,
            x+.89*spread,y-.89*rise,z+.89*reach,x+.967*spread,y-.967*rise,z+.967*reach);
        if(hit>.54){
            for(int k=0;k<(close?5:2);k++){
                double f=(k*.617+a/PI*2)%1;
                d.box(x+spread*(1+.106*f),.068+f*(1-f)*(.813+.076*k),
                    z+reach+.13-.697*f,.059,.05,.116,CHALK);
            }
        }
        double cx=.661*s,lean=.181-.21*cos(a);
        double chestY=1.267+.025*sin(a)-.021*abs(cos(a)),chestZ=z+lean;
        d.box(cx,.915,z+.353,.496,.23,.424,INK);
        for(int k:BOTH){
            double leg=cx+k*.142;
            if(close){
                beam(d,INK,.174,.226,leg,.918,z+.232,leg,1.012,z-.204);
                beam(d,TEAL,.162,.138,leg,1.041,z-.204,leg,.57,z-.543);
                d.box(leg,.557,z-.594,.178,.197,.267,DARK);
            }
            double u=.327-.052*k*s;
            double hx=x-u*spread,hy=y+u*rise,hz=z-u*reach;
            double sx=cx+k*.211,sy=chestY+.066,sz=chestZ+.056*k*s;
            double ex=(sx+hx)*.5+.086*k,ey=(sy+hy)*.5-.139,ez=(sz+hz)*.5+.164;
            beam(d,index%2==0?PEARL:SEA,.136,.151,sx,sy,sz,ex,ey,ez);
            beam(d,TEAL,.124,.122,ex,ey,ez,hx,hy,hz);
            d.box(hx,hy,hz,.159,.14,.119,skin);
        }
        d.push(cx,chestY,chestZ).tip(-.279-.394*cos(a)).yaw(s*(.096+.114*hit));
        d.box(0,-.053,0,.457,.544,.287,index%2==0?BLAZE:BURGUNDY);
        for(int k:BOTH){
            d.box(.161*k,.041,-.119,.159,.481,.157,index%2==0?BLAZE:0xf6832c);
            if(close)d.box(.161*k,.084,-.121,.172,.079,.162,BRIGHT);
        }
        d.box(0,-.173,.161,.477,.089,.064,GOLD);
        d.push(0,.331+.033*(index%3),-.009).tip(.237+.294*cos(a)).yaw(.141*s);
        head(d,index,skin,close);
        d.pop();
        d.pop();
    }

    private static void head(FairPaint d,int i,int skin,boolean close){
        int hair=HAIR[i%6];
        d.box(0,.021,0,.366,.36,.352,skin);
        d.box(0,.174,.028,.404,.134,.378,hair);
        d.box(0,.056,.164,.39,.221,.094,hair);
        if(i==3 || i==0){
            d.box(0,.203,.193,.204,.246,.192,hair);
            d.box(0,.122,.187,.21,.081,.203,BRIGHT);
        }
        if(i==5 || i==2 || i==6){
            d.box(0,.228,.018,.41,.171,.414,i==6?TEAL:BLAZE);
            d.box(0,.162,-.137,.434,.05,.269,BRIGHT);
        }
        if(close){
            for(int k:BOTH){
                d.box(.083*k,.009,-.181,.062,.048,.018,DEEP);
                d.box(.182*k,.041,-.072,.047,.181,.19,hair);
            }
            if(i==1 || i==6)d.box(0,-.143,-.082,.334,.114,.223,hair);
            else d.box(0,-.078,-.179,.067,.02,.019,0x933724);
        }
    }

    private static void helm(FairPaint d,double t,double turn,boolean close,boolean night){
        double signal=.5+.5*sin(t*PI/37);
        double hand=.81+.281*signal;
        d.push(0,0,-3.711);
        d.box(0,.686,0,.945,.327,.716,WOOD);
        for(int k:BOTH){
            rod(d,INK,.201,.166*k,.83,0,.215*k,.734,.476);
            rod(d,DARK,.193,.215*k,.734,.476,.205*k,.485,.546);
        }
        d.box(0,1.128,0,.578,.642,.412,SEA);
        d.box(0,1.327,0,.611,.114,.457,PEARL);
        d.push(0,1.626,.061).yaw(PI+.416*turn+.23*cos(t*.027));
        head(d,6,0x9c593d,close);
        d.pop();
        bend(d,TEAL,.172,-.172,1.382,0,-.437,1.204,0,-.328,1.274,.381);
        rod(d,WOOD,.136,-.328,1.274,.381,-1.34,-.502,-2.83);
        d.box(-.328,1.274,.381,.19,.17,.21,0x9c593d);
        bend(d,TEAL,.161,.206,1.384,0,.47,1.089+signal*.329,.194,hand*.75,1.282+signal*.535,.267);
        d.box(hand*.75,1.282+signal*.535,.267,.165,.19,.171,0x9c593d);
        d.push(hand*.75,1.282+signal*.535,.267).lean(-.413+.36*signal);
        rod(d,GOLD,.056,0,-.163,0,0,1.269,0);
        for(int k=0;k<6;k++){
            double w=.119*k+.073;
            d.box(w,.924,.078*sin(1.3*k-t*.232),.151,.602-.041*k,.097,
                k==1 || k==2?PEARL:BLAZE);
        }
        d.pop();
        if(close || night){
            rod(d,GOLD,.082,-.58,.85,-.273,-.58,2.372,-.273);
            d.push(-.58,2.341,-.273);
            lamp(d,.378,.177,night);
            d.pop();
        }
        d.pop();
    }
}
