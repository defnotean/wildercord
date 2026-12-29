package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import static dev.wildercord.wildlife.OtterRules.*;

/** Expiring trust and cooldowns travel with a brook otter. A partner's
 * identity and a real shared experience live in LifeHistory. Neither
 * an unfinished invitation nor a cross-entity link is serialized. */
record OtterBank(UUID visitor,long fed,long gift,long hunt,long pause){
    static final OtterBank CLEAR=new OtterBank(LifeHistory.NONE,-1,-GIFT_REST,-HUNT_REST,0);
    static final Codec<OtterBank> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.optionalFieldOf("visitor",LifeHistory.NONE).forGetter(OtterBank::visitor),
        Codec.LONG.optionalFieldOf("fed",-1L).forGetter(OtterBank::fed),
        Codec.LONG.optionalFieldOf("gift",-(long)GIFT_REST).forGetter(OtterBank::gift),
        Codec.LONG.optionalFieldOf("hunt",-(long)HUNT_REST).forGetter(OtterBank::hunt),
        Codec.LONG.optionalFieldOf("pause",0L).forGetter(OtterBank::pause)
    ).apply(i,OtterBank::new));
    boolean trusts(long now){
        return !visitor.equals(LifeHistory.NONE) && fed>=0 && now>=fed && OtterRules.trusts(now-fed);
    }
    OtterBank meal(UUID who,long now){
        return new OtterBank(who,now,Math.max(now-GIFT_REST/2,gift),hunt,pause);
    }
    OtterBank brought(long now){return new OtterBank(visitor,fed,now,hunt,pause);}
    OtterBank chased(long now){return new OtterBank(visitor,fed,gift,now,pause);}
    OtterBank letGo(long now,int company){
        return new OtterBank(visitor,fed,gift,hunt,now+640-Math.clamp(company,0,100)*3L);
    }
    OtterBank at(long now){
        boolean guest=trusts(now);
        boolean fresh=gift<=now && gift>=-GIFT_REST && now-gift<GIFT_REST;
        boolean chased=hunt<=now && hunt>=0 && now-hunt<HUNT_REST;
        boolean rest=pause>now && pause-now<=640;
        if(!guest && !fresh && !chased && !rest)return CLEAR;
        return new OtterBank(guest?visitor:LifeHistory.NONE,guest?fed:-1,fresh?gift:-GIFT_REST,
                chased?hunt:-HUNT_REST,rest?pause:0);
    }
    static double wish(double blocks,boolean paired,boolean family,int affection,int fear,int loyalty){
        return blocks-(paired?1.6+loyalty*.02:0)-(family?.95:0)-Math.clamp(affection,-20,20)*.06
                +Math.max(0,fear)*.25;
    }
    static boolean willing(int company,int caution,int trust,int fear,boolean known){
        return fear<=Math.max(8,trust/3) && (known || company+trust+29>=caution);
    }
    static int linger(int patience,int other,boolean familiar){
        return Math.clamp(104+Math.min(patience,other)*3+(familiar?112:0),110,HOLD_TICKS);
    }
    static boolean parent(boolean recorded,boolean theirs,double distance,boolean clear){
        return (!recorded || theirs) && distance>=0 && distance<=1.1 && clear;
    }
}
