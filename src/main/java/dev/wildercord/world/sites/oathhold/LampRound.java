package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Keep the procession on the assigned stretch of pavement.
 * A visitor may interrupt any step. Use pathfinding for recovery. */
final class LampRound extends Goal {
    final OathholdCitizen actor;
    final Procession role;
    float toward;
    LampRound(OathholdCitizen actor,Procession role){
        this.actor=actor;
        this.role=role;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork() || actor.workingBesideGuest();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        if(role instanceof GuildHand)ProofBook.stop(actor);
        if(role instanceof RiverHand bank)FlyLesson.stop(actor,bank);
        if(role instanceof CourtGuest guest && (guest.hearing()!=null || guest.usher()))HearingSession.stop(actor);
        if(role instanceof LoftFolk f && f.nave())NaveRelay.stop(actor);
        if(role instanceof GateHours gate && gate.atDrum())BridgeTalk.stop(actor);
        if(role instanceof DockHand dock && SecondWick.actor(dock))SecondWick.stop(actor);
        actor.getNavigation().stop();
        actor.atLamp(false);
    }
    @Override public void tick(){
        if(role instanceof GuildHand hand && ProofBook.step(actor,hand))return;
        if(role instanceof RiverHand bank && FlyLesson.step(actor,bank))return;
        if(role instanceof SillFolk maker && (StillWater.step(actor,maker) || BehindTheCurtain.step(actor,maker)))return;
        if(role instanceof Outrider && CompanyWalk.follow(actor))return;
        if(role instanceof RailShift.Tenant watch && RailShift.rest(actor,watch))return;
        if(role instanceof GateHours gate && RailShift.aisle(actor,gate,false))return;
        if(role instanceof CourtGuest guest && (guest.hearing()!=null || guest.usher()) && HearingSession.step(actor,guest))return;
        if(role instanceof LoftFolk f && f.nave() && NaveRelay.step(actor,f))return;
        if(role instanceof GateHours gate && gate.atDrum() && BridgeTalk.step(actor,gate))return;
        if(role instanceof DockHand dock && SecondWick.step(actor,dock))return;
        var home=Vec3.atBottomCenterOf(actor.workplace());
        var q=role instanceof Roundsman f && actor.offDuty()?f.offDuty():role.step(actor.level().getGameTime());
        var offset=actor.position().subtract(home);
        if(abs(offset.y)>.21 || offset.horizontalDistance()>=role.post().tether()
                || role instanceof GateHours f && f.behindTable(offset.x,offset.z)){
            actor.atLamp(false);
            if(actor.tickCount%22==0 || actor.getNavigation().isDone())
                actor.getNavigation().moveTo(home.x,home.y,home.z,.452);
            return;
        }
        if(role instanceof SunBearer f && RoadSalute.play(actor,f,toward))return;
        if(role instanceof GuildHand clerk)q=clerk.catchUp(q,offset.x,offset.z);
        if(role instanceof ButtonFolk f)q=f.catchUp(q,offset.x,offset.z);
        if(role instanceof YardHand f)q=f.catchUp(q,offset.x,offset.z);
        if(role instanceof RingRunner runner)q=runner.catchUp(q,offset.x,offset.z);
        actor.getNavigation().stop();
        actor.setXxa(0);actor.setZza(0);
        double x=q.dx()-offset.x,z=q.dz()-offset.z,r=hypot(x,z);
        if(r>.003){
            double scale=min(1,(role.slow()?.079:.148)/r);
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
        if(r<.173 && role instanceof YardHand f)ParcelWork.visit(actor,f);
        if(r<.183 && role instanceof RelayHand f)StableDrink.visit(actor,f);
        float face=r>.37?(float)toDegrees(atan2(-x,z)):q.yaw();
        float yaw=Mth.rotLerp(.323F,actor.getYRot(),face);
        actor.setYRot(yaw);actor.setYHeadRot(yaw);actor.setYBodyRot(yaw);
    }
}
