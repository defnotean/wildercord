package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.NONE;

/** Each runner keeps only their part of one journey. The helper's name
 * and the promise never travel further than Pear. A reply must pass
 * through the same people, in reverse order, before Pear knows it. */
record LandingNote(int seat,UUID pear,UUID below,UUID above,int stage,int way,long due,
                   UUID visitor,int promise) {
    static final int PEAR=21,SORREL=22,FOX=23,MINA=24,LADY=25;
    static final int FIRST=1,SECOND=2,OPEN=3,WAITING=4,HELD=5,SENT=6,TABLE=7,BACK=8,SEWN=9,WEEK=10;
    static final int SUGAR=1,TAP=2,SHARE=3;
    // The third visitor choice is a promise. Only Sorrel can offer a half mint.
    static final int PLEDGE=3;
    static final int UNASKED=0,OWED=1,KEPT_WORD=2,LATE=3,MENDED=4;
    static final int LAP=2*BowlRoad.HALF;
    static final long DAY=24000L;
    static final String THREAD="supper/late-watch";

    static final Codec<LandingNote> CODEC=RecordCodecBuilder.<LandingNote>create(b->b.group(
        Codec.intRange(PEAR,LADY).fieldOf("seat").forGetter(LandingNote::seat),
        UUIDUtil.CODEC.fieldOf("pear").forGetter(LandingNote::pear),
        UUIDUtil.CODEC.fieldOf("below").forGetter(LandingNote::below),
        UUIDUtil.CODEC.fieldOf("above").forGetter(LandingNote::above),
        Codec.intRange(FIRST,WEEK).fieldOf("step").forGetter(LandingNote::stage),
        Codec.intRange(0,SHARE).fieldOf("way").forGetter(LandingNote::way),
        Codec.LONG.fieldOf("due").forGetter(LandingNote::due),
        UUIDUtil.CODEC.fieldOf("visitor").forGetter(LandingNote::visitor),
        Codec.intRange(UNASKED,MENDED).fieldOf("word").forGetter(LandingNote::promise)
    ).apply(b,LandingNote::new)).validate(a->a.valid()?DataResult.success(a):
        DataResult.error(()->"Broken link in the west stair relay"));

    boolean valid(){
        if(pear.equals(NONE) || (seat==PEAR)!=below.equals(NONE) || seat==SORREL && !pear.equals(below)
            || !above.equals(NONE) && (above.equals(pear) || above.equals(below))
            || seat!=PEAR && (!visitor.equals(NONE) || promise!=UNASKED || stage<HELD)
            || (stage<HELD)!=(way==0) || (stage==WAITING)!=(promise==OWED)
            || stage<WAITING && !visitor.equals(NONE) || promise!=UNASKED && visitor.equals(NONE)
            || promise==KEPT_WORD && way!=SUGAR || promise>=LATE && way!=TAP)return false;
        if(seat==LADY)return above.equals(NONE) && (stage==TABLE || stage==SEWN);
        if(stage==TABLE || stage==WEEK && seat!=PEAR || seat==PEAR && above.equals(NONE))return false;
        return (seat==PEAR || stage>=SENT)!=above.equals(NONE);
    }
    static LandingNote ask(UUID pear,UUID sorrel){
        return new LandingNote(PEAR,pear,NONE,sorrel,FIRST,0,0,NONE,UNASKED);
    }
    boolean belongs(UUID who){return !visitor.equals(NONE) && visitor.equals(who);}
    boolean hearing(long sky){return stage==OPEN && sky<due;}
    boolean waiting(long sky){return stage==WAITING && sky<due;}
    boolean at(int post,UUID who){return seat==post && (post!=PEAR || pear.equals(who));}
    LandingNote answer(long sky){
        if(stage!=FIRST && stage!=SECOND)return this;
        return next(stage+1,stage==SECOND?sky+5L*LAP:0);
    }
    LandingNote offer(UUID who,int choice,long sky){
        if(who.equals(NONE))return this;
        if(waiting(sky) && belongs(who) && choice==SUGAR)
            return new LandingNote(seat,pear,below,above,HELD,SUGAR,0,visitor,KEPT_WORD);
        if(!hearing(sky) || choice<SUGAR || choice>PLEDGE)return this;
        boolean later=choice==PLEDGE;
        return new LandingNote(seat,pear,below,above,later?WAITING:HELD,later?0:choice,
            later?sky+DAY:0,who,later?OWED:UNASKED);
    }
    LandingNote local(long sky,boolean saveMint){
        if(sky<due || stage!=OPEN && stage!=WAITING)return this;
        boolean late=stage==WAITING;
        return new LandingNote(seat,pear,below,above,HELD,late || saveMint?TAP:SHARE,0,visitor,late?LATE:UNASKED);
    }
    LandingNote reconcile(UUID who){
        if(!belongs(who) || promise!=LATE || stage<BACK)return this;
        return new LandingNote(seat,pear,below,above,stage,way,due,visitor,MENDED);
    }
    private LandingNote next(int phase,long when){
        return new LandingNote(seat,pear,below,above,phase,way,when,visitor,promise);
    }
    static long supper(long sky){return (Math.floorDiv(sky,DAY)+1)*DAY+11000;}
    record Pair(LandingNote down,LandingNote up){}
    @Nullable Pair climb(UUID me,UUID neighbour,long sky){
        if(stage!=HELD || !at(seat,me) || neighbour.equals(NONE) || neighbour.equals(me)
                || neighbour.equals(pear) || neighbour.equals(below)
                || !above.equals(NONE) && !above.equals(neighbour))return null;
        boolean last=seat+1==LADY;
        return new Pair(new LandingNote(seat,pear,below,neighbour,SENT,way,0,visitor,promise),
            new LandingNote(seat+1,pear,me,NONE,last?TABLE:HELD,way,last?supper(sky):0,NONE,UNASKED));
    }
    @Nullable Pair reply(UUID me,UUID neighbour,LandingNote other,long sky){
        if(!at(seat,me) || !other.at(seat+1,neighbour) || !above.equals(neighbour)
            || !other.below.equals(me) || !pear.equals(other.pear) || other.way!=way)return null;
        if(stage==SENT && (other.stage==TABLE || other.stage==BACK) && sky>=other.due)
            return new Pair(next(BACK,0),other.next(SEWN,0));
        if(seat==PEAR && other.stage==SEWN){
            if(stage==BACK)return new Pair(next(SEWN,sky+7*DAY),other);
            if(stage==SEWN && sky>=due)return new Pair(next(WEEK,0),other);
        }
        return null;
    }
    String subject(){return THREAD+(way==TAP?"/knock":"/mint");}
}
