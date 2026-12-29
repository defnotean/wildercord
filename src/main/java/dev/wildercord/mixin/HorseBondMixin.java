package dev.wildercord.mixin;

import dev.wildercord.wildlife.MountBonds;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla assigns the saved owner directly, after setTamed. Real
 * loads are handled once by ENTITY_LOAD. A data edit to a live mount
 * needs the same reconciliation after the entire owner field is read. */
@Mixin(AbstractHorse.class)
abstract class HorseBondMixin {
    @Inject(method={"setOwner","readAdditionalSaveData"},at=@At("RETURN"))
    private void wildercord$keeperChanged(CallbackInfo ci){
        MountBonds.changed((AbstractHorse)(Object)this);
    }
    @Inject(method="setTamed",at=@At("RETURN"))
    private void wildercord$released(boolean tamed,CallbackInfo ci){
        if(!tamed)MountBonds.changed((AbstractHorse)(Object)this);
    }
}
