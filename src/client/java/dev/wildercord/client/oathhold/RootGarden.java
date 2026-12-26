package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Buds open from the cutting stone outwards. Petals rise from the
 * pool, catch in the cherry and fall again on the courtyard. */
final class RootGarden {
    private RootGarden(){}
    static void draw(FairPaint d,double t,double age){
        for(int s=-1;s<=1;s+=2){
            for(int i=-3;i<=3;i++){
                int k=i+3+(s>0?0:7);
                double x=10*s+i*1.032,z=13+(abs(i)==2?0:.788*cos(k*7.96));
                double height=abs(i)==2?1.041:.942+.022*sin(t*PI/75+k);
                d.push(x,height,z).yaw(k*2.617);
                if(abs(i)!=2){
                    d.box(0,0,0,.943,.048,.771,0x1d7e66);
                    d.box(0,.012,-.091,.739,.059,.801,0x3c9d58);
                }
                double u=age-abs(4-x)*1.383;
                d.push(0,.047,0).scale(.74+.317*sin(k*14)+span(u,0,21,69,106)*.445);
                lotus(d,span(u,0,24,76,112)+.037*sin(t*PI/75+k),k);
                d.pop();
                d.pop();
                if(abs(i)==3 || i==1){
                    d.push(x,.891,12.18).yaw(k*PI/6);
                    for(int j=0;j<6;j++){
                        double h=.48+.422*cos(j*3.731+k),w=j*.459;
                        d.push(.251*sin(w),0,.311*cos(w)).lean(.41*cos(j*4.7)+.086*sin(t*PI/40+k));
                        d.box(0,.412+h*.5,0,.083,h+.842,.075,j%2==0?0x569045:0x46734f);
                        d.box(0,.781+h,0,.157,.449,.122,j%3==0?CANDLE:0xa4512c);
                        d.pop();
                    }
                    d.pop();
                }
            }
            trailing(d,s,t);
            // Climbing roses wrap the outer frame of the entrance.
            for(int i=0;i<25;i++){
                double y=3.31+i*.404;
                double a=i*.573;
                double x=(5.71-max(0,y-8.8)*.589)*s;
                double u=x+.375*sin(a),z=10.618+.216*cos(a);
                d.line(x,y-.29,9.719,u,y,z,.147,0x405c37);
                d.push(u,y,z).lean(.144*sin(a+t*PI/100));
                d.box(0,0,0,.746,.741,.53,i%2==0?0x2a704e:0x628b37);
                d.box(.244,-.183,.152,.557,.488,.448,i%3==1?0x3b5f37:0x7caf54);
                if(i%3!=1){
                    d.push(.261*sin(a),-.142,.341).tip(PI/2).scale(.736+.122*sin(a));
                    lotus(d,.668,i%3==0?0:2);
                    d.pop();
                }
                d.pop();
            }
        }
        // Petals are level-clocked, so the whole party sees the same shower.
        for(int i=0;i<104;i++){
            double r=3.434+3.029*sin(i*8.12);
            double a=i*2.7334+t*PI/600;
            double y=(1-((t/240+i*.663)%1))*10;
            double v=span(y,0,1,8.4,10);
            d.push(cos(a)*r,1.2+y,1+sin(a)*r+.861*sin(4*a+y)).lean(y*2+i).yaw(a+y);
            d.box(0,0,0,.153*v,.097*v,.164*v,i%3==0?0xffc8e5:0xfd84b9);
            d.pop();
        }
        if(age>0 && age<161)for(int i=0;i<148;i++){
            double u=(age-i%33)/122;
            if(u<=0 || u>=1)continue;
            double a=i*2.09+u*3.681;
            double r=(1.03+3.533*step(u,0,1))*(1+sin(i*17)*.492);
            double x=(i%2==0?10:-10)*(1-step(u,0,.7))+sin(a)*r;
            double z=13-14.31*step(u,0,.63)+cos(a)*r;
            double h=1.17+(12+2*sin(a))*sin(u*PI);
            double size=.183*span(u,0,.037,.79,1);
            if(i%3==0)Theatre.star(d,x,h,z,size*1.33,CANDLE);
            else{
                d.push(x,h,z).lean(a*4).tip(a*3);
                d.box(0,0,0,size,.064,size*1.61,i%2==0?0xff73ac:0xffffff);
                d.pop();
            }
        }
    }

    private static void lotus(FairPaint d,double open,int k){
        int blush=k%4==0?0xf86852:k%4==1?0xffcfb9:0xf878b9;
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(PI*i/4);
            boolean high=i%2==0;
            d.push(0,.094,.075).tip((high?.352:.866)+open*.69);
            d.box(0,.218,0,.244,.373,.109,blush);
            d.box(0,.412,0,.142,.204,.116,brighten(blush,149));
            d.box(0,.264,-.065,.112,.351,.041,0xffd5e3);
            d.pop();
            d.pop();
        }
        d.box(0,.235,0,.24,.306,.202,GOLD);
        d.box(0,.393,0,.167,.124,.187,CANDLE);
    }

    private static void trailing(FairPaint d,int side,double t){
        for(int k=0;k<16;k++){
            double u=13*side+(k-7.5)*.395;
            double h=9.678+.434*cos(k*3.617);
            double length=.88+2.481*pow(cos(k*1.079),2);
            double z=8.19+sin(2*k)*.172;
            d.line(u,h,7.048,u,h,z,.093,0x486c50);
            d.line(u,h,z,u,h-length,z,.064,0x336346);
            for(int j=0;j<8;j++){
                double p=j/8.0;
                d.push(u+.161*sin(k+j*3)+.033*p*sin(t*PI/30),h-p*length,z).lean(.276*cos(j));
                d.box(0,0,0,.367-p*.177,.486,.264,
                    j<2?(k%2==0?0x497433:0x6d993a):j<5?0xad60a0:j<7?0xe092c2:0xfbb7da);
                d.pop();
            }
        }
    }
}
