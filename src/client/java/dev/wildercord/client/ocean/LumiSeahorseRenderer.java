package dev.wildercord.client.ocean;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.ocean.LumiSeahorse;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public final class LumiSeahorseRenderer extends MobRenderer<LumiSeahorse, OceanRenderStates.LumiSeahorseState, LumiSeahorseModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Wildercord.id("lumi_seahorse"), "main");
	private static final Identifier SKIN = Wildercord.id("textures/entity/ocean/lumi_seahorse.png");
	private static final Identifier GLOW = Wildercord.id("textures/entity/ocean/lumi_seahorse_glow.png");

	public LumiSeahorseRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new LumiSeahorseModel(ctx.bakeLayer(LAYER)), 0.5F);
		addLayer(new BioGlowLayer(this));
	}

	static final class Manner extends OceanRenderStates.LumiSeahorseState {
		float answer, pace, side;
		boolean calling;
	}

	@Override
	public OceanRenderStates.LumiSeahorseState createRenderState() {
		return new Manner();
	}

	@Override
	public Identifier getTextureLocation(OceanRenderStates.LumiSeahorseState state) {
		return SKIN;
	}

	@Override
	public void extractRenderState(LumiSeahorse entity, OceanRenderStates.LumiSeahorseState state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.saddled = entity.isSaddled();
		state.dashTicks = entity.getDashTicks();
		if (state instanceof Manner fins) {
			fins.answer = entity.greeting(partial);
			fins.calling = entity.reachingForDiver();
			int play = dev.wildercord.folk.Temperament.innate(entity.getUUID(),
				dev.wildercord.folk.Temperament.Trait.PLAYFULNESS);
			fins.pace = .88F + .0024F * play;
			fins.side = (entity.getUUID().getLeastSignificantBits() & 1L) == 1 ? 1F : -1F;
		}
	}

	@Override
	protected void scale(OceanRenderStates.LumiSeahorseState state, PoseStack pose) {
		pose.scale(0.5F, 0.5F, 0.5F);
	}

	private static final class BioGlowLayer extends RenderLayer<OceanRenderStates.LumiSeahorseState, LumiSeahorseModel> {
		private final RenderType glowType = RenderTypes.eyes(GLOW);

		BioGlowLayer(RenderLayerParent<OceanRenderStates.LumiSeahorseState, LumiSeahorseModel> parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack pose, SubmitNodeCollector collector, int light, OceanRenderStates.LumiSeahorseState state, float yaw, float pitch) {
			if (state.isInvisible) return;
			RenderCompat.submitModel(collector.order(1), getParentModel(), state, pose, glowType, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, state.outlineColor);
		}
	}
}
