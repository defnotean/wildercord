package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairDay;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

import static dev.wildercord.client.oathhold.Carving.*;

/** A fin whale above the reading terrace. The spine lies along X.
 * The four cables stay taut as the cradle turns. At closer distances
 * the knuckles, floating ribs and fine bones of the flippers appear. */
final class ShoreBones {
    private ShoreBones(){}
    private static final int[] BOTH={-1,1};
    private static final int IVORY=0xffefc4,BONE=0xf3d59f,TAN=0xc79567,BROWN=0x723e37,
        WHITE=0xffffe7,MARROW=0xab7961,BLACK=0x452f35;

    private static double high(double x){
        return 39.533+2.481*cos((x+1.5)*.148)+3.564*pow(min(0,x+10)/10,2);
    }
    private static double out(double x){return .61*sin(.19*x);}
    private static double body(double x){return .349+.78*exp(-pow((x-1.5)/11.2,2));}

    // Gold tooling on three leather spines. Put the page edges just
    // under the projecting covers and bind each volume individually.
    private static void gild(FairPaint d,int n,boolean near){
        int ink=n==1?0x095451:0x171842;
        d.push(n==1?1:n==0?-1:0,n*9+5,0);
        for(int s:BOTH){
            for(int h:BOTH){
                d.box(0,h*4.115,12.523*s,32,.168,.196,GOLD);
                if(s>0)d.box(16.523,h*4.115,0,.196,.168,24,GOLD);
                if(near){
                    d.box(0,h*3.773,12.541*s,32,.083,.124,CANDLE);
                    if(s>0)d.box(16.541,h*3.773,0,.124,.083,24,CANDLE);
                }
            }
        }
        // The curved end of the binding wraps around the stone back.
        for(int s:BOTH)for(int j=0;j<12;j++){
            double a=j*PI/12,b=a+PI/12;
            double x=-15.398-3.548*sin(a),u=-15.398-3.548*sin(b);
            double y=4.337*cos(a)-.078,v=4.337*cos(b)-.078;
            beam(d,ink,1.58,.66,x,y,11.881*s,u,v,11.881*s);
            rod(d,GOLD,.192,x,y,12.549*s,u,v,12.549*s);
            if(near)rod(d,CANDLE,.149,x+.423,y*.889,12.54*s,u+.423,v*.889,12.54*s);
        }
        for(int s:BOTH){
            for(int i=0;i<15;i++){
                double y=i*.419-2.94;
                d.box(15.523,y,s*9.513,.116,.106,3.83,i%4==1?IVORY:TAN);
            }
            if(near)for(int j=0;j<5;j++){
                double y=-2.933+1.457*j;
                d.push(-15.041,y,12.683*s).lean(.785);
                d.box(0,0,0,.793,.793,.238,GOLD);
                d.box(0,0,.136*s,.388,.388,.125,j==n?CANDLE:ink);
                d.pop();
            }
            for(int x:new int[]{-12,13}){
                d.push(x,4.488,12.691*s).lean(.785);
                d.box(0,0,0,1.531,1.531,.292,GOLD);
                d.box(0,0,.136*s,.874,.874,.241,ink);
                d.box(0,0,.316*s,.479,.479,.171,CANDLE);
                d.pop();
            }
        }
        d.pop();
    }

