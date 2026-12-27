package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import static java.lang.Math.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.InteractionResult;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;


/** The timetable animates empty carriages, even on the other side
 * of the canal. Only occupied benches are entities. A reservation is
 * local to one visitor on one platform and lapses on walking away. */
public final class SwanRide extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,Wildercord.id("swan_seat"));
    public static final EntityType<SwanRide> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
        EntityType.Builder.<SwanRide>of(SwanRide::new,MobCategory.MISC)
            .sized(.64F,.495F).noLootTable().noSummon().fireImmune()
            .updateInterval(1).clientTrackingRange(9).build(KEY));
    private static final EntityDataAccessor<Integer> RIDER=SynchedEntityData.defineId(SwanRide.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PLACE=SynchedEntityData.defineId(SwanRide.class,EntityDataSerializers.INT);
    private record Ticket(BlockPos home,int at,boolean far,long expires){}
    private static final AttachmentType<Ticket> QUEUE=AttachmentRegistry.create(Wildercord.id("platform_wait"),b->{});
    private BlockPos home;
    private int craft,bench,from,count;
    private long since;

    static void init(){
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var ticket=p.getAttached(QUEUE);
                if(ticket!=null)queue(p,ticket);
            }
        });
    }
    private SwanRide(EntityType<? extends SwanRide> type,Level level){
        super(type,level);
        setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder d){d.define(RIDER,-1);d.define(PLACE,-1);}
    private int owner(){return getEntityData().get(RIDER);}
    public int number(){return getEntityData().get(PLACE)>>2;}
    public int bench(){return getEntityData().get(PLACE)&3;}
    public static boolean waiting(ServerPlayer p){return p.getAttached(QUEUE)!=null;}

    private static boolean station(ServerLevel l,BlockPos home,int at){
        var foot=landing(home,at).below();
        var lamp=counter(home,at,true);
        return l.hasChunkAt(foot) && l.hasChunkAt(lamp) && l.getBlockState(foot).is(Blocks.SEA_LANTERN)
            && l.getBlockState(lamp).is(Blocks.GOLD_BLOCK) &&
            l.getBlockState(counter(home,at,false)).is(Blocks.LAPIS_BLOCK);
    }
    static InteractionResult ask(ServerPlayer p,BlockPos tap){
        if(p.level().dimension()!=Level.OVERWORLD || !p.getMainHandItem().isEmpty() || p.isSpectator() ||
                !tap.closerToCenterThan(p.position(),5.4))return InteractionResult.PASS;
        var l=p.level();
        var here=OathholdLaw.chart(l,tap).orElse(null);
        if(here==null)return InteractionResult.PASS;
        var home=new BlockPos(here.originX(),here.baseY(),here.originZ());
        var delta=tap.subtract(home);
        if(l.getBlockState(tap).is(Blocks.BELL) && delta.getY()==Y+2)delta=delta.below();
        int at=locate(delta.getX(),delta.getY(),delta.getZ());
        if(at<0 || !station(l,home,at))return InteractionResult.PASS;
        if(!EchoWhale.ready(p))return InteractionResult.FAIL;
        boolean longRide=delta.getZ()==stop(at).z+2;
        var ticket=new Ticket(home,at,longRide,l.getGameTime()+GAP+10);
        if(!onPlatform(p,ticket)){
            say(p,"Come up on the platform. There's a stair at the end.");
            return InteractionResult.SUCCESS;
        }
        if(waiting(p)){
            p.removeAttached(QUEUE);
            say(p,"You've given up your place in line. Touch the counter again to book another.");
            return InteractionResult.SUCCESS;
        }
        p.setAttached(QUEUE,ticket);
        long now=l.getGameTime();
        String name=stop((at+legs(at,longRide))%12).name;
        if(in(now,at)>0)say(p,"One seat to "+name+". Wait by the bell. Walk away to cancel.");
        queue(p,ticket);
        return InteractionResult.SUCCESS;
    }
    private static boolean onPlatform(ServerPlayer p,Ticket t){
        if(p.level().dimension()!=Level.OVERWORLD || !EchoWhale.ready(p))return false;
        var pad=landing(t.home,t.at);
        return abs(p.getY()-pad.getY())<1.61 && abs(p.getZ()-pad.getZ()-.5)<5.49
            && abs(p.getX()-pad.getX()-.5)<2.41;
    }
    private static void queue(ServerPlayer p,Ticket ticket){
        var l=p.level();
        long now=l.getGameTime();
        int at=ticket.at;
        if(now>ticket.expires || !onPlatform(p,ticket) || !station(l,ticket.home,at)){
            p.removeAttached(QUEUE);
            if(p.isAlive())say(p,"You've left the queue.");
            return;
        }
        int craft=car(now,at);
        if(craft<0){
            if(now%10==0)p.sendOverlayMessage(Component.literal("Swan Line   ·   "+stop(at).name+
                "   ·   "+((in(now,at)+19)/20)+" s to arrival"));
            return;
        }
        // Crouching and the brief cooldown after alighting both veto
        // boarding. Retry inside this stop instead of reporting a full car.
        if(p.isShiftKeyDown()){
            p.sendOverlayMessage(Component.literal("Stand to board the Swan Line"));
            return;
        }
        p.removeAttached(QUEUE);
        var ride=sample(now,0,craft);
        var centre=ride.point(ticket.home,0,0,0);
        int taken=0;
        for(var a:l.getEntitiesOfClass(SwanRide.class,new AABB(centre,centre).inflate(7,3,7)))
            if(a.craft==craft && a.isVehicle())taken|=1<<a.bench;
        for(int k=0;k<BENCHES;k++){
            if((taken&(1<<k))!=0)continue;
            var spot=ride.seat(ticket.home,k);
            if(!safe(l,p,spot))continue;
            var seat=new SwanRide(TYPE,l);
            seat.bench=k;
            seat.craft=craft;
            seat.from=at;
            seat.count=legs(at,ticket.far);
            seat.home=ticket.home;
            seat.since=now-phase(now);
            seat.getEntityData().set(RIDER,p.getId());
            seat.getEntityData().set(PLACE,(craft<<2)+k);
            seat.setPos(spot);
            seat.setYRot(side(at)>0?180:0);
            seat.setOldPosAndRot();
            if(!l.addFreshEntity(seat)){
                say(p,"A seat couldn't be fastened. Please try the next car.");
                return;
            }
            if(!p.startRiding(seat,false,true)){
                seat.discard();
                if(phase(now)<HOLD-2 && ticket.expires>now+1)p.setAttached(QUEUE,ticket);
                else say(p,"The gate is closing. Please try the next car.");
                return;
            }
            seat.positionRider(p);
            // Seat the visitor at a window with the road in view. Set
            // the initial glance only. A passenger can turn freely.
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                ride.point(ticket.home,k%2==0?9:-9,1.164,(k<2?.973:-1.091)+4.997));
            seat.protect(p);
            say(p,"For "+stop((at+seat.count)%12).name+". Hold the brass rail on the bends.");
            l.playSound(null,landing(ticket.home,at),SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.521F,1.418F);
            return;
        }
        say(p,"All the clear seats are taken. Try the next car.");
    }

    private static boolean safe(ServerLevel l,Entity p,Vec3 v){
        var hull=new AABB(v.x-.411,v.y-.178,v.z-.411,v.x+.411,v.y+2.106,v.z+.411);
        var low=BlockPos.containing(hull.minX,hull.minY,hull.minZ);
        var high=BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ);
        if(!l.getWorldBorder().isWithinBounds(hull) || !l.hasChunksAt(low,high) || !l.noCollision(p,hull))return false;
        for(var q:BlockPos.betweenClosed(low,high))if(!l.getFluidState(q).isEmpty())return false;
        return true;
    }
    private void protect(ServerPlayer p){
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,392,0,false,false,true));
    }
    private void leave(){
        if(getFirstPassenger() instanceof ServerPlayer p && p.isAlive())protect(p);
        ejectPassengers();
        discard();
    }
    private void arrive(ServerLevel l,ServerPlayer p,int at){
        if(station(l,home,at)){
            var pad=landing(home,at);
            for(int z:new int[]{0,-1,1,2,-2,3,-3}){
                var foot=pad.offset(0,0,z);
                var end=Vec3.atBottomCenterOf(foot);
                if(!l.getBlockState(foot.below()).entityCanStandOn(l,foot.below(),p) ||
                    !safe(l,p,end.add(0,.185,0)))continue;
                leave();
                p.teleportTo(l,end.x,end.y,end.z,java.util.Set.of(),p.getYRot(),p.getXRot(),false);
                l.playSound(null,foot,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.553F,1.16F);
                CrossingBook.ride(p,from,at);
                return;
            }
        }
        say(p,"That landing has closed. Open your coat. The wind will carry you down.");
        leave();
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        if(!(getFirstPassenger() instanceof ServerPlayer p) || p.getId()!=owner() || !p.isAlive() ||
            p.isRemoved() || p.isSleeping() || p.isSpectator() || p.isFallFlying() || home==null ||
            OathholdJustice.isImprisoned(p) || tickCount>6*PACE+8){
            leave();
            return;
        }
        long now=l.getGameTime();
        long age=now-since;
        if(age<0 || age>count*PACE+3){leave();return;}
        var car=sample(now,0,craft);
        Vec3 next=car.seat(home,bench);
        if(distanceToSqr(next)>4 || !safe(l,this,next)){
            say(p,"Obstruction on the line. Float down. I'll warn the next car.");
            leave();
            return;
        }
        p.resetFallDistance();
        if(tickCount%78==0)protect(p);
        setPos(next);
        setYRot((float)-toDegrees(car.angle()));
        if(age>=count*PACE){
            arrive(l,p,(from+count)%12);
            return;
        }
        int dt=phase(now);
        if(dt==HOLD-17 || dt==HOLD-6){
            l.playSound(null,blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.743F,dt==HOLD-6?1.5F:1.122F);
        }
        if(count==1 && (from==1 || from==9) && (CrossingBook.ink(p)&(CrossingBook.LESSON|CrossingBook.MEASURED))==CrossingBook.LESSON && dt>HOLD){
            if(dt%3==0){
                int finger=(int)round(car.run());
                p.sendOverlayMessage(Component.literal("Pell's slate   ·   "+min(48,finger)+" knots "+
                    (finger>48?"   /   cut here   ·   "+(finger-48)+" missing":"   /   78 to the lamp")));
                if(finger>0 && finger%5==0)l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_HAT.value(),
                    SoundSource.BLOCKS,.63F,finger<48?1.3F:.76F);
            }
        }else if(dt%12==0){
            int left=(int)(count*PACE-age+19)/20;
            String end=stop((from+count)%12).name;
            String here=dt<HOLD?stop(car.from()).name+"   ·   Doors close in "+((HOLD-dt+19)/20)+" s":
                "Next   ·   "+stop(next(car.from())).name;
            p.sendOverlayMessage(Component.literal(here+"     /     "+end+"   ·   "+left+" s"));
        }
    }
    @Override protected boolean canAddPassenger(Entity p){return !isVehicle() && p instanceof Player && p.getId()==owner();}
    @Override public Vec3 getPassengerRidingPosition(Entity rider){return position();}
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){return position();}
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource damage,float amount){return false;}
    // A vehicle must be serializable for Minecraft to accept its rider.
    // An old seat never resumes on a different car after a reload. On
    // its first tick leave() lowers any returning passenger safely.
    @Override protected void readAdditionalSaveData(ValueInput in){}
    @Override protected void addAdditionalSaveData(ValueOutput out){}
}
