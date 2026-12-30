package dev.wildercord.world.sites.oathhold;

import dev.wildercord.pet.RuskHound;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Keep the moving pole line out of a seated visitor's personal space.
 * A foot can slide around the nearer corner, never onto an empty step
 * or into another spectator. Vanilla collision still applies. */
final class DanceFloor {
    private DanceFloor(){}
    private static final double ROOM=.134;
    private static boolean seated(Entity p){
        if(!p.isAlive() || p.isSpectator() || !(p instanceof LivingEntity guest))return false;
        return guest instanceof TamableAnimal pet && (pet.isOrderedToSit() || pet.isInSittingPose())
            || guest instanceof RuskHound r && (r.act()==RuskHound.WAIT || r.act()==RuskHound.PAW)
            || guest instanceof Player || guest.isPassenger() || guest.isSleeping();
    }
    static Vec3 step(OathholdCitizen actor,Vec3 stride){
        double limit=stride.horizontalDistance();
        if(limit<.0001)return stride;
        var space=actor.getBoundingBox();
        var level=actor.level();
        var seats=level.getEntities(actor,space.inflate(ROOM+limit,0,ROOM+limit),DanceFloor::seated);
        for(var guest:seats){
            var shift=around(space,guest.getBoundingBox(),stride);
            if(shift==stride)continue;
            var next=space.move(shift);
            if(!level.noCollision(actor,next) || level.noCollision(actor,next.move(0,-.14,0)))return Vec3.ZERO;
            for(var other:seats)if(other!=guest && around(space,other.getBoundingBox(),shift)!=shift)return Vec3.ZERO;
            return shift;
        }
        return stride;
    }
    static Vec3 around(AABB current,AABB guest,Vec3 stride){
        if(current.minY>=guest.maxY || current.maxY<=guest.minY)return stride;
        var obstacle=guest.inflate(ROOM,0,ROOM);
        if(!current.move(stride).intersects(obstacle))return stride;
        // Find the closest face, including the case where somebody sat
        // down mid-step. Preserve separating motion instead of reversing it.
        double west=obstacle.minX-current.maxX, east=current.minX-obstacle.maxX;
        double north=obstacle.minZ-current.maxZ, south=current.minZ-obstacle.maxZ;
        boolean side=max(west,east)>=max(north,south);
        double edge=side?max(west,east):max(north,south);
        double out=side?(west>east?-1:1):(north>south?-1:1);
        double advance=out*(side?stride.x:stride.z);
        double length=stride.horizontalDistance();
        if(advance>0 && edge<0)return stride;
        double normal=edge>=0?-min(edge,length):min(-edge,length);
        double across=side?stride.z:stride.x;
        double offset=side?(current.minZ+current.maxZ-guest.minZ-guest.maxZ)*.5:
                            (current.minX+current.maxX-guest.minX-guest.maxX)*.5;
        double along=copySign(sqrt(max(0,length*length-normal*normal)),
            abs(across)>.23*length?across:offset);
        return side?new Vec3(out*normal,0,along):new Vec3(along,0,out*normal);
    }
}
