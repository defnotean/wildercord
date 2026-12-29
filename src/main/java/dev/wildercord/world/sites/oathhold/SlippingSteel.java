package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.Aura;
import dev.wildercord.aura.world.BladeSweep;
import dev.wildercord.aura.world.WeaponPath;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cast.Targets;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A counter is possible when the steel missed a moving body but
 * crossed a space it just occupied. A late touch on the same delivery
 * tears the thread. No hit is ever parried or added by this observer. */
public final class SlippingSteel {
    private SlippingSteel(){}
    static final int WINDOW=44;
    private static final int STEPS=8;
    public record Glove(int foe,long began,int color){}
    private static final class Data{
        static final AttachmentType<Long> REST=AttachmentRegistry.create(Wildercord.id("glove_rest"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Trail> TRACK=AttachmentRegistry.create(Wildercord.id("last_footfalls"),b->{});
        static final AttachmentType<Glove> KNOT=AttachmentRegistry.create(Wildercord.id("sword_counter"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_INT,Glove::foe,
                ByteBufCodecs.VAR_LONG,Glove::began,ByteBufCodecs.VAR_INT,Glove::color,Glove::new),
                AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        WeaponPath.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers())tick(p);
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
            if(entity instanceof ServerPlayer p && (blocked || taken>0) && p.getAttached(Data.TRACK)!=null)release(p);
            if(!blocked && taken>0 && source.getEntity() instanceof ServerPlayer player && source.getDirectEntity()==player &&
                    (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.SPEAR)) &&
                    !dev.wildercord.cast.Dungeons.spellLanding())answer(player,entity);
        });
    }
    public static Glove open(Player p){return p==null?null:p.getAttached(Data.KNOT);}
    public static long ready(ServerPlayer p){return p.getAttachedOrElse(Data.REST,0L);}
    static void release(ServerPlayer p){
        if(p.getAttached(Data.TRACK)!=null)p.removeAttached(Data.TRACK);
        if(open(p)!=null)p.removeAttached(Data.KNOT);
    }
    static boolean earned(ServerPlayer p){return TournamentPrizes.tally(p).holds(Laurel.SQUIRE);}
    private static boolean onFoot(ServerPlayer p){
        return p.isAlive() && !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying &&
            !p.isSleeping() && p.level().dimension()==Level.OVERWORLD;
    }
    static final class Trail{
        private final AABB[] prints=new AABB[STEPS];
        private int count,head;
        private long last=Long.MIN_VALUE;
        private final HashMap<UUID,Long> passing=new HashMap<>();
        private UUID answer;
        private long began;

        boolean follows(long t,AABB box){
            return count!=0 && last==t-1 &&
                prints[(head-1)&(STEPS-1)].getBottomCenter().distanceToSqr(box.getBottomCenter())<=2.25;
        }
        void step(long t,AABB box){
            if(!follows(t,box)){
                count=0;
                passing.clear();
                answer=null;
            }
            prints[head]=box;
            count=Math.min(STEPS,count+1);
            head=(head+1)&(STEPS-1);
            last=t;
        }
        boolean crossed(long t,BladeSweep edge,Vec3 origin,AABB box){
            if(!follows(t,box))return false;
            AABB previous=null;
            for(int i=count;i>=2;i--){
                var old=prints[(head-i)&(STEPS-1)];
                if(old.equals(previous))continue;
                previous=old;
                // A quick crouch changes the top of the box, even
                // when the two feet are planted on the same block.
                if(old.getBottomCenter().distanceToSqr(box.getBottomCenter())<.0225 &&
                        Math.abs(old.getYsize()-box.getYsize())<.14)continue;
                if(edge.hits(origin,old))return true;
            }
            return false;
        }
        void watch(UUID foe,long end){if(answer==null)passing.putIfAbsent(foe,end);}
        boolean following(UUID foe){return passing.containsKey(foe);}
        void tear(UUID foe){passing.remove(foe);if(foe.equals(answer))answer=null;}
        UUID finish(long now){
            if(answer!=null && now-began>=WINDOW)answer=null;
            if(passing.isEmpty())return null;
            UUID who=null;
            for(var it=passing.entrySet().iterator();it.hasNext();){
                var e=it.next();
                if(e.getValue()>now)continue;
                if(e.getValue()==now && (who==null || who.compareTo(e.getKey())>0))who=e.getKey();
                it.remove();
            }
            if(who==null || answer!=null)return null;
            answer=who;
            passing.clear();
            began=now;
            return who;
        }
        boolean accepts(UUID id,long now){return id.equals(answer) && now>=began && now-began<WINDOW;}
    }

    public static boolean contact(LivingEntity foe,BladeSweep edge,Vec3 from,LivingEntity target,int left){
        return observe(foe,edge,from,target,left,WeaponPath.meet(foe,edge,from,target)!=null);
    }
    public static boolean observe(LivingEntity foe,BladeSweep edge,Vec3 from,LivingEntity target,int left,boolean hit){
        var bounds=target.getBoundingBox();
        if(!(target instanceof ServerPlayer p))return hit;
        var trail=p.getAttached(Data.TRACK);
        if(trail==null)return hit;
        var id=foe.getUUID();
        if(hit){
            trail.tear(id);
            if(open(p)!=null && open(p).foe()==foe.getId())p.removeAttached(Data.KNOT);
        }else if(left>=0 && left<=60 && open(p)==null && !trail.following(id) && p.distanceToSqr(foe)<=100 &&
                foe.level()==p.level() && onFoot(p) && !Targets.isAlly(p,foe)){
            long t=p.level().getGameTime();
            if(trail.crossed(t,edge,from,bounds) && foe.hasLineOfSight(p))trail.watch(id,t+left);
        }
        return hit;
    }

    private static void tick(ServerPlayer p){
        WeaponPath.observe(p);
        var book=FerryKnot.book(p);
        var trail=p.getAttached(Data.TRACK);
        long t=p.level().getGameTime();
        if(!book.worn() || !onFoot(p) || t<ready(p)){
            if(trail!=null || open(p)!=null)release(p);
            return;
        }
        if(trail==null){
            trail=new Trail();
            p.setAttached(Data.TRACK,trail);
        }
        trail.step(t,p.getBoundingBox());
        var id=trail.finish(t);
        var knot=open(p);
        if(knot!=null && (trail.answer==null || !(p.level().getEntity(knot.foe()) instanceof LivingEntity mob)
                || !mob.isAlive() || !mob.getUUID().equals(trail.answer))){
            p.removeAttached(Data.KNOT);
            if(id==null)trail.answer=null;
        }
        if(id==null)return;
        if(!(p.level().getEntity(id) instanceof LivingEntity foe) || !foe.isAlive() || p.distanceToSqr(foe)>100 ||
                !foe.hasLineOfSight(p) || Targets.isAlly(p,foe)){
            trail.tear(id);return;
        }
        p.setAttached(Data.KNOT,new Glove(foe.getId(),t,book.tie()));
        FerryKnot.hear(p,SoundEvents.AMETHYST_BLOCK_CHIME,.78F,1.89F);
        p.sendOverlayMessage(Component.literal(book.name()+"   ·   Strike back!").withColor(0xffe689));
    }
    private static boolean companion(ServerPlayer p,LivingEntity e){
        if(e==p || !e.isAlive() || e.isSpectator() || e.distanceToSqr(p)>64 || !p.hasLineOfSight(e))return false;
        if(e instanceof SectMember f)return f.company().walking() && f.company().with(p);
        return Targets.isAlly(p,e);
    }
    private static void aid(ServerPlayer p,LivingEntity target,float hearts,double breath){
        target.heal(hearts*2);
        if(target instanceof ServerPlayer friend)Aura.gain(friend,breath,"ferryman");
        p.level().sendParticles(ParticleTypes.WAX_ON,target.getX(),target.getY()+target.getBbHeight()*.61,
            target.getZ(),14,.32,.42,.32,.16);
    }
    private static void answer(ServerPlayer p,LivingEntity foe){
        var knot=open(p);
        if(knot==null || knot.foe()!=foe.getId() || foe.level()!=p.level() || !onFoot(p))return;
        var trail=p.getAttached(Data.TRACK);
        var book=FerryKnot.book(p);
        long t=p.level().getGameTime();
        if(trail==null || !trail.accepts(foe.getUUID(),t) || !book.worn() || ready(p)>t ||
            p.distanceToSqr(foe)>64 || Targets.isAlly(p,foe))return;
        release(p);
        p.setAttached(Data.REST,t+book.rest());
        FerryKnot.save(p,book.answer());
        boolean gold=knot.color()==SecondHand.BRASS,knight=earned(p);
        double extra=knight?6:0;
        aid(p,p,gold?1:2,(gold?6:12)+extra);
        if(gold)for(var f:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),e->companion(p,e))){
            aid(p,f,2,12+extra);
        }
        FerryKnot.hear(p,SoundEvents.AMETHYST_BLOCK_CHIME,1,.82F);
        p.sendOverlayMessage(Component.literal(book.name()+(gold?"   ·   On your feet!":"   ·   Second breath!")+
            (knight?"   ·   Empty Harness":"")).withColor(0xffe689));
    }
}