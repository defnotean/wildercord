package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Talk to the person wearing the colours. Switching corners leaves
 * a won flag with the fighter until its second comes back for it. */
public record SandVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    private SandFighter who(){return resident.fighter();}
    @Override public String key(){return "sand."+who().school();}
    @Override public Component place(){
        return Component.literal(who().colour()+" corner   ·   "+who().banner()+" School");
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){resident.listenAtWindow(p,first,done);}
    private static Choice ask(String text,int route){return new Choice(Component.literal(text),route);}
    private static Page say(String text,int memory,Choice... answers){return new Page(Component.literal(text),memory,answers);}
    @Override public Page page(int n,VisitorBook book){
        return say(who().hello,0,ask(who().question,1),ask("Can I be your second?",2));
    }

    private String where(long time){
        var f=who();
        long call=SandCard.when(time,f);
        boolean now=call!=Long.MIN_VALUE && time-call*SandCard.INTERVAL<SandCard.SPAN-187 && !resident.sand.done(call);
        if(!now)call=SandCard.next(time,f);
        var foe=f.side()==0?SandCard.blue(call):SandCard.red(call);
        String field=switch(SandCard.lane(call)){case 0->"gold";case 1->"north";default->"south";};
        String timeLeft=now?"This draw":"In about "+Math.max(1,(call*SandCard.INTERVAL-time+10)/20)+" seconds";
        return timeLeft+" on the "+field+" circle against "+foe.name+".";
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook history){
        if(!resident.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return say("Later. I need a clear head.",0);
        var f=who();
        var b=SandCorner.read(p);
        var time=p.level().getGameTime();
        boolean ours=b.coach()==f;
        String timing=where(time);
        if(n==1)return say(f.answer,1,ask("What about the next bout?",2),ask("Back to the sand.",0));
        if(n==2){
            String tip=f.attack?"I like to take the first step.":"I'm better on the reply.";
            String about=b.coach()!=null && !ours?"You'll leave "+b.coach().name+"'s corner. ":"";
            return say(about+tip+" First to two wins. Stay by the sand until the bow. Talk to me afterwards for my colours.",
                0,ask("Take the initiative.",3),ask("Draw them out. Counter.",4),ask("Let me think.",0));
        }
        if(n==3 || n==4){
            var book=b.choose(f,n==3?SandCard.LEAD:SandCard.WAIT);
            book.save(p);
            var friend=TwinBook.read(p).friend(f.ordinal());
            String how=book.favours(f)?"You read my feet well. ":"A change of pace. ";
            if(friend!=null)how="I know that signal from school. ";
            return say(how+timing+" Face me. Tap crouch at the first clash to save a touch. Once per bout.",0,
                ask("How does my call work?",7));
        }
        if(n==5 && ours){
            b.choose(null,0).save(p);
            return say("Thanks for the company. There'll be room in my corner if you come back.",0);
        }
        if(n==6 && b.award(p,f))return say(f.thanks,2,ask("How did you get here?",1));
        if(n==7)return say("Bow when the blades first lock and I'll take that point. If both corners call, they cancel out. A friend at my school helps your advice carry further.",0);
        boolean circle=TerraceVoice.count(history,f)==6;
        if(n==8 && circle)return say(TerraceVoice.answer(f),3,ask("Back to the sand.",0));
        var answers=new ArrayList<Choice>();
        if(b.earned(f) && !b.taken(f))answers.add(ask("May I take your colours?",6));
        answers.add(ask(f.question,1));
        answers.add(ask(ours?"Let's change the plan.":"Can I be your second?",2));
        if(ours)answers.add(ask("I'll step out of your corner.",5));
        if(circle)answers.add(ask("I've met all six. Your side?",8));
        String intro=b.taken(f)?f.thanks:b.earned(f)?"We took two touches together. I saved you my colours.":
            ours?(b.seen(f)?"Next time we'll have them. ":"You're with me. ")+timing:
            history.find(key())==0?f.hello:timing;
        return new Page(Component.literal(intro),answers,0);
    }
}
