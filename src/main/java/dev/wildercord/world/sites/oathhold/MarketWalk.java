package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static java.lang.Math.*;

/** One walker owns the clock and route. A choice never completes the
 * errand itself. Payment, a rest and a meeting require actual arrival.
 * On a reload only the obligation to walk home survives. */
final class MarketWalk {
    private final AfterWork day;
    private final OathholdCitizen p;
    private final BlockPos origin;
    private final @Nullable MarketStop stop;
    private final long begun,deadline,untilSky;
    private final boolean betweenErrands;
    private CivicRoads.@Nullable Walk route;
    private boolean returning,reverse=true,seenLeaving,ready,served;
    private boolean fresh,invited;
    private long retry,cue;
    private int approach,held,leaving,absent;
    private @Nullable UUID together;
    private int advice;
    private @Nullable ReadingDesk desk;
    private @Nullable OpenPage page;

    private MarketWalk(AfterWork day,BlockPos origin,@Nullable MarketStop stop,int room){
        this.day=day;
        this.origin=origin;
        this.stop=stop;
        betweenErrands=stop!=null && stop.kind()==BENCH && day.goal()==RECOVER;
        p=day.actor;
        begun=p.level().getGameTime();
        int walk=stop==null?0:CivicCommute.walk(stop.path(),0,day.hours().pace());
        deadline=begun+room-walk-27;
        untilSky=p.level().getOverworldClockTime()+room-walk-27;
        returning=stop==null;
        route=returning?null:stop.path();
        if(stop!=null && stop.kind()==BENCH){
            desk=ReadingDesk.find(day,origin,stop,room);
            if(desk!=null)route=desk.visit();
        }
        day.feet.loseWay();
    }
    static MarketWalk returning(AfterWork day,BlockPos origin){
        return new MarketWalk(day,origin,null,0);
    }
    static @Nullable MarketWalk start(AfterWork day,BlockPos base,MarketStop stop,int room){
        var visit=new MarketWalk(day,base,stop,room);
        // A library regular will take the familiar walk instead if
        // there's no book nearby or the local desk is already taken.
        return day.goal()==READ && visit.desk==null?null:visit;
    }
    private boolean secure(){
        return Knock.peaceful(p) && p.hurtTime==0 && !p.calledOut() && p.guardCue()==0 &&
            !p.isOnFire() && !p.isPassenger() && p.getHealth()>=p.getMaxHealth()*.66F;
    }
    static boolean available(AfterWork day){
        var person=day.actor;
        var door=day.door();
        return day.relief==null && day.question==null && person.ordinary() && person.freeForWork() && person.onGround() &&
            person.level() instanceof ServerLevel && !person.level().isRaining() &&
            person.position().distanceToSqr(Vec3.atBottomCenterOf(person.workplace()))<1.44 &&
            person.doorstep()==0 && !person.isBaby() && !person.isOnFire() && person.hurtTime==0 &&
            !person.calledOut() && Knock.peaceful(person) && person.getHealth()>=person.getMaxHealth()*.66F &&
            day.hunger()<72 && day.fatigue()<79 && (door==null || !door.stroll.busy() && !door.talking() &&
            (door.arrangement()==null || !door.arrangement().active()));
    }
    boolean claims(MarketPath.Spot place,OathholdCitizen host){
        return !returning && stop!=null && leaving==0 && p.level().getGameTime()<=deadline &&
            p.freeForWork() && secure() && (stop.place().stop().equals(place.stop()) ||
                stop.kind()!=STAGE && stop.target().equals(host.getUUID()));
    }
    private void show(LaneTrip.Act act){
        if(cue==0 || LaneTrip.act(cue)!=act){
            var use=stop.kind()==STAGE?Lane.Use.NETS:Lane.Use.BOOKBINDERS;
            cue=LaneTrip.cue(p.level().getGameTime(),act,use,0,false);
            p.walkAbout(cue);
        }
        p.showTask(DUTY);
    }
    private void handsFree(){
        if(cue!=0 && p.walkAbout()==cue)p.walkAbout(0);
        cue=0;
    }
    void turnHome(){
        if(stop!=null && stop.kind()==COMPANY && day.door()!=null && p.level() instanceof ServerLevel level)
            day.door().leaveMarket(level,stop.target());
        handsFree();
        // After the reading, take the original direct path home.
        // If disturbed between desk and seat, replan from real feet.
        if(!returning && stop!=null && route!=stop.path() && desk==null)
            route=ready?stop.path():null;
        desk=null;
        returning=true;
        day.feet.loseWay();
        p.getNavigation().stop();
    }
    void suspend(){
        if(!secure() || !p.ordinary())turnHome();
    }
    boolean readingAt(BlockPos at){
        return desk!=null && desk.book().equals(at) && p.freeForWork() && secure() &&
            p.level().getGameTime()<deadline && p.level().getOverworldClockTime()<untilSky;
    }
    @Nullable OpenPage page(){return page;}
    private boolean back(ServerLevel level, long now){
        if(now<retry){
            p.showTask(WATCH);return true;
        }
        if(p.position().distanceToSqr(Vec3.atBottomCenterOf(p.workplace()))<.038){
            if(seenLeaving)PostNews.announce(p,PostNews.BACK,null);
            p.getNavigation().stop();day.feet.loseWay();
            p.showTask(DUTY);
            return false;
        }
        p.showTask(LEAVE);
        if(route==null){
            reverse=false;
            route=MarketPath.find(p,origin,p.workplace());
            if(route==null){
                retry=now+83;
                if(level.hasChunkAt(p.workplace())){
                    var at=Vec3.atBottomCenterOf(p.workplace());
                    p.getNavigation().moveTo(at.x,at.y,at.z,.46);
                }
                return true;
            }
        }
        var state=day.feet.go(origin,route,reverse,day.hours().speed());
        if(state!=AlongTheStreet.Progress.WALKING){
            route=null;
            retry=state==AlongTheStreet.Progress.ARRIVED?now:now+45;
        }
        return true;
    }
    /** Take the half step onto a stair just as a player does. Never
     * teleport or mount a seat entity. A displaced reader stands up. */
    private boolean settle(){
        var seat=stop.place();
        var d=seat.here().subtract(p.position());
        if(d.horizontalDistanceSqr()<=.014 && abs(d.y)<.17)return true;
        if(!seat.seated() || ++approach>34 || d.horizontalDistanceSqr()>1.12 || abs(d.y)>.61){
            turnHome();return false;
        }
        double pace=min(.09,d.horizontalDistance());
        if(pace>.01 && p.onGround()){
            var facing=seat.toward();
            day.feet.look(facing.getStepX(),facing.getStepZ(),.4F);
            p.setXxa(0);p.setZza(0);
            p.move(MoverType.SELF,new Vec3(d.x,0,d.z).normalize().scale(pace));
        }
        return false;
    }
    private void look(OathholdCitizen other){
        if(stop.place().seated()){
            var dir=stop.place().toward();
            day.feet.look(dir.getStepX(),dir.getStepZ(),.46F);
        }else{
            var d=other.position().subtract(p.position());
            day.feet.look(d.x,d.z,.34F);
        }
        if(p==other)return;
        double y=other.getEyeY();
        if(stop.kind()==STAGE && advice!=0)y=other.getY()+(advice==1?.23:other.company.choir()?1.84:4.12);
        if(stop.kind()==WINDOW && advice!=0)y=other.getY()+(advice==1?1.14:.83);
        p.getLookControl().setLookAt(other.getX(),y,other.getZ(),28,18);
    }
    // Four turns, at most 135 ticks each, on a five tick listening
    // clock. A brief stop can still be a quiet visit.
    static boolean enoughTime(CityHours.Rhythm h,long sky,long span,int hunger,int fatigue){
        if(span<Doorstep.FOUR_TURNS)return false;
        for(int ahead=0;ahead<Doorstep.FOUR_TURNS;ahead+=55)
            if(h.plan(sky+ahead,false,false,hunger,fatigue)!=DUTY)return false;
        return h.plan(sky+Doorstep.FOUR_TURNS,false,false,hunger,fatigue)==DUTY;
    }
    private void attend(OathholdCitizen host,boolean talking){
        if(stop.place().seated())show(stop.kind()==STAGE?LaneTrip.Act.SIP:LaneTrip.Act.READ);
        else switch(stop.kind()){
            case STAGE->p.showTask(WATCH);
            case BENCH->p.showTask(READ);
            case TEA->p.showTask(served?WASH:SHOP);
            case WINDOW->p.showTask(SHOP);
            case BREAD->{if(served)show(LaneTrip.Act.LOAF);else p.showTask(SHOP);}
            case COMPANY->{
                var friend=host.day();
                if(held==8 && host.ordinary() && friend.hours()!=null &&
                        enoughTime(friend.hours(),p.level().getOverworldClockTime(),
                        min(deadline-p.level().getGameTime(),untilSky-p.level().getOverworldClockTime()),
                        friend.hunger(),friend.fatigue())){
                    friend.call();
                    day.call().arrive(host);
                    talking=stop.inConversation(host,p);
                }
                p.showTask(held<=18 || talking?TALK:WATCH);
            }
        }
        if(held==18){
            if(stop.kind()==BREAD || stop.kind()==TEA){
                if(!day.buy(stop.kind()==BREAD)){turnHome();return;}
                served=true;p.triggerWorkSwing();
                long sky=p.level().getOverworldClockTime();
                if(stop.kind()==BREAD && (day.supper==null || !day.supper.busy(sky))){
                    var tonight=LastHeel.bring(day,sky);
                    if(tonight!=null){day.supper=tonight;fresh=true;}
                }
            }
            if(host!=p){
                String why=MarketTalk.subject(stop);
                Life.remember(p,host,MET,why);
                if(host.hasLineOfSight(p) && stop.kind()!=STAGE){
                    Life.remember(host,p,MET,why);
                    if(!talking && host.errand()==null && host.procession()==null)
                        host.getLookControl().setLookAt(p,36,17);
                }
            }
        }
        if(fresh && !invited && day.supper!=null && day.supper.state()==LastHeel.LOOK &&
                deadline-p.level().getGameTime()>CounterAsk.REPLY+6 &&
                untilSky-p.level().getOverworldClockTime()>CounterAsk.REPLY+6 &&
                (held>=86 || advice==1)){
            invited=true;
            day.supper.invite(day);
        }
        if(held==80 && (stop.place().seated() || stop.kind()==TEA))day.takeBreath();
    }
    boolean move(ServerLevel level,boolean urgent,long now){
        if(returning)return back(level,now);
        boolean time=betweenErrands?day.goal()==RECOVER && day.hunger()<72 && day.fatigue()<79:
            MarketHours.canStay(day.goal(),desk!=null || page!=null);
        if(urgent || !secure() || day.relief!=null || !time ||
                now<begun || now>=deadline || level.getOverworldClockTime()>=untilSky ||
                level.isRaining()){
            turnHome();return true;
        }
        if(leaving>0){
            if(--leaving==0)turnHome();
            return true;
        }
        if(!ready){
            var state=day.feet.go(origin,route,false,day.hours().speed());
            if(state!=AlongTheStreet.Progress.ARRIVED){
                if(state!=AlongTheStreet.Progress.WALKING)turnHome();
                else if(!seenLeaving && p.position().distanceToSqr(Vec3.atBottomCenterOf(p.workplace()))>=2.25){
                    seenLeaving=true;PostNews.announce(p,PostNews.LEFT,null);
                }
                p.showTask(LEAVE);
                return true;
            }
            p.getNavigation().stop();
            if(desk!=null){
                if(desk.reading(day,level))return true;
                page=desk.page();
                route=desk.onward();
                desk=null;
                day.feet.loseWay();
                p.showTask(LEAVE);
                return true;
            }
            ready=true;
        }
        if(held==0 && !stop.place().free(p) || held>0 &&
                (stop.place().here().distanceToSqr(p.position())>.31 ||
                stop.place().seated() && held%9==0 &&
                    !StreetSeat.vacant(p,stop.place().seat(),stop.place().toward()))){
            turnHome();return true;
        }
        if(held==0 && !settle())return true;
        var host=stop.host(level,p);
        if(host==null){
            if(++absent>=45)turnHome();
            else if(!stop.place().seated())p.showTask(WATCH);
            return true;
        }
        absent=0;
        // Doorstep directs eyes and shoulders while listening, including
        // when the host has turned to a player asking to join.
        boolean talking=stop.inConversation(host,p);
        if(!talking && day.question==null)look(host);
        held++;
        attend(host,talking);
        if(returning)return true;
        int length=stop.stay()+(advice==1?138:advice==2?51:0);
        if(held>=length && !talking && day.question==null){
            if(stop.place().seated()){
                show(LaneTrip.Act.RISE);leaving=18;
            }else turnHome();
        }
        return true;
    }

