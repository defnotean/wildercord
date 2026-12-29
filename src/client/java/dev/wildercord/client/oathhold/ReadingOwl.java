package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.CrownWorkshop.jewel;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;
import static dev.wildercord.client.oathhold.LanternPets.*;

/** Aster is most comfortable with a book in the air. Its pages
 * turn right to left one by one while the owl follows the lines. */
final class ReadingOwl {
    private ReadingOwl(){}
    private static final int MILK=0xfff6ff, BLUEBELL=0x9184df, PLUM=0x6946aa,
        COVER=0x44248f, DUST=0xd8c6fb, IRIS=0x3571df;

    static void draw(FairPaint d,double t,int k,double greet){
        double w=t*.136,page=t/69-floor(t/69);
        d.push(0,.04*sin(w),0);
        d.push(0,-.547,.166).tip(-.347+.073*cos(w)).lean(.062*sin(w+.74));
        book(d,k,page);
        d.pop();
        for(int i=-2;i<=2;i++)
            leaf(d,i%2==0?DUST:0xaa74c9,MILK,i*.114,0,-.119,
                i*.199,-.361+.053*i*i,-.669+.033*sin(w+i),.214,.108*i,k);
        gem(d,PLUM,0,-.088,0,.371,.398,.323);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            leaf(d,MILK,DUST,.086,.235,.189,.324,-.263,.194,.252,-.221,k);
            d.push(.246,.062,0).lean(.178+.387*sin(w)).yaw(-.132);
            wing(d,k,w);d.pop();
            for(int j=0;j<3;j++){
                d.push(.08+j*.061,-.387,.198).tip(-.5+j*.092);
                d.box(0,0,0,.051,.118,.126,GOLD);
                d.pop();
            }
            d.pop();
        }
        d.push(0,-.069,.291);
        heart(d,t,.185,k);d.pop();
        d.push(0,.366,.091).tip(.157+.094*cos(.137*t)-.246*greet)
            .lean(.079*sin(t*.079)-.189*greet)
            .yaw(.146*(step(page,0,.81)-step(page,.81,1))*2-.128+.35*greet);
        gem(d,BLUEBELL,0,.069,-.033,.478,.364,.357);
        gem(d,MILK,0,-.071,.017,.437,.301,.352);
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            leaf(d,DUST,MILK,.112,.184,.013,.538,.552,-.021,.283,-.134,k);
            leaf(d,MILK,DUST,.031,.151,.339,.577,.448,.275,.184,.437,k);
            leaf(d,0xc3adeb,MILK,.002,.137,.366,.374,.403,.29,.097,.253,k);
            leaf(d,MILK,LIT,.354,.166,.012,.482,-.246,.169,.23,.198,k);
            leaf(d,PLUM,MILK,.23,.164,.127,.58,.307,.047,.211,.049,k);
            d.push(.223,-.026,.357).yaw(.288);
            oval(d,AMBER,0,.021,0,.161,.152,.055,8);
            d.push(0,.012,.061);
            eye(d,t,.117,0xffcf37,k);
            d.pop();
            d.push(0,.021,.119);
            halo(d,.186,.031,10);
            d.pop();
            rod(d,GOLD,.036,.182,.064,.081,.244,.081,-.183);
            d.box(.189,.059,.082,.057,.057,.06,MALT);
            d.pop();
            d.pop();
        }
        d.box(0,.011,.49,.099,.032,.035,AMBER);
        d.push(0,-.096,.447).tip(PI*.5+.837).yaw(PI/4);
        turn(d,5,GILT,-.06,.053,.021,.096,.193,0);
        d.pop();
        if(k>0){
            for(int j=-2;j<=2;j++)
                leaf(d,j%2==0?0x8877cd:BLUEBELL,DUST,.111*j,.241,-.319,.145*j,-.133+.019*j*j,-.374,.222,.19*j,0);
            bend(d,0xffce43,.038,-.387,.202,-.294,0,.121,-.413,.387,.202,-.294);
            d.push(0,.096,-.403).yaw(PI).scale(.077);jewel(d,0,0,0,1.09,1.444,GOLD,IRIS);d.pop();
        }
        d.push(0,.326,.276).tip(-.383).scale(.122);
        jewel(d,0,0,0,.968,1.296,IRIS,0x14359e);
        d.pop();d.pop();d.pop();
    }
    private static final int MALT=0xffde7d;
    private static void wing(FairPaint d,int k,double w){
        double fall=.253+.147*cos(w);
        for(int i=0;i<5;i++){
            double f=.183*i;
            leaf(d,i%2==0?DUST:0xbaa2f7,GOLD,.037+.391*f,.056+.29*f,0,
                .312+f,-.467+.273*f-.11*sin(i*.74),-.174,.337,-.232,k);
        }
        for(int i=0;i<4;i++){
            double f=.17*i;
            leaf(d,i%2==0?BLUEBELL:PLUM,MILK,.053+.442*f,.105+.29*f,.046,
                .312+f,-.184+.461*f-.251*fall,-.028,.316,-.232,k);
        }
        bend(d,MILK,.071,.014,.069,.104,.417,.263,.037,.609,.263,.021,.967,-.084,-.108);
        if(k>0)bend(d,GOLD,.026,.817,-.061,-.039,.647,.068,.066,.564,-.001,.067,.628,-.022,.072);
    }
    private static void book(FairPaint d,int k,double page){
        d.box(0,0,0,.109,.082,.666,OXIDE);
        d.box(0,-.011,.346,.123,.091,.067,GOLD);
        for(int side:PAIR){
            d.push(0,0,0).scale(side,1,1).lean(.316);
            d.box(.347,0,0,.688,.075,.686,COVER);
            d.box(.653,-.039,0,.024,.06,.661,AMBER);
            d.box(.356,-.042,.319,.643,.055,.021,AMBER);
            d.box(.329,.046,0,.617,.059,.614,SILK);
            if(k>0)for(int s:PAIR){
                d.box(.639,-.008,s*.308,.106,.074,.097,GOLD);
                bend(d,AMBER,.026,.584,-.051,.266*s,.243,-.053,.266*s,
                    .234,-.053,.105*s,.355,-.051,.11*s,.344,-.053,.182*s);
            }
            page(d,.053,.219,DUST,k);
            page(d,.063,.416,0xffdcad,k);
            d.pop();
        }
        double flip=step(page,.144,.932)*2.079+.56;
        d.push(0,.092,0).lean(flip);
        page(d,0,.136,MILK,k);
        d.pop();
    }
    private static void page(FairPaint d,double y,double theta,int c,int k){
        d.push(0,y,0).lean(theta);
        d.box(.175,0,0,.362,.022,.592,c);
        d.push(.345,0,0).lean(-.28);
        d.box(.127,0,0,.274,.023,.591,c);
        if(k>0)for(int i=-1;i<=1;i++)
            d.box(.114,.014,.103*i,.134,.006,.029,0xae7197);
        d.pop();
        d.pop();
    }
}
