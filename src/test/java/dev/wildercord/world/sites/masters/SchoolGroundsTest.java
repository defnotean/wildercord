package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.MastersRules;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SchoolGroundsTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void approachesAndTheFullCircuitStayInsideTheReferenceLimit(){
        assertTrue(SchoolPlan.CAMPUS.across()<128);
        assertTrue(96+SchoolPlan.CAMPUS.inward()<128);
        assertEquals(165,SchoolPlan.OLD_CAMPUS.width());
        assertEquals(231,SchoolPlan.CAMPUS.width());
    }

    @Test void allHousesHaveWaterAndFood(){
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            String school=MastersRules.schoolId(i);
            var district=SchoolPlan.campus(school);
            for(int sign:new int[]{-1,1})for(int d=73;d<=84;d++)
                path(district,sign*d,0);
            path(district,96,-2);
            path(district,92,-5);
            path(district,29,-24);
            path(district,-95,0);
            for(int x=92;x<=94;x++){
                var row=district.column(x,-6);
                assertTrue(row.at(0).is(Blocks.FARMLAND));
                assertTrue(row.at(1).is(Blocks.WHEAT),x+" "+row.at(1));
                assertTrue(((CropBlock)Blocks.WHEAT).isMaxAge(row.at(1)));
            }
            assertTrue(district.column(29,-26).at(-1).is(Blocks.WATER));
            assertTrue(district.column(29,-26).at(0).is(Blocks.WATER));
            assertTrue(district.column(96,-3).at(0).is(Blocks.WATER));
        }
    }
    private static void path(SchoolPlan plan,int x,int z){
        var c=plan.column(x,z);
        assertTrue(c.at(0)!=null && !c.at(0).isAir(),x+" "+z);
        for(int i=1;i<=2;i++)assertTrue(c.at(i)==null || c.at(i).isAir(),x+" "+z+" "+c.at(i));
    }
}
