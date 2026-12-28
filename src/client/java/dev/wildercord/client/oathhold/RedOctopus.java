package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


/** The warehouse hands patched a ship's lantern with red paper. The
 * two longer arms take the weight of a steamer and a lacquer ladle.
 * All eight curves share their attachment points with the brass cups. */
final class RedOctopus {
    private RedOctopus(){}
    private static final int RED=0xff3026, BERRY=0xb31828, SEAM=0xb51722, INK=0x180d23,
        HONEY=0xfa8d17, EGG=0xffdb83, BLUSH=0xff6a51, POT=0x272138;
    private static final double[][] CURLS={
        {.22,-.192,.24, .846,-.374,.231, 1.253,-.108,.171, 1.514,.413,.139,
            1.787,.526,.124, 1.918,.301,.104, 1.81,.163,.073, 1.692,.237,.038, 1.716,.291,0},
        {.284,-.28,.266, .843,-.551,.251, 1.384,-.507,.205, 1.901,-.264,.179,
            2.247,-.361,.141, 2.338,-.637,.122, 2.146,-.804,.084, 2.021,-.702,.055, 2.082,-.618,0},
        {.189,-.313,.282, .594,-.84,.241, .998,-1.061,.192, 1.502,-.899,.18,
            1.887,-.918,.155, 1.983,-1.187,.131, 1.825,-1.363,.101, 1.661,-1.283,.054, 1.746,-1.185,0},
        {.116,-.207,.253, .359,-.645,.234, .745,-.785,.188, 1.077,-.683,.158,
            1.201,-.407,.143, 1.216,-.18,.129, 1.384,-.047,.109, 1.565,-.169,.069, 1.412,-.237,0}
    };
    private static final double[] OFFSET={-.273,.012,.245,.538};
    private static final double[] PROFILE={-.548,.386,-.477,.621,-.281,.786,-.018,.877,
        .263,.836,.521,.648,.671,.409,.737,.209};
    private static double ease(double[] a,int index,int col,double u){
        int n=a.length/3-1;
        double p=a[3*max(index-1,0)+col],q=a[3*index+col],r=a[3*(index+1)+col],
            s=a[3*min(index+2,n)+col];
        return q+.5*u*(r-p+u*(2*p-5*q+4*r-s+u*(3*(q-r)+s-p)));
    }
    private static double lift(double t,int side,int arm,double u){
        double w=.037*t+arm*1.518+side*.691;
        return (.145*sin(w-3.1*u)+.048*cos(.119*t+u*9+side))*u;
    }
    static double[] limb(double t,int side,int arm,int k){
        double[] path=CURLS[arm];
        int density=k==2?3:k==1?2:1,n=path.length/3-1;
        double[] out=new double[(n*density+1)*4];
        for(int j=0;j<=n*density;j++){
            int i=min(j/density,n-1);
            double v=j/(double)density-i,u=(i+v)/n;
            double x=ease(path,i,0,v),y=ease(path,i,1,v);
            double bend=lift(t,side,arm,u);
            out[j*4]=(x+.393*bend)*side;
            out[j*4+1]=y+bend+(arm==3 && side<0?-.515*u:0);
            out[j*4+2]=OFFSET[arm]*(.387+u)+.096*u*sin(t*.058+side*1.87+4.1*u+arm)
                +(arm==3?.288*u:0);
            out[j*4+3]=max(0,ease(path,i,2,v));
        }
        return out;
    }
    static void body(FairPaint d,double t,int k){
        glow(d);
        d.push(0,0,0).yaw(.068*sin(.033*t)).lean(-.097+.049*sin(t*.053));
        for(int arm=0;arm<4;arm++)for(int side:new int[]{-1,1}){
            double[] path=limb(t,side,arm,k);
            stem(d,arm==0?0xf42120:RED,.93,k==0?5:k==1?7:10,path);
            cups(d,path,arm,side,k);
            if(arm==3){
                int ix=(path.length-4)*3/4;
                d.push(path[ix],path[ix+1]+.083,path[ix+2]+.071);
                if(side<0){
                    d.lean(.083+.039*sin(.069*t));
                    ladle(d,t,k);
                }else{
                    d.lean(.103-.034*cos(t*.049)).scale(1.021);
                    BambooWork.stack(d,2,true,t,k);
                }
                d.pop();
            }
        }
        d.push(0,.012*sin(.114*t),0);
        head(d,t,k);
        d.pop();d.pop();
    }
    private static void cups(FairPaint d,double[] path,int arm,int side,int k){
        if(k==0 && arm!=1 && arm!=2)return;
        int n=(path.length-4)/4;
        for(int j=1;j<n;j++){
            double u=(double)j/n;
            if(u<.218 || u>.91 || k==2 && j%2==1 || arm==3 && (k==0 || u>.68))continue;
            double r=path[4*j+3];
            double dx=path[4*j+4]-path[j*4-4],dy=path[j*4+5]-path[j*4-3];
            double h=hypot(dx,dy);
            double x=path[4*j]+side*r*.346*dy/h,y=path[4*j+1]-side*r*.346*dx/h;
            double z=path[4*j+2];
            double rad=min(.077,r*.525);
            d.push(x,y,z+r*.795).tip(1.35).scale(rad);
            int sides=k==2?8:6;
            turn(d,sides,HONEY,-.183,.947,.449,1,.649,.788);
            band(d,.649,.788,.652,.389,CANDLE,sides);
            band(d,.652,.389,.168,.041,COPPER,sides);
            d.pop();
            if(arm!=3 && k>0){
                d.push(x,y,z-r*.804).tip(-1.362).scale(rad);
                turn(d,5,GOLD,-.183,1,.45,.872,.48,.015);
                d.pop();
            }
        }
        if(k==2 && arm<3){
            for(int i=4;i<path.length-4;i+=12){
                double a=atan2(path[i+5]-path[i-3],path[i+4]-path[i-4]);
                d.push(path[i],path[i+1],path[i+2]).lean(a).lean(PI/2);
                d.scale(1,.974,.925);
                band(d,-.009,path[i+3]+.005,.009,path[i+3]+.005,SEAM,10);
                d.pop();
            }
        }
    }
    private static void head(FairPaint d,double t,int k){
        int n=k==0?10:k==1?16:24;
        d.push(0,0,0).scale(1,1,.899);
        turn(d,n,RED,PROFILE);
        band(d,-.573,0,-.548,.386,BERRY,n);
        if(k>0){
            for(int i=2;i<PROFILE.length-1;i+=2){
                double y=PROFILE[i],r=PROFILE[i+1]+.006;
                band(d,y-.011,r,y+.011,r,SEAM,n);
            }
            int ribs=k==2?12:8;
            for(int i=0;i<ribs;i++){
                d.push(0,0,0).yaw(2*PI*(i+.5)/ribs);
                for(int j=0;j<PROFILE.length-2;j+=2)
                    rod(d,SEAM,.014,0,PROFILE[j],PROFILE[j+1]+.003,0,PROFILE[j+2],PROFILE[j+3]+.003);
                d.pop();
            }
        }
        d.pop();
        // The two directions along the lane can each see a face.
        for(int face:new int[]{-1,1}){
            d.push(0,0,0).yaw(face<0?PI:0);
            double blink=1-.93*pow(.5+.5*cos(t*.061+.71),282);
            for(int s:new int[]{-1,1}){
                d.push(s*.387,-.052,.694).yaw(s*.447).scale(1,blink,1);
                d.box(0,0,.031,.213,.242,.107,INK);
                d.box(0,0,.033,.158,.304,.117,INK);
                if(k>0)d.box(.026,-.064,.11,.091,.071,.012,0x43142a);
                d.box(-.034,.063,.106,.074,.067,.032,SNOWCAP);
                d.pop();
                if(k>0){
                    d.push(.558*s,-.208,.536).yaw(.689*s);
                    d.box(0,0,0,.154,.059,.028,BLUSH);
                    d.pop();
                }
            }
            bend(d,BERRY,.034,-.129,-.168,.768,-.081,-.202,.762,0,-.214,.761,.081,-.202,.762,.129,-.168,.768);
            d.pop();
        }
        d.push(-.054,.594,.018).lean(-.108);
        turn(d,n,HONEY,0,.382,.173,.419,.222,.382);
        rim(d,.061,.434,.079,.026,GOLD,n);
        for(int i=0;i<6;i++){
            d.push(0,0,0).yaw(i*PI/3);
            oval(d,GOLD,0,.274,.318,.216,i==2?.229:.183,.169,k>0?8:5);
            d.pop();
        }
        turn(d,n,HONEY,.204,.365,.394,.336,.442,0);
        d.pop();
    }
    private static void ladle(FairPaint d,double t,int k){
        int n=k==0?8:15;
        d.push(.231,-.264,.199);
        turn(d,n,POT,-.076,0,-.061,.189,.052,.303,.246,.356);
        rim(d,.245,.375,.044,.019,GOLD,n);
        turn(d,n,DARK,.246,.337,.156,.283,.135,0);
        band(d,.185,.278,.185,0,0xd14b1e,n);
        if(k>0)for(int j=0;j<9;j++){
            d.push(0,0,0).yaw(2*PI*j/9);
            bend(d,GOLD,.022,-.091,.121,.311,0,.056,.307,.091,.121,.311);
            d.pop();
        }
        d.push(-.137,.169,.148).lean(.432+.037*sin(t*.058));
        d.box(0,.561,0,.076,1.131,.092,POT);
        turn(d,9,GOLD,.943,.085,1.087,.129,1.129,.047);
        d.pop();d.pop();
    }
}
