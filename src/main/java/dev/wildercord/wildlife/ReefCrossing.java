package dev.wildercord.wildlife;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament;
import dev.wildercord.player.WildercordAttachments;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Sighted returns only, subordinate to fear and breeding. Navigation,
 * saved homes, rider input and oxygen delivery remain with their owners.
 * The approach and pending boarding are specific to one loaded encounter. */
final class ReefCrossing extends Goal {
    static final int SWIM = 1, DIVE = 2, WAIT = 3;
    private static final String CALL = "reef.shell", BREATH = "reef.diver";
    private final ReefbackTurtle turtle;
    private ServerPlayer diver;
    private ReefWatch watch;
    private Vec3 start, velocity = Vec3.ZERO;
    private long check, quiet, deadline;
    private boolean active, alarm, waiting;
    private int shoulder;
    private Pickup pickup;
    private ServerPlayer dismount;
    private long carried;

    ReefCrossing(ReefbackTurtle turtle) {
        this.turtle = turtle;
        setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
    }

    private boolean trained(ServerPlayer p) {
        var home = Everyday.savedGround(turtle).orElse(null);
        return home != null && ReefWatch.trained(p.getUUID(), home.rider(), home.keeper(), home.rides());
    }

    private boolean ready() {
        return turtle.isTamed() && turtle.isAlive() && !turtle.isRemoved() && !turtle.isNoAi()
                && !turtle.isBaby() && !turtle.isLeashed() && !turtle.isPassenger() && !turtle.isVehicle()
                && turtle.isInWater() && !turtle.isInLove() && !turtle.isEating() && !turtle.isStanding()
                && turtle.hurtTime == 0 && turtle.getTarget() == null && !turtle.isOnFire()
                && !turtle.getItemBySlot(EquipmentSlot.SADDLE).isEmpty()
                && !turtle.hasAttached(WildercordAttachments.SPIRIT_UNTIL);
    }

    private boolean owner(ServerPlayer p) {
        return p.level() == turtle.level() && !p.isRemoved() && p.isAlive() && !p.isSpectator()
                && MountBonds.owns(p, turtle) && trained(p);
    }

    private boolean visible(ServerPlayer p) {
        return owner(p) && !p.isPassenger() && !p.isVehicle() && !p.isInvisible() && p.isUnderWater()
                && turtle.hasLineOfSight(p) && p.hasLineOfSight(turtle);
    }

    private boolean low(ServerPlayer p) {
        return watch.alarm(p.getAirSupply(), p.getMaxAirSupply(),
                p.getAbilities().invulnerable || p.canBreatheUnderwater() || MobEffectUtil.hasWaterBreathing(p));
    }

    private static boolean shell(ServerPlayer p) {
        var stack = p.getMainHandItem();
        return stack.is(Items.NAUTILUS_SHELL)
                && ItemStack.isSameItemSameComponents(stack, Items.NAUTILUS_SHELL.getDefaultInstance());
    }

    private boolean noted(ServerPlayer p, String subject) {
        var shared = Life.history(turtle).last(p.getUUID(), SHARED);
        return shared != null && subject.equals(shared.subject());
    }

    private ReefWatch style(ServerPlayer p) {
        var home = Everyday.ground(turtle);
        var aid = Life.history(p).last(Life.identity(turtle), RESCUE);
        boolean saved = aid != null && BREATH.equals(aid.subject());
        return ReefWatch.of(Life.trait(turtle, CAUTION), Life.trait(turtle, LOYALTY),
                Life.trait(turtle, PATIENCE), Life.trait(turtle, COURAGE), home.rides(),
                saved || noted(p, CALL) || noted(p, BREATH), saved, home.energy(),
                Temperament.seed(Life.identity(turtle)));
    }

