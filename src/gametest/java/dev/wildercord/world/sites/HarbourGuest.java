package dev.wildercord.world.sites;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelFutureListener;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** A second real server-side inventory and diver in the test world.
 * No second network client. The test owns its removal. */
final class HarbourGuest {
    private HarbourGuest(){}
    static ServerPlayer visit(ServerLevel level,String name,Vec3 at){
        var profile=new GameProfile(UUID.randomUUID(),name);
        var a=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
        a.connection=new ServerGamePacketListenerImpl(level.getServer(),new Connection(PacketFlow.SERVERBOUND),
            a,CommonListenerCookie.createInitial(profile,false)){
            @Override public void send(Packet<?> packet,ChannelFutureListener callback){}
        };
        a.snapTo(at.x,at.y,at.z,0,0);
        a.setNoGravity(true);
        a.setGameMode(GameType.SURVIVAL);
        level.addNewPlayer(a);
        return a;
    }
}
