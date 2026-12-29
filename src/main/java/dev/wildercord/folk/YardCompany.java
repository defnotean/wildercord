package dev.wildercord.folk;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static java.lang.Math.*;

/** A brief invitation, issued with the ordinary feather greeting.
 * The animal runs its own part through its existing idle goal. The
 * visitor can end it simply by putting the feather away. Only a
 * completed lesson leaves a record after the pair are unloaded. */
final class YardCompany {
    record Invitation(UUID visitor,AnimalDay.Action activity,Vec3 turn,long until){
        boolean valid(UUID who,long now){return visitor.equals(who) && now<=until;}
    }
    static boolean feather(ItemStack held){
        return held.is(Items.FEATHER) && ItemStack.isSameItemSameComponents(held,new ItemStack(Items.FEATHER));
    }
    static boolean familiar(UUID owner,UUID rider,UUID person){
        return !person.equals(LifeHistory.NONE) &&
            (owner.equals(person) || owner.equals(LifeHistory.NONE) && rider.equals(person));
    }
    static AnimalDay.Action game(Kindred family,int play,int curiosity,int discipline,int energy,
                                 int affection,int trust,int fear,boolean rode){
        if(energy<24 || fear>max(4,trust/3) || trust< -3)return WAIT;
        return switch(family){
            case HOUND->play+affection>=37?CHASE:WAIT;
            case CAT->curiosity+play/3+trust>=43?STALK:WAIT;
            case MOUNT->rode || discipline+trust>=34?IN_HAND:WAIT;
            default->WAIT;
        };
    }
    private static boolean ready(ServerPlayer p){
        return p.isAlive() && !p.isRemoved() && !p.isSpectator() && !p.isInvisible() && !p.isSleeping()
            && !p.isPassenger() && !p.isFallFlying() && !p.isInWater() && !p.isOnFire()
            && !p.isUsingItem() && p.hurtTime==0 && !FolkTalk.inConversation(p) && feather(p.getMainHandItem());
    }
    static Invitation offer(ServerLevel level,Mob m,ServerPlayer p,FamiliarGround home,LifeHistory.Tie tie){
        if(AnimalDay.busy(m) || !ready(p) || !m.onGround() || m.isInWater()
                || !Everyday.close(p,m) || !m.hasLineOfSight(p)
                || !familiar(Everyday.owner(m),home.rider(),p.getUUID()))return null;
        var family=Kindred.of(m.getType());
        if(family==Kindred.MOUNT){
            if(!(m instanceof AbstractHorse h) || !h.isTamed() || h.isBaby() || h.isEating()
                    || m instanceof dev.wildercord.wildlife.ReefbackTurtle)return null;
        }else if(!(m instanceof TamableAnimal tame) || !tame.isTame())return null;
        var action=game(family,Life.trait(m,PLAYFULNESS),Life.trait(m,CURIOSITY),Life.trait(m,DISCIPLINE),
                home.energy(),tie.affection(),tie.trust(),tie.fear(),home.rider().equals(p.getUUID()) && home.rides()>0);
        if(action==WAIT)return null;
        if(action==IN_HAND && RideHome.request(m,p)){
            if(!RideHome.check(m,p,home).isEmpty())return null;
            action=LEAD_BACK;
        }
        var turn=action==IN_HAND || action==LEAD_BACK?m.position():Pasture.turn(level,m,p,action==STALK);
        if(turn==null)return null;
        return new Invitation(p.getUUID(),action,turn,level.getGameTime()+62);
    }
    static String invitation(Invitation offer,boolean again){
        return switch(offer.activity()){
            case CHASE->again?"That backward glance again. Keep the feather out and catch up!":
                "A quick look back at you. Keep the feather out and follow!";
            case STALK->again?"Both eyes on the tip again. Hold the feather still.":
                "The tip has caught an eye. Hold the feather still.";
            case LEAD_BACK->again?"That familiar look back. Keep both hands as they are and follow.":
                "A turn towards the trail. Follow on foot and keep both feather and compass out.";
            case IN_HAND->again?"One ear turns to the sound of your boots. Feather out, walk a few steps, then stop.":
                "A breath at your shoulder. Keep the feather out, walk five blocks, then stop.";
            default->throw new IllegalArgumentException();
        };
    }
    static String lesson(AnimalDay.Action game){
        return switch(game){
            case CHASE->"waited_at_the_turn";
            case STALK->"stalked_the_feather";
            case IN_HAND->"steps_in_hand";
            case LEAD_BACK->"led_the_way";
            default->"";
        };
    }
    static boolean caught(double visitorTravel,double animalTravel,double distance,long atRest){
        return visitorTravel>=2 && animalTravel>=1.7 && distance>=0 && distance<=2.55 && atRest>=8;
    }
    static boolean halted(double visitorTravel,double animalTravel,double distance,long still){
        return visitorTravel>=4.6 && animalTravel>=2.3 && distance>=0 && distance<=2.7 && still>=12;
    }
    private final Mob pet;
    private final ServerPlayer partner;
    private final Invitation ticket;
    private final RideHome.Walk walk;
    private final Vec3 animalStart,visitorStart;
    private Vec3 before,behind;
    private net.minecraft.core.GlobalPos turn;
    private final long began;
    private final int patience,confidence;
    private long nextPath,arrived=-1,quiet;
    private boolean alerted;
    private int misses;

