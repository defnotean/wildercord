package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

/** One post can only work one favour at once. Private declines and
 * outcomes stay beside it and are visible only to their own visitor. */
record WayFavor(UUID visitor,String trade,Phase phase,long since,long until) {
    enum Phase { DECLINED, PROMISED, SUPPLIED, READY, MISSED, CLOSED }
    static final int LIMIT=12;
    static final Codec<WayFavor> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("visitor").forGetter(WayFavor::visitor),
        Codec.string(1,32).fieldOf("trade").forGetter(WayFavor::trade),
        RoadTrail.symbol(Phase.class).fieldOf("phase").forGetter(WayFavor::phase),
        Codec.LONG.fieldOf("since").forGetter(WayFavor::since),
        Codec.LONG.fieldOf("until").forGetter(WayFavor::until)
    ).apply(i,WayFavor::new));

    static long nextEvening(long clock){return (Math.floorDiv(clock,24000)+1)*24000+12000;}
    boolean live(){return phase==Phase.PROMISED || phase==Phase.SUPPLIED;}
    boolean privateUntil(long now){return now<until && (phase==Phase.DECLINED || phase==Phase.CLOSED);}
    WayFavor advance(Phase next,long now){
        long limit=switch(next){
            case PROMISED -> nextEvening(now);
            case DECLINED -> now+72000;
            case SUPPLIED -> now+24000;
            case READY, MISSED -> now+168000;
            case CLOSED -> now+24000;
        };
        return new WayFavor(visitor,trade,next,now,limit);
    }
    static WayFavor request(UUID guest,String role,Phase step,long now){
        return new WayFavor(guest,role,step,0,0).advance(step,now);
    }

    record Book(List<WayFavor> entries){
        static final Book EMPTY=new Book(List.of());
        static final Codec<Book> CODEC=WayFavor.CODEC.listOf(0,LIMIT).xmap(Book::new,Book::entries)
                .validate(Book::unique);
        private DataResult<Book> unique(){
            boolean occupied=false;
            var seen=new HashSet<UUID>();
            for(var plan:entries){
                if(!seen.add(plan.visitor))return DataResult.error(()->"Duplicate visitor");
                if(plan.live() && occupied)return DataResult.error(()->"Two open jobs");
                if(plan.until<=plan.since)return DataResult.error(()->"Invalid deadline");
                if(plan.live())occupied=true;
            }
            return DataResult.success(this);
        }
        Book{entries=List.copyOf(entries);}
        @Nullable WayFavor forGuest(UUID id){
            for(var f:entries)if(f.visitor.equals(id))return f;
            return null;
        }
        @Nullable WayFavor pending(){
            for(var f:entries)if(f.live())return f;
            return null;
        }
        Book change(WayFavor next,long now){
            var current=pending();
            if(next.live() && current!=null && !current.visitor.equals(next.visitor))return this;
            var list=new ArrayList<>(entries);
            list.removeIf(e->e.visitor.equals(next.visitor) || !e.live() && now>=e.until);
            if(list.size()>=LIMIT)return this;
            list.add(next);
            return new Book(list);
        }
    }
}
