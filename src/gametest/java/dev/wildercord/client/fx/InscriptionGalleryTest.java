package dev.wildercord.client.fx;

import dev.wildercord.content.SpellCircleOption;
import dev.wildercord.presentation.RuneStroke;
import dev.wildercord.spell.RuneColors;
import dev.wildercord.spell.Runes;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.data.AtlasIds;

/** Real particle atlas and quad extraction. Does not simulate the abilities' mechanics. */
public final class InscriptionGalleryTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext c) {
        try (var world = c.worldBuilder().create()) {
            c.waitTicks(35);
            var server = world.getServer();
            server.runCommand("gamerule spawn_mobs false");
            server.runCommand("fill -12 180 -5 12 180 12 minecraft:deepslate_tiles");
            server.runCommand("fill -12 181 9 12 190 9 minecraft:black_concrete");
            server.runCommand("tp @a 0 181 0 0 -8");
            server.runCommand("time set midnight");
            c.waitTicks(25);
            c.runOnClient(mc -> {
                var camera = mc.gameRenderer.mainCamera();
                var atlas = mc.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
                int total = 0;
                for (var rune : Runes.all()) {
                    if (!rune.id().startsWith("wildercord:")) continue;
                    if (RuneStroke.of(rune.id()) == null || atlas.getSprite(dev.wildercord.Wildercord.id(
                            "circle/" + rune.path() + "_mark")) == atlas.missingSprite()) throw new AssertionError(rune.id());
                    for (boolean release : List.of(false,true)) {
                        var option = SpellCircleOption.trace(rune.id(),RuneColors.of(rune),.7F,release);
                        var particle = new SpellCircleParticle(mc.level,0,183,5,option);
                        for (int i = 0; i < 4; i++) particle.tick();
                        var state = new QuadParticleRenderState();
                        particle.extract(state,camera,.5F);
                        if (state.isEmpty()) throw new AssertionError("No quads for " + rune.id());
                    }
                    total++;
                }
                if (total != RuneStroke.count()) throw new AssertionError("Registry mismatch " + total);
                var gallery = List.of("fire","frost","lightning","heal","rewind","shield","rend","haste","blink","push");
                int i = 0;
                for (String name : gallery) {
                    var rune = Runes.get("wildercord:" + name).orElseThrow();
                    var option = new SpellCircleOption(List.of(rune.id()),RuneColors.of(rune),.75F,0,0,50,0,0,SpellCircleOption.RELEASE);
                    mc.particleEngine.add(new SpellCircleParticle(mc.level,(2-i%5)*1.75,184.4-i/5*1.65,5,option));
                    i++;
                }
            });
            c.waitTicks(17);
            c.takeScreenshot(TestScreenshotOptions.of("inscription_gallery").disableCounterPrefix());
        }
    }
}
