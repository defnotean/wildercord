package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** The same visitor can have one latch, on one real door. The owner records
 * the measurements. The inn has no global open/closed quest state. */
record TamiRecord(BlockPos bedside,Kind pattern,boolean ribbon,Optional<Inn> inn,
                  long fitted,long fittedAt,Optional<Issue> last,Optional<Parcel> parcel,boolean reported) {
    enum Kind {
        LINE(0),SHELTER(1),STEP(2);
        final int memorial;
        Kind(int memorial){this.memorial=memorial;}
        String id(){return RoadTrip.id(this);}
    }
    enum Supply {
        FLARES(Kind.LINE),APPLE(Kind.SHELTER),REINS(Kind.STEP),COMPASS(Kind.STEP);
        final Kind kind;
        Supply(Kind kind){this.kind=kind;}
        String id(){return RoadTrip.id(this);}
    }
    record Friend(UUID id,String name){
        static final Codec<Friend> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(Friend::id),
            Codec.string(1,72).fieldOf("name").forGetter(Friend::name)
        ).apply(i,Friend::new));
    }
    record Inn(BlockPos door,Friend courier,int measured,long tapped,Optional<Friend> keeper){
        static final Codec<Inn> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("door").forGetter(Inn::door),
            Friend.CODEC.fieldOf("courier").forGetter(Inn::courier),
            Codec.intRange(0,3).fieldOf("sides").forGetter(Inn::measured),
            Codec.LONG.fieldOf("tapped").forGetter(Inn::tapped),
            Friend.CODEC.optionalFieldOf("keeper").forGetter(Inn::keeper)
        ).apply(i,Inn::new));
        boolean both(){return measured==3;}
        boolean stands(UUID who){return keeper.filter(f->f.id.equals(who)).isPresent();}
        boolean fits(UUID who){return !courier.id.equals(who) && keeper.isEmpty() && both();}
        boolean here(BlockPos pos){return door.equals(pos);}
    }
    record Issue(Supply supply,long day,long tick){
        static final Codec<Issue> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Supply.class).fieldOf("supply").forGetter(Issue::supply),
            Codec.LONG.fieldOf("day").forGetter(Issue::day),
            Codec.LONG.fieldOf("tick").forGetter(Issue::tick)
        ).apply(i,Issue::new));
        boolean later(long now,long at){return now>day && at-tick>=1200;}
    }
    record Parcel(Issue gift,boolean received){
        static final Codec<Parcel> CODEC=RecordCodecBuilder.create(i->i.group(
            Issue.CODEC.fieldOf("gift").forGetter(Parcel::gift),
            Codec.BOOL.fieldOf("received").forGetter(Parcel::received)
        ).apply(i,Parcel::new));
    }
    static final Codec<TamiRecord> CODEC=RecordCodecBuilder.<TamiRecord>create(i->i.group(
        BlockPos.CODEC.fieldOf("bed").forGetter(TamiRecord::bedside),
        RoadTrail.symbol(Kind.class).fieldOf("pattern").forGetter(TamiRecord::pattern),
        Codec.BOOL.fieldOf("ribbon").forGetter(TamiRecord::ribbon),
        Inn.CODEC.optionalFieldOf("inn").forGetter(TamiRecord::inn),
        Codec.LONG.fieldOf("day").forGetter(TamiRecord::fitted),
        Codec.LONG.fieldOf("tick").forGetter(TamiRecord::fittedAt),
        Issue.CODEC.optionalFieldOf("last").forGetter(TamiRecord::last),
        Parcel.CODEC.optionalFieldOf("parcel").forGetter(TamiRecord::parcel),
        Codec.BOOL.fieldOf("reported").forGetter(TamiRecord::reported)
    ).apply(i,TamiRecord::new)).validate(TamiRecord::valid);

    private DataResult<TamiRecord> valid(){
        if(inn.filter(v->(v.measured==0)!=(v.tapped<0) || v.keeper.isPresent()
                && (!v.both() || v.stands(v.courier.id))).isPresent()
            || live()!=(fittedAt>=0) || !live() && (reported || last.isPresent())
            || last.filter(t->t.supply.kind!=pattern || t.tick<fittedAt).isPresent()
            || parcel.filter(q->q.gift.supply.kind!=pattern || q.gift.tick<fittedAt
                || last.isEmpty() || q.gift.tick>last.get().tick).isPresent())
            return DataResult.error(()->"Inconsistent latch history");
        return DataResult.success(this);
    }
    static TamiRecord draw(BlockPos home,Kind pattern,boolean ribbon){
        return new TamiRecord(home.immutable(),pattern,ribbon,Optional.empty(),-1,-1,Optional.empty(),Optional.empty(),false);
    }
    boolean home(BlockPos pos){return bedside.distSqr(pos)<=9;}
    boolean live(){return inn.flatMap(Inn::keeper).isPresent();}
    boolean ready(long day,long tick){return live() && last.map(t->t.later(day,tick)).orElse(true);}
    boolean due(long day,long tick){
        return live() && parcel.filter(q->!q.received && q.gift.later(day,tick)).isPresent();
    }
    private TamiRecord bind(Inn entry,long day,long tick){
        return new TamiRecord(bedside,pattern,ribbon,Optional.of(entry),day,tick,last,parcel,reported);
    }
    TamiRecord witness(BlockPos door,Friend courier){
        if(inn.isPresent())return this;
        return bind(new Inn(door.immutable(),courier,0,-1,Optional.empty()),-1,-1);
    }
    TamiRecord tap(BlockPos door,int side,long tick){
        var v=inn.orElse(null);
        if(v==null || !v.here(door) || side!=1 && side!=2 || (v.measured&side)!=0 || tick<0
                || v.tapped>=0 && tick-v.tapped<8)return this;
        return bind(new Inn(v.door,v.courier,v.measured|side,tick,Optional.empty()),-1,-1);
    }
    TamiRecord fit(BlockPos door,Friend keeper,long day,long tick){
        var v=inn.orElse(null);
        if(v==null || !v.here(door) || !v.fits(keeper.id) || tick<v.tapped)return this;
        return bind(new Inn(v.door,v.courier,3,v.tapped,Optional.of(keeper)),day,tick);
    }
    TamiRecord issue(UUID keeper,Supply type,boolean leave,long day,long tick){
        if(!ready(day,tick) || tick<fittedAt || !inn.orElseThrow().stands(keeper) ||
                type.kind!=pattern || leave && parcel.isPresent())return this;
        var event=new Issue(type,day,tick);
        return new TamiRecord(bedside,pattern,ribbon,inn,fitted,fittedAt,Optional.of(event),
            leave?Optional.of(new Parcel(event,false)):parcel,reported);
    }
    TamiRecord thank(UUID courier,long day,long tick){
        if(!due(day,tick) || !inn.orElseThrow().courier.id.equals(courier))return this;
        return new TamiRecord(bedside,pattern,ribbon,inn,fitted,fittedAt,last,
            Optional.of(new Parcel(parcel.orElseThrow().gift,true)),reported);
    }
    TamiRecord report(BlockPos home){
        if(reported || !live() || !home(home))return this;
        return new TamiRecord(bedside,pattern,ribbon,inn,fitted,fittedAt,last,parcel,true);
    }
}
