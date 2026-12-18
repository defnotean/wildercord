package dev.wildercord.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.fx.ScreenEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Camera shake from big magic, applied where the view already bobs when you're hurt. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@org.spongepowered.asm.mixin.Unique
	private final Matrix4f wildercord$scratchMat = new Matrix4f();

	@Inject(method = "extract", at = @At("HEAD"))
	private void wildercord$presentationFrame(CallbackInfo ci) { dev.wildercord.client.CombatPresentation.beginFrame(); }
	@Inject(method = "render", at = @At("RETURN"))
	private void wildercord$presentationFrameDone(CallbackInfo ci) { dev.wildercord.client.CombatPresentation.endFrame(); }

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void wildercord$shake(CameraRenderState camera, PoseStack pose, CallbackInfo ci) {
		if (dev.wildercord.client.combat.ArticulatedCombat.stableCamera()) { ci.cancel(); return; }
		wildercord$scratchMat.identity();
		ScreenEffects.applyShake(wildercord$scratchMat, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
		pose.mulPose(wildercord$scratchMat);
	}
	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void wildercord$stableView(CameraRenderState camera, PoseStack pose, CallbackInfo ci) {
		if (dev.wildercord.client.combat.ArticulatedCombat.stableCamera()) ci.cancel();
	}
}
