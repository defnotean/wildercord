package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.trials.CoopTrialContent;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RelicBook.*;

/** A personal request to a trial treasury. The vault retains all
 * admission, reward delivery and duplicate handling responsibilities. */
public final class RelicPress {
    private RelicPress(){}
    private static final class Data {
        static final AttachmentType<RelicBook> RECORD=AttachmentRegistry.create(
            Wildercord.id("high_water_returns"),b->b.persistent(RelicBook.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        RelicField.init();
    }
    static boolean earned(ServerPlayer p,Family part){
        if(!RoadCompany.visitor(p))return false;
        long proof=Postbag.record(p);
        return switch(part){
            case HANA->Keepsake.GAUNTLET.earned(proof) && Quilt.read(p).done(Keepsake.GAUNTLET);
            case NIKO->Keepsake.MASK.earned(proof) && Quilt.read(p).done(Keepsake.MASK);
            case MARA->Keepsake.SHIELD.earned(proof) && Quilt.read(p).done(Keepsake.SHIELD);
        };
    }
    static RelicBook read(ServerPlayer p){return p.getAttachedOrElse(Data.RECORD,RelicBook.EMPTY);}
    static @Nullable Story story(ServerPlayer p,Family part){
        var story=read(p).forFamily(part);
        return story!=null && story.owner().equals(p.getUUID())?story:null;
    }
    static boolean save(ServerPlayer p,@Nullable Story prior,Story next){
        if(!next.owner().equals(p.getUUID()) || !earned(p,next.family()))return false;
        var book=read(p);
        var after=book.replace(prior,next);
        if(after==book)return false;
        p.setAttached(Data.RECORD,after);
        return true;
    }
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static long day(ServerPlayer p){return RoadTale.day(p);}
    static Component text(String key,Object...args){return RoadCompany.text("relic."+key,args);}
    static Component words(Family part,String key,Object...args){return text(part.id()+"."+key,args);}
    static Component where(BlockPos at){return text("spot",at.getX(),at.getY(),at.getZ());}
    static Choice ask(String key,int to){return new Choice(text(key),to);}
    static Choice ask(Family part,String key,int to){return new Choice(words(part,key),to);}
    static void share(Mob m,ServerPlayer p,LifeHistory.Event event,Family part,String subject){
        Life.remember(m,p,event,"relic."+part.id()+"."+subject);
        Life.remember(p,m,event,"relic."+part.id()+"."+subject);
        m.getLookControl().setLookAt(p,28,24);
    }
    static Item relic(Family part,Relic type){
        boolean first=type==Relic.WEAPON;
        return switch(part){
            case HANA->first?CoopTrialContent.CRUCIBLE_MAUL:CoopTrialContent.FORGEHEART_CENSER;
            case NIKO->first?CoopTrialContent.ECLIPSE_TWINBLADE:CoopTrialContent.ASTROLABE_DIAL;
            case MARA->first?CoopTrialContent.SOVEREIGN_HALBERD:CoopTrialContent.LEYLINE_BELL_CHARM;
        };
    }
    static Component label(Family part,Relic type){return relic(part,type).getDefaultInstance().getHoverName();}

    /** Only after TrialTreasuryBlockEntity has accepted and recorded
     * this specific player. Always return exactly one stack to its sole
     * delivery point, even if the requested relic was already rolled. */
    public static ItemStack award(ServerPlayer p,String kind,BlockPos at,long opening,boolean apex,ItemStack rolled){
        var part=Family.trial(kind);
        if(part==null || rolled.getCount()!=1 || !rolled.getComponentsPatch().isEmpty())return rolled;
        var s=story(p,part);
        if(s==null || s.order().isEmpty() || !earned(p,part)
                || !rolled.is(relic(part,Relic.WEAPON)) && !rolled.is(relic(part,Relic.TOOL)))return rolled;
        var next=s.claim(p.getUUID(),kind,at,opening,apex);
        var item=relic(part,s.order().orElseThrow());
        var result=rolled.is(item)?rolled:new ItemStack(item);
        if(!save(p,s,next))return rolled;
        p.sendSystemMessage(words(part,apex?"apex":"issued",result.getHoverName()));
        return result;
    }

    static Component field(Story s){return words(s.family(),s.reverse()?"turn.b":"turn.a");}
    static Component task(Story s){
        return switch(s.stage()){
            case INVITED->words(s.family(),"seek",RoadCraft.forHand(s.family().job()).bill());
            case FIELD->field(s);
            case REPORT->text("return.shop",s.shop().maker(),where(s.shop().at()));
            case HOME->words(s.family(),"home",where(s.bed()));
            case READY->text("available");
            case ORDERED->text("ordered",label(s.family(),s.order().orElseThrow()));
            case RETURN->words(s.family(),"after",label(s.family(),s.last().orElseThrow().relic()));
        };
    }
    static boolean proof(ServerPlayer p,Story s){
        var job=s.family().job();
        return s.lesson().isPresent() && RoadCraft.forHand(job).recognizes(p.getInventory(),job,
            s.shop().maker(),s.shop().student());
    }
    static void made(Mob worker,ServerPlayer p,RoadTrip trip){
        var part=Family.hand(RoadHand.look(worker));
        if(part==null || trip.leg()!=RoadTrip.Leg.MAKING || trip.activity()!=RoadTrip.Activity.BENCH
            || !trip.guest().equals(p.getUUID()) || !RoadCompany.near(p,worker))return;
        var s=story(p,part);
        if(s==null)return;
        var after=s.made(Life.identity(worker),trip.feature(),trip.started(),p.getGameProfile().name());
        if(!save(p,s,after))return;
        p.sendSystemMessage(text("pack",RoadCraft.forHand(part.job()).output().getDefaultInstance().getHoverName()));
        p.sendSystemMessage(field(after));
    }
    static Component news(Mob m,ServerPlayer p,Story s,int who){
        var after=s.tell(Life.identity(m),who);
        if(!save(p,s,after))return text("changed");
        var claim=after.last().orElseThrow();
        share(m,p,CONFIDENCE,s.family(),(who==HOST?"bed.":"shop.")+RoadTrip.id(claim.relic()));
        return words(s.family(),(who==HOST?"answer.":"teacher.")+RoadTrip.id(claim.relic()),
            where(claim.vault()),s.count());
    }

    public static Page bedside(OathholdCitizen m,ServerPlayer p,int route,Page original){
        var part=Family.forGift(m.ward().story().gift());
        if(part==null || !earned(p,part) || !RoadCompany.near(p,m) || !Knock.peaceful(p) || !Knock.peaceful(m))return original;
        var s=story(p,part);
        if(s!=null && !s.same(p.getUUID(),Life.identity(m),m.workplace()))return original;
        if(route==0 || route==2 || route==3){
            var options=new ArrayList<>(original.menu());
            if(options.size()<6)options.add(ask(part,s==null?"open":"again",RelicWindow.OPEN));
            return new Page(original.words(),options,original.remember());
        }
        return route>=RelicWindow.OPEN?new RelicWindow(m,p,part).page(route,s):original;
    }
}
