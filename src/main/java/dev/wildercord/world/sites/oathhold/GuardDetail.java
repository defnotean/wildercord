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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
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
    private static final int ORDER_TICKS=451;
    private record Order(UUID subject,Vec3 post,Vec3 mark,long seen,long deadline){}
    // A vanilla sweep passes the same source instance to the primary
    // strike and its collateral contacts before setLastHurtMob runs.
    // Only the player's own direct strike is retained. No entity lookup
    // by old target id, and no saved or networked combat history.
    private record Swing(DamageSource source,Vec3 at,long tick,boolean warned){}
    private static final class Data {
        static final AttachmentType<Swing> CUT=AttachmentRegistry.create(Wildercord.id("watch_rescue_cut"));
        static final AttachmentType<Long> WARNED=AttachmentRegistry.create(Wildercord.id("watch_last_warning"));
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
        @Override public void stop(){if(reaction.stop(knight))super.stop();}
    }
    enum Contact {ASSAULT,DEFENCE,WARNING,IGNORE}
    static boolean collateral(boolean sameSource,long when,long now,double separation,float force,boolean fatal){
        return sameSource && when==now && separation<=3.24 && force>=0 && force<=1.5F && !fatal;
    }
    static Contact response(boolean reflected,boolean defending,boolean stray,boolean warnedThisSwing,
                            boolean wanted,long lastCaution,long now){
        if(reflected)return Contact.IGNORE;
        if(defending && !wanted)return Contact.DEFENCE;
        if(!stray || wanted)return Contact.ASSAULT;
        if(warnedThisSwing)return Contact.IGNORE;
        return lastCaution<=now-2400?Contact.WARNING:Contact.ASSAULT;
    }
    static Contact assess(ServerLevel level,ServerPlayer attacker,LivingEntity victim,DamageSource source,
                          float force,boolean fatal){
        if(attacker.level()!=level || attacker.isCreative() || attacker.isSpectator() || victim==attacker
                || TournamentRound.duelist(victim) || victim.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG))
            return Contact.IGNORE;
        long now=level.getGameTime();
        boolean hand=source.getDirectEntity()==attacker && source.is(DamageTypes.PLAYER_ATTACK);
        if(!OathholdLaw.isProtectedPerson(victim)){
            if(hand && victim instanceof Mob m && m instanceof Enemy && WatchRelief.protects(m.getTarget())
                    && attacker.distanceToSqr(victim)<=16 && attacker.hasLineOfSight(victim))
                attacker.setAttached(Data.CUT,new Swing(source,victim.position(),now,false));
            return Contact.IGNORE;
        }
        var swing=attacker.getAttached(Data.CUT);
        boolean stray=hand && swing!=null && collateral(swing.source==source,swing.tick,now,
            swing.at.distanceToSqr(victim.position()),force,fatal);
        // A brief, direct answer to an actual aggressor. A grudge,
        // proximity or another player's fight cannot authorize a hit.
        int age=attacker.tickCount-attacker.getLastHurtByMobTimestamp();
        boolean defending=hand && age>=0 && age<=36 && attacker.getLastHurtByMob()==victim
            && victim instanceof Mob m && m.getTarget()==attacker && attacker.distanceToSqr(victim)<=16;
        var contact=response(source.is(DamageTypes.THORNS),defending,stray,swing!=null && swing.warned,
            OathholdLaw.isWanted(attacker) || OathholdJustice.isPersecuted(attacker),
            attacker.getAttachedOrElse(Data.WARNED,-2400L),now);
        if(contact==Contact.WARNING && swing!=null){
            attacker.setAttached(Data.CUT,new Swing(source,swing.at,now,true));
            attacker.setAttached(Data.WARNED,now);
            // The ordinary injury listener records the harm once. Keep
            // the speaker's warning separate from that injury.
            Life.remember(victim,attacker,Event.MET,"crowded_cut");
            attacker.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "["+victim.getName().getString()+"] Easy! Your swing caught me. Give us a moment to get clear."));
        }
        return contact;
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
        if(!m.isAlive() || m.isRemoved() || m.isNoAi() || m.isSleeping() || m.isPassenger()
                || !id.equals(subject(m)))return false;
        if(m.getTarget()!=null)return false;
        if(m instanceof OathholdCitizen c)return c.guardCue()==0;
        var o=m.getAttached(Data.ORDER);
        return o!=null && within(m.level().getGameTime(),o.seen,o.deadline,m.distanceToSqr(o.post));
    }
    static boolean assigned(ServerPlayer visitor,Mob officer){
        return visitor.getAttachedOrElse(Data.DETAIL,Set.of()).contains(officer.getUUID())
            && reports(officer,visitor.getUUID());
    }
    static boolean available(Mob m){
        if(m instanceof OathholdCitizen c)return !c.isNoAi() && c.availableForPursuit() && c.response().onDuty();
        return ready(m);
    }
    static boolean send(ServerLevel level,ServerPlayer suspect,Mob guard,String charge){
        return send(level,suspect,guard,charge,guard);
    }
    static boolean send(ServerLevel level,ServerPlayer suspect,Mob guard,String charge,Mob witness){
        if(!suspect.isAlive() || suspect.level()!=level || guard.level()!=level || suspect.isInvisible() ||
                !guard.hasLineOfSight(suspect) || !guard.isAlive() || guard.isNoAi() || suspect.isSpectator() || suspect.isCreative())return false;
        var id=suspect.getUUID();
        var roster=new HashSet<>(suspect.getAttachedOrElse(Data.DETAIL,Set.of()));
        roster.removeIf(key->!(level.getEntity(key) instanceof Mob m) || !reports(m,id));
        if(roster.size()>=2 || !roster.add(guard.getUUID()))return false;
        if(guard instanceof OathholdCitizen c){
            if(!available(c))return false;
            c.assignPursuit(id);
        }else{
            if(!ready(guard) || !KnightBeat.canPursue(guard,level,suspect.position()))return false;
            long now=level.getGameTime();
            WatchRelief.forget(guard);
            guard.setAttached(Data.ORDER,new Order(id,guard.position(),suspect.position(),now,now+ORDER_TICKS));
        }
        suspect.setAttached(Data.DETAIL,Set.copyOf(roster));
        Life.remember(guard,Life.identity(suspect),Event.REPORTED,charge,guard==witness?null:witness,0);
        guard.getLookControl().setLookAt(suspect,30,30);
        return true;
    }
    // A brief payment in sight and within a few strides of the post
    // is not a chase. A tired or injured officer, a lost trail and a
    // pardon learned at a distance still need the full recovery.
    static boolean settledAtPost(boolean witnessed,boolean fit,long now,long seen,long deadline,double fromPostSq){
        long age=now-(deadline-ORDER_TICKS);
        return witnessed && fit && age>=0 && age<60 && fromPostSq<=16 && within(now,seen,deadline,fromPostSq);
    }
    static void release(Mob m,UUID subject){release(m,subject,false);}
    private static void release(Mob m,UUID subject,boolean witnessed){
        if(!subject.equals(subject(m)))return;
        if(m instanceof OathholdCitizen c)c.clearPursuit();
        else{
            var order=m.getAttached(Data.ORDER);
            boolean fit=!m.isNoAi() && !m.isPassenger() && m.getTarget()==null && m.getHealth()>.45F*m.getMaxHealth();
            m.removeAttached(Data.ORDER);
            if(order==null || !settledAtPost(witnessed,fit,m.level().getGameTime(),order.seen,order.deadline,
                    m.distanceToSqr(order.post)))standDown(m);
        }
        if(m.getTarget()==null && (!(m instanceof OathholdCitizen c) || c.guardCue()==0))m.getNavigation().stop();
    }
    static void clear(ServerPlayer player,boolean settled){
        // After a portal crossing, the original detail may still be
        // loaded in the previous dimension. Never force any chunk.
        var level=player.level();
        boolean spoken=false;
        for(var id:player.getAttachedOrElse(Data.DETAIL,Set.of())){
            var found=level.getEntity(id);
            if(found==null)for(var other:level.getServer().getAllLevels()){
                if(other!=level && (found=other.getEntity(id))!=null)break;
            }
            if(found instanceof Mob m && player.getUUID().equals(subject(m))){
                boolean witnessed=settled && m.isAlive() && m.level()==level && !m.isSleeping()
                    && m.distanceToSqr(player)<=100 && !player.isInvisible() && m.hasLineOfSight(player);
                if(settled && m.isAlive()){
                    if(!spoken && witnessed){
                        boolean again=Life.history(m).last(Life.identity(player),Event.PARDON)!=null;
                        String name=m instanceof OathholdCitizen c?c.neighbourName():KnightBeat.name(m);
                        dev.wildercord.folk.Aside.to(player,m,name,WatchPatrol.Manner.read(m).settled(again),false);
                        spoken=true;
                    }
                    Life.remember(m,player,Event.PARDON,"settled");
                }
                release(m,player.getUUID(),witnessed);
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
            && KnightBeat.canPursue(officer,l,o.mark)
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
            if(!KnightBeat.canPursue(officer,(ServerLevel)officer.level(),suspect.position())){
                release(officer,o.subject);return;
            }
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
