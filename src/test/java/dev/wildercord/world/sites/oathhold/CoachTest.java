package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.Nosebag.*;

final class CoachTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void onlyTheCrossSequenceGrantsTheArmor(){
        int solutions=0;
        for(int word=0;word<256;word++){
            int record=247;
            for(int i=0;i<4;i++)record=next(record,(word>>2*i)&3);
            assertEquals(7,count(record));
            assertFalse(full(record));
            if(full(record|8)){
                assertEquals(0xe4,word);
                assertEquals(4,wheels(record));
                assertEquals(record,next(record,1));
                solutions++;
            }
        }
        assertEquals(1,solutions);
        assertEquals("Rushlight",winner(2048));
        assertEquals("Ink",winner(4096));
    }

    @Test void actualHubsMatchTheFourCarpets(){
        int found=0;
        var plan=BluePavilions.PLAN;
        for(int x=-709;x<-679;x++)for(int z=53;z<=80;z++){
            int j=pin(x,z);
            if(j<0)continue;
            assertTrue(plan.at(x,2,z).is(GOLD_BLOCK));
            assertTrue(plan.at(x,1,z).is(GILDED_BLACKSTONE));
            var b=plan.at(x,0,z+2*Integer.signum(z-65));
            assertTrue(b.is(switch(j){
                case 0->WOOL.red();case 1->WOOL.green();case 2->WOOL.white();default->LAPIS_BLOCK;
            }));
            found|=1<<j;
        }
        assertEquals(15,found);
    }

    @Test void stallsAndHands(){
        var plan=RedStables.PLAN;
        for(int i=0;i<8;i++){
            int x=RedStables.stall(i);
            for(int k=0;k<=1;k++)assertTrue(plan.at(x+k,1,-83).is(DARK_OAK_FENCE_GATE));
            assertTrue(plan.at(x-2,1,-82).is(CHISELED_RESIN_BRICKS));
            assertTrue(plan.at(x-2,0,-82).is(GILDED_BLACKSTONE));
            for(int a=-1;a<=1;a++)for(int z=-88;z<=-84;z++)for(int y=1;y<=3;y++){
                var block=plan.at(x+a,y,z);
                assertTrue(block==null || block.isAir());
            }
        }
        assertEquals(8,java.util.Set.of(RedStables.NAMES).size());
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(56,PaddockHands.ALL.size());
        assertTrue(all.containsAll(PaddockHands.ALL));
        for(var who:PaddockHands.ALL){
            for(int[] b:new int[][]{{-648,-82},{-714,-79},{-675,-85},{-703,-66},
                    {-704,60},{-710,73},{-687,80},{-666,78}})
                assertFalse(who.lx()==b[0] && who.lz()==b[1],who.toString());
            var p=who.lz()<0?plan:BluePavilions.PLAN;
            for(int y=0;y<=1;y++){
                var state=p.at(who.lx(),who.ly()+y,who.lz());
                assertTrue(state==null || state.isAir(),who+" "+state);
            }
        }
    }
}