    @Override public boolean canUse() {
        long now = turtle.level().getGameTime();
        if (now < check || !ready()) return false;
        check = now + 6;
        if (!(turtle.getOwner() instanceof ServerPlayer p) || !p.isUnderWater() || p.isPassenger()
                || turtle.distanceToSqr(p) > 16 * 16 || turtle.distanceToSqr(p) < 3.6 * 3.6
                || !visible(p)) return false;
        watch = style(p);
        alarm = low(p);
        if (!alarm && (now < quiet || !shell(p)
                || p.getViewVector(1).dot(turtle.getEyePosition().subtract(p.getEyePosition()).normalize()) < .82)) return false;
        var bond = Life.toward(turtle, p.getUUID());
        if (!ReefWatch.willing(bond.trust(), bond.fear(), alarm)) return false;
        if (turtle.distanceToSqr(p) > watch.range() * watch.range()) return false;
        // A rider with several turtles only needs one free saddle.
        if (!turtle.level().getEntitiesOfClass(ReefbackTurtle.class, p.getBoundingBox().inflate(17),
                other -> other != turtle && other.offeringTo(p)).isEmpty()) return false;
        shoulder = watch.side();
        if (!route(p)) {
            shoulder = -watch.side();
            if (!route(p)) {
                shoulder = 0;
                if (!route(p)) { check = now + 14; return false; }
            }
        }
        diver = p;
        return true;
    }

    boolean offeringTo(ServerPlayer p) { return active && p == diver; }

