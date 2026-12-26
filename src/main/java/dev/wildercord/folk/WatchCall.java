package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.town.CaravanRules;
import dev.wildercord.town.Caravans;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.gamerules.GameRules;

/** The lookout answers for the fire at their own post. A successful
 * call belongs to the tower, shared by everyone standing on it. */
public final class WatchCall {
    private WatchCall(){}
    private static final class Data {
        private static final AttachmentType<BlockPos> FIRE=AttachmentRegistry.create(
            Wildercord.id("watch_brazier"),b->b.persistent(BlockPos.CODEC));
        private static final AttachmentType<Long> NEXT=AttachmentRegistry.create(
            Wildercord.id("caravan_due"),b->b.persistent(Codec.LONG));
        private static void init(){}
    }

    static void init(){Data.init();}
    static void station(LivingEntity actor,BlockPos camp){actor.setAttached(Data.FIRE,camp.immutable());}

    static boolean available(long now,long next,boolean lit,boolean traders){
        return traders && lit && now>=next;
    }

    static boolean visibleBank(int fireY,int feetY){
        int road=fireY-18;
        return Math.abs(road-feetY)<=12;
    }

    static String request(ServerPlayer p,LivingEntity actor){
        var level=p.level();
        var pos=actor.getAttached(Data.FIRE);
        if(pos==null || actor.level()!=level || level!=level.getServer().overworld() || RoadHand.look(actor)!=RoadHand.LOOKOUT
                || p.isCreative() || p.isSpectator() || !p.isAlive() || !actor.isAlive() || actor.isSleeping()
                || !p.hasLineOfSight(actor) || p.distanceToSqr(actor)>36 || !pos.closerToCenterThan(p.position(),10)
                || !level.isLoaded(pos))return "away";
        long now=level.getGameTime();
        long next=actor.getAttachedOrElse(Data.NEXT,0L);
        var fire=level.getBlockState(pos);
        boolean lit=fire.is(Blocks.CAMPFIRE) && fire.getValue(CampfireBlock.LIT) && level.getBlockState(pos.below()).is(Blocks.HAY_BLOCK);
        boolean traders=level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS);
        if(!available(now,next,lit,traders))return !traders?"closed":now<next?"already":"cold";
        var driver=Caravans.send(level,p,feet->visibleBank(pos.getY(),feet.getY()) &&
            level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),net.minecraft.core.Direction.UP));
        if(driver==null)return "near";
        actor.setAttached(Data.NEXT,now+CaravanRules.STAY_TICKS);
        level.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,2.2F,.84F);
        for(int y=1;y<=17;y++){
            double u=pos.getX()+.5,v=pos.getY()+y,w=pos.getZ()+.5;
            double dx=Math.cos(y*.82)*.62,dz=Math.sin(y*.82)*.62;
            level.sendParticles(ParticleTypes.FLAME,u+dx,v,w+dz,4,.11,.17,.11,.024);
            level.sendParticles(ParticleTypes.FLAME,u-dx,v,w-dz,4,.11,.17,.11,.024);
            if(y>8)level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,u,v,w,2,.25,.27,.25,.008);
        }
        return "sent";
    }
}
