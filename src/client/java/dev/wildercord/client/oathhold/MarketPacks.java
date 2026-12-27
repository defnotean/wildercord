package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

/** The stock on the long sills and the piece in the worker's hands
 * are the same object at two scales. */
final class MarketPacks {
    private MarketPacks(){}
    static void shop(FairPaint d,WashLane a,double t,int detail){
        int h=a.hand(),color=a.primary(),r=a.contrast();
        double p=t*.093+a.id()*2.3;
        // At the alley mouth the actual goods are carved in the round
        // so the sign still reads coming from the water.
        int hook=a.hand();
        d.push(hook*3,5.951,7.087).lean(.033*sin(p*.571)).yaw(.091*cos(p*.428));
        for(int side:SIDE)rod(d,OXIDE,.046,side*.31,0,0,side*.754,-.847,0);
        d.box(0,-.839,0,1.639,.116,.153,GOLD);
        d.box(0,-.956,0,1.762,.135,.159,tone(color,93));
        d.box(0,-2.216,0,1.627,.103,.203,BRASS);
        for(int side:SIDE){
            rod(d,GOLD,.059,side*.797,-.843,0,side*.764,-2.229,0);
            d.box(side*.757,-2.273,0,.161,.171,.178,a.contrast());
        }
        d.push(0,-2.143,0).scale(1.487);
        stock(d,a,p*.104,detail,0);
        d.pop();d.pop();
        for(int s:SIDE){
            for(int i=0;i<2;i++){
                d.push(3*h,2.012,s*(2+i)).yaw((.166*sin(a.id()+s)-PI*.5)*h);
                if(i==0 || s==1)stock(d,a,p+i,detail,i+s);
                else{
                    for(int u:SIDE){
                        d.push(u*.185,0,.02);
                        vase(d,color,r,detail);
                        d.pop();
                    }
                }
                d.pop();
            }
            // An open window, with a cushion and a pot of climbing
            // leaves at one end and a shaded lamp at the other.
            d.push(-3*h,2.014,2*s);
            d.box(0,.052,0,.84,.097,.916,color);
            d.box(0,.106,0,.786,.064,.885,brighten(color,55));
            d.box(0,.138,0,.099,.022,.891,GOLD);
            d.pop();
            d.push(-3*h,2.002,3*s);
            turn(d,9,OXIDE,0,.174,.064,.202,.475,.326,.513,.284);
            rim(d,.39,.33,.071,.037,BRASS,9);
            for(int j=0;j<5;j++){
                double x=sin(j*1.27+p*.013)*.267,z=cos(j*1.26)*.257;
                double y=.846+.198*cos(j)+.043*sin(p+j);
                rod(d,MOSS,.052,x*.42,.46,z*.46,x,y,z);
                d.push(x,y,z).yaw(j*1.78);
                flower(d,(j%2==0)?SILK:r,detail);
                d.pop();
            }
            d.pop();
        }
        for(int i=-1;i<=1;i++){
            double x=3*h-.486*h;
            d.push(x,3.987,i*1.837).lean(.031*sin(p*.97+i+.744));
            double y=-.61+.092*cos(i*1.71);
            rod(d,OXIDE,.043,0,.044,0,0,y,0);
            d.push(0,y,0);
            lamp(d,i==0?r:color,detail);
            d.pop();d.pop();
        }
        d.push(-h*3,2.002,4);
        crate(d,a,detail);
        d.pop();
        if(!a.cat()){
            d.push(h*3,2.002,4).yaw(h*.71);
            stock(d,a,p,detail,3);
            d.pop();
        }
    }
    static void crate(FairPaint d,WashLane a,int detail){
        d.box(0,.173,0,.793,.342,.633,OXIDE);
        for(int i=0;i<3;i++)d.box(0,i*.12+.072,0,.832,.071,.689,i==1?RUSSET:COPPER);
        d.box(0,.294,0,.839,.079,.704,a.primary());
        for(int s:SIDE)d.box(.238*s,.211,0,.048,.438,.708,GOLD);
        if(detail==2)for(int j=-1;j<=1;j++){
            d.push(j*.22,.45,.012).lean(.213*j);
            d.box(0,0,0,.186,.325,.263,j==0?a.contrast():SILK);
            d.box(0,.128,.01,.197,.054,.291,a.primary());
            d.pop();
        }
    }
    static void stock(FairPaint d,WashLane a,double t,int detail,int which){
        int c=which%2==0?a.primary():a.contrast(),r=a.primary();
        switch(a.craft()){
            case RUG -> {
                for(int i=0;i<3;i++){
                    d.push(0,.171+(i==2?.251:0),i==2?0:i==1?.166:-.166).lean(PI*.5);
                    int q=i%2==0?c:SILK;
                    turn(d,8,q,-.395,0,-.376,.162,.386,.162,.391,0);
                    for(int j:SIDE)rim(d,.246*j,.168,.048,.019,GOLD,8);
                    d.pop();
                }
            }
            case ROSE -> {
                for(int j=-1;j<=1;j++){
                    d.push(j*.247,.044,j%2==0?.106:-.116).yaw(.939*j);
                    rod(d,MOSS,.044,0,0,0,.032,.43,.088);
                    d.push(.032,.451,.09);
                    flower(d,j==0?SILK:c,detail);
                    d.pop();d.pop();
                }
            }
            case RYE -> {
                for(int i=-1;i<=1;i++){
                    d.push(0,.141+(i==0?.214:0),i*.179).yaw(i*.188);
                    oval(d,i==0?GOLD:COPPER,0,0,0,.359,.135,.19,detail==2?9:6);
                    for(int j=-1;j<=1;j++){
                        d.push(j*.157,.114,0).yaw(.521);
                        d.box(0,0,0,.041,.037,.187,CANDLE);
                        d.pop();
                    }
                    d.pop();
                }
            }
            case SOAP -> {
                for(int i=0;i<4;i++){
                    d.push(0,.073+i*.143,0).yaw(sin(i+which)*.514);
                    d.box(0,0,0,.614,.137,.326,i%2==0?c:SILK);
                    d.box(0,0,0,.121,.149,.337,OXIDE);
                    d.box(0,0,-.169,.067,.067,.037,GOLD);
                    d.pop();
                }
            }
            case SCREEN -> {
                d.box(0,.088,0,.693,.162,.578,SILK);
                d.push(0,.412,-.177).tip(-.31);
                d.box(0,0,0,.722,.536,.109,OXIDE);
                d.box(0,0,0,.64,.479,.129,brighten(c,77));
                for(int j=-1;j<=1;j++)
                    d.box(.157*j,-.024,0,.089,.303+.061*cos(which+j),.158,tone(c,93));
                d.pop();
            }
            case SAIL -> {
                for(int i=0;i<4;i++)rim(d,.061+i*.086,.338,.085,.052,i%2==0?CANDLE:BRASS,9);
                d.push(0,.371,0).yaw(.294);
                fish(d,c,detail);
                d.pop();
            }
            case CITRUS -> {
                for(int i:SIDE){
                    d.push(.177*i,0,-.127*i);
                    vase(d,i<0?VERMILION:GOLD,i>0?c:r,detail);
                    d.pop();
                }
            }
            case LAMP -> {
                d.push(0,.801,0).yaw(t*.033);
                lamp(d,c,detail);
                d.pop();
            }
        }
    }
    static void fish(FairPaint d,int c,int detail){
        d.box(0,.117,0,.472,.176,.202,c);
        d.box(0,.078,.029,.437,.121,.191,SILK);
        for(int s:SIDE){
            rod(d,c,.092,-.197,.109,0,-.381,.117+s*.101,0);
            d.box(.143,.144,.109*s,.059,.057,.042,INKFISH);
            if(detail>0)for(int j=-1;j<=0;j++)d.box(.079*j,.14,s*.11,.031,.082,.036,STEEL);
        }
    }
    private static final int INKFISH=0x16102e;
    static void vase(FairPaint d,int c,int r,int detail){
        turn(d,7,c,0,.138,.184,.188,.323,.17,.411,.106);
        rim(d,.384,.124,.038,.013,GOLD,7);
        d.box(0,.435,0,.244,.096,.246,r);
        if(detail>0){
            d.box(0,.24,0,.194,.168,.359,SILK);
            d.box(0,.237,0,.107,.101,.372,OXIDE);
        }
    }
    static void flower(FairPaint d,int c,int detail){
        for(int j=0;j<5;j++){
            d.push(0,0,0).yaw(PI*2*j/5).tip(-.421);
            d.box(0,0,.101,.113,.063,.143,c);
            d.pop();
        }
        d.box(0,.067,0,.119,.121,.113,GOLD);
    }
    static void lamp(FairPaint d,int c,int detail){
        d.box(0,-.059,0,.317,.118,.334,GOLD);
        turn(d,8,c,-.574,.114,-.411,.228,-.213,.233,-.092,.113);
        d.box(0,-.614,0,.211,.089,.196,OXIDE);
        d.box(0,-.714,0,.068,.243,.066,GOLD);
        if(detail>0){
            for(int s:SIDE){
                d.box(s*.224,-.315,0,.051,.189,.123,CANDLE);
                d.box(0,-.315,s*.224,.123,.189,.051,CANDLE);
            }
        }
    }
}
