package dev.wildercord.world.kilnwidow;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.List;
import static dev.wildercord.world.kilnwidow.KilnWidowRules.*;

public final class FiringGalleryTest extends TimedGallery {
    private boolean second;

    @Override protected void record() {
        for(int p=0;p<2;p++) {
            second=p==1;
            for(int i=0;i<6;i++) {
                int id=nextMove(i,second);
                runAction(id,Firing.of(id,second));
            }
        }
        total(34);
    }

    @Override protected void enter() {
        challenger(origin.add(0,0,5.5));
        var guardian=KilnWidowContent.WIDOW.create(level,EntitySpawnReason.COMMAND);
        actor=guardian;
        guardian.bind(center.below(),center.offset(0,-1,-12));
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        level.addFreshEntity(guardian);
        check(guardian.challenge(target),"Challenge refused");
        if(second)guardian.setHealth(guardian.getMaxHealth()*.45F);
        guardian.begin(level,List.of(target),slot);
        check(guardian.secondPhase()==second,"Unexpected phase");
        camera(8.3,4.9,14.32,0,1.82,2.56);
    }

    @Override protected boolean eyeLevel(){return second;}
    @Override protected int move(){return ((KilnWidow)actor).move();}
    @Override protected void step(int t){throw new AssertionError("Unexpected unscored move");}
    @Override protected void leave(){
        check(actor.position().distanceToSqr(origin)<.0001,"Off plinth");
        super.leave();
    }
}
