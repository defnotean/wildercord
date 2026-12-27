package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SwanLine;
import dev.wildercord.world.sites.oathhold.CrossingBook;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.SwanCoach.*;

/** Cast-iron rosettes, ribbon arches and clocks. The main load
 * bearing ribs, stairs and lights live in the world plan. */
final class SwanIron {
    private SwanIron(){}
    static void wheel(FairPaint d,double r,int ray,boolean near,int backing){
        d.push(0,0,0).scale(r);
        int n=near?16:10;
        d.push(0,0,0).tip(PI*.5);
        turn(d,n,backing,0,.988,.171,.913,.171,0);
        rim(d,.166,1.011,.157,.077,SILK,n);
        if(near)rim(d,.243,.898,.069,.04,GOLD,n);
        d.pop();
        for(int i=0;i<ray;i++){
            d.push(0,0,.208).lean(i*2*PI/ray);
            d.box(0,.463,0,.144,.67,.157,SNOW);
            d.box(0,.491,.071,.223,.335,.079,SILK);
            if(near){
                d.box(0,.426,.123,.082,.493,.044,0xe5bb75);
                d.box(0,.826,0,.103,.137,.113,SILK);
            }
            d.pop();
        }
        d.push(0,0,.317).tip(PI*.5);
        turn(d,8,GOLD,0,.232,.064,.192,.169,0);
        d.pop();
        d.pop();
    }
    static void curl(FairPaint d,double x,double y,double z,int sign,double factor,boolean fine){
        int n=fine?12:6;
        double u=x+factor*.868*sign,v=y;
        for(int j=1;j<=n;j++){
            double q=j/(double)n,a=q*PI*2.364,r=(.869-.758*q)*factor;
            double m=x+cos(a)*sign*r,h=y+sin(a)*r;
            beam(d,j==n?GOLD:SILK,.124*factor,.16*factor,u,v,z,m,h,z);
            u=m;v=h;
        }
        if(fine)d.box(u,v,z,.203*factor,.209*factor,.203*factor,GOLD);
    }
    static void rib(FairPaint d,boolean close,double face,boolean dark){
        for(int s:SIDE){
            double x=0,y=27.018;
            int n=close?12:7;
            for(int i=1;i<=n;i++){
                double a=i*1.425/n,u=8.718*sin(a)*s,v=21.08+5.937*cos(a);
                beam(d,DARKSEA,.968,.658,x,y,0,u,v,0);
                beam(d,JADE,1.15,.344,x,y,0,u,v,0);
                beam(d,PALE,1.201,.078,x,y+.153,0,u,v+.153,0);
                if(close){
                    beam(d,GOLD,1.069,.097,x,y-.285,0,u,v-.285,0);
                    beam(d,SILK,.18,.321,x,y+.482,.733*face,u,v+.482,.733*face);
                }
                x=u;y=v;
            }
            double z=.914*face;
            d.push(5.348*s,27.481,z).yaw(face<0?PI:0);
            wheel(d,1.017,6,close,JADE);
            d.pop();
            bend(d,SILK,.23,.97*s,29.909,z,4.22*s,29.766,z,6.91*s,29.686,z,8.726*s,29.076,z);
            bend(d,SILK,.22,4.734*s,26.441,z,7.136*s,26.828,z,8.448*s,28.941,z);
            if(close){
                curl(d,3.096*s,28.456,z,s,1.364,true);
                curl(d,6.892*s,28.406,z,-s,1.054,true);
                curl(d,7.355*s,25.999,z,-s,1.087,true);
                bend(d,SILK,.171,3.25*s,27.506,z,1.822*s,28.416,z,1.424*s,29.094,z);
                d.box(9*s,22.51,0,3.176,.169,1.343,GOLD);
                d.box(9*s,21.927,0,1.861,.234,1.184,SILK);
                for(int k:SIDE)d.box(s*9+k*.407,17.966,face*.47,.124,7.689,.128,PALE);
                d.push(9*s,22.45,.831*face).yaw(face<0?PI:0);
                sun(d,.744,7);
                d.pop();
            }
        }
        d.push(0,28.882,.879*face).yaw(face<0?PI:0);
        wheel(d,1.929,8,close,0x0b756b);
        d.pop();
        if(close){
            d.box(0,26.999,0,.673,.588,1.317,GOLD);
            if(dark)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            for(int j=0;j<7;j++)d.box(0,26.711-j*.154,0,.721-j*.086,.158,.715-j*.084,j%2==0?GOLD:CANDLE);
            d.stallLight(dark);
        }
    }
    static void clock(FairPaint d,double time,int wait,int colour,boolean fine){
        d.push(0,0,0).tip(PI*.5);
        int n=fine?18:10;
        turn(d,n,OXIDE,-.319,.977,.193,1.088);
        turn(d,n,SILK,.189,.999,.189,0);
        rim(d,.165,1.122,.213,.096,GOLD,n);
        d.pop();
        for(int j=0;j<12;j++){
            d.push(0,0,.254).lean(2*PI*j/12);
            d.box(0,.797,0,.073,j%3==0?.279:.17,.055,INK);
            d.pop();
        }
        d.push(0,0,.297).lean(-time*PI/500+.047);
        d.box(0,.278,0,.063,.911,.065,DARKSEA);
        d.pop();
        d.push(0,0,.364).lean(-time*PI/6000+PI);
        d.box(0,.206,0,.099,.581,.071,OXIDE);
        d.pop();
        d.box(0,0,.427,.158,.157,.128,GOLD);
        d.box(0,-1.147,-.174,.709,.186,.777,colour);
        d.box(0,-1.387,.179,.691,.227,.313,wait>0?0xbb4933:0x7bfa8e);
    }
    static void booth(FairPaint d,double time,int at,int wait,boolean fine){
        int shade=at<6?JADE:0xb83b35;
        d.box(0,4.931,1.517,5.594,.148,1.047,DARKSEA);
        for(int k=-4;k<=4;k++){
            int c=k%2==0?shade:SILK;
            d.push(k*.589,4.812,1.6).tip(.248);
            d.box(0,0,0,.59,.117,1.251,c);
            d.pop();
            d.box(k*.589,4.463,2.201,.59,.448,.106,c);
            d.box(k*.589,4.202,2.201,.466,.104,.102,c);
            d.box(k*.589,4.399,2.256,.591,.067,.044,GOLD);
        }
        d.push(0,6.405,1.207);
        clock(d,time,wait,shade,fine);
        d.pop();
        for(int s:SIDE){
            beam(d,COPPER,.127,.143,s*1.972,4.174,1.386,s*1.102,6.021,1.308);
            d.box(s*1.982,3.166,1.511,.148,2.41,.173,GOLD);
            if(fine)curl(d,s*1.579,5.837,1.587,s,.564,true);
        }
        d.box(0,1.959,1.447,3.684,.128,.436,GOLD);
        d.box(.173,2.124,1.258,.567,.193,.444,SILK);
        if(fine){
            for(int j=0;j<5;j++)d.box(.09+j*.059,2.237,.993+j*.072,.446,.012,.055,shade);
            for(int s:SIDE){
                d.box(.994*s,2.088,1.129,.31,.169,.27,COPPER);
                d.box(.994*s,2.271,1.129,.115,.184,.115,OXIDE);
                d.box(.994*s,2.394,1.129,.267,.111,.254,GOLD);
            }
        }
    }

