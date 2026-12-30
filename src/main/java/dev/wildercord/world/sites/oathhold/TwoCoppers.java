package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;

import static dev.wildercord.folk.LifeHistory.NONE;

/** Dio owns both pieces. Ada can remember hearing a sound without
 * learning who suggested it. A shift alone never counts as a meeting. */
record TwoCoppers(UUID listener,long day,int tie,UUID adviser,boolean played){
    static final int LOOSE=0,LATCH=1,SHOES=2;
    static final Codec<TwoCoppers> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("listener").forGetter(TwoCoppers::listener),
        Codec.LONG.fieldOf("day").forGetter(TwoCoppers::day),
        Codec.intRange(LOOSE,SHOES).fieldOf("tie").forGetter(TwoCoppers::tie),
        UUIDUtil.CODEC.fieldOf("adviser").forGetter(TwoCoppers::adviser),
        Codec.BOOL.fieldOf("played").forGetter(TwoCoppers::played)
    ).apply(i,TwoCoppers::new));
    static TwoCoppers remember(UUID listener,long day){
        return new TwoCoppers(listener,day,LOOSE,NONE,false);
    }
    boolean valid(){
        return !listener.equals(NONE) && !listener.equals(adviser) && tie>=LOOSE && tie<=SHOES
            && (tie!=LOOSE || !played && adviser.equals(NONE));
    }
    TwoCoppers suggest(UUID guest,int choice){
        if(tie!=LOOSE || guest.equals(NONE) || guest.equals(listener) || choice!=LATCH && choice!=SHOES)return this;
        return new TwoCoppers(listener,day,choice,guest,false);
    }
    boolean tomorrow(UUID neighbour,long today){
        return !played && listener.equals(neighbour) && today>day;
    }
    TwoCoppers ready(UUID neighbour,long today,int patience,int play){
        if(tie!=LOOSE || !tomorrow(neighbour,today))return this;
        return new TwoCoppers(listener,day,patience>=play?LATCH:SHOES,NONE,false);
    }
    TwoCoppers play(UUID neighbour,long today){
        return tie==LOOSE || !tomorrow(neighbour,today)?this:
            new TwoCoppers(listener,day,tie,adviser,true);
    }
    String result(UUID guest){
        if(tie==LOOSE)return "They've hung side by side for years. My niece says the sound was different then.";
        boolean me=adviser.equals(guest) && !adviser.equals(NONE);
        if(!played){
            if(me)return tie==LATCH?"I'll leave a long cord on the right, like you said. Come hear it on our next shift.":
                "Two short cords, just like you said. We'll try them on the next shift.";
            return tie==LATCH?"I've left a little space for the chain to rattle. Ada hasn't heard it yet.":
                "I've tied them close together. I'll play them for Ada when she gets here.";
        }
        if(tie==LATCH)return (me?"You got the pause just right. ":"I left a pause for the latch. ")+
            "Ada was there that morning too. On the same wall, holding her breath just like me.";
        return (me?"That quick double tap of yours! ":"Hear how quick those two are? ")+
            "Ada recognised my niece's shoes. She used to sleep in them so she could run down to the boats.";
    }
}
