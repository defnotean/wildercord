package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.Temperament.Trait.*;
import static java.lang.Math.*;

/** One record travels with its owner. Ties are directional, and absent
 * until something happens. Memories store where and with whom, including
 * an optional second witness. Narrative keys are stable across locales. */
public record LifeHistory(Temperament nature,List<Tie> ties,List<Memory> memories){
    public static final LifeHistory EMPTY=new LifeHistory(Temperament.NEW,List.of(),List.of());
    public static final int TIES=48,STORIES=32;
    public static final UUID NONE=new UUID(0,0);
    public LifeHistory{ties=List.copyOf(ties);memories=List.copyOf(memories);}
    public enum Event {
        MET(1,SOCIABILITY,0), SHARED(3,COMPASSION,1), FED(3,LOYALTY,1), RESCUE(8,COURAGE,1),
        TRAINED(3,DISCIPLINE,1), WON(5,AMBITION,1), DEFEAT(4,PATIENCE,1), HARM(4,CAUTION,1),
        INJURY(5,CAUTION,1), FRIGHT(2,COURAGE,-1), LOSS(8,SENSITIVITY,1), GIFT(4,LOYALTY,1),
        CONFIDENCE(4,HONESTY,1), COVERED(5,COMPASSION,1), REVEALED(6,SOCIABILITY,-1),
        HELP(4,COMPASSION,1), PROMISE(5,PATIENCE,0), KEPT(7,LOYALTY,1), FORGOT(5,PATIENCE,-1),
        LIED(5,CAUTION,1), APOLOGY(4,PATIENCE,1), TRIP(5,CURIOSITY,1), CATCH(4,PLAYFULNESS,1),
        RETURN(3,SOCIABILITY,1), RIVAL(4,PRIDE,1), REPAIR(6,HONESTY,1), REFUSED(2,INDEPENDENCE,1),
        RUMOUR(1,CURIOSITY,0), FIRST_SUCCESS(8,COURAGE,1), PARDON(5,TEMPER,-1),
        REPORTED(4,DISCIPLINE,1), DANGER(3,CAUTION,1), INVITED(2,SOCIABILITY,0), LOST_FISH(2,PATIENCE,1),
        BIRTH(9,LOYALTY,0);
        final int weight,delta;
        final Temperament.Trait trait;
        Event(int significance,Temperament.Trait trait,int delta){
            weight=significance;this.trait=trait;this.delta=delta;
        }
        static final Codec<Event> CODEC=Codec.STRING.comapFlatMap(k->{
            try{return com.mojang.serialization.DataResult.success(valueOf(k));}
            catch(IllegalArgumentException ignored){return com.mojang.serialization.DataResult.error(()->"Unknown life event "+k);}
        },Event::name);
    }

