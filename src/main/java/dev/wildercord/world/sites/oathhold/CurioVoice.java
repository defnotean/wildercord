package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** The maker, the owner and two crews with different memories of the
 * same pair of hands. The clothes in the front window remain for sale. */
public record CurioVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int ONCE=1,HOW=2,KNOT=3,RED=4,GOLD=5,PAVEL=6,FIGHT=7,LOOK=8;
    private record Lines(String hail,String story,String again,String call){}
    private static final Lines[] LINES={
        new Lines("That man has put his thumb through a third pair. All that lovely plate in my back room and I make a living on his thumbs.",
            "I was fitting the helm when he saw the water. Out he went with his chin strap in my hand. I used it to tie a raft to the door.",
            "He brought the strap back. Turns out it fits round the wrist of a very large ferryman. Have a look in the middle window.",
            "Hold your thumb still, Ollie."),
        new Lines("Can you work a needle? Pina says if I keep pulling silk this hard I'll tow her shop away.",
            "I had a choice of things to be afraid of. The timber going. The cold. Telling Gerrit I’d snapped his rail. Then I saw a little boy take a breath through a knot hole.",
            "I thought he’d gone under. All the time he was holding his breath to see whether I could fit through after him.",
            "That tickles, Pina."),
        new Lines("In my first race I came second to a boat with no one in it. I bent down to tie a shoe and lost both oars.",
            "One of the oars went through the door of the watch room. I apologised. They asked if I had a spare. By then the river had reached the desk.",
            "That boat up there won our last race before the flood. Sometimes I find river snails in the rafters.",
            "Any hands below?"),
        new Lines("Stand under the old boat a minute. When you hear a double knock, that's a chestnut rolling about inside.",
            "We taught the town children to duck with a piece of ribbon. One of them still practises under the washing. I can tell by the state of my sheets.",
            "Someone left me a new sheet. There's a muddy footprint on it. Progress, I suppose.",
            "All tucked in!"),
        new Lines("A peg's got to be dry when it goes in. The river takes care of the rest. It swells till you'd swear the boat grew that way.",
            "There's a peg in the Stone Loach with my tooth marks on it. Two hands for the boards. One mouth doing everything else.",
            "Found two good lengths of timber with a white stripe on them. Gerrit's going to have a gate again.",
            "Nell, a little more wax."),
        new Lines("I trade candle ends for fishing knots. Yesterday a boy tried to sell me the same one twice. I bought it twice.",
            "First time he used both hands. Second time he had one in his pocket. Now I can tie it and keep hold of somebody.",
            "See that stitch? Pina showed me. I’d been putting my thumb through from the wrong side.",
            "Catch the yellow pot."),
        new Lines("Hold out an arm. That's how much room I need to get a keel past you. If you lean, I take your ear with it.",
            "When he called for the middle board I told him that was the one keeping us dry. He said there were people on both sides of the door.",
            "I keep that door propped open now. You can get two litters through it, side by side.",
            "Where’s my weight?"),
        new Lines("Long step to one side. Count to two. If the floorboards still hum, keep your feet where they are.",
            "I used to chalk feet around the edge of the floor. All the grown-ups stepped on them. The children watched the blade. Guess who kept their ribbons.",
            "Flynn says a straight line will take you home. Try saying that to a river.",
            "Coming over!"),
        new Lines("Grandad's plumb bob. Solid brass. He used to let me use it to find the centre of a pie.",
            "Someone put it in the river to see how deep it was. I spent the next week diving. Found the weight and something else in the mud.",
            "Pina says the brass buckle I found belongs to the knight. He says his best belt went to a raft.",
            "One link left, Bruno."),
        new Lines("I owe a little boy four copper pieces. He let me use his kite string to get the chain across the water.",
            "The boy tied a little note halfway along the string. I worked it loose when we got the rope up. It said to keep the kite.",
            "I made him a new one. Sails beautifully. The trick is to let a sailmaker do the hard part.",
            "One good tap, then.")
    };
    public static String call(CurioHands hand){return LINES[hand.id()-1].call;}
    @Override public String key(){return "gloves/"+actor.curio().id();}
    @Override public Component place(){
        var f=actor.curio();
        return Component.literal((f.side()==0?"Canal Curios":f.side()<0?"North slip":"South slip")+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.curio(),n,SecondHand.NEW,b.find(key())!=0,0,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if((n==RED || n==GOLD) && FerryKnot.tie(p,actor,n==RED?SecondHand.RED:SecondHand.BRASS))
            return next(n==RED?"There. Let it pull you back to your feet. When it gets tight, pull the loose end with your teeth.":
                "Two fingers in the loop, one hand free for a friend. Pull the loose end if you want the other knot.",3);
        if(n==PAVEL && FerryKnot.letter(p,actor))return next(
            "Twenty-six? I owe him a race. Hold that end. I'm shortening your loop by two seconds. That's about how long it took him to laugh when I got stuck.",3);
        return scene(actor.curio(),n,FerryKnot.book(p),b.find(key())!=0,WatchLights.record(p),SlippingSteel.earned(p));
    }
    static Page scene(CurioHands f,int n,SecondHand b,boolean met,int watch,boolean laurel){
        var line=LINES[f.id()-1];
        boolean ollie=f.job()==CurioHands.Job.FERRY;
        if(n==ONCE)return next(line.story,1);
        if(n==HOW)return next(f.side()!=0 && b.best(f.side())<3?
            (f.side()<0?"Touch the copper flower with your hand empty. Face north. At the high bell jump low cuts, or crouch for a high one. ":
                "Touch the copper flower with your hand empty. Face south. Wait for the weight to move. Step sideways. ")+
                "Return when the ribbon rings. Keep three out of four.":b.path(),1);
        if(n==LOOK)return next("Read the log on the Stone Loach by the orange cloth. Ask Gerrit Split or Pavel Tall at the west barracks about the other half of the broken rail.",2);
        if(n==FIGHT)return next("Let the blade pass through the place where you just stood. When your knot flashes, hit the same opponent within two seconds. "+
            (laurel?"The Empty Harness gives you six more aura.":"Ask the cook about the Empty Harness."),2);
        if(n==KNOT && ollie && b.both()){
            var buttons=new ArrayList<FolkTalk.Choice>();
            buttons.add(ask("Red hitch for me.",RED));
            buttons.add(ask("Brass loop for the crew.",GOLD));
            buttons.add(ask("How do I use it?",FIGHT));
            return new Page(Component.literal("Red gives you two hearts and, if you know a breathing method, twelve aura. Brass gives you half and the full share to friends within eight blocks."),buttons,2);
        }
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(met?"Go on.":"What happened here?",ONCE));
        choices.add(ask(f.side()==0?"Where do I start?":"How does this work?",HOW));
        if(ollie && b.both())choices.add(ask(b.tie()==0?"Will you teach me the knot?":"Retie my knot?",KNOT));
        if(b.tie()!=0){
            if(ollie && !b.letter())choices.add(SecondHand.knows(watch)?
                ask("Pavel still gets measured.",PAVEL):ask("What happened to the boy?",LOOK));
            choices.add(ask("The flash on my glove?",FIGHT));
        }
        String speech=met?line.again:line.hail;
        if(ollie && b.both())speech=b.letter()?"I tried to draw that boy at twenty-six. Pina says I've got the eyebrows right.":
            b.answered()?"Those threads are pulling in opposite directions. Good. You've been letting the sword go past.":
            b.tie()!=0?"All this time I kept the gloves. Couldn't tell you one thing about the helm. I can tell you every face I pulled out with these.":
            "Both crews let you through? Pina, a length of that red silk, please. And bring me a brass eye.";
        return new Page(Component.literal(speech),choices,b.tie()!=0?3:b.both()?2:0);
    }
}