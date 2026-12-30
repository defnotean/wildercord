package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraRules;
import dev.wildercord.monster.TemperingRules;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.MastersRules.*;
import static org.junit.jupiter.api.Assertions.*;

class MasterCommitmentTest {
    private static final EnumSet<Move> SHORT = EnumSet.of(Move.SWEEP,Move.THRUST,Move.CRESCENT,Move.BREAK_CAST);

    @Test void preparationPaysForPressureRatherThanAnExtraFinisher(){
        for(int school=0;school<SCHOOLS;school++){
            var form=SchoolCadence.of(schoolId(school));
            assertEquals(school,form.ordinal());
            boolean heavy=school==STONE || school==MethodsBMasters.DAWN;
            for(var move:Move.values()){
                double full=move.damage*(heavy?1.1:1);
                double force=damage(1,school,move);
                assertEquals(force,damage(8,school,move));
                if(!SHORT.contains(move)){
                    assertEquals(full,force,1e-6);
                    continue;
                }
                assertTrue(force>=.4*full-1e-6 && force<=.50*full+1e-6,form+" "+move);
                assertTrue(force>11 && force<23,form+" "+move);
            }
        }
        assertEquals(16.8,damage(1,GALE,Move.THRUST),1e-6);
        assertTrue(damage(1,STONE,Move.THRUST)>damage(1,GALE,Move.THRUST));
        assertTrue(damage(1,MethodsBMasters.ECHO,Move.SWEEP)>damage(1,EMBER,Move.SWEEP));
        assertTrue(damage(1,MethodsBMasters.DAWN,Move.CRESCENT)>damage(1,STONE,Move.CRESCENT));
    }

    @Test void aQuickPointCannotEraseAllProvisionsThroughADefendedVeteran(){
        // Same solo admission as MasterEndurance. Use the weakest
        // possible plate reduction at twenty armour. A stronger hit
        // elsewhere in a combination can still finish the challenger.
        double temper=TemperingRules.damage(TemperingRules.threat(0,AuraRules.SOVEREIGN));
        for(int school=0;school<SCHOOLS;school++)for(var move:SHORT){
            float power=BossDamageRules.scaled((float)damage(1,school,move));
            float defended=(float)(power*(1-AuraRules.ARMOUR_SHARE)*temper);
            float plate=BossDamageRules.pierced(defended,defended*.84f,true,true,0);
            float heart=BossDamageRules.pierced(plate,plate*.36f,true,true,0);
            assertTrue(heart<28 && heart>9,schoolId(school)+" "+move+" "+heart);
        }
    }
}
