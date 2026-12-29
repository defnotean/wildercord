package dev.wildercord.folk;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Fireside.*;
import static dev.wildercord.folk.LifeHistory.Event.RETURN;
import static dev.wildercord.folk.Temperament.Trait.*;

/** LOOK alone. Seeing an owner, having them leave and actually seeing
 * them again are three different observations. A closed door, a first
 * spawn or a reload alongside the owner cannot stand in for absence. */
final class FiresideGreeting extends Goal {
    private final TamableAnimal pet;
    private UUID visitor=LifeHistory.NONE;
    private GlobalPos seat;
    private long next,rest;
    private boolean waved,tilted;
    private ServerPlayer keeper;
    Invitation invite;

    FiresideGreeting(TamableAnimal pet){
        this.pet=pet;
        setFlags(EnumSet.of(Flag.LOOK));
    }
    private boolean waiting(){
        return pet.isAlive() && !pet.isRemoved() && !pet.isNoAi() && pet.isTame()
            && pet.isOrderedToSit() && pet.isInSittingPose() && pet.onGround()
            && !pet.isSleeping() && !pet.isPassenger() && !pet.isVehicle() && !pet.isLeashed()
            && !pet.isInWater() && !pet.isInLava() && !pet.isOnFire() && !pet.isInLove()
            && pet.hurtTime==0 && pet.getTarget()==null && !Life.temporary(pet);
    }
    static boolean present(ServerLevel l,TamableAnimal pet,ServerPlayer p){
        return p!=null && pet.isOwnedBy(p) && p.level()==l && l.getEntity(p.getUUID())==p
            && l.getEntity(pet.getUUID())==pet && p.isAlive() && !p.isRemoved() && !p.isInvisible()
            && !p.isSpectator() && !p.isPassenger() && !p.isSleeping() && !p.isOnFire()
            && p.hurtTime==0 && pet.hasLineOfSight(p) && p.hasLineOfSight(pet);
    }
    private void forget(){
        if(pet.hasAttached(Data.WATCH))pet.removeAttached(Data.WATCH);
        waved=false;
        invite=null;
    }
    private void pause(long now,GlobalPos here,UUID who){
        if(!here.equals(seat) || !visitor.equals(who) || rest>now){
            waved=false;rest=now;seat=here;visitor=who;invite=null;
        }
        if(now-rest<390)return;
        rest=now;
        var home=Everyday.ground(pet);
        if(home.energy()<50 && !pet.level().isRainingAt(here.pos()))Everyday.keep(pet,home.rested());
    }
    @Override public boolean canUse(){
        if(!(pet.level() instanceof ServerLevel l))return false;
        long now=l.getGameTime();
        if(now<next)return false;
        next=now+9+Math.floorMod(pet.getId(),7);
        var id=Everyday.owner(pet);
        var route=pet.getAttached(Data.SPOT);
        if(route!=null && !route.keeper().equals(id))pet.removeAttached(Data.SPOT);
        if(!waiting()){
            // A normal stand command accepts the short-lived invitation.
            // The walk checks the owner and start tile again.
            // Freshly loaded entities can still be waiting for their
            // first ground collision and the vanilla sitting goal.
            if(pet.hasAttached(Data.WATCH) && (pet.tickCount>22 || !pet.isOrderedToSit()
                    || !pet.getAttached(Data.WATCH).keeper().equals(id)))pet.removeAttached(Data.WATCH);
            if(pet.isOrderedToSit() || !visitor.equals(id))invite=null;
            waved=false;seat=null;return false;
        }
        var here=FamiliarGround.here(pet);
        pause(now,here,id);
        if(invite!=null && !invite.fresh(id,here,now))invite=null;
        var away=pet.getAttached(Data.WATCH);
        if(id.equals(LifeHistory.NONE) || away!=null && (!away.ours(id,here,now) || !here.equals(away.spot()))){
            forget();return false;
        }
        var person=l.getPlayerByUUID(id);
        if(person==null || person.distanceToSqr(pet)>100){
            invite=null;
            if(away==null && waved && known(Life.history(pet),Life.identity(pet),id,now)){
                pet.setAttached(Data.WATCH,new Place(id,here,now,false));
                waved=false;
            }
            return false;
        }
        if(away!=null && !away.waiting(id,here,now)){
            forget();return false;
        }
        if(person.distanceToSqr(pet)>16 || !(person instanceof ServerPlayer p)
                || !present(l,pet,p) || FolkTalk.inConversation(p))return false;
        if(away==null){waved=true;return false;}
        forget();waved=true;
        var history=Life.history(pet);
        if(!known(history,Life.identity(pet),id,now) || quiet(history,id,now))return false;
        keeper=p;
        invite=plan(l,pet,p,now);
        return true;
    }
    @Override public boolean canContinueToUse(){
        return invite!=null && pet.level() instanceof ServerLevel l && waiting() && present(l,pet,keeper)
            && keeper.distanceToSqr(pet)<=25 && invite.fresh(keeper.getUUID(),FamiliarGround.here(pet),l.getGameTime())
            && l.getGameTime()-invite.when()<62 && !FolkTalk.inConversation(keeper);
    }
    @Override public void start(){
        if(!Life.remember(pet,keeper,RETURN,invite.want().memory)){invite=null;return;}
        if(pet instanceof Wolf wolf && !wolf.isInterested()){wolf.setIsInterested(true);tilted=true;}
        if(invite.want()!=Want.REST)pet.playAmbientSound();
        if(invite.want().walk())
            Aside.to(keeper,pet,pet.getName().getString(),FiresideLine.hint(invite,Life.history(pet))+" Let them stand and follow their lead.",true);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        if(invite==null || keeper==null)return;
        long elapsed=pet.level().getGameTime()-invite.when();
        var point=Vec3.atBottomCenterOf(invite.goal().pos());
        var actor=pet.getLookControl();
        int delay=10+Life.trait(pet,PATIENCE)/12;
        if(invite.want().walk() && elapsed>=delay && (elapsed<delay+16 || elapsed>=51))
            actor.setLookAt(point.x,point.y+.36,point.z,20,18);
        else{
            double y=switch(invite.want()){
                case REST->pet.getEyeY()-.21;
                case CARE->keeper.getEyeY()-.58;
                case BOWL->keeper.getEyeY()-.72;
                default->keeper.getEyeY();
            };
            actor.setLookAt(keeper.getX(),y,keeper.getZ(),19,31);
        }
    }
    @Override public void stop(){
        if(tilted && pet instanceof Wolf wolf)wolf.setIsInterested(false);
        tilted=false;keeper=null;
        if(invite!=null && !invite.want().walk())invite=null;
    }
}
