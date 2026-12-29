package dev.wildercord.lore;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MasterVictories;
import dev.wildercord.monster.Giants;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

/** Field encounters have no treasury. Keep a short record of real hits
 * on the living mob so the last hit doesn't take credit from the group.
 * Regional bosses, trials, cats and Masters have their own victory hooks. */
final class Returns {
    private Returns(){}
    private static final AttachmentType<Map<UUID,Long>> HANDS=AttachmentRegistry.create(
            Wildercord.id("recovery_party"),builder->builder.initializer(LinkedHashMap::new));

    private static Keepsake field(Mob mob){
        if(mob.isNoAi())return null;
        if(Giants.is(mob))return Keepsake.BOOT;
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if(id==null || !"wildercord".equals(id.getNamespace()))return null;
        var gift=Keepsake.from(id.getPath());
        return gift!=null && (gift.slot<8 || gift.slot>=12&&gift.slot<18 || gift.slot>=21&&gift.slot<=23)
                ?gift:null;
    }

    private static ServerPlayer source(DamageSource damage){
        var owner=MasterVictories.owner(damage.getEntity());
        return owner==null?MasterVictories.owner(damage.getDirectEntity()):owner;
    }

    private static boolean eligible(ServerPlayer player,Mob boss) {
        return player!=null && player.level()==boss.level() && player.isAlive() && !player.isSpectator()
            && !player.isCreative() && player.distanceToSqr(boss)<=96*96;
    }

    static void init(){
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,damage,base,taken,blocked)->{
            if(blocked || taken<=0 || !(entity instanceof Mob mob) || !(entity.level() instanceof ServerLevel level)
                    || damage.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || field(mob)==null)return;
            var player=source(damage);
            if(!eligible(player,mob))return;
            var hands=mob.getAttachedOrCreate(HANDS);
            hands.remove(player.getUUID());
            if(hands.size()>=64)hands.remove(hands.keySet().iterator().next());
            hands.put(player.getUUID(),level.getGameTime());
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,damage)->{
            if(!(entity instanceof Mob mob) || !(entity.level() instanceof ServerLevel level)
                || damage.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
            var gift=field(mob);
            if(gift==null)return;
            var last=source(damage);
            Map<UUID,Long> hands=mob.getAttachedOrElse(HANDS,Map.of());
            for(var player:level.players()){
                if(!eligible(player,mob))continue;
                Long hit=hands.get(player.getUUID());
                if(player==last || hit!=null && level.getGameTime()-hit<=2400L){
                    boolean first=Postbag.grant(player,gift);
                    if(gift==Keepsake.BOOT)dev.wildercord.folk.PaxSteps.witness(player,mob,first);
                }
            }
        });
    }
}
