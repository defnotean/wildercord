package dev.wildercord.folk;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** A short response to a blow or a witnessed loss. No target acquisition,
 * immunity, attack or navigation through an unseen player's position. */
public final class HoldGround extends Goal {
    public enum Response { STAND, BACK_AWAY, REGROUP, CUT_ACROSS, GUARD }
    private final Mob self;
    private final Kindred kind;
    private long reconsider,until;
    private Vec3 toward;
    private LivingEntity threat;
    private Response answer=Response.STAND;
    HoldGround(Mob m,Kindred family){
        self=m;kind=family;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    static Response decide(Kindred kind,int courage,int loyalty,int wit,int caution,int fear,int temper,
                           double remaining,boolean sawLoss,boolean ally){
        if(!kind.hunts())return Response.STAND;
        if(sawLoss && ally && loyalty>max(42,caution) && remaining>.37)return Response.GUARD;
        if((sawLoss || remaining<.47) && courage+temper/3 < caution+fear+18)
            return ally && (kind==Kindred.PACK || loyalty>52)?Response.REGROUP:Response.BACK_AWAY;
        if(remaining>.38 && wit+courage/2>71 && (kind==Kindred.HUNTER || kind==Kindred.PACK || sawLoss))
            return Response.CUT_ACROSS;
        return Response.STAND;
    }
    private static int max(int a,int b){return Math.max(a,b);}
    public static Response current(Mob m){
        for(var g:m.getGoalSelector().getAvailableGoals())if(g.isRunning() && g.getGoal() instanceof HoldGround h)return h.answer;
        return Response.STAND;
    }
    private boolean available(){
        return self.isAlive() && !self.isNoAi() && !self.isRemoved() && !self.isSleeping()
            && !self.isPassenger() && !self.isVehicle() && !self.isLeashed() && !self.isOnFire() &&
            !self.isUsingItem() && self.hurtTime==0 && !self.isInLava() && !(self instanceof Creeper c && c.getSwellDir()>0);
    }
    private int value(Temperament.Trait t){return Life.trait(self,t);}
    @Override public boolean canUse(){
        if(!(self.level() instanceof ServerLevel l))return false;
        long now=l.getGameTime();
        if(now<reconsider)return false;
        reconsider=now+19+Math.floorMod(self.getId(),19);
        if(!available() || !(self instanceof PathfinderMob) || !self.onGround() && !self.isInWater())return false;
        var target=self.getTarget();
        if(target==null || target.isInvisible() || !target.isAlive() || target.isSpectator()
                || self.distanceToSqr(target)>13*13 || !self.hasLineOfSight(target))return false;
        var book=Life.history(self);
        if(book.memories().isEmpty())return false;
        var id=Life.identity(target);
        var death=book.last(id,FRIGHT);
        var hit=book.last(id,HARM);
        boolean loss=death!=null && death.subject().equals("saw_it") && now>=death.when() && now-death.when()<=131;
        if(!loss && (hit==null || now<hit.when() || now-hit.when()>99))return false;
        var companion=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(8,3,8),e->e!=self
            && e.getType()==self.getType() && e.isAlive() && !e.isNoAi() && e.getTarget()==target
            && e.distanceToSqr(self)<64 && self.hasLineOfSight(e)).stream()
            .min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
        var tie=Life.toward(self,id);
        answer=decide(kind,value(COURAGE),value(LOYALTY),value(INTELLIGENCE),value(CAUTION),
            tie.fear(),value(TEMPER),self.getHealth()/self.getMaxHealth(),loss,companion!=null);
        reconsider=now+204+value(PATIENCE);
        var diff=target.position().subtract(self.position()).multiply(1,0,1).normalize();
        int s=(Temperament.seed(Life.identity(self))&1)==0?-1:1;
        var side=new Vec3(-s*diff.z,0,s*diff.x);
        Vec3 point=switch(answer){
            case CUT_ACROSS->self.position().add(diff.scale(1.35)).add(side.scale(2.77));
            case REGROUP->companion.position().add(side.scale(1.6)).subtract(diff.scale(1.2));
            case GUARD->companion.position().lerp(target.position(),.22).add(side.scale(.82));
            case BACK_AWAY->self.isInWater()?self.position().subtract(diff.scale(3.6)):Pasture.away(self,target.position());
            default->null;
        };
        if(point==null || self.distanceToSqr(point)<1.32 || self.distanceToSqr(point)>72)return false;
        var foot=net.minecraft.core.BlockPos.containing(point);
        if(self.isInWater()?!Pasture.water(l,foot):!Pasture.dry(l,foot,self))return false;
        if(answer==Response.BACK_AWAY && point.distanceToSqr(target.position())<self.distanceToSqr(target))return false;
        threat=target;toward=point;
        return true;
    }
    @Override public void start(){
        until=self.level().getGameTime()+(answer==Response.CUT_ACROSS?13:23);
        if(!self.getNavigation().moveTo(toward.x,toward.y,toward.z,1.11))until=0;
    }
    @Override public boolean canContinueToUse(){
        return available() && self.getTarget()==threat && threat.isAlive() && self.level().getGameTime()<until
            && !self.getNavigation().isDone() && self.distanceToSqr(toward)>.53;
    }
    @Override public void tick(){
        if(self.hasLineOfSight(threat))self.getLookControl().setLookAt(threat,24,19);
    }
    @Override public void stop(){
        self.getNavigation().stop();toward=null;threat=null;
        answer=Response.STAND;
    }
}
