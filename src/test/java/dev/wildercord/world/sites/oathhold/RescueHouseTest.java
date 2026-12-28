package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.Lifeline.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class RescueHouseTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void acceptOnlyTheNearPierAndTheCorrectBeltsAtWaterLevel(){
        for(int i=0;i<3;i++)for(int j=0;j<660;j++){
            var hook=cork(i,j);
            var angler=new Vec3(921.5,2,station(i)+.5);
            assertEquals(i,inside(angler,hook,j));
            assertEquals(i,inside(angler,hook.add(2.85,0,0),j));
            assertEquals(i,inside(angler,new Vec3(912,-.12,station(i)+.5),j));
            assertEquals(-1,inside(angler,hook.add(2.87,0,0),j));
            assertEquals(-1,inside(angler.add(0,0,18),hook,j));
            assertEquals(-1,inside(angler.add(0,0,-18),hook,j));
            assertEquals(-1,inside(angler.add(0,2,0),hook,j));
            assertEquals(-1,inside(angler.add(-2,0,0),hook,j));
            assertEquals(-1,inside(angler,hook.add(0,1,0),j));
            assertEquals(-1,inside(angler,hook.add(0,-2,0),j));
            assertTrue(OathholdTerrain.isHarborBasinWater((int)hook.x,(int)hook.z));
            assertTrue(cork(i,j+1).distanceTo(hook)<.053);
        }
    }

    @Test void catchInAnyOrderWithOrWithoutTheLoan(){
        for(int loan : new int[]{0,8})for(int i=0;i<3;i++)for(int j=0;j<3;j++){
            if(i==j)continue;
            int k=3-i-j,a=caught(loan,i),b=caught(a,j);
            assertEquals(a,caught(a,i));
            assertEquals(b,caught(b,i));
            assertEquals(b,caught(b,-1));
            assertEquals(b,caught(b,3));
            assertFalse(qualified(b));
            assertEquals(k,next(b));
            int c=caught(b,k);
            assertTrue(qualified(c));
            assertEquals(loan|7,c);
            assertEquals(-1,next(c));
            assertEquals(c,caught(c,k));
        }
    }

    @Test void aSpellDeadlineCannotOverwriteTheLastSuccessfulRescue(){
        var save=new java.util.HashMap<String,Long>();
        save.put(RESCUE_TIME,734L);
        save.put("lifeline_rest",951L);
        assertEquals(1783,waitFor(751,save.get(RESCUE_TIME)));
        save.put(RESCUE_TIME,2600L);
        assertEquals(951L,save.get("lifeline_rest"));
    }

    @Test void countAirInSecondsAndRestInTicks(){
        assertEquals(0,waitFor(0,-1));
        assertEquals(1800,waitFor(500,500));
        assertEquals(0,waitFor(499,500));
        assertEquals(1,waitFor(2299,500));
        assertEquals(0,waitFor(2300,500));
        assertEquals(0,waitFor(6000000000L,0));
        assertEquals(25,seconds(false));
        assertEquals(45,seconds(true));
    }

    @Test void bothGablesAreClosedAroundALitEye(){
        var p=RescueHouse.PLAN;
        assertTrue(p.at(934,34,171).is(OCHRE_FROGLIGHT));
        for(int h=32;h<=38;h++){
            for(int j=-5;j<=5;j++){
                if(h-32>6-Math.abs(j))continue;
                for(int x:new int[]{934,944}){
                    var b=p.at(x,h,171+j);
                    assertTrue(b!=null && !b.isAir(),"gable "+x+" "+h+" "+j);
                }
            }
        }
    }

    @Test void gearPostWatchAndOpenLaunches(){
        var p=RescueHouse.PLAN;
        assertEquals(new BlockPos(924,2,165),BOX);
        assertTrue(p.at(924,2,165).is(GLAZED_TERRACOTTA.orange()));
        assertTrue(p.at(924,1,165).is(GOLD_BLOCK));
        assertTrue(p.at(925,1,165).is(SEA_LANTERN));
        assertTrue(p.at(928,20,171).is(SEA_LANTERN));
        for(int i=0;i<3;i++){
            int z=station(i);
            assertTrue(p.at(921,1,z).is(GOLD_BLOCK));
            assertTrue(p.at(920,0,z).is(SEA_LANTERN));
            for(int j=z-3;j<=z+3;j++)for(int x=910;x<=922;x++){
                for(int y=x>=920?2:0;y<=5;y++){
                    var b=p.at(x,y,j);
                    if(b!=null && !b.isAir())fail("cast blocked "+new BlockPos(x,y,j)+" by "+b);
                }
            }
        }
    }
}
