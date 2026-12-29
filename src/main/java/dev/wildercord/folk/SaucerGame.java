package dev.wildercord.folk;

import static dev.wildercord.folk.SaucerBook.Seat;

/** One player's gestures, sampled on successive server ticks. The
 * sight arguments are relative to the front edge that player chose.
 * There is no packet for a player to claim a finished action. */
final class SaucerGame {
    static final int LIMIT=420;
    enum Cue {
        STEEP(32), LEFT(7), RIGHT(7), PRESS(9), LIFT(7), LOWER(6),
        SHADE(9), CROSS(9), PRESENT(12);
        final int ticks;
        Cue(int ticks){this.ticks=ticks;}
        static final Cue[] TEA={STEEP,PRESENT};
        static final Cue[] BREAD={LEFT,RIGHT,PRESS,PRESENT};
        static final Cue[] FAN={LIFT,LOWER,LIFT,PRESENT};
        static final Cue[] LAMP={SHADE,CROSS,PRESENT};
        String id(){return RoadTrip.id(this);}
    }
    record Look(boolean low,boolean steady,boolean tray,double touch,double feet,boolean guest){}
    private final Cue[] steps;
    private long sampled;
    private int index,duration;
    SaucerGame(Seat seat,long now){
        sampled=now;
        steps=switch(seat){
            case YUKI->Cue.TEA;
            case ODIE->Cue.BREAD;
            case FREYA->Cue.FAN;
            case KURO->Cue.LAMP;
        };
    }
    int index(){return index;}
    boolean done(){return index>=steps.length;}
    Cue cue(){return done()?Cue.PRESENT:steps[index];}
    int duration(){return duration;}
    int length(){return steps.length;}
    boolean step(long now,Look look){
        if(now<=sampled || done())return false;
        if(now-sampled>1)duration=0;
        sampled=now;
        boolean on=switch(cue()){
            case STEEP->look.tray && look.low && look.steady;
            case LEFT->look.tray && look.touch<-.10;
            case RIGHT->look.tray && look.touch>.10;
            case PRESS->look.tray && Math.abs(look.touch)<=.15 && look.low;
            case LIFT->!look.low && look.tray;
            case LOWER->look.low && look.tray;
            case SHADE->look.low && look.tray && look.feet<=-.4;
            case CROSS->look.low && look.tray && look.feet>=.4;
            case PRESENT->look.guest;
        };
        if(!on){duration=0;return false;}
        if(++duration<cue().ticks)return false;
        duration=0;
        index++;
        return true;
    }
}
