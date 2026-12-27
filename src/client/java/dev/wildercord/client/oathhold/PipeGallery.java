package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

/** Two ranks of flues stand behind the stage. The gold lips and
 * hammers are separate from the reed cases and the lowest board.
 * Note zero on the pavement is the brightest key. */
final class PipeGallery {
    private PipeGallery(){}
    private static final int BONE=0xffffe8,ASH=0xc8ced0,TIN=0xa4abbc,PINE=0x167371,EYE=0x161836;
    private static final int[] BOTH={-1,1};

    static void play(FairPaint d,double t,boolean near,boolean dark){
        for(int i=-12;i<=12;i++){
            double v=17+14*pow(abs(i)/12.,1.37)+max(0,6-2*abs(i));
            d.push(i,12,-9.964);
            reed(d,v-8,.426,0,near);
            d.pop();
            if(i%2==0){
                d.push(i,12.481,-9.115);
                reed(d,(v-8)*.669,.323,1,near);
                d.pop();
            }
        }
        for(int s:BOTH){
            for(int i=0;i<13;i++){
                d.push((13.65+i*.226)*s,9.02,4-i*1.083);
                reed(d,6.07+i*1.461,.458,0,near);
                d.pop();
            }
            bend(d,GOLD,.41,s*13.62,14.663,4,s*16.426,32.331,-9,s*14.221,35.426,-12);
            for(int i=0;i<12;i++){
                double u=i/11.;
                d.box(s*(16.293-u*12.814),32.64+2.322*u-3.82*sin(u*PI),-10.451-1.451*u,
                    1.658,.737,.814,0x48754b);
                d.box(s*(16.293-u*12.814),32.31+2.322*u-3.82*sin(u*PI),-10.171-1.451*u,
                    .247,.658,.238,i%2==0?0xe59392:0xa5c455);
            }
        }
        lyre(d,t);
        if(near){
            d.push(0,5.018,0).yaw(-.041);
            turn(d,24,OXIDE,0,.614,.149,.713,.233,.474,.296,.286,.775,.247);
            d.push(0,-1.928,1.253).scale(.107);
            lyre(d,t);
            d.pop();
            d.pop();
            for(int i=-12;i<=12;i+=2){
                d.box(i+1.49,2.011,10.012,.068,.011,5.91,STEEL);
                d.box(i+.5,2.012,12.471,1.968,.011,.063,GOLD);
                d.box(i+.5,2.014,12.267,.113,.011,.136,0x078e94);
            }
        }
        d.stallLight(dark);
    }

    private static void reed(FairPaint d,double h,double r,int j,boolean near){
        int n=near?14:9;
        double mouth=j==0?3.14:1.728;
        turn(d,n,COPPER,-1.64,r*.28,-1.254,r*.35,-.09,r*.939,.251,r*.96);
        turn(d,n,ASH,.173,r,mouth+.02,r,mouth+.23,r,h-.311,r,h,r*.992);
        turn(d,n,GOLD,h-.218,r,h-.071,r*1.139,h+.186,r*1.194,h+.208,r*.861);
        turn(d,n,EYE,h+.165,0,h+.17,r*.95);
        rim(d,0,r*1.108,.258,.117,GOLD,n);
        rim(d,mouth-.088,r*1.053,.172,.073,GOLD,n);
        rim(d,h-.618,r*1.038,.174,.066,COPPER,n);
        d.box(0,mouth+.242,r*.941,r*1.237,.451,r*.178,EYE);
        d.box(0,mouth+.087,r,r*1.317,.114,r*.236,CANDLE);
        d.box(0,mouth+.558,r*.939,r*1.381,.154,r*.217,TIN);
        if(near){
            d.box(-r*.355,h*.687,r*.953,.084,h*.417,.059,BONE);
            d.box(.153,h*.593,r*.958,.02,h*.467,.037,BONE);
        }
    }

    private static void lyre(FairPaint d,double t){
        // A gilded yoke and two scrolls. Seven lengths of brass wire
        // pass through separate tuning pegs and end on the bridge.
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        d.push(0,32,-11.713);
        turn(d,32,COPPER,-5.83,.216,-5.181,1.194,-4.771,1.361,-4.588,.632,-3.81,.387);
        d.box(0,4.715,.009,7.922,.481,.596,GOLD);
        d.box(0,-2.827,.019,5.026,.709,.649,COPPER);
        for(int s:BOTH){
            double u=0,v=-3.947;
            for(int i=1;i<=25;i++){
                double r=i/25.;
                double x=s*(4.175*sin(r*PI*.627)+1.21*sin(2*PI*r));
                double y=-3.947+9.558*pow(r,1.536);
                rod(d,COPPER,.763,u,v,0,x,y,0);
                rod(d,GOLD,.584,u,v,.266,x,y,.266);
                rod(d,CANDLE,.136,u,v,.531,x,y,.531);
                u=x;v=y;
            }
            double a0=u;
            for(int i=1;i<=22;i++){
                double a=i*.256;
                double r=1.291-.117*a;
                double x=a0+s*(r*cos(a)-1.291),y=5.61+r*sin(a);
                rod(d,GOLD,.521,u,v,0,x,y,0);
                u=x;v=y;
            }
            d.box(u,v,0,.594,.624,.647,CANDLE);
        }
        for(int k=-3;k<=3;k++){
            double x=k*.547;
            d.box(x,5.055,0,.246,.779,.368,COPPER);
            double u=x*.821+.061*cos(t*.339+k*2.266);
            rod(d,CANDLE,.097,x,4.687,.011,u,.843,0);
            rod(d,CANDLE,.097,u,.843,0,x*.743,-2.79,.018);
        }
        d.push(0,-3.117,.553).lean(t*.006);
        sun(d,1.759,14);
        d.pop();
        d.pop();
    }
}
