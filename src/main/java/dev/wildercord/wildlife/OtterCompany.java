package dev.wildercord.wildlife;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.SHARED;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.wildlife.OtterRules.*;

/** One temporary meeting shared by two loaded, consenting animals. */
final class OtterCompany {
    private final BrookOtter a,b;
    private final OtterGrip grip;
    private final long began;
    private final int ticks;
    private long contact=-1;
    private boolean learned;

    private OtterCompany(BrookOtter a,BrookOtter b,boolean familiar,long now){
        this.a=a;this.b=b;
        grip=OtterGrip.between(a.position(),b.position(),a.getYRot());
        ticks=OtterBank.linger(Life.trait(a,PATIENCE),Life.trait(b,PATIENCE),familiar);
        began=now;
    }
    static void meet(ServerLevel level,BrookOtter otter){
        long now=level.getGameTime();
        if(!otter.available(now))return;
        var nearby=level.getEntitiesOfClass(BrookOtter.class,otter.getBoundingBox().inflate(HOLD_RANGE,1,HOLD_RANGE),
                o->o!=otter && o.available(now) && OtterRules.holds(otter.pose(),o.pose(),o.isBaby(),otter.distanceTo(o)));
        BrookOtter chosen=null;
        boolean known=false;
        double best=Double.POSITIVE_INFINITY;
        for(int i=0;i<Math.min(12,nearby.size());i++){
            BrookOtter other=nearby.get(i);
            var tie=Life.toward(otter,Life.identity(other));
            var memory=Life.history(otter).last(Life.identity(other),SHARED);
            boolean familiar=memory!=null && memory.subject().equals("otter.paws");
            boolean introduced=otter.invited()!=null && otter.invited()==other.invited();
            if(!willing(otter,tie,familiar || introduced)
                    || !willing(other,Life.toward(other,Life.identity(otter)),familiar || introduced))continue;
            boolean family=Life.history(otter).raisedBy(Life.identity(other)) || Life.history(other).raisedBy(Life.identity(otter));
            double wish=OtterBank.wish(otter.distanceTo(other),familiar,family,tie.affection(),tie.fear(),Life.trait(otter,LOYALTY));
            if(wish<best && clear(level,otter,other)){
                chosen=other;known=familiar;best=wish;
            }
        }
        if(chosen==null)return;
        var pair=new OtterCompany(otter,chosen,known,now);
        otter.join(pair,pair.grip.right());
        chosen.join(pair,!pair.grip.right());
    }
    private static boolean willing(BrookOtter who,LifeHistory.Tie tie,boolean known){
        return OtterBank.willing(Life.trait(who,SOCIABILITY),Life.trait(who,CAUTION),tie.trust(),tie.fear(),known);
    }

    /** A wall, dry strip of shore or different water surface separates
     * them even if the two centres fall within the search radius. */
    static boolean clear(ServerLevel level,BrookOtter a,BrookOtter b){
        if(a.level()!=level || b.level()!=level || a.distanceToSqr(b)>HOLD_RANGE*HOLD_RANGE
                || Math.abs(a.getY()-b.getY())>.48 || !a.hasLineOfSight(b) || !b.hasLineOfSight(a))return false;
        Vec3 start=a.position();
        int samples=Math.max(1,(int)Math.ceil(a.distanceTo(b)*2.5));
        for(int i=0;i<=samples;i++){
            var pos=start.lerp(b.position(),(double)i/samples);
            var box=a.getBoundingBox().move(pos.subtract(start));
            if(!wet(level,box.minX,pos.y,box.minZ) || !wet(level,box.minX,pos.y,box.maxZ)
                    || !wet(level,box.maxX,pos.y,box.minZ) || !wet(level,box.maxX,pos.y,box.maxZ))return false;
            if(level.getBlockCollisions(a,box).iterator().hasNext())return false;
        }
        return true;
    }
    private static boolean wet(ServerLevel level,double x,double y,double z){
        var cell=BlockPos.containing(x,y+.09,z);
        return level.hasChunkAt(cell) && level.getWorldBorder().isWithinBounds(cell)
                && level.getFluidState(cell).is(FluidTags.WATER);
    }
    boolean linked(BrookOtter self,Object other){return self==a?b==other:a==other;}
    float turn(BrookOtter mover,float now){return grip.turn(now,Life.trait(mover,PATIENCE));}
    Vec3 paddle(BrookOtter mover){
        return grip.paddle(mover.position(),(mover==a?b:a).position(),mover==a,Life.trait(mover,COURAGE));
    }
    void step(ServerLevel level,BrookOtter self){
        if(!a.participating(this) || !b.participating(this) || a.level()!=level || b.level()!=level){
            end();return;
        }
        // The initiating otter runs the clock once, even if the server
        // visits the two chunks in a different order on the next tick.
        if(self!=a)return;
        if(!clear(level,a,b)){end();return;}
        long now=level.getGameTime();
        boolean close=grip.together(a.position(),b.position(),a.getYRot(),b.getYRot(),contact>=0);
        if(contact<0){
            if(now<began || now-began>112 || a.pose()!=FLOAT || b.pose()!=FLOAT){end();return;}
            if(!close)return;
            contact=now;
            a.joined(ticks);b.joined(ticks);
            return;
        }
        long elapsed=now-contact;
        if(!close || elapsed<0 || elapsed>=ticks || a.pose()!=HOLD || b.pose()!=HOLD){end();return;}
        a.joined(ticks-(int)elapsed);
        b.joined(ticks-(int)elapsed);
        // The rendered paws take ten ticks to extend. A failed reach
        // or a disturbance before the clasp cannot earn a memory.
        if(!learned && elapsed>=22){
            learned=true;
            var visitor=a.invited();
            if(visitor==null || visitor!=b.invited())visitor=null;
            Life.remember(a,Life.identity(b),SHARED,"otter.paws",visitor,0);
            Life.remember(b,Life.identity(a),SHARED,"otter.paws",visitor,0);
            a.playSound(SoundEvents.FOX_AMBIENT,.36F,1.74F);
            if(visitor!=null){
                Life.remember(visitor,a,SHARED,"otter.paws");
                Life.remember(visitor,b,SHARED,"otter.paws");
                Life.remember(a,visitor,SHARED,"otter.bank");
                Life.remember(b,visitor,SHARED,"otter.bank");
                Aside.to(visitor,a,a.getName().getString(),"The two paws finally meet. They drift on together.",true);
            }
        }
    }
    void end(){a.release(this);b.release(this);}
}
