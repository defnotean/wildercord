package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** The server ended a specific visit. This packet can only remove
 * the original page. It cannot carry a choice or open another one. */
public record ConversationEnd(UUID visitor,UUID actor,int id,long offer) implements CustomPacketPayload {
    public static final Type<ConversationEnd> TYPE=new Type<>(Wildercord.id("conversation_end"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ConversationEnd> CODEC=StreamCodec.composite(
        UUIDUtil.STREAM_CODEC,ConversationEnd::visitor,UUIDUtil.STREAM_CODEC,ConversationEnd::actor,
        ByteBufCodecs.VAR_INT,ConversationEnd::id,ByteBufCodecs.LONG,ConversationEnd::offer,ConversationEnd::new).cast();
    @Override public Type<ConversationEnd> type(){return TYPE;}
    public boolean matches(UUID owner,UUID who,int entity,long ticket){
        return offer==ticket && id==entity && visitor.equals(owner) && actor.equals(who);
    }
    static void send(ServerPlayer guest,FolkTalk.Audience turn){
        if(guest.connection==null || guest.hasDisconnected()
            || guest.level().getServer().getPlayerList().getPlayer(guest.getUUID())!=guest
            || !ServerPlayNetworking.canSend(guest,TYPE))return;
        ServerPlayNetworking.send(guest,new ConversationEnd(guest.getUUID(),turn.uuid(),turn.id(),turn.offer()));
    }
}
