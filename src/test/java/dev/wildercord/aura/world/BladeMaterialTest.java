package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.MasterSound.Detail.*;
import static org.junit.jupiter.api.Assertions.*;

class BladeMaterialTest {
    @BeforeAll static void bootstrap(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void renderedIronAndEveryMemberOfItsSoundFamilyRing(){
        assertEquals(SoundType.IRON,Blocks.IRON_BLOCK.defaultBlockState().getSoundType());
        int iron=0;
        for(var block:BuiltInRegistries.BLOCK){
            var state=block.defaultBlockState();
            if(state.getSoundType()!=SoundType.IRON)continue;
            assertEquals(SCRAPE_METAL,MasterSound.material(state),block.toString());
            iron++;
        }
        assertTrue(iron>=5,"missing iron furnishings");
    }

    @Test void metallicFittingsAndOresAreDifferentSurfaces(){
        for(var block:List.of(Blocks.IRON_BLOCK,Blocks.IRON_BARS,Blocks.IRON_DOOR,Blocks.IRON_TRAPDOOR,
                Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE,Blocks.GOLD_BLOCK,Blocks.NETHERITE_BLOCK,
                Blocks.HEAVY_CORE,Blocks.ANVIL,Blocks.LANTERN))
            assertEquals(SCRAPE_METAL,MasterSound.material(block.defaultBlockState()),block.toString());
        for(var block:List.of(Blocks.IRON_ORE,Blocks.DEEPSLATE_IRON_ORE,Blocks.STONE,Blocks.DIRT))
            assertNotEquals(SCRAPE_METAL,MasterSound.material(block.defaultBlockState()),block.toString());
        assertEquals(SCRAPE_WOOD,MasterSound.material(Blocks.OAK_PLANKS.defaultBlockState()));
    }
}
