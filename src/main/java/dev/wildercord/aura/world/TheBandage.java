package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.aura.world.FallenChalk.*;
import static dev.wildercord.aura.world.Friendship.Part.*;
import static dev.wildercord.aura.world.SectCast.*;

/** The question replaces the usual "today" button while the stone is
 * fresh. The normal work question is still one tap away. Every choice
 * is re-checked after FolkTalk validates the nonce, listener and range. */
record TheBandage(SectMember member,ServerPlayer guest,FallenChalk roll) {
    static final int TOPIC=12,GENTLE=13,WHY=14,OFFER=15,VOW=16,WOOL=17,QUIET=18,EXPOSE=19;
    static final int ACCUSE=-12,MEDIATION=-13,SHOW=-14,SORRY=-15,STAND=-16,AGAIN=-17;
    private static final Choice BACK=ask("Another thing.",0);
    private static final Choice TODAY=ask("What are you doing today?",7);
    private static final Choice DRESS=ask("Offer plain white wool.",WOOL);
    private static final Choice LEARN=ask("Teach me that catch.",SHOW);
    static boolean accepts(int action){return action>=TOPIC && action<=EXPOSE || action<=ACCUSE && action>=AGAIN;}
    static @Nullable TheBandage find(SectMember m,ServerPlayer p){
        var r=FallenChalk.get(m);
        if(r==null || Friendship.day(m)<r.day())return null;
        var id=p.getUUID();
        if(m.person()==INSTRUCTOR && !r.messenger().equals(id) && r.phase()<SUBSTITUTE)return null;
        if(r.phase()==WELL && Friendship.day(m)>r.day()+4 && !r.friend(id)
                && !Friendship.of(p,m).shared(WRIST) && !Friendship.of(p,m).shared(STONE))return null;
        return new TheBandage(m,p,r);
    }
    Choice topic(){
        String label=switch(member.person()){
            case WANDERER->roll.phase()<SUBSTITUTE?"What did you put in the book?":"That class you offered to take…";
            case INSTRUCTOR->roll.mayAsk(guest.getUUID())?"Can she sit out tomorrow?":"Who took the class?";
            default->roll.hurtBy(guest.getUUID())?"I owe you an apology.":roll.phase()>=SUBSTITUTE?
                "How's your hand?":"I saw you pull that sleeve down.";
        };
        return ask(label,TOPIC);
    }
    private static Choice ask(String text,int action){return new Choice(Component.literal(text),action);}
    private Page say(String key,String note,Choice... options){
        var line=Speech.get(key);
        if(line==null)return answer("I can't talk now.",BACK);
        Utterance.begin(member,guest,null,key,Utterance.PRIVATE);
        return answer(line.words()+(note.isEmpty()?"":"  "+note),options);
    }
    private static Page answer(String line,Choice... options){return new Page(Component.literal(line),0,options);}
    static Page gone(){return answer("You've missed that part. Ask me where we got to.",TODAY,BACK);}
    private void save(FallenChalk r){r.save((ServerLevel)member.level());}
    private boolean trusted(){
        var memory=Friendship.of(guest,member);
        return memory.bond().ordinal()>=Friendship.Tie.FRIEND.ordinal() || memory.shared(WRIST);
    }
    private boolean known(){return Friendship.of(guest,member).shared(WRIST);}
    Page choose(int action){
        if(member.isSleeping() || guest.level()!=member.level() || guest.distanceToSqr(member)>36
                || !member.hasLineOfSight(guest) || member.company().busy() || member.talkingWithAnother(guest))return gone();
        return switch(member.person()){
            case INSTRUCTOR->teacher(action);
            case WANDERER->standIn(action);
            case INNER->pupil(action);
            default->gone();
        };
    }
    private Page teacher(int action){
        var who=guest.getUUID();
        if(action==QUIET || action==EXPOSE){
            var next=roll.answer(who,action==QUIET);
            if(next==roll)return gone();
            save(next);
            Life.remember(member,guest,action==QUIET?Event.HELP:Event.REPORTED,"court.leave");
            if(action==QUIET)return say("slate/safe","I'll meet them by the broken stone after breakfast.",BACK);
            return say("slate/wrist","I'll see them both at the stone in the morning.",BACK);
        }
        if(action!=TOPIC)return gone();
        if(roll.mayAsk(who))return say("slate/what","",
            ask("Her reasons are her own. She found cover.",QUIET),
            ask("Her wrist. She made me promise to keep quiet.",EXPOSE),TODAY,BACK);
        if(roll.seen(FINISHED))return say("slate/back",WANDERER.nameIn(member.campus())+
            " taught the step. She caught him crossing his feet.",TODAY,BACK);
        if(roll.phase()>=RESTED)return say("slate/name","We didn't finish the lesson.",TODAY,BACK);
        return say("slate/name","Find us at the west practice stone after breakfast.",TODAY,BACK);
    }
    private Page standIn(int action){
        if(roll.phase()>=SUBSTITUTE){
            if(action!=TOPIC)return gone();
            if(roll.seen(FINISHED))
                return say("pebble/stayed","She picked up my mistakes before the instructor did.",TODAY,BACK);
            if(roll.phase()==SUBSTITUTE)return say("pebble/what","We meet on the west side of the court.",TODAY,BACK);
            return answer("I put our names down again. We never got through the drill.",TODAY,BACK);
        }
        if(action==ACCUSE || action==MEDIATION){
            boolean cruel=action==ACCUSE;
            if(!Friendship.record(guest,member,STONE,cruel?-7:5,0))return gone();
            member.friends().adjust(INNER,cruel?-3:4);
            Life.remember(member,guest,cruel?Event.RIVAL:Event.REPAIR,"court.roll");
            return cruel?say("pebble/lie","Read it. My name is in the margin.",TODAY,BACK):
                say("pebble/admit","I'll show her the page before I take tomorrow's class.",TODAY,BACK);
        }
        if(action!=TOPIC)return gone();
        if(Friendship.of(guest,member).shared(STONE))
            return answer("She's down as present. My name's in the margin, in case she sits out.",TODAY,BACK);
        return say("pebble/what","I wrote that she was here.",ask("You're after her place.",ACCUSE),
            ask("Show her. Let her decide.",MEDIATION),TODAY,BACK);
    }
    private Page pupil(int action){
        var who=guest.getUUID();
        if(roll.hurtBy(who)){
            if(action==SORRY){
                var next=roll.apologize(who);
                if(next==roll)return gone();
                save(next);
                Life.remember(member,guest,Event.APOLOGY,"court.privacy");
                Friendship.record(guest,member,FORGIVE,2,0);
                return answer("I heard you. Give me a few days before we try the hard stuff.",TODAY,BACK);
            }
            if(!roll.seen(ACKNOWLEDGED)){
                Friendship.record(guest,member,DELIVERED,roll.reply()==Reply.TOLD?-12:-6,0);
                save(roll.mark(ACKNOWLEDGED));
            }
            var response=roll.phase()>=WELL?ask("I was wrong. I'm sorry.",SORRY):TODAY;
            return say(roll.reply()==Reply.TOLD?"cuff/speak":"cuff/late","",response,BACK);
        }
        if(roll.phase()==WELL){
            boolean close=roll.friend(who) || known();
            if(roll.reply()==Reply.FORGIVEN && who.equals(roll.messenger()) && Friendship.day(member)<roll.day()+5)
                return answer("Still a bit stiff. We can talk about something else.",TODAY,BACK);
            if(action==SHOW && close){
                if(!member.company().catchLesson(member,guest))
                    return answer("A little later. Let me get my breath first.",TODAY,BACK);
                Life.remember(member,guest,Event.INVITED,"court.low_catch");
                return say("cuff/lesson","Close this, face me one or two steps away and crouch as I cut.");
            }
            if(!close)return answer("A day on the bench did me good. I can close my hand again.",TODAY,BACK);
            if(roll.reply()==Reply.KEPT && roll.messenger().equals(who)){
                Life.remember(member,guest,Event.KEPT,"court.a_day");
                if(Friendship.record(guest,member,DELIVERED,11,0))
                    return say("cuff/recovery","He gave me the day. You never said a word about my hand.",LEARN,TODAY,BACK);
            }
            return say(roll.linen().equals(who)?"cuff/tease":"cuff/recovery","",LEARN,TODAY,BACK);
        }
        if(roll.phase()>=CLOSED){
            if(roll.seen(FINISHED))return answer("He taught my class. I counted the turns for him.",TODAY,BACK);
            if(roll.phase()==RESTED)return answer("We couldn't manage the lesson today. I'll try tomorrow.",TODAY,BACK);
            return answer("I'm watching this morning. West side, by the chipped stone.",TODAY,BACK);
        }
        if(action==TOPIC){
            if(roll.mayAsk(who))return reminder();
            if(roll.messenger().equals(who))return answer("I'll take the day. Thank you.",TODAY,BACK);
            return say("cuff/flinch","",ask("You can tell me. Quietly.",GENTLE),ask("I'll give you space.",0),TODAY);
        }
        if(!trusted())return say("cuff/stranger","",TODAY,BACK);
        if(action==GENTLE){
            if(Friendship.record(guest,member,WRIST,3,0))Life.remember(member,guest,Event.CONFIDENCE,"court.wrist");
            return say("cuff/trust","",ask("Why teach through it?",WHY),roll.hasCloth()?TODAY:DRESS,BACK);
        }
        if(!known())return gone();
        if(action==WOOL){
            var stack=guest.getMainHandItem();
            if(roll.hasCloth())return answer("It's wrapped already, thanks.",ask("And your lesson?",WHY),BACK);
            if(!stack.is(Items.WOOL.white()) || stack.isEmpty() || !stack.getComponentsPatch().isEmpty())
                return answer("One plain white wool, in your main hand. That'll do.",ask("And your lesson?",WHY),BACK);
            var next=roll.wrap(who);
            if(next==roll)return gone();
            stack.consume(1,guest);save(next);member.wrist(2);
            Life.remember(member,guest,Event.GIFT,"court.wrap");
            Friendship.record(guest,member,DRESSING,7,0);
            member.life().catchBreath(8);member.updateFitness();
            return say("cuff/wrap","",ask("And your lesson?",WHY),BACK);
        }
        if(action==WHY){
            if(roll.reply()!=Reply.OPEN)return answer("Someone's gone to ask for me. Don't tell anyone else.",TODAY,BACK);
            return say("cuff/place","",ask("How can I help?",OFFER),BACK);
        }
        if(action==OFFER && roll.reply()==Reply.OPEN)return say("cuff/ask","No one needs to know why.",
            ask("I promise. Before you turn in.",VOW),ask("You should speak for yourself.",STAND),BACK);
        if(action==STAND && roll.reply()==Reply.OPEN)return say("cuff/alone","I'll catch him at supper.",TODAY,BACK);
        if(action!=VOW)return gone();
        var next=roll.promise(who);
        if(next==roll)return gone();
        save(next);
        Life.remember(member,guest,Event.PROMISE,"court.a_day");
        return reminder();
    }
    private Page reminder(){
        String name=INSTRUCTOR.nameIn(member.campus());
        return answer("Ask "+name+" before the night bell. At supper he'll be by the long table. After that, try the chipped stone.",
            roll.hasCloth()?TODAY:DRESS,BACK);
    }
}
