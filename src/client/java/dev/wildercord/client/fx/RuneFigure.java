package dev.wildercord.client.fx;

import dev.wildercord.presentation.RuneMotion;
import dev.wildercord.presentation.RuneStroke;
import dev.wildercord.presentation.SafeColourRules;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Sprites belong to a single particle's atlas lifetime. Only resolve once per
 * new spell or changed bolt, never while sampling an animation frame.
 */
record RuneFigure(RuneStroke stroke, RuneMotion motion, TextureAtlasSprite lead, TextureAtlasSprite fragment) {
    static RuneFigure find(String id) {
        var stroke = RuneStroke.of(id);
        var motion = RuneMotion.of(id);
        if (stroke == null || motion == null) return null;
        return new RuneFigure(stroke, motion, SpellCircleParticle.particleSprite("magic/" + motion.lead()),
            SpellCircleParticle.particleSprite("magic/" + motion.fragment()));
    }

    int accent() {
        return MagicQuality.safeTelegraphs ? SafeColourRules.safe(motion.accent()) : motion.accent();
    }

    /** Distribute a smaller budget across the full arc, including the outermost arms. */
    int lane(int i, int budget) {
        return Math.round(i * (motion.count() - 1F) / (budget - 1));
    }
}
