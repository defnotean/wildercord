package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.WayBanner;
import dev.wildercord.aura.world.SectMember;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;

/** One cutting worn at a time, one shade per dawn across the whole
 * garden. The healing follows the traveller for six to thirteen beats.
 * A second traveller can see the flower but not its owner's book. */
public final class GardenShade {
    private GardenShade(){}
    private static final class Data {
        static final AttachmentType<Integer> CUT=AttachmentRegistry.create(Wildercord.id("garden_sprig"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> DAY=AttachmentRegistry.create(Wildercord.id("garden_last_day"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Long> SHADE=AttachmentRegistry.create(Wildercord.id("garden_shade"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }
    public static int stem(Player p){return p.getAttachedOrElse(Data.CUT,0);}
    public static long active(Player p){return p.getAttachedOrElse(Data.SHADE,0L);}
    public static long started(long active){return (active>>>9)-1L;}
    public static int colour(long active){return (int)active&31;}
    public static int beats(long active){return (int)(active>>>5)&15;}
    static int code(GardenStreet a,boolean rain){return 2*a.index()+(rain?2:1);}
    public static boolean rain(int code){return (code&1)==0;}
    public static GardenStreet street(int code){
        if(code<1 || code>16)return null;
        for(var a:GardenStreet.ALL)if(a.index()==(code-1)/2)return a;
        return null;
    }
    private static Holder<MobEffect> benefit(GardenStreet a){
        return switch(a){
            case LILAC->MobEffects.SLOW_FALLING;
            case APRICOT->MobEffects.SPEED;
            case CINDER->MobEffects.FIRE_RESISTANCE;
            case STONE->MobEffects.HASTE;
            case ASTER->MobEffects.NIGHT_VISION;
            case KESTREL->MobEffects.JUMP_BOOST;
            case POOL->MobEffects.WATER_BREATHING;
            case MINT->MobEffects.RESISTANCE;
        };
    }
    static String gift(GardenStreet a,boolean rain){
        String favour=switch(a){
            case LILAC->"Slow Falling";
            case APRICOT->"Speed";
            case CINDER->"Fire Resistance";
            case STONE->"Haste";
            case ASTER->"Night Vision";
            case KESTREL->"Jump Boost";
            case POOL->"Water Breathing";
            case MINT->"Resistance";
        };
        return favour+(rain?" for 45s in a four-block circle":" for 25s in a seven-block circle");
    }
    private static String title(int k){
        var a=street(k);
        return a==null?"Pick a flower with /adventurer garden wear.":a.strain(rain(k))+"   ·   "+gift(a,rain(k));
    }
    static void status(ServerPlayer p){
        say(p,title(stem(p))+"   ·   /adventurer garden shade"+
            (ready(p)?" ready":" at dawn")+"   ·   /adventurer garden hide");
    }
    static int hide(ServerPlayer p){
        p.removeAttached(Data.CUT);
        say(p,"Pressed safely between the pages.   ·   /adventurer garden wear");
        return 1;
    }
    static int wear(ServerPlayer p,GardenStreet a){
        int k=state(page(p),a);
        if(!bloom(k)){
            say(p,a.name+"   ·   "+hint(page(p),a,roads(p)));
            return 0;
        }
        p.setAttached(Data.CUT,code(a,wet(k)));
        status(p);
        return 1;
    }
    private static boolean ready(ServerPlayer p){
        return active(p)==0 && p.getAttachedOrElse(Data.DAY,Long.MIN_VALUE)<TournamentPrizes.day(p);
    }
    private static boolean eligible(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() &&
            !OathholdJustice.isImprisoned(p) && !OathholdJustice.isPersecuted(p) && !OathholdLaw.isWanted(p)
            && !dev.wildercord.duel.Duels.inDuel(p) && !dev.wildercord.aura.world.DuelistDuels.inDuel(p);
    }
    static long start(long page,int k,long t){
        var a=street(k);
        if(a==null || !bloom(state(page,a)) || wet(state(page,a))!=rain(k))return 0;
        return ((t+1)<<9)|((5+count(page))<<5)|k;
    }
    static int shade(ServerPlayer p){
        if(!eligible(p)){
            say(p,"Find safety and finish your duel before calling a garden.");
            return 0;
        }
        long action=start(page(p),stem(p),p.level().getGameTime());
        if(action==0 || !ready(p)){
            status(p);
            return 0;
        }
        p.setAttached(Data.DAY,TournamentPrizes.day(p));
        p.setAttached(Data.SHADE,action);
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.88F,1.392F);
        say(p,title(colour(action))+"   ·   "+beats(action)+" healing pulses");
        return 1;
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                long act=active(p);
                if(act!=0)tick(p,act);
            }
        });
    }
    static boolean friend(ServerPlayer p,LivingEntity entity){
        if(entity==p)return true;
        if(entity instanceof ServerPlayer q)return eligible(q) && WayBanner.ally(p,q);
        if(entity instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() instanceof ServerPlayer q)
            return q==p || eligible(q) && WayBanner.ally(p,q);
        return entity instanceof SectMember pupil && pupil.company().with(p) && pupil.company().walking();
    }
    private static void tick(ServerPlayer p,long act){
        long age=p.level().getGameTime()-started(act);
        if(age<0 || age>=beats(act)*20 || !eligible(p)){
            p.removeAttached(Data.SHADE);
            return;
        }
        if(age%20!=10)return;
        int k=colour(act);
        var what=benefit(street(k));
        int reach=rain(k)?4:7,seconds=rain(k)?45:25;
        for(var ally:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach))){
            if(!ally.isAlive() || p.distanceToSqr(ally)>reach*reach || !friend(p,ally)
                || ally!=p && !p.hasLineOfSight(ally))continue;
            if(ally.getHealth()<ally.getMaxHealth())ally.heal(1);
            if(age==10)ally.addEffect(new MobEffectInstance(what,seconds*20,0,false,true));
        }
    }
}
