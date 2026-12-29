package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Grimoire;
import dev.wildercord.cast.WorldResonances;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.WrittenBookContent;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.IdaIndex.*;
import static dev.wildercord.folk.IdaRain.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** A book can be given away. Another reader can read the printed
 * pages but has no access to the original guest's appointment. */
final class IdaAlmanac {
    private IdaAlmanac(){}
    private static final String MARK="wildercord.ink_and_rain";
    private static final AttachmentType<Long> READ=AttachmentRegistry.create(Wildercord.id("calendar_turn"),b->{});
    static void init(){
        UseItemCallback.EVENT.register((who,level,hand)->{
            if(hand!=InteractionHand.MAIN_HAND || !who.isSecondaryUseActive() || who.isSpectator())
                return InteractionResult.PASS;
            ItemStack book=who.getMainHandItem();
            if(!marked(book))return InteractionResult.PASS;
            if(who instanceof ServerPlayer p && tick(p)-p.getAttachedOrElse(READ,-40L)>=25){
                p.setAttached(READ,tick(p));
                var plan=earned(p)?current(p):null;
                p.sendSystemMessage(matches(plan,book)?status(plan,day(p)):line("reader"));
            }
            return InteractionResult.SUCCESS;
        });
    }
    static boolean marked(ItemStack book){
        if(!book.is(Items.WRITTEN_BOOK))return false;
        var data=book.get(DataComponents.CUSTOM_MODEL_DATA);
        return data!=null && data.strings().size()==2 && MARK.equals(data.strings().getFirst());
    }
    static boolean matches(@Nullable IdaIndex plan,ItemStack book){
        return plan!=null && plan.active() && marked(book) &&
            Long.toString(plan.binding()).equals(book.get(DataComponents.CUSTOM_MODEL_DATA).strings().get(1));
    }
    static Component status(IdaIndex plan,long day){
        var w=plan.week().orElseThrow();
        if(w.waiting() || day<w.start())return line("forecast");
        if(w.missed(day))return line("missbook");
        if(w.past(day))return line("closebook",w.candles(),Math.max(0,w.studies()==0?0:w.studyDay()+7-day));
        return line("calendar",w.today(day)+1,plan.room().getX(),plan.room().getZ(),w.candles());
    }
    static ItemStack bind(IdaIndex order){
        var contents=new WrittenBookContent(Filterable.passThrough("Seven Drops"),order.signed()?"Ida":"Tin Cup",0,List.of(
            Filterable.passThrough(line(order.signed()?"book.name":"book.plain")),
            Filterable.passThrough(line("book.weather")),
            Filterable.passThrough(line("book.cake"))),true);
        var book=new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT,contents);
        book.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(List.of(),List.of(),
            List.of(MARK,Long.toString(order.binding())),List.of()));
        return book;
    }
    private static int ingredient(ServerPlayer p,Item plain){
        for(int i=0;i<36;i++){
            var item=p.getInventory().getItem(i);
            if(item.is(plain) && item.getComponentsPatch().isEmpty())return i;
        }
        return -1;
    }
    private static int space(ServerPlayer p,int... paid){
        for(int i:paid)if(p.getInventory().getItem(i).getCount()==1)return i;
        for(int i=0;i<36;i++)if(p.getInventory().getItem(i).isEmpty())return i;
        return -1;
    }
    static int slot(ServerPlayer p,IdaIndex plan,Job job){
        var maker=plan.made(job).orElse(null);
        if(maker==null)return -1;
        var role=IdaWorkshop.role(job);
        var sample=RoadCraft.forHand(role).finish(role,maker.name(),maker.guest());
        for(int i=0;i<36;i++){
            var actual=p.getInventory().getItem(i);
            if(actual.getCount()>=sample.getCount() && ItemStack.isSameItemSameComponents(sample,actual))return i;
        }
        return -1;
    }
    private static void page(OathholdCitizen a){
        a.level().playSound(null,a.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.NEUTRAL,.54F,.95F);
    }
    static Component bake(OathholdCitizen a,ServerPlayer p,IdaIndex plan){
        if(!plan.equals(read(p)) || !plan.home(a.workplace()) || !plan.supplied() || plan.active())return line("changed");
        int stock=slot(p,plan,Job.SHEET),bread=slot(p,plan,Job.BREAD),egg=ingredient(p,Items.EGG),sugar=ingredient(p,Items.SUGAR);
        if(stock<0 || bread<0)return line("missing");
        if(egg<0 || sugar<0)return line("pan");
        var bag=p.getInventory();
        int sheets=RoadCraft.forHand(RoadHand.PAPERMAKER).count();
        int free=bag.getItem(stock).getCount()==sheets?stock:space(p,bread,egg,sugar);
        if(free<0)return line("space");
        var next=plan.bake(day(p),p.getRandom().nextLong()|1L);
        if(next==plan)return line("changed");
        var copy=bind(next);
        save(p,next);
        bag.removeItem(stock,sheets);
        bag.removeItem(bread,1);
        bag.removeItem(egg,1);
        bag.removeItem(sugar,1);
        bag.setItem(free,copy);
        p.inventoryMenu.broadcastChanges();
        memory(a,p,KEPT,"calendar");
        page(a);
        p.sendSystemMessage(status(next,day(p)));
        return line("baked");
    }
    static Component pour(OathholdCitizen a,ServerPlayer p,IdaIndex plan){
        if(!plan.equals(read(p)) || !plan.home(a.workplace()) || !plan.active())return line("changed");
        var next=plan.update(plan.week().orElseThrow().water(day(p)));
        if(next==plan)return line("changed");
        int water=ingredient(p,Items.WATER_BUCKET);
        if(water<0)return line("bucket");
        int free=space(p,water);
        if(free<0)return line("space");
        save(p,next);
        p.getInventory().removeItem(water,1);
        p.getInventory().setItem(free,new ItemStack(Items.BUCKET));
        p.inventoryMenu.broadcastChanges();
        memory(a,p,HELP,"watering");
        p.level().playSound(null,a.blockPosition(),SoundEvents.BUCKET_EMPTY,SoundSource.NEUTRAL,.35F,1.23F);
        return line("poured");
    }
    static Component margin(OathholdCitizen a,ServerPlayer p,IdaIndex plan,int kind){
        if(!plan.equals(read(p)) || !plan.home(a.workplace()) || !plan.active())return line("changed");
        var week=plan.week().orElseThrow();
        var next=week.study(day(p),tick(p));
        if(next==week)return line("later");
        int sheet=ingredient(p,Items.PAPER),ink=ingredient(p,Items.INK_SAC);
        if(sheet<0 || ink<0)return line("cost");
        int space=space(p,sheet,ink);
        Component result;
        if(kind==0){
            var secret=Grimoire.hint(p);
            if(secret==null)return line("readall");
            result=line("clue",Component.literal(secret.riddle()));
        }else if(kind==1){
            var resonance=WorldResonances.hint(p).orElse(null);
            if(resonance==null)return line("readall");
            result=line("resonance",Component.literal(resonance.name()).withColor(resonance.color()),
                Component.literal(resonance.riddle()));
        }else if(kind==2){
            if(space<0)return line("space");
            result=line("blanks");
        }else return line("changed");
        save(p,plan.update(next));
        var bag=p.getInventory();
        bag.removeItem(sheet,1);
        bag.removeItem(ink,1);
        if(kind==2)bag.setItem(space,new ItemStack(WildercordItems.BLANK_RUNE,3));
        p.inventoryMenu.broadcastChanges();
        memory(a,p,TRAINED,"read."+kind);
        page(a);
        if(kind!=2)p.sendSystemMessage(result);
        return result;
    }
}
