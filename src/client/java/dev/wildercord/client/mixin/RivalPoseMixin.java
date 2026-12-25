package dev.wildercord.client.mixin;

import dev.wildercord.client.render.EventMantle;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ZombieModel.class)
public abstract class RivalPoseMixin {
    @Inject(method="setupAttackAnimation(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)V",
        at=@At("HEAD"),cancellable=true)
    private void wildercord$rivalHands(ZombieRenderState state,CallbackInfo ci){
        if(!EventMantle.rival(state))return;
        EventMantle.conduct((ZombieModel<?>)(Object)this,state);
        ci.cancel();
    }
}
