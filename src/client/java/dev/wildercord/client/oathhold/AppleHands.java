package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.ButtonFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The hands drive the loaded barrow baskets, the scales, the
 * fiddler's bow and the long silk tails behind the dancing ring. */
final class AppleHands {
    private AppleHands(){}
    private static final int[] SIDES={-1,1};
    static final int APPLE=0xd9263a, TART=0xa6ce3e;
    static void fruit(FairPaint d,int ink,boolean close){
        turn(d,close?8:5,ink,-.92,.105,-.761,.653,-.213,.925,.444,.951,.855,.623,.744,.097);
        if(close){
            rod(d,OXIDE,.121,0,.69,0,.08,1.276,0);
            plume(d,0x4c932f,TART,.073,1.094,0,.866,1.311,.044,.483,.477,true);
            d.box(-.347,.453,-.796,.27,.226,.127,ink==APPLE?0xff9584:0xeaff89);
        }
    }

    static void cap(FairPaint d,int ink,boolean detail){
        int dark=tone(ink,135);
        turn(d,11,dark,-.3,.01,-.3,3.763,.124,3.951,.153,2.573);
        turn(d,10,ink,.113,2.637,1.832,2.274,2.144,1.66,2.173,.012);
        rim(d,.477,2.62,.51,.14,GOLD,10);
        if(detail){
            d.box(.358,.549,-2.578,.78,.781,.336,CANDLE);
            d.box(.358,.549,-2.774,.425,.421,.143,STEEL);
            plume(d,0xffebce,GOLD,2.164,.487,0,3.748,4.743,1.077,1.744,.39,true);
        }
    }

