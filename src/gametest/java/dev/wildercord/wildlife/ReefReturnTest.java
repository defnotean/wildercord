package dev.wildercord.wildlife;

import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

/** Real ride and two independent dives in one pool. Initial positions,
 * an obstruction and the second dive's starting air are fixtures. No AI
 * tick, outcome, ride history, oxygen refresh or approach is supplied. */
public final class ReefReturnTest extends BuildingGallery {
    private ReefbackTurtle turtle;
    private ServerPlayer rider;
    private UUID key;
    private int id, low;
    private Vec3 start;
    @Override protected int distance() { return 5; }
    @Override protected int fieldOfView() { return 86; }

    private void prepare() {
        rider = level.getServer().getPlayerList().getPlayers().getFirst();
        for (int x = -6; x <= 6; x++) for (int z = -5; z <= 46; z++) {
            for (int y = 166; y <= 177; y++) {
                var wall = Math.abs(x) == 6 || z == -5 || z == 46;
                var block = y == 166 ? (z % 4 == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE)
                        : wall ? Blocks.CUT_SANDSTONE : y <= 175 ? Blocks.WATER : Blocks.AIR;
                level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), 2);
            }
        }
        rider.setGameMode(GameType.SURVIVAL);
        rider.getInventory().clearContent();
        turtle = MountContent.REEFBACK_TURTLE.create(level, EntitySpawnReason.COMMAND);
        turtle.snapTo(.5, 169.5, 8.5, 180, 0);
        turtle.setTamed(true);
        turtle.setOwner(rider);
        turtle.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        check(level.addFreshEntity(turtle), "spawn Reefback");
        key = turtle.getUUID();
        id = turtle.getId();
        place(false);
    }

    private void place(boolean emergency) {
        rider.teleportTo(level, .5, 167.03, .5, Set.of(), 0, 0, false);
        rider.setDeltaMovement(Vec3.ZERO);
        rider.resetFallDistance();
        rider.setItemInHand(InteractionHand.MAIN_HAND, emergency ? ItemStack.EMPTY : new ItemStack(Items.NAUTILUS_SHELL));
        turtle.getNavigation().stop();
        turtle.snapTo(.5, 169.4, 8.5, 180, 0);
        turtle.setDeltaMovement(Vec3.ZERO);
        start = turtle.position();
        rider.removeEffect(MobEffects.CONDUIT_POWER);
        rider.setAirSupply(emergency ? 102 : rider.getMaxAirSupply());
    }

    private String report() {
        return " diver=" + rider.position() + " mount=" + turtle.position() + " sign=" + turtle.signal()
                + " attached=" + rider.isPassenger() + " air=" + rider.getAirSupply()
                + " wet=" + rider.isUnderWater() + "/" + turtle.isInWater()
                + " rides=" + Everyday.ground(turtle).rides() + " aboard=" + turtle.isVehicle();
    }

    private void until(BooleanSupplier condition, int ticks, String why) {
        for (int i = 0; i < ticks; i += 2) {
            if (world.getServer().computeOnServer(s -> condition.getAsBoolean())) return;
            client.waitTicks(2);
        }
        throw new AssertionError(why + world.getServer().computeOnServer(s -> report()));
    }

    private void face() {
        client.runOnClient(mc -> {
            var pet = mc.level.getEntity(id);
            if (pet == null) throw new AssertionError("no turtle on client");
            var d = pet.getBoundingBox().getCenter().subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x, d.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        });
    }

    private void photograph(String name) {
        face();
        client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("reef_return_" + name).disableCounterPrefix());
    }

    private void dismount() {
        var keys = client.getInput();
        keys.holdKey(o -> o.keyShift);
        try { until(() -> !rider.isPassenger(), 42, "dismount"); }
        finally { keys.releaseKey(o -> o.keyShift); }
        client.waitTicks(4);
    }

    private void earn() {
        face();
        client.waitTicks(16);
        server(() -> {
            check(turtle.signal() == 0 && Everyday.ground(turtle).rides() == 0, "taming alone isn't a ride");
            rider.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            turtle.snapTo(.5, 169, 1.5, 0, 0);
            turtle.setDeltaMovement(Vec3.ZERO);
            check(rider.startRiding(turtle), "mount first ride" + report());
        });
        client.waitTicks(12);
        client.runOnClient(mc -> { mc.player.setYRot(0); mc.player.setXRot(0); });
        var keys = client.getInput();
        keys.holdKey(o -> o.keyUp);
        try { until(() -> turtle.getZ() > 22, 144, "swim south"); }
        finally { keys.releaseKey(o -> o.keyUp); }
        client.waitTicks(24);
        dismount();
        until(() -> Everyday.ground(turtle).rides() == 1, 22, "earned first journey");
        server(() -> System.out.println("REEF ride" + report()));
    }

    private void glass(boolean closed) {
        for (int x = -5; x <= 5; x++) for (int y = 167; y <= 175; y++) {
            level.setBlock(new BlockPos(x, y, 4), (closed ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
        }
    }

    private void call() {
        server(() -> { glass(true); place(false); });
        client.waitTicks(5);
        face();
        client.waitTicks(20);
        server(() -> {
            check(turtle.signal() == 0 && turtle.getZ() > 5 && Life.history(rider).last(key, HELP) == null,
                    "glass prevents pickup" + report());
            glass(false);
            place(false);
        });
        client.waitTicks(3);
        face();
        until(() -> turtle.signal() == ReefCrossing.SWIM, 63, "acknowledge shell");
        photograph("approach");
        until(() -> Math.abs(turtle.signal()) == ReefCrossing.WAIT, 140, "hold beside owner");
        client.waitTicks(10);
        client.runOnClient(mc -> {
            var copy = (ReefbackTurtle)mc.level.getEntity(id);
            check(copy != null && Math.abs(copy.fold) >= .54F, "waiting pose reached client");
        });
        photograph("saddle");
        server(() -> {
            check(!rider.isPassenger() && !rider.hasEffect(MobEffects.CONDUIT_POWER)
                    && Life.history(rider).last(key, HELP) == null && turtle.distanceToSqr(start) > 12,
                    "voluntary return, no unearned benefit" + report());
        });
        var keys = client.getInput();
        face(); client.waitTicks(2); face();
        keys.pressKey(o -> o.keyUse);
        until(() -> rider.getVehicle() == turtle && Life.history(rider).last(key, HELP) != null, 40, "board on use");
        server(() -> {
            check(rider.getMainHandItem().is(Items.NAUTILUS_SHELL)
                    && Life.history(rider).last(key, HELP).subject().equals("reef.shell")
                    && Life.history(rider).last(key, RESCUE) == null, "plain pickup kept shell");
            System.out.println("REEF shell" + report());
        });
        dismount();
        client.waitTicks(18);
    }

    private void rescue() {
        server(() -> place(true));
        until(() -> turtle.signal() == ReefCrossing.DIVE, 46, "emergency response");
        until(() -> Math.abs(turtle.signal()) == ReefCrossing.WAIT, 58, "urgent stop");
        server(() -> {
            low = rider.getAirSupply();
            check(low < 102 && rider.getMainHandItem().isEmpty() && !rider.hasEffect(MobEffects.CONDUIT_POWER)
                    && !rider.isPassenger() && Life.history(rider).last(key, RESCUE) == null,
                    "real shortage, no automatic remount" + report());
            check(rider.hasLineOfSight(turtle) && turtle.distanceToSqr(rider) < 6, "physical reach");
            turtle.mobInteract(rider, InteractionHand.MAIN_HAND);
            check(turtle.getControllingPassenger() == rider, "owner boarded" + report());
        });
        until(() -> Life.history(rider).last(key, RESCUE) != null && rider.getAirSupply() > low, 68, "air returns");
        server(() -> {
            check(turtle.signal() == 0 && rider.hasEffect(MobEffects.CONDUIT_POWER)
                    && rider.isUnderWater() && Life.history(rider).last(key, RESCUE).subject().equals("reef.diver"),
                    "a real underwater rescue" + report());
            System.out.println("REEF low=" + low + " refilled" + report());
        });
        client.takeScreenshot(TestScreenshotOptions.of("reef_return_breath").disableCounterPrefix());
        dismount();
        server(() -> {
            rider.teleportTo(level, 6.5, 178, .5, Set.of(), 90, 0, false);
            rider.resetFallDistance();
        });
    }

    @Override protected void record() {
        square("reef", 8);
        server(this::prepare);
        client.runOnClient(mc -> { if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
        client.waitTicks(13);
        earn();
        call();
        rescue();
    }

    @Override protected void afterClose(TestWorldSave saved) {
        try (var fresh = saved.open()) {
            fresh.getServer().waitFor(s -> s.overworld().getEntity(key) != null, 480);
            fresh.getServer().runOnServer(s -> {
                var pet = (ReefbackTurtle)s.overworld().getEntity(key);
                var visitor = s.getPlayerList().getPlayers().getFirst();
                check(pet.signal() == 0 && Life.history(visitor).last(key, RESCUE) != null
                        && Life.history(pet).last(visitor.getUUID(), SHARED) != null
                        && Everyday.ground(pet).rides() >= 1, "retained outcome, no old swim");
                var second = new ServerPlayer(s, s.overworld(),
                        new com.mojang.authlib.GameProfile(UUID.randomUUID(), "NextRider"), visitor.clientInformation());
                pet.setOwner(second);
                check(Everyday.ground(pet).rides() == 0 && !MountBonds.owns(visitor, pet)
                        && Life.history(pet).last(visitor.getUUID(), SHARED) != null, "reassignment keeps only history");
                System.out.println("REEF reload and simulated ownership transfer passed");
            });
        }
    }
}