    public record Memory(UUID other,UUID witness,Event what,String subject,BlockPos where,long when,int cost){
        static final Codec<Memory> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("other").forGetter(Memory::other),
            // A standalone Memory can load before LifeHistory's codec.
            UUIDUtil.CODEC.optionalFieldOf("witness",new UUID(0,0)).forGetter(Memory::witness),
            Event.CODEC.fieldOf("event").forGetter(Memory::what),
            Codec.string(0,96).fieldOf("about").forGetter(Memory::subject),
            BlockPos.CODEC.fieldOf("at").forGetter(Memory::where),
            Codec.LONG.fieldOf("tick").forGetter(Memory::when),
            Codec.INT.optionalFieldOf("cost",0).forGetter(Memory::cost)
        ).apply(i,Memory::new));
        int importance(long now){
            // Keep the two people who raised us even in a very busy
            // household. Successive litters may outgrow a parent's book.
            if(what==Event.BIRTH && subject.equals("my_child"))return 64-(int)min(22,max(0,now-when)/24000);
            return what.weight>=6?80+what.weight:what.weight*8-(int)min(40,max(0,now-when)/24000);
        }
    }
    public record Tie(UUID who,int trust,int affection,int respect,int loyalty,int resentment,int fear,
                      int familiarity,int owed,long since){
        private static final Codec<Integer> POINTS=Codec.intRange(-100,100);
        static final Codec<Tie> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("who").forGetter(Tie::who),
            POINTS.fieldOf("trust").forGetter(Tie::trust),POINTS.fieldOf("affection").forGetter(Tie::affection),
            POINTS.fieldOf("respect").forGetter(Tie::respect),POINTS.fieldOf("loyalty").forGetter(Tie::loyalty),
            POINTS.fieldOf("resentment").forGetter(Tie::resentment),POINTS.fieldOf("fear").forGetter(Tie::fear),
            POINTS.fieldOf("familiarity").forGetter(Tie::familiarity),POINTS.fieldOf("owed").forGetter(Tie::owed),
            Codec.LONG.fieldOf("since").forGetter(Tie::since)
        ).apply(i,Tie::new));
        int importance(){return familiarity+abs(loyalty)+abs(affection)+resentment+fear+(owed==0?0:500);}
        public boolean open(){return trust>=7 && resentment<13 && fear<12;}
        public boolean warm(){return affection>=8 && familiarity>=4 && open();}
        private static int cap(int n){return clamp(n,-100,100);}
        private Tie plus(int t,int a,int r,int l,int b,int f,int k,int o){
            return new Tie(who,cap(trust+t),cap(affection+a),cap(respect+r),cap(loyalty+l),
                max(0,cap(resentment+b)),max(0,cap(fear+f)),min(100,familiarity+k),cap(owed+o),since);
        }
        Tie change(Event e){
            return switch(e){
                case RESCUE->plus(14,10,12,12,-7,-10,6,1);
                case BIRTH->plus(10,12,1,13,0,-3,5,0);
                case MET->plus(0,0,0,0,0,0,1,0);
                case FED,SHARED->plus(3,5,1,2,-2,-3,4,0);
                case HELP,COVERED->plus(7,6,5,4,-2,-2,5,1);
                case GIFT->plus(2,7,0,1,0,-1,3,0);
                case RIVAL->plus(0,-3,8,0,3,0,3,0);
                case TRAINED,WON,DEFEAT,FIRST_SUCCESS->plus(3,1,7,2,-1,-1,3,0);
                case HARM,INJURY,DANGER,FRIGHT->plus(-8,-5,0,-4,6,11,3,0);
                case LOSS->plus(0,3,0,5,0,0,1,0);
                case REVEALED->plus(-26,-8,-10,-12,21,6,6,0);
                case LIED->plus(-14,-2,-8,-7,12,1,4,0);
                case FORGOT->plus(-8,-2,-3,-2,7,0,3,owed<0?1:0);
                case PROMISE->plus(1,1,0,0,0,0,1,-1);
                case KEPT->plus(10,6,8,6,-4,-3,4,owed<0?1:0);
                case CONFIDENCE->plus(4,3,1,1,0,-2,4,0);
                case APOLOGY->plus(2,1,2,0,-6,-2,2,0);
                case REPAIR,PARDON->plus(6,4,3,5,-12,-6,5,0);
                case TRIP->plus(5,7,3,3,-3,-2,6,0);
                case CATCH->plus(1,3,4,0,0,0,2,0);
                case RETURN->plus(2,5,0,3,-1,-1,2,0);
                case REPORTED->plus(-1,0,2,0,3,0,2,0);
                case REFUSED->plus(0,0,0,0,0,0,1,0);
                case RUMOUR,INVITED,LOST_FISH->plus(0,1,0,0,0,0,1,0);
            };
        }
    }
    public static final Codec<LifeHistory> CODEC=RecordCodecBuilder.create(i->i.group(
        Temperament.CODEC.optionalFieldOf("changes",Temperament.NEW).forGetter(LifeHistory::nature),
        Tie.CODEC.listOf(0,TIES).optionalFieldOf("ties",List.of()).forGetter(LifeHistory::ties),
        Memory.CODEC.listOf(0,STORIES).optionalFieldOf("memories",List.of()).forGetter(LifeHistory::memories)
    ).apply(i,LifeHistory::new));
    public Tie toward(UUID self,UUID other,long now){
        for(Tie tie:ties)if(tie.who.equals(other))return tie;
        long seed=Temperament.mix(Temperament.seed(self)^Long.rotateLeft(Temperament.seed(other),23));
        return new Tie(other,(int)(seed&3)-1,(int)((seed>>>8)&3)-1,0,0,0,0,0,0,now);
    }
    public Memory last(UUID other,Event event){
        for(int i=memories.size()-1;i>=0;i--){
            var m=memories.get(i);
            if(m.what==event && m.other.equals(other))return m;
        }
        return null;
    }
    public boolean raisedBy(UUID parent){
        var birth=last(parent,Event.BIRTH);
        return birth!=null && birth.subject.equals("my_parent");
    }
    public LifeHistory learn(UUID self,Memory m){
        if(m.other.equals(self) || m.other.equals(NONE))return this;
        Memory recent=last(m.other,m.what);
        if(recent!=null && m.what==Event.BIRTH)return this;
        if(recent!=null && m.when>=recent.when && m.when-recent.when<(m.what.weight<=3?1100:48)
            && m.subject.equals(recent.subject))return this;
        var next=new ArrayList<>(ties);
        var before=toward(self,m.other,m.when);
        next.remove(before);
        if(next.size()>=TIES){
            int index=0;
            for(int j=1;j<next.size();j++)if(next.get(index).importance()>next.get(j).importance())index=j;
            if(next.get(index).owed!=0)return this;
            next.remove(index);
        }
        next.add(before.change(m.what));
        var book=new ArrayList<>(memories);
        if(book.size()>=STORIES){
            int index=0;
            for(int j=1;j<book.size();j++)if(book.get(j).importance(m.when)<book.get(index).importance(m.when))index=j;
            if(book.get(index).importance(m.when)<=m.importance(m.when))book.remove(index);
        }
        if(book.size()<STORIES)book.add(m);
        boolean repeated=recent!=null && m.when-recent.when>=1200;
        return new LifeHistory(repeated?nature.grow(m.what.trait,m.what.delta):nature,next,book);
    }
}
