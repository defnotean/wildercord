package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A single local alarm across the city watch and the garrison. Only
 * officers who actually answer take a place on an incident. Neither
 * a saved charge nor a report allows an officer to target a player.
 * Nothing here keeps an entity, chunk or dimension alive. */
final class WatchRelief {
    private WatchRelief(){}
    record Pair(@Nullable UUID first,@Nullable UUID second){
        static final Pair EMPTY=new Pair(null,null);
        int count(){return first==null?0:second==null?1:2;}
        boolean holds(UUID who){return who.equals(first) || who.equals(second);}
        Pair join(UUID who){
            if(holds(who) || second!=null)return this;
            return first==null?new Pair(who,null):new Pair(first,who);
        }
        Pair keep(Predicate<UUID> active){
            boolean one=first!=null && active.test(first);
            boolean two=second!=null && active.test(second);
            if(one)return second!=null && !two?new Pair(first,null):this;
            return two?new Pair(second,null):EMPTY;
        }
    }
    record Call(UUID helper,UUID from,UUID danger,long when){
        boolean live(long now){return now>=when && now-when<64;}
    }
    record Trail(Vec3 mark,long until){
        boolean live(long now,double distanceSq){return now<until && distanceSq<=31*31;}
    }
    static boolean evidence(boolean heard,boolean sawVisitor,boolean sawDamage){
        return sawVisitor && (heard || sawDamage);
    }
    private static final class Data {
        static final AttachmentType<Pair> PAIR=AttachmentRegistry.create(Wildercord.id("watch_pair"));
        static final AttachmentType<Call> BELL=AttachmentRegistry.create(Wildercord.id("watch_signal"));
        static final AttachmentType<Trail> LAST=AttachmentRegistry.create(Wildercord.id("watch_search"));
        static void init(){}
    }
    static void init(){Data.init();}

