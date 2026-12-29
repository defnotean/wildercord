package dev.wildercord.ocean;

import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.LumiBond;
import dev.wildercord.folk.LumiBond.Gesture;
import dev.wildercord.folk.LumiBond.Rescue;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A quiet hand, a familiar mooring, or the last few bubbles from
 * a known diver. Stops all navigation the moment someone climbs on. */
final class LumiShoal extends Goal {
    private enum Aim { TASTE, AIR, COVE }
    private final LumiSeahorse steed;
    private Aim aim;
    private ServerPlayer diver;
    private BlockPos landing;
    private UUID keeper;
    private Rescue rescue;
    private long assess,mooring,call,until;
    private int repath;
    private boolean met;

    LumiShoal(LumiSeahorse steed){
        this.steed=steed;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    void reset(){
        aim=null;diver=null;landing=null;rescue=null;
        assess=mooring=call=until=0;
    }
    private boolean free(){
        return steed.isAlive() && !steed.isRemoved() && !steed.isNoAi() && steed.isInWater()
                && !steed.isVehicle() && !steed.isPassenger() && !steed.isLeashed()
                && !steed.isInLove() && steed.getTarget()==null && !steed.restingAfterHurt();
    }
    private boolean alive(ServerLevel level,ServerPlayer p){
        return p!=null && p.level()==level && p.isAlive() && !p.isRemoved() && !p.isSpectator()
                && level.getPlayerByUUID(p.getUUID())==p;
    }
    private boolean close(ServerLevel level,ServerPlayer p){
        return alive(level,p) && !p.isInvisible() && !p.isPassenger() && p.isInWater()
                && steed.distanceToSqr(p)<=144 && steed.hasLineOfSight(p);
    }
    private boolean canTaste(ServerLevel level,ServerPlayer p){
        if(!close(level,p) || !(LumiSeahorse.seaFood(p.getMainHandItem())
                || LumiSeahorse.seaFood(p.getOffhandItem())))return false;
        if(steed.isTamed())return steed.keeper(p);
        return steed.offer().allows(p.getUUID(),level.getGameTime())
                && (!p.isSprinting() || Life.trait(steed,CAUTION)<50);
    }
    private boolean breathless(ServerLevel level,ServerPlayer p){
        return steed.isSaddled() && close(level,p) && !p.isCreative() && p.isEyeInFluid(FluidTags.WATER)
                && !p.hasEffect(MobEffects.WATER_BREATHING) && !p.hasEffect(MobEffects.CONDUIT_POWER)
                && p.getAirSupply()<=LumiBond.response(steed,p) && LumiBond.knows(steed,p);
    }
    private ServerPlayer known(ServerLevel level){
        var ref=steed.getOwnerReference();
        return steed.isTamed() && ref!=null && level.getPlayerByUUID(ref.getUUID()) instanceof ServerPlayer p?p:null;
    }
    private boolean clear(ServerLevel level,BlockPos at){
        if(!level.isInWorldBounds(at) || !level.hasChunkAt(at) || !level.getWorldBorder().isWithinBounds(at)
                || !level.getFluidState(at).is(FluidTags.WATER) || !level.getFluidState(at.above()).is(FluidTags.WATER))
            return false;
        var body=steed.getBoundingBox().move(Vec3.atBottomCenterOf(at).subtract(steed.position())).deflate(.001);
        return level.noBlockCollision(steed,body);
    }
    private boolean cove(ServerLevel level,ServerPlayer rider,long now){
        if(!steed.isTamed() || now<mooring || rider!=null && steed.distanceToSqr(rider)<64)return false;
        var past=Everyday.ground(steed);
        var at=past.landing().orElse(null);
        if(at==null || past.rides()<1 || past.lastRide()<0 || now-past.lastRide()<120
                || !past.keeper().equals(past.rider()) || !level.dimension().equals(at.dimension())
                || Life.trait(steed,DISCIPLINE)+past.rides()*9<36)return false;
        double d=steed.distanceToSqr(Vec3.atCenterOf(at.pos()));
        if(d<9 || d>121 || !clear(level,at.pos()))return false;
        landing=at.pos();keeper=past.keeper();aim=Aim.COVE;
        return true;
    }
    @Override public boolean canUse(){
        if(!(steed.level() instanceof ServerLevel level))return false;
        long now=level.getGameTime();
        if(now<assess || !free())return false;
        assess=now+(steed.isTamed()?6:16)+Math.floorMod(steed.getId(),4);
        var rider=known(level);
        if(breathless(level,rider)){
            diver=rider;aim=Aim.AIR;
            return true;
        }
        if(steed.isTamed())diver=rider;
        else if(steed.offer().held(now)){
            var p=level.getPlayerByUUID(steed.offer().diver());
            diver=p instanceof ServerPlayer visitor?visitor:null;
        }else{
            var p=level.getNearestPlayer(steed.getX(),steed.getY(),steed.getZ(),9,
                    e->e instanceof ServerPlayer visitor && canTaste(level,visitor));
            diver=p instanceof ServerPlayer visitor?visitor:null;
        }
        if(canTaste(level,diver)){
            aim=Aim.TASTE;
            return true;
        }
        diver=null;
        return cove(level,rider,now);
    }
    @Override public boolean canContinueToUse(){
        if(!free() || aim==null || !(steed.level() instanceof ServerLevel level) || level.getGameTime()>=until)return false;
        return switch(aim){
            case TASTE -> canTaste(level,diver) && !breathless(level,diver);
            case AIR -> breathless(level,diver);
            case COVE -> steed.isTamed() && steed.getOwnerReference()!=null
                    && steed.getOwnerReference().getUUID().equals(keeper) && clear(level,landing)
                    && !breathless(level,known(level)) && !canTaste(level,known(level));
        };
    }
    @Override public void start(){
        until=steed.level().getGameTime()+(aim==Aim.AIR?148:96);
        met=false;repath=0;
        steed.getNavigation().stop();
        if(aim==Aim.COVE)mooring=steed.level().getGameTime()+1600;
    }
    @Override public void stop(){
        steed.getNavigation().stop();
        aim=null;diver=null;landing=null;keeper=null;
    }
    private void meet(ServerLevel level,long now){
        if(met)return;
        met=true;
        if(aim==Aim.AIR){
            if(rescue==null)rescue=new Rescue(diver.getUUID(),now,steed.getY(),diver.getAirSupply(),false);
            if(now>=call){
                steed.display(Gesture.WAIT_FOR_RIDER);
                steed.playSound(SoundEvents.DOLPHIN_PLAY,.6F,1.5F);
                level.sendParticles(diver,ParticleTypes.GLOW,false,false,steed.getX(),steed.getEyeY(),
                        steed.getZ(),6,.2,.18,.2,.01);
                call=now+180;
            }
        }else if(aim==Aim.COVE){
            steed.display(Gesture.LANDING);
            var learned=Life.history(steed).last(keeper,LifeHistory.Event.TRAINED);
            if(learned==null || now-learned.when()>=24000)
                Life.remember(steed,keeper,LifeHistory.Event.TRAINED,"found_the_cove",null,0);
        }
    }
    @Override public void tick(){
        if(!free() || !(steed.level() instanceof ServerLevel level) || aim==null)return;
        Vec3 place=aim==Aim.COVE?Vec3.atBottomCenterOf(landing):diver.position();
        boolean favorite=diver!=null && (diver.getMainHandItem().is(steed.favorite()) || diver.getOffhandItem().is(steed.favorite()));
        double near=aim==Aim.COVE?1.1:aim==Aim.AIR?1.9:favorite?1.45:2.1;
        if(diver!=null)steed.getLookControl().setLookAt(diver,26,20);
        var nav=steed.getNavigation();
        if(steed.distanceToSqr(place)<=near*near){
            nav.stop();meet(level,level.getGameTime());return;
        }
        if(--repath>0)return;
        repath=adjustedTickDelay(12);
        BlockPos goal=BlockPos.containing(place);
        if(!clear(level,goal)){nav.stop();return;}
        var path=nav.createPath(goal,1);
        if(path==null || path.isDone()){nav.stop();return;}
        for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++)
            if(!clear(level,path.getNodePos(i))){nav.stop();return;}
        double pace=aim==Aim.AIR?1.24:aim==Aim.COVE?.77:favorite?1.02:.82;
        nav.moveTo(path,pace+Life.trait(steed,CURIOSITY)*.001);
    }