    static void draw(FairPaint d,ButtonFolk g,Vector3f hand,Vector3f off,Vector3f m,
                     double t,int lead,int detail,double work,double lift,double speed){
        int ink=g.colour(),dark=tone(ink,127);
        boolean close=detail>1;
        double beat=sin(t*.266+g.id());
        double tilt=atan2((hand.y-off.y)*lead,abs(hand.x-off.x));
        d.push(0,lift,0);
        for(int s:SIDES){
            d.push(s*4.811,21.127,0).lean(-s*.149);
            d.box(0,0,0,3.497,1.25,6.23,ink);
            d.box(0,-.677,0,3.667,.392,6.421,GOLD);
            d.box(.53*s,-1.283,-3.164,1.81,1.864,.457,dark);
            if(detail>0)d.box(.53*s,-1.162,-3.441,.711,.689,.243,CANDLE);
            d.pop();
        }
        if(g.job()!=ButtonFolk.Job.FIDDLE && g.job()!=ButtonFolk.Job.DRUM){
            d.push(0,13,-2.93).tip(-.076);
            d.box(0,0,0,7.23,6.228,.346,dark);
            d.box(0,-.396,-.17,6.293,4.854,.281,ink);
            d.box(0,.254,-.395,3.171,.423,.211,SILK);
            d.box(0,.254,-.421,.487,2.571,.212,GOLD);
            d.pop();
        }
        d.pop();
        switch(g.job()){
            case SCALE->{
                d.push(off.x,off.y+.37,off.z);
                d.box(0,0,0,4.511,.773,4.671,OXIDE);
                d.box(0,.411,0,4.151,.157,4.261,CANDLE);
                d.box(.32,.534,0,.159,.213,4.36,DARK);
                d.pop();
                d.push(hand.x,hand.y,hand.z).lean(.627*lead+.231*work*beat);
                d.box(0,1.21,0,.348,4.137,.374,DARK);
                plume(d,SILK,GOLD,0,1.116,0,.44,5.796,-.46,1.241,.32,true);
                d.pop();
            }
            case CUP,KETTLE->{
                d.push(off.x,off.y,off.z);
                turn(d,9,dark,-1.119,.162,-.995,1.632,1.799,1.894,2.568,1.14,2.648,.013);
                rim(d,1.943,1.71,.261,.215,GOLD,9);
                beam(d,ink,.723,.742,1.338,.146,0,2.75,2.31,0);
                d.pop();
                d.push(hand.x,hand.y,hand.z).tip(.18*work);
                turn(d,8,ink,-.751,.74,1.561,1.192,1.553,.941);
                turn(d,8,COPPER,1.49,.971,1.51,.045);
                rim(d,1.478,1.014,.24,.19,CANDLE,8);
                if(close)for(int s:SIDES){
                    double y=(t*.084+1.413*(s+1))%3.76;
                    d.box(s*.324+.177*sin(.379*t+y),1.79+y,0,.255,.268,.257,SILK);
                }
                d.pop();
            }
            case HARVEST,FLOUR->{
                d.push(m.x,m.y,m.z).lean(tilt);
                turn(d,10,OXIDE,-1.64,.034,-1.61,3.448,.553,4.118,.571,.092);
                for(int i=0;i<3;i++)rim(d,i*.713-1.27,3.64+i*.22,.173,.159,COPPER,10);
                int count=detail>0?6:4;
                for(int i=0;i<count;i++){
                    var a=i*PI*2/count;
                    d.push(2.175*sin(a),.956,2.175*cos(a));
                    if(g.job()==ButtonFolk.Job.FLOUR){
                        oval(d,i%2==0?COPPER:CANDLE,0,0,0,.836,.711,1.044,6);
                        if(close)d.box(0,.687,0,.317,.181,1.261,SILK);
                    }else fruit(d,i%3==0?TART:APPLE,close);
                    d.pop();
                }
                d.push(0,1.296,0);
                fruit(d,APPLE,close);
                d.pop();d.pop();
            }
            case SEED,BLOOM->{
                for(int i=-1;i<=1;i++){
                    double a=4.527+i*.621;
                    double x=off.x+lead*(1.231+2.419*i);
                    rod(d,0x49793d,.221,off.x,off.y-.517,off.z,x,off.y+a,off.z);
                    d.push(x,off.y+a,off.z);
                    if(g.job()==ButtonFolk.Job.SEED)fruit(d,TART,close);
                    else{
                        d.box(0,0,0,.725,.724,.89,CANDLE);
                        for(int k=0;k<5;k++){
                            double b=k*2*PI/5;
                            d.box(.728*cos(b),.728*sin(b),.261,.732,.751,.831,i==0?ink:SILK);
                        }
                    }
                    d.pop();
                }
                d.push(hand.x,hand.y,hand.z).lean(.771*lead);
                d.box(0,.441,0,.251,3.629,.185,COPPER);
                d.box(0,2.489,0,.974,1.933,.371,0x5da83a);
                d.pop();
            }
            case RIM->{
                d.push(off.x,off.y,off.z);
                turn(d,9,RUSSET,-1.982,.041,-1.966,1.963,0,2.377,1.996,1.979,1.993,.01);
                for(int s:SIDES)rim(d,s*1.416,2.139,.414,.139,STEEL,9);
                d.pop();
                d.push(hand.x,hand.y,hand.z).lean(.318+.577*lead+.425*work*beat);
                d.box(0,.766,0,.414,4.83,.437,COPPER);
                d.box(0,3.103,0,2.882,1.63,1.771,OXIDE);
                d.pop();
            }
            case BELL->{
                d.push(hand.x,hand.y,hand.z).tip(-.688*beat*work);
                turn(d,8,COPPER,-2.18,1.73,-.52,1.06,.263,.32,1.532,.241);
                rim(d,-2.039,1.647,.264,.327,GOLD,8);
                d.box(.58*beat,-2.221,0,.866,.733,.728,STEEL);
                d.pop();
            }
            case SASH,COAT->{
                d.push(m.x,m.y,m.z).lean(tilt);
                double width=hypot(hand.x-off.x,hand.y-off.y);
                d.box(0,-.853,0,width,2.131,.288,ink);
                d.box(0,-1.493,-.171,width,.41,.146,GOLD);
                d.box(0,-3.772,0,width*.683,4.52,.341,dark);
                for(int i=0;i<3;i++)d.box(.39,-2.63-i*1.159,-.231,.522,.541,.23,CANDLE);
                d.pop();
            }
            case HAT,FEATHER->{
                d.push(off.x,off.y+.933,off.z).lean(.176*lead);
                cap(d,ink,detail>0);
                d.pop();
                d.push(hand.x,hand.y,hand.z).lean(-.476*lead);
                plume(d,SILK,GOLD,0,0,0,1.21,4.972,.171,1.413,.92,true);
                d.pop();
            }
            case CUSTOMER->{
                d.push(off.x,off.y,off.z);
                turn(d,7,ink,-3.47,.036,-3.04,1.502,-1.451,1.743,-.191,.611);
                rim(d,-.37,.766,.333,.314,CANDLE,7);
                d.pop();
            }
            case FIDDLE->fiddle(d,hand,lift,detail);
            case DRUM->drum(d,hand,off,lift,t,detail,work,ink);
            case DANCE->throw new IllegalStateException("Missing ribbon pose");
        }
    }

