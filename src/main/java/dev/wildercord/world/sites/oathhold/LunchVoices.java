package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Six callers and six answers. Telling a neighbour what you heard
 * opens a line you can't hear by talking to just one of the pair. */
public record LunchVoices(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Words(String hello,String again,String question,String story,String detail,
                         String news,String answer,String a,String b){}
    private static final Words[] PEOPLE={
        new Words("Come on the flour side. It's warm enough to take your coat off.",
            "We're up to forty pleats. Some of them mine.",
            "What are the pleats for?",
            "Each kind of filling gets its own fold. My dad's eyes went in the shipyard. He could still pick a pepper one by touch.",
            "I kept the first one Ori made. It had a leak. We baked it hard and strung it up over the oven for luck.",
            "Ori's been mending your coat.",
            "So that's why there's flour in the lining. Well, I'd better find a second apron. We'll put two names on the board.",
            "Thumb on the seam.",
            "That one will hold."),
        new Words("She's watching me in the lid of the kettle. It's polished on purpose.",
            "Did you see that last one? No holes.",
            "Have you cooked long?",
            "I made sailcloth bags until a needle went through my thumb. Now I'm learning to sew with my fingers and eat the mistakes.",
            "I noticed June's cuff kept catching on the rolling pin. I turned it up just a little when she went for onions.",
            "She kept the one that leaked.",
            "The first bag I sold leaked too. We made the man promise to carry dry things in it.",
            "Like this?",
            "I think I got it."),
        new Words("Mind if I stay at the end? A dining room ought to have a view of the weather.",
            "Wind's changed. You can smell the ginger.",
            "Were you on that first crew?",
            "I had the bucket. The octopus had the money. We had to wait for him to fall asleep before we could settle up.",
            "I used to tie a bit of red wool in the rigging for my little girl. So she'd know my boat from up on the bridge.",
            "Tilda found a piece of red wool.",
            "I watched her wave every single day. I didn't dare wave back. Try letting go of a sail in a crosswind.",
            "Seven coins, I said.",
            "Mind that bucket."),
        new Words("If you're after the bridge, it's my afternoon off. If you're after a story, take a seat.",
            "You came round the long way, didn't you?",
            "How did you learn the routes?",
            "As a kid I used to run across the roofs and keep pace with the ferries. It was the only way to see my dad at work.",
            "I found a bit of red wool on a mooring hook. I wear it round my wrist. Makes me feel braver in a high wind.",
            "That red wool was for you.",
            "I thought he was patching the sail. He'll be sitting right here for the next hour. I think I'll stay.",
            "Eight. Check your boot.",
            "I see him."),
        new Words("Don't fill the cup all the way. You want somewhere to put your nose.",
            "I've saved the first pour for you.",
            "What goes in the blue pot?",
            "Water, tea and the last scrap of peel from a bitter orange. A woman came all the way down here to tell me that her grandmother made it that way.",
            "Every year Yun and I go halves on an orange. He has the fruit. I keep the skin. He thinks he gets the better half.",
            "Yun saved you an orange pip.",
            "I know just where to put it. That little blue pot on the sill. We've been arguing about a tree for years.",
            "A finger short.",
            "Try the peel."),
        new Words("Give it a breath. You can always put in more pepper. Getting it out is hard.",
            "There goes another sneeze.",
            "How hot is it?",
            "Last month I knocked a spoonful into a guard's helmet. He reckons it brought back his sense of smell.",
            "I've got an orange pip in a twist of paper. If Sela wants to try growing one I'll find room for it behind the stove.",
            "Sela likes her half better.",
            "I knew it. Nobody spends that long making thin curls of a thing they don't love.",
            "My eyes are watering.",
            "Just the one?"),
        new Words("Listen to that. The little sound the pots make when the steam gets out. I could sit here for days.",
            "Same seat tomorrow?",
            "Do people pay you to play?",
            "The cook gives me a seat and a bowl. The watch pays me handsomely to go home at midnight.",
            "I wrote a tune for Nell when she went to sea. I never played it for her. The second part depends on somebody tapping a bowl.",
            "Nell knows the second part.",
            "She heard it from the boat? All that time I thought I was practising on my own.",
            "Leave a space here.",
            "There it is."),
        new Words("I know, I know. I ought to let the poor woman finish a phrase.",
            "You can use the other stick.",
            "Where did you learn that rhythm?",
            "In the sail loft. Six of us hauled the same thread for a great big storm sail. One pull for each of us. A rest for the needle.",
            "I could hear Ari practising from the barge, even out in the channel. I learned the second part on the bottom of a tin cup.",
            "That tune was for you.",
            "Then I suppose I can stop pretending to be hungry. Hold my place. I'm off to find us a decent drum.",
            "One more time.",
            "That one shook the spoons."),
        new Words("Keep a hand on the tail. This one still thinks it's going somewhere.",
            "Have you seen a white cat?",
            "Who gets the first catch?",
            "The cat would tell you it's hers. On paper it goes to the icehouse. In practice we've come to an arrangement.",
            "Greta cut the lining out of her best boot for a cat bed. I put sawdust in it. The cat sleeps in the other boot.",
            "Greta's put aside a little fish.",
            "I'll take the scales away for her. The cat sneezes if they get in her whiskers.",
            "That one's sold.",
            "She's under the lid."),
        new Words("A pound is a pound. Unless something's leaning on the scales.",
            "I checked under the counter this time.",
            "What was leaning on them?",
            "Two white paws. A man nearly paid for a whole extra fish. She's very clever about waiting until I look down to write.",
            "I keep the shortest fish from every box for the cat. Hal thinks I can't see him helping her.",
            "It's the other boot she likes.",
            "Well, that's a relief. I'd hate to have ruined a pair of boots for a cat with no taste.",
            "Count the tails.",
            "Lift gently."),
        new Words("Hot cup coming through. Hold your elbows in until I've passed.",
            "You can help me count the steps.",
            "Why do you keep crossing?",
            "Fen made the arm with the spoon. His hands are stiff in the morning. I carry the cup over so he can get them warm before he climbs.",
            "I asked Mum for a job at the counter, but I think I'd rather learn to make lamps. I like the smell of the glue.",
            "Fen's saved you a place.",
            "Tonight? I'll tell Mum just as soon as I've washed up. I want my first lamp to look like a fish.",
            "Too much pepper?",
            "Warm enough yet?"),
        new Words("Watch his little gold hat. If it goes sideways, it's time to tighten a bolt.",
            "A good sign keeps moving.",
            "Did you make the octopus?",
            "Eight of us. The woman who made the third arm had a baby in her lap the whole time. There's a little handprint inside it.",
            "I put a second stool by the bench at home. If Poe ever gets tired of running soup I could teach him to patch a shade.",
            "Poe likes the smell of glue.",
            "Then he can come by tonight. We'll start with the small lanterns and see how his fingers take to it.",
            "Just right.",
            "Both hands, thank you.")
    };
    static String key(int id){return "ladle/"+id;}
    @Override public String key(){return key(actor.atSteamer().id());}
    @Override public Component place(){return Component.literal("Eight Ladles   ·   "+actor.atSteamer().part().title);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.atSteamer(),n,b);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){return Fingers.talk(p,actor,n,b);}
    public static String call(Teahouse f,double t){
        var l=PEOPLE[f.id()-1];
        return ((long)Math.floor(f.beats(t)/368)&1)==0?l.a:l.b;
    }
    static Page scene(Teahouse f,int n,VisitorBook b){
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
