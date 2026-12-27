package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Enamel.glow;

/** The bell descends through the painted waterline and floods its
 * open skirt. Above it, cable pays off the winch at the same speed. */
final class DivingBell {
    private DivingBell(){}
    static final int BRINE=0x06a6c9,SKIN=0xe68934,TAR=0x392336;
    static double floor(double time){
        double f=time/456.;
        f-=Math.floor(f);
        return 11.85-17.107*span(f,.061,.397,.556,.887);
    }

    /** Centre of the hanging load. +Z is west. */
    static void lift(FairPaint d,double t,boolean near,boolean night){
        double y=floor(t);
        double stroke=floor(t+.5)-floor(t-.5);
        double slope=sin(t*.092)*(.048+abs(stroke)*.132);
        double h=20.98-y-6.124;
        double z=sin(slope)*h;
        double x=sin(t*.083+2.47)*h*.026;
        double centre=20.98-sqrt(h*h-x*x-z*z);
        for(int k:BOTH){
            rod(d,TAR,.118,k*.29,21,0,x+k*.181,centre-.063,z);
            rod(d,BRASS_INK,.035,k*.29+.057,21,.061,x+k*.181+.072,centre-.063,z+.071);
        }
        d.push(0,22.97,0).lean(-PI/2).yaw((11.85-y)/1.441);
        turn(d,12,STEEL,-1.27,0,-1.26,1.441,1.259,1.441,1.26,0);
        for(int k:BOTH){
            rim(d,1.171*k,1.722,.274,.086,RUSSET,12);
            rim(d,1.321*k,1.721,.114,.061,GOLD,12);
        }
        for(int i=0;i<12;i++){
            d.push(0,0,0).yaw(PI*i/6);
            d.box(0,0,1.451,.16,2.546,.122,i%3==0?GOLD:RUSSET);
            d.pop();
        }
        d.pop();
        d.push(x,centre,z).tip(.085*cos(.057*t)+.067*stroke).lean(slope*.9)
            .yaw(t*.008+sin(t*.041)*.114);
        body(d,near,night);
        d.pop();
        if(y<1.84)foam(d,x,z,2.459,t,near);
        if(y<2.79 && near){
            for(int i=0;i<23;i++){
                double v=(t*.0176+i*.713)%1;
                double u=i*2.405+t*.013;
                double rad=2.54+.491*v;
                double height=y+.39+v*6.139;
                if(height>.58)continue;
                double r=.054+.058*abs(sin(i*3.17));
                oval(d,i%4==2?BRINE:PEARL,x+rad*sin(u),height,z+rad*cos(u),r,r*1.21,r,5);
            }
        }
    }
    private static final int BRASS_INK=0xe3a459;
    static void foam(FairPaint d,double x,double z,double radius,double t,boolean close){
        int n=close?32:14;
        for(int j=0;j<n;j++){
            double f=(t*.033+j*.757)%1,a=2*PI*j/n+f*.06,r=radius+1.82*f;
            d.push(x+r*sin(a),-.073+sin(a*5)*.014,z+r*cos(a)).yaw(a);
            d.box(0,0,0,(.71+.379*sin(a*7))*(1-f),.048,.116,j%3==0?SKY:CHALK);
            if(close && j%3==1)d.box(0,.682*f*(1-f),-.374,.087,.26*(1-f),.095,PEARL);
            d.pop();
        }
    }
    /** Origin is the shackle above the roof. */
    static void body(FairPaint d,boolean near,boolean night){
        int n=near?24:14;
        d.push(0,-6.124,0);
        turn(d,n,TAR,.11,1.934,.93,1.837,4.008,1.748,4.872,.7,4.923,0);
        turn(d,n,RUSSET,.024,1.925,.024,2.57,.461,2.679,.951,2.193,3.858,2.114);
        turn(d,n,SKIN,3.858,2.114,4.387,1.99,4.819,1.579,5.193,.839,5.286,0);
        rim(d,.183,2.719,.299,.064,GOLD,n);
        rim(d,.561,2.639,.236,.067,TAR,n);
        rim(d,1.153,2.318,.381,.058,TEAL,n);
        rim(d,1.398,2.329,.13,.033,GOLD,n);
        rim(d,3.644,2.261,.212,.059,TAR,n);
        rim(d,3.832,2.416,.257,.061,GOLD,n);
        rim(d,4.788,1.687,.158,.037,GOLD,n);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            d.box(0,2.509,2.169,.194,2.346,.219,COPPER);
            rod(d,GOLD,.175,0,3.884,2.164,0,4.755,1.658);
            rod(d,COPPER,.167,0,4.755,1.658,0,5.233,.697);
            if(near){
                for(double v:new double[]{.186,3.838})
                    d.box(0,v,v<2?2.735:2.429,.161,.148,.139,CANDLE);
                d.box(0,1.016,2.314,.139,.691,.27,GOLD);
            }
            d.pop();
        }
        for(int i=0;i<4;i++){
            d.push(0,2.562,0).yaw(PI*(i+.25)/2).tip(PI/2);
            turn(d,n,STEEL,1.861,1.042,2.364,1.051,2.478,.861,2.568,0);
            rim(d,2.394,1.09,.289,.059,GOLD,n);
            glow(d);
            turn(d,n,BRINE,2.444,.838,2.612,.678,2.711,0);
            d.stallLight(night);
            if(near)for(int k:BOTH){
                d.box(.289*k,2.735,0,.073,.083,1.639,TAR);
                d.box(0,2.735,.289*k,1.659,.082,.076,TAR);
                for(int m:BOTH){
                    d.box(.289*k,2.572,.846*m,.102,.414,.102,OXIDE);
                    d.box(.846*k,2.572,.289*m,.102,.414,.102,OXIDE);
                    d.box(.289*k,2.768,.846*m,.131,.119,.131,GOLD);
                    d.box(.846*k,2.768,.289*m,.131,.119,.131,GOLD);
                }
            }
            d.pop();
        }
        d.push(0,5.789,0).tip(PI/2);
        turn(d,12,GOLD,-.15,.208,-.142,.492,.148,.488,.154,.201,-.15,.208);
        d.pop();
        d.box(0,5.282,0,.746,.488,.763,TAR);
        d.pop();
    }

    /** Bronze hand bell with marks for the three separate finds.
     * The strike only swings the player's own bell. */
    static void call(FairPaint d,int s,int notes,double age,boolean near,boolean night){
        int c=s<0?TEAL:RUBY,b=s<0?SEA:HOT;
        double strike=age>=0 && age<59?sin(.65*age)*.487*(1-age/59.):0;
        for(int i:BOTH){
            d.box(i*.554,.666,0,.094,1.61,.131,OXIDE);
            d.box(i*.554,.641,0,.071,1.637,.153,GOLD);
            d.box(i*.554,-.118,0,.16,.303,.29,STEEL);
        }
        d.box(0,1.377,0,1.385,.173,.193,STEEL);
        d.box(0,1.468,0,1.251,.069,.233,GOLD);
        d.push(0,1.316,0).lean(strike);
        turn(d,10,c,-.967,.481,-.808,.356,-.317,.299,-.205,.179,-.18,0);
        rim(d,-.903,.488,.081,.02,GOLD,10);
        rim(d,-.684,.362,.076,.016,GOLD,10);
        d.box(0,-.528,0,.054,1.088,.054,TAR);
        rim(d,-.219,.214,.057,.029,GOLD,9);
        oval(d,CANDLE,0,-1.076,0,.113,.116,.117,6);
        d.pop();
        int result=0;
        for(var f:LostSoundings.FINDS)if(f.side()==s){
            int bit=result++-1;
            d.box(bit*.327,1.591,0,.096,.255,.094,OXIDE);
            if((notes&f.mask())!=0)glow(d);
            d.push(bit*.327,1.692+.132*(1-abs(bit)),0).lean(.765);
            d.box(0,0,0,.236,.236,.187,OXIDE);
            d.box(0,0,0,.18,.183,.219,(notes&f.mask())!=0?STAR:b);
            d.pop();
            d.stallLight(night);
        }
        if(near && SoundingBook.count(notes,s)==3){
            for(int i:BOTH){
                d.push(0,.813,.421*i).yaw(i<0?PI:0);
                PilotGlass.star(d,.212,GOLD);
                d.pop();
            }
        }
    }
}
