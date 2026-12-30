package dev.wildercord.wildlife;

import dev.wildercord.folk.EmberCircle;
import dev.wildercord.folk.Life;
import dev.wildercord.pet.RuskBell;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.wildlife.EmberSign.*;

/** The fixture supplies a lit fire, food and the initial positions.
 * Brushing, fire inventory, motion, the owner's presence, memory,
 * rendered gesture and save restoration use normal game systems. */
public final class CinderReturnTest extends BuildingGallery {
    private ServerPlayer keeper;
    private Cinderfox fox;
    private UUID key;
    private int id;
    private EmberCircle learned;
    private final BlockPos fire = new BlockPos(2, 169, 0);
    private final Vec3 start = new Vec3(-5.5, 169, .5);
    @Override protected int distance() { return 5; }
    @Override protected int fieldOfView() { return 78; }

    private String state() {
        return " fox=" + fox.position() + " owner=" + keeper.position() + " sign=" + action(fox.sign())
                + " ground=" + fox.onGround() + " ordered=" + fox.isOrderedToSit() + " pose=" + fox.isInSittingPose()
                + " target=" + fox.getTarget() + " record=" + fox.corner();
    }

    private void until(BooleanSupplier condition, int ticks, String why) {
        for (int i = 0; i < ticks; i += 2) {
            if (world.getServer().computeOnServer(s -> condition.getAsBoolean())) return;
            client.waitTicks(2);
        }
        throw new AssertionError(why + world.getServer().computeOnServer(s -> state()));
    }

