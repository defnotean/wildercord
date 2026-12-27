package dev.wildercord.client.oathhold;

import static dev.wildercord.world.sites.oathhold.WheelClock.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Wrought iron, a pair of tensioned rims and twelve gravity-hung
 * striped hoods. The coaches rotate about the axle, never about the rider. */
final class ShowWheel {
    private ShowWheel(){}
    private static final int BLACK=0x291d29,IRON=0x604242,WOOD=0x954a26,
        IVORY=0xffe3a6,RED=0xc51e20,LAMP=0xffef8b,INK=0x260f1b;
    private static final int[] BOTH={-1,1};

    static void draw(FairPaint d,double t,boolean near,boolean night){
        double roll=phase(t,0);
        d.push(0,H,0).lean(roll);
        for(int s:BOTH){
            d.push(0,0,s*2.51).yaw(s<0?PI:0);
            rim(d,R,BLACK,near);
            rim(d,R-1.173,IRON,near);
            for(int j=0;j<12;j++){
                d.push(0,0,0).lean(PI*j/6);
                spoke(d,near);
                d.pop();
            }
            d.pop();
            d.push(0,0,s*8.796).yaw(s<0?PI:0);
            cog(d,near);
            d.pop();
        }
        d.pop();
        for(int j=0;j<HOURS;j++){
            double a=phase(t,j);
            d.push(x(a),height(a),0);
            coach(d,j,near,night);
            d.pop();
        }
    }

    private static void rim(FairPaint d,double radius,int metal,boolean near){
        for(int j=0;j<72;j++){
            double k=j*PI/36;
            d.push(0,0,0).lean(k);
            double w=radius*.089;
            d.box(0,-radius,0,w,.525,.42,metal);
            d.box(0,.149-radius,.223,w,.079,.044,COPPER);
            if(near || j%2==0)d.box(0,-radius,.266,.126,.146,.116,j%3==0?CANDLE:GOLD);
            d.box(0,-radius-.165,.223,w,.063,.044,IRON);
            if(j%3==1 && radius<R)d.line(-1,-radius,0,1,-R,0,.119,COPPER);
            if(j%3==2 && radius<R)d.line(-1,-R,0,1,-radius,0,.119,COPPER);
            d.pop();
        }
    }

    private static void spoke(FairPaint d,boolean near){
        d.box(0,-9.4,0,.439,17.33,.489,IRON);
        d.box(0,-9.4,.221,.222,16.9,.089,RUSSET);
        for(int s:BOTH){
            d.line(.875*s,-2,0,.23*s,-16.964,0,.142,BLACK);
            d.line(.301*s,-13.159,0,4.451*s,-16.196,0,.074,GOLD);
            if(near){
                d.line(.616*s,-3.1,0,3.89*s,-16.332,0,.039,COPPER);
                d.line(0,-6.76,0,2.81*s,-6.209,0,.091,IRON);
            }
        }
        d.box(0,-4.160,0,1.43,.285,.536,BLACK);
        d.box(0,-11.352,0,.972,.284,.516,COPPER);
        d.box(0,-16.817,.258,.918,.698,.209,GOLD);
        d.box(0,-R,.239,1.145,1.024,.356,GOLD);
    }

    private static void cog(FairPaint d,boolean near){
        for(int i=0;i<16;i++){
            d.push(0,0,0).lean(PI*i/8);
            d.box(0,3.964,0,.842,.866,.68,OXIDE);
            d.box(0,4.19,.066,.72,.371,.7,GOLD);
            if(i%2==0){
                d.box(0,2.13,0,.677,2.76,.711,RUSSET);
                d.box(0,2.13,.382,.231,2.03,.093,GOLD);
                if(near)d.box(0,2.361,.476,.256,.256,.154,CANDLE);
            }
            d.pop();
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,36,COPPER,-.48,3.365,-.4,3.844,.393,3.844,.489,3.652,.43,3.259,-.48,3.365);
        TurnedMetal.rim(d,.471,3.692,.148,.095,GOLD,36);
        turn(d,24,STEEL,-1.36,1.44,.33,1.745,.597,1.536,.631,0);
        TurnedMetal.rim(d,.579,1.661,.25,.17,GOLD,24);
        d.pop();
        d.push(0,0,.646);
        sun(d,1.337,12);
        d.pop();
    }

    private static void coach(FairPaint d,int index,boolean near,boolean night){
        int cloth=index%3==0?0x9e1335:index%3==1?RED:0xe94427;
        d.box(0,0,0,.21,.239,5.82,STEEL);
        d.box(0,-.226,0,.21,.632,.192,GOLD);
        for(int s:BOTH){
            d.box(0,0,s*2.947,.748,.727,.164,BLACK);
            d.box(0,0,s*3.07,.433,.435,.174,GOLD);
            d.box(0,-.073,s*1.071,.272,.457,.221,COPPER);
        }
        d.push(0,-DROP,0);
        d.box(0,-.146,0,3.33,.287,3.292,WOOD);
        d.box(0,-.216,0,3.443,.117,3.429,GOLD);
        d.box(0,-.378,0,2.693,.189,2.746,STEEL);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/2);
            boolean open=(i&1)==0;
            d.box(1.536,1.278,1.536,.182,2.594,.181,BLACK);
            d.box(1.536,1.327,1.536,.145,2.47,.217,COPPER);
            d.box(1.536,2.04,1.536,.279,.276,.279,GOLD);
            if(!open){
                d.box(0,.399,1.534,2.99,.8,.124,DARK);
                d.box(0,.281,1.177,2.351,.539,.641,WOOD);
                d.box(0,.568,1.177,2.36,.084,.668,cloth);
                d.box(0,.855,1.539,3.31,.129,.239,GOLD);
                if(near){
                    d.box(0,.411,1.641,1.102,.51,.1,COPPER);
                    for(double x:new double[]{-1.094,0,1.094}){
                        d.push(x,.417,1.73).lean(PI/4);
                        d.box(0,0,0,.356,.356,.094,x==0?IVORY:GOLD);
                        d.pop();
                    }
                }
            }else{
                for(int s:BOTH){
                    d.box(1.153*s,.391,1.53,.707,.801,.149,DARK);
                    d.box(1.178*s,.849,1.53,.817,.129,.211,GOLD);
                    d.box(.796*s,.454,1.53,.087,.885,.178,COPPER);
                }
            }
            d.box(0,2.351,1.564,3.275,.177,.21,WOOD);
            for(int k=0;k<7;k++){
                double x=(k-3)*.506;
                int stripe=(k&1)==0?cloth:IVORY;
                d.panel(d.pos(x-.255,2.515,1.777),d.pos(x+.255,2.515,1.777),
                    d.pos((x+.255)*.127,3.079,.229),d.pos((x-.255)*.127,3.079,.229),stripe);
                if(near || (k&1)==0)d.box(x,2.427,1.752,.507,.171+.047*(k%2),.083,stripe);
            }
            d.box(0,2.315,1.69,3.432,.054,.099,GOLD);
            d.pop();
        }
        d.box(0,3.091,0,.566,.13,.563,GOLD);
        if(night)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int s:BOTH)d.box(s*1.386,2.111,s*1.382,.338,.361,.317,LAMP);
        d.stallLight(night);
        d.pop();
    }
}
