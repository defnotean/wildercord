package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.pet.CinnamonDog;
import dev.wildercord.pet.RuskHound;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.MossPatch.Kind;
import static dev.wildercord.folk.MossSleeve.*;

/** Sample at the existing quilt beat. No path assignments, summoning,
 * posture changes or command overrides. Only a real rested dog counts. */
public final class MossRest {
    private MossRest(){}
    public record Frame(long fire,BlockPos corner,long opened,boolean spruce,BlockPos pillow,long shared){}
    private static final class Data{
        static final AttachmentType<Frame> FRAME=AttachmentRegistry.create(Wildercord.id("moss_roll"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_LONG,Frame::fire,BlockPos.STREAM_CODEC,Frame::corner,
                ByteBufCodecs.VAR_LONG,Frame::opened,ByteBufCodecs.BOOL,Frame::spruce,BlockPos.STREAM_CODEC,Frame::pillow,
                ByteBufCodecs.VAR_LONG,Frame::shared,Frame::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    private static final Map<ServerPlayer,Attendance> NEAR=new WeakHashMap<>();
    static final class Attendance {
        long fire=-1,last=-1,first=-1,beside=-1;
        UUID dog=LifeHistory.NONE;
        Vec3 host=Vec3.ZERO,seat=Vec3.ZERO;
        void sample(long start,long now,Vec3 position,UUID friend,Vec3 at){
            if(fire!=start || now-last!=20 || host.distanceToSqr(position)>.25){
                first=now;
                host=position;
                beside=-1;
                fire=start;
            }
            last=now;
            if(beside<0 || !dog.equals(friend) || seat.distanceToSqr(at)>.14){
                beside=now;
                dog=friend;
                seat=at;
            }
        }
        boolean rested(){return last-first>=60;}
        boolean settled(){return rested() && !dog.equals(LifeHistory.NONE) && last-beside>=40;}
    }
    static void init(){Data.init();}
    public static @Nullable Frame frame(Player p){return p.getAttached(Data.FRAME);}
    static void clear(ServerPlayer p){
        if(p.hasAttached(Data.FRAME))p.removeAttached(Data.FRAME);
        NEAR.remove(p);
    }
    private static boolean visible(LivingEntity who,BlockPos at){
        var hit=who.level().clip(new ClipContext(who.getEyePosition(),Vec3.atBottomCenterOf(at).add(0,.38,0),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,who));
        return hit.getType()==HitResult.Type.MISS || hit.getBlockPos().equals(at);
    }
    private static boolean dry(LivingEntity who){
        return who.onGround() && !who.isInWater() && !who.isInPowderSnow && !who.isOnFire()
            && !who.isPassenger() && !who.isVehicle() && !who.isSleeping()
            && !who.level().isRainingAt(who.blockPosition()) && Knock.peaceful(who);
    }
    static boolean friend(ServerPlayer p,Mob dog){
        if(dog.level()!=p.level() || !dry(dog) || dog.isNoAi() || dog.getTarget()!=null || dog.distanceToSqr(p)>21 ||
            !p.hasLineOfSight(dog))return false;
        if(dog instanceof RuskHound h)return h.belongsTo(p) && !h.leading() && !h.delivering()
            && (h.act()==RuskHound.WAIT || h.act()==RuskHound.PAW);
        if(!(dog instanceof Wolf || dog instanceof CinnamonDog) || !(dog instanceof TamableAnimal owned)
            || !owned.isTame() || owned.getOwner()!=p)return false;
        if(dog instanceof CinnamonDog c && (c.isFlying() || c.isExhausted() || c.isHitPaused()))return false;
        return owned.isInSittingPose() || owned.isOrderedToSit() || dog.getNavigation().isDone();
    }
    private static @Nullable Mob guest(ServerPlayer p,BlockPos fire){
        return p.level().getEntitiesOfClass(Mob.class,new AABB(fire).inflate(3.75,1,3.75),
            m->(m instanceof Wolf || m instanceof RuskHound || m instanceof CinnamonDog)
                && !fire.closerToCenterThan(m.position(),1.12) && Math.abs(fire.getY()-m.getY())<.6
                && friend(p,m) && visible(m,fire)).stream().min(Comparator.comparingDouble(m->p.distanceToSqr(m)))
            .orElse(null);
    }
    private static @Nullable BlockPos ground(ServerPlayer p,BlockPos fire,LivingEntity who,@Nullable BlockPos avoid){
        BlockPos feet=who.blockPosition();
        var boot=PaxNest.frame(p);
        var candidates=new BlockPos[]{feet,feet.north(),feet.east(),feet.south(),feet.west()};
        for(var spot:candidates){
            if(spot.getY()!=fire.getY() || spot.equals(avoid) || spot.equals(fire) ||
                    boot!=null && spot.equals(boot.stage()) ||
                    Math.abs(spot.getX()-fire.getX())>3 || Math.abs(spot.getZ()-fire.getZ())>3 ||
                    !QuiltFire.floor(p.level(),spot) || !visible(who,spot))continue;
            return spot.immutable();
        }
        return null;
    }
    private static MossPatch.Rest entry(ServerPlayer p,QuiltFire.Spread cloth,@Nullable Mob dog){
        Kind kind=dog==null?Kind.ALONE:dog instanceof RuskHound?Kind.RUSK:dog instanceof CinnamonDog?Kind.CINNAMON:Kind.WOLF;
        String name=dog==null?"":dog.getName().getString();
        if(name.length()>70)name=name.substring(0,name.offsetByCodePoints(0,Math.min(35,name.codePointCount(0,name.length()))));
        return new MossPatch.Rest(cloth.start(),cloth.hearth().pos(),RoadCompany.dimension(p.level()),RoadTale.day(p),
            kind,dog==null?LifeHistory.NONE:Life.identity(dog),name);
    }

    /** Called by QuiltFire only for its authorized host, open cloth,
     * visible lit hearth, safe scene and the regular one-second pulse. */
    public static void visit(ServerPlayer p,QuiltFire.Spread cloth){
        var seam=read(p);
        if(seam==null || !wearing(p,seam) || !dry(p))return;
        long now=p.level().getGameTime();
        var fire=cloth.hearth().pos();
        if(QuiltFire.at(p)!=cloth || !cloth.offer(now) || cloth.hearth().dimension()!=p.level().dimension())return;
        var last=seam.camp().orElse(null);
        if(last!=null && last.fire()==cloth.start() && last.shared())return;
        var view=frame(p);
        if(view==null || view.fire()!=cloth.start()){
            var place=ground(p,fire,p,null);
            if(place==null)return;
            view=new Frame(cloth.start(),place,now,seam.spruce(),place,-1);
            p.setAttached(Data.FRAME,view);
        }
        if(!QuiltFire.floor(p.level(),view.corner()))return;
        var wait=NEAR.computeIfAbsent(p,key->new Attendance());
        var dog=guest(p,fire);
        wait.sample(cloth.start(),now,p.position(),dog==null?LifeHistory.NONE:Life.identity(dog),
            dog==null?Vec3.ZERO:dog.position());
        if(!wait.rested())return;
        var pad=dog!=null && wait.settled()?ground(p,fire,dog,view.corner()):null;
        if(pad==null)dog=null;
        var next=seam.warm(entry(p,cloth,dog));
        if(next==seam)return;
        save(p,next);
        if(dog!=null){
            p.setAttached(Data.FRAME,new Frame(view.fire(),view.corner(),view.opened(),view.spruce(),pad,now));
            memory(dog,p,LifeHistory.Event.SHARED,"blanket");
            p.level().sendParticles(ParticleTypes.HEART,dog.getX(),dog.getEyeY()+.11,dog.getZ(),2,.12,.08,.09,.01);
            p.sendOverlayMessage(text("together",dog.getName(),next.falls()));
        }else p.sendOverlayMessage(balance(next));
        p.level().playSound(null,view.corner(),SoundEvents.WOOL_PLACE,SoundSource.PLAYERS,.48F,dog==null?.79F:1.11F);
    }
}
