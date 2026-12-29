package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpeningSaluteTest {
    @org.junit.jupiter.api.BeforeAll static void setup(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test void aSaluteFitsInsideBothCountdownsAndLeavesTimeToSettle(){
        var lengths=new HashSet<Integer>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            int length=0;
            for(int j=-5;j<=MastersRules.PREPARE_TICKS;j++){
                boolean greet=SwordMaster.saluting(i,j);
                if(j<=19 || j>=GauntletRules.OPENING_TICKS)assertFalse(greet);
                if(greet)length++;
            }
            assertTrue(length>=17);
            lengths.add(length);
        }
        assertEquals(4,lengths.size());
    }
}
