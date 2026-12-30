package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A place earned by grooming at a real fire, with room between the
 * brush and the embers. Keep just one favourite spot, never a route
 * across dimensions or an instruction to load an absent block. */
public record EmberCircle(UUID keeper, GlobalPos fire, BlockPos spot, int dish, int visits, long last) {
    public static final String KEY = "cinderfox_hearth";
    public static final Codec<EmberCircle> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("keeper").forGetter(EmberCircle::keeper),
            GlobalPos.CODEC.fieldOf("fire").forGetter(EmberCircle::fire),
            BlockPos.CODEC.fieldOf("place").forGetter(EmberCircle::spot),
            Codec.intRange(0, 3).fieldOf("dish").forGetter(EmberCircle::dish),
            Codec.intRange(0, 255).optionalFieldOf("visits", 0).forGetter(EmberCircle::visits),
            Codec.LONG.optionalFieldOf("last", -1L).forGetter(EmberCircle::last)
    ).apply(i, EmberCircle::new));

    static int favourite(long seed, String served) {
        return switch (served) {
            case "minecraft:rabbit", "minecraft:cooked_rabbit" -> 0;
            case "minecraft:salmon", "minecraft:cooked_salmon" -> 1;
            case "minecraft:cod", "minecraft:cooked_cod" -> 2;
            case "minecraft:chicken", "minecraft:cooked_chicken" -> 3;
            default -> Math.floorMod(seed >>> 8, 4);
        };
    }
    public Item food() {
        return switch (dish) {
            case 1 -> Items.SALMON;
            case 2 -> Items.COD;
            case 3 -> Items.CHICKEN;
            default -> Items.RABBIT;
        };
    }
    public String scent() {
        return switch (dish) {
            case 1 -> "salmon";
            case 2 -> "cod";
            case 3 -> "chicken";
            default -> "rabbit";
        };
    }
    public boolean valid(UUID owner) {
        double d = fire.pos().distSqr(spot);
        return keeper.equals(owner) && !owner.equals(LifeHistory.NONE)
                && fire.pos().getY() == spot.getY() && d >= 4 && d <= 16;
    }
    public static @Nullable EmberCircle choose(ServerLevel level, Mob fox, ServerPlayer p, @Nullable EmberCircle old) {
        if (!fox.onGround() || !Pasture.dry(level, fox.blockPosition(), fox)) return null;
        BlockPos seat = fox.blockPosition().immutable(), nearest = null;
        double best = 17;
        for (var at : BlockPos.betweenClosed(seat.offset(-4, 0, -4), seat.offset(4, 0, 4))) {
            double d = seat.distSqr(at);
            if (d < 4 || d >= best || d > 16 || !level.hasChunkAt(at)
                    || !at.closerToCenterThan(p.position(), 5.5)
                    || !CampfireBlock.isLitCampfire(level.getBlockState(at))) continue;
            var sight = level.clip(new ClipContext(fox.getEyePosition(), Vec3.atCenterOf(at),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, fox));
            if (sight.getType() != HitResult.Type.MISS && !sight.getBlockPos().equals(at)) continue;
            nearest = at.immutable();
            best = d;
        }
        if (nearest == null) return null;
        var fire = GlobalPos.of(level.dimension(), nearest);
        var home = Everyday.savedGround(fox).orElse(null);
        String dish = home != null && p.getUUID().equals(home.friend()) ? home.dish() : "";
        int pick = favourite(Temperament.seed(Life.identity(fox)), dish);
        boolean same = old != null && old.valid(p.getUUID()) && old.fire.equals(fire);
        return new EmberCircle(p.getUUID(), fire, seat, pick, same ? old.visits : 0, same ? old.last : -1);
    }

    public boolean lit(ServerLevel level) {
        return level.dimension().equals(fire.dimension()) && level.hasChunkAt(fire.pos())
                && CampfireBlock.isLitCampfire(level.getBlockState(fire.pos()));
    }

    public boolean cooking(ServerLevel level) {
        return lit(level) && level.getBlockEntity(fire.pos()) instanceof CampfireBlockEntity stove
                && stove.getItems().stream().anyMatch(stack -> stack.is(food()));
    }

    public Vec3 seat() { return Vec3.atBottomCenterOf(spot); }

    // Standing from a sit can clear onGround for one tick before the
    // vertical collision refreshes. Accept only feet still on the floor.
    boolean atRest(double feet, double verticalSpeed) {
        return Math.abs(feet - spot.getY()) < .0001 && verticalSpeed >= -.081 && verticalSpeed <= 0;
    }

    public boolean supported(ServerLevel level, Mob fox) {
        return level.dimension() == fire.dimension()
                && atRest(fox.getY(), fox.getDeltaMovement().y)
                && Pasture.dry(level, fox.blockPosition(), fox);
    }

    /** The fox must have a clear level run to its remembered place.
     * Even a glancing shortcut across the live flame cancels the visit. */
    public boolean clear(ServerLevel level, Mob fox) {
        if (!lit(level) || !Pasture.lane(level, fox, seat())) return false;
        var from = fox.position();
        var line = seat().subtract(from);
        var centre = Vec3.atBottomCenterOf(fire.pos());
        double t = Math.clamp(centre.subtract(from).dot(line) / Math.max(.01, line.lengthSqr()), 0, 1);
        if (centre.distanceToSqr(from.add(line.scale(t))) < 1.5 * 1.5) return false;
        var place = fox.getBoundingBox().move(seat().subtract(from));
        return level.getEntities(fox, place, e -> e.isAlive() && !e.isSpectator() && e.isPushable()).isEmpty();
    }

    public EmberCircle returned(long now) {
        return new EmberCircle(keeper, fire, spot, dish, Math.min(255, visits + 1), now);
    }

    public boolean rested(long now) {
        return last < 0 || now < last || now - last >= 1200;
    }

    /** An active cook or a presented tuft can draw a newcomer. Later
     * visits can begin on the fox's own clock after a real separation. */
    public boolean volunteers(int clock, int independence, int energy, long awayTicks) {
        if (visits == 0 || awayTicks < 180) return false;
        int begin = 10900 + independence * 27 - (energy < 26 ? 850 : 0);
        return clock >= begin && clock < begin + 4900;
    }
}
