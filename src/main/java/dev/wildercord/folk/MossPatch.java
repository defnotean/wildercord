package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.RoadHand.*;

/** Independent of the satchel's current power. The campaign belongs to
 * the traveller. Only the exterior of the bedroll is ever sent to others. */
record MossPatch(BlockPos ward,boolean spruce,Optional<Order> lesson,Optional<Maker> wool,
                 Optional<Maker> wax,boolean fitted,Optional<Rest> camp,
                 int falls,int warmth,boolean told,int evenings){
    static final int COLD=1200;
    enum Kind { ALONE, WOLF, CINNAMON, RUSK }
    record Order(UUID who,RoadHand trade,long start){
        static final Codec<Order> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Order::who),
            RoadTrail.symbol(RoadHand.class).fieldOf("role").forGetter(Order::trade),
            Codec.LONG.fieldOf("at").forGetter(Order::start)
        ).apply(i,Order::new));
        boolean matches(UUID id,RoadHand role,long began){
            return who.equals(id) && trade==role && began==start;
        }
    }

    /** Preserve both signatures if a player later changes their name. */
    record Maker(UUID who,String name,String visitor,boolean heard){
        static final Codec<Maker> CODEC=RecordCodecBuilder.create(i->i.group(
            UUIDUtil.CODEC.fieldOf("worker").forGetter(Maker::who),
            Codec.string(1,64).fieldOf("name").forGetter(Maker::name),
            Codec.string(1,64).fieldOf("visitor").forGetter(Maker::visitor),
            Codec.BOOL.fieldOf("heard").forGetter(Maker::heard)
        ).apply(i,Maker::new));
        Maker thanked(){return new Maker(who,name,visitor,true);}
    }
    record Rest(long fire,BlockPos where,String dimension,long day,Kind kind,UUID guest,String name){
        static final Codec<Rest> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.fieldOf("fire").forGetter(Rest::fire),
            BlockPos.CODEC.fieldOf("where").forGetter(Rest::where),
            Codec.string(1,256).fieldOf("world").forGetter(Rest::dimension),
            Codec.LONG.fieldOf("day").forGetter(Rest::day),
            RoadTrail.symbol(Kind.class).fieldOf("kind").forGetter(Rest::kind),
            UUIDUtil.CODEC.fieldOf("guest").forGetter(Rest::guest),
            Codec.string(0,72).fieldOf("name").forGetter(Rest::name)
        ).apply(i,Rest::new));
        boolean shared(){return kind!=Kind.ALONE;}
    }
    static final Codec<MossPatch> CODEC=RecordCodecBuilder.<MossPatch>create(i->i.group(
        BlockPos.CODEC.fieldOf("bed").forGetter(MossPatch::ward),
        Codec.BOOL.fieldOf("spruce").forGetter(MossPatch::spruce),
        Order.CODEC.optionalFieldOf("lesson").forGetter(MossPatch::lesson),
        Maker.CODEC.optionalFieldOf("wool").forGetter(MossPatch::wool),
        Maker.CODEC.optionalFieldOf("wax").forGetter(MossPatch::wax),
        Codec.BOOL.fieldOf("fitted").forGetter(MossPatch::fitted),
        Rest.CODEC.optionalFieldOf("camp").forGetter(MossPatch::camp),
        Codec.intRange(0,2).fieldOf("falls").forGetter(MossPatch::falls),
        Codec.intRange(0,COLD).fieldOf("warmth").forGetter(MossPatch::warmth),
        Codec.BOOL.fieldOf("told").forGetter(MossPatch::told),
        Codec.intRange(0,32767).fieldOf("nights").forGetter(MossPatch::evenings)
    ).apply(i,MossPatch::new)).validate(MossPatch::valid);

    private DataResult<MossPatch> valid(){
        if(lesson.isPresent() && (fitted || !works(lesson.get().trade())) ||
            fitted && !both() || !fitted && camp.isPresent() ||
            camp.isEmpty() && (told || warmth>0 || falls>0 || evenings>0) ||
            camp.isPresent() && (evenings==0 || camp.get().shared()==camp.get().guest().equals(LifeHistory.NONE)) ||
            camp.isEmpty() && (wool.filter(Maker::heard).isPresent() || wax.filter(Maker::heard).isPresent()))
            return DataResult.error(()->"Inconsistent mended sleeve");
        return DataResult.success(this);
    }
    static MossPatch ask(BlockPos at,boolean tip){
        return new MossPatch(at.immutable(),tip,Optional.empty(),Optional.empty(),Optional.empty(),
            false,Optional.empty(),0,0,false,0);
    }
    static boolean works(RoadHand job){return job==SHEPHERD || job==BEEKEEPER;}
    boolean both(){return wool.isPresent() && wax.isPresent();}
    Optional<Maker> maker(RoadHand job){
        return job==SHEPHERD?wool:job==BEEKEEPER?wax:Optional.empty();
    }
    MossPatch plan(Order order){
        return fitted || !works(order.trade())?this:new MossPatch(ward,spruce,Optional.of(order),wool,wax,
            false,camp,falls,warmth,told,evenings);
    }
    MossPatch sign(Maker maker,RoadHand job,long began){
        if(fitted || lesson.isEmpty() || !lesson.get().matches(maker.who(),job,began) || maker.heard())return this;
        return new MossPatch(ward,spruce,Optional.empty(),job==SHEPHERD?Optional.of(maker):wool,
            job==BEEKEEPER?Optional.of(maker):wax,false,camp,falls,warmth,told,evenings);
    }
    MossPatch stitch(BlockPos bed){
        return fitted || !both() || !ward.equals(bed)?this:new MossPatch(ward,spruce,Optional.empty(),wool,wax,
            true,camp,0,0,false,0);
    }
    /** One fire can restore the first fold and add a second fold once.
     * A solo rest never takes away a spare fold already in the pocket. */
    MossPatch warm(Rest story){
        if(!fitted || story.shared()==story.guest().equals(LifeHistory.NONE))return this;
        var prior=camp.orElse(null);
        boolean same=prior!=null && story.fire()==prior.fire();
        if(prior!=null && story.fire()<prior.fire())return this;
        if(same && (prior.shared() || !story.shared() || !prior.where().equals(story.where()) ||
                !prior.dimension().equals(story.dimension())))return this;
        int stock=same?Math.min(2,falls+1):Math.max(falls,story.shared()?2:1);
        return new MossPatch(ward,spruce,lesson,wool,wax,true,Optional.of(story),stock,same?warmth:COLD,false,
            Math.min(32767,evenings+(same?0:1)));
    }
    MossPatch speak(BlockPos bed){
        if(camp.isEmpty() || told || !ward.equals(bed))return this;
        return new MossPatch(ward,spruce,lesson,wool,wax,true,camp,falls,warmth,true,evenings);
    }
    MossPatch news(RoadHand role,UUID whom){
        var actor=maker(role).orElse(null);
        if(!told || actor==null || !actor.who().equals(whom) || actor.heard())return this;
        return new MossPatch(ward,spruce,lesson,role==SHEPHERD?Optional.of(actor.thanked()):wool,
            role==BEEKEEPER?Optional.of(actor.thanked()):wax,true,camp,falls,warmth,told,evenings);
    }
    MossPatch use(boolean fall){
        if(!fitted || (fall?falls:warmth)<=0)return this;
        return new MossPatch(ward,spruce,lesson,wool,wax,true,camp,
            falls-(fall?1:0),warmth-(fall?0:1),told,evenings);
    }
}
