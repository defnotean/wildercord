package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.WeaponPath;
import dev.wildercord.aura.world.WatchWeapon;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.WatchWeapon.Action;
import static dev.wildercord.aura.world.WatchWeapon.Action.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.CITY_WATCHMAN;
import static java.lang.Math.*;

/**
 * A watchman answers immediate danger. A warrant authorizes observation
 * and arrest through OathholdJustice, never a halberd strike on a player.
 * A second watch can take the other side. Nobody else abandons their post.
 */
final class WatchPatrol extends Goal {
    enum Manner {
        STEADY(4,.51,"Keep the crossing open. I need another pair of hands."),
        PROTECTIVE(2,.57,"Someone get the injured clear. I'll hold them here!"),
        IMPATIENT(0,.61,"Back! Give me room! Where's my relief?");
        final int pause;
        final double pace;
        final String alarm;
        Manner(int pause,double pace,String alarm){this.pause=pause;this.pace=pace;this.alarm=alarm;}
        static Manner of(int patience,int compassion,int temper){
            if(compassion>=patience && compassion>=temper)return PROTECTIVE;
            return temper>patience+7?IMPATIENT:STEADY;
        }
        double priority(double distanceSq,int others,boolean injured,boolean personal){
            if(personal)return distanceSq-246;
            return distanceSq+others*190-(injured?switch(this){
                case PROTECTIVE->137;
                case STEADY->63;
                case IMPATIENT->19;
            }:0);
        }
        String settled(boolean again){
            return switch(this){
                case PROTECTIVE->again?"You're clear. Is everyone all right this time?":"All paid. Go on, your people will be waiting.";
                case STEADY->again?"Paid up again. Let's keep the rest of the page blank.":"I've crossed your name out. You're free to go.";
                case IMPATIENT->again?"Paid again. Stop making me chase you.":"We're square. Let the carts through.";
            };
        }
        static Manner read(Mob officer){
            return of(Life.trait(officer,PATIENCE),Life.trait(officer,COMPASSION),Life.trait(officer,TEMPER));
        }
        boolean cover(boolean veteran,int beat){
            if(veteran)return beat%2==0;
            return beat%3==switch(this){case STEADY->0;case PROTECTIVE->1;case IMPATIENT->2;};
        }
    }
    // A live route, never a saved teleport or a new permanent home.
    record Return(Vec3 post,UUID ward,long until){
        boolean plausible(long now,Vec3 position){
            return now<until && post.distanceToSqr(position)<=27*27 && abs(position.y-post.y)<5;
        }
        boolean arrived(Vec3 position){
            return post.distanceToSqr(position)<=1.85 && abs(position.y-post.y)<.72;
        }
    }
    private final OathholdCitizen self;
    private @Nullable Return route;
    private Manner manner=Manner.STEADY;
    private long repath;
    private boolean returning;
    private @Nullable Mob threat;
    private @Nullable LivingEntity protectedPerson;
    private Vec3 seen,origin,previous;
    private boolean veteran,landed,second,called,backing,restored;
    private long check,reported,nextGuard,until,guardAt,lastDanger,rest;
    private int sequence,turns,failed,reaction;
    private float yaw;
    private Action last=NONE;

