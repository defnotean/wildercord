package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** Bounded to one enrolled opponent and one encounter. Only displacement,
 * sighted equipment, damage and landed counters enter the estimate. No
 * move intent, input, client timer or future position is consulted. */
sealed class SecondIntention permits SecondIntention.Visitor {
    enum Habit {NONE,ORBIT,SPRING,FALL_BACK,CLOSE,BRACE,BOW,LAND,HEAL,REPLY}
    final MasterPressure pressure = new MasterPressure();
    /** The live roster always has both the short-term read and an
     * independently owned school record. The motion model can also
     * stand alone for prediction and replay tests. */
    static final class Visitor extends SecondIntention {
        final MasterRematch rematch;
        Visitor(MasterRematch rematch){this.rematch=java.util.Objects.requireNonNull(rematch);}
    }

    private Vec3 previous;
    private long seen=Long.MIN_VALUE;
    private double radial,side,health,circuit;
    private int circle,inside,braced,far,away,air;
    private long lastStep=-1000,lastHop=-1000,lastMeal=-1000,lastReply=-1000;
    private int dashes,hops,heals,replies,period,foot;
    private boolean airborne;
    private int victories,misses,attempts;
    private long lastTest=-1000;
    private boolean waiting;

    void observe(long tick,Vec3 teacher,Vec3 person,double hp,boolean shield,boolean ranged,boolean ground){
        if(tick==seen)return;
        Vec3 gap=person.subtract(teacher).multiply(1,0,1);
        double radius=gap.horizontalDistance();
        boolean continuous=previous!=null && tick>seen && tick-seen<=8 && person.distanceToSqr(previous)<=42;
        pressure.observe(tick,shield,continuous);
        if(!continuous){
            side=radial=0;circle=inside=braced=far=away=air=0;
            circuit=radius;
            if(previous!=null && (tick<seen || tick-seen>120)){
                dashes=hops=heals=replies=attempts=misses=victories=period=0;
                lastStep=lastMeal=lastHop=lastReply=lastTest=tick-1000;
            }
            waiting=false;
        }else{
            double span=tick-seen;
            var step=person.subtract(previous).multiply(1,0,1).scale(1/span);
            var n=radius<.03?Vec3.ZERO:gap.scale(1/radius);
            double along=n.dot(step);
            double across=n.x*step.z-n.z*step.x;
            pressure.retreat(tick,ranged,along);
            side=.72*side+.28*clamp(across,-.33,.33);
            radial=.64*radial+.36*clamp(along,-.3,.3);
            int direction=across>0?1:-1;
            if(abs(across)>.073 && radius>1.23){
                circuit=abs(circle)<2?radius:.925*circuit+.075*radius;
                if(circle*direction<0)circle+=direction*min(abs(circle),4);
                else circle=clamp(circle+direction,-55,55);
            }else circle-=Integer.signum(circle)*min(2,abs(circle));

            if(step.horizontalDistance()>.408 && abs(across)>.243 && tick-lastStep>8){
                if(tick-lastStep<=82 && foot==direction){
                    int d=(int)(tick-lastStep);
                    period=period==0?d:(period*2+d)/3;
                    dashes=min(5,dashes+1);
                }else{dashes=1;period=0;}
                foot=direction;lastStep=tick;
            }
            away=learn(away,along>.087);
            braced=learn(braced,shield);
            inside=learn(inside,radius<=1.53 || radius<3.6 && along<-.161);
            far=learn(far,radius>=5.5 && ranged);
            if(!ground)air++;
            if(ground && airborne && air>3){
                hops=tick-lastHop>106?1:min(4,hops+1);
                lastHop=tick;
            }
            if(ground)air=0;
            if(hp-health>=.92 && tick-lastMeal>24){
                heals=tick-lastMeal>176?1:min(4,heals+1);
                lastMeal=tick;
            }
        }
        health=hp;previous=person;seen=tick;airborne=!ground;
    }
    private static int learn(int amount,boolean seen){
        return clamp(amount+(seen?1:-2),0,42);
    }
    void punished(long now){
        if(now-lastReply<8)return;
        replies=now-lastReply>152?1:min(5,replies+1);
        lastReply=now;
    }
    Habit habit(long now){
        if(previous==null || now-seen>6 || now<seen)return Habit.NONE;
        if(heals>=2 && now-lastMeal<73)return Habit.HEAL;
        if(dashes>=2 && now-lastStep<54)return Habit.SPRING;
        if(far>=18)return Habit.BOW;
        if(braced>=16)return Habit.BRACE;
        if(inside>=16)return Habit.CLOSE;
        if(hops>=2 && now-lastHop<63)return Habit.LAND;
        if(replies>=2 && now-lastReply<89)return Habit.REPLY;
        if(abs(circle)>=15)return Habit.ORBIT;
        return away>=14?Habit.FALL_BACK:Habit.NONE;
    }

