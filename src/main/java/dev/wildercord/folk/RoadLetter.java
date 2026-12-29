package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.SealedStory;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** A personal letter from the road. A visitor may carry only one
 * unfinished draft at a time. Each of the ten stories can be answered
 * once. The receipt records what was actually seen by this friend. */
record RoadLetter(LanternStory story,boolean other,UUID friend,RoadHand job,String dimension,
                  BlockPos doorstep,long began,boolean privateWord,Step step,
                  Optional<Memory> memory,Optional<Postmark> sent) {
    enum Step { PLANNED, SHARED, SEALED, POSTED, RECEIVED, TOLD, PRIVATE }
    enum Moment {
        DAWNLIGHT(LanternStory.DAWN),
        SUN_CARP(LanternStory.KITE),RIVER_CARP(LanternStory.KITE),
        INN(LanternStory.WHEEL),WAGON(LanternStory.WHEEL),
        DEEP_CONCH(LanternStory.WHALE),SKY_CONCH(LanternStory.WHALE),
        PICNIC(LanternStory.WEDDING),
        SHELTER(LanternStory.RAIN),WET_BOOTS(LanternStory.RAIN),
        WAYPOINT(LanternStory.LINE),
        CRAFT(LanternStory.GLASS),
        WATCHLIGHT(LanternStory.OARS),ALL_ABOARD(LanternStory.OARS),
        MARIGOLD(LanternStory.SILK),RAINCOAT(LanternStory.SILK);

        final LanternStory source;
        Moment(LanternStory source){this.source=source;}
    }
    record Memory(Moment event,BlockPos where,long tick) {
        static final Codec<Memory> CODEC=RecordCodecBuilder.create(i->i.group(
            RoadTrail.symbol(Moment.class).fieldOf("moment").forGetter(Memory::event),
            BlockPos.CODEC.fieldOf("where").forGetter(Memory::where),
            Codec.LONG.fieldOf("when").forGetter(Memory::tick)
        ).apply(i,Memory::new));
    }

    record Postmark(UUID clerk,String name,long tick,long day) {
        static final Codec<Postmark> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("clerk").forGetter(Postmark::clerk),
            Codec.string(1,64).fieldOf("name").forGetter(Postmark::name),
            Codec.LONG.fieldOf("when").forGetter(Postmark::tick),
            Codec.LONG.fieldOf("day").forGetter(Postmark::day)
        ).apply(i,Postmark::new));

        boolean arrived(long now,long today){return now>=tick+100 && today>=day+2;}
        boolean rerouted(long now,long today){return arrived(now,today) && today>=day+5;}
    }

    static final Codec<RoadLetter> CODEC=RecordCodecBuilder.<RoadLetter>create(i->i.group(
        RoadTrail.symbol(LanternStory.class).fieldOf("story").forGetter(RoadLetter::story),
        Codec.BOOL.fieldOf("ending").forGetter(RoadLetter::other),
        UUIDUtil.CODEC.fieldOf("friend").forGetter(RoadLetter::friend),
        RoadTrail.symbol(RoadHand.class).fieldOf("trade").forGetter(RoadLetter::job),
        Codec.string(1,256).fieldOf("dimension").forGetter(RoadLetter::dimension),
        BlockPos.CODEC.fieldOf("door").forGetter(RoadLetter::doorstep),
        Codec.LONG.fieldOf("when").forGetter(RoadLetter::began),
        Codec.BOOL.fieldOf("private").forGetter(RoadLetter::privateWord),
        RoadTrail.symbol(Step.class).fieldOf("step").forGetter(RoadLetter::step),
        Memory.CODEC.optionalFieldOf("memory").forGetter(RoadLetter::memory),
        Postmark.CODEC.optionalFieldOf("post").forGetter(RoadLetter::sent)
    ).apply(i,RoadLetter::new)).validate(RoadLetter::valid);

    private DataResult<RoadLetter> valid(){
        boolean withPost=step==Step.POSTED || step==Step.RECEIVED || step==Step.TOLD;
        if((step!=Step.PLANNED)!=memory.isPresent() || withPost!=sent.isPresent()
                || step==Step.PRIVATE && !privateWord || privateWord && (step==Step.SEALED || withPost)
                || memory.isPresent() && (memory.get().event.source!=story || memory.get().tick<began)
                || sent.isPresent() && (sent.get().clerk.equals(friend) || sent.get().tick<memory.orElseThrow().tick))
            return DataResult.error(()->"Inconsistent road letter");
        return DataResult.success(this);
    }

    static RoadLetter begin(SealedStory source,UUID friend,RoadHand job,String world,BlockPos at,long now,boolean quiet){
        return new RoadLetter(source.story(),source.other(),friend,job,world,at.immutable(),
                now,quiet,Step.PLANNED,Optional.empty(),Optional.empty());
    }
    boolean open(){return step==Step.PLANNED || step==Step.SHARED || step==Step.SEALED;}
    boolean belongs(UUID id,RoadHand trade){return friend.equals(id) && job==trade;}
    boolean matches(@Nullable SealedStory seen){return seen!=null && seen.story()==story && seen.other()==other;}
    boolean claimable(UUID here,long now,long day){
        if(step!=Step.POSTED)return false;
        var stamp=sent.orElseThrow();
        return stamp.arrived(now,day) && (friend.equals(here) || stamp.clerk.equals(here) || stamp.rerouted(now,day));
    }

    RoadLetter witness(UUID id,RoadHand trade,Moment event,BlockPos at,long started,long now){
        if(step!=Step.PLANNED || !belongs(id,trade) || story!=event.source || started<began || now<started)return this;
        return new RoadLetter(story,other,friend,job,dimension,doorstep,began,privateWord,Step.SHARED,
                Optional.of(new Memory(event,at.immutable(),now)),Optional.empty());
    }

    RoadLetter finish(UUID id,boolean keep){
        if(step!=Step.SHARED || !friend.equals(id) || privateWord && !keep)return this;
        return new RoadLetter(story,other,friend,job,dimension,doorstep,began,keep,
                keep?Step.PRIVATE:Step.SEALED,memory,Optional.empty());
    }
    RoadLetter post(UUID at,String name,long now,long day){
        if(step!=Step.SEALED || friend.equals(at) || now<memory.orElseThrow().tick || name.isBlank() || name.length()>64)
            return this;
        return new RoadLetter(story,other,friend,job,dimension,doorstep,began,false,Step.POSTED,
                memory,Optional.of(new Postmark(at,name,now,day)));
    }
    RoadLetter receive(UUID at,long now,long day){
        if(!claimable(at,now,day))return this;
        return new RoadLetter(story,other,friend,job,dimension,doorstep,began,false,Step.RECEIVED,memory,sent);
    }
    RoadLetter tell(UUID id){
        if(step!=Step.RECEIVED || !friend.equals(id))return this;
        return new RoadLetter(story,other,friend,job,dimension,doorstep,began,false,Step.TOLD,memory,sent);
    }

    private boolean follows(RoadLetter old){
        if(old.story!=story || old.other!=other || !old.belongs(friend,job) || old.began!=began
                || !old.dimension.equals(dimension) || !old.doorstep.equals(doorstep)
                || old.privateWord && !privateWord || old.memory.isPresent() && !old.memory.equals(memory)
                || old.sent.isPresent() && !old.sent.equals(sent))return false;
        return switch(old.step){
            case PLANNED -> step==Step.SHARED && old.privateWord==privateWord;
            case SHARED -> step==Step.SEALED || step==Step.PRIVATE;
            case SEALED -> step==Step.POSTED;
            case POSTED -> step==Step.RECEIVED;
            case RECEIVED -> step==Step.TOLD;
            default -> false;
        };
    }

    record Bag(List<RoadLetter> pages){
        static final Bag EMPTY=new Bag(List.of());
        Bag{pages=List.copyOf(pages);}
        static final Codec<Bag> CODEC=RoadLetter.CODEC.listOf(0,LampBook.COUNT).xmap(Bag::new,Bag::pages)
                .validate(Bag::unique);
        private DataResult<Bag> unique(){
            var seen=EnumSet.noneOf(LanternStory.class);
            boolean busy=false;
            for(var item:pages){
                if(!seen.add(item.story) || busy && item.open())return DataResult.error(()->"Duplicate road letter");
                if(item.open())busy=true;
            }
            return DataResult.success(this);
        }
        @Nullable RoadLetter find(LanternStory key){
            for(var note:pages)if(note.story==key)return note;
            return null;
        }
        @Nullable RoadLetter active(){
            for(var note:pages)if(note.open())return note;
            return null;
        }
        Bag revise(@Nullable RoadLetter before,@Nullable RoadLetter next){
            if(next==before || before==null && next!=null && next.step!=Step.PLANNED
                    || before!=null && next==null && !before.open()
                    || before!=null && next!=null && !next.follows(before))return this;
            var key=before==null?next.story:before.story;
            if(!java.util.Objects.equals(before,find(key)) || next!=null && next.story!=key)return this;
            var rest=new ArrayList<>(pages);
            if(before!=null)rest.remove(before);
            if(next!=null){
                if(next.open() && rest.stream().anyMatch(RoadLetter::open))return this;
                rest.add(next);
            }
            return new Bag(rest);
        }
    }
}
