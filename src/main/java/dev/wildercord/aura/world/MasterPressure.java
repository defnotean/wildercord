package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/**
 * One visitor's answers to the first tell of an exchange. These are
 * observations of completed exchanges, separate from running velocity.
 * The record lives and dies with the challenger in SecondIntention.
 */
final class MasterPressure {
    static boolean raiseHere(boolean fighting,boolean main,boolean off){
        return fighting && (main || off);
    }

    enum Exit {
        UNKNOWN, LEFT, RIGHT, THROUGH, BACK;
        int choose(int left,int right,int through,int back){
            return switch(this){
                case LEFT -> left;
                case RIGHT -> right;
                case THROUGH -> through;
                case BACK -> back;
                case UNKNOWN -> throw new IllegalStateException("No observed exit");
            };
        }
    }
    enum Tell { POINT, EDGE, LOW }
    static Tell tell(MasterTechniques.Technique opening){
        var form=SchoolForms.byId(opening.id());
        if(form!=null){
            var first=form.beats().getFirst();
            if(first.plane()==SchoolForms.Plane.FLOOR)return Tell.LOW;
            return switch(first.motion()){
                case NEEDLE,CHIME,STING,RAM,BUTTRESS -> Tell.POINT;
                default -> Tell.EDGE;
            };
        }
        return switch(opening.strikes().getFirst().shape()){
            case LANE -> Tell.POINT;
            case ARC_LOW -> Tell.LOW;
            default -> Tell.EDGE;
        };
    }

    /** Compare the visitor's position with the old chamber, before the
     * master's approach moved it. A stationary shield is not a dodge. */
    private record Warning(Tell kind,Vec3 visitor,Vec3 axis,long impact){
        Exit exit(Vec3 at){
            var delta=at.subtract(visitor).multiply(1,0,1);
            if(delta.lengthSqr()<.89 || delta.lengthSqr()>36)return Exit.UNKNOWN;
            double across=axis.x*delta.z-axis.z*delta.x;
            double radial=axis.dot(delta);
            if(abs(across)>.79*abs(radial))return across>0?Exit.LEFT:Exit.RIGHT;
            return radial>0?Exit.BACK:Exit.THROUGH;
        }
    }
    private static final class Evidence {
        private long last;
        private Exit side=Exit.UNKNOWN;
        private int times;
        void record(Exit direction,long now){
            times=direction==Exit.UNKNOWN?0:direction==side && now-last<=170?min(3,times+1):1;
            side=direction;
            last=now;
        }
        Exit guess(long now){
            return times>=2 && now>=last && now-last<=126?side:Exit.UNKNOWN;
        }
    }
    private final Evidence[] replies={new Evidence(),new Evidence(),new Evidence()};
    private Warning watching;
    final MasterFootwork footwork=new MasterFootwork();
    private long seen=Long.MIN_VALUE;
    private long latestBlock=-1000,bindAt=-1,restUntil=-1,lastVolley=-1000;
    private int confirmed,raised,volleys;
    private int backing;
    private double stride,retreat;
    private long lastRetreat=-1000;
    private int blocks,binds,catches,adjusted,approaches;
    private int beats,contacts,wounds,changed;

    void observe(long now,boolean shielding,boolean continuous){
        if(!continuous){
            for(var answer:replies)answer.record(Exit.UNKNOWN,now);
            confirmed=volleys=backing=0;
            stride=retreat=0;
        }
        // Losing sight at *any* point breaks the hold. A visitor can
        // also tap down the shield after the warning and raise it late.
        if(!continuous || now!=seen+1){
            raised=backing=0;
            bindAt=-1;
            watching=null;
            footwork.clear();
        }
        seen=now;
        raised=shielding?min(80,raised+1):0;
        if(!shielding || now>bindAt)bindAt=-1;
    }

    void warning(long now,MasterTechniques.Technique opening,Vec3 teacher,Vec3 visitor){
        var axis=visitor.subtract(teacher).multiply(1,0,1);
        watching=axis.lengthSqr()<1 || seen!=now?null:
            new Warning(tell(opening),visitor,axis.normalize(),now+opening.impact(0));
    }

    void finish(long now,Vec3 at,boolean contact){
        var shot=watching;
        watching=null;
        if(shot==null || seen!=now || shot.impact!=now)return;
        replies[shot.kind.ordinal()].record(contact?Exit.UNKNOWN:shot.exit(at),now);
    }

    Exit answer(MasterTechniques.Technique opening,long now){
        if(now!=seen)return Exit.UNKNOWN;
        var turn=footwork.guess(now);
        return turn!=Exit.UNKNOWN?turn:replies[tell(opening).ordinal()].guess(now);
    }

    /** Read only at a new warning. Prefer the existing velocity lead if
     * it already covers that exit. Never turn around or add blade reach. */
    Vec3 anticipate(long now,MasterTechniques.Technique opening,Vec3 from,Vec3 at,
                    Vec3 original,SchoolReading school,int phase){
        var direction=answer(opening,now);
        if(direction==Exit.UNKNOWN)return original;
        var gap=at.subtract(from).multiply(1,0,1);
        double range=gap.length();
        if(range<1.68 || range>7.2)return original;
        var n=gap.scale(1/range);
        var exit=switch(direction){
            case LEFT -> new Vec3(-n.z,0,n.x);
            case RIGHT -> new Vec3(n.z,0,-n.x);
            case THROUGH -> n.scale(-1);
            default -> n;
        };
        double advance=clamp(opening.impact(0)*.12*school.lead+.074*phase,.68,1.89);
        if(footwork.guess(now)==direction)advance=footwork.offset(range,school);
        if(direction==Exit.THROUGH)advance=min(advance,range-1.34);
        var predicted=original.subtract(at);
        double covered=predicted.dot(exit);
        // Do not stack two independent leads, or amplify a reversal.
        if(covered<-.23 || covered>=advance)return original;
        var next=predicted.add(exit.scale((advance-covered)*.82));
        if(next.lengthSqr()>3.17*3.17)return original;
        footwork.proposed(now);
        adjusted++;
        return at.add(next);
    }

