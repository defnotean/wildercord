package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.FirstLaugh;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.PaperLaunch;
import dev.wildercord.world.sites.oathhold.RunningSilk;
import dev.wildercord.world.sites.oathhold.SeaConch;
import dev.wildercord.world.sites.oathhold.SealedStory;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadLetter.Moment;
import static dev.wildercord.folk.RoadLetter.Step;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.folk.RoadTale.Turn;

/** Postmarks belong to the guest. The member of staff carrying a sealed
 * envelope learns nothing about its contents, even when two players use
 * the same courier. A postmark never awards a Register bit or quest prize. */
final class RoadReplies {
    private RoadReplies(){}
    private static final class Data {
        static final AttachmentType<RoadLetter.Bag> PAGES=AttachmentRegistry.create(
            Wildercord.id("letters_from_the_road"),b->b.persistent(RoadLetter.Bag.CODEC).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();}
    static RoadLetter.Bag bag(ServerPlayer p){return p.getAttachedOrElse(Data.PAGES,RoadLetter.Bag.EMPTY);}
    static long today(ServerPlayer p){return Math.floorDiv(p.level().getOverworldClockTime(),24000);}
    static long now(ServerPlayer p){return p.level().getGameTime();}
    static Component word(String key,Object... args){return text("reply."+key,args);}
    static Component chapter(RoadLetter letter,String section){
        return word(letter.story().key+"."+section+(letter.other()?".b":".a"));
    }
    static Component detail(RoadLetter draft){
        var memory=draft.memory().orElseThrow();
        return word("moment."+id(memory.event()));
    }

    private static void save(Mob m,ServerPlayer p,RoadLetter.Bag revised){
        if(revised.pages().isEmpty())p.removeAttached(Data.PAGES);
        else p.setAttached(Data.PAGES,revised);
        if(RoadHand.look(m)!=null)changed(m);else WayLife.change(m);
    }

    static boolean freeToTalk(Mob m,ServerPlayer p){
        if(!near(p,m) || !free(m) || !Knock.peaceful(p) || !Knock.peaceful(m)
                || !Knock.free(p,m) || trip(m)!=null || RoadCall.wary(m,p))return false;
        var hand=RoadHand.look(m);
        if(hand!=null){
            var date=RoadCall.check(m,hand,p);
            return !RoadCall.unresolved(m,p) && (date==null || date.guest().equals(p.getUUID())
                    || !date.ready(p.level().getOverworldClockTime()));
        }
        return WayRole.of(m)!=null && !WayHall.involved(m);
    }

    static boolean friend(Mob m,ServerPlayer p){
        var role=RoadHand.look(m);
        return role!=null && RoadCall.memory(m,p,role)!=null;
    }
    static boolean own(RoadLetter letter,Mob m){
        return letter.belongs(Life.identity(m),RoadHand.look(m));
    }
    static boolean mayShow(Mob m,ServerPlayer p){
        if(!visitor(p))return false;
        var bag=bag(p);
        if(bag.pages().isEmpty() && LampBook.number(LanternRegister.letters(p))==0)return false;
        for(var draft:bag.pages()){
            if(draft.open() || draft.step()==Step.POSTED || own(draft,m))return true;
        }
        if(!friend(m,p))return false;
        for(var story:LanternStory.ALL)if(bag.find(story)==null && SealedStory.read(p,story)!=null)return true;
        return false;
    }

    static String begin(Mob m,ServerPlayer p,LanternStory story,boolean keep){
        if(!freeToTalk(m,p) || !friend(m,p))return "busy";
        var old=bag(p);
        if(old.active()!=null || old.find(story)!=null)return "changed";
        var source=SealedStory.read(p,story);
        if(source==null)return "closed";
        var draft=RoadLetter.begin(source,Life.identity(m),RoadHand.look(m),dimension(p.level()),
                m.blockPosition(),now(p),keep);
        var updated=old.revise(null,draft);
        if(old==updated)return "changed";
        save(m,p,updated);
        String key="reply."+story.key+".heard";
        // Cancelling and reopening a draft is not a source of new trust.
        if(Life.history(m).memories().stream().noneMatch(f->f.other().equals(Life.identity(p))
                && f.what()==CONFIDENCE && f.subject().equals(key)))Life.remember(m,p,CONFIDENCE,key);
        return "agreed";
    }

