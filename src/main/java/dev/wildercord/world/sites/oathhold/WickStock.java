package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The inventory owns every loose length of thread. The coat can
 * supply one length only, at the EMPTY to READY transition. */
final class WickStock {
    private WickStock(){}
    static boolean thread(ItemStack stack){
        return stack.is(Items.STRING) && ItemStack.isSameItemSameComponents(stack,new ItemStack(Items.STRING));
    }
    static int slot(Container bag,boolean deposit){
        int empty=-1;
        int end=bag instanceof Inventory p?p.getNonEquipmentItems().size():bag.getContainerSize();
        for(int i=0;i<end;i++){
            var item=bag.getItem(i);
            if(item.isEmpty()){
                if(empty<0 && bag.canPlaceItem(i,new ItemStack(Items.STRING)))empty=i;
            }else if(thread(item) && (!deposit ||
                    item.getCount()<bag.getMaxStackSize(item) && bag.canPlaceItem(i,item)))return i;
        }
        return deposit?empty:-1;
    }
    private static void put(Container bag,int n,ItemStack thread){
        var old=bag.getItem(n);
        if(old.isEmpty())bag.setItem(n,thread);
        else {old.grow(1);bag.setChanged();}
    }
    static boolean transfer(Container from,Container to){
        if(from==to)return false;
        int take=slot(from,false),give=slot(to,true);
        if(take<0 || give<0)return false;
        var thread=from.removeItem(take,1);
        if(thread.isEmpty())return false;
        put(to,give,thread);
        return true;
    }
    static boolean prepare(WickDay d,Container diver){
        if(d.hand()!=WickDay.EMPTY || d.result()==WickDay.PENDING)return false;
        if(d.result()==WickDay.CLEAN)return slot(diver,false)>=0;
        int pocket=slot(diver,true);
        if(pocket<0)return false;
        put(diver,pocket,new ItemStack(Items.STRING));
        return true;
    }
    static boolean use(Container bag){
        int take=slot(bag,false);
        return take>=0 && !bag.removeItem(take,1).isEmpty();
    }
}
