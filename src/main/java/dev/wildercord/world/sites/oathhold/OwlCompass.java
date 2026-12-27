package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import dev.wildercord.lore.Postbag;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.*;

/** A direction chosen from an offered page. No location, proof or
 * school name is accepted from a client. Pins can be folded up without
 * losing the names and letters the traveller has actually collected. */
public final class OwlCompass {
    private OwlCompass(){}
    public record Spread(long offer,int ink,long gifts,int selection,List<String> witnesses,int mark) implements CustomPacketPayload {
        public static final Type<Spread> TYPE=new Type<>(Wildercord.id("owl_atlas"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Spread> CODEC=StreamCodec.composite(
            ByteBufCodecs.LONG,Spread::offer,ByteBufCodecs.VAR_INT,Spread::ink,ByteBufCodecs.LONG,Spread::gifts,
            ByteBufCodecs.VAR_INT,Spread::selection,ByteBufCodecs.stringUtf8(64).apply(ByteBufCodecs.list(8)),Spread::witnesses,
            ByteBufCodecs.VAR_INT,Spread::mark,Spread::new);
        @Override public Type<Spread> type(){return TYPE;}
        public int ready(){return ink&ALL|GlassRoad.proof(gifts);}
    }
    public record Trace(long offer,int road) implements CustomPacketPayload {
        public static final Type<Trace> TYPE=new Type<>(Wildercord.id("owl_trace"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Trace> CODEC=StreamCodec.composite(
            ByteBufCodecs.LONG,Trace::offer,ByteBufCodecs.VAR_INT,Trace::road,Trace::new);
        @Override public Type<Trace> type(){return TYPE;}
    }

    record Leaf(long nonce,long closes){}
    record Paper(GlassRoad road,BlockPos destination){}
    private static final class Data {
        private static final AttachmentType<Leaf> OFFER=AttachmentRegistry.create(Wildercord.id("offered_glass"),b->{});
        private static final AttachmentType<Paper> MARK=AttachmentRegistry.create(Wildercord.id("marked_school"),b->{});
        private static final AttachmentType<OwlFlight> FLIGHT=AttachmentRegistry.create(Wildercord.id("owl_search"),b->{});
        private static final AttachmentType<Long> USED=AttachmentRegistry.create(Wildercord.id("owl_rest"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        private static final AttachmentType<Map<String,BlockPos>> CITIES=AttachmentRegistry.create(Wildercord.id("owl_courts"),
            b->b.persistent(Codec.unboundedMap(Codec.STRING,BlockPos.CODEC)).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        PayloadTypeRegistry.clientboundPlay().register(Spread.TYPE,Spread.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Trace.TYPE,Trace.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Trace.TYPE,(msg,ctx)->answer(ctx.player(),msg));
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var players=server.getPlayerList().getPlayers();
            boolean worked=false;
            for(int j=0;j<players.size();j++){
                var p=players.get(Math.floorMod(j+server.getTickCount(),players.size()));
                var trip=p.getAttached(Data.FLIGHT);
                if(trip!=null && !worked){search(p,trip);worked=true;}
                if((server.getTickCount()+p.getId())%20==0)point(p);
            }
        });
    }

    static int open(ServerPlayer p,int lit){
        if(!visited(p) || stage(ink(p))!=4 || !valid(p)){
            say(p,"Press your glass and visit the owl's map in Oathhold first. /adventurer glass");return 0;
        }
        int bits=ink(p),pin=pin(p);
        int focus=lit!=0?Integer.numberOfTrailingZeros(lit):pin>=0?pin:Integer.numberOfTrailingZeros(~lamps(bits)&ALL)%8;
        long id=p.getRandom().nextLong();
        p.setAttached(Data.OFFER,new Leaf(id,p.level().getGameTime()+2400));
        ServerPlayNetworking.send(p,new Spread(id,bits,Postbag.record(p),focus,names(p),pin));
        return 1;
    }
    public static int pin(ServerPlayer p){
        var paper=p.getAttached(Data.MARK);
        return paper==null?-1:paper.road.slot;
    }
    public static boolean searching(ServerPlayer p){return p.getAttached(Data.FLIGHT)!=null;}
    public static BlockPos target(ServerPlayer p){
        var paper=p.getAttached(Data.MARK);
        return paper==null?null:paper.destination;
    }
    static int clear(ServerPlayer p){
        p.removeAttached(Data.MARK);p.removeAttached(Data.FLIGHT);p.removeAttached(Data.OFFER);
        p.sendOverlayMessage(Component.literal("Atlas folded."));return 1;
    }
    static boolean validChoice(Leaf leaf,Trace msg,long now){
        return leaf!=null && leaf.nonce==msg.offer && leaf.closes>=now && msg.road>=-1 && msg.road<GlassRoad.ROUTES.size();
    }
    static void answer(ServerPlayer p,Trace msg){
        long now=p.level().getGameTime();
        if(!validChoice(p.getAttached(Data.OFFER),msg,now) || !visited(p) || !valid(p) || stage(ink(p))!=4)return;
        p.removeAttached(Data.OFFER);
        if(msg.road<0){clear(p);return;}
        var road=GlassRoad.ROUTES.get(msg.road);
        var known=p.getAttachedOrElse(Data.CITIES,Map.of()).get(road.name());
        if(known!=null && p.level().getWorldBorder().isWithinBounds(known) && distance(p.blockPosition(),known)<6800){
            p.removeAttached(Data.FLIGHT);
            pin(p,road,known);
            return;
        }
        if(searching(p)){say(p,"The owl is still searching. /adventurer glass clear cancels the flight.");return;}
        long since=now-p.getAttachedOrElse(Data.USED,-300L);
        if(since>=0 && since<160){
            say(p,"The owl needs "+((179-since)/20)+" more seconds to rest.");return;
        }
        var flight=OwlFlight.search(p.level(),p.blockPosition(),road);
        p.setAttached(Data.USED,now);
        if(flight==null || flight.finished()){
            missing(p,road);return;
        }
        p.setAttached(Data.FLIGHT,flight);
        p.removeAttached(Data.MARK);
        say(p,"Scanning the roads to "+road.title+". The owl will call when she finds a court.");
    }
    private static void missing(ServerPlayer p,GlassRoad r){
        say(p,"No "+r.title+" in sight. Try again farther out, or earn a keepsake from this page.");
    }
    private static double distance(BlockPos a,BlockPos b){
        return Math.hypot(a.getX()-b.getX(),a.getZ()-b.getZ());
    }
    private static void search(ServerPlayer p,OwlFlight trip){
        if(!valid(p)){p.removeAttached(Data.FLIGHT);return;}
        var hit=trip.next(p.level());
        if(hit!=null){
            p.removeAttached(Data.FLIGHT);
            var book=new HashMap<>(p.getAttachedOrElse(Data.CITIES,Map.of()));
            book.put(trip.road.name(),hit);
            p.setAttached(Data.CITIES,Map.copyOf(book));
            pin(p,trip.road,hit);
        }else if(trip.finished()){
            p.removeAttached(Data.FLIGHT);
            missing(p,trip.road);
        }else if(p.tickCount%20==0)p.sendOverlayMessage(Component.literal("Reading the roads   ·   "+trip.road.title+"   ·   "+trip.percent()+"%"));
    }
    private static void pin(ServerPlayer p,GlassRoad road,BlockPos at){
        p.setAttached(Data.MARK,new Paper(road,at));
        say(p,road.title+"   ·   "+at.getX()+", "+at.getZ()+". Ask a resident disciple about the school. Fold with /adventurer glass clear.");
        point(p);
    }
    private static void point(ServerPlayer p){
        var mark=p.getAttached(Data.MARK);
        if(mark==null || p.level().dimension()!=Level.OVERWORLD || GlassHome.travelling(p) || LetterRun.flying(p)
                || p.isSpectator() || !p.isAlive() || p.isPassenger())return;
        p.sendOverlayMessage(Component.literal(mark.road.title+"   ·   "+OwlFlight.bearing(p.blockPosition(),mark.destination)));
    }
    static void heard(ServerPlayer p,GlassRoad r){
        if(pin(p)==r.slot)p.removeAttached(Data.MARK);
        var f=p.getAttached(Data.FLIGHT);
        if(f!=null && f.road==r)p.removeAttached(Data.FLIGHT);
    }
}
