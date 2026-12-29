package dev.wildercord.combat;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/**
 * A single cast. The owner continues to decide who is eligible, damage
 * type, interrupt rules and cooldown. The same field is shown and tested.
 * All displacements pass through Minecraft collision. Never snap to the
 * endpoint of a rush when a wall or the arena boundary cuts it short.
 */
public final class EncounterExchange {
    public record Contact(int index,StrikeCue cue,EncounterPattern.Beat beat) {
        public boolean hits(LivingEntity target) { return cue.hits(target); }
        public float damage(float base) { return (float)(base*beat.share()); }

        /** Called only after damage was accepted. */
        public void impact(Mob boss, LivingEntity target) {
            if(!target.isAlive() || target.isSpectator()) return;
            Vec3 away=target.position().subtract(boss.position()).multiply(1,0,1).normalize();
            Vec3 right=new Vec3(-cue.forward().z,0,cue.forward().x);
            Vec3 force=switch(beat.impulse()) {
                case DRAW -> away.scale(-.62).add(0,.07,0);
                case REPEL -> away.scale(.71).add(0,.2,0);
                case LEFT -> right.scale(-.54).add(0,.11,0);
                case RIGHT -> right.scale(.54).add(0,.11,0);
                case LAUNCH -> away.scale(.21).add(0,.5,0);
                case DROP -> new Vec3(0,-.59,0);
                case NONE -> Vec3.ZERO;
            };
            if(force.lengthSqr()==0) return;
            target.push(force.x,force.y,force.z);
            target.needsSync=true;
            if(target instanceof ServerPlayer p)
                p.connection.send(new ClientboundSetEntityMotionPacket(p));
        }
    }

    private final EncounterPattern pattern;
    private final Vec3 start, mark, center, forward;
    private final int color;
    private final double radius, altitude;
    private StrikeCue cue;
    private Vec3 step;
    private int index;

    public EncounterExchange(EncounterPattern pattern,ServerLevel level,Mob owner,LivingEntity target,
                             Vec3 center,double radius,int color) {
        this(pattern,level,owner,target,center,radius,color,bearing(owner,target));
    }

    public EncounterExchange(EncounterPattern pattern,ServerLevel level,Mob owner,LivingEntity target,
                             Vec3 center,double radius,int color,Vec3 initialDirection) {
        this(pattern,level,owner,target,center,radius,color,initialDirection,Double.NaN);
    }

    /** Hovering casters write the pattern on the floor, or on the
     * surface of the flood. Airborne body height is independent of it. */
    public static EncounterExchange grounded(EncounterPattern pattern,ServerLevel level,Mob owner,
                                              LivingEntity target,Vec3 center,double radius,int color,double height) {
        if(!Double.isFinite(height)) throw new IllegalArgumentException("height");
        return new EncounterExchange(pattern,level,owner,target,center,radius,color,bearing(owner,target),height);
    }

    private Vec3 project(Vec3 p) {
        return Double.isNaN(altitude)?p:new Vec3(p.x,altitude,p.z);
    }

    private EncounterExchange(EncounterPattern pattern,ServerLevel level,Mob owner,LivingEntity target,
                              Vec3 center,double radius,int color,Vec3 initialDirection,double height) {
        this.pattern=pattern;
        altitude=height;
        start=project(owner.position());
        mark=new Vec3(target.getX(),start.y,target.getZ());
        this.center=center;
        this.radius=radius;
        this.color=color;
        forward=initialDirection.multiply(1,0,1).normalize();
        warn(level,owner,target);
    }

    public EncounterPattern pattern() { return pattern; }

    /** Immutable geometry of the most recently drawn warning. After advance,
     * a released beat retains its own snapshot on Contact. */
    public StrikeCue warningCue() { return cue; }

    private static Vec3 bearing(Mob owner,LivingEntity target) {
        var v=target.position().subtract(owner.position()).multiply(1,0,1);
        if(v.lengthSqr()>.0001) return v.normalize();
        double yaw=Math.toRadians(owner.getYRot());
        return new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
    }

    private Omen material(Mob owner) {
        var skin=pattern.beats().get(index).omen();
        return skin!=null?skin:Omen.of(owner,pattern.clip());
    }

    private void warn(ServerLevel level,Mob owner,LivingEntity target) {
        var beat=pattern.beats().get(index);
        // A lost target cannot move the next hazard or crash a chained cast.
        boolean track=target!=null && target.isAlive() && target.level()==level;
        Vec3 aim=track && beat.anchor()==EncounterPattern.Anchor.RETARGET?bearing(owner,target):forward;
        var origin=switch(beat.anchor()) {
            case START -> start;
            case MARK -> mark;
            case ARENA -> project(center);
            case FOOT -> project(owner.position());
            case RETARGET -> track?project(new Vec3(target.getX(),owner.getY(),target.getZ())):mark;
        };
        cue=new StrikeCue(origin,aim,beat.field());
        step=cue.point(beat.stepAcross(),beat.stepAlong(),0).subtract(origin);
        cue.show(level,material(owner),color,beat.warning()+1,false);
    }

    /** Missing the server tick cancels the contact. Loading a chunk or
     * returning to an abandoned arena cannot replay old damage. */
    public @org.jspecify.annotations.Nullable Contact advance(ServerLevel level,Mob owner,LivingEntity target,long elapsed) {
        if(index>=pattern.beats().size()) return null;
        var beat=pattern.beats().get(index);
        long until=pattern.contact(index)-elapsed;
        if(until<0) {
            index=pattern.beats().size();
            return null;
        }
        if(step.lengthSqr()>.0001) {
            double t=1-(double)until/beat.warning();
            double displacement=curve(t)-curve(t-1.0/beat.warning());
            var by=step.scale(displacement);
            var delta=owner.position().add(by).subtract(center);
            if(delta.horizontalDistanceSqr()<=radius*radius &&
                    level.hasChunkAt(owner.blockPosition().offset((int)Math.signum(by.x),0,(int)Math.signum(by.z))))
                owner.move(MoverType.SELF,by);
        }
        if(until>0) return null;
        var hit=new Contact(index,cue,beat);
        cue.show(level,material(owner),color,7,true);
        if(++index<pattern.beats().size()) warn(level,owner,target);
        return hit;
    }

    private static double curve(double t) {
        double x=Math.clamp((t-.21)/.79,0,1);
        return x*x*(3-2*x);
    }
}
