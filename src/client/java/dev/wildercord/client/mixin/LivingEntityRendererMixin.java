package dev.wildercord.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.render.EventMantle;
import dev.wildercord.client.render.FolkPortrait;
import dev.wildercord.client.render.RuneMarksLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Carries a Runebound's rune marks into its render state, where {@link RuneMarksLayer} draws them.
 * A render layer only ever sees the state, never the entity, and there is no event for this step.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin implements dev.wildercord.client.combat.ArticulatedRendererAccess {
	@org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
	protected java.util.List<net.minecraft.client.renderer.entity.layers.RenderLayer<?, ?>> layers;
	@org.spongepowered.asm.mixin.Shadow
	protected net.minecraft.client.model.EntityModel<?> model;
	@Override public java.util.List<net.minecraft.client.renderer.entity.layers.RenderLayer<?, ?>> wildercord$layers() { return layers; }
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
		at = @At("TAIL"))
	private void wildercord$runeMarks(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
		RuneMarksLayer.extract(entity, state, partial);
		EventMantle.extract(entity, state, partial);
		FolkPortrait.extract(entity, state, partial);
		boolean known = (!(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState)
			|| model.getClass() == net.minecraft.client.model.player.PlayerModel.class
				&& model instanceof dev.wildercord.client.combat.ArticulatedModelAccess owner && owner.wildercord$bodyOwned()) && layers.stream().allMatch(dev.wildercord.client.combat.ArticulatedCombat::knownLayer);
		state.setData(dev.wildercord.client.combat.ArticulatedCombat.KNOWN_LAYERS, known);
		state.setData(dev.wildercord.client.combat.ArticulatedArmorRenderer.READY,
			model instanceof dev.wildercord.client.combat.ArticulatedModelAccess access && access.wildercord$bodyOwned() && access.wildercord$armor() != null && access.wildercord$armor().supportsAssets()
				&& layers.stream().filter(layer -> layer.getClass() == dev.wildercord.client.combat.ArticulatedArmorLayer.class).count() == 1
				&& layers.stream().noneMatch(layer -> layer instanceof net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer<?, ?, ?>));
		var shellLayers = layers.stream().filter(layer -> layer.getClass() == dev.wildercord.client.render.AuraShellLayer.class).toList();
		var shell = shellLayers.size() == 1 ? ((dev.wildercord.client.render.AuraShellLayer) shellLayers.getFirst()).articulated() : null;
		state.setData(dev.wildercord.client.combat.ArticulatedAuraShellRenderer.READY, shell != null && shell.owner() == model ? shell : null);
	}

	@Unique private FolkPortrait wildercord$people;
	@Unique private EventMantle wildercord$leaders;

	@Inject(method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;",
		at = @At("HEAD"), cancellable = true)
	private void wildercord$replaceSuit(LivingEntityRenderState v, boolean visible, boolean translucent, boolean outline, CallbackInfoReturnable<RenderType> ci) {
		if (EventMantle.replace(v) || FolkPortrait.present(v)) ci.setReturnValue(null);
		else if (visible && EventMantle.rival(v)) {
			ci.setReturnValue(net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(
				dev.wildercord.Wildercord.id("textures/entity/overhaul/mirror_coat.png")));
		}
	}

	@Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z",
		at = @At("HEAD"), cancellable = true)
	private void wildercord$skipOldClothes(LivingEntityRenderState v, CallbackInfoReturnable<Boolean> ci) {
		if (EventMantle.replace(v) || FolkPortrait.present(v)) ci.setReturnValue(false);
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
		at = @At("TAIL"))
	private void wildercord$leader(LivingEntityRenderState v, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		if (FolkPortrait.present(v)) {
			if (wildercord$people == null) wildercord$people = new FolkPortrait();
			wildercord$people.submit(v, stack, collector);
			return;
		}
		if (!EventMantle.present(v)) return;
		if (wildercord$leaders == null) wildercord$leaders = new EventMantle();
		wildercord$leaders.submit(v, stack, collector);
	}
}
