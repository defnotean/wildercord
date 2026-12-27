package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import org.joml.Vector3f;

/** A jointed copper bird. The pinion feathers trail the two drives.
 * The counterweights hang down, even when the wings come up. */
final class Kingfisher {
    private Kingfisher(){}
    private static final int FLAME=0xfa7822,BLOOD=0xad2723,JADE=0x24bfae,PLUME=0x247bcc;
    static double drive(double t){return .5+.5*sin(t*PI/109);}
    static void flight(FairPaint d,double t,boolean close,boolean night){
        int n=close?14:9;
        double a=drive(t);
        // Axle held by a timber corbel at the brow of the house.
        d.push(0,.615,.273).lean(PI/2);
        turn(d,n,OXIDE,-5.217,0,-5.015,.628,5.012,.628,5.217,0);
        for(int i:BOTH)rim(d,i*4.851,.969,.421,.114,GOLD,n);
        d.pop();
        for(int i:BOTH){
            rod(d,OXIDE,.64,1.216*i,.448,.17,1.138*i,3.332,1.12);
            for(int k=-1;k<=1;k++){
                double x=(1.191+.332*k)*i;
                bend(d,GOLD,.229,x,1.812,.651,x,.837,.982,x,.19,.908,x,.103,.659);
            }
            wing(d,i,t,close,night);
            d.push(2.012*i,4.937,.176).yaw(PI/2*i).tip(PI/2);
            turn(d,n,OXIDE,-1.698,1.298,-1.239,1.67,.687,1.67,.88,1.31);
            rim(d,.914,1.41,.346,.113,GOLD,n);
            d.push(0,1.074,0).yaw(i*t*.022);
            for(int j=0;j<8;j++){
                d.push(0,0,0).yaw(PI*j/4);
                d.box(0,0,.876,.216,.149,.746,COPPER);
                d.box(0,0,1.193,.311,.228,.139,CANDLE);
                d.pop();
            }
            turn(d,n,STEEL,-.233,.484,.149,.548,.213,.324,.22,0);
            d.pop();
            d.pop();
        }
        // Orange keel, white collar and lapis mantle.
        d.push(0,4.94,.373).tip(.176);
        oval(d,DEEP,0,0,0,2.584,3.736,2.231,n);
        oval(d,FLAME,0,-.537,1.572,1.936,2.758,1.166,n);
        oval(d,PEARL,0,1.146,1.819,1.733,1.024,.933,n);
        d.pop();
        d.push(0,7.414+a*.193,1.193).yaw(.396*sin(t*.038)+.183).tip(.123+.164*(1-a));
        head(d,t,close,n,a);
        d.pop();
    }
    private static void head(FairPaint d,double t,boolean fine,int n,double angle){
        oval(d,TEAL,0,.251,.084,2.143,2.191,2.446,n);
        oval(d,PLUME,0,1.211,.353,2.086,1.436,2.117,n);
        oval(d,PEARL,0,-1.097,.947,1.51,.911,1.614,n);
        d.push(0,.038,1.752).tip(.273);
        // A cast, faceted bill. Dark above, orange below the seam.
        d.push(0,.27,0).tip(PI/2).scale(1,1,.477);
        turn(d,6,INK,0,.882,.834,.912,6.539,.038);
        turn(d,6,GOLD,5.897,.143,6.561,.038);
        d.pop();
        d.push(0,-.263,0).tip(PI/2+.034+.019*sin(.16*t)).scale(1,1,.427);
        turn(d,6,FLAME,0,.86,.637,.899,6.381,.04);
        d.pop();
        d.pop();
        double blink=max(.07,min(1,abs(t%179-17)/4.));
        for(int s:BOTH){
            oval(d,FLAME,s*1.734,-.416,.268,.541,.968,1.596,n);
            d.push(1.542*s,.378,1.547).yaw(.734*s);
            oval(d,INK,0,.047,0,1.031,.913,.244,n);
            d.push(0,0,.129).scale(1,blink,1);
            oval(d,GOLD,0,0,0,.676,.688,.187,n);
            oval(d,INK,0,.026,.077,.472,.46,.216,n);
            oval(d,CHALK,-.184,.243,.245,.152,.149,.073,6);
            d.pop();
            d.pop();
            bend(d,CANDLE,.193,1.978*s,.949,1.303,1.426*s,1.292,1.967,.624*s,.982,2.282);
            for(int j=0;j<4;j++){
                double b=j*PI/9-.147;
                double height=2.357*cos(b);
                d.push(s*1.848*sin(b),height,-.074).lean(-b*s).tip(-.26+j*.092);
                beam(d,j%2==0?SEA:TEAL,.591,.412,0,0,.698,0,.323,-3.642+j*.376);
                beam(d,j%2==0?SKY:PLUME,.311,.251,0,.213,.437,0,.38,-2.491+j*.26);
                if(fine)d.box(0,.273,1.1,.31,.21,.461,JADE);
                d.pop();
            }
        }
        // A red cork hangs vertically from the bill on a split wire.
        // Cancel the bill's nod before hanging the pendant.
        d.push(0,-1.52,7.528).tip(-.123-.164*(1-angle));
        d.box(0,-.835,0,.118,1.733,.126,GOLD);
        d.push(0,-3.119,0).tip(PI*.5);
        belt(d,1.711,20,BLOOD,CANDLE);
        d.pop();
        d.pop();
    }

