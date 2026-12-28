package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;

/** An open sided coach on two sprung axles. An awning over the
 * passenger bench leaves both windows and the front step free. */
final class RoadCab {
    private RoadCab(){}
    private static final int[] SIDES={-1,1};
    private static final int WOOD=0x622938,PALE=0xf4bc76,BLACK=0x21182a;
    private static final int[] FACE={0x804332,0xbb7452,0xe7a266,0xf4be93,0x673736,0xce875a,0x985741};
    private static final int[] HAIR={0x201629,0xf5c359,0x91341f,0x543955,0xecddd4,0x522225};

    static void body(FairPaint d,int badge,double t,double distance,double pace,int seed,int detail,boolean dark,double hail){
        int deep=tone(badge,113);
        for(int a:SIDES){
            double radius=a<0?.54:.408;
            double z=a<0?-.812:.866;
            d.box(0,radius,z,2.15,.112,.141,STEEL);
            for(int s:SIDES){
                wheel(d,1.009*s,radius,z,distance,detail);
                if(detail>0){
                    d.push(s*.703,radius,z);
                    beam(d,STEEL,.057,.087,0,0,0,0,.144,.319);
                    beam(d,STEEL,.057,.087,0,0,0,0,.144,-.319);
                    d.pop();
                }
            }
        }
        double spring=.019*pace*sin(t*1.032+seed);
        d.push(0,spring,0);
        d.box(0,.585,0,1.725,.253,2.594,WOOD);
        d.box(0,.732,0,1.738,.076,2.596,GOLD);
        d.box(0,.791,-.031,1.564,.152,.677,badge);
        d.box(0,1.045,-.422,1.566,.596,.137,deep);
        d.box(0,1.341,-.427,1.637,.085,.178,COPPER);
        d.box(0,.892,-.934,1.491,.418,.729,deep);
        d.box(0,1.202,-.954,1.543,.272,.636,badge);
        d.box(0,.845,.944,1.325,.396,.514,WOOD);
        d.box(0,1.083,.935,1.356,.1,.606,badge);
        for(int s:SIDES){
            double x=s*.826;
            d.box(x,.892,-.894,.117,.418,.788,badge);
            d.box(x,.912,.886,.113,.352,.812,badge);
            d.box(x,.972,0,.099,.102,2.515,PALE);
            d.box(x,.787,-.124,.146,.252,.112,GOLD);
            d.box(x,.892,.178,.156,.204,.124,deep);
            d.box(x,1.667,-1.159,.102,2.086,.105,WOOD);
            d.box(x,1.733,.641,.106,1.937,.113,WOOD);
            d.box(x,2.451,-.208,.148,.136,2.168,COPPER);
            d.box(x,2.323,-.223,.114,.143,2.213,badge);
            for(double z:new double[]{-1.159,.641}){
                d.box(x,1.151,z,.152,.084,.156,GOLD);
                d.box(x,2.198,z,.152,.087,.156,GOLD);
            }
            if(detail>0){
                d.box(s*.579,1.028,-1.279,.097,.501,.133,GOLD);
                d.box(s*.579,1.367,-.948,.097,.071,.791,COPPER);
                d.box(x*.91,.378,.062,.326,.059,.561,PALE);
                d.box(x*.84,.462,.185,.084,.25,.087,STEEL);
                d.box(x*.84,.462,-.07,.084,.25,.087,STEEL);
                d.box(x,1.866,-1.057,.18,.772,.274,deep);
                d.box(x,1.614,-1.057,.213,.108,.314,GOLD);
                tassel(d,badge,x,2.448,.804,.428,s*.181*cos(t*.213));
            }
        }
        // A bowed roof, double gilt pipings and a little finial.
        for(int i=-3;i<=3;i++){
            double h=2.811-.027*i*i;
            d.push(.286*i,h,-.224).lean(-.173*i);
            d.box(0,0,0,.347,.125,2.269,i%3==0?deep:badge);
            for(int s:SIDES)d.box(0,0,s*1.133,.348,.139,.079,GOLD);
            if(abs(i)==2)d.box(0,.073,0,.05,.021,2.256,SILK);
            d.pop();
        }
        if(detail>0){
            turn(d,8,GOLD,2.862,.12,2.988,.056,3.1,.14,3.18,.02);
            d.box(0,2.392,-1.21,1.635,.205,.126,badge);
            for(int s:SIDES){
                plume(d,SILK,GOLD,0,2.331,-1.292,s*.677,2.502,-1.302,.145,-s*.45,true);
                beam(d,COPPER,.079,.061,s*.84,2.162,-1.152,s*.84,2.472,-.801);
                beam(d,COPPER,.079,.061,s*.84,2.162,.624,s*.84,2.472,.271);
            }
        }
        driver(d,seed,deep,badge,t,pace,detail,hail);
        for(int s:SIDES){
            d.push(s*.846,1.295,1.103);
            d.box(0,-.176,0,.117,.343,.112,STEEL);
            d.box(0,-.084,0,.242,.071,.227,COPPER);
            d.box(0,.227,0,.23,.074,.221,STEEL);
            if(detail>0)turn(d,6,GOLD,.261,.128,.36,.018);
            glow(d);
            d.box(0,.069,0,.18,.247,.178,CANDLE);
            if(detail>1)d.box(0,.071,.096,.06,.168,.017,SNOWCAP);
            d.stallLight(dark);
            d.pop();
        }
        d.pop();
    }

