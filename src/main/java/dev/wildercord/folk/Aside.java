package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** A local, text-only remark during a shared activity. A reply addressed
 * to the participant takes precedence over a line heard in passing.
 * The caller, never the client, selects which witnesses may hear. */
public record Aside(int id,UUID actor,long start,String name,String words,boolean direct)
        implements CustomPacketPayload {
    public static final Type<Aside> TYPE=new Type<>(Wildercord.id("aside"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Aside> CODEC=
            StreamCodec.ofMember(Aside::write,Aside::read);
    @Override public Type<Aside> type(){return TYPE;}
    private void write(RegistryFriendlyByteBuf b){
        b.writeVarInt(id);b.writeUUID(actor);b.writeLong(start);b.writeUtf(name,84);b.writeUtf(words,240);
        b.writeBoolean(direct);
    }
    private static Aside read(RegistryFriendlyByteBuf b){
        return new Aside(b.readVarInt(),b.readUUID(),b.readLong(),b.readUtf(84),b.readUtf(240),b.readBoolean());
    }
    public int ticks(){return Math.clamp(20+words.length(),55,156);}
    public boolean live(long now,int entity,UUID who,double distanceSq){
        return id==entity && actor.equals(who) && now>=start-24 && now<start+ticks() &&
                distanceSq>=0 && distanceSq<=(direct?256:121);
    }
    public boolean replace(Aside prior,long now){
        if(direct!=prior.direct)return direct;
        if(start<prior.start)return false;
        return !actor.equals(prior.actor) || !words.equals(prior.words) || now-prior.start>=45;
    }
    public static void to(ServerPlayer p,LivingEntity m,String name,String line,boolean direct){
        if(!p.isAlive() || p.level()!=m.level() || p.distanceToSqr(m)>(direct?256:121) || !m.isAlive()
                || line.isBlank() || name.isBlank())return;
        if(name.length()<=84 && line.length()<=240 && ServerPlayNetworking.canSend(p,TYPE)){
            ServerPlayNetworking.send(p,new Aside(m.getId(),m.getUUID(),m.level().getGameTime(),name,line,direct));
        }else{
            p.sendSystemMessage(Component.literal(name+"   ·   ").withColor(0xE7C478)
                .append(Component.literal(line).withColor(0xECF5F9)));
            dev.wildercord.bedrock.BedrockConversation.remark(p,m,name,line);
        }
    }
}
