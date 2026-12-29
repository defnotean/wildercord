package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.OpenHouses;

/** A folded paper spinner over each door that remembers the player.
 * Its two neighbours picked out the colours between them. */
final class WindowFavours {
    private WindowFavours(){}
    static void wheel(FairPaint d,OpenHouses h,double time,int k){
        int mate=OpenHouses.ALL.get(h.id()^1).job();
        int border=ShopFrame.light(h.job());
        int other=mate==h.job()?MOSS:ShopFrame.fold(mate);
        rod(d,OXIDE,.078,0,5.371,1.442,0,4.965,2.043);
        rod(d,COPPER,.052,0,4.965,2.043,0,3.881,2.043);
        turnAt(d,h,time,k,border,other);
    }
    private static void turnAt(FairPaint d,OpenHouses h,double t,int k,int c,int other){
        int petals=5+h.id()/2%3;
        double v=.097*t+.795*sin(t*.077)+h.id()*13;
        d.push(0,3.881,2.043).yaw(.45*sin(t*.045+h.id()));
        d.box(0,0,0,.142,.154,.49,COPPER);
        if(k>0){
            halo(d,.543,.037,15);
            for(int i=0;i<4;i++){
                d.push(0,0,0).lean(i*PI*.5);
                d.box(0,.524,0,.088,.094,.075,CANDLE);
                d.pop();
            }
        }
        d.push(0,0,.135).lean((h.id()%2==0?1:-1)*v);
        for(int j=0;j<petals;j++){
            d.push(0,0,0).lean(j*(2*PI/petals));
            int ink=j%2==0?c:other;
            if(k==0)d.box(.014,.269,0,.147,.385,.048,ink);
            else{
                stem(d,ink,.36,5,0,.045,.009,.014,-.048,.243,-.012,.124,-.048,.425,.015,.121,.103,.485,.076,.009);
                stem(d,brighten(ink,71),.42,4,.012,.072,.011,.022,.102,.277,.052,.099,
                    .103,.481,.076,.009);
                rod(d,GOLD,.021,0,.085,.05,.119,.441,.098);
            }
            d.pop();
        }
        d.pop();
        oval(d,GOLD,0,0,.217,.148,.148,.073,8);
        oval(d,CLARET,0,0,.267,.098,.098,.063,6);
        if(k>0)glint(d,-.022,.021,.334,.069,SNOWCAP);
        d.pop();
    }
}