    boolean ready(long now){
        return seen==now && raised>=16 && confirmed>=2 && now-latestBlock<=120 && now>=restUntil;
    }

    boolean bind(long now,int firstTell){
        if(firstTell<9 || !ready(now))return false;
        bindAt=now+firstTell;
        confirmed=0;
        restUntil=now+92;
        binds++;
        return true;
    }

    /** A clean block always protects against this swing. Only if that
     * same shield stayed up throughout a declared bind can its owner be
     * left needing another defence against the following, fresh tell. */
    int blocked(long now,int nextTell){
        if(seen!=now || raised==0 || now==latestBlock)return 0;
        boolean locked=now==bindAt && nextTell>=7 && nextTell<=12;
        bindAt=-1;
        blocks++;
        confirmed=locked?0:now-latestBlock>120?1:min(3,confirmed+1);
        latestBlock=now;
        if(!locked)return 0;
        catches++;
        return nextTell+1;
    }

    /** A cancelled exchange grants no free second attempt. */
    void cancel(){
        footwork.clear();
        bindAt=-1;
        watching=null;
    }

    void committed(boolean volley,long now){
        volleys=volley?(now-lastVolley>152?1:min(3,volleys+1)):0;
        if(volley)lastVolley=now;
    }
    boolean fence(long now,double range,double height,SecondIntention.Habit habit){
        if(now!=seen || volleys==0 || now-lastVolley>120 || range<=6 || range>16 ||
                abs(height)>1.25 || !Double.isFinite(range+height))return false;
        return habit==SecondIntention.Habit.BOW || habit==SecondIntention.Habit.FALL_BACK
            || habit==SecondIntention.Habit.HEAL;
    }

    /** An archer can stand still while the arrow flies and then back
     * away as the master arrives. Remember a sustained, visible retreat
     * briefly. An actual advance defeats that assumption. */
    void retreat(long now,boolean bow,double out){
        if(!bow || out<-.095){
            backing=0;
            retreat=0;
            return;
        }
        if(out<.08){backing=0;return;}
        stride=backing==0?out:stride*.78+out*.22;
        if(++backing>=9){
            backing=9;
            retreat=clamp(stride,0,.21);
            lastRetreat=now;
        }
    }

    /** Two real navigation goals, both committed on the observed side
     * of a runner. If they turn, the master has to finish the approach
     * before trying a fresh tell. The pathfinder can reject either leg. */
    record Route(Vec3 first,Vec3 second,int turn,int duration,double speed,double range){
        boolean close(double gap){return gap<=range;}
        Vec3 point(int elapsed){return elapsed<turn?first:second;}
        boolean advance(int elapsed){return elapsed>=0 && elapsed<duration;}
    }

    Route pursuit(SchoolReading school,Vec3 start,Vec3 target,double across,double outward,int phase){
        var n=target.subtract(start).multiply(1,0,1).normalize();
        double sign=abs(across)<.035?(approaches%2==1?-1:1):signum(across);
        var side=new Vec3(-n.z,0,n.x).scale(sign);
        double lead=clamp(abs(across)*20,0,3.11);
        double distance=start.distanceTo(target);
        var run=school.pursuit(lead,approaches,phase);
        double pace=outward;
        if(outward>=-.04 && seen>=lastRetreat && seen-lastRetreat<=70)
            pace=max(outward,retreat*.92);
        double time=run.turn()+.64*(run.limit()-run.turn());
        double reach=clamp(distance-2.26+clamp(pace*time,-1.6,4.18),3.1,12.8);
        var first=start.add(n.scale(reach*run.first())).add(side.scale(run.angle()));
        var second=start.add(n.scale(reach)).add(side.scale(run.intercept()));
        // Six blocks was an admission threshold, not a good place to
        // cut. Work back from the usual entry's available travel. The
        // following choice must still pass all the ordinary checks.
        int form=SchoolForms.FIRST+school.ordinal()*SchoolForms.PER_SCHOOL+school.reach;
        var entry=SchoolForms.byId(form);
        double horizon=SwordApproach.opening(entry)-max(0,pace)*entry.beats().getFirst().tell();
        return new Route(first,second,run.turn(),run.limit(),run.speed(),clamp(horizon-.47,2.85,4.3));
    }

    boolean firstApproach(){return approaches==0;}
    void advanced(){approaches++;}
    void changed(){changed++;}
    void impact(boolean touched,boolean lost){
        beats++;
        if(touched){
            contacts++;
            if(lost)wounds++;
        }
    }

    record Result(int blocks,int binds,int catches,int adjusted,int approaches,int beats,int contacts,int wounds,int changed){
        static final Result NONE=new Result(0,0,0,0,0,0,0,0,0);
    }
    Result results(){return new Result(blocks,binds,catches,adjusted,approaches,beats,contacts,wounds,changed);}
}
