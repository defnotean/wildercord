package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** A message passes from one workshop to another. The answer and the
 * delivery are separate facts. No item, chest or loaded entity is needed
 * to remember a promise. Slots are fixed even if a new route is added. */
public record RoadBook(long taken,long reply,long delivered) {
    public record Stop(int slot,String role,int circuit,int index){
        public long bit(){return 1L<<slot;}
        public Stop next(){return at(circuit,index+1);}
        public Stop before(){return at(circuit,index-1);}
        public String label(String entry){return "road.wildercord."+role+"."+entry;}
    }
    private record Circuit(int first,List<String> roles) {}
    private static final List<Circuit> LINES=List.of(
        new Circuit(0,List.of("miller","cook","beekeeper","herbalist")),
        new Circuit(4,List.of("netweaver","boatwright","lightkeeper","reedkeeper")),
        new Circuit(8,List.of("tutor","papermaker","runesmith","courier")),
        new Circuit(12,List.of("shepherd","lookout","cairnkeeper","surveyor")),
        new Circuit(16,List.of("delver","assayer","kilnkeeper","belowkeeper")),
        new Circuit(20,List.of("factor","stablemaster","caravaneer","emissary")),
        new Circuit(24,List.of("tea_master","maiden","lantern_maker","hostess","koi_fisher","swordsmith")),
        new Circuit(30,List.of("pearl_jeweler","abyssal_cartographer","kelp_alchemist"))
    );
    public static final int LINES_COUNT=LINES.size();
    public static final RoadBook EMPTY=new RoadBook(0,0,0);
    private static final Map<String,Stop> JOBS=new HashMap<>();
    private static final long[] RULE=new long[LINES_COUNT];
    static {
        long used=0;
        for(int c=0;c<LINES_COUNT;c++){
            var row=LINES.get(c);
            for(int n=0;n<row.roles.size();n++){
                Stop s=new Stop(row.first+n,row.roles.get(n),c,n);
                if(s.slot<0 || s.slot>63 || (used&s.bit())!=0 || JOBS.put(s.role,s)!=null)
                    throw new IllegalStateException(s.role);
                used|=s.bit();
                RULE[c]|=s.bit();
            }
        }
    }
    public static final Codec<RoadBook> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("taken").forGetter(RoadBook::taken),
        Codec.LONG.fieldOf("answer").forGetter(RoadBook::reply),
        Codec.LONG.fieldOf("arrived").forGetter(RoadBook::delivered)
    ).apply(i,RoadBook::new));

    private static final class Data {
        private static final AttachmentType<RoadBook> BOOK=AttachmentRegistry.create(Wildercord.id("road_book"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(StreamCodec.composite(
                    ByteBufCodecs.LONG,RoadBook::taken,ByteBufCodecs.LONG,RoadBook::reply,
                    ByteBufCodecs.LONG,RoadBook::delivered,RoadBook::new),AttachmentSyncPredicate.targetOnly()));
        private static final AttachmentType<Map<String,Long>> DAYS=AttachmentRegistry.create(
            Wildercord.id("road_provisions"),b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.LONG)).copyOnDeath());
        static void init(){}
    }

    public static void init(){Data.init();}
    public static RoadBook of(Player player){return player.getAttachedOrElse(Data.BOOK,EMPTY);}
    void write(ServerPlayer player){player.setAttached(Data.BOOK,this);}

    public static Stop job(String role){return JOBS.get(role);}
    public static int length(int c){return LINES.get(c).roles.size();}
    public static Stop at(int c,int pos){
        List<String> names=LINES.get(c).roles;
        return job(names.get(Math.floorMod(pos,names.size())));
    }
    public boolean started(Stop s){return (taken&s.bit())!=0;}
    public boolean second(Stop s){return started(s) && (reply&s.bit())!=0;}
    public boolean arrived(Stop s){return started(s) && (delivered&s.bit())!=0;}
    public boolean pending(Stop s){return started(s) && !arrived(s);}
    public int count(int line){return Long.bitCount(RULE[line]&delivered&taken);}
    public boolean complete(int line){return count(line)==length(line);}
    public RoadBook begin(Stop s,boolean alternate){
        if(started(s))return this;
        return new RoadBook(taken|s.bit(),alternate?(reply|s.bit()):(reply&~s.bit()),delivered&~s.bit());
    }
    public RoadBook giveTo(Stop reader){
        var origin=reader.before();
        return pending(origin)?new RoadBook(taken,reply,delivered|origin.bit()):this;
    }

    private static long today(ServerPlayer player){
        return Math.floorDiv(player.level().getServer().overworld().getOverworldClockTime(),24000);
    }

    public static boolean ready(ServerPlayer p,int c){
        return of(p).complete(c) && today(p)>p.getAttachedOrElse(Data.DAYS,Map.of())
            .getOrDefault(at(c,0).role,Long.MIN_VALUE);
    }
    static boolean provision(ServerPlayer p,int c){
        if(!ready(p,c))return false;
        var next=new HashMap<>(p.getAttachedOrElse(Data.DAYS,Map.of()));
        next.put(at(c,0).role,today(p));
        p.setAttached(Data.DAYS,Map.copyOf(next));
        return true;
    }
}
