package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.arts.ArtKit;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.duel.Duels;
import dev.wildercord.lore.Postbag;
import dev.wildercord.party.Parties;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.effect.MobEffects.*;

/** The cloth can lie only on real ground around a lit fire. It never
 * places anything or claims a chunk. Only the embroidery on view is
 * public. Attendance and the owner's journal stay private. */
public final class QuiltFire {
    private QuiltFire(){}
    public static final int OPEN=32,ROLL=600,REST=4200;
    public record Spread(GlobalPos hearth,long start,long worn,long turned,int last,int side){
        public Quilt cloth(){return new Quilt(worn,worn,turned,0,last);}
        public boolean active(long now){return now>=start && now-start<ROLL;}
        public boolean offer(long now){return active(now) && now-start>=OPEN && (now-start-OPEN)%20==0;}
    }
    private static final class Data{
        static final AttachmentType<Long> READY=AttachmentRegistry.create(Wildercord.id("quilt_after"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Spread> FIRE=AttachmentRegistry.create(Wildercord.id("quilt_spread"),
            b->b.syncWith(StreamCodec.composite(GlobalPos.STREAM_CODEC,Spread::hearth,ByteBufCodecs.VAR_LONG,Spread::start,
                ByteBufCodecs.VAR_LONG,Spread::worn,ByteBufCodecs.VAR_LONG,Spread::turned,ByteBufCodecs.VAR_INT,Spread::last,
                ByteBufCodecs.VAR_INT,Spread::side,Spread::new),AttachmentSyncPredicate.all()));
        static final AttachmentType<HashSet<UUID>> SERVED=AttachmentRegistry.create(Wildercord.id("quilt_party"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var a=at(p);
                if(a!=null)visit(p,a);
            }
        });
    }
    public static Spread at(Player p){return p.getAttached(Data.FIRE);}
    public static long ready(ServerPlayer p){return p.getAttachedOrElse(Data.READY,0L);}
    static long remaining(long at,long now){return at>now && at-now<=REST?(at-now+19)/20:0;}
    private static boolean free(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && !Duels.inDuel(p) && !Duels.hurtRecently(p)
            && (p.level().dimension()!=Level.OVERWORLD || SeventhPane.valid(p));
    }
    private static boolean lit(Level l,BlockPos p){
        return l.hasChunkAt(p) && CampfireBlock.isLitCampfire(l.getBlockState(p));
    }
    public static boolean floor(Level l,BlockPos p){
        if(!l.hasChunkAt(p) || !l.getBlockState(p).isAir())return false;
        var base=p.below();
        var b=l.getBlockState(base);
        return b.getFluidState().isEmpty() && b.isFaceSturdy(l,base,Direction.UP);
    }
    private static boolean open(Level level,BlockPos tile){
        for(var d:Direction.Plane.HORIZONTAL)if(floor(level,tile.relative(d)))return true;
        return false;
    }
    private static boolean near(LivingEntity e,BlockPos tile,int range){
        if(!e.isAlive() || e.isSpectator() || Math.abs(e.getY()-tile.getY())>2.4 ||
                !tile.closerToCenterThan(e.position(),range))return false;
        var hit=e.level().clip(new ClipContext(e.getEyePosition(),Vec3.atBottomCenterOf(tile).add(0,.37,0),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e));
        return hit.getType()==HitResult.Type.MISS || tile.equals(hit.getBlockPos());
    }
    private static void say(ServerPlayer p,String words){p.sendOverlayMessage(Component.literal(words));}

