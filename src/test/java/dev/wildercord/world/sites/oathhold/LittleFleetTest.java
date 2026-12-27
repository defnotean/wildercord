package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.ClockworkHouse.*;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LittleFleetTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void theGoldenKeyAndLightsBothFitTheirPlace(){
        var keys=new HashSet<String>();
        for(int i=0;i<6;i++){
            var plan=LanternStages.plan(i);
            assertTrue(plan.at(-side(i),1,0).is(GOLD_BLOCK));
            assertTrue(plan.at(0,5,0).is(SEA_LANTERN));
            assertTrue(keys.add(x(i)+"/"+y(i)+"/"+z(i)));
            for(int h=2;h<=4;h++)for(int u=-1;u<=1;u++)for(int depth:new int[]{0,-side(i)}){
                var st=plan.at(depth,h,u);
                assertTrue(st==null || st.isAir(),"stage blocked "+i);
            }
            assertTrue(Math.abs(x(i)-WALK)==6);
            assertEquals(side(i),CrewSeat.get(29+i).side());
            for(int k=-3;k<=3;k++)assertTrue(Math.abs(z(i)+k+73)>2);
        }
    }
    @Test void aDifferentLastActForEverySailor(){
        var lines=new HashSet<String>();
        for(int i=0;i<6;i++){
            var seat=CrewSeat.get(i+29);
            var tale=StageStory.tale(i);
            assertEquals(CrewSeat.Job.PUPPETEER,seat.job());
            assertEquals(0,ending(1<<i,i));
            assertEquals(-3,LittleFleet.launch(-3,1<<i,i));
            assertEquals(3,CrewVoice.menu(seat,0,0,false,false).menu().getFirst().next());
            assertTrue(lines.add(tale.open()));
            for(boolean side:new boolean[]{false,true}){
                int ink=give(1<<i,i,side);
                assertEquals(side?2:1,ending(ink,i));
                var post=CrewVoice.menu(seat,ink,0,true,false);
                assertEquals(12,post.menu().getFirst().next());
                assertEquals(tale.line(ending(ink,i)),post.words().getString());
                assertTrue(lines.add(post.words().getString()));
                assertEquals(i+1,LittleFleet.launch(-1,ink,i));
                assertEquals(-1,LittleFleet.launch(-1,ink,(i+1)%6));
            }
        }
        assertEquals(18,lines.size());
    }
    @Test void allSixBoatsShareOneDawn(){
        for(int n:new int[]{1,2,3,4,5,6})for(int i=0;i<=63;i++){
            int meal=i|(i<<6);
            assertEquals(i==63,LittleFleet.ready(n,meal,32,14,15));
            assertFalse(LittleFleet.ready(n,meal,33,14,15));
            assertFalse(LittleFleet.ready(n,meal,0,15,15));
            assertFalse(LittleFleet.ready(n,meal,0,15,14));
            assertFalse(LittleFleet.ready(-n,meal,0,14,15));
        }
    }
}
