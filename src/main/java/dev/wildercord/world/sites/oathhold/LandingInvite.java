package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.LandingNote.*;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;

/** Never spend a gift, make a promise or apologise from an introduction.
 * Only the original visitor can see a reminder or make amends. */
final class LandingInvite {
    private LandingInvite(){}
    static final int HEAR=32,LEAVE=33,AGAIN=34,TRY=35,YES=38,SORRY=42;
    private static final Choice RETURN=ask("Back to your deliveries.",FolkTalk.INTRO);
    private static final Choice EXIT=ask("I need to go.",LEAVE);
    private static Page reply(String text,Choice... options){return new Page(Component.literal(text),0,options);}
    static long context(OathholdCitizen a){
        return a.runner().number()==PEAR?turn(a).version():0;
    }
    static Page append(Page ordinary,String question){
        var list=new ArrayList<>(ordinary.menu());
        list.add(ask(question,HEAR));
        return new Page(ordinary.words(),List.copyOf(list),ordinary.remember());
    }
    static int sugar(Container bag){
        var plain=new ItemStack(Items.SUGAR);
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var stack=bag.getItem(i);
            if(!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack,plain))return i;
        }
        return -1;
    }
    private static boolean welcomes(OathholdCitizen a,ServerPlayer p){
        var tie=Life.toward(a,p.getUUID());
        return tie.trust()>-7 && tie.fear()<9 && tie.resentment()<14;
    }
    private static Page explain(boolean later){
        if(later)return reply("One scoop of plain sugar for Sorrel. Do you have it?",
            ask("I brought sugar.",TRY+SUGAR),EXIT);
        return reply(LandingLine.CONFIDENCE.words+" I want whoever comes in late to know there's company.",
            ask("Make a pair of sweets. I've got sugar.",TRY+SUGAR),
            ask("Teach them a knock to answer.",TRY+TAP),
            ask("Could I bring sugar tomorrow?",TRY+PLEDGE),EXIT);
    }
    private static Page price(int choice){
        return switch(choice){
            case SUGAR->reply("I can wrap one scoop of plain sugar for Sorrel. He'll make the pair.",
                ask("Give one sugar now.",YES+SUGAR),ask("Wait.",AGAIN),EXIT);
            case TAP->reply("Beck counted my foot as step seventeen. Two quick steps and one extra. Can we send that?",
                ask("Yes. Pass it up the line.",YES+TAP),ask("Wait.",AGAIN),EXIT);
            case PLEDGE->reply("I can wait until this time tomorrow. Will you bring me one plain sugar before then?",
                ask("I promise.",YES+PLEDGE),ask("Wait.",AGAIN),EXIT);
            default->reply("Say that again?",RETURN);
        };
    }
    static String heard(LandingNote n){
        if(n.stage()<OPEN)return "Let me ask Sorrel first. We meet at the middle landing every second run.";
        if(n.stage()<=WAITING)return "We're working out a welcome for the last one through the door.";
        boolean tap=n.way()==TAP;
        String next=n.seat()==LADY?"":BowlRoad.link(n.seat()+1).name();
        if(n.stage()==HELD)return next+" is next. Walk up with me and listen.";
        if(n.stage()==SENT)return "I passed it on to "+next+". No word back yet.";
        if(n.stage()==TABLE)return "I'll lay this cloth out at supper tomorrow. Come back when the sun's going down.";
        if(n.stage()==WEEK)return tap?"Now Sorrel and I take turns answering. I know his knock anywhere.":
            "Sorrel brings two for us every week. I take my time with mine.";
        return switch(n.seat()){
            case PEAR->tap?"She answered! Now even a stranger can ask for company without saying a word.":
                "Lady Gorse has taken the other seat. Worth all those steps.";
            case SORREL->tap?"Hear that? One for Pear's foot. Beck will never live it down.":
                "Eight sweets I ate on that staircase. Pear paid me back by giving mine away.";
            case FOX->tap?"I used to think brass meant the watch. Now I hear them in a wooden tray.":
                "Mother would have liked a supper table with a rose and two sweets.";
            case MINA->tap?"Listen for that last knock and wait. She always makes a meal of the pause.":
                "Dad counted places. Lady Gorse counted the people who'd sit in them.";
            default->tap?"Two, then one more. Come in. There's room by the door.":
                "There's a clean cloth by the door. I've saved the other place for myself.";
        };
    }
    private static Page personal(OathholdCitizen a,ServerPlayer p,LandingNote n){
        if(n.promise()==MENDED)return reply("You came back. That's the bit I remember.",RETURN);
        if(n.promise()==LATE){
            LandingSpeech.aside(a,p,LandingLine.DISAPPOINTED);
            return reply(LandingLine.DISAPPOINTED.words,
                ask("I should have told you. I'm sorry.",SORRY),RETURN);
        }
        var line=n.way()==TAP?LandingLine.THANK_TAP:LandingLine.THANK_MINT;
        LandingSpeech.aside(a,p,line);
        return reply(line.words+(n.stage()==WEEK?" "+heard(n):""),RETURN);
    }
    private static Page agree(OathholdCitizen a,ServerPlayer p,LandingNote n,int proposal,long now,long sky){
        var q=turn(a);
        if(!q.accepts(p.getUUID(),a.getUUID(),proposal,context(a),now))
            return reply("Wait. Ask me about it again.",RETURN);
        var changed=n.offer(p.getUUID(),proposal,sky);
        if(changed==n)return reply("It's too late now. Let's talk after the run.",RETURN);
        int slot=proposal==SUGAR?sugar(p.getInventory()):-1;
        if(proposal==SUGAR && slot<0)return reply("I only need plain sugar. Save anything special for yourself.",
            ask("Let me look again.",AGAIN),EXIT);
        if(proposal==SUGAR){
            p.getInventory().getItem(slot).consume(1,p);
            p.getInventory().setChanged();
        }
        write(a,changed);
        replace(a,q.release());
        if(proposal==PLEDGE){
            Life.remember(a,p,PROMISE,THREAD);
            Life.remember(p,a,PROMISE,THREAD);
            return reply("Before this time tomorrow. First flight of the west stair, same as always.",RETURN);
        }
        Life.remember(a,p,n.stage()==WAITING?KEPT:proposal==SUGAR?GIFT:HELP,THREAD);
        Life.remember(p,a,n.stage()==WAITING?KEPT:SHARED,THREAD);
        return reply("Follow us up to Lady Gorse. Tomorrow at supper, listen for her answer coming back down.",RETURN);
    }

    static Page offer(OathholdCitizen a,ServerPlayer p,int route,Page ordinary){
        int seat=a.runner().number();
        if(seat<PEAR || route!=FolkTalk.INTRO && route<HEAR)return ordinary;
        var note=read(a);
        boolean hint=seat==SORREL && note==null && Life.history(a).memories().stream()
            .anyMatch(m->m.subject().equals(THREAD) && m.what()==MET);
        if(note==null && !hint)return ordinary;
        if(route==FolkTalk.INTRO){
            String text=hint?"Who wanted a mint?":seat==PEAR && note.stage()<=OPEN?
                "May I ask about that last place?":"Any news from the west stair?";
            return append(ordinary,text);
        }
        if(!Knock.peaceful(a) || !Knock.peaceful(p) || p.isInvisible() || a.isInvisibleTo(p)
            || !a.hasLineOfSight(p) || !a.onBowlRoad())return reply("Later, please.",RETURN);
        if(note==null)return reply("Ask Pear Finch on the first flight. We meet halfway up.",RETURN);
        if(seat!=PEAR)return reply(heard(note),RETURN);
        long now=p.level().getGameTime(),sky=p.level().getOverworldClockTime();
        var who=p.getUUID();
        var q=turn(a);
        if(route==LEAVE){
            if(q.player().equals(who))replace(a,q.release());
            return reply("Safe down those steps.",RETURN);
        }
        if(route==SORRY){
            var after=note.reconcile(who);
            if(after==note)return reply(heard(note),RETURN);
            write(a,after);
            Life.remember(a,p,APOLOGY,THREAD);
            Life.remember(p,a,REPAIR,THREAD);
            LandingSpeech.aside(a,p,LandingLine.APOLOGY);
            return reply(LandingLine.APOLOGY.words,RETURN);
        }
        if(route==HEAR && note.stage()>=BACK && note.belongs(who))return personal(a,p,note);
        if(!(note.hearing(sky) || note.waiting(sky) && note.belongs(who)))return reply(heard(note),RETURN);
        if(!welcomes(a,p) && !note.belongs(who))return reply("I'd rather keep this between us runners.",RETURN);
        if(route==HEAR){
            if(!q.empty() && now>=q.expires())q=q.release();
            long left=Math.min(note.due()-sky,221);
            var seatOffer=q.ask(who,a.getUUID(),now,now+left);
            if(!seatOffer.holds(who,a.getUUID(),now))return reply("Give me a moment. I promised I'd be quick.",RETURN);
            replace(a,seatOffer);
            if(note.stage()==OPEN)LandingSpeech.aside(a,p,LandingLine.CONFIDENCE);
            return explain(note.stage()==WAITING);
        }
        if(!q.holds(who,a.getUUID(),now))return reply("I have to be off. Ask me on my way back.",RETURN);
        if(route==AGAIN){
            replace(a,q.quote(who,a.getUUID(),0,now));
            return explain(note.stage()==WAITING);
        }
        if(route>TRY && route<=TRY+PLEDGE && (note.stage()!=WAITING || route==TRY+SUGAR)){
            replace(a,q.quote(who,a.getUUID(),route-TRY,now));
            return price(route-TRY);
        }
        if(route>YES && route<=YES+PLEDGE)return agree(a,p,note,route-YES,now,sky);
        return reply("Sorry, I missed that.",RETURN);
    }
}
