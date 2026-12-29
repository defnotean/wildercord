package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.RoadTrip.Activity;
import static dev.wildercord.folk.RoadTrip.Activity.*;

/** Three witnessed kinds. An older undated BOOT can open its own
 * room without assigning its owner an invented encounter or location. */
record PaxLedger(List<Track> tracks,Optional<BlockPos> shop,Optional<Job> job,
                 Optional<Supper> last,long serviceDay,long serviceTick){
    static final PaxLedger EMPTY=new PaxLedger(List.of(),Optional.empty(),Optional.empty(),Optional.empty(),-1,-1);
    enum Kind {
        HEEL(1,WALK),ROOT(2,WALK),CINDER(4,BENCH),FROST(8,PICNIC);
        final int bit;
        final Activity act;
        Kind(int bit,Activity act){this.bit=bit;this.act=act;}
        String id(){return RoadTrip.id(this);}
    }
    record Visitor(UUID worker,String name,long visit,boolean quiet,Optional<BlockPos> bench,boolean heard){
        static final Codec<Visitor> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Visitor::worker),
            Codec.string(1,72).fieldOf("name").forGetter(Visitor::name),
            Codec.LONG.fieldOf("visit").forGetter(Visitor::visit),
            Codec.BOOL.fieldOf("quiet").forGetter(Visitor::quiet),
            BlockPos.CODEC.optionalFieldOf("bench").forGetter(Visitor::bench),
            Codec.BOOL.fieldOf("heard").forGetter(Visitor::heard)
        ).apply(i,Visitor::new));
        Visitor finish(BlockPos at){return new Visitor(worker,name,visit,quiet,Optional.of(at.immutable()),false);}
        Visitor thanks(){return new Visitor(worker,name,visit,quiet,bench,true);}
    }
    record Track(Kind kind,Optional<BlockPos> place,String world,long day,boolean silver,Optional<Visitor> hand){
        static final Codec<Track> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Kind.class).fieldOf("kind").forGetter(Track::kind),
            BlockPos.CODEC.optionalFieldOf("place").forGetter(Track::place),
            Codec.string(0,256).fieldOf("world").forGetter(Track::world),
            Codec.LONG.fieldOf("day").forGetter(Track::day),
            Codec.BOOL.fieldOf("silver").forGetter(Track::silver),
            Visitor.CODEC.optionalFieldOf("hand").forGetter(Track::hand)
        ).apply(i,Track::new));
        Track file(boolean needle,Visitor person){
            return new Track(kind,place,world,day,needle,Optional.of(person));
        }
        boolean open(){return hand.isEmpty();}
    }
    record Job(Kind kind,boolean silver,Optional<Visitor> visitor){
        static final Codec<Job> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Kind.class).fieldOf("kind").forGetter(Job::kind),
            Codec.BOOL.fieldOf("silver").forGetter(Job::silver),
            Visitor.CODEC.optionalFieldOf("visitor").forGetter(Job::visitor)
        ).apply(i,Job::new));
        boolean ready(){return visitor.flatMap(Visitor::bench).isPresent();}
        Job with(Visitor who){return new Job(kind,silver,Optional.of(who));}
    }
    record Supper(long fire,BlockPos where,Kind guest,int repair,boolean read){
        static final Codec<Supper> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.fieldOf("fire").forGetter(Supper::fire),
            BlockPos.CODEC.fieldOf("where").forGetter(Supper::where),
            RoadTrail.symbol(Kind.class).fieldOf("guest").forGetter(Supper::guest),
            Codec.intRange(0,Integer.MAX_VALUE).fieldOf("repair").forGetter(Supper::repair),
            Codec.BOOL.fieldOf("read").forGetter(Supper::read)
        ).apply(i,Supper::new));
    }
    static final Codec<PaxLedger> CODEC=RecordCodecBuilder.<PaxLedger>create(i->i.group(
        Track.CODEC.listOf(0,4).fieldOf("tracks").forGetter(PaxLedger::tracks),
        BlockPos.CODEC.optionalFieldOf("shop").forGetter(PaxLedger::shop),
        Job.CODEC.optionalFieldOf("job").forGetter(PaxLedger::job),
        Supper.CODEC.optionalFieldOf("supper").forGetter(PaxLedger::last),
        Codec.LONG.fieldOf("repair_day").forGetter(PaxLedger::serviceDay),
        Codec.LONG.fieldOf("repair_at").forGetter(PaxLedger::serviceTick)
    ).apply(i,PaxLedger::new)).validate(PaxLedger::valid);

    private DataResult<PaxLedger> valid(){
        int seen=0;
        for(var t:tracks){
            boolean old=t.kind==Kind.HEEL;
            if((seen&t.kind.bit)!=0 || old!=t.place.isEmpty() || old!=t.world.isEmpty() ||
                old && t.day!=-1 || t.hand.isPresent() && (t.hand.get().bench.isEmpty() || shop.isEmpty()))
                return DataResult.error(()->"Invalid giant record");
            seen|=t.kind.bit;
        }
        if(job.isPresent() && (shop.isEmpty() || track(job.get().kind).filter(Track::open).isEmpty()
                || job.get().visitor.filter(Visitor::heard).isPresent()))
            return DataResult.error(()->"Invalid work order");
        if(last.isPresent() && (mask()&last.get().guest.bit)==0 ||
                serviceTick>=0 && last.isEmpty() || last.isPresent() && last.get().repair>0 && serviceTick<0)
            return DataResult.error(()->"Invalid meal record");
        return DataResult.success(this);
    }
    Optional<Track> track(Kind kind){return tracks.stream().filter(t->t.kind==kind).findFirst();}
    boolean near(BlockPos at){return shop.isEmpty() || shop.get().equals(at);}
    private PaxLedger put(Track track,Optional<Job> work){
        var next=new ArrayList<>(tracks);
        next.removeIf(t->t.kind==track.kind);
        next.add(track);
        return new PaxLedger(List.copyOf(next),shop,work,last,serviceDay,serviceTick);
    }
    PaxLedger legacy(){
        return !tracks.isEmpty()?this:put(new Track(Kind.HEEL,Optional.empty(),"",-1,false,Optional.empty()),job);
    }
    PaxLedger witness(Kind kind,BlockPos where,String dimension,long day){
        if(kind==Kind.HEEL || track(kind).isPresent() || dimension.isBlank())return this;
        return put(new Track(kind,Optional.of(where.immutable()),dimension,day,false,Optional.empty()),job);
    }
    PaxLedger ask(Kind kind,boolean silver,BlockPos at){
        if(!near(at) || job.isPresent() || track(kind).filter(Track::open).isEmpty())return this;
        return new PaxLedger(tracks,Optional.of(at.immutable()),Optional.of(new Job(kind,silver,Optional.empty())),
            last,serviceDay,serviceTick);
    }
    private PaxLedger work(Optional<Job> task){return new PaxLedger(tracks,shop,task,last,serviceDay,serviceTick);}
    PaxLedger defer(){
        return job.isPresent() && !job.get().ready()?work(Optional.empty()):this;
    }
    PaxLedger meet(UUID worker,String name,Activity activity,long start,boolean quiet){
        if(job.isEmpty() || job.get().ready() || job.get().kind.act!=activity || name.isEmpty() || name.length()>72)return this;
        return work(Optional.of(job.get().with(new Visitor(worker,name,start,quiet,Optional.empty(),false))));
    }
    PaxLedger finish(UUID worker,Activity activity,long start,BlockPos at){
        var here=job.flatMap(Job::visitor).orElse(null);
        if(here==null || here.bench.isPresent() || !here.worker.equals(worker) ||
                here.visit!=start || job.orElseThrow().kind.act!=activity)return this;
        return work(Optional.of(job.get().with(here.finish(at))));
    }
    PaxLedger house(Kind kind,BlockPos at){
        var task=job.orElse(null);
        if(task==null || task.kind!=kind || !task.ready() || !near(at))return this;
        var track=track(kind).orElseThrow();
        return track.open()?put(track.file(task.silver,task.visitor.orElseThrow()),Optional.empty()):this;
    }
    PaxLedger tell(Kind kind,UUID who){
        var track=track(kind).orElse(null);
        if(track==null || track.open())return this;
        var hand=track.hand.orElseThrow();
        if(!hand.worker.equals(who) || hand.heard)return this;
        return put(track.file(track.silver,hand.thanks()),job);
    }
    int mask(){
        int bits=0;
        for(var t:tracks)if(!t.open())bits|=t.kind.bit;
        return bits;
    }
    int silver(){
        int bits=0;
        for(var t:tracks)if(!t.open() && t.silver)bits|=t.kind.bit;
        return bits;
    }
    int quiet(){
        int bits=0;
        for(var t:tracks)if(t.hand.filter(Visitor::quiet).isPresent())bits|=t.kind.bit;
        return bits;
    }
    /** An unidentified old giant can open the first room. It never
     * counts as a fourth kind or boosts a new witness's repair rate. */
    int percent(){
        return mask()==0?0:25+15*Math.max(0,Integer.bitCount(mask()&~Kind.HEEL.bit)-1);
    }
    boolean ready(long day,long tick){return serviceTick<0 || day>serviceDay && tick-serviceTick>=1200;}
    int repair(int maximum,int damage){
        return damage<=0 || maximum<=0?0:Math.min(damage,(int)(((long)maximum*percent()+99)/100));
    }
    PaxLedger share(long fire,BlockPos where,Kind guest,int points,long day,long tick){
        if(fire>tick || (mask()&guest.bit)==0 || last.isPresent() && fire<=last.get().fire ||
                points<0 || points>0 && !ready(day,tick))return this;
        var meal=new Supper(fire,where.immutable(),guest,points,false);
        return new PaxLedger(tracks,shop,job,Optional.of(meal),
            points>0?day:serviceDay,points>0?tick:serviceTick);
    }
    PaxLedger report(BlockPos at){
        var visit=last.orElse(null);
        if(visit==null || visit.read || !near(at))return this;
        return new PaxLedger(tracks,shop,job,
            Optional.of(new Supper(visit.fire,visit.where,visit.guest,visit.repair,true)),serviceDay,serviceTick);
    }
}
