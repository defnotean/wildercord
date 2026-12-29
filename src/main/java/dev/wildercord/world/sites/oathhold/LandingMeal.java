package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.BreadPass.Turn.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.LastHeel.*;
import static java.lang.Math.*;

/** Both people must stand in their own doorway. The exchange is local,
 * short-lived and interruptible. The saved plan changes at contact,
 * in the same tick in which the actual loaf leaves its owner's bag. */
final class LandingMeal {
    private static final int REPLY=88,PASS=171,BITE=PASS+BreadPass.CONTACT,END=PASS+BreadPass.END;
    private final UUID first,second;
    private final long start,ticket;
    private LandingMeal(AfterWork left,AfterWork right,long now){
        first=left.actor.getUUID();second=right.actor.getUUID();
        ticket=left.supper.ticket();start=now;
        left.table=right.table=this;
        face(left,right);face(right,left);
        turn(left,right,now,false);
        say(left,"I nearly ate the whole thing on the stairs.");
    }
    private static void turn(AfterWork from,AfterWork to,long now,boolean pass){
        from.actor.doorstep(BreadPass.cue(to.actor.getId(),now,pass?OFFER:SPEAK));
        to.actor.doorstep(BreadPass.cue(from.actor.getId(),now,pass?ACCEPT:LISTEN));
    }
    static void say(AfterWork who,String line){
        var actor=who.actor;
        if(!(actor.level() instanceof ServerLevel l) || Utterance.speaking(actor))return;
        for(var p:l.players())if(p.distanceToSqr(actor)<81 && !p.isSpectator() &&
                !FolkTalk.inConversation(p) && !Utterance.listening(p) && p.hasLineOfSight(actor))
            Aside.to(p,actor,actor.neighbourName(),line,false);
    }
    private static void face(AfterWork day,AfterWork other){
        var p=day.actor;
        var q=other.actor;
        var toward=q.position().subtract(p.position());
        p.getNavigation().stop();
        day.feet.look(toward.x,toward.z,.43F);
        p.getLookControl().setLookAt(q,37,17);
        p.showTask(TALK);
    }
    private static boolean here(AfterWork day){
        var p=day.actor;
        if(day.supper==null || day.road()!=1 || day.goal()!=SLEEP && day.goal()!=SUPPER ||
                !p.onGround() || !p.freeForWork() || !Knock.peaceful(p) || p.calledOut() ||
                p.isOnFire() || day.relief!=null || day.home()==null)return false;
        var at=CivicRoads.at(day.home().origin(p.workplace()),day.supper.mark());
        var gap=Vec3.atBottomCenterOf(at).subtract(p.position());
        return gap.horizontalDistanceSqr()<.041 && abs(gap.y)<.22;
    }
    private static boolean together(AfterWork a,AfterWork b){
        return here(a) && here(b) && a.actor.hasLineOfSight(b.actor) && b.actor.hasLineOfSight(a.actor) &&
            BreadPass.inReach(a.actor.position().subtract(b.actor.position()));
    }
    private static @Nullable AfterWork peer(ServerLevel l,AfterWork day){
        var plan=day.supper;
        return plan!=null && l.getEntity(plan.other()) instanceof OathholdCitizen q?q.day():null;
    }
    private static void free(AfterWork day){
        day.table=null;
        day.seatedSince=0;
        day.actor.doorstep(0);
        day.feet.loseWay();
    }
    private static void cancel(AfterWork day){
        if(day.supper!=null && day.supper.state()==MEET){
            day.supper=day.supper.finish(day.supper.buyer()?OWN:MISSED);
        }
        free(day);
    }
    void tick(ServerLevel l,AfterWork day){
        var match=peer(l,day);
        long age=l.getGameTime()-start;
        if(match==null || match.table!=this || !together(day,match) || day.supper.ticket()!=ticket ||
                match.supper.ticket()!=ticket || !day.supper.tonight(l.getOverworldClockTime()) ||
                !match.supper.tonight(l.getOverworldClockTime()) || age<0 || age>=END+59){
            if(match!=null && match.table==this)cancel(match);
            cancel(day);
            return;
        }
        if(!first.equals(day.actor.getUUID()))return;
        if(age<END){
            face(day,match);face(match,day);
            if(age==REPLY){
                turn(match,day,l.getGameTime(),false);
                say(match,"Nearly? I found a trail of crumbs. Hand over my end.");
            }
            if(age==PASS)turn(day,match,l.getGameTime(),true);
            if(age==BITE){
                if(!day.supper.matches(match.supper,first,second) ||
                        !BreadPass.matched(day.actor.doorstep(),match.actor.doorstep(),
                            day.actor.getId(),match.actor.getId()) || !day.consumeLoaf()){
                    cancel(day);cancel(match);return;
                }
                day.supper=day.supper.finish(LastHeel.SHARED);
                match.supper=match.supper.finish(LastHeel.SHARED);
                day.portion(22);
                match.portion(21);
                Life.remember(day.actor,match.actor,KEPT,"the heel upstairs");
                Life.remember(match.actor,day.actor,FED,"the heel upstairs");
                if(!day.supper.adviser().equals(dev.wildercord.folk.LifeHistory.NONE))
                    Life.remember(day.actor,day.supper.adviser(),KEPT,"the heel with "+day.supper.name(),match.actor,1);
            }
        }else if(age==END){
            day.actor.doorstep(0);match.actor.doorstep(0);
            day.actor.showTask(SUPPER);match.actor.showTask(SUPPER);
        }
    }
    /** A late arrival, a closed door or a clock skip never counts as
     * company. Eat one's own bread, if any, or continue to bed. */
    static boolean pause(ServerLevel l,AfterWork day,long now){
        if(day.table!=null)return true;
        var plan=day.supper;
        if(plan==null || !plan.pending() || !plan.tonight(l.getOverworldClockTime()) || !here(day))return false;
        if(day.seatedSince==0 || day.seatedSince>now)day.seatedSince=now;
        long t=now-day.seatedSince;
        day.actor.getNavigation().stop();
        if(plan.state()==MEET && t<480){
            var other=peer(l,day);
            if(other!=null && other.table==null && plan.matches(other.supper,day.actor.getUUID(),other.actor.getUUID()) &&
                    other.supper.tonight(l.getOverworldClockTime()) && together(day,other) &&
                    day.actor.doorstep()==0 && other.actor.doorstep()==0){
                var owner=plan.buyer()?day:other;
                if(TwoLoaves.loaves(owner.actor.getInventory())>0)
                    new LandingMeal(owner,owner==day?other:day,now);
            }else day.actor.showTask(WATCH);
            return true;
        }
        if(!plan.buyer()){cancel(day);return false;}
        if(t<(plan.state()==MEET?552:72)){
            day.actor.showTask(SUPPER);return true;
        }
        if(day.consumeLoaf()){
            day.portion(43);
            day.supper=plan.finish(ALONE);
        }else day.supper=plan.finish(MISSED);
        day.seatedSince=0;
        day.feet.loseWay();
        return false;
    }
}
