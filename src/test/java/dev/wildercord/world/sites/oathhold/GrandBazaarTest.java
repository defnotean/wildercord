package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class GrandBazaarTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan p,int x,int y,int z){
        for(int v=1;v<=3;v++){
            var b=p.at(x,y+v,z);
            assertTrue(b==null || b.isAir(),"closed at "+x+","+(y+v)+","+z+" by "+b);
        }
    }

    @Test void bothCartLanesAndTheFiveLids(){
        var p=HallOfWeights.PLAN;
        for(int x=-32;x<=32;x++)for(int z:new int[]{-8,8})clear(p,x,0,z);
        for(int x=-24;x<=24;x+=12){
            assertTrue(p.at(x+1,1,0).is(DARK_OAK_PLANKS));
            clear(p,x+1,1,0);
            clear(p,x+1,0,1);
        }
        clear(p,-12,0,4);
        assertArrayEquals(new int[]{-34,-23,34,23},p.bounds());
    }

    @Test void stallsLineBothSidesOfTheWalk(){
        var p=GrandBazaar.PLAN;
        for(int x=-122;x<=-38;x++)clear(p,x,0,114);
        assertTrue(p.at(-84,39,114).is(OCHRE_FROGLIGHT));
        clear(p,-84,0,111);
        for(int x:new int[]{-106,-88,-70,-54})for(int s:new int[]{-1,1}){
            assertTrue(p.at(x,15,114+s*14).is(OCHRE_FROGLIGHT));
            assertNotNull(p.at(x,1,114+s*12));
            clear(p,x,0,114+s*10);
        }
        assertTrue(p.at(-69,1,102).is(BREWING_STAND));
        assertTrue(p.at(-55,1,102).is(PACKED_ICE));
        assertTrue(p.at(-107,1,126).is(CARTOGRAPHY_TABLE));
        assertTrue(p.at(-55,1,126).is(LOOM));
    }

    @Test void theEightKeepersAndTheirCustomersHaveHeadroom(){
        int n=0,shop=0,wing=0;
        var fringe=new java.util.HashSet<ButtonFolk.Job>();
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x< -122||x> -36||z<44||z>152)continue;
            if(z==100||z==128){
                assertEquals(z==100?0F:180F,who.yaw());
                shop++;
            }
            if(z<=89)clear(HallOfWeights.PLAN,x+84,0,z-66);
            else clear(GrandBazaar.PLAN,x,0,z);
            clear(WingYard.PLAN,x,0,z);
            var visitor=ButtonFolk.at(x,who.ly(),z,who.archetype());
            if(visitor!=null){
                assertEquals(148,z);
                assertTrue(fringe.add(visitor.job()));
            }else if(WingMaker.at(x,who.ly(),z,who.archetype())==null)n++;
            else wing++;
        }
        assertEquals(8,shop);
        assertEquals(16,n);
        assertEquals(24,wing);
        assertEquals(java.util.Set.of(ButtonFolk.Job.SASH,ButtonFolk.Job.HARVEST),fringe);
    }
}
