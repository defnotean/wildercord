package dev.wildercord.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/** A committed leap. Check the actor's full body along the same chords it
 * travels every server tick. Recheck the next chord just before movement,
 * so a closing door or a block placed during the tell can still stop it. */
public record LeapArc(Vec3 from, Vec3 to, double lift, int ticks) {
    public LeapArc {
        if(!Double.isFinite(from.distanceToSqr(to)+lift) || from.distanceToSqr(to)>48*48
                || lift<0 || lift>16 || ticks<1 || ticks>100)
            throw new IllegalArgumentException("Leap outside encounter bounds");
    }

    public Vec3 at(int tick) {
        if(tick<=0)return from;
        if(tick>=ticks)return to;
        double f=tick/(double)ticks;
        return from.lerp(to,f).add(0,Math.sin(f*Math.PI)*lift,0);
    }

    public boolean clear(ServerLevel level,Entity actor) {
        AABB local=actor.getBoundingBox().move(actor.position().scale(-1)).deflate(1.0e-5);
        for(int i=1;i<=ticks;i++)
            if(!free(local,at(i-1),at(i),box->passable(level,actor,box)))return false;
        return true;
    }

    private static boolean passable(ServerLevel level,Entity actor,AABB box) {
        return level.getWorldBorder().isWithinBounds(box)
            && !level.getBlockCollisions(actor,box).iterator().hasNext();
    }

    public boolean advance(ServerLevel level,Entity actor,int next) {
        var pos=at(next);
        var local=actor.getBoundingBox().move(actor.position().scale(-1)).deflate(1.0e-5);
        if(!free(local,actor.position(),pos,box->passable(level,actor,box))){
            // A piston or scripted gate can close inside the leading
            // edge. Give back only the occupied end of the last step.
            Vec3 clear=retreat(local,actor.position(),at(next-2),box->passable(level,actor,box));
            actor.setPos(clear.x,clear.y,clear.z);
            actor.setDeltaMovement(Vec3.ZERO);
            return false;
        }
        actor.setPos(pos.x,pos.y,pos.z);
        actor.setDeltaMovement(Vec3.ZERO);
        return true;
    }

    static Vec3 retreat(AABB local,Vec3 current,Vec3 previous,Predicate<AABB> free) {
        if(free.test(local.move(current)))return current;
        int steps=(int)Math.ceil(current.distanceTo(previous)*16);
        for(int i=1;i<=steps;i++){
            Vec3 back=current.lerp(previous,i/(double)steps);
            if(free.test(local.move(back)))return back;
        }
        return current;
    }

    static boolean free(AABB local,Vec3 a,Vec3 b,Predicate<AABB> free) {
        int count=Math.max(1,(int)Math.ceil(a.distanceTo(b)*4));
        AABB prev=local.move(a);
        for(int i=1;i<=count;i++){
            AABB next=local.move(a.lerp(b,i/(double)count));
            if(!free.test(prev.minmax(next)))return false;
            prev=next;
        }
        return true;
    }
}
