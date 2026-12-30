package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** Only the sleeper carries this clock. Calendar time limits a missing
 * interval to the first wake-up. Elapsed game time pays for the rest,
 * so changing the clock or reopening a save cannot manufacture hours. */
final class BedRest {
    static final int PULSE=11;
    private long calendar,through;
    BedRest(long sky,long tick){
        calendar=sky;
        through=tick;
    }
    static @Nullable BedRest load(ValueInput in,long lastCheck){
        return saved(in.getLongOr("LastHourHome",-1),in.getLongOr("CountedRest",-1),lastCheck);
    }
    static @Nullable BedRest saved(long sky,long paid,long lastCheck){
        if(sky<0)return null;
        if(paid<0){
            // Old saves only have the last appetite update. Exclude a
            // full update interval plus the next staggered check.
            if(sky==0 || lastCheck<=0 || lastCheck>Long.MAX_VALUE-248)return null;
            paid=lastCheck+248;
        }
        return new BedRest(sky,paid);
    }
    void save(ValueOutput out){
        out.putLong("LastHourHome",calendar);
        out.putLong("CountedRest",through);
    }
    int settle(int fatigue,CityHours.Rhythm clock,long sky,long now,boolean staying){
        long slept=0;
        if(through>=0 && now>=through && calendar>=0 && sky>=calendar){
            long elapsed=now-through;
            if(clock.sleeping(calendar)){
                long left=CityHours.DAY-clock.phase(calendar);
                slept=sky-calendar<left?elapsed:min(elapsed,left);
            }else if(staying){
                // Unscheduled relief requires a present colleague.
                // Never extrapolate a daytime shift across an absence.
                slept=min(elapsed,PULSE);
            }
        }
        calendar=sky;
        if(staying)through=now-slept%PULSE;
        else through=clamp(through+slept,0,now);
        return fatigue-(int)min(fatigue,slept/PULSE);
    }
    int awake(int units,long now){
        return (int)clamp((now-through)/165,0,units);
    }
}
