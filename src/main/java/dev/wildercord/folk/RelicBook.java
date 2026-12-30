package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.lore.Keepsake;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** The player owns three short histories. A commission applies to
 * one successful claim of the right kind, never to another player. */
record RelicBook(List<Story> stories) {
    enum Family {
        HANA("crucible",Keepsake.GAUNTLET),NIKO("eclipse",Keepsake.MASK),MARA("leyline",Keepsake.SHIELD);
        final String trial;
        final Keepsake gift;
        Family(String trial,Keepsake gift){this.trial=trial;this.gift=gift;}
        RoadHand job(){
            return switch(this){case HANA->RoadHand.ASSAYER;case NIKO->RoadHand.NETWEAVER;case MARA->RoadHand.TUTOR;};
        }
        String id(){return RoadTrip.id(this);}
        static @Nullable Family forGift(Keepsake gift){
            if(gift==Keepsake.GAUNTLET)return HANA;
            if(gift==Keepsake.MASK)return NIKO;
            return gift==Keepsake.SHIELD?MARA:null;
        }
        static @Nullable Family trial(String kind){
            if(HANA.trial.equals(kind))return HANA;
            if(NIKO.trial.equals(kind))return NIKO;
            return MARA.trial.equals(kind)?MARA:null;
        }
        static @Nullable Family hand(RoadHand worker){
            if(worker==RoadHand.ASSAYER)return HANA;
            if(worker==RoadHand.NETWEAVER)return NIKO;
            return worker==RoadHand.TUTOR?MARA:null;
        }
    }
    enum Stage { INVITED, FIELD, REPORT, HOME, READY, ORDERED, RETURN }
    enum Relic { WEAPON, TOOL }
    static final int HOST=1,TEACHER=2;
    record Lesson(UUID artisan,String maker,String student,BlockPos at,long start,long day){
        static final Codec<Lesson> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("who").forGetter(Lesson::artisan),
            Codec.string(1,96).fieldOf("maker").forGetter(Lesson::maker),
            Codec.string(1,64).fieldOf("student").forGetter(Lesson::student),
            BlockPos.CODEC.fieldOf("table").forGetter(Lesson::at),
            Codec.LONG.fieldOf("start").forGetter(Lesson::start),
            Codec.LONG.fieldOf("day").forGetter(Lesson::day)
        ).apply(i,Lesson::new));
        Lesson{at=at.immutable();}
        boolean same(UUID who,BlockPos bench,long turn){
            return artisan.equals(who) && at.equals(bench) && start==turn;
        }
        boolean old(long today,long now){return today-day>=2 && now>=start && now-start>=2400;}
    }
    record Field(BlockPos center,int corner,long when,boolean apex,int span){
        static final Codec<Field> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("arena").forGetter(Field::center),
            Codec.intRange(0,3).fieldOf("corner").forGetter(Field::corner),
            Codec.LONG.fieldOf("entered").forGetter(Field::when),
            Codec.BOOL.fieldOf("apex").forGetter(Field::apex),
            Codec.intRange(1,3600).fieldOf("ticks").forGetter(Field::span)
        ).apply(i,Field::new));
        Field{center=center.immutable();}
    }
    record Claim(BlockPos vault,long opening,Relic relic,boolean apex,int heard){
        static final Codec<Claim> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("vault").forGetter(Claim::vault),
            Codec.LONG.fieldOf("opening").forGetter(Claim::opening),
            RoadTrail.symbol(Relic.class).fieldOf("relic").forGetter(Claim::relic),
            Codec.BOOL.fieldOf("apex").forGetter(Claim::apex),
            Codec.intRange(0,3).fieldOf("heard").forGetter(Claim::heard)
        ).apply(i,Claim::new));
        Claim{vault=vault.immutable();}
        boolean same(BlockPos where,long turn){return vault.equals(where) && opening==turn;}
        boolean told(int who){return (heard&who)!=0;}
    }

    record Story(Family family,UUID owner,UUID patient,BlockPos bed,boolean reverse,boolean named,Stage stage,
                 Optional<Lesson> lesson,Optional<Field> field,Optional<Relic> order,Optional<Claim> last,int count){
        static final Codec<Story> CODEC=RecordCodecBuilder.<Story>create(i->i.group(
            RoadTrail.symbol(Family.class).fieldOf("family").forGetter(Story::family),
            UUIDUtil.CODEC.fieldOf("visitor").forGetter(Story::owner),
            UUIDUtil.CODEC.fieldOf("patient").forGetter(Story::patient),
            BlockPos.CODEC.fieldOf("bed").forGetter(Story::bed),
            Codec.BOOL.fieldOf("reverse").forGetter(Story::reverse),
            Codec.BOOL.fieldOf("signed").forGetter(Story::named),
            RoadTrail.symbol(Stage.class).fieldOf("step").forGetter(Story::stage),
            Lesson.CODEC.optionalFieldOf("lesson").forGetter(Story::lesson),
            Field.CODEC.optionalFieldOf("field").forGetter(Story::field),
            RoadTrail.symbol(Relic.class).optionalFieldOf("next").forGetter(Story::order),
            Claim.CODEC.optionalFieldOf("receipt").forGetter(Story::last),
            Codec.intRange(0,32767).fieldOf("claims").forGetter(Story::count)
        ).apply(i,Story::new)).validate(s->s.valid()?DataResult.success(s):DataResult.error(()->"Invalid trial commission"));
        Story{bed=bed.immutable();}
        static Story begin(Family family,UUID owner,UUID patient,BlockPos bed,boolean reverse,boolean named){
            return new Story(family,owner,patient,bed,reverse,named,Stage.INVITED,Optional.empty(),Optional.empty(),
                Optional.empty(),Optional.empty(),0);
        }
        boolean valid(){
            if((stage==Stage.ORDERED)!=order.isPresent() || (count==0)!=last.isEmpty())return false;
            if(stage!=Stage.INVITED && lesson.isEmpty())return false;
            if((stage==Stage.INVITED || stage==Stage.FIELD)!=field.isEmpty())return false;
            if(lesson.isPresent() && lesson.get().start()<0
                    || field.isPresent() && field.get().when()<lesson.get().start())return false;
            return switch(stage){
                case INVITED, FIELD, REPORT, HOME->last.isEmpty();
                case RETURN->last.isPresent() && !last.get().told(HOST);
                case READY, ORDERED->last.isEmpty() || last.get().told(HOST);
            };
        }
        boolean same(UUID visitor,UUID friend,BlockPos at){
            return owner.equals(visitor) && patient.equals(friend) && bed.equals(at);
        }
        boolean work(UUID who){return lesson.isPresent() && lesson.get().artisan().equals(who);}
        Lesson shop(){return lesson.orElseThrow();}
        boolean canTrain(UUID who,long day,long tick){
            return stage==Stage.INVITED || stage==Stage.FIELD && (work(who) || shop().old(day,tick))
                || stage==Stage.REPORT && !work(who) && shop().old(day,tick);
        }
        Story start(Lesson fresh){
            if(!canTrain(fresh.artisan(),fresh.day(),fresh.start()))return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.INVITED,Optional.of(fresh),
                Optional.empty(),order,last,count);
        }
        Story made(UUID who,BlockPos table,long began,String guest){
            if(stage!=Stage.INVITED || lesson.isEmpty() || !shop().same(who,table,began) || !shop().student().equals(guest))return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.FIELD,lesson,field,order,last,count);
        }
        Story finish(Field record){
            if(stage!=Stage.FIELD || record.when()<shop().start() || record.span()<1 || record.span()>3600
                    || record.corner()<0 || record.corner()>3)return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.REPORT,lesson,Optional.of(record),order,last,count);
        }
        Story certify(UUID who){
            if(!work(who) || stage!=Stage.REPORT)return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.HOME,lesson,field,order,last,count);
        }
        Story learn(UUID who){
            if(stage!=Stage.HOME || !patient.equals(who))return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.READY,lesson,field,order,last,count);
        }
        Story request(UUID who,Relic target){
            if(stage!=Stage.READY || !patient.equals(who))return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.ORDERED,lesson,field,
                Optional.of(target),last,count);
        }
        Story cancel(UUID who){
            if(stage!=Stage.ORDERED || !patient.equals(who))return this;
            return new Story(family,owner,patient,bed,reverse,named,Stage.READY,lesson,field,
                Optional.empty(),last,count);
        }
        Story claim(UUID guest,String trial,BlockPos vault,long opening,boolean apex){
            if(stage!=Stage.ORDERED || !owner.equals(guest) || !family.trial.equals(trial)
                || last.isPresent() && last.get().same(vault,opening))return this;
            var ticket=new Claim(vault,opening,order.orElseThrow(),apex,0);
            return new Story(family,owner,patient,bed,reverse,named,Stage.RETURN,lesson,field,
                Optional.empty(),Optional.of(ticket),Math.min(32767,count+1));
        }
        boolean news(int who){
            return (who==HOST || who==TEACHER) && last.isPresent() && !last.get().told(who);
        }
        Story tell(UUID actor,int who){
            if(!news(who) || who==HOST && !patient.equals(actor) || who==TEACHER && !work(actor))return this;
            var c=last.orElseThrow();
            var ticket=new Claim(c.vault(),c.opening(),c.relic(),c.apex(),c.heard()|who);
            return new Story(family,owner,patient,bed,reverse,named,who==HOST?Stage.READY:stage,lesson,field,
                order,Optional.of(ticket),count);
        }
    }
    static final RelicBook EMPTY=new RelicBook(List.of());
    static final Codec<RelicBook> CODEC=Story.CODEC.listOf(0,3).xmap(RelicBook::new,RelicBook::stories)
        .validate(b->b.stories.stream().map(Story::family).distinct().count()==b.stories.size()
            && b.stories.stream().map(Story::owner).distinct().count()<=1?
            DataResult.success(b):DataResult.error(()->"Overlapping trial visits"));
    RelicBook{stories=List.copyOf(stories);}
    @Nullable Story forFamily(Family family){
        for(var s:stories)if(s.family()==family)return s;
        return null;
    }
    RelicBook replace(@Nullable Story was,Story story){
        if(was==story || forFamily(story.family())!=was || !story.valid()
                || !stories.isEmpty() && !stories.getFirst().owner().equals(story.owner()))return this;
        var all=new ArrayList<>(stories);
        if(was!=null)all.remove(was);
        all.add(story);
        return new RelicBook(all);
    }
}
