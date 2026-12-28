package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.duel.Duels;
import dev.wildercord.party.Parties;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.BellMould.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static java.lang.Math.*;

/** One call protects the traveller, the party and their animals.
 * A bell in the hand is a shortcut. Losing it never loses the benefit.
 * No effect on players in bouts, on the other side of a wall or from
 * an owner who has left the party. */
public final class WatchCall {
    private WatchCall(){}
    private static final class Data {
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("watch_relief"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        UseItemCallback.EVENT.register((p,level,hand)->{
            if(hand!=InteractionHand.MAIN_HAND || !p.isShiftKeyDown() || !p.getMainHandItem().is(Items.BELL)
                    || FifthBell.voices(FifthBell.score(p))==0 || p.isSpectator())return InteractionResult.PASS;
            if(p instanceof ServerPlayer s)use(s);
            return InteractionResult.SUCCESS;
        });
    }
    static int range(int score){return FifthBell.open(score)?18:12;}
    static int rest(int score){return FifthBell.open(score)?2400:4800;}
    static int remaining(long now,long previous,int score){
        long age=now-previous;
        return previous<0 || age<0?0:(int)max(0L,rest(score)-age);
    }
    public static int left(ServerPlayer p){
        return remaining(p.level().getGameTime(),p.getAttachedOrElse(Data.LAST,-1L),FifthBell.score(p));
    }
    static String status(ServerPlayer p){int t=left(p);return t>0?"Ready in "+((t+19)/20)+"s":"Ready";}
    private static boolean eligible(ServerPlayer who){
        return who.isAlive() && !who.isSpectator() && !who.isSleeping() && !Duels.inDuel(who) &&
            !OathholdLaw.isWanted(who) && !OathholdJustice.isImprisoned(who) && !OathholdJustice.isPersecuted(who);
    }
    private static boolean friend(ServerPlayer p,ServerPlayer q){
        return p==q || p.level()==q.level() && Parties.sameParty(p,q) && eligible(q);
    }
    private static boolean attends(ServerPlayer p,LivingEntity a,int reach){
        if(a==p || !a.isAlive() || !a.isAffectedByPotions() || p.distanceToSqr(a)>reach*reach)return false;
        var owner=a instanceof OwnableEntity pet?pet.getRootOwner():a;
        return owner instanceof ServerPlayer q && friend(p,q) && p.hasLineOfSight(a);
    }
    private static void protect(LivingEntity a,int n){
        if(WREN.active(n)){
            a.clearFire();
            a.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,1200,0,false,false));
        }
        if(MOTH.active(n)){
            a.removeEffect(MobEffects.BLINDNESS);
            a.removeEffect(MobEffects.DARKNESS);
            a.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,2400,0,false,false));
        }
        if(LILY.active(n)){
            a.setAirSupply(a.getMaxAirSupply());
            a.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,2400,0,false,false));
        }
        if(HERON.active(n))a.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,600,0,false,false));
        if(FifthBell.open(n))a.addEffect(new MobEffectInstance(MobEffects.REGENERATION,140,0,false,false));
    }
    private static void light(ServerPlayer p,LivingEntity a,int n){
        protect(a,n);
        var l=p.level();
        l.sendParticles(ParticleTypes.END_ROD,a.getX(),a.getY()+.69,a.getZ(),9,.28,.42,.28,.042);
        if(a instanceof ServerPlayer friend && a!=p)
            friend.sendOverlayMessage(Component.literal("The Fifth Bell   ·   "+p.getName().getString()).withStyle(ChatFormatting.GOLD));
    }
    static int use(ServerPlayer p){
        int n=FifthBell.score(p);
        if(FifthBell.voices(n)==0){
            say(p,"Visit the bell makers under a palace stair in Oathhold.   /adventurer bells");
            return 0;
        }
        if(!eligible(p))return 0;
        if(left(p)>0){p.sendOverlayMessage(Component.literal("The Fifth Bell   ·   "+status(p)));return 0;}
        var level=p.level();
        p.setAttached(Data.LAST,level.getGameTime());
        light(p,p,n);
        int reach=range(n),saved=0;
        for(var a:level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach),
                who->attends(p,who,reach))){
            light(p,a,n);
            saved++;
        }
        for(int j=0;j<32;j++){
            double t=PI*j/16;
            level.sendParticles(ParticleTypes.WAX_ON,p.getX()+1.3*cos(t),p.getY()+.47+.24*sin(4*t),
                p.getZ()+1.3*sin(t),1,.035,.063,.035,.046);
        }
        level.playSound(null,p.blockPosition(),SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,.84F,1.14F);
        p.sendOverlayMessage(Component.literal("The Fifth Bell   ·   "+
            (saved==0?"You":saved==1?"You and one friend":"You and "+saved+" friends")+"   ·   "+status(p))
            .withStyle(ChatFormatting.GOLD));
        return 1;
    }
}
