package dev.wildercord.world.sites.oathhold;

import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.GroundDay.*;
import static java.lang.Math.*;

/** One shared clock for the steps, lowered crown and silk sweeps.
 * The two halves of each oval use opposite sides of the same stud.
 * The visitor can remain on the gold throughout the dance. */
public final class GroundDance {
    private GroundDance(){}
    public static final int JUNE=21, WILLOW=23;
    public static final int WALK=0, TALK=1, WAITING=2, PRACTISE=3, BREAK=4, LEAD=5, ENCORE=6, REST=7;
    public static final int PLAIN=0, MARK=1, SCARLET=2, LOW=3, HIGH=4, SLOW=5, AGAIN=6, UNSURE=7;
    public static final int LENGTH=216;
    public static boolean actor(@Nullable StreetChorus f){
        return f!=null && f.crossing()==5 && (f.id()==JUNE && f.part()==StreetChorus.Part.CROWN
            || f.id()==WILLOW && f.part()==StreetChorus.Part.SILK);
    }
    public static boolean voice(OathholdCitizen citizen,String key){
        return voice(citizen.chorus(),key);
    }
    static boolean voice(@Nullable StreetChorus role,String key){
        return actor(role) && key.startsWith(role.id()==JUNE?"june/":"willow/");
    }
    static int pattern(GroundDay d){
        if(d.confidence()==STALLED)return UNSURE;
        if(d.strained())return d.confidence()==NEW?UNSURE:AGAIN;
        return switch(d.choice()){
            case ANCHOR->MARK;
            case RED->SCARLET;
            case QUIET->LOW;
            case CHIME->HIGH;
            case SLEEVE->SLOW;
            default->d.steady()?HIGH:SLOW;
        };
    }
    static int next(GroundDay d){
        if(d.confidence()==NEW && d.strained())return BREAK;
        return d.confidence()==LEARNING?LEAD:PRACTISE;
    }
    static long cue(int motion,int pattern,long now){return now<<6 | pattern<<3 | motion;}
    public static int motion(long cue){return (int)(cue&7);}
    public static int colour(long cue){return (int)(cue>>>3&7);}
    public static long start(long cue){return cue>>>6;}
    static boolean moving(long cue){return motion(cue)>=PRACTISE && motion(cue)<=ENCORE;}
    public static double ease(double n){
        n=clamp(n,0,1);
        return n*n*(3-2*n);
    }
    public static double lift(double age){
        return ease(age/19)*ease((LENGTH-age)/23);
    }
    public static double turn(int move,int colour,double age){
        double t=clamp(age/LENGTH,0,1);
        if(move==BREAK)return .864*ease((age-11)/33)*ease((151-age)/53);
        if(move==PRACTISE)return (.495-.495*cos(2*PI*t))*(colour==UNSURE?.68:1.26);
        double n=ease(t);
        double pulse=colour==SLOW?.103*sin(2*PI*n):colour==MARK?.061*sin(4*PI*n):0;
        return (colour==HIGH?4:2)*PI*(n-pulse);
    }
    /** Once they have tried the step they acknowledge one another
     * in the ordinary street round. Leave the four-person verse intact. */
    static StreetChorus.Mark after(StreetChorus part,long clock,StreetChorus.Mark old,long tick){
        int style=colour(clock);
        if(style==PLAIN || !actor(part) || motion(clock)!=WALK)return old;
        int side=part.id()==WILLOW?-1:1;
        double phase=2*PI*floorMod(tick,320)/320;
        double reply=(style==UNSURE?.40:style==LOW?-.19:-.48)*side;
        double nod=(.5-.5*cos(phase))*reply;
        return new StreetChorus.Mark(old.x()+nod,old.z()+.093*sin(phase),old.yaw()-19*nod,
            old.sweep(),old.high());
    }
    public record Mark(double x,double z){}
    /** Local coordinates on the south side of the Lists Road crossing.
     * Add the city origin, not the original worker's home. */
    public static Mark place(boolean silk,long cue,double age){
        int mode=motion(cue),ink=colour(cue);
        double a=turn(mode,ink,age);
        double s=silk?-1:1;
        double x=2*s*cos(a);
        double z=.712*s*sin(a);
        return new Mark(-703.5+x,3.5-.448*lift(age)+z);
    }
}
