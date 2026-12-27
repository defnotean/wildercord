package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** The letter bell. The hammer lags the body when the gears reverse. */
final class BlackBirds {
    private BlackBirds(){}
    private static final int WHITE=0xfff8e6,SILVER=0x9dabc6,SHALE=0x383751;
    private static final int[] BOTH={-1,1};
    // Perches outside the attic windows. Upper birds circle the
    // bell while lower birds take turns carrying the messages up.
    private static final int[][] ROOSTS={{-12,16,10},{13,25,9},{-12,32,-3},{9,16,-13},{-7,23,-12},
        {-14,10,-12},{14,12,-8},{3,12,13},{-8,28,12},{10,36,-7}};

    static void post(FairPaint d,double t,boolean close,double bath){
        double h=t%444;
        double weight=span(h,0,17,92,155),phase=PI*h/27;
        d.push(0,35.28,0).lean(weight*.367*sin(phase));
        d.box(0,-.154,0,5.992,.841,1.25,STEEL);
        for(int s:new int[]{-1,1}){
            d.box(s*2.287,-.17,0,.389,1.105,1.421,GOLD);
            d.box(s*.582,-1.29,0,.289,2.37,.419,COPPER);
            d.box(s*2.36,-2.171,0,.137,4.08,.183,OXIDE);
        }
        int n=close?48:24;
        turn(d,n,DARK,-7.182,3.387,-6.317,2.712,-4.08,1.971,-2.5,1.803,-2,0);
        turn(d,n,0xffba31,-7.182,3.384,-7.143,3.725,-6.753,3.475,-6.26,3.052,
            -5.263,2.611,-3.234,2.339,-2.366,2.155,-1.816,1.615,-1.743,.732,-1.18,.574,-1.031,0);
        rim(d,-7.064,3.73,.249,.096,CANDLE,n);
        rim(d,-6.317,3.182,.184,.094,OXIDE,n);
        rim(d,-6.11,3.063,.132,.091,GOLD,n);
        rim(d,-3.206,2.41,.214,.095,COPPER,n);
        rim(d,-2.379,2.226,.215,.111,CANDLE,n);
        for(int i=0;i<14;i++){
            d.push(0,0,0).yaw(i*PI/7);
            d.line(-.48,-3.582,2.373,0,-3.988,2.518,.098,COPPER);
            d.line(0,-3.988,2.518,.48,-3.582,2.373,.098,COPPER);
            d.box(0,-4.828,2.597,.271,.285,.169,CANDLE);
            d.pop();
        }
        d.push(0,-2.72,0).lean(.366*weight*sin(phase+1.323));
        turn(d,16,STEEL,-5.125,.127,-.81,.121);
        turn(d,16,COPPER,-5.643,0,-5.425,.41,-5.159,.543,-4.892,.463,-4.717,.173,-4.66,0);
        d.pop();
        d.pop();
        int flock=close?27:14;
        for(int i=0;i<flock;i++){
            int c=i%10;
            var perch=ROOSTS[c];
            double j=(t+167*i)%673,sign=signum(perch[2]);
            double u=perch[0]+(i<10?1:-1)*sign,z=perch[2]+sign*2.13;
            double y=perch[1]+3.013;
            double taking=step(j,19,83),back=1-step(j,251,322);
            double flight=taking*back,arc=step(j,51,286)*2*PI;
            double dist=18+(i%4)*1.87,angle=arc+atan2(u,z);
            double a=sin(angle)*dist,b=cos(angle)*dist;
            double lift=span(j,12,23,317,332);
            if(i>=20){
                u=17.8*cos(t*.029+i*1.27);
                z=18.46*sin(t*.029+i*1.27);
                y=41+(i%3)*1.37+4*sin(t*.062+i);
                angle=-t*.029-i*1.27;
                lift=1;flight=0;
            }
            double beat=sin(t*(.539+i%3*.056)+i*2.27);
            // Clear the roof of the roost before closing in on the spire.
            double jump=span(j,12,42,285,331);
            double high=i>=20?y:y+flight*(18-y*.34)+jump*(3.4+1.1*sin(t*.217+i));
            double face=i>=20?angle:PI*.5*(1-sign)+step(j,37,71)*
                (1-step(j,268,320))*(angle+PI*.5-PI*.5*(1-sign));
            d.push(u+(a-u)*flight,high+.084*beat*lift,z+(b-z)*flight+sign*1.43*(jump-flight))
                .yaw(face).lean(-.265*lift).tip(-.218*lift);
            if(close && c%3==0 && i<10 && lift<.005){
                Pigeon.perch(d,(i*3+4)%16,t,.14,.5,-1,true,false);
            }else bird(d,i,lift,beat);
            d.pop();
        }
        if(close){
            for(int s:BOTH){
                // Small brass foot rings and waist-height cups beside
                // the public landing, visible without climbing a roof.
                double dip=span(bath,4,16,58,77);
                double hop=span(bath,0,7,10,17)+span(bath,58,65,72,78);
                d.push(4*s,3.003,10).yaw(.876*s);
                CopperMoth.bowl(d,t,true,false);
                if(dip>0){
                    double a=.245+.014*sin(bath*.76);
                    d.box(0,a,0,.392,.054,.396,0x4bced9);
                    for(int i=0;i<7;i++){
                        double f=((bath*2.33+i*5)%17)/17;
                        double r=.127+f*.58;
                        d.box(sin(i*2.33)*r,a+1.14*f*(1-f),cos(i*2.33)*r,.05,.081,.055,0x92f6ff);
                    }
                }
                d.pop();
                d.push((3+dip*.989)*s,3.003+dip*(.193+.047*sin(bath*.42))+.581*hop,10.037)
                    .yaw(-.46*s+dip*sin(bath*.076)).lean(.106*sin(bath*.483)*dip);
                Pigeon.perch(d,s<0?2:4,t,.29,-s*.541,-1,false,false);
                d.pop();
            }
        }
    }

    private static void bird(FairPaint d,int i,double lift,double beat){
        int coat=i%4==1?SILVER:i%3==0?0xb88356:WHITE;
        d.push(0,.333,0);
        d.box(0,0,0,.369,.353,.573,coat);
        d.box(0,.137,.249,.303,.481,.263,i%4==1?0x347d81:coat);
        d.box(0,.328,.334,.286,.265,.279,coat);
        d.box(0,.267,.532,.096,.082,.192,COPPER);
        d.box(0,-.046,-.436,.334,.08,.354,tone(coat,187));
        for(int s:BOTH){
            d.box(s*.135,.357,.375,.039,.054,.053,SHALE);
            d.box(s*.071,-.214,.021,.06,.24,.076,COPPER);
            d.push(s*.163,.081,.112).yaw(s*1.21*(1-lift)).lean(s*(lift*(.27+beat*.893)-.197));
            d.box(s*.202,0,-.084,.48,.111,.447,coat);
            d.push(s*.425,0,-.01).lean(s*lift*(-.287-.571*cos(beat)));
            double outward=.09+.317*lift;
            d.box(s*outward*.5,0,-.141,outward,.088,.398,tone(coat,186));
            d.box(s*outward,0,-.234,.143,.079,.298,i%3==1?SHALE:WHITE);
            d.pop();
            d.pop();
        }
        d.pop();
    }
}
