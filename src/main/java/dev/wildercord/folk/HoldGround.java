package dev.wildercord.folk;

import dev.wildercord.monster.WildMonster;
import dev.wildercord.trials.CalderaCinderhound;
import java.util.Comparator;
import java.util.UUID;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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
    private Vec3 toward,origin;
    private LivingEntity threat;
    private Mob partner;
    private long observed;
    private UUID familiar=LifeHistory.NONE;
    private boolean learning;
    private Response answer=Response.STAND;
    HoldGround(Mob m,Kindred family){
        self=m;kind=family;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    /** A Cinderhound's plain melee has priority two. The selector
     * cannot interrupt a goal of equal priority. Only that exact
     * registration may yield early. Keep every other priority intact. */
    static int priority(Mob m){
        if(!(m instanceof CalderaCinderhound))return 2;
        int count=0;
        for(var entry:m.getGoalSelector().getAvailableGoals()){
            if(entry.getPriority()!=2)continue;
            if(entry.getGoal().getClass()!=MeleeAttackGoal.class)return 2;
            count++;
        }
        return count==1?1:2;
    }
    private boolean occupied(){
        if(self instanceof dev.wildercord.monster.CofferMimic mimic && mimic.tamed())return true;
        if(self instanceof WildMonster wild && (wild.giant() || wild.state(WildMonster.WINDUP|WildMonster.ACTING
                |WildMonster.STUNNED|WildMonster.GUARD|WildMonster.VEILED|WildMonster.ALT)))return true;
        if(self instanceof CalderaCinderhound)for(var entry:self.getGoalSelector().getAvailableGoals()){
            if(entry.getGoal()!=this && entry.getPriority()<=2 && entry.isRunning()
                    && entry.getGoal().getClass()!=MeleeAttackGoal.class)return true;
        }
        return self.isSwinging();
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
            !self.isUsingItem() && self.hurtTime==0 && !self.isInLava() &&
            !(self instanceof Creeper c && c.getSwellDir()>0) && !occupied();
    }
    private boolean visible(LivingEntity target){
        return target!=null && !target.isRemoved() && !target.isInvisible() && target.isAlive()
            && !target.isSpectator() && target.level()==self.level() && self.canAttack(target)
            && self.distanceToSqr(target)<=13*13 && self.hasLineOfSight(target);
    }
    private int value(Temperament.Trait t){return Life.trait(self,t);}
    @Override public boolean canUse(){
        if(!(self.level() instanceof ServerLevel l))return false;
        long now=l.getGameTime();
        if(now<reconsider)return false;
        reconsider=now+19+Math.floorMod(self.getId(),19);
        if(!available() || !(self instanceof PathfinderMob) || !self.onGround() && !self.isInWater())return false;
        var target=self.getTarget();
        if(!visible(target))return false;
        var book=Life.history(self);
        if(book.memories().isEmpty())return false;
        var id=Life.identity(target);
        boolean returning=!id.equals(familiar) || now-observed>450;
        familiar=id;observed=now;
        var danger=Recall.danger(book,id,now,returning);
        if(!danger.immediate() && !danger.learned())return false;
        var companion=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(8,3,8),e->e!=self
            && e.getType()==self.getType() && e.isAlive() && !e.isNoAi() && e.getTarget()==target
            && !e.isInvisible() && !e.isRemoved() && !e.isPassenger() && !e.isLeashed()
            && e.distanceToSqr(self)<64 && self.hasLineOfSight(e)).stream()
            .min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
        var tie=Life.toward(self,id);
        double health=self.getHealth()/self.getMaxHealth();
        learning=danger.learned();
        answer=learning?danger.returnTo(kind,value(COURAGE),value(LOYALTY),value(INTELLIGENCE),
                value(CAUTION),tie.fear(),health,companion!=null)
            :decide(kind,value(COURAGE),value(LOYALTY),value(INTELLIGENCE),value(CAUTION),
                tie.fear(),value(TEMPER),health,danger.sawLoss(),companion!=null);
        reconsider=now+204+value(PATIENCE);
        if(answer==Response.STAND || answer==Response.CUT_ACROSS && self.isWithinMeleeAttackRange(target))return false;
        var diff=target.position().subtract(self.position()).multiply(1,0,1).normalize();
        int s=(Temperament.seed(Life.identity(self))&1)==0?-1:1;
        var side=new Vec3(-s*diff.z,0,s*diff.x);
        Vec3 point=switch(answer){
            case CUT_ACROSS->self.position().add(diff.scale(learning && danger.arrow()?.52:1.35))
                    .add(side.scale(learning && danger.arrow()?3.61:2.77));
            case REGROUP->companion.position().add(side.scale(1.6)).subtract(diff.scale(1.2));
            case GUARD->companion.position().lerp(target.position(),.22).add(side.scale(.82));
            case BACK_AWAY->self.isInWater()?self.position().subtract(diff.scale(3.6)):Pasture.away(self,target.position());
            default->null;
        };
        if(point==null || self.distanceToSqr(point)<1.32 || self.distanceToSqr(point)>72)return false;
        var foot=net.minecraft.core.BlockPos.containing(point);
        if(self.isInWater()?!Pasture.water(l,foot):!Pasture.dry(l,foot,self))return false;
        if(answer==Response.BACK_AWAY && point.distanceToSqr(target.position())<self.distanceToSqr(target))return false;
        partner=answer==Response.REGROUP || answer==Response.GUARD?companion:null;
        threat=target;toward=point;
        return true;
    }
    @Override public void start(){
        origin=self.position();
        until=self.level().getGameTime()+(answer==Response.CUT_ACROSS?13:23);
        if(!self.getNavigation().moveTo(toward.x,toward.y,toward.z,1.11))until=0;
    }
    @Override public boolean canContinueToUse(){
        return available() && self.getTarget()==threat && visible(threat) && self.level().getGameTime()<until
            && (partner==null || partner.isAlive() && partner.getTarget()==threat && self.hasLineOfSight(partner))
            && !self.getNavigation().isDone() && self.distanceToSqr(toward)>.53;
    }
    @Override public void tick(){
        if(!visible(threat))return;
        self.getLookControl().setLookAt(threat,24,19);
        if(learning && self.distanceToSqr(origin)>=1 && self.distanceToSqr(toward)<origin.distanceToSqr(toward)){
            Life.remember(self,threat,MET,"recognized_threat");
            learning=false;
        }
    }
    @Override public void stop(){
        self.getNavigation().stop();toward=null;threat=null;partner=null;origin=null;learning=false;
        answer=Response.STAND;
    }
}
