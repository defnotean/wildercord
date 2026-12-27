package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.Sounding.*;

/** A shell and a promise. The final choice of the concert is permanent.
 * A player can still trade their unaltered shell to take the other route. */
public final class SeaConch extends Item {
    public static final SeaConch DEEP=register("deepwater_conch",true);
    public static final SeaConch HIGH=register("skywake_conch",false);
    private final boolean deep;

    private SeaConch(Properties p,boolean deep){super(p);this.deep=deep;}
    private static SeaConch register(String name,boolean deep){
        var key=ResourceKey.create(Registries.ITEM,Wildercord.id(name));
        return Registry.register(BuiltInRegistries.ITEM,key,
            new SeaConch(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC),deep));
    }
    static void init(){EchoWhale.init();}
    static SeaConch chosen(int flags){return (flags&DIVING)==0?HIGH:DEEP;}
    static void award(ServerPlayer p){McEntities.placeItemBackInInventory(p,new ItemStack(chosen(pages(p))));}

    static boolean resting(ServerPlayer p){
        return p.getCooldowns().isOnCooldown(new ItemStack(DEEP)) || p.getCooldowns().isOnCooldown(new ItemStack(HIGH));
    }
    static String tune(ServerPlayer p,boolean exchange){
        int flags=pages(p);
        if((flags&GIFT)==0)return "Give me a moment to catch my breath.";
        if(resting(p) || p.isPassenger())return "That's your last call I can still hear. Wait for it to fade.";
        var bag=p.getInventory();
        if(!exchange && (bag.countItem(HIGH)>0 || bag.countItem(DEEP)>0))return "It's in your pack already.";
        var cost=new ItemStack(exchange?chosen(flags):Items.NAUTILUS_SHELL);
        for(int i=0;i<bag.getContainerSize();i++){
            var old=bag.getItem(i);
            if(old.isEmpty() || !ItemStack.isSameItemSameComponents(old,cost))continue;
            old.shrink(1);
            bag.setChanged();
            if(exchange)write(p,flags^DIVING);
            award(p);
            return (pages(p)&DIVING)==0?"See the feathers coming in? Find a field. Give her room on either side.":
                "See the lamp? She's ready to dive with you. Start in open water with some headroom.";
        }
        return exchange?"I need the shell I gave you with its old name and no enchantment.":
            "Bring a plain nautilus shell. Hold it up to your ear first in case there's somebody home.";
    }

    @Override public void appendHoverText(ItemStack stack,TooltipContext context,TooltipDisplay display,
            Consumer<Component> out,TooltipFlag flag){
        out.accept(Component.translatable(deep?"item.wildercord.deepwater_conch.desc":"item.wildercord.skywake_conch.desc")
            .withStyle(deep?ChatFormatting.AQUA:ChatFormatting.GOLD));
        out.accept(Component.translatable("item.wildercord.tide.seats").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("item.wildercord.tide.rest").withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResult use(Level level,Player who,InteractionHand hand){
        if(!(who instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!p.getItemInHand(hand).is(this) || !EchoWhale.ready(p))return InteractionResult.PASS;
        if((pages(p)&GIFT)==0 && !p.isCreative()){
            Daybreak.say(p,"Find Sorel in the House of Days.  /adventurer tide");
            return InteractionResult.SUCCESS;
        }
        if(resting(p) || !EchoWhale.embark(p,deep))return InteractionResult.FAIL;
        for(var item:new Item[]{HIGH,DEEP})p.getCooldowns().addCooldown(new ItemStack(item),WakeCourse.rest(deep));
        return InteractionResult.SUCCESS;
    }
}
