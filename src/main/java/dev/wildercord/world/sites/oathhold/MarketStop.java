package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static java.lang.Math.*;

/** A job title alone is not a service. Look for an actual open
 * counter, a colleague in the doorway, or a working performer. */
record MarketStop(Stop kind,UUID target,String name,MarketPath.Spot place,CivicRoads.Walk path,int stay) {
    private record Nearby(OathholdCitizen host,Stop kind,int score) {}
    /** The side window is a different address from the keeper's home.
     * Leave the opposite station clear for a signed order. */
    static @Nullable BlockPos window(LaneTrip trip,BlockPos home,Vec3 feet,long cue,long tick,long sky){
        if(!trip.keeper() || !LaneTrip.open(sky) || trip.phase(tick)>=LaneTrip.TEA ||
                LaneTrip.act(cue)!=LaneTrip.Act.COUNTER || !LaneTrip.seller(cue))return null;
        var lane=trip.lane(tick);
        if(LaneTrip.craft(cue)!=lane.trade())return null;
        var spot=trip.standingAt(home,lane);
        return Vec3.atBottomCenterOf(spot).distanceToSqr(feet)<.41?spot:null;
    }
    private static BlockPos front(OathholdCitizen host){
        var trip=host.errand();
        return trip==null?host.workplace():trip.standingAt(host.workplace(),trip.lane(host.level().getGameTime()));
    }
    static boolean publicPlace(LaneTrip trip,BlockPos home,BlockPos place,long tick){
        var booth=trip.lane(tick);
        return !place.equals(trip.spot(home,booth,2,-1)) && !place.equals(trip.spot(home,booth,2,0));
    }
    private static boolean visible(OathholdCitizen observer,MarketPath.Spot from,OathholdCitizen to){
        var l=observer.level();
        var eye=from.here().add(0,observer.getEyeHeight(),0);
        var there=to.getEyePosition();
        var a=BlockPos.containing(eye);
        var b=BlockPos.containing(there);
        // No more than one chunk boundary per axis across a stall or stage.
        if(!l.hasChunkAt(new BlockPos(a.getX(),a.getY(),b.getZ())) ||
                !l.hasChunkAt(new BlockPos(b.getX(),b.getY(),a.getZ())))return false;
        return l.clip(new ClipContext(eye,there,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,observer))
            .getType()==HitResult.Type.MISS;
    }
    private static @Nullable Stop offer(OathholdCitizen person){
        if(!person.isAlive() || !person.freeForWork() || person.hurtTime!=0 || person.isOnFire() ||
                person.isBaby() || person.calledOut() || person.day().relief!=null ||
                person.day().road()!=0 || person.day().goal()!=CityHours.Task.DUTY ||
                person.day().door()!=null && person.day().door().talking())return null;
        if(person.company!=null)return person.workplace().closerToCenterThan(person.position(),4.1)?STAGE:null;
        var trip=person.errand();
        if(trip!=null){
            var l=person.level();
            if(WindowCall.of(person)!=null || window(trip,person.workplace(),person.position(),
                    person.walkAbout(),l.getGameTime(),l.getOverworldClockTime())==null)return null;
            return switch(LaneTrip.craft(person.walkAbout())){
                case BAKERS->BREAD;
                case HERBS->TEA;
                default->WINDOW;
            };
        }
        if(!PostNews.atPost(person))return null;
        var tray=person.atSteamer();
        if(tray!=null && person.lighting() && tray.part()==Teahouse.Part.TEA)return TEA;
        var sill=person.atSill();
        if(sill!=null){
            if(sill.buyer() || !person.lighting() || BehindTheCurtain.company(sill))return null;
            if(sill.job()==SillFolk.Job.TEA)return TEA;
            if(sill.job()==SillFolk.Job.BREAD)return BREAD;
        }
        var hall=person.atMarket();
        if(hall!=null && person.lighting() && hall.role()==MarketHand.Role.SELLER)return WINDOW;
        if(!person.ordinary() || person.archetype().essential)return null;
        if(person.archetype()==OathholdCitizenRules.Archetype.BAKER_COOK)return BREAD;
        return person.archetype().merchant?WINDOW:COMPANY;
    }
    @Nullable OathholdCitizen host(ServerLevel l,OathholdCitizen visitor){
        if(kind==BENCH)return visitor;
        if(!(l.getEntity(target) instanceof OathholdCitizen person) || !person.isAlive())return null;
        if(person.day().question!=null && person.day().question!=visitor.day().question)return null;
        if(!inConversation(person,visitor) && offer(person)!=kind)return null;
        double range=kind==STAGE?13:3.1;
        return person.distanceToSqr(visitor)<=range*range && visitor.hasLineOfSight(person)?person:null;
    }
    boolean inConversation(OathholdCitizen host,OathholdCitizen visitor){
        return kind==COMPANY && target.equals(host.getUUID()) && host.day().door()!=null &&
            host.day().door().receiving(visitor);
    }
    /** A seat has an approach as well as a stair. A reader coming the
     * other way may be outside the visitor's initial social search. */
    static boolean claimed(OathholdCitizen guest,MarketPath.Spot place,OathholdCitizen host){
        var near=new net.minecraft.world.phys.AABB(place.stop()).inflate(36,3,36);
        return !guest.level().getEntitiesOfClass(OathholdCitizen.class,near,
            other->other!=guest && other.isAlive() && other.day().market!=null
                && other.day().market.claims(place,host)).isEmpty();
    }
    record Offer(@Nullable MarketStop stop,boolean busy){}
    static Offer choose(AfterWork day,BlockPos base,int room){
        var p=day.actor;
        var h=day.home();
        int salt=day.hours().salt(p.level().getOverworldClockTime());
        var likes=new MarketHours.Wish(day.hunger(),day.fatigue(),Life.trait(p,CURIOSITY),
            Life.trait(p,PLAYFULNESS),Life.trait(p,SOCIABILITY),salt,day.marketMoney());
        var inEarshot=p.level().getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(24,1.25,24),
            c->c!=p && c.day().home()!=null && c.workplace().getY()==p.workplace().getY() &&
                c.day().home().origin(c.workplace()).equals(base));
        var prospects=new ArrayList<Nearby>();
        var again=ReturnVisit.recall(Life.history(p),p.level().getGameTime(),null,null);
        int regular=h.visit.neighbour;
        boolean busy=false;
        if(day.goal()!=CityHours.Task.READ)for(var other:inEarshot){
            if(other.day().question!=null){busy=true;continue;}
            var kind=offer(other);
            if(kind==null){
                var lane=other.errand();
                if(other.day().home().post==regular || lane!=null && lane.keeper() &&
                    LaneTrip.open(p.level().getOverworldClockTime()))busy=true;
                continue;
            }
            int distance=p.workplace().distManhattan(front(other));
            if(distance>30 || distance<3 && kind!=STAGE)continue;
            var post=other.day().home().post;
            var toward=Life.toward(p,Life.identity(other));
            if(kind==COMPANY && post!=regular)continue;
            int value=likes.value(kind,post,distance,post==regular,toward);
            if(value!=Integer.MIN_VALUE)
                prospects.add(new Nearby(other,kind,value+(again==null?0:again.bonus(kind,other.getUUID()))));
        }
        int page=again==null?0:again.bonus(BENCH,p.getUUID());
        if(page>0 || likes.sit() || prospects.isEmpty())prospects.add(new Nearby(p,BENCH,
            5+day.fatigue()+floorMod(CityHours.mix(salt^h.post),27)+page));
        prospects.sort(Comparator.comparingInt(Nearby::score).reversed());
        int attempts=0,checked=0;
        for(var option:prospects){
            if(++checked>6 || attempts>=3)break;
            var host=option.host;
            var at=front(host);
            var trip=host.errand();
            long now=p.level().getGameTime();
            var places=switch(option.kind){
                case STAGE->MarketPath.watch(p,at,likes.sit(),salt);
                case BENCH->MarketPath.benches(p,at,salt);
                default->MarketPath.counter(at,p.position(),q->(trip==null ||
                    publicPlace(trip,host.workplace(),q,now)) && MarketPath.place(p,q));
            };
            if(again!=null && again.kind()==option.kind && (option.kind==BENCH ||
                    again.host().equals(host.getUUID())))
                places.sort(Comparator.comparingInt(q->again.place().equals(q.seat())?0:1));
            // A seat behind a partition or a blocked approach on one
            // side of the counter shouldn't cancel the whole outing.
            int tried=0;
            for(var place:places){
                if(attempts>=3 || tried>=2 && checked<prospects.size())break;
                if(place.stop().equals(p.workplace()) || host!=p && !visible(p,place,host))continue;
                if(place.seated()?claimed(p,place,host):inEarshot.stream().anyMatch(other->other.day().market!=null &&
                        other.day().market.claims(place,host))){
                    busy=true;continue;
                }
                attempts++;tried++;
                var path=MarketPath.find(p,base,place.stop());
                if(path==null || path.last()<(option.kind==BENCH?1:2))continue;
                int walk=CivicCommute.walk(path,0,day.hours().pace());
                int spare=room-2*walk-64;
                if(trip!=null)spare=min(spare,LaneTrip.TEA-trip.phase(now)-walk-17);
                if(spare<90)continue;
                var name=PostNews.firstName(PostNews.fullName(host));
                return new Offer(new MarketStop(option.kind,host.getUUID(),name,place,path,
                    min(spare,likes.linger(option.kind))),false);
            }
        }
        return new Offer(null,busy);
    }
}
