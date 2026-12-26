package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Lane;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static java.lang.Math.*;

/** A small bracket on each shop. Between opposite windows, hang a
 * single loose span. Bob only the free ends, leaving every knot tied. */
final class LaneSigns {
    private LaneSigns(){}
    private static final int[] TWO={-1,1};
    private static final int[] FLAGS={0xcb2445,0xf68723,0xffd356,0x197077,0x6530a4};

    static void street(FairPaint d,Lane l,Lane opposite,double time,boolean near){
        int ward=l.trade().ward();
        int s=(l.cut()&1)==0?-1:1;
        bracket(d,4*s,ward,near);
        if(near){
            if(ward==0)pipes(d,-4*s);
            if(ward==1)vines(d,s,l.cut(),time);
            if(ward==2)caravan(d,l.cut(),time);
            if(ward==3)lineCatch(d,l,time);
        }
        if(ward==1 || ward==2 || ward==3 && s==1)hem(d,l.cut(),ward);
        if(opposite!=null)garland(d,ward,l.z()-opposite.z(),l.cut(),time,near);
    }

    private static void lamp(FairPaint d,int color,boolean near){
        d.box(0,0,0,.383,.454,.383,0xffc141);
        d.box(0,0,0,.391,.349,.391,0xffef99);
        for(int s:TWO){
            d.box(0,.227*s,0,.474,.079,.474,color);
            d.box(0,.292*s,0,.32,.071,.32,GOLD);
            if(near)for(int k:TWO)d.box(.19*s,0,.19*k,.042,.467,.042,BLACK);
        }
        d.box(0,.386,0,.169,.126,.169,STEEL);
        d.box(0,-.366,0,.102,.132,.107,OXIDE);
    }

    private static void bracket(FairPaint d,int x,int ward,boolean near){
        int color=ward==0?COPPER:ward==1?BLUE:ward==2?RED:TEAL;
        d.push(x,4.22,0).yaw(-PI/2);
        d.box(.02,-.153,0,1.364,1.149,.118,BLACK);
        d.box(1.053,.279,0,2.661,.117,.156,BLACK);
        d.box(1.14,.37,0,2.517,.041,.104,GOLD);
        d.box(.612,-.057,0,.149,1.349,.186,color);
        d.line(.58,-.586,0,1.479,.284,0,.063,BLACK);
        d.box(2.263,.277,0,.224,.217,.22,COPPER);
        d.box(2.046,-.13,0,.069,.81,.069,STEEL);
        if(near){
            hoop(d,1.669,.026,0,.239,.051,BLACK);
            hoop(d,.804,-.156,0,.136,.057,GOLD);
            hoop(d,2.242,.555,0,.206,.053,STEEL);
            for(int i=0;i<3;i++)d.box(2.046,.071-i*.215,0,.109,.075,.108,COPPER);
        }
        d.push(2.046,-.891,0);lamp(d,BLACK,near);d.pop();d.pop();
    }

    private static void hem(FairPaint d,int cut,int ward){
        int base=ward==1?BLUE:ward==2?RED:TEAL;
        for(int i=-3;i<=3;i++){
            boolean edge=abs(i)==3;
            boolean stripe=cut==0?edge:cut==1?i%2==0:cut==2?i%3==0:i<0;
            double y=i==3?1.034:2.034;
            d.box(i,y,1.513,.998,.074,.061,GOLD);
            boolean tail=stripe && (cut&1)!=0 && !edge;
            double depth=tail?.316:.123;
            d.box(i,y-.03-.5*depth,1.51,.696,depth,.062,stripe?WAX:base);
            d.box(i,y-.04-depth,1.512,.436,.071,.069,GOLD);
            if(tail)d.box(i,y-.136-depth,1.509,.128,.119,.063,base);
        }
    }

    private static void pipes(FairPaint d,int x){
        d.push(x*.96,2.41,.694);
        for(int i=0;i<4;i++){
            d.box(0,i*.989,0,.268,.999,.276,RUSSET);
            d.box(0,i*.99,.01,.341,.118,.356,COPPER);
            d.box(0,i*.99+.062,.01,.312,.031,.313,GOLD);
            d.box(0,i*.99,-.301,.162,.183,.592,STEEL);
        }
        d.box(0,3.482,-.411,.271,.271,1.074,COPPER);
        d.box(0,-.441,-.464,.268,.263,1.197,COPPER);
        d.box(0,.663,.266,.123,.121,.444,BLACK);
        d.push(0,.66,.524);hoop(d,0,0,0,.414,.086,OXIDE);
        for(int k=0;k<4;k++){
            d.push(0,0,0).lean(PI*k/4);
            d.box(0,0,0,.717,.074,.069,COPPER);
            d.pop();
        }
        d.box(0,0,.024,.191,.18,.152,GOLD);
        d.pop();d.pop();
    }

