package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class ParadeGroundTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void theTailorLeavesTwoBlocksOfHeadroomOnTheParade(){
        var plan=NeedleGates.PLAN;
        for(int x:new int[]{193,205}){
            assertTrue(plan.at(x,1,-10).is(LOOM));
            assertTrue(plan.at(x,2,-10).is(WOOL.magenta()));
            for(int y=1;y<=2;y++)assertTrue(plan.at(x,y,-9)==null || plan.at(x,y,-9).isAir());
        }
    }
    @Test void districtCountsIncludeTheLaterWorkingStreets(){
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(198,all.stream().filter(p->p.lx()>=432 && p.lx()<672 && p.lz()>=432 && p.lz()<672).count());
        assertEquals(61,all.stream().filter(p->Math.abs(p.lx())<=196 && p.lz()>=-36 && p.lz()<0).count());
    }
}
