package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** A missed appointment stays missed. The pair walk back by
 * separate paths and try again on the next round. */
final class WaterCarriers extends Goal {
    private final OathholdCitizen actor;
    final Gardener role;
    WaterCarriers(OathholdCitizen actor,Gardener role){
        this.actor=actor;
        this.role=role;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        actor.getNavigation().stop();
        actor.gardening(false);
    }
    private void share(long now){
        var friend=role.other();
        var p=role.post();
        var q=friend.post();
        var home=actor.workplace().offset(q.lx()-p.lx(),0,q.lz()-p.lz());
        var guest=friend.step(now);
        var position=Vec3.atBottomCenterOf(home).add(guest.dx(),0,guest.dz());
        for(var other:actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(2.6,.56,2.6),
            c->c.gardener()==friend && c.workplace().equals(home) && c.freeForWork() && c.tending())){
            if(other.distanceToSqr(position)>.08 || !other.hasLineOfSight(actor))continue;
            actor.watered(now);
            other.watered(now);
            break;
        }
    }
    @Override public void tick(){
        var home=Vec3.atBottomCenterOf(actor.workplace());
        long now=actor.level().getGameTime();
        var mark=role.step(now);
        var offset=actor.position().subtract(home);
        if(abs(offset.y)>.196 || offset.horizontalDistance()>role.post().tether()+1){
            actor.gardening(false);
            if(actor.getNavigation().isDone() || actor.tickCount%26==0)
                actor.getNavigation().moveTo(home.x,home.y,home.z,.53);
            return;
        }
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        double x=mark.dx()-offset.x,z=mark.dz()-offset.z;
        double distance=hypot(x,z);
        if(distance>.002){
            double scale=min(1,.183/distance),toe=scale+.344/distance;
            if(StreetStep.paved(actor.level(),actor.getX()+x*toe,home.y,actor.getZ()+z*toe))
                actor.move(MoverType.SELF,new Vec3(x*scale,0,z*scale));
        }
        actor.gardening(distance<.42);
        float aim=(float)(distance>.51?toDegrees(atan2(-x,z)):mark.yaw());
        float turn=Mth.rotLerp(.37F,actor.getYRot(),aim);
        actor.setYRot(turn);
        actor.setYHeadRot(turn);
        actor.setYBodyRot(turn);
        if(!role.keeper() && role.local(now)==Gardener.MEET && distance<.22)share(now);
    }
}
