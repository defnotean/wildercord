package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;

/** The square of white cloth in the Salt log. Talk on either bank.
 * Carry a memory from one bell to an actual neighbour at another. */
public record MooringVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final String[] FIRST={
        "The bait shop went under. A little fish kept coming up through the hole in the roof. A dozen silver scales, each one a little nail.",
        "Five families put up white sheets for the missing. Six boats came back. The families took in their washing. One boat kept its sail up.",
        "The last blanket had a black border and a ragged hole. I could see the iron railing through it. She said she'd torn a strip off for a friend.",
        "That little ringer wore borrowed gloves. When she waved from the cathedral, something blue fell out. I saw a great tail turn under it."
    };
    private static final String[] FAMILIAR={
        "Tinsnip wore the whole roof home on his back. Now people pay the tinsmith to put a picture of him over every fish shop.",
        "Lacemaker comes to the sound of a sheet being shaken out. You should see the state of this place on washing day.",
        "My father thought the furnace had fallen into the water. Then it blinked at him. He came home and painted every door in the street red.",
        "A silk fish with a dark blue cap and two ribbons a yard long. Every fishwife in the quarter claims to have taught him to dive."
    };
    private static final String[] MISSING={
        "He'd taken a woman and her children off that roof. When he turned round the fish that had shown him the way was gone.",
        "Ask Lota Coil by the western warehouses. Her father piloted that boat. He had a funny way of answering a question.",
        "The boatman tied the strip to the rope so he could hang on when the water got cold. That's how we knew which boat it was.",
        "The piece of blue was a cuff with a backwards star. If it's the clerk at Moon Gate you're thinking of, you could ask her. Gently."
    };
    private static final String[] AFTER={
        "You heard about the sail, then? The bait shop had a roof of polished tin. See if you can follow the reflections.",
        "Lota's counting the white flags again. I told her about you. Come down to the rail a minute.",
        "Those blankets have been dry for years, but a red flash still makes me reach for a towel.",
        "A clerk came by to show me how little her hand was when she pulled the rope. I could have wrapped my fingers round it twice."
    };
    @Override public String key(){return "bank/"+actor.boatwatch().id();}
    @Override public Component place(){
        var f=actor.boatwatch();
        return Component.literal("Bell of "+BELLS[f.bend()]+"   ·   "+f.job().title);
    }
    @Override public long context(){return FlyInvite.context(actor);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){FlyInvite.listen(actor,p,first,done);}
    @Override public Page page(int n,VisitorBook b){return tell(actor.boatwatch(),n,b.find(key()),false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.boatwatch();
        if(f==null || !actor.willing(p) || p.level()!=actor.level() || !SeventhPane.valid(p)
            || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return next("Here on the bank, please.",1);
        var scene=Playbill.watching(p);
        boolean visited=scene!=null && (CrossingBook.bells(p,scene.origin())&(1<<f.bend()))!=0;
        int flags=SailBook.hear(p,f,n);
        int reply=GamesVoice.cuff(b);
        if(f.id()==SailBook.LOTA && SailBook.all(flags) && n!=6){
            if(n==7 && (flags&SailBook.FINISH)==0)
                return new Page(Component.literal("A fish came to tap on the side of the boat. Then another. Father lowered the sail when he saw the black bow. What shall we do with it?"),3,
                    ask("Keep it high. Help a deep diver.",8),ask("Cut it loose. Help a whole crew.",9),ask("Give me a moment.",0));
            if(n==8 || n==9 || n==7)
                return next((flags&SailBook.HIGH)!=0?
                    "I'll sew the bow to the halyard. When your last breath runs out, look for them. You'll have time for deep work.":
                    "A sail makes an excellent net if you let it go. When you're out of breath the fish will bring air for everyone close to you.",3);
            if(n<1){
                String words=(flags&SailBook.FINISH)==0?
                    "Two fish with the same tin scales. He was looking for the little one because she hadn't stayed with her brother. What's that in your hand?":
                    "I've put a picture of the little fish on the gate. Father's gone to find a big bit of glass for the other one.";
                if((reply&2)!=0)words="The clerk at Moon Gate put her own name to the bell. I'll put the little fish beside it.";
                if((reply&4)!=0)words="I won't ask about the blue cuff. Somebody came by and asked me to keep one more name out of the tide book.";
                return new Page(Component.literal(words),3,ask("The black ribbon.",7),
                    ask("Tell me your story.",5),ask("Where can I see them?",6));
            }
        }
        if(n==6)return next("Look for the low pearl at the outside corner. Touch it bare-handed. Follow the fish and touch each lit flag. You can take your time.",3);
        if(n==4)return new Page(tell(f,n,b.find(key()),visited).words(),3,
            ask("Let me help.",6),ask("Back",0));
        return FlyInvite.offer(actor,p,n,tell(f,n,b.find(key()),visited));
    }
    static Page tell(RiverHand f,int n,int previous,boolean visited){
        int k=f.bend();
        if(n==1)return new Page(Component.literal(FIRST[k]),1,
            ask("Whose sail stayed up?",4),ask("The bell tower?",3),ask("Your own story?",5));
        if(n==2)return next(FAMILIAR[k],1);
        if(n==3)return next(visited?
            "Touch a lamp at the bell tower with a compass. You can go straight to the next bell you've visited. Crouch for the other direction.":
            "At the top of the tower, read What Came Back with an empty hand. Take the stairs to see the view on the way.",1);
        if(n==4)return next(k==1 && f.station()==10?
            "It was my father. He'd lost the little fish that led him to the families on the roof. Nobody else thought to fly a flag for a fish.":
            MISSING[k],3);
        if(n==5)return next(f.story(),previous|1);
        var first=previous==0?f.story():AFTER[k];
        return new Page(Component.literal(first),previous|1,
            ask("What happened here?",1),ask("Who is "+FISH[k]+"?",2),
            ask("I'll follow the fish.",6));
    }
}
