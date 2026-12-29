package dev.wildercord.folk;

import dev.wildercord.mixin.FishingHookAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.DRINK;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;

/** One real cast, one observer. No change to the rod, timers, loot or
 * controls. The goal belongs to AnimalDay and yields to its usual orders. */
public final class FiresideLine {
    enum Spot { PASS, AT_HEEL, EDGE }
    enum Result { WATCH, MISSED, CAUGHT, LEAVE }

    static Spot preference(int curiosity,int caution,int trust,int fear,int trials,int energy){
        if(energy<20 || fear>Math.max(5,trust/2) || curiosity+Math.min(18,trials*4)<34)return Spot.PASS;
        return caution>curiosity+Math.min(14,trust)+Math.min(20,trials*5)?Spot.AT_HEEL:Spot.EDGE;
    }
    static int time(int patience,int curiosity){
        return 330+3*patience+2*curiosity;
    }
    static boolean waitAfterSlip(int patience,int misses,long remaining){
        return remaining>=84 && patience>=44 && misses<=(patience>=78?2:1);
    }
    static boolean water(double height,boolean here,boolean below){
        return here || below && height>=0 && height<.48;
    }
    public static boolean wet(ServerLevel level,ServerPlayer p,FishingHook hook){
        if(hook==null || p.fishing!=hook || hook.getPlayerOwner()!=p || hook.level()!=level
                || !hook.isAlive() || hook.isRemoved() || hook.getHookedIn()!=null || p.distanceToSqr(hook)>625)return false;
        var pos=hook.blockPosition();
        return level.hasChunkAt(pos)
            && water(hook.getY()-pos.getY(),Pasture.water(level,pos),Pasture.water(level,pos.below()));
    }
    static Result result(boolean same,boolean removed,boolean changed,boolean wet,boolean taking,
                         long sinceBite,int before,int after){
        if(changed || sinceBite<0)return Result.LEAVE;
        if(removed || !same){
            // Vanilla increments this statistic only for an actual
            // fish. Reeling in treasure or an empty line never suffices.
            return removed && !same && sinceBite<=3 && after>before?Result.CAUGHT:Result.LEAVE;
        }
        if(!wet)return Result.LEAVE;
        return !taking && sinceBite==1?Result.MISSED:Result.WATCH;
    }
    static String hint(Fireside.Invitation ask,LifeHistory book){
        if(ask.want()==Fireside.Want.BANK)for(var memory:book.memories().reversed()){
            if(memory.when()>ask.when() || !memory.other().equals(ask.owner())
                    || !memory.where().equals(ask.goal().pos()))continue;
            if(memory.what()==CATCH && memory.subject().equals("fish_at_our_feet"))
                return "A glance at your boots, then back towards the bank where the fish landed.";
            if(memory.what()==LOST_FISH && memory.subject().equals("float_came_up"))
                return "Both ears turn towards the bank where that fish got away.";
        }
        return ask.want().hint;
    }
    private static int catches(ServerPlayer p){return p.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));}
    private static int trips(Wolf dog,ServerPlayer angler){
        int count=0;
        for(var m:Life.history(dog).memories()){
            if(!m.other().equals(angler.getUUID()))continue;
            if(m.what()==TRIP && (m.subject().equals("another_cast") || m.subject().equals("back_to_the_bank"))
                || m.what()==CATCH && m.subject().equals("fish_at_our_feet"))count++;
        }
        return count;
    }
    static FiresideLine join(ServerLevel level,Wolf dog,ServerPlayer angler,FamiliarGround home,long seed){
        var hook=angler.fishing;
        if(!Fireside.household(dog) || !dog.isOwnedBy(angler) || !dog.onGround() || dog.isInWater()
                || angler.distanceToSqr(dog)>49 || !wet(level,angler,hook) || !dog.hasLineOfSight(hook)
                || !FiresideGreeting.present(level,dog,angler))return null;
        var tie=Life.toward(dog,angler.getUUID());
        int curious=Life.trait(dog,CURIOSITY);
        var choice=preference(curious,Life.trait(dog,CAUTION),tie.trust(),tie.fear(),trips(dog,angler),home.energy());
        if(choice==Spot.PASS || !Pasture.dry(level,dog.blockPosition(),dog))return null;
        var seat=dog.position();
        if(choice==Spot.EDGE){
            if(!Pasture.allowed(level,dog,dog.blockPosition(),DRINK)){
                var edge=Pasture.near(level,dog,angler.blockPosition(),DRINK,seed);
                if(edge!=null && dog.distanceToSqr(edge)<36 && angler.distanceToSqr(edge)<25
                        && angler.distanceToSqr(edge)>.96 && Pasture.lane(level,dog,edge))seat=edge;
            }
        }else{
            // A timid dog watches from behind the keeper's shoulder,
            // provided it can back away on a clear strip of dry ground.
            var away=angler.position().subtract(hook.position()).multiply(1,0,1).normalize();
            var shoulder=Vec3.atBottomCenterOf(net.minecraft.core.BlockPos.containing(
                    angler.position().add(away.yRot((seed&1)==0?.63F:-.63F).scale(1.8))));
            if(angler.distanceToSqr(shoulder)>.96 && dog.distanceToSqr(shoulder)<36
                    && !Pasture.allowed(level,dog,net.minecraft.core.BlockPos.containing(shoulder),DRINK)
                    && Pasture.lane(level,dog,shoulder))seat=shoulder;
        }
        return new FiresideLine(dog,angler,hook,choice,seat,level.getGameTime(),curious);
    }

    private final Wolf dog;
    private final ServerPlayer owner;
    private final FishingHook hook;
    private final Spot choice;
    private final Vec3 seat;
    private final long began;
    private final int patient;
    private long step,arrived=-1,bite=-1;
    private int before,misses;
    private long glance;
    private boolean tilted,sat,learned;

    private FiresideLine(Wolf dog,ServerPlayer owner,FishingHook hook,Spot spot,Vec3 at,long now,int curiosity){
        this.dog=dog;this.owner=owner;this.hook=hook;choice=spot;seat=at;began=now;
        patient=time(Life.trait(dog,PATIENCE),curiosity);
    }
    boolean active(long now){
        return now>=began && now-began<patient && owner.isAlive() && !owner.isRemoved() && !owner.isSpectator()
                && owner.level()==dog.level() && owner.distanceToSqr(dog)<=64 && !owner.isInvisible()
                && !owner.isPassenger() && !owner.isSleeping() && !owner.isInWater() && owner.hurtTime==0
                && dog.isOwnedBy(owner) && !dog.isInWater();
    }
    private void perk(boolean on){
        if(on && !dog.isInterested()){dog.setIsInterested(true);tilted=true;}
        else if(!on && tilted){dog.setIsInterested(false);tilted=false;}
    }
    private boolean approach(ServerLevel l,long now){
        if(now-began>67 || !wet(l,owner,hook))return true;
        if(!dog.onGround() || !dog.blockPosition().equals(net.minecraft.core.BlockPos.containing(seat))){
            if(now>=step){
                step=now+12;
                if(!Pasture.lane(l,dog,seat))return true;
                var nav=dog.getNavigation();
                if(!nav.moveTo(seat.x,seat.y,seat.z,.74) && dog.distanceToSqr(seat)>2.25)return true;
                if(nav.isDone() && dog.distanceToSqr(seat)<2.26)
                    dog.getMoveControl().setWantedPosition(seat.x,seat.y,seat.z,.74);
            }
            return false;
        }
        dog.getNavigation().stop();
        if(!dog.isInSittingPose()){dog.setInSittingPose(true);sat=true;}
        arrived=now;before=catches(owner);
        return false;
    }
    private void remember(ServerLevel l,long now){
        if(learned || now-arrived<54 || !Pasture.allowed(l,dog,dog.blockPosition(),DRINK))return;
        learned=true;
        if(Life.remember(dog,owner,SHARED,"line_in_water"))Fireside.remember(dog,owner,FamiliarGround.here(dog),true);
    }
    boolean tick(ServerLevel l,long now){
        if(!active(now) || dog.isOrderedToSit() || !dog.hasLineOfSight(owner))return true;
        if(arrived<0)return approach(l,now);
        if(!dog.onGround() || !dog.blockPosition().equals(net.minecraft.core.BlockPos.containing(seat))
                || !Pasture.dry(l,dog.blockPosition(),dog))return true;
        boolean same=owner.fishing==hook;
        boolean seen=wet(l,owner,hook) && dog.hasLineOfSight(hook);
        boolean taking=seen && ((FishingHookAccessor)(Object)hook).wildercord$nibble()>0;
        var result=result(same,hook.isRemoved(),!same && owner.fishing!=null,seen,taking,
                bite<0?Long.MAX_VALUE:now-bite,before,same?before:catches(owner));
        if(result==Result.LEAVE)return true;
        if(result==Result.CAUGHT){
            dog.getLookControl().setLookAt(owner,26,30);
            if(Life.remember(dog,owner,CATCH,"fish_at_our_feet")){
                Life.remember(owner,dog,CATCH,"fish_at_our_feet");
                dog.playAmbientSound();
                if(!FolkTalk.inConversation(owner))Aside.to(owner,dog,dog.getName().getString(),choice==Spot.AT_HEEL?
                        "One careful sniff from behind your boots. The fish came right up to you.":
                        "The fish cleared the edge. Now those ears are turned on you.",true);
            }
            return true;
        }
        if(result==Result.MISSED){
            dog.getLookControl().setLookAt(owner.getX(),owner.getEyeY()-.72,owner.getZ(),25,29);
            Life.remember(dog,owner,LOST_FISH,"float_came_up");
            bite=-1;glance=now+16;
            perk(false);
            return !waitAfterSlip(Life.trait(dog,PATIENCE),++misses,began+patient-now);
        }
        remember(l,now);
        if(taking){
            if(bite<0 && choice==Spot.EDGE)dog.playAmbientSound();
            bite=now;
        }
        perk(taking || now-arrived<14);
        if(now<glance || taking && choice==Spot.AT_HEEL)dog.getLookControl().setLookAt(owner,27,26);
        else dog.getLookControl().setLookAt(hook,31,29);
        return false;
    }
    void stop(){
        perk(false);
        if(sat && !dog.isOrderedToSit())dog.setInSittingPose(false);
    }
}
