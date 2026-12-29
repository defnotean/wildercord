package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Two server observations. Neither travels over the network nor survives
 * removal. Only players and people actually involved in melee need one. */
public final class WeaponPath {
    private WeaponPath(){}
    private static final class Data {
        static final AttachmentType<Step> STEP=AttachmentRegistry.create(Wildercord.id("melee_step"),b->{});
        static void init(){}
    }
    public static void init(){Data.init();}

    static final class Step {
        private long tick=Long.MIN_VALUE;
        private AABB prior,current;
        private Object world;
        private BladeSweep.Touch touch;
        private int by;
        AABB see(Object dimension,long time,AABB box){
            if(tick!=time || world!=dimension){
                prior=world==dimension && tick==time-1?current:null;
                touch=null;
                tick=time;
                world=dimension;
            }
            current=box;
            // Falling, dashing and crossing the blade are continuous.
            // Do not strike through respawns, missing ticks or long jumps.
            if(prior==null || prior.getBottomCenter().distanceToSqr(box.getBottomCenter())>16){
                prior=null;
                return box;
            }
            return prior;
        }
    }

    public static AABB observe(LivingEntity actor){
        var step=actor.getAttached(Data.STEP);
        if(step==null){
            step=new Step();
            actor.setAttached(Data.STEP,step);
        }
        return step.see(actor.level().dimension(),actor.level().getGameTime(),actor.getBoundingBox());
    }

    /** Only read this pass's saved observation. A response must never
     * advance the movement history used by the next weapon. */
    static AABB previousBounds(LivingEntity target){
        var step=target.getAttached(Data.STEP);
        return step!=null && step.tick==target.level().getGameTime()
            && step.world==target.level().dimension() && step.prior!=null?step.prior:target.getBoundingBox();
    }

    /** Last actual meeting point this tick, for synchronized reactions. */
    static BladeSweep.@Nullable Touch contact(LivingEntity actor,LivingEntity target){
        var step=target.getAttached(Data.STEP);
        return step!=null && step.tick==target.level().getGameTime() && step.by==actor.getId()?step.touch:null;
    }

    /** Require an unobstructed physical chain. A clear eye ray alone
     * cannot justify a cut through a waist-high parapet or a jamb. */
    private static boolean clear(Level level,LivingEntity actor,Vec3 from,Vec3 to){
        return from.distanceToSqr(to)<1.e-10 || level.clip(new ClipContext(from,to,
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor)).getType()==HitResult.Type.MISS;
    }

    /** All three segments use the same instant, including a lunge
     * along a parapet or a step up onto a stair. */
    static Vec3 chest(Vec3 from,Vec3 to,double height,BladeSweep.Touch hit){
        return from.lerp(to,hit.t()).add(0,height*.6,0);
    }

    private static boolean open(Level level,LivingEntity actor,Vec3 chest,BladeSweep.Touch hit){
        return clear(level,actor,chest,hit.socket()) && clear(level,actor,hit.socket(),hit.point());
    }

    private static BladeSweep.Touch remember(LivingEntity actor,LivingEntity target,BladeSweep.Touch hit){
        var step=target.getAttached(Data.STEP);
        step.touch=hit;
        step.by=actor.getId();
        return hit;
    }

    /** Foot is the origin at the start of the pass, before actual displacement. */
    public static BladeSweep.@Nullable Touch meet(LivingEntity actor,BladeSweep arm,Vec3 foot,LivingEntity target){
        Level level=actor.level();
        if(actor==target || !actor.isAlive() || !target.isAlive() || level!=target.level())return null;
        var hit=arm.touch(foot,observe(target),target.getBoundingBox());
        if(hit==null || !actor.hasLineOfSight(target)
                || !open(level,actor,chest(foot,actor.position(),actor.getBbHeight(),hit),hit))return null;
        return remember(actor,target,hit);
    }

    /** For a moving road strike the swept interval can end partway through
     * a step. No hit is visible to a parry, sound or counter until vanilla
     * movement actually reaches the selected foot and the chain is clear. */
    static final class Landing {
        private final LivingEntity actor,target;
        private final Level level;
        private final long tick;
        private final AABB bounds;
        private final Vec3 root;
        private final BladeSweep.@Nullable Touch hit;
        final BladeSweep blade;
        final Vec3 step;
        private boolean closed;

        Landing(LivingEntity actor,LivingEntity target,BladeSweep blade,Vec3 stride){
            this.actor=actor;
            this.target=target;
            this.blade=blade;
            level=actor.level();
            tick=level.getGameTime();
            bounds=target.getBoundingBox();
            var foot=actor.position();
            var contact=blade.touch(foot,observe(target),bounds);
            var distance=stop(stride,contact);
            if(contact!=null && !open(level,actor,foot.add(distance).add(0,actor.getBbHeight()*.6,0),contact)){
                contact=null;
                distance=stride;
                closed=true;
            }
            hit=contact;
            step=distance;
            root=foot.add(step);
        }

        static Vec3 stop(Vec3 stride,BladeSweep.@Nullable Touch contact){
            return contact==null?stride:stride.scale(Math.clamp(contact.t(),0,1));
        }

        static boolean unchanged(Vec3 end,Vec3 moved,AABB measured,AABB now){
            return end.distanceToSqr(moved)<1.e-10 && measured.equals(now);
        }

        boolean stopped(){return hit!=null;}

        boolean arrived(LivingEntity owner,LivingEntity other){
            return !closed && actor==owner && target==other && actor!=target
                && level==actor.level() && level==target.level() && tick==level.getGameTime()
                && actor.isAlive() && target.isAlive()
                && unchanged(root,actor.position(),bounds,target.getBoundingBox());
        }

        BladeSweep.@Nullable Touch admit(LivingEntity owner,LivingEntity other){
            boolean current=arrived(owner,other);
            closed=true;
            if(!current || hit==null || !actor.hasLineOfSight(target)
                    || !open(level,actor,actor.position().add(0,actor.getBbHeight()*.6,0),hit))return null;
            return remember(actor,target,hit);
        }
    }
}
