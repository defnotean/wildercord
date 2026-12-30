package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.pet.CinnamonDog;
import dev.wildercord.pet.RuskHound;
import dev.wildercord.pet.GreetingNose;
import java.util.EnumSet;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.Temperament.Trait.*;

/** An invitation from an actual person. The keeper grants one short meeting.
 * It is never restored as a standing order on load, conversion or resummon. */
public final class OfferedHand {
    private static final class Data {
        static final AttachmentType<OfferedHand> VISIT=AttachmentRegistry.create(
            Wildercord.id("offered_hand"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    private final UUID host,keeper,body,friend;
    private long start;
    private boolean approach,listening;
    private final int pause;
    private Vec3 palm;
    private long seen,checked;
    private int looked,near;
    private boolean interest,finished,held;
    private OfferedHand(Mob dog,LivingEntity person,ServerPlayer player,Vec3 where,boolean forward,long now){
        host=person.getUUID();keeper=player.getUUID();body=dog.getUUID();friend=Life.identity(dog);
        start=seen=now;checked=now-1;palm=where;approach=forward;
        pause=6+Life.trait(dog,CAUTION)/6;
    }
    public static boolean companion(Mob dog,ServerPlayer owner){
        if(dog.level()!=owner.level() || !owner.isAlive() || owner.isSpectator() || owner.isRemoved()
                || !dog.isAlive() || dog.isRemoved() || Life.temporary(dog))return false;
        if(dog instanceof RuskHound r)return r.belongsTo(owner);
        return (dog instanceof Wolf || dog instanceof CinnamonDog)
            && dog instanceof TamableAnimal pet && pet.isTame() && pet.getOwner()==owner;
    }
    public static boolean ready(Mob dog,ServerPlayer owner){
        if(!companion(dog,owner) || AnimalDay.busy(dog) || !dog.isEffectiveAi()
                || dog.isInWater() || dog.isInvisible() || dog.isLeashed()
                || dog.distanceToSqr(owner)>49 || dog instanceof TamableAnimal pet && pet.isInSittingPose()
                || dog instanceof RuskHound r && !r.canGreet() || dog instanceof Wolf w && w.isAngry())return false;
        return AnimalDay.mayGreet(dog,owner);
    }
    static boolean forward(int curiosity,int company,int caution,int trust,int fear,boolean invited){
        return invited && fear<10 && trust>=-3 && curiosity+company+Math.min(26,trust*3)>=54+caution;
    }
    /** While the keeper answers, look at the speaker. A sit, another
     * game, danger or a closed dialogue immediately takes precedence. */
    public static boolean notice(Mob dog,LivingEntity person,ServerPlayer owner){
        var old=dog.getAttached(Data.VISIT);
        if(old!=null && old.listening && old.host.equals(person.getUUID()) && old.keeper.equals(owner.getUUID())
                && dog.level() instanceof ServerLevel l && old.valid(dog,l))return true;
        var pending=invite(dog,person,owner,person.getEyePosition(),false);
        if(pending==null)return false;
        pending.listening=true;
        return true;
    }
    public static void dismiss(Mob dog,LivingEntity person,ServerPlayer owner){
        var request=dog.getAttached(Data.VISIT);
        if(request!=null && request.listening && request.host.equals(person.getUUID())
                && request.keeper.equals(owner.getUUID()))request.release(dog);
    }
    public static @Nullable OfferedHand invite(Mob dog,LivingEntity person,ServerPlayer owner,Vec3 hand,
                                               boolean open){
        if(!(dog.level() instanceof ServerLevel level) || !ready(dog,owner) || person.level()!=level
                || !person.isAlive() || !person.hasLineOfSight(dog) || !dog.hasLineOfSight(person)
                || person.distanceToSqr(dog)>36 || owner.distanceToSqr(person)>36)return null;
        var other=dog.getAttached(Data.VISIT);

        var feeling=Life.toward(dog,Life.identity(person));
        boolean go=forward(Life.trait(dog,CURIOSITY),Life.trait(dog,SOCIABILITY),
            Life.trait(dog,CAUTION),feeling.trust(),feeling.fear(),open);
        if(other!=null && other.valid(dog,level)){
            if(!other.listening || !other.host.equals(person.getUUID()) || !other.keeper.equals(owner.getUUID()))return null;
            other.listening=false;
            other.palm=hand;
            other.approach=go;
            other.looked=other.near=0;
            other.start=other.seen=level.getGameTime();
            return other;
        }
        if(other!=null)other.release(dog);
        var visit=new OfferedHand(dog,person,owner,hand,go,level.getGameTime());
        if(!(dog instanceof RuskHound) && dog.getGoalSelector().getAvailableGoals().stream()
                .noneMatch(g->g.getGoal() instanceof Greet))
            dog.getGoalSelector().addGoal(4,new Greet(dog));
        dog.setAttached(Data.VISIT,visit);
        return visit;
    }
    private boolean valid(Mob dog,ServerLevel l){
        long now=l.getGameTime();
        return !finished && now>=start && now-start<=(listening?622:133) && now>=seen && now-seen<=(listening?40:3)
            && dog.getUUID().equals(body) && Life.identity(dog).equals(friend)
            && l.getEntity(keeper) instanceof ServerPlayer player && ready(dog,player)
            && l.getEntity(host) instanceof LivingEntity person && person.isAlive() && !person.isInvisible()
            && person.distanceToSqr(player)<=49 && person.distanceToSqr(dog)<=42
            && dog.hasLineOfSight(person) && person.hasLineOfSight(dog);
    }
    public static boolean attending(Mob dog,LivingEntity person,ServerPlayer owner){
        var attention=dog.getAttached(Data.VISIT);
        if(attention==null || !attention.listening || !(dog.level() instanceof ServerLevel l)
                || !attention.host.equals(person.getUUID()) || !attention.keeper.equals(owner.getUUID())
                || !attention.valid(dog,l))return false;
        attention.seen=l.getGameTime();
        attention.palm=person.getEyePosition();
        return true;
    }
    public boolean guide(Mob dog,Vec3 hand){
        if(dog.getAttached(Data.VISIT)!=this || !(dog.level() instanceof ServerLevel l) || !valid(dog,l))return false;
        seen=l.getGameTime();palm=hand;return true;
    }
    public boolean looked(){return looked>=17;}
    public boolean touched(){return near>=3;}
    public boolean curious(){return approach;}
    public void release(Mob dog){
        finished=true;
        if(dog.getAttached(Data.VISIT)!=this)return;
        dog.removeAttached(Data.VISIT);
        if(held)dog.getNavigation().stop();
        if(interest && dog instanceof Wolf wolf)wolf.setIsInterested(false);
        interest=false;held=false;
    }
    /** A recalled rescue hound has his own controller in place of ordinary goals. */
    public static boolean greeting(RuskHound dog,ServerLevel l){
        var visit=dog.getAttached(Data.VISIT);
        if(visit==null)return false;
        if(!visit.valid(dog,l)){visit.release(dog);return false;}
        visit.step(dog,l);
        return true;
    }
    static float settle(float body,float target){
        float arc=Mth.wrapDegrees(target-body);
        return body+Math.clamp(.31F*arc,-10F,10F);
    }
    static double pace(double line,double muzzle){
        if(line<=muzzle+.034)return 0;
        // On the ground the speed set by MoveControl also scales the
        // forward input. A linear taper here left the last handspan
        // taking longer than the entire bow. Ease the stride instead.
        return Math.clamp(Math.sqrt((line-muzzle)*.95),.218,.73);
    }
    // A path ends at a block, often a stride short of the offered hand.
    // Slow down over the last steps and leave room for the dog's head.
    // At a step or obstruction give navigation the choice of route.
    private boolean across(Mob dog,Vec3 towards,double line,double muzzle){
        if(!AnimalDay.closeEnoughToStep(line*line,towards.y,dog.onGround(),true))return false;
        var forward=towards.multiply(1,0,1).normalize();
        var stride=dog.getBoundingBox().move(forward.scale(.24));
        if(!dog.level().noCollision(dog,stride)
                || !dog.level().getBlockCollisions(dog,stride.move(0,-.16,0)).iterator().hasNext())return false;
        var nose=palm.subtract(forward.scale(muzzle));
        dog.getNavigation().stop();
        dog.getMoveControl().setWantedPosition(nose.x,dog.getY(),nose.z,pace(line,muzzle));
        return true;
    }
    private void step(Mob dog,ServerLevel l){
        long now=l.getGameTime();
        if(checked>=now)return;
        checked=now;
        held=true;
        Vec3 from=dog.getEyePosition(), towards=palm.subtract(from);
        double line=towards.horizontalDistance();
        double aim=approach && !listening && now-start>=13 && line<2.76?
            GreetingNose.aim(dog,palm.y,line):palm.y;
        dog.getLookControl().setLookAt(palm.x,aim,palm.z,29,32);
        var nose=GreetingNose.point(dog);
        double muzzle=nose.subtract(from).horizontalDistance();
        // The neck can turn faster than the feet. Judge the eyes from
        // the head angle. A stopped animal can turn to make room for it.
        if(dog.onGround() && dog.getNavigation().isDone() && line>.13){
            float target=(float)Math.toDegrees(Math.atan2(-towards.x,towards.z));
            dog.setYRot(settle(dog.getYRot(),target));
            dog.setYBodyRot(settle(dog.yBodyRot,target));
        }
        var gaze=Vec3.directionFromRotation(dog.getXRot(),dog.getYHeadRot());
        if(towards.lengthSqr()<.04 || gaze.dot(towards.normalize())>.64)looked++;
        if(!touched())near=now-start>=21 && approach && nose.distanceToSqr(palm)<.0064?near+1:0;
        if(approach && !touched() && now-start>pause && line>muzzle+.034){
            if(!across(dog,towards,line,muzzle)
                    && ((now-start-pause)%12==1 || dog.getNavigation().isDone() && (now-start)%6==0))
                dog.getNavigation().moveTo(palm.x,dog.getY(),palm.z,.82);
        }else{
            dog.getNavigation().stop();
            if(dog instanceof Wolf w && !w.isInterested()){w.setIsInterested(true);interest=true;}
        }
    }
    private static final class Greet extends Goal {
        private final Mob dog;
        private @Nullable OfferedHand task;
        Greet(Mob dog){
            this.dog=dog;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public boolean canUse(){
            var hand=dog.getAttached(Data.VISIT);
            if(hand==null || !(dog.level() instanceof ServerLevel l))return false;
            if(!hand.valid(dog,l)){hand.release(dog);return false;}
            task=hand;return true;
        }
        @Override public boolean canContinueToUse(){
            return task!=null && dog.getAttached(Data.VISIT)==task && dog.level() instanceof ServerLevel l && task.valid(dog,l);
        }
        @Override public void tick(){
            if(canContinueToUse() && dog.level() instanceof ServerLevel l)task.step(dog,l);
        }
        @Override public void stop(){
            if(task!=null)task.release(dog);
            task=null;
        }
    }
}
