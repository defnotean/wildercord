package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.sites.belowkeeper.BelowkeeperResident;
import dev.wildercord.world.sites.emberwood.KilnKeeperResident;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.highland.CairnKeeperResident;
import dev.wildercord.world.sites.water.ReedkeeperResident;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;

/** The site's original persistent tag owns this identity. Copy a small
 * wardrobe choice to tracking clients when that resident is loaded.
 * A profession or custom name alone never replaces an ordinary villager. */
public enum LocalFolk {
    NONE(1,1,null),
    COOK(.976F,3.06F,null),
    STABLEMASTER(1.016F,4.02F,null),
    EMISSARY(1.01F,5.4F,null),
    CARAVANEER(.986F,5.15F,null),
    REEDKEEPER(.944F,5.35F,ReedkeeperResident.TAG),
    CAIRNKEEPER(1.053F,5.7F,CairnKeeperResident.TAG),
    KILNKEEPER(.971F,3.8F,KilnKeeperResident.TAG),
    BELOWKEEPER(1.012F,6.42F,BelowkeeperResident.TAG);

    private static final LocalFolk[] ALL=values();
    private static final class Tracking {
        private static final AttachmentType<Integer> OUTFIT=AttachmentRegistry.create(
            Wildercord.id("local_wardrobe"),b->b.syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        private static final AttachmentType<Long> GREETING=AttachmentRegistry.create(
            Wildercord.id("local_greeting"),b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));

        private static final AttachmentType<Boolean> TABLE_TIP=AttachmentRegistry.create(
            Wildercord.id("shown_table"),b->b.persistent(com.mojang.serialization.Codec.BOOL).copyOnDeath());
        private static final AttachmentType<Boolean> POST_TIP=AttachmentRegistry.create(
            Wildercord.id("shown_post"),b->b.persistent(com.mojang.serialization.Codec.BOOL).copyOnDeath());
        static void init(){}
    }

    public final String id;
    public final float height;
    public final float seconds;
    public final String tag;

    LocalFolk(float height,float seconds,String tag){
        this.id=name().toLowerCase(Locale.ROOT);
        this.height=height;
        this.seconds=seconds;
        this.tag=tag;
    }

    public static LocalFolk forSite(Set<String> labels){
        for(var role:ALL)if(role.tag!=null && labels.contains(role.tag))return role;
        return NONE;
    }

    public static LocalFolk look(LivingEntity entity){
        if(entity instanceof WayfarerKeeper host){
            return switch(host.role()){
                case COOK -> COOK;
                case STABLEMASTER -> STABLEMASTER;
                case EMISSARY -> EMISSARY;
                case CARAVANEER -> CARAVANEER;
            };
        }
        if(!(entity instanceof Villager))return NONE;
        int index=entity.getAttachedOrElse(Tracking.OUTFIT,0);
        return index<=0 || index>=ALL.length?NONE:ALL[index];
    }

    public static long greeting(LivingEntity entity){
        return entity.getAttachedOrElse(Tracking.GREETING,-1000L);
    }

    public static void greet(LivingEntity actor,boolean first){
        actor.setAttached(Tracking.GREETING,actor.level().getGameTime()-(first?0:31));
    }

    public static void init(){
        Tracking.init();
        RoadHand.init();
        RoadBook.init();
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(entity instanceof Villager villager){
                var role=forSite(villager.entityTags());
                if(role!=NONE)villager.setAttached(Tracking.OUTFIT,role.ordinal());
            }
        });
        UseEntityCallback.EVENT.register((player,level,hand,target,hit)->{
            if(hand==InteractionHand.MAIN_HAND && !player.isSpectator() && !player.isSecondaryUseActive()
                    && target instanceof LivingEntity person && person.isAlive() && player.distanceToSqr(target)<=36
                    && RoadVoice.writing(player.getMainHandItem()) && RoadVoice.find(person)!=null){
                if(level.isClientSide())return InteractionResult.SUCCESS;
                if(player instanceof net.minecraft.server.level.ServerPlayer visitor && FolkTalk.greet(visitor,person))
                    return InteractionResult.SUCCESS;
            }
            if(!level.isClientSide() && !player.isSpectator() && hand==InteractionHand.MAIN_HAND
                && target instanceof LivingEntity resident && player.distanceToSqr(target)<=36
                && (RoadHand.look(resident)!=null || look(resident)!=NONE || resident instanceof OathholdCitizen || HarborPerson.look(resident)!=null)){
                if(!player.getAttachedOrElse(Tracking.POST_TIP,false) && RoadVoice.find(resident)!=null){
                    player.setAttached(Tracking.POST_TIP,true);
                    if(RoadBook.of(player).taken()==0)
                        player.sendSystemMessage(RoadVoice.line("short").copy().withColor(0x9cd3bc));
                }
                if(resident instanceof OathholdCitizen city && city.errand()!=null
                     && !player.getAttachedOrElse(Tracking.TABLE_TIP,false)){
                    player.setAttached(Tracking.TABLE_TIP,true);
                    if(!RoadVoice.writing(player.getMainHandItem()))
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "Talk to a neighbour with a feather or satchel. Ask to help, then come back for supper. /adventurer supper").withColor(0x9cd3bc));
                }
                resident.setAttached(Tracking.GREETING,level.getGameTime());
            }
            return InteractionResult.PASS;
        });
    }
}
