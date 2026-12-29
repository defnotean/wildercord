package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event;
import static dev.wildercord.world.sites.oathhold.CottonDay.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;

/** Additional options are appended to the existing personal conversation.
 * Gold, trades and the original backstage favour keep their own routes.
 * The offer identifies the speaker; the world record arbitrates the last
 * spool across players. Only an actual delivery debits the inventory. */
final class SilkStreet {
    private SilkStreet(){}
    static final int ASK=30,HELP=31,DETAILS=32,TELL=33,TRUST=34,DECIDE=40,REPAIR=51;
    static final String TOPIC="sleeve";
    static @Nullable CottonDay today(OathholdCitizen a){
        if(!BehindTheCurtain.company(a.atSill()) || !(a.level() instanceof ServerLevel level))return null;
        var d=ThreadBook.find(level,ThreadBook.city(a));
        if(d==null)return null;
        var e=d.resolve(level.getOverworldClockTime(),level.getGameTime());
        return e==d?d:ThreadBook.write(level,e);
    }
    private static Page reply(String text,Choice... choices){return new Page(Component.literal(text),0,choices);}
    private static Choice back(){return ask("About the shop.",0);}
    private static boolean heard(ServerPlayer player,UUID person){
        var memory=Life.history(player).last(person,Event.CONFIDENCE);
        return memory!=null && memory.subject().equals(TOPIC);
    }
    static Page add(OathholdCitizen a,ServerPlayer player,Page normal){
        var d=today(a);
        if(d==null || d.turn()<4 || normal.menu().size()>=6)return normal;
        var key=player.getUUID();
        long sky=a.level().getOverworldClockTime();
        var menu=new ArrayList<>(normal.menu());
        boolean seen=heard(player,a.getUUID());
        String topic=d.owe(key,sky)?"I’m here about the string.":d.open(sky)?
            (seen?"May I ask about the sleeve?":"Is this a bad time?"):
            d.visitor().equals(key)?"How did the mending go?":"How was the show?";
        menu.add(ask(topic,ASK));
        return new Page(normal.words(),menu,normal.remember());
    }
    private static Page say(OathholdCitizen a,ServerPlayer p,String key,String words,Choice... menu){
        var line=Speech.get(key);
        if(line!=null && role(key)==a.atSill().id() && Utterance.begin(a,p,null,key,Utterance.PRIVATE)>0)
            return reply(line.words()+" "+words,menu);
        return reply(words,menu);
    }
    private static boolean ordinary(ItemStack s){
        return s.is(Items.STRING) && !s.has(DataComponents.CUSTOM_NAME) &&
            s.getComponentsPatch().isEmpty() && !s.isEmpty();
    }
    static boolean deliver(ServerPlayer p){
        var bag=p.getInventory();
        for(int i=0;i<36;i++)if(ordinary(bag.getItem(i))){
            var one=bag.removeItem(i,1);
            if(one.isEmpty())return false;
            bag.setChanged();return true;
        }
        return false;
    }
    static Page answer(OathholdCitizen a,ServerPlayer p,int n){
        var d=today(a);
        if(d==null || d.turn()<4 || !a.willing(p) || p.isSpectator() || p.distanceToSqr(a)>36 || !p.hasLineOfSight(a))
            return reply("Give us a moment, please.",back());
        long sky=a.level().getOverworldClockTime(),now=a.level().getGameTime();
        ServerLevel level=(ServerLevel)a.level();
        int role=a.atSill().id();
        UUID visitor=p.getUUID();
        if(n==REPAIR && d.visitor().equals(visitor) && d.outcome()!=WORK){
            var last=Life.history(a).last(visitor,Event.APOLOGY);
            if(last==null || !last.subject().equals(TOPIC)){
                Life.remember(a,p,Event.APOLOGY,TOPIC);
                return reply("Thank you for saying it. I need a little time. Come back after another rehearsal.",back());
            }
            if(now-last.when()<12000)return reply("I heard you. I still need some room.",back());
            if(Life.history(a).last(visitor,Event.REPAIR)!=null)
                return reply("I've already got the thread. The rest will take time.",back());
            if(deliver(p)){
                Life.remember(a,visitor,Event.REPAIR,TOPIC,null,1);
                return reply("I can use this on the cuffs. You remembered what I needed. We can start there.",back());
            }
            return reply("I'm still short of ordinary string. If you bring a length, I'll use it.",back());
        }
        if(d.owe(visitor,sky) && n==ASK){
            if(role!=EAST)return reply("Take it to Hua herself. She's inside the east shop.",back());
            return reply("Leave it in my palm. No need to tie anything.",
                ask("Give one plain string.",DECIDE+DELIVERED),ask("I’m still looking.",0));
        }
        if(!d.open(sky) && !(n==DECIDE+DELIVERED && d.owe(visitor,sky))){
            if(!d.visitor().equals(visitor)){
                if(d.choice()==NONE && d.outcome()==UNPICKED)return reply(
                    "Opening night was fine. Look at the sleeve. We ran the original stitch back through, a loop at a time.",back());
                return reply(d.timeOff(sky)?"Esme's at the till this morning. You can leave a note.":
                    "The giant slept through the whole dance. We had to shake him for the curtain call.",back());
            }
            if(d.outcome()==WORK)return reply(d.timeOff(sky)?"Esme came by to cover the counter. Let's give Hua her morning.":
                "We've agreed on a morning off. Try us after lunch tomorrow.",back());
            if(d.outcome()==BROKEN || d.outcome()==CLOSED){
                boolean mended=Life.history(a).last(visitor,Event.REPAIR)!=null;
                if(mended)return reply("The cuffs are finished. Thank you for coming back.",back());
                return say(a,p,d.outcome()==CLOSED?"hua/cold":role==WEST?"valo/miss":"hua/late",
                    d.outcome()==CLOSED?"She asked for one thing. A little privacy.":
                    "We waited through the morning and ended up pulling out every stitch.",
                    ask("I owe you an apology.",REPAIR),back());
            }
            if(role==EAST){
                boolean first=Life.history(a).last(visitor,Event.RETURN)==null;
                if(first)Life.remember(a,p,Event.RETURN,TOPIC);
                return say(a,p,first?"hua/thanks":"hua/better",
                    d.cover()!=0?"Esme sold three spools before breakfast. All to Valo.":"You should see the cuffs now.",back());
            }
            if(role==DANCER)return reply("She let me embroider a leaf inside the cuff. No one sees it when I dance. I know it's there.",back());
            return say(a,p,"valo/back","My little dancer has a blue ribbon now. Hua tied it herself.",back());
        }
        if(n==ASK){
            if(role==WEST)return reply("You can ask her. I won't do it for her. The red sleeves, two doors over.",back());
            boolean close=heard(p,a.getUUID()) || Life.toward(a,visitor).open() ||
                SmallKindnesses.list(p).page(3)==GiftList.DONE;
            if(!close && role==DANCER)return say(a,p,"esme/trust",
                "If you'd like to lend a hand, ask her at the east window.",back());
            if(!close)return say(a,p,"hua/coin","I’m tired. You can leave a length of string, if you like.",
                ask("Give her one ordinary string.",DECIDE+STRING),ask("I'll let you rest.",0));
            return reply(role==DANCER?"She tried to fasten my cuff with her left hand. She never does that.":
                "The kettle tipped on Sunday. I got the water off the silk. Didn't get it off my hand.",
                ask("Does it still hurt?",DETAILS),ask("What can I do?",HELP),
                ask("I won’t tell anyone.",DECIDE+QUIET),ask("The hall ought to know.",TELL),back());
        }
        if(n==DETAILS)return say(a,p,role==EAST?"hua/finger":"esme/trust",
            role==EAST?"When Gran sewed, she could feel a knot through a glove.":"It wasn't my story to tell.",
            ask("Let Esme handle the till.",DECIDE+ADVICE),ask("What would help tonight?",HELP),back());
        if(n==HELP)return say(a,p,role==EAST?"hua/want":"esme/cover",
            "One plain string would save the whole cuff. By lunch tomorrow, at the latest.",
            ask("Here. Take one string.",DECIDE+STRING),ask("I promise I'll bring one.",DECIDE+PROMISE),
            ask("I already left one inside. [Lie]",DECIDE+LIE),ask("I can't promise that.",0));
        if(n==TELL)return reply("You'd put her name on the hall's notice board? She'd lose her work for a week.",
            ask("I’ll say it out loud here.",DECIDE+EXPOSED),ask("No. It stays between us.",DECIDE+QUIET),back());
        if(n<=DECIDE || n>DECIDE+DELIVERED || role==WEST)return reply("Let's talk later.",back());
        int decision=n-DECIDE;
        var next=d.choose(decision,visitor,sky,now);
        if(next==d)return reply("Someone's already taken care of that.",back());
        var other=BehindTheCurtain.as(level,d.street(),role==EAST?DANCER:EAST);
        boolean present=other!=null && other.distanceToSqr(a)<23 && other.hasLineOfSight(a);
        if(decision==EXPOSED && !present)return reply("There's no one else here to hear it.",back());
        boolean string=decision==STRING || decision==DELIVERED;
        if(string && !deliver(p))return reply("Just ordinary string from your pack. Keep the named things.",
            ask("I'll look in my pack.",ASK),back());
        ThreadBook.write(level,next);
        var event=switch(decision){
            case PROMISE->Event.PROMISE;
            case LIE->Event.LIED;
            case EXPOSED->Event.REVEALED;
            case STRING->Event.HELP;
            case DELIVERED->Event.KEPT;
            case ADVICE->Event.COVERED;
            default->Event.CONFIDENCE;
        };
        // A lie is discovered at the deadline. A witness knows only what
        // they could actually see or hear from their own position.
        if(decision!=LIE)Life.remember(a,visitor,event,TOPIC,present?other:null,string?1:0);
        Life.remember(p,a.getUUID(),decision==LIE?Event.LIED:event,TOPIC,present?other:null,string?1:0);
        if(present && decision!=LIE){
            Life.remember(other,visitor,decision==EXPOSED?Event.REVEALED:event,TOPIC,a,0);
            if(decision==ADVICE || string)Life.remember(other,a,Event.REPAIR,TOPIC);
            if(decision==EXPOSED)Life.remember(other,a,Event.RUMOUR,TOPIC);
        }
        return switch(decision){
            case LIE->reply("In the basket? I'll look there first thing.",back());
            case PROMISE->reply("Before lunch tomorrow, then. Ask Hua inside the east shop.",back());
            case EXPOSED->say(a,p,role==EAST?"hua/cold":"esme/trust","Please go.",back());
            default->say(a,p,role==EAST?"hua/rest":"esme/cover",
                string?"I can save the old silk now. Come back in a couple of days.":"Let's let the morning come.",back());
        };
    }
}
