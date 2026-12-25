package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.CullableEntityRenderer;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.trials.TrialScore;
import dev.wildercord.trials.TrialStroke;
import dev.wildercord.trials.TrialStation;
import dev.wildercord.trials.KharvokBoss;
import dev.wildercord.trials.KharvokRules;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Renders Kharvok's articulated rig, emissive furnace glow, and foundry combat telegraphs. */
public final class KharvokRenderer extends CullableEntityRenderer<KharvokBoss, KharvokRenderState> {
	private static final Identifier SKIN = Wildercord.id("textures/entity/trials/kharvok.png");
	private static final Identifier INTENT = Wildercord.id("textures/entity/trials/kharvok_intent.png");
	private static final Identifier GLOW = Wildercord.id("textures/entity/trials/kharvok_glow.png");
	private static final Identifier GEO = Wildercord.id("models/entity/trials/kharvok.geo.json");
	private static final Identifier ANIM = Wildercord.id("animations/entity/trials/kharvok.animation.json");

	private static BedrockGeoRig sharedRig;
	private final TrialTelegraphs stations = new TrialTelegraphs(TrialScore.KHARVOK);

	public KharvokRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.45F;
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
	public KharvokRenderState createRenderState() {
		return new KharvokRenderState();
	}

	@Override
	protected boolean shouldRenderEntity(KharvokBoss entity, Frustum frustum, double x, double y, double z, float partial) {
		boolean objective = entity.move() == KharvokRules.CHAIN_SHACKLE || entity.move() == KharvokRules.CRUCIBLE_MELTDOWN;
		return superShouldRenderEntity(entity, frustum, x, y, z, partial)
			|| frustum.isVisible(entity.getBoundingBox().inflate(objective ? 36.0 : 8.0, 6.0, objective ? 36.0 : 8.0));
	}

	@Override
	public void extractRenderState(KharvokBoss entity, KharvokRenderState state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.bodyYaw = Mth.lerp(partial, entity.yBodyRotO, entity.yBodyRot);
		state.move = entity.move();
		state.elapsedTicks = entity.elapsed(partial);
		state.aimYaw = entity.aimYaw();
		state.phaseTwo = entity.phaseTwo();
		state.staggered = entity.staggered();
		state.hurtFlash = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partial) / 10.0F) : 0.0F;
		state.stations = TrialStation.active(entity, state.elapsedTicks);
		boolean swinging = state.move == KharvokRules.ANVIL_SHATTER;
		if (swinging) state.bodyYaw = state.aimYaw;
		state.intent = swinging && entity.isAlive() ? TrialIntent.extract(state, entity.strokeStart(), TrialStroke.HAMMER,
			state.aimYaw, state.elapsedTicks, entity.drive(), entity.strokeLimit()) : null;
	}

	@Override
	public void submit(KharvokRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		stations.draw(poseStack, collector, state, state.stations, state.elapsedTicks);
		if (state.isInvisible) return;
		BedrockGeoRig rig = rig();
		String baseClip = state.move == KharvokRules.STRIDE ? "animation.kharvok.stride" : "animation.kharvok.idle";
		float baseSec = state.ageInTicks / 20.0F;
		var pattern = TrialScore.KHARVOK.pattern(state.move);
		TrialStroke stroke = state.move == KharvokRules.ANVIL_SHATTER ? TrialStroke.HAMMER : null;
		String actionClip = stroke != null ? stroke.action() : pattern != null ? "animation.kharvok." + pattern.clip() : switch (state.move) {
			case KharvokRules.CHAIN_SHACKLE -> "animation.kharvok.chain_shackle";
			case KharvokRules.CRUCIBLE_MELTDOWN -> "animation.kharvok.crucible_meltdown";
			default -> null;
		};
		int contact = switch (state.move) {
			case KharvokRules.CRUCIBLE_MELTDOWN -> KharvokRules.MELTDOWN_TELL_TICKS;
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
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight,
				pose, buffer, state.lightCoords, overlay, tint));
		collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(GLOW),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight,
				pose, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));

		poseStack.popPose();
		if (state.intent != null) state.intent.draw(rig, INTENT, poseStack, collector);
	}

	@Override protected net.minecraft.world.phys.AABB cullingBounds(KharvokBoss creature, float partial) {
		return superCullingBounds(creature,partial).inflate(2.65,1.9,2.65);
	}
}
