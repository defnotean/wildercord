package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.LanternRegister;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.network.chat.Component;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.Step;
import static dev.wildercord.folk.RoadTrip.Activity.WALK;
import static dev.wildercord.folk.RoadTrip.Leg;
import static dev.wildercord.world.sites.oathhold.LanternStory.WHEEL;

/** The writer and the witnessed trip stay between friends.
 * The clerk can still give directions or put a draft away. */
public final class GroundSecretTest extends RoadReplyGallery {
    private int letters;
    private RoadLetter kept;
    private void startNote(){
        speak(companion);
        pick(3);pick(0);pick(0);
        server(()->{
            var note=RoadReplies.bag(guest()).active();
            check(note!=null && note.privateWord() && note.story()==WHEEL && note.step()==Step.PLANNED,
                "wrong letter "+note);
        });
        close();
    }
    private void desk(Step step,boolean cancel){
        server(()->{
            face(keeper);
            var note=RoadReplies.bag(guest()).active();
            check(note.step()==step && note.privateWord(),"unexpected letter "+note);
            var voice=new RoadReplyVoice(keeper,guest());
            var list=voice.page(RoadReplyVoice.OPEN);
            var first=list.menu().getFirst();
            check(Component.translatable("company.wildercord.reply.personal_card").equals(first.text()),
                "desk labelled the secret "+first);
            var page=voice.page(first.next());
            var home=note.doorstep();
            check(page.words().equals(Component.translatable("company.wildercord.reply.personal_address",
                home.getX(),home.getZ())) && page.menu().size()==3,"desk read the address aloud "+page);
        });
        speak(keeper);pick(3);
        picture("folded_"+step);
        pick(0);
        picture("inside_"+step);
        if(cancel){
            pick(0);
            server(()->check(RoadReplies.bag(guest()).active()!=null,"no confirmation"));
            pick(0);
        }
        close();
        server(()->{
            check((RoadReplies.bag(guest()).active()==null)==cancel,"withdrawal");
            check(Life.history(keeper).last(Life.identity(guest()),LifeHistory.Event.CONFIDENCE)==null,
                "clerk gained a confidence");
        });
    }
    @Override protected void record(){
        prepare();
        server(()->{seals(WHEEL.bit(),true);letters=LanternRegister.letters(guest());});
        acquaintance();
        startNote();desk(Step.PLANNED,true);
        startNote();
        world.getServer().runCommand("fillbiome -26 164 -12 24 179 12 minecraft:plains");
        server(()->{
            face(companion);
            check(start(companion,MILLER,guest(),WALK,false,RoadTrail.Stop.INN).equals("agreed"),"inn");
        });
        follow(Leg.HERE,RoadTrail.Stage.VISIT);
        server(()->{
            var note=RoadReplies.bag(guest()).active();
            check(note.memory().orElseThrow().event()==RoadLetter.Moment.INN,"did not visit inn");
        });
        leave();
        desk(Step.SHARED,false);
        speak(companion);pick(3);pick(0);pick(0);
        picture("kept_inside");
        close();
        server(()->{
            var p=guest();
            kept=RoadReplies.bag(p).find(WHEEL);
            check(kept.step()==Step.PRIVATE && !RoadReplies.mayShow(keeper,p),"outside reader");
            check(letters==LanternRegister.letters(p),"replaced original letter");
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(46);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var note=RoadReplies.bag(guest()).find(WHEEL);
                check(kept.equals(note),"lost private page");
                check(level.getEntity(clerk) instanceof net.minecraft.world.entity.Mob other &&
                    !RoadReplies.mayShow(other,guest()),"visible to the clerk on return");
                System.out.println("GROUND closed draft, returned to friend, private after reload");
            });
        }
    }
}
