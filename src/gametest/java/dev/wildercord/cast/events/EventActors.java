package dev.wildercord.cast.events;

import dev.wildercord.cast.Runebound;
import dev.wildercord.spell.Runes;
import dev.wildercord.town.InnRaid;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

/** Role tags alone exercise real load, sync and render hooks. Testing
 * an actor must not start a raid against a new village or own its drops. */
public final class EventActors {
    private EventActors(){}

    public static Mob make(ServerLevel level,EventLeader role,boolean posed) {
        boolean shadow=role==EventLeader.SHADOW;
        Mob mob=shadow?EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND)
            :EntityTypes.VINDICATOR.create(level,EntitySpawnReason.COMMAND);
        if(mob==null)throw new AssertionError("Missing "+role);
        mob.addTag(switch(role){
            case RIFTCALLER -> RiftSiege.RIFTCALLER_TAG;
            case CAPTAIN -> InnRaid.CAPTAIN_TAG;
            case HERALD -> Tribulation.HERALD_TAG;
            case SHADOW -> Tribulation.SHADOW_TAG;
        });
        mob.addTag("wildercord.rolled");
        if(!posed && role!=EventLeader.CAPTAIN)
            Runebound.bind(mob,List.of(Runes.BOLT,Runes.BLACKFLAME,Runes.SPLIT_MOD),true);
        if(shadow){
            mob.addTag(Tribulation.HERALD_TAG);
            var player=level.getServer().getPlayerList().getPlayers().getFirst();
            var head=new ItemStack(Items.PLAYER_HEAD);
            head.set(DataComponents.PROFILE,ResolvableProfile.createResolved(player.getGameProfile()));
            mob.setItemSlot(EquipmentSlot.HEAD,head);
            mob.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
            mob.setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.NETHERITE_LEGGINGS));
            mob.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.NETHERITE_BOOTS));
            mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        }else mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_AXE));
        mob.setCustomName(posed?null:Component.literal(role.model));
        mob.setCustomNameVisible(false);
        return mob;
    }
}
