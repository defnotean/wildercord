package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class NeedleGatesTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static void clear(int x,int z,int n){
        for(int i=1;i<=n;i++){
            var b=NeedleGates.PLAN.at(x,i,z);
            assertTrue(b==null || b.isAir(),x+","+i+","+z+" "+b);
        }
    }

    @Test void theLoomAndFirstCampLeaveTheWallWalkOpen(){
        var p=NeedleGates.PLAN;
        for(int x=206;x<=210;x++)for(int z=-32;z<=-5;z++)clear(x,z,3);
        for(int x=-210;x<=-208;x++)for(int z=-32;z<=-5;z++)clear(x,z,3);
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            assertNotNull(p.at(x+199,0,z-14));
            if(x==0 && z==0)assertTrue(p.at(199,1,-14).is(CAMPFIRE));
            else clear(x+199,z-14,3);
        }
    }

    @Test void leaveFiveLanesForCarriagesAndAnOpenTurnIntoTheGateRoad(){
        var plan=NeedleGates.PLAN;
        for(int s:new int[]{-1,1}){
            for(int x=185;x<=218;x++)for(int z=-39;z<=-35;z++){
                assertNotNull(plan.at(x*s,0,z));
                clear(x*s,z,3);
            }
            for(int x=206;x<=210;x++)for(int z=-51;z<=-27;z++)clear(x*s,z,5);
            for(int i=-4;i<=4;i++)for(int z=-45;z<=-42;z++)clear(194*s+i,z,3);
            for(int x=213;x<=215;x++)for(int z=-45;z<=-43;z++)clear(x*s,z,3);
            for(int wheel:new int[]{-2,2}){
                clear(s*214+wheel,-43,3);
                clear(s*214+wheel,-45,3);
            }
            clear(201*s,-40,4);
            assertTrue(plan.at(201*s,0,-40).is(GOLD_BLOCK));
            assertTrue(plan.at(203*s,6,-38).is(OCHRE_FROGLIGHT));
        }
        assertTrue(plan.at(-194,20,-44).is(RoyalMasonry.COPPER_ROSE));
        assertTrue(plan.at(194,20,-43).is(WOOL.red()));
        assertTrue(plan.at(194,23,-43).is(RoyalMasonry.WHITE));
    }
}
