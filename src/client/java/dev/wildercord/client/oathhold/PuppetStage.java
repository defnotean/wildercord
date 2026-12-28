package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.PennyPlayer;
import static dev.wildercord.client.oathhold.ClockworkCast.*;

/** A two-sided lacquer theatre. The rolling stock, crank and figures
 * have separate pivots. The shutters show the ending actually chosen
 * by this viewer, including when two friends stand at the same cart. */
final class PuppetStage {
    private PuppetStage(){}
    private static final int WOOD=0x552130,INLAY=0x220e24,LAC=0x9b321b,CREAM=0xffdfad;
    private static final int[] BOTH={-1,1};

    static void play(FairPaint d,PennyPlayer f,double t,int ending,int k,int light){
        int n=f.play(),wash=lacquer(n),fringe=lining(n);
        double w=f.show(t),travel=f.travel(t),u=f.roll(t);
        d.box(0,.584,0,2.385,.148,1.146,WOOD);
        for(int i:BOTH){
            double x=.804*i;
            d.push(x,.359,0).tip(PI*.5);
            turn(d,6,INLAY,-.742,.073,.742,.073);
            d.pop();
            for(int side:BOTH){
                d.push(x,.359,.677*side).lean(u/.357);
                wheel(d,wash,k);
                d.pop();
            }
        }
        d.push(0,.023*abs(travel)*sin(u*4),0);
        d.box(0,.926,0,2.242,.64,1.089,wash);
        d.box(0,1.246,0,2.459,.113,1.331,WOOD);
        d.box(0,1.328,0,2.385,.061,1.297,HONEY);
        d.box(0,1.371,0,2.46,.057,1.337,INLAY);
        d.box(0,.687,0,2.438,.063,1.313,GOLD);
        for(int side:BOTH){
            d.push(0,.951,side*.553).yaw(side<0?PI:0);
            d.box(0,0,0,1.637,.507,.021,INLAY);
            d.box(0,0,.026,1.569,.426,.021,tone(wash,138));
            for(int s:BOTH){
                d.box(.981*s,0,.015,.087,.537,.083,BRASS);
                d.push(.999*s,.023,.074).lean(PI*.25);
                d.box(0,0,0,.151,.151,.071,fringe);
                d.pop();
                d.box(0,.212*s,.064,1.571,.024,.046,GOLD);
            }
            d.push(0,0,.081);
            glow(d);
            chapter(d,n,ending,t,k);
            d.lit(light);
            d.pop();
            d.pop();
        }
        // A four-post case, open on the long sides. Light silk and
        // the lamp tassels move with the acceleration of the cart.
        for(int s:BOTH){
            for(int a:BOTH){
                double x=1.102*s,z=.525*a;
                d.box(x,2.367,z,.097,2.219,.092,WOOD);
                d.box(x,2.108,z,.113,.548,.115,wash);
                if(k>0)for(double y:new double[]{1.479,1.838,2.411,3.186})
                    d.box(x,y,z,.125,.084,.124,GOLD);
                rod(d,BRASS,.066,x,3.033,z,x*.641,3.47,z);
                d.push(x*.881,3.105,z).lean(-.176*travel+.065*sin(.161*t+s));
                glow(d);
                lamp(d,0,-.122,0,.138);
                d.lit(light);
                if(k>0)tassel(d,fringe,0,-.272,0,.232,.073*sin(t*.151+a));
                d.pop();
            }
            d.box(0,3.468,s*.519,2.427,.101,.121,BRASS);
            d.box(1.101*s,3.469,0,.124,.119,1.127,BRASS);
            if(n!=0 && n!=2 && n!=4 && n!=5)for(int j=-3;j<=3;j++){
                double h=j%2==0?.119:.192;
                d.push(j*.268,3.559,s*.603).tip(s*(.061+.122*sin(t*.163+j)));
                d.box(0,-h*.5,0,.263,h,.033,j%2==0?fringe:wash);
                if(k>0)d.box(0,-h,.008*s,.249,.024,.052,GOLD);
                d.pop();
            }
        }
        canopy(d,n,wash,fringe,k,t);
        // A turntable below the feet. A full revolution in two
        // movements, with a pause for each side of the street.
        turn(d,12,wash,1.39,.568,1.5,.574,1.522,0);
        rim(d,1.472,.593,.036,.014,BRASS,12);
        double b=f.moment(t),turn=span(b,217,318,657,758)*PI;
        double size=switch(n){case 1->.948;case 2,5->1.077;case 3->.916;default->1;};
        d.push(0,1.523,0).yaw(turn-.164+.191*sin(t*.099)+.48*w).scale(size);
        glow(d);
        act(d,n,t,k);
        d.lit(light);
        d.pop();
        d.pop();
    }

