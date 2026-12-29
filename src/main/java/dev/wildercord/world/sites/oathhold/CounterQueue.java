package dev.wildercord.world.sites.oathhold;

import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/**
 * A person takes a place in line within three blocks of a kitchen or
 * pump. Their claim lives on the walker, so it cannot outlive a removal,
 * chunk unload or restart. A reserved place never grants the service.
 */
final class CounterQueue {
    enum Step { WALK, YIELD, LEAVE }
    private static final int PULSE=8, WAIT=266, SERVE=144;
    private @Nullable BlockPos stop;
    private long first,last,admitted=-1,inspect;
    private int owner;
    private boolean waiting;
    private @Nullable Vec3 side;

    static int portion(CityHours.Task meal){
        return switch(meal){
            case BREAKFAST->1;
            case DINNER->2;
            case SUPPER->4;
            default->0;
        };
    }
    static CityHours.Task next(CityHours.Task task,int meals,boolean washed){
        if(task==CityHours.Task.WASH && washed)task=CityHours.Task.BREAKFAST;
        return (meals&portion(task))==0?task:CityHours.Task.RECOVER;
    }

    // Count mapped approaches once, independent of worlds or players.
    // Only the potential for another arrival affects the timetable.
    private static final class Demand {
        private static final Int2ByteOpenHashMap spots=new Int2ByteOpenHashMap(24000);
        static {
            for(var h:CivicRoads.all())if(!h.lease()){
                add(h.wash.end());
                if(h.wash.end()!=h.dinner.end())add(h.dinner.end());
            }
        }
        private static void add(int mark){
            if(spots.get(mark)<3)spots.addTo(mark,(byte)1);
        }
    }
    static int allowance(CivicRoads.Walk route,boolean meal){
        return max(0,Demand.spots.get(route.end())-1)*(meal?126:82);
    }

    boolean waiting(){return waiting;}
    boolean serving(){return admitted>=0;}
    void clear(){
        stop=null;waiting=false;admitted=-1;side=null;
    }
    void arrive(BlockPos site,long now,int id){
        clear();
        stop=site;owner=id;first=last=inspect=now;
    }
    void grant(long now){
        if(!serving())admitted=now;
        side=null;waiting=false;
    }
    boolean live(BlockPos site,long now){
        return site.equals(stop) && now>=last && now-last<=PULSE && !expired(now);
    }
    boolean expired(long now){return serving()?now-admitted>=SERVE:now-first>=WAIT;}
    boolean earlier(CounterQueue other){
        if(serving()!=other.serving())return serving();
        return first<other.first || first==other.first && owner<other.owner;
    }
    private boolean blocked(AfterWork day,BlockPos site,long now){
        var actor=day.actor;
        var level=actor.level();
        var here=Vec3.atBottomCenterOf(site);
        var nearby=new AABB(site).inflate(4.5,1,4.5);
        for(var person:level.getEntitiesOfClass(LivingEntity.class,nearby,
                a->a!=actor && a.isAlive() && !a.isSpectator())){
            var delta=person.position().subtract(here);
            if(abs(delta.y)>.73)continue;
            // A customer may have stopped to talk. Even if their
            // reservation is gone, keep clear until they step away.
            double clearance=.5*(actor.getBbWidth()+person.getBbWidth())+.12;
            if(delta.horizontalDistanceSqr()<clearance*clearance)return true;
            if(person instanceof OathholdCitizen resident && resident.freeForWork() && resident.hurtTime==0){
                var other=resident.day().queue;
                if(other.live(site,now) && other.earlier(this))return true;
            }
        }
        return false;
    }

    private static boolean safe(OathholdCitizen person,Vec3 to){
        var level=person.level();
        var cell=BlockPos.containing(to);
        if(!level.hasChunkAt(cell) || !level.getBlockState(cell).isAir()
                || !level.getBlockState(cell.above()).isAir())return false;
        var floor=cell.below();
        var block=level.getBlockState(floor);
        if(!block.isCollisionShapeFullBlock(level,floor) || !block.getFluidState().isEmpty() ||
                block.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK))return false;
        var passage=person.getBoundingBox().expandTowards(to.subtract(person.position()));
        return level.noCollision(person,passage) && level.getEntitiesOfClass(LivingEntity.class,passage,
            a->a!=person && a.isAlive() && !a.isSpectator()).isEmpty();
    }
    private static @Nullable Vec3 verge(OathholdCitizen actor,BlockPos site){
        var at=actor.blockPosition();
        if(!actor.onGround() || abs(actor.getY()-at.getY())>.08 || at.getY()!=site.getY())return null;
        int dx=site.getX()-at.getX(),dz=site.getZ()-at.getZ();
        if(dx==0 && dz==0)return null;
        int x=abs(dx)<abs(dz)?1:0;
        int sign=(actor.getId()&1)==0?1:-1;
        for(int i=0;i<2;i++,sign=-sign){
            var p=at.offset(sign*x,0,sign*(1-x));
            if(p.distSqr(site)<1.5)continue;
            var to=Vec3.atBottomCenterOf(p);
            if(to.distanceToSqr(actor.position())<=2.31 && safe(actor,to))return to;
        }
        return null;
    }
    private void waitBeside(AfterWork day,BlockPos site,double pace){
        var actor=day.actor;
        actor.getNavigation().stop();
        actor.setXxa(0);actor.setZza(0);
        day.feet.look(site.getX()+.5-actor.getX(),site.getZ()+.5-actor.getZ(),.23F);
        if(side==null || !actor.onGround())return;
        var by=side.subtract(actor.position());
        double gap=by.horizontalDistance();
        if(gap<.09)return;
        if(gap>1.54 || abs(by.y)>.08 || !safe(actor,side)){side=null;return;}
        double scale=min(gap,pace*.78)/gap;
        actor.move(MoverType.SELF,new Vec3(by.x*scale,0,by.z*scale));
    }

    Step step(AfterWork day,BlockPos site,long now,double pace,int serviceAge){
        var actor=day.actor;
        double x=actor.getX()-site.getX()-.5,z=actor.getZ()-site.getZ()-.5;
        if(x*x+z*z>18 || abs(actor.getY()-site.getY())>.73 || !actor.level().hasChunkAt(site)){
            clear();return Step.WALK;
        }
        if(!site.equals(stop) || now<last || now-last>PULSE){
            if(x*x+z*z>8.41){clear();return Step.WALK;}
            arrive(site,now,actor.getId());
        }
        if(expired(now)){clear();return Step.LEAVE;}
        last=now;
        // Recheck actual occupants immediately before the purchase,
        // the rinse and the bite, even between the ordinary samples.
        if(now>=inspect || serviceAge==17 || serviceAge==41 || serviceAge==85){
            if(blocked(day,site,now)){
                if(!waiting)side=verge(actor,site);
                waiting=true;
            }else{
                if(waiting)day.feet.loseWay();
                grant(now);
            }
            inspect=now+(waiting?4:11);
        }
        if(!waiting)return Step.WALK;
        waitBeside(day,site,pace);
        return Step.YIELD;
    }
}
