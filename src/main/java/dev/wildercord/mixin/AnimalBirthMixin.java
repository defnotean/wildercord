package dev.wildercord.mixin;

import dev.wildercord.folk.FamilyTable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public abstract class AnimalBirthMixin {
    // This callback runs before the child joins the world. Egg layers
    // may supply no child, and mod hooks can still veto the spawn.
    @Inject(method="finalizeSpawnChildFromBreeding",at=@At("TAIL"))
    private void wildercord$expectChild(ServerLevel level,Animal partner,@Nullable AgeableMob child,CallbackInfo ci){
        if(child!=null)FamilyTable.expect(level,(Animal)(Object)this,partner,child);
    }
}
