package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** The journal binds actual encounters, in order, to the plants on the
 * left. Only the owner gets the names and the wayfinding butterfly.
 * A page is a snapshot. Actions always read the live server record. */
public final class Herbarium {
    private Herbarium(){}
    public static final int ATLAS=256, DAWN=512;
    public record Leaf(long seeds,int flags,int chosen,int pin,List<String> names,List<Integer> people)
            implements CustomPacketPayload {
        public static final Type<Leaf> TYPE=new Type<>(Wildercord.id("garden_book"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Leaf> CODEC=StreamCodec.composite(
            ByteBufCodecs.LONG,Leaf::seeds,ByteBufCodecs.VAR_INT,Leaf::flags,
            ByteBufCodecs.VAR_INT,Leaf::chosen,ByteBufCodecs.VAR_INT,Leaf::pin,
            ByteBufCodecs.stringUtf8(64).apply(ByteBufCodecs.list(8)),Leaf::names,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(144)),Leaf::people,Leaf::new);
        @Override public Type<Leaf> type(){return TYPE;}
    }

    private static class Data {
        static final AttachmentType<Integer> PIN=AttachmentRegistry.create(Wildercord.id("garden_pin"),
            b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        PayloadTypeRegistry.clientboundPlay().register(Leaf.TYPE,Leaf.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(server.getTickCount()%20!=0)return;
            for(var p:server.getPlayerList().getPlayers()){
                var bed=pin(p);
                if(bed!=null)guide(p,bed);
            }
        });
    }

    public static SeedBed pin(Player p){return bed(p.getAttachedOrElse(Data.PIN,0));}
    public static SeedBed bed(int id){return id<1 || id>SeedBed.ALL.size()?null:SeedBed.ALL.get(id-1);}
    static List<Integer> met(VisitorBook book){
        var people=new ArrayList<Integer>();
        for(String line:book.notes().reversed()){
            if(!line.startsWith("canal/"))continue;
            int end=line.indexOf('=');
            if(end<7 || end+2!=line.length() || line.charAt(end+1)<'1' || line.charAt(end+1)>'9')continue;
            try{
                int id=Integer.parseInt(line,6,end,10);
                if(Gardener.get(id)!=null && !people.contains(id))people.add(id);
            }catch(NumberFormatException ignored){}
        }
        return List.copyOf(people);
    }
    public static SeedBed near(GardenStreet a,BlockPos home,Vec3 at){
        SeedBed nearest=a.bed(0);
        double d=Double.MAX_VALUE;
        for(int i=0;i<a.length();i++){
            var f=a.bed(i);
            double r=f.at(home,0,1,0).distToCenterSqr(at);
            if(r<d){nearest=f;d=r;}
        }
        return nearest;
    }
    static GardenStreet first(BlockPos home,Vec3 at,SeedBed marked,long seeds,int roads,int worn){
        if(marked!=null)return marked.street();
        if(home!=null){
            double d=68*68;
            GardenStreet found=null;
            for(var f:SeedBed.ALL){
                double r=f.at(home,0,1,0).distToCenterSqr(at);
                if(r<d){d=r;found=f.street();}
            }
            if(found!=null)return found;
        }
        for(var a:GardenStreet.ALL)if(water(seeds,a))return a;
        for(var a:GardenStreet.ALL){
            int v=state(seeds,a);
            if(v!=0 && !bloom(v) && (!roots(v) || knows(roads,a)))return a;
        }
        var cut=GardenShade.street(worn);
        if(cut!=null)return cut;
        for(var a:GardenStreet.ALL)if(!bloom(state(seeds,a)))return a;
        return GardenStreet.LILAC;
    }
    private static BlockPos home(ServerPlayer p){
        var h=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        return h==null?null:new BlockPos(h.originX(),h.baseY(),h.originZ());
    }
    static int open(ServerPlayer p){
        if(!ServerPlayNetworking.canSend(p,Leaf.TYPE))return SeedBook.guide(p);
        long seeds=page(p);
        int flags=roads(p);
        if(SeventhPane.visited(p) && SeventhPane.stage(SeventhPane.ink(p))==4)flags|=ATLAS;
        if(GardenShade.ready(p))flags|=DAWN;
        var f=pin(p);
        var pick=first(home(p),p.position(),f,seeds,flags,GardenShade.stem(p));
        ServerPlayNetworking.send(p,new Leaf(seeds,flags,pick.ordinal(),f==null?0:f.id()+1,
            SeventhPane.names(p),met(FolkTalk.book(p))));
        return 1;
    }

    public static BlockPos target(SeedBed f,BlockPos home,long seeds){
        var a=f.street();
        int v=state(seeds,a);
        if(v==0)return f.at(home,SeedBed.POT,1,3);
        return !roots(v) && !water(seeds,a)?f.well(home):f.pot(home).above();
    }
    static int trace(ServerPlayer p,GardenStreet a){
        var h=home(p);
        if(h==null){
            say(p,a.name+" is "+a.place+" in Oathhold. Open your book there for a guide.");return 0;
        }
        var f=near(a,h,p.position());
        p.setAttached(Data.PIN,f.id()+1);
        var r=GardenPair.lives(f);
        say(p,"Follow the butterfly to "+r.keeper()+" and "+r.carrier()+".   ·   /adventurer garden clear");
        return 1;
    }
    static int clear(ServerPlayer p){
        p.removeAttached(Data.PIN);
        say(p,"The butterfly settles back on the page.");
        return 1;
    }
    static void finish(ServerPlayer p,GardenStreet a){
        var f=pin(p);
        if(f!=null && f.street()==a)p.removeAttached(Data.PIN);
    }
    static void guide(ServerPlayer p,SeedBed f){
        var play=Playbill.watching(p);
        if(play==null || p.isSpectator() || !p.isAlive()){
            p.removeAttached(Data.PIN);return;
        }
        long seeds=page(p);
        var to=target(f,play.origin(),seeds);
        var a=f.street();
        int k=state(seeds,a);
        double dx=to.getX()+.5-p.getX(),dz=to.getZ()+.5-p.getZ();
        long r=round(hypot(dx,dz));
        if(r<5 && abs(p.getY()-to.getY())<4){
            if(roots(k))finish(p,a);
            var name=GardenPair.lives(f);
            String clue=k==0?"Ask "+name.keeper()+" or "+name.carrier()+" for seeds.":hint(seeds,a,roads(p));
            p.sendOverlayMessage(Component.literal(clue));
            return;
        }
        var direction=dev.wildercord.spell.WayfarerRules.COMPASS[floorMod(round(atan2(dx,-dz)*4/PI),8)];
        String next=k==0?a.name:water(seeds,a) || roots(k)?"Gold pot":"Tap";
        p.sendOverlayMessage(Component.literal(next+"   ·   "+direction+"   ·   "+r+" blocks"));
    }

    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var wear=literal("wear").executes(c->open(c.getSource().getPlayerOrException()));
        var find=literal("find");
        var school=literal("school");
        for(var a:GardenStreet.ALL){
            wear.then(literal(a.key()).executes(c->GardenShade.wear(c.getSource().getPlayerOrException(),a)));
            find.then(literal(a.key()).executes(c->trace(c.getSource().getPlayerOrException(),a)));
            school.then(literal(a.key()).executes(c->OwlCompass.open(c.getSource().getPlayerOrException(),a.road.bit)));
        }
        return literal("garden").executes(c->open(c.getSource().getPlayerOrException()))
            .then(wear).then(find).then(school)
            .then(literal("clear").executes(c->clear(c.getSource().getPlayerOrException())))
            .then(literal("list").executes(c->SeedBook.guide(c.getSource().getPlayerOrException())))
            .then(literal("shade").executes(c->GardenShade.shade(c.getSource().getPlayerOrException())))
            .then(literal("hide").executes(c->GardenShade.hide(c.getSource().getPlayerOrException())));
    }
}