    private static boolean active(ServerLevel l,Mob danger,UUID id){
        if(!(l.getEntity(id) instanceof Mob officer) || !officer.isAlive() || officer.isSleeping()
                || officer.isNoAi() || officer.isRemoved())return false;
        if(officer instanceof OathholdCitizen c)return c.response().engaged(danger);
        return posted(officer) && officer.getTarget()==danger;
    }
    private static Pair pair(ServerLevel l,Mob danger){
        var p=danger.getAttached(Data.PAIR);
        if(p==null)return Pair.EMPTY;
        var present=p.keep(id->active(l,danger,id));
        if(present!=p){
            if(present==Pair.EMPTY)danger.removeAttached(Data.PAIR);
            else danger.setAttached(Data.PAIR,present);
        }
        return present;
    }
    static int others(ServerLevel l,Mob danger,Mob officer){
        var p=pair(l,danger);
        return p.count()-(p.holds(officer.getUUID())?1:0);
    }
    static boolean posted(Mob mob){
        return GuardDetail.inService(mob) && KnightBeat.streetOfficer(mob);
    }
    static boolean protects(@Nullable LivingEntity victim){
        return victim!=null && victim.isAlive() && !victim.isSpectator()
            && !TournamentRound.duelist(victim) && !victim.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG)
            && (victim instanceof Player p?!p.isCreative():OathholdLaw.isProtectedPerson(victim));
    }
    static boolean enemy(Mob guard,Mob m){
        return m!=guard && m instanceof Enemy && m.isAlive() && !m.isRemoved() && m.level()==guard.level()
            && !m.isInvulnerable() && !TournamentRound.duelist(m) && !OathholdLaw.isProtectedPerson(m)
            && !m.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG) && !m.isAlliedTo(guard)
            && !(m instanceof OwnableEntity o && o.getOwnerReference()!=null)
            && (!(m instanceof NeutralMob) || protects(m.getTarget()));
    }
    static boolean visible(Mob guard,Mob danger){
        return !danger.isInvisible() && guard.hasLineOfSight(danger);
    }
    static boolean local(GarrisonRoll.Task duty){
        return duty==GarrisonRoll.Task.POST || duty==GarrisonRoll.Task.BRIEF;
    }
    /** Only a lookout on an active beat crosses the square on a call.
     * An officer at the gate or briefing protects people beside them.
     * A patrol can still clear an unattended monster from its own lane. */
    static boolean onDuty(GarrisonRoll.Task duty,double distanceSq,boolean attacked,boolean called){
        if(local(duty))return attacked && Reach.LANDING.permits(distanceSq);
        if(!duty.station())return false;
        return distanceSq<=(called?324:attacked?784:196);
    }
    static boolean admits(int present,boolean called,boolean reserved,boolean immediate,boolean directlyThreatened){
        if(present>=2)return false;
        if(called)return true;
        if(reserved && !directlyThreatened)return false;
        return present==0 || immediate || directlyThreatened;
    }
    private static @Nullable Call open(ServerLevel l,Mob danger){
        var call=danger.getAttached(Data.BELL);
        if(call==null || !call.live(l.getGameTime()) || !call.danger.equals(danger.getUUID()))return null;
        if(!(l.getEntity(call.helper) instanceof Mob helper) || !helper.isAlive() || helper.isRemoved()
                || helper.isNoAi() || helper.isSleeping() || helper.getAttached(Data.BELL)!=call
                || helper.isPassenger() || helper.distanceToSqr(danger)>18*18 || !visible(helper,danger)
                || helper.getTarget()!=null && helper.getTarget()!=danger
                || GuardDetail.subject(helper)!=null)return null;
        return call;
    }
    static boolean waiting(ServerLevel level,Mob danger){return open(level,danger)!=null;}
    static @Nullable Mob calledFor(ServerLevel l,Mob helper){
        var call=helper.getAttached(Data.BELL);
        if(call==null)return null;
        if(call.live(l.getGameTime()) && call.helper.equals(helper.getUUID())
                && l.getEntity(call.danger) instanceof Mob danger && danger.isAlive() && open(l,danger)==call
                && helper.distanceToSqr(danger)<=18*18 && visible(helper,danger))
            return danger;
        helper.removeAttached(Data.BELL);
        return null;
    }
    static boolean allowed(ServerLevel l,Mob officer,Mob danger,boolean immediate){
        var call=open(l,danger);
        return admits(others(l,danger,officer),call!=null && call.helper.equals(officer.getUUID()),
            call!=null,immediate,danger.getTarget()==officer);
    }
    static boolean signal(ServerLevel l,OathholdCitizen caller,Mob helper,Mob danger){
        if(caller==helper || helper.level()!=l || caller.level()!=l || danger.level()!=l
                || !caller.response().engaged(danger) || others(l,danger,caller)!=0
                || open(l,danger)!=null || calledFor(l,helper)!=null
                || caller.distanceToSqr(helper)>16*16 || helper.distanceToSqr(danger)>18*18
                || !visible(caller,danger) || !visible(helper,caller) || !visible(helper,danger))return false;
        var call=new Call(helper.getUUID(),caller.getUUID(),danger.getUUID(),l.getGameTime());
        danger.setAttached(Data.BELL,call);
        helper.setAttached(Data.BELL,call);
        Life.remember(caller,helper,Event.REPORTED,"market_bell");
        Life.remember(helper,caller,Event.MET,"heard_the_bell");
        return true;
    }
    static void arrive(ServerLevel l,Mob officer,Mob danger){
        danger.setAttached(Data.PAIR,pair(l,danger).join(officer.getUUID()));
        var call=open(l,danger);
        if(call==null || !call.helper.equals(officer.getUUID())){
            var ward=danger.getTarget();
            if(posted(officer) && protects(ward) && (ward==officer || officer.hasLineOfSight(ward)))
                Life.remember(officer,Life.identity(danger),Event.REPORTED,"street_attack",ward==officer?null:ward,0);
            return;
        }
        officer.removeAttached(Data.BELL);
        danger.removeAttached(Data.BELL);
        if(l.getEntity(call.from) instanceof OathholdCitizen source && source.isAlive()
                && officer.distanceToSqr(source)<=324 && visible(officer,source)){
            Life.remember(officer,Life.identity(danger),Event.REPORTED,"watch_bell",source,0);
            Life.remember(source,officer,Event.COVERED,"answered_the_bell");
        }
    }

    // Measure from where the officer took the call, never from the
    // moving threat. A gate or relief can only fight on its doorstep.
    enum Reach {
        LANDING(8,156), STREET(30,440);
        final int radiusSq,ticks;
        Reach(int radius,int ticks){this.radiusSq=radius*radius;this.ticks=ticks;}
        boolean permits(double distanceSq){return distanceSq<=radiusSq;}
    }
    /** A posted knight loses the live target on the first sight break.
     * The navigation goal may inspect only the last witnessed position. */
    static final class Pursuit {
        private @Nullable Mob danger;
        private Vec3 from,seen;
        private long until;
        private boolean lost,spent;
        private Reach reach;
        void start(Mob knight){
            if(posted(knight) && knight.level() instanceof ServerLevel l && knight.getTarget() instanceof Mob target){
                danger=target;
                from=knight.position();seen=target.position();
                reach=KnightBeat.holdsPost(knight,l)?Reach.LANDING:Reach.STREET;
                until=l.getGameTime()+reach.ticks;
                lost=spent=false;
                knight.removeAttached(Data.LAST);
                arrive(l,knight,target);
            }
        }
        boolean current(Mob knight){
            if(danger==null)return true;
            if(knight.getTarget()!=danger || !posted(knight) || !enemy(knight,danger))return false;
            if(knight.level().getGameTime()>=until || !reach.permits(knight.distanceToSqr(from))){
                spent=true;return false;
            }
            if(!visible(knight,danger)){lost=true;return false;}
            if(!reach.permits(danger.distanceToSqr(from))){spent=true;return false;}
            seen=danger.position();
            return true;
        }
        boolean stop(Mob knight){
            if(danger==null)return true;
            // A higher-priority defence may already own the new target.
            // In that case leave its target and navigation untouched.
            boolean released=knight.getTarget()==null || knight.getTarget()==danger;
            danger=null;
            if(!released)return false;
            knight.getNavigation().stop();
            if(spent)GuardDetail.standDown(knight);
            if(lost)knight.setAttached(Data.LAST,new Trail(seen,knight.level().getGameTime()+73));
            return true;
        }
    }
    static void heard(Mob guard,ServerLevel level,Vec3 mark){
        if(guard.hasAttached(Data.LAST) || !KnightBeat.canContinueReport(guard,level))return;
        guard.setAttached(Data.LAST,new Trail(mark,level.getGameTime()+73));
    }
    static void forget(Mob guard){
        if(guard.hasAttached(Data.LAST))guard.removeAttached(Data.LAST);
    }
    static boolean search(Mob guard,ServerLevel level,long now){
        var trail=guard.getAttached(Data.LAST);
        if(trail==null)return false;
        if(!trail.live(now,guard.distanceToSqr(trail.mark)) || !level.hasChunkAt(net.minecraft.core.BlockPos.containing(trail.mark))){
            guard.removeAttached(Data.LAST);
            guard.getNavigation().stop();
            return false;
        }
        var at=trail.mark;
        double look=(trail.until-now<34?1:-1)*.94;
        guard.getLookControl().setLookAt(at.x+look,at.y+1.3,at.z,23,25);
        if(guard.distanceToSqr(at)<1.83)guard.getNavigation().stop();
        else if((trail.until-now)%14==3){
            var path=guard.getNavigation().createPath(net.minecraft.core.BlockPos.containing(at),1);
            if(path!=null && path.getNodeCount()>1)guard.getNavigation().moveTo(path,.63);
        }
        return true;
    }
}
