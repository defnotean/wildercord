package dev.wildercord.wildlife;

import java.util.UUID;
import net.minecraft.world.phys.Vec3;

/** The turtle's preferred boarding side is stable. Rehearsed returns
 * lengthen its search and a remembered emergency moves the point at
 * which it leaves the surface. The fastest return stays well below
 * the speed of a commanded dive. */
record ReefWatch(int range, int alarm, int waitTicks, double pace, int side) {
    static ReefWatch of(int caution, int loyalty, int patience, int courage, int rides,
                        boolean familiar, boolean rescued, int energy, long seed) {
        int practice = Math.clamp(rides - 1, 0, 5);
        int range = 10 + loyalty / 32 + practice / 2 + (familiar ? 1 : 0);
        int alarm = 104 + caution / 4 + (rescued ? 18 : 0);
        int wait = 72 + patience / 2 + (familiar ? 16 : 0);
        double pace = .147 + courage * .00065 + practice * .005 + (familiar ? .022 : 0);
        if (energy < 22) pace *= .82;
        return new ReefWatch(range, alarm, wait, pace, (seed & 1) == 0 ? 1 : -1);
    }

    static boolean trained(UUID owner, UUID rider, UUID keeper, int rides) {
        return rides > 0 && owner.equals(rider) && owner.equals(keeper);
    }

    boolean alarm(int air, int full, boolean protectedDiver) {
        return !protectedDiver && air < full && air <= Math.min(alarm, full / 2);
    }

    static boolean willing(int trust, int fear, boolean emergency) {
        return emergency || trust >= 0 || fear < 18;
    }

    /** A directly overhead diver gets an approach from their field of view.
     * A horizontal diver gets the nearer shoulder. No banking through them. */
    Vec3 berth(Vec3 at, Vec3 diver, Vec3 look, int shoulder) {
        var normal = at.subtract(diver).multiply(1, 0, 1);
        if (normal.lengthSqr() < .09) normal = look.multiply(1, 0, 1);
        if (normal.lengthSqr() < .001) normal = new Vec3(0, 0, 1);
        normal = normal.normalize();
        var cross = new Vec3(-normal.z, 0, normal.x);
        return diver.add(normal.scale(1.76)).add(cross.scale(shoulder * .63));
    }

    Vec3 stroke(Vec3 at, Vec3 berth, Vec3 momentum, boolean urgent) {
        var d = berth.subtract(at);
        double speed = urgent ? Math.max(.26, pace + .072) : pace;
        var wanted = d.normalize().scale(Math.min(speed, d.length() * .58));
        var step = momentum.lerp(wanted, urgent ? .60 : .44);
        if (step.dot(d) < 0) return wanted.scale(.5);
        return step.lengthSqr() > d.lengthSqr() ? d : step;
    }

    static boolean beside(Vec3 at, Vec3 diver) {
        var d = at.subtract(diver);
        return d.horizontalDistanceSqr() <= 2.18 * 2.18 && Math.abs(d.y) <= .86;
    }

    static boolean reached(Vec3 from, Vec3 now, Vec3 diver) {
        return from.distanceToSqr(now) >= 1.45 * 1.45 && beside(now, diver);
    }

    static boolean relieved(int before, int now, boolean supplied, boolean submerged) {
        return supplied && submerged && now > before;
    }
}
