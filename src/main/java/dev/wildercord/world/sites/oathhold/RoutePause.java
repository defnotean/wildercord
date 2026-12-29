package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** Only a particular walk is obstructed. At the post the person can
 * start a different errand even if that walk is still impassable.
 * Transient per-walker state. No route or block is reserved. */
record RoutePause(int lane,int misses,long check,long retry,boolean returning){
    static final RoutePause CLEAR=new RoutePause(0,0,0,0,false);
    private static final int LIMIT=3, LATER=1200;
    RoutePause blocked(int road,boolean back,boolean unloaded,long now){
        boolean same=road==lane;
        int prior=same && back==returning && now<check+LATER?misses:0;
        int count=unloaded?prior:min(10,prior+1);
        int wait=unloaded?184:min(480,67+46*prior);
        long later=same?retry:0;
        if(!back && count>=LIMIT)later=now+LATER;
        return new RoutePause(road,count,now+wait,later,back);
    }
    boolean turnBack(int road){
        return road!=0 && road==lane && (returning || misses>=LIMIT);
    }
    boolean waitHere(int road,int requested,long now){
        if(road==0)return requested==lane && now<max(check,retry);
        if(road!=lane || now>=check)return false;
        // An abandoned outward leg never delays taking the way back.
        return returning || road==requested && misses<LIMIT;
    }
    RoutePause depart(int road,long now){
        return road==lane && !turnBack(road) && now<check+LATER?this:CLEAR;
    }
    RoutePause home(long now){
        // Reaching a post in reverse is not proof that the original
        // way is clear. Preserve only its finite, local retry time.
        return retry>now?new RoutePause(lane,0,0,retry,false):CLEAR;
    }
}
