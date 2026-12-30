package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.folk.FolkTalk.INTRO;

/** Personal conversation at an ordinary address. Named counter stories
 * and guild services take precedence. No values come from a client. */
public final class AboutTown implements FolkTalk.Speaker {
    private final OathholdCitizen me;
    private final AfterWork day;
    private static final int TODAY=1,DREAM=2,WHY=3,VISIT=4,SHARE=5,CONFIRM=6,ASK=7,PAY=8,
        YES=9,NO=10,LAUGH=11,BACK=12,FOLLOW=13,SORRY=14,HISTORY=15,PEOPLE=16,PERSON=17,
        PASS_WORD=PERSON+PostNews.LIMIT,CHECK_IN=PASS_WORD+PostNews.LIMIT,
        BREAK=CHECK_IN+1,LONGER=BREAK+1,SHORTER=LONGER+1,UPSTAIRS=SHORTER+1,
        BOX=UPSTAIRS+1,RAIL=BOX+1,SKETCH=RAIL+1,TAKE=SKETCH+1;
    AboutTown(OathholdCitizen who){me=who;day=me.day();}
    @Override public String key(){return "street/"+me.getUUID();}
    @Override public Component place(){return text(me.archetype().title);}
    @Override public long context(){
        return day.call().stamp()^(day.market==null?0:day.market.stamp())^
            (day.supper==null?0:day.supper.ticket()+day.supper.state());
    }
    @Override public boolean admits(ServerPlayer p){return day.call().openTo(p);}
    private static Component text(String s){return Component.literal(s);}
    private static Choice ask(String s,int code){return new Choice(text(s),code);}
    private static Page tell(String s,Choice... choices){return new Page(text(s),0,choices);}
    private static Choice again(){return ask("One other thing…",INTRO);}
    @Override public void afterPageOffer(ServerPlayer p,Page page){
        PersonalReading.read(me,p,page.words().getString());
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean finished){
        if(finished){day.call().left(p);day.news().end(p.getUUID());}
        if(first && !finished)Life.remember(me,p,MET,"in the street");
        me.listenAtWindow(p,first,finished);
    }
    @Override public Page page(int number,VisitorBook history){return tell(today());}
    private String today(){
        if(day.relief!=null && day.relief.minding(me))return day.relief.word();
        if(day.bedside()!=null)return day.bedside().reason();
        if(day.market!=null)return MarketTalk.today(day.market);
        if(day.supper!=null && day.supper.tonight(me.level().getOverworldClockTime()) && day.supper.pending())
            return day.supper.state()==LastHeel.MEET?"I'm meeting "+day.supper.name()+" upstairs for supper.":
                "I kept the bread from the market. I'm going to eat at home tonight.";
        if(day.hunger()>74)return "I keep losing my place. I ought to stop and find some bread.";
        if(day.fatigue()>80)return "I've run out of day before I've run out of things to do.";
        if(me.getHealth()<me.getMaxHealth()*.78F)return "I'm moving rather carefully. Even the steps are hard work today.";
        return switch(day.goal()){
            case BREAKFAST,DINNER,SUPPER->"I can spare a minute. I've just stopped to eat.";
            case WASH,DRESS->"I'm still getting ready. Catch me when I'm dressed.";
            case VISIT,RELIEF->"I'm calling in on a neighbour. It's a good day for a little company.";
            case LEAVE,GO_HOME,SLEEP->"I'm on my way back. If it's a long story, save it for the morning.";
            case RECOVER,SHELTER->me.level().isRaining()?"I'm waiting for a gap in the rain. You can wait here too.":
                "I've promised myself a little time off my feet.";
            case STROLL,READ,MAKE,SHOP->"I've a few minutes to myself. It's surprising how much you miss when you're working.";
            case LANTERN->day.roundWords();
            case BEAT,WATCH,INSPECT->"I'm on a round. Walk beside me if you want to talk.";
            default->{
                var hours=day.hours();
                if(hours==null)yield "I've just arrived. Give me a moment.";
                long sky=me.level().getOverworldClockTime();
                String opening=hours.opening();
                int left=hours.wakeful()-hours.phase(sky);
                if(left<1750)yield "I'm putting things away soon. Come back around "+opening+" if you miss me.";
                yield (hours.night()?"The night shift suits me. ":"I get here about "+opening+". ")+
                    (day.hunger()>43?"I'm looking forward to my break.":"I can talk for a little while.");
            }
        };
    }
    private String news(ServerPlayer p){
        var note=day.call().arrangement();
        if(note==null)return today();
        if(note.state()==TwoLoaves.AVOIDING)return "We're giving each other some room. Don't try to bring us together yet.";
        if(note.state()==TwoLoaves.GIVEN){
            boolean paid=note.sponsor().equals(p.getUUID());
            return note.carrying()?"I took "+(paid?"your loaf":"the loaf")+" round to "+note.name()+
                ". We stood at the door deciding who got the heel.":
                note.name()+" came by with "+(paid?"your bread. I know what you did for us.":"bread for my shift. That's a friend.");
        }
        if(note.state()==TwoLoaves.MISSED)return "We missed each other twice. I can't tell you why. I still mean to ask.";
        return (note.state()==TwoLoaves.LATE?"We missed the first visit. ":"")+
            (note.carrying()?"I'm due at "+note.name()+"'s post ":"I'm expecting "+note.name()+" here ")+
            note.when(me.level().getOverworldClockTime())+". "+
            (note.carrying() && TwoLoaves.loaves(me.getInventory())>0?"I've got the loaf put by.":"It's about breakfast.");
    }
    private String last(ServerPlayer p,LifeHistory.Tie tie){
        if(tie.fear()>7)return "You frightened me. Please keep a little distance.";
        if(tie.resentment()>9)return "I remember what happened. I need a little longer.";
        if(day.relief!=null && day.relief.minding(me))return day.relief.word();
        var history=Life.history(me);
        for(var m:history.memories().reversed()){
            if(!m.other().equals(p.getUUID()) || m.what()==MET)continue;
            if(m.subject().equals(Doorstep.PEAR)){
                if(m.what()==RETURN)return "I can hardly look at a pear now without thinking of you standing guard.";
                if(m.what()==SHARED)return "Back on pear duty? Look, both hands in my pockets.";
            }
            if(m.what()==SHARED){
                var earlier=MarketTalk.later(m.subject());
                if(earlier!=null)return earlier;
            }
            return switch(m.what()){
                case FED,GIFT->m.subject().equals("paid bread")?"You sent me off with a loaf. Did you ask how it went?":
                    "You gave me part of your supper. I still think about that when somebody stops here looking hungry.";
                case HELP->m.subject().equals("paid bread")?"Your bread reached me. Thank you for trusting us.":"You gave me a hand when I needed it.";
                case KEPT->m.subject().startsWith("the heel with ")?"I shared "+m.subject()+
                    ". That was your idea. It was good to have company again.":today();
                case RESCUE->"For a moment I thought I wasn't getting out. Then you came back for me.";
                case TRIP->m.subject().startsWith("break at ")?
                    "Remember our "+m.subject()+"? I still go there when I've got a little time.":"I enjoyed the walk last time.";
                case CONFIDENCE->m.subject().equals("the quiet spot")?
                    "Have you been back to our quiet spot? It's my turn to guess who lives behind the next window.":today();
                case SHARED,RETURN->m.subject().equals(LeftWord.CHECKED)?
                    "You came back to see how I was. I still remember that. How are you doing?":
                    "I enjoyed the company last time. Stay a little longer today.";
                case APOLOGY->"I know you meant it. Let's take our time.";
                case RIVAL->"You took the other side, as I recall. I rather like having to make my case.";
                case REFUSED->"I remember you said no. I won't ask again today.";
                default->tie.open()?"Good. I was hoping I'd see you again.":today();
            };
        }
        return today();
    }

