package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Follow a detail in a gate book from one witness to another.
 * A return visit recognises the other voice. Opening directions alone
 * never signs a player up for the story or finishes an interview. */
public record WatchVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int TELL=1,WHERE=2,HAND=3,LETTERS=4,REPEAT=5;
    static String key(GateHours f){return "tower/"+f.id();}
    @Override public String key(){return key(actor.watch());}
    @Override public Component place(){
        var f=actor.watch();
        return Component.literal(f.district()+"   ·   "+f.job().office);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        var talk=BridgeBook.meet(actor);
        if(talk==null)actor.listenAtWindow(p,first,done);
        else if(done)talk.leave(p,actor);
    }
    @Override public long context(){
        var talk=BridgeBook.meet(actor);
        return talk==null?0:talk.context();
    }
    @Override public Page page(int n,VisitorBook record){return words(actor.watch(),n,record,FirstPost.EMPTY);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook record){
        var f=actor.watch();
        if(!f.atDrum())return words(f,n,record,FirstPost.read(p));
        var talk=BridgeBook.meet(actor);
        if(talk!=null){
            if(n!=BridgeTalk.BOOK || !talk.canReadBook(p,actor))return talk.page(p,actor,n);
            talk.end();
            n=0;
        }
        return BridgeTalk.report(p,actor,f,watch(p,n,record,f),n);
    }
    private Page watch(ServerPlayer p,int n,VisitorBook record,GateHours f){
        if(n==6){
            int score=FifthBell.score(p);
            FindTheBell.read(p);
            if(FifthBell.open(score))return next((score&FifthBell.KEY)!=0?
                "You can hear her coming now. There's a little knock every other step where the key hits a button. We've put a spare chair at the table.":
                "The oiled latch is quiet as a mouse. Couldn't work out who kept stealing my breakfast till I left a little pile of flour inside the door.",0);
            if(FifthBell.voices(score)==4)return next("Hear the pause after the fourth stroke? Everyone gets back safely, except for the girl upstairs. Nessa can tell you the rest. Go up on the Exchange balcony.",0);
            if(FifthBell.next(score,dev.wildercord.lore.Postbag.record(p))!=null)
                return next("Give the gold button a push with an empty hand. Then step back so you can see the boats. I like the little fellow with his lunch.",0);
            return next("Each of the four stairs below the palace has a workshop inside it. Bring us a voice from any one of them. The first will let you call us from the field.",0);
        }
        var page=words(f,n,record,FirstPost.read(p));
        if(n!=0)return page;
        var options=new java.util.ArrayList<>(page.menu());
        options.add(ask("What turns the drum?",6));
        return new Page(page.words(),java.util.List.copyOf(options),page.remember());
    }
    public static String call(GateHours f){return WatchVoices.of(f).call();}

    private static String street(GateHours f){
        return switch(f.arch()){
            case 0 -> "Look for Ada's feather on Clock Road, just inside the arch. The other side has a horse called Nutmeg. Ask both of them how the flood began.";
            case 1 -> "Come downstairs. Nessa has a press on one side of the road and Arlo tends Thimble on the other. You might find room for both in the paper.";
            case 2 -> "Head out towards the lists. Ask about a bout in the three circles. There's an old argument about whose colours to wear in the last one.";
            case 3 -> "Vera has a red sorting counter inside this gate. Quinn is filling the trough for Cinder across the road. A very good place to start a newspaper.";
            case 4 -> "From the top of the stairs go east to the library. You can take messages between the two galleries in the abbey on the other bank.";
            case 5 -> "Sion and Linn work the two sides of the first yard inside the gate. Try them for a story. Mind Treacle's nose when the bucket comes out.";
            case 6 -> "Walk east on the raised pier. Look at the sterns of the seven boats for cargo orders. A good pilot will put you on the road to a real lair.";
            case 7 -> "Follow the road into town to find the ferry. The two bells on the shore have seats down under the water. Take a light before you go below.";
            default -> throw new IllegalArgumentException("gate");
        };
    }

    static Page words(GateHours f,int n,VisitorBook history,FirstPost b){
        var a=WatchVoices.of(f);
        var other=f.partner(a.friend());
        int heard=history.find(key(f)),second=history.find(key(other));
        boolean both=heard>0 && second>0;
        if(n==TELL)return next(a.answer(),Math.max(1,heard));
        if(n==REPEAT)return next(a.here(),0);
        if(n==WHERE){
            String when=switch(other.job()){
                case COOK -> " Try after sunset. The cook sleeps through lunch.";
                case LINEN -> " Try at breakfast. The night watch lets them sleep.";
                case ROPE,BRASS -> " They meet in the middle of the arch.";
                default -> "";
            };
            return next(other.name()+" works "+other.where()+"."+when,0);
        }
        if(n==LETTERS){
            if(b.count()==4 && b.notes()>0)
                return next("We passed your paper all the way along the watch. The schools sent "+b.notes()+
                    (b.notes()==1?" reply.":" replies.")+" Bring a plain book to any press. I want to see their names in the next edition.",0);
            return next(street(f),0);
        }
        if(n==HAND && both)return next(a.ending(),2);
        String opening=heard==0?a.here():both?
            (heard>=2?"I told "+other.first()+" you'd be back. "+a.call():other.first()+" said you'd been asking about that night. There's a bit you haven't heard yet."):
            "Wait, you've been up these stairs before. "+a.call()+" Have you met "+other.first()+" yet?";
        var story=ask(heard==0?a.question():"Tell me that part again.",TELL);
        var name=ask("Where can I find "+other.first()+"?",WHERE);
        var road=ask(b.count()==4 && b.notes()>0?"Have you seen the paper?":"What's down the road?",LETTERS);
        if(both)return new Page(Component.literal(opening),0,story,name,road,
            ask(heard>=2?"How did it end again?":"What happened afterwards?",HAND),ask("How did it start?",REPEAT));
        if(heard>0)return new Page(Component.literal(opening),0,story,name,road,ask("How did it start?",REPEAT));
        return new Page(Component.literal(opening),0,story,name,road);
    }
}
