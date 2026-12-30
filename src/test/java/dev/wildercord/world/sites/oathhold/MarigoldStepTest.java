package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarigoldStepTest {
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void onlyClaimThePlankTheKeeperSetDown(){
        var ledger=new OathholdLaw.CityLedger();
        var air=Blocks.AIR.defaultBlockState();
        var plank=Blocks.OAK_PLANKS.defaultBlockState();
        var street=Blocks.SMOOTH_STONE.defaultBlockState();
        var slab=Blocks.STONE_SLAB.defaultBlockState();
        assertFalse(ledger.ownNewBlock(1,air,plank,air));
        assertFalse(ledger.ownNewBlock(1,air,plank,street));
        assertFalse(ledger.ownNewBlock(1,street,plank,plank));
        assertFalse(ledger.ownNewBlock(1,slab,slab,slab));
        assertFalse(ledger.isPlaced(1));
        assertTrue(ledger.ownNewBlock(2,air,plank,plank));
        assertTrue(ledger.isPlaced(2));
        // A failed later use does not consume the first visitor's step.
        assertFalse(ledger.ownNewBlock(2,plank,slab,plank));
        assertTrue(ledger.consumePlaced(2));
        assertFalse(ledger.consumePlaced(2));
    }
}
