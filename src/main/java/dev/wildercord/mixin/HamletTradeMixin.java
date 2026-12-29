package dev.wildercord.mixin;

import dev.wildercord.content.SacredPigQuest;
import dev.wildercord.town.Hamlets;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Individual hamlet roles on otherwise ordinary villagers. */
@Mixin(Villager.class)
public abstract class HamletTradeMixin {
	// Only the keeper has a recorded performance. Muting the entity would
	// also mute her speech and physical reactions. Leave traders alone.
	@Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
	private void wildercord$keeperVoice(CallbackInfoReturnable<SoundEvent> result) {
		Villager villager = (Villager) (Object) this;
		if (villager.entityTags().contains(SacredPigQuest.PRIEST_TAG)) result.setReturnValue(null);
	}

	@Inject(method = "rewardTradeXp", at = @At("HEAD"))
	private void wildercord$hamletTraded(MerchantOffer offer, CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		dev.wildercord.folk.WayVendor.traded(villager, offer);
		if (villager.getTradingPlayer() instanceof ServerPlayer player) Hamlets.traded(player, villager);
	}
}
