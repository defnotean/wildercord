package dev.wildercord.aura.world;

import static dev.wildercord.aura.world.SectDuty.*;

/** Local directions have +z toward the mountain. Rooms, individual
 * choices and witnessed mischief use the same clock as sunlight. */
public final class SectDay {
    private SectDay(){}

    public enum Place { MARK, DESK, TABLE, BED, COURT }
    public enum Incident { NONE, DUMPLING, FISHING, SLEEPER, INK, BELL_ROPE, KITE, PAGES, BOUT }
    private static final Incident[] INCIDENTS=Incident.values();
    public enum Beat { NONE, MISCHIEF, CAUGHT, REPAIR }
    public record Plan(SectDuty duty,Place place,int x,int z,int lookX,int lookZ,Incident event,Beat beat){
        private Plan with(Incident event,Beat beat){
            return new Plan(duty,place,x,z,lookX,lookZ,event,beat);
        }
    }

    private static final Plan DRILLS=at(DRILL,Place.MARK,0,0);
    private static final Plan DESKS=at(STUDY,Place.DESK,-1,0);
    private static final Plan MEAL=at(EAT,Place.TABLE,1,0);
    private static final Plan DORM=at(SLEEP,Place.BED,-1,0);

    static Plan at(SectDuty duty,Place place,int dx,int dz){
        return new Plan(duty,place,0,0,dx,dz,Incident.NONE,Beat.NONE);
    }
    static Plan doAt(SectDuty duty,int x,int z,int dx,int dz){
        return new Plan(duty,Place.COURT,x,z,dx,dz,Incident.NONE,Beat.NONE);
    }

    /** The last light overlaps supper. Those with a job still have to
     * finish it and a hungry pupil won't skip the meal for an outing. */
    static boolean sunset(long time){
        int t=Math.floorMod(time,24000);
        return t>=11400 && t<13100;
    }
    static boolean stars(long time){
        int t=Math.floorMod(time,24000);
        return t>=13600 && t<17800;
    }
    static boolean canWatch(Plan p){
        if(p.event()!=Incident.NONE)return false;
        return switch(p.duty()){
            case DRILL, LEISURE, VIGIL, LISTEN, SOCIAL, STUDY, EAT, FISH -> true;
            default -> false;
        };
    }

    public static Incident incident(long time,int campus){
        // Deal without replacement. The next eight draws are shuffled
        // afresh, while both halves of a scene still agree after a relog.
        long day=Math.floorDiv(time,24000L);
        int seed=SectFriends.mix(Math.floorDiv(day,8)*59477+campus);
        int index=(Math.floorMod(day,8)*(1+((seed>>>8)&6))+seed)&7;
        index^=(index&1)<<2;
        if((seed&32)!=0)index^=(index>>>1)&3;
        return INCIDENTS[index+1];
    }

    public static Plan now(SectCast who,long time,int campus){
        int tick=Math.floorMod(time,24000);
        int seat=who.ordinal();
        int day=Math.floorMod(Math.floorDiv(time,24000L)+campus,7);
        int delay=(seat*137+day*47)%391;
        int t=tick-delay;
        if(t<0 || t>=18300)return night(who,day);
        if(t<1470)return dawn(who);
        if(t<4940){
            int breakAt=2670+Math.floorMod(SectFriends.mix(day*731+campus+seat*917),992);
            if(t>=breakAt && t<breakAt+640+((seat+day)%5)*65)return breakTime(who,day);
            return morning(who,day);
        }
        if(t<8250)return study(who,day);
        if(tick<11800)return afternoon(who,tick,incident(time,campus));
        if(t<13900){
            if(who==SectCast.INSTRUCTOR && t<12640)return at(VIGIL,Place.TABLE,1,0);
            if(who==SectCast.RINGER && t<12400)return doAt(BELL,13,23,0,1);
            if(who==SectCast.ELDER && t<12720)return at(SOCIAL,Place.TABLE,0,1);
            return supper(who);
        }
        if(t<16700)return evening(who,day);
        return windingDown(who,day);
    }

