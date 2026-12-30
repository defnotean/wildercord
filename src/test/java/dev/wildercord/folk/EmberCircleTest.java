package dev.wildercord.folk;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmberCircleTest {
    private final UUID first = new UUID(3, 5);
    private final BlockPos fire = new BlockPos(-905, 73, 12);
    @Test void footingDuringTheSitTransition() {
        var home = stored(fire.west(2));
        assertTrue(home.atRest(73, 0));
        assertTrue(home.atRest(73, -.0784));
        assertFalse(home.atRest(73.01, 0));
        assertFalse(home.atRest(73, .01));
        assertFalse(home.atRest(73, -.15));
        assertFalse(home.atRest(72, 0));
    }

    @BeforeAll static void init() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private EmberCircle stored(BlockPos seat) {
        return new EmberCircle(first, GlobalPos.of(Level.OVERWORLD, fire), seat, 1, 0, -1);
    }

    @Test void oneKeeperOneSafeSpot() {
        var ring = stored(fire.east(2));
        assertTrue(ring.valid(first));
        assertFalse(ring.valid(new UUID(2, 3)));
        assertFalse(stored(fire.west()).valid(first));
        assertFalse(stored(fire.above(3)).valid(first));
        assertFalse(stored(fire.north(5)).valid(first));
        assertTrue(stored(fire.south(4)).valid(first));
    }

    @Test void actualFeedingOverridesInitialPreference() {
        for (int i = 0; i < 4; i++) assertEquals(i, EmberCircle.favourite(i << 8, ""));
        assertEquals(1, EmberCircle.favourite(0, "minecraft:salmon"));
        assertEquals(3, EmberCircle.favourite(0, "minecraft:cooked_chicken"));
        assertEquals(0, EmberCircle.favourite(3 << 8, "minecraft:cooked_rabbit"));
        assertEquals(2, EmberCircle.favourite(3 << 8, "minecraft:cod"));
        assertEquals(3, EmberCircle.favourite(3 << 8, "other:salmon"));
    }

    @Test void duskInvitationsNeedACookOrCallFirstAndAnObservedTrip() {
        var ring = stored(fire.north(3));
        assertFalse(ring.volunteers(13000, 23, 44, 300));
        var learned = ring.returned(430);
        assertFalse(learned.volunteers(13000, 23, 44, 179));
        assertTrue(learned.volunteers(13000, 23, 44, 180));
        assertFalse(learned.volunteers(13000, 99, 44, 180));
        assertTrue(learned.volunteers(13000, 99, 14, 180));
        assertFalse(learned.volunteers(300, 45, 11, 450));
        assertFalse(learned.rested(1629));
        assertTrue(learned.rested(1630));
        assertTrue(learned.rested(390));
    }

    @Test void yearsOfReturnTripsKeepOneBoundedMemory() throws Exception {
        var ring = stored(fire.east(3));
        for (int i = 0; i < 12000; i++) ring = ring.returned(24000L * i);
        assertEquals(255, ring.visits());
        var entry = (CompoundTag)EmberCircle.CODEC.encodeStart(NbtOps.INSTANCE, ring).getOrThrow();
        assertEquals(ring, EmberCircle.CODEC.parse(NbtOps.INSTANCE, entry).getOrThrow());
        var raw = new ByteArrayOutputStream();
        NbtIo.write(entry, new DataOutputStream(raw));
        System.out.println("EMBER 12000 trips, raw hearth tag " + raw.size() + " bytes");
        assertTrue(raw.size() < 300);
        entry.putInt("dish", 9);
        assertTrue(EmberCircle.CODEC.parse(NbtOps.INSTANCE, entry).error().isPresent());
    }
}