    static void archive(FairPaint d,double t,boolean near,boolean dark){
        for(int j=0;j<3;j++)gild(d,j,near);
        double angle=.17+.046*sin(t*.011),roll=.039*sin(t*.027);
        for(int s:BOTH)for(int side:BOTH){
            var start=d.pos(14*s,46.536,8*side);
            d.push(14*s,47.32,8*side).tip(1.541);
            rim(d,0,.938,.193,.131,GOLD,18);
            d.pop();
            double x=s<0?-10.57:7.76;
            var eye=d.pos(14*s,46.672,8*side);
            d.push(0,40,0).yaw(angle).lean(roll);
            var rope=d.pos(x,high(x)-39.44,out(x)+side*.364);
            d.pop();
            d.thread(start,rope,.074,STEEL);
            d.thread(eye,rope,.035,GOLD);
            var chain=d.pos(14*s,46.312,8*side);
            for(int k=1;k<=13;k++){
                double f=k/13.;
                var next=d.pos(14*s,46.312-1.499*sin(PI*f),8*side*(1-2*f));
                d.thread(chain,next,.078,COPPER);
                chain=next;
            }
        }
        d.push(0,40,0).yaw(angle).lean(roll);
        d.push(0,-40,0);
        spine(d,t,near);
        head(d,near,t);
        for(int s:BOTH)arm(d,s,near,t);
        d.pop();
        d.pop();
        if(!near)return;
        d.push(0,30.973,9.448).yaw(PI);
        d.box(0,0,0,1.51,.752,.099,GOLD);
        d.box(0,0,-.063,1.426,.661,.095,STEEL);
        for(int i=0;i<4;i++)d.box(-.183+(i%2)*.051,.179-.118*i,-.128,.796+.115*cos(i*3),.033,.051,IVORY);
        d.push(.411,.033,-.131).tip(.127);
        sun(d,.266,12);
        d.pop();
        d.pop();
        d.stallLight(dark);
    }

    private static void spine(FairPaint d,double t,boolean near){
        int n=near?42:29;
        double last=-19;
        for(int i=1;i<=n;i++){
            double f=(double)i/n;
            double x=-19+27.5*(.625*f+.375*f*f);
            double y=high(x),z=out(x),r=body(x);
            double w=x-last;
            rod(d,MARROW,r*.581,last,high(last),out(last),x,y,z);
            d.push(x,y,z).lean(atan2(y-high(last),w)).tip(.074*sin(x));
            d.box(0,0,0,w*.844,r*.956,r*.972,BONE);
            d.box(.041,.148*r,0,w*.791,r*.677,r*1.133,IVORY);
            d.box(.121*w,.466*r,0,w*.397,r*.616,r*.56,IVORY);
            double spine=min(1.,(x+19)*.138);
            beam(d,IVORY,r*.23,w*.37,0,r*.42,0,-w*.48,r*(.7+1.635*spine),0);
            if(near)d.box(-w*.432,r*(.686+1.6*spine),0,w*.493,.289*r,.267*r,WHITE);
            for(int s:BOTH){
                double v=r*s;
                beam(d,BONE,w*.19,r*.242,0,.189*r,.356*v,-w*.141,.451*r,1.16*v);
                if(x< -8 && x> -17.9){
                    rod(d,BONE,r*.187,0,-.21*r,.24*v,-w*.43,-1.364*r,0);
                }
            }
            d.pop();
            last=x;
        }
        // Twelve costal pairs and two shorter, floating pairs.
        double sternum=high(3)-7.268;
        for(int j=0;j<14;j++){
            double x=8.03-j*.959,y=high(x),z=out(x);
            double r=2.27+2.107*sin((j+2)*.219);
            double height=4.721+2.293*sin((j+1)*.27);
            double top=y+.569;
            double sweep=1.536+j*.047;
            for(int s:BOTH){
                double a=z+s*.657,b=z+s*r;
                bend(d,IVORY,.39,x,y+.218,a,x-.26,top+.317,z+s*r*.587,x-.816,top-.573,z+s*r*.867);
                bend(d,BONE,.361,x-.816,top-.573,z+s*r*.867,x-.951,y-height*.293,b,
                    x-sweep*.819,y-height*.68,b-s*.297,x-sweep,y-height*.911,b-s*1.381);
                if(j<11){
                    rod(d,IVORY,.186,x-sweep,y-height*.911,b-s*1.381,x-2.47,sternum+.048*j*j,.451*s);
                }
                if(near)d.box(x-.113,y+.34,a,.537,.531,.536,TAN);
            }
        }
        for(int j=0;j<10;j++)
            d.box(5.685-j,sternum+.048*j*j,0,1.294,.296,.923-j*.041,j%2==0?IVORY:BONE);
        for(int s:BOTH)rod(d,GOLD,.126,-12.322,high(-12.322),out(-12.322),-13.2,high(-13.2)+.233,s*.79);
    }