    static void upper(FairPaint d,int at,int wait,double time,boolean fine){
        int s=stop(at).stairs()*-side(at),shade=at<6?JADE:0xb73e37;
        for(int k:SIDE){
            d.box(-2.439,12.144,k*4,.121,1.517,.226,GOLD);
            d.box(1.579,6.866,k*4,.189,7.407,.281,GOLD);
            d.box(.117,10.781,k*4,4.673,.153,1.281,SILK);
            rod(d,SILK,.286,1.526,9.164,k*4,1.549,12.904,k);

        }
        d.push(0,0,0).yaw(PI/2);
        if(fine)for(int k:SIDE)curl(d,k*3.266,11.838,1.72,k,1.08,true);
        d.box(0,13.711,1.5,11.166,.24,.25,GOLD);
        d.box(0,14.898,1.531,11.214,.193,.234,SILK);
        d.box(0,19.354,1.616,11.327,.222,.363,GOLD);
        for(int j=-5;j<=5;j++){
            int c=j%2==0?shade:SILK;
            d.box(j,19.043,1.73,.967,.442,.099,c);
            d.box(j,18.801,1.73,.72,.157,.092,c);
            d.box(j,18.938,1.798,.987,.06,.044,GOLD);
        }
        d.push(0,13.85,1.711).scale(.56);
        wheel(d,1.462,6,fine,shade);
        d.pop();
        for(int j=-2;j<=2;j++)
            d.box(j*1.84,12.826,1.573,.884,.164,.196,wait==0 || wait<(3+j)*78?CANDLE:DARKSEA);
        d.pop();
        for(int k:SIDE){
            double u=k<0?-1.92:.881;
            beam(d,OXIDE,.24,.212,u,15.996,s*5.9,u,2.565,s*19.327);
            beam(d,GOLD,.152,.162,u,16.107,s*5.9,u,2.676,s*19.327);
            beam(d,DARKSEA,.268,.364,u,12.917,s*5.9,u,.434,s*18.427);
        }
        if(fine){
            d.push(-1.842,17.821,0).yaw(PI/2).scale(.72);
            clock(d,time,wait,shade,true);
            d.pop();
        }
    }
    static void lamp(FairPaint d,double time,boolean dark){
        d.box(0,6.008,1.061,.128,.172,2.705,INK);
        bend(d,INK,.118,0,4.994,.18,0,5.384,1.147,0,5.959,1.909);
        d.push(0,0,0).yaw(PI/2);
        curl(d,-.758,5.457,0,1,.629,true);
        d.pop();
        d.box(0,5.577,2.133,.075,.871,.075,STEEL);
        d.push(0,5.244,2.133).tip(.062*sin(.052*time));
        turn(d,9,GOLD,-.778,.489,-.673,.451,-.434,.283,-.134,.248,-.078,.095,0,.026);
        rim(d,-.744,.461,.083,.049,CANDLE,9);
        if(dark)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        d.box(0,-.83,0,.204,.244,.19,CANDLE);
        d.stallLight(dark);
        d.pop();
    }
    static void anchor(FairPaint d,int color,double r){
        d.push(0,0,0).scale(r);
        d.push(0,.628,0).tip(PI/2);
        turn(d,9,color,0,.237,.11,.231,.11,.137,0,.131);
        d.pop();
        d.box(0,-.094,.04,.138,1.249,.157,color);
        d.box(0,.267,.039,.892,.128,.145,color);
        for(int s:SIDE){
            bend(d,color,.133,0,-.741,.04,.379*s,-.616,.04,.61*s,-.196,.04);
            rod(d,color,.117,s*.615,-.19,.04,s*.402,-.323,.04);
        }
        d.pop();
    }
}
