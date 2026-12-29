package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static java.lang.Math.*;

/**
 * A breakfast round has two copies of the arrangement. Only a matching
 * pair at the door may hand over a loaf. Elapsed calendar time can record
 * a delay or a missed visit, never an inferred meeting or inventory edit.
 */
record TwoLoaves(UUID other,String name,long ticket,boolean carrying,long agreed,long meet,
                 int span,int state,UUID sponsor){
    static final int DUE=0,LATE=1,GIVEN=2,MISSED=3,AVOIDING=4;
    static final Codec<TwoLoaves> CODEC=RecordCodecBuilder.create(i->i.group(
        UUIDUtil.CODEC.fieldOf("neighbour").forGetter(TwoLoaves::other),
        Codec.string(1,80).fieldOf("name").forGetter(TwoLoaves::name),
        Codec.LONG.fieldOf("ticket").forGetter(TwoLoaves::ticket),
        Codec.BOOL.fieldOf("outbound").forGetter(TwoLoaves::carrying),
        Codec.LONG.fieldOf("agreed").forGetter(TwoLoaves::agreed),
        Codec.LONG.fieldOf("meet").forGetter(TwoLoaves::meet),
        Codec.intRange(1240,4530).fieldOf("span").forGetter(TwoLoaves::span),
        Codec.intRange(0,AVOIDING).fieldOf("state").forGetter(TwoLoaves::state),
        UUIDUtil.CODEC.optionalFieldOf("sponsor",LifeHistory.NONE).forGetter(TwoLoaves::sponsor)
    ).apply(i,TwoLoaves::new));
    boolean active(){return state==DUE || state==LATE;}
    boolean round(long sky){return active() && sky>=meet && sky<meet+span;}
    boolean recent(long sky){return active() || sky<meet+DAY*2L && sky>=agreed;}
    boolean opposite(TwoLoaves b,UUID self,UUID peer){
        return b!=null && active() && b.active() && carrying!=b.carrying &&
            other.equals(peer) && b.other.equals(self) && ticket==b.ticket &&
            meet==b.meet && agreed==b.agreed && span==b.span && sponsor.equals(b.sponsor);
    }
    TwoLoaves close(int outcome){
        return new TwoLoaves(other,name,ticket,carrying,agreed,meet,span,outcome,sponsor);
    }
    TwoLoaves advance(long sky){
        if(!active())return this;
        if(sky<agreed-1200L || sky>=meet+span+(state==DUE?DAY:0))return close(MISSED);
        if(sky>=meet+span)return new TwoLoaves(other,name,ticket,carrying,agreed,meet+DAY,span,LATE,sponsor);
        return this;
    }
    String hour(){return CityHours.clock(floorMod(meet,DAY));}
    String when(long sky){
        long nights=floorDiv(meet,DAY)-floorDiv(sky,DAY);
        if(round(sky))return "right now";
        return (nights<=0?"today":nights==1?"tomorrow":"in "+nights+" days")+" at "+hour();
    }
    static int allowance(int distance){return clamp(1120+distance*16,1240,4530);}
    static boolean canBreak(CityHours.Rhythm clock,long sky,int span){
        int p=clock.phase(sky);
        // Stay out of bed, supper and either edge of a meal. Leave
        // time to walk back before going home for the night.
        if(p<clock.work()+195 || p+span+735>=clock.wakeful())return false;
        int lunch=clock.lunch()+floorMod(clock.salt(sky),421)-210;
        return p+span<lunch-392 || p>=lunch+clock.length()+85;
    }
    static long fit(CityHours.Rhythm out,CityHours.Rhythm back,long sky,int span){
        if(out.authored() || out.essential() || out.watch() || back.authored())return -1;
        // Give the courier a chance to pay for the loaf at the next
        // meal. Some day and night shift pairs have no workable overlap.
        long morning=sky+DAY-out.phase(sky)+out.work()+196;
        for(long t=morning;t<morning+DAY*2;t+=120){
            if(canBreak(out,t,span) && canBreak(back,t,span))return t;
        }
        return -1;
    }
    static boolean plain(ItemStack stack){
        return stack.is(Items.BREAD) && ItemStack.isSameItemSameComponents(stack,new ItemStack(Items.BREAD));
    }
    static int loaves(Container stock){
        int n=0;
        for(int i=0;i<stock.getContainerSize();i++){
            var item=stock.getItem(i);
            if(plain(item))n+=item.getCount();
        }
        return n;
    }
    static int slot(Container stock,boolean empty){
        int free=-1;
        for(int i=0;i<stock.getContainerSize();i++){
            var item=stock.getItem(i);
            if(item.isEmpty()){if(free==-1)free=i;continue;}
            if(plain(item) && (!empty || item.getCount()<stock.getMaxStackSize(item)))return i;
        }
        return empty?free:-1;
    }
    static boolean transfer(Container from,Container to){
        if(from==to)return false;
        int a=slot(from,false),b=slot(to,true);
        if(a<0 || b<0)return false;
        var stack=from.removeItem(a,1);
        if(stack.isEmpty())return false;
        var held=to.getItem(b);
        if(held.isEmpty())to.setItem(b,stack);
        else {held.grow(1);to.setChanged();}
        return true;
    }
}
