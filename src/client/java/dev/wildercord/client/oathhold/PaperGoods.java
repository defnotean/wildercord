package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

/** The four windows opposite the stages. The two open doors between
 * the booths keep their full width. Work stays behind the counter. */
final class PaperGoods {
    private PaperGoods(){}
    private static final int WINE=0x7f1232,PLUM=0x39132e,POPPY=0xfc4228,SHELL=0xffedb3,
        PEACH=0xff9962,JADE=0x158887,BLUE=0x14426c,TEA=0x8d351f;
    private static final int[] VELVET={WINE,BLUE,0x035053,0x4f2354};
    private static final int[] STRIPE={0xed3424,0x256999,JADE,0xb02858};
    static void show(FairPaint d,int i,double t,int k){
        int hem=VELVET[i],color=STRIPE[i];
        for(int s:new int[]{-1,1}){
            d.box(1.454*s,3.154,.033,.175,2.541,.207,PLUM);
            d.box(1.459*s,3.193,.138,.086,2.139,.032,GOLD);
            rod(d,TEA,.107,1.464*s,3.103,0,1.464*s,3.746,.923);
            if(k>0)chime(d,1.377*s,t+i*38+s*57);
        }
        d.push(0,4.367,.431).tip(.495);
        for(int j=-4;j<=4;j++){
            int dye=(j&1)==1?hem:color;
            d.box(j*.364,0,0,.369,.157,1.393,dye);
            d.box(j*.364,.087,.597,.368,.033,.096,SHELL);
        }
        d.pop();
        for(int j=-4;j<=4;j++){
            int dye=(j&1)==1?hem:color;
            d.push(j*.364,4.053,1.078).tip(.032+.077*sin(t*.048+j+i));
            d.box(0,-.142,0,.365,.313,.071,dye);
            d.box(0,-.309,0,.283,.107,.087,dye);
            d.box(0,-.371,.021,.183,.055,.107,GOLD);
            d.box(0,-.178,.048,.037,.172,.027,SHELL);
            d.pop();
        }
        d.box(0,2.071,-.391,3.01,.151,1.081,PLUM);
        d.box(0,1.919,.124,3.032,.141,.098,GOLD);
        d.box(0,1.544,.055,2.842,.649,.106,hem);
        d.box(0,1.211,.069,2.921,.069,.14,GOLD);
        d.push(0,1.55,.168).lean(PI/4);
        d.box(0,0,0,.419,.419,.084,CANDLE);
        d.box(0,0,.047,.281,.281,.062,color);
        d.pop();
        d.box(0,2.228,-.257,2.642,.163,.426,hem);
        d.box(0,2.854,-.84,2.685,.087,.369,TEA);
        if(k==0)return;
        for(int j=-1;j<=1;j++){
            d.push(.893*j,2.306,-.261);
            rim(d,.053,.29,.104,.041,GOLD,8);
            rim(d,.117,.213,.049,.025,TEA,8);
            d.box(0,.234,0,.078,.316,.076,GOLD);
            switch(i){
                case 0->fan(d,j,t);
                case 1->sky(d,j,t);
                case 2->vessel(d,j,t);
                case 3->parcel(d,j,t);
            }
            d.pop();
            if(k>1)for(int a=-1;a<=1;a++){
                d.push(.872*j+a*.231,2.893,-.759).lean(.047*sin(a+j+t*.061));
                d.box(0,.223,0,.163,.443,.204,(a+j)%2==0?hem:color);
                d.box(0,.317,.102,.163,.086,.034,CANDLE);
                d.pop();
            }
        }
    }
    private static void fan(FairPaint d,int j,double t){
        d.push(0,.267,0).lean(j*.203);
        double open=1-.378*max(0,sin(j*2+.034*t));
        for(int l=-5;l<=5;l++){
            d.push(0,0,-.013*abs(l)).lean(.189*l*open);
            d.box(0,.442,0,.124,.331,.03,l%2==0?SHELL:PEACH);
            d.box(0,.583,.021,.136,.082,.027,POPPY);
            d.box(0,.276,.026,.016,.548,.025,WINE);
            d.pop();
        }
        d.pop();
    }
    private static void sky(FairPaint d,int j,double t){
        double a=t*.039+j*PI*.7;
        d.push(0,.532,0).yaw(.318*cos(a));
        oval(d,CANDLE,0,0,0,.141,.147,.14,8);
        for(int s:new int[]{-1,1}){
            d.push(0,0,0).lean(.431*s).tip(a*s+PI*.5);
            turn(d,14,GOLD,-.014,.322,-.014,.357,.014,.357,.014,.322,-.014,.322);
            d.pop();
        }
        d.push(0,0,0).lean(a);
        d.box(.333,0,.033,.086,.109,.113,j==0?POPPY:JADE);
        d.pop();
        d.pop();
    }
    private static void vessel(FairPaint d,int j,double t){
        double s=.686+.157*(1-abs(j));
        d.push(0,.187,0).scale(s);
        int c=j==0?JADE:BLUE;
        turn(d,10,c,-.067,.211,.219,.367,.415,.321,.532,.138,.718,.112,.744,.131);
        rim(d,.748,.148,.039,.014,CANDLE,10);
        rim(d,.237,.366,.088,.021,GOLD,10);
        for(int a=-1;a<=1;a++){
            double x=.233*a+.046*sin(t*.037);
            double y=1.131-.083*a*a;
            rod(d,0x41613e,.022,0,.721,0,x,y,.018);
            d.push(x,y,.017).lean(a*.319);
            for(int l=0;l<5;l++){
                d.lean(2*PI/5);
                d.box(0,.076,0,.089,.14,.077,a==0?POPPY:SHELL);
            }
            d.box(0,0,.04,.106,.099,.079,GOLD);
            d.pop();
        }
        d.pop();
    }
    private static void parcel(FairPaint d,int j,double t){
        d.push(0,.224,0).lean(.06*j);
        for(int i=0;i<=2;i++){
            double y=i*.177;
            d.box(0,y,0,.48-i*.078,.168,.329,i%2==0?POPPY:0xde84ad);
            d.box(0,y,.169,.114,.176,.027,GOLD);
        }
        double h=.558+.067*sin(t*.061+j);
        for(int s:new int[]{-1,1}){
            d.push(s*.126,h,0).lean(.552*s);
            d.box(0,0,0,.262,.079,.072,SHELL);
            d.pop();
        }
        d.pop();
    }
    private static void chime(FairPaint d,double x,double t){
        d.push(x,3.912,.604).lean(.071*sin(.043*t));
        rod(d,PLUM,.037,0,0,0,0,-.287,0);
        turn(d,8,POPPY,-.693,.119,-.491,.208,-.271,.123);
        rim(d,-.501,.221,.097,.024,CANDLE,8);
        rim(d,-.679,.133,.049,.017,GOLD,8);
        tassel(d,WINE,0,-.685,0,.409,.113*sin(.094*t));
        d.pop();
    }
}
