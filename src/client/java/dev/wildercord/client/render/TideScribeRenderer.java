package dev.wildercord.client.render;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.TideScribe;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public final class TideScribeRenderer extends DungeonBossRenderer<TideScribe> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("tide_scribe"),"main");

    public TideScribeRenderer(EntityRendererProvider.Context context) {
        super(context,"tide_scribe",.98F,.88F,9);
    }

    @Override protected float light(DungeonBossRenderState s) {
        return .51F+.31F*s.casting+.37F*s.shifting+.24F*s.moves[9];
    }

    @Override protected float eyes(DungeonBossRenderState s) {
        return .82F+.17F*Mth.sin(.083F*s.ageInTicks);
    }
}
