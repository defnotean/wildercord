package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadTrip.*;

/**
 * A worker takes their own afternoon off. The vanilla merchant and their
 * brain, bed, profession, restock clock and home radius never change.
 * Only people actually on an outing have a driver.
 */
public final class RoadCompany {
    private RoadCompany(){}
    public record Cloth(BlockPos patch,long served){}
    private static final AttachmentType<RoadTrip> EXCURSION=AttachmentRegistry.create(
            Wildercord.id("road_company"),b->b.persistent(RoadTrip.CODEC));
    private static final AttachmentType<Appointment> LINK=AttachmentRegistry.create(
            Wildercord.id("road_friend"),b->b.persistent(Appointment.CODEC));
    private static final AttachmentType<Long> TURN=AttachmentRegistry.create(Wildercord.id("road_turn"),b->{});
    private static final AttachmentType<Long> SEARCH=AttachmentRegistry.create(Wildercord.id("road_search"),b->{});
    private static final AttachmentType<Long> WORK=AttachmentRegistry.create(Wildercord.id("road_making"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
    private static final AttachmentType<Long> BOWL=AttachmentRegistry.create(Wildercord.id("road_bowl"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
    private static final AttachmentType<Cloth> TABLE=AttachmentRegistry.create(Wildercord.id("road_lunch"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Cloth::patch,ByteBufCodecs.VAR_LONG,
                    Cloth::served,Cloth::new),AttachmentSyncPredicate.all()));

    /** The two swallow beats are also sampled by the hand performance. */
    public static int bite(boolean bowl,int which){
        return bowl?(which==0?23:64):(which==0?28:75);
    }
    static void crumbs(Mob m,ServerLevel l,net.minecraft.world.item.Item item,int count){
        double yaw=Math.toRadians(m.getYRot());
        l.playSound(null,m.blockPosition(),SoundEvents.GENERIC_EAT.value(),SoundSource.NEUTRAL,.37F,1.03F);
        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,item),m.getX()-.317*Math.sin(yaw),
                m.getEyeY()-.077,m.getZ()+.317*Math.cos(yaw),count,.055,.052,.055,.011);
    }
    public static long supper(LivingEntity actor){return actor.getAttachedOrElse(BOWL,-1L);}
    public static long making(LivingEntity actor){return actor.getAttachedOrElse(WORK,-1L);}
    public static @Nullable Cloth lunch(LivingEntity actor){return actor.getAttached(TABLE);}
    static @Nullable RoadTrip trip(LivingEntity actor){return actor.getAttached(EXCURSION);}
    static long turn(LivingEntity actor){return actor.getAttachedOrElse(TURN,0L);}
    static void changed(LivingEntity actor){actor.setAttached(TURN,turn(actor)+1);}
    static String dimension(ServerLevel level){return level.dimension().identifier().toString();}
    static Component text(String key,Object... args){return Component.translatable("company.wildercord."+key,args);}
    static String name(Mob actor,RoadHand role){return role.name(Life.identity(actor));}

    static void tell(Mob actor,RoadHand role,ServerPlayer p,String key,Object... args){
        say(actor,p,name(actor,role),key,args);
    }

    static void say(Mob actor,ServerPlayer p,String speaker,String key,Object... args){
        if(!p.isAlive() || p.level()!=actor.level() || actor.distanceToSqr(p)>144 || !p.hasLineOfSight(actor))return;
        var words=text(key,args);
        String line=words.getString();
        // Dedicated servers may have no local translation table.
        if(line.contains("company.wildercord."))p.sendSystemMessage(Component.literal(speaker+"  ")
                .withColor(0xE7C478).append(words.copy().withColor(0xECF5F9)));
        else Aside.to(p,actor,speaker,line,true);
    }

    static boolean visitor(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative();
    }
    static boolean near(ServerPlayer p,Mob worker){
        return visitor(p) && worker.level()==p.level() && worker.isAlive() && !worker.isRemoved()
                && p.distanceToSqr(worker)<=36 && p.hasLineOfSight(worker);
    }
    static boolean trading(Mob actor){return actor instanceof AbstractVillager m && m.isTrading();}
    static boolean free(Mob actor) {
        return actor.isAlive() && !actor.isRemoved() && !actor.isNoAi() && !actor.isSleeping()
                && !actor.isBaby() && !actor.isPassenger() && !trading(actor)
                && !actor.isOnFire() && actor.hurtTime<=0 && actor.getTarget()==null
                && (!(actor instanceof Villager v) || !v.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE));
    }
    static boolean daytime(ServerLevel l){
        return Math.floorMod(l.getOverworldClockTime(),24000)<11700;
    }

