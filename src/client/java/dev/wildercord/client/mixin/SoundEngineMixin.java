package dev.wildercord.client.mixin;

import dev.wildercord.client.HouseMix;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Initial playback and tickable updates both consult this value.
 * Minecraft's master volume and category faders still apply downstream. */
@Mixin(AbstractSoundInstance.class)
abstract class SoundEngineMixin {
    @Inject(method="getVolume", at=@At("RETURN"), cancellable=true)
    private void wildercord$mix(CallbackInfoReturnable<Float> result) {
        float volume=result.getReturnValueF();
        float mixed=HouseMix.gain((SoundInstance)(Object)this,volume);
        if (mixed!=volume) result.setReturnValue(mixed);
    }
}
