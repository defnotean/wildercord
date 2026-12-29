package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One measured half-step before a visitor's practice pass. Never chase
 * a moving visitor, force a partner through a wall or alter a live cut. */
final class LessonSpace {
    static final int BEATS=7;
    private final Vec3 start,travel;
    private int beat;
    private boolean planted;
    private long retry;

    /** Test the actual loaded guard. A straight draw and a shoulder
     * feint do not need the same room, even with the same pupil. */
    static boolean crowded(RoadForm form,Vec3 foot,float yaw,AABB guest){
        if(guest.getBottomCenter().subtract(foot).horizontalDistanceSqr()<.85)return true;
        var blade=new BladeSweep(form.actor.weapon(),List.of(LessonGuard.frame(form,form.launch,yaw)),form.actor.scale());
        return blade.hits(foot,guest);
    }

    static Vec3 stride(Vec3 pupil,Vec3 visitor){
        var away=pupil.subtract(visitor).multiply(1,0,1);
        double gap=away.horizontalDistance();
        if(!Double.isFinite(gap) || gap<.54 || gap>=2.42)return Vec3.ZERO;
        return away.scale(Math.clamp(1.58-gap,.21,.71)/gap);
    }
    static float pace(int beat){
        float f=Math.clamp(beat/(float)BEATS,0,1);
        return f*f*(3-2*f);
    }

    LessonSpace(SectMember m,ServerLevel level,ServerPlayer guest){
        start=m.position();
        travel=stride(start,guest.position());
        if(travel==Vec3.ZERO || !safe(m,level,guest,travel))beat=BEATS;
    }

    boolean moving(){return beat<BEATS;}
    boolean unused(){return !planted;}
    void waitForRoom(long now){retry=now+16;}
    boolean waiting(long now){return now<retry;}

    private boolean safe(SectMember m,ServerLevel level,ServerPlayer guest,Vec3 delta){
        if(!m.onGround() || m.isPassenger() || m.isInWater())return false;
        var lane=m.getBoundingBox().expandTowards(delta);
        // A short diagonal stride can cross the meeting of four chunks.
        if(!level.getWorldBorder().isWithinBounds(lane))return false;
        var lo=BlockPos.containing(lane.minX,lane.minY,lane.minZ);
        var hi=BlockPos.containing(lane.maxX,lane.maxY,lane.maxZ);
        for(int x=lo.getX()>>4;x<=hi.getX()>>4;x++)for(int z=lo.getZ()>>4;z<=hi.getZ()>>4;z++)
            if(level.getChunkSource().getChunkNow(x,z)==null)return false;
        if(!level.noCollision(m,lane))return false;
        if(!level.getEntitiesOfClass(LivingEntity.class,lane.inflate(.05),
                e->e!=m && e!=guest && !e.isSpectator() && e.isAlive()).isEmpty())return false;
        // A wall or someone standing below must never count as a floor.
        // Check the centre of each plant before entering a narrow lip.
        for(int i=beat+1;i<=BEATS;i++){
            var sole=start.add(travel.scale(pace(i)));
            var support=new AABB(sole.x-.09,sole.y-.08,sole.z-.09,sole.x+.09,sole.y,sole.z+.09);
            if(!level.getBlockCollisions(m,support).iterator().hasNext()
                    || !level.getFluidState(BlockPos.containing(sole)).isEmpty())return false;
        }
        return true;
    }

    void step(SectMember m,ServerLevel level,ServerPlayer guest){
        var expected=start.add(travel.scale(pace(beat)));
        var goal=start.add(travel.scale(pace(beat+1)));
        var delta=goal.subtract(m.position());
        if(!moving() || expected.distanceToSqr(m.position())>.0004 ||
                guest.position().subtract(m.position()).dot(travel)>=0 || !safe(m,level,guest,delta)){
            beat=BEATS;
            return;
        }
        m.attend(SectDuty.TRAVEL);
        m.move(MoverType.SELF,delta.multiply(1,0,1));
        planted=true;
        beat++;
        if(m.distanceToSqr(goal)>.0004)beat=BEATS;
    }
}
