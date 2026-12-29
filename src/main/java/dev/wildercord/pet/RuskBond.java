package dev.wildercord.pet;

import com.mojang.serialization.Codec;
import java.util.UUID;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LifeHistory;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

/** The bell is a call, not storage for the animal. A player's second
 * bell sees the same dog, the same dinners and the same rescue clock. */
public record RuskBond(boolean walking,int trust,long supper,long safeAfter,int rescues){
    public static UUID friendOf(UUID owner){
        return UUID.nameUUIDFromBytes(("wildercord.rusk/"+owner).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    public static final int FRIEND=3,FAMILY=7;
    public static final RuskBond PIER=new RuskBond(false,0,-1,0,0);
    static final Codec<RuskBond> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.BOOL.fieldOf("walking").forGetter(RuskBond::walking),
        Codec.intRange(0,FAMILY).fieldOf("trust").forGetter(RuskBond::trust),
        Codec.LONG.fieldOf("supper").forGetter(RuskBond::supper),
        Codec.LONG.fieldOf("safeAfter").forGetter(RuskBond::safeAfter),
        Codec.intRange(0,Integer.MAX_VALUE).fieldOf("rescues").forGetter(RuskBond::rescues)
    ).apply(i,RuskBond::new));

    private static final class Data {
        static final AttachmentType<LifeHistory> MEMORIES=AttachmentRegistry.create(Wildercord.id("rusk_memories"),
            b->b.persistent(LifeHistory.CODEC).copyOnDeath());
        static final AttachmentType<RuskBond> BOOK=AttachmentRegistry.create(Wildercord.id("rusk_companion"),
            b->b.persistent(CODEC).copyOnDeath());
        static final AttachmentType<Boolean> OUT=AttachmentRegistry.create(Wildercord.id("rusk_travelling"),
            b->b.syncWith(ByteBufCodecs.BOOL,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<RuskHound> DOG=AttachmentRegistry.create(Wildercord.id("rusk_here"),b->{});
        static final AttachmentType<Boolean> RETURN=AttachmentRegistry.create(Wildercord.id("rusk_search"),
            b->b.persistent(Codec.BOOL).copyOnDeath());
        static final AttachmentType<Long> RING=AttachmentRegistry.create(Wildercord.id("rusk_call"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    public static RuskBond of(Player p){return p.getAttachedOrElse(Data.BOOK,PIER);}
    public static LifeHistory stories(Player p){return p.getAttachedOrElse(Data.MEMORIES,LifeHistory.EMPTY);}
    static void remember(Player p,LifeHistory next){p.setAttached(Data.MEMORIES,next);}
    public static boolean onRoad(Player p){return p.getAttachedOrElse(Data.OUT,false);}
    void keep(Player p){
        p.setAttached(Data.BOOK,this);
        if(onRoad(p)!=walking)p.setAttached(Data.OUT,walking);
    }
    static void show(Player p){
        boolean active=of(p).walking();
        if(onRoad(p)!=active)p.setAttached(Data.OUT,active);
    }
    public static RuskHound live(Player p){return p.getAttached(Data.DOG);}
    static void attach(Player p,RuskHound dog){p.setAttached(Data.DOG,dog);}
    static void forget(Player p){p.removeAttached(Data.DOG);}
    static void findAfterDeath(Player p){p.setAttached(Data.RETURN,true);}
    static boolean needsSearch(Player p){return p.getAttachedOrElse(Data.RETURN,false);}
    static void cancelSearch(Player p){p.removeAttached(Data.RETURN);}
    static boolean canRing(Player p,long now){
        long then=p.getAttachedOrElse(Data.RING,-100L);
        if(now>=then && now-then<12)return false;
        p.setAttached(Data.RING,now);
        return true;
    }

    RuskBond walk(boolean active){
        return active==walking?this:new RuskBond(active,trust,supper,safeAfter,rescues);
    }
    RuskBond dine(long day){
        if(!walking || day<=supper)return this;
        return new RuskBond(true,Math.min(trust+1,FAMILY),day,safeAfter,rescues);
    }
    public int reach(){return trust>=FAMILY?11:trust>=FRIEND?8:6;}
    int seconds(){return 7+2*trust;}
    int rest(){return 1200-80*trust;}
    RuskBond save(long now,int air,boolean drowning,double distanceSquared){
        if(!walking || !drowning || air>45 || distanceSquared>reach()*reach() || now<safeAfter)return this;
        return new RuskBond(true,trust,supper,now+rest(),rescues<Integer.MAX_VALUE?rescues+1:rescues);
    }
}
