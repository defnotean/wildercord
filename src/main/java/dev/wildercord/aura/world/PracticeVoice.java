package dev.wildercord.aura.world;

import dev.wildercord.folk.Speech;
import org.jspecify.annotations.Nullable;

/** The house and permanent seat own the recording, even if that pupil
 * earns a different rank. The visible name is the local name on the roll.
 * A school with no recording keeps its existing words and reading time. */
public final class PracticeVoice {
    private PracticeVoice(){}

    private static String prefix(int house,int seat){
        return "yard_"+MastersRules.schoolId(house)+"_"+seat+"/";
    }

    public static boolean belongs(int house,int seat,String key){
        return SectSparring.onPlatform(seat) && key.startsWith(prefix(house,seat));
    }

    // Utterance begins three ticks ahead. Leave time for the listener's
    // reaction, and for consecutive senders to arrive in either tick order.
    static final int READY=3, GAP=6;
    record Part(String words,@Nullable String key,int ticks){
        int tail(){return key==null?4:GAP;}
        boolean spoken(){return key!=null;}
    }
    static Part say(SectMember who,String cue,String fallback){
        return read(who.school(),who.seat(),cue,fallback);
    }

    static Part read(int house,int seat,String cue,String fallback){
        if(fallback.isEmpty())return new Part("",null,0);
        var key=prefix(house,seat)+cue;
        var take=Speech.get(key);
        if(take==null || !SectSparring.onPlatform(seat))return new Part(fallback,null,64);
        return new Part(take.words(),take.key(),READY+take.ticks()+GAP);
    }
}