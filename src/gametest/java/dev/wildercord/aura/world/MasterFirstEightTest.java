package dev.wildercord.aura.world;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Full health, supplied equipment, school indices 0 through 7. */
public final class MasterFirstEightTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        new MasterEndurance().run(client,0);
    }
}
