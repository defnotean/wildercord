package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static java.lang.Math.*;

/**
 * An off-duty colleague has walked over for a visit and offers to keep
 * the counter while its owner rests or eats. Each merchant retains their own
 * goods and ordinary trading controls. Neither keeps a chunk alive.
 * A restart preserves witnessed events and the road home, never a
 * reservation for a person who may no longer be there.
 */
final class CounterRelief {
    private enum Part { ASK, AGREED, AWAY, BACK, THANKS, WORD }
    static final int REST=200;
    private final UUID trader,friend;
    private final int limit;
    private final boolean lunch;
    private boolean fed;
    private final long start,sky;
    private Part part=Part.ASK;
    private long seenTrader,seenFriend,returnAt;
    private int slept;
    private PostNews.Note post;
    private final LeftWord message=new LeftWord();
    private CounterRelief(OathholdCitizen owner,OathholdCitizen helper,int span,boolean meal){
        trader=owner.getUUID();friend=helper.getUUID();
        start=seenTrader=seenFriend=owner.level().getGameTime();
        sky=owner.level().getOverworldClockTime();
        limit=span;lunch=meal;
        post=PostNews.witnessed(owner,PostNews.SEEN,"");
    }
    static boolean separate(CivicRoads.Home visitor,CivicRoads.Home host){
        return separate(visitor,host,host.sleep);
    }
    static boolean separate(CivicRoads.Home visitor,CivicRoads.Home host,CivicRoads.Walk route){
        if(visitor==host || visitor.lease() || host.lease() || visitor.visit.place!=CivicRoads.Place.COLLEAGUE ||
                visitor.visit.neighbour!=host.post || !visitor.role.equals(host.role))return false;
        var job=Archetype.ofId(host.role);
        if(!job.merchant || job.essential)return false;
        // A colleague at the head of the only stair would block the trip.
        for(int i=0;i<=route.last();i++)if(route.step(i)==visitor.visit.end())return false;
        return true;
    }
    static int span(CivicRoads.Home host,CityHours.Rhythm rhythm){
        int walk=(int)ceil((host.sleep.last()+3)/(.87*rhythm.speed()));
        for(int i=1;i<=host.sleep.last();i++)if(host.sleep.door(i) || host.sleep.stair(i))walk+=3;
        return 2*walk+REST+397;
    }
    static boolean fits(CityHours.Rhythm visitor,CityHours.Rhythm host,long sky,int span){
        return !visitor.essential() && !host.essential() && !visitor.authored() && !host.authored() &&
            !visitor.watch() && !host.watch() && visitor.free(sky) && !host.free(sky) &&
            span<=2200 && TwoLoaves.canBreak(visitor,sky,span) && TwoLoaves.canBreak(host,sky,span);
    }
    static boolean willing(int sympathy,int loyalty,LifeHistory.Tie helper,LifeHistory.Tie owner){
        return max(helper.fear(),owner.fear())<=7 && max(helper.resentment(),owner.resentment())<=9 &&
            sympathy+loyalty+min(32,helper.trust()+helper.affection())>=83;
    }
    private static boolean clear(OathholdCitizen c){
        var door=c.day().door();
        return c.ordinary() && c.day().hours()!=null && !c.calledOut() && c.guardCue()==0 && c.doorstep()==0 &&
            !c.isBaby() && !c.isPassenger() && !c.isOnFire() && c.hurtTime==0 && c.line()==0 &&
            (door==null || !door.talking() && !door.stroll.busy() && (door.arrangement()==null || !door.arrangement().active()));
    }
    static boolean offer(OathholdCitizen guest,OathholdCitizen host){
        var home=host.day();
        var day=guest.day();
        boolean meal=home.goal()==DUTY && home.needsLunch() && host.getHealth()>=host.getMaxHealth()*.48F;
        if(!meal && (home.goal()!=RECOVER || host.getHealth()>=host.getMaxHealth()*.48F && home.fatigue()<79))return false;
        if(home.relief!=null || day.relief!=null || day.goal()!=VISIT ||
                guest.getHealth()<guest.getMaxHealth()*.66F || !clear(host) || !clear(guest) ||
                !Knock.peaceful(host) || !Knock.peaceful(guest) || !host.freeForWork() || !guest.freeForWork() ||
                !PostNews.atPost(host) || guest.distanceToSqr(host)>8.41 || !guest.hasLineOfSight(host) ||
                day.hunger()>=68 || day.fatigue()>=77)return false;
        long sky=guest.level().getOverworldClockTime();
        int span;
        if(meal){
            span=LunchCover.budget(day.home(),day.hours(),home.home(),home.hours(),sky);
            if(span==0 || !separate(day.home(),home.home(),home.home().dinner))return false;
        }else{
            span=span(home.home(),home.hours());
            if(!fits(day.hours(),home.hours(),sky,span) || !separate(day.home(),home.home()))return false;
        }
        var previous=Life.history(host).last(Life.identity(guest),COVERED);
        if(previous!=null && guest.level().getGameTime()-previous.when()<CityHours.DAY)return false;
        if(!willing(Life.trait(guest,COMPASSION),Life.trait(guest,LOYALTY),Life.toward(guest,Life.identity(host)),
                Life.toward(host,Life.identity(guest))))return false;
        if(meal?!LunchCover.reachable(home):!home.bedReady())return false;
        var shift=new CounterRelief(host,guest,span,meal);
        home.relieve(shift);day.relieve(shift);
        String until=CityHours.clock(floorMod(sky+span,CityHours.DAY));
        speak(guest,host,PostNews.firstName(PostNews.fullName(host))+
            (meal?", get some lunch.":", go put your feet up.")+" I can cover until "+until+".");
        return true;
    }
    private static String reply(Archetype job){
        return switch(job){
            case FISHMONGER_SAILOR->"Thank you. Keep the cloth over the catch. Those gulls know me too well.";
            case BAKER_COOK->"I'd be grateful. Watch the little loaves. They go from gold to charcoal in a blink.";
            case BLACKSMITH->"If you're sure. Mind the tongs on the left. They're still hot.";
            case CLOTHIER_TAILOR->"If you would. Fold the silk back up. The light catches it here.";
            case ALCHEMIST_HERBALIST->"Thank you. Will you turn the mint over for me while it dries?";
            case CARPENTER_MASON->"If you would. Leave the glue covered. I've lost a whole pot that way.";
            case JEWELER_BANKER->"I owe you one. I'll count my till when I get back.";
            case SCHOLAR_SCRIBE->"Thank you. If anyone asks for me, slip a note under the ledger.";
            default->"Thank you. I won't keep you long.";
        };
    }
    private static void face(OathholdCitizen a,OathholdCitizen b){
        var delta=b.position().subtract(a.position());
        a.day().feet.look(delta.x,delta.z,.49F);
        a.getLookControl().setLookAt(b,42,25);
    }
    private static void speak(OathholdCitizen a,OathholdCitizen b,String words){
        face(a,b);face(b,a);a.triggerWorkSwing();
        if(a.level() instanceof ServerLevel l)for(var p:l.players()){
            if(p.distanceToSqr(a)>81 || p.isSpectator() || FolkTalk.inConversation(p) ||
                    Utterance.listening(p) || !p.hasLineOfSight(a))continue;
            Aside.to(p,a,a.neighbourName(),words,false);
        }
    }
    PostNews.Note owner(){return post;}
    String pass(UUID guest){
        String first=PostNews.firstName(post.name());
        return switch(message.take(guest)){
            case ACCEPTED->"If "+first+" gets back before I leave, I'll say you called. Just that, between us.";
            case ALREADY->"I haven't forgotten. I'll wait for "+first+" here.";
            case FULL->"I'm already keeping a message straight in my head. I'd hate to mix things up.";
        };
    }
    boolean minding(OathholdCitizen c){
        return friend.equals(c.getUUID()) && (part==Part.AWAY || part==Part.BACK);
    }
    boolean resting(OathholdCitizen c){return !lunch && trader.equals(c.getUUID()) && part==Part.AWAY;}
    Task task(OathholdCitizen c){
        if(friend.equals(c.getUUID()))return RELIEF;
        if(part==Part.AWAY)return lunch?DINNER:SLEEP;
        return part==Part.BACK?RECOVER:TALK;
    }
    void leaveKitchen(OathholdCitizen c,boolean ate){
        if(!lunch || !trader.equals(c.getUUID()) || part!=Part.AWAY)return;
        fed=ate;
        part=Part.BACK;
        c.day().relieve(this);
    }
    Task atCounter(){return part==Part.AWAY || part==Part.BACK?DUTY:TALK;}
    String word(){
        return "I'm minding the counter for "+post.name()+(lunch?" over lunch.":".")+" We agreed I'd stay until about "+
            CityHours.clock(floorMod(sky+limit,CityHours.DAY))+". I can serve you from my own stock.";
    }
    private @Nullable OathholdCitizen peer(ServerLevel l,UUID id){
        return l.getEntity(id) instanceof OathholdCitizen c && c.day().relief==this?c:null;
    }
    private void drop(OathholdCitizen c){
        if(c.day().relief==this)c.day().handBack(friend.equals(c.getUUID()));
    }
    void cancel(OathholdCitizen c){
        drop(c);
        if(c.level() instanceof ServerLevel l){
            var other=peer(l,trader.equals(c.getUUID())?friend:trader);
            if(other!=null)drop(other);
        }
    }
    private boolean safe(OathholdCitizen a,OathholdCitizen b){
        return a.isAlive() && b.isAlive() && clear(a) && clear(b) && Knock.peaceful(b) &&
            (a.isSleeping()?resting(a) && a.day().home().bed(a.workplace()).equals(a.getSleepingPos().orElse(null)):
                Knock.peaceful(a)) &&
            b.position().distanceToSqr(Vec3.atBottomCenterOf(a.workplace()))<8.41 &&
            b.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(b.day().home().origin(b.workplace()),
                b.day().home().visit.end())))<1.69 &&
            b.getHealth()>=b.getMaxHealth()*.66F;
    }
    void tick(ServerLevel l,OathholdCitizen c){
        var now=l.getGameTime();
        var date=l.getOverworldClockTime();
        if(now<start || now-start>limit || date<sky || date-sky>limit ||
                now-seenTrader>6 || now-seenFriend>6){cancel(c);return;}
        // Both sides need to be ticking. Only the shopkeeper moves
        // the shared clock forward, independent of entity tick order.
        if(friend.equals(c.getUUID())){
            seenFriend=now;
            return;
        }
        seenTrader=now;
        var other=peer(l,friend);
        if(other==null || !safe(c,other)){cancel(c);return;}
        if(part==Part.AWAY){
            if(lunch){
                if(now%29==0 && !LunchCover.open(c.day()))leaveKitchen(c,false);
                return;
            }
            if(c.isSleeping()){
                if(++slept>=REST){
                    c.heal(2);
                    part=Part.BACK;
                    c.stopSleeping();
                    c.day().feet.loseWay();
                    c.day().relieve(this);
                }
            }else if(slept>0 || now%17==0 && !c.day().bedReady())cancel(c);
            return;
        }
        if(part==Part.BACK && !PostNews.atPost(c))return;
        if(!PostNews.atPost(c) || !c.hasLineOfSight(other) || c.distanceToSqr(other)>8.41){cancel(c);return;}
        if(!c.freeForWork() || !other.freeForWork())return;
        face(c,other);face(other,c);
        if(part==Part.ASK && now-start>=74){
            speak(c,other,reply(c.archetype()));
            part=Part.AGREED;
            returnAt=now;
        }else if(part==Part.AGREED && now-returnAt>=86){
            if(now-start>255 || (lunch?!LunchCover.reachable(c.day()):!c.day().bedReady())){cancel(c);return;}
            part=Part.AWAY;
            c.day().relieve(this);
            post=PostNews.witnessed(c,PostNews.COVER,PostNews.fullName(other));
            PostNews.announce(c,PostNews.COVER,other);
        }else if(part==Part.BACK){
            part=Part.THANKS;returnAt=now;
            if(fed)c.day().backAfterLunch();
            if(!lunch || fed)Life.remember(c,other,COVERED,lunch?"the lunch shift":"the counter");
            Life.remember(other,c,RETURN,fed?"back from lunch":"back at the counter");
            PostNews.announce(c,PostNews.RETURNED,other);
            speak(c,other,!lunch?"I can take it from here. Next time you need a hand, come find me.":
                fed?"I actually finished my lunch while it was fresh. Thanks. I'll take it from here.":
                "I came back empty-handed. Thanks for giving me the chance.");
        }else if(part==Part.THANKS && now-returnAt>=74){
            if(message.deliver(c,other,lunch)){
                part=Part.WORD;returnAt=now;
                speak(other,c,"One more thing, just for you. Someone called in while you were away.");
                return;
            }
            speak(other,c,lunch?"I'll leave you to it, then. I ought to be getting back.":
                    "I'll remember that. Take it easy on the way home.");
            cancel(c);
        }else if(part==Part.WORD && now-returnAt>=48)cancel(c);
    }
}
