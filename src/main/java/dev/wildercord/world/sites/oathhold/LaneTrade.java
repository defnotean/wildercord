package dev.wildercord.world.sites.oathhold;

import dev.wildercord.compat.McEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.world.item.Items.*;

/** Shops have an indoor keeper and a second trade out the side window.
 * Cash stays in the buyer's hand until they explicitly crouch to pay. */
public record LaneTrade(String sign,Item goods,int amount,int price,String note){
    public static LaneTrade at(Lane.Use trade){
        return switch(trade){
            case ANVILS -> new LaneTrade("The Narrow Face",IRON_PICKAXE,1,4,
                "Strike near the heel. It's where father kept the iron thick.");
            case COOPERS -> new LaneTrade("Two Left Feet",BARREL,2,1,
                "I dance on the hoop to drive it on. My neighbours know the whole tune.");
            case COPPERSMITHS -> new LaneTrade("The Cold Dip",WATER_BUCKET,1,2,
                "My girl drew this well. We've had twenty years out of it and three fine frogs.");
            case LOCKS -> new LaneTrade("The Crooked Tooth",TRIPWIRE_HOOK,6,1,
                "Clem left a bend in every key. I can still pick his work out with my eyes shut.");
            case BOOKBINDERS -> new LaneTrade("The Third Flyleaf",BOOK,5,2,
                "A list of the people I owe goes inside every cover. In case I should go first.");
            case HERBS -> new LaneTrade("Two Acres",GLOW_BERRIES,12,1,
                "All this came from a cutting I stole at my wedding. Still sends up shoots in our cellar.");
            case GLOBES -> new LaneTrade("One Star East",SPYGLASS,1,2,
                "You can count the lamp windows from here. One of them looks back.");
            case DRAUGHTS -> new LaneTrade("The Wet Compass",MAP,1,2,
                "Leave me a little room in the margin. The pilots keep finding islands.");
            case RUGS -> new LaneTrade("Hearth to Hearth",net.minecraft.world.level.block.Blocks.CARPET.red().asItem(),16,1,
                "Enough for a marriage, a narrow passage or a very grand dog.");
            case SPICES -> new LaneTrade("The Copper Spoon",HONEY_BOTTLE,4,2,
                "The bees flew out to the sugar boats. Haven't paid rent on a hive in years.");
            case BAKERS -> new LaneTrade("The Thirteenth",PUMPKIN_PIE,5,1,
                "Five pies. Bring the tins back. My husband plays them on stage.");
            case SILKS -> new LaneTrade("A Yard of Evening",STRING,16,1,
                "My sister at the mill will make this up into wool. Tell her I'm keeping the blue.");
            case NETS -> new LaneTrade("The Slip Knot",LEAD,2,2,
                "I spliced the line we used to tow the last boat home. I've a bit left for you.");
            case TACKLE -> new LaneTrade("The One That Stayed",FISHING_ROD,1,1,
                "He took my bait, my boot and a month's wages. Comes back every spring.");
            case SALMON -> new LaneTrade("Little Embers",COOKED_SALMON,8,1,
                "For a long journey. Cured over the wood of my first boat.");
            case STEVEDORES -> new LaneTrade("The Late Tide",SPRUCE_BOAT,1,2,
                "The real one's bigger. Have a look under the sail before you buy.");
        };
    }

    private void tell(ServerPlayer p,String text,ChatFormatting color){
        p.sendSystemMessage(Component.literal(sign+"   ·   ").withStyle(ChatFormatting.GOLD)
            .append(Component.literal(text).withStyle(color)));
    }

    static InteractionResult use(ServerPlayer p,BlockPos at){
        if(!p.isAlive() || p.isSpectator() || !at.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var city=OathholdLaw.findContainingCity(p.level(),at).orElse(null);
        if(city==null)return InteractionResult.PASS;
        int height=at.getY()-city.baseY(),x=at.getX()-city.originX(),z=at.getZ()-city.originZ();
        Lane l;
        if(height==2){
            l=Lane.counter(x,z);
            if(l==null || !p.level().getBlockState(at.offset(-l.side(),0,0)).is(RoyalMasonry.BRASS))
                return InteractionResult.PASS;
        }else if(height==12){
            var table=RoofGarden.counter(x,z);
            if(table==null || !p.level().getBlockState(at.offset(table.turn(),0,0)).is(RoyalMasonry.BRASS))
                return InteractionResult.PASS;
            l=table.lane();
        }else return InteractionResult.PASS;
        var trade=at(l.trade());
        if(OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p)){
            trade.tell(p,"The Watch has been round. Get it settled first.",ChatFormatting.GRAY);
            return InteractionResult.SUCCESS;
        }
        var coins=p.getMainHandItem();
        var pack=new ItemStack(trade.goods,trade.amount);
        String label=trade.amount+" × "+pack.getHoverName().getString();
        if(!p.isShiftKeyDown() || coins.getCount()<trade.price ||
                !ItemStack.isSameItemSameComponents(coins,new ItemStack(Items.EMERALD))){
            if(!p.isShiftKeyDown()){
                var friend=height==12?SupperBook.of(p).host(l.trade()):null;
                if(friend!=null)trade.tell(p,friend.name()+" saved you a place by the rail.",ChatFormatting.AQUA);
                else trade.tell(p,trade.note,ChatFormatting.WHITE);
            }
            p.sendSystemMessage(Component.literal(label+"   ·   Crouch and tap the carved stone with "+
                trade.price+(trade.price>1?" emeralds":" emerald")+" to buy.").withStyle(ChatFormatting.YELLOW));
            return InteractionResult.SUCCESS;
        }
        coins.consume(trade.price,p);
        McEntities.placeItemBackInInventory(p,pack);
        p.level().playSound(null,at,SoundEvents.VILLAGER_TRADE,SoundSource.NEUTRAL,.64F,1.16F);
        trade.tell(p,label+"   ·   Paid in full.",ChatFormatting.AQUA);
        return InteractionResult.SUCCESS;
    }
}