    private static void vines(FairPaint d,int side,int cut,double t){
        for(int i=-2;i<=2;i++){
            double x=(3.53+.309*i)*-side,y=6.66+.177*cos(i*1.67+cut),l=1.83+.947*sin(5*i+cut);
            d.push(x,y,.43).lean(.071*sin(t*.042+i));
            d.box(0,0,-.493,.337,.388,1.164,0x355421);
            d.box(0,-l*.5,0,.077,l,.085,0x557e28);
            for(int j=0;j<7;j++){
                double z=.072+.067*cos(j*1.21);
                boolean end=j>2 && i%2==0;
                int color=end?j==6?0xf5bce3:j%2==1?0x9753b2:0xc883ed:j%2==0?0x829f23:0x426923;
                d.push(.09*sin(j*3.63+i),-j*l/6,z).lean(j*.83);
                double sz=end?.279-.067*(j-4):.364;
                d.box(0,0,0,sz,sz*.884,sz*.831,color);
                d.pop();
            }
            d.pop();
        }
    }

    private static void caravan(FairPaint d,int cut,double time){
        double z=cut<2?1.61:.607;
        double y=cut==1?4.892:7.367;
        d.box(0,y,-.179,5.8,.123,.627,OAK);
        for(int i=-1;i<=1;i++){
            double x=i*1.83;
            d.box(x,y,z*.5-.16,.181,.179,z+.947,COPPER);
            d.push(x,y,z).tip(-.064+.042*sin(time*.043+i));
            rug(d,DYES[cut+i+1],true);
            d.pop();
        }
        d.box(0,y,z,5.641,.131,.147,GOLD);
    }
    private static void lineCatch(FairPaint d,Lane l,double t){
        double z=l.cut()<2?1.632:.687;
        for(int s:TWO)d.box(2.92*s,5.804,z*.5-.131,.173,.154,z+.846,OAK);
        d.box(0,5.828,z,6.169,.136,.124,ASH);
        if(l.trade()==Lane.Use.NETS || l.trade()==Lane.Use.STEVEDORES){
            d.push(-2.944,5.838,z);
            net(d,14,4,.421,.036+.018*sin(t*.067));
            d.pop();
        }else{
            for(int i=-3;i<=3;i++){
                double lth=.379+.207*cos(i*1.6);
                d.push(i*.791,5.836,z).lean(.117*sin(t*.051+i*.738));
                d.box(0,-lth*.5,0,.038,lth,.033,WAX);
                d.push(0,-lth,0).lean(PI).scale(1.094);
                salmon(d,i%2==0?0xe43832:SILVER);
                d.pop();d.pop();
            }
        }
    }

    private static double sag(double u){return 7.753-4.66*u*(1-u);}
    private static void garland(FairPaint d,int ward,int delta,int cut,double t,boolean near){
        int c=ward==0?STEEL:ward==1?COPPER:ASH;
        for(int k=0;k<=12;k++){
            double u=k/12.,v=(k+1)/12.,z=8*u,x=delta*u,y=sag(u);
            if(k<12)d.line(x,y,z,delta*v,sag(v),8*v,.033,c);
            if(k==0 || k==12){
                double s=k==0?1:-1;
                d.box(x,y,z-s*.48,.197,.193,1.114,OXIDE);
                d.box(x,y,z,.227,.267,.237,GOLD);
                continue;
            }
            if(ward==3 && (k&1)==0){
                d.push(x,y,z).yaw(PI/2).lean(-.02+.089*sin(.039*t+k));
                d.line(0,0,0,0,-.261,0,.02,WAX);
                d.push(0,-.873,0).scale(1.21);
                buoy(d,k%4==2?RED:TEAL);d.pop();d.pop();
            }else if(ward==2 || ward==1 && k%4==0){
                d.push(x,y,z).yaw(PI/2).lean(.101*cos(k)+.112*sin(.048*t+u*4)).tip(sin(t*.062+k*.61)*.167);
                int dye=ward==1?BLUE:FLAGS[(cut+k)%5];
                d.box(0,-.281,0,.409,.592,.048,dye);
                d.box(0,-.518,0,.423,.051,.052,GOLD);
                d.box(0,-.619,0,.251,.12,.041,dye);
                d.box(0,-.697,0,.091,.044,.043,GOLD);
                d.pop();
            }else if(ward!=3 && (k==3 || k==6 || k==9)){
                d.push(x,y,z).tip(.105*sin(.052*t+k));
                d.box(0,-.18,0,.057,.365,.052,STEEL);
                d.push(0,-.744,0).scale(.882);
                lamp(d,ward==0?STEEL:TEAL,near);d.pop();d.pop();
            }
        }
    }
}