    private static void fiddle(FairPaint d,Vector3f bow,double lift,int detail){
        int honey=0xe58a2c,maple=0x873020;
        d.push(0,21.56+lift,-4.985);
        beam(d,OXIDE,.79,1.114,-9.28,0,0,-1.16,0,0);
        oval(d,honey,-9.372,0,0,.78,.744,.586,8);
        d.box(-9.52,.01,-.542,.426,.387,.263,DARK);
        for(int s:SIDES){
            d.box(-8.48+.173*s,.783*s,0,.273,.86,.32,OXIDE);
            d.box(-8.48+.173*s,1.21*s,0,.612,.516,.513,GOLD);
        }
        for(int i=0;i<2;i++){
            double x=i==0?-1.266:2.483;
            double w=i==0?1.77:2.084,h=i==0?1.895:2.398;
            oval(d,maple,x,0,0,w,h,.982,10);
            oval(d,honey,x,0,-.434,w*.94,h*.935,.653,10);
        }
        d.box(.54,0,-.061,2.448,2.843,1.635,maple);
        d.box(.54,0,-.844,2.284,2.788,.331,honey);
        d.box(-4.721,0,-.674,7.54,.812,.41,DARK);
        d.box(3.61,0,-1.062,1.71,.979,.337,DARK);
        d.box(.79,.019,-1.154,.214,1.438,.375,CANDLE);
        if(detail>0){
            for(int s:SIDES){
                bend(d,DARK,.173,-.166,1.21*s,-1.036,.073,.926*s,-1.042,
                    1.384,.912*s,-1.046,1.564,1.232*s,-1.044);
                d.box(3.92,.284*s,-1.22,.262,.212,.224,GOLD);
            }
            for(int i=-3;i<=3;i+=2)bend(d,i==3?GOLD:SILK,.068,
                -8.631,i*.073,-.876,.792,i*.119,-1.344,3.386,i*.108,-1.227);
        }
        d.pop();
        // The bow changes direction at the elbow. Its hair crosses
        // the bridge on both the long and the short stroke.
        double x=bow.x,y=bow.y,z=bow.z;
        double u=x-8.83,v=y+9.288;
        rod(d,SILK,.141,x,y,z,u,v,z);
        bend(d,OXIDE,.214,x+.723,y-.773,z-.43,x,y,z-.463,(x+u)*.5,(y+v)*.5,z-.273,
            u,v,z-.43,u,v,z);
        d.box(x+.826,y-.832,z-.177,.533,.453,.778,GOLD);
        d.box(u,v,z-.272,.377,.347,.561,CANDLE);
    }

    // A sharp reversal on contact, then a slowing lift. The hands
    // alternate every nine ticks and settle above the drum in transit.
    static double rebound(int s,double t,double work){
        return .29*(1-work)+work*abs(sin(PI/18*(t+(s<0?9:0))));
    }
    static double stickPitch(double up){return -.42377+1.263*up;}
    static final double STICK=4.317;
    private static void drum(FairPaint d,Vector3f a,Vector3f b,double lift,double t,int detail,double work,int ink){
        for(int s:SIDES){
            beam(d,OXIDE,.686,.444,3.338*s,21.373+lift,-2.749,3.916*s,14.992+lift,-6.892);
            d.box(3.934*s,14.986+lift,-6.933,.986,1.112,.811,GOLD);
        }
        d.push(0,13.529+lift,-7.611);
        turn(d,12,tone(ink,97),-2.219,.017,-2.219,3.71,-1.946,3.938,2.029,3.941);
        turn(d,12,ink,-1.892,3.953,.01,4.084,1.896,3.953);
        turn(d,12,SILK,2.102,4.139,2.318,.026);
        for(int s:SIDES){
            rim(d,s*2.045,4.014,.47,.31,GOLD,12);
            rim(d,s*1.741,4.081,.154,.16,OXIDE,12);
        }
        if(detail>0)for(int i=0;i<16;i++){
            double f=PI*i/8,u=f+PI/8,y=i%2==0?1.973:-1.973;
            rod(d,CANDLE,.143,4.192*sin(f),y,4.192*cos(f),4.192*sin(u),-y,4.192*cos(u));
            d.box(4.202*sin(f),y,4.202*cos(f),.342,.441,.314,OXIDE);
        }
        d.pop();
        for(var hand:new Vector3f[]{a,b}){
            int s=hand.x>0?1:-1;
            double pitch=stickPitch(rebound(s,t,work)),r=STICK*cos(pitch);
            double x=hand.x-.777*r*s,y=hand.y+STICK*sin(pitch),z=hand.z-.6295*r;
            rod(d,RUSSET,.281,hand.x,hand.y,hand.z,x,y,z);
            oval(d,CANDLE,x,y,z,.44,.438,.427,6);
        }
    }
}
