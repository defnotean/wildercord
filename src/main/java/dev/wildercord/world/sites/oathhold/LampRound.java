package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Stay between the pews and respect the procession's clear aisle.
 * A visitor may interrupt any step. Use pathfinding for recovery. */
final class LampRound extends Goal {
    final OathholdCitizen actor;
    final LoftFolk role;
    LampRound(OathholdCitizen actor,LoftFolk role){
        this.actor=actor;
        this.role=role;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        actor.getNavigation().stop();
        actor.atLamp(false);
    }
    @Override public void tick(){
        var home=Vec3.atBottomCenterOf(actor.workplace());
        var q=role.step(actor.level().getGameTime());
        var offset=actor.position().subtract(home);
        if(abs(offset.y)>.21 || offset.horizontalDistance()>=role.post().tether()){
            actor.atLamp(false);
            if(actor.tickCount%22==0 || actor.getNavigation().isDone())
                actor.getNavigation().moveTo(home.x,home.y,home.z,.452);
            return;
        }
        actor.getNavigation().stop();
        actor.setXxa(0);actor.setZza(0);
        double x=q.dx()-offset.x,z=q.dz()-offset.z,r=hypot(x,z);
        if(r>.003){
            double scale=min(1,(role.trade().pew()?.079:.148)/r);
            double step=scale+.341/r;
            if(StreetStep.paved(actor.level(),actor.getX()+x*step,home.y,actor.getZ()+z*step))
                actor.move(MoverType.SELF,new Vec3(x*scale,0,z*scale));
            else if(actor.tickCount%26==0){
                actor.atLamp(false);
                actor.getNavigation().moveTo(home.x,home.y,home.z,.41);
                return;
            }
        }
        actor.atLamp(r<.37);
        float face=r>.37?(float)toDegrees(atan2(-x,z)):q.yaw();
        float yaw=Mth.rotLerp(.323F,actor.getYRot(),face);
        actor.setYRot(yaw);actor.setYHeadRot(yaw);actor.setYBodyRot(yaw);
    }
}
