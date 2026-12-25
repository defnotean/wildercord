package dev.wildercord.client.render;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.StarEater;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public final class StarEaterRenderer extends DungeonBossRenderer<StarEater> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("star_eater"),"main");

    public StarEaterRenderer(EntityRendererProvider.Context context) {
        super(context,"star_eater",.93F,.24F,10);
    }

    @Override protected float light(DungeonBossRenderState s) {
        return .24F+.73F*s.guarded+.18F*Mth.sin(.61F*s.ageInTicks)*s.exposed;
    }

    @Override protected float eyes(DungeonBossRenderState s) {
        return (.76F+.28F*Math.max(s.extra[1],s.exposed))*(1-.77F*s.extra[4]);
    }
}
