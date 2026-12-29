package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.FlyBook.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Existing fish legends, bell crossings and the white sail still use
 * their usual routes. The lesson adds one optional question after them.
 * A lesson never spends supplies until its own explicit confirmation. */
final class FlyInvite {
    private FlyInvite(){}
    private static final int ASK=40,LEAVE=41,RETHINK=42,PRIVATE=43,ASK_MAKER=44,TALE=45;
    private static final int PATTERN=46,JOIN=48,BUILD=50;
    private static final int ORDER=53,TAKE=54,RETURN=55,PASS=56,SHOW=57;
    private static final int MEET=58,CAST=59,STOP=60;
    private static final int ROD=1,REFUND=2,OBSERVER=3;

    static boolean close(OathholdCitizen a,ServerPlayer p){
        return a.level()==p.level() && SeventhPane.valid(p) && a.willing(p) &&
            Knock.peaceful(p) && Knock.peaceful(a) && p.distanceToSqr(a)<=36 &&
            !a.isInvisibleTo(p) && !p.isInvisible() && p.hasLineOfSight(a) && a.hasLineOfSight(p);
    }
    private static boolean local(@Nullable RiverHand f){
        return f!=null && (FlyStory.teaches(f) || f.station()==11);
    }
    static long context(OathholdCitizen a){
        if(!local(a.boatwatch()))return 0;
        var lesson=active(a);
        return seat(a).version()+(lesson==null?0:lesson.context());
    }
    private static void release(OathholdCitizen a,ServerPlayer p){
        var t=seat(a);
        if(t.player().equals(p.getUUID()))replace(a,t.release());
    }
    static void listen(OathholdCitizen a,ServerPlayer p,boolean first,boolean done){
        if(local(a.boatwatch())){
            var lesson=active(a);
            if(done){
                if(lesson!=null)lesson.release(a,p);
                release(a,p);
            }else if(lesson!=null || FlyPass.watching(a)!=null)return;
        }
        a.listenAtWindow(p,first,done);
    }
    private static boolean reserve(OathholdCitizen a,ServerPlayer p,int what){
        long t=p.level().getGameTime();
        var seat=seat(a);
        if(!seat.empty() && (seat.expires()<=t || seat.player().equals(p.getUUID())))seat=seat.release();
        if(!seat.empty())return false;
        var q=seat.ask(p.getUUID(),a.getUUID(),t,t+222).quote(p.getUUID(),a.getUUID(),what,t);
        if(!q.holds(p.getUUID(),a.getUUID(),t))return false;
        replace(a,q);return true;
    }
    private static boolean confirm(OathholdCitizen a,ServerPlayer p,int what){
        var q=seat(a);
        if(!q.accepts(p.getUUID(),a.getUUID(),what,q.version(),p.level().getGameTime()))return false;
        replace(a,q.release());return true;
    }
    private static Page append(Page usual,String words,int option){
        var extra=new ArrayList<>(usual.menu());
        extra.add(ask(words,option));
        return new Page(usual.words(),List.copyOf(extra),usual.remember());
    }
    private static Page hold(){return next("Give us a moment. We've only got one pair of hands each.",0);}
    private static Page choose(FlyStory story){
        return new Page(Component.literal("How should we tie it?"),0,
            ask(story.highChoice(),PATTERN+FLOAT),ask(story.lowChoice(),PATTERN+SINK),
            ask("I'll leave it to you.",LEAVE));
    }
    private static Page plan(OathholdCitizen a,ServerPlayer p,int n,FlyLesson lesson){
        var story=lesson.story;
        if(n==ASK){
            if(!lesson.floor())return next("Let me hear the answer first.",0);
            if(!lesson.ask(a,p))return hold();
            return choose(story);
        }
        if(!lesson.holds(a,p))return hold();
        if(n==RETHINK)return lesson.quote(a,p,0)?choose(story):hold();
        if(n==PATTERN+FLOAT || n==PATTERN+SINK){
            int style=n-PATTERN;
            if(!lesson.quote(a,p,style))return hold();
            return new Page(Component.literal(story.name(style)+". Bring your own rod or give us three plain sticks and two string to make one."),0,
                ask("I'll bring my rod. Just teach me.",JOIN+style),
                ask("Make mine. Give 3 sticks and 2 string.",BUILD+style),
                ask("Try another pattern.",RETHINK),ask("Never mind.",LEAVE));
        }
        if(n<=JOIN || n>BUILD+SINK)return hold();
        boolean rod=n>BUILD;
        int style=n-(rod?BUILD:JOIN);
        if(!lesson.agree(a,p,style,rod)){
            lesson.release(a,p);
            return next(rod?"Leave the materials with you for now. Check there's room and the sticks and string are plain.":
                "We'll make the choice this time.",0);
        }
        return next("Stay for the knot. Then ask "+story.actor(true).name()+
            (rod?" for your rod and the name of a friend over the water.":" about a friend over the water."),0);
    }
    private static long start(FlyBook book){return book.stage()==TRIED?book.due()-7:book.due();}
    private static boolean accepting(FlyBook book,@Nullable FlyLesson lesson){
        return book.stage()>=TIED && book.stage()<REUNION && (lesson==null || !lesson.deciding());
    }
    private static Page account(OathholdCitizen a,ServerPlayer p,int n,RiverHand f,FlyBook book,FlyOrder invited,
                                @Nullable FlyLesson lesson){
        var story=FlyStory.ALL.get(f.bend());
        var ticket=FlyPass.of(p,f.bend());
        long day=NavePath.day(p.level().getOverworldClockTime());
        boolean own=ticket!=null && ticket.home(a) && ticket.pattern()==book.style();
        boolean request=invited.report()==PENDING && accepting(book,lesson);
        boolean receipt=request && own && ticket.result()>=EMPTY;
        boolean ready=invited.stock()==FlyOrder.ROD && book.stage()>=TIED;
        boolean refund=invited.stock()==FlyOrder.PARTS && book.stage()==PROMISED && lesson==null;
        boolean available=request && day<start(book)+7;
        if(n==ORDER){
            if(ready || refund){
                if(!reserve(a,p,ready?ROD:REFUND))return hold();
                return new Page(Component.literal(ready?"I kept "+story.name(book.style())+" for you. Got one space free?":
                    "I haven't cut the string yet. Shall I give it all back? You'll need two spaces."),0,
                    ask(ready?"Take my rod.":"Return my 3 sticks and 2 string.",ready?TAKE:RETURN),ask("Keep it safe.",LEAVE));
            }
            if(receipt){
                var name=FlyPass.host(f.bend()).name();
                return new Page(Component.literal("How did it go with "+name+"?"),0,ask(switch(ticket.result()){
                    case CAUGHT->"We landed one.";case MISSED->"We lost a bite.";default->"The line came back empty.";
                },SHOW),ask("Keep it between us for now.",LEAVE));
            }
            if(available && (ticket==null || own || ticket.due()+7<=day && ticket.result()==0))
                return new Page(Component.literal("I know a good spot. There's a friend on the far side who'll watch your line."),0,
                    ask("Introduce me.",PASS),ask("Later.",LEAVE));
            if(invited.report()!=PENDING)return next("I've kept your report. "+story.actor(false).name()+" and I "+
                (book.stage()==REUNION?"talked it over.":"will go over it when we meet."),0);
            if(book.stage()==PROMISED)return next("Come back once the last knot is tight.",0);
            if(!available)return next("We finished taking notes. Keep the pattern for your next trip.",0);
            return next("Finish your other trip first. I can wait.",0);
        }
        if(n==TAKE && ready || n==RETURN && refund){
            if(!confirm(a,p,ready?ROD:REFUND))return hold();
            var after=ready?invited.collect(p.getUUID(),book,a.getInventory(),p.getInventory()):
                invited.undo(p.getUUID(),a.getInventory(),p.getInventory());
            if(after==invited)return next("I couldn't fit it in. I'll hang on to it for you.",0);
            customer(a,after);
            if(ready)Life.remember(p,a,LifeHistory.Event.KEPT,book.subject());
            return next(ready?"A fresh rod. Come back for the introduction when you're ready.":
                "Three sticks. Two string. You're still welcome beside us tomorrow.",0);
        }
        if(n==SHOW && receipt){
            customer(a,invited.report(ticket.result()));
            FlyPass.put(p,f.bend(),null);
            Life.remember(a,p,LifeHistory.Event.KEPT,book.subject());
            Life.remember(p,a,LifeHistory.Event.RETURN,book.subject());
            return next("I'll save this for our next meeting. Come by and hear what we make of it.",0);
        }
        if(n==PASS && available && !receipt){
            if(ticket!=null && !own && (ticket.due()+7>day || ticket.result()!=0))return hold();
            var post=FlyBend.at(f,a.workplace()).post();
            var sent=new FlyPass(p.level().dimension(),f.bend(),post,a.getUUID(),start(book),book.style(),LifeHistory.NONE,0);
            if(!sent.equals(ticket)){
                FlyPass.put(p,f.bend(),sent);
                Life.remember(a,p,LifeHistory.Event.INVITED,book.subject());
            }
            return next(sent.directions(day),0);
        }
        return hold();
    }
    private static Page witness(OathholdCitizen a,ServerPlayer p,int n,RiverHand f,Page usual){
        var meeting=FlyPass.watching(a);
        if(meeting!=null && meeting.owner(p)){
            if(n==0)return append(usual,"Stop watching the line.",STOP);
            if(n==STOP){FlyWatch.stop(a);return next("See you at the rail.",0);}
        }
        var pass=FlyPass.of(p,f.bend());
        if(pass==null || !pass.at(a) || meeting!=null)return usual;
        if(n==0)return append(usual,"A friend sent me.",MEET);
        if(n==MEET){
            var friend=FlyStory.ALL.get(f.bend()).actor(true).name();
            long day=NavePath.day(p.level().getOverworldClockTime());
            if(pass.result()!=0)return next("Tell "+friend+" what we saw. You know the way back.",0);
            if(!pass.open(day))return next(day<pass.due()?"Let's try tomorrow.":"They've put the tray away.",0);
            if(p.fishing!=null)return next("Bring the line in first.",0);
            if(!reserve(a,p,OBSERVER))return hold();
            return new Page(Component.literal(friend+" sent you? Stand beside me and cast over the low rail. I'll watch one cast."),0,
                ask("Meet me by the rail.",CAST),ask("Another time.",LEAVE));
        }
        if(n==CAST && confirm(a,p,OBSERVER) && FlyWatch.start(a,p,pass))
            return next("Come along. Face the canal, just beside me.",0);
        return hold();
    }
    static Page offer(OathholdCitizen a,ServerPlayer p,int n,Page usual){
        var f=a.boatwatch();
        if(!local(f) || n>0 && n<ASK || !close(a,p))return usual;
        var lesson=active(a);
        if(n==0 || n==LEAVE){
            release(a,p);
            if(lesson!=null)lesson.release(a,p);
            if(n==LEAVE)return next("As you like.",0);
        }
        if(f.station()==11)return witness(a,p,n,f,usual);
        var record=page(a);
        var invited=order(a);
        if(n==0){
            if(lesson!=null && lesson.open())return append(usual,lesson.floor()?"May I suggest a pattern?":"What are you making?",ASK);
            if(lesson!=null && lesson.confidence(a,p))usual=append(usual,"Are you all right?",PRIVATE);
            if(invited!=null && invited.owns(p.getUUID()) && record!=null)
                return append(usual,"Our fly.",ORDER);
            if(record!=null && record.stage()>=TIED)return append(usual,"Show me the pattern.",TALE);
            return usual;
        }
        if(n==PRIVATE && lesson!=null && lesson.tell(a,p))return next(lesson.story.words(FlyStory.Line.PRIVATE),0);
        if(n==TALE && record!=null && record.stage()>=TIED){
            var story=FlyStory.ALL.get(f.bend());
            String name=story.name(record.style());
            return next(name+". "+(record.stage()==REUNION?story.words(FlyStory.Line.LAST):
                record.stage()==TIED?"We're bringing a tray of water next time.":"We'll meet to talk it over in a week."),0);
        }
        if(lesson!=null && lesson.open())return plan(a,p,n,lesson);
        if(record!=null && invited!=null && invited.owns(p.getUUID()) && record.tier().equals(a.getUUID()))
            return account(a,p,n,f,record,invited,lesson);
        return hold();
    }
}
