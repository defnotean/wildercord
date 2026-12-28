package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Every witness remembers a different detail of the ferry, and
 * has a different reason to be on this wall the next morning. */
public record RiggerVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int STORY=1,HOW=2,TWINS=3,REPLY=4;
    private static final String[] GREET={
        "Left foot forward. You can break your thumb here if you look up to see the fish.",
        "Put your ear against the post. Every time she turns, there's my bad tooth.",
        "I get paid to sing badly. A good singer makes the men shut up to listen.",
        "Dusk comes from the bottom of this wall. Look how the knots lose their shadows first.",
        "Can I tell you a secret? I wrap our wicks in the old harbour notices. Makes them useful.",
        "You can feel this knot through a glove. Try it with your eyes shut.",
        "Anybody can lay a rope. Try getting three hundred little fibres to agree which way to twist.",
        "Three knots on paper. Three more on string. The tide keeps trying to rub my work out.",
        "That big wing up there started as a hole in my net. Pretty good trade.",
        "The line ends here. Most people don't bother to look at the back of the last knot.",
        "I've run out of blue. She'll have to make do with the colour of the sky.",
        "Take your foot off the chalk a moment. I've got to mark the high tide.",
        "We're short one pair of hands. Here, take the easy side. I'll do the swearing.",
        "Every turn I give a little back. Wind a cord too tight and it takes the fingers with it.",
        "There's one voice I can always hear from the other wall. Listen when the wind changes.",
        "You can keep your nose. I know what hot fish oil smells like.",
        "How fast can you walk with two lamps and no lids? I can get from here to Ivy in twelve breaths.",
        "If I let go, the whole thing unravels. Do you mind scratching my nose?",
        "Half the harbour comes here for a piece of string. The other half comes to give it back.",
        "Hang on. I'm halfway through a letter to a man who died before he could read it.",
        "A net's a room with a lot of doors. You just have to know which ones to leave open.",
        "Feel the wood here. I can tell you every time the ray has been round by the wear.",
        "The spot over her eye is mine. You can't see the signature from down here.",
        "Ronan knows I can pull this by myself. I hope he never stops coming over to check."
    };
    private static final String[] TALES={
        "My brother made the first knot too small. I couldn't find it in the fog. I sailed straight into a wall and got a boat named after me.",
        "I used to make doors. Now I sit up late cutting little wooden teeth. My wife thinks I have a second family of mice.",
        "My brother Gideon kept a note going across the water for a whole minute. We found the ferry by his voice. I got it down in the end.",
        "There were two lights on the ferry. One belonged to a man with a lantern. The other was his bald head. He still asks if we saw him.",
        "I learned to read from a list of missing names. The day the boat came in they posted a blank sheet. I kept that one.",
        "Iona went through three gloves showing me why my knot was wrong. Now she's the one who tests every rope we sell.",
        "I bought a field with my share of the salvage. The water comes all the way up to my knees at high tide. Lovely for growing eels.",
        "It says thirteen aboard in the ledger. It was fourteen. The hand at the tiller paid no fare. Ask Veda why.",
        "The net caught the end of a red sleeve. For one bad minute I thought I'd found Linn. A little ray was chewing the wool.",
        "I tie a loop on the underside for the people hanging in the water. Hard to get a grip on anything smooth when your hands go cold.",
        "I peeled the paint off the ferry in one long curl. It hangs over my daughter's bed. She says the sea's in there.",
        "I was on deck measuring the water by the lead. On the last cast someone under the boat took the weight and knocked twice.",
        "My mother holds the weights at the end. Last time I tried to give her a hand she lifted me off the ground.",
        "The bell rope burned clean through that night. I tied the ends with my bootlaces. You can still see a bit of black under the brass.",
        "I lost sight of the pier with both hands on it. Moira called my name. The answer came out so high we used it for the signal.",
        "When the ferry stuck I cooked the last potato in the lamp. There were fourteen of us. We had to slice it with a razor.",
        "I carried the news from wall to wall. Four trips. There was no need for the last two. I wanted them to shout again.",
        "My husband tied my apron to the rail to stop me falling in. I forgot. There's a strip of it still flying out there.",
        "There was a ball of twine in my lunch. My little girl packed it in case I wanted to fly a kite. We tied the pilot rope to it.",
        "I read the replies aloud at my father's stone. If the ink runs it's the weather. We have very local showers here.",
        "I cut open my best net so the ferry could drift in. The guild paid me for the fish. Nobody thought to pay for the net.",
        "My father taught me to polish wood with a handful of river sand. I'm trying to wear his fingerprints back into this wheel.",
        "I paint the eye last. That way she only has to see the inside of the shed for a second.",
        "I was the fourteenth. I took the tiller. I want one more year off the books. Paint the boat or the oar. Leave me out of it."
    };
    @Override public String key(){return "rig/"+actor.rig().id();}
    @Override public Component place(){
        return Component.literal(KnotBook.name(actor.rig().side())+"   ·   "+actor.rig().job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.rig(),n,0,false,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.rig();
        if(n==STORY){
            BlankFare.tale(p,actor);
            if(BlankFare.sign(BlankFare.read(p))>0){
                if(f.id()==8)return next("I have thirteen tickets and a brass receipt for one boat. Nobody can fault the arithmetic.",3);
                if(f.id()==24)return next("You left my name out. Thank you. Ronan took me round to the window before dawn so we could see it together.",3);
            }
        }
        if(n==HOW && KnotBook.both(KnotBook.read(p)))return next(BlankFare.hint(BlankFare.read(p)),2);
        return scene(f,n,KnotBook.read(p),b.find(key())>=1,SoundingBook.free(SoundingBook.log(p)));
    }
    public static String call(FogHand f){
        boolean blue=f.side()<0;
        return switch(f.job()){
            case CALL -> blue?"What did we catch?":"How many came home?";
            case PULL -> blue?"A boat full of fog!":"Thirteen by the book!";
            case BRAKE -> blue?"A hat full of stars!":"And one for luck!";
            case SINK -> blue?"She's turning!":"Ease her down!";
            default -> switch(KnotBook.target(f.side(),f.desk())){
                case 1->"One to the arch!";
                case 2->"Two to the arch!";
                default->"Three to the arch!";
            };
        };
    }
    static Page scene(FogHand f,int n,int knots,boolean known,boolean free){
        boolean ready=KnotBook.raised(knots,f.side()),done=KnotBook.both(knots);
        if(n==STORY)return next(TALES[f.id()-1],1);
        if(n==HOW)return next(KnotBook.advice(knots,f.side()),0);
        if(n==TWINS)return next(free?
            "The one with the red wool? She comes to visit. Finn keeps a hole in his net for her. Have a look under her wing next time.":
            "A ray followed the ferry in, trailing a red rag. We hung her likeness on the line. Go down to the diving bells and ask for Linn.",1);
        if(n==REPLY && done)return next(f.side()<0?
            "‘Thirteen by the book!’ You hear a laugh from the water. ‘And one for luck!’ calls the old ferryman.":
            "‘A boat full of fog!’ A woman's voice comes skimming over the waves. ‘A hat full of stars!’ Moira's been waiting all day.",3);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(known?"Tell me that story again.":"Were you here in the fog?",STORY));
        choices.add(ask(ready?"How do I use the line?":"Show me the next knot.",HOW));
        choices.add(ask(free?"I've seen that ray!":"Why a flying fish?",TWINS));
        if(done)choices.add(ask(f.side()<0?"How many came home?":"What did we catch?",REPLY));
        String line=known && ready?(done?"We've got both songs now. Shall we try the one from the other bank?":
            "The crew across the water could use you. On a clear day we can see them hauling.") : GREET[f.id()-1];
        return new Page(Component.literal(line),choices,ready?2:0);
    }
}
