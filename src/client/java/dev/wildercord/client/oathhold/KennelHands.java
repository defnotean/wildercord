package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.RescueCrew;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A roll from Jo's bench is small enough for both the courier and
 * her dog. The same arms that offer it lift to wave her home. */
final class KennelHands {
    private KennelHands(){}
    private static final int FLOUR=0xffebcf,BOIL=0xbf1329,TAR=0x35223c,POOL=0x137373;
    static double bow(RescueCrew f,double t,double duty){
        double u=f.work(t);
        return duty*(switch(f.job()){
            case MARA->.157+.163*u;
            case JO->.137+.278*u;
            case LOAD,PAY->.076+.536*u;
            case DRAW,COUNT->-.031+.663*u;
        }-.107*f.call(t));
    }
    static Quaternionf spine(LampHands h,RescueCrew f){
        double t=h.t(),u=f.work(t);
        double twist=(f.bakery()?-1:1)*(.136-.293*u+.196*f.call(t));
        return new Quaternionf().rotationYXZ((float)(twist*h.work()+.107*h.speed()*sin(h.stride())),
            (float)(-.063-.93*h.bow()),(float)(.079*cos(t*.121+f.id())*h.work()));
    }
    static double gaze(LampHands h,RescueCrew f){
        double t=h.t();
        return h.work()*((f.counter()?.219:.296)+(f.counter()?.117:.246)*f.work(t)-.245*f.call(t));
    }
    static Vector3f hand(LampHands h,RescueCrew f,int s){
        double t=h.t(),u=f.work(t),v=f.call(t),w=h.work();
        double x=s*4.267,y=16.344+h.lift()+.203*h.breath(),z=-5.376;
        switch(f.job()){
            case JO->{x+=s*.612*w;y+=(1.72-u*.687)*w;z-=w*(1.35+2.331*u);}
            case MARA->{x-=s*w*(1.71+.396*u);y+=w*(1.633-1.751*s*u+v*2.43);z-=w*(1.868+s*.862*u);}
            case LOAD,PAY,DRAW,COUNT->{
                if(s<0){
                    x+=w*(1.472+.807*u-2.341*v);
                    y+=w*(.472-4.691*u+v*8.689);
                    z-=w*(1.518+3.133*u-v*1.343);
                }else{
                    x+=w*(.585+v*sin(t*.398)*1.414);
                    y+=w*(f.end()<0?1.269+1.693*u:2.847+1.847*v-3.973*u);
                    z+=w*(f.end()<0?1.178-1.656*u:-1.361-1.38*u);
                }
            }
        }
        return new Vector3f((float)x,(float)y,(float)z);
    }
    static void draw(FairPaint d,LampHands h,RescueCrew f,Vector3f a,Vector3f b,int k){
        double t=h.t(),u=f.work(t);
        int cloth=switch(f.job()){
            case MARA->BOIL;case JO->0x864121;case PAY->TAR;
            case DRAW->POOL;case COUNT->0x214473;case LOAD->0xd33824;
        };
        int trim=f.bakery()?FLOUR:f.counter()?GOLD:BOIL;
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        d.box(0,1.191,0,9.834,2.241,7.039,cloth);
        d.box(0,.226,0,10.036,.656,7.245,trim);
        if(f.counter() || f.job()==RescueCrew.Job.LOAD){
            d.box(0,3.074,-3.341,7.685,12.231,.779,cloth);
            d.box(0,-1.55,-3.822,7.75,.566,.223,trim);
            d.box(.128,1.716,-3.918,4.245,2.86,.432,OXIDE);
            if(k>0)for(int j=-1;j<=1;j++)
                d.box(j*1.267,3.15,-3.855,.319,2.471+.959*sin(j+f.id()),.397,trim);
        }else{
            beam(d,cloth,2.273,.747,-3.833,10.847,-3.791,4.263,1.013,-3.962);
            d.box(4.26,1.31,.106,3.679,3.367,6.622,TAR);
            d.box(4.467,1.958,-.23,4.052,1.237,6.783,cloth);
            d.box(4.467,1.563,-3.863,1.443,1.41,.538,GOLD);
        }
        for(int s:SIDE){
            d.box(s*4.387,10.361,.1,3.172,2.469,6.89,cloth);
            d.box(s*4.387,9.684,.1,3.266,.542,6.971,trim);
        }
        d.push(0,7.261,-4.014);
        d.box(0,0,0,.684,2.827,.288,HONEY);
        d.box(0,0,0,2.864,.661,.289,HONEY);
        d.box(0,0,-.16,1.592,1.593,.285,GOLD);
        d.pop();d.pop();
        if(k>0)cap(d,h,f,cloth,trim);
        if(f.job()==RescueCrew.Job.JO){
            rod(d,OXIDE,.837,a.x-2,a.y,a.z,b.x+2,b.y,b.z);
            d.push((a.x+b.x)*.5,(a.y+b.y)*.5-.241,(a.z+b.z)*.5);
            d.box(0,0,0,6.471,2.378,2.42,0xdb904c);
            if(k>0)d.box(.119,-.347,0,4.221,2.049,2.569,FLOUR);
            d.pop();
        }else if(f.job()==RescueCrew.Job.MARA){
            stem(d,BOIL,1,7,a.x,a.y,a.z-.379,.447,0,min(a.y,b.y)-4.374,-9.345,.48,b.x,b.y,b.z-.475,.465);
            d.box(b.x,b.y,b.z-1.567,2.275,2.475,2.616,BRASS);
            d.box(b.x,b.y-.736,b.z-1.567,2.579,.636,2.822,GOLD);
        }else{
            double q=f.local(t);
            double load=f.end()<0?1-span(q,.069,.103,.812,.892):span(q,.475,.519,.698,.759);
            if(load>.01){
                d.push(a.x,a.y-.28,a.z-1.199).scale(load);
                if(f.bakery())BasketRope.bun(d,0,0,0,2.431,k);
                else{
                    d.box(0,0,0,6.269,.947,.963,BOIL);
                    for(int s:SIDE){
                        d.box(s*3,-1.388,0,.911,3.419,.922,BOIL);
                        d.box(s*3,-3.196,0,1.517,1.584,1.497,GOLD);
                    }
                }
                d.pop();
            }
            d.push(b.x,b.y,b.z-.977).lean(.071+.161*u);
            switch(f.job()){
                case PAY->{
                    d.box(0,0,0,.674,6.877,.694,TAR);
                    d.box(1.539,2.31,0,3.294,2.162,.316,BOIL);
                    d.box(1.527,2.336,-.207,1.042,2.177,.213,FLOUR);
                }
                case LOAD->{
                    d.box(0,.422,0,5.362,.471,4.1,TAR);
                    BasketRope.bun(d,0,1.947,0,2.022,k);
                }
                case DRAW->{
                    d.box(0,0,0,1.868,1.689,2.896,GOLD);
                    d.box(0,.764,-.287,1.53,.24,.977,TAR);
                }
                case COUNT->{
                    d.box(0,.186,0,4.585,5.921,.614,TAR);
                    for(int i=0;i<4;i++)d.box(-.812+i*.596,.496,-.411,.266,2.736,.16,FLOUR);
                    beam(d,FLOUR,.224,.119,-1.331,.112,-.471,1.361,1.311,-.471);
                }
                default->{}
            }
            d.pop();
        }
    }
    private static void cap(FairPaint d,LampHands h,RescueCrew f,int cloth,int trim){
        var head=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(head.x,11.4+h.lift()+head.y,head.z).rotate(h.gaze());
        switch(f.job()){
            case JO->{
                d.box(0,7.091,.172,11.015,3.164,10.941,FLOUR);
                d.box(0,9.061,0,12.045,2.111,11.733,0xfffcee);
                for(int i=-1;i<2;i++)d.box(i*3.96,10.117,.746,4.227,2.998-abs(i)*.694,9.481,FLOUR);
            }
            case MARA,LOAD->{
                d.box(0,6.231,.12,11.215,1.473,10.947,trim);
                d.box(0,7.318,.46,10.359,1.75,10.807,cloth);
                d.box(0,8.192,.542,8.725,1.23,9.056,cloth);
                d.push(-4.18,6.87,2.085).lean(-.217);
                d.box(0,-2,2.161,2.486,7.064,3.689,cloth);
                d.box(0,-5,2.161,2.589,1.009,3.732,trim);d.pop();
            }
            default->{
                d.box(0,6.986,.427,11.31,2.743,11.113,cloth);
                d.box(0,6.073,.317,11.404,.559,11.34,trim);
                d.box(0,6.881,-5.305,1.881,1.391,.679,GOLD);
                if(f.end()>0)d.box(0,5.976,-5.807,10.473,.536,4.119,cloth);
            }
        }
        d.pop();
    }
}
