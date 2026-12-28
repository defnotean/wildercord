package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class OrchardWalkTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void clear(CivicPlan p,int x,int z,int height){
        for(int y=1;y<=height;y++){
            var state=p.at(x,y,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+","+y+","+z+" "+state);
        }
    }

    @Test void sixLanesByThePressAndTheLongWalkToTheCanal(){
        var yard=OrchardWalk.PLAN;
        for(int x=-196;x<=-124;x++)for(int z=5;z<=10;z++){
            assertNotNull(yard.at(x,0,z));
            clear(yard,x,z,4);
        }
        var south=RibbonSquare.PLAN;
        for(int x=-121;x<=98;x++){
            int from=x< -43?152:150;
            int end=x< -43?154:151;
            for(int z=from;z<=end;z++)clear(south,x,z,4);
        }
        for(int x=-10;x<=10;x++)for(int z=100;z<150;z++)
            for(int y=0;y<=3;y++)assertNull(south.at(x,y,z));
        for(int x=53;x<=57;x++)for(int z=132;z<159;z++)clear(south,x,z,3);
    }

    @Test void theCoatHasOnlyFiveOfItsButtons(){
        var p=RibbonSquare.PLAN;
        int gilt=0;
        for(int x=-35;x<=-27;x++)for(int y=6;y<=12;y++)
            if(p.at(x,y,143)!=null && p.at(x,y,143).is(GOLD_BLOCK))gilt++;
        assertEquals(5,gilt);
        assertEquals(DYED_TERRACOTTA.red(),p.at(-31,6,143).getBlock());
        assertTrue(OrchardWalk.PLAN.at(-180,1,13).is(CAULDRON));
        assertTrue(OrchardWalk.PLAN.at(-180,4,14).is(CHISELED_COPPER.waxed().unaffected()));
    }

    @Test void freeStandingTablesLeaveTheInnAndExistingJobsAccessible(){
        for(var p:new CivicPlan[]{OrchardWalk.PLAN,RibbonSquare.PLAN}){
            for(var member:OathholdPopulation.sampleAllPlannedCitizens())
                if(member.ly()==1)clear(p,member.lx(),member.lz(),2);
            var bounds=p.bounds();
            for(int z=bounds[1];z<=bounds[3];z++)for(int x=bounds[0];x<=bounds[2];x++)for(int y=0;y<=16;y++){
                var b=p.at(x,y,z);
                if(b!=null)assertTrue(b.getFluidState().isEmpty(),"spill at "+x+","+y+","+z);
            }
        }
    }
}
