package dev.wildercord.client.mixin;

import dev.wildercord.client.CastingPose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Carries a player's casting pose from the renderer to the model. */
@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements CastingPose, dev.wildercord.client.oathhold.KitePose.Access {
	@Unique private dev.wildercord.client.oathhold.KitePose wildercord$line;
	@Override public dev.wildercord.client.oathhold.KitePose wildercord$kite() { return wildercord$line; }
	@Override public void wildercord$kite(dev.wildercord.client.oathhold.KitePose pose) { wildercord$line = pose; }
	@Unique
	private String wildercord$shape = "";
	@Unique
	private float wildercord$progress = -1;
	@Unique
	private boolean wildercord$charging;
	@Unique
	private dev.wildercord.player.WildercordAttachments.CordLook wildercord$cord = dev.wildercord.player.WildercordAttachments.CordLook.NONE;
	/**
	 * How brightly the Cord's beads glow. Unlit until the renderer says otherwise (AvatarRendererMixin): a
	 * player drawn some other way (another mod's renderer, a preview) mustn't show its beads always lit.
	 */
	@Unique
	private float wildercord$glow = 0;

	@Override
	public dev.wildercord.player.WildercordAttachments.CordLook wildercord$cord() {
		return wildercord$cord;
	}

	@Override
	public void wildercord$setCord(dev.wildercord.player.WildercordAttachments.CordLook cord) {
		wildercord$cord = cord;
	}

	@Override
	public float wildercord$glow() {
		return wildercord$glow;
	}

	@Override
	public void wildercord$setGlow(float glow) {
		wildercord$glow = glow;
	}

	@Override
	public String wildercord$shape() {
		return wildercord$shape;
	}

	@Override
	public float wildercord$progress() {
		return wildercord$progress;
	}

	@Override
	public boolean wildercord$charging() {
		return wildercord$charging;
	}

	@Override
	public void wildercord$setPose(String shape, float progress, boolean charging) {
		wildercord$shape = shape;
		wildercord$progress = progress;
		wildercord$charging = charging;
	}
}
