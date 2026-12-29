package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Read the save and goals without creating or advancing a conversation. */
public final class StreetPerformance {
    private static final BlockPos STAGE=new BlockPos(0,169,0);
    private StreetPerformance(){}
    public static CottonDay state(ServerLevel l){return ThreadBook.find(l,STAGE);}
    public static OathholdCitizen cast(ServerLevel l,int k){return BehindTheCurtain.as(l,STAGE,k);}
    public static int turn(ServerLevel l){
        var d=state(l);
        return d==null?-1:d.turn();
    }
    public static boolean ready(ServerLevel l,ServerPlayer p){
        var d=state(l);
        return d!=null && d.owe(p.getUUID(),l.getOverworldClockTime());
    }
    public static boolean settled(ServerLevel l,ServerPlayer p){
        var d=state(l);
        return d!=null && d.friend(p.getUUID()) && d.outcome()==CottonDay.GRANTED;
    }
    public static int step(ServerLevel l){
        var a=cast(l,12);
        var e=a==null?null:StillWater.trip(a);
        return e==null?0:e.phase();
    }
    public static int fish(ServerLevel l){
        var e=StillWater.trip(cast(l,12));return e==null?0:e.basket().raw();
    }
    public static String details(ServerLevel l){return String.valueOf(StillWater.trip(cast(l,12)));}
    public static boolean keptWaiting(ServerLevel l){
        var e=StillWater.trip(cast(l,12));
        return e!=null && e.phase()==SpareRod.WAIT && e.mark(SpareRod.HERE);
    }
    public static boolean outcome(ServerLevel l,boolean lie){
        var d=state(l);
        return d!=null && (lie?d.choice()==CottonDay.LIE && d.outcome()==CottonDay.BROKEN:
            d.choice()==CottonDay.NONE && d.outcome()==CottonDay.UNPICKED);
    }
    public static boolean quiet(ServerLevel l,ServerPlayer p,boolean completed){
        var e=StillWater.trip(cast(l,12));
        return e!=null && e.invited(p.getUUID()) && e.mark(SpareRod.HUSH)
            && e.mark(SpareRod.LISTENED)==completed;
    }
    public static boolean meal(ServerLevel l,ServerPlayer p){
        var e=StillWater.trip(cast(l,12));
        return e!=null && e.invited(p.getUUID()) && !e.basket().spare() && e.basket().landings()>0 &&
            e.basket().meals()>0 && e.mark(SpareRod.TAKEN) && e.mark(SpareRod.SHARED) && e.phase()==SpareRod.FINISHED;
    }
}
