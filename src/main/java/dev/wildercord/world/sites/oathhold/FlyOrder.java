package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.network.chat.Component;
import static dev.wildercord.folk.LifeHistory.NONE;

/** The tier keeps one real set of marked supplies in two free slots.
 * On the knotting stroke those stacks become a single named vanilla rod.
 * A visitor can also learn, bring an ordinary rod and pay nothing. */
record FlyOrder(UUID friend,UUID batch,int stock,int report,boolean told){
    static final int LESSON=0,PARTS=1,ROD=2,COLLECTED=3,REFUNDED=4;
    static final Codec<FlyOrder> CODEC=RecordCodecBuilder.<FlyOrder>create(i->i.group(
        UUIDUtil.CODEC.fieldOf("guest").forGetter(FlyOrder::friend),
        UUIDUtil.CODEC.fieldOf("job").forGetter(FlyOrder::batch),
        Codec.intRange(LESSON,REFUNDED).fieldOf("stock").forGetter(FlyOrder::stock),
        Codec.intRange(0,FlyBook.CAUGHT).fieldOf("report").forGetter(FlyOrder::report),
        Codec.BOOL.fieldOf("return").forGetter(FlyOrder::told)
    ).apply(i,FlyOrder::new)).validate(o->!o.friend.equals(NONE) && o.report!=FlyBook.DISPLAY && (o.stock==LESSON)==o.batch.equals(NONE)?
        DataResult.success(o):DataResult.error(()->"Missing fly order"));
    boolean owns(UUID who){return !friend.equals(NONE) && friend.equals(who);}
    FlyOrder notice(){return told?this:new FlyOrder(friend,batch,stock,report,true);}
    FlyOrder report(int result){
        return report!=0 || result<FlyBook.EMPTY || result>FlyBook.CAUGHT?this:
            new FlyOrder(friend,batch,stock,result,told);
    }
    private FlyOrder advance(int target){return new FlyOrder(friend,batch,target,report,told);}

    private static int free(Container bag,int limit,int skip){
        for(int i=0;i<Math.min(limit,bag.getContainerSize());i++)
            if(i!=skip && bag.getItem(i).isEmpty())return i;
        return -1;
    }
    private static boolean matches(ItemStack held,ItemStack sample){
        return !held.isEmpty() && ItemStack.isSameItemSameComponents(held,sample);
    }
    private static int amount(Container pack,Item kind){
        var plain=new ItemStack(kind);
        int count=0;
        for(int i=0;i<Math.min(36,pack.getContainerSize());i++){
            var held=pack.getItem(i);
            if(matches(held,plain))count+=held.getCount();
        }
        return count;
    }
    private static void take(ServerPlayer p,Item kind,int count){
        var bag=p.getInventory();
        var plain=new ItemStack(kind);
        for(int i=0;i<36 && count>0;i++){
            var held=bag.getItem(i);
            if(!matches(held,plain))continue;
            int n=Math.min(count,held.getCount());
            bag.removeItem(i,n);count-=n;
        }
        bag.setChanged();
    }
    private ItemStack tagged(Item kind,int count){
        var item=new ItemStack(kind,count);
        var data=new CompoundTag();
        data.putString("wildercord:tied",batch.toString());
        item.set(DataComponents.CUSTOM_DATA,CustomData.of(data));
        return item;
    }
    ItemStack rod(FlyBook design){
        var rod=tagged(Items.FISHING_ROD,1);
        var story=FlyStory.ALL.get(design.bend());
        rod.set(DataComponents.CUSTOM_NAME,Component.literal(story.name(design.style())));
        var from=story.actor(false).name()+" & "+story.actor(true).name();
        rod.set(DataComponents.LORE,new ItemLore(List.of(Component.literal(from),
            Component.literal("Bell of "+RiverHand.BELLS[design.bend()]))));
        return rod;
    }
    int slot(Container bag,ItemStack piece){
        for(int i=0;i<bag.getContainerSize();i++){
            var item=bag.getItem(i);
            if(item.getCount()==piece.getCount() && matches(item,piece))return i;
        }
        return -1;
    }
    boolean supply(ServerPlayer p,Container shop){
        if(!owns(p.getUUID()) || stock!=PARTS || batch.equals(NONE) || shop==p.getInventory())return false;
        var sticks=tagged(Items.STICK,3);
        var line=tagged(Items.STRING,2);
        int a=free(shop,shop.getContainerSize(),-1),b=free(shop,shop.getContainerSize(),a);
        if(a<0 || b<0 || slot(shop,sticks)>=0 || slot(shop,line)>=0 ||
            amount(p.getInventory(),Items.STICK)<3 || amount(p.getInventory(),Items.STRING)<2)return false;
        take(p,Items.STICK,3);take(p,Items.STRING,2);
        shop.setItem(a,sticks);shop.setItem(b,line);
        return true;
    }
    FlyOrder tie(FlyBook design,Container shop){
        if(stock!=PARTS || design.stage()!=FlyBook.PROMISED)return this;
        int a=slot(shop,tagged(Items.STICK,3)),b=slot(shop,tagged(Items.STRING,2));
        if(a<0 || b<0 || slot(shop,rod(design))>=0)return this;
        shop.setItem(a,rod(design));
        shop.removeItem(b,2);
        return advance(ROD);
    }
    FlyOrder collect(UUID who,FlyBook design,Container shop,Container bag){
        if(!owns(who) || shop==bag || stock!=ROD || design.stage()<FlyBook.TIED)return this;
        int at=slot(shop,rod(design)),to=free(bag,36,-1);
        if(at<0 || to<0)return this;
        bag.setItem(to,shop.removeItem(at,1));
        return advance(COLLECTED);
    }
    FlyOrder undo(UUID who,Container shop,Container bag){
        if(!owns(who) || shop==bag || stock!=PARTS)return this;
        int to=free(bag,36,-1),other=free(bag,36,to);
        int a=slot(shop,tagged(Items.STICK,3)),b=slot(shop,tagged(Items.STRING,2));
        if(a<0 || b<0 || to<0 || other<0)return this;
        shop.removeItem(a,3);shop.removeItem(b,2);
        bag.setItem(to,new ItemStack(Items.STICK,3));bag.setItem(other,new ItemStack(Items.STRING,2));
        return advance(REFUNDED);
    }
}