    boolean atStop(){return !returning && leaving==0 && held>=18 && absent==0;}
    boolean completed(){return held>=18;}
    boolean betweenErrands(){return betweenErrands;}
    int held(){return held;}
    @Nullable MarketStop venue(){return stop;}
    boolean headingHome(){return returning;}
    long stamp(){
        return begun*319+(!atStop()?1:together==null?2:3);
    }
    boolean willing(ServerPlayer player){
        return !player.isSpectator() && player.isAlive() && p.isAlive() && player.level()==p.level()
            && atStop() && together==null && day.question==null && p.level() instanceof ServerLevel l &&
            (stop.kind()!=BREAD || fresh && day.supper!=null && day.supper.state()<=LastHeel.LOOK) &&
            secure() && p.distanceToSqr(player)<=25 && player.hasLineOfSight(p) &&
            l.getGameTime()<deadline && l.getOverworldClockTime()<untilSky &&
            stop.place().here().distanceToSqr(p.position())<=.31 && stop.host(l,p)!=null;
    }
    @Nullable ReturnVisit recall(ServerPlayer player){
        if(page!=null)return page.share(Life.history(p),begun,player.getUUID(),stop.place().seat(),p.archetype());
        return ReturnVisit.recall(Life.history(p),begun,player.getUUID(),stop);
    }
    boolean join(ServerPlayer player,int choice){
        if(choice<1 || choice>2 || !willing(player))return false;
        together=player.getUUID();
        advice=choice;
        if(stop.kind()==BREAD)day.supper=day.supper.advice(together,choice==1);
        var earlier=recall(player);
        String topic=earlier==null?MarketTalk.memory(stop,choice):earlier.memory(choice);
        Life.remember(p,player,SHARED,topic);
        Life.remember(player,p,SHARED,topic);
        return true;
    }
}
