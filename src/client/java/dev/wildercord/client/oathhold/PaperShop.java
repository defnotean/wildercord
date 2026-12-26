package dev.wildercord.client.oathhold;

import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Wind makes the paper figures turn on their strings. Winding a reel
 * and laying out a new kite both happen on the open workbench. */
final class PaperShop {
    private PaperShop(){}
    private static final int SILK=0xfffbda,GILT=0xffbe22,INK=0x4d2538;
    private static final int[] DYE={0xde2560,0x1192b2,0xef5c21,0x5048bc,0xf69813,0x57be9b};

    private static void paper(FairPaint d,Vector3f a,Vector3f b,Vector3f c,int tint){
        d.panel(a,b,c,c,tint);
        d.panel(c,b,a,a,tone(tint,187));
    }

    private static void kite(FairPaint d,int n,double size,double t){
        int fill=DYE[n%6],print=DYE[(n+4)%6];
        d.push(0,0,0).scale(size);
        var heart=d.pos(0,.018,.18);
        var top=d.pos(0,1,0);
        var toe=d.pos(0,-1.12,0);
        for(int i=0;i<2;i++){
            int s=i==0?1:-1;
            var ear=d.pos(s*.826,.08,-.07);
            paper(d,top,heart,ear,i==0?fill:brighten(fill,46));
            paper(d,ear,heart,toe,i==0?tone(fill,210):fill);
            d.thread(top,ear,.041*size,GILT);
            d.thread(ear,toe,.041*size,GILT);
            d.thread(ear,heart,.022*size,SILK);
            d.line(.535*s,.079,.039,.038,.654,.13,.042*size,SILK);
            d.line(.535*s,.079,.039,.038,-.656,.13,.046*size,SILK);
            paper(d,d.pos(0,.53,.175),d.pos(s*.426,.079,.112),heart,print);
            paper(d,d.pos(s*.426,.079,.112),d.pos(0,-.461,.175),heart,print);
            d.box(s*.191,.122,.193,.156,.094,.066,SILK);
            d.box(s*.167,.107,.238,.082,.104,.034,INK);
        }
        d.line(0,1.07,0,0,-1.181,0,.033*size,INK);
        d.box(0,-.013,.186,.212,.268,.107,GILT);
        var tip=toe;
        for(int i=1;i<=9;i++){
            double y=-1.12-i*.148,x=.213*sin(t*.095+i*.63)*i/9.;
            var end=d.pos(x,y,.095*sin(i+t*.057));
            d.thread(tip,end,.021*size,SILK);
            if(i%3==0){
                d.push(x,y,.095*sin(i+t*.057)).lean(.49*sin(i+t*.069));
                d.box(0,0,0,.388,.125,.082,i==6?print:fill);
                d.box(0,0,.028,.119,.142,.072,GILT);
                d.pop();
            }
            tip=end;
        }
        d.pop();
    }

    private static void reel(FairPaint d,int n,double t){
        d.push(0,0,0).yaw(t*.141);
        int dye=DYE[n%6];
        turn(d,16,OXIDE,0,0,.001,.275,.078,.296,.115,.27,.116,0);
        for(int i=0;i<6;i++)rim(d,.144+i*.064,.246,.066,.028,i==3?brighten(dye,66):dye,16);
        turn(d,16,RUSSET,.483,0,.484,.271,.513,.29,.573,.276,.574,0);
        d.box(0,.6,0,.129,.168,.129,GILT);
        d.pop();
    }

    private static void garland(FairPaint d,double a,double h,double b,double v,double t){
        for(int r=0;r<2;r++){
            var last=d.pos(a,h,v);
            for(int i=1;i<=24;i++){
                double k=i/24.,x=a+(b-a)*k;
                double sag=sin(k*PI)*(1.138+.122*sin(t*.11-9*k)+r*.261);
                var next=d.pos(x,h-sag,v+.28*sag+r*.11);
                d.thread(last,next,r==0?.102:.057,r==0?GILT:SILK);
                if(i%6==0 && i!=24 && r==1){
                    d.push(x,h-sag,v+.26*sag+.11).lean(.15*cos(k*5-t*.12));
                    d.box(0,-.166,0,.149,.334,.125,GILT);
                    d.box(0,-.357,0,.094,.158,.098,SILK);
                    d.pop();
                }
                last=next;
            }
        }
    }

    static void stall(FairPaint d,double t){
        for(int i=0;i<5;i++){
            double x=-19.086+i*1.988,y=4.55+(i%2)*.562;
            int n=new int[]{1,0,4,5,2}[i];
            d.line(x,7,7.27,x,y+.732,7.12,.023,SILK);
            d.push(x,y,7.12).yaw(.427*sin(t*.077+i)).lean(.086*sin(t*.098-i));
            kite(d,n,.789,t+22*i);
            d.pop();
        }
        d.box(-15,6.871,7.211,9.983,.147,.176,DARK);
        for(int x:new int[]{-20,-10})d.box(x,6.879,6.598,.141,.209,1.447,COPPER);
        garland(d,-19.897,6.856,-10.038,7.316,t);
        d.push(-14.729,2.178,3.135).tip(-PI/2).lean(.43);
        kite(d,3,.572,t);
        d.pop();
        for(int i=0;i<3;i++){
            d.push(-16.183+i*.476,2.055,3.143).scale(.685);
            reel(d,i,0);
            d.pop();
        }
        d.push(-8.72,1.001,5);
        turn(d,16,DARK,0,.44,.73,.52,.73,0);
        rim(d,.593,.548,.217,.048,GOLD,16);
        for(int i=0;i<5;i++){
            d.push(.152*(i-2),.64,.177*(i%2)).lean((2-i)*.137);
            d.box(0,.607,0,.187,1.234,.174,DYE[i]);
            d.box(0,1.254,0,.206,.123,.185,GOLD);
            d.pop();
        }
        d.pop();
        for(int x:new int[]{9,21}){
            d.push(x-1.21,2.14,7.43).yaw(.11*sin(t*.05+x));
            kite(d,x==9?3:1,.765,t-x);
            d.pop();
        }
        garland(d,12,5.768,18,9.112,t+31);
    }

    static void balcony(FairPaint d,double t,boolean handle){
        for(int x:new int[]{-25,-20,-15,-10}){
            garland(d,x,22.173,x+5,6.63,t+x*3);
            d.push(x,21.846,6.721);
            rim(d,-.55,.301,.156,.037,COPPER,12);
            turn(d,12,CANDLE,-1.173,.219,-.956,.332,-.707,.335,-.524,.215);
            rim(d,-1.19,.267,.14,.036,COPPER,12);
            d.box(0,-.237,0,.083,.56,.074,DARK);
            d.box(0,-1.438,0,.121,.551,.082,0xcc3321);
            d.pop();
        }
        for(int i=0;i<3;i++){
            d.push(-16.053+i*.514,18,2.077).scale(.829);
            reel(d,i+3,0);
            d.pop();
        }
        if(handle){
            d.push(-11,18,-3).scale(1.578);
            reel(d,1,t);
            d.yaw(t*.141);
            d.box(0,.713,0,.629,.09,.12,COPPER);
            d.box(.237,.818,0,.091,.211,.083,GOLD);
            d.pop();
        }
    }
}