    WatchPatrol(OathholdCitizen citizen){
        self=citizen;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    static boolean veteran(UUID id,int service){
        return service>=4 || Math.floorMod(CityHours.mix(id.hashCode()^0x45a26b),5)==0;
    }
    static boolean fallback(boolean trained,int courage,float health,float maximum,float trouble,int friends){
        float threshold=(trained?.235F:.342F)+(.5F-courage*.01F)*.16F;
        if(trouble>maximum*2.1F && friends==0)threshold+=trained?.21F:.43F;
        return health<maximum*threshold;
    }
    static Action choose(boolean trained,int cycle,double d,Action prior,boolean cover,boolean busy){
        if(d<.853 || d<1.078 && busy)return DRIVE;
        if(cover && busy && prior!=POST)return POST;
        if(!busy && d>1.08 && d<1.744 && (trained?prior==THRUST:cycle%3==1))return SWING;
        return THRUST;
    }
    private boolean available(){
        return self.archetype()==CITY_WATCHMAN && self.mayAnswer() && self.isAlive()
            && !self.isSleeping() && !self.isPassenger() && !self.isTrading() && !self.isNoAi()
            && !TournamentRound.duelist(self);
    }
    boolean engaged(Mob danger){return threat==danger && self.guardCue()!=0 && self.guardMove()!=STAND;}
    private static boolean citizen(LivingEntity person){return WatchRelief.protects(person);}
    private boolean hostile(Mob m){
        if(!WatchRelief.enemy(self,m))return false;
        // A visitor's tame animal, pacified monster or tournament
        // partner is never inferred to be dangerous by species alone.
        return citizen(m.getTarget()) || self.getLastHurtByMob()==m && self.tickCount-self.getLastHurtByMobTimestamp()<110;
    }
    private int nearby(ServerLevel l,Mob danger){
        return WatchRelief.others(l,danger,self);
    }
    private boolean sight(Mob m){
        return abs(m.getY()-self.getY())<3.6 && self.hasLineOfSight(m) && !m.isInvisible();
    }
    boolean onDuty(){
        return switch(self.activity()){
            case DUTY,WATCH,BEAT,RELIEF,INSPECT,GUARD,COVER,QUESTION->true;
            default->false;
        };
    }
    private boolean urgent(ServerLevel l,long now){
        if(now<check || now<rest)return false;
        check=now+10+(self.getId()&7);
        Mob best=null;
        double score=Double.POSITIVE_INFINITY;
        var answer=WatchRelief.calledFor(l,self);
        if(answer!=null && onDuty() && hostile(answer) && self.distanceToSqr(answer)<=18*18 && sight(answer)
                && WatchRelief.allowed(l,self,answer,false))best=answer;
        if(best==null)for(var danger:l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(12,4,12),this::hostile)){
            double d=danger.distanceToSqr(self);
            if(d>144 || !onDuty() && d>36 && danger.getTarget()!=self || !sight(danger))continue;
            if(!WatchRelief.allowed(l,self,danger,d<=6.25))continue;
            int responders=nearby(l,danger);
            var ward=danger.getTarget();
            if(responders!=0 && ward!=self && self.getHealth()<self.getMaxHealth()*.36F)continue;
            double priority=Manner.read(self).priority(d,responders,ward!=null && ward.getHealth()<=8,ward==self)
                -(ward instanceof OathholdCitizen?41:0);
            if(priority<score){score=priority;best=danger;}
        }
        if(best==null)return false;
        int responders=nearby(l,best);
        if(responders>=2)return false;
        second=responders>0;
        threat=best;
        return true;
    }
    private boolean canReturn(long now){
        if(route==null)return false;
        if(!route.plausible(now,self.position()) || !self.level().hasChunkAt(net.minecraft.core.BlockPos.containing(route.post))){
            route=null;
            return false;
        }
        return self.pursuitTargetId()==null && now>=rest;
    }
    @Override public boolean canUse(){
        if(!available() || !(self.level() instanceof ServerLevel l))return false;
        long now=l.getGameTime();
        return urgent(l,now) || canReturn(now);
    }
    @Override public boolean canContinueToUse(){
        if(!available())return false;
        long now=self.level().getGameTime();
        if(returning)return canReturn(now);
        if(threat==null || self.level()!=threat.level())return false;
        if(self.guardMove()==STAND)return age(now)<STAND.duration;
        return now<until && self.position().distanceToSqr(origin)<=23*23 && now-lastDanger<=70;
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        long now=self.level().getGameTime();
        returning=threat==null;
        if(returning){
            failed=0;repath=0;
            self.getNavigation().stop();
            self.showTask(CityHours.Task.RELIEF);
            return;
        }
        manner=Manner.read(self);
        origin=previous=self.position();
        seen=threat.position();
        veteran=veteran(self.getUUID(),self.service());
        protectedPerson=citizen(threat.getTarget())?threat.getTarget():null;
        until=now+440+(veteran?117:0);
        lastDanger=now;
        nextGuard=0;
        backing=called=restored=false;
        turns=sequence=failed=reaction=0;
        last=NONE;
        self.getNavigation().stop();
        self.showTask(CityHours.Task.FIGHT);
        begin(SET,now);
        WatchRelief.arrive((ServerLevel)self.level(),self,threat);
    }
    @Override public void stop(){
        long now=self.level().getGameTime();
        if(!self.isSleeping())self.showTask(CityHours.Task.DUTY);
        self.getNavigation().stop();self.guardCue(0);
        if(returning){returning=false;return;}
        check=now+(backing?146:now>=until || now-lastDanger>70?94:16);
        if(backing)rest=now+146;
        if(route!=null && !route.plausible(now,self.position()))route=null;
        if(route==null && threat!=null && self.isAlive() && self.distanceToSqr(origin)>2.2){
            var other=protectedPerson==null || protectedPerson==self?threat:protectedPerson;
            route=new Return(origin,Life.identity(other),now+334);
        }
        threat=null;protectedPerson=null;
        backing=second=called=false;
    }
    private void returnToPost(ServerLevel l,long now){
        if(route==null)return;
        if(urgent(l,now)){start();return;}
        if(route.arrived(self.position())){
            self.getNavigation().stop();
            Life.remember(self,route.ward,LifeHistory.Event.RETURN,"back_at_post",null,0);
            route=null;
            return;
        }
        if(now<repath)return;
        repath=now+19+(self.getId()&3);
        var nav=self.getNavigation();
        if(!nav.isDone())return;
        var path=nav.createPath(net.minecraft.core.BlockPos.containing(route.post),0);
        if(path!=null && path.canReach() && path.getNodeCount()>1){
            // Leave an active fight behind the relief. In particular a
            // wounded officer must not cut back through a second detail.
            var dangers=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(12,4,12),
                m->hostile(m) && sight(m));
            for(var m:dangers)for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++)
                if(path.getEntityPosAtNode(self,i).distanceToSqr(m.position())<4)return;
            if(nav.moveTo(path,manner.pace)){failed=0;return;}
        }
        if(++failed>=4)route=null;
    }
    private int age(long now){return Action.age(now,self.guardCue());}
    private void sound(String name,Vec3 p,float volume,float pitch){
        var noise=WildercordSounds.kit(name);
        if(noise!=null)self.level().playSound(null,p.x,p.y,p.z,noise,SoundSource.NEUTRAL,volume,pitch);
    }
    private void begin(Action move,long now){
        if(move!=WALK && move!=YIELD)self.getNavigation().stop();
        if(move.strike() || move==POST)last=move;
        landed=false;
        // Walk navigation turns the collision body along the path.
        // A wounded guard keeps the point toward the danger while
        // yielding ground and as they return to the upright stance.
        float facing=move==STAND && self.guardMove()==YIELD?yaw:self.getYRot();
        long cue=move.send(now,facing,veteran,self.guardCue());
        yaw=Action.bearing(cue);
        previous=self.position();
        self.guardCue(cue);
        if(move.strike()){
            sequence++;
            sound("duelist_knight_windup",self.position(),.47F,move==DRIVE?1.317F:1.078F);
            WeaponPath.observe(threat);
        }
        if(move==POST)nextGuard=now+(veteran?62:123);
    }
    private boolean face(Vec3 point,float rate){
        var d=point.subtract(self.position());
        if(d.horizontalDistanceSqr()<.0004)return true;
        float target=(float)toDegrees(atan2(-d.x,d.z));
        float old=self.getYRot();
        float f=old+clamp(Mth.wrapDegrees(target-old),-rate,rate);
        self.setYRot(f);self.setYBodyRot(f);self.setYHeadRot(f);
        return abs(Mth.wrapDegrees(target-f))<8;
    }
    private void plant(){
        self.getNavigation().stop();
        self.getMoveControl().setWantedPosition(self.getX(),self.getY(),self.getZ(),0);
        self.setXxa(0);self.setZza(0);
        self.setYRot(yaw);self.setYBodyRot(yaw);self.setYHeadRot(yaw);
    }

    private boolean canRelieve(ServerLevel l,Mob helper,long now){
        if(helper==self || self.distanceToSqr(helper)>16*16 || helper.distanceToSqr(threat)>18*18
                || WatchRelief.calledFor(l,helper)!=null || !WatchRelief.visible(helper,self)
                || !WatchRelief.visible(helper,threat))return false;
        if(helper instanceof OathholdCitizen c){
            var other=c.response();
            return other.available() && other.onDuty() && c.guardCue()==0 && c.pursuitTargetId()==null && now>=other.rest
                && c.getHealth()>.4F*c.getMaxHealth() && other.sight(threat);
        }
        return KnightBeat.available(helper,l,threat,true) && WatchRelief.enemy(helper,threat);
    }
    private double rank(Mob helper){
        boolean danger=threat.getHealth()>self.getMaxHealth() || self.getHealth()<self.getMaxHealth()*.34F;
        double distance=helper.distanceToSqr(threat)+.31*self.distanceToSqr(helper);
        if(helper instanceof OathholdCitizen c){
            // A veteran can take a dangerous assignment earlier than a novice.
            return distance-(danger && veteran(c.getUUID(),c.service())?22:0);
        }
        return distance+(danger?-61:34);
    }
    private void call(ServerLevel l,long now){
        if(called || second || nearby(l,threat)>0 || reported>0 && now-reported<177)return;
        called=true;reported=now;
        var helper=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(16,4,16),
                m->(m instanceof OathholdCitizen || WatchRelief.posted(m)) && canRelieve(l,m,now))
            .stream().min(Comparator.comparingDouble(this::rank)).orElse(null);
        String word;
        if(helper!=null && WatchRelief.signal(l,self,helper,threat)){
            if(helper instanceof OathholdCitizen c){
                c.response().check=now;
                word=c.neighbourName()+(backing?", take the front! I'm hurt!":", take the other side!");
            }else{
                word=KnightBeat.name(helper)+(backing?", cover me! I have to get clear!":", hold the road! I'll take the inside!");
            }
        }else word=manner.alarm;
        sound("duelist_challenge",self.position(),.72F,veteran?.931F:1.159F);
        for(ServerPlayer p:l.getEntitiesOfClass(ServerPlayer.class,self.getBoundingBox().inflate(11,4,11))){
            if(p.hasLineOfSight(self))dev.wildercord.folk.Aside.to(p,self,self.neighbourName(),word,false);
        }
    }
    private void nextStep(Vec3 goal,double speed){
        if(self.position().distanceToSqr(goal)>4 || self.getNavigation().isDone()){
            if(!self.getNavigation().moveTo(goal.x,goal.y,goal.z,speed))failed++;else failed=0;
        }
    }
    static boolean clearRear(Vec3 from,Vec3 danger,Vec3 post){
        Vec3 run=post.subtract(from).multiply(1,0,1);
        return run.lengthSqr()>1.44 && run.dot(from.subtract(danger))>=0 && abs(post.y-from.y)<2.1;
    }
    private boolean withdraw(ServerLevel level,Vec3 rear){
        var pos=net.minecraft.core.BlockPos.containing(rear);
        if(!level.hasChunkAt(pos))return false;
        var path=self.getNavigation().createPath(pos,0);
        if(path==null || !path.canReach() || path.getNodeCount()<2)return false;
        // The endpoint may be behind us but a route around a corner
        // can put the first few steps directly under the attacker's feet.
        double floor=min(9,self.distanceToSqr(seen)*.78);
        for(int i=path.getNextNodeIndex()+1;i<path.getNodeCount();i++)
            if(path.getEntityPosAtNode(self,i).distanceToSqr(seen)<floor)return false;
        return self.getNavigation().moveTo(path,.657);
    }
    private void retreat(ServerLevel l,long now){
        if(!backing){
            backing=true;failed=0;
            call(l,now);
            Life.remember(self,threat,LifeHistory.Event.FRIGHT,"held_the_line");
            face(seen,veteran?29:19);
            begin(YIELD,now);
            self.showTask(CityHours.Task.FALL_BACK);
        }
        var away=self.position().subtract(seen).multiply(1,0,1).normalize();
        if(away.lengthSqr()<.1)away=new Vec3(0,0,-1);
        if(self.distanceToSqr(seen)>64 || age(now)>=YIELD.duration){
            begin(STAND,now);return;
        }
        if(age(now)%9==0 || self.getNavigation().isDone() && age(now)%5==1){
            var rear=self.position().add(away.scale(5.7));
            var support=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(11,3,11),
                m->m!=self && OathholdJustice.isGuardEntity(m) && !m.isSleeping() && !m.isNoAi()
                    && clearRear(self.position(),seen,m.position()) && m.hasLineOfSight(self))
                .stream().min(Comparator.comparingDouble(m->m.distanceToSqr(self))).orElse(null);
            if(support!=null)rear=support.position().add(away.scale(1.1));
            if(withdraw(l,rear)){failed=0;return;}
            // An alley may leave room for a sidestep, but no backward route.
            int turn=((self.getId()+failed)&1)==0?1:-1;
            var side=self.position().add(away.z*turn*3.78,0,-away.x*turn*3.78);
            if(withdraw(l,side)){failed=0;return;}
            if(++failed>=2 && self.distanceToSqr(seen)<=1.34 && face(seen,veteran?25:17)){
                // Shorten the grip only if the shaft can meet the opponent.
                self.showTask(CityHours.Task.FIGHT);
                backing=false;begin(DRIVE,now);
            }
        }
    }
    private boolean crowded(ServerLevel l){
        return !l.getEntitiesOfClass(LivingEntity.class,self.getBoundingBox().inflate(2.73,1.45,2.73),
            a->a!=self && citizen(a)).isEmpty();
    }
    private void land(ServerLevel l,long now,int age,Action action){
        if(landed || !hostile(threat) || !threat.isAlive())return;
        // A small plant advances the front leg. Avoid gaps and solid
        // walls. The bent arms and moving waist do the rest.
        if(action==THRUST && age<=action.first+4 && self.onGround()){
            var push=Vec3.directionFromRotation(0,yaw).scale(veteran?.087:.062);
            var box=self.getBoundingBox().move(push);
            if(l.noCollision(self,box) && !l.noCollision(self,box.move(0,-.172,0)))
                self.move(MoverType.SELF,push);
        }
        Vec3 step=self.position().subtract(previous);
        if(step.lengthSqr()>1.44){begin(STUMBLE,now);return;}
        var iron=WatchWeapon.pass(action,age,self.style(),yaw,step);
        var hit=WeaponPath.meet(self,iron,previous,threat);
        if(hit==null)return;
        // The opponent must be on the forward side of the committed
        // bearing. A door or bystander between the hands and the point
        // stops the attack. Do not retarget a passer-by.
        var forward=Vec3.directionFromRotation(0,yaw);
        if(hit.point().subtract(self.position()).dot(forward)<-.025)return;
        var bounds=new net.minecraft.world.phys.AABB(hit.socket(),hit.point()).inflate(.41);
        for(var other:l.getEntitiesOfClass(LivingEntity.class,bounds,
                a->a!=self && a!=threat && a.isAlive() && !a.isSpectator())){
            var box=other.getBoundingBox().inflate(.028);
            if(box.contains(hit.socket()) || box.clip(hit.socket(),hit.point()).isPresent()){
                begin(CHECK,now);return;
            }
        }
        landed=true;
        float damage=(action==DRIVE?2.51F:action==THRUST?4.21F:5.41F)*(veteran?1.15F:1);
        var body=threat;
        float health=body.getHealth();
        if(body.hurtServer(l,l.damageSources().mobAttack(self),damage) && body.getHealth()<health){
            var p=hit.point();
            l.sendParticles(ParticleTypes.CRIT,p.x,p.y,p.z,5,.035,.035,.035,.064);
            sound(body.getArmorValue()>3?"duelist_clash":"aura_awaken_steel",p,.62F,
                action==DRIVE?.86F:1.13F);
            body.knockback(action==DRIVE?.654:.178,-forward.x,-forward.z,l.damageSources().mobAttack(self),0);
            if(body.isAlive() && body.getTarget()==protectedPerson && body.hasLineOfSight(self))
                body.setTarget(self);
            if(!restored && protectedPerson!=null && protectedPerson!=self && protectedPerson.isAlive()
                    && protectedPerson.distanceToSqr(self)<121 && protectedPerson.hasLineOfSight(self)){
                restored=true;
                Life.remember(protectedPerson,self,LifeHistory.Event.RESCUE,"watch_interposed");
                Life.remember(self,protectedPerson,LifeHistory.Event.HELP,"watch_interposed");
            }
            if(!body.isAlive()){
                self.served();
                Life.remember(self,body,LifeHistory.Event.WON,"watch_on_duty");
            }
        }
    }
    float resist(ServerLevel l,DamageSource source,float damage){
        if(!(source.getDirectEntity() instanceof Mob attacker) || !hostile(attacker)
                || self.isSleeping() || !self.isAlive() || damage<=0 ||
                source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return damage;
        if(self.guardMove()==NONE || attacker!=threat)return damage;
        int age=age(l.getGameTime());
        if(self.guardMove()==POST && age>=4 && age<=12 && attacker.hasLineOfSight(self)
                && attacker.position().subtract(self.position()).normalize().dot(Vec3.directionFromRotation(0,yaw))>.61){
            return damage*(veteran?.35F:.57F);
        }
        return damage;
    }
    void hit(ServerLevel l,DamageSource source,float damage,boolean guarded){
        if(!(source.getDirectEntity() instanceof Mob attacker) || !hostile(attacker))return;
        check=0;
        if(!self.isAlive() || self.guardMove()==NONE || attacker!=threat)return;
        long now=l.getGameTime();
        if(guarded){
            begin(CHECK,now);
            sound("shield_block",self.position(),.72F,.933F);
            var point=self.position().add(0,1.07,0).add(Vec3.directionFromRotation(0,yaw).scale(.53));
            l.sendParticles(ParticleTypes.CRIT,point.x,point.y,point.z,3,.03,.019,.031,.026);
            return;
        }
        if((self.guardMove().strike() && age(now)<self.guardMove().first || self.guardMove()==WALK)
                && !self.isInvulnerable() && damage>=(veteran?6:3.5) && now>guardAt){
            guardAt=now+68;
            begin(STUMBLE,now);
        }
    }

    @Override public void tick(){
        if(!(self.level() instanceof ServerLevel l) || !available())return;
        long now=l.getGameTime();
        if(returning){returnToPost(l,now);return;}
        if(threat==null)return;
        Action action=self.guardMove();
        int age=age(now);
        if(action==STAND){plant();return;}
        // Finish the spent stroke even if the opponent fell or stood
        // down. Return the haft to the street pose without a new hit.
        if(!hostile(threat) && (action==WALK || action==YIELD || age>=action.duration)){
            begin(STAND,now);return;
        }
        if(action.strike()){
            plant();
            if(threat.isAlive() && hostile(threat)){
                if(age>=action.first-2)WeaponPath.observe(threat);
                if(action.active(age))land(l,now,age,action);
                if(age==action.first+1)sound("duelist_sheathe",self.position(),.32F,1.41F);
            }
            previous=self.position();
            if(age<action.duration || !threat.isAlive())return;
            reaction=(veteran?1:3)+(veteran?manner.pause/2:manner.pause);
        }else if(action!=WALK && action!=YIELD && age<action.duration){
            if(action==SET)face(seen,19);else plant();
            return;
        }
        if(!hostile(threat))return;
        double d=self.position().subtract(threat.position()).horizontalDistance();
        if(!sight(threat)){
            if(backing){begin(STAND,now);return;}
            if(age>=action.duration || action!=WALK)begin(WALK,now);
            if(now%12==0 && self.distanceToSqr(seen)>1.7)nextStep(seen,.44);
            return;
        }
        lastDanger=now;seen=threat.position();
        int support=nearby(l,threat);
        if(support==0){
            second=false;
            if(called && !backing && now-reported>211 && !WatchRelief.waiting(l,threat))called=false;
        }
        if(backing || fallback(veteran,Life.trait(self,COURAGE),self.getHealth(),self.getMaxHealth(),
                threat.getHealth(),support)){
            retreat(l,now);return;
        }
        if(!called && !second && support==0 && (threat.getHealth()>self.getMaxHealth() || self.getHealth()<.68F*self.getMaxHealth()
                || protectedPerson!=null && protectedPerson.getHealth()<=(manner==Manner.PROTECTIVE?12:8))){
            call(l,now);
            if(d>=3 && called){begin(SIGNAL,now);return;}
        }
        if(d>1.931 || abs(threat.getY()-self.getY())>1.28){
            if(age>=action.duration || action!=WALK)begin(WALK,now);
            if(now%9==0 || self.getNavigation().isDone() && now%3==0){
                var dir=self.position().subtract(seen).multiply(1,0,1).normalize();
                // A second responder approaches a free flank. The
                // first remains between the threat and the injured.
                var stop=seen.add(dir.scale(.964));
                if(second && d>3)stop=stop.add(dir.z,0,-dir.x);
                nextStep(stop,veteran?.623:.577);
                if(failed>7)until=now;
            }
            return;
        }
        self.getNavigation().stop();
        if(!face(seen,veteran?25:17) || reaction>0){
            reaction=max(0,reaction-1);
            if(++turns>36){until=now;return;}
            if(action!=WALK)begin(WALK,now);
            return;
        }
        turns=0;
        boolean pressured=threat.getTarget()==self;
        boolean cover=pressured && now>=nextGuard && d>1.03 && d<1.72
            && manner.cover(veteran,sequence);
        begin(choose(veteran,sequence,d,last,cover,cover || crowded(l)),now);
    }
}
