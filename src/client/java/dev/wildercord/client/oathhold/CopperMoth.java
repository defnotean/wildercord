package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Blue glaze, a hairline crack, and a round of hot tea. */
final class CopperMoth {
    private static final int BLUE=0x285eb8,ICE=0x83edf9,INDIGO=0x162267,BONE=0xffedbe,TEA=0x89371b;
    private static final int[] BOTH={-1,1};
    private CopperMoth(){}

    static void boil(FairPaint d,double t,boolean close,boolean dark){
        d.push(-19,28.8,1);
        TeaSmoke.plume(d,t,true,close,4.83);
        d.pop();
        if(!close)return;
        for(int s:BOTH){
            for(int u:BOTH){
                d.push(s*4,11,u*4).yaw(u>0?0:PI);
                d.push(0,.003,0).yaw(.815*s).scale(.9);
                bowl(d,t+17*s+39*u,true,true);
                d.pop();
                d.pop();
                d.push(s*6,4.002,u*7.0).yaw(.674*u);
                bowl(d,t+19*s+89*u,s>0,true);
                d.pop();
            }
            d.push(s*2,3.003,1).yaw(-s*.681);
            bowl(d,t+77+s*20,true,true);
            d.pop();
        }
        d.push(0,3.008,1);
        teapot(d,t);
        d.pop();
        d.push(0,11.012,.84).yaw(.51);
        teapot(d,t+32);
        d.pop();
        d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int j=0;j<19;j++){
            double a=t*(.052+.00071*j)+j*11.67;
            double r=1.98+.816*sin(a*.39);
            double y=13.78+.883*sin(1.7*a+j);
            d.push(r*sin(a),y,r*cos(a)).yaw(a+PI/2).lean(.386*sin(a*.422));
            d.box(0,0,0,.043,.056,.17,OXIDE);
            for(int s:BOTH){
                d.push(0,0,0).lean(s*(.323+.841*sin(t*1.37+j)));
                d.box(.117*s,0,.032,.236,.036,.148,BONE);
                d.box(.08*s,0,-.091,.147,.034,.115,GOLD);
                d.pop();
            }
            d.pop();
        }
        d.stallLight(dark);
    }

    static void bowl(FairPaint d,double t,boolean painted,boolean full){
        int clay=painted?BLUE:0xd67948;
        int n=16;
        turn(d,n,clay,.008,0,.008,.154,.054,.172,.072,.159,.142,.234,.271,.263,.321,.259);
        rim(d,.312,.267,.035,.018,painted?GOLD:RUSSET,n);
        turn(d,n,painted?ICE:OXIDE,.316,.254,.281,.236,.113,.177,.076,0);
        rim(d,.172,.248,.044,.011,painted?BONE:OXIDE,n);
        if(painted){
            for(int i=0;i<12;i++){
                d.push(0,0,0).yaw(PI*i/6);
                d.box(0,.236,.252,.049,.074,.017,i%3==0?GOLD:ICE);
                d.pop();
            }
        }
        d.box(.31,.242,0,.2,.057,.063,clay);
        d.box(.398,.173,0,.059,.171,.064,clay);
        d.box(.312,.088,0,.197,.055,.062,clay);
        d.box(.398,.123,0,.062,.021,.068,painted?INDIGO:DARK);
        if(full){
            band(d,.261,.235,.268,0,TEA,n);
            steam(d,t);
            d.box(.108,.272,.049,.088,.016,.074,0xed8c22);
            d.box(-.079,.272,.096,.143,.013,.026,CANDLE);
        }
    }

    private static void teapot(FairPaint d,double t){
        turn(d,24,COPPER,.002,.246,.077,.36,.34,.428,.55,.364,.596,.246);
        rim(d,.108,.385,.063,.025,GOLD,24);
        turn(d,24,BLUE,.601,.328,.733,.228,.805,.117,.821,0);
        rim(d,.614,.329,.057,.026,GOLD,24);
        turn(d,16,GOLD,.793,0,.833,.089,.89,.079,.908,0);
        d.push(.36,.35,0).lean(-.704);
        turn(d,16,COPPER,0,.124,.305,.084,.524,.105);
        rim(d,.51,.115,.044,.024,GOLD,16);
        d.pop();
        d.push(.655,.451,0).scale(.775);
        steam(d,t);
        d.pop();
        for(int s:BOTH)d.line(-.291,.352+s*.177,0,-.616,.347+s*.144,0,.039,GOLD);
        d.line(-.616,.49,0,-.616,.209,0,.053,DARK);
        sunMark(d);
    }
    private static void sunMark(FairPaint d){
        d.push(0,.329,.421);
        sun(d,.176,6);
        d.pop();
    }
    private static void steam(FairPaint d,double t){
        for(int i=0;i<7;i++){
            double v=(t+49+6*i)%42/42;
            double a=t*.078+v*4.71;
            double r=.053*sin(PI*v);
            d.box(.046*sin(a)+v*.12,.314+v*.453,.057*cos(a*.81),r,1.6*r,r,0xfff9d8);
        }
    }
}
