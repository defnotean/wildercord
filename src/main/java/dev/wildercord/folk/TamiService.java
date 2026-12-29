package dev.wildercord.folk;

import dev.wildercord.compat.McBlocksAndItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.ItemLore;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.TamiLatch.*;
import static dev.wildercord.folk.TamiRecord.*;

/** All inputs, room for the exact output and eligibility are checked
 * before any slot changes. Unrelated or customised items stay untouched. */
final class TamiService {
    private TamiService(){}
    record Stock(Item one,Item two,ItemStack pack){}
    static Stock make(Supply what){
        return switch(what){
            case FLARES -> {
                var stack=new ItemStack(Items.FIREWORK_ROCKET,12);
                stack.set(DataComponents.FIREWORKS,new Fireworks(3,List.of()));
                yield new Stock(Items.PAPER,Items.GUNPOWDER,stack);
            }
            case APPLE -> new Stock(Items.APPLE,Items.SWEET_BERRIES,new ItemStack(Items.GOLDEN_APPLE));
            case REINS -> new Stock(Items.WHEAT,Items.CARROT,new ItemStack(Items.GOLDEN_CARROT,6));
            case COMPASS -> new Stock(Items.COMPASS,Items.ECHO_SHARD,new ItemStack(Items.RECOVERY_COMPASS));
        };
    }
    private static int slot(ServerPlayer p,@Nullable Item plain){
        var bag=p.getInventory();
        int fallback=-1;
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var stack=bag.getItem(i);
            if(plain==null){if(stack.isEmpty())return i;continue;}
            if(stack.is(plain) && stack.getComponentsPatch().isEmpty()){
                if(stack.getCount()==1)return i;
                if(fallback<0)fallback=i;
            }
        }
        return fallback;
    }
    private static long tick(ServerPlayer p){return p.level().getGameTime();}

    static Component fit(ServerPlayer p,Mob host,TamiRecord plan,Friend keeper){
        if(!plan.equals(read(p)))return line("changed");
        var inn=plan.inn().orElseThrow();
        var next=plan.fit(inn.door(),keeper,RoadTale.day(p),tick(p));
        if(next==plan || !Life.identity(host).equals(keeper.id()))return line("changed");
        var wool=p.getOffhandItem();
        int iron=slot(p,Items.IRON_INGOT);
        if(!wool.is(Items.WOOL.pink()) || !wool.getComponentsPatch().isEmpty() || iron<0)return line("bill");
        save(p,next);
        p.getInventory().removeItem(iron,1);
        wool.shrink(1);
        p.inventoryMenu.broadcastChanges();
        memory(host,p,KEPT,"fit."+plan.pattern().id());
        p.level().playSound(null,host.blockPosition(),SoundEvents.IRON_TRAPDOOR_CLOSE,SoundSource.NEUTRAL,.44F,1.28F);
        p.sendSystemMessage(line("address",keeper.name(),inn.door().getX(),inn.door().getZ()));
        return line("fit."+plan.pattern().id());
    }

    static Component pack(ServerPlayer p,Mob host,TamiRecord plan,Supply what,boolean leave){
        if(!plan.equals(read(p)))return line("changed");
        var next=plan.issue(Life.identity(host),what,leave,RoadTale.day(p),tick(p));
        if(next==plan)return line("changed");
        var kit=make(what);
        int one=slot(p,kit.one),two=slot(p,kit.two);
        if(one<0 || two<0 || one==two)return line("short",kit.one.getDefaultInstance().getHoverName(),
            kit.two.getDefaultInstance().getHoverName());
        var bag=p.getInventory();
        int space=bag.getItem(one).getCount()==1?one:bag.getItem(two).getCount()==1?two:slot(p,null);
        if(!leave && space<0)return line("room");
        save(p,next);
        bag.removeItem(one,1);
        bag.removeItem(two,1);
        if(!leave)bag.setItem(space,kit.pack);
        p.inventoryMenu.broadcastChanges();
        memory(host,p,leave?COVERED:HELP,(leave?"left.":"made.")+what.id());
        dev.wildercord.compat.McEntities.swing(host,net.minecraft.world.InteractionHand.MAIN_HAND,true);
        p.level().playSound(null,host.blockPosition(),what==Supply.APPLE?SoundEvents.BARREL_CLOSE:
            SoundEvents.BOOK_PAGE_TURN,SoundSource.NEUTRAL,.56F,.88F);
        return leave?line("left",plan.inn().orElseThrow().courier().name()):line("take."+what.id());
    }

    /** One prepaid share becomes the courier's, even if the visitor later
     * buys more supplies. A different courier cannot open this packet. */
    static ItemStack bundle(TamiRecord plan){
        var who=plan.inn().orElseThrow().courier();
        var given=plan.parcel().orElseThrow().gift().supply();
        var reply=new ItemStack(Items.PAPER);
        reply.set(DataComponents.CUSTOM_NAME,line("signature",who.name()));
        reply.set(DataComponents.LORE,new ItemLore(List.of(line("note."+given.id()))));
        var contents=switch(given){
            case FLARES -> List.of(reply,new ItemStack(Items.WIND_CHARGE,8),new ItemStack(Items.PHANTOM_MEMBRANE,2));
            case APPLE -> List.of(reply,new ItemStack(Items.HONEY_BOTTLE,2),new ItemStack(Items.GOLDEN_CARROT,6));
            case REINS -> List.of(reply,new ItemStack(Items.LEAD,2),new ItemStack(Items.GOLDEN_APPLE));
            case COMPASS -> List.of(reply,new ItemStack(Items.ENDER_PEARL,4),new ItemStack(Items.FIREWORK_ROCKET,8));
        };
        var sack=new ItemStack(Items.DYED_BUNDLE.pink());
        sack.set(DataComponents.BUNDLE_CONTENTS,McBlocksAndItems.bundleWith(null,contents));
        return sack;
    }
    static Component open(ServerPlayer p,Mob courier,TamiRecord plan){
        if(!plan.equals(read(p)))return line("changed");
        var next=plan.thank(Life.identity(courier),RoadTale.day(p),tick(p));
        if(next==plan)return line("changed");
        int space=slot(p,null);
        if(space<0)return line("room");
        var packet=bundle(plan);
        save(p,next);
        p.getInventory().setItem(space,packet);
        p.inventoryMenu.broadcastChanges();
        var goods=plan.parcel().orElseThrow().gift().supply();
        memory(courier,p,GIFT,"parcel."+goods.id());
        p.level().playSound(null,courier.blockPosition(),SoundEvents.WOOL_PLACE,SoundSource.NEUTRAL,.4F,1.07F);
        return line("thanks."+goods.id());
    }
}
