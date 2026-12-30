package dev.wildercord.folk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.ocean.BrineMerchant;
import dev.wildercord.town.InnRaid;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumSet;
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
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.WayRole.Duty;
import static dev.wildercord.folk.WayFavor.Phase;

/** A rotating, loaded-only schedule for regional workers. A keeper is
 * still their ordinary merchant, with the same inventory and goals. */
public final class WayLife {
    private WayLife(){}
    private record Place(String dimension,BlockPos station){
        static final Codec<Place> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.string(1,256).fieldOf("where").forGetter(Place::dimension),
            BlockPos.CODEC.fieldOf("station").forGetter(Place::station)
        ).apply(i,Place::new));
    }

    private static final class Data {
        static final AttachmentType<Place> HOME=AttachmentRegistry.create(
            Wildercord.id("way_station"),b->b.persistent(Place.CODEC));
        static final AttachmentType<WayFavor.Book> JOBS=AttachmentRegistry.create(
            Wildercord.id("way_favours"),b->b.persistent(WayFavor.Book.CODEC));
        static final AttachmentType<ItemStack> SUPPLY=AttachmentRegistry.create(
            Wildercord.id("way_material"),b->b.persistent(ItemStack.CODEC));
        static final AttachmentType<Long> CLOCK=AttachmentRegistry.create(Wildercord.id("way_shift"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static void init(){}
    }

    /** Positive clocks drive visible work. -1 means off the station and
     * -2 means this entity still uses its original animation selection. */
    public static long working(LivingEntity m){return m.getAttachedOrElse(Data.CLOCK,-2L);}
    static WayFavor.Book book(Mob m){return m.getAttachedOrElse(Data.JOBS,WayFavor.Book.EMPTY);}
    static @Nullable ItemStack stored(Mob m){return m.getAttached(Data.SUPPLY);}
    static long clock(ServerPlayer p){return p.level().getOverworldClockTime();}
    static String call(Mob m,WayRole job){return job.call(Life.identity(m));}

    /** Time with hands on the current order. Visitors, danger and errands
     * can interrupt a job. Never wind a motion clip across such a gap, or
     * lose the work done before the interruption. Same eight-tick cadence
     * as the staggered station checks. Stored goods survive a chunk unload
     * independently of this transient partial work. */
    static final class BenchWork {
        private @Nullable WayFavor order;
        private long previous;
        private int ticks;

        int tend(WayFavor funded,long tick){
            if(!funded.equals(order)){
                order=funded;
                ticks=0;
            }else if(tick-previous==8){
                ticks=Math.min(112,ticks+8);
            }
            previous=tick;
            return ticks;
        }
        void clear(){order=null;ticks=0;}
        int done(){return ticks;}
    }
    static int worked(Mob worker){
        var shift=group(worker).get(worker);
        return shift==null?0:shift.hands.done();
    }

    // Villager brains can pick up a new stroll between our eight-tick
    // decisions. Hold only during paid handwork or an actual conversation.
    // No nearby entity scans and no references back to weak keys.
    private static final Map<Villager,Long> BUSY=new WeakHashMap<>();
    private record Clearance(BlockPos beside,long end){}
    private static final Map<Villager,Clearance> YIELDING=new WeakHashMap<>();
    static void clearEntrance(Mob worker){
        if(!(worker instanceof Villager v) || !(v.level() instanceof ServerLevel l)
                || BUSY.containsKey(v) || !free(v) || trip(v)!=null || !Knock.peaceful(v))return;
        var to=TamiDoor.aside(v,l);
        if(to==null)return;
        stand(v);
        walk(v,to,.58F);
        YIELDING.put(v,new Clearance(to.immutable(),l.getGameTime()+68));
    }
    private static boolean steppingAside(Villager v,Clearance turn,net.minecraft.server.MinecraftServer server){
        if(v==null || !(v.level() instanceof ServerLevel l) || l.getServer()!=server || BUSY.containsKey(v)
            || !l.isPositionEntityTicking(v.blockPosition()) || !free(v) || !Knock.peaceful(v) || trip(v)!=null
            || l.getGameTime()>=turn.end() || v.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY)
            || v.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC))return false;
        var at=turn.beside();
        if(at.closerToCenterThan(v.position().add(0,.5,0),.48)){
            settle(v,turn.end());
            return false;
        }
        // Give the regular villager pathfinder one short trip. Do not
        // seize control if it has to abandon this route for an emergency.
        return v.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) || !v.getNavigation().isDone();
    }

    static boolean stay(long now,long end,boolean available,boolean emergency){
        return available && !emergency && now<end;
    }

    private static void settle(Mob m,long end){
        stand(m);
        if(m instanceof Villager v)BUSY.put(v,end);
    }

    private static final class Shift {
        final BenchWork hands=new BenchWork();
        long next,wait,observed,revision,until,moving;
        int stalled;
        double remaining=Double.POSITIVE_INFINITY;
        @Nullable Duty duty;
        @Nullable WayStation place;
    }
    // A value carries positions and numbers, never a reference to its key.
    private static final List<Map<Mob,Shift>> BUCKETS=new ArrayList<>();
    private static Map<Mob,Shift> group(Mob m){return BUCKETS.get(m.getId()&7);}
    private static boolean resident(Mob m){
        return m instanceof WayfarerKeeper || m instanceof BrineMerchant || m instanceof SakuraVillager
            || m instanceof Villager && LocalFolk.forSite(m.entityTags())!=LocalFolk.NONE;
    }

    static void init(){
        Data.init();
        WayHall.init();
        for(int i=0;i<8;i++)BUCKETS.add(new WeakHashMap<>());
        ServerEntityEvents.ENTITY_LOAD.register((e,l)->{
            if(e instanceof Mob m && resident(m))group(m).put(m,new Shift());
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,l)->{
            if(e instanceof Villager v){BUSY.remove(v);YIELDING.remove(v);}
            if(e instanceof Mob m && group(m).remove(m)!=null)WayHall.depart(l,m);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            YIELDING.entrySet().removeIf(e->!steppingAside(e.getKey(),e.getValue(),server));
            BUSY.entrySet().removeIf(entry->{
                var v=entry.getKey();
                if(v==null || !(v.level() instanceof ServerLevel l) || l.getServer()!=server ||
                   !l.isPositionEntityTicking(v.blockPosition()) ||
                   !stay(l.getGameTime(),entry.getValue(),free(v),
                       v.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY) ||
                       v.getBrain().isActive(net.minecraft.world.entity.schedule.Activity.PANIC)))return true;
                stand(v);
                return false;
            });
            var group=BUCKETS.get(server.getTickCount()&7);
            if(group.isEmpty())return;
            for(var m:new ArrayList<>(group.keySet())){
                if(m==null || m.isRemoved() || !m.isAlive()){group.remove(m);continue;}
                if(!(m.level() instanceof ServerLevel l) || l.getServer()!=server
                        || !l.isPositionEntityTicking(m.blockPosition()))continue;
                var role=WayRole.of(m);
                if(role==null || m.isNoAi()){m.removeAttached(Data.CLOCK);continue;}
                step(m,l,role,group.get(m));
            }
        });
    }

    /** Claim MOVE only while the scheduler owns the route. Priority 3
     * leaves ordinary mob safety and trading goals ahead of a visit. */
    public static Goal shift(Mob m){
        return new Goal(){
            {setFlags(EnumSet.of(Flag.MOVE));}
            @Override public boolean canUse(){
                if(BUCKETS.isEmpty() || m.level().isClientSide())return false;
                var task=group(m).get(m);
                return task!=null && (task.moving>m.level().getGameTime() || WayHall.involved(m)) && free(m);
            }
        };
    }

    // A claim lives on the same short movement lease as the goal.
    // Unload, danger and visits all release it without a second roster.
    static @Nullable BlockPos claimed(Mob m,long now){
        if(BUCKETS.isEmpty())return null;
        var s=group(m).get(m);
        if(s==null || s.place==null || now>=s.until || now>=s.moving || s.wait>now
            || (s.duty!=Duty.CRAFT && s.duty!=Duty.SETUP) || !free(m)
            || WayHall.involved(m) || trip(m)!=null)return null;
        return s.place.floor();
    }

    static long context(Mob m){
        var shift=group(m).get(m);
        return shift==null?0:shift.revision;
    }

    static void change(Mob m){
        var shift=group(m).get(m);
        if(shift!=null)shift.revision++;
    }

    // Some roadside artisans have an independent errand, not a town
    // shift. A villager brain otherwise resumes a stroll between replies,
    // leaving the customer behind before they can confirm the work.
    static void counter(Mob m,boolean ended){
        if(ended){
            if(m instanceof Villager v)BUSY.remove(v);
        }else if(free(m) && trip(m)==null && Knock.peaceful(m)){
            settle(m,m.level().getGameTime()+153);
        }
    }

    static void listen(Mob m,ServerPlayer p,boolean ended){
        var shift=group(m).get(m);
        if(shift!=null){
            shift.wait=ended?0:m.level().getGameTime()+153;
            shift.moving=shift.wait;
            if(ended){
                if(m instanceof Villager v)BUSY.remove(v);
                shift.next=0;
            }else if(free(m))settle(m,shift.wait);
        }
        WayHall.listen(m,p,ended);
    }

    static Duty current(Mob actor,WayRole role){
        var shift=group(actor).get(actor);
        if(shift!=null && shift.duty!=null)return shift.duty;
        return plan(actor,role,(ServerLevel)actor.level());
    }

    private static Duty plan(Mob m,WayRole role,ServerLevel l){
        return role.duty(Life.identity(m),l.getOverworldClockTime(),
            Life.trait(m,Temperament.Trait.DISCIPLINE),Life.trait(m,Temperament.Trait.SOCIABILITY),
            l.isRaining() && !role.coast());
    }

    static BlockPos home(Mob m,ServerLevel level){
        var base=m.getAttached(Data.HOME);
        if(base==null || !base.dimension().equals(dimension(level))){
            base=new Place(dimension(level),m.blockPosition().immutable());
            m.setAttached(Data.HOME,base);
        }
        return base.station();
    }

    private static void animate(Mob m,long start){
        if(working(m)!=start)m.setAttached(Data.CLOCK,start);
    }

    private static void save(Mob m,WayFavor.Book book){
        m.setAttached(Data.JOBS,book);
        change(m);
    }

    private static void expire(Mob m,WayRole role,long now){
        var active=book(m).pending();
        if(active==null || active.until()>now || !active.trade().equals(role.id))return;
        if(active.phase()==Phase.SUPPLIED){
            // A skipped day can finish a funded shift. It never creates
            // another copy of the item, the keeper or the guest.
            finish(m,role,active,now,false);
        }else{
            save(m,book(m).change(active.advance(Phase.MISSED,now),now));
            Life.remember(m,active.visitor(),FORGOT,"way."+role.id+".help",null,0);
        }
    }

    static @Nullable WayFavor mine(Mob m,WayRole role,ServerPlayer p){
        expire(m,role,clock(p));
        var f=book(m).forGuest(Life.identity(p));
        return f==null || !role.id.equals(f.trade()) || !f.live() && f.until()<=clock(p)?null:f;
    }

    static String choose(Mob m,WayRole role,ServerPlayer p,Phase choice){
        if(!near(p,m) || !free(m) || WayRole.of(m)!=role || !Knock.peaceful(p)
                || !Knock.peaceful(m) || WayHall.involved(m))return "later";
        long now=clock(p);
        var self=Life.identity(p);
        var f=mine(m,role,p);
        var jobs=book(m);
        if(choice==Phase.CLOSED){
            if(f==null)return "changed";
            if(f.phase()==Phase.MISSED){
                Life.remember(m,p,APOLOGY,"way."+role.id+".help");
                Life.remember(p,m,APOLOGY,"way."+role.id+".help");
            }else if(f.phase()!=Phase.READY)return "changed";
            save(m,jobs.change(f.advance(Phase.CLOSED,now),now));
            return f.phase()==Phase.MISSED?"repaired":"thanks";
        }
        if(f!=null && f.phase()!=Phase.PROMISED)return "changed";
        if(choice==Phase.DECLINED){
            var quiet=jobs.change(WayFavor.request(self,role.id,choice,now),now);
            if(quiet==jobs)return "later";
            save(m,quiet);
            Life.remember(m,p,f==null?REFUSED:FORGOT,"way."+role.id+".help");
            return "declined";
        }
        if(!Knock.free(p,m) || RoadCall.wary(m,p) || jobs.pending()!=null && f==null)return "later";
        if(choice==Phase.PROMISED && f!=null)return "changed";
        // A transient caravan cannot guarantee that it will be in town
        // tomorrow. Keep the normal despawn clock and trade inventory.
        if(role==WayRole.CARAVANEER && (choice==Phase.PROMISED
                || m instanceof WayfarerKeeper host && host.getDespawnDelay()<500))return "departing";
        if(choice!=Phase.PROMISED && choice!=Phase.SUPPLIED)return "changed";
        var next=jobs.change(WayFavor.request(self,role.id,choice,now),now);
        if(next==jobs)return "later";
        if(choice==Phase.PROMISED){
            save(m,next);
            Life.remember(m,p,PROMISE,"way."+role.id+".help");
            return "promised";
        }
        if(stored(m)!=null)return "later";
        if(!RoadCraft.supplies(p.getInventory(),List.of(new RoadCraft.Part(role.supply,1)),true))return "missing";
        m.setAttached(Data.SUPPLY,new ItemStack(role.supply));
        save(m,next);
        if(f!=null)Life.remember(m,p,KEPT,"way."+role.id+".help");
        Life.remember(m,self,GIFT,"way."+role.id+".supply",null,1);
        Life.remember(p,Life.identity(m),HELP,"way."+role.id+".supply",null,1);
        animate(m,-1);
        return "received";
    }

    private static void finish(Mob m,WayRole job,WayFavor order,long now,boolean onSite){
        var item=stored(m);
        if(item==null || !item.is(job.supply) || item.getCount()!=1)return;
        m.removeAttached(Data.SUPPLY);
        save(m,book(m).change(order.advance(Phase.READY,now),now));
        Life.remember(m,order.visitor(),HELP,"way."+job.id+".finished",null,1);
        if(onSite && m.level() instanceof ServerLevel l){
            var forward=m.getViewVector(1).scale(.36);
            l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,job.supply),
                m.getX()+forward.x,m.getY()+1.04,m.getZ()+forward.z,4,.08,.059,.08,.01);
            if(job==WayRole.COOK || job==WayRole.TEA_MASTER)m.heal(1);
        }
    }

    static boolean welcome(ServerLevel l,Mob m,WayRole role,WayFavor done){
        if(done.phase()!=Phase.READY || !done.equals(book(m).forGuest(done.visitor()))
                || !free(m) || WayHall.involved(m))return false;
        var p=l.getServer().getPlayerList().getPlayer(done.visitor());
        if(p==null || !near(p,m) || p.distanceToSqr(m)>25 || RoadCall.wary(m,p))return false;
        var last=Life.history(m).last(done.visitor(),INVITED);
        String notice="way."+role.id+".ready."+done.since();
        if(last!=null && last.subject().equals(notice) || !Knock.begin(p,m))return false;
        try{
            m.getLookControl().setLookAt(p,34,24);
            Life.remember(m,p,INVITED,notice);
            LocalFolk.greet(m,true);
            say(m,p,call(m,role),"way."+role.id+".result");
            return true;
        }finally{Knock.finish(p,m);}
    }

    static boolean freeToVisit(Mob m,ServerLevel l){
        var task=group(m).get(m);
        return task!=null && task.wait<=l.getGameTime() && trip(m)==null && !receiving(m,l);
    }

    private static boolean receiving(Mob m,ServerLevel l){
        if(!(m instanceof WayfarerKeeper))return false;
        var id=m.getUUID();
        return !l.getEntitiesOfClass(Mob.class,m.getBoundingBox().inflate(10,4,10),worker->{
            var route=trip(worker);
            return route!=null && route.leg()!=RoadTrip.Leg.BACK
                    && route.trail().flatMap(RoadTrail::host).filter(id::equals).isPresent();
        }).isEmpty();
    }

    static boolean inDanger(Mob m,ServerLevel l){
        if(!free(m) || !Knock.peaceful(m))return true;
        return !l.getEntitiesOfClass(Mob.class,m.getBoundingBox().inflate(8,4,8),
            danger->danger!=m && danger.isAlive() && (danger.getTarget()==m
                    || danger.entityTags().contains(InnRaid.TAG))).isEmpty();
    }

    static void walk(Mob m,BlockPos target,float pace){
        if(m instanceof Villager villager)
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(target,pace,0));
        else m.getNavigation().moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,pace);
    }

    static void stand(Mob m){
        if(m instanceof Villager v)v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        m.getNavigation().stop();
    }

    // The coordinate moveTo overload finishes a block short. That
    // tolerance is fine for a visit but often leaves a worker a full
    // stride away from the only free face of a barrel.
    private static void approach(Mob m,WayStation place,float pace,boolean precise){
        if(!precise || m instanceof Villager){
            walk(m,place.floor(),pace);
        }else{
            var goal=place.floor();
            var nav=m.getNavigation();
            var path=nav.createPath(goal,0);
            if(path!=null && path.canReach() && !path.isDone())nav.moveTo(path,pace);
            if(nav.isDone() && place.arrived(m.position())){
                m.getMoveControl().setWantedPosition(goal.getX()+.5,goal.getY(),goal.getZ()+.5,pace);
            }
        }
    }

    private static void step(Mob m,ServerLevel l,WayRole job,Shift state){
        long now=l.getGameTime(),clock=l.getOverworldClockTime();
        var anchor=home(m,l);
        expire(m,job,clock);
        if(state.wait>now || !free(m) || WayHall.involved(m) || trip(m)!=null){
            animate(m,-1);
            return;
        }
        var pending=book(m).pending();
        boolean helping=pending!=null && pending.trade().equals(job.id) && pending.phase()==Phase.SUPPLIED;
        if(state.observed<=now){
            state.observed=now+48;
            if(inDanger(m,l)){
                state.moving=0;
                state.wait=now+54;
                animate(m,-1);
                return;
            }
            if(receiving(m,l)){
                stand(m);
                state.moving=now+50;
                state.wait=now+50;
                animate(m,-1);
                return;
            }
            if(!helping && WayHall.seek(l,m,job,anchor)){
                animate(m,-1);
                return;
            }
            for(var order:book(m).entries())if(order.phase()==Phase.READY && order.until()>clock
                    && order.trade().equals(job.id) && welcome(l,m,job,order))return;
        }
        state.moving=now+20;
        var work=plan(m,job,l);
        if(!helping)state.hands.clear();
        if(helping && (work!=Duty.REST || job==WayRole.CARAVANEER))work=Duty.CRAFT;
        boolean precise=work==Duty.CRAFT || work==Duty.SETUP;
        if(state.place==null || state.duty!=work || now>=state.until
                || precise && !state.place.usable(l,job,work)){
            state.duty=work;
            var missed=state.place!=null && state.stalled>=3?state.place.floor():null;
            state.place=WayStation.choose(l,m,job,work,anchor,Math.floorDiv(clock,24000),missed);
            state.stalled=0;
            state.remaining=Double.POSITIVE_INFINITY;
            state.until=now+640+Math.floorMod(Temperament.seed(Life.identity(m)),440);
            state.next=now;
            animate(m,-1);
        }
        var station=state.place;
        if(!station.ready(work,m.position())){
            animate(m,-1);
            if(now>=state.next && l.isLoaded(station.floor())){
                // No progress over three navigation attempts. Reconsider
                // the standing place without moving the worker or the tool.
                double remaining=station.floor().distToCenterSqr(m.position());
                if(remaining<state.remaining-.04){state.remaining=remaining;state.stalled=0;}
                else if(++state.stalled>=3){
                    state.until=now;
                    return;
                }
                state.next=now+(precise && station.arrived(m.position())?8:34);
                approach(m,station,.39F+.0015F*Life.trait(m,Temperament.Trait.AMBITION),precise);
            }
            return;
        }
        state.stalled=0;
        state.remaining=Double.POSITIVE_INFINITY;
        if(helping && work==Duty.CRAFT)settle(m,now+8);
        else stand(m);
        if(!station.floor().equals(station.tool())){
            var tool=station.tool();
            m.getLookControl().setLookAt(tool.getX()+.5,tool.getY()+.68,tool.getZ()+.5);
        }
        boolean busy=work==Duty.SETUP || work==Duty.CRAFT || work==Duty.CLOSE;
        if(!busy){animate(m,-1);return;}
        if(working(m)<0)animate(m,now);
        boolean made=helping && work==Duty.CRAFT && state.hands.tend(pending,now)>=105;
        if(made || now-working(m)>=105)WayHall.work(m,clock);
        if(made)finish(m,job,pending,clock,true);
    }
}
