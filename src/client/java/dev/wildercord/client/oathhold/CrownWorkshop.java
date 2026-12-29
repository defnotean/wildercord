package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;

/** A gilded festival sign, hung a little forward of its arch. A
 * carriage passes beneath the lowest pendulum at full swing. */
final class CrownWorkshop {
    private CrownWorkshop(){}
    static final int[] PAIR={-1,1};
    static final int BRIGHT=0xffdd67, LEMON=0xfffaab, VIOLET=0x7542cc, ROYAL=0x222567,
        INK=0x1d1531, HIBISCUS=0xf2215b, DAWN=0xff8555, CALYPSO=0x1fd7bb, PINE=0x104053;

    static int stripe(GuildLane l,int variant){
        int phase=(variant+l.style()/2)%3;
        return switch(l.road()){
            case 0->phase==0?HIBISCUS:phase==1?0xb92268:0xf04939;
            case 1->phase==0?0xb0142b:phase==1?0xdd4b21:0x8e0b21;
            case 2->phase==0?VIOLET:phase==1?0x187f84:0x5539a1;
            default->phase==0?0x12b8c9:phase==1?0x0b769d:0x13a58b;
        };
    }
    static int backing(int road){
        return switch(road){
            case 0->ROYAL;
            case 1->0x401c26;
            case 2->0x302057;
            default->0x082e45;
        };
    }
    /** A faceted diamond cabochon, mounted face out. */
    static void jewel(FairPaint d,double x,double y,double z,double w,double h,int light,int dark){
        d.push(x,y,z).scale(w,h,min(w,h)).lean(PI/4);
        d.box(0,0,0,1.44,1.44,.31,tone(GOLD,161));
        d.box(0,0,.16,1.368,1.368,.23,BRIGHT);
        d.box(0,0,.28,1.203,1.203,.112,dark);
        var p=d.pos(.13,.09,.69);
        var a=d.pos(.569,-.569,.336);
        var b=d.pos(.569,.569,.336);
        var c=d.pos(-.569,.569,.336);
        var e=d.pos(-.569,-.569,.336);
        d.panel(a,b,p,p,light);
        d.panel(b,c,p,p,brighten(light,123));
        d.panel(c,e,p,p,light);
        d.panel(e,a,p,p,dark);
        d.box(.21,.335,.59,.18,.112,.085,0xfffded);
        d.pop();
    }
    static void hang(FairPaint d,GuildLane lane,double t,int k){
        int r=lane.road();
        double y=6.91+(lane.light()-10)*.45;
        double u=.043*sin(t*.036),v=1.052+.077*cos(t*.056);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            double endX=r==3?.46:r==1?.937:.92;
            double endY=y+(r==0?.09:r==1?.55:r==2?-.07:1.11);
            double high=lane.light()+.543;
            double shift=s*u;
            if(r==1){
                chain(d,k,2.91,high,.1,endX+shift,endY,v-.24);
                chain(d,k,2.74,high,-.26,.33+shift,y+1.36,v-.41);
            }else{
                int silk=r==0?0x98244d:r==2?0x54317e:0x703527;
                bend(d,silk,.106,2.96,high,.1,2.24,high-.974,.49,endX+shift,endY,v-.23);
                bend(d,GOLD,.062,2.947,high+.174,.347,1.63,high-1.136,.69,.11+shift,y+1.206,v-.21);
                if(k>0){
                    for(int i=0;i<5;i++){
                        double f=.14*i;
                        d.box(2.24+(endX+shift-2.24)*f,high-.974+(endY-high+.974)*f,
                            .49+(v-.72)*f,.124,.137,.128,i%2==0?GOLD:BRIGHT);
                    }
                    tassel(d,stripe(lane,0),1.63,high-1.136,.69,.67,.085*sin(t*.06+s));
                }
            }
            d.pop();
        }
        d.push(u,y,v).lean(.037*sin(t*.04)).tip((r==3?.07:.247)+.026*cos(t*.058));
        switch(r){
            case 0 -> SummerQueen.fly(d,lane,t,k);
            case 1 -> ListsLion.roar(d,lane,t,k);
            case 2 -> BookOwl.study(d,lane,t,k);
            default -> BrineHorse.swim(d,lane,t,k);
        }
        d.pop();
    }
    /** Quadratic B-spline through the dressmakers' pins. Interpolate
     * the radius too, so a strip stays broad around a tight bend. */
    static void silk(FairPaint d,int color,double depth,int k,double... pin){
        int n=pin.length/4,steps=k==0?2:4;
        var path=new double[((n-2)*steps+1)*4];
        for(int i=1;i<n-1;i++){
            for(int j=0;j<steps;j++){
                double v=1.*j/steps,u=1-v;
                for(int f=0;f<4;f++){
                    int o=i*4+f;
                    double a=i==1?pin[o-4]:(pin[o-4]+pin[o])*.5;
                    double b=i==n-2?pin[o+4]:(pin[o]+pin[o+4])*.5;
                    path[((i-1)*steps+j)*4+f]=u*u*a+2*u*v*pin[o]+v*v*b;
                }
            }
        }
        System.arraycopy(pin,pin.length-4,path,path.length-4,4);
        stem(d,color,depth,k==0?4:6,path);
    }

    /** Alternate the planes of the hammered links. */
    static void chain(FairPaint d,int k,double x,double y,double z,double u,double v,double w){
        if(k==0){
            rod(d,0x783c21,.142,x,y,z,u,v,w);
            return;
        }
        double a=u-x,b=v-y,c=w-z,h=hypot(a,b),len=hypot(h,c);
        int n=max(3,(int)round(len/.247));
        d.push(x,y,z).lean(-atan2(a,b)).tip(atan2(c,h)).scale(1,len/n/.241,1);
        for(int i=0;i<n;i++){
            d.push(0,(i+.5)*.241,0).yaw(.22+PI*.5*i);
            int metal=i==0 || i==n-1?GOLD:0x8f522e;
            for(int s:PAIR){
                d.box(.089*s,0,0,.072,.317,.077,s>0?tone(metal,171):metal);
                d.box(0,.143*s,0,.193,.076,.082,brighten(metal,53));
            }
            d.pop();
        }
        d.pop();
    }
}
