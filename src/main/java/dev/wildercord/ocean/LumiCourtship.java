package dev.wildercord.ocean;

import net.minecraft.world.phys.Vec3;

/** Swimming carries momentum. Two animals steering at each other's previous
 * position need room to brake together. The goal still owns the route, timing
 * and parent checks. The normal fluid mover still owns collision. */
final class LumiCourtship {
    private LumiCourtship() {}

    private static Vec3 limit(Vec3 v, double speed) {
        return v.lengthSqr() <= speed * speed ? v : v.normalize().scale(speed);
    }

    static Vec3 approach(Vec3 drift, Vec3 steered, Vec3 toPartner) {
        double d = toPartner.length();
        if (d > 4.2) return limit(steered, .225);
        // Let the pair coast in flank to flank. Avoid both circling at full
        // rudder and crowding a stationary animal against the reef.
        double pace = Math.min(.143, Math.max(0, (d - 1.22) * .093));
        Vec3 bow = toPartner.normalize().scale(pace);
        double rudder = Math.clamp((d - 1.7) / 2.5, 0, 1);
        Vec3 wake = limit(steered.subtract(drift), .046).scale(rudder);
        return limit(drift.scale(.57).add(bow.scale(.43)).add(wake), .196);
    }
}
