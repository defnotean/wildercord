package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Heraldic guardians above the north and south gates. White hawks
 * carry the sun, night herons the moon. All feathers, chains, joints
 * and raised metalwork are drawn in the same space as the masonry. */
final class GoldenBirds {
    private GoldenBirds(){}
    private static final int PEARL=0xfff9eb,PARCHMENT=0xf7dbba,SHADE=0xbc9684,
        BLUSH=0xe9b984,MIDNIGHT=0x1a254e,PALE=0xcadaf6,BLUE=0x6985ad,MILK=0xefefff;
    private static final int[] BOTH={-1,1};

    static void draw(FairPaint d,boolean day,double t,boolean fine,boolean night){
        for(int s:BOTH){
            bird(d,s,day,fine);
            for(int f:BOTH){
                d.push(0,0,0).yaw(f<0?PI:0);
                // From beak to ring on each side of the boss.
                double h=day?21.83:21.32;
                bend(d,OXIDE,.186,2.765*s,h,.62,2.626*s,20.49,1.089,2.518*s,19.44,1.718,2.29*s,18.09,2.072);
                for(int j=0;j<6;j++){
                    double u=j/5.;
                    d.push(s*(2.742-.46*u),h+(18.09-h)*u,.62+u*1.574).yaw(j%2==0?.633:-.921);
                    d.box(0,0,0,.233,.441,.187,GOLD);
                    d.box(0,.144,.13,.182,.068,.075,CANDLE);
                    d.pop();
                }
                d.push(7*s,8.06,2.551);
                int flag=day?TwoColours.RED:TwoColours.BLUE;
                d.box(0,-.08,0,2.497,5.921,.139,flag);
                for(int sign:BOTH){
                    d.box(sign*1.155,-.091,.097,.096,5.96,.076,GOLD);
                    d.box(sign*1.033,-2.74,.115,.157,.211,.092,CANDLE);
                }
                for(int j=-4;j<=4;j++){
                    double y=-3.055-.75*(1-abs(j)/4.);
                    d.box(j*.272,y*.5,.019,.28,-y,.118,flag);
                    d.box(j*.272,y,.083,.277,.164,.16,GOLD);
                }
                if(fine)TwoColours.laurel(d,0,-.586,.189,1.075);
                d.pop();
                d.pop();
            }
        }
        bend(d,GOLD,.114,-2.73,21.4+(day?.43:0),0,-1.59,20.923,0,0,20.578,0,1.59,20.923,0,2.73,21.4+(day?.43:0),0);
        for(int j=-5;j<=5;j++)d.box(j*.46,20.54+.044*j*j,.03,.188,.235,.221,j%2==0?CANDLE:COPPER);
        seal(d,day,t,fine,night);
    }

    private static void bird(FairPaint d,int s,boolean sun,boolean fine){
        int light=sun?PEARL:MILK,shadow=sun?SHADE:BLUE,plume=sun?PARCHMENT:PALE;
        // Long forked train set behind the wing. The darker rear
        // feathers project a little beyond the breast at street level.
        for(int k=0;k<6;k++){
            double a=8.02+k*.171;
            double b=9.74+k*.871;
            double y=9.49+k*.651+(sun?0:-1.203);
            for(int f:BOTH)feather(d,s,f,a,17.96,b,y,.89,.911-.06*k,shadow,plume,light,fine);
        }
        d.push(7.88*s,17.704,0).lean(-s*.367);
        oval(d,plume,0,0,0,1.962,3.402,1.883,12);
        d.pop();
        for(int f:BOTH){
            for(int row=0;row<3;row++)for(int k=0;k<3;k++){
                d.push((6.879+.773*k+.194*row)*s,16.312+row*.97+.06*k,(1.283+.221*row)*f)
                    .lean(s*(.208-.256*k));
                d.box(0,0,0,.832,1.673,.718,light);
                d.box(.033*s,-.72,0,.624,.438,.532,plume);
                d.pop();
            }
            for(int toe=-1;toe<=1;toe++){
                double at=s*(7.139+.574*toe);
                bend(d,GOLD,.314,at,15.684,f*1.086,at,15.24,f*2.098,at-.091*s,14.96,f*2.591,at-.146*s,14.567,f*2.72);
                d.box(at-.145*s,14.492,f*2.726,.154,.226,.226,OXIDE);
            }
        }
        wing(d,s,sun,fine,light,plume,shadow);
        head(d,s,sun,light,plume,shadow);
    }

