package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static java.lang.Math.*;

/**
 * A resident can leave the bedroom by the back stair, turn off at the
 * pump, then stop for breakfast before opening up. The street maps are
 * stored from the post outwards. Where two walks share a stretch, the
 * resident can change roads at the last common paving stone.
 *
 * Calculated once per schedule. The times budget the walk and the
 * service at the destination. They never grant arrival, food or sleep.
 */
record CivicCommute(int basinTurn,int tableTurn,int breakfast,int work,int open,int lunchLength,int settle){
    private static final int DRESS=163, WASH=42, BITE=86;
    // The calendar is sampled every 17 to 24 ticks. Allow a change
    // of goal, turning at the counter and a few unhurried seconds.
    private static final int CHANGE=32;
    static CivicCommute fixed(int work,int length){
        return new CivicCommute(0,0,work/2,work,work,length,0);
    }
    boolean personal(){return open>work;}

    private static int shared(CivicRoads.Walk a,CivicRoads.Walk b){
        int last=min(a.last(),b.last()),turn=0;
        while(turn<last && a.step(turn+1)==b.step(turn+1))turn++;
        return turn;
    }
    static int walk(CivicRoads.Walk road,int start,int pace){
        // AfterWork uses 87% pace on a tired morning. A bend needs
        // a turn and a stair can slow a step even in a clear street.
        int ticks=(int)ceil((road.last()-start)*1000./(.87*pace));
        for(int i=start+1;i<=road.last();i++){
            if(road.door(i) || road.stair(i))ticks+=2;
            if(i>start+1 && road.step(i)-road.step(i-1)!=road.step(i-1)-road.step(i-2))ticks++;
        }
        return ticks;
    }
    static CivicCommute between(CivicRoads.Home h,int pace,int work,int length){
        int pump=shared(h.sleep,h.wash);
        int table=shared(h.wash,h.dinner);
        int wash=walk(h.sleep,pump,pace)+walk(h.wash,pump,pace);
        int eat=walk(h.wash,table,pace)+walk(h.dinner,table,pace);
        int back=walk(h.dinner,0,pace);
        int extra=CounterQueue.allowance(h.dinner,true);
        int breakfast=max(work/2,DRESS+wash+WASH+CHANGE*2+CounterQueue.allowance(h.wash,false));
        int leave=max(work,breakfast+eat+BITE+CHANGE*2+extra);
        // On a free day the longest approach to lunch is from a
        // friend's door. A shopper is already at the food counter.
        int visit=walk(h.visit,0,pace);
        int midday=max(length,visit+back+BITE+CHANGE*2+extra);
        int settle=max(visit,walk(h.leisure,0,pace))+CHANGE;
        return new CivicCommute(pump,table,breakfast,leave,leave+back+CHANGE,midday,settle);
    }

    /** A coincident floor plan above or below is a different street.
     * Match the physical arrival tolerances in AlongTheStreet.go. */
    boolean joins(int road,Task plan,CivicRoads.Walk current,BlockPos base,double x,double y,double z){
        int turn=road==1 && plan==Task.WASH?basinTurn:road==2 && plan==Task.BREAKFAST?tableTurn:0;
        if(turn<=0 || turn>current.last())return false;
        int p=current.step(turn);
        double dx=x-base.getX()-CivicRoads.x(p)-.5,dz=z-base.getZ()-CivicRoads.z(p)-.5;
        double rise=abs(y-base.getY()-CivicRoads.y(p));
        return dx*dx+dz*dz<.117*.117 &&
            (rise<.242 || (current.stair(turn) || current.slab(turn)) && rise<.61);
    }
}
