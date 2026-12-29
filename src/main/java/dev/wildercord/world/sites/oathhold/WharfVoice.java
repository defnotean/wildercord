package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.lore.Postbag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

public record WharfVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "piers/"+actor.stevedore().id();}
    @Override public Component place(){
        var hand=actor.stevedore();
        return Component.literal(hand.vessel().ship+"   ·   "+hand.job().name);
    }
    @Override public long context(){
        var d=SecondWick.read(actor);
        return d==null?0:d.stamp();
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        actor.listenAtWindow(p,first,done);
        if(done && SecondWick.actor(actor))SecondWick.closePage(actor,p);
    }
    @Override public Page page(int route,VisitorBook book){return words(actor.stevedore(),0,0,route);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook book){
        var f=actor.stevedore();
        if(route==2)PilotBook.directions(p,f.vessel());
        Page old=words(f,PilotBook.notes(p),Postbag.record(p),route);
        if(!SecondWick.actor(f))return old;
        SecondWick.closePage(actor,p);
        return WickConversation.offer(actor,p,route,old);
    }
    private static final String[][] QUAY={
        {"My first day, I carried a case of mirrors upside down. Every gull on the water tried to land on my feet.",
         "I know a box of bones from a box of crockery before I lift it. You never hear anybody laughing round the bones.",
         "Two little scratches for every load I carry. Every month I show the chalk marks to my landlord and he gets out his chalk too.",
         "My brother takes the heavy end. Mine says THIS WAY UP, so we take it in turns."},
        {"It takes one finger to let that load go. I had six strong friends round to get it back on the hook.",
         "Don't look down at the water. Keep the keel between the lamps and let the brake out. You'll feel it give.",
         "Father built this winch so I could work it with one hand. The other holds his when he climbs the steps.",
         "I owe a ferryman a roof. I'd be grateful if you waited until the gold light."},
        {"The big pearl in the window came up in my boot. I went in after a watch. Haven't found it yet.",
         "When I've been under too long I hear the chapel choir. Three old men with no sense of the tune.",
         "My mother sewed me a pocket for the things people drop. The pocket got bigger every year. Now it's a wedding dress.",
         "I get to pick first when we open the shells. So far I've picked a very small crab."},
        {"A pear for the price of an apple if you tell me how far you've come.",
         "The captain eats his oranges peel and all. My sons have started doing it and I'm going to have a word with him.",
         "She said she wanted something sweet for the crossing. All I had was a lemon. We sang the whole way.",
         "One of the grapes has rolled to the far end of the pier. My apprentice has been looking for it since first light."},
        {"A bit of tallow under the lead, and when I pull it up I can tell you the colour of the bottom.",
         "The string's marked in fathoms. The green thread is the depth of my sister's kitchen on the bad night.",
         "I was twelve when I made my first cast. I've still got the knot my father tied at my height.",
         "These two marks should be a man's reach apart. One is missing. Ask at the east bell about the short line."},
        {"I can lend a sailor a coat, a purse or a pair of boots. The only thing we ever get back is the purse.",
         "Every captain waits to be the last to sign. That way all the other names are dry when they shut the book.",
         "If you find a page signed by a little brown dog, that's as good as the admiral's seal.",
         "I do sums in the sand at home. My children have learnt to add very quickly."},
        {"Wait for the black curl at the tip. Trim the wick there and it'll burn another hour.",
         "I was on duty the night the quay went dark. A hundred doors opened behind me and every one had a lantern.",
         "I've made a lamp with blue glass. I want to see if the fish will follow me home.",
         "At dusk I light the last one twice. My husband watches from the other shore."},
        {"Take a little of that green sauce. The red one has a name and an awful temper.",
         "The divers buy one shrimp each. I stay to see what they catch with it. Yesterday it was a brass button.",
         "I take a bowl of shells to the dyers at noon. That's the pink on my Sunday coat.",
         "When you get to the harbour, try the dumplings. Each one should have seven little folds in the top."}
    };
    static Page words(DockHand f,int n,long proof,int route){
        var a=f.vessel();
        boolean paid=a.paid(n),ready=a.sent(n) && a.proof.earned(proof);
        if(route==1)return new Page(Component.literal(paid?a.after:a.sent(n)?a.bound:a.before),1,
            ask(paid?"How do I call the locker?":a.sent(n)?ready?"Where's my pay?":"Can you chart a course?":"How can I help?",2),
            ask("Something else.",0));
        if(route==2){
            if(paid)return next("Use the green winch whenever you pass. Away from here use /adventurer cargo locker. You can call once a day for each job. All seven earn a key of your own.",1);
            if(ready)return next("You've met "+a.boss+". Keep your prize. One more touch of the green tile settles the voyage.",1);
            if(a.sent(n))return next("Ask for /adventurer cargo "+a.slug()+" to find "+a.boss+". Bring word back to the winch and we'll give you a share in the locker.",1);
            return next(a.water()+" pier. Watch for the "+a.cargo+". When the boat is right underneath, the winch flashes gold. Touch the green tile with an empty hand.",1);
        }
        if(route==3)return next("If you've seen the dog that rides the seventh boat, look in at the signal house. Kit's left a book there. He'll want to hear from you.",1);
        return new Page(Component.literal(QUAY[f.job().ordinal()][((f.id()*29)^(f.id()/5))&3]),1,
            ask(paid?"How did it turn out?":"About "+a.ship+".",1),
            ask(paid?"Do you keep my things?":ready?"Can I collect my pay?":a.sent(n)?"I need a course.":"Can I work the winch?",2),
            ask("Why seven boats?",3));
    }
}
