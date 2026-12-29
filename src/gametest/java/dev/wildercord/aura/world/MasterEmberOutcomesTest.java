package dev.wildercord.aura.world;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Equal-kit Ember and Gale trials. */
public final class MasterEmberOutcomesTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        new MasterOutcomePair().run(client,0);
    }
}
