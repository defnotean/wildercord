package dev.wildercord.wildlife;

import dev.wildercord.duel.Duels;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.EmberCircle;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Temperament;
import dev.wildercord.player.WildercordAttachments;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.wildlife.EmberSign.*;

/** A short visit, with an invitation, a real approach and a little time
 * for the owner to join the fox. No automatic sit command, food removal,
 * extra drop or saved movement. */
final class EmberVisit extends Goal {
    private final Cinderfox fox;
    private EmberCircle circle;
    private ServerPlayer guest;
    private long retry, began, seated = -1, apart = -1, beside = -1, shared = -1;
    private boolean metAgain, invited, smell;
    private int patient, side, wait;
    private double pace;

    EmberVisit(Cinderfox fox) {
        this.fox = fox;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean mine() {
        return circle != null && fox.isTame() && fox.getOwnerReference() != null
                && circle.valid(fox.getOwnerReference().getUUID())
                && !fox.hasAttached(WildercordAttachments.SPIRIT_UNTIL);
    }
    EmberCircle home() { return mine() ? circle : null; }
    void ownerChanged() {
        if (!mine()) {
            circle = null;
            if (guest != null) stop();
            fox.sign(0);
            apart = -1;
            metAgain = false;
        }
    }
    void write(ValueOutput out) { if (mine()) out.store(EmberCircle.KEY, EmberCircle.CODEC, circle); }
    void read(ValueInput in) {
        if (guest != null) stop();
        circle = in.read(EmberCircle.KEY, EmberCircle.CODEC).orElse(null);
        ownerChanged();
        apart = -1;
        metAgain = false;
        retry = 0;
        fox.sign(0);
    }

    private int side() { return (Temperament.seed(Life.identity(fox)) & 1) == 0 ? 1 : -1; }

    void groom(ServerLevel level, ServerPlayer p) {
        if (guest != null) stop();
        if (fox.hasAttached(WildercordAttachments.SPIRIT_UNTIL)) return;
        long now = level.getGameTime();
        fox.sign(begin(now, GROOM, side()));
        Life.remember(fox, p, SHARED, "ember.brush");
        Life.remember(p, fox, SHARED, "ember.brush");
        var seat = EmberCircle.choose(level, fox, p, home());
        if (seat != null) {
            circle = seat;
            apart = -1;
            metAgain = false;
            Aside.to(p, fox, fox.getName().getString(),
                    "A paw pats this spot. Come back with the tuft in hand, or cook " + seat.scent()
                            + " over this fire. Leave your fox free to walk.", true);
        } else if (circle == null) {
            Aside.to(p, fox, fox.getName().getString(),
                    "The tail curls under the brush. Try grooming two or three steps from a lit campfire next time.", true);
        }
        retry = now + 38;
    }

    private boolean free(ServerPlayer p) {
        return p.level() == fox.level() && fox.isOwnedBy(p) && !p.isRemoved() && p.isAlive() && !p.isSpectator()
                && !p.isInvisible() && !p.isPassenger() && !p.isSleeping() && !Duels.inDuel(p)
                && fox.isAlive() && !fox.isNoAi() && !fox.isRemoved() && !fox.isBaby()
                && !fox.isPassenger() && !fox.isVehicle() && !fox.isLeashed()
                && !fox.isInSittingPose() && !fox.isOrderedToSit() && !fox.isInLove()
                && (fox.onGround() || circle.supported((ServerLevel)fox.level(), fox))
                && !fox.isInWater() && fox.getTarget() == null && fox.hurtTime == 0 && !fox.isOnFire();
    }

    private boolean close(ServerPlayer p) {
        return fox.distanceToSqr(p) < 81 && circle.fire().pos().closerToCenterThan(p.position(), 6)
                && p.hasLineOfSight(fox) && fox.hasLineOfSight(p);
    }

    private static boolean tuft(ServerPlayer p) {
        var stack = p.getMainHandItem();
        return stack.is(Wildlife.EMBER_TUFT) && ItemStack.isSameItemSameComponents(stack, Wildlife.EMBER_TUFT.getDefaultInstance());
    }

    /** FollowOwnerGoal can legitimately own movement on the way out.
     * Observe the departure without asking it to give up its route. */
    void outside() {
        if (circle == null || (fox.tickCount & 15) != 0) return;
        long now = fox.level().getGameTime();
        if (fox.level().dimension() != circle.fire().dimension() || !circle.spot().closerToCenterThan(fox.position(), 11)) {
            if (apart < 0) apart = now;
        } else if (apart >= 0) {
            metAgain |= now - apart >= 180;
            apart = -1;
        }
    }

    @Override public boolean canUse() {
        if (circle == null || !(fox.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        if (now < retry) return false;
        retry = now + 13;
        if (!mine()) { ownerChanged(); return false; }
        if (level.dimension() != circle.fire().dimension() || !circle.spot().closerToCenterThan(fox.position(), 11)) return false;
        if (!circle.rested(now) || !(fox.getOwner() instanceof ServerPlayer p) || !free(p) || !close(p)) return false;
        if (fox.distanceToSqr(circle.seat()) > 75 || !circle.lit(level)) return false;
        var tie = Life.toward(fox, p.getUUID());
        if (tie.fear() >= 14 || tie.resentment() >= 13 || tie.trust() < -3) return false;
        invited = tuft(p);
        smell = circle.cooking(level);
        if (!invited && !smell && !circle.volunteers(Math.floorMod(level.getOverworldClockTime(), 24000),
                Life.trait(fox, INDEPENDENCE), Everyday.ground(fox).energy(), metAgain ? 180 : 0)) return false;
        if (!circle.clear(level, fox)) return false;
        guest = p;
        side = side();
        patient = Life.trait(fox, PATIENCE);
        pace = .72 + Life.trait(fox, PLAYFULNESS) * .0047 + (smell ? .12 : 0);
        wait = 34 + Life.trait(fox, CAUTION) / 4 - Math.min(8, circle.visits() * 2);
        return true;
    }

    @Override public void start() {
        began = fox.level().getGameTime();
        seated = beside = shared = -1;
        metAgain = false;
        fox.getNavigation().stop();
        fox.sign(begin(began, smell ? SCENT : CALL, side));
        if (!invited && !smell) {
            var sound = Wildlife.sound("cinderfox_yip");
            if (sound != null) fox.playSound(sound, .52F, 1.11F);
        }
    }

    @Override public boolean canContinueToUse() {
        if (guest == null || !mine() || !free(guest) || !close(guest)) return false;
        long now = fox.level().getGameTime();
        if (shared >= 0) return now - shared < 82 && guest.distanceToSqr(fox) <= 13;
        return seated < 0 ? now - began <= 97 : now - seated <= 85 + patient / 3;
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override public void tick() {
        if (!canContinueToUse()) { stop(); return; }
        var level = (ServerLevel)fox.level();
        long now = level.getGameTime();
        if (!circle.lit(level)) { stop(); return; }
        if (shared < 0 && (now - began) % 6 == 0
                && (smell && !invited && !circle.cooking(level) || !circle.clear(level, fox))) {
            stop();
            return;
        }
        var seat = circle.seat();
        if (seated < 0 && fox.distanceToSqr(seat) > .49) {
            if (now - began < 9) {
                fox.getLookControl().setLookAt(guest, 27, 20);
            } else {
                fox.getMoveControl().setWantedPosition(seat.x, seat.y, seat.z, pace);
            }
            return;
        }
        if (fox.distanceToSqr(seat) > 1) { stop(); return; }
        if (seated < 0) {
            seated = now;
            fox.sign(begin(now, WAIT, side));
        }
        if (shared < 0 && (now - seated) % 63 < 20) {
            var fire = circle.fire().pos();
            fox.getLookControl().setLookAt(fire.getX() + .5, fire.getY() + .7, fire.getZ() + .5, 28, 17);
        } else fox.getLookControl().setLookAt(guest, 27, 20);
        if (shared >= 0) return;
        if (guest.distanceToSqr(fox) > 8 || guest.isSprinting()) { beside = -1; return; }
        if (beside < 0) beside = now;
        if (now - beside < wait) return;
        shared = now;
        fox.sign(begin(now, TOGETHER, side));
        String subject = smell ? "ember." + circle.scent() : invited ? "ember.tuft" : "ember.evening";
        Life.remember(fox, guest, RETURN, subject);
        Life.remember(guest, fox, RETURN, subject);
        circle = circle.returned(now);
        Aside.to(guest, fox, fox.getName().getString(), smell
                ? "The fox points its nose at the " + circle.scent() + ", then looks back at you."
                : invited ? "An ear folds your way. The tail curls over one paw."
                : "Without a signal, your fox settles on the old warm patch.", true);
    }

    @Override public void stop() {
        if (guest == null) return;
        guest = null;
        retry = fox.level().getGameTime() + 104;
        fox.sign(0);
    }
}
