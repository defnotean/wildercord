package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

class FirstLightTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void crossingAndMainRoadStayOpen(){
        var plan=FirstLight.PLAN;
        for(int y=1;y<=2;y++){
            for(int x=-44;x<=44;x++)for(int z=675;z<=678;z++)assertNull(plan.at(x,y,z));
            for(int x=-3;x<=3;x++)for(int z=663;z<=698;z++)assertNull(plan.at(x,y,z));
        }
        assertTrue(plan.at(0,5,668).is(SEA_LANTERN));
        assertTrue(plan.at(0,0,689).is(OCHRE_FROGLIGHT));
        for(int s:new int[]{-1,1})for(int j=1;j<=6;j++)
            assertTrue(plan.at((22-j)*s,j,668).is(BRICK_STAIRS));
    }

    @Test void seatsAreUnoccupiedOnArrival(){
        var plan=FirstLight.PLAN;
        int guests=0,dancers=0;
        for(var p:SupperGuests.ALL){
            int x=p.lx(),y=p.ly(),z=p.lz();
            for(int j=0;j<2;j++){
                var state=plan.at(x,y+j,z);
                assertTrue(state==null || state.isAir(),p+" "+state);
            }
            var m=Maying.at(x,y,z);
            if(m==null)continue;
            assertEquals(m,Maying.read(m.code()));
            if(m.dancing())dancers++;
            else {
                guests++;
                assertTrue(plan.at(x+m.side(),y,z).is(SPRUCE_SLAB));
                assertTrue(plan.at(x+2*m.side(),y,z).is(WOOL.red()));
            }
        }
        assertEquals(8,guests);
        assertEquals(2,dancers);
        assertNull(Maying.read(Integer.MIN_VALUE));
        assertNull(Maying.read(0));
        assertEquals(13,SupperGuests.ALL.stream().filter(q->q.lz()<=674).count());
    }

    @Test void partnersNeverPassThroughOneAnother(){
        for(int i=0;i<Maying.REEL;i++){
            var a=Maying.step(1,i);
            var b=Maying.step(-1,i);
            var next=Maying.step(1,i+1);
            assertTrue(hypot(a.x()-b.x(),a.z()-b.z())>1.22);
            assertTrue(hypot(a.x(),a.z())<3.1);
            assertTrue(hypot(a.x()-next.x(),a.z()-next.z())<.182,"tick "+i);
        }
        assertEquals(0,Maying.time(Maying.REEL,0));
        assertEquals(Maying.step(1,0).x(),Maying.step(1,Maying.REEL).x(),.0001);
    }
}