    /** One cut for each of the eight plays. The high parts all pass
     * below the same four-block gauge at the edge of the stalls. */
    private static void canopy(FairPaint d,int n,int wash,int trim,int k,double t){
        switch(n){
            case 0,2->{
                boolean net=n==2;
                for(int s:BOTH)for(int i=-4;i<=4;i++){
                    double x=.284*i,h=3.519+.193*pow(i*.25,2);
                    rod(d,net?0xbb83ff:CORAL,.099,x,h,.648*s,x,3.762,0);
                    if(k>0 && !net && i%2==0)
                        buds(d,i%4==0?CORAL:SILK,x,h-.041,.685*s,.157);
                    if(net && i%2==0){
                        rod(d,HONEY,.021,0,3.85,0,x,h,.684*s);
                        for(int j=1;j<=3;j++){
                            double a=.31*j;
                            rod(d,SILK,.022,x*a,3.826-(3.83-h)*a,.688*s*a,
                                .284*(i>0?i-2:i+2)*a,3.742-.218*a,.655*s*a);
                        }
                    }
                }
                if(net)for(int s:BOTH){
                    rod(d,GOLD,.043,-1.15,3.724,s*.65,0,3.849,0);
                    rod(d,GOLD,.043,1.15,3.724,s*.65,0,3.849,0);
                }else{
                    d.box(0,3.633,0,2.337,.101,1.122,wash);
                    if(k>0)for(int s:BOTH)for(int q:BOTH)
                        buds(d,SNOWCAP,s*1.122,3.285,.669*q,.116);
                }
            }
            case 1,7->{
                boolean slate=n==7;
                for(int a=-4;a<=4;a++){
                    int j=abs(a);
                    double h=slate?3.862-.096*j:3.738-.131*j+.0178*j*j;
                    double l=slate?2.178+.078*j:2.113+.104*j;
                    d.box(0,h,.171*a,l,.101,.188,j==0?GOLD:slate?0x387657:STEEL);
                    if(k>0)for(int x=-3;x<=3;x++)
                        d.box(.343*x,h+.05,.171*a,.026,.044,.186,slate?0x76ada1:GOLD);
                    if(j==4)d.box(0,h-.047,.176*a,l,.053,.148,GOLD);
                }
                for(int s:BOTH)for(int v:BOTH){
                    if(slate){
                        d.push(s*.967,3.684,.536*v);
                        turn(d,6,0x22493e,-.192,.137,.123,.089,.264,0);
                        d.pop();
                    }else{
                        stem(d,GOLD,1,6,s*.719,3.5,.705*v,.044,s*1.283,3.534,.705*v,.041,
                            s*1.434,3.656,.705*v,.009);
                        lamp(d,s*1.213,3.344,.69*v,.111);
                    }
                }
            }
            case 3->{
                for(int s:BOTH){
                    d.push(0,3.477,.568*s);
                    for(int m=-3;m<=3;m++){
                        int j=abs(m);
                        d.box(m*.331,.021*j,-.49*s,.341,.092,1.091,j%2==0?wash:0x541226);
                        if(k>0)d.box(m*.329,.046+.024*j,.054*s,.281,.048,.109,GOLD);
                    }
                    for(int i:BOTH){
                        stem(d,BRASS,.7,6,0,.11,0,.046,.517*i,.179,0,.052,.927*i,.223,0,.034,
                            1.217*i,.427,0,.013);
                        stem(d,HONEY,1,6,.566*i,.18,0,.044,.71*i,.407,0,.009);
                    }
                    d.push(0,.191,0).lean(PI*.25);
                    d.box(0,0,0,.254,.254,.216,HONEY);
                    d.box(0,0,.123*s,.145,.145,.057,FIRE);
                    d.pop();d.pop();
                }
            }
            case 4->{
                for(int i=-4;i<=4;i++){
                    double h=3.774-.021*i*i;
                    d.box(0,h,.168*i,2.33,.114,.183,i%2==0?SKY:trim);
                }
                for(int i:BOTH)for(int j=-5;j<=5;j++){
                    d.push(j*.217,3.471,i*.672);
                    turn(d,5,j%2==0?SNOWCAP:JADE,-.109-.073*(2+j%3),0,.012,.089);
                    d.pop();
                }
            }
            case 5->{
                for(int i=-5;i<=5;i++){
                    int dye=i%2==0?wash:CREAM;
                    for(int s:BOTH){
                        beam(d,dye,.238,.078,.226*i,3.887,0,.226*i,3.488,.711*s);
                        d.push(.226*i,3.499,.684*s).tip(.091*sin(.186*t+i));
                        oval(d,dye,0,-.035,0,.128,.122,.057,6);
                        d.pop();
                    }
                }
            }
            default->{
                for(int j=-5;j<=5;j++){
                    double h=3.549+j*j*.011;
                    d.box(j*.229,h,0,.25,.117,1.262,j%2==0?wash:PEACOCK);
                    d.box(j*.229,h+.066,0,.244,.048,.984,BRASS);
                    if(k>0)for(int s:BOTH)
                        d.box(j*.229,h-.073,.649*s,.239,.033,.108,JADE);
                }
                for(int s:BOTH)rod(d,GOLD,.081,.927*s,3.499,0,1.32*s,3.876,0);
            }
        }
    }

