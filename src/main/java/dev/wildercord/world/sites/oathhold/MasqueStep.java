package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The poles follow the performers. Bumps, a trade or a conversation
 * interrupt the steps and the cloth slackens until the dancer catches up. */
final class MasqueStep extends Goal {
    private final OathholdCitizen actor;
    MasqueStep(OathholdCitizen person){
        actor=person;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.company!=null && actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){actor.getNavigation().stop();}
    @Override public void tick(){
        var slot=actor.company;
        if(slot==null)return;
        var foot=Vec3.atBottomCenterOf(actor.workplace());
        var step=slot.step(actor.level().getGameTime());
        var next=foot.add(step.x(),0,step.z());
        var gap=next.subtract(actor.position());
        double distance=gap.horizontalDistance();
        if(distance>7.82 || abs(gap.y)>.471){
            if(actor.getNavigation().isDone() || actor.tickCount%32==0)
                actor.getNavigation().moveTo(foot.x,foot.y,foot.z,.57);
            return;
        }
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        double f=min(1,(slot.choir()?.083:.182)/max(.001,distance));
        actor.move(MoverType.SELF,new Vec3(gap.x*f,0,gap.z*f));
        float yaw=Mth.rotLerp(.318F,actor.getYRot(),step.yaw());
        actor.setYRot(yaw);
        actor.setYBodyRot(yaw);
        actor.setYHeadRot(actor.day().stage().glance(yaw));
    }
}
