package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The leader beckons three real neighbours after the visitor has
 * put the dialogue away. Time belongs to the group. A busy or unloaded
 * performer never teleports across a street to make up the numbers. */
final class CallStep extends Goal {
    private final OathholdCitizen actor;
    final StreetChorus part;
    CallStep(OathholdCitizen actor,StreetChorus part){
        this.actor=actor;
        this.part=part;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    static void start(OathholdCitizen who,ServerPlayer p){
        var first=who.chorus();
        long now=who.level().getGameTime();
        if(first==null || who.chorusTime()>=0 && now-who.chorusTime()<StreetChorus.DURATION)return;
        var a=first.post();
        for(var other:who.level().getEntitiesOfClass(OathholdCitizen.class,who.getBoundingBox().inflate(40,2,40))){
            var role=other.chorus();
            if(role==null || role.crossing()!=first.crossing() || !other.isAlive()
                || other!=who && !other.freeForWork())continue;
            var b=role.post();
            if(!who.workplace().offset(b.lx()-a.lx(),0,b.lz()-a.lz()).equals(other.workplace()))continue;
            if(!other.workplace().closerToCenterThan(other.position(),b.tether()+1))continue;
            other.verse(now);
        }
        p.sendOverlayMessage(net.minecraft.network.chat.Component.literal(first.banner()+"   ·   "+first.street().road));
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public void stop(){
        if(GroundDance.actor(part))GroundEnd.stop(actor);
        actor.getNavigation().stop();
        actor.performance(false);
    }
    private void flourish(long age){
        if(!(actor.level() instanceof ServerLevel level))return;
        if(age==191 || age==86+6*part.part().ordinal()){
            level.sendParticles(ParticleTypes.CHERRY_LEAVES,actor.getX(),actor.getY()+3.34,actor.getZ(),
                age==191?23:12,.84,.64,.84,.1);
            if(part.part()==StreetChorus.Part.CROWN)level.playSound(null,actor.blockPosition(),
                SoundEvents.FIREWORK_ROCKET_TWINKLE,SoundSource.NEUTRAL,.78F,1F);
        }
    }
    @Override public void tick(){
        var home=Vec3.atBottomCenterOf(actor.workplace());
        long now=actor.level().getGameTime(),start=actor.chorusTime(),age=now-start;
        boolean show=start>=0 && age>=0 && age<StreetChorus.DURATION;
        if(GroundDance.actor(part) && GroundEnd.step(actor,part,show))return;
        Vec3 offset=actor.position().subtract(home);
        if(abs(offset.y)>.196 || offset.horizontalDistance()>part.post().tether()+1){
            actor.performance(false);
            if(actor.getNavigation().isDone() || actor.tickCount%26==0)actor.getNavigation().moveTo(home.x,home.y,home.z,.53);
            return;
        }
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        var mark=show?part.show(age):part.move(now);
        if(!show && GroundDance.actor(part))mark=GroundDance.after(part,GroundEnd.frame(actor),mark,now);
        double x=mark.x()-offset.x,z=mark.z()-offset.z;
        double length=hypot(x,z);
        boolean playing=true;
        if(length>.002){
            double scale=min(1,.204/length),toe=scale+.344/length;
            playing=StreetStep.paved(actor.level(),actor.getX()+x*toe,home.y,actor.getZ()+z*toe);
            if(playing)actor.move(MoverType.SELF,new Vec3(x*scale,0,z*scale));
        }
        actor.performance(playing);
        float target=(float)(length>.571?toDegrees(atan2(-x,z)):mark.yaw());
        float yaw=Mth.rotLerp(.34F,actor.getYRot(),target);
        actor.setYRot(yaw);
        actor.setYHeadRot(yaw);
        actor.setYBodyRot(yaw);
        if(playing && show)flourish(age);
    }
}