    private static void wing(FairPaint d,int s,double t,boolean fine,boolean night){
        double u=drive(t),v=drive(t-19);
        double sweep=.022+.628*u;
        double bend=-.623+.311*v;
        d.push(s*1.811,5.108,.149).lean(s*sweep);
        beam(d,DEEP,1.298,2.011,0,0,0,s*6.912,2.731,.874);
        beam(d,GOLD,.427,.64,0,.885,.524,s*7.307,3.584,.958);
        for(int j=0;j<6;j++){
            double x=.61+j*1.156;
            // Enamel coverts on the shoulder.
            d.push(s*x,x*.417,.693+.069*j).lean(.273*s);
            feather(d,s,.61+j*.081,2.977+j*.539,2.008,j%2==0?TEAL:SEA,fine);
            if(fine)oval(d,GOLD,0,.114,.259,.161,.162,.151,6);
            d.pop();
        }
        d.push(s*6.887,2.709,.839).lean(s*bend);
        beam(d,OXIDE,.89,1.228,0,0,0,s*6.811,1.711,.119);
        beam(d,GOLD,.377,.394,0,.929,.384,s*6.743,2.299,.271);
        for(int j=0;j<8;j++){
            double x=.336+j*.82;
            double f=drive(t-2.55*j-16);
            d.push(s*x,x*.314,.097+j*.112).lean(s*(.31+.145*f+.137*j));
            feather(d,s,.979-j*.027,7.456-j*.266,1.371+j*.157,j%2==0?PLUME:TEAL,fine);
            d.pop();
        }
        d.push(0,0,.964).tip(PI/2);
        turn(d,12,STEEL,-.771,1.367,.311,1.244,.43,.934,.46,0);
        rim(d,.313,1.257,.281,.129,GOLD,12);
        turn(d,10,JADE,.334,.93,.51,.757,.787,.317,.827,0);
        d.pop();
        // Chain hangs freely from the underside of the elbow.
        d.push(-s*.986,-.842,.964).lean(-s*(sweep+bend));
        double hang=5.963+.62*u;
        d.box(0,-hang/2,0,.098,hang,.098,COPPER);
        d.push(0,-hang,0);
        turn(d,8,night?STAR:GOLD,1.226,0,.287,.412,-.58,.421,-1.252,0);
        rim(d,.353,.57,.243,.118,BRONZE,8);
        rim(d,-.592,.557,.242,.117,BRONZE,8);
        d.pop();
        d.pop();
        d.pop();
        d.pop();
    }
    static final int BRONZE=0xaa5e27;
    private static void feather(FairPaint d,int s,double r,double length,double curve,int ink,boolean fine){
        int n=fine?9:5;
        Vector3f left=null,right=null,shaft=null;
        for(int k=0;k<=n;k++){
            double a=k/(double)n;
            double x=s*(a*curve+.17*sin(a*PI)),y=-a*length,z=.131+.412*sin(PI*a);
            double w=r*(.719+.401*sin(PI*a))*min(1,(1-a)*4)+.046;
            var p=d.pos(x-w,y,z);
            var q=d.pos(x+w,y,z);
            var m=d.pos(x,y-.113,z+.269*(1-a));
            if(k>0){
                int base=a>.997?GOLD:a>.724?DEEP:a>.546?JADE:ink;
                d.panel(left,p,m,shaft,tone(base,221));
                d.panel(shaft,m,q,right,base);
                if(fine)d.thread(shaft,m,.047,a>.72?GOLD:CANDLE);
                if(fine && a<.7 && a>.3){
                    d.thread(left,m,.028,SKY);
                    d.thread(right,m,.028,SKY);
                }
            }
            left=p;right=q;shaft=m;
        }
    }

    /** Four white lashings cut through the dyed cork, visible from below. */
    static void belt(FairPaint d,double r,int n,int ink,int trim){
        for(int k=0;k<n;k++){
            double a=(k+.5)*PI*2/n;
            int color=k%(n/4)==0?trim:ink;
            d.push(0,0,0).yaw(a);
            double w=2*r*tan(PI/n);
            d.box(0,0,r*.872,w*1.027,r*.176,r*.317,color);
            d.box(0,0,r*.859,w*.952,r*.246,r*.216,color);
            d.box(0,r*.077,r*1.031,w*.944,r*.058,.047,trim);
            d.pop();
        }
    }
}
