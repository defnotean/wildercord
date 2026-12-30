package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.ProofBook.*;
import static dev.wildercord.world.sites.oathhold.ProofPromise.*;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;

/** A guest can ask to join, offer an idea, promise to walk together
 * or stay out of it. Neither guild letters nor a parcel are consumed
 * by choosing a workshop topic. Appointments belong to the sweep. */
final class ProofInvite {
    private ProofInvite(){}
    private static final int ENTER=101,LEAVE=102,BACK=103,ASK=104,PLAN=105,ADVISE=107,WALK=109,
        VISIT=112,MEND=113,ACCEPT=114,PRINT=115,GET=116;
    static boolean close(OathholdCitizen a,ServerPlayer p){
        return a.level()==p.level() && SeventhPane.valid(p) && a.willing(p) && Knock.peaceful(a)
            && Knock.peaceful(p) && !p.isInvisible() && !a.isInvisibleTo(p) && p.distanceToSqr(a)<=36
            && a.hasLineOfSight(p) && p.hasLineOfSight(a);
    }
    static long context(OathholdCitizen a){
        var circle=gathered(a);
        var page=sheet(a);
        return quote(a).version()+(circle==null?0:circle.context())+(page==null?0:(long)page.stage()<<47);
    }
    private static void release(OathholdCitizen a,ServerPlayer p){
        var circle=gathered(a);
        if(circle!=null)circle.leave(a,p);
        var current=quote(a);
        if(current.player().equals(p.getUUID()))quote(a,current.release());
    }
    static void listen(OathholdCitizen a,ServerPlayer p,boolean first,boolean done){
        if(done)release(a,p);
        if(done || !busy(a))a.listenAtWindow(p,first,done);
    }
    private static Page append(Page page,String text,int tip){
        if(page.menu().size()>=6)return page;
        var menu=new ArrayList<>(page.menu());menu.add(ask(text,tip));
        return new Page(page.words(),List.copyOf(menu),page.remember());
    }
    private static String time(GuildSquare g){
        int mins=360+ProofStreet.morning(g)*60/1000;
        return String.format(Locale.ROOT,"%02d:%02d",mins/60,mins%60);
    }
    static String rendezvous(GuildHand f){
        boolean together=f.duty()==4;
        String companion=together?"me":f.peer(4).name();
        return "Meet "+companion+" at "+time(f.square())+
            " on the north side of the display, four paces west of centre. "+
            (together?"Walk with me to the south desk.":"Stay together all the way to the south desk.");
    }
    private static Page waitForRoom(){return next("We've got our hands full. Give us a little time.",0);}
    private static Page options(ProofStory story,String words){
        return new Page(Component.literal(words),0,ask(story.first(),PLAN+FIRST),ask(story.second(),PLAN+SECOND),
            ask("Why is this important to you?",ASK),ask("I'll listen.",LEAVE));
    }
    private static Page debate(OathholdCitizen a,ServerPlayer p,int n,ProofCircle table){
        var f=a.guildHand();
        var g=f.square();var story=ProofStory.of(g);
        if(n==ENTER){
            if(!table.ready())return next("Wait a moment. Hear us out?",0);
            if(!table.enter(a,p))return waitForRoom();
            return options(story,"Go ahead. How would you do it?");
        }
        if(!table.holds(a,p))return waitForRoom();
        if(n==BACK || n==ASK){
            if(!table.propose(a,p,0))return waitForRoom();
            return options(story,n==BACK?"Another way?":switch(f.duty()){
                case 4->"I've swept up enough good ideas. This one might get a second chance.";
                case 5->story.stake();
                default->story.purpose();
            });
        }
        if(n==PLAN+FIRST || n==PLAN+SECOND){
            if(!table.propose(a,p,n-PLAN))return waitForRoom();
            return new Page(Component.literal(story.choice(n-PLAN)+" We can take the drawing over tomorrow. "+rendezvous(f)),0,
                ask("That's my idea. I'll leave it with you.",ADVISE+n-PLAN),
                ask("I promise to walk with you tomorrow.",WALK+n-PLAN),
                ask("I've changed my mind.",BACK),ask("I'll leave you to it.",LEAVE));
        }
        if(n<=ADVISE || n>WALK+SECOND)return waitForRoom();
        boolean stroll=n>WALK;
        if(!table.accept(a,p,n-(stroll?WALK:ADVISE),stroll))return waitForRoom();
        return next(stroll?rendezvous(f):"Stay and see the drawing if you like.",0);
    }
    private static Page offer(OathholdCitizen a,ServerPlayer p,String words,String label,int action){
        long t=a.level().getGameTime();
        var seat=quote(a);
        if(!seat.empty() && (seat.expires()<=t || seat.player().equals(p.getUUID())))seat=seat.release();
        if(!seat.empty())return waitForRoom();
        var next=seat.ask(p.getUUID(),a.getUUID(),t,t+222).quote(p.getUUID(),a.getUUID(),action,t);
        if(!next.holds(p.getUUID(),a.getUUID(),t))return waitForRoom();
        quote(a,next);
        return new Page(Component.literal(words),0,ask(label,action==1?ACCEPT:GET),ask("Later.",LEAVE));
    }
    private static boolean confirm(OathholdCitizen a,ServerPlayer p,int action){
        var seat=quote(a);
        if(!seat.accepts(p.getUUID(),a.getUUID(),action,seat.version(),a.level().getGameTime()))return false;
        quote(a,seat.release());return true;
    }
    private static long appointment(ProofSheet page){
        return page.due()+(page.stage()==LODGED?1:0);
    }
    private static Page friend(OathholdCitizen a,ServerPlayer p,int n,ProofSheet page,ProofPromise invite){
        var f=a.guildHand();
        long now=p.level().getOverworldClockTime();
        long date=appointment(page);
        long day=ProofStreet.day(now);
        boolean late=invite.state()==MISSED;
        boolean possible=(late && page.stage()==LODGED || invite.state()==HELPED && page.stage()==SIGNED)
            && day<date && point(a)==0 && walking(a)==null;
        if(n==MEND && possible)return offer(a,p,
            late?"You didn't come. Come along when I fetch the copy "+(day+1==date?"tomorrow. ":"the day after tomorrow. ")+rendezvous(f):
                "I could use some company tomorrow. "+rendezvous(f),
            late?"I'm sorry. I'll be there this time.":"I'll walk with you.",1);
        if(n==ACCEPT && possible && confirm(a,p,1)){
            note(a,invite.promise(date));
            Life.remember(a,p,late?LifeHistory.Event.APOLOGY:LifeHistory.Event.PROMISE,page.subject());
            Life.remember(p,a,LifeHistory.Event.PROMISE,page.subject());
            return next(rendezvous(f),0);
        }
        boolean book=page.stage()==TAUGHT && invite.earned() && !invite.book();
        if(n==PRINT && book)return offer(a,p,
            "Bring an unused book and quill. We'll sign our six pages in it. We'll leave your own writing alone.",
            "Use one blank book and quill.",2);
        if(n==GET && book && confirm(a,p,2)){
            var printed=ProofCopy.bind(invite,page,p.getUUID(),p.getInventory());
            if(printed==invite)return next("I couldn't find a blank book and quill. I'll keep your pages safe.",0);
            note(a,printed);
            Life.remember(a,p,LifeHistory.Event.SHARED,page.subject());
            Life.remember(p,a,LifeHistory.Event.GIFT,page.subject());
            return next("There you are. The very last page is my favourite.",0);
        }
        if(n!=VISIT)return waitForRoom();
        if(possible)return new Page(Component.literal(late?"I went on my own. You could come on the return trip.":
            "The ink's drying. I take it to the desk tomorrow."),0,
            ask(late?"Could I make it up to you?":"Can I come along?",MEND),ask("I'll let you get on.",LEAVE));
        if(invite.waiting()){
            String dateWord=day>invite.appointment()?"We missed one another.":day==invite.appointment()?
                "Today's our walk.":day+1==invite.appointment()?"We go tomorrow.":"We go the day after tomorrow.";
            return next(dateWord+" "+rendezvous(f),0);
        }
        if(book)return new Page(Component.literal(invite.shown()?
            "I kept the pages dry for you. Shall we bind them now?":ProofCall.line(invite.state()==MENDED)),
            0,ask("What do you need?",PRINT),ask("Another time.",LEAVE));
        if(invite.book())return next("I kept a copy too. Think of our walk when you turn the last page.",0);
        if(late || invite.state()==CLOSED)return next("I kept stopping to look round. I thought I heard your boots.",0);
        return next(invite.earned()?"Thank you for walking beside me. Come back after we've tried it at the north bench.":
            "Thanks for the idea. I haven't forgotten who helped us.",0);
    }
    static Page page(OathholdCitizen a,ServerPlayer p,int n,Page usual){
        if(n!=0 && (n<ENTER || n>GET) || !close(a,p))return usual;
        var table=gathered(a);
        var copy=sheet(a);
        if(n==0 || n==LEAVE){
            release(a,p);
            if(n==LEAVE)return next("See you round the square.",0);
            if(table!=null && table.debating())return append(usual,table.ready()?"May I join you?":"What's going on here?",ENTER);
            if(copy!=null && copy.owns(a.guildHand(),a.getUUID()))
                return append(usual,ProofStory.of(copy.square()).title(),VISIT);
            return usual;
        }
        if(table!=null && table.debating())return debate(a,p,n,table);
        if(copy==null || !copy.owns(a.guildHand(),a.getUUID()))return waitForRoom();
        var invite=guest(a);
        if(invite!=null && invite.owns(p.getUUID()) && a.guildHand().duty()==4)
            return friend(a,p,n,copy,invite);
        var story=ProofStory.of(copy.square());
        return next(switch(copy.stage()){
            case AGREED->"We're trying this. "+story.choice(copy.pattern());
            case SIGNED->"We made a drawing. "+story.choice(copy.pattern());
            case LODGED->"The drawing reached the desk. "+story.choice(copy.pattern());
            case PRINTED,HOME->story.answer(copy.pattern());
            default->story.teach(copy.pattern());
        },0);
    }
}
