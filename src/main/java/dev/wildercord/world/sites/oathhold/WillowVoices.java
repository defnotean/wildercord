package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Four pairs rehearse across the lane. A player can remember a line,
 * bring it to the opposite player and hear the part that was left out. */
public record WillowVoices(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Words(String start,String again,String question,String story,String trade,
                         String news,String answer,String a,String b){}
    private static final Words[] LINES={
        new Words("If the little man loses his hat, laugh. My father likes to know there are people out there.",
            "There's a seat for you on the ferry. I had to cut the window a little wider.",
            "Who taught you to cut shadows?",
            "Dad came home with both his hands wrapped after the ice. I held the knife, he told me where to cut. We made this hat five times.",
            "The wheel moves the waves. I work his knees with the other hand. If you see him dance, it means I've sneezed.",
            "Noll kept the very first hat.",
            "He told me the river took it! We dragged a net along the bank until our fingers went blue. Wait till he hears this verse.",
            "Wind behind you, Dad.","Now would be a good time to duck."),
        new Words("That's me, the crooked one in the boat. Not the handsome fellow with the whiskers.",
            "Ida gave me back a bit of hair this morning. Very kind of her.",
            "Did you really see a fish in the sky?",
            "From the riverbed I did. Ice gave way. There was a fish the length of my arm swimming over my face. I decided I'd follow it up.",
            "After that winter I couldn't hold the pole steady. I carry a hat round instead. First one she cut is sewn into the lining.",
            "Ida says the knees are her doing.",
            "I thought she'd noticed my limp. Now I know she was making me dance. I'd like to try a turn or two of that.",
            "I'll have to row faster.","Too late. There goes the hat."),
        new Words("Please mind the moon. There's a small live coal in it and the last one cost us a perfectly good songbook.",
            "There you are. I can tell it's you by the shadow.",
            "Do you get to go on stage?",
            "When I was little they cut a hole for my face. One night I had the hiccups. The audience sang the rest of the song for me.",
            "Turn it this way for summer, that way for winter. The dark patch is a piece of my sister's old sleeve.",
            "Leva still sings the hiccup.",
            "Oh, I know. I put the moon out for half a beat. Everybody thinks it's a cloud.",
            "Leva, you skipped a word.","Should I put the moon out?"),
        new Words("Hold the last note with me. Let it go when the water reaches the roof.",
            "We've moved it down a key. Much easier on your throat.",
            "How did you choose the song?",
            "My sister had hiccups. There were forty people waiting for the next note. I opened my mouth and out came our washing song.",
            "I sing the old hiccup every night. There are children here who'll never know it was a mistake.",
            "June says it's a piece of your sleeve.",
            "I wondered where that went. I had a silver button on that sleeve. See it up there? The little star just beside the moon.",
            "I left a breath for you.","On the count of three."),
        new Words("Hold your ear to the edge of the box. Hear that? That's a hundred little waves coming in to shore.",
            "I put something new in with the seeds. It's making a lovely deep sound.",
            "What's inside the waves?",
            "Cherry stones. My husband and I sat on the quay one summer eating cherries and spitting the stones into a sack. Purely for the theatre.",
            "Cold days I put a few pebbles in for the ice. Today it's one little brass button.",
            "Ily misses the sound of the roof.",
            "We can do that. Put a tin sheet under the box. I'll need somebody to keep me from tipping it out over the front row.",
            "Light rain or a downpour?","Once round the bend."),
        new Words("I used to make this noise in the schoolroom with my feet. Now they pay me for it.",
            "Watch the left stick. That's where I hide the thunder.",
            "Where did you learn that beat?",
            "I slept under a leaky roof at the Turnkey. One drop on a bowl, two on a pan. I'd wake up keeping time with my teeth.",
            "We lost the sound when they fixed the roof. I miss it most on dry nights.",
            "Marlo's got a spare button.",
            "That was mine. It rolled off the drum two winters ago. Leave it in there, it sounds better than it ever did on my coat.",
            "Rain on a copper roof.","Give me the bend again."),
        new Words("Two fingers on the string, one for each fin. The rest of me is trying to hold back a sneeze.",
            "You're just in time. She's about to take the pole.",
            "Is that the fish that saved Noll?",
            "He says she had a white fleck on one eye. I painted it on in winter. He came back next day with a bag of crumbs for her.",
            "I take the little one home. Theo paints the scales. Some mornings she comes back with a different expression.",
            "Theo puts the faces in backwards.",
            "Let him. Facing this way she can see who's in the crowd. He's always looking out for his brother.",
            "What's she looking at?","Watch for the white eye."),
        new Words("The last thing I paint is the light in the window. You can see it from the far end of the lane.",
            "You came back. I kept a little paint in the pot for you.",
            "Who's waiting in the house?",
            "My brother, if I'm lucky. He takes the night boat north. When he's home he stands behind the paper and waves through the door.",
            "I always put the faces in backwards. Then they look out of the paper at you.",
            "Chiyo told me about the crumbs.",
            "He leaves a little trail from the pier. And every morning I have to draw that fat pigeon out of his hair.",
            "Someone she knows.","Here comes the house.")
    };
    private static String key(int i){return "willow/"+i;}
    @Override public String key(){return key(actor.underCarp().id());}
    @Override public Component place(){return Component.literal("Silk River   ·   "+actor.underCarp().part().title);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.underCarp(),n,b);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.underCarp();
        var part=Understudy.role(p);
        if(n==4){
            if(!Understudy.speak(p,actor))return next("We need a clear stage for the next verse.",0);
            return next(line(f,part),b.find(key()));
        }
        var page=scene(f,n,b);
        if(n!=0)return page;
        var choices=new ArrayList<>(page.menu());
        choices.add(ask(part.earned()?"How's our little fish?":part==FifthShadow.STREET?
            "Can I join the play?":part.returns() && f.id()<=2?
            (part.dance()?"One more turn?":"Did the hat fit?"):"What's my next cue?",4));
        return new Page(page.words(),choices,page.remember());
    }
    static String line(WillowFolk f,FifthShadow part){
        if(part.returns() && f.id()<=2){
            boolean noll=f.id()==2;
            if(part.dance())return noll?
                "My knees will have words with me tomorrow. Here, fold this for the walk back. In your other hand she'll show you the way in the dark.":
                "Last time I saw Dad dance he had me on his feet. Take a sheet from the wings. Hold it in your other hand after dark and see who comes.";
            return noll?
                "Fits like the first one. Let me cut you a little fish. Hold the paper in your other hand in the dark. Follow her up, like I did.":
                "He's taken it home to show Mum. Take the offcut. Put this paper in your other hand in the dark and she'll find you.";
        }
        if(part.earned())return (part.dance()?
            (f.id()==1?"Dad's":f.id()==2?"I've":"Noll's")+" put a new step in. ":"The hat's got its own box now. ")+part.hint();
        if(part==FifthShadow.STREET)return "We need a passenger. Leave your sword sheathed. "+FifthShadow.BOW.hint();
        return part.hint();
    }
    public static String call(WillowFolk f,double t){
        var line=LINES[f.id()-1];
        return ((long)Math.floor(f.beats(t)/240)&1)==0?line.a:line.b;
    }
    static Page scene(WillowFolk f,int n,VisitorBook b){
        var l=LINES[f.id()-1];
        int known=b.find(key(f.id())),other=b.find(key(f.mate()));
        if(n==1)return next(l.story,known|1);
        if(n==2)return next(l.trade,known|2);
        boolean carry=(other&(f.id()==8?1:2))!=0;
        if(n==3 && carry)return next(l.answer,known|4);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(l.question,1));
        choices.add(ask("How do you do your part?",2));
        if(carry)choices.add(ask(l.news,3));
        return new Page(Component.literal(known>0?l.again:l.start),choices,known);
    }
}
