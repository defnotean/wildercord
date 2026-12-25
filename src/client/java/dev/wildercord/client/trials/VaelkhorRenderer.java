package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.CullableEntityRenderer;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.trials.TrialScore;
import dev.wildercord.trials.TrialStroke;
import dev.wildercord.trials.TrialStation;
import dev.wildercord.trials.VaelkhorBoss;
import dev.wildercord.trials.VaelkhorRules;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Renders Vaelkhor's 1:1 40-bone Blockbench rig, emissive leyline veins, and safe-palette telegraphs. */
public final class VaelkhorRenderer extends CullableEntityRenderer<VaelkhorBoss, VaelkhorRenderState> {
	private static final Identifier SKIN = Wildercord.id("textures/entity/trials/vaelkhor.png");
	private static final Identifier INTENT = Wildercord.id("textures/entity/trials/vaelkhor_intent.png");
	private static final Identifier GLOW = Wildercord.id("textures/entity/trials/vaelkhor_glow.png");
	private static final Identifier GEO = Wildercord.id("models/entity/trials/vaelkhor.geo.json");
	private static final Identifier ANIM = Wildercord.id("animations/entity/trials/vaelkhor.animation.json");

	private static BedrockGeoRig sharedRig;
	private final TrialTelegraphs stations = new TrialTelegraphs(TrialScore.VAELKHOR);

	public VaelkhorRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.4F;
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
	public VaelkhorRenderState createRenderState() {
		return new VaelkhorRenderState();
	}

	@Override
	protected boolean shouldRenderEntity(VaelkhorBoss entity, Frustum frustum, double x, double y, double z, float partial) {
		boolean objective = entity.move() == VaelkhorRules.BELL_TOLL_CONDUIT || entity.move() == VaelkhorRules.LEYLINE_CATACLYSM;
		return superShouldRenderEntity(entity, frustum, x, y, z, partial)
			|| frustum.isVisible(entity.getBoundingBox().inflate(objective ? 36.0 : 8.0, 6.0, objective ? 36.0 : 8.0));
	}

	@Override
	public void extractRenderState(VaelkhorBoss entity, VaelkhorRenderState state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.bodyYaw = Mth.lerp(partial, entity.yBodyRotO, entity.yBodyRot);
		state.move = entity.move();
		state.elapsedTicks = entity.elapsed(partial);
		state.aimYaw = entity.aimYaw();
		state.phaseTwo = entity.phaseTwo();
		state.staggered = entity.staggered();
		state.hurtFlash = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partial) / 10.0F) : 0.0F;
		state.stations = TrialStation.active(entity, state.elapsedTicks);
		boolean swinging = state.move == VaelkhorRules.HALBERD_CLEAVE;
		if (swinging) state.bodyYaw = state.aimYaw;
		state.intent = swinging && entity.isAlive() ? TrialIntent.extract(state, entity.strokeStart(), TrialStroke.HALBERD,
			state.aimYaw, state.elapsedTicks, entity.drive(), entity.strokeLimit()) : null;
	}

	@Override
	public void submit(VaelkhorRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		stations.draw(poseStack, collector, state, state.stations, state.elapsedTicks);
		if (state.isInvisible) {
			return;
		}
		BedrockGeoRig rig = rig();
		String baseClip = state.move == VaelkhorRules.STRIDE ? "animation.vaelkhor.stride" : "animation.vaelkhor.idle";
		float baseSec = state.ageInTicks / 20.0F;
		var pattern = TrialScore.VAELKHOR.pattern(state.move);
		TrialStroke stroke = state.move == VaelkhorRules.HALBERD_CLEAVE ? TrialStroke.HALBERD : null;
		String actionClip = stroke != null ? stroke.action() : pattern != null ? "animation.vaelkhor." + pattern.clip() : switch (state.move) {
			case VaelkhorRules.BELL_TOLL_CONDUIT -> "animation.vaelkhor.bell_toll_conduit";
			case VaelkhorRules.LEYLINE_CATACLYSM -> "animation.vaelkhor.leyline_cataclysm";
			default -> null;
		};
		int contact = switch (state.move) {
			case VaelkhorRules.LEYLINE_CATACLYSM -> VaelkhorRules.CATACLYSM_TELL_TICKS;
			default -> 16;
		};
		float age = state.intent != null ? state.intent.action() : state.elapsedTicks;
		float actionSec = stroke != null ? stroke.time(age)
			: pattern != null ? pattern.clipTime(state.elapsedTicks) : BedrockGeoRig.strikeTime(state.elapsedTicks,contact);
		float actionWeight = stroke != null ? stroke.weight(age)
			: pattern != null ? pattern.weight(state.elapsedTicks)
			: actionClip == null ? 0.0F : Math.min(1.0F, state.elapsedTicks / 3.0F);

		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(state.hurtFlash > 0.0F));
		int tint = state.staggered ? 0xFFB8D4FF : 0xFFFFFFFF;

		poseStack.pushPose();
		if (state.intent != null) {
			var shift = state.intent.offset();
			poseStack.translate(shift.x, shift.y, shift.z);
		}
		RenderCompat.rotateDegrees(poseStack, Axis.YP, 180.0F - state.bodyYaw);
		poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);

		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.entityCutout(SKIN),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight, pose, buffer, state.lightCoords, overlay, tint));
		collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(GLOW),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight, pose, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));

		poseStack.popPose();
		if (state.intent != null) state.intent.draw(rig, INTENT, poseStack, collector);
	}

	@Override protected net.minecraft.world.phys.AABB cullingBounds(VaelkhorBoss creature, float partial) {
		return superCullingBounds(creature,partial).inflate(2.65,1.9,2.65);
	}
}
