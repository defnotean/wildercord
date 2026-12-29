package dev.wildercord.folk;

import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.travel.Travel;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import dev.wildercord.world.sites.oathhold.SixPrints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RoadTrail.*;
import static dev.wildercord.folk.RoadTrip.Place;

/** Look for existing destinations on invitation, never on a world tick.
 * Bound the path budget even when a hall contains many fires or sellers.
 * A privately tracked name is never copied onto a worker or broadcast. */
final class RoadStops {
    private RoadStops(){}
    private record Goal(Stop stop,BlockPos anchor,Optional<UUID> host,int bias){}
    private record Option(Goal goal,BlockPos foot,double score){}
    record Route(RoadSurvey.Site site,RoadTrail trail){}

    static boolean lit(ServerLevel l,BlockPos pos){
        return l.isLoaded(pos) && CampfireBlock.isLitCampfire(l.getBlockState(pos));
    }

    static boolean fits(BlockPos from,BlockPos to){
        return from.distSqr(to)<=RANGE*RANGE && Math.abs(from.getY()-to.getY())<=7;
    }

    private static void fires(ServerLevel level,BlockPos origin,BlockPos center,int radius,
                              List<Goal> places,int bias){
        for(var pos:BlockPos.betweenClosed(center.offset(-radius,-2,-radius),center.offset(radius,2,radius))){
            if(!fits(origin,pos) || !lit(level,pos))continue;
            boolean duplicate=false;
            for(var prior:places)if(prior.anchor.equals(pos)){duplicate=true;break;}
            if(!duplicate)places.add(new Goal(Stop.FIRE,pos.immutable(),Optional.empty(),bias));
            if(places.size()>=8)return;
        }
    }

    static @Nullable Stop kind(Mob host){
        if(host instanceof WayfarerKeeper keeper){
            if(keeper.role()==WayfarerKeeper.Role.COOK)return Stop.INN;
            if(keeper.role()==WayfarerKeeper.Role.CARAVANEER)return Stop.WAGON;
        }
        return RoadHand.look(host)==RoadHand.FACTOR?Stop.WAGON:null;
    }

    private static boolean available(Mob m){
        return RoadCompany.free(m) && RoadCompany.trip(m)==null && !m.isInvisible();
    }

    static @Nullable Mob owner(ServerLevel l,RoadTrail route){
        if(route.host().isEmpty() || !(l.getEntity(route.host().get()) instanceof Mob m)
                || !m.isAlive() || m.isRemoved() || kind(m)!=route.stop())return null;
        return m;
    }

    static @Nullable Mob here(ServerLevel level,Mob guest,ServerPlayer p,RoadTrail route){
        var host=owner(level,route);
        return host!=null && available(host) && host.distanceToSqr(guest)<29 && host.distanceToSqr(p)<49
                && host.hasLineOfSight(guest) && p.hasLineOfSight(host)?host:null;
    }