    static final class Driver {
        long apart=-1,nextStep,holdUntil,renew;
        boolean spoke,via,observed;
        @Nullable BlockPos destination;
        @Nullable WalkTarget course;
    }
    // No value points back to its key. Drop the driver on ordinary chunk
    // unload, then resume the persisted stage alongside the same entity.
    private static final Map<Mob,Driver> LIVE=new WeakHashMap<>();
    static void init(){
        RoadCall.init();
        ServerEntityEvents.ENTITY_LOAD.register((e,l)->{
            if(e instanceof Mob m && m.hasAttached(EXCURSION)){
                LIVE.put(m,new Driver());
                scene(m,trip(m));
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,l)->{
            if(!(e instanceof Mob m))return;
            if(m instanceof AbstractVillager)RoadCall.departing(m,l);
            if(LIVE.remove(m)==null)return;
            RoadSill.clear(m);
            var a=trip(m);
            if(a==null || a.leg()==Leg.BACK)return;
            var p=l.getServer().getPlayerList().getPlayer(a.guest());
            // Keep the trip itself across ordinary chunk unload. A new
            // reservation must be earned by the same host on resumption.
            if(p!=null && owns(m,p,a))Knock.finish(p,m);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(LIVE.isEmpty())return;
            boolean beat=server.getTickCount()%4==0;
            for(var actor:new ArrayList<>(LIVE.keySet())){
                if(!(actor.level() instanceof ServerLevel l) || l.getServer()!=server)continue;
                var active=trip(actor);
                var task=LIVE.get(actor);
                if(active==null || task==null || actor.isRemoved()){LIVE.remove(actor);continue;}
                if(actor instanceof Villager walker && active.trail().isPresent()){
                    RoadSill.step(walker,l,active);
                    if(!beat)keepCourse(walker,task);
                }
                if(beat)tick(l,actor,task,active);
                else if(actor instanceof Villager v && active.activity()==Activity.BENCH)
                    attend(v,l,active,task);
            }
        });
    }

    /** Do not let a work or gathering target chosen on the intervening
     * ticks take a guest away from an agreed journey. Panic always wins. */
    private static void keepCourse(Villager v,Driver task){
        if(!free(v))return;
        var brain=v.getBrain();
        if(brain.hasMemoryValue(MemoryModuleType.HURT_BY) ||
            brain.isActive(net.minecraft.world.entity.schedule.Activity.PANIC))return;
        var chosen=brain.getMemory(MemoryModuleType.WALK_TARGET).orElse(null);
        var wanted=task.course;
        // Leave the trip target present between route decisions. If we
        // just clear the memory, the villager can choose work before
        // MoveToTargetSink even starts and spend every step turning away.
        // The four-tick decision owns the stopping distance. In
        // particular, the last half-step into shelter must still happen.
        if(wanted!=null && !v.blockPosition().equals(task.destination)){
            if(chosen!=wanted)brain.setMemory(MemoryModuleType.WALK_TARGET,wanted);
        }else if(chosen!=null)brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        var nav=v.getNavigation();
        var path=nav.getPath();
        // Other brain behaviours can probe paths and change getTargetPos
        // without changing the path which the feet are actually following.
        if(path!=null && !path.isDone() && (wanted==null || !RoadTrail.toward(task.destination,path.getTarget())))nav.stop();
    }
    // A worker making the last step to a table can still be sent
    // for a stroll on any of the three ticks between decisions.
    private static void attend(Villager v,ServerLevel level,RoadTrip a,Driver task){
        var mind=v.getBrain();
        if(!a.tending(level.getGameTime(),free(v),mind.hasMemoryValue(MemoryModuleType.HURT_BY)
                || mind.isActive(net.minecraft.world.entity.schedule.Activity.PANIC)))return;
        if(at(v,a.stop()) || task.apart>=0){
            WayLife.stand(v);
            if(task.apart<0 && a.leg()==Leg.OUT){
                var guest=level.getServer().getPlayerList().getPlayer(a.guest());
                if(guest!=null && guest.level()==level && guest.distanceToSqr(v)<32
                        && !FolkTalk.listening(guest,v))placeFeet(v,a);
            }
        }else{
            var target=mind.getMemory(MemoryModuleType.WALK_TARGET).orElse(null);
            var nav=v.getNavigation();
            boolean foreign=target!=null && !a.stop().equals(target.getTarget().currentBlockPosition());
            if(foreign)mind.eraseMemory(MemoryModuleType.WALK_TARGET);
            if(!nav.isDone() && !a.stop().equals(nav.getTargetPos()))nav.stop();
        }
    }
    private static void scene(Mob actor,@Nullable RoadTrip trip){
        if(trip!=null && trip.leg()==Leg.HERE && trip.trail().isPresent()
                && trip.trail().get().stage()==RoadTrail.Stage.SHARE)actor.setAttached(BOWL,trip.trail().get().since());
        else actor.removeAttached(BOWL);
        if(trip!=null && trip.leg()==Leg.MAKING)actor.setAttached(WORK,trip.entered());
        else actor.removeAttached(WORK);
        if(trip!=null && trip.activity()==Activity.PICNIC && (trip.leg()==Leg.HERE || trip.leg()==Leg.EATING)){
            actor.setAttached(TABLE,new Cloth(trip.feature(),trip.leg()==Leg.EATING?trip.entered():-1));
        }else actor.removeAttached(TABLE);
    }
    static void set(Mob actor,@Nullable RoadTrip next){
        if(next==null){
            RoadSill.clear(actor);
            actor.removeAttached(EXCURSION);
            LIVE.remove(actor);
        }else{
            actor.setAttached(EXCURSION,next);
            LIVE.put(actor,new Driver());
        }
        changed(actor);
        scene(actor,next);
    }

    static boolean booked(ServerPlayer guest){
        var link=guest.getAttached(LINK);
        if(link==null)return false;
        // A stale guest link cannot keep someone busy after their partner
        // has been removed, changed dimensions or returned without them.
        var person=guest.level().getEntity(link.worker());
        if(guest.level().getGameTime()>=link.expires() || !(person instanceof Mob worker)
                || trip(worker)==null || !owns(worker,guest,trip(worker))){
            guest.removeAttached(LINK);
            return false;
        }
        return true;
    }
    static boolean owns(Mob m,ServerPlayer p,RoadTrip a){
        var link=p.getAttached(LINK);
        return link!=null && a.accepts(p.getUUID(),p.level().getGameTime())
                && link.forWorker(m.getUUID(),a,p.level().getGameTime());
    }

    static String start(Mob actor,RoadHand role,ServerPlayer guest,Activity kind,boolean quiet){
        return start(actor,role,guest,kind,quiet,null);
    }

    static String start(Mob actor,RoadHand role,ServerPlayer guest,Activity kind,boolean quiet,
                        RoadTrail.@Nullable Stop road){
        ServerLevel l=guest.level();
        long now=l.getGameTime();
        if(!near(guest,actor) || RoadHand.look(actor)!=role)return "observe";
        if(!free(actor) || trip(actor)!=null || booked(guest) || !RoadCall.available(actor,guest)
                || !Knock.free(guest,actor) || !Knock.peaceful(guest) || !Knock.peaceful(actor))return "busy";
        if(!daytime(l))return "late";
        var date=RoadCall.check(actor,role,guest);
        if(date!=null && date.ready(l.getOverworldClockTime()) && !date.guest().equals(guest.getUUID()))return "busy";
        var tie=Life.toward(actor,Life.identity(guest));
        if(tie.fear()>=10 || tie.resentment()>=12)return "space";
        if(RoadCall.unresolved(actor,guest))return "waited";
        if(road!=null && (kind!=Activity.WALK || RoadCall.memory(actor,guest,role)==null))return "another_day";
        if(now<actor.getAttachedOrElse(SEARCH,0L))return "search";
        if(kind!=Activity.WALK && !RoadCraft.supplies(guest.getInventory(),kind==Activity.PICNIC?
                RoadCraft.FOOD:RoadCraft.forHand(role).parts(),false))return "missing";
        actor.setAttached(SEARCH,now+24);
        var detour=road==null?null:RoadStops.choose(actor,guest,road);
        if(road!=null && detour==null)return "unavailable."+id(road);
        var site=detour==null?RoadSurvey.choose(l,actor,role,kind,RoadReplies.wish(actor,guest,kind)):detour.site();
        if(site==null)return kind==Activity.BENCH?"no_table":kind==Activity.PICNIC?"no_patch":"blocked";
        for(var other:LIVE.keySet()){
            var a=trip(other);
            if(a!=null && other.level()==l && a.leg()!=Leg.BACK && a.feature().equals(site.feature()))return "busy";
        }
        var next=RoadTrip.begin(guest.getUUID(),role.id,dimension(l),actor.blockPosition(),
                site.stop(),site.feature(),site.place(),kind,now,quiet);
        if(detour!=null)next=next.with(detour.trail());
        if(!next.fits(role.id,dimension(l)))return "blocked";
        if(!Knock.reserve(guest,actor,120))return "busy";
        RoadCall.accept(actor,guest);
        guest.setAttached(LINK,new Appointment(actor.getUUID(),now,next.expires()));
        set(actor,next);
        return "agreed";
    }

    static String confirm(Mob actor,RoadHand role,ServerPlayer p,Activity activity){
        var a=trip(actor);
        long now=p.level().getGameTime();
        if(!near(p,actor) || !free(actor) || a==null || !owns(actor,p,a) || a.leg()!=Leg.HERE
                || a.trail().isPresent() || activity!=a.activity() || !a.fits(role.id,dimension(p.level())) || RoadHand.look(actor)!=role
                || !settled(actor,p,a))return "changed";
        if(activity==Activity.WALK){
            home(actor,p,a,now);
            return "back_now";
        }
        boolean meal=activity==Activity.PICNIC;
        if(!RoadCraft.supplies(p.getInventory(),meal?RoadCraft.FOOD:RoadCraft.forHand(role).parts(),false))
            return "missing";
        if(a.expires()-now<160 || !intact(p.level(),role,a))return "changed";
        set(actor,a.move(meal?Leg.EATING:Leg.MAKING,now));
        return meal?"lay":role.id+".step";
    }

    static boolean stop(Mob m,ServerPlayer p){
        var a=trip(m);
        if(a==null || !near(p,m) || !owns(m,p,a))return false;
        home(m,p,a,p.level().getGameTime());
        return true;
    }

    private static void release(Mob actor,@Nullable ServerPlayer p,RoadTrip a){
        if(p==null || !a.guest().equals(p.getUUID()))return;
        var link=p.getAttached(LINK);
        if(link!=null && link.started()==a.started() && actor.getUUID().equals(link.worker())){
            p.removeAttached(LINK);
            Knock.finish(p,actor);
        }
    }
    static void home(Mob actor,@Nullable ServerPlayer guest,RoadTrip a,long now){
        release(actor,guest,a);
        set(actor,now>=a.started()+RESERVE+HOMEWARD?null:a.move(Leg.BACK,now));
    }
    private static boolean intact(ServerLevel l,RoadHand role,RoadTrip a){
        if(!RoadSurvey.clear(l,a.stop()))return false;
        return switch(a.activity()){
            case BENCH -> RoadSurvey.table(l,role,a.feature());
            case PICNIC -> RoadSurvey.clear(l,a.feature()) && l.getBlockState(a.feature()).isAir()
                    && !l.isRainingAt(a.feature()) && !l.isRainingAt(a.stop());
            case WALK -> true;
        };
    }
    static boolean at(Mob actor,BlockPos pos){
        return pos.closerToCenterThan(actor.position(),1.51) && Math.abs(actor.getY()-pos.getY())<1.1;
    }
    static boolean settled(Mob m,ServerPlayer p,RoadTrip a){
        return at(m,a.stop()) && m.distanceToSqr(p)<16 && p.hasLineOfSight(m);
    }

    static void move(Mob actor,BlockPos target,Driver task,long now,boolean home){
        if(now<task.nextStep && target.equals(task.destination))return;
        task.destination=target;
        task.nextStep=now+13;
        int curiosity=Life.trait(actor,Temperament.Trait.CURIOSITY);
        float pace=(home?.55F:.41F)+curiosity*.0011F;
        if(actor instanceof Villager villager){
            task.course=new WalkTarget(target,pace,0);
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET,task.course);
        }else actor.getNavigation().moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,pace);
    }
    static void waitHere(Mob actor,ServerPlayer p){
        var task=LIVE.get(actor);
        if(task!=null){task.course=null;task.destination=null;}
        if(actor instanceof Villager villager)villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        actor.getNavigation().stop();
        actor.getLookControl().setLookAt(p,35,26);
    }

    /** Finish the last half-step beside the object. A villager path
     * finishes in the right block, sometimes a full stride from the cup. */
    private static boolean placeFeet(Mob actor,RoadTrip a){
        if(a.activity()==Activity.WALK)return true;
        var object=a.feature();
        var tile=a.stop();
        double shift=a.activity()==Activity.PICNIC?-.145:.097;
        double x=tile.getX()+.5+(object.getX()-tile.getX())*shift;
        double z=tile.getZ()+.5+(object.getZ()-tile.getZ())*shift;
        double dx=actor.getX()-x,dz=actor.getZ()-z;
        if(dx*dx+dz*dz<=.043)return true;
        if(actor instanceof Villager v)v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        actor.getNavigation().stop();
        actor.getMoveControl().setWantedPosition(x,tile.getY(),z,.33);
        return false;
    }

    private static void faceTask(Mob actor,RoadTrip a){
        if(a.activity()==Activity.WALK)return;
        var object=a.feature();
        double x=object.getX()+.5,z=object.getZ()+.5;
        float yaw=(float)Math.toDegrees(Math.atan2(actor.getX()-x,z-actor.getZ()));
        float direction=net.minecraft.util.Mth.approachDegrees(actor.getYRot(),yaw,42);
        actor.setYRot(direction);
        actor.setYBodyRot(direction);
        actor.getLookControl().setLookAt(x,object.getY()+(a.activity()==Activity.PICNIC?.35:1.08),z,46,28);
    }

    private static void tick(ServerLevel l,Mob m,Driver driver,RoadTrip a){
        long now=l.getGameTime();
        var p=l.getServer().getPlayerList().getPlayer(a.guest());
        var job=RoadHand.look(m);
        if(!m.isAlive() || job==null || !a.fits(job.id,dimension(l)) || now<a.entered()
                || a.trail().isPresent() && now<a.trail().get().since()){
            release(m,p,a);
            set(m,null);
            return;
        }
        if(a.leg()==Leg.BACK){
            var route=a.trail().orElse(null);
            boolean home=at(m,a.door()) && (route==null ||
                RoadTrail.clearedDoor(route.stop(),a.door(),m.blockPosition()));
            if(home || now>=a.expires()){
                if(home && free(m) && p!=null && p.level()==l && m.distanceToSqr(p)<25 && !a.quiet())
                    tell(m,job,p,"home");
                set(m,null);
            }else if(free(m) && l.isLoaded(a.door())){
                if(route!=null && !driver.via && route.passed() && now-a.entered()<260
                        && route.via().distSqr(a.door())>4 && RoadSurvey.clear(l,route.via())){
                    if(at(m,route.via()) || m.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(a.door()))
                            <route.via().distSqr(a.door()))driver.via=true;
                    else{move(m,route.via(),driver,now,true);return;}
                }
                move(m,a.door(),driver,now,true);
            }
            return;
        }
        if(now>=a.expires() || !intact(l,job,a) || !daytime(l)){
            if(p!=null)tell(m,job,p,"weather");
            home(m,p,a,now);
            return;
        }
        if(!free(m) && !trading(m) || p!=null && (p.level()!=l || !visitor(p) || !owns(m,p,a)
                || p.hurtTime>0 || !Knock.free(p,m))){
            if(p!=null){
                if(a.trail().isPresent() && p.level()==l && p.isAlive() && m.distanceToSqr(p)<81
                        && (p.hurtTime>0 || m.hurtTime>0 || m.isOnFire() || m.getTarget()!=null
                        || m instanceof Villager v && v.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)))
                    RoadTale.record(m,p,a,RoadTale.Turn.DANGER,0,null);
                tell(m,job,p,"safe");
            }
            home(m,p,a,now);
            return;
        }
        if(p!=null && now>=driver.renew){
            if(!Knock.reserve(p,m,120)){home(m,p,a,now);return;}
            driver.renew=now+80;
        }
        boolean close=p!=null && m.distanceToSqr(p)<64 && p.hasLineOfSight(m);
        if((a.leg()==Leg.MAKING || a.leg()==Leg.EATING || a.trail().isPresent()
                && a.trail().get().stage()==RoadTrail.Stage.SHARE) && (!close || trading(m))){
            if(p!=null)tell(m,job,p,"changed");
            home(m,p,a,now);
            return;
        }
        if(!close || trading(m)){
            if(driver.apart<0)driver.apart=now;
            if(now-driver.apart>65+Life.trait(m,Temperament.Trait.PATIENCE))home(m,p,a,now);
            else if(p!=null && !trading(m))waitHere(m,p);
            return;
        }
        driver.apart=-1;
        if(a.leg()==Leg.MAKING || a.leg()==Leg.EATING){
            if(!settled(m,p,a)){
                tell(m,job,p,"changed");
                home(m,p,a,now);
                return;
            }
            waitHere(m,p);
            faceTask(m,a);
            perform(m,job,p,a,driver,now);
            return;
        }
        if(a.trail().isPresent()){
            RoadJourney.tick(l,m,job,p,a,driver,now);
            return;
        }
        if(FolkTalk.listening(p,m) && FolkTalk.inConversation(p)){
            waitHere(m,p);
            return;
        }
        if(!at(m,a.stop())){
            if(m.distanceToSqr(p)>32){
                waitHere(m,p);
                return;
            }
            if(now-a.entered()>460){
                tell(m,job,p,"blocked");
                home(m,p,a,now);
                return;
            }
            if(!a.quiet() && !driver.spoke && a.activity()==Activity.WALK && now-a.entered()>12
                    && !a.door().closerToCenterThan(m.position(),1.65)){
                driver.spoke=true;
                tell(m,job,p,job.id+".walk");
            }
            move(m,a.stop(),driver,now,false);
            return;
        }
        if(a.leg()==Leg.OUT && !placeFeet(m,a)){
            if(now-a.entered()>460){tell(m,job,p,"blocked");home(m,p,a,now);}
            return;
        }
        waitHere(m,p);
        faceTask(m,a);
        RoadReplies.watch(m,p,a,now);
        if(!settled(m,p,a))return;
        if(a.leg()==Leg.OUT){
            if(a.activity()==Activity.WALK){
                pair(m,p,TRIP,a.memory(),0);
                if(job==RoadHand.DELVER)PaxTable.finish(m,p,a);
                RoadCall.met(m,job,p);
            }
            set(m,a.move(Leg.HERE,now));
            if(!a.quiet())tell(m,job,p,switch(a.activity()){
                case WALK -> "arrived."+id(a.place());
                case PICNIC -> "unpack";
                case BENCH -> "table";
            });
        }else if(now-a.entered()>WAIT){
            home(m,p,a,now);
        }
    }

    private static void pair(Mob actor,ServerPlayer friend,LifeHistory.Event event,String subject,int cost){
        var previous=Life.history(actor).last(Life.identity(friend),event);
        if(previous!=null && subject.equals(previous.subject())
                && actor.level().getGameTime()-previous.when()<1200)return;
        Life.remember(actor,Life.identity(friend),event,subject,null,cost);
        Life.remember(friend,Life.identity(actor),event,subject,null,cost);
    }

    private static void perform(Mob m,RoadHand job,ServerPlayer p,RoadTrip a,Driver task,long now){
        var level=p.level();
        boolean eating=a.leg()==Leg.EATING;
        int length=eating?108:Math.round(job.duration*20);
        long elapsed=now-a.entered();
        if(!eating)m.getLookControl().setLookAt(a.feature().getX()+.5,a.feature().getY()+1.,a.feature().getZ()+.5);
        if(elapsed<length){
            if(eating){
                int index=elapsed<49?0:1,beat=bite(false,index);
                if(elapsed>=beat && elapsed<beat+5 && task.holdUntil<=beat){
                    task.holdUntil=beat+8;
                    crumbs(m,level,index==0?Items.APPLE:Items.BREAD,5);
                }
            }else if(elapsed>=task.holdUntil){
                task.holdUntil=elapsed+19;
                McEntities.swing(m,net.minecraft.world.InteractionHand.MAIN_HAND,true);
                var material=RoadCraft.forHand(job).parts().getFirst().material();
                var at=a.feature();
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,material),
                        at.getX()+.5,at.getY()+1.113,at.getZ()+.5,4,.116,.081,.116,.016);
            }
            return;
        }
        // Invalidate the choice and release the pair before inventory
        // events run. All spending and delivery happen on this server turn.
        home(m,p,a,now);
        var recipe=RoadCraft.forHand(job);
        var bill=eating?RoadCraft.FOOD:recipe.parts();
        if(!RoadCraft.supplies(p.getInventory(),bill,true)){
            tell(m,job,p,"missing");
            return;
        }
        int cost=bill.stream().mapToInt(RoadCraft.Part::cost).sum();
        if(eating){
            p.getFoodData().eat(4,.49F);
            m.heal(1);
            pair(m,p,SHARED,a.memory(),cost);
            tell(m,job,p,job.id+".meal");
        }else{
            var stack=recipe.finish(job,name(m,job),p.getGameProfile().name());
            McEntities.placeItemBackInInventory(p,stack);
            pair(m,p,TRAINED,a.memory(),cost);
            MossSleeve.made(m,p,a);
            if(job==RoadHand.PAPERMAKER || job==RoadHand.MILLER)IdaRain.made(m,p,a);
            if(job==RoadHand.ASSAYER || job==RoadHand.NETWEAVER || job==RoadHand.TUTOR)RelicPress.made(m,p,a);
            tell(m,job,p,job.id+".finish");
        }
        if(job==RoadHand.DELVER)PaxTable.finish(m,p,a);
        RoadReplies.made(m,p,a);
    }
}
