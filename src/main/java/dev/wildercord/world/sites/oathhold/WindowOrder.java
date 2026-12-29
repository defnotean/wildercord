package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.WindowScene.*;

/** A pair can share two distinct counters, sometimes even of the same
 * trade. A receipt refers to that window and those people. A replacement
 * neighbour cannot sign for, collect or spend an absent person's order.
 * The maker keeps the actual sample until it changes hands at contact. */
record WindowOrder(UUID maker,UUID visitor,String makerName,String visitorName,BlockPos window,
                   int trade,boolean change,UUID helper,boolean pushed,long agreed,long brought,int stage) {
    static final int WAITING=0,GIVEN=1,RETURNED=2,COLLECTED=3;
    static final Codec<WindowOrder> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("maker").forGetter(WindowOrder::maker),
        UUIDUtil.CODEC.fieldOf("visitor").forGetter(WindowOrder::visitor),
        Codec.string(1,128).fieldOf("maker_name").forGetter(WindowOrder::makerName),
        Codec.string(1,128).fieldOf("visitor_name").forGetter(WindowOrder::visitorName),
        BlockPos.CODEC.fieldOf("window").forGetter(WindowOrder::window),
        Codec.intRange(0,Lane.Use.values().length-1).fieldOf("work").forGetter(WindowOrder::trade),
        Codec.BOOL.fieldOf("second").forGetter(WindowOrder::change),
        UUIDUtil.CODEC.optionalFieldOf("helper",LifeHistory.NONE).forGetter(WindowOrder::helper),
        Codec.BOOL.optionalFieldOf("pushed",false).forGetter(WindowOrder::pushed),
        Codec.LONG.fieldOf("agreed").forGetter(WindowOrder::agreed),
        Codec.LONG.fieldOf("brought").forGetter(WindowOrder::brought),
        Codec.intRange(WAITING,COLLECTED).fieldOf("stage").forGetter(WindowOrder::stage)
    ).apply(i,WindowOrder::new));
    private static final class Book {
        static final AttachmentType<List<WindowOrder>> WORK=AttachmentRegistry.create(Wildercord.id("side_window_work"),
            b->b.persistent(CODEC.listOf(0,2)));
        static void init(){}
    }
    static void init(){Book.init();}
    static List<WindowOrder> of(OathholdCitizen person){
        return person.getAttachedOrElse(Book.WORK,List.of());
    }
    static @Nullable WindowOrder at(OathholdCitizen person,BlockPos desk){
        for(var job:of(person))if(job.window.equals(desk))return job;
        return null;
    }
    private void save(OathholdCitizen person){
        var list=new ArrayList<>(of(person));
        list.removeIf(o->o.window.equals(window));
        list.addFirst(this);
        person.setAttached(Book.WORK,List.copyOf(list));
    }
    // Pre-opening hours up to midnight count towards tomorrow's workday.
    static long day(long sky){return Math.floorDiv(sky+1500,24000);}
    long due(){return agreed+(pushed?2:1);}
    long week(){return brought+7;}
    Lane.Use craft(){return Lane.Use.values()[trade];}
    WindowStory.Plan plan(){return WindowStory.at(craft()).plan(change);}
    String address(){return LaneTrade.at(craft()).sign()+" "+SupperBook.address(window);}
    boolean belongs(UUID seller,UUID customer,Lane.Use work){
        return maker.equals(seller) && visitor.equals(customer) && craft()==work;
    }
    boolean helped(UUID who){return !who.equals(LifeHistory.NONE) && helper.equals(who);}
    WindowScene next(long today){
        if(stage==WAITING && today>=due())return change?REMADE:BRING;
        if(stage==GIVEN && today>=week())return change?RESULT:WEEK;
        return PASSING;
    }
    WindowOrder advance(int progress,long today){
        if(stage>=COLLECTED || progress!=stage+1 || stage==WAITING && today<due()
                || stage==GIVEN && today<week())return this;
        return new WindowOrder(maker,visitor,makerName,visitorName,window,trade,change,helper,pushed,
                agreed,stage==WAITING?today:brought,progress);
    }
    ItemStack sample(){
        var item=plan().sample();
        item.set(DataComponents.LORE,new ItemLore(List.of(Component.literal(address()),
            Component.literal(makerName+" · "+visitorName))));
        return item;
    }
    static int empty(Container inventory){
        for(int slot=0;slot<inventory.getContainerSize();slot++)
            if(inventory.getItem(slot).isEmpty())return slot;
        return -1;
    }
    int find(Container inventory){
        var want=sample();
        for(int slot=0;slot<inventory.getContainerSize();slot++)
            if(ItemStack.isSameItemSameComponents(inventory.getItem(slot),want))return slot;
        return -1;
    }
    boolean pass(Container from,Container to){
        if(from==to || stage!=WAITING || find(to)>=0)return false;
        int take=find(from),slot=empty(to);
        if(take<0 || slot<0)return false;
        var sample=from.removeItem(take,1);
        if(sample.isEmpty())return false;
        to.setItem(slot,sample);
        return true;
    }
    private boolean current(OathholdCitizen a,OathholdCitizen b){
        return a.getUUID().equals(maker) && b.getUUID().equals(visitor) && equals(at(a,window)) && equals(at(b,window));
    }
    private String subject(){return "window/"+craft().name()+"/"+(change?"second":"first");}
    boolean accept(OathholdCitizen a,OathholdCitizen b,@Nullable ServerPlayer listener){
        if(stage!=WAITING || !maker.equals(a.getUUID()) || !visitor.equals(b.getUUID()) || a==b
                || at(a,window)!=null || at(b,window)!=null || of(a).size()>=2 || of(b).size()>=2
                || !helper.equals(listener==null?LifeHistory.NONE:listener.getUUID()))return false;
        int slot=empty(a.getInventory());
        if(slot<0 || find(a.getInventory())>=0 || find(b.getInventory())>=0)return false;
        // A new trade sample is made once, at the real workshop. Missed
        // appointments, full bags and interruptions never mint another.
        a.getInventory().setItem(slot,sample());
        save(a);save(b);
        Life.remember(a,visitor,PROMISE,subject(),listener,0);
        Life.remember(b,maker,pushed?RIVAL:CONFIDENCE,subject(),listener,0);
        if(listener!=null){
            Life.remember(a,helper,pushed?RIVAL:SHARED,subject(),b,0);
            Life.remember(b,helper,pushed?REFUSED:PROMISE,subject(),a,0);
            Life.remember(listener,visitor,pushed?REFUSED:INVITED,subject(),a,0);
        }
        return true;
    }
    boolean deliver(OathholdCitizen a,OathholdCitizen b,long today){
        if(!current(a,b) || !next(today).delivery() || !pass(a.getInventory(),b.getInventory()))return false;
        var given=advance(GIVEN,today);
        given.save(a);given.save(b);
        Life.remember(a,b,KEPT,subject());
        Life.remember(b,a,pushed?REPAIR:SHARED,subject());
        return true;
    }
    boolean returnVisit(OathholdCitizen a,OathholdCitizen b,long today){
        if(!current(a,b) || stage!=GIVEN || today<week() || find(b.getInventory())<0)return false;
        var done=advance(RETURNED,today);
        done.save(a);done.save(b);
        Life.remember(b,a,RETURN,subject());
        Life.remember(a,b,FIRST_SUCCESS,subject());
        return true;
    }
    boolean redeemable(UUID guest,UUID player){
        return stage==RETURNED && visitor.equals(guest) && helped(player) && !pushed;
    }
    boolean give(OathholdCitizen guest,ServerPlayer p,long today){
        if(!redeemable(guest.getUUID(),p.getUUID()) || !equals(at(guest,window))
                || guest.level()!=p.level() || guest.distanceToSqr(p)>16 || !guest.hasLineOfSight(p)
                || !p.hasLineOfSight(guest) || !guest.willing(p) || p.isSpectator() || !p.isAlive())return false;
        var bag=guest.getInventory();
        int slot=find(bag);
        if(slot<0)return false;
        var gift=bag.removeItem(slot,1);
        if(gift.isEmpty())return false;
        // Only this guest owns the last handoff. The maker's copy stays
        // at RETURNED even if they are in an unloaded chunk.
        advance(COLLECTED,today).save(guest);
        McEntities.placeItemBackInInventory(p,gift);
        Life.remember(guest,p,KEPT,subject());
        Life.remember(p,guest,GIFT,subject());
        return true;
    }
}