    static @Nullable Route choose(Mob worker,ServerPlayer p,Stop request){
        var level=p.level();
        BlockPos from=worker.blockPosition();
        var goals=new ArrayList<Goal>();
        if(request==Stop.INN){
            for(var host:level.getEntitiesOfClass(AbstractVillager.class,
                    worker.getBoundingBox().inflate(RANGE,7,RANGE),m->m!=worker && kind(m)!=null && available(m))){
                if(!fits(from,host.blockPosition()))continue;
                goals.add(new Goal(kind(host),host.blockPosition(),Optional.of(host.getUUID()),0));
            }
            goals.sort(Comparator.comparingDouble(g->from.distSqr(g.anchor)));
            if(goals.size()>5)goals.subList(5,goals.size()).clear();
        }else{
            var data=Travel.data(p).trackedSpot().filter(s->s.in(level));
            BlockPos mark=data.isEmpty()?null:BlockPos.containing(data.get().pos());
            if(request==Stop.MARK){
                if(mark==null || !fits(from,mark) || !level.isLoaded(mark) || from.distSqr(mark)<20)return null;
                goals.add(new Goal(Stop.MARK,mark,Optional.empty(),0));
            }else{
                var quilt=QuiltFire.at(p);
                if(quilt!=null && quilt.hearth().dimension()==level.dimension() &&
                        fits(from,quilt.hearth().pos()) && lit(level,quilt.hearth().pos()))
                    goals.add(new Goal(Stop.FIRE,quilt.hearth().pos(),Optional.empty(),-50));
                var study=SixPrints.fire(p);
                if(study!=null && fits(from,study.at()) && lit(level,study.at()))
                    goals.add(new Goal(Stop.FIRE,study.at(),Optional.empty(),-46));
                if(mark!=null && fits(from,mark))fires(level,from,mark,3,goals,-35);
                fires(level,from,from,11,goals,0);
            }
        }
        var candidates=new ArrayList<Option>();
        for(var goal:goals){
            for(int d=1;d<=2;d++)for(var side:Direction.Plane.HORIZONTAL){
                var center=goal.anchor.relative(side,d);
                for(int y:new int[]{0,1,-1}){
                    var at=center.above(y);
                    if(!fits(from,at) || !RoadSurvey.clear(level,at)
                            || !level.getEntitiesOfClass(AbstractVillager.class,new AABB(at),v->v!=worker).isEmpty())continue;
                    if(goal.stop==Stop.FIRE && (y>0 || lit(level,at.below())))continue;
                    double score=goal.bias+Math.sqrt(at.distSqr(from))+2*Math.abs(y);
                    if(goal.stop==Stop.FIRE && !QuiltFire.floor(level,at))continue;
                    if(d==1 && goal.stop!=Stop.MARK)score+=2;
                    if(level.isRainingAt(at))score+=4;
                    candidates.add(new Option(goal,at,score));
                    break;
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(Option::score));
        int tried=0;
        for(var option:candidates){
            if(++tried>8)break;
            BlockPos stop=option.foot;
            var path=worker.getNavigation().createPath(stop,0);
            if(path==null || !path.canReach() || path.getNodeCount()>51 || path.getNodeCount()==0)continue;
            BlockPos via=path.getNodePos(path.getNodeCount()/2);
            if(from.distSqr(via)>RANGE*RANGE || via.distSqr(stop)>RANGE*RANGE)continue;
            var goal=option.goal;
            boolean shortWay=path.getNodeCount()<10 || !RoadSurvey.clear(level,via);
            var trail=new RoadTrail(goal.stop,shortWay?from:via,goal.host,Stage.WALK,level.getGameTime(),
                    from,shortWay,false,"");
            Place place=switch(goal.stop){
                case FIRE -> Place.FIRE;
                case INN -> Place.EAVES;
                case WAGON,MARK -> RoadSurvey.view(level,stop);
            };
            return new Route(new RoadSurvey.Site(stop,goal.anchor,place,0),trail);
        }
        return null;
    }

    static @Nullable BlockPos shelter(Mob worker,ServerLevel level){
        var origin=worker.blockPosition();
        if(!level.isRainingAt(origin) && RoadSurvey.clear(level,origin))return origin;
        var places=new ArrayList<BlockPos>();
        for(var pos:BlockPos.betweenClosed(origin.offset(-5,-1,-5),origin.offset(5,1,5))){
            if(!level.isLoaded(pos) || !RoadSurvey.clear(level,pos) || level.canSeeSky(pos.above()))continue;
            places.add(pos.immutable());
        }
        places.sort(Comparator.comparingDouble(origin::distSqr));
        int attempts=0;
        for(var at:places){
            if(++attempts>4)break;
            var path=worker.getNavigation().createPath(at,0);
            if(path!=null && path.canReach() && path.getNodeCount()<15)return at;
        }
        return null;
    }
}
