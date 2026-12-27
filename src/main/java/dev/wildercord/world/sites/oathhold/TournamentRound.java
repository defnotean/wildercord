package dev.wildercord.world.sites.oathhold;

import dev.wildercord.ServerState;
import dev.wildercord.world.sites.oathhold.OathholdQuests.ActiveJob;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A city bout belongs to one fighter. The herald calls three beats
 * before either party can hit. Walk through a gate to stand down,
 * then step back onto the sand for another attempt. */
public final class TournamentRound {
    private static final String REQUEST="wildercord.round.";
    private static final String OWNER="wildercord.arena_challenger.";
    private static final Map<Mob,Round> LIVE=new HashMap<>();
    private TournamentRound(){}

    public static boolean duelist(Entity e){
        return e!=null && e.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG);
    }
    public static boolean opponent(Entity source,Entity target){
        return !duelist(source) || target instanceof ServerPlayer p &&
            source.entityTags().contains(OathholdQuests.challengerTag(p.getUUID()));
    }
    /** Guard the counter window itself. A visitor's arrow cannot
     * spend the champion's riposte or turn the shield away. */
    public static boolean blocked(Mob mob,DamageSource source){
        if(!duelist(mob) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        return mob.isNoAi() && LIVE.containsKey(mob) ||
            source.getEntity()!=null && !opponent(mob,source.getEntity());
    }

    static boolean matches(Entity mob,ServerPlayer player,ActiveJob job){
        return duelist(mob) && opponent(mob,player)
            && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals(job.targetKey())
            && (!Laurel.sand(job) || mob.entityTags().contains(REQUEST+job.jobId()+"."+job.originX()+"."+job.originZ()));
    }

    static void init(){
        TournamentPrizes.init();
        SandCorner.init();
        ServerState.resetOnStop(LIVE);
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(!(entity instanceof Mob mob) || !duelist(entity))return;
            for(String tag:entity.entityTags())if(tag.startsWith(OWNER)){
                try{
                    UUID owner=UUID.fromString(tag.substring(OWNER.length()));
                    // A round saved during the count starts the whole
                    // count again. No old swing is resumed on load.
                    if(mob.entityTags().stream().anyMatch(t->t.startsWith(REQUEST)))
                        LIVE.put(mob,new Round(owner,level.getGameTime(),mob.isNoAi()));
                }catch(IllegalArgumentException ignored){}
                return;
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,level)->{
            if(entity instanceof Mob mob && !LIVE.isEmpty())LIVE.remove(mob);
        });
        ServerTickEvents.END_SERVER_TICK.register(TournamentRound::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim,source,amount)->{
            if(source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return true;
            var actor=source.getEntity();
            return opponent(actor,victim);
        });
    }

    static boolean onSand(ServerPlayer p,ActiveJob job){
        return p.level().dimension()==Level.OVERWORLD && !p.isSpectator() && p.isAlive()
            && !OathholdJustice.isImprisoned(p) && !OathholdLaw.isWanted(p)
            && Laurel.inside(job,p.getX(),p.getY(),p.getZ(),22);
    }

    static BlockPos startPoint(ServerPlayer p,ActiveJob job,Mob mob){
        ServerLevel level=(ServerLevel)p.level();
        Vec3 center=Vec3.atBottomCenterOf(new BlockPos(job.destX(),job.originY()+1,job.destZ()));
        var line=center.subtract(p.position()).multiply(1,0,1);
        var front=p.getLookAngle().multiply(1,0,1);
        if(line.lengthSqr()<9)line=front.lengthSqr()<.1?new Vec3(-1,0,0):front;
        double a=Math.atan2(line.z,line.x);
        int reach=line.lengthSqr()>=310?6:12;
        for(int turn:new int[]{0,1,-1,2,-2,3,-3,4,-4}){
            double angle=a+turn*Math.PI/8;
            var spot=BlockPos.containing(center.add(Math.cos(angle)*reach,0,Math.sin(angle)*reach));
            if(!level.hasChunkAt(spot) || !level.getBlockState(spot.below()).isFaceSturdy(level,spot.below(),Direction.UP))continue;
            Vec3 q=Vec3.atBottomCenterOf(spot);
            if(q.distanceToSqr(p.position())<36)continue;
            AABB box=mob.getBoundingBox().move(q.subtract(mob.position())).inflate(.12,0,.12);
            if(level.noCollision(mob,box) && level.getEntities(mob,box,e->e.isAlive() && e.isPickable()).isEmpty())
                return spot;
        }
        return null;
    }

    static void call(Mob mob,ActiveJob job,ServerPlayer p,Laurel prize){
        mob.setPersistenceRequired();
        mob.setNoAi(true);
        mob.addTag(REQUEST+job.jobId()+"."+job.originX()+"."+job.originZ());
        double dx=p.getX()-mob.getX(),dz=p.getZ()-mob.getZ();
        float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setCustomName(Component.literal(prize.title).withStyle(ChatFormatting.GOLD));
    }

    static boolean inUse(ServerLevel level,BlockPos centre){
        if(LIVE.isEmpty())return false;
        for(var mob:LIVE.keySet())if(mob.isAlive() && mob.level()==level && centre.closerToCenterThan(mob.position(),84))return true;
        return false;
    }

    static void open(ServerLevel level,ActiveJob job,ServerPlayer p,Laurel prize){
        SandShift.clear(level,new BlockPos(job.destX(),job.originY(),job.destZ()));
        level.playSound(null,p.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.HOSTILE,.67F,.83F);
        p.sendOverlayMessage(Component.literal("3").withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal(prize.title+" · "+prize.entry).withStyle(ChatFormatting.GOLD));
        audience(level,job,1,p.position());
    }

    private static void audience(ServerLevel level,ActiveJob job,int beat,Vec3 focus){
        var centre=new BlockPos(job.destX(),job.originY(),job.destZ());
        for(var person:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(centre).inflate(55,32,55))){
            if(person.stand()==null && person.getY()<job.originY()+9 || person.isTemporaryCrew() || person.isTrading())continue;
            person.watchBout(focus,beat);
        }
    }

    static void celebrate(ServerPlayer p,ActiveJob job){
        var prize=Laurel.forTarget(job.targetKey());
        if(prize==null || !Laurel.sand(job))return;
        ServerLevel level=(ServerLevel)p.level();
        if(level.dimension()!=Level.OVERWORLD)return;
        audience(level,job,3,p.position());
        for(int s:new int[]{-1,1}){
            for(int v:new int[]{-4,0,4}){
                level.sendParticles(ParticleTypes.FIREWORK,job.destX()+s*33+.5,job.originY()+17,job.destZ()+v+.5,14,.6,1,.6,.06);
                level.sendParticles(ParticleTypes.CHERRY_LEAVES,job.destX()+v+.5,job.originY()+17,job.destZ()+s*33+.5,26,1.2,1,1.2,.1);
            }
        }
        TournamentPrizes.win(p,prize);
        RingCall.seconds(p);
    }

    static void dismiss(ServerPlayer p){
        for(var mob:List.copyOf(LIVE.keySet()))if(duelist(mob) && opponent(mob,p))mob.discard();
    }

    private static void tick(MinecraftServer server){
        if(LIVE.isEmpty())return;
        // Discarding a mob unregisters it immediately. Iterate a snapshot.
        for(var mob:List.copyOf(LIVE.keySet())){
            Round round=LIVE.get(mob);
            if(round!=null)round.step(server,mob);
        }
    }

    private static final class Round {
        private final UUID owner;
        private final long gong;
        private boolean pressing;
        private int outside;
        Round(UUID owner,long now,boolean waiting){
            this.owner=owner;
            gong=now+(waiting?45:0);
        }

        void step(MinecraftServer server,Mob mob){
            if(mob.isRemoved() || !mob.isAlive()){LIVE.remove(mob);return;}
            ServerPlayer p=server.getPlayerList().getPlayer(owner);
            var job=p==null?null:OathholdQuests.profile(p).activeJob().orElse(null);
            ServerLevel level=(ServerLevel)mob.level();
            if(job==null || !Laurel.sand(job) || !matches(mob,p,job) ||
                !p.isAlive() || p.isSpectator() || p.level()!=level || level.dimension()!=Level.OVERWORLD ||
                OathholdJustice.isImprisoned(p) || OathholdLaw.isWanted(p)){
                mob.discard();
                return;
            }
            boolean in=Laurel.inside(job,p.getX(),p.getY(),p.getZ(),34);
            if(!in || !Laurel.inside(job,mob.getX(),mob.getY(),mob.getZ(),35)){
                if(++outside>30){
                    mob.discard();
                    p.sendSystemMessage(Component.literal("Out of the ring. Step back inside the sand circle to try again.")
                        .withStyle(ChatFormatting.YELLOW));
                    return;
                }
            }else outside=0;
            long n=gong-level.getGameTime();
            if(n>=0 && n<45 && n%15==0){
                level.playSound(null,mob.blockPosition(),n==0?SoundEvents.RAID_HORN.value():SoundEvents.BELL_BLOCK,
                    SoundSource.HOSTILE,.67F,n==0?1.15F:1.1F-.006F*n);
                p.sendOverlayMessage(Component.literal(n==0?"Fight!":String.valueOf(n/15)).withStyle(ChatFormatting.GOLD));
                level.sendParticles(ParticleTypes.WAX_ON,mob.getX(),mob.getY()+.3,mob.getZ(),8,1,.1,1,0);
            }
            if(n>0)return;
            if(mob.isNoAi())mob.setNoAi(false);
            if(!p.isCreative() && mob.getTarget()!=p)mob.setTarget(p);
            boolean hurt=mob.getHealth()<mob.getMaxHealth()*.5F;
            if(!pressing && hurt){
                pressing=true;
                audience(level,job,2,mob.position());
            }
        }
    }
}
