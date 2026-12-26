package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairPitch;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;

/** Everything sold here fits on a wooden tray. */
final class Peel {
    private Peel(){}
    private static final int PEEL=0xfe6921,RIND=0xd34118,LEAF=0x639540,
        HUSK=0xad5f37,STEM=0x504127,SAFFRON_RED=0xa62323,SPICE=0xf3902f;

    static void canopy(FairPaint d,double t,int seed){
        for(int i=0;i<17;i++){
            double turn=i*2.39996+seed;
            double size=i%2==0?1.126:.947;
            double r=3.43+.316*sin(i);
            d.push(r*cos(turn),-1.161+.61*sin(seed+i*19),r*sin(turn)).yaw(turn)
                .lean(.138*sin(t*PI/80+.719*i)).scale(size);
            d.box(0,-.971,0,.071,1.841,.073,STEM);
            d.push(0,-1.876,0);
            fruit(d,i<6);
            if(i%3==0){
                d.push(.517,.179,0).scale(.81);
                fruit(d,false);
                d.pop();
            }
            d.pop();d.pop();
        }
    }

    private static void fruit(FairPaint d,boolean leaf){
        d.box(0,0,0,.752,.445,.511,RIND);
        d.box(0,.049,0,.557,.647,.543,PEEL);
        d.box(0,.051,0,.496,.438,.713,0xff851b);
        d.box(0,.046,0,.593,.087,.617,PEEL);
        d.box(-.134,.183,.369,.134,.103,.051,LIGHT);
        d.box(0,.357,0,.104,.21,.093,STEM);
        if(leaf){
            d.push(.207,.488,.041).lean(.274);
            d.box(0,0,0,.431,.152,.354,LEAF);
            d.box(.244,0,0,.174,.098,.221,0x92be42);
            d.pop();
        }
    }

    private static void tray(FairPaint d){
        d.box(0,.074,0,1.28,.133,.923,0x8f4e29);
        for(int s:BOTH){
            d.box(s*.623,.201,0,.084,.329,.935,HUSK);
            d.box(0,.216,s*.447,1.308,.158,.084,0xd29456);
            d.box(s*.586,.209,.5,.083,.092,.046,0x89512c);
        }
    }

    static void crate(FairPaint d,int s,double t){
        for(int j=-1;j<=1;j++){
            d.push(j*1.261,0,0).scale(.947);
            tray(d);
            for(int i=0;i<4;i++){
                d.push((i/2-.5)*.621,.366,((i%2)-.5)*.416).yaw(i*1.17).scale(.671);
                fruit(d,false);
                d.pop();
            }
            d.push(0,.787,0).scale(.836).yaw(s*.516);
            fruit(d,true);
            d.pop();
            if(j==0){
                d.push(.383,.712,.106).scale(.599);
                fruit(d,false);
                d.pop();
            }
            d.pop();
        }
        d.push(1.16*s,0,-.315);
        d.box(0,.881,0,.072,1.718,.092,STEM);
        d.push(0,1.361,0).lean(.099*sin(t*PI/120));
        d.box(0,0,.097,.871,.597,.132,HUSK);
        d.box(0,0,.172,.791,.493,.082,MILK);
        d.push(0,0,.229).scale(.532);
        fruit(d,false);
        d.pop();d.pop();d.pop();
    }

    static void dishes(FairPaint d,int side,boolean sweet){
        for(int j=-1;j<=1;j++){
            d.push(j*1.537,0,0);
            tray(d);
            if(sweet){
                for(int i=-1;i<=1;i++){
                    d.push(i*.326,.206,i*.188).lean(i*.139);
                    d.box(0,.688,0,.047,1.373,.069,0xd7ad6c);
                    for(int k=0;k<3;k++){
                        int shade=j==side?SAFFRON_RED:j==0?SPICE:0xc93257;
                        d.box(0,.792+k*.302,0,.258,.245,.312,shade);
                        d.box(0,.806+k*.302,0,.301,.183,.241,brighten(shade,29));
                        d.box(-.061,.853+k*.302,.16,.073,.054,.041,LIGHT);
                    }
                    d.pop();
                }
                d.box(0,.541,0,.732,.339,.511,0xc88757);
                d.box(0,.718,0,.782,.091,.538,HONEY);
            }else{
                for(int k=0;k<2;k++){
                    int shade=j==0?SPICE:j>0?SAFFRON_RED:LEAF;
                    d.push(k*.601-.303,.149,0);
                    d.box(0,.154,0,.527,.352,.647,0x96522d);
                    d.box(0,.31,0,.623,.164,.69,0xe1a75d);
                    d.box(0,.553,0,.56,.465,.627,0xc98a54);
                    d.box(0,.817,0,.617,.176,.684,HONEY);
                    d.box(0,.946,0,.574,.16,.628,shade);
                    d.box(0,1.043,0,.422,.139,.436,brighten(shade,21));
                    d.box(0,1.157,0,.251,.126,.298,shade);
                    d.push(.122,1.177,0).lean(-.311);
                    d.box(0,.11,0,.082,.651,.112,MILK);
                    d.pop();d.pop();
                }
            }
            d.pop();
        }
    }
}
