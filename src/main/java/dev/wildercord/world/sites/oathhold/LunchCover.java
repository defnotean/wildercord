package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** A nearby working kitchen, a meal due shortly and a visitor who can
 * still get back for their own lunch. A map alone cannot sell a meal. */
final class LunchCover {
    private LunchCover(){}
    private static final int TALK=160, BITE=86, THANKS=74, MARGIN=128;
    static boolean counter(CivicRoads.Home home){
        var walk=home.dinner;
        return walk.place==CivicRoads.Place.KITCHEN && walk.last()>=2 && walk.last()<=42;
    }
    static int budget(CivicRoads.Home visitor,CityHours.Rhythm guest,CivicRoads.Home owner,
                      CityHours.Rhythm host,long sky){
        if(!counter(owner) || !guest.commute().personal() || !host.commute().personal() ||
                !guest.free(sky) || host.free(sky))return 0;
        int until=host.lunch()+floorMod(host.salt(sky),421)-210-host.phase(sky);
        // The offer is made before closing, leaving time to say yes.
        // Arrive in the usual lunch window, within a few minutes of it.
        if(until<TALK || until>780)return 0;
        int walk=CivicCommute.walk(owner.dinner,0,host.pace());
        if(until>TALK+walk+124)return 0;
        int span=TALK+2*walk+BITE+CounterQueue.allowance(owner.dinner,true)+THANKS+MARGIN;
        int back=CivicCommute.walk(visitor.visit,0,guest.pace())+32;
        if(host.phase(sky)<host.commute().open()+195 || host.phase(sky)+span>=host.wakeful()-735 ||
                span>1600 || !TwoLoaves.canBreak(guest,sky,span+back))return 0;
        return span;
    }
    static boolean serves(BlockState b){
        return b.is(SMOKER) || b.is(FURNACE) || b.is(CAMPFIRE) || b.is(CAKE);
    }
    static boolean kitchen(Level l,BlockPos stop){
        if(!l.hasChunkAt(stop))return false;
        // Use the same adjacent blocks and heights as the street survey.
        // A hay bale or a packed-away counter isn't a cook.
        for(var d:Direction.Plane.HORIZONTAL){
            var p=stop.relative(d);
            if(l.hasChunkAt(p) && (serves(l.getBlockState(p)) || serves(l.getBlockState(p.above()))))return true;
        }
        return false;
    }
    static boolean open(AfterWork home){
        var place=home.home();
        if(place==null || !counter(place))return false;
        return kitchen(home.actor.level(),CivicRoads.at(place.origin(home.actor.workplace()),place.dinner.end()));
    }
    static boolean reachable(AfterWork home){
        if(!open(home))return false;
        var actor=home.actor;
        var l=actor.level();
        var origin=home.home().origin(actor.workplace());
        var walk=home.home().dinner;
        // Only on agreement. Check the loaded street for new walls,
        // flooded floors and locked doors. AlongTheStreet and the queue
        // still own every step, detour and wait after setting off.
        for(int i=1;i<=walk.last();i++){
            var p=CivicRoads.at(origin,walk.step(i));
            if(!l.hasChunkAt(p) || !l.getFluidState(p).isEmpty())return false;
            var floor=p.below();
            var ground=l.getBlockState(floor);
            if(ground.getCollisionShape(l,floor).isEmpty() || ground.is(MAGMA_BLOCK))return false;
            var b=l.getBlockState(p);
            if(b.getBlock() instanceof DoorBlock door){
                if(!door.isOpen(b) && (!door.type().canOpenByHand() || b.getValue(DoorBlock.POWERED)))return false;
            }else if(b.isCollisionShapeFullBlock(l,p) || l.getBlockState(p.above()).isCollisionShapeFullBlock(l,p.above()))return false;
        }
        return true;
    }
}
