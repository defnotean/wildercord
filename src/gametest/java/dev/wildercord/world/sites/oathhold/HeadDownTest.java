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
            // Reuse the actual crossing that displaced the sitting dog.
            // Place it once while arranging the interruption, before the
            // choice and before measuring the following dance.
            server(()->{
                var foot=net.minecraft.world.phys.Vec3.atBottomCenterOf(actor.workplace());
                dog.snapTo(foot.x-.2011014,foot.y,foot.z-3.2233258,28,0);
                dog.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                dog.setOrderedToSit(true);dog.setInSittingPose(true);
            });
            pick(0);
            listen(roll,"late");picture("sit_respected");
            closeWindow();
            view("front_of_crossing",-44.35,2.62,623.59,-47.64,1.74,625.44);
            var spot=world.getServer().computeOnServer(s->dog.position());
            long start=world.getServer().computeOnServer(s->level.getGameTime());
            double maxTravel=0,near=100;
            boolean pictured=false,displaced=false,sat=true;
            long elapsed=0;
            for(int n=0;n<Mummer.CYCLE*2;n++){
                var sample=world.getServer().computeOnServer(s->{
                    var age=level.getGameTime();
                    return new Sample(age-start,age%Mummer.CYCLE,actor.distanceTo(dog),
                        dog.distanceToSqr(spot),dog.isOrderedToSit(),dog.isInSittingPose(),actor.position(),dog.position());
                });
                maxTravel=Math.max(maxTravel,sample.moved);
                near=Math.min(near,sample.gap);
                boolean left=sample.moved>.000001,still=sample.ordered && sample.pose;
                if(left!=displaced || (!still && sat) || n%40==0 || sample.gap<.85)
                    System.out.println("PAW boundary "+sample);
                sat&=still;
                displaced=left;
                if(!pictured && sample.gap<.93){picture("close_sit");pictured=true;}
                elapsed=sample.elapsed;
                if(elapsed>=Mummer.CYCLE)break;
                client.waitTicks(1);
            }
            check(elapsed>=Mummer.CYCLE,"dance ended early");
            System.out.println("PAW lap closest "+near+" furthest "+Math.sqrt(maxTravel)+" stayed "+sat);
            check(near<1.18 && pictured,"no crossing: "+near);
            check(sat && maxTravel<.02,"seat changed, travel "+Math.sqrt(maxTravel)+" stayed "+sat);
            server(()->{
                check(!OfferedHand.ready(dog,user()) && !FolkTalk.inConversation(user()),"still available");
                check(Life.history(dog).last(Life.identity(actor),SHARED)==null && memory()==Before.ROOM,
                    "a turned down invitation was counted");
                check(!actor.day().stage().dog().busy() && actor.poleState()==0,"stranded actor");
            });
        }
    }
    private record Sample(long elapsed,long phase,double gap,double moved,boolean ordered,boolean pose,
                          net.minecraft.world.phys.Vec3 actor,net.minecraft.world.phys.Vec3 dog){}
    @Override protected void afterClose(TestWorldSave save){}
}
