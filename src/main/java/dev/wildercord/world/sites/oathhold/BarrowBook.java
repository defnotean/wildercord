package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** Each two-bit entry records a spare at the stall (0), with either
 * neighbour (1 or 2) or in the visitor's care (3). A latecomer on a
 * server can still make a different choice and see the other outcome. */
public final class BarrowBook {
    private BarrowBook(){}
    private static final class Data {
        static final AttachmentType<Long> GIFTS=AttachmentRegistry.create(Wildercord.id("last_piece"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static AttachmentType<Long> day(String name){
            return AttachmentRegistry.create(Wildercord.id(name+"_barrow"),b->b.persistent(Codec.LONG).copyOnDeath());
        }
        static final List<AttachmentType<Long>> DAYS=List.of(day("clock"),day("lists"),day("abbey"),day("harbor"));
        static void init(){}
    }
    static void init(){Data.init();}
    public static long book(Player p){return p.getAttachedOrElse(Data.GIFTS,0L);}
    public static int state(long page,int block){
        return block<0 || block>=31?0:(int)(page>>>(block*2))&3;
    }
    static boolean delivered(int state){return state==1 || state==2;}
    static long advance(long old,BarrowFolk person,int action){
        int n=person.block();
        if(n<0 || n>=31)return old;
        int before=state(old,n),after=before;
        if(person.seller()){
            if(action==1 && before==0)after=3;
            if(action==2 && before==3)after=0;
        }else if(action==3 && before==3)after=person.part();
        return old^((long)(before^after)<<(n*2));
    }
    public static int helped(long page,int ward){
        int count=0;
        for(var person:BarrowFolk.ALL)if(person.seller() && (ward<0 || ward==person.ward()) &&
            delivered(state(page,person.block())))count++;
        return count;
    }
    static String reward(int i){
        return switch(i){
            case 0->"Speed II";
            case 1->"Haste II";
            case 2->"Night Vision";
            default->"Dolphin's Grace";
        };
    }
    public static boolean available(ServerPlayer p,int i){
        return helped(book(p),i)>0 && p.getAttachedOrElse(Data.DAYS.get(i),Long.MIN_VALUE)<TournamentPrizes.day(p);
    }
    static boolean nearby(OathholdCitizen who,ServerPlayer p){
        var r=who.barrow();
        if(r==null || !SeventhPane.valid(p) || !who.willing(p) || who.level()!=p.level() ||
           !who.isAlive() || who.distanceToSqr(p)>36 || !p.hasLineOfSight(who))return false;
        var a=who.workplace();
        var h=OathholdLaw.chart(p.level(),a).orElse(null);
        return h!=null && a.closerToCenterThan(who.position(),r.post().tether()+1)
            && a.equals(new BlockPos(h.originX()+r.post().lx(),h.baseY()+1,h.originZ()+r.post().lz()));
    }
    static void choose(ServerPlayer p,OathholdCitizen actor,int route){
        var r=actor.barrow();
        long before=book(p),after=advance(before,r,route);
        int ward=r.ward();
        if(before!=after){
            p.setAttached(Data.GIFTS,after);
            if(delivered(state(after,r.block()))){
                p.giveExperiencePoints(24);
                PocketMarket.lead(p,r);
                p.level().playSound(null,actor.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.NEUTRAL,.61F,1.08F);
                say(p,r.name()+"   ·   24 XP   ·   "+helped(after,-1)+" gifts. Ask any cart on "+r.street()+" for "+reward(ward)+".");
            }else say(p,r.tale().keeper()+"   ·   "+(route==1?"Find "+r.person(1).name()+" or "+r.person(2).name()+". /adventurer carts":"Safe on the cart again."));
        }
        if(route!=4 || !r.seller() || !available(p,ward))return;
        p.setAttached(Data.DAYS.get(ward),TournamentPrizes.day(p));
        var effect=switch(ward){
            case 0->MobEffects.SPEED;
            case 1->MobEffects.HASTE;
            case 2->MobEffects.NIGHT_VISION;
            default->MobEffects.DOLPHINS_GRACE;
        };
        p.addEffect(new MobEffectInstance(effect,3600,ward<2?1:0));
        p.level().playSound(null,actor.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.NEUTRAL,.71F,1.14F);
    }

    // Report the closest unfinished call on each street, prioritising
    // gifts in hand. No chunk lookup is needed for someone far away.
    static int guide(ServerPlayer p){
        long page=book(p);
        var h=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        say(p,"Last on the Cart   ·   "+helped(page,-1)+" gifts. Talk empty-handed. Sneak to trade.");
        for(int i=0;i<4;i++){
            int pending=0;
            BarrowFolk first=null;
            double best=Double.MAX_VALUE;
            BlockPos next=null;
            for(var r:BarrowFolk.ALL){
                if(!r.seller() || r.ward()!=i)continue;
                var a=r.post();
                var b=h==null?null:new BlockPos(h.originX()+a.lx(),h.baseY()+a.ly(),h.originZ()+a.lz());
                int code=state(page,r.block());
                if(code==3)pending++;
                double d=(b==null?r.centre():b.distToCenterSqr(p.position()))+
                    (code==3?0:code==0?1e8:2e8);
                if(d<best){first=r;next=b;best=d;}
            }
            String status=helped(page,i)==0?"":reward(i)+(available(p,i)?" ready   ·   ":" at dawn   ·   ");
            String contact=pending==0?first.name():first.tale().item()+" for "+first.person(1).name()+" or "+first.person(2).name()+
                (pending<2?"":"  (+"+(pending-1)+")");
            say(p,first.street()+"   ·   "+status+contact+(next==null?"":"   ·   "+next.toShortString()));
        }
        return 1;
    }
}
