package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Fx;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.ocean.OceanItems;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** Esra and the keeper tell one another as much as their guest agrees
 * to pass on. The actual observation and reserve belong to the guest. */
public final class EsraSignal {
    private EsraSignal(){}
    private static final class Data {
        static final AttachmentType<EsraLog> LOG=AttachmentRegistry.create(
            Wildercord.id("third_wave"),b->b.persistent(EsraLog.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        EsraScope.init();
    }
    static boolean earned(ServerPlayer p){
        return p.level().dimension()==Level.OVERWORLD && RoadCompany.visitor(p)
            && Keepsake.HORN.earned(Postbag.record(p)) && Quilt.read(p).done(Keepsake.HORN);
    }
    static @Nullable EsraLog log(ServerPlayer p){return p.getAttached(Data.LOG);}
    static long day(ServerPlayer p){return RoadTale.day(p);}
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static Component words(String key,Object...args){return RoadCompany.text("esra."+key,args);}
    static Choice option(String key,int to){return new Choice(words(key),to);}
    static String keeper(EsraLog book){return RoadHand.LIGHTKEEPER.name(book.watch().host());}
    static void save(ServerPlayer p,EsraLog book){p.setAttached(Data.LOG,book);}
    static void recall(Mob actor,ServerPlayer p,LifeHistory.Event event,String topic){
        Life.remember(actor,p,event,"esra."+topic);
        Life.remember(p,actor,event,"esra."+topic);
        actor.getLookControl().setLookAt(p,32,26);
    }
    static Component location(EsraLog book){
        return switch(book.step()){
            case ASK->words("walk");
            case LIGHT->words("find",book.watch().lamp().getX(),book.watch().lamp().getY(),book.watch().lamp().getZ());
            case WATCH->words("shore."+book.call().id());
            case DIVE->words("under",book.mark().water().getX(),book.mark().water().getZ());
            case RISE->words("rise",book.mark().water().getX(),book.mark().water().getZ());
            case RETURN->words("ashore",keeper(book));
            case HOME->words("homeward");
            case TOLD->words("bring");
            case KNOWN->words(book.full()?"ready."+book.call().id():"spent");
        };
    }

    static Component hear(ServerPlayer p,Mob target,EsraLog book,int who){
        if(!book.equals(log(p)) || !book.learned() || book.last().isEmpty())return words("changed");
        var last=book.last().orElseThrow();
        if(book.hears(who))return words(who==ESRA?"remembers":"heard",last.at().getX(),last.at().getZ());
        save(p,book.share(who));
        String mode=last.listeners()>0?"help":book.call()==Call.THREE?"alone":"quiet";
        recall(target,p,CONFIDENCE,"told."+mode);
        return words((who==ESRA?"esra.":"keeper.")+mode,last.at().getX(),last.at().getZ(),last.listeners());
    }

    private static int stock(ServerPlayer p,Item item){
        for(int i=0;i<36;i++){
            var s=p.getInventory().getItem(i);
            if(s.is(item) && s.getComponentsPatch().isEmpty())return i;
        }
        return -1;
    }
    static Component fit(ServerPlayer p,Mob actor,EsraLog before,int who,boolean first){
        if(!before.equals(log(p)) || !earned(p) || RoadCompany.booked(p))return words("changed");
        if(who==ESRA){
            if(!(actor instanceof OathholdCitizen patient) || !before.near(patient.workplace()))return words("changed");
        }else if(who!=KEEPER || first || before.house().isEmpty() || !before.watch().host().equals(Life.identity(actor)))
            return words("changed");
        var next=first?before.mount(before.cot(),day(p),now(p)):before.fill(who,day(p),now(p));
        if(next==before)return words("early");
        var fee=first?OceanItems.ABYSSAL_PEARL:Items.COPPER_INGOT;
        int from=stock(p,fee);
        if(from<0)return words(first?"pearl":"copper");
        save(p,next);
        p.getInventory().removeItem(from,1);
        p.inventoryMenu.broadcastChanges();
        recall(actor,p,first?TRAINED:HELP,first?next.call().id():"refill");
        Fx.sound(p.level(),actor.position(),SoundEvents.AMETHYST_BLOCK_RESONATE,.43F,first?1.17F:.88F);
        p.sendSystemMessage(location(next));
        return words(first?"mount."+next.call().id():who==ESRA?"mended":"renewed");
    }

    public static Page bedside(OathholdCitizen actor,ServerPlayer p,int route,Page original){
        if(!earned(p) || !RoadCompany.near(p,actor) || !Knock.peaceful(actor) || !Knock.peaceful(p))return original;
        var note=log(p);
        if(note!=null && !note.near(actor.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var menu=new ArrayList<>(original.menu());
            if(menu.size()<6)menu.add(option(note==null?"ask":"star",EsraWindow.OPEN));
            return new Page(original.words(),menu,original.remember());
        }
        return route>=EsraWindow.OPEN?new EsraWindow(actor,p).page(route,note):original;
    }
}
