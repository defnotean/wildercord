package dev.wildercord.folk;

import dev.wildercord.mixin.ItemEntityAccessor;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static java.lang.Math.*;

/** An optional interval between existing orders. This goal never sets
 * a target, changes ownership or teleports anything. A missed path costs
 * time, no food or friendship is earned for starting out. */
public final class AnimalDay extends Goal {
    public enum Action {
        WAIT, WATCH, HEARTH, PERCH, BEDSIDE, SUNNING, SHELTER, HUDDLE, FORAGE, DRINK,
        SCHOOL, HERD, MIND_YOUNG, SHY, GREET, WATCH_ROD, REASSURE, FETCH, BRING, COME_HOME, LANDING,
        CHASE, STALK, IN_HAND, VISIT, GIVE_SPACE, LEAD_BACK;
        boolean rest(){return this==HEARTH || this==PERCH || this==BEDSIDE || this==SUNNING
                || this==SHELTER || this==HUDDLE || this==COME_HOME;}
        boolean food(){return this==FORAGE;}
    }
    private final Mob self;
    private final Kindred kind;
    private long assess,began,settled,step;
    private UUID nearby=LifeHistory.NONE;
    private long apart;
    private Action work=WAIT;
    private Vec3 where;
    private LivingEntity companion;
    private ItemEntity toy;
    private int length;
    private boolean done,sat,lay,ate,interested;
    private double pace;
    private YardCompany.Invitation pending;
    private YardCompany game;
    private BarnVisit visit;
    private FiresideLine line;
    private Recall.Room invited,room;
    private Recall.Hello hello=Recall.Hello.PLAIN;
    private boolean atPlace,paused;
    AnimalDay(Mob m,Kindred k){
        self=m;kind=k;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        assess=m.level().getGameTime()+14+Math.floorMod(m.getId()*13,67);
    }
    public static Action doing(Mob m){
        for(var g:m.getGoalSelector().getAvailableGoals())
            if(g.isRunning() && g.getGoal() instanceof AnimalDay day)return day.work;
        return WAIT;
    }
    static boolean canTouch(int affection,int fear,int independence,int trust){
        return fear<=max(6,trust/2) && (independence<=69 || affection+trust>=9);
    }
    static void touch(ServerLevel l,Mob m,ServerPlayer p){
        long now=l.getGameTime();
        var home=Everyday.ground(m);
        if(home.lastVisit()>=0 && now-home.lastVisit()<206 || m.hurtTime!=0 || p.hurtTime!=0)return;
        int shy=Life.trait(m,INDEPENDENCE);
        var tie=Life.toward(m,p.getUUID());
        m.getLookControl().setLookAt(p,24,23);
        int practice=home.rider().equals(p.getUUID())?min(12,home.rides()*2):0;
        boolean welcome=canTouch(tie.affection(),tie.fear(),shy-min(18,tie.familiarity()*2),tie.trust()+practice);
        var text=welcome?switch(Kindred.of(m.getType())){
            case MOUNT->home.rides()>2?"A warm nose against your shoulder. The ride home is familiar now.":
                "A breath against your palm. The ears turn towards you.";
            case CAT->"One slow blink. Then a cheek against the feather.";
            case HOUND->Life.trait(m,PLAYFULNESS)>51?"The feather disappears for an instant between two paws.":
                "A little closer, until one ear brushes your hand.";
            default->"The first touch is cautious. The second comes to you.";
        }:tie.fear()>6?"Still wary of your hands. Give it time.":"A long look at your hand. That is close enough for now.";
        if(welcome){
            if(RideHome.request(m,p)){
                String reason=RideHome.check(m,p,home);
                if(!reason.isEmpty()){
                    Aside.to(p,m,m.getName().getString(),reason,true);
                    return;
                }
            }
            var invite=YardCompany.offer(l,m,p,home,tie);
            if(invite!=null)for(var current:m.getGoalSelector().getAvailableGoals()){
                if(!(current.getGoal() instanceof AnimalDay day) || day.game!=null || day.pending!=null
                        || day.work==FETCH || day.work==BRING || day.work==MIND_YOUNG)continue;
                day.pending=invite;
                var prior=Life.history(m).last(p.getUUID(),TRAINED);
                text=YardCompany.invitation(invite,prior!=null && prior.subject().equals(YardCompany.lesson(invite.activity())));
                break;
            }
        }
        if(!welcome && tie.fear()>6){
            var wait=Recall.Room.offer(m,p);
            if(wait!=null)for(var current:m.getGoalSelector().getAvailableGoals()){
                if(!(current.getGoal() instanceof AnimalDay day) || day.game!=null || day.pending!=null
                        || day.room!=null || day.invited!=null || day.work==FETCH || day.work==BRING
                        || day.work==MIND_YOUNG)continue;
                day.invited=wait;
                text="A flinch. Empty both hands, back away a few steps and wait.";
                break;
            }
        }
        Everyday.keep(m,home.greet(welcome?p.getUUID():home.friend(),FamiliarGround.here(m),""));
        Life.remember(m,p,welcome?SHARED:MET,welcome?"a_light_touch":tie.fear()>6?"flinched":"gave_room");
        if(welcome)l.sendParticles(ParticleTypes.HEART,m.getX(),m.getEyeY()+.12,m.getZ(),1,.06,.1,.06,.008);
        Aside.to(p,m,m.getName().getString(),text,true);
    }
    /** A quiet watch or the pet's own hello can lead into an introduction.
     * Never take a pet out of retrieving, comfort, play or a family visit. */
    static boolean mayGreet(Mob m,ServerPlayer owner){
        for(var task:m.getGoalSelector().getAvailableGoals()){
            if(!(task.getGoal() instanceof AnimalDay a))continue;
            if(a.pending!=null || a.invited!=null || a.game!=null || a.room!=null || a.line!=null || a.visit!=null)
                return false;
            if(task.isRunning() && a.work!=WAIT && a.work!=WATCH && !(a.work==GREET && a.companion==owner))return false;
        }
        return true;
    }
    static boolean busy(Mob m){
        return !m.isAlive() || m.isRemoved() || Life.temporary(m) || m.isNoAi() || m.isPassenger() || m.isVehicle() || m.isLeashed()
                || m.isSleeping() || m.isUsingItem() || m.isOnFire() || m.isInLava()
                || m.hurtTime>0 || m.getTarget()!=null || m.isInWater() && m.getAirSupply()<100
                || m instanceof Fox fox && FoxFriend.occupied(fox)
                || m instanceof dev.wildercord.wildlife.ShrineCat shrine && (shrine.isLoafing()
                    || shrine.getRole()==dev.wildercord.wildlife.ShrineCatRules.ROLE_GUARDIAN
                    || shrine.getRole()==dev.wildercord.wildlife.ShrineCatRules.ROLE_CLEARED)
                || m instanceof TamableAnimal t && t.isOrderedToSit()
                || m instanceof Animal a && a.isInLove()
                || m instanceof dev.wildercord.pet.CinnamonDog c && (c.isExhausted() || c.isHitPaused() || c.spendingTimeWithOwner())
                || m instanceof AbstractHorse h && h.isStanding();
    }
    // Rest is possible on a clear patch near the keeper even when the
    // last shelf is far away. Leave the decision to follow to vanilla.
    static boolean curl(Kindred family,boolean tame,int energy,double keeperSq,boolean rain){
        return (family==Kindred.CAT || family==Kindred.HOUND) && tame && energy<23 &&
                keeperSq>=0 && keeperSq<=36 && !rain;
    }
    private int nature(Temperament.Trait t){return Life.trait(self,t);}
    private boolean reach(Vec3 p,Action a){
        if(p==null || self.distanceToSqr(p)>13*13 || !self.level().hasChunkAt(BlockPos.containing(p)))return false;
        where=p;work=a;
        return true;
    }
    private boolean watch(LivingEntity e,Action a){
        if(e==null || !e.isAlive() || e.isInvisible() || e.isSpectator() || !self.hasLineOfSight(e)
                || self.distanceToSqr(e)>144)return false;
        var p=a==WATCH || a==WATCH_ROD?self.position():e.position();
        if(a==MIND_YOUNG){
            var hazard=e.getLastHurtByMob();
            if(hazard!=null && e.distanceToSqr(hazard)<81 && self.hasLineOfSight(hazard))
                p=p.add(hazard.position().subtract(p).normalize().scale(1.1));
        }
        if(!reach(p,a))return false;
        companion=e;return true;
    }
    private static boolean stick(ItemEntity item,LivingEntity p){
        var data=(ItemEntityAccessor)item;
        var stack=item.getItem();
        return item.isAlive() && !item.isRemoved() && item.level()==p.level()
                && stack.getCount()==1 && stack.is(Items.STICK)
                && ItemStack.isSameItemSameComponents(stack,new ItemStack(Items.STICK))
                && data.wildercord$thrower()!=null && data.wildercord$thrower().getUUID().equals(p.getUUID())
                && (data.wildercord$target()==null || data.wildercord$target().equals(p.getUUID()));
    }
    private boolean fetch(ServerLevel l,LivingEntity p){
        if(nature(PLAYFULNESS)<37 || p.isSleeping())return false;
        var dropped=l.getEntitiesOfClass(ItemEntity.class,self.getBoundingBox().inflate(8,3,8),
                i->!i.hasPickUpDelay() && i.onGround() && !i.isInWater() && i.distanceToSqr(p)>8 && i.distanceToSqr(p)<121
                        && stick(i,p) && self.hasLineOfSight(i)).stream()
                .min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
        if(dropped==null || !reach(dropped.position(),FETCH))return false;
        toy=dropped;companion=p;return true;
    }
    private boolean site(ServerLevel l,BlockPos origin,Action task,long seed){
        if(!self.onGround())return false;
        return reach(Pasture.near(l,self,origin,task,seed),task);
    }
    private LivingEntity keeper(ServerLevel l,FamiliarGround home){
        var id=Everyday.owner(self);
        if(self instanceof net.minecraft.world.entity.OwnableEntity || self instanceof Fox)return nearby(l,id);
        if(id.equals(LifeHistory.NONE) && kind==Kindred.MOUNT && home.rides()>0)id=home.rider();
        if(id.equals(LifeHistory.NONE) && !home.friend().equals(LifeHistory.NONE))id=home.friend();
        var visible=nearby(l,id);
        if(visible!=null && (visible instanceof ServerPlayer || !Everyday.owner(self).equals(LifeHistory.NONE)))return visible;
        return null;
    }
    private LivingEntity nearby(ServerLevel l,UUID id){
        return !id.equals(LifeHistory.NONE) && l.getEntity(id) instanceof LivingEntity e && e.isAlive()
                && e.distanceToSqr(self)<144 && !e.isSpectator() && !e.isInvisible() && self.hasLineOfSight(e)?e:null;
    }
    private boolean friend(ServerLevel l,LivingEntity person,FamiliarGround home,long now,long seed){
        if(person==null){
            if(!nearby.equals(LifeHistory.NONE)){nearby=LifeHistory.NONE;apart=now;}
            return false;
        }
        boolean homecoming=!nearby.equals(person.getUUID()) && (apart==0 || now-apart>520);
        nearby=person.getUUID();
        var tie=Life.toward(self,Life.identity(person));
        if(tie.fear()>max(7,tie.trust())){
            // A wary animal must not flee at arm's length, then forget
            // its fear and run straight back when the keeper steps away.
            return self.distanceToSqr(person)<21 && reach(Pasture.away(self,person.position()),SHY);
        }
        if(person.isSleeping())return site(l,person.blockPosition(),BEDSIDE,seed);
        if(person.getHealth()<person.getMaxHealth()*.62 && nature(LOYALTY)+tie.trust()>24)
            return watch(person,REASSURE);
        if(kind==Kindred.HOUND){
            if(fetch(l,person))return true;
            if(person instanceof ServerPlayer p && p.fishing!=null){
                if(self instanceof Wolf dog && Fireside.household(dog)){
                    var cast=FiresideLine.join(l,dog,p,home,seed);
                    if(cast!=null && watch(p,WATCH_ROD)){line=cast;return true;}
                }else if(nature(CURIOSITY)>33)return watch(p,WATCH_ROD);
            }
        }
        var prior=Life.history(self).last(Life.identity(person),RETURN);
        if(homecoming && home.energy()>=23 && (prior==null || now-prior.when()>=1100)){
            var greeting=Recall.hello(kind,Life.history(self),Life.identity(person),now);
            if((Recall.lesson(greeting) || self instanceof Fox && Life.history(self).last(person.getUUID(),FED)!=null
                    || kind==Kindred.MOUNT && home.rider().equals(person.getUUID()) && home.rides()>0
                    || nature(SOCIABILITY)+tie.affection()+tie.familiarity()/2>=45) && watch(person,GREET)){
                hello=greeting;
                Vec3 usual=switch(hello){
                    case SHELF->Pasture.remembered(l,self,home.bed(),PERCH);
                    case GATE->Pasture.remembered(l,self,home.landing(),LANDING);
                    default->null;
                };
                if(usual!=null && person.distanceToSqr(usual)<=25 && person.distanceToSqr(usual)>1){
                    where=usual;atPlace=true;
                }else if(hello==Recall.Hello.GATE)hello=Recall.Hello.PLAIN;
                return true;
            }
        }
        if(kind==Kindred.CAT && home.energy()>=38 && nature(INDEPENDENCE)>44 && home.energy()>32 && (seed&3)==0)
            return watch(person,WATCH);
        return false;
    }
    private boolean group(ServerLevel l,FamiliarGround home,long seed){
        var yard=BarnVisit.of(self);
        var mates=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(8,4,8),
                a->a!=self && (a.getType()==self.getType() || (yard==BarnVisit.EQUINE || yard==BarnVisit.CATTLE) && BarnVisit.of(a)==yard)
                    && !a.isRemoved() && a.isAlive() && !Life.temporary(a)
                    && a.distanceToSqr(self)<=75 && !a.isPassenger() && !a.isVehicle());
        if(mates.isEmpty())return false;
        UUID us=Life.identity(self);
        var ourBook=Life.history(self);
        Mob peer=null;
        double best=1000;
        for(int i=0;i<min(12,mates.size());i++){
            var candidate=mates.get(i);
            boolean young=candidate.isBaby() && !self.isBaby();
            if(yard!=null && BarnVisit.of(candidate)!=yard)continue;
            UUID them=Life.identity(candidate);
            boolean family=young && Life.history(candidate).raisedBy(us)
                    || self.isBaby() && ourBook.raisedBy(them);
            if(candidate.getType()!=self.getType() && !family)continue;
            double score=self.distanceToSqr(candidate)+(young?-96:0)+(family?-115:0)
                    +(them.equals(home.friend())?-21:0);
            if(yard!=null && !young && !self.isBaby()){
                if(busy(candidate))continue;
                score-=BarnVisit.preference(Life.toward(self,them));
            }
            if(score<best && self.hasLineOfSight(candidate)){best=score;peer=candidate;}
        }
        if(peer==null)return false;
        if(peer.isBaby() && !self.isBaby() && (Life.history(peer).raisedBy(us) || nature(COMPASSION)+nature(LOYALTY)>74))
            return watch(peer,MIND_YOUNG);
        if(yard!=null && yard.visit(self,peer,home) && watch(peer,VISIT)){
            visit=yard;
            return true;
        }
        if(nature(SOCIABILITY)<35 && !self.isBaby())return false;
        if(kind==Kindred.SWIM || self.isInWater())return watch(peer,SCHOOL);
        if(self.distanceToSqr(peer)>6 && (peer.getId()<self.getId() || self.isBaby()))return watch(peer,HERD);
        return self.distanceToSqr(peer)<6 && (seed&3)==0 && watch(peer,HUDDLE);
    }
    @Override public boolean canUse(){
        if(!(self.level() instanceof ServerLevel l))return false;
        long now=l.getGameTime();
        if(pending!=null && now>pending.until())pending=null;
        if(invited!=null && now-invited.began>40)invited=null;
        if(invited==null && pending==null && now<assess){
            // A sleepy pet should notice its owner's hearth before the
            // optional random stroll moves it away. Once, on first wake.
            if(self.tickCount>3 || !(self instanceof TamableAnimal t) || !t.isTame()
                    || Everyday.ground(self).energy()>=23)return false;
        }
        assess=now+59+floorMod(31*self.getId()+self.tickCount,87);
        if(busy(self) || self instanceof TamableAnimal t && t.isInSittingPose()
                || self instanceof Cat c && c.isLying() || self instanceof AbstractHorse h && h.isEating())return false;
        if(self.getLastHurtByMob()!=null && self.tickCount-self.getLastHurtByMobTimestamp()<130)return false;
        var seed=Temperament.mix(Temperament.seed(Life.identity(self))+floorDiv(now,167));
        companion=null;toy=null;visit=null;work=WAIT;
        hello=Recall.Hello.PLAIN;
        atPlace=paused=false;
        var home=Everyday.begin(self);
        if(invited!=null){
            var wait=invited;
            invited=null;
            if(l.getEntity(wait.visitor) instanceof ServerPlayer p && wait.active(self,p,now)
                    && watch(p,GIVE_SPACE)){
                room=wait;
                return true;
            }
        }
        if(pending!=null){
            var request=pending;
            pending=null;
            if(l.getEntity(request.visitor()) instanceof ServerPlayer p && request.valid(p.getUUID(),now)
                    && self.distanceToSqr(p)<=64 && YardCompany.familiar(Everyday.owner(self),home.rider(),p.getUUID())
                    && reach(request.turn(),request.activity())){
                game=new YardCompany(self,p,request);
                companion=p;
                return true;
            }
        }
        var person=keeper(l,home);
        if(friend(l,person,home,now,seed))return true;
        if(kind==Kindred.SWIM || self.isInWater())return group(l,home,seed);
        if(kind==Kindred.FLIER && !self.onGround())return (seed&3)==0 && group(l,home,seed);
        if(!self.onGround())return false;
        var at=self.blockPosition();
        boolean rain=l.isRainingAt(at);
        int sun=floorMod(l.getOverworldClockTime()+floorMod(Temperament.seed(Life.identity(self)),1180)-590,24000);
        boolean tired=home.energy()<32 || sun>=13690 && sun<=21600;
        if(rain && nature(SENSITIVITY)>34 && site(l,at,SHELTER,seed))return true;
        if(kind==Kindred.CAT && (rain || tired || (seed&3)!=1)){
            if(nature(INDEPENDENCE)>44 && (reach(Pasture.remembered(l,self,home.bed(),PERCH),PERCH)
                    || site(l,at,PERCH,seed)))return true;
            if(site(l,at,HEARTH,seed))return true;
        }
        if(home.water()<=42 && site(l,at,DRINK,seed))return true;
        if(home.food()<=48 && (kind==Kindred.GRAZER || kind==Kindred.LITTLE || self instanceof AbstractHorse)){
            if(reach(Pasture.remembered(l,self,home.grazing(),FORAGE),FORAGE))return true;
            if(site(l,at,FORAGE,seed))return true;
        }
        if(tired){
            if(reach(Pasture.remembered(l,self,home.bed(),COME_HOME),COME_HOME))return true;
            if(site(l,at,BEDSIDE,seed) || site(l,at,SHELTER,seed))return true;
            if(person!=null && curl(kind,self instanceof TamableAnimal t && t.isTame(),
                    home.energy(),self.distanceToSqr(person),rain) &&
                    Pasture.allowed(l,self,at,SUNNING))return reach(self.position(),SUNNING);
        }
        if(kind==Kindred.MOUNT && home.rides()>1 && (seed&7)==0 &&
                reach(Pasture.remembered(l,self,home.landing(),LANDING),LANDING))return true;
        if(group(l,home,seed))return true;
        return !rain && !tired && (seed&3)==0 && site(l,at,SUNNING,seed);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        began=self.level().getGameTime();settled=-1;step=0;done=false;
        sat=lay=ate=interested=false;
        pace=switch(work){
            case FETCH,BRING,SHY->1.02+nature(COURAGE)*.0022;
            case REASSURE,MIND_YOUNG,GREET->.81+nature(LOYALTY)*.0026;
            default->.56+nature(CURIOSITY)*.003;
        };
        if(work==GREET)pace=switch(hello){
            case TURN->1.12+nature(PLAYFULNESS)*.002;
            case SHELF->.60;
            case HALT->.81+nature(COURAGE)*.0021;
            case SLOW->.53;
            default->pace;
        };
        length=switch(work){
            case HEARTH,BEDSIDE,COME_HOME,SHELTER,PERCH,SUNNING->97+nature(PATIENCE);
            case REASSURE,WATCH_ROD->61+nature(LOYALTY);
            case FORAGE,DRINK->38;
            case VISIT->visit.duration+nature(PATIENCE)/6;
            case GREET,HERD,HUDDLE,SCHOOL,MIND_YOUNG->26+nature(SOCIABILITY)/2;
            case FETCH,BRING,SHY->8;
            default->30;
        };
    }
    @Override public boolean canContinueToUse(){
        if(done || busy(self) || pending!=null || invited!=null)return false;
        if(companion instanceof ServerPlayer && (self instanceof net.minecraft.world.entity.OwnableEntity || self instanceof Fox)
                && !Everyday.owner(self).equals(companion.getUUID()))return false;
        if(room!=null)return room.active(self,(ServerPlayer)companion,self.level().getGameTime());
        if(work==GREET && (!visual() || atPlace && companion.distanceToSqr(where)>36))return false;
        if(game!=null)return game.active(self.level().getGameTime());
        if(line!=null)return line.active(self.level().getGameTime());
        if(visit!=null && !visit.available(self,(Mob)companion))return false;
        long t=self.level().getGameTime()-began;
        if(t<0 || t>126+length || companion!=null && (!companion.isAlive() || companion.isRemoved()
                || companion.level()!=self.level() || companion.isSpectator() || self.distanceToSqr(companion)>225))return false;
        if(toy!=null && (!stick(toy,companion) || (work==BRING && toy.distanceToSqr(self)>4)))return false;
        return true;
    }
    private boolean visual(){
        if(companion==null)return true;
        if(!self.hasLineOfSight(companion))return false;
        return !companion.isInvisible();
    }
    private void look(long now){
        var aim=work==FETCH?toy:work==WATCH_ROD && companion instanceof ServerPlayer p && p.fishing!=null?
                p.fishing:companion;
        if(work==GREET && (hello==Recall.Hello.SHELF || hello==Recall.Hello.SLOW))
            self.getLookControl().setLookAt(companion.getX(),companion.getEyeY()-.74,companion.getZ(),23,24);
        else if(aim!=null)self.getLookControl().setLookAt(aim,24,28);
        else if(work==FORAGE || work==DRINK || work.rest()){
            Vec3 front=self.getLookAngle().multiply(1,0,1).normalize().scale(.89);
            self.getLookControl().setLookAt(self.getX()+front.x,self.getY()+.024,self.getZ()+front.z,18,24);
        }
    }
    private void rest(){
        if(self.isInWater() || !self.onGround())return;
        if(work==FORAGE && self instanceof AbstractHorse h && !h.isEating()){
            h.setEating(true);ate=true;
        }
        if((work==GREET || work==REASSURE) && self instanceof Fox fox && !fox.isInterested()){
            fox.setIsInterested(true);interested=true;
        }
        if((work==WATCH_ROD || work==GREET || work==REASSURE) && self instanceof Wolf w && !w.isInterested()){
            w.setIsInterested(true);interested=true;
        }
        if(work.rest() || work==REASSURE || work==WATCH_ROD ||
                work==GREET && atPlace && hello==Recall.Hello.SHELF){
            if(self instanceof Cat c && !c.isLying()){c.setLying(true);lay=true;}
            else if(self instanceof TamableAnimal a && a.isTame() && !a.isInSittingPose()){
                a.setInSittingPose(true);sat=true;
            }
        }
    }
    private boolean carry(){
        // This is the very stick dropped by the keeper. No copy, new
        // loot, permanent pickup restriction or cross-wall retrieval.
        if(!stick(toy,companion) || !self.hasLineOfSight(toy) || self.isInWater() || toy.isInWater())return false;
        var mouth=self.getEyePosition().add(self.getLookAngle().scale(.47)).add(0,-.23,0);
        if(toy.distanceToSqr(mouth)>2.78 || !self.level().noCollision(toy,
            toy.getBoundingBox().move(mouth.subtract(toy.position()))))return false;
        toy.setPickUpDelay(7);
        var move=mouth.subtract(toy.position()).scale(.87);
        toy.setDeltaMovement(move.add(0,.035,0));
        toy.needsSync=true;
        return true;
    }
    // A navigation path can finish at the near edge of the last
    // voxel. Walk the remaining fraction, particularly to lower the
    // muzzle over a dropped stick. Movement still collides normally.
    static boolean closeEnoughToStep(double sq,double height,boolean ground,boolean sees){
        return ground && sees && sq>=0 && sq<=5.76 && abs(height)<=.65;
    }
    static boolean landed(Action work,boolean grounded,boolean sameBlock){
        if(!work.rest() && !work.food() && work!=DRINK)return true;
        return grounded && (work==HUDDLE || sameBlock);
    }
    private boolean lastStep(){
        if(!closeEnoughToStep(self.distanceToSqr(where),self.getY()-where.y,self.onGround() && !self.isInWater(),visual()) ||
                work==FETCH && !self.hasLineOfSight(toy))return false;
        var delta=where.subtract(self.position()).multiply(1,0,1);
        if(delta.horizontalDistance()<.08)return false;
        var foot=delta.normalize().scale(.20);
        if(!self.level().noCollision(self,self.getBoundingBox().move(foot)))return false;
        self.getMoveControl().setWantedPosition(where.x,where.y,where.z,min(.79,pace));
        return true;
    }
    @Override public void tick(){
        if(done || !(self.level() instanceof ServerLevel l))return;
        long now=l.getGameTime();
        if(room!=null){done=room.step(self,(ServerPlayer)companion,now);return;}
        if(game!=null){done=game.step(l,now);return;}
        if(line!=null){done=line.tick(l,now);return;}
        if(work==BRING && !carry()){done=true;return;}
        look(now);
        boolean fixed=work==WATCH || work==WATCH_ROD || atPlace;
        if(companion!=null && !fixed && work!=MIND_YOUNG && work!=FETCH)where=companion.position();
        if(work==FETCH)where=toy.position();
        double near=switch(work){
            case GREET->atPlace?.72:switch(hello){
                case TURN->paused?1.48:3.38;
                case SHELF->1.22;
                case SLOW->2.49;
                case HALT->1.98;
                default->1.11+(self.getBbWidth()+companion.getBbWidth())*.35;
            };
            case REASSURE,BRING,MIND_YOUNG,HUDDLE->1.11+(self.getBbWidth()+companion.getBbWidth())*.35;
            case SCHOOL,HERD->1.57+self.getBbWidth()*.82;
            case VISIT->visit.distance(self,(Mob)companion);
            case FETCH->.94;
            case SHY->1.84;
            default->.72;
        };
        var nav=self.getNavigation();
        if(atPlace && settled>=0 && (!self.onGround() || !self.blockPosition().equals(BlockPos.containing(where)))){
            done=true;return;
        }
        if(settled<0){
            if(self.distanceToSqr(where)>near*near || !visual()){
                if(nav.isDone() && lastStep())return;
                if(now>=step){
                    if(!l.hasChunkAt(BlockPos.containing(where)) ||
                        !nav.moveTo(where.x,where.y,where.z,pace)){done=true;return;}
                    step=now+18;
                }
                return;
            }
            // The approach to a shelf crosses the arrival radius while
            // the cat is still in the air. Begin the whole rest on landing.
            if(!landed(atPlace?COME_HOME:work,self.onGround(),self.blockPosition().equals(BlockPos.containing(where)))){
                if(self.onGround())lastStep();
                return;
            }
            nav.stop();
            if(work==FETCH){
                if(!carry()){done=true;return;}
                work=BRING;step=0;began=now;return;
            }
            settled=now;
            rest();
            if(work==GREET && kind==Kindred.MOUNT && self instanceof AbstractHorse && nature(SOCIABILITY)>38)
                self.playSound(net.minecraft.sounds.SoundEvents.HORSE_BREATHE,.4F,.91F+nature(PRIDE)*.002F);
        }
        if(work==GREET && hello==Recall.Hello.TURN && !paused && now-settled>=16+nature(PATIENCE)/6){
            // Pause where the keeper used to catch up. Come the last
            // two strides at a walk, even if the keeper stays put.
            paused=true;settled=-1;step=0;pace=.74;
            return;
        }
        if(!visual() || !fixed && self.distanceToSqr(where)>pow(near+1.26,2) ||
                !landed(work,self.onGround(),self.blockPosition().equals(BlockPos.containing(where)))){
            done=true;return;
        }
        if(visit!=null){
            if(self.distanceToSqr(companion)>pow(near+.69,2)){done=true;return;}
            visit.beside(l,self,(Mob)companion,now-settled);
        }
        if(now-settled<length)return;
        done=true;
        if(visit!=null){visit.finish(l,self,(Mob)companion);return;}
        if((work==DRINK || work==FORAGE || work.rest() && work!=HUDDLE) &&
                !Pasture.allowed(l,self,self.blockPosition(),work))return;
        if(work==BRING){
            if(toy==null || toy.distanceToSqr(companion)>6.25)return;
            toy.setDeltaMovement(companion.position().subtract(toy.position()).normalize().scale(.16));
            toy.setNoPickUpDelay();
            toy.needsSync=true;
            Life.remember(self,companion,CATCH,"the_stick");
            Life.remember(companion,self,CATCH,"got_it_back");
            l.sendParticles(ParticleTypes.HEART,self.getX(),self.getEyeY()+.23,self.getZ(),1,.1,.09,.1,.017);
        }
        if(companion!=null)switch(work){
            case MIND_YOUNG->{
                Life.remember(self,companion,MET,"stood_guard");
                Life.remember(companion,self,MET,"familiar_footsteps");
            }
            case REASSURE->Life.remember(self,companion,HELP,"close_while_hurt");
            case GREET->{
                if(atPlace && !Pasture.allowed(l,self,self.blockPosition(),hello==Recall.Hello.SHELF?PERCH:LANDING))return;
                Life.remember(self,companion,RETURN,hello.memory);
            }
            case WATCH_ROD->Life.remember(self,companion,SHARED,"line_in_water");
            default->{}
        }
        if(work==DRINK || work.food() || work.rest() || work==MIND_YOUNG || work==GREET || work==BRING){
            UUID id=companion==null?LifeHistory.NONE:Life.identity(companion);
            Everyday.keep(self,Everyday.ground(self).refresh(FamiliarGround.here(self),work,id));
        }
    }
    @Override public void stop(){
        self.getNavigation().stop();
        room=null;
        if(game!=null){game.release();game=null;}
        if(line!=null){line.stop();line=null;}
        if(sat && self instanceof TamableAnimal a && !a.isOrderedToSit())a.setInSittingPose(false);
        if(lay && self instanceof Cat c)c.setLying(false);
        if(ate && self instanceof AbstractHorse h)h.setEating(false);
        if(interested && self instanceof Wolf w)w.setIsInterested(false);
        if(interested && self instanceof Fox fox)fox.setIsInterested(false);
        assess=self.level().getGameTime()+(settled>=0?151:55)+floorMod(self.getId()*7+self.tickCount,106);
        work=WAIT;companion=null;toy=null;where=null;visit=null;done=true;
    }
}
