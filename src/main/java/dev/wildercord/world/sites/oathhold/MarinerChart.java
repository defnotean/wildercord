package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** One bounded private snapshot when opened. The server accepts a
 * stable route and a printed stop number, never a client coordinate. */
public record MarinerChart(BlockPos home,boolean here,int book,List<Long> pages) implements CustomPacketPayload {
    public static final Type<MarinerChart> TYPE=new Type<>(Wildercord.id("mariner_chart"));
    public static final StreamCodec<RegistryFriendlyByteBuf,MarinerChart> CODEC=StreamCodec.composite(
        BlockPos.STREAM_CODEC,MarinerChart::home,ByteBufCodecs.BOOL,MarinerChart::here,
        ByteBufCodecs.VAR_INT,MarinerChart::book,ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list(MarinerRoute.ALL.size())),
        MarinerChart::pages,MarinerChart::new);
    @Override public Type<MarinerChart> type(){return TYPE;}
    public MarinerChart{pages=List.copyOf(pages);}
    public long ink(MarinerRoute r){return pages.get(r.ordinal());}

    /** Bits 0..15 retain the original lamp book, bits 16..19 select
     * a tray and 20..24 hold stop+1. Zero follows the next action.
     * Bit 25 turns a High Court mark towards a known school. Bit 26
     * is the next tray bit. The first fifteen marks never move. */
    public record Pin(MarinerRoute route,int stop,boolean school){
        public Pin(MarinerRoute route,int stop){this(route,stop,false);}
        public Pin{
            if(route==null || stop< -1 || stop>=route.size || school && (route!=MarinerRoute.COURT || !CourtMap.hearing(stop)))throw new IllegalArgumentException("Invalid chart entry");
        }
        public int push(int bits){return LampBook.mark(bits,-1)|((route.code&15)<<16)|((route.code&16)<<22)|((stop+1)<<20)|(school?1<<25:0);}
        public int index(long page){return stop>=0?stop:route.suggest(page);}
        public MarinerRoute.Stop place(long page){return route.stop(index(page),page);}
        public int bird(){return LampBook.COUNT+route.code;}
        public String command(){return "map "+route.key+(stop<0?"":" "+(stop+1))+(school?" school":"");}
    }
    public static Pin pin(int bits){
        int id=(bits>>>16&15)|(bits>>>22&16);
        if(id==0 || LampBook.focus(bits)>=0)return null;
        var route=MarinerRoute.byCode(id);
        int stop=(bits>>>20&31)-1;
        boolean school=(bits&1<<25)!=0;
        if(route==null || stop>=route.size || school && (route!=MarinerRoute.COURT || !CourtMap.hearing(stop)))return null;
        return new Pin(route,stop,school);
    }

    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var root=literal("map").executes(c->LanternRegister.chart(c.getSource().getPlayerOrException()));
        for(var r:MarinerRoute.ALL){
            var stop=argument("stop",IntegerArgumentType.integer(1,r.size)).executes(c->
                LanternRegister.point(c.getSource().getPlayerOrException(),new Pin(r,IntegerArgumentType.getInteger(c,"stop")-1)));
            if(r==MarinerRoute.COURT)stop.then(literal("school").executes(c->{
                int index=IntegerArgumentType.getInteger(c,"stop")-1;
                return CourtMap.hearing(index)?LanternRegister.point(c.getSource().getPlayerOrException(),new Pin(r,index,true)):0;
            }));
            root.then(literal(r.key)
                .executes(c->LanternRegister.point(c.getSource().getPlayerOrException(),new Pin(r,-1)))
                .then(stop));
        }
        return root;
    }
}
