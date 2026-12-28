package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** A piece of the crossing at each window. Read the sill or ask
 * the person keeping the glass clean for the rest of their account. */
public record CutterVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int FARE=1,CHIP=2,DESK=3;
    private static final String[] TITLES={
        "The voice","Two lamps","Fourteen slices","The sounding lead","A pair of boots",
        "Bridal veil","The little pilot","Coldfinger","The postman","The watch",
        "One good hand","The basket","Flowers for the dead","The empty window"
    };
    private static final String[] ROLL={
        "Gideon sang one note into the fog. His sister caught the sound and threw it back from the wall.",
        "Ephraim's lantern swung out of reach. A shore man mistook the light on his bare head for a second lamp.",
        "Sera Bloom cut one potato into fourteen pieces. She handed the last to the woman at the oar.",
        "Bram sent a weight to find the river bed. Two quick taps came back up the line.",
        "Kit tied his boots together and passed them over the side. The rising water brought him a size larger.",
        "Ama let the wind take her wedding veil. Twenty minutes later it came back round the boat from the other side.",
        "The child on the bow heard ducks. ‘Which way?’ ‘Across.’ It was the first useful order anybody gave.",
        "Agnes hid a sparrow inside her glove. The next time she took her hand out, the bird came out singing.",
        "Somebody needed paper for a flare. Gil fed his own letters into the flame first.",
        "A watchman in plain clothes stood up when the boat struck. Nobody recognised him until he asked for quiet.",
        "Luce held the lamp post with her good hand. With the bad one she kept hold of Gil until he could feel his toes.",
        "Robin let his market basket go. We found it weeks later in a tree with a nest of field mice in it.",
        "Birdie came home with thirteen funeral wreaths. She made the living put them on and walk into town.",
        "There were thirteen fares. Ask Clara which hand was still on the tiller."
    };
    private static final String[] LIVES={
        "I bring him sage to chew. The women who sell it think I'm in love with him. They can think what they like.",
        "Granddad always tells that one backwards. In his version the light from his head lit the wick.",
        "I give a free candle to anyone who's hungry. There's a little bit of bread under the wrapping.",
        "I cast the weight on here from a real one. Bram insisted I put a dent just there. That was his fault.",
        "Kit took one of my shoes. I got a boot. We still walk to market together on the days it rains.",
        "I polished the veil right off the glass once. My first day. I went on polishing till I stopped crying.",
        "The child had no name on the roll. I put down Captain. Fifteen years later they made it official.",
        "My mother's the one inside the window. I come here when the house feels too quiet.",
        "That's a corner of my letter in the fire. It took me six weeks to work up the nerve to send it.",
        "They used to send me to take his statement. He'd always take mine instead. Very good at his job.",
        "I make the garlands that hang over Luce. Three fingers work just fine if you know where to put the thread.",
        "I was on the wall that night. Wind from the south carried the basket all the way up the stone. I saw it.",
        "The candle money paid for Birdie's red coat. I know because I spent a month making the change.",
        "I can gild a boat or a single oar. No names. Ask the two women how they remember that night."
    };
    static String title(int i){return TITLES[i-1];}
    static String line(int i){return ROLL[i-1];}
    public static String call(ShoreFolk f){
        return switch(f.id()){
            case 1->"Any luck with the light?";
            case 2->"He wants a bigger one.";
            case 3->"Keep the change!";
            case 4->"Put it in the pot.";
            case 5->"Here comes the rain.";
            case 6->"There goes my polish!";
            case 7->"Aye, Captain.";
            case 8->"Is that my letter?";
            case 9->"I never opened it!";
            case 10->"Has she been by?";
            case 11->"Just missed her!";
            case 12->"Still got the basket?";
            case 13->"Only the handle.";
            default->"Leave a little room.";
        };
    }
    @Override public String key(){return "glass_ferry/"+actor.glass().id();}
    @Override public Component place(){return Component.literal("Tide Glass   ·   "+title(actor.glass().id()));}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return story(actor.glass(),n,0);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(n==FARE)BlankFare.hear(p,actor);
        return story(actor.glass(),n,BlankFare.read(p));
    }
    static Page story(ShoreFolk f,int n,int ink){
        int i=f.id();
        if(n==FARE)return next(line(i),1);
        if(n==CHIP)return next(LIVES[i-1],2);
        if(n==DESK)return next(BlankFare.hint(ink),0);
        String intro;
        if(!BlankFare.lit(ink,i))intro= switch(i){
            case 1 -> "That won't be the wind you hear. There's a gentleman in the first window who can carry a note across the harbour.";
            case 2 -> "He always takes his hat off before he comes over here. I spend half the day making those two lights match.";
            case 3 -> "One light for each place at the table. You'll want a short wick. It was a very small meal.";
            case 4 -> "Hear the clink when you walk past? It's the little weight hitting the frame. I made that.";
            case 5 -> "If a pair of feet could tell a story you'd never get a word in with these two.";
            case 6 -> "Can you see the little white thing going into the wind? It's easier to spot after a rain.";
            case 7 -> "You won't find that hat in any book of uniforms. The good ones are made out of newspaper.";
            case 8 -> "If you hold your hand up to the light you can see what's inside her glove.";
            case 9 -> "Some nights I think I can still see the writing in those flames.";
            case 10 -> "This one used to stand right here and whistle whenever anybody recognised him.";
            case 11 -> "The yellow flowers are from Gil. He's the one with the post bag.";
            case 12 -> "That handle is real willow. They let me have the last bit of it.";
            case 13 -> "Most of the living never get to try one of these on. Birdie insisted.";
            default -> "I have gold, a brush and a space on the wall. What I don't have is a name I can use.";
        };
        else if(i<14)intro=BlankFare.count(ink)==13?"All thirteen. Ask the gilder on the amber side why there's room for another.":
            "I'm glad you came back. You know "+BlankFare.count(ink)+" of the thirteen faces here. Have you seen the empty window?";
        else intro=BlankFare.sign(ink)==1?"Her son knew that oar from the shape of the handle. He comes here some nights to see the light.":
            "The boy wanted to know why his mother was missing. When I told him she was the whole boat he couldn't stop smiling.";
        return new Page(Component.literal(intro),BlankFare.lit(ink,i)?2:0,
            ask(i==14?"Why is her name missing?":"Who's in the glass?",FARE),
            ask("What's your part in it?",CHIP),ask("How do we finish the roll?",DESK));
    }
}
