package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;

/** Per visitor, five marks on each of twelve tally sticks. Two
 * stories, one clerk's entry and the two bits of the final verdict.
 * A server promise, never a client projection, actually pays out. */
public record LastBasket(long ink,long nextMeal){
    public static final LastBasket EMPTY=new LastBasket(0,0);
    private static final int LOTS=MarketHand.STALLS;
    private static final long DAY=24000;
    static final Codec<LastBasket> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("tally").forGetter(LastBasket::ink),
        Codec.LONG.optionalFieldOf("meal",0L).forGetter(LastBasket::nextMeal)
    ).apply(i,LastBasket::new));
    private static final class Data {
        static final AttachmentType<LastBasket> TABLE=AttachmentRegistry.create(Wildercord.id("last_basket"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static LastBasket read(Player p){return p==null?EMPTY:p.getAttachedOrElse(Data.TABLE,EMPTY);}
    public LastBasket{
        ink&=(1L<<(LOTS*5))-1;
        nextMeal=Math.max(0,nextMeal);
    }

    private int page(int lot){return lot<0 || lot>=LOTS?0:(int)(ink>>>(lot*5))&31;}
    public int decision(int lot){return page(lot)>>>3;}
    boolean heard(int lot,int side){return (page(lot)&side)!=0;}
    boolean pageHeard(MarketHand f){
        return f.buyer()?heard(f.lot(),f.bid()):f.role()==CLERK && heard(f.lot(),4);
    }
    boolean both(int lot){return (page(lot)&3)==3;}
    public int count(){
        int count=0;
        for(int i=0;i<LOTS;i++)if(decision(i)!=0)count++;
        return count;
    }
    /** Red or blue when that paddle won a majority. Otherwise
     * both houses weave a gold lining. */
    int panniers(){
        int west=0,east=0;
        for(int i=0;i<LOTS;i++){
            int n=decision(i);
            if(n==0)return 0;
            if(n==1)west++;
            if(n==2)east++;
        }
        return (west>6?1:east>6?2:3)<<17;
    }
    int servings(){return Math.min(4,count()/3);}
    public long waitTicks(long now){return Math.clamp(nextMeal-now,0L,DAY);}
    boolean ready(long now){return servings()>0 && waitTicks(now)==0;}
    LastBasket hear(MarketHand f){
        if(decision(f.lot())!=0)return this;
        int mark=f.role()==CLERK?4:f.bid();
        if(mark==0 || heard(f.lot(),mark))return this;
        return new LastBasket(ink|(long)mark<<(5*f.lot()),nextMeal);
    }
    LastBasket close(MarketHand f,int side){
        int i=f.lot();
        if(f.role()!=SCALES || !both(i) || decision(i)!=0 || side<1 || side>3 ||
            side==3 && !heard(i,4))return this;
        return new LastBasket(ink|(long)side<<(5*i+3),nextMeal);
    }
    LastBasket serve(MarketHand f,long now){
        return f.role()!=SCALES || !ready(now)?this:new LastBasket(ink,now+DAY);
    }
    static LastBasket answer(ServerPlayer p,MarketHand f,int action){
        var b=read(p);
        long now=p.level().getGameTime();
        boolean meal=action==AuctionVoice.MEAL;
        var next=meal?b.serve(f,now):action==AuctionVoice.STORY?b.hear(f):b.close(f,action-AuctionVoice.CONFIRM);
        if(next==b)return b;
        p.setAttached(Data.TABLE,next);
        int i=f.lot();
        if(meal){
            McEntities.placeItemBackInInventory(p,new ItemStack(i<6?Items.COOKED_COD:Items.COOKED_SALMON,b.servings()));
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.BREAD,b.servings()));
            tell(p,"Herring Hall   ·   Supper for "+b.servings());
        }else if(next.decision(i)>0){
            var gift=HerringLots.at(i).forSide(next.decision(i));
            McEntities.placeItemBackInInventory(p,gift.stack());
            boolean last=next.count()==LOTS;
            int xp=last?148:28;
            p.giveExperiencePoints(xp);
            tell(p,"The Last Basket   ·   "+next.count()+" of 12   ·   "+gift.label()+"   ·   "+xp+" XP");
            if(next.servings()>b.servings())tell(p,"Your place at the table   ·   Ask at any scales for "+next.servings()+
                (next.servings()==1?" supper a day.":" suppers a day."));
            if(last)tell(p,"The baker packs your flying boat. A hungry passenger or an injured pet can eat on every crossing.");
            p.level().playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.PLAYERS,.87F,
                .72F+.048F*next.count());
        }else if(next.both(i) && !b.both(i)){
            tell(p,"Both sides heard   ·   See "+f.peer(SCALES).name()+" at the scales or "+f.peer(CLERK).name()+" upstairs.");
        }
        return next;
    }
    private static void tell(ServerPlayer p,String s){
        p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.GOLD));
    }
    static int suggest(long ink){
        var b=new LastBasket(ink,0);
        // Finish an open case first. After the north aisle turn
        // round at the east door and walk back along the south side.
        for(int priority=1;priority>=0;priority--)for(int n=0;n<LOTS;n++){
            int i=n<6?n:17-n;
            if(b.decision(i)==0 && b.page(i)>=priority)return i;
        }
        return 11;
    }
    static MarinerRoute.Stop stop(int i,long ink){
        var b=new LastBasket(ink,0);
        var lot=HerringLots.at(i);
        var scale=MarketHand.by(i,SCALES);
        var a=scale.peer(WEST);
        var e=scale.peer(EAST);
        var p=scale.post();
        int side=b.decision(i);
        String hint;
        if(side>0){
            String chosen=side==1?a.name():side==2?e.name():lot.together();
            hint=chosen+" got your mark. "+(b.servings()==0?"Settle three baskets for daily meals.":
                b.count()<LOTS?"Collect bread and fish at any scales.":"Bread and fish at any scales. The flying boat feeds a passenger too.");
        }else if(b.both(i)){
            hint=b.heard(i,4)?"Tell "+scale.name()+" who gets it. Both bidders can agree to "+lot.together()+".":
                "Ask "+scale.name()+" at the scales to settle. "+scale.peer(CLERK).name()+" has another way, on the gallery above.";
        }else{
            var who=b.heard(i,1)?e:a;
            hint="Hear "+who.name()+" with the "+(who==a?"red":"blue")+" paddle. "+
                (b.heard(i,3)?"Then find the scales.":"Find both bidders in front of the striped awning.");
        }
        return new MarinerRoute.Stop(new BlockPos(p.lx(),p.ly(),p.lz()),lot.name(),hint,side!=0);
    }
}
