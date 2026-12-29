package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.CinderAntler;
import dev.wildercord.cast.Fx;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.JoryDiary.Step.*;
import static dev.wildercord.folk.JoryGraft.*;
import static dev.wildercord.folk.JoryRing.Species;
import static net.minecraft.world.InteractionResult.*;

/** Observe ordinary sapling placements without taking over the
 * placement, growth, ward, stat, or inventory paths. */
final class JoryGarden {
    private JoryGarden(){}
    record Spring(JoryDiary book,long began,long hurt){}
    record Planted(JoryDiary book,BlockPos at,Species type,int used,long tick){}
    private static final AttachmentType<Spring> SCREW=AttachmentRegistry.create(Wildercord.id("press_handle"),b->{});
    private static final AttachmentType<Planted> SOIL=AttachmentRegistry.create(Wildercord.id("watched_sapling"),b->{});
    private static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("orchard_notes"),b->{});

    static void init(){
        JoryBasket.init();
        UseBlockCallback.EVENT.register((who,level,hand,hit)->{
            if(hand!=InteractionHand.MAIN_HAND || !holding(who))return PASS;
            var item=who.getMainHandItem();
            var seed=tree(item);
            if(seed!=null){
                if(who instanceof ServerPlayer p)watch(p,hit,seed);
                return PASS;
            }
            var at=hit.getBlockPos();
            if(!who.isSecondaryUseActive() || !SaucerPantry.plain(item,Items.CHARCOAL) || !level.isLoaded(at))return PASS;
            var s=level.getBlockState(at);
            if(!s.is(Blocks.CHISELED_STONE_BRICKS) && !s.is(Blocks.POTTED_FLOWERING_AZALEA)
                    && !s.is(Blocks.CAULDRON) && !s.is(Blocks.OAK_FENCE) && !s.is(CinderAntler.BLOCK)
                    && !s.is(Blocks.OAK_LOG) && !s.is(Blocks.BIRCH_LOG) && !s.is(Blocks.CHERRY_LOG))return PASS;
            if(who instanceof ServerPlayer p && NumberNineCompass.reachable(p,hit) && quiet(p))
                inspect(p,s.is(Blocks.POTTED_FLOWERING_AZALEA)?at.below():at);
            return SUCCESS;
        });
        UseItemCallback.EVENT.register((who,level,hand)->{
            if(hand!=InteractionHand.MAIN_HAND || !holding(who) || !who.isSecondaryUseActive()
                    || !SaucerPantry.plain(who.getMainHandItem(),Items.CHARCOAL))return PASS;
            if(who instanceof ServerPlayer p && ready(p) && pace(p,12)){
                var d=earned(p)?read(p):null;
                if(d==null)p.sendOverlayMessage(words("hazel"));
                else if(d.learned() && p.getXRot()<=-55)JoryBasket.open(p,d);
                else if(d.learned() && Math.abs(p.getXRot())<=28)JoryBasket.ready(p,d);
                else p.sendOverlayMessage(d.learned() && p.getXRot()>=40?site(d):status(d));
            }
            return SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var planted=p.getAttached(SOIL);
                if(planted!=null)finish(p,planted);
                var screw=p.getAttached(SCREW);
                if(screw!=null)turn(p,screw);
            }
        });
    }
    private static boolean holding(Player who){
        return !who.isSpectator() && !who.isCreative() && Postbag.held(who.getOffhandItem())==Keepsake.ANTLERS
            && Keepsake.ANTLERS.earned(Postbag.record(who));
    }
    private static boolean ready(ServerPlayer p){
        return RoadCompany.visitor(p) && !Duels.inDuel(p) && !p.isPassenger() && !p.isUsingItem()
            && p.containerMenu==p.inventoryMenu && !FolkTalk.inConversation(p);
    }
    private static boolean quiet(ServerPlayer p){
        return ready(p) && Knock.peaceful(p) && !Duels.hurtRecently(p) && !p.isOnFire() && !RoadCompany.booked(p);
    }
    private static boolean pace(ServerPlayer p,int delay){
        var tick=now(p);
        if(tick<p.getAttachedOrElse(LAST,-1L))return false;
        p.setAttached(LAST,tick+delay);
        return true;
    }
    private static @Nullable Species tree(ItemStack item){
        if(item.is(Items.OAK_SAPLING))return Species.OAK;
        if(item.is(Items.BIRCH_SAPLING))return Species.BIRCH;
        return item.is(Items.CHERRY_SAPLING)?Species.CHERRY:null;
    }
    private static int used(ServerPlayer p,Species type){
        return p.getStats().getValue(Stats.ITEM_USED.get(JorySite.sapling(type).asItem()));
    }
    private static void watch(ServerPlayer p,BlockHitResult hit,Species type){
        var d=read(p);
        if(d==null || !d.planting() || d.ring().trees().size()>=2 || hit.getDirection()!=Direction.UP
                || !earned(p) || !quiet(p) || !NumberNineCompass.reachable(p,hit))return;
        var tile=hit.getBlockPos().above().immutable();
        if(!p.level().getBlockState(tile).isAir())return;
        if(!d.ring().room(tile) || !JorySite.plantable(p.level(),tile)){
            if(pace(p,20))p.sendOverlayMessage(site(d));
            return;
        }
        p.setAttached(SOIL,new Planted(d,tile,type,used(p,type),now(p)));
    }
    private static void finish(ServerPlayer p,Planted pending){
        p.removeAttached(SOIL);
        var d=pending.book();
        var at=pending.at();
        if(read(p)!=d || !earned(p) || now(p)-pending.tick()>1 || !at.closerToCenterThan(p.position(),6)
            || !p.level().isLoaded(at) || !p.level().getBlockState(at).is(JorySite.sapling(pending.type()))
            || used(p,pending.type())<=pending.used())return;
        var next=d.plant(at,pending.type(),day(p),now(p));
        if(!save(p,d,next))return;
        nod(p,at);
        p.sendSystemMessage(site(next));
    }
    private static void nod(ServerPlayer p,BlockPos at){
        var point=Vec3.atCenterOf(at);
        Fx.sendParticles(p.level(),p,ParticleTypes.COMPOSTER,false,false,point.x,point.y+.37,point.z,7,.32,.2,.32,.015);
        Fx.sound(p.level(),point,SoundEvents.GRASS_HIT,.5F,1.16F);
    }
    private static boolean working(ServerPlayer p,Spring press){
        return press.book()==read(p) && earned(p) && now(p)-press.began()<=100 && holding(p)
            && p.isShiftKeyDown() && SaucerPantry.plain(p.getMainHandItem(),Items.CHARCOAL)
            && press.book().press().mill().closerToCenterThan(p.position(),4.8)
            && p.getLastHurtByMobTimestamp()==press.hurt() && p.hurtTime==0 && !p.isOnFire() && ready(p);
    }
    private static void turn(ServerPlayer p,Spring press){
        if(!working(p,press)){
            p.removeAttached(SCREW);
            p.sendOverlayMessage(words("loose"));
            return;
        }
        if(now(p)-press.began()==14){
            var mill=press.book().press().mill();
            Fx.sound(p.level(),Vec3.atCenterOf(mill),SoundEvents.PISTON_CONTRACT,.33F,1.17F);
            p.sendOverlayMessage(words("turn"));
        }
    }
    private static void stroke(ServerPlayer p,JoryDiary d,BlockPos at){
        if(!d.press().equals(JorySite.orchard(p.level(),d.press().pot()))){
            p.sendOverlayMessage(words("broken"));return;
        }
        var spring=p.getAttached(SCREW);
        var handle=d.press().mill().above();
        if(at.equals(handle)){
            if(spring==null || !working(p,spring)){
                p.setAttached(SCREW,new Spring(d,now(p),p.getLastHurtByMobTimestamp()));
                Fx.sound(p.level(),Vec3.atCenterOf(handle),SoundEvents.PISTON_EXTEND,.37F,.69F);
            }
            p.sendOverlayMessage(words("weight"));
            return;
        }
        if(spring==null || !working(p,spring)){p.sendOverlayMessage(words("press.first"));return;}
        if(now(p)-spring.began()<14){p.sendOverlayMessage(words("wait.wood"));return;}
        var next=d.press(d.press());
        var apple=SaucerPantry.single(p,Items.APPLE);
        if(next==d || apple==null || !apple.commit(p)){p.sendOverlayMessage(words("apple"));return;}
        p.removeAttached(SCREW);
        if(!save(p,d,next))return;
        var point=Vec3.atCenterOf(at);
        Fx.sendParticles(p.level(),p,ParticleTypes.FALLING_HONEY,false,false,point.x,point.y+.38,point.z,8,.21,.06,.21,.015);
        Fx.sound(p.level(),point,SoundEvents.HONEY_BLOCK_SLIDE,.48F,1.24F);
        p.sendSystemMessage(status(next));
    }
    private static void inspect(ServerPlayer p,BlockPos at){
        if(!pace(p,4))return;
        var d=earned(p)?read(p):null;
        if(d==null){p.sendOverlayMessage(words("hazel"));return;}
        if(d.step()==PRESS && (at.equals(d.press().mill()) || at.equals(d.press().mill().above()))){
            stroke(p,d,at);return;
        }
        var next=d;
        if(d.step()==TRACE || d.step()==PRESS){
            var site=JorySite.orchard(p.level(),at);
            if(site==null){p.sendOverlayMessage(words("broken"));return;}
            next=d.trace(site);
        }else if(d.step()==ANTLER || d.learned() && d.grove().isEmpty()){
            if(!JorySite.horn(p.level(),at)){p.sendOverlayMessage(words("where.horn"));return;}
            if(!CinderAntler.bound(p) || JorySite.guarded(p.level(),at)){p.sendOverlayMessage(words("bound"));return;}
            next=d.atHorn(at);
        }else if(d.planting()){
            int index=d.ring().index(at);
            if(index<0){p.sendOverlayMessage(site(d));return;}
            var tree=d.ring().trees().get(index);
            if(d.learned() && !d.fruit().ripe(day(p),now(p))){
                p.sendOverlayMessage(words(d.fruit().full()?"full":"next"));return;
            }
            if(!tree.grown(day(p),now(p))){p.sendOverlayMessage(words("young"));return;}
            if(!JorySite.live(p.level(),tree)){p.sendOverlayMessage(words("bare"));return;}
            next=d.visit(at,day(p),now(p));
        }
        if(save(p,d,next)){
            nod(p,at);
            if(next.planting() && (!d.planting() || !next.learned() || next.fruit()==d.fruit()))p.sendSystemMessage(site(next));
            else p.sendSystemMessage(status(next));
        }else p.sendOverlayMessage(d.planting()?site(d):status(d));
    }
}