    private static Plan dawn(SectCast c){
        return switch(c){
            case NOVICE -> doAt(SWEEP,-12,-11,1,-1);
            case COPYIST -> at(COPY,Place.DESK,-1,0);
            case ORCHARD -> doAt(DELIVER,38,-10,1,0);
            case SPRINTER -> DRILLS;
            case VOTARY -> doAt(VIGIL,-22,25,0,-1);
            case RUNNER -> doAt(DELIVER,-38,-11,-1,0);
            case SLEEPER -> DORM;
            case DANCER -> doAt(LEISURE,-35,17,1,-1);
            case HERBALIST -> doAt(COOK,67,-12,1,0);
            case WANDERER -> doAt(SWEEP,-13,14,-1,0);
            case ANGLER -> doAt(FISH,29,-23,0,-1);
            case READER -> DESKS;
            case INTERMEDIATE -> doAt(WATCH,11,1,1,0);
            case INNER -> at(VIGIL,Place.BED,0,-1);
            case RINGER -> doAt(BELL,13,23,0,1);
            case SENTINEL -> doAt(WATCH,5,-16,0,-1);
            case INSTRUCTOR -> doAt(STUDY,-32,17,1,0);
            case ELDER -> doAt(VIGIL,6,25,0,1);
            case ARCHIVIST -> at(COPY,Place.DESK,1,0);
            case SWEEPER -> doAt(SWEEP,2,-19,-1,0);
            case GARDENER -> doAt(GARDEN,21,-23,0,-1);
        };
    }

    private static Plan morning(SectCast c,int day){
        return switch(c){
            case ORCHARD -> day%2==0?doAt(DELIVER,43,-9,-1,0):DRILLS;
            case SLEEPER -> day%2==1?doAt(SNOOZE,-31,24,0,-1):DRILLS;
            case READER -> day%3==1?at(COPY,Place.DESK,-1,0):DRILLS;
            case GARDENER -> doAt(GARDEN,-21,-23,0,-1);
            case ARCHIVIST -> at(COPY,Place.MARK,-1,0);
            case SWEEPER -> at(SWEEP,Place.MARK,1,0);
            default -> DRILLS;
        };
    }

    /** Personal habits break up long drills. The bell is shared. Who
     * stays to practice, slips off or catches up on work changes daily. */
    private static Plan breakTime(SectCast c,int d){
        return switch(c){
            case NOVICE -> d%2==0?doAt(SWEEP,-29,15,1,0):doAt(DELIVER,-10,-12,1,0);
            case COPYIST -> doAt(COPY,-38,11,1,0);
            case ORCHARD -> doAt(GARDEN,-24,-25,1,0);
            case SPRINTER -> d%3==1?DRILLS:doAt(WATCH,-6,20,0,1);
            case VOTARY -> doAt(VIGIL,-22,25,1,0);
            case RUNNER -> doAt(DELIVER,24,-10,1,0);
            case SLEEPER -> d%3==0?doAt(SWEEP,-23,18,1,0):doAt(SNOOZE,-31,24,0,-1);
            case DANCER -> doAt(LEISURE,-35,17,1,0);
            case HERBALIST -> doAt(GARDEN,21,-23,0,-1);
            case WANDERER -> doAt(WATCH,-11,14,-1,0);
            case ANGLER -> doAt(FISH,29,-23,0,-1);
            case READER -> doAt(STUDY,-32,17,0,-1);
            case INTERMEDIATE -> doAt(WATCH,9,1,1,0);
            case INNER -> doAt(VIGIL,6,25,0,1);
            case RINGER -> doAt(BELL,13,23,0,1);
            case SENTINEL -> doAt(WATCH,5,-16,0,-1);
            case INSTRUCTOR -> doAt(WATCH,10,2,1,0);
            case ELDER -> doAt(STUDY,-7,20,0,-1);
            case ARCHIVIST -> doAt(COPY,58,12,-1,0);
            case SWEEPER -> doAt(SWEEP,2,-19,-1,0);
            case GARDENER -> doAt(DELIVER,-13,-10,1,0);
        };
    }

