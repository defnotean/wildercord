package dev.wildercord.client.wildlife;

import dev.wildercord.Wildercord;
import dev.wildercord.wildlife.ShrineCat;
import dev.wildercord.wildlife.ShrineCatRules;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Renders {@link ShrineCat} with each real cat's photo-matched skin and model features. */
public class ShrineCatRenderer extends MobRenderer<ShrineCat, ShrineCatRenderState, ShrineCatModel> {
	private final GuardianCatRenderer trial;
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Wildercord.id("shrine_cat"), "main");

	private static final Identifier[] TEXTURES = {
		Wildercord.id("textures/entity/shrine_cat_yuki.png"),
		Wildercord.id("textures/entity/shrine_cat_odie.png"),
		Wildercord.id("textures/entity/shrine_cat_freya.png"),
		Wildercord.id("textures/entity/shrine_cat_kuro.png")
	};

	public ShrineCatRenderer(EntityRendererProvider.Context context) {
		super(context, new ShrineCatModel(context.bakeLayer(LAYER)), 0.34F);
		trial = new GuardianCatRenderer(context);
	}

	@Override
	public Identifier getTextureLocation(ShrineCatRenderState state) {
		ShrineCatRules.Variant v = ShrineCatRules.Variant.byId(state.variant);
		return TEXTURES[v.id];
	}

	@Override
	public ShrineCatRenderState createRenderState() {
		return new ShrineCatRenderState();
	}

	@Override
	public void extractRenderState(ShrineCat cat, ShrineCatRenderState state, float partial) {
		super.extractRenderState(cat, state, partial);
		state.variant = cat.variant().id;
		state.role = cat.getRole();
		state.guardian = null;
		if (state.role == ShrineCatRules.ROLE_GUARDIAN) {
			state.guardian = trial.createRenderState();
			trial.extractRenderState(cat, state.guardian, partial);
		}
		// OrderedToSit is the keeper's server-side command. The pose bit
		// is what tracking clients and late joiners actually receive.
		state.sitting = cat.isInSittingPose();
		state.loafing = cat.isLoafing();
		state.tamed = cat.isTame();
		state.welcome = state.tamed && state.role == ShrineCatRules.ROLE_TAMED
			? dev.wildercord.wildlife.SuzuPosture.sample(cat.variant(),cat.welcome(),cat.level().getGameTime(),partial)
			: dev.wildercord.wildlife.SuzuPosture.IDLE;
		state.actionTick = cat.actionTick();
		state.earFlick = cat.earFlickTicks();
	}

	@Override
	public void submit(ShrineCatRenderState state, com.mojang.blaze3d.vertex.PoseStack stack,
			net.minecraft.client.renderer.SubmitNodeCollector collector,
			net.minecraft.client.renderer.state.level.CameraRenderState camera) {
		if (state.guardian != null) trial.submit(state.guardian, stack, collector, camera);
		else super.submit(state, stack, collector, camera);
	}

	@Override
	protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(ShrineCat cat, float partial) {
		var bounds = super.getBoundingBoxForCulling(cat, partial);
		return cat.getRole() == ShrineCatRules.ROLE_GUARDIAN ? bounds.inflate(1.57, 1, 1.57) : bounds;
	}
}
