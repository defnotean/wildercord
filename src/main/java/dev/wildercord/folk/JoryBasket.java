package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.arts.ArtKit;
import dev.wildercord.cast.Fx;
import dev.wildercord.cooking.Meals;
import dev.wildercord.duel.Duels;
import dev.wildercord.party.Parties;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.JoryGraft.*;

/** A deliberate second gesture spends one cutting. Holding use,
 * waving at a trunk or casting Hearth Stag never spends another. */
final class JoryBasket {
    private JoryBasket(){}
    private static final AttachmentType<Long> ARMED=AttachmentRegistry.create(Wildercord.id("orchard_cue"),b->{});
    static void init(){}
    static void ready(ServerPlayer p,JoryDiary d){
        if(d.fruit().supply()>0)p.setAttached(ARMED,now(p)+100);
        p.sendOverlayMessage(status(d));
    }
    private static boolean friend(ServerPlayer p,LivingEntity e){
        return p!=e && e.isAlive() && !e.isSpectator() && e.distanceToSqr(p)<=64
            && (e instanceof ServerPlayer other && !Duels.inDuel(other) && Parties.sameParty(p,other)
                || e instanceof TamableAnimal pet && pet.isTame() && pet.getOwner()==p)
            && ArtKit.helpable(p,e) && p.hasLineOfSight(e);
    }
    private static List<LivingEntity> close(ServerPlayer p){
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),e->friend(p,e))
            .stream().sorted(Comparator.<LivingEntity,Boolean>comparing(e->!e.isOnFire())
                .thenComparingDouble(e->e.distanceToSqr(p))).limit(8).toList();
    }
    private static void cover(ServerPlayer p,LivingEntity e){
        boolean caught=e.isOnFire();
        if(caught)e.clearFire();
        e.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,1200,0,false,true),p);
        if(caught && e!=p){
            Life.remember(e,p,LifeHistory.Event.RESCUE,"jory.canopy");
            Life.remember(p,e,LifeHistory.Event.RESCUE,"jory.canopy");
        }
        p.level().sendParticles(ParticleTypes.CHERRY_LEAVES,e.getX(),e.getY()+e.getBbHeight()+.32,e.getZ(),
            8,.52,.2,.52,.014);
    }
    static SaucerPantry.@Nullable Cost store(ServerPlayer p){
        var bill=new ArrayList<SaucerPantry.Take>();
        for(var item:List.of(Items.APPLE,Items.BOWL)){
            int left=2;
            for(int i=0;i<36 && left>0;i++){
                var stack=p.getInventory().getItem(i);
                if(!SaucerPantry.plain(stack,item))continue;
                int count=Math.min(left,stack.getCount());
                bill.add(new SaucerPantry.Take(i,item,count));
                left-=count;
            }
            if(left>0)return null;
        }
        return new SaucerPantry.Cost(List.copyOf(bill),0);
    }
    static void open(ServerPlayer p,JoryDiary d){
        if(!d.learned() || !earned(p) || read(p)!=d || Duels.inDuel(p))return;
        var stock=d.fruit();
        if(stock.supply()==0){p.sendOverlayMessage(words("empty"));return;}
        if(p.getAttachedOrElse(ARMED,-1L)<now(p)){p.sendOverlayMessage(words("gesture"));return;}
        p.removeAttached(ARMED);
        boolean shelter=stock.gift()==JoryHarvest.Gift.SHELTER;
        var others=shelter?close(p):List.<LivingEntity>of();
        var after=stock.spend(p.blockPosition(),now(p),others.size());
        if(after==stock){p.sendOverlayMessage(words("later"));return;}
        var meal=Meals.MEALS.get("spiced_compote");
        if(!shelter){
            var price=store(p);
            if(meal==null || price==null || !price.commit(p)){p.sendOverlayMessage(words("need.bowls"));return;}
        }
        if(!save(p,d,d.update(after)))return;
        if(shelter){
            cover(p,p);
            for(var guest:others)cover(p,guest);
            Fx.sound(p.level(),p.position(),SoundEvents.FIRE_EXTINGUISH,.42F,1.4F);
        }else{
            SaucerPantry.give(p,meal,1);
            SaucerPantry.give(p,meal,1);
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,200,0,false,true),p);
            Fx.sound(p.level(),p.position(),SoundEvents.HONEY_BLOCK_HIT,.68F,1.15F);
        }
        p.sendOverlayMessage(words("spent."+stock.gift().id(),after.supply(),others.size()));
    }
}
