package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.FestivalStage.*;

/** Twelve people, two halves of a family act. The book remembers
 * what each one told you, even after you have won their game. */
public record FeatherVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Part(String call,String greeting,String ask,String memory,String again){}
    private static final int STORY=1,RETURN=2,PLAY=3,SUN=4,RAIN=5;
    private static Part of(SunTroupe f){
        return switch(f.role()){
            case HEEL -> new Part("Keep it up, Suri!","Stand behind me if you like. Last week one went through the tailor's window.",
                "Did you pay for the window?",
                "In hours. Cora sat me down with a needle and every single scale off the lion's back. All fifty-six. She kept finding more.",
                "Suri said the tailor was watching your feet. I'd check the window before I go home.");
            case TOE -> new Part("Inside of the heel!","Hear that little tap? My brother sewed a button into the cork. I can hear it even when I'm looking straight at the sun.",
                "Why play into the sun?",
                "My sister Ivy stands over there in a lion's mouth. If I stay on this side I can see when she needs me to spell her.",
                "You gave me time to cross the street and take a turn at the tail. First time in years I've heard Father from under the cloth.");
            case UMP -> new Part("That grazed the paving!","I've been offered six oranges to let the next one through.",
                "Who offered you six?",
                "My wife. Honour keeps a fruit tray by the tree. She thinks if the game goes on long enough people will need a drink. She's generally right.",
                "I had to give her the oranges back. You got through on your own feet.");
            case QUILL -> new Part("Mind the glass this time!","It's the oil on the feathers. If the bird's been out in rain I can tell where it slept.",
                "How do you find the feathers?",
                "Our geese swim the ring canal. I walk the banks with a sieve at dawn. Trade a saved feather for one from the next lock and you'll always have work.",
                "Tavi came in and mended the seam before I asked. I've put him on the ledger as a tailor.");
            case TALLY -> new Part("One more for the blue!","You'd think at my age I could count to eight.",
                "What's throwing you off?",
                "Orren's drum on the far side. My chalk goes with the beat. Half the sums in the guild books come out in sixes.",
                "I've written your score in ink. There'll be no arguing with that, even from me.");
            case PEEL -> new Part("Cold slices for sore feet!","Vilas tells everybody I bribe him. Six oranges. A man ought to know when he's been asked to bring home the shopping.",
                "Has he always been the caller?",
                "He lost his hat in the fountain at our wedding. Stood on the rim calling offers until somebody fished it out. Never got down again, really.",
                "Look at the peel on the step. That's a little lion. I do one for each good game.");

            case EYES -> new Part("Ash, can you see my heels?","If you need to talk to the lion, start at this end. The back end will promise you anything.",
                "How do you see out of that?",
                "There's one clear scale under his nose. During the flood I saw my dad through it, carrying the drum high over his head like a tray of drinks.",
                "Dad kept his work boots in that drum. Everything else went down the river. We borrowed the rest of the troupe's legs until we had a floor again.");
            case TRAIN -> new Part("Only when you stand still!","You've come to the brains of the operation.",
                "What can you see back there?",
                "Ivy's two shoes. A dab of white paint on the left one. I tied the wrong laces together once and we bowed to the mayor for a very long time.",
                "Ivy wanted the last bow for you. So I hooked her lace on purpose.");
            case DRUM -> new Part("Wait for the knees!","They used to sit in this drum when I carried it down from home. Now it's just enough room for a spare shirt.",
                "Where did you play back then?",
                "Nine of us on a little raft off the old quay. A man brought us an orange every evening. One orange. We had a knife so thin you could see the sun through your share.",
                "Hear them keeping time without me? That's what I was waiting for.");
            case GONG -> new Part("Eyes up, three, four!","I owe the abbey a pair of dinner plates. Don't tell the brothers.",
                "Are those the plates?",
                "The originals were clay. Lovely sound. Once. Orren had these hammered from an old tea urn, and I've been saving for the replacements ever since.",
                "That last turn of yours shook a little tea dust out of the handles.");
            case MEND -> new Part("The left eye's slipping!","That's real gold on the lion's eyelids. The lashes are my best paintbrush.",
                "Why does he wink?",
                "Ash was scared of him as a child. I cut a little groove, ran a thread to the chin and made him wink. Now my son wears the other half.",
                "He winked by himself that last time. I had the thread in my pocket.");
            case BOWL -> new Part("Broth on the house at sundown!","We've got a rule here. Nobody eats in costume.",
                "Who broke the rule?",
                "I did. I was the tail in my time. Ivy still thinks the little yellow stain down the back is a star.",
                "I left a bowl out for the tail. He brought the empty bowl back on his head.");
        };
    }
    public static String call(SunTroupe f){return of(f).call;}
    static String key(SunTroupe f){return "troupe/"+f.id();}
    @Override public String key(){return key(actor.performer());}
    @Override public Component place(){return Component.literal("Borrowed Legs   ·   "+actor.performer().role().office);}
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook book){return words(actor.performer(),n,book,0);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        var f=actor.performer();
        if((n==SUN || n==RAIN) && f.inside() && book.find(key(f))>0 && p.distanceToSqr(actor)<42.25)
            return next(FeatherGame.sew(p,n==SUN),0);
        return words(f,n,book,FeatherGame.flags(p));
    }
    static Page words(SunTroupe f,int n,VisitorBook book,int flags){
        var part=of(f);
        boolean known=book.find(key(f))>0;
        boolean won=(flags&(f.west()?LION:GAME))!=0;
        if(n==STORY)return next(part.memory,known?0:1);
        if(n==RETURN && known && won)return next(part.again,2);
        if(n==PLAY)return next(f.west()?
            "Touch the copper in the floor with an empty hand. Face the lion, move to the bright tile and tap crouch on the low drum. Four of six wins. See the Fens across the road for the other half.":
            "Touch a copper floor tile by the steps with an empty hand. Face the fountain. Step on the bright tile and tap crouch when the shuttle lands. Five of eight wins. Then go west to the lion.",0);
        var choices=new ArrayList<FolkTalk.Choice>();
        if(known && won)choices.add(ask("How did I do?",RETURN));
        choices.add(ask(known?"Tell me again.":part.ask,STORY));
        if(known && complete(flags) && f.inside()){
            choices.add(ask("Scarlet for the drum.",SUN));
            choices.add(ask("Blue for the sky.",RAIN));
        }
        choices.add(ask("Can I join in?",PLAY));
        String intro=known && complete(flags) && f.inside()?"Two games, two ankle bells. What colour shall I tie them with?":
            known && won?part.call+" "+part.greeting:part.greeting;
        return new Page(Component.literal(intro),List.copyOf(choices),0);
    }
}
