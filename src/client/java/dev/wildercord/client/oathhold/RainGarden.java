package dev.wildercord.client.oathhold;

import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Personal weather for a single tree. The hat stays where the first
 * visitor left it and the tree remembers the bloom on later visits. */
final class RainGarden {
    private RainGarden(){}
    private static final int BLUE=0x315598,MILK=0xffedc5,DEW=0x92dfff,SUN=0xff8121,PINK=0xff9ada;
    static void draw(FairPaint d,double t,int book,double age,boolean near){
        if((book&HAT)==0)return;
        boolean bloom=(book&BLOOM)!=0;
        double down=age<0?0:span(age,0,21,136,175);
        double flowers=bloom && age>=0?step(age,36,120):bloom?1:0;
        d.push(-12,1.559,3);
        turn(d,18,MILK,0,.62,.076,.665,.127,.633,.148,.339,.391,.311,.529,.252,.557,0);
        rim(d,.216,.35,.119,.032,BLUE,18);
        d.push(-.251,.241,.243).yaw(-.75);
        for(int j=0;j<5;j++){
            d.push(0,0,0).lean(j*2*PI/5);
            d.box(0,.083,.081,.081,.107,.075,PINK);
            d.pop();
        }
        d.box(0,0,.128,.078,.078,.051,SUN);
        d.pop();
        if(down>0){
            double u=step(age,12,43);
            oval(d,DEW,0,.711+(1-u)*5.23,0,.175,.219,.177,10);
            for(int i=0;i<4;i++){
                double a=(t*.024+.25*i)%1;
                rim(d,.061,a*2.346,.021,.039,DEW,26);
            }
        }
        d.pop();
        if(down>0){
            d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            for(int j=0;j<27;j++){
                double a=2.399*j;
                double r=down*(1.997+sqrt(j)*1.66);
                double y=25.617+sin(a*4.317)*1.729+.316*cos(t*.079+3*j);
                d.push(-14+r*cos(a),y,-1+r*sin(a)*.616).scale(.472+down*.67);
                oval(d,j%3==0?0xaed7eb:0xffefeb,0,0,0,3.374,1.981,2.823,8);
                d.pop();
            }
            int n=near?383:194;
            for(int j=0;j<n;j++){
                double a=2.39996*j;
                double r=13.119*sqrt(j/(double)n);
                double f=(.328147*j+age*.039)%1;
                double x=-14+cos(a)*r+1.093*f;
                double y=(1-f)*23.41+.719;
                double z=.818+sin(a)*r*.613;
                if(!(y<22*down))continue;
                d.line(x,y,z,x+.047,y-.926,z,.019,j%3==0?MILK:DEW);
                if(near && f>.92){
                    double q=.314*(f-.92)/.08;
                    d.box(x,.591,z,q,.016,.067,DEW);
                    d.box(x,.591,z,.061,.016,q,DEW);
                }
            }
        }
        if(flowers<=0 || !near)return;
        for(int j=0;j<49;j++){
            double a=2.39996*j;
            double x=-13.44+cos(a)*(5+j%9);
            double z=sin(a)*6.212-.382;
            double y=1.98+9.87*(1-(t*.0042+.13611*j)%1);
            d.push(x+sin(t*.053+3*j),y,z).yaw(t*.019+j).lean(a+t*.042).scale(flowers);
            for(int i=0;i<5;i++){
                d.push(0,0,0).lean(2*PI*i/5);
                d.box(0,.119,0,.132,.177,.047,j%4==0?PINK:MILK);
                d.pop();
            }
            d.box(0,0,0,.083,.083,.094,GOLD);
            d.pop();
        }
    }
}
