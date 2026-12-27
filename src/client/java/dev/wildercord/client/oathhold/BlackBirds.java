package dev.wildercord.client.oathhold;

import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** The letter bell. The hammer lags the body when the gears reverse. */
final class BlackBirds {
    private BlackBirds(){}
    static void post(FairPaint d,double t,boolean close){
        double h=t%444;
        double weight=span(h,0,17,92,155),phase=PI*h/27;
        d.push(0,35.28,0).lean(weight*.367*sin(phase));
        d.box(0,-.154,0,5.992,.841,1.25,STEEL);
        for(int s:new int[]{-1,1}){
            d.box(s*2.287,-.17,0,.389,1.105,1.421,GOLD);
            d.box(s*.582,-1.29,0,.289,2.37,.419,COPPER);
            d.box(s*2.36,-2.171,0,.137,4.08,.183,OXIDE);
        }
        int n=close?48:24;
        turn(d,n,DARK,-7.182,3.387,-6.317,2.712,-4.08,1.971,-2.5,1.803,-2,0);
        turn(d,n,0xffba31,-7.182,3.384,-7.143,3.725,-6.753,3.475,-6.26,3.052,
            -5.263,2.611,-3.234,2.339,-2.366,2.155,-1.816,1.615,-1.743,.732,-1.18,.574,-1.031,0);
        rim(d,-7.064,3.73,.249,.096,CANDLE,n);
        rim(d,-6.317,3.182,.184,.094,OXIDE,n);
        rim(d,-6.11,3.063,.132,.091,GOLD,n);
        rim(d,-3.206,2.41,.214,.095,COPPER,n);
        rim(d,-2.379,2.226,.215,.111,CANDLE,n);
        for(int i=0;i<14;i++){
            d.push(0,0,0).yaw(i*PI/7);
            d.line(-.48,-3.582,2.373,0,-3.988,2.518,.098,COPPER);
            d.line(0,-3.988,2.518,.48,-3.582,2.373,.098,COPPER);
            d.box(0,-4.828,2.597,.271,.285,.169,CANDLE);
            d.pop();
        }
        d.push(0,-2.72,0).lean(.366*weight*sin(phase+1.323));
        turn(d,16,STEEL,-5.125,.127,-.81,.121);
        turn(d,16,COPPER,-5.643,0,-5.425,.41,-5.159,.543,-4.892,.463,-4.717,.173,-4.66,0);
        d.pop();
        d.pop();
    }
}
