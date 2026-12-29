package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static java.lang.Math.*;

/** A short walk along public paving, possibly up onto a dining dais.
 * The large mapped road network handles doorways and longer trips. */
final class MarketPath {
    private MarketPath(){}
    private static final int LIMIT=35;
    private record Step(BlockPos at,int walked,int left,@Nullable Step prior) {}
    private static final Comparator<Step> ORDER=Comparator.comparingInt((Step a)->a.walked+a.left)
        .thenComparingInt(Step::left);
    static boolean level(OathholdCitizen p,BlockPos at){
        var l=p.level();
        if(!l.hasChunkAt(at) || !l.getBlockState(at).isAir() || !l.getBlockState(at.above()).isAir())return false;
        var floor=at.below();
        var state=l.getBlockState(floor);
        return state.isCollisionShapeFullBlock(l,floor) && state.getFluidState().isEmpty() &&
            !state.is(Blocks.MAGMA_BLOCK) && !state.is(Blocks.CACTUS);
    }
    static boolean place(OathholdCitizen p,BlockPos at){
        if(!level(p,at))return false;
        var l=p.level();
        for(var dir:Direction.Plane.HORIZONTAL){
            var next=at.relative(dir);
            if(!l.hasChunkAt(next) || l.getBlockState(next).getBlock() instanceof DoorBlock)return false;
        }
        var box=p.getBoundingBox().move(Vec3.atBottomCenterOf(at).subtract(p.position())).inflate(.174,0,.174);
        return l.getEntitiesOfClass(LivingEntity.class,box,e->e!=p && e.isAlive() && !e.isSpectator()).isEmpty();
    }
    static @Nullable Walk find(OathholdCitizen p,BlockPos base,BlockPos to){
        var from=p.blockPosition();
        // On reloading a seated actor the centre of that block is
        // the back of the chair. First step out onto its approach.
        var edge=StreetSeat.Place.facing(p.level().getBlockState(from));
        if(edge!=null && level(p,from.relative(edge)))from=from.relative(edge);
        if(from.getY()==to.getY())return across(base,from,to,q->level(p,q));
        if(abs(from.getY()-to.getY())!=1 || from.distManhattan(to)>20)return null;
        boolean up=from.getY()<to.getY();
        var low=up?from:to;
        var high=up?to:from;
        int tries=0;
        var l=p.level();
        for(var step:BlockPos.withinManhattan(low,7)){
            if(step.getY()!=low.getY() || !l.hasChunkAt(step))continue;
            var face=StreetSeat.Place.facing(l.getBlockState(step));
            if(face==null || !l.getBlockState(step.above()).isAir() ||
                    !l.getBlockState(step.above(2)).isAir())continue;
            var foot=step.relative(face);
            var top=step.above().relative(face.getOpposite());
            if(!level(p,foot) || !level(p,top))continue;
            if(++tries>3)break;
            var path=landing(base,from,to,step.above(),up?foot:top,up?top:foot,q->level(p,q));
            if(path!=null)return path;
        }
        return null;
    }
    static @Nullable Walk landing(BlockPos base,BlockPos from,BlockPos to,BlockPos step,BlockPos before,
                                  BlockPos after,Predicate<BlockPos> open){
        var start=across(base,from,before,open);
        if(start==null)return null;
        var finish=across(base,after,to,open);
        if(finish==null || start.last()+finish.last()+2>LIMIT)return null;
        var points=new ArrayList<BlockPos>();
        for(int i=0;i<=start.last();i++)points.add(local(start.step(i)));
        int turn=points.size();
        points.add(step.subtract(base));
        for(int i=0;i<=finish.last();i++)points.add(local(finish.step(i)));
        return new Walk(points,turn,turn);
    }
    static @Nullable Walk across(BlockPos origin,BlockPos start,BlockPos end,Predicate<BlockPos> open){
        if(start.getY()!=end.getY() || start.distManhattan(end)>LIMIT || !open.test(end))return null;
        // A side alley seen first via the long road is still worth
        // taking if a shorter approach appears before we get there.
        var best=new HashMap<BlockPos,Integer>();
        var heap=new PriorityQueue<>(ORDER);
        heap.add(new Step(start,0,start.distManhattan(end),null));
        best.put(start,0);
        int budget=198;
        while(!heap.isEmpty()){
            var current=heap.remove();
            if(current.walked>best.get(current.at))continue;
            if(--budget<0)break;
            if(current.left==0){
                var points=new ArrayList<BlockPos>(current.walked+1);
                for(var k=current;k!=null;k=k.prior){
                    var here=k.at.subtract(origin);
                    if(pack(here.getX(),here.getY(),here.getZ())==0)return null;
                    points.add(here);
                }
                return new Walk(points.reversed(),-1,-1);
            }
            for(var dir:Direction.Plane.HORIZONTAL){
                var next=current.at.relative(dir);
                int left=next.distManhattan(end);
                if(left+current.walked>=LIMIT || best.getOrDefault(next,LIMIT+1)<=current.walked+1)continue;
                if(!open.test(next)){best.put(next,-1);continue;}
                best.put(next,current.walked+1);
                heap.add(new Step(next,current.walked+1,left,current));
            }
        }
        return null;
    }
    /** Find seats facing the performance, on the visitor's own side
     * of the street. The seated pose belongs to the visitor, so an
     * unloading citizen never leaves a vehicle behind on the bench. */
    record Spot(BlockPos stop,@Nullable Direction toward) {
        boolean seated(){return toward!=null;}
        BlockPos seat(){return toward==null?stop:stop.relative(toward.getOpposite());}
        Vec3 here(){
            return toward==null?Vec3.atBottomCenterOf(stop):Vec3.atBottomCenterOf(seat())
                .add(toward.getStepX()*.345,.5,toward.getStepZ()*.345);
        }
        boolean free(OathholdCitizen p){
            return (toward==null || StreetSeat.vacant(p,seat(),toward)) && place(p,stop);
        }
    }
    private static final int CHOICES=4;
    static List<Spot> watch(OathholdCitizen p,BlockPos stage,boolean sit,int offset){
        var places=new ArrayList<Spot>(CHOICES);
        var view=stage.getZ()>=p.getZ()?Direction.SOUTH:Direction.NORTH;
        var side=view.getClockWise();
        if(sit)for(int d=6;d<=8;d++)for(int k=0;k<7;k++){
            int shift=floorMod(k+offset,7)-3;
            var seat=stage.relative(view.getOpposite(),d).relative(side,shift);
            if(!p.level().hasChunkAt(seat) || StreetSeat.Place.facing(p.level().getBlockState(seat))!=view)continue;
            var spot=new Spot(seat.relative(view),view);
            if(spot.free(p))places.add(spot);
            if(places.size()==CHOICES)return places;
        }
        for(int k=0;k<7;k++){
            var near=stage.relative(view.getOpposite(),5).relative(side,floorMod(k+offset,7)-3);
            if(place(p,near))places.add(new Spot(near,null));
            if(places.size()==CHOICES)return places;
        }
        return places;
    }
    static @Nullable Spot nearby(OathholdCitizen p,BlockPos at,int offset){
        var open=benches(p,at,offset);
        return open.isEmpty()?null:open.getFirst();
    }
    static List<Spot> benches(OathholdCitizen p,BlockPos at,int offset){
        var level=p.level();
        return benches(at,offset,q->{
            if(!level.hasChunkAt(q))return null;
            var state=level.getBlockState(q);
            return state.is(BlockTags.WOODEN_STAIRS)?StreetSeat.Place.facing(state):null;
        },spot->spot.free(p));
    }
    /** A usable bench has at least two adjacent stairs. Probe every
     * other block, then look to either side of a found stair. Even
     * if that first seat is taken, its neighbour may be vacant. */
    static List<Spot> benches(BlockPos at,int offset,Function<BlockPos,@Nullable Direction> facing,
                              Predicate<Spot> free){
        var places=new ArrayList<Spot>(CHOICES+2);
        int checked=0;
        search:
        for(int radius=1;radius<=15;radius++){
            int side=2*radius;
            int turn=floorMod(offset&~1,4*side);
            for(int k=0;k<4*side;k+=2){
                // Ring corners always have even local x + z.
                int n=(k+turn)%(4*side),u=n%side;
                var seat=switch(n/side){
                    case 0->at.offset(u-radius,0,-radius);
                    case 1->at.offset(radius,0,u-radius);
                    case 2->at.offset(radius-u,0,radius);
                    default->at.offset(-radius,0,radius-u);
                };
                for(int rise=0;rise<=(radius>8?0:1);rise++){
                    var step=seat.above(rise);
                    var face=facing.apply(step);
                    if(face==null)continue;
                    for(int i=-1;i<=1;i++){
                        var member=step.relative(face.getClockWise(),i);
                        if(i!=0 && facing.apply(member)!=face)continue;
                        var spot=new Spot(member.relative(face),face);
                        if(spot.stop().equals(at) || places.contains(spot))continue;
                        if(++checked>48)break search;
                        if(free.test(spot))places.add(spot);
                    }
                    if(places.size()>=CHOICES)break search;
                }
            }
        }
        places.sort(Comparator.comparingInt(q->at.distManhattan(q.stop())));
        while(places.size()>CHOICES)places.removeLast();
        return places;
    }
    static List<Spot> counter(BlockPos at,Vec3 from,Predicate<BlockPos> free){
        var spots=new ArrayList<Spot>(8);
        // Only the left diagonal. The next direction contributes the other one.
        for(var dir:Direction.Plane.HORIZONTAL)for(int x=-1;x<=0;x++){
            var q=at.relative(dir,x==0?2:1).relative(dir.getClockWise(),x);
            if(!free.test(q))continue;
            spots.add(new Spot(q,null));
        }
        spots.sort(Comparator.comparingDouble(q->q.stop().distToCenterSqr(from)));
        return spots;
    }
}
