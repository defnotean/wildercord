package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.CullableEntityRenderer;
import dev.wildercord.client.compat.RenderCompat;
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
	private static final Identifier GLOW = Wildercord.id("textures/entity/trials/vaelkhor_glow.png");
	private static final Identifier MARK = Wildercord.id("textures/entity/trials/vaelkhor_mark.png");
	private static final Identifier GEO = Wildercord.id("models/entity/trials/vaelkhor.geo.json");
	private static final Identifier ANIM = Wildercord.id("animations/entity/trials/vaelkhor.animation.json");

	private static BedrockGeoRig sharedRig;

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
		return superShouldRenderEntity(entity, frustum, x, y, z, partial)
			|| frustum.isVisible(entity.getBoundingBox().inflate(18.0, 4.0, 18.0));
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
		state.conduitMask = entity.conduitMask();
		state.soakCount = entity.soakCount();
		state.soakFilledMask = entity.soakFilledMask();
		double px = Mth.lerp(partial, entity.xo, entity.getX());
		double pz = Mth.lerp(partial, entity.zo, entity.getZ());
		var center = entity.effectiveCenter();
		state.centerOffsetX = (float) (center.getX() + 0.5 - px);
		state.centerOffsetZ = (float) (center.getZ() + 0.5 - pz);
		for (int i = 0; i < 3; i++) {
			state.soakX[i] = entity.soakOffsetX(i);
			state.soakZ[i] = entity.soakOffsetZ(i);
		}
	}

	@Override
	public void submit(VaelkhorRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		if (state.isInvisible) {
			return;
		}
		BedrockGeoRig rig = rig();
		String baseClip = state.move == VaelkhorRules.STRIDE ? "animation.vaelkhor.stride" : "animation.vaelkhor.idle";
		float baseSec = state.ageInTicks / 20.0F;
		String actionClip = switch (state.move) {
			case VaelkhorRules.HALBERD_CLEAVE -> "animation.vaelkhor.halberd_cleave";
			case VaelkhorRules.BELL_TOLL_CONDUIT -> "animation.vaelkhor.bell_toll_conduit";
			case VaelkhorRules.LEYLINE_CATACLYSM -> "animation.vaelkhor.leyline_cataclysm";
			default -> null;
		};
		int contact = switch (state.move) {
			case VaelkhorRules.HALBERD_CLEAVE -> VaelkhorRules.CLEAVE_TELL_TICKS;
			case VaelkhorRules.LEYLINE_CATACLYSM -> VaelkhorRules.CATACLYSM_TELL_TICKS;
			default -> 16;
		};
		float actionSec = BedrockGeoRig.strikeTime(state.elapsedTicks,contact);
		float actionWeight = actionClip == null ? 0.0F : Math.min(1.0F, state.elapsedTicks / 3.0F);

		int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(state.hurtFlash > 0.0F));
		int tint = state.staggered ? 0xFFB8D4FF : 0xFFFFFFFF;

		poseStack.pushPose();
		RenderCompat.rotateDegrees(poseStack, Axis.YP, 180.0F - state.bodyYaw);
		poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);

		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.entityCutout(SKIN),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight, pose, buffer, state.lightCoords, overlay, tint));
		collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(GLOW),
			(pose, buffer) -> rig.poseAndSubmit(baseClip, baseSec, actionClip, actionSec, actionWeight, pose, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));

		poseStack.popPose();

		if (state.move == VaelkhorRules.HALBERD_CLEAVE || state.move == VaelkhorRules.LEYLINE_CATACLYSM
			|| (state.move == VaelkhorRules.BELL_TOLL_CONDUIT && state.conduitMask != 0)) {
			collector.order(2).submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(MARK),
				(pose, buffer) -> drawTelegraphs(state, pose, buffer));
		}
	}

	private static void drawTelegraphs(VaelkhorRenderState s, PoseStack.Pose p, VertexConsumer b) {
		if (s.move == VaelkhorRules.HALBERD_CLEAVE && s.elapsedTicks <= VaelkhorRules.CLEAVE_ACTIVE_END_TICKS) {
			int color = TrialTelegraphs.color(s.elapsedTicks >= VaelkhorRules.CLEAVE_TELL_TICKS ? 0xEEFFF1A0 : 0xCCF04050);
			TrialTelegraphs.cleaveCone(p, b, s.aimYaw, (float) VaelkhorRules.CLEAVE_HALF_ANGLE_RAD, (float) VaelkhorRules.CLEAVE_REACH, color);
		} else if (s.move == VaelkhorRules.LEYLINE_CATACLYSM && s.soakCount > 0) {
			for (int i = 0; i < s.soakCount; i++) {
				boolean filled = (s.soakFilledMask & (1 << i)) != 0;
				int color = TrialTelegraphs.color(filled ? 0xDD40E8B0 : 0xDDF05830);
				TrialTelegraphs.ring(p, b, s.centerOffsetX + s.soakX[i], s.centerOffsetZ + s.soakZ[i], (float) VaelkhorRules.SOAK_RADIUS, color);
			}
		} else if (s.move == VaelkhorRules.BELL_TOLL_CONDUIT && s.conduitMask != 0) {
			int color = TrialTelegraphs.color(0xCC3CE8E0);
			for (int i = 0; i < 4; i++) {
				if ((s.conduitMask & (1 << i)) != 0) {
					float tx = s.centerOffsetX + VaelkhorRules.CONDUIT_OFFSETS[i][0];
					float tz = s.centerOffsetZ + VaelkhorRules.CONDUIT_OFFSETS[i][1];
					TrialTelegraphs.line(p, b, 0.0F, 0.0F, tx, tz, 0.11F, color);
					TrialTelegraphs.ring(p, b, tx, tz, 1.8F, color);
				}
			}
		}
	}

	@Override protected net.minecraft.world.phys.AABB cullingBounds(VaelkhorBoss creature, float partial) {
		return superCullingBounds(creature,partial).inflate(2.65,1.9,2.65);
	}
}
