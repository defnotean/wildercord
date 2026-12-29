package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.folk.Life;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static java.lang.Math.*;

/** A loaf paid for on a break can go upstairs with the buyer.
 * Only a real meeting can produce the two halves of an invitation.
 * A later calendar date alone can never consume or transfer food. */
record LastHeel(long ticket,long bought,long evening,long until,
                int mark,boolean buyer,UUID other,String name,UUID adviser,int state) {
    static final int OWN=0,LOOK=1,MEET=2,SHARED=3,ALONE=4,MISSED=5;
    static final Codec<LastHeel> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.LONG.fieldOf("token").forGetter(LastHeel::ticket),
        Codec.LONG.fieldOf("bought").forGetter(LastHeel::bought),
        Codec.LONG.fieldOf("evening").forGetter(LastHeel::evening),
        Codec.LONG.fieldOf("latest").forGetter(LastHeel::until),
        Codec.intRange(1,MASK).fieldOf("paving").forGetter(LastHeel::mark),
        Codec.BOOL.fieldOf("buyer").forGetter(LastHeel::buyer),
        UUIDUtil.CODEC.fieldOf("other").forGetter(LastHeel::other),
        Codec.string(0,80).fieldOf("name").forGetter(LastHeel::name),
        UUIDUtil.CODEC.fieldOf("guest").forGetter(LastHeel::adviser),
        Codec.intRange(OWN,MISSED).fieldOf("progress").forGetter(LastHeel::state)
    ).apply(i,LastHeel::new));

    boolean pending(){return state<=MEET;}
    boolean busy(long sky){return pending() || sky<=until;}
    boolean reserved(){return buyer && pending();}
    boolean tonight(long sky){return sky>=evening && sky<=until && state!=MISSED;}
    boolean valid(Home room){
        if(room==null || room.lease() || evening<=bought || until<=evening || until-bought>CityHours.DAY ||
                (!buyer || state==MEET || state==SHARED) && (other.equals(NONE) || name.isBlank()))return false;
        var road=room.sleep;
        for(int i=road.last();i>=max(0,road.last()-9);i--)if(road.step(i)==mark && flat(room,i))return true;
        return false;
    }
    boolean matches(@Nullable LastHeel peer,UUID self,UUID there){
        return state==MEET && peer!=null && peer.state==MEET && ticket==peer.ticket && buyer!=peer.buyer &&
            other.equals(there) && peer.other.equals(self) && until==peer.until;
    }
    LastHeel finish(int result){
        return new LastHeel(ticket,bought,evening,until,mark,buyer,other,name,adviser,result);
    }
    LastHeel advice(UUID player,boolean offer){
        if(!buyer || !adviser.equals(NONE) || state!=LOOK && state!=OWN)return this;
        return new LastHeel(ticket,bought,evening,until,mark,true,NONE,"",player,offer?LOOK:OWN);
    }
    static long bell(CityHours.Rhythm hours,long sky){
        return sky-hours.phase(sky)+hours.wakeful()-672;
    }
    static int homeward(Home room,CityHours.Rhythm hours){
        return CivicCommute.walk(room.sleep,0,hours.pace());
    }
    static boolean flat(Home room,int k){
        var road=room.sleep;
        return k>0 && y(room.pillow)==y(road.step(k)) && !road.stair(k) && !road.door(k) && !road.slab(k);
    }
    record Landing(int mine,int theirs){}
    private static boolean passed(Walk route,int mark){
        for(int i=route.last();i>=max(0,route.last()-12);i--)if(route.step(i)==mark)return true;
        return false;
    }
    static @Nullable Landing landing(Home a,Home b){
        if(a==b || a.lease() || b.lease() || y(a.pillow)!=y(b.pillow) ||
                abs(x(a.pillow)-x(b.pillow))+abs(z(a.pillow)-z(b.pillow))>14)return null;
        // Keep the shared corridor open. Both parties must already
        // have turned onto separate branches of the last landing.
        var left=a.sleep;
        var right=b.sleep;
        for(int i=left.last();i>=max(1,left.last()-9);i--){
            if(!flat(a,i))continue;
            int m=left.step(i);
            if(passed(right,m))continue;
            for(int j=right.last();j>=max(1,right.last()-9);j--){
                if(!flat(b,j))continue;
                int n=right.step(j);
                if(passed(left,n) || abs(x(m)-x(n))>1 || abs(z(m)-z(n))>1)continue;
                return new Landing(m,n);
            }
        }
        return null;
    }
    static @Nullable LastHeel bring(AfterWork day,long sky){
        var h=day.home();
        var clock=day.hours();
        if(h==null || clock==null || !flat(h,h.sleep.last()) || !clock.commute().personal())return null;
        long bell=bell(clock,sky);
        if(bell<=sky+240)return null;
        var p=day.actor;
        boolean look=Life.trait(p,COMPASSION)+Life.trait(p,SOCIABILITY)>94 && day.hunger()<65;
        return new LastHeel(p.getRandom().nextLong(),sky,bell,bell+homeward(h,clock)+565,
            h.sleep.end(),true,NONE,"",NONE,look?LOOK:OWN);
    }
    static long close(Home a,CityHours.Rhythm left,Home b,CityHours.Rhythm right,long sky){
        if(!left.commute().personal() || !right.commute().personal())return 0;
        long first=bell(left,sky),second=bell(right,sky);
        if(min(first,second)<sky+268)return 0;
        long x=first+homeward(a,left),z=second+homeward(b,right);
        return abs(x-z)>281?0:max(x,z)+569;
    }
    static boolean ready(AfterWork day){
        var p=day.actor;
        var door=day.door();
        return p.ordinary() && !p.archetype().essential && p.freeForWork() && Knock.peaceful(p) && !p.isBaby() &&
            !p.calledOut() && !p.isOnFire() && p.getHealth()>=p.getMaxHealth()*.62F && day.relief==null &&
            day.hours()!=null && day.hours().commute().personal() && day.table==null &&
            (door==null || !door.talking() && !door.stroll.busy() &&
                (door.arrangement()==null || !door.arrangement().active()));
    }
    static boolean free(AfterWork day){
        return day.question==null && day.actor.doorstep()==0 && ready(day);
    }
    private boolean ask(AfterWork day,AfterWork peer,long sky){
        var p=day.actor;
        var q=peer.actor;
        if(p==q || !free(peer) || peer.supper!=null && peer.supper.busy(sky) ||
                peer.goal()!=CityHours.Task.DUTY || !PostNews.atPost(q) || p.distanceToSqr(q)>15 ||
                abs(p.getY()-q.getY())>.55 || !p.hasLineOfSight(q) || !q.hasLineOfSight(p))return false;
        var a=day.home();
        var b=peer.home();
        if(!a.origin(p.workplace()).equals(b.origin(q.workplace())))return false;
        var feeling=Life.toward(q,Life.identity(p));
        var trust=Life.toward(p,Life.identity(q));
        if(a.visit.neighbour!=b.post && b.visit.neighbour!=a.post && !trust.warm() ||
                feeling.fear()>6 || feeling.resentment()>8 || trust.fear()>6 || trust.resentment()>8 ||
                !feeling.open() && Life.trait(q,INDEPENDENCE)>80 && Life.trait(q,SOCIABILITY)<42)return false;
        var place=landing(a,b);
        if(place==null)return false;
        long latest=close(a,day.hours(),b,peer.hours(),sky);
        if(latest==0 || latest-bought>CityHours.DAY)return false;
        var mine=new LastHeel(ticket,bought,evening,latest,place.mine,true,q.getUUID(),
            PostNews.firstName(PostNews.fullName(q)),adviser,MEET);
        var theirs=new LastHeel(ticket,bought,bell(peer.hours(),sky),latest,place.theirs,false,p.getUUID(),
            PostNews.firstName(PostNews.fullName(p)),NONE,MEET);
        if(!mine.valid(a) || !theirs.valid(b))return false;
        new CounterAsk(day,peer,this,mine,theirs);
        return true;
    }
    void invite(AfterWork day){
        var p=day.actor;
        long sky=p.level().getOverworldClockTime();
        if(state!=LOOK || sky<bought || evening-sky<268 || !free(day) || TwoLoaves.loaves(p.getInventory())<1)return;
        var known=day.home().friend();
        var post=known==null?null:at(day.home().origin(p.workplace()),known.post);
        var group=p.level().getEntitiesOfClass(OathholdCitizen.class,p.getBoundingBox().inflate(4,1,4),
            q->q!=p && q.ordinary() && q.day().home()!=null);
        if(post!=null)for(var q:group)if(q.workplace().equals(post) && ask(day,q.day(),sky))return;
        int n=0;
        for(var q:group)if(++n>5 || !q.workplace().equals(post) && ask(day,q.day(),sky))return;
    }
    String answer(){
        return switch(state){
            case OWN->"I'm taking the loaf home. It's going to be a quiet supper.";
            case LOOK->"I was going to ask someone on my landing. We haven't crossed paths yet.";
            case MEET->name+" said yes. We're meeting upstairs after work.";
            case SHARED->name+" took the heel. We left a trail of crumbs between our doors.";
            case ALONE->name.isEmpty()?"I had the loaf to myself. I saved the best bit for last.":
                "I waited for "+name+" with the loaf. I ended up eating alone.";
            default->"We never sat down together. Something got in the way.";
        };
    }
}
