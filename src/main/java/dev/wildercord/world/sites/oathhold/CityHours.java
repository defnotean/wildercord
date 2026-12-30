package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import static java.lang.Math.*;

/**
 * A local day starts when the resident wakes up. Commitments, the
 * weather and tiredness can change a day's work without changing the
 * birth rhythm. All times are in overworld calendar ticks.
 */
public final class CityHours {
    private CityHours(){}
    public enum Task {
        DUTY, LEAVE, WASH, BREAKFAST, GO_HOME, SLEEP, DRESS, DINNER, SHOP,
        READ, MAKE, STROLL, VISIT, SUPPER, RECOVER, SHELTER, BEAT, WATCH, TALK,
        FIGHT, GUARD, SHOUT, FALL_BACK, BREATHE, COVER, QUESTION, INSPECT, RELIEF, LANTERN;
        public static Task read(long action){
            int k=(int)(action&63);
            return k<ALL.length?ALL[k]:DUTY;
        }
        private static final Task[] ALL=values();
        boolean food(){return this==BREAKFAST || this==DINNER || this==SUPPER;}
        static @org.jspecify.annotations.Nullable Task finished(String name){
            return switch(name){
                case "STROLL"->STROLL;
                case "SHOP"->SHOP;
                case "VISIT"->VISIT;
                case "BREAKFAST"->BREAKFAST;
                case "DINNER"->DINNER;
                case "SUPPER"->SUPPER;
                default->null;
            };
        }
    }
    static final int DAY=24000;
    static int mix(int k){
        k^=k>>>16;k*=0x7feb352d;k^=k>>>15;k*=0x846ca68b;
        return k^k>>>16;
    }
    record Rhythm(int seed,int dawn,int weekDay,CivicCommute commute,int lunch,int tea,
                  int visit,int wakeful,int pace,boolean night,boolean essential,boolean authored,boolean watch){
        /** Late audiences work the next morning's second shift. Move
         * breakfast and supper together so nobody loses sleep. */
        Rhythm lateCurtain(){
            int start=141+floorMod(seed>>>3,769);
            return new Rhythm(seed,start,weekDay,commute,lunch,tea,visit,wakeful,
                pace,night,essential,authored,watch);
        }
        int phase(long sky){return floorMod(sky-dawn,DAY);}
        long date(long sky){return floorDiv(sky-dawn,DAY);}
        int day(long sky){return floorMod(date(sky),7);}
        boolean free(long sky){return !essential && !authored && (day(sky)==weekDay || !watch && day(sky)==(weekDay+3)%7 && (seed&7)==3);}
        boolean sleeping(long sky){return phase(sky)>=wakeful;}
        int work(){return commute.work();}
        int length(){return commute.lunchLength();}
        int returnAt(){return floorMod(dawn+commute.open(),DAY);}
        String opening(){return clock(returnAt());}
        double speed(){return pace*.001;}
        int salt(long sky){return mix(seed+Long.hashCode(date(sky))*731);}
        Task plan(long sky,boolean rain,boolean hurt,int hunger,int fatigue){
            return plan(sky,rain,hurt,hunger,fatigue,0);
        }
        Task plan(long sky,boolean rain,boolean hurt,int hunger,int fatigue,int meals){
            int t=phase(sky);
            if(t>=wakeful)return Task.SLEEP;
            if(t<163)return Task.DRESS;
            if(t<work()){
                if(t<commute.breakfast())return Task.WASH;
                return Task.BREAKFAST;
            }
            if(t>=wakeful-672)return Task.SUPPER;
            if(hurt && !essential && !authored)return Task.RECOVER;
            // An assigned stage, a guide, or a specialist service
            // already has working scenes of its own.
            if(authored)return Task.DUTY;
            int day=salt(sky);
            int meal=lunch+floorMod(day,421)-210;
            // Keep the paid lunch break together. The first bite
            // immediately lowers hunger, even before the usual bell.
            if(!commute.personal() && hunger>=72)meal-=391;
            int serve=commute.personal() && (hunger>=72 || (meals&2)!=0)?meal-391:meal;
            if(t>=serve && t<meal+length())return Task.DINNER;
            if(!watch && fatigue>78 && t>=tea-530 && t<tea)return Task.RECOVER;
            if(essential)return Task.DUTY;
            boolean free=free(sky);
            int breakAt=tea+floorMod(day>>>5,697)-348;
            if(free && t>=wakeful-672-commute.settle())return Task.RECOVER;
            if(free && t<meal && t>=work()+863)return (day&1)==0?Task.SHOP:Task.VISIT;
            if(free && t>=meal+length() && t<breakAt)return rain?Task.SHELTER:Task.STROLL;
            if(t>=breakAt && t<breakAt+visit){
                if(rain)return (seed&1)==0?Task.SHELTER:Task.VISIT;
                return switch(floorMod(day,6)){
                    case 0,2->Task.VISIT;
                    case 1->Task.SHOP;
                    default->Task.STROLL;
                };
            }
            if(free)return (day&3)==3?Task.VISIT:Task.RECOVER;
            if(watch)return Task.BEAT;
            return Task.DUTY;
        }
    }
    /** Bedside timing is stable across save/reload, independent of
     * rank appearance or the player's arrival. */
    static Rhythm make(CivicRoads.Home room,UUID id,int patience,int energy,int sociable,
                       boolean authored,boolean essential){
        int seed=mix(id.hashCode()+Integer.rotateLeft(mix(room.post),11));
        boolean watch=room.role.equals("watchman");
        boolean night=!authored && !essential && (watch?floorMod(mix(room.post),8)<3:
            switch(room.role){
                case "scholar","fishmonger","sweeper","alchemist","townsfolk"->floorMod(seed,11)==2;
                default->false;
            });
        int early=authored?-1377:switch(room.role){
            case "baker","fishmonger"->-2354;
            case "scholar","banker","noble"->-188;
            case "sweeper","artisan","watchman"->-1388;
            default->-875;
        };
        int wake=floorMod((night?10312:early)+floorMod(seed>>>3,authored?985:1837),DAY);
        int work=authored?673:809+floorMod(seed>>>4,640);
        int lunch=5390+floorMod(seed>>>1,2396);
        int length=914+patience*4+floorMod(seed,193);
        int tea=10016+floorMod(seed>>>11,1998);
        int visit=946+sociable*6;
        int wakeful=authored?18150+floorMod(seed,905):15564+floorMod(seed>>>8,1866)+energy*3;
        int pace=135+floorMod(seed,28)+energy/11;
        var commute=authored || essential || watch || room.lease()?CivicCommute.fixed(work,length):
            CivicCommute.between(room,pace,work,length);
        if(commute.personal())lunch=max(lunch,commute.open()+391+210+863);
        return new Rhythm(seed,wake,floorMod(seed>>>9,7),commute,lunch,tea,visit,
            wakeful,pace,night,essential,authored,watch);
    }
    static String clock(int t){
        int minute=floorMod(360+t*60/1000,1440);
        int a=minute/60,b=minute%60;
        return (a<10?"0":"")+a+":"+(b<10?"0":"")+b;
    }
}
