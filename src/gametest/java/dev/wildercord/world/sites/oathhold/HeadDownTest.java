package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.OfferedHand;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.DogAtTheDance.*;

public final class HeadDownTest extends FourFeetTest {
    @Override protected void exercise(boolean repeat){
        try(var roll=startRoll(false)){
            visit("room");
            pick(0);pick(2);listen(roll,"pass");
            closeWindow();
            server(()->check(memory()==Before.ROOM && !actor.day().stage().dog().busy(),"refusal overridden"));
            visit("room_kept");
            listen(roll,"still");
            pick(0);
            server(()->{dog.setOrderedToSit(true);dog.setInSittingPose(true);});
            pick(0);
            listen(roll,"late");picture("sit_respected");
            closeWindow();
            var spot=world.getServer().computeOnServer(s->dog.position());
            client.waitTicks(122);
            server(()->{
                check(dog.distanceToSqr(spot)<.02 && dog.isOrderedToSit() && dog.isInSittingPose(),"a sit was overruled");
                check(!OfferedHand.ready(dog,user()) && !FolkTalk.inConversation(user()),"still available");
                check(Life.history(dog).last(Life.identity(actor),SHARED)==null && memory()==Before.ROOM,
                    "a turned down invitation was counted");
                check(!actor.day().stage().dog().busy() && actor.poleState()==0,"stranded actor");
            });
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
