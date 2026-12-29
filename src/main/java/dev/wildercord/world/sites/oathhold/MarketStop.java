package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static java.lang.Math.*;

/** A job title alone is not a service. Look for an actual open
 * counter, a colleague in the doorway, or a working performer. */
record MarketStop(Stop kind,UUID target,String name,MarketPath.Spot place,CivicRoads.Walk path,int stay) {
    private record Nearby(OathholdCitizen host,Stop kind,int score) {}
    private static @Nullable Stop offer(OathholdCitizen person){
        if(!person.isAlive() || !person.freeForWork() || person.hurtTime!=0 || person.isOnFire() ||
                person.isBaby() || person.calledOut() || person.day().relief!=null ||
                person.day().road()!=0 || person.day().goal()!=CityHours.Task.DUTY ||
                person.day().door()!=null && person.day().door().talking())return null;
        if(person.company!=null)return person.workplace().closerToCenterThan(person.position(),4.1)?STAGE:null;
        if(!PostNews.atPost(person))return null;
        var tray=person.atSteamer();
        if(tray!=null && tray.part()==Teahouse.Part.TEA)return TEA;
        var sill=person.atSill();
        if(sill!=null){
            if(sill.job()==SillFolk.Job.TEA)return TEA;
            if(sill.job()==SillFolk.Job.BREAD)return BREAD;
        }
        var hall=person.atMarket();
        if(hall!=null && hall.role()==MarketHand.Role.SELLER)return WINDOW;
        if(person.errand()!=null && person.errand().keeper() &&
                LaneTrip.act(person.walkAbout())==LaneTrip.Act.COUNTER){
            return switch(LaneTrip.craft(person.walkAbout())){
                case BAKERS->BREAD;
                case HERBS->TEA;
                default->WINDOW;
            };
        }
        if(!person.ordinary() || person.archetype().essential)return null;
        if(person.archetype()==OathholdCitizenRules.Archetype.BAKER_COOK)return BREAD;
        return person.archetype().merchant?WINDOW:COMPANY;
    }
    @Nullable OathholdCitizen host(ServerLevel l,OathholdCitizen visitor){
        if(kind==BENCH)return visitor;
        if(!(l.getEntity(target) instanceof OathholdCitizen person) || offer(person)!=kind)return null;
        double range=kind==STAGE?13:3.1;
        return person.distanceToSqr(visitor)<=range*range && visitor.hasLineOfSight(person)?person:null;
    }
    static @Nullable MarketStop choose(AfterWork day,BlockPos base,int room){
        var p=day.actor;
        var h=day.home();
        int salt=day.hours().salt(p.level().getOverworldClockTime());
        var likes=new MarketHours.Wish(day.hunger(),day.fatigue(),Life.trait(p,CURIOSITY),
            Life.trait(p,PLAYFULNESS),Life.trait(p,SOCIABILITY),salt,day.marketMoney());
        var inEarshot=p.level().getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(24,1.25,24),
            c->c!=p && c.day().home()!=null && c.workplace().getY()==p.workplace().getY() &&
                c.day().home().origin(c.workplace()).equals(base));
        var prospects=new ArrayList<Nearby>();
        int regular=h.visit.neighbour;
        for(var other:inEarshot){
            var kind=offer(other);
            if(kind==null)continue;
            int distance=p.workplace().distManhattan(other.workplace());
            if(distance>30 || distance<3 && kind!=STAGE)continue;
            var post=other.day().home().post;
            var toward=Life.toward(p,Life.identity(other));
            if(kind==COMPANY && post!=regular)continue;
            int value=likes.value(kind,post,distance,post==regular,toward);
            if(value!=Integer.MIN_VALUE)prospects.add(new Nearby(other,kind,value));
        }
        if(likes.sit() || prospects.isEmpty())prospects.add(new Nearby(p,BENCH,
            5+day.fatigue()+floorMod(CityHours.mix(salt^h.post),27)));
        prospects.sort(Comparator.comparingInt(Nearby::score).reversed());
        int attempts=0,checked=0;
        for(var option:prospects){
            if(++checked>6 || attempts>=3)break;
            var host=option.host;
            var at=host.workplace();
            var place=switch(option.kind){
                case STAGE->MarketPath.watch(p,at,likes.sit(),salt);
                case BENCH->MarketPath.nearby(p,at,salt);
                default->MarketPath.counter(p,at);
            };
            if(place==null || place.stop().equals(p.workplace()))continue;
            if(inEarshot.stream().anyMatch(other->other.day().market!=null &&
                    other.day().market.claims(place,host)))continue;
            attempts++;
            var path=MarketPath.find(p,base,place.stop());
            if(path==null || path.last()<2)continue;
            int spare=room-2*CivicCommute.walk(path,0,day.hours().pace())-64;
            if(spare<90)continue;
            var name=PostNews.firstName(PostNews.fullName(host));
            return new MarketStop(option.kind,host.getUUID(),name,place,path,min(spare,likes.linger(option.kind)));
        }
        return null;
    }
}
