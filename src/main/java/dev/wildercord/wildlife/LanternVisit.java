package dev.wildercord.wildlife;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A loan from the loft. The moth flies the last few blocks on its own.
 * Finding a bud confers nothing, and it can still miss a visit. */
record LanternVisit(UUID owner, long until, long night) {
    static LanternVisit start(ServerPlayer p, int ticks) {
        return new LanternVisit(p.getUUID(), p.level().getGameTime() + ticks,
            Math.floorDiv(p.level().getOverworldClockTime(), 24000L));
    }
    void write(ValueOutput out) {
        out.store("loft_gardener", UUIDUtil.CODEC, owner);
        out.putLong("loft_until", until);
        out.putLong("loft_night", night);
    }
    static @Nullable LanternVisit read(ValueInput in) {
        return in.read("loft_gardener", UUIDUtil.CODEC).map(id -> new LanternVisit(id,
            in.getLongOr("loft_until", Long.MIN_VALUE), in.getLongOr("loft_night", Long.MIN_VALUE))).orElse(null);
    }
    boolean active(long age, long clock) {
        return age < until && Math.floorDiv(clock, 24000L) == night && WetlandRules.night(clock);
    }
    @Nullable ServerPlayer gardener(ServerLevel level, Glimmerwing g) {
        if (!active(level.getGameTime(), level.getOverworldClockTime())) return null;
        var p = level.getServer().getPlayerList().getPlayer(owner);
        return p != null && p.isAlive() && !p.isSpectator() && p.level() == level
            && p.distanceToSqr(g) < 28 * 28 ? p : null;
    }
    @Nullable BlockPos follow(ServerLevel level, Glimmerwing g, @Nullable BlockPos flower) {
        var p = gardener(level, g);
        if (p == null) return null;
        // Search from the traveller's boots, so the same low bank
        // stays in reach throughout the orbit. Never keep a lost chunk.
        if (g.tickCount % 15 == 1) flower = MoonreedBlock.findBud(level, p.blockPosition());
        if (flower != null && (!level.hasChunkAt(flower) || !p.blockPosition().closerThan(flower, 7))) flower = null;
        if (flower != null && g.tickCount % 5 == 0 && MoonreedBlock.pollinate(level, flower, g)) flower = null;
        if (!g.isAlive() || g.isRemoved() || g.level() != level || gardener(level, g) != p) return null;

        double angle = g.tickCount * .062, beat = .086 * Math.sin(g.tickCount * .31);
        var end = flower == null
            ? p.getEyePosition().add(1.43 * Math.sin(angle), .49 + beat + .23 * Math.sin(angle * 2), 1.43 * Math.cos(angle))
            : Vec3.atCenterOf(flower).add(.11 * Math.cos(angle), .39 + beat, .11 * Math.sin(angle));
        // Rise over a bank, then settle vertically into the open flower.
        if (flower != null && end.subtract(g.position()).horizontalDistance() > .61)
            end = end.with(net.minecraft.core.Direction.Axis.Y, Math.max(end.y + 1.15, p.getY() + 1.26));
        Vec3 delta = end.subtract(g.position());
        double speed = p.distanceToSqr(g) > 27 ? .45 : .223;
        Vec3 v = delta.scale(Math.min(.37, speed / Math.max(.01, delta.length())));
        if (g.horizontalCollision) v = new Vec3(v.x * .6, .19, v.z * .6);
        g.steer(g.getDeltaMovement().lerp(v, .52));
        return flower;
    }
}