    @Override public void start() {
        turtle.getNavigation().stop();
        start = turtle.position();
        velocity = Vec3.ZERO;
        deadline = turtle.level().getGameTime() + 156;
        active = true;
        waiting = false;
        turtle.signal(alarm ? DIVE : SWIM);
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override public boolean canContinueToUse() {
        return active && turtle.level().getGameTime() <= deadline && ready() && visible(diver)
                && turtle.distanceToSqr(diver) < 17 * 17
                && (waiting ? ReefWatch.beside(turtle.position(), diver.position()) && seat(diver, Vec3.ZERO)
                        : low(diver) || shell(diver));
    }

    @Override public void stop() {
        if (active) {
            long now = turtle.level().getGameTime();
            quiet = now + 160;
            check = now + 16;
        }
        velocity = Vec3.ZERO;
        active = waiting = false;
        diver = null;
        turtle.signal(0);
    }

    private Vec3 destination(ServerPlayer p) {
        return watch.berth(start == null || !active ? turtle.position() : start,
                p.position(), p.getViewVector(1), shoulder);
    }

    /** Test only fully loaded water. Reject currents from bubble columns
     * and submerged hazards even where collision alone permits passage. */
    private boolean open(AABB box, boolean wet) {
        var level = turtle.level();
        if (!level.getWorldBorder().isWithinBounds(box)) return false;
        for (var pos : BlockPos.betweenClosed(box.deflate(.001))) {
            if (!level.hasChunkAt(pos)) return false;
            var state = level.getBlockState(pos);
            if (state.is(Blocks.BUBBLE_COLUMN) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.POWDER_SNOW)
                    || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.SWEET_BERRY_BUSH)
                    || state.getFluidState().is(FluidTags.LAVA)) return false;
            if (wet && pos.getY() == Mth.floor(box.minY + .001)
                    && !state.getFluidState().is(FluidTags.WATER)) return false;
        }
        return level.noCollision(turtle, box);
    }

    private boolean seat(ServerPlayer p, Vec3 offset) {
        // Test the full upright rider at the actual mount attachment, even
        // while the approaching player's current hitbox is the swimming one.
        var feet = turtle.getPassengerRidingPosition(p).subtract(p.getVehicleAttachmentPoint(turtle)).add(offset);
        return open(p.getDimensions(Pose.STANDING).makeBoundingBox(feet), false);
    }

    private boolean route(ServerPlayer p) {
        var path = destination(p).subtract(turtle.position());
        if (!seat(p, path)) return false;
        var box = turtle.getBoundingBox();
        int count = Math.max(1, Mth.ceil(path.length() / .65));
        var step = path.scale(1.0 / count);
        for (int i = 0; i < count; i++) {
            if (!open(box.expandTowards(step), true)) return false;
            box = box.move(step);
        }
        return true;
    }

    @Override public void tick() {
        if (!canContinueToUse()) { stop(); return; }
        if (!waiting) {
            alarm = low(diver);
            if (ReefWatch.beside(turtle.position(), diver.position())) {
                if (!ReefWatch.reached(start, turtle.position(), diver.position()) || !seat(diver, Vec3.ZERO)) {
                    stop();
                    return;
                }
                waiting = true;
                deadline = turtle.level().getGameTime() + watch.waitTicks();
                velocity = Vec3.ZERO;
                turtle.signal((shoulder == 0 ? watch.side() : shoulder) * WAIT);
                turtle.playSound(SoundEvents.TURTLE_SWIM, .53F, .82F);
                Aside.to(diver, turtle, turtle.getName().getString(), alarm
                        ? "A hard stroke, then stillness. The saddle is within reach."
                        : "One flipper folds. The shell steadies beside you.", true);
            } else {
                turtle.signal(alarm ? DIVE : SWIM);
                velocity = watch.stroke(turtle.position(), destination(diver), velocity, alarm);
                if (!open(turtle.getBoundingBox().expandTowards(velocity), true)) { stop(); return; }
            }
        }
        var look = diver.position().subtract(turtle.position());
        float yaw = (float)Math.toDegrees(Math.atan2(-look.x, look.z)) + (waiting ? (shoulder == 0 ? watch.side() : shoulder) * 52 : 0);
        turtle.setYRot(Mth.approachDegrees(turtle.getYRot(), yaw, alarm ? 16 : 10));
        turtle.setYBodyRot(turtle.getYRot());
        turtle.getLookControl().setLookAt(diver, 22, 20);
    }

    boolean travel() {
        if (!active || !turtle.isEffectiveAi() || !ready()) return false;
        turtle.setDeltaMovement(velocity);
        turtle.move(MoverType.SELF, velocity);
        turtle.setDeltaMovement(Vec3.ZERO);
        return true;
    }

    /** The existing interaction must actually have mounted the diver. A
     * bypassing passenger packet or a different rider cannot finish it. */
    void boarded(ServerPlayer p) {
        if (waiting && p == diver && p.getVehicle() == turtle && turtle.getControllingPassenger() == p
                && owner(p) && turtle.level().getGameTime() <= deadline) {
            boolean danger = alarm && low(p);
            pickup = new Pickup(p, danger, p.getAirSupply(), false,
                    turtle.level().getGameTime() + ReefbackRules.BREATH_EVERY + 10);
        }
        stop();
    }

    private record Pickup(ServerPlayer rider, boolean alarm, int air, boolean supplied, long until) {}

    /** Everyday samples dismounts every eight ticks. Wait for an actual
     * first route to be written before teaching the underwater signal. */
    private void instruction() {
        long now = turtle.level().getGameTime();
        if (turtle.getControllingPassenger() instanceof ServerPlayer p) {
            dismount = p;
            carried = now;
            return;
        }
        if (dismount == null) return;
        if (now - carried > 10 || dismount.isRemoved() || dismount.level() != turtle.level()) {
            dismount = null;
            return;
        }
        var home = Everyday.savedGround(turtle).orElse(null);
        if (home != null && home.rides() == 1 && home.lastRide() >= carried && owner(dismount)
                && !dismount.isPassenger() && visibleFromShore(dismount)) {
            Aside.to(dismount, turtle, turtle.getName().getString(),
                    "It watches your hand. Below the surface, look at it and hold up a plain nautilus shell.", true);
            dismount = null;
        }
    }

    private boolean visibleFromShore(ServerPlayer p) {
        return p.distanceToSqr(turtle) <= 64 && turtle.hasLineOfSight(p);
    }

    /** Called after the ordinary mounted Conduit Power refresh. It is an
     * actual rescue only if air rises underwater after that refresh. */
    void afterTick(boolean supplied) {
        instruction();
        if (active && !ready()) stop();
        if (pickup == null) return;
        var p = pickup.rider();
        long now = turtle.level().getGameTime();
        if (!owner(p) || turtle.getControllingPassenger() != p || now > pickup.until() || !turtle.isInWater()) {
            pickup = null;
            return;
        }
        if (pickup.alarm()) {
            if (!p.isUnderWater()) { pickup = null; return; }
            if (!pickup.supplied() && supplied)
                pickup = new Pickup(p, true, p.getAirSupply(), true, pickup.until());
            if (!ReefWatch.relieved(pickup.air(), p.getAirSupply(), pickup.supplied()
                    && p.hasEffect(MobEffects.CONDUIT_POWER), p.isUnderWater())) return;
        }
        var event = pickup.alarm() ? RESCUE : HELP;
        String subject = pickup.alarm() ? BREATH : CALL;
        pickup = null;
        var recent = Life.history(p).last(Life.identity(turtle), event);
        if (recent != null && subject.equals(recent.subject()) && now - recent.when() < 24000) return;
        Life.remember(p, turtle, event, subject);
        Life.remember(turtle, p, SHARED, subject);
        if (event == RESCUE) Aside.to(p, turtle, turtle.getName().getString(),
                "Air returns. The next stroke comes slowly, matching your breath.", true);
    }
}
