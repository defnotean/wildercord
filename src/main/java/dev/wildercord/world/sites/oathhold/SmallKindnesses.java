package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;
import static dev.wildercord.world.sites.oathhold.GiftList.*;

public final class SmallKindnesses {
    private SmallKindnesses(){}
    private static final class Data {
        static final AttachmentType<GiftList> GIFTS=AttachmentRegistry.create(Wildercord.id("small_kindnesses"),
            b->b.persistent(GiftList.SAVE).copyOnDeath().syncWith(GiftList.WIRE,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();ThreadBook.init();StillWater.init();}
    public static GiftList list(Player p){return p==null?EMPTY:p.getAttachedOrElse(Data.GIFTS,EMPTY);}
    static void write(ServerPlayer p,GiftList old,GiftList now,SillFolk f){
        if(old==now)return;
        p.setAttached(Data.GIFTS,now);
        if(now.complete(f.pair()) && !old.complete(f.pair())){
            p.giveExperiencePoints(20);
            String shops=f.friend(0).first()+" and "+f.friend(1).first();
            say(p,Household.get(f).title()+"   ·   "+now.count()+" / 44   ·   +20 XP");
            say(p,"A wind wheel at both windows. Crouch to shop with "+shops+" for signed keepsakes and one emerald off.");
            FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.47F,1.374F);
        }
    }

    // Apply only to this customer's freshly built offers. Leave all
    // buybacks, one-emerald trades and unrelated houses as they were.
    static boolean friend(GiftList gifts,SillFolk f){
        return !f.buyer() && gifts.complete(f.pair());
    }
    static boolean discount(boolean emerald,int count,int diff){return emerald && count>1 && diff==0;}
    static boolean rates(MerchantOffers offers,GiftList gifts,SillFolk f){
        if(!friend(gifts,f))return false;
        for(var o:offers){
            var cost=o.getBaseCostA();
            if(discount(cost.is(Items.EMERALD),cost.getCount(),o.getSpecialPriceDiff()))
                o.addToSpecialPriceDiff(-1);
        }
        return true;
    }
    static SillFolk closest(GiftList b,double x,double z,double t){
        SillFolk best=null;
        double cost=Double.POSITIVE_INFINITY;
        for(var f:SillFolk.ALL){
            int p=f.pair(),step=b.page(p);
            if(step==DONE || f.buyer()!=(step==0 || b.idea(p)>=0))continue;
            if(step==RETRY && f.seat()!=Household.get(f).answer())continue;
            var spot=f.step(t);
            double dx=f.post().lx()+.5+spot.dx()-x,dz=f.post().lz()+.5+spot.dz()-z;
            double score=dx*dx+dz*dz;
            if(score<cost){cost=score;best=f;}
        }
        return best;
    }
    static int show(ServerPlayer p){
        var b=list(p);
        var town=WingForge.city(p);
        var f=closest(b,town==null?0:p.getX()-town.getX(),town==null?0:p.getZ()-town.getZ(),p.level().getGameTime());
        say(p,"Small kindnesses   ·   "+b.count()+" / 44   ·   "+2*b.count()+" friendly windows");
        if(f==null){say(p,"A wind wheel for every window in the lower city.");return 1;}
        var h=Household.get(f);
        int idea=b.idea(f.pair());
        String task=idea>=0?"Suggest "+h.offer(idea).name()+" to ":f.buyer()?"Ask about a gift. Find ":"Ask for advice from ";
        var pos=f.post();
        var d=f.step(p.level().getGameTime());
        say(p,h.title()+"   ·   "+task+f.name()+" ("+f.job().title+")"+
            (town==null?" in Oathhold.":"   ·   "+town.offset(pos.lx()+(int)Math.round(d.dx()),pos.ly(),pos.lz()+(int)Math.round(d.dz())).toShortString()));
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("gifts").then(Knock.command()).executes(c->show(c.getSource().getPlayerOrException()));
    }
}
