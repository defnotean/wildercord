package dev.wildercord.client.render;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.StormConductor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public final class StormConductorRenderer extends DungeonBossRenderer<StormConductor> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("storm_conductor"),"main");

    public StormConductorRenderer(EntityRendererProvider.Context context) {
        super(context,"storm_conductor",.94F,.69F,10);
    }

    @Override protected float light(DungeonBossRenderState s) {
        return (.56F+.37F*s.casting+.16F*Mth.sin(s.ageInTicks*.37F))*(1-.72F*s.exposed);
    }

    @Override protected float eyes(DungeonBossRenderState s) {
        return .93F-.33F*s.exposed;
    }
}
