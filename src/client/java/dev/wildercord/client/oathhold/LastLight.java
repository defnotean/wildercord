package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Carving.*;

/** Last Light. The same creature above the organ and under a rider.
 * Sections run from the stock of the tail to the tip of the jaw. The
 * centre of buoyancy stays under the saddle as the flukes flex.
 */
final class LastLight {
    private LastLight(){}
    private static final int[] BOTH={-1,1};
    private static final int JEWEL=0x20daea,FROST=0xbaffff,EYE=0x0f1029,IVORY=0xffedcf,LILAC=0xd9c7dc,
        HAZE=0xb7a7c3,ROPE=0xe68132,NOON=0xfff5af,BLUE=0x2e74af;
    // Height, girth and backline in two-block intervals. Use a separate
    // width profile on the head for the broad, flattened rostrum.
    private static final double[] H={.31,.661,.83,1.03,1.39,1.83,2.37,2.896,3.433,3.831,4.063,
         4.293,4.327,4.36,4.402,4.512,4.329,3.813,3.197,2.476,1.421,.081};
    private static final double[] W={.526,.883,.911,1.121,1.553,1.927,2.493,2.911,3.399,3.779,4.162,
         4.531,4.726,4.84,4.763,4.655,4.25,3.871,3.37,2.64,1.675,.092};
    private static final double[] Y={1.167,.897,.26,-.37,-.81,-1.03,-1.09,-.976,-.684,-.421,-.16,
         -.013,0,.01,.122,.284,.477,.707,.917,1.104,1.308,1.507};
    private static double at(double[] series,double x){
        double i=max(0,min(series.length-1.0001,(x+24)*.5));
        int k=(int)i;
        return series[k]+(series[k+1]-series[k])*(i-k);
    }

    private static double wave(double x,double t,double stroke){
        double bend=max(0,-x-3)/21;
        return bend*bend*((2.81+2.1*stroke)*sin(t*(.084)+x*.202)+.767*sin(t*.041+x*.231))
            +max(0,x-4)*.041*sin(t*.071+.83);
    }

    static void swim(FairPaint d,double t,double stroke,boolean sea,boolean seat,boolean near){
        int steps=near?42:21,n=near?32:16;
        int midnight=sea?0x17386a:0x254786;
        int back=sea?0x27688c:0x3888cd;
        // Two rings suffice for the entire closed skin. Shade each
        // square independently and keep the same meridian at the seams.
        var first=new Vector3f[n];
        var next=new Vector3f[n];
        for(int k=0;k<=steps;k++){
            double x=-24+42.*k/steps;
            double y=at(Y,x)+wave(x,t,stroke);
            double h=at(H,x),r=at(W,x);
            double lip=x<7?-.576:-.576+min(1,(x-7)/8)*.607;
            for(int i=0;i<n;i++){
                double a=i*PI*2/n;
                double q=sin(a);
                double muscle=abs(q+.124)<.231?1.003:1;
                if(q<lip && x>=2 && (i&1)==1)muscle=1.024;
                next[i]=d.pos(x,y+h*q*muscle,r*cos(a)*muscle);
            }
            if(k>0)for(int i=0;i<n;i++){
                int j=(i+1)%n;
                double a=(i+.5)*PI*2/n,q=sin(a);
                boolean throat=q<lip;
                double gleam=.5+.5*cos(t*.113+x*.356+a);
                int facet=((i*71+k*37+i*k*11)&31)-15;
                int paint;
                if(throat){
                    paint=((i%3)==1 && x>-.1)?0xffdfa4:q<-.84?IVORY:LILAC;
                    if(x< -13)paint=sea?0x5cd6d7:0xabcffa;
                    if(near && x>2 && q>-.97 && i%3==2)paint=HAZE;
                    paint=tone(paint,236+facet);
                }else{
                    paint=q>.34?back:midnight;
                    paint=tone(paint,(int)(199+49*q+facet+10*gleam));
                    if(q<lip+.21 && x<8 && x> -23)paint=brighten(sea?0x086789:0x199dc2,(int)(gleam*57));
                    if(x>8 && q<=lip+.096)paint=0x242349;
                    if(q>.97 && x< -4)paint=0x2697bf;
                }
                d.panel(first[i],next[i],next[j],first[j],paint);
            }
            var old=first;first=next;next=old;
        }
        for(int s:BOTH){
            jaw(d,t,s,stroke);
            silk(d,t,s,stroke,near);
            flipper(d,t,s,stroke,near);
        }
        double y=wave(-10,t,stroke);
        d.push(-10,at(H,-10)+at(Y,-10)+y-.179,0).lean(.12*sin(t*.082));
        for(int i=0;i<6;i++){
            d.box(-i*.576,i*.475-.104,0,5.51-i*.75,1.091,1.301-i*.149,midnight);
            d.box(-i*.576,i*.475+.157,0,5.373-i*.721,.391,1.339-i*.15,back);
            d.box(-i*.946+2.596,i*.472+.137,0,.531,.709,1.339-i*.121,BLUE);
        }
        d.pop();
        double rise=at(Y,-22)+wave(-22,t,stroke);
        double pitch=atan2(at(Y,-20)+wave(-20,t,stroke)-rise,2.);
        d.push(-22,rise,0).lean(pitch);
        for(int s:BOTH)tail(d,t,s,pitch,sea);
        d.pop();
        crown(d,t,stroke,seat);
        if(seat)saddle(d);
        else frost(d,t,stroke);
    }