    public static InteractionResult use(UseOnContext c){
        var user=c.getPlayer();
        var fire=c.getClickedPos();
        var level=c.getLevel();
        if(user==null || user.isShiftKeyDown() || !c.getItemInHand().is(Postbag.CASE)
                || !(level.getBlockState(fire).getBlock() instanceof CampfireBlock))return InteractionResult.PASS;
        if(!(user instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(p.level()!=level || !p.getItemInHand(c.getHand()).is(Postbag.CASE) || !near(p,fire,6))return InteractionResult.FAIL;
        long now=level.getGameTime();
        long wait=remaining(ready(p),now);
        var b=Quilt.read(p);
        if(!lit(level,fire))say(p,"Light the fire first.");
        else if(!free(p))say(p,"Come back to the fire once you're safe.");
        else if(b.size()==0)say(p,"Find the fox seal on your Oathhold chart and sew a square for the journey.");
        else if(at(p)!=null)say(p,"Your quilt is already spread.");
        else if(wait>0)say(p,"Let the cloth cool   ·   "+wait+"s");
        else if(!open(level,fire))say(p,"Leave a clear stretch of floor beside the fire.");
        else{
            for(var other:level.players()){
                var camp=at(other);
                if(camp!=null && camp.hearth.dimension()==level.dimension() && overlaps(camp.hearth.pos(),fire)){
                    say(p,"There's already a quilt here.");
                    return InteractionResult.SUCCESS;
                }
            }
            var spread=new Spread(GlobalPos.of(level.dimension(),fire.immutable()),now,b.sewn(),b.reverse(),b.lead(),side(fire,p.position()));
            p.setAttached(Data.FIRE,spread);
            dev.wildercord.folk.PaxNest.light(p,spread);
            p.setAttached(Data.SERVED,new HashSet<>());
            p.setAttached(Data.READY,now+REST);
            level.playSound(null,fire,SoundEvents.WOOL_PLACE,SoundSource.PLAYERS,1,.84F);
            say(p,b.title()+"   ·   "+b.side()+"   ·   Stay near the fire");
        }
        return InteractionResult.SUCCESS;
    }
    static int side(BlockPos tile,Vec3 host){
        double x=host.x-tile.getX()-.5,z=host.z-tile.getZ()-.5;
        return Math.abs(x)>Math.abs(z)?(x>0?1:3):(z>0?0:2);
    }
    static boolean overlaps(BlockPos a,BlockPos b){
        return Math.abs(a.getX()-b.getX())<7 && Math.abs(a.getZ()-b.getZ())<7 && Math.abs(a.getY()-b.getY())<=2;
    }

    private static void visit(ServerPlayer p,Spread a){
        var tile=a.hearth.pos();
        var l=p.level();
        var present=p.getAttached(Data.SERVED);
        long now=l.getGameTime();
        if(present==null || !a.active(now) || a.hearth.dimension()!=l.dimension() || !lit(l,tile)
                || !tile.closerToCenterThan(p.position(),9) || !free(p)){
            p.removeAttached(Data.FIRE);
            dev.wildercord.folk.PaxNest.douse(p);
            p.removeAttached(Data.SERVED);
            return;
        }
        if(!a.offer(now) || !near(p,tile,5))return;
        dev.wildercord.folk.MossRest.visit(p,a);
        var b=a.cloth();
        for(var e:l.getEntitiesOfClass(LivingEntity.class,new AABB(tile).inflate(5),v->
            v instanceof Player || v instanceof OwnableEntity || v instanceof SectMember)){
            if(present.contains(e.getUUID()) || !near(e,tile,5))continue;
            if(e instanceof ServerPlayer guest){
                if(guest!=p && (!guest.isShiftKeyDown() || !Parties.sameParty(guest,p)
                        || !ArtKit.helpable(p,guest) || !free(guest)))continue;
                if(!b.wind())guest.getFoodData().eat(2+b.strength(),.55F);
                say(guest,b.title()+"   ·   "+b.side()+"   ·   "+b.seconds()+"s");
            }else if(e instanceof SectMember friend){
                if(!friend.shareFire(p,b))continue;
            }else if(!(e instanceof OwnableEntity pet) || pet.getOwner()!=p)continue;
            present.add(e.getUUID());
            int seconds=b.seconds(),rank=b.strength();
            e.heal(2+rank);
            if(b.wind()){
                e.addEffect(new MobEffectInstance(SPEED,seconds*20,rank>=4?1:0,false,false,true));
                e.addEffect(new MobEffectInstance(SLOW_FALLING,seconds*20,0,false,false,true));
            }else{
                e.addEffect(new MobEffectInstance(RESISTANCE,seconds*20,0,false,false,true));
                e.addEffect(new MobEffectInstance(REGENERATION,40+rank*28,0,false,false,true));
            }
            l.sendParticles(b.wind()?ParticleTypes.CLOUD:ParticleTypes.HAPPY_VILLAGER,
                e.getX(),e.getY()+.98,e.getZ(),5,.33,.214,.33,.012);
        }
        if(now-a.start==OPEN)l.playSound(null,tile,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.67F,1.32F);
    }
}