    private static Plan study(SectCast c,int day){
        return switch(c){
            case COPYIST, READER -> at(COPY,Place.DESK,-1,0);
            case ANGLER -> day%2==0?DESKS:doAt(DELIVER,-46,10,-1,0);
            case HERBALIST -> day%3==0?doAt(GARDEN,-24,-25,1,0):DESKS;
            case INTERMEDIATE, RINGER -> at(STUDY,Place.DESK,0,-1);
            case INNER, SENTINEL -> at(SOCIAL,Place.DESK,0,1);
            case INSTRUCTOR -> at(SCOLD,Place.DESK,1,0);
            case ELDER -> at(STUDY,Place.DESK,0,-1);
            case ARCHIVIST -> at(COPY,Place.DESK,1,0);
            case SWEEPER -> at(DELIVER,Place.DESK,1,0);
            case GARDENER -> doAt(DELIVER,42,10,1,0);
            default -> DESKS;
        };
    }

    /** A witness comes over, speaks to the pupil, then stays to see
     * the repair through. Both halves derive their cue from the same
     * clock. A late visitor sees exactly the current beat. */
    public record Pair(SectCast pupil,SectCast witness,int x,int z,int dx,int dz,
                       SectDuty act,SectDuty repair,int taskX,int taskZ){}
    private static final Pair BUN=new Pair(SectCast.NOVICE,SectCast.HERBALIST,40,-11,0,1,
        HIDE,SWEEP,40,-9);
    private static final Pair POND=new Pair(SectCast.ANGLER,SectCast.GARDENER,29,-23,1,0,
        FISH,GARDEN,22,-23);
    private static final Pair BENCH=new Pair(SectCast.SLEEPER,SectCast.SPRINTER,-22,25,1,0,
        SNOOZE,SWEEP,-23,18);
    private static final Pair SPILL=new Pair(SectCast.COPYIST,SectCast.ARCHIVIST,58,12,1,0,
        HIDE,COPY,59,12);

    private static final Pair PEAL=new Pair(SectCast.RINGER,SectCast.SENTINEL,13,23,1,0,
        BELL,VIGIL,15,20);
    private static final Pair WIND=new Pair(SectCast.RUNNER,SectCast.DANCER,-27,-12,1,0,
        DELIVER,DELIVER,-21,-12);
    private static final Pair PARCHMENT=new Pair(SectCast.READER,SectCast.INSTRUCTOR,-40,11,1,0,
        STUDY,COPY,-37,10);
    // Leave the four occupied files (-34, -28, -22, -16) clear.
    // At z=2 there is another pupil teaching through cleanup.
    private static final Pair DARE=new Pair(SectCast.WANDERER,SectCast.INNER,-19,3,1,0,
        DRILL,SWEEP,-20,6);

    public static Pair pair(Incident incident){
        return switch(incident){
            case DUMPLING -> BUN;
            case FISHING -> POND;
            case SLEEPER -> BENCH;
            case INK -> SPILL;
            case BELL_ROPE -> PEAL;
            case KITE -> WIND;
            case PAGES -> PARCHMENT;
            case BOUT -> DARE;
            case NONE -> throw new IllegalArgumentException("No one on duty");
        };
    }

