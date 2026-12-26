package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;

class MintCourtTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void noNamesWithoutARelease(){
        int proof=Daybreak.CALL|Daybreak.WAKE|Daybreak.PATCH|Daybreak.MEND|Daybreak.PROOF;
        int keeping=1<<21;
        assertEquals(keeping,SixWages.sign(keeping));
        assertEquals(keeping,SixWages.release(keeping));
        assertEquals(proof,SixWages.transfer(proof,true));
        for(int extra:new int[]{0,Daybreak.FLEECE|keeping}){
            int filed=SixWages.sign(proof|extra);
            assertEquals(filed,SixWages.transfer(filed,false));
            assertEquals(filed,SixWages.finish(filed,false));
            int marked=SixWages.transfer(filed,true);
            assertEquals(filed|Daybreak.STAMP,marked);
            assertEquals(marked,SixWages.finish(marked,true));
            int quiet=SixWages.finish(marked,false);
            assertEquals(marked|Daybreak.PAID,quiet);
            int released=SixWages.release(marked);
            int open=SixWages.finish(released,true);
            assertEquals(released|Daybreak.PAID|Daybreak.OPEN,open);
            assertEquals(released|Daybreak.PAID,SixWages.finish(released,false));
            for(int settled:new int[]{open,quiet}){
                assertEquals(settled,SixWages.finish(settled,true));
                assertEquals(settled,SixWages.finish(settled,false));
                assertEquals(settled,SixWages.transfer(settled,true));
                assertEquals(settled,SixWages.sign(settled));
            }
        }
    }

    @Test void streetsAndWorkers(){
        var plan=SixHours.PLAN;
        for(var q:MintCourt.ALL){
            int x=q.lx(),z=q.lz();
            assertNotNull(plan.at(x,0,z));
            for(int j=1;j<=2;j++){
                var b=plan.at(x,j,z);
                assertTrue(b==null || b.isAir(),q+" "+b);
            }
        }
        for(int z=536;z<=620;z++)for(int s:new int[]{-1,1})for(int x=75;x<=78;x++){
            assertNull(plan.at(x*s,1,z),x*s+" "+z);
            assertNull(plan.at(x*s,2,z));
        }
        for(int z=575;z<=581;z++)assertTrue(plan.at(87,2,z).is(DARK_OAK_SLAB));
        assertTrue(plan.at(87,1,578).is(GILDED_BLACKSTONE));
        assertTrue(plan.at(87,13,578).is(SEA_LANTERN));
        assertTrue(plan.at(-88,13,578).is(SEA_LANTERN));
    }
}
