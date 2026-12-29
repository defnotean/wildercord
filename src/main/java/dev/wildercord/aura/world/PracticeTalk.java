package dev.wildercord.aura.world;

import static dev.wildercord.aura.world.ExchangeRead.*;

/** A short, interruptible conversation on the marks. An offer is not
 * consent. The requested opening transfers only after the reply. */
record PracticeTalk(SectMember first,SectMember second,long start,String offer,String response,
                    String close,boolean agreed,boolean coaching){
    static final int LINE=64;
    static PracticeTalk ask(SectMember a,SectMember b,long now,Student one,Student two){
        if(!accepts(one) && accepts(two))return ask(b,a,now,two,one);
        String question=one.sense()>64?"Slow opening? If either hand goes up, we stop.":
            one.nerve()>60?"One pass? No points after the open palm.":
            "Will you take the other mark? Let me try my guard.";
        boolean yes=accepts(one) && accepts(two);
        String reply=!yes?decline(two):two.pride()>62?"All right. See if you can get past me.":
            two.trust()>42 && two.practice()>0?"Yes. Same rules as last time.":"Yes. I'll keep the point off you.";
        return new PracticeTalk(a,b,now,question,reply,"",yes,false);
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
        return new PracticeTalk(winner,pupil,now,prompt,answer,reply,again,true);
    }
    long end(){return start+(close.isEmpty()?2:3)*LINE;}
    int phase(long now){return Math.clamp((now-start)/LINE,0,2);}
    SectMember speaker(int phase){return phase==1?second:first;}
    SectMember other(SectMember who){return who==first?second:first;}
    String line(int phase){return phase==0?offer:phase==1?response:close;}
}
