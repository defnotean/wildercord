package dev.wildercord.folk;

import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.folk.MossSleeve.*;

/** No action key is captured. The wearer has to hold a satchel in
 * free fall first, then press crouch. Never edit fall damage or velocity. */
final class MossWatch {
    private MossWatch(){}
    static final int FLOAT=100;
    private static final class Sample {
        boolean armed;
        int cold;
        long tick=-1;
    }
    private static final Map<ServerPlayer,Sample> LIVE=new WeakHashMap<>();
    static void init(){
        ServerTickEvents.START_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var seam=read(p);
                if(seam==null || !seam.fitted())continue;
                var probe=LIVE.computeIfAbsent(p,key->new Sample());
                probe.cold=p.getTicksFrozen();
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var probe=LIVE.get(p);
                if(probe!=null)step(p,probe);
            }
        });
    }

    static boolean pull(boolean armed,boolean pressed,double fall){
        return armed && pressed && Double.isFinite(fall) && fall>=4;
    }
    static boolean fresh(int before,int after,int limit){
        return before>=0 && before<limit && after==before+1;
    }
    private static boolean snow(ServerPlayer p){
        return p.isInPowderSnow && (p.level().getBlockState(p.blockPosition()).is(Blocks.POWDER_SNOW)
            || p.level().getBlockState(p.blockPosition().above()).is(Blocks.POWDER_SNOW));
    }
    private static boolean safe(ServerPlayer p){
        return RoadCompany.visitor(p) && !p.getAbilities().flying && !p.isPassenger() && !p.isSleeping()
            && !Duels.inDuel(p) && !Duels.hurtRecently(p);
    }
    private static boolean descending(ServerPlayer p){
        return !p.onGround() && !p.onClimbable() && !p.isFallFlying() && !p.isInWater() && !p.isInLava()
            && !p.isInPowderSnow && !p.isUsingItem() && !p.hasEffect(MobEffects.SLOW_FALLING) &&
            !p.hasEffect(MobEffects.LEVITATION) && p.fallDistance>0;
    }
    private static void step(ServerPlayer p,Sample probe){
        if(QuiltFire.at(p)==null)MossRest.clear(p);
        var seam=read(p);
        long now=p.level().getGameTime();
        boolean prior=probe.armed && probe.tick==now-1;
        probe.armed=false;
        probe.tick=now;
        if(seam==null || !seam.fitted())return;

        // Only repay a single new vanilla increment on this physical
        // snow tile. Don't clear previous frost or a spell's added ticks.
        if(seam.warmth()>0 && fresh(probe.cold,p.getTicksFrozen(),p.getTicksRequiredToFreeze())
                && snow(p) && safe(p) && wearing(p,seam)){
            p.setTicksFrozen(probe.cold);
            var next=seam.use(false);
            save(p,next);
            if(next.warmth()==0 || next.warmth()%300==299)p.sendOverlayMessage(balance(next));
            return;
        }
        if(seam.falls()==0 || !(p.getMainHandItem().is(Postbag.CASE) || p.getOffhandItem().is(Postbag.CASE))
            || !descending(p) || !safe(p) || !Knock.peaceful(p))return;
        boolean pressed=p.isShiftKeyDown();
        probe.armed=!pressed;
        if(!pull(prior,pressed,p.fallDistance) || !wearing(p,seam) ||
                !p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,FLOAT,0,false,false,true)))return;
        var next=seam.use(true);
        save(p,next);
        p.level().playSound(null,p.blockPosition(),SoundEvents.WOOL_PLACE,SoundSource.PLAYERS,.67F,.72F);
        p.level().sendParticles(ParticleTypes.POOF,p.getX(),p.getY()+.27,p.getZ(),6,.28,.13,.28,.035);
        p.sendOverlayMessage(text("float",next.falls()));
    }
}