    private static void jaw(FairPaint d,double t,int s,double stroke){
        double y=wave(8,t,stroke);
        d.push(8.099,1.672+y,4.131*s).yaw(.166*s);
        d.box(-.082,.061,-.083*s,2.461,1.666,.464,0x15315c);
        d.push(0,0,.198*s).tip(PI*.5);
        rim(d,0,1.036,.273,.126,GOLD,14);
        turn(d,14,EYE,-.218,.01,-.146,.934,.161,.934,.212,.016);
        d.pop();
        d.box(.09,-.343,.41*s,1.342,.811,.144,0x934321);
        d.box(.156,-.058,.505*s,1.262,1.213,.17,EYE);
        d.box(.421,.326,.614*s,.497,.47,.12,FROST);
        d.box(-.231,-.228,.607*s,.16,.166,.137,0x669cfd);
        d.box(.162,-.765,.431*s,1.111,.162,.271,0xffc341);
        d.box(-1.165,0,.114*s,.77,.371,.379,GOLD);
        d.push(-.021,.061,.689*s);
        double blink=pow(.5+.5*cos(t*.043),155);
        if(blink>.11)d.box(0,.921-blink*.741,0,1.814,1.671*blink,.16,0x1d4482);
        d.pop();
        d.pop();
        // Smile follows the side of the rostrum as it narrows.
        for(int k=0;k<10;k++){
            double x=8.012+k;
            double v=.157+.146*k-.223*sin(.68*k);
            double u=.303+.146*k-.223*sin(.68*(k+1));
            double q=wave(x,t,stroke);
            double a=at(W,x)*sqrt(max(0,1-pow((v-at(Y,x))/at(H,x),2)));
            double b=at(W,x+1)*sqrt(max(0,1-pow((u-at(Y,x+1))/at(H,x+1),2)));
            rod(d,EYE,.232,x,v+q,(a+.053)*s,x+1,u+wave(x+1,t,stroke),(b+.047)*s);
        }
    }

    private static void silk(FairPaint d,double t,int s,double stroke,boolean near){
        double lastX=-22,lastY=0,lastZ=0;
        for(int j=0;j<=56;j++){
            double x=-21+j*.502;
            double h=at(H,x);
            double phase=x*.409+.072*s;
            double offset=.146+.207*sin(phase)+.243*cos(phase*1.431);
            if(x>4)offset=.28-.194*sin((x-4)*.876);
            double r=at(W,x)*sqrt(1-offset*offset)+.049;
            double y=at(Y,x)+wave(x,t,stroke)+h*offset;
            if(j>0)rod(d,j%3==1?CANDLE:GOLD,.087,lastX,lastY,lastZ,x,y,s*r);
            if((j+4)%9==0 || j==30){
                d.push(x,y,(r+.082)*s).scale(j==30?.964:.689);
                d.box(0,0,0,.226,2.031,.211,GOLD);
                d.box(0,0,0,1.497,.197,.211,GOLD);
                d.push(0,0,s*.064).lean(PI*.25);
                d.box(0,0,0,.682,.682,.231,CANDLE);
                d.box(0,0,.156*s,.277,.277,.156,FROST);
                d.pop();d.pop();
            }
            if(near && j%2==0 && x<5){
                double m=-.396+.131*sin(phase*2+t*.124);
                double a=at(W,x)*sqrt(1-m*m);
                double b=at(Y,x)+wave(x,t,stroke)+h*m;
                d.push(x,b,s*(a+.099)).lean(.35);
                d.box(0,0,0,.346,.443,.318,JEWEL);
                d.box(.059,.091,.13*s,.121,.184,.136,FROST);
                d.pop();
            }
            lastX=x;lastY=y;lastZ=s*r;
        }
    }

