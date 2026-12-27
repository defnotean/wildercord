package dev.wildercord.lore;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MasterVictories;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.compat.McEntities;
import dev.wildercord.world.sites.oathhold.GlassRoad;
import dev.wildercord.world.sites.oathhold.SeedBook;
import dev.wildercord.world.sites.oathhold.SeventhPane;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** One physical carrier, a private collection per traveller. Copies and
 * transfers of the item never transfer credit, a choice, or a cooldown. */
public final class Postbag {
    private Postbag(){}
    private static final ResourceKey<Item> ID=ResourceKey.create(Registries.ITEM,Wildercord.id("courier_satchel"));
    public static final Item CASE=Registry.register(BuiltInRegistries.ITEM,ID,new CourierSatchel(
            new Item.Properties().setId(ID).rarity(Rarity.RARE).stacksTo(1).fireResistant()));
    private static final AttachmentType<Long> RECORD=AttachmentRegistry.create(Wildercord.id("postbag"),
            b->b.initializer(()->0L).persistent(Codec.LONG)
                    .syncWith(ByteBufCodecs.LONG, AttachmentSyncPredicate.targetOnly()).copyOnDeath());
    static final AttachmentType<Long> READY=AttachmentRegistry.create(Wildercord.id("postbag_ready"),
            b->b.initializer(()->0L).persistent(Codec.LONG).copyOnDeath());
    private static final AttachmentType<Long> LAST_PICK=AttachmentRegistry.create(Wildercord.id("postbag_pick"),
            b->b.initializer(()->-100L));

    public record Pick(int slot) implements CustomPacketPayload {
        public static final Type<Pick> TYPE=new Type<>(Wildercord.id("carry_keepsake"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Pick> CODEC=StreamCodec.composite(
                ByteBufCodecs.VAR_INT,Pick::slot,Pick::new).cast();
        @Override public Type<Pick> type(){return TYPE;}
    }

    public static void init(){
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,Wildercord.id("wildercord")))
                .register(out->out.accept(CASE));
        PayloadTypeRegistry.serverboundPlay().register(Pick.TYPE,Pick.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Pick.TYPE,(msg,ctx)->carry(ctx.player(),msg.slot()));
        KeepsakePowers.init();
        Returns.init();
    }

    public static Component text(String key,Object... args){
        return Component.translatable("post.wildercord."+key,args);
    }
    public static Component name(Keepsake gift){return text(gift.id+".name");}
    public static long record(Player player){return player.getAttachedOrElse(RECORD,0L);}
    static void write(ServerPlayer player,long value){player.setAttached(RECORD,value);}

    public static ItemStack find(Player player){
        if(player.getMainHandItem().is(CASE))return player.getMainHandItem();
        if(player.getOffhandItem().is(CASE))return player.getOffhandItem();
        for(ItemStack stack:player.getInventory().getNonEquipmentItems())if(stack.is(CASE))return stack;
        return ItemStack.EMPTY;
    }

    /** Read only the registered keepsake model, never arbitrary text or NBT. */
    public static Keepsake held(ItemStack stack){
        if(!stack.is(CASE))return null;
        var id=stack.get(DataComponents.ITEM_MODEL);
        if(id!=null && "wildercord".equals(id.getNamespace()) && id.getPath().startsWith("recovered/")){
            String name=id.getPath().substring("recovered/".length());
            for(var gift:Keepsake.values())if(gift.id.equals(name))return gift;
        }
        return Keepsake.SATCHEL;
    }

    public static ItemStack icon(Keepsake gift){
        var stack=new ItemStack(CASE);
        stamp(stack,gift);
        return stack;
    }

    private static void stamp(ItemStack stack,Keepsake gift){
        stack.set(DataComponents.ITEM_MODEL,Wildercord.id(gift==Keepsake.SATCHEL?"courier_satchel":"recovered/"+gift.id));
        stack.set(DataComponents.ITEM_NAME,name(gift));
    }

    public static boolean carry(ServerPlayer player,int slot){
        return carry(player,slot,find(player));
    }

    static boolean carry(ServerPlayer player,int slot,ItemStack stack){
        if(!player.isAlive() || player.isSpectator())return false;
        long now=player.level().getGameTime();
        if(now-player.getAttachedOrElse(LAST_PICK,-100L)<4)return false;
        player.setAttached(LAST_PICK,now);
        var gift=Keepsake.at(slot);
        if(gift==null || !gift.earned(record(player)))return false;
        if(!stack.is(CASE)){
            player.sendSystemMessage(text("craft"));
            return false;
        }
        stamp(stack,gift);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.sendOverlayMessage(text("carry",name(gift)));
        return true;
    }

    public static boolean grant(ServerPlayer player,Keepsake gift){
        if(gift==null || gift==Keepsake.SATCHEL || player.isSpectator() || player.isCreative())return false;
        long before=record(player);
        if(gift.earned(before))return false;
        write(player,before|gift.bit);
        int newRoad=GlassRoad.proof(gift.bit);
        if(newRoad!=0){
            int known=GlassRoad.proof(before)|SeventhPane.ink(player);
            SeedBook.news(player,newRoad&~known);
        }
        if(Keepsake.found(before)==0){
            var stack=find(player);
            if(stack.isEmpty()){
                var first=icon(gift);
                if(!player.getInventory().add(first))McEntities.drop(player,first,false);
            }else{
                stamp(stack,gift);
                player.getInventory().setChanged();
            }
        }
        player.sendSystemMessage(text("recovered",name(gift)).copy().withColor(gift.rgb));
        player.sendSystemMessage(text(gift.id+".memory").copy().withStyle(ChatFormatting.GRAY));
        if(gift.letter>=0 && !Keepsake.known(before,gift.letter)){
            player.sendSystemMessage(text("lead",text("letter."+gift.letter+".title"),
                    text("letter."+gift.letter+".role")).copy().withColor(0x97E1C6));
        }
        dev.wildercord.cast.Fx.sound(player.level(),player.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.8F,1.2F);
        return true;
    }

    /** Older saves already hold authoritative records for these victories.
     * Catch up one per poll so a returning character can read the messages. */
    public static void restore(ServerPlayer player){
        if(player.isCreative() || player.isSpectator() || !player.isAlive())return;
        long before=record(player);
        var cleared=MasterVictories.progress(player);
        for(int school=0;school<MastersRules.SCHOOLS;school++){
            if(!cleared.cleared(school) || !MastersRules.knownSchool(school))continue;
            var gift=Keepsake.from("master_"+MastersRules.schoolId(school));
            if(gift!=null && !gift.earned(before) && grant(player,gift))return;
        }
        var journal=LoreJournal.data(player);
        if(!Keepsake.SKIFF.earned(before) && journal.has("learned:last_crossing"))grant(player,Keepsake.SKIFF);
        else if(!Keepsake.DIVIDER.earned(before) && journal.has("learned:glass_cartographer"))grant(player,Keepsake.DIVIDER);
        else if(!Keepsake.FORKS.earned(before) && journal.has("learned:hollow_bell"))grant(player,Keepsake.FORKS);
        else if(!Keepsake.BELLOWS.earned(before) && journal.has("learned:kiln_widow"))grant(player,Keepsake.BELLOWS);
        else if(!Keepsake.FIREFLIES.earned(before) && dev.wildercord.aura.world.Friendship.helpedThree(player))
            grant(player,Keepsake.FIREFLIES);
    }
}
