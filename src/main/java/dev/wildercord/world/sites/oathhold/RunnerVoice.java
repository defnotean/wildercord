package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

import dev.wildercord.pet.RuskBond;

/** Different sides of the same morning. A tall story about a dog and
 * a saucepan lasts until you find the person who needed the line. */
public record RunnerVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int ONCE=1,RUN=2,HOUSE=3,NAME=4,LESSON=5,SECOND=6;
    private record Lines(String hail,String story,String again,String call,String answer){}
    private static final Lines[] LINES={
        new Lines("I can tell whose boots are coming by which dog gets up. Pecan opened one eye for you. That's very good.",
            "Somebody rang me out of bed last winter. I came running with a pan. I was still holding a spoon. The water took everything up to the step.",
            "We hung a real bell. I keep a spoon by it anyway. I like to hear that sound before breakfast.",
            "Both hands, Joel!", "Pecan, was that your tail?"),
        new Lines("See where the rope gets thin? Sloop thinks that's where he should hold it. It used to be the thick end.",
            "We used to teach them to leave a loaf alone. Then a little black hound came back with one and led us to the hungry people.",
            "I was right about the rope but wrong about the loaf. I've been wrong about quite a few things since.",
            "Sloop! Take it across!", "Loose end first!"),
        new Lines("I used to turn beetroot red when they told this one. Now I tell it myself. I was the man on the step.",
            "I could swim across any stretch of river in town. My hands were so cold I couldn't even take my boots off. A wet nose pushed a loop into my palm.",
            "On my first day back I stood still for three hours while they ran the dogs past me. Most don't have the patience. I do.",
            "That's it. Let go.", "I have it! Back to Cass!"),
        new Lines("Mind the basket. No, the other basket. That one whistles when it gets up to speed. I'm trying to fix the quiet one.",
            "The woman up on the wall wanted a dozen. We were down to our last two. So I sent a dog up with one. Imagine her surprise.",
            "She sent the little dog down with half. Said we were the ones missing supper.",
            "One short, Ruby!", "Wait for the basket!"),
        new Lines("There's a flour bag on the high shelf. I put it there when I found two little white eyebrows on Teacake.",
            "Those same two eyebrows appeared at my window one morning. I'm three floors up. She'd got into the basket. She was having a lovely time.",
            "I let her have one ride at the end of the day. On my lap. Jo thinks I've put on a little weight.",
            "Teacake! Take one!", "Wait for my hand!"),
        new Lines("I count the knots on their way back down. First time I took this job I thought I'd spend all day writing zero.",
            "One morning Teacake turned up without a roll. When I bent to ask her why, she picked up the hem of my coat and started walking.",
            "A man was stuck on the step. A black hound was already looking after him. She'd come to fetch somebody with hands.",
            "Who wants this half?", "Four paws. One knot.")
    };
    public static String call(RescueCrew f,double time){
        var l=LINES[f.id()-1];
        int period=f.bakery()?269:320;
        return ((long)Math.floor(time/period)&1)==0?l.call:l.answer;
    }
    @Override public String key(){return "ropedogs/"+actor.firstBell().id();}
    @Override public Component place(){
        var f=actor.firstBell();
        return Component.literal((f.bakery()?"Knot Bakery":"First Bell House")+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.firstBell(),n,b.find(key())!=0,RuskBond.PIER);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.firstBell();
        var old=RopeDogs.chart(p);
        if(n==LESSON && RopeDogs.keeper(p,actor)){
            var now=RopeDogs.book(p);
            if(now.earned()){
                if(!old.earned())return new Page(Component.literal(f.id()==3?
                    "I thought I had to grab him. Rusk was so tired. When I opened my hand he put the rope right in it. There's a trick to that. Try it when you're hurt.":
                    "On the second bell every hand on the line opened together. Then there were two empty hands to lift Joel. Keep one open when you need us."),
                    3,ask("Show me how.",SECOND));
                return second(now);
            }
            if(!old.has(FiveCalls.ASK))return next(f.id()==1?
                "See the copper flower out front? Wait there, low down. Empty hand. When you see the red rope, hold still. Sloop will do all the hard work.":
                "Stand on the copper flower. Crouch and hold your hand out, empty. Stay there. Sloop will come through with a little red rope.",2);
            return next(now.nextHint(),2);
        }
        if(n==SECOND && old.earned())return second(old);
        return scene(f,n,b.find(key())!=0,RuskBond.of(p),old);
    }
    private static Page second(FiveCalls b){
        return next("Three hearts or less. Crouch still on land for two seconds with an empty hand. Three hearts back and a running start. "+
            (b.shared()?"Wait three minutes between calls.":"Offer Rusk bread near a hungry school friend, too."),3);
    }
    static Page scene(RescueCrew f,int n,boolean met,RuskBond bond){
        return scene(f,n,met,bond,FiveCalls.NEW);
    }
    static Page scene(RescueCrew f,int n,boolean met,RuskBond bond,FiveCalls b){
        var line=LINES[f.id()-1];
        if(n==ONCE)return next(line.story,1);
        if(n==RUN)return next(f.bakery()?
            "Teacake looks straight at you while you load her up. As soon as she turns, look for the tip of her tail. You can see it above a crowd.":
            "When Sloop takes the rope, he'll go wide of you. Leave your hand open. He'll come back for the empty hand. Pecan would sooner have a nap.",1);
        if(n==HOUSE)return next(f.bakery()?
            "Find the great hound at the foot of the palace steps, on the east side. Ask Joel Yarn what happened to him. He'll tell you.":
            "Go east and take the north turn at the outer bond. Look for a golden knot in the air. At the bakery, ask Griff Crumb about a missing roll.",2);
        if(n==NAME)return next(bond.rescues()>0?
            "You've had his teeth on your cuff too? Who looks foolish about it in the end? The pair of you, I expect. I'm glad you got out.":
            bond.trust()>=RuskBond.FAMILY?"Both names are still there, then. A little boy once put a cold dog in his coat. First you save him, then he saves you.":
            "He came off the seventh boat in Kit's coat. Talk to Blue Jo where the black hound waits. Ask about the morning the town gave back.",2);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask(met?"What happened next?":"Tell me how it started.",ONCE));
        choices.add(ask(f.bakery()?"What can Teacake do?":"What can Sloop do?",RUN));
        choices.add(ask(f.bakery()?"Who needed the line?":"Who found Joel?",HOUSE));
        choices.add(ask(bond.walking()?"Do you remember Rusk?":"A black hound?",NAME));
        if(f.id()==1 || f.id()==3)choices.add(ask(b.earned()?"The open hand again?":
            b.carving()==FiveCalls.BOY?"Kit is on the boat.":b.carving()==FiveCalls.HOUND?"They put Rusk on the boat.":
            b.has(FiveCalls.ASK)?"How am I doing?":"Can I train with the dogs?",LESSON));
        String greeting=met?line.again:line.hail;
        if(f.id()==3 && b.earned())greeting=b.carving()==FiveCalls.BOY?
            "I met a boy looking at the carving. He wanted to know how to pick up a wet dog. I got a bucket and Pecan. Pecan wasn't keen.":
            "Been down to look at the carving twice. You know they got his ears exactly right? One up, one listening inside my coat.";
        return new Page(Component.literal(greeting),choices,met?1:0);
    }
}
