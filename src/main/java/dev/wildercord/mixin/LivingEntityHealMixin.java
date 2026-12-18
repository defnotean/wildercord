package dev.wildercord.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wildercord.cast.CraftedRunes;
import dev.wildercord.cast.Effects;
import dev.wildercord.cast.PlayerAffinities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Every way health comes back (Regeneration, a potion, food, a healing spell) goes through {@code heal}:
 * <ul>
 *   <li>a creature under a Gash can't heal at all (setting health outright, as a death save does, isn't
 *       healing, so that still works);</li>
 *   <li>healing others feeds life: health a player's spell restores to someone else (an ally, a pet) while
 *       it's being applied counts toward the caster's life affinity, by what it actually restored;</li>
 *   <li>and toward the spell's mastery (see {@code cast.Mastery}), which also counts healing yourself in danger.</li>
 * </ul>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHealMixin {
	@WrapMethod(method = "heal")
	private void wildercord$heal(float amount, Operation<Void> original) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (CraftedRunes.gashed(self)) {
			return;
		}
		boolean track = amount > 0.0F && !self.level().isClientSide() && self.isAlive();
		float before = track ? self.getHealth() : 0.0F;
		original.call(amount);
		if (!track || !self.isAlive()) {
			return;
		}
		float restored = Math.max(0.0F, self.getHealth() - before);
		if (restored <= 0.0F) {
			return;
		}
		if (Effects.applying() instanceof ServerPlayer healer && healer != self) {
			PlayerAffinities.healed(healer, self, restored);
		}
		if (Effects.applyingCast() != null) {
			dev.wildercord.cast.Mastery.healed(Effects.applyingCast(), self, restored);
		}
	}
}