    /** Nothing more than an educated guess. At close quarters project the
     * arc, not a straight tangent off the rim. If the player stops, reverses
     * or baits a long step the sword finishes on the original promise. */
    Vec3 mark(Vec3 teacher,Vec3 at,long now,int horizon,SchoolReading form,int phase,boolean projectile){
        Habit learned=habit(now);
        if(learned==Habit.NONE || horizon<2)return at;
        Vec3 gap=at.subtract(teacher).multiply(1,0,1);
        double r=gap.horizontalDistance();
        if(r<1.11)return at;
        var n=gap.scale(1/r);
        double lead=clamp(form.lead+.046*phase-.033*min(victories,2),.76,1.19);
        double time=min(horizon,projectile?23:16)*lead;
        boolean rolling=learned==Habit.SPRING && period>0 && now-lastStep<period &&
            now-lastStep+horizon>=period && now-lastStep+horizon<=period+10;
        double turn=abs(circle)>=14?side:
            learned==Habit.BOW?side:
            learned==Habit.SPRING && now-lastStep<14?foot*.166:0;
        if(rolling)turn+=foot*.11;
        double forward=(learned==Habit.FALL_BACK || learned==Habit.BOW || learned==Habit.HEAL)?
            clamp(radial,-.186,.22):learned==Habit.CLOSE?min(0,radial):0;
        if(abs(turn)<.023 && abs(forward)<.03)return at;
        double angle=clamp(turn*time/r,-1.24,1.24);
        double distance=max(1.07,r+forward*time);
        var rotated=new Vec3(n.x*cos(angle)-n.z*sin(angle),0,n.z*cos(angle)+n.x*sin(angle));
        var adjustment=rotated.scale(distance).subtract(gap);
        double budget=projectile?4.06:3.17;
        if(adjustment.lengthSqr()>budget*budget)adjustment=adjustment.normalize().scale(budget);
        return at.add(adjustment);
    }

    /**
     * If a pupil has kept circling, they have been turning around a
     * person. The usual lead assumes that person stays planted. Trace
     * a single proposed step locally, then make one bounded correction
     * before showing it. No live input or later adjustment is possible.
     */
    Vec3 pivot(Vec3 teacher,Vec3 at,long now,SchoolForms.Beat beat,Vec3 facing,
               SchoolReading school,double reach,Vec3 original){
        if(now!=seen || abs(circle)<20 || abs(side)<.083 || circle*side<=0 ||
                circuit<1.49 || circuit>5.7 || abs(radial)>.19)return original;
        Habit action=habit(now);
        if(action!=Habit.ORBIT && action!=Habit.SPRING)return original;
        var gap=at.subtract(teacher).multiply(1,0,1);
        if(gap.lengthSqr()<1.48*1.48 || gap.lengthSqr()>5.7*5.7)return original;
        var tempo=SchoolCadence.of(MastersRules.schoolId(school.ordinal()));
        var proposal=SwordApproach.plan(teacher,original,facing,tempo,beat.tell(),
            beat.across(),beat.advance(),reach,beat.backhand());
        if(proposal.landing().distanceToSqr(teacher)<.043)return original;
        double pace=clamp(side,-.264,.264)*(.48+.52*school.lead);
        var estimate=at;
        for(int t=1;t<=min(16,beat.tell());t++){
            var axis=estimate.subtract(proposal.at(beat.tell()-t)).multiply(1,0,1);
            double gapNow=axis.length();
            if(gapNow<.69)return original;
            var n=axis.scale(1/gapNow);
            double draw=clamp((circuit-gapNow)*.074,-.122,.141);
            estimate=estimate.add(n.x*draw-n.z*pace,0,n.z*draw+n.x*pace);
        }
        var delta=estimate.subtract(original);
        if(delta.lengthSqr()<.09*.09)return original;
        var offset=original.subtract(at).add(delta.scale(min(.81,.98/delta.length())));
        if(offset.lengthSqr()>3.17*3.17)offset=offset.normalize().scale(3.17);
        return at.add(offset);
    }

    double across(){return side;}
    double outward(){return radial;}
    boolean missed(){return misses>0;}
    void last(boolean connected){
        misses=connected?0:min(misses+1,4);
        victories=connected?min(victories+1,3):0;
    }
    boolean draw(SchoolReading style,long now,int sequence,int phase,double gap){
        return sequence>0 && now-lastTest>=max(43,103-phase*19) && gap>1.18 && gap<7.8
            && style.invites(habit(now),phase,sequence);
    }
    void showed(long now){
        lastTest=now;attempts++;waiting=true;
    }
    boolean testShown(){return waiting;}
    void answered(){waiting=false;}
    int tests(){return attempts;}
}
