package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.NineLives.*;

/** A passenger is a player's existing canal companion, not a second tame
 * entity. Outings need no quest. Only a voluntary report to the person
 * under the right line can teach a habit. No change to the supper,
 * sleeping or present rules, no control of another player's items. */
public final class CatErrands {
    private CatErrands(){}
    private static final class Data {
        static final AttachmentType<CatKeeps> BOOK=AttachmentRegistry.create(Wildercord.id("laundry_outings"),
            b->b.persistent(CatKeeps.CODEC).copyOnDeath());
        static final AttachmentType<BasketWatch> EYES=AttachmentRegistry.create(Wildercord.id("kitten_watch"),b->{});
        static final AttachmentType<Long> CUE=AttachmentRegistry.create(Wildercord.id("basket_pose"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_LEVEL_TICK.register(level->{
            for(var p:level.players()){
                if((p.tickCount&3)!=0)continue;
                var a=pet(p);
                if(a==null)continue;
                if(!awake(p,a)){
                    if(p.hasAttached(Data.EYES))reset(p);
                }else observe(p,a,level.getGameTime());
            }
        });
        // Capture intent before vanilla use, but require the subsequent
        // accepted use statistic and a real crop in exactly that square.
        UseBlockCallback.EVENT.register((who,world,hand,hit)->{
            if(!(who instanceof ServerPlayer p))return InteractionResult.PASS;
            var cat=pet(p);
            if(cat!=CatInTheBasket.SORREL && cat!=CatInTheBasket.MARGIN)return InteractionResult.PASS;
            var at=hit.getBlockPos();
            if(!awake(p,cat) || !at.closerToCenterThan(p.position(),6) || !world.hasChunkAt(at))
                return InteractionResult.PASS;
            if(cat==CatInTheBasket.MARGIN){
                if(world.getBlockState(at).is(Blocks.LECTERN))watch(p,cat).lectern(at);
            }else if(p.getItemInHand(hand).is(Items.WHEAT_SEEDS) && hit.getDirection()==Direction.UP &&
                     world.getBlockState(at).is(Blocks.FARMLAND) && world.getBlockState(at.above()).isAir()){
                watch(p,cat).take.seed(world.getGameTime(),at.above(),BasketWatch.score(p,cat));
            }
            return InteractionResult.PASS;
        });
    }
    private static boolean awake(ServerPlayer p,CatInTheBasket a){
        return p.level().dimension()==Level.OVERWORLD && p.isAlive() && !p.isRemoved() &&
            !p.isSleeping() && !p.isSpectator() && !p.isFallFlying() && !p.isVisuallySwimming()
            && knows(trust(p),a);
    }
    static void reset(ServerPlayer p){
        p.removeAttached(Data.EYES);
        p.removeAttached(Data.CUE);
    }
    static void along(ServerPlayer p,CatInTheBasket a){
        reset(p);
        if(awake(p,a))watch(p,a);
    }
    private static BasketWatch watch(ServerPlayer p,CatInTheBasket a){
        var w=p.getAttached(Data.EYES);
        long day=TournamentPrizes.day(p);
        if(w==null || w.take.cat!=a || w.take.day!=day){
            w=new BasketWatch(p,a,day);
            p.setAttached(Data.EYES,w);
        }
        return w;
    }
    public static long cue(Player p){return p.getAttachedOrElse(Data.CUE,0L);}
    private static CatKeeps book(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,CatKeeps.EMPTY);}
    public static int outings(ServerPlayer p,CatInTheBasket a){
        var e=book(p).get(a);
        return e==null?0:e.outings();
    }
    public static boolean helps(ServerPlayer p,CatInTheBasket a){
        var e=book(p).get(a);
        return e!=null && e.learned() && knows(trust(p),a);
    }
    private static void act(ServerPlayer p,CatInTheBasket a,long now,boolean full){
        p.setAttached(Data.CUE,CatGesture.start(a,now,full));
        if(!p.isInvisible() && !p.isSilent())p.level().playSound(null,p.blockPosition(),
            full?SoundEvents.CAT_PURREOW_BABY.value():SoundEvents.CAT_PURR_BABY.value(),
            SoundSource.PLAYERS,full?.39F:.22F,.79F+.041F*a.ordinal());
    }
    private static void observe(ServerPlayer p,CatInTheBasket a,long now){
        var w=watch(p,a);
        var before=book(p);
        var e=before.get(a);
        if(e==null || e.day()<w.take.day){
            var done=w.see(p,now);
            if(done!=null){
                var after=before.walk(a,w.take.day,done.place(),done.detail());
                p.setAttached(Data.BOOK,after);
                act(p,a,now,true);
                String recall=e==null?" Tell "+WashDay.ALL.get(a.lane().id()).name()+" under the washing line.":"";
                say(p,CatHabits.of(a).action()+recall);
                return;
            }
        }
        if(e==null || !e.learned() || FolkTalk.inConversation(p))return;
        long last=cue(p);
        if(last>0 && now-((last>>>4)-1)<CatGesture.TICKS)return;
        var tip=w.help(p,e,now);
        if(tip!=null){
            act(p,a,now,false);
            p.sendOverlayMessage(Component.literal(tip));
        }
    }
    static String morning(ServerPlayer p,CatInTheBasket a,long day){
        var before=book(p);
        var after=before.dawn(a,day);
        if(after==before)return a.name+" stretches.";
        p.setAttached(Data.BOOK,after);
        return CatHabits.of(a).dawn();
    }
    static String invitation(ServerPlayer p,CatInTheBasket a){
        var e=book(p).get(a);
        if(e==null)return CatHabits.of(a).invite();
        String spot=e.place().toShortString();
        var f=WashDay.ALL.get(a.lane().id());
        String place=switch(a){
            case SKIP->"Last landing at "+spot+".";
            case MARGIN->"Page "+e.detail()+" near "+spot+".";
            case SPARK->"A rest after "+e.detail()/100+" blocks on foot.";
            default->"Last outing near "+spot+".";
        };
        if(!e.told()){
            var town=WingForge.city(p);
            String where=town==null?" on the outer bank":" at "+town.offset(a.lane().bowl()).toShortString();
            return place+" Tell "+f.name()+where+".";
        }
        return place+" "+(e.learned()?CatHabits.of(a).offer():"Quiet company.")+" Speak to "+f.name()+" to change this.";
    }
    // FolkTalk validates the speaker, distance, sight and offer before
    // dispatch. Keep the original three routes and their order intact.
    static Page home(ServerPlayer p,OathholdCitizen actor,CatInTheBasket a,int route,Page page){
        if(!knows(trust(p),a) || !SeventhPane.valid(p) || actor.washer()!=WashDay.ALL.get(a.lane().id()))return page;
        var before=book(p);
        var e=before.get(a);
        if(e==null)return page;
        var part=CatHabits.of(a);
        if(route==0){
            var menu=new ArrayList<>(page.menu());
            menu.add(ask(e.told()?"About "+a.name+"'s new habit.":part.tell(),6));
            return new Page(page.words(),List.copyOf(menu),page.remember());
        }
        if(route==6){
            if(!e.told()){
                p.setAttached(Data.BOOK,before.share(a,false));
                String about="laundry."+a.key();
                Life.remember(actor,p,Event.SHARED,about);
                Life.remember(p,actor,Event.SHARED,about);
            }
            return new Page(Component.literal(part.answer()),1,
                ask(part.offer(),7),ask("Let's just enjoy the walk.",8),ask("Something else.",0));
        }
        if((route==7 || route==8) && e.told()){
            boolean enable=route==7;
            var after=before.share(a,enable);
            if(after!=before)p.setAttached(Data.BOOK,after);
            return next(enable?"Watch "+a.name+"'s ears next time. You'll know what to look for.":
                "All right. You can always come back and ask me again.",1);
        }
        return page;
    }
}
