package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.FluidTags;

/** The open pool is a waystation before the reefs. Only the time of
 * the last benefit persists. Leaving early ends this particular soak. */
final class LongBreath {
    private LongBreath(){}
    static final int SOAK=100,DAY=24000;

    static boolean inside(int x,int z){
        int dx=Math.abs(x-ShellBaths.X),dz=Math.abs(z-(ShellBaths.Z+30));
        return dx<9 && dz<6 && dx+dz<13;
    }

    static int elapsed(long now,long start,long used){
        if(used>=0 && now>=used && now-used<DAY)return -1;
        if(start<0 || now<start)return 0;
        return (int)Math.min(SOAK,now-start);
    }

    private record Visits(AttachmentType<Long> start,AttachmentType<Long> served){}

    static void init(){
        var visits=new Visits(AttachmentRegistry.create(Wildercord.id("bath_start")),
            AttachmentRegistry.create(Wildercord.id("last_bath"),b->b.persistent(Codec.LONG).copyOnDeath()));
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers())tick(visits,p,s.overworld().getGameTime());
        });
    }

    private static boolean pool(ServerPlayer player){
        var level=player.level();
        var pos=player.blockPosition();
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null || player.getY()<city.baseY()-1.1 || player.getY()>=city.baseY()
            || !inside(pos.getX()-city.originX(),pos.getZ()-city.originZ()))return false;
        var at=new BlockPos(pos.getX(),city.baseY()-1,pos.getZ());
        var bed=level.getBlockState(at.below());
        return level.getFluidState(at).is(FluidTags.WATER) && (bed.is(Blocks.PRISMARINE_BRICKS) || bed.is(Blocks.SEA_LANTERN));
    }

    private static void tick(Visits visits,ServerPlayer player,long now){
        long start=player.getAttachedOrElse(visits.start,-1L);
        if(start<0 && (now%10!=0 || !player.isInWater()))return;
        if(!player.isAlive() || player.isSpectator() || !player.isInWater() || !pool(player)){
            if(start>=0)player.removeAttached(visits.start);
            return;
        }
        int time=elapsed(now,start,player.getAttachedOrElse(visits.served,-1L));
        if(time<0)return;
        if(time==0){
            player.setAttached(visits.start,now);
            player.sendOverlayMessage(Component.literal("Warm water rises through the tiles. Rest here for five seconds.").withStyle(ChatFormatting.AQUA));
        }
        if(time%10==0)player.level().sendParticles(ParticleTypes.BUBBLE_COLUMN_UP,player.getX(),
            player.getY()+.4,player.getZ(),6,.32,.1,.32,.05);
        if(time<SOAK)return;
        player.removeAttached(visits.start);
        player.setAttached(visits.served,now);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,200,0,true,false,true));
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,4800,0,true,false,true));
        player.sendOverlayMessage(Component.literal("A long breath. You can breathe under water for four minutes.").withStyle(ChatFormatting.GOLD));
    }
}