    /** Prefer an available real shore for a launch, or a clear patch of
     * sky for the kite. No special destination is fabricated. */
    static @Nullable Place wish(Mob friend,ServerPlayer p,Activity activity){
        if(activity!=Activity.WALK)return null;
        var draft=bag(p).active();
        if(draft==null || draft.step()!=Step.PLANNED || !own(draft,friend))return null;
        return switch(draft.story()){
            case KITE -> Place.SKY;
            case OARS -> Place.RIVER;
            default -> null;
        };
    }

    private static @Nullable RoadLetter pending(Mob m,ServerPlayer p,RoadTrip a){
        var draft=bag(p).active();
        if(draft==null || draft.step()!=Step.PLANNED || !own(draft,m) || !a.guest().equals(p.getUUID())
                || !draft.job().id.equals(a.job()) || !draft.dimension().equals(a.world())
                || a.started()<draft.began() || p.level()!=m.level() || !visitor(p)
                || !m.isAlive() || m.distanceToSqr(p)>64 || !m.hasLineOfSight(p))return null;
        return draft;
    }

    private static void witness(Mob m,ServerPlayer p,RoadTrip a,RoadLetter draft,Moment moment){
        if(!draft.matches(SealedStory.read(p,draft.story())))return;
        var next=draft.witness(Life.identity(m),RoadHand.look(m),moment,m.blockPosition(),a.started(),now(p));
        var old=bag(p);
        var revised=old.revise(draft,next);
        if(revised==old)return;
        save(m,p,revised);
        String line="reply."+draft.story().key+"."+id(moment);
        Life.remember(m,p,CONFIDENCE,line);
        Life.remember(p,m,CONFIDENCE,line);
        m.getLookControl().setLookAt(p,34,18);
        // A quiet walk stays quiet, including for other listeners.
        if(!a.quiet() && !FolkTalk.inConversation(p))
            p.sendOverlayMessage(word("noticed",name(m,draft.job())));
    }

    /** Only a person already at the stop can see the visitor launch a
     * kite or paddle a swan. A kite flown before arrival cannot count. */
    static void watch(Mob m,ServerPlayer p,RoadTrip a,long tick){
        if(a.leg()!=Leg.HERE || a.activity()!=Activity.WALK || a.trail().isPresent())return;
        var draft=pending(m,p,a);
        if(draft==null)return;
        switch(draft.story()){
            case DAWN -> {
                if(a.quiet() && tick-a.entered()>=45 && settled(m,p,a)
                        && Math.floorMod(p.level().getOverworldClockTime(),24000)<5400)
                    witness(m,p,a,draft,Moment.DAWNLIGHT);
            }
            case KITE -> {
                long flight=FirstLaugh.flight(p);
                long when=Math.abs(flight)-1;
                if(when>=a.entered() && when<=tick && tick-when<11 && m.level().canSeeSky(m.blockPosition().above()))
                    witness(m,p,a,draft,flight<0?Moment.RIVER_CARP:Moment.SUN_CARP);
            }
            case WHALE -> {
                if(tick-a.entered()<18 || !settled(m,p,a))return;
                if(p.isHolding(SeaConch.DEEP))witness(m,p,a,draft,Moment.DEEP_CONCH);
                else if(p.isHolding(SeaConch.HIGH))witness(m,p,a,draft,Moment.SKY_CONCH);
            }
            case OARS -> {
                if(p.getVehicle() instanceof PaperLaunch swan && swan.getFirstPassenger()==p
                        && swan.tickCount<=tick-a.entered()+1 && m.hasLineOfSight(swan))
                    witness(m,p,a,draft,swan.night()?Moment.WATCHLIGHT:Moment.ALL_ABOARD);
            }
            default -> {}
        }
    }

    /** Do not infer work from a button or a recipe preview. This is called
     * after the actual payment and result on the ordinary crafting path. */
    static void made(Mob m,ServerPlayer p,RoadTrip a){
        var draft=pending(m,p,a);
        if(draft==null)return;
        if(a.leg()==Leg.EATING && draft.story()==LanternStory.WEDDING)
            witness(m,p,a,draft,Moment.PICNIC);
        if(a.leg()==Leg.MAKING && draft.story()==LanternStory.GLASS)
            witness(m,p,a,draft,Moment.CRAFT);
    }

