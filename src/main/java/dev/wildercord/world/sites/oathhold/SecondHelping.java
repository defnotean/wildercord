package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.Meals;
import dev.wildercord.cooking.SchoolDish;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** One page per school. A kitchen address and a way of wrapping, then
 * a seat and its campus seed. Store the person so that on returning
 * from a long journey the cook still calls them by their own name.
 * One transaction per school, regardless of how many carts you visit. */
public record SecondHelping(List<Long> pages){
    static final int KITCHEN=1023,WRAP=1024,SEAT=31<<11,RETURNED=1<<16;
    public static final SecondHelping EMPTY=new SecondHelping(List.of());
    static final Codec<SecondHelping> CODEC=Codec.LONG.listOf().xmap(SecondHelping::new,SecondHelping::pages);
    private static final class Data {
        static final AttachmentType<SecondHelping> BOOK=AttachmentRegistry.create(Wildercord.id("school_kitchens"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static SecondHelping read(Player p){return p==null?EMPTY:p.getAttachedOrElse(Data.BOOK,EMPTY);}
    public SecondHelping{
        List<Long> copy=new ArrayList<>(SchoolDish.ALL.size());
        for(int i=0;i<SchoolDish.ALL.size();i++){
            long page=i<pages.size()?pages.get(i):0;
            var seller=StreetCook.get((int)page&KITCHEN);
            int seat=((int)page&SEAT)>>>11;
            if(seller==null || seller.dish().school!=i)page=0;
            else if(seat==0 || seat>SectCast.ROLL.size())page&=KITCHEN|WRAP;
            else page&=0xffff_ffff_0001_ffffL;
            copy.add(page);
        }
        pages=List.copyOf(copy);
    }
    private long row(SchoolDish d){return pages.get(d.school);}
    public StreetCook source(SchoolDish d){return StreetCook.get((int)row(d)&KITCHEN);}
    public boolean packed(SchoolDish d){return row(d)!=0;}
    public boolean second(SchoolDish d){return (row(d)&WRAP)!=0;}
    public boolean answer(SchoolDish d){return (row(d)&SEAT)!=0;}
    public boolean returned(SchoolDish d){return (row(d)&RETURNED)!=0;}
    public int servings(SchoolDish d){return returned(d)?3:1;}
    public String pupil(SchoolDish d){
        if(!answer(d))return "";
        return SectCast.at((((int)row(d)&SEAT)>>>11)-1).nameIn((int)(row(d)>>>32));
    }
    public int completed(){
        int n=0;
        for(var d:SchoolDish.ALL)if(returned(d))n++;
        return n;
    }
    private SecondHelping with(SchoolDish d,long n){
        var copy=new ArrayList<>(pages);
        copy.set(d.school,n);
        return new SecondHelping(copy);
    }
    SecondHelping wrap(StreetCook cook,boolean b){
        var d=cook.dish();
        return packed(d)?this:with(d,cook.id()|(b?WRAP:0));
    }
    SecondHelping sign(SchoolDish d,int seat,int campus){
        if(!packed(d) || answer(d) || seat<0 || seat>=SectCast.ROLL.size())return this;
        return with(d,row(d)|((long)(seat+1)<<11)|((long)campus<<32));
    }
    SecondHelping home(SchoolDish d){
        return !answer(d) || returned(d)?this:with(d,row(d)|RETURNED);
    }
    public static String deliver(ServerPlayer p,SectMember student,SchoolDish dish){
        var before=read(p);
        if(student.school()!=dish.school)return "";
        var after=before.sign(dish,student.seat(),student.campus());
        if(before==after)return "";
        p.setAttached(Data.BOOK,after);
        tell(p,"Take "+after.pupil(dish)+"'s reply to any "+dish.title+" counter in "+dish.quarter()+".");
        return KitchenTales.of(dish).turn(before.second(dish)).reply();
    }
    static void tell(ServerPlayer p,String line){
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.GOLD));
    }
    private static void portion(ServerPlayer p,SchoolDish d,int n){
        McEntities.placeItemBackInInventory(p,new ItemStack(Meals.STREET.get(d),n));
        p.level().playSound(null,p.blockPosition(),SoundEvents.ITEM_PICKUP,SoundSource.PLAYERS,.67F,1.36F);
    }
    /** The conversation has already checked distance, sight, menu
     * number and interlocutor. Recheck the occupied stall before pay. */
    static boolean ready(ServerPlayer p,OathholdCitizen actor,StreetCook cook){
        if(cook==null || actor.kitchen()!=cook || !actor.isAlive() || !actor.willing(p) || !p.isAlive() ||
            p.isSpectator() || actor.level()!=p.level() || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return false;
        var b=actor.workplace();
        var counter=b.offset(0,0,cook.side());
        return p.level().hasChunkAt(counter) &&
            p.level().getBlockState(counter).is(net.minecraft.world.level.block.Blocks.STRIPPED_MANGROVE_WOOD);
    }
    static boolean act(ServerPlayer p,OathholdCitizen actor,int n){
        var f=actor.kitchen();
        if(!ready(p,actor,f))return false;
        var d=f.dish();
        var before=read(p);
        if(n==KitchenVoice.MORE && before.packed(d)){
            var cost=KitchenTales.ingredient(d);
            var bag=p.getInventory();
            for(int i=0;i<36;i++){
                var stack=bag.getItem(i);
                if(!stack.is(cost) || !ItemStack.isSameItemSameComponents(stack,new ItemStack(cost)))continue;
                stack.consume(1,p);
                bag.setChanged();
                CourtMap.hearing(p);
                portion(p,d,before.servings(d));
                return true;
            }
            return false;
        }
        boolean news=n==KitchenVoice.RETURN;
        if(!news && n!=KitchenVoice.FIRST && n!=KitchenVoice.SECOND)return false;
        var after=news?before.home(d):before.wrap(f,n==KitchenVoice.SECOND);
        if(before==after)return false;
        p.setAttached(Data.BOOK,after);
        CourtMap.hearing(p);
        portion(p,d,news?3:2);
        if(news){
            int done=after.completed();
            boolean last=done==SchoolDish.ALL.size();
            int xp=last?195:45;
            p.giveExperiencePoints(xp);
            if(last)McEntities.placeItemBackInInventory(p,new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
            else if(done%4==0)McEntities.placeItemBackInInventory(p,new ItemStack(Items.GOLDEN_APPLE,2));
            tell(p,"Second Helpings   ·   "+done+" of 16 recipes   ·   "+xp+" XP");
        }
        return true;
    }
}
