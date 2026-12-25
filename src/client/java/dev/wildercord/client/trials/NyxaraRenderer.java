package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.CullableEntityRenderer;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.trials.TrialScore;
import dev.wildercord.trials.TrialStation;
import dev.wildercord.trials.NyxaraBoss;
import dev.wildercord.trials.NyxaraRules;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Renders Nyxara's articulated rig, emissive astral script, and eclipse telegraphs. */
public final class NyxaraRenderer extends CullableEntityRenderer<NyxaraBoss, NyxaraRenderState> {
	private static final Identifier SKIN = Wildercord.id("textures/entity/trials/nyxara.png");
	private static final Identifier GLOW = Wildercord.id("textures/entity/trials/nyxara_glow.png");
	private static final Identifier GEO = Wildercord.id("models/entity/trials/nyxara.geo.json");
	private static final Identifier ANIM = Wildercord.id("animations/entity/trials/nyxara.animation.json");

	private static BedrockGeoRig sharedRig;
	private final TrialTelegraphs stations = new TrialTelegraphs(TrialScore.NYXARA);

	public NyxaraRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.3F;
		sharedRig = null;
		dev.wildercord.client.fx.AuraBlade.clearShapes();
	}

	private static BedrockGeoRig rig() {
		if (sharedRig == null) {
			sharedRig = BedrockGeoRig.load(GEO, ANIM);
		}
		return sharedRig;
	}

	@Override
	public NyxaraRenderState createRenderState() {
		return new NyxaraRenderState();
	}

	@Override
	protected boolean shouldRenderEntity(NyxaraBoss entity, Frustum frustum, double x, double y, double z, float partial) {
		boolean objective = entity.move() == NyxaraRules.PRISM_CONVERGENCE || entity.move() == NyxaraRules.TOTAL_ECLIPSE;
		return superShouldRenderEntity(entity, frustum, x, y, z, partial)
			|| frustum.isVisible(entity.getBoundingBox().inflate(objective ? 36.0 : 8.0, 6.0, objective ? 36.0 : 8.0));
	}

	@Override
	public void extractRenderState(NyxaraBoss entity, NyxaraRenderState state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.bodyYaw = Mth.lerp(partial, entity.yBodyRotO, entity.yBodyRot);
		state.move = entity.move();
		state.elapsedTicks = entity.elapsed(partial);
		state.aimYaw = entity.aimYaw();
		state.phaseTwo = entity.phaseTwo();
		state.staggered = entity.staggered();
		state.hurtFlash = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partial) / 10.0F) : 0.0F;
		state.stations = TrialStation.active(entity, state.elapsedTicks);
	}

	@Override
	public void submit(NyxaraRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		stations.draw(poseStack, collector, state, state.stations, state.elapsedTicks);
		if (state.isInvisible) return;
		BedrockGeoRig rig = rig();
		String baseClip = state.move == NyxaraRules.STRIDE ? "animation.nyxara.stride" : "animation.nyxara.idle";
		float baseSec = state.ageInTicks / 20.0F;
		var pattern = TrialScore.NYXARA.pattern(state.move);
		String actionClip = pattern != null ? "animation.nyxara." + pattern.clip() : switch (state.move) {
			case NyxaraRules.PRISM_CONVERGENCE -> "animation.nyxara.prism_convergence";
			case NyxaraRules.TOTAL_ECLIPSE -> "animation.nyxara.total_eclipse";
			default -> null;
		};
		int contact = switch (state.move) {
			case NyxaraRules.TOTAL_ECLIPSE -> NyxaraRules.ECLIPSE_TELL_TICKS;
			default -> 16;
		};
		float actionSec = pattern != null ? pattern.clipTime(state.elapsedTicks) : BedrockGeoRig.strikeTime(state.elapsedTicks,contact);
		float actionWeight = pattern != null ? pattern.weight(state.elapsedTicks)
			: actionClip == null ? 0.0F : Math.min(1.0F, state.elapsedTicks / 3.0F);

		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(state.hurtFlash > 0.0F));
		int tint = state.staggered ? 0xFFB8D4FF : 0xFFFFFFFF;

		poseStack.pushPose();
		RenderCompat.rotateDegrees(poseStack, Axis.YP, 180.0F - state.bodyYaw);
		poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);

		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.entityCutout(SKIN),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight,
				pose, buffer, state.lightCoords, overlay, tint));
		collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(GLOW),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight,
				pose, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));

		poseStack.popPose();
	}

	@Override protected net.minecraft.world.phys.AABB cullingBounds(NyxaraBoss creature, float partial) {
		return superCullingBounds(creature,partial).inflate(2.65,1.9,2.65);
	}
}
