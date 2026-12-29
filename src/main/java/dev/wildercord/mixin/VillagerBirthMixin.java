package dev.wildercord.mixin;

import dev.wildercord.folk.FamilyTable;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerMakeLove.class)
public abstract class VillagerBirthMixin {
    // Observe the successful birth behaviour, not creation of a preview,
    // placing an egg, village generation or a child from a command.
    @Inject(method="breed",at=@At("RETURN"))
    private void wildercord$welcomeChild(ServerLevel level,Villager first,Villager second,
            CallbackInfoReturnable<Optional<Villager>> result){
        var child=result.getReturnValue().orElse(null);
        if(child!=null)FamilyTable.welcome(level,first,second,child);
    }
}
