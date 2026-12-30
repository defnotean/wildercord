package dev.wildercord.aura.world;

import dev.wildercord.aura.world.PracticeVoice.Part;
import static dev.wildercord.aura.world.PracticeVoice.say;
import static dev.wildercord.aura.world.ExchangeRead.*;

/** A short, interruptible conversation on the marks. An offer is not
 * consent. The requested opening transfers only after the reply. */
record PracticeTalk(SectMember first,SectMember second,long start,Part offer,Part response,
                    Part closing,boolean agreed,boolean coaching){
    static String declineCue(Student s){
        if(s.hurt()>24)return "hurt";
        return s.trust() < -24?"wary":"tired";
    }
    static String invite(Student s){
        return s.sense()>64?"ask":s.nerve()>60?"bold":"guard";
    }
    static String answer(Student s){
        if(!accepts(s))return declineCue(s);
        return s.pride()>62?"dare":s.trust()>42 && s.practice()>0?"friend":"yes";
    }
    static String cue(Turn turn,boolean led,int phase){
        return switch(turn){
            case PRESS->phase==0?(led?"press":"forward"):phase==1?"space":"step";
            case COUNTER->phase==0?(led?"counter":"hand"):phase==1?"elbow":"tuck";
            // A pupil asked about a knee answers that question. On a
            // rising counter the winner points out a gap instead.
            case RISE->phase==0?(led?"rise":"low"):phase==1?(led?"stand":"thumb"):"bend";
            case LET_PASS->phase==0?(led?"pass":"light"):phase==1?"turn":"belt";
            case FALSE_RETURN->phase==0?(led?"false":"sleeve"):phase==1?"chase":"heel";
            case WRIST->phase==0?(led?"wrist":"notice"):phase==1?"thumb":"cover";
            case RESET->phase==0?"stop":"rest";
            case UNDECIDED->throw new IllegalArgumentException("No settled exchange");
        };
    }
    static PracticeTalk ask(SectMember a,SectMember b,long now,Student one,Student two){
        if(!accepts(one) && accepts(two))return ask(b,a,now,two,one);
        String question=one.sense()>64?"Slow opening? If either hand goes up, we stop.":
            one.nerve()>60?"One pass? No points after the open palm.":
            "Will you take the other mark? Let me try my guard.";
        boolean yes=accepts(one) && accepts(two);
        String reply=!yes?decline(two):two.pride()>62?"All right. See if you can get past me.":
            two.trust()>42 && two.practice()>0?"Yes. Same rules as last time.":"Yes. I'll keep the point off you.";
        return new PracticeTalk(a,b,now,say(a,invite(one),question),say(b,answer(two),reply),
            new Part("",null,0),yes,false);
    }

    static PracticeTalk review(SectMember winner,SectMember pupil,long now,Turn turn,boolean led){
        var tutor=profile(winner,pupil);
        var learner=profile(pupil,winner);
        boolean again=turn!=Turn.RESET && accepts(tutor) && accepts(learner);
        String prompt=after(turn,true,led);
        String answer;
        String reply;
        if(turn==Turn.RESET){
            answer=after(turn,false,!led);
            reply="";
        }else if(!accepts(learner)){
            answer=decline(learner);
            reply="Of course. I'll put the point down.";
        }else{
            answer=switch(turn){
                case PRESS->led?"I ran out of stone. Can I take the first step?":
                    "I was reaching. Let me lead this one?";
                case COUNTER->led?"My elbow came out again. Let me open this time?":
                    "I showed you both hands. Again, with me leading?";
                case RISE->led?"I can stand. Give me the first cut?":
                    "You lifted my wrist with you. Let me try the opening?";
                case LET_PASS->led?"You turned. I followed your shoulder. Can I open?":
                    "I felt it go light. This time can I start?";
                case FALSE_RETURN->led?"I gave it away, didn't I? Let me try that opening.":
                    "You had me chasing your sleeve. Let me start again?";
                case WRIST->"Right here? Wait. Give me the first move.";
                default->throw new IllegalStateException();
            };
            reply=!again?decline(tutor):switch(turn){
                case PRESS->"Go on. Step across before you give ground.";
                case COUNTER->"Yes. Keep the elbow against your ribs.";
                case RISE->"Yes. Leave a little bend in the wrist.";
                case LET_PASS->"Go ahead. Watch the belt this time.";
                case FALSE_RETURN->"You open. Wait until my heel lifts.";
                case WRIST->"Yes. Keep your thumb behind the guard.";
                default->throw new IllegalStateException();
            };
        }
        boolean out=turn!=Turn.RESET && !accepts(learner);
        String middle=out?declineCue(learner):cue(turn,led,1);
        String last=out?"respect":!again?declineCue(tutor):cue(turn,led,2);
        return new PracticeTalk(winner,pupil,now,say(winner,cue(turn,led,0),prompt),
            say(pupil,middle,answer),say(winner,last,reply),again,true);
    }
    int last(){return closing.ticks()>0?2:1;}
    boolean heard(int fromFirst,int fromSecond){return fromFirst==(last()==2?5:1) && fromSecond==2;}
    long end(){return until(last());}
    int phase(long now){
        if(now<until(0))return 0;
        return now<until(1) || last()==1?1:2;
    }
    long until(int phase){
        return start+offer.ticks()+(phase>0?response.ticks():0)+(phase>1?closing.ticks():0);
    }
    SectMember speaker(int phase){return phase==1?second:first;}
    SectMember other(SectMember who){return who==first?second:first;}
    Part line(int phase){return phase==0?offer:phase==1?response:closing;}
}