    private static void flipper(FairPaint d,double t,int s,double stroke,boolean near){
        d.push(3.566,-.677,4.12*s).yaw(-s*.517).tip(s*(.228+.28*cos(t*.081+s*.3)+stroke*.148));
        d.push(0,0,s*1.486).tip(PI/2);
        turn(d,14,LILAC,-1.312,1.219,1.38,1.299);
        for(double x:new double[]{-.817,.14,.911})rim(d,x,1.468,.473,.146,GOLD,14);
        d.pop();
        for(int j=0;j<14;j++){
            double z=1.768+j*.884;
            double f=j/14.;
            double w=2.203+2.166*sin(f*PI)-1.603*f*f;
            double x=-pow(f,1.57)*3.395;
            double y=-.786*sin(f*PI)+f*f*(1.519+.764*cos(t*.093+s*.233));
            d.push(x,y,z*s).yaw(-s*(.011+.43*f)).tip(-s*f*f*.371);
            d.box(0,0,0,w,1.15-.754*f,1.38,IVORY);
            d.box(0,.188,0,w*.739,1.148-.813*f,1.422,j%3==2?0xf2dddf:LILAC);
            d.box(0,-.259,.019*s,w*.611,1.01-.726*f,1.321,0xffd098);
            d.box(.482*w,.07,0,.356,.618-.429*f,1.294,NOON);
            if(near && j<12){
                d.box(-.511*w,.096,0,.505,.582,1.112,HAZE);
                d.box(-.559*w,.059,0,.268,.395,.928,FROST);
            }
            d.pop();
        }
        d.pop();
    }

    private static void tail(FairPaint d,double t,int s,double pitch,boolean sea){
        double turn=.117+.213*sin(t*.094+.09*s);
        d.push(-.497,0,.292*s).tip(-s*turn);
        for(int i=0;i<14;i++){
            double v=i/14.,z=i*.736;
            double x=.324-2.762*v*v;
            double y=-.561*sin(v*PI*1.43);
            double width=3.919+3.498*sin(v*PI)-3.96*v;
            d.push(x,y,s*z).yaw(-.48*s*v);
            d.box(0,0,0,width+.147,.936-.53*v,1.107,sea?0x153453:0x255089);
            d.box(width*.45,.124,0,width*.15,.994-.661*v,.874,BLUE);
            for(int k:BOTH){
                d.box(-width*.183,.421*k,0,width*.239,.29,.919,0x0b8ca4);
                d.box((-.07+sin(v*9)*.044)*width,.503*k,0,width*.153,.206,.856,JEWEL);
                d.box(.413*width,.235*k,0,.127,.334,.944,GOLD);
            }
            d.pop();
        }
        d.push(-2.296,.582,s*9.92).tip(s*turn).lean(-pitch+.16*sin(t*.094+s*.27));
        d.box(0,0,0,.849,.731,.759,GOLD);
        for(int i=0;i<3;i++)d.box(0,-.461-i*.477,0,i%2==0?.338:.17,.582,i%2==1?.39:.22,ROPE);
        turn(d,8,ROPE,-2.31,.813,-1.775,.394,-1.443,.175);
        turn(d,8,CANDLE,-3.44,.486,-3.264,.62,-2.413,.62,-2.091,.491);
        for(int k:BOTH)for(int h:BOTH)d.box(.52*k,-2.829,.517*h,.193,1.279,.187,GOLD);
        rim(d,-2.277,.822,.271,.081,GOLD,10);
        rim(d,-3.391,.768,.336,.079,GOLD,10);
        d.box(0,-3.831,0,.429,.639,.447,ROPE);
        d.pop();
        d.pop();
    }

