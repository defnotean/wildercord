package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import static java.lang.Math.*;

/** One evening at a time. Calendar time decides whether a promised
 * meeting was kept. Durations, motion and cooking use server ticks.
 * A changed clock cannot replay a gift, landing or meal. */
record SpareRod(UUID guest,int phase,long earliest,long last,long changed,long seen,long next,
                int leg,int casts,int baseline,int flags,FishBasket basket){
    static final int FIND=1, OFFER=2, LATER=3, WAIT=4, READY=5, OUT=6, FISH=7,
        FIRE=8, EAT=9, HOME=10, PARTED=11, MISSED=12, FINISHED=13, REFUSED=14;
    static final int THEIR_FISH=1, HERE=2, JOKE=4, THROWN=8, OFFERED=16, SHARED=32, CATCH=64,
        MEAL=128, CALLED=256, WALK=512, LOSS=1024, TOGETHER=2048, SHOWER=4096, TAKEN=8192,
        HUSH=16384, LISTENED=32768, COOKED=65536;
    static final Codec<SpareRod> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("friend").forGetter(SpareRod::guest),
        Codec.intRange(FIND,REFUSED).fieldOf("phase").forGetter(SpareRod::phase),
        Codec.LONG.fieldOf("from").forGetter(SpareRod::earliest),
        Codec.LONG.fieldOf("through").forGetter(SpareRod::last),
        Codec.LONG.fieldOf("changed").forGetter(SpareRod::changed),
        Codec.LONG.fieldOf("alongside").forGetter(SpareRod::seen),
        Codec.LONG.fieldOf("after").forGetter(SpareRod::next),
        Codec.intRange(0,8).fieldOf("turn").forGetter(SpareRod::leg),
        Codec.INT.fieldOf("casts").forGetter(SpareRod::casts),
        Codec.INT.fieldOf("baseline").forGetter(SpareRod::baseline),
        Codec.INT.fieldOf("notes").forGetter(SpareRod::flags),
        FishBasket.CODEC.fieldOf("basket").forGetter(SpareRod::basket)
    ).apply(i,SpareRod::new));

    static long day(long sky){return floorDiv(sky,24000)*24000;}
    static boolean evening(long sky){return floorMod(sky,24000)>=8210 && floorMod(sky,24000)<10980;}
    static SpareRod seek(UUID friend,long sky,long now,FishBasket bag){
        return new SpareRod(friend,FIND,sky,day(sky)+12400,now,now,now,0,0,-1,0,bag);
    }
    boolean invited(UUID p){return guest.equals(p);}
    boolean onRoad(){return phase>=OUT && phase<=HOME;}
    boolean beside(UUID who){return invited(who) && (phase==FISH || phase==FIRE || phase==EAT);}
    boolean waiting(){return phase==LATER || phase==WAIT;}
    boolean over(){return phase>=PARTED;}
    boolean mark(int bit){return (flags&bit)!=0;}
    boolean quiet(){return phase==FISH && mark(HUSH);}
    SpareRod hush(boolean value){
        if(phase<READY || phase>FISH || mark(HUSH)==value)return this;
        return new SpareRod(guest,phase,earliest,last,changed,seen,next,leg,casts,baseline,
            value?flags|HUSH:flags&~HUSH,basket);
    }
    boolean own(UUID who,long sky){return invited(who) && !over() && sky>=earliest && sky<last;}
    SpareRod stage(int part,long now){
        return new SpareRod(guest,part,earliest,last,now,seen,now,0,casts,baseline,flags,basket);
    }
    SpareRod pack(FishBasket b){
        if(b==basket)return this;
        return new SpareRod(guest,phase,earliest,last,changed,seen,next,leg,casts,baseline,flags,b);
    }
    SpareRod note(int bit){
        if((flags&bit)==bit)return this;
        return new SpareRod(guest,phase,earliest,last,changed,seen,next,leg,casts,baseline,flags|bit,basket);
    }
    SpareRod within(long now){
        if(now-seen<36 && seen<=now)return this;
        return new SpareRod(guest,phase,earliest,last,changed,now,next,leg,casts,baseline,flags,basket);
    }
    SpareRod waitFor(long now,int delay){
        return new SpareRod(guest,phase,earliest,last,changed,seen,now+delay,leg,casts,baseline,flags,basket);
    }
    SpareRod turn(long now){
        return new SpareRod(guest,phase,earliest,last,now,seen,next,min(leg+1,8),casts,baseline,flags,basket);
    }
    SpareRod fish(int hits,long now){
        return new SpareRod(guest,FISH,earliest,last,now,now,now+18,0,casts,hits,flags,basket);
    }
    SpareRod reel(int catchId,long now,int delay){
        var b=basket.add(catchId,true);
        return new SpareRod(guest,phase,earliest,last,changed,seen,now+delay,leg,casts+1,
            baseline,flags|(b!=basket?CATCH:LOSS),b);
    }
    SpareRod arrange(long sky,long now){
        long start=day(sky)+24000+8350;
        return new SpareRod(guest,LATER,start,start+2410,now,now,now,0,0,-1,0,basket);
    }
    SpareRod accept(long sky,long now){
        return new SpareRod(guest,READY,sky,day(sky)+14500,now,now,now+63,0,0,-1,0,basket);
    }
    SpareRod clock(long sky,long now){
        if(over())return this;
        if(waiting()){
            if(sky>=last)return stage(phase==WAIT && mark(HERE)?MISSED:PARTED,now);
            if(sky>=earliest && phase==LATER)return stage(WAIT,now);
            return this;
        }
        if(phase==HOME && now-changed>1020)return stage(PARTED,now);
        if(phase==FIND && now-changed>264 || phase==OFFER && now-changed>648)
            return stage(PARTED,now);
        if(phase!=HOME && (sky>=last || now-seen>508 || now<changed))
            return stage(onRoad()?HOME:PARTED,now);
        return this;
    }
}
