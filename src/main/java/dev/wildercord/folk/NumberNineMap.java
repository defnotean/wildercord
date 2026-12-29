package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** One personal survey, one borrowed address, one pending card. Keep
 * the original press even when the traveller moves their own pin. */
record NumberNineMap(BlockPos bedside,boolean numeral,Step step,Optional<Hut> surveyor,
                     Optional<Print> door,boolean lettered,long day,long tick,
                     int visits,int told,Optional<Print> last,Optional<Sign> requested,
                     Optional<BlockPos> copy,Optional<BlockPos> pin) {
    enum Step { ASK, FIELD, TRACE, DRY, SEALED, READ }
    enum Sign { TEMPLE, STEP, BELL, BLOSSOM, FIRE, HIVE }
    enum Bearing { HUT, PILLOW, DOOR, PIN, CARD }
    record Hut(UUID writer,BlockPos desk,long issue) {
        static final Codec<Hut> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("who").forGetter(Hut::writer),
            BlockPos.CODEC.fieldOf("where").forGetter(Hut::desk),
            Codec.LONG.fieldOf("key").forGetter(Hut::issue)
        ).apply(i,Hut::new));
    }
    record Print(Sign mark,BlockPos at) {
        static final Codec<Print> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Sign.class).fieldOf("mark").forGetter(Print::mark),
            BlockPos.CODEC.fieldOf("where").forGetter(Print::at)
        ).apply(i,Print::new));
    }

    static final Codec<NumberNineMap> CODEC=RecordCodecBuilder.<NumberNineMap>create(i->i.group(
        BlockPos.CODEC.fieldOf("bed").forGetter(NumberNineMap::bedside),
        Codec.BOOL.fieldOf("numeral").forGetter(NumberNineMap::numeral),
        RoadTrail.symbol(Step.class).fieldOf("step").forGetter(NumberNineMap::step),
        Hut.CODEC.optionalFieldOf("surveyor").forGetter(NumberNineMap::surveyor),
        Print.CODEC.optionalFieldOf("door").forGetter(NumberNineMap::door),
        Codec.BOOL.fieldOf("lettered").forGetter(NumberNineMap::lettered),
        Codec.LONG.fieldOf("day").forGetter(NumberNineMap::day),
        Codec.LONG.fieldOf("tick").forGetter(NumberNineMap::tick),
        Codec.intRange(0,32767).optionalFieldOf("visits",0).forGetter(NumberNineMap::visits),
        Codec.intRange(-1,32767).optionalFieldOf("told",-1).forGetter(NumberNineMap::told),
        Print.CODEC.optionalFieldOf("last").forGetter(NumberNineMap::last),
        RoadTrail.symbol(Sign.class).optionalFieldOf("requested").forGetter(NumberNineMap::requested),
        BlockPos.CODEC.optionalFieldOf("copy").forGetter(NumberNineMap::copy),
        BlockPos.CODEC.optionalFieldOf("pin").forGetter(NumberNineMap::pin)
    ).apply(i,NumberNineMap::new)).validate(NumberNineMap::valid);

    private static boolean doorway(Sign mark){return mark==Sign.STEP || mark==Sign.TEMPLE;}
    private DataResult<NumberNineMap> valid(){
        if(told>visits || step!=Step.READ && told>=0 || (step==Step.ASK)!=surveyor.isEmpty() ||
                ((step==Step.ASK || step==Step.FIELD)!=door.isEmpty()) ||
                door.isPresent() && !doorway(door.get().mark()) ||
                step!=Step.READ && (requested.isPresent() || pin.isPresent() || last.isPresent()) ||
                copy.isPresent() && requested.isEmpty() || requested.filter(NumberNineMap::doorway).isPresent() ||
                (visits==0)!=last.isEmpty() || last.filter(s->doorway(s.mark())).isPresent())
            return DataResult.error(()->"Inconsistent doorstep survey");
        return DataResult.success(this);
    }
    static NumberNineMap start(BlockPos bed,boolean number,long today,long now){
        return new NumberNineMap(bed.immutable(),number,Step.ASK,Optional.empty(),Optional.empty(),
            false,today,now,0,-1,Optional.empty(),Optional.empty(),Optional.empty(),Optional.empty());
    }
    Hut hut(){return surveyor.orElseThrow();}
    boolean own(UUID maker){return surveyor.isPresent() && hut().writer().equals(maker);}
    boolean dries(long today,long now){return step==Step.DRY && today>day && now-tick>=200;}
    boolean reroute(long today,long now){
        return (step==Step.FIELD || step==Step.TRACE || step==Step.DRY) && today-day>=3 && now-tick>=600;
    }
    NumberNineMap fit(Hut maker,long today,long now){
        if(step!=Step.ASK || maker.issue()==0)return this;
        return new NumberNineMap(bedside,numeral,Step.FIELD,Optional.of(maker),door,false,today,now,
            visits,told,last,requested,copy,pin);
    }
    /** A missing clerk can be replaced after three days. A new clerk
     * starts a fresh letter. Nobody gets to sign another person's work. */
    NumberNineMap pass(Hut other,long today,long now){
        if(!reroute(today,now) || own(other.writer()) || other.issue()!=hut().issue())return this;
        return new NumberNineMap(bedside,numeral,door.isEmpty()?Step.FIELD:Step.TRACE,Optional.of(other),door,
            false,today,now,visits,told,last,requested,copy,pin);
    }
    NumberNineMap refit(long issue){
        if(surveyor.isEmpty() || issue==0 || issue==hut().issue())return this;
        return new NumberNineMap(bedside,numeral,step,Optional.of(new Hut(hut().writer(),hut().desk(),issue)),
            door,lettered,day,tick,visits,told,last,requested,copy,pin);
    }
    private static boolean beyond(BlockPos a,BlockPos b,int radius){
        long x=(long)a.getX()-b.getX(),z=(long)a.getZ()-b.getZ();
        return x*x+z*z>=(long)radius*radius;
    }
    boolean far(BlockPos at){
        if(!beyond(at,bedside,96) || surveyor.isEmpty() || !beyond(at,hut().desk(),96))return false;
        return last.isEmpty() || beyond(at,last.get().at(),64);
    }
    NumberNineMap trace(Sign mark,BlockPos at,long today,long now){
        if(!far(at))return this;
        if(step==Step.FIELD && doorway(mark))
            return new NumberNineMap(bedside,numeral,Step.TRACE,surveyor,Optional.of(new Print(mark,at.immutable())),
                false,today,now,visits,told,last,requested,copy,pin);
        if(step==Step.READ && requested.orElse(null)==mark && copy.isEmpty())
            return new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,day,tick,
                visits,told,last,requested,Optional.of(at.immutable()),pin);
        return this;
    }
    private NumberNineMap move(Step stage,boolean words,long today,long now){
        return new NumberNineMap(bedside,numeral,stage,surveyor,door,words,today,now,
            visits,told,last,requested,copy,pin);
    }
    NumberNineMap write(UUID maker,boolean words,long today,long now){
        return step==Step.TRACE && own(maker)?move(Step.DRY,words,today,now):this;
    }
    NumberNineMap seal(UUID maker,long today,long now){
        return own(maker) && dries(today,now)?move(Step.SEALED,lettered,today,now):this;
    }
    NumberNineMap deliver(BlockPos bed,long today,long now){
        return step==Step.SEALED && bedside.equals(bed)?move(Step.READ,lettered,today,now):this;
    }
    boolean canAsk(long today,long now){
        return step==Step.READ && requested.isEmpty() && today>day && now-tick>=200;
    }
    NumberNineMap invite(Sign sign,long today,long now){
        if(!canAsk(today,now) || doorway(sign) || last.isPresent() && last.get().mark()==sign)return this;
        return new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,day,tick,visits,told,last,
            Optional.of(sign),copy,pin);
    }
    NumberNineMap defer(){
        if(requested.isEmpty() || copy.isPresent())return this;
        return new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,day,tick,visits,told,last,
            Optional.empty(),copy,pin);
    }
    NumberNineMap share(BlockPos bed,long today,long now){
        if(copy.isEmpty() || !bedside.equals(bed))return this;
        return new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,today,now,
            Math.min(32767,visits+1),told,Optional.of(new Print(requested.orElseThrow(),copy.get())),
            Optional.empty(),Optional.empty(),pin);
    }
    NumberNineMap tell(UUID friend){
        if(step!=Step.READ || !own(friend) || told>=visits)return this;
        return new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,day,tick,
            visits,visits,last,requested,copy,pin);
    }
    NumberNineMap mark(BlockPos at){
        return step!=Step.READ?this:new NumberNineMap(bedside,numeral,step,surveyor,door,lettered,day,tick,
            visits,told,last,requested,copy,Optional.of(at.immutable()));
    }
    Optional<BlockPos> address(Bearing side){
        return switch(side){
            case HUT -> surveyor.map(Hut::desk);
            case PILLOW -> Optional.of(bedside);
            case DOOR -> door.map(Print::at);
            case PIN -> pin;
            case CARD -> copy.isPresent()?copy:last.map(Print::at);
        };
    }
    Bearing next(Bearing current){
        var all=Bearing.values();
        for(int i=1;i<all.length;i++){
            var bearing=all[(current.ordinal()+i)%all.length];
            if(address(bearing).isPresent())return bearing;
        }
        return current;
    }
}