    private static void crown(FairPaint d,double t,double stroke,boolean seat){
        // A sun glass. Turn the face down the nose, with the points
        // low when carrying passengers to keep the horizon clear.
        d.push(10.756,4.36+wave(10.756,t,stroke),0).yaw(PI/2).scale(seat?.772:1);
        d.box(0,-.238,1.163,3.916,.673,1.698,ROPE);
        d.box(0,.032,1.268,3.583,.416,1.891,GOLD);
        for(int s:BOTH){
            bend(d,GOLD,.425,0,0,2.092,2.627*s,.1,1.11,3.7*s,-.611,-1.636,3.252*s,-.412,-3.835);
            rod(d,ROPE,.47,2.57*s,-.044,1.06,1.772*s,-1.166,1.176);
            d.push(s*2.87,-.174,.414).lean(PI/4);
            d.box(0,0,0,.966,.98,.77,GOLD);
            d.box(.103,0,.339,.573,.61,.619,JEWEL);
            d.pop();
            rod(d,GOLD,.183,2.604*s,0,1.101,3.482*s,1.391,-.386);
            d.box(3.443*s,1.423,-.393,.469,.463,.472,CANDLE);
        }
        for(int j=0;j<18;j++){
            double a=j*PI/18,b=a+PI/18;
            rod(d,GOLD,.257,2.697*cos(a),2.317*sin(a),.32,2.697*cos(b),2.317*sin(b),.32);
            if((j&1)!=0){
                double r=j==9?4.54:3.642;
                rod(d,GOLD,.298,2.659*cos(a),2.312*sin(a),.32,r*cos(a),r*sin(a),.32);
                d.box(r*cos(a),r*sin(a),.32,.284,.496,.418,CANDLE);
            }
        }
        d.push(0,1.106,1.708).lean(PI/4);
        d.box(0,0,0,2.341,2.341,1.361,ROPE);
        d.box(0,0,.619,2.121,2.121,.464,GOLD);
        d.box(0,0,.887,1.492,1.492,.367,JEWEL);
        d.box(.288,.154,1.102,.857,.712,.217,FROST);
        d.pop();
        d.pop();
    }

    private static void frost(FairPaint d,double t,double stroke){
        // The blue tongues travel back along the spine with each kick.
        for(int s:BOTH)for(int k=0;k<9;k++){
            double moment=(t*.0191+k*.626+s*.137)%1;
            double x=(k<5?8.131-k*.731:-12.317-(k-5)*1.786)-moment*1.222;
            double y=wave(x,t,stroke)+at(Y,x);
            double r=sin(moment*PI);
            double arc=cos(t*.157+s+k*3.637);
            d.push(x,y+.867*at(H,x),s*at(W,x)*.465).scale((.086+.718*r)*(k<5?1.131:.713));
            bend(d,0x168eae,.557,.222,-.217,0,-.339,.732,0,-1.217,1.226,.181,-1.614+.236*arc,1.938,0);
            bend(d,JEWEL,.313,.431,-.191,.225*s,-.381,.726,.364*s,-1.298,1.241,.478*s,
                 -1.614+.284*arc,1.966,.15*s,-2.163,2.341,.11);
            rod(d,FROST,.159,-.121,.498,.53*s,-.911,.928,.591*s);
            d.pop();
        }
    }

    private static void saddle(FairPaint d){
        d.box(-.265,3.427,0,9.427,1.547,7.631,0x48294e);
        d.box(-.288,4.202,0,9.682,.331,7.96,GOLD);
        for(int s:BOTH){
            double k=s>0?2.603:-3.126;
            d.box(k,4.521,0,3.644,.482,4.372,0x402357);
            d.box(k-.043,4.806,0,3.362,.307,4.119,0x783771);
            d.box(k-1.719,5.429,0,.502,1.991,4.32,0x361d4d);
            d.box(k-1.72,6.411,0,.533,.255,4.481,GOLD);
            d.box(-.247,4.932,s*3.494,9.881,.262,.284,GOLD);
            for(int x:new int[]{-5,0,4}){
                d.box(x,4.962,3.508*s,.39,1.833,.382,ROPE);
                d.box(x,5.913,3.508*s,.601,.59,.598,CANDLE);
            }
            d.push(-.71,2.638,s*4.619).tip(.307*s);
            d.box(0,0,0,3.898,2.693,.293,0x381348);
            d.push(0,-1.161,0).lean(PI/4);
            d.box(0,0,0,2.735,2.735,.298,0x381348);
            d.pop();
            d.push(0,-.34,.198*s).yaw(s<0?PI:0);
            sun(d,1.32,8);
            d.pop();
            d.pop();
        }
    }
}
