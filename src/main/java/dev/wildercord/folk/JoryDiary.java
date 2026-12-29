package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** Each visitor carries one private route, a real teaching station
 * and two living trees. A bereaved nursery can be started again. */
record JoryDiary(UUID friend,BlockPos cot,boolean pear,boolean named,Step step,Optional<Setter> mentor,
                 Optional<Press> yard,Optional<JoryRing> grove,Optional<JoryHarvest> cache,long since,long tick) {
    enum Step { ASK, TRACE, PRESS, ANTLER, GROW, REPORT, HOME, KNOWN }
    record Setter(UUID who,BlockPos home){
        static final Codec<Setter> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("person").forGetter(Setter::who),
            BlockPos.CODEC.fieldOf("cottage").forGetter(Setter::home)
        ).apply(i,Setter::new));
        Setter{home=home.immutable();}
    }
    record Press(BlockPos pot,BlockPos mill){
        static final Codec<Press> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("azalea").forGetter(Press::pot),
            BlockPos.CODEC.fieldOf("press").forGetter(Press::mill)
        ).apply(i,Press::new));
        Press{pot=pot.immutable();mill=mill.immutable();}
        boolean valid(){
            long x=Math.abs((long)pot.getX()-mill.getX()),z=Math.abs((long)pot.getZ()-mill.getZ());
            return pot.getY()==mill.getY() && (x==6 && z==10 || x==10 && z==6);
        }
    }
    static final Codec<JoryDiary> CODEC=RecordCodecBuilder.<JoryDiary>create(i->i.group(
        UUIDUtil.CODEC.fieldOf("jory").forGetter(JoryDiary::friend),
        BlockPos.CODEC.fieldOf("bed").forGetter(JoryDiary::cot),
        Codec.BOOL.fieldOf("pear").forGetter(JoryDiary::pear),
        Codec.BOOL.fieldOf("named").forGetter(JoryDiary::named),
        RoadTrail.symbol(Step.class).fieldOf("step").forGetter(JoryDiary::step),
        Setter.CODEC.optionalFieldOf("teacher").forGetter(JoryDiary::mentor),
        Press.CODEC.optionalFieldOf("orchard").forGetter(JoryDiary::yard),
        JoryRing.CODEC.optionalFieldOf("grove").forGetter(JoryDiary::grove),
        JoryHarvest.CODEC.optionalFieldOf("harvest").forGetter(JoryDiary::cache),
        Codec.LONG.fieldOf("started").forGetter(JoryDiary::since),
        Codec.LONG.fieldOf("tick").forGetter(JoryDiary::tick)
    ).apply(i,JoryDiary::new)).validate(v->v.valid()?DataResult.success(v):DataResult.error(()->"Inconsistent orchard journal"));
    JoryDiary{cot=cot.immutable();}
    private boolean valid(){
        if(tick<0 || (step==Step.ASK)!=mentor.isEmpty() || (step==Step.KNOWN)!=cache.isPresent())return false;
        if((step==Step.ASK || step==Step.TRACE)!=yard.isEmpty() || yard.isPresent() && !yard.get().valid())return false;
        return switch(step){
            case ASK, TRACE, PRESS, ANTLER->grove.isEmpty();
            case GROW->grove.isPresent() && !ring().pair();
            case REPORT, HOME->grove.isPresent() && ring().pair();
            case KNOWN->grove.isEmpty() || !ring().pair();
        };
    }
    static JoryDiary ask(UUID id,BlockPos cot,boolean pear,boolean named,long day,long now){
        return new JoryDiary(id,cot,pear,named,Step.ASK,Optional.empty(),Optional.empty(),Optional.empty(),
            Optional.empty(),day,now);
    }
    boolean near(UUID id,BlockPos place){return friend.equals(id) && cot.equals(place);}
    boolean learned(){return step==Step.KNOWN;}
    JoryHarvest fruit(){return cache.orElseThrow();}
    JoryRing ring(){return grove.orElseThrow();}
    Setter teacher(){return mentor.orElseThrow();}
    Press press(){return yard.orElseThrow();}
    boolean owns(UUID mentorId){return mentor.isPresent() && teacher().who().equals(mentorId);}
    boolean movable(long day,long now){
        return mentor.isPresent() && day-since>=2 && now>=tick && now-tick>=2400
            && (!waiting() || fruit().work().orElseThrow().finished(day,now));
    }
    boolean waiting(){return learned() && fruit().work().isPresent();}
    JoryDiary lesson(Setter person,long day,long now){
        if(step!=Step.ASK && (owns(person.who()) || !movable(day,now)))return this;
        return new JoryDiary(friend,cot,pear,named,step==Step.ASK?Step.TRACE:step,
            Optional.of(person),yard,grove,cache.map(JoryHarvest::transfer),day,now);
    }
    JoryDiary trace(Press press){
        if((step!=Step.TRACE && step!=Step.PRESS) || !press.valid())return this;
        return new JoryDiary(friend,cot,pear,named,Step.PRESS,mentor,Optional.of(press),grove,cache,since,tick);
    }
    JoryDiary press(Press press){
        if(step!=Step.PRESS || !press.equals(press()))return this;
        return new JoryDiary(friend,cot,pear,named,Step.ANTLER,mentor,yard,grove,cache,since,tick);
    }
    boolean planting(){return step==Step.GROW || learned() && grove.isPresent();}
    JoryDiary atHorn(BlockPos at){
        if(grove.isPresent() || step!=Step.ANTLER && !learned())return this;
        return new JoryDiary(friend,cot,pear,named,learned()?step:Step.GROW,mentor,yard,
            Optional.of(JoryRing.empty(at)),cache,since,tick);
    }
    JoryDiary replace(UUID who){
        if(!owns(who) || !planting())return this;
        return new JoryDiary(friend,cot,pear,named,learned()?step:Step.ANTLER,mentor,yard,Optional.empty(),cache,since,tick);
    }
    JoryDiary plant(BlockPos at,JoryRing.Species kind,long today,long now){
        if(!planting())return this;
        var next=ring().planted(at,kind,today,now);
        return next==ring()?this:new JoryDiary(friend,cot,pear,named,step,mentor,yard,Optional.of(next),cache,since,tick);
    }
    JoryDiary visit(BlockPos at,long today,long now){
        if(!planting() || learned() && !fruit().ripe(today,now))return this;
        var next=ring().check(at,today,now);
        if(next==ring())return this;
        if(!next.pair() || !learned())return new JoryDiary(friend,cot,pear,named,next.pair()?Step.REPORT:step,
            mentor,yard,Optional.of(next),cache,since,tick);
        return new JoryDiary(friend,cot,pear,named,step,mentor,yard,Optional.of(next.next()),
            Optional.of(fruit().refill(today,now)),since,tick);
    }
    JoryDiary tell(UUID who){
        if(step!=Step.REPORT || !owns(who))return this;
        return new JoryDiary(friend,cot,pear,named,Step.HOME,mentor,yard,grove,cache,since,tick);
    }
    JoryDiary choose(UUID id,JoryHarvest.Gift gift,long today,long now){
        if(step!=Step.HOME || !friend.equals(id))return this;
        return new JoryDiary(friend,cot,pear,named,Step.KNOWN,mentor,yard,Optional.of(ring().next()),
            Optional.of(JoryHarvest.first(gift,today,now)),since,tick);
    }
    JoryDiary update(JoryHarvest after){
        if(!learned() || after.gift()!=fruit().gift() || after==fruit())return this;
        return new JoryDiary(friend,cot,pear,named,step,mentor,yard,grove,Optional.of(after),since,tick);
    }
}
