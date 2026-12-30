package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Fx;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RelicBook.*;
import static dev.wildercord.folk.RelicPress.*;
import static dev.wildercord.folk.RelicStudy.Cue;

/** The only live state is the current exercise. No boss or trial
 * block is created, activated or changed by a rehearsal. */
final class RelicField {
    private RelicField(){}
    private record Visit(Story entry,RelicHall hall,RelicStudy study){}
    private static final AttachmentType<Visit> EXERCISE=AttachmentRegistry.create(
        Wildercord.id("trial_practice"),b->{});
    private static final AttachmentType<Long> TIP=AttachmentRegistry.create(
        Wildercord.id("trial_advice"),b->{});
    static @Nullable RelicStudy current(ServerPlayer p){
        var active=p.getAttached(EXERCISE);
        return active==null?null:active.study();
    }
    private static boolean tool(Player who){
        return !who.isCreative() && !who.isSpectator() && SaucerPantry.plain(who.getMainHandItem(),Items.FEATHER);
    }
    private static boolean clear(ServerPlayer p,Family part){
        return tool(p) && Postbag.held(p.getOffhandItem())==part.gift && earned(p,part)
            && p.level().dimension()==Level.OVERWORLD && Knock.peaceful(p) && !p.isOnFire()
            && !p.isInWater() && !p.isPassenger() && !p.isUsingItem() && !Duels.inDuel(p)
            && !Duels.hurtRecently(p) && !RoadCompany.booked(p) && !FolkTalk.inConversation(p)
            && p.containerMenu==p.inventoryMenu;
    }
    private static void tip(ServerPlayer p,String key){
        if(p.getAttachedOrElse(TIP,-1L)>now(p))return;
        p.setAttached(TIP,now(p)+32);
        p.sendOverlayMessage(text(key));
    }
    static void init(){
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || !who.isSecondaryUseActive() || !tool(who))return InteractionResult.PASS;
            var part=Family.forGift(Postbag.held(who.getOffhandItem()));
            if(part==null || !part.gift.earned(Postbag.record(who)) || !level.isLoaded(hit.getBlockPos())
                    || !level.getBlockState(hit.getBlockPos()).is(RelicHall.post(part)))return InteractionResult.PASS;
            if(who instanceof ServerPlayer p){
                if(!NumberNineCompass.reachable(p,hit) || !clear(p,part))return InteractionResult.PASS;
                var s=story(p,part);
                if(s==null || s.stage()!=Stage.FIELD)return InteractionResult.PASS;
                var hall=RelicHall.find(p.level(),part,hit.getBlockPos());
                // During an encounter the ordinary interaction belongs
                // entirely to the gate and its guardian.
                if(hall==null)return InteractionResult.PASS;
                touch(p,s,hall,hit.getBlockPos());
            }
            return InteractionResult.SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var active=p.getAttached(EXERCISE);
                if(active!=null)tick(p,active);
            }
        });
    }
    private static void touch(ServerPlayer p,Story s,RelicHall hall,BlockPos at){
        var active=p.getAttached(EXERCISE);
        if(active!=null){
            if(active.entry()!=s || !active.hall().equals(hall) || !active.study().reachable(p.position(),now(p))){
                cancel(p);return;
            }
            if(s.family()==Family.MARA && p.onGround())process(p,active,active.study().touch(at));
            return;
        }
        if(!proof(p,s)){tip(p,"sample");return;}
        if(!p.onGround()){tip(p,"feet");return;}
        int corner=RelicStudy.corner(hall.center(),at);
        var study=new RelicStudy(s.family(),s.reverse(),hall.center(),corner,p.position(),now(p));
        if(corner<0 || !study.local(p.position()))return;
        p.setAttached(EXERCISE,new Visit(s,hall,study));
        p.sendSystemMessage(words(s.family(),s.reverse()?"play.b":"play.a"));
        if(s.family()==Family.MARA)RelicArt.cue(p,study,s.reverse()?Cue.REST:Cue.TOUCH);
        else if(s.family()==Family.NIKO)RelicArt.cue(p,study,Cue.STEP);
        else p.sendOverlayMessage(text("wait"));
    }
    private static void cancel(ServerPlayer p){
        p.removeAttached(EXERCISE);
        if(p.isAlive() && !p.isSpectator())tip(p,"stop");
    }
    private static void tick(ServerPlayer p,Visit active){
        var s=active.entry();
        var part=s.family();
        var game=active.study();
        long tick=now(p);
        if(story(p,part)!=s || !clear(p,part) || !active.hall().cleared(p.level())
            || !p.level().isLoaded(game.pillar()) || !p.level().getBlockState(game.pillar()).is(RelicHall.post(part))){
            cancel(p);
            return;
        }
        var cue=game.sample(p.position(),p.isShiftKeyDown(),p.onGround(),tick);
        if(cue==Cue.WAIT || cue==Cue.BREATHE || cue==Cue.ANSWER || cue==Cue.STEP || cue==Cue.REST || cue==Cue.TOUCH){
            RelicArt.draw(p,game,tick);
            if((tick-game.began)%80==79 && part==Family.MARA && cue==Cue.WAIT)
                RelicArt.cue(p,game,game.destination()<0?Cue.REST:Cue.TOUCH);
        }
        process(p,active,cue);
    }
    private static void process(ServerPlayer p,Visit active,Cue result){
        if(result==Cue.WAIT)return;
        if(result==Cue.LOST){cancel(p);return;}
        var game=active.study();
        if(result!=Cue.DONE){RelicArt.cue(p,game,result);return;}
        p.removeAttached(EXERCISE);
        var prior=active.entry();
        var after=prior.finish(new Field(game.center,game.start,game.began,active.hall().apex(),(int)(now(p)-game.began)));
        if(!proof(p,prior) || !save(p,prior,after)){tip(p,"sample");return;}
        Fx.sound(p.level(),p.position(),SoundEvents.AMETHYST_BLOCK_RESONATE,.56F,1.24F);
        p.sendSystemMessage(words(after.family(),after.reverse()?"made.b":"made.a"));
        p.sendSystemMessage(task(after));
    }
}
