package dev.wildercord.folk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.WayRole.Duty;

/** A footprint, a thing to look at and a reason to stop. These positions
 * are local to the existing building. Never place a prop or change a bed. */
record WayStation(BlockPos floor,BlockPos tool,int score) {
    static boolean foot(ServerLevel l,BlockPos t,WayRole role){
        if(!l.isLoaded(t))return false;
        if(RoadSurvey.clear(l,t))return true;
        var state=l.getBlockState(t);
        var head=l.getBlockState(t.above());
        if(!head.getCollisionShape(l,t.above()).isEmpty())return false;
        var shape=state.getCollisionShape(l,t);
        if(role.coast() && state.getFluidState().is(FluidTags.WATER) && shape.isEmpty())return true;
        // The inns and the traders' stalls use carpet on the walkable side.
        return !shape.isEmpty() && shape.max(Direction.Axis.Y)<=.126
                && state.getFluidState().isEmpty() && !state.is(Blocks.SWEET_BERRY_BUSH)
                && l.getBlockState(t.below()).isFaceSturdy(l,t.below(),Direction.UP);
    }

    private static int rank(ServerLevel l,WayRole who,Duty duty,BlockPos at){
        if(!l.isLoaded(at))return -1;
        var block=l.getBlockState(at);
        if(duty==Duty.VISIT || duty==Duty.CALL){
            if(block.is(Blocks.LANTERN) || block.is(Blocks.BELL) || block.is(Blocks.LECTERN))return 0;
            if(block.is(Blocks.BARREL) || block.is(Blocks.CHEST))return 1;
            if(CampfireBlock.isLitCampfire(block))return 2;
            if(who.coast() && block.is(Blocks.SEA_LANTERN))return 1;
            return -1;
        }
        if(duty==Duty.REST || duty==Duty.BREAK){
            if(block.is(Blocks.SPRUCE_STAIRS) || block.is(Blocks.OAK_STAIRS))return 0;
            if(block.is(Blocks.CAULDRON) || block.is(Blocks.BARREL))return 2;
            if(CampfireBlock.isLitCampfire(block))return 1;
            return -1;
        }
        return who.workplace(BuiltInRegistries.BLOCK.getKey(block.getBlock()));
    }

    private static boolean taken(ServerLevel l,Mob m,BlockPos at){
        return !l.getEntitiesOfClass(Mob.class,new AABB(at),peer->peer!=m && peer.isAlive()).isEmpty();
    }

    private static boolean accessible(WayStation spot,Mob m){
        if(spot.floor.closerToCenterThan(m.position(),1.19))return true;
        var path=m.getNavigation().createPath(spot.floor,0);
        return path!=null && path.canReach() && path.getNodeCount()>0 && path.getNodeCount()<43;
    }

    private static @Nullable WayStation select(ServerLevel l,Mob actor,List<WayStation> options){
        options.sort(Comparator.comparingInt(WayStation::score));
        var visited=new HashSet<BlockPos>();
        // Two neighbours may use opposite sides of one tool. Reserve
        // only their footprints, including the last steps on approach.
        if(!options.isEmpty()){
            var area=new AABB(options.getFirst().floor).inflate(15,4,15);
            for(var other:l.getEntitiesOfClass(Mob.class,area,m->m!=actor && m.isAlive())){
                var held=WayLife.claimed(other,l.getGameTime());
                if(held!=null)visited.add(held);
            }
        }
        int budget=5;
        for(var spot:options){
            if(!visited.add(spot.floor) || taken(l,actor,spot.floor))continue;
            if(accessible(spot,actor))return spot;
            if(--budget<=0)break;
        }
        return null;
    }

    static @Nullable WayStation near(ServerLevel l,Mob actor,WayRole role,Mob partner){
        var options=new ArrayList<WayStation>();
        var to=partner.blockPosition();
        for(var side:Direction.Plane.HORIZONTAL){
            for(int distance=2;distance>=1;distance--)for(int dy:new int[]{0,1,-1}){
                var t=to.relative(side,distance).above(dy);
                if(foot(l,t,role))options.add(new WayStation(t,to,(int)t.distSqr(actor.blockPosition())-distance*4));
            }
        }
        return select(l,actor,options);
    }

    // For a real work shift, keep the usable face of the tool that is
    // already under the worker's hands. A tie-break for another side
    // used to send villagers over their own stove.
    static int score(Duty duty,BlockPos feet,BlockPos candidate,BlockPos anchor,
                     int priority,int spread,boolean raining){
        boolean stroll=duty==Duty.CALL || duty==Duty.VISIT;
        boolean working=duty==Duty.CRAFT || duty==Duty.SETUP;
        boolean ready=working && candidate.equals(feet);
        return priority*15+(ready?-1:spread)+(int)candidate.distSqr(anchor)*(stroll?-1:1)
            +(raining?22:0);
    }

    boolean usable(ServerLevel level,WayRole role,Duty duty){
        // The anchor itself is handwork when there is no furnished post.
        return floor.equals(tool) || rank(level,role,duty,tool)>=0 && foot(level,floor,role);
    }

    boolean ready(Duty duty,net.minecraft.world.phys.Vec3 feet){
        return (duty==Duty.CRAFT || duty==Duty.SETUP)?inReach(feet):arrived(feet);
    }

    boolean inReach(net.minecraft.world.phys.Vec3 feet){
        double x=tool.getX()+.5-feet.x, z=tool.getZ()+.5-feet.z;
        return arrived(feet) && x*x+z*z<=1.57*1.57;
    }

    boolean arrived(net.minecraft.world.phys.Vec3 feet){
        // A villager can briefly stand on the tool instead of beside
        // it. Don't start a work clock there, even within arm's reach.
        return Math.abs(feet.y-floor.getY())<.64 && floor.closerToCenterThan(feet,1.32);
    }

    static WayStation choose(ServerLevel l,Mob actor,WayRole role,Duty duty,BlockPos anchor,long day){
        return choose(l,actor,role,duty,anchor,day,null);
    }

    static WayStation choose(ServerLevel l,Mob actor,WayRole role,Duty duty,BlockPos anchor,long day,
                             @Nullable BlockPos stalled){
        if(duty==Duty.COVER){
            var cover=RoadStops.shelter(actor,l);
            if(cover!=null)return new WayStation(cover,anchor,0);
        }
        boolean strolling=duty==Duty.CALL || duty==Duty.VISIT;
        int radius=strolling?7:5;
        long seed=Temperament.seed(Life.identity(actor))+day;
        var options=new ArrayList<WayStation>();
        var fallback=new WayStation(anchor,anchor,200);
        if(duty==Duty.CLOSE || duty==Duty.REST && !role.inn())return fallback;
        for(var pos:BlockPos.betweenClosed(anchor.offset(-radius,-1,-radius),anchor.offset(radius,2,radius))){
            int priority=rank(l,role,duty,pos);
            if(priority<0)continue;
            for(var side:Direction.Plane.HORIZONTAL){
                var near=pos.relative(side);
                var tile=new BlockPos(near.getX(),anchor.getY(),near.getZ());
                if(!foot(l,tile,role) || tile.distSqr(anchor)>radius*radius)continue;
                int spread=Math.floorMod(Temperament.mix(seed^tile.asLong()),11);
                int score=score(duty,actor.blockPosition(),tile,anchor,priority,spread,l.isRainingAt(tile));
                if(tile.equals(stalled))score+=96;
                options.add(new WayStation(tile,pos.immutable(),score));
                if(options.size()>=96)break;
            }
            if(options.size()>=96)break;
        }
        var target=select(l,actor,options);
        return target==null?fallback:target;
    }
}
