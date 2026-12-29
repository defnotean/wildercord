package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;

/** The first four bits describe people heard at the four benches.
 * The next two store the runner's order. The notes in VisitorBook
 * can age out, but these decisions stay with the player. */
public record GuildBook(List<Integer> pages,int light) {
    private static final int SIZE=48;
    public static final GuildBook EMPTY=new GuildBook(Collections.nCopies(SIZE,0),0);

    public GuildBook {
        pages=List.copyOf(pages);
        if(pages.size()!=SIZE || light<0 || light>4)throw new IllegalArgumentException("Guild book");
        boolean earned=light==0;
        for(int i=0;i<SIZE;i++){
            int n=pages.get(i);
            if(n<0 || n>=48 || n>=16 && Integer.bitCount(n&15)<2)
                throw new IllegalArgumentException("Unwitnessed order");
            earned|=n>=16 && GuildLane.ALL.get(i).road()==light-1;
        }
        if(!earned)throw new IllegalArgumentException("Unearned lantern");
    }
    static final Codec<GuildBook> SAVE=Codec.INT.listOf(SIZE+1,SIZE+1).comapFlatMap(a->{
        try{return DataResult.success(new GuildBook(a.subList(0,SIZE),a.get(SIZE)));}
        catch(IllegalArgumentException e){return DataResult.error(e::getMessage);}
    },b->{
        var a=new ArrayList<>(b.pages);
        a.add(b.light);return a;
    });
    static final StreamCodec<ByteBuf,GuildBook> WIRE=new StreamCodec<>(){
        @Override public void encode(ByteBuf out,GuildBook b){
            for(var n:b.pages)out.writeByte(n);
            out.writeByte(b.light);
        }
        @Override public GuildBook decode(ByteBuf in){
            var a=new ArrayList<Integer>(SIZE);
            for(int i=0;i<SIZE;i++)a.add((int)in.readUnsignedByte());
            return new GuildBook(a,in.readUnsignedByte());
        }
    };
    public int marks(GuildLane l){return pages.get(l.id())&15;}
    public int voices(GuildLane l){return Integer.bitCount(marks(l));}
    public int choice(GuildLane l){return pages.get(l.id())>>4;}
    public boolean heard(BenchHand f){return (marks(f.lane()) & 1<<f.seat())!=0;}
    public boolean ready(GuildLane l){return choice(l)==0 && voices(l)>=2;}
    public int done(int road){
        int n=0;
        for(var l:GuildLane.ALL)if((road<0 || l.road()==road) && choice(l)!=0)n++;
        return n;
    }
    /** Heard everyone, including the last two optional witnesses on
     * every street. This last stage also rewards the shorter harbour. */
    public int rank(int road){
        int n=0;
        boolean whole=true;
        for(var l:GuildLane.ALL)if(l.road()==road){
            if(choice(l)!=0)n++;
            if(choice(l)==0 || marks(l)!=15)whole=false;
        }
        return n==0?0:whole?4:n>=6?3:n>=3?2:1;
    }
    private GuildBook with(GuildLane l,int add,int lamp){
        var a=new ArrayList<>(pages);
        a.set(l.id(),pages.get(l.id())|add);
        return new GuildBook(a,lamp);
    }
    GuildBook hear(BenchHand f){
        return f.runner() || heard(f)?this:with(f.lane(),1<<f.seat(),light);
    }
    GuildBook sign(BenchHand f,int answer){
        var l=f.lane();
        if(!f.runner() || !ready(l) || answer<1 || answer>2)return this;
        return with(l,answer<<4,done(-1)==0?l.road()+1:light);
    }
    GuildBook carry(int lamp){
        return lamp==light || lamp<0 || lamp>4 || lamp>0 && done(lamp-1)==0?this:new GuildBook(pages,lamp);
    }

    /** A finished order pays once. Returning to hear the other two
     * witnesses counts in either order, even after signing. */
    int credit(GuildLane l){
        if(choice(l)==0)return 0;
        return 30+(voices(l)==4?10:0);
    }
    int gained(GuildBook old,GuildLane l){
        int extra=old.done(l.road())==0 && done(l.road())!=0?35:0;
        return Math.max(0,credit(l)-old.credit(l)+extra);
    }
}