    @Override public Page page(ServerPlayer p,int number,VisitorBook book){
        var door=day.call();
        if(!admits(p))return tell("Let's leave this for later.");
        var invitation=door.stroll.conversation(p,number,door.previousCarrier(p));
        if(invitation!=null)return invitation;
        if(number==PEOPLE){
            var menu=new java.util.ArrayList<Choice>();
            for(var n:day.news().ask(me,p))menu.add(ask(n.name(),PERSON+menu.size()));
            if(menu.isEmpty())return tell("I haven't seen anyone come or go lately. Try the next counter.",again());
            menu.add(again());
            return new Page(text("Who are you looking for?"),menu,0);
        }
        var tie=Life.toward(me,p.getUUID());
        boolean comfortable=tie.fear()<=7 && tie.resentment()<=9;
        var walk=day.market;
        boolean together=walk!=null && comfortable && !door.talking() && walk.willing(p);
        var regular=together?walk.recall(p):null;
        boolean advised=comfortable && day.supper!=null && p.getUUID().equals(day.supper.adviser());
        if(number==UPSTAIRS)return tell(advised?day.supper.answer():"That's a private matter.",again());
        if(number==BREAK || number==LONGER || number==SHORTER){
            if(!together)return tell("Let's catch up another time.",again());
            var words=regular==null?MarketTalk.words(walk.venue()):regular.words();
            if(number==BREAK)return tell(words.line(),ask(words.first(),LONGER),ask(words.second(),SHORTER),again());
            if(!walk.join(p,number==LONGER?1:2))return tell("I'd better be going.",again());
            return tell(number==LONGER?words.one():words.two(),again());
        }
        if(number>=PERSON && number<PASS_WORD){
            int index=number-PERSON;
            var shift=day.news().attendant(me,p,index);
            var line=day.news().answer(me,p,index);
            if(shift!=null && comfortable)
                return tell(line,ask("Tell "+PostNews.firstName(shift.owner().name())+" I came by.",PASS_WORD+index),
                    ask("And someone else?",PEOPLE),again());
            return tell(line,ask("And someone else?",PEOPLE),again());
        }
        if(number>=PASS_WORD && number<CHECK_IN){
            var shift=day.news().attendant(me,p,number-PASS_WORD);
            if(shift==null || !comfortable)return tell("I can't pass that along now. Ask at the counter.",again());
            return tell(shift.pass(p.getUUID()),again());
        }
        var message=comfortable && day.relief==null && !door.talking()?
            LeftWord.waiting(Life.history(me),p.getUUID(),me.level().getGameTime()):null;
        return switch(number){
            case CHECK_IN->{
                if(message==null)yield tell("Sorry, where were we?",again());
                Life.remember(me,p,SHARED,LeftWord.CHECKED);
                Life.remember(p,me,RETURN,"checked in after a call");
                yield tell(LeftWord.answer(message),ask("How are you feeling now?",TODAY),again());
            }
            case TODAY->tell(today(),ask("When can I find you?",VISIT),ask("What are you working towards?",DREAM),
                ask("Who works near here?",PEOPLE),again());
            case VISIT->{
                var h=day.hours();
                var post=me.workplace();
                yield tell("My post is "+PostNews.directions(me.blockPosition(),post)+"."+
                    (h==null?"":" I start about "+h.opening()+". Give me time to get there from home."),again());
            }
            case DREAM->tell(DayBook.of(me.archetype()).ambition(),ask("What keeps you going?",WHY),again());
            case WHY->tell(DayBook.temperament(Life.identity(me),Life.history(me).nature()),again());
            case HISTORY->tell(last(p,tie),ask("How are things today?",TODAY),again());
            case FOLLOW->tell(news(p),ask("Where do you work?",VISIT),again());
            case BOX,RAIL->tell(door.chooseDrawing(p,number==BOX),again());
            case SKETCH,TAKE->{
                String words=door.drawing(p,number==TAKE);
                if(number==SKETCH && door.canShare(p))
                    yield tell(words,ask("May I keep the spare copy?",TAKE),again());
                yield tell(words,again());
            }
            case ASK->{
                var words=door.ask(p);
                if(!door.seated(p))yield tell(words,again());
                if(door.chooseDrawing(p))yield tell(words,
                    ask("Draw a tiny box in the corner.",BOX),ask("Keep the secret. Just the marks.",RAIL),
                    ask("It's between you two.",INTRO));
                if(door.offer(p))yield tell(words,
                    ask("Send the loaf in my hand.",PAY),ask("Agree on the time.",YES),
                    ask("Let each look after their own.",NO),ask("I'll leave you to it.",INTRO));
                yield tell(words,ask(door.savePear()?"I'll guard the pear.":"Share the joke.",LAUGH),
                    ask("I'm with the one who works here.",BACK),ask("Please go on.",INTRO));
            }
            case PAY,YES,NO,LAUGH,BACK->{
                Doorstep.Say move=switch(number){
                    case PAY->Doorstep.Say.SPONSOR;
                    case YES->Doorstep.Say.AGREE;
                    case NO->Doorstep.Say.REFUSE;
                    case LAUGH->Doorstep.Say.JOKE;
                    default->Doorstep.Say.TAKE_SIDE;
                };
                yield tell(door.answer(p,move),again());
            }
            case SHARE->{
                if(door.gifted())yield tell("One loaf is plenty today. Keep the rest.",again());
                if(tie.fear()>7 || tie.resentment()>10)yield tell("Please. Don't try to settle this with food.",again());
                if(day.hunger()<26 && Life.trait(me,INDEPENDENCE)>59 && !tie.open())
                    yield tell("I've eaten, thanks. You may need it yourself.",again());
                yield tell("I could put aside a loaf for supper. Is that what you had in mind?",
                    ask("Give one plain loaf from my hand.",CONFIRM),again());
            }
            case CONFIRM->{
                var held=p.getMainHandItem();
                var bag=me.getInventory();
                if(door.gifted() || tie.fear()>7 || tie.resentment()>10)yield tell("No, thank you.",again());
                if(!TwoLoaves.plain(held))yield tell("Keep your things. Ask me again with a plain loaf in your hand.",again());
                if(!bag.addItem(held.copyWithCount(1)).isEmpty())yield tell("I'd have to put something down first.",again());
                held.shrink(1);
                p.getInventory().setChanged();
                door.gave();
                Life.remember(me,p,GIFT,"bread for supper");
                Life.remember(p,me,SHARED,"bread for supper");
                yield tell("Thank you. I'll keep this for when I sit down to eat.",ask("How's your day been?",TODAY),again());
            }
            case SORRY->{
                var earlier=Life.history(me).last(p.getUUID(),APOLOGY);
                if(earlier!=null && me.level().getGameTime()-earlier.when()<24000)
                    yield tell("I heard you. Give me some time now.",again());
                if(tie.fear()>7 || tie.resentment()>0)Life.remember(me,p,APOLOGY,"sorry at the door");
                yield tell("Thank you for saying it. I'll remember that, too.",again());
            }
            default->{
                door.left(p);
                var menu=new java.util.ArrayList<Choice>();
                if(message!=null)menu.add(ask("I wanted to see how you were.",CHECK_IN));
                if(door.talking())menu.add(ask("May I join you?",ASK));
                else if(door.hasDrawing(p))menu.add(ask("How did the rubbing turn out?",SKETCH));
                if(together)menu.add(ask(regular==null?MarketTalk.question(walk.venue()):regular.question(),BREAK));
                if(advised)menu.add(ask("What about the loaf?",UPSTAIRS));
                if(door.arrangement()!=null)menu.add(ask("How did breakfast go?",FOLLOW));
                menu.add(ask("How's your day?",TODAY));
                menu.add(ask("What are you hoping for?",DREAM));
                if(tie.resentment()>0 || tie.fear()>7)menu.add(ask("I'm sorry about what happened.",SORRY));
                else menu.add(ask("Would you like some bread?",SHARE));
                if(tie.familiarity()>1)menu.add(ask("Do you remember me?",HISTORY));
                if(menu.size()<6)menu.add(ask("Who works near here?",PEOPLE));
                yield new Page(text(door.talking()?"One moment. We were in the middle of something.":
                    message!=null?LeftWord.greeting(message):regular!=null?regular.greeting():
                        day.bedside()!=null || walk!=null?today():last(p,tie)),menu,0);
            }
        };
    }
}