    static void outing(Mob m,ServerPlayer p,RoadTrip a,Turn action,@Nullable Mob host){
        var draft=pending(m,p,a);
        if(draft==null || a.trail().isEmpty())return;
        var route=a.trail().get();
        var live=trip(m);
        boolean arrived=live!=null && live.started()==a.started() && live.leg()==Leg.HERE
                && live.trail().filter(r->r.stage()==RoadTrail.Stage.VISIT).isPresent();
        switch(draft.story()){
            case WHEEL -> {
                if(arrived && action==Turn.MET && route.hosted() && host!=null && route.host().filter(host.getUUID()::equals).isPresent())
                    witness(m,p,a,draft,route.stop()==RoadTrail.Stop.INN?Moment.INN:Moment.WAGON);
            }
            case RAIN -> {
                if(action==Turn.SHELTER)witness(m,p,a,draft,Moment.SHELTER);
                else if(arrived && action==Turn.WET && route.wet())witness(m,p,a,draft,Moment.WET_BOOTS);
            }
            case LINE -> {
                if(arrived && (action==Turn.ARRIVED || action==Turn.WET) && route.stop()==RoadTrail.Stop.MARK)
                    witness(m,p,a,draft,Moment.WAYPOINT);
            }
            case SILK -> {
                if(action==Turn.SUPPER && RunningSilk.pet(p)!=0)
                    witness(m,p,a,draft,RunningSilk.pet(p)<0?Moment.MARIGOLD:Moment.RAINCOAT);
            }
            default -> {}
        }
    }

    private static final List<RoadCraft.Part> STAMP=List.of(new RoadCraft.Part(Items.PAPER,1));

    static String finish(Mob m,ServerPlayer p,RoadLetter draft,boolean keep){
        if(!freeToTalk(m,p) || !own(draft,m))return "busy";
        var old=bag(p);
        var after=old.revise(draft,draft.finish(Life.identity(m),keep));
        if(after==old)return "changed";
        save(m,p,after);
        return keep?"ours":"sealed";
    }
    static String withdraw(Mob m,ServerPlayer p,RoadLetter draft){
        if(!freeToTalk(m,p))return "busy";
        var old=bag(p);
        var after=old.revise(draft,null);
        if(after==old)return "changed";
        save(m,p,after);
        return "away";
    }
    static String post(Mob m,ServerPlayer p,RoadLetter draft){
        if(!freeToTalk(m,p))return "busy";
        var old=bag(p);
        var hand=RoadHand.look(m);
        String name=hand==null?WayLife.call(m,WayRole.of(m)):name(m,hand);
        var after=old.revise(draft,draft.post(Life.identity(m),name,now(p),today(p)));
        if(after==old)return "changed";
        if(!RoadCraft.supplies(p.getInventory(),STAMP,true))return "paper";
        save(m,p,after);
        Life.remember(m,p,MET,"reply.maildrop");
        Life.remember(p,Life.identity(m),HELP,"reply.maildrop",null,1);
        return "posted";
    }

    static ItemStack answer(RoadLetter mail){
        var stack=new ItemStack(Items.WRITTEN_BOOK);
        String title="From "+mail.story().writer;
        var letter=chapter(mail,"answer");
        var thought=word("signed",mail.job().name(mail.friend()),detail(mail));
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT,new WrittenBookContent(
            Filterable.passThrough(title),mail.story().writer,0,
            List.of(Filterable.passThrough(letter),Filterable.passThrough(thought)),true));
        return stack;
    }
    static String receive(Mob m,ServerPlayer p,RoadLetter draft){
        if(!freeToTalk(m,p))return "busy";
        var old=bag(p);
        var after=old.revise(draft,draft.receive(Life.identity(m),now(p),today(p)));
        if(after==old)return "changed";
        int slot=p.getInventory().getFreeSlot();
        if(slot<0)return "full";
        var letter=answer(draft);
        // No automatic drop of a personal letter in a public place.
        save(m,p,after);
        p.getInventory().setItem(slot,letter);
        p.getInventory().setChanged();
        return "received";
    }
    static String tellFriend(Mob m,ServerPlayer p,RoadLetter draft){
        if(!freeToTalk(m,p) || !own(draft,m))return "busy";
        var old=bag(p);
        var after=old.revise(draft,draft.tell(Life.identity(m)));
        if(after==old)return "changed";
        save(m,p,after);
        String key="reply."+draft.story().key+".return";
        Life.remember(m,p,RETURN,key);
        Life.remember(p,m,RETURN,key);
        return "told";
    }
}