    private static void wing(FairPaint d,int s,boolean sun,boolean fine,int light,int plume,int shadow){
        // Tuck the top edge against the breast. The long shafts open
        // into a fan of stepped primaries above the roof.
        double rise=sun?0:1.498;
        for(int f:BOTH){
            for(int j=0;j<9;j++){
                double end=18.42-.08*j-.096*j*j;
                double y=24.644+rise-1.488*j;
                feather(d,s,f,8.59+.37*(8-j),18.029+.423*(8-j),end,y,
                    .832+.037*j,1.277-.032*j,shadow,plume,light,fine);
            }
            for(int j=0;j<7;j++){
                double high=22.622+rise-1.026*j;
                double tip=15.968-.466*j-.031*j*j;
                feather(d,s,f,8.413+.207*(6-j),18.074+.283*(6-j),tip,high,
                    1.438+.042*j,1.07,shadow,plume,light,fine);
                d.box(s*(tip-.58),high-.125,f*1.639,.472,.371,.438,sun?GOLD:0x72c6e1);
            }
            for(int j=0;j<5;j++){
                double high=22.294+rise-.893*j;
                double tip=13.337-.691*j;
                feather(d,s,f,8.171,17.768,tip,high,1.806+.023*j,.861,shadow,plume,light,fine);
            }
            bend(d,light,.557,8.163*s,18.542,1.47*f,10.979*s,21.022,1.471*f,
                13.08*s,21.785+rise*.42,1.216*f,16.414*s,23.224+rise*.767,1.106*f,18.46*s,24.747+rise,.755*f);
        }
    }
    private static void feather(FairPaint d,int s,int f,double x,double y,double xx,double yy,
            double z,double width,int shadow,int plume,int light,boolean fine){
        double len=hypot(xx-x,yy-y);
        d.push(x*s,y,f*z).lean(atan2(yy-y,(xx-x)*s));
        d.box(.47*len,0,0,.94*len,width,.473,shadow);
        d.box(.447*len,.087*s*width,f*.187,.887*len,width*.88,.367,plume);
        d.box(.517*len,.141*s*width,f*.393,.776*len,width*.686,.141,light);
        d.box(.938*len,.086*s*width,f*.163,.211*len,.552*width,.379,light);
        d.box(1.034*len,.124*s*width,f*.208,.186*len,.232*width,.274,plume);
        if(fine)d.box(.603*len,-.104*s*width,f*.506,.558*len,width*.099,.113,0xe3bd81);
        d.pop();
    }

