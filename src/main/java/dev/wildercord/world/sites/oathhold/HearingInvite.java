package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.HearingBook.*;
import static dev.wildercord.world.sites.oathhold.HearingLines.Line;

/** Public advice and a private royal petition use different choices.
 * Reading the public record cannot sign, file or spend a grant.
 * Leave a hearing early and the two people keep their original claims. */
final class HearingInvite {
    private HearingInvite(){}
    static final int JOIN=42,RETHINK=43,LEAVE=44,PROPOSE=45,CONFIRM=48,
        RESULT=51,PERSONAL=52,ACKNOWLEDGE=53;
    private static final Choice BACK=ask("Back to the hearing.",FolkTalk.INTRO);
    private static final Choice EXIT=ask("I'll leave you to it.",LEAVE);
    static boolean able(OathholdCitizen a,ServerPlayer p){
        return a.level()==p.level() && SeventhPane.valid(p) && Knock.peaceful(p) && Knock.peaceful(a)
            && !p.isInvisible() && !a.isInvisibleTo(p) && a.willing(p) && a.distanceToSqr(p)<=36
            && p.hasLineOfSight(a) && a.hasLineOfSight(p);
    }
    static long context(OathholdCitizen actor){
        var meeting=active(actor);
        return meeting==null?0:meeting.context();
    }
    static void listen(OathholdCitizen actor,ServerPlayer p,boolean first,boolean done){
        var meeting=active(actor);
        if(done){
            HearingSpeech.close(actor,p);
            if(meeting!=null)meeting.release(actor,p);
        }
        if(meeting==null)actor.listenAtWindow(p,first,done);
    }
    private static Page say(String line,Choice... options){return new Page(Component.literal(line),0,options);}
    private static Page advice(HearingLines story){
        return say("We've got one more morning with the model. What would you try?",
            ask(story.near(),PROPOSE+CLOSE),ask(story.far(),PROPOSE+FAR),EXIT);
    }
    static Page append(Page ordinary,boolean meeting,boolean history,boolean personal){
        var options=new ArrayList<>(ordinary.menu());
        if(meeting)options.add(ask("May I join the three of you?",JOIN));
        if(history)options.add(ask("What happened at the arch?",RESULT));
        if(personal)options.add(ask("Could we discuss your grant in private?",PERSONAL));
        if(options.size()==ordinary.menu().size())return ordinary;
        return new Page(ordinary.words(),List.copyOf(options),ordinary.remember());
    }
    static CourtRoll acknowledged(CourtRoll roll,CourtGuest a,int route,boolean allowed){
        if(!allowed || a.hearing()==null || roll.delivered(a.hearing()) || route!=ACKNOWLEDGE)return roll;
        return CourtVoice.step(roll,a,CourtVoice.WANT);
    }
    private static String recollection(HearingLines story,HearingBook entry,boolean volunteer){
        boolean near=entry.plan()==CLOSE;
        String answer=story.text(near?Line.DISCOVERY:Line.DISTANCE);
        String who=story.role(near?1:0).name();
        if(entry.stage()<TESTED)return (volunteer?"I've kept your suggestion. ":"")+
            story.role(2).name()+" will come back next time we're called. "+
            (near?story.near():story.far());
        return (volunteer?"We tried it your way. ":"")+who+" said, “"+answer+"”";
    }
    static Page menu(OathholdCitizen actor,ServerPlayer p,CourtRoll roll,int n,Page usual){
        var role=actor.atCourt();
        if(role==null || role.hearing()==null || n!=FolkTalk.INTRO && (n<JOIN || n>ACKNOWLEDGE))return usual;
        var talk=active(actor);
        var book=at(actor);
        var arch=role.hearing();
        var story=HearingLines.forRoad(arch);
        boolean alone=talk==null && book!=null && book.slot()==arch.road.slot && !roll.delivered(arch);
        if(n==FolkTalk.INTRO)
            return append(usual,talk!=null && talk.gathering(),book!=null,alone);
        if(!able(actor,p))return say("Meet me by the lower end of the table.",BACK);
        if(n==RESULT && book!=null)return say(recollection(story,book,helped(actor,p)),BACK);
        if(n==PERSONAL || n==ACKNOWLEDGE){
            if(!alone)return say("Give us a moment to finish this first.",BACK);
            if(n==PERSONAL){
                var line=role.drill()?Line.LESSON:Line.KITCHEN;
                HearingSpeech.read(actor,p,story,line);
                return say(story.text(line),ask("Put that in my book.",ACKNOWLEDGE),
                    ask("I need to think about it.",FolkTalk.INTRO));
            }
            var after=acknowledged(roll,role,n,true);
            if(roll!=after)after.save(p);
            if(after.both(arch))return say("That's both of us. Tell me if you want to take a cloth to "+
                arch.road.title+".",ask("Compare your proposals.",CourtVoice.COMPARE),BACK);
            return say("You have my side of it. Ask "+arch.claim(!role.drill()).name()+
                " for the other half when you're ready.",BACK);
        }
        if(talk==null || !talk.gathering())return say("The usher's already taken our answer.",BACK);
        if(n==LEAVE){
            talk.release(actor,p);
            return say("All right. We'll talk it through ourselves.",BACK);
        }
        if(!talk.near(p))return say("Come a little closer. We all need to hear you.",BACK);
        if(n==JOIN){
            if(!talk.floor())return say("Let us finish. Then ask me again.",
                ask("Is there a moment now?",JOIN),EXIT);
            if(!talk.ask(actor,p))return say("Please leave the floor to us for now.",BACK);
            return advice(story);
        }
        if(!talk.holds(actor,p))return say("The usher's moved on. Give us a moment.",BACK);
        if(n==RETHINK && talk.propose(actor,p,0))return advice(story);
        if(n==PROPOSE+CLOSE || n==PROPOSE+FAR){
            int plan=n-PROPOSE;
            if(!talk.propose(actor,p,plan))return say("We'll decide between us, then.",BACK);
            return say((plan==CLOSE?story.near():story.far())+
                " That would be for tomorrow. The grant stays open. Shall I tell "+story.role(2).name()+"?",
                ask("Yes. Give it a try.",CONFIRM+plan),ask("Wait. What else could we try?",RETHINK),EXIT);
        }
        if((n==CONFIRM+CLOSE || n==CONFIRM+FAR) && talk.agree(actor,p,n-CONFIRM)){
            return say("Come back tomorrow at this hour and see for yourself. We can talk about the grant in private after the hearing.",BACK);
        }
        return say("We've run out of time. Let's leave it there.",BACK);
    }
}
