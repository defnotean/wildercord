package dev.wildercord.trials;

import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;

/** Start a normal fight at a chosen point in the production rotation.
 * No moves, contacts, cooldowns or controller flags are forced. */
abstract class TrialStage extends CombatGallery {
    protected final void guardian(TrialScore guardian,int move,boolean secondPhase) {
        challenger(origin.add(0,0,3));
        actor=switch(guardian) {
            case KHARVOK -> CoopTrialContent.KHARVOK.create(level,EntitySpawnReason.COMMAND);
            case NYXARA -> CoopTrialContent.NYXARA.create(level,EntitySpawnReason.COMMAND);
            case VAELKHOR -> CoopTrialContent.VAELKHOR.create(level,EntitySpawnReason.COMMAND);
        };
        check(actor!=null,guardian.name());
        ((TrialBoss)actor).configureTrial(center,center.offset(0,0,-17),center.offset(0,0,17),1,false);
        if(secondPhase) actor.setHealth(actor.getMaxHealth()*.45F);
        int previous=0;
        while(previous<20 && guardian.move(previous,secondPhase)!=move) previous++;
        check(previous<20,"Unreachable "+guardian+" "+move);
        try {
            var count=actor.getClass().getDeclaredField("completedAttacks");
            count.setAccessible(true);
            count.setInt(actor,previous);
        } catch(ReflectiveOperationException ex) { throw new AssertionError(ex); }
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        level.addFreshEntity(actor);
    }

    protected final int move() {
        return switch(actor) {
            case VaelkhorBoss boss -> boss.move();
            case NyxaraBoss boss -> boss.move();
            case KharvokBoss boss -> boss.move();
            default -> throw new AssertionError();
        };
    }
}
