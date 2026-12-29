package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FrostPear;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Hold the eye of each cord still in its own peg. The jar, tie
 * and both handles move together below it. The hive flight is in
 * front of this row and the player's walk passes behind the tree. */
final class PearBough {
    private PearBough(){}
    private static final int CORD=0xe3b16a,CREAM=0xfff5cf,LEAF=0x58962f;
    private static final int[] BAY={0x861e2b,0x155074,0x136953};
    private static final double[] BOTTOM={3.31,3.08,3.52};

    static void show(FairPaint d,int hooks,double t,boolean near){
        d.faceLight(true);
        for(int i=0;i<FrostPear.BOUGHS.size();i++){
            if((hooks&(1<<i))==0)continue;
            var b=FrostPear.BOUGHS.get(i);
            double a=2*PI*t/180+1.89*i;
            double drop=b.height()-BOTTOM[i]-.399;
            d.push(b.u(),b.height()+.012,FrostPear.ROW-.85);
            d.box(0,-.039,0,.152,.118,.146,OXIDE);
            d.push(0,-.064,0).lean(.038*sin(a)+.014*sin(3*a+i));
            d.box(0,-(drop-.71)/2,0,.034,drop-.71,.032,CORD);
            d.push(0,-drop,0);
            jar(d,near,BAY[i]);
            d.pop();
            d.pop();
            if(near){
                fruit(d,i==0?-1:1,a);
                blossom(d,i==0?1:-1);
            }
            d.pop();
        }
        if(near)brace(d);
        d.faceLight(false);
    }

    private static void jar(FairPaint d,boolean near,int glaze){
        int n=near?10:7;
        // Honey-coloured body, a cloth tied across the mouth and
        // a band of coloured slip. Each carries a little wax seal.
        turn(d,n,RUSSET,-.399,0,-.373,.22,-.29,.274);
        turn(d,n,0xf49d27,-.29,.274,.131,.32,.281,.194);
        turn(d,n,glaze,-.138,.298,.065,.327);
        turn(d,n,CREAM,.268,.253,.335,.207,.402,.179,.415,0);
        d.box(0,.693,0,.091,.106,.093,RUSSET);
        for(int s=-1;s<=1;s+=2){
            d.line(0,.706,0,s*.289,.25,0,.026,CORD);
            d.box(s*.264,.201,0,.105,.131,.103,COPPER);
        }
        if(!near)return;
        rim(d,.337,.219,.045,.012,OXIDE,n);
        rim(d,-.14,.308,.032,.012,GOLD,n);
        rim(d,.074,.336,.031,.012,GOLD,n);
        d.push(0,-.038,-.315).lean(PI/4);
        d.box(0,0,0,.146,.146,.057,GOLD);
        d.box(0,0,-.037,.087,.087,.024,CREAM);
        d.pop();
        d.line(-.192,.157,-.234,-.135,.222,-.196,.021,CANDLE);
    }

    private static void fruit(FairPaint d,int hand,double a){
        d.push(.317*hand,-.009,-.122).lean(.437*hand+.029*sin(2*a));
        d.box(0,-.147,0,.038,.329,.036,OXIDE);
        d.push(.113,-.149,0).lean(-.86);
        d.box(0,0,0,.144,.327,.042,LEAF);
        d.box(0,.01,-.026,.031,.284,.023,0xb0cf56);
        d.pop();
        d.push(0,-.489,0).lean(-.171*hand);
        turn(d,7,0xb6bd34,-.271,0,-.184,.148,-.057,.18);
        turn(d,7,0xf5e45b,-.057,.18,.096,.113,.22,.083,.265,0);
        d.box(-.07,-.034,-.158,.041,.079,.018,CREAM);
        d.pop();
        d.pop();
    }

    private static void blossom(FairPaint d,int side){
        d.push(.3*side,0,-.175);
        d.box(0,-.142,0,.035,.317,.033,LEAF);
        d.push(0,-.31,0);
        for(int i=0;i<5;i++){
            d.push(0,0,0).lean(2*PI*i/5);
            d.box(0,.091,.005*i,.115,.151,.049,0xffeee7);
            d.pop();
        }
        d.box(0,0,-.041,.129,.124,.074,GOLD);
        d.pop();
        d.pop();
    }

    private static void brace(FairPaint d){
        d.push(FrostPear.ROOT,2.46,FrostPear.ROW);
        for(int s=-1;s<=1;s+=2){
            d.box(0,.34*s,0,1.035,.128,1.035,OXIDE);
            d.box(0,.34*s,0,1.056,.062,1.056,COPPER);
        }
        d.box(0,0,-.539,.267,.937,.076,0x23534d);
        for(int s=-1;s<=1;s+=2)d.box(0,.34*s,-.582,.108,.111,.054,GOLD);
        d.pop();
    }
}
