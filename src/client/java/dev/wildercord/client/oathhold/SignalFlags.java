package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Daybreak;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Lever, painted panels, counterweight and two-sided pennants. One
 * raised arm, the other, the first again and both for the return. */
final class SignalFlags {
    private SignalFlags(){}
    static final int[] BOTH={-1,1};
    static final int MILK=0xfff3dc,CRIMSON=0xc7272a;
    private static double lift(double t,int s){
        int tick=(int)floor(t);
        if(!Daybreak.arm(tick,s))return 0;
        double phase=t%Daybreak.TURN%Daybreak.BEAT;
        return span(phase,0,12,39,53)+.022*sin(phase*.87)*span(phase,8,13,15,22);
    }
    static void hall(FairPaint d,double t,int pages,double dx,boolean near){
        double f=dx>0?1:-1;
        d.push(0,24.974,0).yaw(f<0?PI:0);
        d.box(0,-.65,0,.23,2.9,.23,COPPER);
        star(d,2.617);
        d.pop();
        for(int s:BOTH){
            lever(d,t,s,near);
            if(s*dx>1.6 || near){
                d.push(0,0,0).yaw(s>0?0:PI);
                badge(d,near);
                banners(d,t);
                d.pop();
            }
        }
        if(near)keys(d,pages,t);
    }
    private static void star(FairPaint d,double r){
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI/4);
            double h=r*(i%2==0?1:.696);
            var a=d.pos(-r*.158,r*.144,0);
            var b=d.pos(0,h,0);
            var c=d.pos(r*.158,r*.144,0);
            var e=d.pos(0,r*.073,r*.173);
            var v=d.pos(0,r*.073,-r*.173);
            d.panel(a,b,b,e,i%2==0?CANDLE:GOLD);
            d.panel(e,b,b,c,i%2==0?COPPER:RUSSET);
            d.panel(v,b,b,a,GOLD);
            d.panel(c,b,b,v,OXIDE);
            d.pop();
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,12,GOLD,-r*.226,0,-r*.181,r*.101,r*.181,r*.101,r*.226,0);
        d.pop();
    }

    private static void lever(FairPaint d,double t,int s,boolean near){
        double v=lift(t,s);
        double a=s*(.012+.8*v);
        d.push(10*s,23.497,0);
        for(int k:BOTH){
            d.push(0,0,k*2.44).lean(a);
            d.box(2.64*s,0,0,7.76,.756,.49,RUSSET);
            for(int m=0;m<7;m++){
                double x=s*(m+.032);
                d.box(x,0,0,.997,.575,.552,m%2==0?CRIMSON:MILK);
                d.box(x,-.27,0,.996,.087,.57,m%2==0?0x871f2b:ASH);
            }
            d.box(-s*.984,0,0,1.03,.98,.636,STEEL);
            d.box(-s*1.232,0,0,.341,1.1,.671,COPPER);
            d.box(s*6.434,0,0,.307,.84,.761,GOLD);
            d.push(0,0,k*.196).tip(k*PI/2);
            turn(d,near?20:10,STEEL,-.51,1.01,.441,1.01,.455,.94);
            rim(d,.416,.96,.332,.107,COPPER,near?20:10);
            turn(d,12,OXIDE,.589,.774,.60,.74,.602,0);
            turn(d,10,GOLD,.603,.413,.88,.378,1.029,.17,1.03,0);
            d.pop();
            if(near)for(int j=0;j<10;j++){
                d.push(0,0,k*.814).lean(PI*j/5+v*.58);
                d.box(0,.603,0,.129,.129,.099,CANDLE);
                d.pop();
            }
            d.pop();
        }
        double u=s*6.443*cos(a),y=6.443*s*sin(a);
        d.box(u,y,0,.34,.35,5.386,STEEL);
        d.line(0,0,0,u,y,0,.222,GOLD);
        for(int k:BOTH)d.line(k*1.36,-4.16,0,0,0,0,.129,STEEL);
        // Fabric is carried by the outer crossbar and follows the wind,
        // even while the lever turns beneath it.
        d.push(u,y,0);
        d.box(0,-.83,0,.153,2.4,.147,COPPER);
        for(int j=0;j<16;j++){
            double x=j*.55,r=x+.55;
            double h=1.97-j*.103;
            double left=-.21*x+sin(t*.113-j*.32)*j*.041;
            double right=-.21*r+sin(t*.113-(j+1)*.32)*(j+1)*.041;
            double z0=sin(t*.13-.61*j+s)*min(1,j*.1),z1=sin(t*.13-.61*(j+1)+s)*min(1,(j+1)*.1);
            d.panel(d.pos(s*x,left,z0),d.pos(s*r,right,z1),d.pos(s*r,right-h+.103,z1-.041),
                d.pos(s*x,left-h,z0-.041),tone(j/2%2==0?MILK:CRIMSON,231+(int)(sin(j*.62-t*.13)*21)));
            d.line(s*x,left,z0,s*r,right,z1,.043,ASH);
        }
        d.pop();d.pop();
    }

    private static void badge(FairPaint d,boolean close){
        // A gilded ship on the sea-blue gable. The hull sits in front
        // of the centre strake. Everything above it is clear of the roof.
        d.push(0,14.293,5.704);
        d.box(0,.232,0,5.533,.31,.196,GOLD);
        for(int i=0;i<3;i++){
            d.box(0,.014-.177*i,0,5.075-.59*i,.189,.27, i==1?RUSSET:COPPER);
        }
        for(int s:BOTH){
            d.line(1.97*s,-.18,.15,3.01*s,.774,.15,.092,CANDLE);
            d.line(2.43*s,.883,0,.462*s,3.427,0,.039,GOLD);
            d.box(1.536*s,1.763,0,.132,3.08,.157,GOLD);
            for(int i=0;i<5;i++){
                double h=.282+i*.458;
                double wide=1.57-.042*i*i;
                d.box(s*1.595,.682+h,0,wide,.493,.24,i==1?WAX:MILK);
            }
            double x=1.8*s,y=-.52;
            for(int i=1;i<=22;i++){
                double t=i*.226;
                double r=i<7?1.0:.99-(i-7)*.048;
                double a=s*(2.387+sin(t-1.13)*r+.517);
                double b=.242-cos(t-1.13)*r;
                d.line(x,y,.18,a,b,.18,.074,i%5==0?CANDLE:GOLD);
                x=a;y=b;
            }
        }
        d.box(0,2.62,.213,.137,4.96,.221,GOLD);
        d.box(0,3.899,.176,1.779,.08,.12,OXIDE);
        d.box(0,3.35,.287,1.16,.995,.107,CANDLE);
        d.box(0,2.291,.383,1.758,.921,.118,MILK);
        d.box(0,1.106,.327,1.887,1.063,.147,WAX);
        d.line(-.867,1.892,.243,-.623,3.864,.192,.049,COPPER);
        d.panel(d.pos(0,4.283,0),d.pos(1.271,4.621,0),d.pos(.938,4.814,0),d.pos(0,4.94,0),CRIMSON);
        if(close)for(int j=-5;j<=5;j++)d.box(j*.394,.082,.156,.169,.143,.072,DEEP);
        d.pop();
    }
    private static void banners(FairPaint d,double t){
        for(int s:BOTH){
            double x=7.49*s;
            d.box(x,10.26,6.671,3.775,.168,.164,OXIDE);
            for(int i=0;i<7;i++){
                double u=(i-3)*.412,h=6.63-abs(u)*1.343;
                double a=6.73+.164*cos(i*.658);
                double b=a+.419+.288*sin(t*.067+i*.63+s);
                int color=abs(i-3)==3?GOLD:i==3?MILK:i%2==0?0xc22e31:0x98102a;
                d.panel(d.pos(x+u-.236,10.23,a),d.pos(x+u+.236,10.23,a),
                    d.pos(x+u+.224,10.23-h,b),d.pos(x+u-.224,10.23-h,b),color);
                d.box(x+u,10.23-h,b,.46,.216,.131,GOLD);
                d.box(x+u,9.742,a+.053,.427,.118,.096,OXIDE);
            }
        }
    }
    private static void keys(FairPaint d,int pages,double time){
        // Looking north at the console, the height of each painted
        // blade is legible from both the quay and the front of the desk.
        d.push(-4,3,6).yaw(PI/2);
        d.box(0,-.051,0,3.093,.113,1.048,OXIDE);
        d.box(0,.111,-.227,2.963,.219,.535,BLACK);
        for(int j=0;j<3;j++){
            int col=(pages&Daybreak.CALL)!=0?0x60e8ba:j==1?GOLD:CRIMSON;
            d.push(1-j,.217,.068);
            d.box(0,-.138,.177,.875,.291,.386,COPPER);
            d.box(0,.053,-.11,.683,.278,.296,ASH);
            d.box(0,.014,.206,.694,.132,.343,col);
            d.box(0,-.639,.443,.752,.667,.092,GOLD);
            d.box(0,-.638,.502,.667,.564,.065,DEEP);
            for(int s:BOTH)if(s==j-1 || j==1){
                d.line(0,-.754,.554,.216*s,-.516,.554,.042,MILK);
                d.box(.196*s,-.544,.559,.116,.096,.045,CANDLE);
            }
            d.pop();
        }
        d.box(0,.842,-.447,3.124,1.023,.232,BLACK);
        d.box(0,1.382,-.451,3.295,.099,.346,GOLD);
        for(int j=0;j<4;j++){
            double x=(j-1.5)*.298;
            d.box(x,.598,-.286,.194,.124,.128,(pages&7)>j?0x61ff9d:RUSSET);
        }
        for(int s:BOTH){
            double a=.106+lift(time,s)*.949;
            d.push(s*.454,.844,-.239).lean(s*a);
            d.box(s*.424,0,0,.841,.117,.103,CRIMSON);
            d.box(s*.621,0,0,.17,.138,.121,MILK);
            d.box(0,0,.021,.202,.211,.135,GOLD);
            d.pop();
        }
        d.pop();
    }
}
