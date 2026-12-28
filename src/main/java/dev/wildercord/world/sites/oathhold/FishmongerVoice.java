package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Both versions of the story are true to somebody in the square. */
public record FishmongerVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int STORY=1,HOW=2,WHO=3,VERSE=4,TRIP=5;
    private static final String[] GREET={
        "Don't tell me. Somebody down the street said I throw onions at singers.",
        "I have the song in three keys. One for me, one for you, one for the poor old bell.",
        "The big white one came in a teacup. I thought it was a crack in the china.",
        "Ever tried to gild a moving wing? You should see my cuffs.",
        "Two dozen buns for the choir. If you count twenty-three, I can explain.",
        "Give us a note. Anything low. I'm supposed to come in under the bell.",
        "I'm after a bit of blue ribbon. Have you seen it in the water?",
        "My father thinks I'm at a lesson. I am, in a way.",
        "Smell that? Peach stones. Crack them and you get a little whiff of summer.",
        "A verse for a verse. I trade in them. We can settle up later.",
        "The little ones follow each other. The long white tails go where they please.",
        "My hand was shaking so I put in a branch. Then the apprentices all put in branches.",
        "I've peeled so many peaches I can get the skin off in one long curl.",
        "Yes, Finch. That's really my name. You see my predicament.",
        "Hold this edge a moment. I'm mending the bit the moon got through.",
        "See the cup? I used to stand on my brother's feet to reach it."
    };
    private static final String[] TALE={
        "We went aground at night. I lit the galley lamp for our youngest. A bird took the wick right out of it. Came back with the whole moon.",
        "I used to copy out the captain's orders. One night I slipped in two bars of music. She sang the watch all the way to harbour.",
        "My sister wanted a pond. We had a cup. By the time the fish outgrew the bath I had the whole street digging.",
        "I give every wing a red tip. My mother can see red from the other side of the square. She always knows which ones I painted.",
        "I left one on the sill for the girl who turns the pages. When the singing starts she doesn't get a hand free till supper.",
        "I got the low part the morning my voice broke. My friends all kept singing high without me. It took a winter to hear what I'd gained.",
        "I brought Bo a fish once. I hid it in a cup and told him it was tea. Last time I made him tea he poured it straight into the pond.",
        "The men upstairs say to lead a march you have to know the drum. I'm trying to learn where the singer takes his breath.",
        "My sister swears it was a bird. I was under the tree the night we turned the ship. A peach fell into my apron and lit up the deck.",
        "My first customer sold me the sound of an empty room. Every time I get to the end of this song I think I know what he meant.",
        "I keep the small ones here till the flood goes down. My boy names them all after his teachers. Letting them go is his favourite day.",
        "The branch at the top is my daughter's. You can tell by the flowers. She says if you can afford a brush, you can afford spring.",
        "There's a ring of dried peel in my trunk. First one I ever got right. When I go inland I take it out and the whole ship comes back.",
        "They called me thief for a summer. The next year I tried out for the choir and I made them give me the solo.",
        "We tried to catch the reflection in a net. Teo drew up a shirt, two forks and a love letter. He took the letter back very quietly.",
        "I wrote to a girl at the abbey. The wind had other plans. One day Hana came walking up the steps with the answer caught in her net."
    };
    public static String call(Fishmonger f){
        return switch(f.id()){
            case 1->"How many for the choir?";
            case 2->"Give me the note!";
            case 3->"Try the other pocket.";
            case 4->"Listen for the breath.";
            case 5->"Twenty... four!";
            case 6->"Lower, Lev!";
            case 7->"Still got that ribbon?";
            case 8->"How do you come in?";
            case 9->"Keep the stones!";
            case 10->"Who took the light?";
            case 11->"Try a little bread.";
            case 12->"That one's for you!";
            case 13->"Already in the pot!";
            case 14->"Don't you start!";
            case 15->"Come up, Headmaster!";
            default->"One more flower!";
        };
    }
    @Override public String key(){return "pool/"+actor.pond().id();}
    @Override public Component place(){
        return Component.literal(MoonThief.name(actor.pond().side())+"   ·   "+actor.pond().job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.pond(),n,MoonThief.read(null),false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.pond();
        var before=MoonThief.read(p);
        if(n==VERSE && MoonThief.sing(p,actor)){
            boolean ivy=f.side()<0;
            if(before.duet())return next(ivy?
                "Hettie took the last chair. Come along. We can get three on a bench if we all breathe in.":
                "I used to save the cherry off the top of a bun for Ivy. Turns out she hates cherries. All those years!",3);
            if(before.part(f.side()))return next(ivy?
                "‘The tide took the lamp and my sister took me.’ Try Hettie at the other pool. She'll remember the rest.":
                "‘Two cooks in a cup on a great dark sea.’ I'd know Ivy's part anywhere. Will you ask her to sing it?",2);
            if(ivy && before.sung())return next("‘The tide took the lamp and my sister took me.’ Ivy drops her spoon. ‘She's coming? Quick. Bring another chair.’",3);
            if(!ivy && !before.sung())return next("‘Two cooks in a cup on a great dark sea.’ Hettie wipes her hands. ‘Will you take that to Ivy? Tell her I'm coming over.’",3);
            return next(ivy?
                "‘The tide took the lamp and my sister took me.’ Ivy stops. ‘Try the second part with Hettie. Tell her I've still got room at my table.’":
                "‘Two cooks in a cup on a great dark sea.’ Hettie looks across the pool. ‘I know who taught you the first part. Save me a seat.’",3);
        }
        return scene(f,n,MoonThief.read(p),b.find(key())>0);
    }
    static Page scene(Fishmonger f,int n,MoonThief.Chart chart,boolean met){
        boolean cook=f.job()==Fishmonger.Job.COOK;
        if(n==STORY)return next(TALE[f.id()-1],1);
        if(n==HOW)return next(MoonThief.advice(chart),1);
        if(n==TRIP && chart.both())return next(chart.duet()?
            "I could hear the sisters all the way up here. I haven't heard them take a harmony together since the boat went down.":
            "The fish keeps a scale from each water. When you have four, hum the tune to Ivy or Hettie. Their stalls are on the west side.",2);
        if(n==WHO)return next(f.side()<0?
            "That bird stole the light out of the galley and hung it over the abbey to wake the watch. They ran a boat out in their nightshirts.":
            "The peach took it. Look at her belly. How else would you get that lovely red on one side and the rest still yellow?",1);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(met?"Tell me again.":"What brought you here?",STORY));
        choices.add(ask("Who stole the moon?",WHO));
        choices.add(ask(chart.both()?"What's my fish learned?":"Show me the trick.",HOW));
        if(chart.both()){
            if(cook && chart.ready())choices.add(ask(chart.duet()?"Stay for supper.":chart.part(f.side())?"Sing it again.":chart.sung()?"Sing the other part.":"Hum the four waters.",VERSE));
            else choices.add(ask("What about the sisters?",TRIP));
        }
        String title=met && chart.both()?(chart.duet()?"Take a chair. The sisters are singing tonight.":
            chart.side()==f.side()?"You know our side of the song!":"You went for their ending, did you? I can win you back.") : GREET[f.id()-1];
        return new Page(Component.literal(title),choices,chart.both()?2:0);
    }
}
