package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Bring a line from an overheard pair back across the book fair.
 * Reading requests are private. The fair can serve more than one reader. */
public record LeafVoices(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Words(String hello,String again,String question,String story,String detail,
                         String news,String answer,String a,String b){}
    private static final Words[] PEOPLE={
        new Words("Mind the step. If you can hear a soft clicking, that means he's about to show off.",
            "Is it the books you've come for, or my mother's list?",
            "Why the peacock?",
            "Mum gave me a book of birds. I copied this one in tin. She's never seen the colours, but she can tell by ear if I've missed a feather.",
            "I had the habit of reading the ending first. Mum gave me a book without one. Now she wants me to write it.",
            "Merrin still knows your first line.",
            "I thought I was asleep when I said it. I'll put it on the first page, spelling and all.",
            "How many was that?","What if he opens them backwards?"),
        new Words("Wait for the last click. The little one on the far end always comes late.",
            "Come sit on the wheel. It's warm on this side.",
            "What are you listening for?",
            "Seventeen tips. One for each year I spent finding books for people on that list. Half the time I had to go back and ask what I'd got wrong.",
            "When he was six, Ives said the moon was a button off the sun's coat. Hasn't written a better line since.",
            "Ives reads the last page first.",
            "Good. He's been fretting about the first one for thirty years. We'll get him to start at the other end.",
            "Sixteen. Wait for it.","I'll hear the smallest one first."),
        new Words("You're wearing sensible shoes. Would you mind describing the next six feet of road to me?",
            "Oh, good. You survived the last crossing.",
            "How do you see over those?",
            "I can't. Pip rings a little bell when I need to turn. We worked together at the docks before my back got too good for light work.",
            "Red book goes on the bottom. It's the only one of these where everybody gets home in one piece.",
            "Pip's got a new rule for you.",
            "Both arms? That leaves me with teeth for the other three. Tell her I'll try.",
            "How many more?","Left or your left?"),
        new Words("This is a reading room. You're allowed to laugh. You're also allowed to leave if he's doing his voices.",
            "Come to dispute a rule?",
            "Who wrote the rules?",
            "I wrote the first two. A girl no taller than the lectern put in the one about turning down corners. In very firm pencil.",
            "I'm adding one about carrying only as many books as will fit in both arms. I'm expecting some resistance.",
            "Red book on the bottom, he says.",
            "I lent him that one before our first crossing. The last page is my address. You'd think he'd have found it by now.",
            "Two steps. Then right.","Whichever leaves you on your feet."),
        new Words("Wet ink on the left. Happy endings at the back, under the stone.",
            "I've done another impression. This time they manage to get married.",
            "Why the stone?",
            "Last spring a gust took the last page of every single love story in my stall. We found one in the hem of a wedding dress.",
            "I print on one side first, and hang the sheets over my bath. There's a whole proposal on the ceiling.",
            "Tansy put a page in on purpose.",
            "So that's why all the brides looked so nervous on the stairs. I shall have to write them a better passage.",
            "Any more hems?","I'll need to measure the bride."),
        new Words("Stand where I can see your shoulders. You'd make an excellent duke.",
            "I've decided on a higher collar.",
            "Do you dress the whole court?",
            "Only on the page. Actual dukes keep asking for pockets. The ones in Cora's stories have servants for that.",
            "I stitched a bit of her book into my own dress. When I lost the words at the altar I only had to look down.",
            "Cora's proposal is on the ceiling.",
            "Her wife did ask from a ladder. I held it steady. She was up there half an hour.",
            "One. It's a long train.","She's here. Be kind."),
        new Words("Turn the chart round. We put the harbour at the top so you can come home downhill.",
            "Found a street I've forgotten?",
            "Who draws the coast?",
            "My father drew the land. I filled in the bits I'd actually hit. That's why we have such a good record of the reefs.",
            "For a pilot in thick weather I use raised lines. The number of dots tells you how many bells ring under a bridge.",
            "Zara wants her stairs on a map.",
            "Give her my dividers. The moment she marks a stair on this chart, somebody has to sweep it. I give her a week.",
            "Twelve, you said?","Is that counting the landing?"),
        new Words("I've worn a hole in the third step at home. I can find my front door with my eyes shut.",
            "I've counted twice now.",
            "Do you build all those stairs?",
            "Dad and I do the bottom step. The rest are easier. Get the first one wrong and every traveller comes home with a sore toe.",
            "I asked Sol for a map of all the stairs in town. He said the paper would have to fold up like an accordion.",
            "Sol's charts have raised dots.",
            "You could read a whole street in the dark. I'll have to take one up to the blind bell tuner.",
            "Thirteen, counting the cat.","It's where the cat sleeps."),
        new Words("Name a wrong somebody did you. I can have it in three verses by supper.",
            "Good news. Your name rhymes with the tide.",
            "Do the people in your songs mind?",
            "Most of them ask for more verses. I once had a thief bring me a signed account of six robberies I'd left out.",
            "I've been making a song with a pause so long you can hear the wood in a bell tower settle.",
            "Mika leaves space for a breath.",
            "That's it. The last line doesn't need a rhyme. It needs the room to go on ringing.",
            "Can I borrow the low note?","A little longer this time."),
        new Words("That one's a good tune to climb a ladder to. Never try to come down to it.",
            "I've brought a new clapper.",
            "How big is the biggest bell?",
            "Room for two people to sit inside on market day. We did once. We could see feet running everywhere and nobody could find us.",
            "I leave a space after every fourth stroke. Enough for a breath. It's what my sister used to do before she sang.",
            "Leif's writing a song about silence.",
            "He's been promising us that for years. I hope somebody buys it.",
            "Leave it here before dark.","You'll have to hold it yourself."),
        new Words("I'm waiting for the dough to rise. That gives me an hour, unless I've put too much yeast in.",
            "I've got flour on the page again.",
            "What would you like to read?",
            "I like love stories where the same two people come back to each other every morning. No grand endings. Let me see them grow old.",
            "Hana keeps me in tea and I take her the crooked buns. The ones you can't fit on a tray.",
            "Hana saved the blue cup.",
            "I thought she'd put it out of reach because I'd chipped it. I'll bring her something round to go under it.",
            "How long have I got?","The long one, please."),
        new Words("Keep a thumb on the next page for her. She's been reading that paragraph since breakfast.",
            "That's the third pot today.",
            "Why do you bring the tea here?",
            "The first morning Avis came to read, her hands shook so much she couldn't open the cover. I gave her a cup to hold instead.",
            "I save the blue one for her. If she doesn't turn up by noon I take it to the oven.",
            "Avis sets aside the crooked buns.",
            "She told me those were a local speciality. I've been recommending them to everybody.",
            "Till the kettle sings.","I'll put more water in."),
        new Words("When I was at sea I had a little window about the size of this page.",
            "Tell me which way the flags are pulling.",
            "What would you like to read?",
            "I knew the way in by sound. Three notes under the bridge, then a chain running out. Give me a chart I could follow in a fog.",
            "I taught Runa the signals with a spoon and a pair of cups. She still uses them to call me to supper.",
            "Runa misses the sound of the boat.",
            "I can fix that. That creak was my wooden chair sliding against the deck. I've still got the chair.",
            "One for each pier?","And the last one?"),
        new Words("Hold this up to your eye. The little green pane turns the roofs into waves.",
            "You'll catch the light better from here.",
            "Do you still keep the harbour light?",
            "Just the little one over the door. When Emil came home for good I carried it all the way up the hill with him.",
            "I miss the creak his boat made. If I heard it before the bell I knew it was safe to leave the lamp and run down.",
            "Emil told me the supper signal.",
            "Two taps means supper. Three means he's supposed to have made it himself.",
            "One for each night.","For the morning he came home."),
        new Words("I've got until the lamps go out. After that I'm the person who has to go and light them.",
            "I didn't hear the hour. That's a good sign.",
            "What would you like to read?",
            "A song for four steps, a little space to breathe, then four again. That's the distance between the lamp posts on my round.",
            "Finn used to follow me home practising scales. All the dogs in the lane knew when to start howling.",
            "Finn made a pipe for the dogs.",
            "Tell him to bring it tonight. The little red one at First Bell's got a lovely low voice.",
            "Where do I come in?","Give me the count again."),
        new Words("Your coat's humming. Oh. It's the pipe in my pocket.",
            "I've found the note that was missing.",
            "What are you building?",
            "A small organ you can play while you're walking home. Dena laughed at the first one until I put in a place to hang a lamp.",
            "One pipe plays a note only dogs can hear. I think. They always come when I'm eating my lunch.",
            "Dena remembers the scales.",
            "We both walked twice as far as we needed to. I was waiting for her to ask me up for a cup of tea.",
            "Just after the dog.","Four and a breath.")
    };
    static String key(int id){return "feather/"+id;}
    @Override public String key(){return key(actor.atFairDesk().id());}
    @Override public Component place(){return Component.literal("Feather Fair   ·   "+actor.atFairDesk().part().title);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.atFairDesk(),n,b);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){return FirstReader.talk(p,actor,n,b);}
    public static String call(FeatherFolk f,double t){
        var l=PEOPLE[f.id()-1];
        return ((long)Math.floor(f.beats(t)/332)&1)==0?l.a:l.b;
    }
    static Page scene(FeatherFolk f,int n,VisitorBook b){
        var l=PEOPLE[f.id()-1];
        int old=b.find(key(f.id())),heard=b.find(key(f.mate()));
        if(n==1)return next(l.story,old|1);
        if(n==2)return next(l.detail,old|2);
        if(n==3 && (heard&2)!=0)return next(l.answer,old|4);
        var menu=new ArrayList<FolkTalk.Choice>();
        menu.add(ask(l.question,1));
        menu.add(ask("Tell me something else.",2));
        if((heard&2)!=0)menu.add(ask(l.news,3));
        return new Page(Component.literal(old==0?l.hello:l.again),menu,old);
    }
}