    private static Plan afternoon(SectCast c,int t,Incident event){
        var pair=pair(event);
        boolean pupil=c==pair.pupil;
        if(pupil || c==pair.witness){
            if(t<9840){
                if(pupil)return doAt(pair.act,pair.x,pair.z,0,-1).with(event,Beat.MISCHIEF);
                return doAt(WATCH,pair.x+pair.dx*4,pair.z+pair.dz*4,-pair.dx,-pair.dz)
                    .with(event,Beat.MISCHIEF);
            }
            if(t<10700){
                return (pupil?doAt(APOLOGIZE,pair.x,pair.z,pair.dx,pair.dz)
                    :doAt(SCOLD,pair.x+pair.dx*2,pair.z+pair.dz*2,-pair.dx,-pair.dz))
                    .with(event,Beat.CAUGHT);
            }
            int x=pair.taskX,z=pair.taskZ;
            if(event==Incident.FISHING){
                return (pupil?doAt(GARDEN,x,z,0,-1):doAt(WATCH,x-2,z,1,0)).with(event,Beat.REPAIR);
            }
            if(pupil)return doAt(pair.repair,x,z,-pair.dx,-pair.dz).with(event,Beat.REPAIR);
            return doAt(WATCH,x+pair.dx*2,z+pair.dz*2,-pair.dx,-pair.dz).with(event,Beat.REPAIR);
        }
        return switch(c){
            case SWEEPER -> doAt(SWEEP,-9,13,-1,0);
            case GARDENER -> doAt(GARDEN,-25,-26,1,0);
            case ARCHIVIST -> at(COPY,Place.DESK,1,0);
            case ELDER -> doAt(WATCH,10,2,1,0);
            case ORCHARD -> doAt(COOK,67,-12,1,0);
            case WANDERER -> doAt(WATCH,-13,-10,1,0);
            case DANCER -> doAt(LEISURE,-15,-10,1,0);
            default -> DRILLS;
        };
    }

    private static Plan supper(SectCast c){
        return switch(c){
            case ORCHARD -> doAt(DELIVER,65,-13,1,0);
            case HERBALIST -> doAt(COOK,67,-12,1,0);
            default -> MEAL;
        };
    }

    private static Plan evening(SectCast c,int day){
        return switch(c){
            case NOVICE -> doAt(SOCIAL,-16,18,1,0);
            case RUNNER -> doAt(SOCIAL,-14,18,-1,0);
            case SPRINTER -> day%2==0?DRILLS:doAt(VIGIL,-25,24,0,-1);
            case VOTARY -> doAt(VIGIL,0,20,0,1);
            case COPYIST -> doAt(COPY,58,12,1,0);
            case READER -> doAt(STUDY,61,12,-1,0);
            case WANDERER -> doAt(WATCH,10,-17,-1,0);
            case DANCER -> doAt(LEISURE,-6,10,1,-1);
            case ORCHARD,HERBALIST -> MEAL;
            case SLEEPER -> DORM;
            case ANGLER -> doAt(FISH,28,-23,0,-1);
            case INTERMEDIATE,INNER -> day%3==0?DRILLS:at(SOCIAL,Place.BED,0,-1);
            case RINGER -> doAt(BELL,13,23,0,1);
            case SENTINEL -> doAt(WATCH,-5,-16,0,-1);
            case INSTRUCTOR -> doAt(SOCIAL,-10,23,1,0);
            case ELDER -> doAt(SOCIAL,-8,23,-1,0);
            case ARCHIVIST -> doAt(WATCH,53,12,1,0);
            case SWEEPER -> doAt(SNOOZE,30,24,0,-1);
            case GARDENER -> doAt(SOCIAL,30,-23,-1,0);
        };
    }

    private static Plan windingDown(SectCast c,int day){
        return switch(c){
            case READER -> at(STUDY,Place.DESK,-1,0);
            case VOTARY -> at(VIGIL,Place.MARK,0,1);
            case SENTINEL -> doAt(WATCH,4,-15,0,-1);
            case RINGER -> doAt(BELL,13,23,0,1);
            case ARCHIVIST -> at(COPY,Place.DESK,1,0);
            case ELDER -> doAt(VIGIL,-6,23,0,1);
            case INSTRUCTOR -> at(VIGIL,Place.BED,1,0);
            case INNER, INTERMEDIATE -> day%2==0?at(VIGIL,Place.BED,0,-1):DORM;
            case GARDENER -> doAt(SWEEP,38,-11,-1,0);
            default -> night(c,day);
        };
    }

    private static Plan night(SectCast c,int day){
        return DORM;
    }
}
