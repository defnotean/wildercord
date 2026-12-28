package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** A line on the pavement is ordinary. A line on a drawing, a carpet,
 * a knife mark across the steps: three ways to find the same room. */
public record LuggageVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Lines(String first,String back,String ask,String answer,String detail,
                         String say,String reply){}
    private static final Lines[] LINES={
        new Lines("You can have the room with the view of the chimney. Or the room with a view of the room with a view of the chimney.",
            "You left your key in the lock. Don't worry, I leave one there too. A door ought to have a chance to open.",
            "Why all the spare keys?", "We opened both rooms that winter. By morning you could tell there was a house here by the feet sticking out of the windows.",
            "Through that arch and up the stairs on your left. Try the red bed. If the cart wakes you, tell Hugh I said to oil his wheels.",
            "Mind the paint, Hugh.", "Two beds free up here!"),
        new Lines("Stand clear of the little wheel. It's the one that makes all the decisions.",
            "The little wheel has a mind to see the east gate this afternoon. I'm trying to talk it round.",
            "How long have you been here?", "Novey used to let me sleep in the cart. My mother worked the late shift. I still go out like a lamp when we go over the third cobble.",
            "I turned the cart on its side in the water. You could get a whole family in the big red trunk. I've never once charged for that trip.",
            "Is the carpet going up?", "I've a bit of room on top."),
        new Lines("If you're buying this one you'll have to wait. I've promised the dogs the first roll on it.",
            "I've woven a strip of green across the red. You can walk from the window to the door and still hear where the river was.",
            "Where did the dogs come in?", "A man was too cold to walk. We made him a stretcher. The big dog held one corner until the porters got there.",
            "There's a brass fish on a blue sail at the wharf east of the palace. My sister Beatrice made the sail. Ask her about the green stripe.",
            "Somebody's still asleep in it!", "Have you got a spare wheel?"),
        new Lines("Do you know what a dolphin looks like? A fishmonger up the road has been coming by every morning to tell me I don't.",
            "I moved the little fin forward. She likes it there. The fishmonger, I mean. The dolphin got no say in the matter.",
            "How did you make the waves?", "I used a wheel from a porter's cart. Every time the short spoke comes round you get a little whitecap, just there.",
            "There should be one more name on this boat. We never did find out who carried the line up the steps. I made a little place in the wood.",
            "Two fingers to the left?", "Is that a fin or a hat?"),
        new Lines("The first thing I learned to stitch was a pocket. I can put a pocket in anything. Even that sail.",
            "A little boy got his kite stuck up there yesterday. Right in the pocket. I had to lend him a ladder.",
            "What's the blue stripe for?", "It's where the water came to. I mark it on everything I make. Alba does it in green. When the doors open we know how high to tie the ropes.",
            "North of the palace, past the blossom trees, Jules is making a town small enough to fit in my pocket. It'll have the steps in it too.",
            "There. Give her a smile.", "That's a very fine hat."),
        new Lines("Count the stairs on that page for me. When I was small, a flight that long was liable to come right out of the book.",
            "Kitty says the tower leans when the wind picks up. I thought she'd want me to fix it. She wanted a crooked one for her story.",
            "Why make it fold?", "I made it for a girl who'd been washed out of her house. If the water came again, she could take the whole town with her.",
            "There's a gap in the stair that a little brass key will fit. Look on the west brick road, south of the ring. Ask Novey who kept a key.",
            "Time for the crooked tower.", "There goes the little door."),
        new Lines("Sit where you can see the page. I can get you up to the end of the first chapter before the paper clock strikes.",
            "I've had an idea for the ending. A man comes back for his boots. He finds a very small dog asleep in one.",
            "Was the girl real?", "I woke up in a rolled carpet. The lady downstairs said I could stay as long as I liked. That's how I got a second home.",
            "First Bell House is on the east side of the palace steps. I took my story there last night. Three of my listeners fell asleep on my feet.",
            "Hold still. I'm drawing it.", "That's the way home.")
    };
    public static String call(Visitors f,double t){
        var l=LINES[f.id()-1];
        int period=switch(f.address()){case 0->328;case 1->222;default->389;};
        return ((long)Math.floor(t/period)&1)==0?l.say:l.reply;
    }
    @Override public String key(){return "turnkey/"+actor.atExhibit().id();}
    @Override public Component place(){
        var f=actor.atExhibit();
        String place=switch(f.address()){case 0->"The Turnkey";case 1->"Brass Dolphin";default->"The Paper Stair";};
        return Component.literal(place+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.atExhibit(),n,b);}
    static final int TELL=4,BOAT=5,DOG=6,AGAIN=7;
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.atExhibit();
        if(n>=1 && n<=3)RopeDogs.remember(p,actor,n,b);
        if((n==BOAT || n==DOG) && RopeDogs.carve(p,actor,n==BOAT?FiveCalls.BOY:FiveCalls.HOUND)){
            return next(n==BOAT?
                "That is a very large coat. There's a nose peeking out. Look on the hull, under the sail. Will you tell Joel I put the little boy in?":
                "One ear up, one bent. I'll give him a loop of red cord. Look just under the sail. Tell Joel the dog made it aboard.",3);
        }
        var story=RopeDogs.chart(p);
        if(n==0 && story.letters() && (f.id()==1 || f.id()==7)){
            var menu=scene(f,n,b,story);
            return new Page(Component.literal(f.id()==1?
                "Kitty sent me a town in a book. I put it between the beds, below the handprint. Watch what the towers do when you turn the page.":
                "Novey's got my book upstairs at the Turnkey. If you go, look above it. That was my hand, all five fingers covered in red ink."),menu.menu(),3);
        }
        return scene(f,n,b,story);
    }
    static Page scene(Visitors f,int n,VisitorBook b){
        return scene(f,n,b,FiveCalls.NEW);
    }
    static Page scene(Visitors f,int n,VisitorBook b,FiveCalls dogs){
        var l=LINES[f.id()-1];
        boolean met=b.find("turnkey/"+f.id())!=0;
        if(n==1)return next(l.answer,1);
        if(n==2)return next(l.detail,2);
        boolean two=f.id()==7 && b.find("turnkey/1")!=0 || f.id()==1 && b.find("turnkey/7")!=0;
        if(n==3 && two)return next(f.id()==7?
            "She's still got my key? I'll take her a book. See, this is Kit with Rusk in his coat. And here the dog is grown, carrying Joel the line. Nel should put them on the boat.":
            "I have her handprint. And a drawing of Kit bringing Rusk ashore. Who'd guess that dog would carry the line to Joel? Tell Nel at the boat. She'll know what to do.",3);
        if(f.id()==4 && n==TELL && dogs.ready())return new Page(Component.literal(
            "Kit brought a pup ashore inside his coat. Years later that dog carried Joel the line. Two rescues and room for one picture. Which should I cut into the boat?"),
            2,ask("Kit carrying Rusk.",BOAT),ask("Rusk with the line.",DOG),ask("Give me a moment.",0));
        if(f.id()==4 && n==AGAIN && dogs.carving()!=0)return next(dogs.carving()==FiveCalls.BOY?
            "Have a look at the buttons. Beatrice told me Kit lost the second one from the top. You can just see the fur through the hole.":
            "I've given him a copper eye. Walk round the boat. Even when you can't see the sail, you can see that eye watching the water.",3);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(l.ask,1));
        choices.add(ask(f.id()==1?"Where are the rooms?":"What should I look for?",2));
        if(two)choices.add(ask(f.id()==7?"Novey kept your key.":"I know the girl in the carpet.",3));
        if(f.id()==4 && dogs.ready())choices.add(ask("I know who held the rope.",TELL));
        if(f.id()==4 && dogs.carving()!=0)choices.add(ask("Can I see the carving?",AGAIN));
        return new Page(Component.literal(met?l.back:l.first),choices,met?1:0);
    }
}
