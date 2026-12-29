package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.lore.Keepsake;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** Each invitation has a named pocket. A visit to another ward or
 * turning a patch over cannot select a different recipe or guest. */
record SaucerBook(Optional<Visit> yuki,Optional<Visit> odie,Optional<Visit> freya,Optional<Visit> kuro){
    enum Seat {
        YUKI(Keepsake.PORCELAIN,"scholars_tea","mana_risotto"),
        ODIE(Keepsake.MITT,"pumpkin_porridge","sweetberry_tart"),
        FREYA(Keepsake.FAN,"duelists_broth","spiced_compote"),
        KURO(Keepsake.CRESCENT,"glowberry_broth","salmon_chowder");

        final Keepsake gift;
        final String first,second;
        Seat(Keepsake gift,String first,String second){this.gift=gift;this.first=first;this.second=second;}
        String id(){return gift.source;}
        String course(boolean other){return other?second:first;}
        Seat neighbour(){return switch(this){case YUKI->ODIE;case ODIE->FREYA;case FREYA->KURO;case KURO->YUKI;};}
        Seat from(){return switch(this){case YUKI->KURO;case ODIE->YUKI;case FREYA->ODIE;case KURO->FREYA;};}
        static @Nullable Seat forGift(@Nullable Keepsake g){
            if(g==null)return null;
            return switch(g){
                case PORCELAIN->YUKI;case MITT->ODIE;case FAN->FREYA;case CRESCENT->KURO;
                default->null;
            };
        }
    }
    enum Step { ASKED, SEEN, TAUGHT, CARRY, REPLY, TWO }
    enum Guest { GUARDIAN, OWN, REHEARSAL }

