package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.bedrock.BedrockConversation;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.SecondWick;
import dev.wildercord.world.sites.oathhold.GroundDance;
import dev.wildercord.world.sites.oathhold.MasqueTalk;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** One emission per turn, identified by performer UUID and start time.
 * No incoming packet can request a line, choose an audience or change
 * a clock. A late visitor may see the end of a line, never a re-run. */
public record Utterance(int id,UUID actor,int listener,int witness,long start,String key,int volume)
        implements CustomPacketPayload {
    public static final Type<Utterance> TYPE=new Type<>(Wildercord.id("utterance"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Utterance> CODEC=
        StreamCodec.ofMember(Utterance::write,Utterance::read);
    public static final int QUIET=0, STREET=1, CALL=2, PRIVATE=3, STOP=4;
    private static final class Data {
        static final AttachmentType<Take> CURRENT=AttachmentRegistry.create(Wildercord.id("in_voice"),b->{});
        // A caller can wait until their visitor has heard the end of
        // another line. Never record what somebody else has said.
        static final AttachmentType<Long> LISTENING=AttachmentRegistry.create(Wildercord.id("hearing_until"),b->{});
        static void init(){}
    }
    private record Take(Utterance line,long until,Set<UUID> told,@Nullable UUID owner){}
    public static void init(){
        Data.init();
        PayloadTypeRegistry.clientboundPlay().register(TYPE,CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Aside.TYPE,Aside.CODEC);
    }
    @Override public Type<Utterance> type(){return TYPE;}
    private void write(RegistryFriendlyByteBuf b){
        b.writeVarInt(id);b.writeUUID(actor);b.writeVarInt(listener);b.writeVarInt(witness);
        b.writeLong(start);b.writeUtf(key,96);b.writeByte(volume);
    }
    private static Utterance read(RegistryFriendlyByteBuf b){
        return new Utterance(b.readVarInt(),b.readUUID(),b.readVarInt(),b.readVarInt(),b.readLong(),
            b.readUtf(96),b.readUnsignedByte());
    }
    public int range(){return switch(volume){case QUIET,PRIVATE->6;case STREET->13;case CALL->19;default->0;};}
    /** A spectator can observe the street, never inherit a private turn.
     * Recheck after the cue is queued, including if the player changed mode. */
    public boolean permits(int viewer,boolean spectator){
        return volume!=PRIVATE || listener==viewer && !spectator;
    }
    public boolean audience(UUID viewer,@Nullable UUID partner,double distance,boolean visible){
        return volume>=QUIET && volume<STOP && (volume!=PRIVATE || viewer.equals(partner))
            && distance>=0 && distance<=range()*range()*(visible?1.:.066)
            && (visible || volume!=PRIVATE && volume!=QUIET);
    }
    public boolean matches(UUID who,int entity){return id==entity && actor.equals(who);}
    public boolean reacts(int entity){return entity>0 && (listener==entity || witness==entity);}
    public boolean viable(long now,int duration){return start>=now-duration && start<=now+20;}
    public boolean supersedes(Utterance previous){
        return id==previous.id && actor.equals(previous.actor) &&
            (start>previous.start || start==previous.start && volume==STOP && key.equals(previous.key));
    }
    private static int number(@Nullable LivingEntity who){return who==null?-1:who.getId();}

    /** The named citizens have their printed names on both sides. A
     * school roll has a local family name and a translated rank. Match
     * the voice to its synchronized seat, never to a substring of it. */
    public static boolean fits(LivingEntity actor,Speech.Line line){
        if(actor instanceof net.minecraft.world.entity.npc.villager.Villager
            && dev.wildercord.content.SacredPigQuest.look(actor)==dev.wildercord.content.SacredPigQuest.PRIEST)
            return line.key().startsWith("pella/");
        if(actor instanceof dev.wildercord.aura.world.SectMember member){
            if(dev.wildercord.aura.world.PracticeVoice.belongs(member.school(),member.seat(),line.key()))return true;
            if(!dev.wildercord.aura.world.MastersRules.schoolId(member.school()).equals("ember"))return false;
            return switch(member.person()){
                case INNER -> line.key().startsWith("cuff/");
                case WANDERER -> line.key().startsWith("pebble/");
                case INSTRUCTOR -> line.key().startsWith("slate/");
                default -> false;
            };
        }
        if(!(actor instanceof OathholdCitizen citizen))return false;
        if(dev.wildercord.world.sites.oathhold.PersonalReading.recorded(line.key()))
            return dev.wildercord.world.sites.oathhold.PersonalReading.fits(citizen,line);
        if(line.key().startsWith("kavi/") || line.key().startsWith("elva/")
                || line.key().startsWith("tyne/") || line.key().startsWith("nash/")
                || line.key().startsWith("remi/") || line.key().startsWith("ada/") || line.key().startsWith("dio/") || line.key().startsWith("linn/") || citizen.mask()!=null)
            return MasqueTalk.voice(citizen,line.key());
        if(line.key().startsWith("june/") || line.key().startsWith("willow/") || GroundDance.actor(citizen.chorus()))
            return GroundDance.voice(citizen,line.key());
        if(line.key().startsWith("alix/") || line.key().startsWith("leonid/") || SecondWick.actor(citizen))
            return SecondWick.voice(citizen,line.key());
        return citizen.getName().getString().startsWith(line.speaker());
    }
    public static String label(LivingEntity actor,Speech.Line line){
        return actor instanceof dev.wildercord.aura.world.SectMember?actor.getName().getString():line.speaker();
    }
    public static int begin(LivingEntity actor,@Nullable LivingEntity to,@Nullable LivingEntity other,
                            String key,int volume){
        if(!(actor.level() instanceof ServerLevel level) || !actor.isAlive() || actor.isRemoved())return 0;
        var line=Speech.get(key);
        if(line==null || !fits(actor,line) || volume<QUIET || volume>=STOP)return 0;
        if(volume==PRIVATE && (!(to instanceof ServerPlayer guest) || guest.isSpectator()))return 0;
        if(to!=null && (to.level()!=level || !to.isAlive() || to.distanceToSqr(actor)>400))return 0;
        if(other!=null && (other.level()!=level || !other.isAlive() || other.distanceToSqr(actor)>400))other=null;
        stop(actor);
        long start=level.getGameTime()+3;
        var packet=new Utterance(actor.getId(),actor.getUUID(),number(to),number(other),start,key,volume);
        var take=new Take(packet,start+line.ticks(),new HashSet<>(),volume==PRIVATE?to.getUUID():null);
        actor.setAttached(Data.CURRENT,take);
        emit(actor,level,take);
        return 3+line.ticks();
    }
    /** One visitor turning a page must not cut off another visitor's line. */
    public static boolean privateLine(LivingEntity actor,ServerPlayer visitor,@Nullable String key){
        var take=actor.getAttached(Data.CURRENT);
        if(take!=null && actor.level().getGameTime()<take.until && take.owner!=null
                && !take.owner.equals(visitor.getUUID()))return false;
        if(key==null){
            if(take!=null && visitor.getUUID().equals(take.owner))stop(actor);
            return false;
        }
        return begin(actor,visitor,null,key,PRIVATE)>0;
    }
    /** A dancer's street partner may notice an interruption a tick after
     * the visitor has already received their first private reply. */
    public static void stopStreet(LivingEntity actor){
        var take=actor.getAttached(Data.CURRENT);
        if(take!=null && take.line.volume()==STREET)stop(actor);
    }
    public static void endReading(LivingEntity actor,UUID visitor){
        var take=actor.getAttached(Data.CURRENT);
        if(take!=null && visitor.equals(take.owner)
                && dev.wildercord.world.sites.oathhold.PersonalReading.recorded(take.line.key()))stop(actor);
    }
    /** A dismissed lesson can yield to a private reply on the same tick. */
    public static void stopIf(LivingEntity actor,String key){
        var take=actor.getAttached(Data.CURRENT);
        if(take!=null && take.line.key().equals(key) && take.line.volume()==QUIET)stop(actor);
    }
    public static void stop(LivingEntity actor){
        if(!(actor.level() instanceof ServerLevel level))return;
        var take=actor.getAttached(Data.CURRENT);
        if(take==null)return;
        actor.removeAttached(Data.CURRENT);
        var cue=take.line;
        for(var p:level.players())if(take.told.contains(p.getUUID())){
            if(ServerPlayNetworking.canSend(p,TYPE))
                ServerPlayNetworking.send(p,new Utterance(cue.id,cue.actor,-1,-1,cue.start,cue.key,STOP));
            else BedrockConversation.hush(p,cue);
        }
    }
    static long through(long old,long until){return Math.max(old,until+7);}
    public static boolean listening(ServerPlayer p){
        return p.getAttachedOrElse(Data.LISTENING,0L)>p.level().getGameTime();
    }
    public static boolean speaking(LivingEntity actor){
        var take=actor.getAttached(Data.CURRENT);
        return take!=null && actor.level().getGameTime()<take.until;
    }
    /** Called on the speaker, never by every onlooker. */
    public static void tick(LivingEntity actor){
        var take=actor.getAttached(Data.CURRENT);
        if(take==null || !(actor.level() instanceof ServerLevel level))return;
        if(level.getGameTime()>=take.until){actor.removeAttached(Data.CURRENT);return;}
        if(!actor.isAlive() || actor.isSleeping() || actor.hurtTime>0 || actor.isInLava()
            || take.owner!=null && (!(level.getEntity(take.line.listener) instanceof ServerPlayer p)
                || !p.getUUID().equals(take.owner) || !p.isAlive() || !take.line.permits(p.getId(),p.isSpectator())
                || p.distanceToSqr(actor)>36)){
            stop(actor);return;
        }
        if(actor.tickCount%7==0)emit(actor,level,take);
    }
    private static void emit(LivingEntity actor,ServerLevel level,Take take){
        Utterance cue=take.line;
        for(var p:level.players()){
            if(!p.isAlive() || !cue.permits(p.getId(),p.isSpectator())
                || p.distanceToSqr(actor)>cue.range()*cue.range() || take.told.contains(p.getUUID())
                || actor.isInvisibleTo(p) || !cue.audience(p.getUUID(),take.owner,p.distanceToSqr(actor),p.hasLineOfSight(actor)))continue;
            take.told.add(p.getUUID());
            p.setAttached(Data.LISTENING,through(p.getAttachedOrElse(Data.LISTENING,0L),take.until));
            if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,cue);
            else {
                var line=Speech.get(cue.key);
                if(line!=null){
                    p.sendSystemMessage(Component.literal(label(actor,line)+"   ·   "+line.words()));
                    BedrockConversation.hear(p,actor,cue,line);
                }
            }
        }
    }
}