    private static void head(FairPaint d,int s,boolean sun,int light,int plum,int shade){
        double x=sun?4.93:5.904,y=sun?21.941:21.534;
        // The heron has a white throat and a black mask. The hawk has
        // a brow crest and a hook at the end of the bill.
        bend(d,plum,sun?1.828:1.534,7.027*s,17.34,0,6.903*s,19.846,0,(x+.259)*s,y-.307,0);
        for(int f:BOTH){
            for(int i=0;i<4;i++){
                double q=i/4.;
                double w=7.861-q*(7.394-x);
                double ht=18.863+(y-18.89)*q;
                d.push(w*s,ht,f*(sun?1.099:.797)).lean(.693*s);
                d.box(0,0,0,sun?2.31:1.762,1.183,.541,i%2==0?light:plum);
                d.box(.213*s,-.563,f*.079,1.987,.473,.437,plum);
                d.pop();
            }
        }
        bend(d,light,.751,5.875*s,17.826,0,5.581*s,19.447,0,(x-.75)*s,y-.109,0);
        d.push(s*x,y,0);
        oval(d,light,0,0,0,1.684,1.418,1.519,14);
        for(int f:BOTH){
            d.push(-.406*s,.186,1.392*f).lean(s*.228);
            d.box(0,0,0,sun?1.267:2.412,.537,.283,sun?shade:MIDNIGHT);
            d.box(-.196*s,.034,.185*f,.514,.492,.182,GOLD);
            d.box(-.182*s,.031,.304*f,.31,.341,.115,STEEL);
            d.box(-.267*s,.134,.37*f,.107,.12,.062,PEARL);
            d.box(0,.424,.165*f,1.864,.266,.364,light);
            d.pop();
        }
        if(sun){
            bend(d,OXIDE,.631,-1.038*s,-.212,0,-1.977*s,-.291,0,-2.376*s,-.648,0);
            bend(d,GOLD,.671,-1.073*s,.048,0,-1.998*s,-.103,0,-2.374*s,-.375,0);
            d.box(-2.442*s,-.692,0,.396,.738,.414,GOLD);
            d.box(-1.396*s,.21,0,.193,.226,.774,OXIDE);
        }else{
            for(int k=0;k<7;k++){
                double b=.751-.093*k;
                d.box(-(1.032+.437*k)*s,-k*.055-.125,0,.617,b,b*1.218,k>4?OXIDE:GOLD);
                d.box(-(1.032+.437*k)*s,-k*.055-.236,0,.604,b*.147,b*1.284,OXIDE);
            }
            d.box(.01,1.21,0,1.441,.499,1.746,0xd73431);
        }
        for(int k=0;k<4;k++){
            double tip=3.185+.552*k,top=3.131-k*.539;
            bend(d,k%2==0?light:plum,.347,.31*s,1,0,1.433*s,top*.59+.53,.157*k,
                2.437*s,top*.916,.171*k,tip*s,top,.183*k);
            rod(d,sun?GOLD:BLUE,.204,tip*s,top,k*.183,(tip+.584)*s,top-.062*k+.215,k*.183);
        }
        d.pop();
    }

    private static void seal(FairPaint d,boolean day,double t,boolean fine,boolean night){
        int cloth=day?TwoColours.RED:TwoColours.BLUE;
        d.push(0,15.989,0).lean(.017*sin(t*.039));
        d.push(0,0,0).tip(PI*.5);
        turn(d,32,OXIDE,-1.692,0,-1.692,3.263,1.692,3.263,1.692,0);
        d.pop();
        for(int f:BOTH){
            d.push(0,0,0).yaw(f<0?PI:0);
            d.push(0,0,1.687).tip(PI*.5);
            turn(d,36,cloth,0,3.283,.161,3.174,.316,2.731,.422,1.48,.462,0);
            rim(d,.042,3.373,.585,.088,GOLD,36);
            rim(d,.225,3.019,.165,.062,CANDLE,36);
            d.pop();
            for(int j=0;j<16;j++){
                d.push(0,0,0).lean(PI*j/8);
                d.box(0,3.278,1.952,.368,.39,.298,OXIDE);
                d.box(0,3.26,2.079,.312,.351,.266,j%2==1?GOLD:CANDLE);
                if(fine)d.box(0,2.72,2.044,.129,.129,.131,GOLD);
                d.pop();
            }
            d.push(0,0,2.182);
            if(night)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            if(day)sun(d,2.299,24);
            else{
                for(int i=0;i<=27;i++){
                    double a=PI*(.116+1.276*i/27);
                    double w=.115+.897*sin(i*PI/27);
                    d.push(-sin(a)*1.516,cos(a)*1.776,0).lean(a);
                    d.box(0,0,0,.567,w,.228,GOLD);
                    d.box(0,-.29*w,.14,.536,w*.314,.106,MILK);
                    d.pop();
                }
                d.push(.725,.431,.141).lean(.221);
                sun(d,.818,8);
                d.pop();
            }
            d.stallLight(night);
            d.pop();
            d.pop();
        }
        for(int s:BOTH)for(int j=0;j<2;j++){
            double x=2.007+.776*j;
            tassel(d,cloth,x*s,-sqrt(11-x*x),0,2.873-.5*j,.066*sin(t*.084+j*.72));
        }
        d.pop();
    }
}
