package dev.wildercord.familiar;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static java.lang.Math.*;

/** Lantern tooltips still use Bonds. A private journal stays with the
 * keeper across death, travel and each new body. It is never synced. */
final class WispVisits {
    private WispVisits(){}
    record Page(UUID id,LifeHistory history,long away){
        static final Codec<Page> CODEC=RecordCodecBuilder.create(i->i.group(
                UUIDUtil.CODEC.fieldOf("bond").forGetter(Page::id),
                LifeHistory.CODEC.fieldOf("days").forGetter(Page::history),
                Codec.LONG.optionalFieldOf("home",-1L).forGetter(Page::away)
        ).apply(i,Page::new));
        boolean missed(long now){return away>=0 && now-away>=2400;}
    }
    record Book(List<Page> pages){
        static final Book EMPTY=new Book(List.of());
        static final Codec<Book> CODEC=Page.CODEC.listOf(0,WispRules.MAX_BONDS).xmap(Book::new,Book::pages);
        Book{pages=List.copyOf(pages);}
        Page find(UUID id){
            for(Page page:pages)if(page.id.equals(id))return page;
            return null;
        }
        Book save(UUID owner,Bonds bonds,Page next){
            var known=bonds.bonds().stream().limit(WispRules.MAX_BONDS)
                    .map(b->identity(owner,b.id())).toList();
            if(!known.contains(next.id))return this;
            var out=new ArrayList<Page>();
            out.add(next);
            for(var p:pages)if(!p.id.equals(next.id) && known.contains(p.id) && out.size()<WispRules.MAX_BONDS)
                out.add(p);
            return new Book(out);
        }
    }
    private static final class Private {
        static final AttachmentType<Book> NOTES=AttachmentRegistry.create(
                Wildercord.id("wisp_journals"),b->b.persistent(Book.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Private.init();}
    static UUID identity(UUID owner,String id){
        if(id.length()==36)try{
            UUID value=UUID.fromString(id);
            if(!value.equals(LifeHistory.NONE) && value.toString().equalsIgnoreCase(id))return value;
        }catch(IllegalArgumentException ignored){}
        // Preserve an old non-UUID lantern key without allowing its
        // fallback to alias another keeper's bond of the same name.
        return UUID.nameUUIDFromBytes(("wildercord:wisp/"+owner+"/"+id).getBytes(StandardCharsets.UTF_8));
    }
    static Book book(ServerPlayer owner){return owner.getAttachedOrElse(Private.NOTES,Book.EMPTY);}
    static void write(ServerPlayer owner,Wisp wisp,LifeHistory history,long away){
        if(!Familiars.current(owner,wisp))return;
        var old=book(owner);
        var next=old.save(owner.getUUID(),Familiars.get(owner),new Page(wisp.individual(),history,away));
        if(!next.equals(old))owner.setAttached(Private.NOTES,next);
    }
    static void arrive(ServerPlayer owner,Wisp wisp){
        if(!Familiars.current(owner,wisp))return;
        var prior=book(owner).find(wisp.individual());
        if(prior==null){
            // Wild offerings can predate the bond. Only the actual wisp
            // can bring its own earlier encounters to the new journal.
            var memory=wisp.story();
            if(memory.equals(LifeHistory.EMPTY))memory=Life.embedded(wisp);
            wisp.restore(memory);
            if(!memory.equals(LifeHistory.EMPTY))write(owner,wisp,memory,-1);
            return;
        }
        wisp.restore(prior.history);
        if(prior.away<0)return;
        if(!prior.missed(owner.level().getGameTime()) || !Life.remember(wisp,owner,RETURN,"lantern_reopened"))
            write(owner,wisp,prior.history,-1);
    }
    static void leave(ServerPlayer owner,Wisp wisp){
        write(owner,wisp,wisp.story(),owner.level().getGameTime());
    }
    static void bonded(ServerPlayer owner,Wisp wisp){
        arrive(owner,wisp);
        Life.remember(wisp,owner,SHARED,"first_light");
        Life.remember(owner,wisp,SHARED,"first_light");
    }
    static void lesson(ServerPlayer owner,Wisp wisp,String key,boolean emergency){
        if(!Familiars.current(owner,wisp))return;
        long now=owner.level().getGameTime();
        for(var lesson:wisp.story().memories())
            if(lesson.what()==TRAINED && lesson.other().equals(owner.getUUID()) && lesson.subject().equals(key)
                    && now-lesson.when()<12000)return;
        Life.remember(wisp,owner,TRAINED,key);
        if(emergency)Life.remember(owner,wisp,SHARED,key);
    }

    record Flight(double side,double depth,double pace,double rise,double shift,double phase,double guard){
        Vec3 offset(long tick,boolean injured,boolean quiet){
            double wave=tick*pace+phase;
            double range=injured?1-guard:1;
            double motion=quiet?.36:injured?.52:1;
            return new Vec3(side*range+shift*cos(wave*.54)*motion,
                    .115+motion*rise*sin(wave)-(injured?.15:0),
                    depth*range+motion*.11*sin(wave*.54));
        }
    }
    static Flight flight(UUID id,LifeHistory story,UUID owner){
        var nature=story.nature();
        var tie=story.toward(id,owner,0);
        var play=nature.value(id,PLAYFULNESS);
        var curiosity=nature.value(id,CURIOSITY);
        var cautious=nature.value(id,CAUTION);
        var loyalty=nature.value(id,LOYALTY);
        var discipline=nature.value(id,DISCIPLINE);
        int sign=(Temperament.seed(id)&1)==0?1:-1;
        double close=clamp((tie.affection()+tie.trust()-tie.fear())*.004,-.09,.19);
        double phase=floorMod(Temperament.seed(id),997)*2*PI/997;
        return new Flight(sign*(.77+.0023*cautious-close),.54-.003*curiosity,
                .066+.00087*play-.00017*discipline,.065+.00134*play-.00027*discipline,.045+.001*curiosity,phase,
                clamp(.04+loyalty*.0019+close*.24,.04,.23));
    }
}
