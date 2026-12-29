package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;

/** Free advice. No physical stack can get lost or be traded to
 * someone else. Each favour remembers its own outstanding suggestion. */
public record GiftList(List<Integer> pages) {
    static final int COUNT=44, ASKED=1, WEST=2, EAST=3, RETRY=4, DONE=5;
    public static final GiftList EMPTY=new GiftList(Collections.nCopies(COUNT,0));
    public GiftList {
        pages=List.copyOf(pages);
        if(pages.size()!=COUNT || pages.stream().anyMatch(i->i<0 || i>DONE))
            throw new IllegalArgumentException("Gift list");
    }
    static final Codec<GiftList> SAVE=Codec.intRange(0,DONE).listOf(COUNT,COUNT).xmap(GiftList::new,GiftList::pages);
    static final StreamCodec<ByteBuf,GiftList> WIRE=new StreamCodec<>(){
        @Override public void encode(ByteBuf out,GiftList b){for(var n:b.pages)out.writeByte(n);}
        @Override public GiftList decode(ByteBuf in){
            var entries=new ArrayList<Integer>(COUNT);
            for(int i=0;i<COUNT;i++)entries.add((int)in.readUnsignedByte());
            return new GiftList(entries);
        }
    };
    public int page(int pair){return pages.get(pair);}
    public boolean complete(int pair){return page(pair)==DONE;}
    public int count(){return (int)pages.stream().filter(n->n==DONE).count();}
    public int idea(int pair){
        int p=page(pair);
        return p==WEST || p==EAST?p-WEST:-1;
    }
    private GiftList set(int pair,int p){
        if(p==page(pair) || complete(pair))return this;
        var a=new ArrayList<>(pages);
        a.set(pair,p);
        return new GiftList(a);
    }
    GiftList ask(SillFolk f){
        return f.buyer() && page(f.pair())==0?set(f.pair(),ASKED):this;
    }
    GiftList take(SillFolk f){
        int p=f.pair();
        if(f.buyer() || page(p)==0 || page(p)==RETRY && f.seat()!=Household.get(f).answer())return this;
        return set(p,WEST+f.seat());
    }
    GiftList suggest(SillFolk f){
        int p=f.pair();
        if(!f.buyer() || idea(p)<0)return this;
        return set(p,idea(p)==Household.get(f).answer()?DONE:RETRY);
    }
}
