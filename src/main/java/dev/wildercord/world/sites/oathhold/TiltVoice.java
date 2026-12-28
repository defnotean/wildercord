package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** A different witness for each stripe on the practice rail. */
public record TiltVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int STORY=1,HOW=2,LOAN=3,STAMP=4,NAME=5;
    private static final String[] HELLO={
        "Have a look at the back. I've left just enough room between the straps.",
        "No sharp steel here. You can get a nasty surprise from a bit of wet leather, though.",
        "Stand where the chestnut can see you. I know she's wood. Stand there anyway.",
        "I have thirty-seven moves written down and only three places to stand.",
        "A rivet's a nail with two heads. You get to make one yourself.",
        "If I wave, you wave back. The crowd needs a little encouragement in the morning.",
        "Lift your arm. That strap's a hole too tight.",
        "One tap to start. Two to lift. If I sneeze you're on your own.",
        "My brother puts the weight right over the heart. I like to leave a little out at the edge.",
        "You can duck if it makes you happy. You'll have more luck with your feet.",
        "Don't stand behind the grey. The tail's made out of old bell pulls.",
        "One step left. That's what I've been trying to tell the fellow with the trumpet.",
        "You get a much sweeter note if the rivet's in right.",
        "My first day I called the herald a herring. Took a season to live it down.",
        "I made that plume out of a winter coat. It still smells a little of wet dog.",
        "Try the drum. There's a dent on the far side. I keep turning it away and it keeps coming back."
    };
    private static final String[] TALE={
        "The king wanted a lion big enough to see across the field. He got it. Everything I wanted to say went under the rim.",
        "I used to call the winners from this box. Now I call the people who stood their ground. It's a much longer list.",
        "One night I heard her walking round the rail with nobody at the crank. It was Ren. His little girl couldn't sleep.",
        "My first book had a mark for each fall. Kit made me keep a second one for each time somebody got up.",
        "I lost the end of this thumb seven summers ago. Dolly taught me to hammer with the other hand. Quieter, too.",
        "My first shout was for a lady who went home before they called her name. Ever since then I try to carry it to the gates.",
        "We stitch a loop in the bottom strap. If a friend goes down the shield becomes a litter. We used it last winter.",
        "My old drum had a skin no thicker than an onion peel. Asha gave me a shield to beat on till I could mend it.",
        "I trained Kit at the anvil. One day I heard the same rhythm coming from the drum. I still miss the sound in the shop.",
        "Somebody once dodged right off the stair. We took a day off and painted the stepping stones gold.",
        "I brought the coat from the old stable. The grey who wore it used to race the wind under this very tree.",
        "I write the names on thin paper before Asha cuts them in. Mine's in the corner for luck. So small even I can't read it.",
        "They called me up to the palace once to fix a hinge. I came back here as fast as I could. Who'd cheer for a hinge?",
        "My youngest shouts from the other side of the fountain. When she gets old enough I'm going to hire her to do the echoes.",
        "I put a pocket in every saddle blanket. Bread, a little salt, whatever you need when you can't get off the horse.",
        "I held up the first shield while Asha tested the lance. I was her apprentice. That's how the drum got its dent."
    };
    private static final String[] CALL={"Any slack?","Who stands?","Tight as a drum!","All three!",
        "Ready for the rivet?","Who beats the measure?","Hold it there!","One and two!",
        "How's the grey?","See the lion?","Ready to run!","Watch the eyes!",
        "One more hole?","What time is it?","No more holes!","Time to move!"};
    public static String call(TiltFolk f){return CALL[f.id()-1];}
    @Override public String key(){return "tilt/"+actor.tilt().id();}
    @Override public Component place(){
        var f=actor.tilt();
        return Component.literal((f.side()<0?"Red rail":"Blue rail")+"   ·   "+f.office().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.tilt(),n,0,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.tilt();
        if(n==LOAN && LionShield.ask(p,actor))return next(
            "Go on, it's yours. Wear it on your other arm. Stand on a black lion, look down and touch its nose with your hand empty.",1);
        if(n==NAME && LionShield.drum(p,actor)){
            if(LionShield.forged(LionShield.book(p)))return next(
                "Let me feel it. That first stroke, right in the crook of your thumb. That one's mine. I'd know Asha's hand anywhere.",3);
            return next("I was the seventh. Can you ask them to put Kit under the strap? Just Kit. When you lift your shield, I'll be hanging on.",2);
        }
        if(n==STAMP && LionShield.stamp(p,actor))return next(f.side()<0?
            "Kit. Three good strokes and a cross. Take this into the wild. You can give a little of that strength away at my sister's bench.":
            "Now you carry the seven. Take a blow from a monster on the shield and look around. Even a hound can hear that drum.",3);
        return scene(f,n,LionShield.book(p),b.find(key())!=0);
    }
    static Page scene(TiltFolk f,int n,int book,boolean met){
        if(n==STORY)return next(TALE[f.id()-1],1);
        if(n==HOW)return next(LionShield.advice(book),1);
        boolean smith=f.office()==TiltFolk.Office.SMITH;
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(met?"Let me hear it again.":"How did you get here?",STORY));
        choices.add(ask("What's my next move?",HOW));
        if(f.id()==16 && LionShield.count(book)==6)
            choices.add(ask(LionShield.forged(book)?"Show Kit the name.":"Who held the last shield?",NAME));
        if(smith && LionShield.asked(book))choices.add(ask(f.side()<0?"Stamp the heart.":"Stamp the mantle.",STAMP));
        if(smith && !LionShield.loan(book))choices.add(ask("Could I have a shield?",LOAN));
        String words=met && LionShield.forged(book)?"Somebody said you took the seven out past the walls. How did the strap hold up?":HELLO[f.id()-1];
        return new Page(Component.literal(words),choices,LionShield.forged(book)?2:0);
    }
}
