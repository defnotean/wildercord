package dev.wildercord.world.dungeons;

import dev.wildercord.world.sites.trials.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import java.util.List;

public final class FacadeGalleryTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext c) {
        boolean hidden = c.computeOnClient(mc -> mc.gui.hud.isHidden());
        try (var w = c.worldBuilder().create()) {
            c.waitTicks(30);
            var server = w.getServer();
            server.runCommand("gamemode spectator @a");
            server.runCommand("time set 2000");
            server.runCommand("weather clear");
            server.runCommand("gamerule spawn_mobs false");
            c.runOnClient(mc -> { if (!hidden) mc.gui.hud.toggle(); });
            for (DungeonPiece piece : List.of(new LeylineSanctumPiece(0,155,0,Direction.SOUTH),
                    new AshenCruciblePiece(160,155,0,Direction.SOUTH),
                    new AstralEclipsePiece(320,155,0,Direction.SOUTH))) {
                TrialArenaPiece trial = (TrialArenaPiece)piece;
                var gate = trial.gatePosition();
                server.runCommand("tp @a " + (gate.getX()+4.5) + " 172 -24 8 0");
                c.waitTicks(16);
                // A flat photography floor at entrance level. No edits to live terrain.
                int x0 = gate.getX();
                server.runOnServer(s -> {
                    var level = s.overworld();
                    var box = piece.getBoundingBox();
                    var cell = new net.minecraft.core.BlockPos.MutableBlockPos();
                    for (int x=x0-60;x<=x0+60;x++) for (int z=-44;z<=52;z++) {
                        boolean road = Math.abs(x-x0)<=2 && z<=0;
                        level.setBlock(cell.set(x,158,z),Blocks.STONE.defaultBlockState(),2);
                        level.setBlock(cell.set(x,159,z),(road ? Blocks.GRAVEL : Blocks.GRASS_BLOCK).defaultBlockState(),2);
                    }
                    if (!level.getBlockState(new net.minecraft.core.BlockPos(x0+10,159,-5)).is(Blocks.GRASS_BLOCK))
                        throw new AssertionError("Photography floor failed to load");
                    piece.postProcess(level,level.structureManager(),level.getChunkSource().getGenerator(),
                        RandomSource.create(341),box,ChunkPos.containing(box.getCenter()),box.getCenter());
                    if (!level.getBlockState(gate).is(dev.wildercord.trials.CoopTrialContent.TRIAL_GATE)
                        || !level.getBlockState(trial.treasuryPosition()).is(dev.wildercord.trials.CoopTrialContent.TRIAL_TREASURY))
                        throw new AssertionError("Missing interactive trial blocks");
                    for (int z=1;z<=4;z++) {
                        var at = piece.localPosition(20,9,z);
                        if (!level.getBlockState(at).isAir()) throw new AssertionError("Entrance blocked: "+at);
                    }
                    for (int x : new int[]{2,38}) for (int z : new int[]{2,38}) {
                        for (int y=7;y<18;y++) {
                            if (level.getBlockState(piece.localPosition(x,y,z)).isAir())
                                throw new AssertionError("Unsupported trial corner "+x+","+y+","+z);
                        }
                    }
                    int lamps = 0;
                    for (int x=13;x<=27;x++) for (int y=19;y<=30;y++) {
                        var state = level.getBlockState(piece.localPosition(x,y,1));
                        if (state.is(Blocks.SEA_LANTERN) || state.is(Blocks.SHROOMLIGHT)) lamps++;
                    }
                    if (lamps < 3) throw new AssertionError("Dark facade " + trial.structureId());
                });
                c.waitTicks(45);
                c.takeScreenshot(TestScreenshotOptions.of("facade_"+trial.trialKind()).disableCounterPrefix());
                server.runCommand("tp @a "+(x0+32)+" 185 -19 39 17");
                c.waitTicks(20);
                c.takeScreenshot(TestScreenshotOptions.of("court_"+trial.trialKind()).disableCounterPrefix());
                server.runCommand("tp @a "+(x0+.5)+" 163 10 0 -12");
                c.waitTicks(16);
                c.takeScreenshot(TestScreenshotOptions.of("interior_"+trial.trialKind()).disableCounterPrefix());
            }
        } finally {
            c.runOnClient(mc -> { if (mc.gui.hud.isHidden()!=hidden) mc.gui.hud.toggle(); });
        }
    }
}
