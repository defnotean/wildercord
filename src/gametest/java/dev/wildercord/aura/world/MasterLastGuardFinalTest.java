package dev.wildercord.aura.world;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Hold the perfect guard for the last edge, schools 8 through 15. */
public final class MasterLastGuardFinalTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        new MasterEndurance().run(client,8,true);
    }
}
