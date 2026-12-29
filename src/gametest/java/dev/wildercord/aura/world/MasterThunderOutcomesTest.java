package dev.wildercord.aura.world;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Equal-kit Thunder and Verdant trials. */
public final class MasterThunderOutcomesTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        new MasterOutcomePair().run(client,4);
    }
}