    YardCompany(Mob m,ServerPlayer p,Invitation ticket){
        pet=m;partner=p;this.ticket=ticket;
        walk=ticket.activity()==LEAD_BACK?RideHome.start(m,p):null;
        began=m.level().getGameTime();
        quiet=began;
        animalStart=behind=m.position();
        visitorStart=before=p.position();
        patience=Life.trait(m,PATIENCE);
        confidence=Life.trait(m,COURAGE);
    }
    boolean active(long now){
        if(now<began || (ticket.activity()==LEAD_BACK?walk==null || !walk.active(now-began):now-began>189+patience)
            || partner.level()!=pet.level() || !ready(partner)
            || pet.isInWater() || pet.distanceToSqr(partner)>81 || !pet.hasLineOfSight(partner)
            || !partner.hasLineOfSight(pet))return false;
        var owner=Everyday.owner(pet);
        return owner.equals(partner.getUUID()) || owner.equals(LifeHistory.NONE) &&
            Everyday.ground(pet).rider().equals(partner.getUUID());
    }
    private void watch(){
        // Aim at the main hand, offset from the line of the player's chin.
        var front=partner.getLookAngle().multiply(1,0,1).normalize();
        var side=partner.getMainArm()==HumanoidArm.RIGHT?-.34:.34;
        pet.getLookControl().setLookAt(partner.getX()+front.z*side+front.x*.31,
                partner.getEyeY()-.69,partner.getZ()-front.x*side+front.z*.31,33,32);
    }
    private boolean go(ServerLevel l,long now,Vec3 spot,double speed){
        if(now>=nextPath){
            if(!Pasture.lane(l,pet,spot))return false;
            nextPath=now+9;
            var nav=pet.getNavigation();
            if(nav.moveTo(spot.x,spot.y,spot.z,speed))misses=0;
            else if(++misses>=3)return false;
        }
        if(pet.getNavigation().isDone() && pet.distanceToSqr(spot)<=4 && pet.onGround())
            pet.getMoveControl().setWantedPosition(spot.x,spot.y,spot.z,speed);
        return true;
    }
    private static double travel(Vec3 from,Vec3 to){return to.subtract(from).horizontalDistance();}
    // True ends this one idle interval, including a declined invitation.
    boolean step(ServerLevel l,long now){
        if(!active(now) || partner.distanceToSqr(before)>3.24 || pet.distanceToSqr(behind)>4)return true;
        if(travel(before,partner.position())>.038)quiet=now;
        before=partner.position();behind=pet.position();
        double distance=pet.distanceTo(partner);
        if(walk!=null)return walk.tick(l,now,distance);
        var nav=pet.getNavigation();
        var activity=ticket.activity();
        long elapsed=now-began;
        watch();
        if(elapsed<8){
            nav.stop();
            if(pet instanceof Wolf w && !w.isInterested()){w.setIsInterested(true);alerted=true;}
            return false;
        }
        if(activity==IN_HAND){
            // Stay behind the keeper as they start walking. A lap in
            // the saddle is never counted as a lesson on foot.
            if(distance>2.17){
                return !go(l,now,before,.81+.0021*confidence);
            }
            nav.stop();
            if(!halted(travel(visitorStart,before),travel(animalStart,behind),distance,now-quiet))return false;
        }else{
            if(arrived<0){
                double remaining=pet.distanceToSqr(ticket.turn());
                if(remaining>1.1){
                    // Cat's movement controller supplies a crouch at
                    // 0.60 and the sprint pose at 1.33.
                    return !go(l,now,ticket.turn(),activity==STALK?.60:1.11+.0028*confidence);
                }
                nav.stop();arrived=now;nextPath=0;
                if(pet.onGround())turn=FamiliarGround.here(pet);
                return false;
            }
            if(activity==CHASE){
                if(!caught(travel(visitorStart,before),travel(animalStart,behind),distance,now-arrived))return false;
            }else{
                if(travel(visitorStart,before)>1.62)return true;
                if(now-arrived<12+patience/4)return false;
                if(distance>1.36)return !go(l,now,before,1.33);
                nav.stop();
                if(travel(ticket.turn(),behind)<1.1)return true;
            }
        }
        if(!pet.onGround() || !partner.onGround())return false;
        String memory=lesson(activity);
        if(Life.remember(pet,partner,TRAINED,memory)){
            Life.remember(partner,pet,TRAINED,memory);
            if(turn!=null)Fireside.remember(pet,partner,turn,false);
            Everyday.keep(pet,Everyday.ground(pet).refresh(FamiliarGround.here(pet),activity,partner.getUUID()));
        }
        if(pet.getType()==EntityTypes.HORSE)
            pet.playSound(SoundEvents.HORSE_BREATHE,.45F,.93F+confidence*.0015F);
        else pet.playAmbientSound();
        String response=switch(activity){
            case CHASE->"A nose finds your knee. You caught up.";
            case STALK->"A little rush, a touch of whiskers, then a very serious inspection of the tip.";
            default->"The last hoof falls just after your heel. Then both of you are still.";
        };
        Aside.to(partner,pet,pet.getName().getString(),response,true);
        return true;
    }
    void release(){
        if(alerted && pet instanceof Wolf w)w.setIsInterested(false);
    }
}