    private static void driver(FairPaint d,int seed,int deep,int cloth,double t,double pace,int detail,double hail){
        int hair=HAIR[(seed*5+1)%HAIR.length],skin=FACE[seed%FACE.length];
        double lean=.125+.069*pace*sin(t*.657+seed)-.071*hail;
        d.push(0,1.114,.964).tip(lean);
        d.box(0,.294,0,.504,.59,.324,cloth);
        d.box(0,.157,0,.543,.115,.348,deep);
        d.box(0,.539,0,.619,.137,.39,deep);
        d.box(0,.59,.155,.512,.051,.102,GOLD);
        if(detail>0){
            for(int i=0;i<3;i++)d.box(0,.273+.095*i,.164,.035,.042,.027,GOLD);
            for(int s:SIDES){
                beam(d,deep,.056,.035,s*.148,.563,.18,0,.433,.18);
                d.box(.252*s,.59,-.004,.109,.041,.294,GOLD);
            }
            d.box(0,.471,-.166,.28,.092,.032,deep);
            d.box(0,.471,-.184,.171,.031,.026,GOLD);
            d.box(0,.471,-.188,.047,.096,.023,GOLD);
        }
        d.push(0,.857,0).tip(-lean+.115*hail).yaw(.162*cos(t*.075+seed)*(.93-.611*pace)-1.293*hail);
        d.box(0,0,0,.423,.444,.421,skin);
        d.box(0,.144,-.05,.446,.198,.389,hair);
        d.box(0,-.022,-.173,.449,.249,.148,hair);
        if(seed%4==1){
            d.box(0,-.235,-.268,.244,.392,.175,hair);
            d.box(0,-.176,-.267,.263,.068,.196,cloth);
        }
        if(seed%4==3)d.box(0,-.118,-.267,.269,.231,.162,hair);
        if(seed%4==2)for(int s:SIDES)d.box(.149*s,-.178,-.248,.086,.367,.092,hair);
        if(seed%3==0)d.box(0,-.178,.194,.308,.199,.09,hair);
        d.box(0,.199,0,.601,.066,.613,deep);
        d.box(0,.234,0,.501,.068,.49,GOLD);
        d.box(0,.309,0,.483,.113,.491,cloth);
        if(detail>0){
            plume(d,SILK,GOLD,.169,.28,0,.292,.538,-.237,.129,.31,true);
            d.box(0,.266,.254,.122,.128,.025,CANDLE);
            for(int s:SIDES){
                if((t+11*seed)%119<3)d.box(.109*s,.012,.218,.094,.017,.026,BLACK);
                else{
                    d.box(.109*s,.012,.218,.094,.055,.026,SILK);
                    d.box(.095*s,.006,.233,.04,.061,.012,BLACK);
                }
                d.box(.211*s,-.049,-.026,.066,.082,.089,skin);
                d.box(.218*s,.086,.089,.039,.094,.113,hair);
                d.box(.099*s,.07,.218,.096,.026,.018,hair);
            }
            d.box(0,-.122,.212,.109,.022+hail*.036*(1+sin(.49*t)),.018,OXIDE);
        }
        d.pop();
        for(int s:SIDES){
            double x=s*.25;
            beam(d,deep,.169,.162,s*.132,.085,.043,s*.194,.036,.362);
            d.box(s*.186,-.106,.362,.171,.327,.19,STEEL);
            d.box(s*.186,-.266,.39,.181,.102,.271,BLACK);
            // Pass the reins to the far hand, face the platform
            // and lift a glove when the carriage draws to a stop.
            double h=s<0?hail:0;
            double ex=s*(.33+.215*h),ey=.193+.235*h,ez=.143-.045*h;
            double hx=x-(.348+.069*cos(t*.524))*h,hy=.323+.418*h,hz=.454-.346*h;
            beam(d,cloth,.174,.176,x,.472,0,ex,ey,ez);
            beam(d,deep,.136,.159,ex,ey,ez,hx,hy,hz);
            if(detail>0)beam(d,GOLD,.145,.172,hx*.72+ex*.28,hy*.72+ey*.28,hz*.72+ez*.28,
                hx*.84+ex*.16,hy*.84+ey*.16,hz*.84+ez*.16);
            d.box(hx,hy,hz,.113,.146,.134,SNOWCAP);
        }
        d.pop();
    }
    private static void wheel(FairPaint d,double x,double r,double z,double distance,int detail){
        int n=detail<1?8:12;
        d.push(x,r,z).tip(distance/r);
        d.push(0,0,0).lean(PI*.5);
        if(detail<1)turn(d,n,WOOD,-.063,.17,-.063,r,.063,r,.063,.16);
        else{
            turn(d,n,WOOD,-.055,r-.107,-.055,r-.031,.055,r-.031,.055,r-.107,-.055,r-.107);
            turn(d,n,STEEL,-.067,r-.045,-.067,r,.067,r,.067,r-.045);
            for(int s:SIDES)rim(d,s*.057,r-.031,.023,.031,COPPER,n);
        }
        turn(d,7,STEEL,-.109,.083,-.079,.12,.079,.12,.109,.083);
        d.pop();
        if(detail>0)for(int i=0;i<5;i++){
            double a=PI*i/5;
            d.push(0,0,0).tip(a);
            d.box(0,0,0,.071,2*r-.121,.046,PALE);d.pop();
        }
        d.box(signum(x)*.102,0,0,.063,.14,.139,GOLD);
        d.pop();
    }
}