    private static void wheel(FairPaint d,int ink,int k){
        d.push(0,0,0).tip(PI*.5);
        rim(d,0,.355,.117,.022,STEEL,k==0?10:16);
        rim(d,0,.327,.124,.014,GOLD,k==0?10:16);
        band(d,.058,.288,-.058,.288,RUSSET,k==0?10:16);
        turn(d,8,ink,-.092,0,-.086,.129,.084,.129,.092,0);
        turn(d,6,BRASS,-.116,0,-.106,.067,.106,.067,.116,0);
        d.pop();
        for(int i=0;i<(k>0?5:3);i++){
            d.push(0,0,0).lean(PI*i/(k>0?5:3));
            d.box(0,0,0,.039,.629,.068,RUSSET);
            if(k>1)for(int a:BOTH)d.box(0,.216*a,0,.057,.064,.083,GOLD);
            d.pop();
        }
    }

    static void chapter(FairPaint d,int n,int end,double t,int k){
        double a=sin(.165*t),b=sin(.26*t);
        if(end==0){
            d.box(0,.017*a,0,.424,.242,.026,CREAM);
            for(int s:BOTH){
                rod(d,RUSSET,.022,0,-.031+.017*a,.013,.211*s,.122+.017*a,.013);
                d.box(.422*s,.012*b,.002,.266,.029,.033,GOLD);
            }
            d.push(0,.017*a,.022).lean(PI*.25);
            d.box(0,0,0,.107,.107,.044,lining(n));
            d.pop();
            return;
        }
        boolean second=end==2;
        switch(n){
            case 0->{
                for(int s:BOTH){
                    double x=s*(second?.361+.213*a:.411);
                    d.box(x,0,0,.073,.354,.046,second?JADE:GOLD);
                    buds(d,second?CORAL:SNOWCAP,x,.046,.043,.127);
                    if(second)for(int j:BOTH)rod(d,SILK,.024,x,.007,0,x+j*.102*b,-.16,.032);
                }
            }
            case 1->{
                if(second){
                    for(int s:BOTH)lamp(d,s*.249,.018*a*s,0,.14);
                }else{
                    oval(d,GOLD,0,.023*a,0,.141,.14,.058,8);
                    for(int s:BOTH)for(int j=1;j<=3;j++)
                        rod(d,CANDLE,.035,s*.218,0,0,s*(.375+j*.085),.131*(j-2),.007);
                }
            }
            case 2,6->{
                int count=second?2:1;
                for(int j=0;j<count;j++){
                    d.push(second?.586*(j-.5):0,.014*sin(.181*t+j),0).lean(second?(j-.5)*.203:0);
                    d.box(0,0,0,.47,.298,.027,CREAM);
                    for(int line=-1;line<=1;line++)d.box(-.026,.067*line,.028,.28,.026,.019,INLAY);
                    d.box(n==6?.189:.12,0,.046,n==6?.031:.059,n==6?.283:.059,.021,CORAL);
                    d.pop();
                }
                if(!second)plume(d,lining(n),GOLD,.197,-.123,0,.561,.148+.045*a,0,.129,.05,false);
            }
            case 3->{
                for(int j=-1;j<=1;j++){
                    if(j!=0 && !second)continue;
                    d.push(j*.394,.028*sin(.124*t+j),0).scale(second?.756:1);
                    turn(d,8,SNOWCAP,-.141,.097,-.102,.129,.064,.172,.093,.164);
                    rim(d,.098,.181,.028,.014,GOLD,8);
                    if(!second)bend(d,BRASS,.026,-.017,.088,.169,.041,.016,.164,-.057,-.109,.128);
                    d.pop();
                }
            }
            case 4->{
                if(second){
                    for(int s:BOTH)for(int j=-2;j<=2;j++)
                        rod(d,SILK,.021,j*.18-.107*s,-.147,0,j*.18+.107*s,.147,0);
                    oval(d,CORAL,.12*b,-.038,0,.046,.046,.042,6);
                }else{
                    d.push(.137*a,0,0).lean(.16*b);
                    oval(d,JADE,0,0,0,.34,.123,.073,7);
                    for(int s:BOTH)plume(d,GOLD,BRASS,-.211,0,0,-.499,s*.127,0,.139,.163,false);
                    d.box(.206,.021,.067,.058,.051,.031,INLAY);
                    d.pop();
                }
            }
            case 5->{
                d.box(0,-.085,0,.611,.107,.039,CORAL);
                if(second){
                    for(int s:BOTH)d.box(s*.329,0,0,.061,.384,.048,GOLD);
                    d.box(0,.141,0,.824,.08,.056,GOLD);
                }else{
                    d.box(.054*a,.067,0,.112,.189,.053,SILK);
                    for(int j=-1;j<=1;j++)oval(d,SNOWCAP,.054*a+.077*j,.116,0,.063,.062,.045,6);
                }
            }
            case 7->{
                if(second){
                    for(int s:BOTH){
                        d.push(.172*s,0,0).lean(.321*s+.128*a);
                        oval(d,CORAL,0,0,0,.082,.143,.056,6);
                        oval(d,GOLD,-.084*s,.023,.023,.044,.087,.043,6);
                        d.pop();
                    }
                }else{
                    d.box(0,-.033,0,.248,.297,.057,JADE);
                    for(int s:BOTH)rod(d,BLUE,.096,0,.076,0,.3*s,.079+.064*a,0);
                }
                d.box(0,.014,.061,.128,.049,.032,GOLD);
            }
        }
    }
}
