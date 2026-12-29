package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;

/** A supply on the traveller, not the satchel item. News must be
 * carried back by its owner, even after a new cutting has grown. */
record JoryHarvest(Gift gift,long day,long tick,int supply,int used,Optional<Last> last,Optional<Work> work) {
    enum Gift {
        SHELTER, ORCHARD;
        String id(){return RoadTrip.id(this);}
    }
    static final int JORY=1,HERB=2;
    record Last(BlockPos at,long tick,int guests,int told){
        static final Codec<Last> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("at").forGetter(Last::at),
            Codec.LONG.fieldOf("tick").forGetter(Last::tick),
            Codec.intRange(0,8).fieldOf("others").forGetter(Last::guests),
            Codec.intRange(0,3).fieldOf("heard").forGetter(Last::told)
        ).apply(i,Last::new));
        Last{at=at.immutable();}
        boolean knows(int id){return (told&id)!=0;}
    }
    record Work(long day,long tick){
        static final Codec<Work> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.fieldOf("ordered").forGetter(Work::day),
            Codec.LONG.fieldOf("tick").forGetter(Work::tick)
        ).apply(i,Work::new));
        boolean finished(long today,long now){return today-day>=2 && now>=tick && now-tick>=2400;}
    }
    static final Codec<JoryHarvest> CODEC=RecordCodecBuilder.<JoryHarvest>create(i->i.group(
        RoadTrail.symbol(Gift.class).fieldOf("gift").forGetter(JoryHarvest::gift),
        Codec.LONG.fieldOf("picked").forGetter(JoryHarvest::day),
        Codec.LONG.fieldOf("tick").forGetter(JoryHarvest::tick),
        Codec.intRange(0,2).fieldOf("stored").forGetter(JoryHarvest::supply),
        Codec.intRange(0,32767).fieldOf("spent").forGetter(JoryHarvest::used),
        Last.CODEC.optionalFieldOf("latest").forGetter(JoryHarvest::last),
        Work.CODEC.optionalFieldOf("work").forGetter(JoryHarvest::work)
    ).apply(i,JoryHarvest::new)).validate(h->h.valid()?DataResult.success(h):DataResult.error(()->"Broken winter harvest"));
    boolean valid(){
        return tick>=0 && last.isPresent()==(used>0)
            && (last.isEmpty() || last.get().tick()>=0 && (gift!=Gift.ORCHARD || last.get().guests()==0))
            && (work.isEmpty() || used>0 && work.get().tick()>=0);
    }
    static JoryHarvest first(Gift gift,long day,long now){
        return new JoryHarvest(gift,day,now,2,0,Optional.empty(),Optional.empty());
    }
    boolean full(){return supply>=2;}
    boolean ripe(long today,long now){return !full() && today>day && now>=tick && now-tick>=1200;}
    JoryHarvest refill(long today,long now){
        return ripe(today,now)?new JoryHarvest(gift,today,now,2,used,last,work):this;
    }
    JoryHarvest spend(BlockPos at,long now,int others){
        if(supply<=0 || now<tick || others<0 || others>8 || gift==Gift.ORCHARD && others!=0
            || last.isPresent() && now-last.get().tick()<80)return this;
        return new JoryHarvest(gift,day,tick,supply-1,Math.min(32767,used+1),
            Optional.of(new Last(at,now,others,0)),work);
    }
    boolean news(int who){
        return (who==JORY || who==HERB) && last.isPresent() && !last.get().knows(who);
    }
    JoryHarvest tell(int who){
        if(!news(who))return this;
        var l=last.orElseThrow();
        return new JoryHarvest(gift,day,tick,supply,used,Optional.of(new Last(l.at(),l.tick(),l.guests(),l.told()|who)),work);
    }
    JoryHarvest order(long today,long now){
        return !full() && work.isEmpty() && last.isPresent() && last.get().knows(HERB)
            && now>=last.get().tick() && now>=tick?
            new JoryHarvest(gift,day,tick,supply,used,last,Optional.of(new Work(today,now))):this;
    }
    JoryHarvest collect(long today,long now){
        return !full() && work.isPresent() && work.get().finished(today,now)?
            new JoryHarvest(gift,today,now,supply+1,used,last,Optional.empty()):this;
    }
    JoryHarvest transfer(){
        Optional<Last> own=last.map(l->new Last(l.at(),l.tick(),l.guests(),l.told()&JORY));
        return new JoryHarvest(gift,day,tick,supply,used,own,Optional.empty());
    }
}
