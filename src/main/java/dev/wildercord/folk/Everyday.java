package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.wildlife.BondedSkyray;
import net.minecraft.world.entity.animal.fox.Fox;
import dev.wildercord.world.sites.oathhold.TournamentRound;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;

public final class Everyday {
    private Everyday(){}
    private static final AttachmentType<FamiliarGround> HAUNTS=AttachmentRegistry.create(
        Wildercord.id("familiar_ground"),b->b.persistent(FamiliarGround.CODEC));
    // Wild animals can weigh up an idle action without a disk record.
    // Completed visits, found places, bonds and tame animals persist.
    private static final AttachmentType<FamiliarGround> TODAY=AttachmentRegistry.create(
        Wildercord.id("considering_ground"),b->{});
    private static final AttachmentType<Bridleway> TRACK=AttachmentRegistry.create(
        Wildercord.id("walked_track"),b->b.persistent(Bridleway.CODEC));
    static Bridleway trail(Mob m){
        var trail=m.getAttached(TRACK);
        if(trail!=null && (!RideHome.eligible(m) || !trail.keeper().equals(owner(m)) || Life.temporary(m))){
            m.removeAttached(TRACK);
            return null;
        }
        return trail;
    }
    static void trail(Mob m,Bridleway route){
        if(!Life.temporary(m) && RideHome.eligible(m) && route.keeper().equals(owner(m)))
            m.setAttached(TRACK,route);
    }
    private static final AttachmentType<Ride> TOGETHER=AttachmentRegistry.create(Wildercord.id("riding_out"),b->{});
    private static final AttachmentType<List<Offered>> FOOD=AttachmentRegistry.create(Wildercord.id("offered_today"),b->{});
    private static final AttachmentType<Long> ALARM=AttachmentRegistry.create(Wildercord.id("last_startle"),b->{});
    static void init(){
        FamilyTable.init();
        Fireside.init();
        ServerEntityEvents.ENTITY_LOAD.register((e,l)->{
            if(e instanceof Mob m)enrol(m);
        });
        ServerLivingEntityEvents.MOB_CONVERSION.register((from,into,params)->{
            if(params.type()!=net.minecraft.world.entity.ConversionType.SINGLE || Life.temporary(from)
                    || Life.temporary(into) || !Kindred.of(from.getType()).knows()
                    || !Kindred.of(into.getType()).knows())return;
            Life.inherit(from,into);
            FamilyTable.register(into);
            var before=from.getAttached(HAUNTS);
            if(before!=null)keep(into,before);
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register(Everyday::hurt);
        ServerLivingEntityEvents.AFTER_DEATH.register(Everyday::loss);
        UseEntityCallback.EVENT.register((player,l,hand,entity,hit)->{
            if(!(entity instanceof Mob m) || m instanceof Life.Journal || Life.temporary(m) || hand!=InteractionHand.MAIN_HAND ||
                    !(l instanceof ServerLevel level) || !(player instanceof ServerPlayer p) || !close(p,m))
                return InteractionResult.PASS;
            Kindred family=Kindred.of(m.getType());
            if(!family.wild() && !family.companion())return InteractionResult.PASS;
            var held=p.getItemInHand(hand);
            if(p.isSecondaryUseActive() && YardCompany.feather(held) && !m.isPassenger() && !m.isVehicle()
                    && m.getTarget()==null && !m.isSleeping() && !m.isNoAi() && !m.isLeashed()
                    && (family.companion() || m instanceof OwnableEntity)){
                if(YardCompany.familiar(owner(m),ground(m).rider(),p.getUUID())){
                    AnimalDay.touch(level,m,p);
                    return InteractionResult.SUCCESS;
                }
            }
            // Observe the ordinary interaction. A rejected treat, an
            // offhand action or just holding an apple proves nothing.
            if(!held.isEmpty() && m instanceof Animal a && a.isFood(held)){
                List<Offered> q=level.getAttachedOrCreate(FOOD,ArrayList::new);
                if(q.size()<64 && q.stream().noneMatch(e->e.actor==a || e.giver==p))
                    q.add(new Offered(a,p,held,held.getCount(),a.getHealth(),a.getAge(),a.isInLove(),owner(a),
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).toString()));
            }
            return InteractionResult.PASS;
        });
        ServerTickEvents.END_LEVEL_TICK.register(l->{
            var q=l.getAttached(FOOD);
            if(q!=null && !q.isEmpty()){
                for(var gift:q)gift.finish(l);
                q.clear();
            }
            // O(connected players), not a scan of all possible mounts.
            for(var p:l.players())if((p.tickCount&7)==0)ride(l,p);
        });
    }
    static UUID owner(Mob m){
        if(m instanceof Fox fox)return FoxFriend.keeper(fox);
        if(m instanceof BondedSkyray ray && ray.owner()!=null)return ray.owner();
        if(m instanceof net.minecraft.world.entity.TamableAnimal pet && !pet.isTame()
                || m instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse && !horse.isTamed())
            return LifeHistory.NONE;
        return m instanceof OwnableEntity o && o.getOwnerReference()!=null?o.getOwnerReference().getUUID():LifeHistory.NONE;
    }
    static boolean close(ServerPlayer p,Mob m){
        return p.isAlive() && !p.isSpectator() && !p.isInvisible() && m.isAlive() && m.level()==p.level()
            && !m.isRemoved() && p.distanceToSqr(m)<=20 && p.hasLineOfSight(m);
    }
    /** Reassign existing private directions at the moment of a handover.
     * Past meetings and the animal's own habits stay in its history. */
    public static void reassign(net.minecraft.world.entity.animal.equine.AbstractHorse m){
        if(m.hasAttached(TRACK))trail(m);
        var prior=m.getAttached(HAUNTS);
        if(prior!=null){
            var next=prior.withKeeper(owner(m),true);
            if(next!=prior)m.setAttached(HAUNTS,next);
        }
    }
    static void enrol(Mob m){
        if(m.hasAttached(TRACK))trail(m);
        if(m instanceof Life.Journal || Life.temporary(m))return;
        Kindred kind=Kindred.of(m.getType());
        if(!kind.companion() && !kind.wild() && !kind.hunts())return;
        int idle=8;
        for(var current:m.getGoalSelector().getAvailableGoals()){
            if(current.getGoal() instanceof AnimalDay || current.getGoal() instanceof HoldGround)return;
            if(current.getGoal() instanceof RandomStrollGoal)idle=Math.min(idle,current.getPriority());
        }
        if(kind.hunts())m.getGoalSelector().addGoal(HoldGround.priority(m),new HoldGround(m,kind));
        else{
            int priority=Math.max(5,idle-1);
            Fireside.enrol(m,priority);
            m.getGoalSelector().addGoal(priority,new AnimalDay(m,kind));
        }
    }
    static boolean hasHome(Mob m){return m.hasAttached(HAUNTS);}
    public static java.util.Optional<FamiliarGround> savedGround(Mob m){
        return java.util.Optional.ofNullable(m.getAttached(HAUNTS));
    }
    private static boolean managed(Mob m){
        return m instanceof OwnableEntity || m instanceof BondedSkyray || m instanceof Fox;
    }
    public static FamiliarGround ground(Mob m){
        var before=m instanceof BondedSkyray ray?ray.route():null;
        if(before==null)before=m.getAttached(HAUNTS);
        if(before==null)before=m.getAttached(TODAY);
        long now=m.level().getGameTime();
        var day=before==null?FamiliarGround.first(Life.identity(m),now):before.at(now);
        return day.withKeeper(owner(m),managed(m));
    }
    static FamiliarGround begin(Mob m){
        if(m.hasAttached(TRACK))trail(m);
        var day=ground(m);
        if(Life.temporary(m))return day;
        var saved=m.getAttached(HAUNTS);
        if(saved!=null){
            if(!saved.keeper().equals(day.keeper()) || !saved.rider().equals(day.rider()))keep(m,day);
        }else if(!day.keeper().equals(LifeHistory.NONE) || m.hasCustomName() || m.isPersistenceRequired()
                 || !Life.history(m).ties().isEmpty())keep(m,day);
        else if(!m.hasAttached(TODAY))m.setAttached(TODAY,day);
        return day;
    }
    static void keep(Mob m,FamiliarGround now){
        if(Life.temporary(m))return;
        if(m.hasAttached(TODAY))m.removeAttached(TODAY);
        var next=now.withKeeper(owner(m),managed(m));
        if(m instanceof BondedSkyray ray)ray.rememberLanding(next);
        else m.setAttached(HAUNTS,next);
    }
    private record Offered(Animal actor,ServerPlayer giver,ItemStack food,int before,float health,int age,
                           boolean mating,UUID keeper,String flavour){
        void finish(ServerLevel l){
            if(actor.level()!=l || Life.temporary(actor) || !close(giver,actor) || flavour.length()>96)return;
            UUID actual=owner(actor);
            if(!actual.equals(keeper) && !actual.equals(giver.getUUID()))return;
            boolean consumed=food.getCount()<before && (giver.getMainHandItem()==food || food.isEmpty());
            boolean changed=actor.getHealth()>health || !mating && actor.isInLove() ||
                age<0 && actor.getAge()>age+2 || !keeper.equals(owner(actor)) && owner(actor).equals(giver.getUUID());
            if(!consumed && !(giver.isCreative() && changed))return;
            if(!keeper.equals(LifeHistory.NONE) && !keeper.equals(giver.getUUID()))return;
            var past=ground(actor);
            boolean favourite=past.dish().equals(flavour);
            if(past.lastVisit()>=0 && l.getGameTime()-past.lastVisit()<19)return;
            keep(actor,past.greet(giver.getUUID(),FamiliarGround.here(actor),flavour));
            Life.remember(actor,giver,FED,favourite?"old_favourite":"fed_by_hand");
            if(favourite && owner(actor).equals(giver.getUUID()) && actor.isAlive())
                actor.getLookControl().setLookAt(giver,18,17);
        }
    }
    private record Ride(Mob mount,UUID keeper,Vec3 last,long began,double blocks,Bridleway.Ride line){}
    private static void ride(ServerLevel l,ServerPlayer p){
        Ride r=p.getAttached(TOGETHER);
        Mob next=p.getVehicle() instanceof Mob m && m.getControllingPassenger()==p &&
            Kindred.of(m.getType())==Kindred.MOUNT && !Life.temporary(m)?m:null;
        long now=l.getGameTime();
        if(r!=null && (r.mount!=next || !owner(r.mount).equals(r.keeper) || !p.isAlive() || p.isSpectator())){
            p.removeAttached(TOGETHER);
            var m=r.mount;
            if(m.level()==l && !Life.temporary(m) && (!(m instanceof Life.Journal journal) || journal.writable()) && owner(m).equals(r.keeper) && !m.isRemoved() && m.isAlive() && p.isAlive() && !p.isSpectator()
                    && r.blocks>=14 && now>=r.began+48 && m.distanceToSqr(p)<64){
                var past=ground(m);
                boolean train=!managed(m) || r.keeper.equals(p.getUUID());
                if(train)RideHome.dismount(r.line,l,m,p,past.rides());
                var trip=Life.history(m).last(p.getUUID(),TRIP);
                if((trip==null || now-trip.when()>=407) && (!train || past.lastRide()<0 || now-past.lastRide()>=407)){
                    if(train)keep(m,past.homecoming(p.getUUID(),FamiliarGround.here(m)));
                    Life.remember(m,p,TRIP,train?"ride_home":"borrowed_saddle");
                    if(Life.history(p).last(Life.identity(m),TRIP)==null || train && past.rides()==4)
                        Life.remember(p,m,TRIP,train?"ride_home":"borrowed_saddle");
                }
            }
            r=null;
        }
        if(next==null || !p.isAlive() || p.isSpectator())return;
        Vec3 at=next.position();
        double step=r==null?0:r.last.distanceTo(at);
        var trail=r==null?RideHome.begin(l,next,p):r.line;
        RideHome.observe(trail,l,next,false);
        p.setAttached(TOGETHER,r==null?new Ride(next,owner(next),at,now,0,trail):
                new Ride(next,r.keeper,at,r.began,r.blocks+(step>0.18 && step<18?step:0),trail));
    }
    private static void hurt(LivingEntity entity,DamageSource source,float base,float taken,boolean blocked){
        if(blocked || taken<=0 || !(entity instanceof Mob m) || !(m.level() instanceof ServerLevel l)
                || !(source.getEntity() instanceof LivingEntity other) || other==m || !m.isAlive() || Life.temporary(other)
                || !Kindred.of(m.getType()).knows() || TournamentRound.duelist(m) || TournamentRound.duelist(other))return;
        Kindred kind=Kindred.of(m.getType());
        var attacker=Life.identity(other);
        var last=Life.history(m).last(attacker,HARM);
        if(last!=null && l.getGameTime()>=last.when() && l.getGameTime()-last.when()<280)return;
        String detail=kind.hunts()?(source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)?"shot":"wounded"):"hurt";
        Life.remember(m,attacker,HARM,detail,null,Math.clamp((int)Math.ceil(taken),1,72));
    }
    private static void loss(LivingEntity entity,DamageSource source){
        if(!(entity instanceof Mob fallen) || !(fallen.level() instanceof ServerLevel l))return;
        Kindred kind=Kindred.of(fallen.getType());
        if(!kind.knows() || Life.temporary(fallen) || TournamentRound.duelist(fallen))return;
        LivingEntity cause=source.getEntity() instanceof LivingEntity killer?killer:null;
        if(cause!=null && cause!=fallen && (cause instanceof Mob && Kindred.of(cause.getType()).knows()
                || cause instanceof ServerPlayer && (kind==Kindred.CHAMPION || kind==Kindred.TEACHER)))
            Life.remember(cause,fallen,WON,"last_stand");
        if(fallen instanceof net.minecraft.world.entity.npc.villager.Villager villager)
            FamilyTable.loss(l,villager,cause);
        if(!kind.hunts() && !kind.wild() && !kind.companion())return;
        long now=l.getGameTime();
        var near=l.getEntitiesOfClass(Mob.class,fallen.getBoundingBox().inflate(10,5,10),
            a->a!=fallen && a.getType()==fallen.getType() && !a.isNoAi() && a.isAlive()
                && a.distanceToSqr(fallen)<=100 && a.getAttachedOrElse(ALARM,0L)<=now && a.hasLineOfSight(fallen));
        near.sort(Comparator.comparingDouble(fallen::distanceToSqr));
        for(int i=0;i<Math.min(4,near.size());i++){
            var a=near.get(i);
            a.setAttached(ALARM,now+317);
            boolean saw=cause!=null && !Life.temporary(cause) && cause!=a && a.distanceToSqr(cause)<=256 && !cause.isInvisible() && a.hasLineOfSight(cause);
            Life.remember(a,Life.identity(fallen),LOSS,"nearby_fall",saw?cause:null,0);
            if(saw)Life.remember(a,cause,FRIGHT,"saw_it");
        }
    }
}
