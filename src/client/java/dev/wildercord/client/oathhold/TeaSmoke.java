package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** A moving bed of coals, loose sparks and successive eddies of smoke.
 * The five throats can be read from above the neighbouring roofs. */
final class TeaSmoke {
    private TeaSmoke(){}
    private static final int[][] OVENS={{0,0,46},{-13,-12,32},{13,-12,38},{-13,12,27},{13,12,35}};
    private static final int[] FLAME={0xa01910,0xe2270b,0xff6511,0xff9a16,0xffdc5a,0xffffae};
    private static final int[] SIDES={-1,1};

    static void plume(FairPaint d,double t,boolean white,boolean detailed,double trail){
        t=t%129;
        int count=detailed?17:10;
        int cold=white?0xe1f7ff:0x968588;
        int warm=white?0xfffee9:0xffe9d1;
        for(int i=0;i<count;i++){
            double v=(t+129*i/count)%129/129;
            double a=i*2.232+t*.009;
            double w=(.241+.876*pow(sin(PI*v),.65))*(1+.454*v)*(white?.53:1.36);
            w*=1-step(v,.74,1);
            double k=v*v,drift=trail*(.243*v+k*.81);
            double x=drift+sin(a+v*5)*v*2.3,y=v*(white?8.45:13.3);
            double z=.28*drift+cos(a+v*4)*v*2.15;
            d.push(x,y,z).yaw(.246*cos(a)).lean(.14*sin(3.4*v+a)).scale(w);
            d.box(0,0,0,1.71,1.254,1.73,brighten(cold,(int)(v*97)));
            d.box(.28,.48,.12,1.39,1.02,1.29,tone(warm,240));
            if(detailed){
                d.box(.187,.635,.311,.944,.954,1.151,warm);
                d.box(-.41,.167,.357,1.187,1.094,1.041,brighten(cold,92));
            }
            d.pop();
        }
    }

    static void pots(FairPaint d,double t,boolean close,boolean dark){
        for(int i=0;i<OVENS.length;i++){
            var q=OVENS[i];
            d.push(q[0],q[2]+1.83,q[1]);
            plume(d,t*(1+(i%3)*.036)+97*i,false,close,9.94+i*.478);
            d.pop();
        }
        if(!close)return;
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int i=0;i<OVENS.length;i++){
            var q=OVENS[i];
            for(int s:SIDES){
                if(i!=0 && signum(q[1])!=s)continue;
                d.push(q[0],2.731,q[1]+s*(i==0?5.517:4.517)).yaw(s>0?0:PI);
                hearth(d,t+17*i+24*s,i==0?2:1);
                d.pop();
            }
        }
        d.stallLight(dark);
        // Dry cups outside the south mouth before painting them.
        for(int i=0;i<7;i++){
            if(i==3)continue;
            d.push(4.74+(i%2)*.423,4.005,11+i*.647)
                .yaw(.127*i+.074*sin(t*.034+i)).scale(.751);
            CopperMoth.bowl(d,t+i,i%3==0,false);
            d.pop();
        }
    }

    private static void hearth(FairPaint d,double t,int r){
        double w=r+.45;
        for(int j=-r*5;j<=r*5;j++){
            double x=j*w/(r*5),pulse=sin(t*.286+j*1.133)+sin(t*.183-j*2.71);
            double h=(1.003+.342*pulse)*(1.04-.497*abs(x/w));
            double y=1.053+abs(.185*cos(t*.63+j));
            double rad=.18+.055*sin(t*.289+j*4);
            d.box(x,.323,.155,.432,.318,.357,FLAME[(j+20)%3]);
            d.push(x,.513,.16).lean(.157*cos(t*.189-j));
            for(int n=0;n<5;n++){
                double e=n/5.;
                double top=h*e;
                double k=rad*(1-e*.861);
                d.box(sin(j+e*7+t*.321)*e*.136,top,.058,k*2,h*.35,k,FLAME[4-n]);
            }
            d.pop();
            double p=(t+100+j*31)%47/47;
            d.box(x*.793+.354*sin(t*.164+j)*p,.64+y*p*1.51,.22+p*.417,.055,.13,.063,FLAME[3+(j+10)%3]);
        }
    }
}
