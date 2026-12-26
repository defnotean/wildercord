package dev.wildercord.mixin;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla seats a joining player first. Keep this seat assignment and
 * hand the oars to the pilot in the stern on both sides of the connection. */
@Mixin(AbstractBoat.class)
public abstract class HarborBoatMixin {
    @Inject(method="getControllingPassenger",at=@At("HEAD"),cancellable=true)
    private void wildercord$pilot(CallbackInfoReturnable<LivingEntity> result){
        var passengers=((AbstractBoat)(Object)this).getPassengers();
        if(passengers.size()==2 && passengers.get(1) instanceof OathholdCitizen pilot && pilot.atOars())
            result.setReturnValue(pilot);
    }
}
