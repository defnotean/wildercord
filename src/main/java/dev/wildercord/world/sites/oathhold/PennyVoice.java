package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.LastVerse.*;

/** Actors are allowed to exaggerate. The school reader's version
 * decides which scene is played when you know the actual ending. */
public record PennyVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int CURTAIN=1, PART=2, LOAN=3, LEAD=4;
    private record Script(List<String> lines,String opening,String one,String two,List<String> aside){}
    private static final List<Script> BOOK=List.of(
        new Script(List.of("The bride wants two.","Two weddings?","Two roads!","Strike up the march!"),
            "When Lio married, her boots were still wet. In the front row a serpent came uncoiled from the well.",
            "One gate wears red and the other wears white. On rainy days you can smell the flowers right through the wood.",
            "The runners came to the wedding straight off their shifts. Each danced with a flower between her teeth.",
            List.of("I made a knot for every scale. Then somebody asked what happened if the serpent had to turn left.",
                    "We ran out of flowers at the matinee. I threw onions. The front row wept all the way through the vows.",
                    "See how the pleats meet? I copied Lio's skirt. Every panel has its own pocket. She kept a whole lunch in one.",
                    "I wanted to be the bride. When they said I could play the thunder instead, I forgot all about the dress.")),
        new Script(List.of("It's curfew!","Count the windows.","One's still lit.","One last stroke!"),
            "The bell is quiet. One wick burns for every night Lio spent away. Who will pay the ringer for an hour that never was?",
            "The baker sends the ringer the heel of every loaf. We play the first show over breakfast now.",
            "The lamp stays on after closing. Somebody has to wait for the ones coming up the hill two to a stretcher.",
            List.of("I put a beetle in that lantern when I was six. Poor thing travelled all the way to the western wall with us.",
                    "I can juggle three lit candles. Four is how we lost our old awning. Nobody lets me forget it.",
                    "When the crowd holds its breath you can hear my paper crackle. It sounds just like the fire at home.",
                    "My mother used to count the strikes on my knuckles. I still leave a little gap where her thumb should be.")),
        new Script(List.of("Whose hand is that?","Look at the ink!","His words or hers?","Quiet for the letter!"),
            "A spider stretched a strand between three houses. Lio's father hung his letter there, with two words in a stranger's hand.",
            "We draw the dots on the page the size of plums. Lio spotted the copyist at once. So do the children.",
            "Two clean sheets, two great signatures. Every time he opens his own copy, he gets the courage to write another.",
            List.of("The spider used to have all eight strings tied to my right hand. A sneeze brought the entire house down.",
                    "There really was an ink stain there. We painted it into a bird. The audience thinks it's my lucky mark.",
                    "I folded a fan out of my father's last bill. On the back he'd written down the date of my first show.",
                    "One tap for a letter. Two for a word. At the end I drag the stick across the skin for the signature.")),
        new Script(List.of("Call her name!","Mind that cup!","I heard it crack.","Three pieces!"),
            "A stag sheds a spark for each name they call at the school gate. Lio's cup falls. Can somebody put the sky back in it?",
            "The seam turns gold when she pours. We put a real drink in the cup for the last bow.",
            "Three cups for three people at the gate. That's my favourite part. You finally see who came to meet her.",
            List.of("I'm the one who put the antlers on hinges. You can't imagine how many washing lines we caught before that.",
                    "Nobody believes I meant to drop it. That's the trick. Two turns to catch the cup and half a turn to miss.",
                    "My first teacher gave me a chipped bowl. When I turn the fan over, the nick in the edge is just the same shape.",
                    "I keep three broken cups by my stool. A high note for clay, a low one for stone. The last one's from my own kitchen.")),
        new Script(List.of("Haul your end in!","It's pulling back!","Whistle to it.","Up with the net!"),
            "Lio came to the jetty for a net. She got a grandmother's winter work and, inside the last knot, a wyrmling just learning to whistle.",
            "We need both ends of the cart to show the fish she brought back. Even the tail fed a whole table.",
            "We put the old net away. The new one has one crooked knot in it and Lio refuses to let anybody straighten it.",
            List.of("The wings run on a pair of fish bones. I ate a truly horrible breakfast to get those.",
                    "Dad thought I'd follow him to sea. I did. For an hour. Been finding ways to stay on dry land ever since.",
                    "When I snap this open, watch the hem. My grandmother taught me the very knot the girl uses in the play.",
                    "We used to buy our thunder from the brass shop. A piece of wet leather and an empty biscuit tin do the job.")),
        new Script(List.of("Close the gate.","Wait for the dog!","Who's underneath?","Keep that blanket dry!"),
            "The sentinel swears the road was empty. Then Mojito trails wet footprints all the way to a blanket with two feet sticking out.",
            "The kitchen boy gets the last bow now. He still ducks when somebody wearing a watch coat claps.",
            "We leave the blanket on the hook after the play. The other night a man in a new uniform fell asleep under it.",
            List.of("We got the shape of the ears from a boy who followed Mojito about for a week with a very small sketchbook.",
                    "He knows exactly how many balls there are. I can fool a whole street but the dog always sits by the pocket with the spare.",
                    "I play the gate in this one. The first time I opened the fan a dog actually ran through my legs.",
                    "Listen for four quick strokes, then one very wet one. That's my puddle. Took three days to get the splash right.")),
        new Script(List.of("Eight on the page.","Who's got the bag?","There's one behind!","Make room for nine!"),
            "Eight names aboard and nine pairs of boots at the door. The bell below the water keeps ringing for the one who carried the bags.",
            "Our ninth runner stands on the margin of the stage. Every time the bell swings back, a cook waves to her.",
            "Somebody opened a fresh page and the stable hands came in. Half the cast now has to play two people.",
            List.of("I hollowed out the bell with a spoon. My sister still brings it to every opening in case we need repairs.",
                    "I counted the money twice and paid eight people. The ninth was me. Haven't lived that one down.",
                    "The edges of my fan have everybody's names in tiny letters. Even the fellow who patched the axle is there.",
                    "I play the last note with the heel of my hand. You have to feel it through your shoes, like a bell underwater.")),
        new Script(List.of("One coat to spare.","Check the lining!","Where's the pin?","Mind the little hands!"),
            "At the last tomb the keeper lends Lio a coat. Everybody who ever wore it left a little something in the lining.",
            "We pin the sleeves up to the elbows. At the last beat the smallest pupil takes off running.",
            "There's a pair of mittens in the pocket now. See the brass pin? They don't get separated, even in a storm.",
            List.of("The key is cut to fit my old front door. The house is gone. I use it to wind the keeper every morning.",
                    "I learned this trick with coat buttons. My brother sat through his whole first winter in a coat tied shut with string.",
                    "This fan used to be a pattern for sleeves. I can still make a perfectly good coat from memory.",
                    "The sound of the lock turning is two spoons against a tea tin. That last little click is the pin coming home.")));
    public static String call(PennyPlayer f){return BOOK.get(f.play()).lines.get(f.role().ordinal());}
    static String aside(PennyPlayer f){return BOOK.get(f.play()).aside.get(f.role().ordinal());}
    static String ending(int n,int way){
        var page=BOOK.get(n);
        return way==2?page.two:way==1?page.one:page.opening;
    }
    static String key(PennyPlayer f){return "penny_play/"+f.id();}
    @Override public String key(){return key(actor.puppets());}
    @Override public Component place(){
        var f=actor.puppets();
        return Component.literal(f.street().house()+" Players   ·   "+title(f.play()));
    }
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook book){return words(actor.puppets(),n,book,0,0);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        var f=actor.puppets();
        if(n==LOAN && actor.isAlive() && p.distanceToSqr(actor)<42.25 && p.hasLineOfSight(actor))
            return next(borrow(p,f),book.find(key(f))==0?1:0);
        return words(f,n,book,Postbag.record(p),ink(p));
    }
    static Page words(PennyPlayer f,int page,VisitorBook book,long mail,int ink){
        int n=f.play(),end=f.street().ending(mail);
        boolean known=Keepsake.known(mail,n),met=book.find(key(f))>0;
        if(page==PART)return next(aside(f),met?0:1);
        if(page==CURTAIN)return next(ending(n,end),end==0?(met?0:1):2);
        if(page==LEAD)return next(end>0?"Ask any of us to wind the little one up. Use /adventurer theatre to see all eight shows.":
            known?"Your keepsake belongs in this play. Take it to any school's "+reader(n)+". Ask about the post. A borrowed puppet can show you who to ask.":clue(n),0);
        var q=f.street();
        String hello=met?f.player(PennyPlayer.Role.CART).name()+" has the strings today. ":
            "I'm "+q.company().get(f.role().ordinal())+". We play both sides of this street. ";
        if(met && f.role()==PennyPlayer.Role.CART)hello="You know where the strings go now. ";
        return new Page(Component.literal(hello+(end>0?"I hear you know how it ends.":"We've lost the last verse. Have you heard it?")),
            List.of(ask(end>0?"Play my ending.":"What's the story?",CURTAIN),
                ask("Tell me about your part.",PART),ask(end>0?"What happens now?":known?"Where's the reader?":"Where should I look?",LEAD),
                ask(end==0?"Lend me a puppet.":told(ink,n)?"Wind it up again.":"I have your last verse.",LOAN)),0);
    }
}
