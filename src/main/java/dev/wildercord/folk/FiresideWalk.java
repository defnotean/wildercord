package dev.wildercord.folk;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.Fireside.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Accept by giving the normal stand command. The animal waits at a
 * real place and turns back for its person. Credit requires actual
 * movement, arrival and a shared pause. No forced following or warping. */
final class FiresideWalk extends Goal {
    private final TamableAnimal pet;
    private final FiresideGreeting greeting;
    private Invitation outing;
    private ServerPlayer keeper;
    private Vec3 shoes,paws,lastPlayer,lastPet,destination;
    private long began,repath,arrived,still;
    private boolean done,tilted,lying;
    private int patience;
    FiresideWalk(TamableAnimal pet,FiresideGreeting greeting){
        this.pet=pet;this.greeting=greeting;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    private static boolean safe(ServerLevel l,TamableAnimal pet,BlockPos pos,Want reason){
        return switch(reason){
            case BANK->Pasture.allowed(l,pet,pos,DRINK);
            case HEARTH->Pasture.allowed(l,pet,pos,HEARTH);
            case PERCH->Pasture.allowed(l,pet,pos,PERCH);
            case TURN,BOWL->Pasture.dry(l,pos,pet);
            default->false;
        };
    }
    static boolean open(ServerLevel l,TamableAnimal pet,ServerPlayer p,BlockPos pos,Want reason){
        var goal=Vec3.atBottomCenterOf(pos);
        double sq=pet.distanceToSqr(goal);
        if(sq<3.24 || sq>56.25 || p.distanceToSqr(goal)<9 || p.distanceToSqr(goal)>81
                || !safe(l,pet,pos,reason) || l.isRainingAt(pos))return false;
        if(pet.blockPosition().getY()==pos.getY()){
            if(!Pasture.lane(l,pet,goal))return false;
            // A person need only reach the floor beside the shelf.
            if(Pasture.lane(l,p,goal))return true;
        }else if(reason!=Want.PERCH || pos.getY()!=pet.blockPosition().getY()+1)return false;
        if(reason!=Want.PERCH)return false;
        for(Direction d:Direction.Plane.HORIZONTAL){
            var stair=Vec3.atBottomCenterOf(pos.relative(d).below());
            if(Pasture.lane(l,p,stair) && Pasture.lane(l,pet,stair))return true;
        }
        return false;
    }
    static boolean together(double paws,double shoes,double gap,long still){
        return paws>=1.15 && shoes>=1.25 && gap>=0 && gap<=2.9 && still>=27;
    }
    private static double distance(Vec3 a,Vec3 b){return a.subtract(b).horizontalDistance();}
    @Override public boolean canUse(){
        var ask=greeting.invite;
        if(ask==null || !ask.want().walk() || pet.isOrderedToSit() || !(pet.level() instanceof ServerLevel l))return false;
        if(pet.isInSittingPose())return false;
        greeting.invite=null;
        if(!ask.fresh(Everyday.owner(pet),FamiliarGround.here(pet),l.getGameTime())
                || !(l.getPlayerByUUID(ask.owner()) instanceof ServerPlayer p)
                || !ready(l,p) || pet.distanceToSqr(p)>20 || !p.onGround()
                || !open(l,pet,p,ask.goal().pos(),ask.want()))return false;
        keeper=p;outing=ask;return true;
    }
    private boolean ready(ServerLevel l,ServerPlayer p){
        return !AnimalDay.busy(pet) && !pet.isInWater() && !pet.isInSittingPose()
                && !p.isFallFlying() && !p.isInWater() && !p.isInLava()
                && !FolkTalk.inConversation(p) && FiresideGreeting.present(l,pet,p);
    }
    @Override public boolean canContinueToUse(){
        return !done && pet.level() instanceof ServerLevel l && ready(l,keeper)
            && keeper.distanceToSqr(pet)<=81 && l.getGameTime()>=began && l.getGameTime()-began<235+patience
            && safe(l,pet,outing.goal().pos(),outing.want());
    }
    @Override public void start(){
        shoes=lastPlayer=keeper.position();paws=lastPet=pet.position();
        destination=Vec3.atBottomCenterOf(outing.goal().pos());
        began=pet.level().getGameTime();
        repath=0;arrived=still=-1;done=lying=tilted=false;
        patience=Life.trait(pet,PATIENCE);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    private void onward(ServerLevel l,long now){
        var nav=pet.getNavigation();
        // Glance back and wait when the keeper lags. Watching from
        // the doorstep is fine, but does not count as coming along.
        if(pet.distanceToSqr(keeper)>23){
            nav.stop();repath=0;pet.getLookControl().setLookAt(keeper,27,24);return;
        }
        boolean cat=pet instanceof Cat;
        double speed=cat?.60:.78+Life.trait(pet,PLAYFULNESS)*.002;
        if(now>=repath){
            repath=now+14;
            if(!nav.moveTo(destination.x,destination.y,destination.z,speed)
                    && pet.distanceToSqr(destination)>3.24){done=true;return;}
        }
        if(nav.isDone() && pet.distanceToSqr(destination)<3.25 && Pasture.lane(l,pet,destination))
            pet.getMoveControl().setWantedPosition(destination.x,destination.y,destination.z,speed);
    }
    private void look(long elapsed){
        if(elapsed%46<20)pet.getLookControl().setLookAt(keeper,25,25);
        else if(outing.want()==Want.BANK && FiresideLine.wet(keeper.level(),keeper,keeper.fishing))
            pet.getLookControl().setLookAt(keeper.fishing,27,28);
        else{
            Vec3 watch=outing.want()==Want.TURN?shoes:keeper.position();
            pet.getLookControl().setLookAt(watch.x,pet.getY()+.16,watch.z,19,20);
        }
    }
    @Override public void tick(){
        if(done || !(pet.level() instanceof ServerLevel l))return;
        long now=l.getGameTime();
        if(!ready(l,keeper) || keeper.distanceToSqr(lastPlayer)>3.24 || pet.distanceToSqr(lastPet)>4){done=true;return;}
        boolean quiet=distance(lastPlayer,keeper.position())<.04;
        lastPlayer=keeper.position();lastPet=pet.position();
        boolean here=pet.onGround() && pet.blockPosition().equals(outing.goal().pos());
        if(arrived<0){
            if(!here){onward(l,now);return;}
            pet.getNavigation().stop();arrived=now;
            if(pet instanceof Wolf w && !w.isInterested()){w.setIsInterested(true);tilted=true;}
            if((outing.want()==Want.PERCH || outing.want()==Want.HEARTH)
                    && pet instanceof Cat c && !c.isLying()){c.setLying(true);lying=true;}
        }
        if(!here || now-arrived>88+patience){done=true;return;}
        look(now-arrived);
        if(!quiet || !keeper.onGround() || pet.distanceToSqr(keeper)>8.41){still=-1;return;}
        if(still<0)still=now;
        if(!together(distance(paws,lastPet),distance(shoes,lastPlayer),pet.distanceTo(keeper),now-still))return;
        done=true;
        if(!safe(l,pet,pet.blockPosition(),outing.want()))return;
        String memory=switch(outing.want()){
            case BANK->FiresideLine.wet(l,keeper,keeper.fishing)?"another_cast":"back_to_the_bank";
            case TURN->"found_the_turn";
            case PERCH->"shared_the_window";
            case HEARTH->"shared_the_stones";
            case BOWL->"showed_the_bowl";
            default->throw new IllegalStateException();
        };
        if(!Life.remember(pet,keeper,TRIP,memory))return;
        Life.remember(keeper,pet,TRIP,memory);
        // Arriving by the bowl isn't eating. Feeding stays with the
        // normal Minecraft interaction and its existing payment check.
        if(outing.want()==Want.PERCH || outing.want()==Want.HEARTH){
            Everyday.keep(pet,Everyday.ground(pet).rested());
        }
        String after=switch(outing.want()){
            case BANK->memory.equals("another_cast")?"An ear follows the float all the way out.":
                "That was the place. A long look across the water.";
            case TURN->pet instanceof Cat?"A glance towards the spot where you held the feather.":
                "A look over one shoulder. You caught up again.";
            case PERCH->"There’s room beside the window for two.";
            case HEARTH->"A little closer to the warmth. A little closer to you.";
            case BOWL->"A hopeful look at the very spot where you offered food.";
            default->throw new IllegalStateException();
        };
        pet.playAmbientSound();
        Aside.to(keeper,pet,pet.getName().getString(),after,true);
    }
    @Override public void stop(){
        pet.getNavigation().stop();
        if(tilted && pet instanceof Wolf wolf)wolf.setIsInterested(false);
        if(lying && pet instanceof Cat cat)cat.setLying(false);
        outing=null;keeper=null;done=true;
    }
}
