package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FourOrdersTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    @Test void scoringAndPerfectCard(){
        assertEquals(15,EightEnds.points(.011,-.029));
        assertEquals(1,EightEnds.points(.5,0));
        assertEquals(9,EightEnds.points(-.19,.217));
        assertEquals(-1,EightEnds.station(-85,17,-165));
        assertEquals(-1,EightEnds.station(-85,17,-160));
        assertEquals(-1,EightEnds.station(-81,17,-164));
        int card=0;
        for(int i=0;i<8;i++){
            assertFalse(EightEnds.earned(card));
            card=EightEnds.improve(card,i,10);
            assertEquals(i+1,EightEnds.touched(card));
            assertEquals((i+1)*10,EightEnds.total(card));
            assertEquals(card,EightEnds.improve(card,i,9));
        }
        assertTrue(EightEnds.earned(card));
        for(int i=7;i>=0;i--){
            card=EightEnds.improve(card,i,15);
            assertEquals(15,EightEnds.best(card,i));
            assertTrue(EightEnds.earned(card));
        }
        assertEquals(-1,card);
        assertEquals(120,EightEnds.total(card));
        assertEquals(card,EightEnds.improve(card,0,16));
    }

    private static net.minecraft.world.level.block.state.BlockState at(int x,int y,int z){
        var state=Lists.plan().at(x,y,z);
        return state!=null?state:OrderKeep.PLAN.at(x+132,y,z+142);
    }
    private static void clear(int x,int y,int z,int height){
        for(int h=1;h<=height;h++){
            var b=at(x,y+h,z);
            assertTrue(b==null || b.isAir(),x+" "+(y+h)+" "+z+" "+b);
        }
    }
    @Test void eightEndsAndFourTerraces(){
        var a=Lists.plan().bounds();
        assertArrayEquals(new int[]{-90,-189,-47,-61},a);
        for(int i=0;i<4;i++){
            int x=EightEnds.laneX(i);
            assertEquals(i,EightEnds.station(x,17,-164));
            assertTrue(at(x,0,-164).is(GOLD_BLOCK));
            assertTrue(at(x+2,0,-158).is(GILDED_BLACKSTONE));
            assertTrue(at(x+2,1,-158).is(FLETCHING_TABLE));
            for(int s:new int[]{-1,1}){
                assertTrue(at(x+s,2,-184).is(TARGET));
                for(int z=-183;z<=-164;z++)clear(x+s,0,z,4);
            }
        }
        for(int x=-84;x<=-64;x++)for(int z=-115;z<=-85;z++)clear(x,0,z,5);
        for(int x=-94;x<=-54;x++)clear(x,0,-128,3);
        for(int x:new int[]{-85,-62})for(int u:new int[]{-3,-2,2,3})
            for(int z=-153;z<=-133;z++)clear(x+u,0,z,4);
        var posts=OrderSeat.ALL;
        assertEquals(58,posts.size());
        assertTrue(OathholdPopulation.sampleAllPlannedCitizens().containsAll(posts));
        int audience=0;
        for(var job:posts){
            clear(job.lx(),job.ly()-17,job.lz(),2);
            var seat=OrderSeat.at(job.lx(),job.ly(),job.lz());
            if(seat!=null){
                assertEquals(seat,OrderSeat.read(seat.save()));
                audience++;
            }
        }
        assertEquals(24,audience);
    }
}
