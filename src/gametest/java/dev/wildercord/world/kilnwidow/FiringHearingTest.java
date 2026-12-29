package dev.wildercord.world.kilnwidow;

import dev.wildercord.aura.world.ShrineHearing;
import dev.wildercord.aura.world.ShrineSound;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.List;

public final class FiringHearingTest extends ShrineHearing {
    @Override protected ShrineSound family(){return ShrineSound.WIDOW;}

    @Override protected void summon(int id,boolean second){
        var guardian=KilnWidowContent.WIDOW.create(level,EntitySpawnReason.COMMAND);
        actor=guardian;
        guardian.bind(center.below(),center.offset(0,-1,-12));
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        level.addFreshEntity(guardian);
        check(guardian.challenge(target),"Challenge refused");
        if(second)guardian.setHealth(guardian.getMaxHealth()*.45F);
        guardian.begin(level,List.of(target),id);
        check(guardian.secondPhase()==second,"Unexpected phase");
        check(guardian.move()==id,"Unexpected attack");
    }
}
