package dev.wildercord.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wildercord.aura.world.BossDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Resolve every claim on the same unmodified pair of values in {@link BossDamage#pierce}.
 * Both the armour and Protection steps must see only one share per reduction.
 * <p>
 * The whole method is wrapped because vanilla overwrites its {@code damage} parameter before returning, so an injector at
 * RETURN would see what the defence left as the blow it started from, and nothing would go through.
 */
@Mixin(LivingEntity.class)
public abstract class MasterPierceMixin {
	@WrapMethod(method = "getDamageAfterArmorAbsorb")
	private float wildercord$pierceArmour(DamageSource source, float damage, Operation<Float> original) {
		return pierced(source, damage, original.call(source, damage));
	}

	@WrapMethod(method = "getDamageAfterMagicAbsorb")
	private float wildercord$pierceProtection(DamageSource source, float damage, Operation<Float> original) {
		return pierced(source, damage, original.call(source, damage));
	}

	private float pierced(DamageSource source, float before, float after) {
		return BossDamage.pierce((LivingEntity) (Object) this, source, before, after);
	}
}
