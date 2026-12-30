package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/**
 * One excursion is owned by the actual worker. A player holds a matching
 * appointment, never a second copy of the worker or their inventory.
 * Game time is monotonic across sleep and /time set.
 */
record RoadTrip(UUID guest, String job, String world, BlockPos door, BlockPos stop,
                BlockPos feature, Place place, Activity activity, Leg leg,
                long started, long entered, long expires, boolean quiet, Optional<RoadTrail> trail) {
    enum Activity { WALK, PICNIC, BENCH }
    enum Leg { OUT, HERE, MAKING, EATING, BACK }
    enum Place { RIVER, FIRE, TREE, FLOWERS, STONE, SKY, EAVES, TABLE }
    static final int RESERVE = 2400;
    static final int HOMEWARD = 600;
    static final int WAIT = 1200;

    record Appointment(UUID worker, long started, long expires) {
        static final Codec<Appointment> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Appointment::worker),
            Codec.LONG.fieldOf("since").forGetter(Appointment::started),
            Codec.LONG.fieldOf("until").forGetter(Appointment::expires)
        ).apply(i,Appointment::new));

        boolean forWorker(UUID person, RoadTrip trip, long now) {
            return now>=started && now<expires && worker.equals(person) && started==trip.started;
        }
    }

    static final Codec<RoadTrip> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("guest").forGetter(RoadTrip::guest),
        Codec.string(1,32).fieldOf("job").forGetter(RoadTrip::job),
        Codec.string(1,256).fieldOf("level").forGetter(RoadTrip::world),
        BlockPos.CODEC.fieldOf("from").forGetter(RoadTrip::door),
        BlockPos.CODEC.fieldOf("to").forGetter(RoadTrip::stop),
        BlockPos.CODEC.fieldOf("feature").forGetter(RoadTrip::feature),
        RoadTrail.symbol(Place.class).fieldOf("place").forGetter(RoadTrip::place),
        RoadTrail.symbol(Activity.class).fieldOf("activity").forGetter(RoadTrip::activity),
        RoadTrail.symbol(Leg.class).fieldOf("leg").forGetter(RoadTrip::leg),
        Codec.LONG.fieldOf("since").forGetter(RoadTrip::started),
        Codec.LONG.fieldOf("entered").forGetter(RoadTrip::entered),
        Codec.LONG.fieldOf("until").forGetter(RoadTrip::expires),
        Codec.BOOL.optionalFieldOf("quiet",false).forGetter(RoadTrip::quiet),
        RoadTrail.CODEC.optionalFieldOf("trail").forGetter(RoadTrip::trail)
    ).apply(i,RoadTrip::new));

    static String id(Enum<?> value){return value.name().toLowerCase(Locale.ROOT);}

    static RoadTrip begin(UUID player, String job, String level, BlockPos door, BlockPos stop,
                          BlockPos feature, Place place, Activity activity, long now, boolean quiet) {
        return new RoadTrip(player,job,level,door.immutable(),stop.immutable(),feature.immutable(),
                place,activity,Leg.OUT,now,now,now+RESERVE,quiet,Optional.empty());
    }

    RoadTrip with(RoadTrail detour){
        return new RoadTrip(guest,job,world,door,stop,feature,place,activity,leg,started,entered,expires,
                quiet,Optional.of(detour));
    }

    // During a paid workshop visit a random stroll may not replace
    // the accepted stop. Release the path before the walk home.
    boolean tending(long now,boolean free,boolean alarm){
        return activity==Activity.BENCH && leg!=Leg.BACK && trail.isEmpty()
            && now>=entered && now<expires && free && !alarm;
    }

    boolean accepts(UUID visitor, long now){
        return visitor.equals(guest) && now>=entered && now<expires && leg!=Leg.BACK;
    }

    boolean fits(String role, String level) {
        return job.equals(role) && world.equals(level) && door.distSqr(stop)<=(trail.isPresent()?RoadTrail.RANGE*RoadTrail.RANGE:225)
                && (trail.isEmpty() || trail.get().fits(this))
                && stop.distSqr(feature)<=25 && started<=entered && entered<=expires
                && expires-started<=RESERVE+HOMEWARD
                && (place==Place.TABLE)==(activity==Activity.BENCH)
                && (leg!=Leg.MAKING || activity==Activity.BENCH)
                && (leg!=Leg.EATING || activity==Activity.PICNIC);
    }

    RoadTrip move(Leg next,long now) {
        if(now<entered || leg==Leg.BACK || next==leg)return this;
        boolean allowed=next==Leg.BACK || switch(leg){
            case OUT -> next==Leg.HERE;
            case HERE -> next==Leg.MAKING && activity==Activity.BENCH
                || next==Leg.EATING && activity==Activity.PICNIC;
            default -> false;
        };
        if(!allowed || (now>=expires && next!=Leg.BACK))return this;
        long end=next==Leg.BACK?Math.min(now+HOMEWARD,started+RESERVE+HOMEWARD):expires;
        return new RoadTrip(guest,job,world,door,stop,feature,place,activity,next,started,now,end,quiet,trail);
    }

    String memory(){return "road."+job+"."+id(activity)+"."+id(place);}
}
