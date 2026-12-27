package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class AcropolisTest {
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

    private static int count(CivicPlan p,Block what){
        int n=0;
        int[] r=p.bounds();
        for(int z=r[1];z<=r[3];z++)for(int x=r[0];x<=r[2];x++){
            for(int h=0;h<=116;h++){
                var v=p.at(x,h,z);
                if(v!=null && v.is(what))n++;
            }
        }
        return n;
    }

    @Test void neighboursStandBesideThePlantsAndTheSmithsBench(){
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        for(int s:new int[]{-1,1}){
            int x=35*s;
            assertEquals(1,posts.stream().filter(p->p.lx()==x && p.ly()==17 && p.lz()==-57).count());
            clear(SovereignSteps.plan(),x,16,-57);
        }
        assertEquals(1,posts.stream().filter(p->p.lx()==-119 && p.ly()==17 && p.lz()==-125).count());
        clear(OrderKeep.PLAN,13,0,17);
    }

    @Test void ordersHaveBunksAnOpenTiltAndTwoWaysOut(){
        var p=OrderKeep.PLAN;
        assertArrayEquals(new int[]{-41,-47,78,77},p.bounds());
        for(int x=-28;x<=12;x+=8)for(int y:new int[]{0,9})for(int z=-31;z<=-29;z++){
            assertTrue(p.at(x,y,z).is(SPRUCE_PLANKS));
            clear(p,x,y,z);
        }
        for(int dx=-3;dx<=3;dx++)for(int z=15;z<90;z++)clear(p,dx,0,z);
        for(int x=33;x<=78;x++)clear(p,x,0,14);
        for(int x:new int[]{47,70})for(int s:new int[]{-3,-2,2,3})
            for(int z=-11;z<=9;z++)clear(p,x+s,0,z);
        for(int[] guard:new int[][]{{54,32},{62,40},{48,50},{66,56}}){
            assertNotNull(p.at(guard[0],0,guard[1]));
            clear(p,guard[0],0,guard[1]);
        }
        assertEquals(8,count(p,TARGET));
        for(int t=0;t<9;t++)for(int x=21;x<=25;x++)for(int s:new int[]{-1,1}){
            assertTrue(p.at(x*s,t+1,9-t).is(SPRUCE_STAIRS));
            clear(p,x*s,t+1,9-t);
        }
    }

    @Test void galleriesHaveHeadroomAtBothTurns(){
        var p=ArcanumCourt.PLAN;
        // Meet the last row of the star garden without paving over its paths.
        assertArrayEquals(new int[]{-31,-33,31,70},p.bounds());
        for(int dx=-1;dx<=1;dx++)for(int z=-33;z<=-4;z++)clear(p,dx,0,z);
        for(int x=-31;x<=31;x++)assertNull(p.at(x,0,-34));
        for(int dx=-1;dx<=1;dx++)for(int z=4;z<=71;z++)clear(p,dx,0,z);
        for(int s:new int[]{-1,1}){
            for(int t=0;t<10;t++)for(int dx=0;dx<3;dx++){
                int lower=s*(17+dx),upper=s*(21+dx);
                assertTrue(p.at(lower,t+1,5-t).is(QUARTZ_STAIRS));
                assertTrue(p.at(upper,t+11,t-5).is(QUARTZ_STAIRS));
                clear(p,lower,t+1,5-t);
                clear(p,upper,t+11,t-5);
            }
            for(int x=17;x<=23;x++){
                assertTrue(p.at(s*x,10,-6).is(DARK_OAK_PLANKS));
                clear(p,s*x,10,-6);
                clear(p,s*x,20,6);
            }
            clear(p,s*18,20,9);
            clear(p,s*8,0,0);
        }
        assertTrue(p.at(0,3,0).is(ENCHANTING_TABLE));
        assertTrue(count(p,BOOKSHELF)>1350);
    }

    @Test void twoChoirsAndFourBellsBelowTheHeightLimit(){
        var p=HighCovenant.PLAN;
        assertArrayEquals(new int[]{-28,-57,28,58},p.bounds());
        assertTrue(p.at(-9,1,-2).is(DARK_OAK_STAIRS));
        assertEquals(16*16,count(p,DARK_OAK_STAIRS));
        assertEquals(4,count(p,BELL));
        assertTrue(p.at(0,99,0).is(GOLD_BLOCK));
        assertTrue(p.at(0,CivicPlan.HIGH-OathholdOrigin.ACROPOLIS_Y,0).is(OCHRE_FROGLIGHT));
        for(int z=-36;z<=87;z++)for(int x=-2;x<=2;x++)clear(p,x,0,z);
        clear(p,-5,1,-38);
        clear(p,4,2,-41);
        for(int[] pos:new int[][]{{-4,-35},{4,26},{-2,16}})clear(p,pos[0],0,pos[1]);
    }
}