    /** Called by the successful interaction, never by a forced ride. */
    void boarded(ServerPlayer p){
        if(rescue!=null && steed.keeper(p) && rescue.current(p.getUUID(),p.level().getGameTime())
                && steed.getControllingPassenger()==p && p.isEyeInFluid(FluidTags.WATER))
            rescue=rescue.accepted(steed.getY());
    }

    /** Only credit a voluntarily mounted, still-submerged pair that
     * actually climbs to breathable air. Never apply a buff or steer. */
    void observe(ServerLevel level){
        if(rescue==null)return;
        var rider=known(level);
        if(steed.isNoAi() || !steed.isAlive() || !alive(level,rider) || !rescue.current(rider.getUUID(),level.getGameTime())
                || !steed.isSaddled() || rider.isCreative() || rider.hasEffect(MobEffects.WATER_BREATHING)
                || rider.hasEffect(MobEffects.CONDUIT_POWER) || steed.restingAfterHurt()){
            rescue=null;return;
        }
        boolean under=rider.isEyeInFluid(FluidTags.WATER);
        boolean aboard=steed.getControllingPassenger()==rider;
        if(!rescue.aboard()){
            if(!under || steed.distanceToSqr(rider)>25 || rider.isPassenger())rescue=null;
            return;
        }
        if(!aboard){rescue=null;return;}
        if(rescue.surfaced(steed.getY(),rider.getAirSupply(),under)){
            LumiBond.breathe(steed,rider);
            steed.display(Gesture.AIR);
            rescue=null;
        }
    }
}
