package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** This invitation belongs to one visitor and one room. Permission
 * applies to the words on that person's copy, never to the old ledger. */
record IdaIndex(BlockPos room,boolean drops,long asked,long tick,Consent consent,
                Optional<Order> working,Optional<Maker> paper,Optional<Maker> loaf,
                long binding,Optional<IdaWeek> week,int thanked) {
    enum Consent { THINKING, FOLDED, SIGNED }
    enum Job {
        SHEET(1),BREAD(2);
        final int bit;
        Job(int bit){this.bit=bit;}
        String id(){return RoadTrip.id(this);}
    }
    record Order(Job task,UUID worker,long time){
        static final Codec<Order> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Job.class).fieldOf("work").forGetter(Order::task),
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Order::worker),
            Codec.LONG.fieldOf("time").forGetter(Order::time)
        ).apply(i,Order::new));
    }
    record Maker(UUID id,String name,String guest){
        static final Codec<Maker> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Maker::id),
            Codec.string(1,72).fieldOf("name").forGetter(Maker::name),
            Codec.string(1,72).fieldOf("guest").forGetter(Maker::guest)
        ).apply(i,Maker::new));
    }
    static final Codec<IdaIndex> CODEC=RecordCodecBuilder.<IdaIndex>create(i->i.group(
        BlockPos.CODEC.fieldOf("room").forGetter(IdaIndex::room),
        Codec.BOOL.fieldOf("rain_stitch").forGetter(IdaIndex::drops),
        Codec.LONG.fieldOf("asked").forGetter(IdaIndex::asked),
        Codec.LONG.fieldOf("asked_at").forGetter(IdaIndex::tick),
        RoadTrail.symbol(Consent.class).fieldOf("consent").forGetter(IdaIndex::consent),
        Order.CODEC.optionalFieldOf("task").forGetter(IdaIndex::working),
        Maker.CODEC.optionalFieldOf("paper").forGetter(IdaIndex::paper),
        Maker.CODEC.optionalFieldOf("bread").forGetter(IdaIndex::loaf),
        Codec.LONG.fieldOf("binding").forGetter(IdaIndex::binding),
        IdaWeek.CODEC.optionalFieldOf("week").forGetter(IdaIndex::week),
        Codec.intRange(0,3).fieldOf("thanks").forGetter(IdaIndex::thanked)
    ).apply(i,IdaIndex::new)).validate(IdaIndex::valid);

    private DataResult<IdaIndex> valid(){
        if(asked<0 || tick<0 || working.filter(t->t.time<tick).isPresent()
            || (binding!=0)!=week.isPresent() || active() && (!supplied() || working.isPresent())
            || thinking() && (paper.isPresent() || loaf.isPresent() || working.isPresent())
            || thanked!=0 && week.filter(w->w.visits()!=0).isEmpty()
            || supplied() && paper.get().id.equals(loaf.get().id))
            return DataResult.error(()->"Invalid calendar order");
        return DataResult.success(this);
    }
    static IdaIndex ask(BlockPos home,boolean drops,long day,long now){
        return new IdaIndex(home.immutable(),drops,day,now,Consent.THINKING,
            Optional.empty(),Optional.empty(),Optional.empty(),0,Optional.empty(),0);
    }
    boolean home(BlockPos at){return room.equals(at);}
    boolean thinking(){return consent==Consent.THINKING;}
    boolean signed(){return consent==Consent.SIGNED;}
    boolean active(){return week.isPresent();}
    boolean supplied(){return paper.isPresent() && loaf.isPresent();}
    boolean allow(long day,long at){return thinking() && day>asked && at-tick>=1200;}
    IdaIndex grant(boolean share,long day,long at){
        if(!thinking() || day<asked || at<tick || share && !allow(day,at))return this;
        return new IdaIndex(room,drops,asked,tick,share?Consent.SIGNED:Consent.FOLDED,
            working,paper,loaf,0,Optional.empty(),0);
    }
    Optional<Maker> made(Job job){return job==Job.SHEET?paper:loaf;}
    boolean own(Job task,UUID who){return made(task).filter(m->m.id.equals(who)).isPresent();}
    IdaIndex plan(Order order){
        if(active() || thinking() || order.time<tick || working.filter(x->x.time>=order.time).isPresent())return this;
        return new IdaIndex(room,drops,asked,tick,consent,Optional.of(order),paper,loaf,0,Optional.empty(),0);
    }
    IdaIndex finish(Maker worker,Job job,long started){
        if(active() || working.filter(t->t.worker.equals(worker.id) && t.task==job && t.time==started).isEmpty()
            || own(job==Job.SHEET?Job.BREAD:Job.SHEET,worker.id))return this;
        var tag=Optional.of(worker);
        return new IdaIndex(room,drops,asked,tick,consent,Optional.empty(),
            job==Job.SHEET?tag:paper,job==Job.BREAD?tag:loaf,0,Optional.empty(),0);
    }
    IdaIndex bake(long day,long seal){
        if(active() || !supplied() || day<asked || seal==0)return this;
        return new IdaIndex(room,drops,asked,tick,consent,Optional.empty(),paper,loaf,seal,Optional.of(IdaWeek.plan(day)),0);
    }
    IdaIndex update(IdaWeek record){
        if(!active() || week.get().equals(record))return this;
        return new IdaIndex(room,drops,asked,tick,consent,working,paper,loaf,binding,Optional.of(record),thanked);
    }
    IdaIndex thank(Job task,UUID who){
        if(!own(task,who) || (thanked&task.bit)!=0 || week.filter(w->w.visits()!=0).isEmpty())return this;
        return new IdaIndex(room,drops,asked,tick,consent,working,paper,loaf,binding,week,thanked|task.bit);
    }
}
