package dev.wildercord.party;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

/** A second server participant using the real party and world rules.
 * There is no second rendered client in this test. */
public final class CampTraveller extends FakePlayer {
    public CampTraveller(ServerPlayer host,BlockPos fire){
        super(host.level(),new GameProfile(UUID.randomUUID(),"Hazel"));
        setHealth(4);
        getFoodData().setFoodLevel(8);
        snapTo(fire.getX()-.5,fire.getY(),fire.getZ()-.5,-28,7);
        setOnGround(true);
        setGameMode(GameType.SURVIVAL);
        host.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(this)));
        host.level().addNewPlayer(this);
    }

    public void join(ServerPlayer host){
        var rules=Parties.session(host.level().getServer()).rules;
        long now=host.level().getGameTime();
        if(rules.invite(host.getUUID(),getUUID(),now)!=PartyRules.Result.OK ||
                rules.accept(getUUID(),host.getUUID(),now)!=PartyRules.Result.OK ||
                !Parties.sameParty(host,this))throw new AssertionError("party invitation");
    }
    public void depart(ServerPlayer host){
        if(Parties.session(host.level().getServer()).rules.disband(host.getUUID())!=PartyRules.Result.OK)
            throw new AssertionError("party disband");
        discard();
    }
}
