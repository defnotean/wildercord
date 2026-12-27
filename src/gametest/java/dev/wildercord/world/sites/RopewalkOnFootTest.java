package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Approach all six stations on foot in a naturally generated city. The cameras in
 * the street tours deliberately load two squares of chunks synchronously. This
 * walk does neither. Time only the continuous trip after arrival, without taking
 * screenshots, changing the tick rate, teleporting or loading chunks in the test.
 * The integrated server timings are evidence for this walk, not a minimum spec. */
public final class RopewalkOnFootTest implements FabricClientGameTest {
    private static volatile Walk current;
    static {
        ServerTickEvents.START_SERVER_TICK.register(s -> {
            var walk = current;
            if (walk != null && walk.server == s) walk.start = System.nanoTime();
        });
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            var walk = current;
            if (walk != null && walk.server == s && walk.start != 0) walk.observe();
        });
    }

    private static void require(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }

    private static final class Walk {
        private final MinecraftServer server;
        private final ServerPlayer player;
        private final int x, y, z;
        private final Map<Integer, Vec3> seen = new HashMap<>();
        private final Set<Integer> moving = new HashSet<>();
        private int observed, withPeople;
        private double lastBusy = -199.5, widestGap, gapEnd;
        private final long[] budget = new long[4096];
        private long start, first, last, slowInterval;
        private int intervalZ, late;
        private int samples, over50, over250, maxPause, busiestZ;
        private Vec3 previous;
        private String fault;

        Walk(MinecraftServer server, int x, int y, int z) {
            this.server = server;
            player = server.getPlayerList().getPlayers().getFirst();
            this.x = x;
            this.y = y;
            this.z = z;
            previous = player.position();
        }

        void observe() {
            long now = System.nanoTime();
            if (first == 0) first = start;
            if (last != 0) {
                long interval = now - last;
                if (interval > 250_000_000L) late++;
                if (interval > slowInterval) {
                    slowInterval = interval;
                    intervalZ = player.getBlockZ() - z;
                }
            }
            last = now;
            long nanos = now - start;
            start = 0;
            if (samples == budget.length) {
                fault = "Walk outlasted the timing sample";
                return;
            }
            budget[samples++] = nanos;
            var pos = player.position();
            if (nanos > 50_000_000L) over50++;
            if (nanos > 250_000_000L) over250++;
            if (nanos / 1_000_000 > maxPause) {
                maxPause = (int) (nanos / 1_000_000);
                busiestZ = player.getBlockZ() - z;
            }
            if (fault == null && (pos.y < y || pos.y > y + 5 || Math.abs(pos.x - x - 492) > 6
                    || player.isPassenger() || !player.isAlive() || player.isSpectator()
                    || player.getAbilities().flying || pos.distanceTo(previous) > 4)) {
                fault = "Lost the walking route " + previous + " → " + pos;
            }
            previous = pos;
            if (samples % 10 == 0) survey(pos);
        }

        // Sample the street ahead, counting each visible citizen only once.
        // This tests server sightlines. It cannot tell who was occluded by
        // another body, looked back at the viewer or appeared on camera.
        private void survey(Vec3 pos) {
            observed++;
            boolean busy = false;
            for (var n : server.overworld().getEntitiesOfClass(OathholdCitizen.class,
                    player.getBoundingBox().inflate(24, 5, 24))) {
                double ahead = n.getZ() - pos.z;
                if (ahead <= 0 || Math.abs(n.getX() - pos.x) > 1.2 * ahead
                        || n.distanceToSqr(pos) > 24 * 24 || !player.hasLineOfSight(n)) continue;
                busy = true;
                var startPos = seen.putIfAbsent(n.getId(), n.position());
                if (startPos != null && n.position().distanceToSqr(startPos) >= 0.25) moving.add(n.getId());
            }
            if (busy) {
                withPeople++;
                lastBusy = pos.z - z;
            } else if (pos.z - z - lastBusy > widestGap) {
                gapEnd = pos.z - z;
                widestGap = gapEnd - lastBusy;
            }
        }

        double quantile(double q) {
            return budget[(int) Math.ceil(q * samples) - 1] / 1_000_000.0;
        }

        void report() {
            require(samples > 0, "No server ticks measured");
            Arrays.sort(budget, 0, samples);
            System.out.printf(Locale.ROOT,
                    "ROPEWALK end=(%.2f,%.2f,%.2f) inSight=%d moved=%d present=%d/%d widestGap=%.1f toZ=%.1f ticks=%d seconds=%.2f "
                    + "serverMs p50=%.2f p95=%.2f p99=%.2f max=%.2f atZ=%d above50=%d above250=%d "
                    + "endToEndMaxMs=%.2f atZ=%d endToEndAbove250=%d%n",
                    player.getX() - x, player.getY() - y, player.getZ() - z, seen.size(),
                    moving.size(), withPeople, observed, widestGap, gapEnd, samples,
                    (last - first) / 1_000_000_000.0, quantile(.50), quantile(.95), quantile(.99), quantile(1),
                    busiestZ, over50, over250, slowInterval / 1_000_000.0, intervalZ, late);
            require(fault == null, fault);
            require(samples >= 1400, "The player took a shortcut");
            require(player.getZ() - z >= 196, "Did not reach Candle End");
            require(seen.size() >= 8 && moving.size() >= 2, "Missing residents or street activity");
        }
    }

    @Override
    public void runTest(ClientGameTestContext client) {
        OathholdMegacityTest.visit(client, (world, x, y, z) -> {
            var host = world.getServer();
            var entry = new BlockPos(x + 490, y + 1, z - 200);
            host.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                p.teleportTo(s.overworld(), entry.getX() + .5, entry.getY() + .05,
                        entry.getZ() + .5, Set.of(), 0, 3, false);
                p.setDeltaMovement(Vec3.ZERO);
            });
            client.waitFor(mc -> mc.level.getChunkSource().hasChunk(entry.getX() >> 4, entry.getZ() >> 4)
                    && mc.player.distanceToSqr(Vec3.atBottomCenterOf(entry)) < 2, 600);
            host.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                p.resetFallDistance();
            });
            client.waitTicks(125);
            OathholdMegacityTest.shot(client, "on_foot_north");
            client.waitTicks(30);
            var input = client.getInput();
            var walk = host.computeOnServer(s -> {
                var w = new Walk(s, x, y, z);
                require(w.player.position().distanceTo(Vec3.atBottomCenterOf(entry)) < 2, "Missed North Light");
                current = w;
                return w;
            });
            try {
                input.holdKey(o -> o.keyUp);
                client.waitFor(mc -> {
                    var p = mc.player;
                    double south = p.getZ() - z;
                    // Walk along the centre of the narrow road. Take the eastern
                    // pavement around the four kiosks at the harbour crossing.
                    double east = Math.abs(south) < 58 ? 493.5 : 490.5;
                    p.setYRot((float) Math.toDegrees(Math.atan2(p.getX() - x - east, 2)));
                    p.setXRot(3);
                    return south >= 198;
                }, 2920);
            } finally {
                input.releaseKey(o -> o.keyUp);
                host.runOnServer(s -> {
                    current = null;
                    walk.report();
                });
            }
            client.waitTicks(12);
            OathholdMegacityTest.shot(client, "on_foot_south");
        });
    }
}