    private void face() {
        client.runOnClient(mc -> {
            var pet = mc.level.getEntity(id);
            if (pet == null) throw new AssertionError("missing fox on client");
            var offset = pet.getBoundingBox().getCenter().add(.24, .09, 0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-offset.x, offset.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(offset.y, offset.horizontalDistance())));
        });
    }
    private void photo(String view) {
        face();
        client.waitTicks(2);
        client.takeScreenshot(TestScreenshotOptions.of("cinder_return_" + view).disableCounterPrefix());
    }
    private void camp() {
        keeper = level.getServer().getPlayerList().getPlayers().getFirst();
        for (int x = -10; x <= 9; x++) for (int z = -7; z <= 7; z++) {
            var p = new BlockPos(x, 168, z);
            level.setBlock(p, (Math.abs(x) <= 3 && Math.abs(z) <= 2 ? Blocks.RED_SANDSTONE : Blocks.SANDSTONE).defaultBlockState(), 2);
            for (int h = 1; h < 5; h++) level.setBlock(p.above(h), Blocks.AIR.defaultBlockState(), 2);
        }
        level.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState(), 2);
        for (int x = -7; x <= 7; x++) {
            var back = new BlockPos(x, 169, 5);
            level.setBlock(back, Blocks.CUT_SANDSTONE.defaultBlockState(), 2);
            if (x % 4 == 0) level.setBlock(back.above(), Blocks.LANTERN.defaultBlockState(), 2);
        }
        keeper.setGameMode(GameType.SURVIVAL);
        keeper.getInventory().clearContent();
        keeper.teleportTo(level, -.42, 169, -1.33, Set.of(), -19, 22, false);
        keeper.setDeltaMovement(Vec3.ZERO);
        keeper.resetFallDistance();
        keeper.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        fox = Wildlife.CINDERFOX.create(level, EntitySpawnReason.COMMAND);
        fox.snapTo(.5, 169, .5, 150, 0);
        fox.setOnGround(true);
        fox.tame(keeper);
        fox.setOrderedToSit(true);
        check(level.addFreshEntity(fox), "spawn");
        key = fox.getUUID();
        id = fox.getId();
    }

    private void groom() {
        check(fox.isInSittingPose() && fox.corner() == null, "settled" + state());
        var hand = InteractionHand.MAIN_HAND;
        fox.mobInteract(keeper, hand);
        check(fox.corner() != null && fox.corner().spot().equals(new BlockPos(0, 169, 0))
                && fox.corner().fire().pos().equals(fire), "actual spot" + state());
        check(keeper.getMainHandItem().getDamageValue() == 16, "one brush use");
        fox.mobInteract(keeper, hand);
        int count = level.getEntitiesOfClass(ItemEntity.class, fox.getBoundingBox().inflate(3),
                item -> item.getItem().is(Wildlife.EMBER_TUFT)).stream().mapToInt(item -> item.getItem().getCount()).sum();
        check(count == 1 && keeper.getMainHandItem().getDamageValue() == 16, "one tuft today");
        check(Life.history(fox).last(keeper.getUUID(), SHARED).subject().equals("ember.brush"), "remember brushing");
    }

    private void cook() {
        keeper.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        fox.mobInteract(keeper, InteractionHand.MAIN_HAND);
        check(!fox.isOrderedToSit(), "release by normal interaction");
        fox.snapTo(start.x, start.y, start.z, -90, 0);
        fox.setDeltaMovement(Vec3.ZERO);
        fox.setOnGround(true);
        var circle = fox.corner();
        var glass = new BlockPos(-3, 169, 0);
        level.setBlock(glass, Blocks.GLASS.defaultBlockState(), 2);
        check(!circle.clear(level, fox), "glass blocks the remembered path");
        level.setBlock(glass, Blocks.AIR.defaultBlockState(), 2);
        check(circle.clear(level, fox) && !circle.cooking(level), "open and empty");
        fox.setOnGround(false);
        check(circle.supported(level, fox), "solid floor during pose transition");
        var floor = fox.blockPosition().below();
        var sandstone = level.getBlockState(floor);
        level.setBlock(floor, Blocks.AIR.defaultBlockState(), 2);
        check(!circle.supported(level, fox), "no support over gap");
        level.setBlock(floor, sandstone, 2);
        fox.setOnGround(true);
        var stove = (CampfireBlockEntity)level.getBlockEntity(fire);
        var item = new ItemStack(circle.food());
        keeper.setItemInHand(InteractionHand.MAIN_HAND, item);
        check(stove.placeFood(level, keeper, item) && circle.cooking(level), "favourite on a real fire");
        check(item.isEmpty() && Life.history(keeper).last(key, RETURN) == null, "no early outcome");
        System.out.println("EMBER cooking" + state());
    }

    private void observe() {
        until(() -> action(fox.sign()) == SCENT, 87, "respond to dish");
        server(() -> {
            // Repeat the standing transition on a known tick even when the
            // selector happened to start after the first collision update.
            fox.setDeltaMovement(Vec3.ZERO);
            fox.setOnGround(false);
            check(fox.corner().supported(level, fox), "scent above sound floor");
        });
        photo("scent");
        until(() -> action(fox.sign()) == WAIT, 125, "approach");
        client.waitTicks(13);
        client.runOnClient(mc -> {
            var pet = (Cinderfox)mc.level.getEntity(id);
            check(pet != null && pet.gesture(1).rest() > .62F && Math.abs(pet.gesture(1).bank()) > .48F,
                    "client tilt and tuck");
        });
        photo("place");
        until(() -> fox.corner().visits() == 1, 128, "time together");
        server(() -> {
            learned = fox.corner();
            check(fox.distanceToSqr(start) > 16 && fox.distanceToSqr(learned.seat()) <= 1
                    && !fox.isOrderedToSit() && action(fox.sign()) == TOGETHER, "voluntary rest" + state());
            var one = Life.history(keeper).last(key, RETURN);
            var two = Life.history(fox).last(keeper.getUUID(), RETURN);
            check(one != null && two != null && one.subject().equals("ember." + learned.scent())
                    && one.when() == two.when() && one.subject().equals(two.subject()), "two witnesses");
            check(learned.cooking(level), "fox did not take the meal");
            System.out.println("EMBER reached" + state());
            keeper.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            fox.mobInteract(keeper, InteractionHand.MAIN_HAND);
        });
        until(() -> fox.isOrderedToSit() && fox.isInSittingPose() && fox.sign() == 0, 18, "sit wins");
    }

    private void safe(Mob visitor) {
        visitor.snapTo(.9, 169, .4, 0, 0);
        float before = visitor.getHealth();
        check(!fox.wantsToAttack(visitor, keeper) && !fox.canAttack(visitor)
                && !fox.doHurtTarget(level, visitor) && visitor.getHealth() == before
                && !visitor.isOnFire(), "safe " + visitor.getType());
    }
    private void defence() {
        var why = EntitySpawnReason.COMMAND;
        var friend = EntityTypes.FOX.create(level, why);
        friend.setAttached(FoxCompanions.BOND, new FoxCompanions.Bond(keeper.getUUID(), true));
        safe(friend);
        safe(RuskBell.HOUND.create(level, why));
        safe(EntityTypes.VILLAGER.create(level, why));
        var horse = EntityTypes.HORSE.create(level, why);
        horse.setTamed(true);
        horse.setOwner(keeper);
        safe(horse);
        var threat = EntityTypes.HUSK.create(level, why);
        threat.setNoAi(true);
        threat.snapTo(6, 169, .5, 0, 0);
        check(level.addFreshEntity(threat), "valid enemy");
        check(fox.wantsToAttack(threat, keeper) && !fox.doHurtTarget(level, threat), "no phantom contact");
        threat.snapTo(fox.getX() + .52, fox.getY(), fox.getZ(), 0, 0);
        float before = threat.getHealth();
        check(fox.doHurtTarget(level, threat) && threat.getHealth() < before, "close defence works");
        threat.discard();
    }

    @Override protected void record() {
        square("cinder", 8);
        time(10200);
        server(this::camp);
        client.waitTicks(21);
        face();
        server(this::groom);
        client.waitTicks(10);
        photo("brush");
        client.waitTicks(29);
        server(this::cook);
        observe();
        server(() -> fox.mobInteract(keeper, InteractionHand.MAIN_HAND));
        until(() -> !fox.isOrderedToSit() && !fox.isInSittingPose(), 18, "free to defend");
        server(() -> {
            defence();
            fox.mobInteract(keeper, InteractionHand.MAIN_HAND);
        });
        until(() -> fox.isOrderedToSit() && fox.isInSittingPose(), 24, "sit again");
    }
    @Override protected void afterClose(TestWorldSave saved) {
        try (var fresh = saved.open()) {
            fresh.getServer().waitFor(s -> s.overworld().getEntity(key) != null, 480);
            fresh.getServer().runOnServer(s -> {
                var pet = (Cinderfox)s.overworld().getEntity(key);
                var person = s.getPlayerList().getPlayers().getFirst();
                check(learned.equals(pet.corner()) && pet.sign() == 0 && pet.isOrderedToSit(), "home without stale action");
                var other = new ServerPlayer(s, s.overworld(),
                        new com.mojang.authlib.GameProfile(UUID.randomUUID(), "OtherFox"), person.clientInformation());
                pet.setOwner(other);
                pet.setOwner(person);
                check(pet.corner() == null && Life.history(pet).last(person.getUUID(), RETURN) != null,
                        "reassignment preserves memories without the old permission");
                System.out.println("EMBER reload and simulated handover passed");
            });
        }
    }
}
