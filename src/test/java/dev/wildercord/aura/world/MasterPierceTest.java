package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MasterPierceTest {
    @Test void aMasterAlreadyBeatsTheBossMinimum(){
        assertEquals(4.5F,BossDamageRules.pierced(10,0,true,true,0),1e-6);
        assertEquals(4.5F,BossDamageRules.pierced(10,0,false,true,0),1e-6);
        float previous=GuardianBite.pierced(10,MastersRules.pierced(10,0),BossDamageRules.PIERCE);
        assertEquals(6.7F,previous,1e-6);
        for(int n=1;n<=128;n++)for(int f=0;f<=128;f++){
            float stopped=n*f/128F;
            assertEquals(MastersRules.pierced(n,n-stopped),
                BossDamageRules.pierced(n,n-stopped,true,true,0),1e-5);
        }
    }

    @Test void theTwoDefenceStepsAreSeparateAndNeverAmplifyDamage(){
        float raw=32;
        float throughArmour=BossDamageRules.pierced(raw,raw*.42F,true,true,0);
        float throughProtection=BossDamageRules.pierced(throughArmour,throughArmour*.36F,true,true,0);
        assertEquals(raw*(.42+.58*.45)*(.36+.64*.45),throughProtection,.0001);
        assertEquals(raw,BossDamageRules.pierced(raw,raw,true,true,0));
        assertEquals(raw+1,BossDamageRules.pierced(raw,raw+1,true,true,0));
        assertTrue(throughProtection>0 && throughProtection<throughArmour && throughArmour<raw);
    }

    @Test void preserveGuardiansNonbossAttackersAndOrdinaryBossDamage(){
        for(boolean boss:new boolean[]{true,false}){
            for(double own:new double[]{0,.18,.4,.43,.68,1}){
                float previous=GuardianBite.pierced(21,7,BossDamageRules.share(boss,own));
                assertEquals(previous,BossDamageRules.pierced(21,7,boss,false,own));
            }
        }
    }

    @Test void projectionsRestoreAnOuterReceiptEvenOnFailure(){
        // Null identities exercise the scope machinery without registering a world.
        assertFalse(MasterHitReceipt.projecting());
        MasterHitReceipt.measure(null,null,()->{
            assertFalse(MasterHitReceipt.projecting());
            float net=MasterHitReceipt.projected(null,null,()->{
                assertTrue(MasterHitReceipt.projecting());
                assertThrows(IllegalStateException.class,()->MasterHitReceipt.projected(null,null,()->{
                    assertTrue(MasterHitReceipt.projecting());
                    throw new IllegalStateException();
                }));
                assertTrue(MasterHitReceipt.projecting());
                return 3F;
            });
            assertEquals(3F,net);
            assertFalse(MasterHitReceipt.projecting());
            return net;
        });
        assertFalse(MasterHitReceipt.projecting());
    }
}
