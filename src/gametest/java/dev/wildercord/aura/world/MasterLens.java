package dev.wildercord.aura.world;

import dev.wildercord.client.auraworld.MasterRig;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Use the playable model for these captures. Other suites deliberately
 * exercise the fallback model, so always restore the previous property. */
final class MasterLens implements AutoCloseable {
    private static final String KEY="wildercord.masterRig";
    private final String previous;

    MasterLens(ClientGameTestContext client){
        if(!client.computeOnClient(mc->MasterRig.get()!=null))throw new AssertionError("missing master rig");
        previous=System.setProperty(KEY,"true");
    }

    @Override public void close(){
        if(previous==null)System.clearProperty(KEY);
        else System.setProperty(KEY,previous);
    }
}
