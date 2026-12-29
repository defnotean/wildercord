package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;

import java.util.UUID;

import static java.lang.Math.*;

/**
 * A committed guard receives a direct blow. The player can strike
 * through its side, break it, or decline the return by leaving the
 * attacking lane. A successful turn never pays for a later strike.
 */
public final class MasterCrossing {
    private MasterCrossing(){}

    public enum Result { TURN, GIVE, BREAK, FLANK }
    private static final Result[] OUTCOMES=Result.values();
    static final long CLEAR=-1;
    static final int REEL=7;

    /** The catch carries the wrist away. Keep the feet near the floor,
     * leaving a player free to recover and choose a side before the tell. */
    static Vec3 recoil(SchoolCadence school,Vec3 delta,Vec3 front){
        var away=delta.multiply(1,0,1);
        if(away.lengthSqr()<1.e-5)away=front;
        double weight=school.stop;
        return away.normalize().scale(.115+.048*weight).add(0,.015+.019*weight,0);
    }

    /** Local +X is the fighter's left. A central contact meets the
     * defender's own guard. Do not ask for a player's camera or input. */
    static int hand(Vec3 front,Vec3 delta){
        return front.z*delta.x-front.x*delta.z>=0?1:-1;
    }

    /** One event on real contact. No other player's identity, inventory,
     * position or combat history is needed to draw the movement. */
    public static long pack(long tick,Result result,int hand){
        return tick<0 || tick>Long.MAX_VALUE>>3?CLEAR:(tick<<3)|(result.ordinal()<<1)|(hand>0?1:0);
    }
    static long started(long event){return event<0?-1:event>>3;}
    static Result result(long event){return OUTCOMES[(int)(event>>1)&3];}

    /** A brace catches first at the hands. The lead knee takes weight
     * later. Only the turned blade follows through the rise. */
    public record Reaction(Result result,int side,float stop,float press,float rise,float arc){
        public static final Reaction NONE=new Reaction(Result.GIVE,0,0,0,0,0);

        /** Handedness mirrors the rig. Keep the bind on the same side of the street. */
        public Reaction forRig(boolean left){
            return left && side!=0?new Reaction(result,-side,stop,press,rise,arc):this;
        }
    }

    private static float ramp(float left,float right,float age){
        float t=clamp((age-left)/(right-left),0,1);
        return t*t*(3-2*t);
    }
    private static float peak(float age,float start,float apex,float end){
        return ramp(start,apex,age)*(1-ramp(apex,end,age));
    }

    public static Reaction motion(long event,long now,float partial,SchoolCadence school){
        if(event<0 || !Float.isFinite(partial) || partial<0 || partial>1)return Reaction.NONE;
        long began=started(event);
        if(now<began || now-began>=16)return Reaction.NONE;
        float age=now-began+partial;
        var kind=result(event);
        int hand=(event&1)==0?-1:1;
        float mass=school.stop;
        float wrist=.65F+mass*.29F;
        float brake=1.82F+mass*.56F;
        float stop=peak(age,-.45F,wrist,brake+1.5F);
        float press=peak(age,.13F,brake,6.4F+mass);
        float lift=peak(age,brake,4.9F+mass*.8F,9.4F+mass*.8F);
        float slide=peak(age,.7F,3.13F+mass*.4F,8.8F+mass);
        if(age>=11 && kind!=Result.BREAK)return Reaction.NONE;
        return switch(kind){
            case TURN -> new Reaction(kind,hand,stop,press,lift,slide);
            case GIVE -> new Reaction(kind,hand,stop*.69F,press*.81F,0,-slide*.49F);
            case BREAK -> new Reaction(kind,hand,stop,peak(age,.1F,3.7F,14),0,-peak(age,.2F,4.5F,15));
            case FLANK -> new Reaction(kind,hand,0,press*.71F,0,-slide*.78F);
        };
    }

    /** Existing form numbers within a school. The side of the bind
     * selects the first choice. Two fallbacks preserve a real reserve
     * when a recent form, its reach or its cost disqualifies a move. */
    record Answers(int left,int right,int reserve){
        SchoolForms.Form choose(int school,int side,int last,int prior,double gap,double aura){
            int first=side>0?left:right;
            var pick=SchoolForms.preferred(school,gap,aura,last,prior,first);
            if(pick==null)pick=SchoolForms.preferred(school,gap,aura,last,prior,reserve);
            if(pick==null)pick=SchoolForms.preferred(school,gap,aura,last,prior,side>0?right:left);
            return pick;
        }
    }
    static Answers answers(SchoolReading school){
        return switch(school){
            case EMBER     -> new Answers(2,1,3); // fan away or let the hot edge spill
            case GALE      -> new Answers(1,2,0); // low wing back or two ascending vaults
            case STONE     -> new Answers(1,3,2); // shoulder press or return to the same stone
            case RIME      -> new Answers(0,2,3); // skater changes sides against the open flank
            case THUNDER   -> new Answers(2,3,1); // two drops or a low reverse draw
            case VERDANT   -> new Answers(2,0,1); // lift from a hook or catch the rising point
            case HOLLOW    -> new Answers(3,2,0); // one footprint or a low turn
            case STARLIT   -> new Answers(3,1,2); // one mark yields to two fresh drops
            case HOURGLASS -> new Answers(1,0,3); // pendulum or a remembered second point
            case CRIMSON   -> new Answers(3,0,2); // three claws or crossing shears
            case TIDE      -> new Answers(1,2,3); // reel the guard along or draw it in
            case IRON      -> new Answers(0,1,3); // direct ram or a low pin
            case DUNE      -> new Answers(3,1,0); // cross both shoulders or slide the low cut
            case ECHO      -> new Answers(2,3,0); // answer the second mark or change height
            case DAWN      -> new Answers(3,2,1); // climb or turn the raised blade twice
            case VENOM     -> new Answers(2,1,0); // change side or leave a coil on the old spot
        };
    }

    /** A return can be proposed on the next free beat only. Its bearing
     * is checked from the guard's original facing, even if the master
     * starts looking at somebody else. No chase around a corner. */
    record Reply(UUID visitor,Vec3 front,int side,long ready) {
        boolean follows(UUID id,Vec3 delta,long now){
            if(!visitor.equals(id) || now>ready+5 || !(abs(delta.y)<=1.35))return false;
            double range=delta.horizontalDistanceSqr();
            double forward=front.x*delta.x+front.z*delta.z;
            return range>.09 && range<=4.9*4.9 && forward>0 && forward*forward>=.50*range;
        }
        SchoolForms.Form choose(SchoolReading school,UUID id,Vec3 delta,long now,int last,int prior,double aura){
            if(now<ready || !follows(id,delta,now))return null;
            return answers(school).choose(school.ordinal(),side,last,prior,delta.length(),aura);
        }
    }

    static Reply turned(UUID visitor,Vec3 front,int side,long now,long guardUntil){
        return new Reply(visitor,front,side,max(now+11,guardUntil+1));
    }
}
