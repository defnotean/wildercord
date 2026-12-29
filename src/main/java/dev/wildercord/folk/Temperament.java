package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** The immutable blend is derived from identity alone. The small, saved
 * adjustments belong to this particular animal or person. No appearance
 * field, class, weapon or level is an input. */
public record Temperament(List<Integer> changes) {
    public enum Trait {
        COURAGE, CURIOSITY, COMPASSION, AMBITION, PATIENCE, SOCIABILITY, PRIDE, LOYALTY,
        HONESTY, TEMPER, PLAYFULNESS, DISCIPLINE, CAUTION, INTELLIGENCE, SENSITIVITY, INDEPENDENCE
    }
    public static final int SIZE=Trait.values().length;
    public static final Temperament NEW=new Temperament(Collections.nCopies(SIZE,0));
    static final Codec<Temperament> CODEC=Codec.intRange(-24,24).listOf().comapFlatMap(
        v->v.size()==SIZE?DataResult.success(new Temperament(v)):DataResult.error(()->"Incomplete temperament"),
        Temperament::changes);
    public Temperament{
        changes=List.copyOf(changes);
        if(changes.size()!=SIZE)throw new IllegalArgumentException("trait count");
    }
    public static long mix(long x){
        x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;
        x=(x^(x>>>27))*0x94d049bb133111ebL;
        return x^(x>>>31);
    }
    public static long seed(UUID id){return mix(id.getMostSignificantBits()^Long.rotateLeft(id.getLeastSignificantBits(),17));}
    public static int innate(UUID id,Trait t){
        long bits=mix(seed(id)+0x9e3779b97f4a7c15L*(t.ordinal()+1));
        return 6+Math.floorMod(bits,64)+(int)((bits>>>23)&15)+(int)((bits>>>41)&9);
    }
    public int value(UUID id,Trait t){
        return Math.clamp(innate(id,t)+changes.get(t.ordinal()),0,100);
    }
    public Temperament grow(Trait t,int sign){
        if(sign==0)return this;
        int before=changes.get(t.ordinal());
        int next=Math.clamp(before+Integer.signum(sign),-24,24);
        if(before==next)return this;
        var out=new ArrayList<>(changes);
        out.set(t.ordinal(),next);
        return new Temperament(out);
    }
}
