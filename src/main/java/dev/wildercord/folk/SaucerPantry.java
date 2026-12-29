package dev.wildercord.folk;

import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.CookingRules;
import dev.wildercord.cooking.Meals;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.SaucerBook.*;

/** Keep using the existing meal, item, bowl refund, effects and
 * texture. A lesson supplies one seasoning. Nothing rare is eligible. */
final class SaucerPantry {
    private SaucerPantry(){}
    static Item fee(Seat seat){
        return switch(seat){
            case YUKI->Items.BRICK;
            case ODIE->Items.BREAD;
            case FREYA->Items.PAPER;
            case KURO->Items.INK_SAC;
        };
    }
    static Item dish(Seat seat,boolean second){return Meals.MEALS.get(seat.course(second));}
    static Component name(Seat seat,boolean second){return dish(seat,second).getDefaultInstance().getHoverName();}

    static List<CookingRules.Need> pack(Seat seat,boolean second){
        var rule=CookingRules.recipe(seat.course(second));
        if(rule==null || rule.rare() || rule.needs().size()<2)return List.of();
        return rule.needs().subList(0,rule.needs().size()-1);
    }

    static boolean plain(ItemStack stack,Item wanted){
        return !stack.isEmpty() && stack.is(wanted) && stack.getComponentsPatch().isEmpty();
    }
    record Take(int slot,Item item,int count){}
    record Cost(List<Take> items,int bowls){
        boolean commit(ServerPlayer p){
            var inv=p.getInventory();
            var hand=p.getMainHandItem();
            if(!RoadCompany.visitor(p) || bowls>0 && (!plain(hand,Items.BOWL) || hand.getCount()<bowls))return false;
            for(var take:items){
                var stack=inv.getItem(take.slot());
                if(!plain(stack,take.item()) || stack.getCount()<take.count())return false;
            }
            for(var take:items)inv.removeItem(take.slot(),take.count());
            if(bowls>0)hand.shrink(bowls);
            inv.setChanged();
            p.inventoryMenu.broadcastChanges();
            return true;
        }
    }
    static @Nullable Cost single(ServerPlayer p,Item one){
        for(int i=0;i<36;i++)if(plain(p.getInventory().getItem(i),one))return new Cost(List.of(new Take(i,one,1)),0);
        return null;
    }
    static @Nullable Cost price(ServerPlayer p,Seat seat,Visit note,int count){
        if(!plain(p.getMainHandItem(),Items.BOWL))return null;
        if(!note.taught())return single(p,fee(seat));
        if(count<1 || count>2 || count>p.getMainHandItem().getCount())return null;
        var needs=pack(seat,note.second());
        if(needs.isEmpty() || dish(seat,note.second())==null)return null;
        var bill=new ArrayList<Take>();
        int[] held=new int[36];
        for(var need:needs){
            var wanted=BuiltInRegistries.ITEM.getValue(Identifier.parse(need.item()));
            if(wanted==Items.AIR || wanted==Items.BOWL || need.count()<=0)return null;
            int left=need.count();
            for(int i=0;i<36 && left>0;i++){
                var stack=p.getInventory().getItem(i);
                if(!plain(stack,wanted))continue;
                int n=Math.min(left,stack.getCount()-held[i]);
                if(n>0){held[i]+=n;left-=n;}
            }
            if(left>0)return null;
        }
        for(int i=0;i<36;i++)if(held[i]>0)bill.add(new Take(i,p.getInventory().getItem(i).getItem(),held[i]));
        return new Cost(List.copyOf(bill),count);
    }
    static void give(ServerPlayer p,Item item,int count){
        var stack=new ItemStack(item,count);
        if(!p.getInventory().add(stack) && !stack.isEmpty())McEntities.drop(p,stack,false);
        p.inventoryMenu.broadcastChanges();
    }
}
