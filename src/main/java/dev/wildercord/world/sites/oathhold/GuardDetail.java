package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.OrderDrill;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A detail is a pair of witnesses. A warrant alone gives no location
 * information. The brief is transient and separate from a saved charge.
 * It expires on a broken trail, loss of the observer or passage of time.
 */
public final class GuardDetail extends Goal {
    private record Order(UUID subject,Vec3 post,Vec3 mark,long seen,long deadline){}
    private static final class Data {
        static final AttachmentType<Set<UUID>> DETAIL=AttachmentRegistry.create(Wildercord.id("watch_detail"));
        static final AttachmentType<Order> ORDER=AttachmentRegistry.create(Wildercord.id("knight_report"));
        static final AttachmentType<Long> REST=AttachmentRegistry.create(Wildercord.id("guard_break"));
        static void init(){}
    }
    static void init(){Data.init();WatchRelief.init();}
    public static final String CITY="wildercord.city_post";

    private final Mob officer;
    public GuardDetail(Mob knight){
        officer=knight;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    public static boolean inService(Mob m){
        return !TournamentRound.duelist(m) && !m.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG)
            && m.entityTags().contains(CITY);
    }
    public static final class SelfDefence extends HurtByTargetGoal {
        private final Mob knight;
        private final WatchRelief.Pursuit reaction=new WatchRelief.Pursuit();
        public SelfDefence(PathfinderMob m){super(m);knight=m;}
        @Override public boolean canUse(){
            var who=knight.getLastHurtByMob();
            if(inService(knight) && who instanceof Player)return false;
            if(WatchRelief.posted(knight) && (!(who instanceof Mob danger)
                    || knight.getTarget()==danger || !WatchRelief.enemy(knight,danger)
                    || !(knight.level() instanceof ServerLevel l) || !WatchRelief.visible(knight,danger)
                    || !WatchRelief.allowed(l,knight,danger,true)))return false;
            return super.canUse();
        }
        @Override public void start(){super.start();reaction.start(knight);}
        @Override public boolean canContinueToUse(){return reaction.current(knight) && super.canContinueToUse();}
        @Override public void stop(){reaction.stop(knight);super.stop();}
    }
    static void standDown(Mob officer){
        officer.setAttached(Data.REST,officer.level().getGameTime()+123L);
    }
    static boolean within(long now,long last,long finish,double fromPostSq){
        return last<=now && now-last<76 && now<finish && fromPostSq<=36*36;
    }
    static boolean fresh(long now,long seen,double distanceSq,boolean known,boolean visible){
        return known && visible && distanceSq<=38*38 && now>=seen;
    }
    static boolean ready(Mob m){
        if(!m.isAlive() || m.isNoAi() || m.isSleeping() || m.isPassenger() || m.getTarget()!=null
                || !(m instanceof OathForm.Knight k) || k.move()!=0 || TournamentRound.duelist(m)
                || m.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG) || OrderDrill.posted(m))return false;
        var note=m.getAttached(Data.ORDER);
        long time=m.level().getGameTime();
        return (note==null || !within(time,note.seen,note.deadline,m.distanceToSqr(note.post)))
            && m.getAttachedOrElse(Data.REST,0L)<=time;
    }
    public static @Nullable UUID subject(Mob m){
        if(m instanceof OathholdCitizen c)return c.pursuitTargetId();
        var note=m.getAttached(Data.ORDER);
        return note==null?null:note.subject;
    }
    public static @Nullable Vec3 mark(Mob m){
        var note=m.getAttached(Data.ORDER);
        return note==null?null:note.mark;
    }
    static boolean reports(Mob m,UUID id){
        if(!m.isAlive() || !id.equals(subject(m)))return false;
        if(m instanceof OathholdCitizen)return true;
        var o=m.getAttached(Data.ORDER);
        return o!=null && within(m.level().getGameTime(),o.seen,o.deadline,m.distanceToSqr(o.post));
    }
    static boolean send(ServerLevel level,ServerPlayer suspect,Mob guard,String charge){
        if(!suspect.isAlive() || suspect.level()!=level || guard.level()!=level || suspect.isInvisible() ||
                !guard.hasLineOfSight(suspect) || !guard.isAlive() || suspect.isSpectator() || suspect.isCreative())return false;
        var id=suspect.getUUID();
        var roster=new HashSet<>(suspect.getAttachedOrElse(Data.DETAIL,Set.of()));
        roster.removeIf(key->!(level.getEntity(key) instanceof Mob m) || !reports(m,id));
        if(roster.size()>=2 || !roster.add(guard.getUUID()))return false;
        if(guard instanceof OathholdCitizen c){
            if(!c.availableForPursuit())return false;
            c.assignPursuit(id);
        }else{
            if(!ready(guard))return false;
            long now=level.getGameTime();
            guard.setAttached(Data.ORDER,new Order(id,guard.position(),suspect.position(),now,now+451));
        }
        suspect.setAttached(Data.DETAIL,Set.copyOf(roster));
        Life.remember(guard,suspect,Event.REPORTED,charge);
        guard.getLookControl().setLookAt(suspect,30,30);
        return true;
    }
    static void release(Mob m,UUID subject){
        if(!subject.equals(subject(m)))return;
        if(m instanceof OathholdCitizen c)c.clearPursuit();
        else{
            m.removeAttached(Data.ORDER);
            standDown(m);
        }
        if(m.getTarget()==null)m.getNavigation().stop();
    }
    static void clear(ServerPlayer player,boolean settled){
        var level=player.level();
        for(var id:player.getAttachedOrElse(Data.DETAIL,Set.of())){
            if(level.getEntity(id) instanceof Mob m && player.getUUID().equals(subject(m))){
                if(settled)Life.remember(m,player,Event.PARDON,"settled");
                release(m,player.getUUID());
            }
        }
        player.removeAttached(Data.DETAIL);
    }
    private @Nullable ServerPlayer following(){
        var o=officer.getAttached(Data.ORDER);
        if(o==null || !(officer.level() instanceof ServerLevel l))return null;
        var suspect=l.getServer().getPlayerList().getPlayer(o.subject);
        boolean ok=suspect!=null && suspect.level()==l && OathholdLaw.shouldKnightAttack(officer,suspect)
            && !TournamentRound.duelist(officer) && !officer.isSleeping() && officer.getTarget()==null
            && officer instanceof OathForm.Knight k && k.move()==0
            && suspect.getAttachedOrElse(Data.DETAIL,Set.of()).contains(officer.getUUID())
            && within(l.getGameTime(),o.seen,o.deadline,officer.distanceToSqr(o.post));
        if(!ok){release(officer,o.subject);return null;}
        return suspect;
    }
    @Override public boolean canUse(){return following()!=null;}
    @Override public boolean canContinueToUse(){return following()!=null;}
    @Override public void stop(){
        var order=officer.getAttached(Data.ORDER);
        if(order!=null)release(officer,order.subject);
    }
    @Override public void tick(){
        var suspect=following();
        var o=officer.getAttached(Data.ORDER);
        if(suspect==null || o==null)return;
        long now=officer.level().getGameTime();
        if(fresh(now,o.seen,officer.distanceToSqr(suspect),officer.level()==suspect.level(),!suspect.isInvisible() && officer.hasLineOfSight(suspect))){
            o=new Order(o.subject,o.post,suspect.position(),now,o.deadline);
            officer.setAttached(Data.ORDER,o);
        }
        Vec3 p=o.mark;
        officer.getLookControl().setLookAt(p.x,p.y+1.36,p.z,27,28);
        if(officer.distanceToSqr(p)<(o.seen==now?9.2:1.72))officer.getNavigation().stop();
        else if(officer.getNavigation().isDone() || (now&7)<2)
            officer.getNavigation().moveTo(p.x,p.y,p.z,.78);
    }
}
