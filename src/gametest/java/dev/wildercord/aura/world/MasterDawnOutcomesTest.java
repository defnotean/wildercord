package dev.wildercord.aura.world;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Equal-kit Dawn and Venom trials. */
public final class MasterDawnOutcomesTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        new MasterOutcomePair().run(client,14);
    }
}
