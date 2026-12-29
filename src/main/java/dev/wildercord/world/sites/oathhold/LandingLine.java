package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import java.util.Locale;

/** Each call fits one meeting. No visitor name or promise is ever
 * spoken on the road. The private lines belong only to Pear. */
enum LandingLine {
    ASK(21, "Sorrel. Any mint drops left?"),
    WORRIED(22, "One. Is it the stairs again?"),
    PLACE(21, "No. It's that empty place upstairs."),
    CONFIDENCE(21, "When you're last through the door, everyone looks up. I used to turn right round.", true),
    SUGAR(21, "Sugar. Can you make a pair?"),
    TAP(21, "Knock twice. Then one for luck."),
    HALF(22, "I'll break mine in two."),
    SWEET_UP(22, "Fox, one for each side."),
    KNOCK_UP(22, "Two quick ones. Wait. One more."),
    MINT_TO_MINA(23, "Mina, these go by the rose."),
    BEAT_TO_MINA(23, "Mina, play that for your father."),
    SET_TWO(24, "One for the late watch. One for us."),
    SET_TAP(24, "Answer when they knock. Like this."),
    MINT_DOWN(25, "Both places set. I'll sit there."),
    TAP_DOWN(25, "Hear that? That's my answer."),
    SWEET_TO_FOX(24, "She's staying for supper, Fox."),
    BEAT_TO_FOX(24, "Lady Gorse plays a mean tray."),
    SWEET_TO_SORREL(23, "Two places. Your mint did it."),
    BEAT_TO_SORREL(23, "She's learned it. Every tap."),
    SWEET_TO_PEAR(22, "Pear! Nobody eats alone tonight."),
    BEAT_TO_PEAR(22, "Listen, Pear. She's answering."),
    SIT(21, "Save me the next half."),
    FOOT(21, "There's Beck's seventeenth step."),
    WEEK_MINT(22, "Two for us this time, Pear."),
    WEEK_TAP(21, "Your turn. I'll answer."),
    THANK_MINT(21, "I thought I'd sent up sweets. You got someone to sit with him.", true),
    THANK_TAP(21, "I tried it at the door myself. I got an answer.", true),
    DISAPPOINTED(21, "I waited. In the end we sent up a knock instead.", true),
    APOLOGY(21, "Next time, tell me if you can't. You can stay for this bit.", true);

    final int seat;
    final String words;
    final boolean personal;
    LandingLine(int seat,String words){this(seat,words,false);}
    LandingLine(int seat,String words,boolean personal){
        this.seat=seat;
        this.words=words;
        this.personal=personal;
    }
    String key(){return "landing/"+name().toLowerCase(Locale.ROOT);}
    String speaker(){return BowlRoad.link(seat).name();}
    boolean recorded(){
        var clip=Speech.get(key());
        return clip!=null && words.equals(clip.words()) && speaker().equals(clip.speaker());
    }
    static LandingLine out(int n,int way){
        boolean tap=way==LandingNote.TAP;
        return switch(n){
            case LandingNote.PEAR->tap?TAP:way==LandingNote.SHARE?HALF:SUGAR;
            case LandingNote.SORREL->tap?KNOCK_UP:SWEET_UP;
            case LandingNote.FOX->tap?BEAT_TO_MINA:MINT_TO_MINA;
            case LandingNote.MINA->tap?SET_TAP:SET_TWO;
            default->throw new IllegalArgumentException("No next runner");
        };
    }
    static LandingLine back(int n,int way){
        boolean tap=way==LandingNote.TAP;
        return switch(n){
            case LandingNote.LADY->tap?TAP_DOWN:MINT_DOWN;
            case LandingNote.MINA->tap?BEAT_TO_FOX:SWEET_TO_FOX;
            case LandingNote.FOX->tap?BEAT_TO_SORREL:SWEET_TO_SORREL;
            case LandingNote.SORREL->tap?BEAT_TO_PEAR:SWEET_TO_PEAR;
            case LandingNote.PEAR->tap?FOOT:SIT;
            default->throw new IllegalArgumentException("No reply on this road");
        };
    }
}
