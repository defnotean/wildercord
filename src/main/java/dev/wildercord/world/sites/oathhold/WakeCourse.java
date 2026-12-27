package dev.wildercord.world.sites.oathhold;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Compass heading is shared with the two saddle positions. The rider
 * leads the turn. Don't snap the tail across the camera on an about-face. */
final class WakeCourse {
    private WakeCourse(){}
    static final int MOOR=52;
    static final double FLOOR=1.294;

    static int span(boolean deep){return deep?1800:520;}
    static int rest(boolean deep){return span(deep)+(deep?400:1000);}

    static float steer(float from,float to){
        return from+Mth.clamp(Mth.wrapDegrees(to-from),-7.5F,7.5F);
    }
    static Vec3 step(float heading,float tilt,boolean deep,boolean brake,int tick){
        if(brake || tick<=MOOR)return Vec3.ZERO;
        float pitch=Mth.clamp(tilt,deep?-80:-54,deep?80:54);
        double speed=(deep?.764:.614)*Math.min(1.,(tick-MOOR)/23.);
        return Vec3.directionFromRotation(pitch,heading).scale(speed);
    }
    static Vec3 perch(Vec3 at,float heading,boolean front){
        return at.add(Vec3.directionFromRotation(0,heading).scale(front?.506:-.609)).add(0,FLOOR,0);
    }
    static AABB space(Vec3 at){
        // A full turn with two standing passengers fits inside this box.
        // Include the rise from seated to standing on dismount.
        return AABB.ofSize(at.add(0,1.655,0),2.096,3.29,2.096);
    }
}
