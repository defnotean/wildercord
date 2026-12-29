package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** One private entry per already befriended canal cat. All walks recorded
 * here are in the overworld. Nothing in this book grants trust or items. */
record CatKeeps(List<Entry> entries) {
    static final int PRIVATE=0, QUIET=1, LISTEN=2;
    static final CatKeeps EMPTY=new CatKeeps(List.of());
    record Entry(int id,long day,BlockPos place,int detail,int outings,int habit,boolean dawn){
        static final Codec<Entry> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,7).fieldOf("cat").forGetter(Entry::id),
            Codec.LONG.fieldOf("day").forGetter(Entry::day),
            BlockPos.CODEC.fieldOf("where").forGetter(Entry::place),
            Codec.intRange(0,32767).fieldOf("note").forGetter(Entry::detail),
            Codec.intRange(1,999).fieldOf("walks").forGetter(Entry::outings),
            Codec.intRange(PRIVATE,LISTEN).fieldOf("keep").forGetter(Entry::habit),
            Codec.BOOL.optionalFieldOf("dawn",false).forGetter(Entry::dawn)
        ).apply(i,Entry::new));
        boolean learned(){return habit==LISTEN;}
        boolean told(){return habit!=PRIVATE;}
    }
    static final Codec<CatKeeps> CODEC=Entry.CODEC.listOf(0,8).xmap(CatKeeps::new,CatKeeps::entries);
    CatKeeps {
        // Retain the first of any duplicate keys. Loading a malformed
        // list mustn't turn two reports into two rewards.
        int bits=0;
        var unique=new ArrayList<Entry>();
        for(var entry:entries){
            int bit=1<<entry.id;
            if((bits&bit)==0)unique.add(entry);
            bits|=bit;
        }
        entries=List.copyOf(unique);
    }
    Entry get(CatInTheBasket cat){
        for(var e:entries)if(e.id==cat.ordinal())return e;
        return null;
    }
    private CatKeeps put(Entry entry){
        var pages=new ArrayList<>(entries);
        pages.removeIf(e->e.id==entry.id);
        pages.add(entry);
        return new CatKeeps(pages);
    }
    CatKeeps walk(CatInTheBasket cat,long day,BlockPos where,int detail){
        var e=get(cat);
        if(e!=null && day<=e.day)return this;
        return put(new Entry(cat.ordinal(),day,where.immutable(),Math.clamp(detail,0,32767),
            e==null?1:Math.min(e.outings+1,999),e==null?PRIVATE:e.habit,true));
    }
    CatKeeps share(CatInTheBasket cat,boolean listen){
        var e=get(cat);
        int which=listen?LISTEN:QUIET;
        if(e==null || e.habit==which)return this;
        return put(new Entry(e.id,e.day,e.place,e.detail,e.outings,which,e.dawn));
    }
    CatKeeps dawn(CatInTheBasket cat,long now){
        var e=get(cat);
        return e==null || !e.dawn || now<=e.day?this:
            put(new Entry(e.id,e.day,e.place,e.detail,e.outings,e.habit,false));
    }
}
