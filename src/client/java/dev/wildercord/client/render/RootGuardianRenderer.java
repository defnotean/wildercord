package dev.wildercord.client.render;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.RootGuardian;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public final class RootGuardianRenderer extends DungeonBossRenderer<RootGuardian> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("root_guardian"),"main");

    public RootGuardianRenderer(EntityRendererProvider.Context context) {
        super(context,"root_guardian",.98F,1.29F,9);
    }

    @Override protected float light(DungeonBossRenderState s) {
        return .33F+.18F*s.rootBindings+.31F*s.exposed;
    }

    @Override protected float eyes(DungeonBossRenderState s) {
        return .66F+.34F*Math.max(s.exposed,s.casting);
    }
}