    record Meeting(UUID who,Guest kind,BlockPos at,long day,boolean rain){
        static final Codec<Meeting> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("who").forGetter(Meeting::who),
            RoadTrail.symbol(Guest.class).fieldOf("as").forGetter(Meeting::kind),
            BlockPos.CODEC.fieldOf("at").forGetter(Meeting::at),
            Codec.LONG.fieldOf("day").forGetter(Meeting::day),
            Codec.BOOL.fieldOf("rain").forGetter(Meeting::rain)
        ).apply(i,Meeting::new));
        Meeting{at=at.immutable();}
    }

    record Batch(BlockPos at,long day,long tick,int count,boolean told){
        static final Codec<Batch> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("at").forGetter(Batch::at),
            Codec.LONG.fieldOf("day").forGetter(Batch::day),
            Codec.LONG.fieldOf("tick").forGetter(Batch::tick),
            Codec.intRange(1,2).fieldOf("portions").forGetter(Batch::count),
            Codec.BOOL.fieldOf("told").forGetter(Batch::told)
        ).apply(i,Batch::new));
        Batch{at=at.immutable();}
        boolean ready(long today,long now){return today>day && now>=tick && now-tick>=1200;}
        Batch tell(){return new Batch(at,day,tick,count,true);}
    }

    record Visit(UUID host,BlockPos origin,boolean turned,boolean second,Step step,Optional<Meeting> met,
                 Optional<Batch> cooked,Optional<UUID> answer,long replyDay){
        static final Codec<Visit> CODEC=RecordCodecBuilder.<Visit>create(i->i.group(
            UUIDUtil.CODEC.fieldOf("patient").forGetter(Visit::host),
            BlockPos.CODEC.fieldOf("city").forGetter(Visit::origin),
            Codec.BOOL.fieldOf("cloth").forGetter(Visit::turned),
            Codec.BOOL.fieldOf("recipe").forGetter(Visit::second),
            RoadTrail.symbol(Step.class).fieldOf("step").forGetter(Visit::step),
            Meeting.CODEC.optionalFieldOf("met").forGetter(Visit::met),
            Batch.CODEC.optionalFieldOf("batch").forGetter(Visit::cooked),
            UUIDUtil.CODEC.optionalFieldOf("answer").forGetter(Visit::answer),
            Codec.LONG.fieldOf("reply_day").forGetter(Visit::replyDay)
        ).apply(i,Visit::new)).validate(v->v.valid()?DataResult.success(v):DataResult.error(()->"Inconsistent guest receipt"));
        Visit{origin=origin.immutable();}
        static Visit ask(UUID host,BlockPos city,boolean turned,boolean second){
            return new Visit(host,city,turned,second,Step.ASKED,Optional.empty(),Optional.empty(),Optional.empty(),0);
        }
        private boolean valid(){
            if((step==Step.ASKED)!=met.isEmpty() || !taught() && cooked.isPresent())return false;
            if((step==Step.REPLY || step==Step.TWO)!=answer.isPresent())return false;
            return switch(step){
                case CARRY, REPLY, TWO->cooked.isPresent();
                default->true;
            };
        }
        boolean taught(){return step!=Step.ASKED && step!=Step.SEEN;}
        boolean ready(long day,long tick){return taught() && (cooked.isEmpty() || cooked.get().ready(day,tick));}
        int portions(int bowls){return step==Step.TWO && bowls==2?2:1;}
        boolean privateMeal(){return answer.filter(host::equals).isPresent();}

        Visit see(Meeting m){
            if(step!=Step.ASKED)return this;
            return new Visit(host,origin,turned,second,Step.SEEN,Optional.of(m),cooked,answer,replyDay);
        }
        Visit teach(){
            if(step!=Step.SEEN)return this;
            return new Visit(host,origin,turned,second,Step.TAUGHT,met,cooked,answer,replyDay);
        }
        Visit cook(BlockPos at,long day,long tick,int bowls){
            if(!ready(day,tick) || bowls<1)return this;
            var batch=new Batch(at,day,tick,portions(bowls),false);
            return new Visit(host,origin,turned,second,step,met,Optional.of(batch),answer,replyDay);
        }
        Visit permit(boolean yes){
            if(step!=(yes?Step.TAUGHT:Step.CARRY) || cooked.isEmpty())return this;
            return new Visit(host,origin,turned,second,yes?Step.CARRY:Step.TAUGHT,met,cooked,answer,replyDay);
        }
        Visit serve(UUID recipient,long day){
            if(cooked.isEmpty() || step!=(host.equals(recipient)?Step.TAUGHT:Step.CARRY))return this;
            return new Visit(host,origin,turned,second,host.equals(recipient)?Step.TWO:Step.REPLY,
                met,Optional.of(cooked.orElseThrow().tell()),Optional.of(recipient),day);
        }
        Visit answerBack(){
            if(step!=Step.REPLY)return this;
            return new Visit(host,origin,turned,second,Step.TWO,met,cooked,answer,replyDay);
        }
        Visit tell(){
            if(step!=Step.TWO || cooked.isEmpty() || cooked.get().told())return this;
            return new Visit(host,origin,turned,second,step,met,Optional.of(cooked.orElseThrow().tell()),answer,replyDay);
        }
    }
    static final Codec<SaucerBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Visit.CODEC.optionalFieldOf("yuki").forGetter(SaucerBook::yuki),
        Visit.CODEC.optionalFieldOf("odie").forGetter(SaucerBook::odie),
        Visit.CODEC.optionalFieldOf("freya").forGetter(SaucerBook::freya),
        Visit.CODEC.optionalFieldOf("kuro").forGetter(SaucerBook::kuro)
    ).apply(i,SaucerBook::new));
    static final SaucerBook EMPTY=new SaucerBook(Optional.empty(),Optional.empty(),Optional.empty(),Optional.empty());
    @Nullable Visit at(Seat slot){
        return (switch(slot){case YUKI->yuki;case ODIE->odie;case FREYA->freya;case KURO->kuro;}).orElse(null);
    }
    SaucerBook change(Seat slot,Visit v){
        var value=Optional.of(v);
        return switch(slot){
            case YUKI->new SaucerBook(value,odie,freya,kuro);
            case ODIE->new SaucerBook(yuki,value,freya,kuro);
            case FREYA->new SaucerBook(yuki,odie,value,kuro);
            case KURO->new SaucerBook(yuki,odie,freya,value);
        };
    }
    boolean supper(){
        return yuki.filter(v->v.step()==Step.TWO).isPresent() && odie.filter(v->v.step()==Step.TWO).isPresent()
            && freya.filter(v->v.step()==Step.TWO).isPresent() && kuro.filter(v->v.step()==Step.TWO).isPresent();
    }
}
