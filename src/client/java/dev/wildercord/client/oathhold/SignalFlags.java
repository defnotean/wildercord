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
            int dye=tone(j/2%2==0?MILK:CRIMSON,231+(int)(sin(j*.62-t*.13)*21));
            for(int side:BOTH){
                double offset=side*.012;
                var out=d.pos(s*x,left,z0+offset);
                var top=d.pos(s*r,right,z1+offset);
                var low=d.pos(s*r,right-h+.103,z1-.041+offset);
                var tail=d.pos(s*x,left-h,z0-.041+offset);
                if(side==s)d.panel(tail,low,top,out,dye);
                else d.panel(out,top,low,tail,dye);
            }
            d.line(s*x,left,z0,s*r,right,z1,.043,ASH);
        }
        d.pop();d.pop();
    }

    private static void seal(FairPaint d,double x,double y,double z,double r){
        d.push(x,y,z).tip(PI/2);
        turn(d,10,OXIDE,-.086,r,.052,r,.052,0);
        turn(d,10,CANDLE,.054,.827*r,.082,.58*r,.092,0);
        d.pop();
    }

    // A yard of gilded wood, three folds and the shadow under the foot
    // of each sail. Dusk leaves a blue hem against the pale sky.
    private static void yard(FairPaint d,double x,double y,double z,double w,double h){
        d.push(x,y,z);
        d.box(0,.009,.018,w+.108,.103,.075,OXIDE);
        d.box(0,.021,.04,w+.214,.047,.092,GOLD);
        for(int j=0;j<5;j++){
            double l=(j-2.5)*.179*w,r=l+.18*w;
            double a=1.-(j-2)*(j-2)*.047,b=.146-j*.073;
            var u=d.pos(l,.014,.032);
            var v=d.pos(r,.014,.032);
            var p=d.pos(r-b*.245,-h*(a+.065),.107+a*.1);
            var q=d.pos(l-b*.261,-h*(a+.065),.107+a*.1);
            d.panel(q,p,v,u,switch(j){case 0->0xc47737;case 1->0xe6b459;case 2->WAX;case 3->0xf6d073;default->0xde933a;});
            d.thread(p,q,.026,OXIDE);
        }
        d.pop();
    }

    private static void badge(FairPaint d,boolean close){
        d.push(0,14.293,5.704);
        // Give the hull, yards and scrolling wake one continuous field.
        for(int j=-21;j<=21;j++){
            double x=j*.242,h=7.41-abs(x);
            d.box(x,(h-1.403)*.5,-.087,.246,h+1.403,.107,j%5==0?0x214278:0x203771);
        }
        for(int s:BOTH){
            d.line(0,7.5,0,s*5.61,1.89,0,.22,OXIDE);
            d.line(0,7.519,.131,s*5.67,1.85,.131,.147,GOLD);
            d.line(0,7.533,.259,s*5.67,1.87,.259,.051,WAX);
            d.line(0,7.03,.017,s*4.97,2.06,.017,.073,0x7db3cb);
            d.box(s*5.32,.17,.113,.32,3.623,.359,COPPER);
            d.box(s*5.32,.17,.336,.16,3.743,.098,WAX);
            for(int i=1;i<9;i++){
                double px=i*.534;
                d.box(px*s,6.61-px,.017,.118,.117,.033,GOLD);
            }
            seal(d,5.32*s,-1.21,.33,.317);
            seal(d,5.32*s,1.804,.33,.447);
        }
        seal(d,0,6.117,.122,.522);
        d.box(0,-1.416,.183,10.984,.252,.381,OXIDE);
        d.box(0,-1.377,.336,10.989,.139,.247,GOLD);
        d.box(0,.232,.137,5.533,.211,.169,GOLD);
        for(int i=0;i<3;i++)d.box(0,.014-.177*i,.146,5.075-.59*i,.189,.207,i==1?RUSSET:COPPER);
        for(int s:BOTH){
            d.line(1.97*s,-.18,.245,3.01*s,.774,.245,.081,CANDLE);
            d.line(2.84*s,.79,.172,.014*s,4.225,.172,.033,GOLD);
            d.line(2.94*s,.758,.167,1.749*s,3.316,.167,.031,COPPER);
            d.box(1.652*s,1.886,.179,.079,3.148,.117,GOLD);
            yard(d,s*1.652,3.093,.188,.982,.86);
            yard(d,s*1.652,2.013,.194,1.178,.938);
            double x=1.7*s,y=-.399;
            for(int i=1;i<=33;i++){
                double t=i*.222;
                double r=i<9?1.219:1.22-(i-9)*.043;
                double a=s*(3.698+sin(t-1.081)*r);
                double b=.468-cos(t-1.081)*r;
                d.line(x,y,.312,a,b,.312,.098,i%5==0?CANDLE:GOLD);
                if(close)d.line(x,y-.073,.408,a,b-.073,.408,.038,OXIDE);
                x=a;y=b;
            }
            if(close)for(int j=0;j<=6;j++){
                double v=j*.246;
                d.line(s*(3.-v),2.64+v,.057,s*(3.07-v),3.106+v,.057,.028,GOLD);
            }
        }
        d.box(0,2.87,.224,.094,5.24,.129,GOLD);
        yard(d,0,4.023,.273,1.337,.858);
        yard(d,0,2.908,.32,1.796,.916);
        yard(d,0,1.691,.344,1.941,1.023);
        d.panel(d.pos(0,4.588,.206),d.pos(1.417,4.916,.206),d.pos(.938,5.091,.206),d.pos(0,5.337,.206),CRIMSON);
        if(close)for(int j=-5;j<=5;j++)d.box(j*.394,.082,.272,.16,.146,.072,DEEP);
        d.pop();
        frieze(d,close);
    }

    private static void frieze(FairPaint d,boolean close){
        for(int s:BOTH){
            double x=s*9;
            d.box(x,13.438,5.568,3.861,3.612,.123,OXIDE);
            d.box(x,13.163,5.655,3.368,2.746,.127,ASH);
            d.box(x,13.234,5.743,3.04,2.477,.067,0xfaad46);
            d.box(x,13.334,5.791,2.929,1.904,.033,WAX);
            d.box(x,13.185,5.846,2.984,.129,.1,OXIDE);
            for(int j=-2;j<=2;j++){
                d.box(x+j*.724,13.2,5.827,.106,2.591,.108,OXIDE);
                d.box(x+j*.724-.024,13.2,5.91,.044,2.612,.067,GOLD);
            }
            d.box(x,11.981,5.842,3.31,.144,.291,COPPER);
            d.box(x,14.64,5.789,3.815,.224,.378,COPPER);
            d.box(x,14.746,5.818,4.21,.133,.472,GOLD);
            for(int k:BOTH){
                d.push(x+1.333*k,15.051,5.89).lean(k*-.381);
                d.box(0,0,0,3.123,.252,.201,OXIDE);
                d.box(0,.146,.137,3.123,.129,.183,GOLD);
                d.pop();
            }
            seal(d,x,15.697,6.053,.365);
            d.box(9.27*s,10.066,6.563,7.659,.118,.136,ASH);
        }
        d.box(0,10.011,6.548,26.72,.089,.146,OXIDE);
        d.box(0,10.131,6.568,26.814,.116,.125,GOLD);
        if(!close)return;
        for(int j=-10;j<=10;j++){
            d.box(j,10.61,6.531,.158,.929,.137,0xecd9b1);
            d.box(j,10.873,6.599,.284,.157,.173,0xf9efce);
            if(j%2==0)seal(d,j,10.379,6.647,.124);
        }
        // Corbels over the parade deck, clear of the wool pennants.
        for(int i=-9;i<=9;i++){
            double a=i*PI/25;
            d.push(5.77*sin(a),3.88+5.19*cos(a),5.773).lean(-a);
            d.box(0,0,0,.745,.872,.369,OXIDE);
            d.box(0,.017,.109,.62,.752,.253,i==0?GOLD:i%2==0?0xebcca0:0xd0a471);
            d.box(0,-.391,.212,.748,.117,.172,WAX);
            d.pop();
        }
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
                d.panel(d.pos(x+u-.224,10.23-h,b),d.pos(x+u+.224,10.23-h,b),
                    d.pos(x+u+.236,10.23,a),d.pos(x+u-.236,10.23,a),color);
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
            d.push(j-1,.217,.068);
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