    private static void head(FairPaint d,boolean near,double t){
        d.push(8.075,high(8.075),out(8.075)).lean(-.128);
        d.box(.977,0,0,2.434,2.316,3.67,BONE);
        d.box(1.071,.982,0,2.443,1.044,3.017,IVORY);
        d.box(2.091,.991,0,2.669,.691,2.286,IVORY);
        for(int s:BOTH){
            d.push(0,0,0);
            d.box(.733,.079,1.542*s,2.093,1.846,1.861,TAN);
            d.box(1.627,-.053,2.076*s,1.103,1.782,1.18,IVORY);
            d.box(2.316,-.177,1.836*s,1.391,.973,1.019,BLACK);
            d.box(2.273,.683,2.293*s,1.894,.754,1.514,BONE);
            d.box(2.439,.801,2.361*s,1.772,.408,1.649,WHITE);
            bend(d,IVORY,.491,1.633,-.324,s*2.672,2.075,-.859,s*2.691,
                3.154,-.713,s*2.331,3.491,.33,s*2.013);
            bend(d,BONE,.715,2.694,.714,s*2.071,4.067,.545,s*1.554,6.316,.151,.961*s,9.993,-.986,.189*s);
            beam(d,IVORY,.612,.431,2.013,1.173,.446*s,6.886,.238,.329*s);
            beam(d,IVORY,.354,.295,6.749,.239,.318*s,10.191,-.773,.123*s);
            bend(d,TAN,.321,3.033,-.438,2.261*s,5.949,-.652,1.1*s,9.76,-1.313,.19*s);
            d.pop();
            d.push(.712,-.991,1.784*s).lean(.036*sin(t*.021)-.108);
            d.box(.329,-.452,.187*s,1.191,1.626,.895,BONE);
            bend(d,IVORY,.55,.633,-.516,.324*s,1.267,-1.264,.986*s,3.211,-1.626,.841*s,
                5.123,-1.489,.136*s,8.914,-1.271,-1.471*s,9.496,-1.277,-1.764*s);
            if(near)for(int j=0;j<15;j++){
                double f=j/14.;
                d.box(1.249+7.68*f,-1.173+.138*f,.94*s-2.41*s*f*f,.132,.079,.129,MARROW);
            }
            d.pop();
        }
        rod(d,BONE,.561,1.886,.494,0,10.034,-1.019,0);
        d.pop();
    }

    private static void arm(FairPaint d,int s,boolean near,double t){
        d.push(5.11,high(5.11)-3.23,s*4.251).tip(.073*sin(t*.023+s));
        // Shoulder blade, short humerus and paired forearm.
        for(int j=0;j<11;j++){
            double r=(j-5)*.413;
            beam(d,j%3==1?BONE:IVORY,.529,.451,0,0,.221*s,r-.633,2.717-abs(r)*.417,-.656*s);
        }
        rod(d,MARROW,.654,0,.12,.267*s,.18,-1.748,1.817*s);
        rod(d,IVORY,.472,0,.041,.281*s,.18,-1.738,1.872*s);
        for(int u:BOTH)rod(d,BONE,.382,.217+.369*u,-1.572,1.767*s,-1.211+.524*u,-2.397,4.671*s);
        d.box(-1.311,-2.372,4.682*s,1.709,.496,.634,IVORY);
        for(int j=0;j<4;j++){
            double u=-2.05+.451*j,z=4.829*s,y=-2.408;
            double extent=1-abs(j-1.6)*.278;
            int n=near?7:4;
            for(int k=0;k<n;k++){
                double f=(k+1.)/n;
                double a=-2.05+.451*j-(4-j*.563)*extent*f;
                double b=-2.4-1.31*sin(f*1.816)*extent;
                double c=s*(4.83+(3.911+j*.458)*extent*f);
                rod(d,k%2==0?BONE:IVORY,.263-.153*f,u,y,z,a,b,c);
                u=a;y=b;z=c;
            }
        }
        d.pop();
    }
}
