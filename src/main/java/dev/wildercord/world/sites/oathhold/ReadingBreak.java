package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static java.lang.Math.*;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/** A long gap between errands can be enough for another chapter. Use
 * ordinary benches and the same path, book, audience and return journey
 * as a market visit. Never displace a queue, patrol or scheduled customer. */
final class ReadingBreak {
    private ReadingBreak(){}
    static final int OUT=8;
    private static final int RESERVE=68;
    private static final int QUANTUM=32;
    private static final int LIMIT=1056;
    private static final int MINIMUM=384;

    static int after(int salt,int patience){
        return 108+floorMod(CityHours.mix(salt),154)+patience;
    }

    /** A completed job can leave a long gap in the original appointment.
     * Look through it without advancing or mutating the real timetable. */
    static int room(CityHours.Rhythm clock,long sky,int hunger,int fatigue,int meals,int spent,
                    @Nullable Task finished){
        if(!clock.commute().personal() || clock.essential() || clock.watch() || clock.authored()
            || (spent&OUT)!=0 || hunger>=67 || fatigue>=71)return 0;
        int phase=clock.phase(sky);
        int limit=min(LIMIT,clock.wakeful()-672-clock.commute().settle()-phase);
        if(phase<clock.commute().open() || limit<MINIMUM+RESERVE)return 0;
        int last=0;
        for(int dt=0;dt<=limit;dt+=QUANTUM){
            Task task=clock.plan(sky+dt,false,false,min(100,hunger+dt/165),fatigue,meals);
            if(task==DINNER && (spent&2)!=0 && (meals&2)!=0)break;
            if(task!=RECOVER && task!=finished &&
                !(task==DINNER && (meals&2)!=0))break;
            last=dt;
        }
        return last>=MINIMUM+RESERVE?last-RESERVE:0;
    }

    static int duration(int room,int walk,int curiosity,int patience){
        int spare=room-2*walk-64;
        return spare<144?0:min(spare,221+2*curiosity+patience);
    }

    static @Nullable MarketStop find(AfterWork day,BlockPos base,int room,int salt){
        var actor=day.actor;
        var benches=MarketPath.benches(actor,actor.workplace(),salt);
        if(benches.isEmpty())return null;
        var history=ReturnVisit.recall(Life.history(actor),actor.level().getGameTime(),null,null);
        if(history!=null && history.kind()==MarketHours.Stop.BENCH)
            benches.sort(java.util.Comparator.comparingInt(b->history.place().equals(b.seat())?0:1));
        // Check reservations around the seat, including readers approaching
        // from a different street. Also respect someone already sitting down.
        int tried=0;
        for(var chair:benches){
            if(MarketStop.claimed(actor,chair,actor))continue;
            var path=MarketPath.find(actor,base,chair.stop());
            if(path!=null && path.last()>0){
                int walk=CivicCommute.walk(path,0,day.hours().pace());
                int time=duration(room,walk,Life.trait(actor,CURIOSITY),Life.trait(actor,PATIENCE));
                if(time>0)return new MarketStop(MarketHours.Stop.BENCH,actor.getUUID(),
                    PostNews.firstName(PostNews.fullName(actor)),chair,path,time);
            }
            if(++tried==2)break;
        }
        return null;
    }
}
