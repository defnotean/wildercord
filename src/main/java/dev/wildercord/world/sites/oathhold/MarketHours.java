package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static java.lang.Math.*;

/** Staggered breaks. A counter keeper gets one during existing time
 * off. People without a counter can nip out between two work periods. */
final class MarketHours {
    private MarketHours(){}
    enum Stop { STAGE, BREAD, TEA, WINDOW, COMPANY, BENCH }
    static final int MINIMUM=516;

    static int room(CityHours.Rhythm h,long sky,Task plan,boolean counter){
        if(!h.commute().personal() || h.essential() || h.watch() || h.authored())return 0;
        int t=h.phase(sky),day=h.salt(sky);
        if(t<h.commute().open()+71 || t>=h.wakeful()-672-h.commute().settle())return 0;
        int lunch=h.lunch()+floorMod(day,421)-210;
        int tea=h.tea()+floorMod(day>>>5,697)-348;
        if(t>=lunch-391 && t<lunch+h.length())return 0;
        int end=t<lunch?lunch-391:t<tea?tea:tea+h.visit();
        if(plan==DUTY){
            if(counter || h.free(sky) || t>=tea)return 0;
            boolean am=(day&2)==0;
            if(am!=(t<lunch))return 0;
            int start=am?h.commute().open()+144:lunch+h.length()+99;
            int margin=end-start-1012;
            if(margin<0)return 0;
            int out=start+floorMod(day>>>6,margin+1);
            if(t<out || t>out+300)return 0;
        }else if(plan==READ){
            // AfterWork refines a free stroll to the resident's
            // preferred activity. Don't displace a shift or a visit.
            if(h.plan(sky,false,false,0,0)!=STROLL)return 0;
        }else if(plan!=STROLL && plan!=SHOP)return 0;
        return end-t>=MINIMUM?min(1210,end-t):0;
    }
    static boolean canStay(Task plan){
        return plan==STROLL || plan==SHOP || plan==DUTY;
    }
    static boolean canStay(Task plan,boolean reading){
        return canStay(plan) || reading && plan==READ;
    }
    /** A worker may finish another small job while the stall opens.
     * Neither stopping the sun nor skipping the clock can extend
     * that first gap in the rota. There is no reservation. */
    record Later(long tick,long sky,int room,int delay){
        static @Nullable Later after(long tick,long sky,int room,int salt){
            int delay=128+floorMod(salt,87);
            return room>=MINIMUM+delay?new Later(tick,sky,room,delay):null;
        }
        int remaining(long now,long hour,Task task){
            if(task!=DUTY || now<tick || hour<sky)return 0;
            long elapsed=max(now-tick,hour-sky);
            return elapsed<=room-MINIMUM?room-(int)elapsed:0;
        }
        int chance(long now,long hour,Task task){
            return now>=tick+delay?remaining(now,hour,task):0;
        }
        @Nullable Later backAtWork(long now,long hour){
            int left=remaining(now,hour,DUTY);
            if(left==0)return null;
            // A full walk out and back can use up the original wait.
            // Still do a little work before considering a second walk.
            int pause=max(44+delay%28,delay-(int)(now-tick));
            return left>=MINIMUM+pause?new Later(now,hour,left,pause):null;
        }
    }
    record Wish(int hunger,int fatigue,int curiosity,int playful,int sociable,int salt,boolean money) {
        int value(Stop kind,int post,int distance,boolean neighbour,LifeHistory.Tie tie){
            if(tie.fear()>8 || tie.resentment()>11)return Integer.MIN_VALUE;
            int comfort=min(20,tie.familiarity()+max(0,tie.affection()))+(neighbour?21:0);
            int score=switch(kind){
                case STAGE->19+playful/3+curiosity/4;
                case TEA->money?23+fatigue/2+sociable/5:-1;
                case BREAD->money?5+hunger: -1;
                case WINDOW->5+curiosity/2;
                case COMPANY->neighbour || tie.warm()?18+sociable/2:-1;
                case BENCH->10+fatigue;
            };
            return score<0?Integer.MIN_VALUE:score+comfort+floorMod(CityHours.mix(salt^post),27)-distance;
        }
        boolean sit(){
            return fatigue>=34 || sociable<43 || (salt&1)!=0;
        }
        int linger(Stop stop){
            return switch(stop){
                case STAGE->292+playful+curiosity;
                case TEA->165+fatigue;
                case BREAD->105+hunger;
                case WINDOW->126+curiosity;
                case COMPANY->399+sociable;
                case BENCH->220+fatigue+curiosity;
            };
        }
    }
}
