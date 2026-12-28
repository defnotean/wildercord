package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Called from the groom's shift. A led, ridden, tamed or frightened
 * horse stays with its own AI. Nothing outside the stall is summoned. */
final class StableDrink {
    private StableDrink(){}
    static String mark(PostHouse house){return "wildercord.post_horse."+house.ordinal();}
    static boolean free(Horse m,PostHouse house){
        return m.entityTags().contains(mark(house)) && m.isAlive() && !m.isTamed() && !m.isPassenger()
            && !m.isVehicle() && !m.isLeashed() && !m.isBaby() && !m.isStanding() && m.hurtTime==0
            && !m.isInWater() && !m.isOnFire() && !m.isNoAi();
    }

    static BlockPos water(BlockPos address,PostHouse h){
        return address.offset(h.x(-15,0)-h.x(-12,0),0,h.z(-15,0)-h.z(-12,0));
    }

    static void visit(OathholdCitizen actor,RelayHand f){
        if(f.clerk() || !(actor.level() instanceof ServerLevel level))return;
        int tick=(int)f.beat(level.getGameTime());
        if(tick<140 || tick>277)return;
        var h=f.house();
        var bowl=water(actor.workplace(),h);
        if(!level.hasChunkAt(bowl) || !level.getBlockState(bowl).is(Blocks.WATER_CAULDRON) ||
                !level.getBlockState(bowl.above()).isAir())return;
        var drink=Vec3.atBottomCenterOf(bowl);
        var across=h.road.face.getCounterClockWise();
        var stall=drink.relative(across,-2.761);
        if(tick==219 && actor.distanceToSqr(drink)<2.56)
            level.playSound(null,bowl,SoundEvents.BUCKET_EMPTY,SoundSource.NEUTRAL,.29F,1.123F);
        var room=AABB.ofSize(stall,4.31,3,4.31);
        for(var horse:level.getEntitiesOfClass(Horse.class,room,v->free(v,h))){
            var diff=horse.position().subtract(drink);
            double u=diff.x*across.getStepX()+diff.z*across.getStepZ();
            double v=diff.x*h.road.face.getStepX()+diff.z*h.road.face.getStepZ();
            if(u< -4.18 || u> -1.091 || abs(v)>1.342 || abs(diff.y)>.23 || !horse.onGround())continue;
            var step=drink.relative(across,-1.696).subtract(horse.position()).multiply(1,0,1);
            horse.getNavigation().stop();
            horse.setXxa(0);
            horse.setZza(0);
            if(step.lengthSqr()>.0036 && !horse.isEating()){
                double speed=min(.079,step.length());
                var motion=step.normalize().scale(speed);
                if(level.noCollision(horse,horse.getBoundingBox().move(motion)))
                    horse.move(MoverType.SELF,motion);
            }
            float angle=Mth.rotLerp(.246F,horse.getYRot(),across.toYRot());
            horse.setYRot(angle);horse.setYHeadRot(angle);horse.setYBodyRot(angle);
            if(tick==241 && step.lengthSqr()<.116 && actor.distanceToSqr(drink)<3.24){
                horse.setEating(true);
                level.playSound(null,bowl,SoundEvents.GENERIC_DRINK.value(),SoundSource.NEUTRAL,.36F,.77F);
            }
            if(tick==277 && horse.isEating())horse.setEating(false);
        }
    }
}
