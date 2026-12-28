package dev.wildercord.lore;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Sneak and use to rotate the player's own unlocked collection on
 * clients without the illustrated journal. All powers share recovery. */
public final class CourierSatchel extends Item {
    CourierSatchel(Properties properties){super(properties);}

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                           Consumer<Component> out, TooltipFlag flag){
        var gift=Postbag.held(stack);
        if(gift!=null)out.accept(Postbag.text(gift.id+".power").copy().withColor(gift.rgb));
        out.accept(dev.wildercord.folk.RoadVoice.line("short").copy().withStyle(ChatFormatting.AQUA));
        out.accept(Component.literal("Use on a lit campfire   ·   Spread your road quilt").withStyle(ChatFormatting.GOLD));
        out.accept(Postbag.text("controls").copy().withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext c){
        return dev.wildercord.world.sites.oathhold.QuiltFire.use(c);
    }

    @Override public InteractionResult use(Level level,Player user,InteractionHand hand){
        if(!(user instanceof ServerPlayer sp))return InteractionResult.SUCCESS;
        if(sp.isSpectator() || !sp.isAlive())return InteractionResult.FAIL;
        ItemStack held=sp.getItemInHand(hand);
        var gift=Postbag.held(held);
        if(gift==null)return InteractionResult.FAIL;
        long record=Postbag.record(user);
        if(sp.isShiftKeyDown() || !gift.earned(record)){
            for(int n=1;n<=48;n++){
                var next=Keepsake.at((gift.slot+n)%48);
                if(next.earned(record)){
                    Postbag.carry(sp,next.slot,held);
                    return InteractionResult.SUCCESS;
                }
            }
            sp.sendOverlayMessage(Postbag.text("empty"));
            return InteractionResult.FAIL;
        }
        long now=level.getGameTime();
        long ready=sp.getAttachedOrElse(Postbag.READY,0L);
        if(ready>now && ready-now<=1200){
            sp.sendOverlayMessage(Postbag.text("wait",(ready-now+19)/20));
            return InteractionResult.FAIL;
        }
        if(user.getCooldowns().isOnCooldown(held))return InteractionResult.FAIL;
        if(!KeepsakePowers.release(sp,gift))return InteractionResult.FAIL;
        int ticks=gift.ticks(record);
        sp.setAttached(Postbag.READY,now+ticks);
        sp.getCooldowns().addCooldown(held,ticks);
        return InteractionResult.SUCCESS;
    }
}
