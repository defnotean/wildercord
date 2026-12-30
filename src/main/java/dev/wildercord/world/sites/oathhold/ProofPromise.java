package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.folk.LifeHistory.NONE;

/** Only the sweep knows about a particular visitor's promise. A guest
 * may suggest a design without promising an outing. An apology buys
 * time to make good on the return journey, never automatic forgiveness. */
record ProofPromise(UUID guest,int state,long appointment,int legs,boolean book,boolean shown){
    ProofPromise(UUID guest,int state,long appointment,int legs,boolean book){
        this(guest,state,appointment,legs,book,false);
    }
    static final int HELPED=1,EXPECTED=2,KEPT=3,MISSED=4,AGAIN=5,MENDED=6,CLOSED=7;
    static final int START=1,MIDDLE=2,DESK=4;
    static final Codec<ProofPromise> CODEC=RecordCodecBuilder.<ProofPromise>create(i->i.group(
        UUIDUtil.CODEC.fieldOf("visitor").forGetter(ProofPromise::guest),
        Codec.intRange(HELPED,CLOSED).fieldOf("answer").forGetter(ProofPromise::state),
        Codec.LONG.fieldOf("meet").forGetter(ProofPromise::appointment),
        Codec.intRange(0,7).fieldOf("together").forGetter(ProofPromise::legs),
        Codec.BOOL.fieldOf("copy").forGetter(ProofPromise::book),
        Codec.BOOL.optionalFieldOf("shown",false).forGetter(ProofPromise::shown)
    ).apply(i,ProofPromise::new)).validate(p->!p.guest.equals(NONE) && (!(p.book || p.shown) || p.earned())?
        DataResult.success(p):DataResult.error(()->"Missing print recipient"));
    boolean owns(UUID id){return guest.equals(id);}
    boolean earned(){return state==KEPT || state==MENDED;}
    boolean waiting(){return state==EXPECTED || state==AGAIN;}
    ProofPromise promise(long when){
        if(state!=MISSED && state!=HELPED || book)return this;
        return new ProofPromise(guest,state==MISSED?AGAIN:EXPECTED,when,0,false);
    }
    ProofPromise meet(long day,UUID who,int point){
        if(day!=appointment || !waiting() || !owns(who))return this;
        if(point==START && legs==0 || point==MIDDLE && legs==1 || point==DESK && legs==3)
            return new ProofPromise(guest,state,appointment,legs|point,false);
        return this;
    }
    ProofPromise result(long day){
        if(!waiting())return this;
        boolean kept=legs==7 && day==appointment;
        return new ProofPromise(guest,state==AGAIN?(kept?MENDED:CLOSED):(kept?KEPT:MISSED),appointment,legs,false);
    }
    boolean waitingToShow(UUID who){
        return owns(who) && earned() && !book && !shown;
    }
    ProofPromise offered(UUID who){
        return waitingToShow(who)?new ProofPromise(guest,state,appointment,legs,false,true):this;
    }
    ProofPromise printed(UUID owner){
        return !owns(owner) || !earned() || book?this:new ProofPromise(guest,state,appointment,legs,true,shown);
    }
}
