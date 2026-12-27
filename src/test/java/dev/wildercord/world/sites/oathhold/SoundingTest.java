package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.Sounding.*;
import static dev.wildercord.world.sites.oathhold.TideKeys.*;
import static dev.wildercord.world.sites.oathhold.WakeCourse.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class SoundingTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void everyOrderCanBeLearnedAndEachEndingPaysJustOnce(){
        var heard=new HashSet<String>();
        assertEquals(0,choose(0,true));
        assertEquals(STAGE,finish(STAGE));
        assertEquals(0,tap(0,1,1));
        for(int n=0;n<24;n++){
            assertTrue(heard.add(order(n)));
            for(boolean sea:new boolean[]{false,true}){
                int flags=choose(FLIGHT,sea);
                assertEquals(sea,(flags&SEA)!=0);
                assertEquals(flags,choose(flags,!sea));
                int first=hatch(n,0);
                int one=tap(flags,n,first);
                assertEquals(1,progress(one));
                assertEquals(one,tap(one,n,first));
                assertEquals(flags,tap(one,n,hatch(n,3)));
                for(int i=0;i<4;i++){
                    assertEquals(i,progress(flags));
                    assertEquals(0,flags&(CALLED|GIFT));
                    assertEquals(flags,tap(flags,n,-1));
                    flags=tap(flags,n,hatch(n,i));
                }
                assertEquals(4,progress(flags));
                assertTrue((flags&CALLED)!=0);
                assertEquals(flags,tap(flags,n,first));
                int paid=finish(flags);
                assertTrue((paid&GIFT)!=0);
                assertEquals(sea,(paid&DIVING)!=0);
                assertEquals(paid,finish(paid));
                assertEquals(paid^DIVING,finish(paid^DIVING));
            }
        }
    }

    @Test void naturalAccidentalAndFourPlayableInlays(){
        var lot=FairDay.ORGAN.plan();
        assertEquals(REST,keyAt(-13,10));
        assertEquals(REST,keyAt(0,13));
        assertEquals(REST,keyAt(0,7));
        var keys=new HashSet<Integer>();
        for(int x=-12;x<=12;x++){
            for(int z=8;z<=12;z++){
                int k=keyAt(x,z);
                keys.add(k);
                assertEquals(lot.at(x,0,z).is(POLISHED_BLACKSTONE),(k&1)!=0);
                assertTrue(pitch(k)>=.5 && pitch(k)<=2);
                if(z!=9)assertEquals(-1,inlay(x,z));
            }
        }
        assertEquals(22,keys.size());
        for(int i=0;i<4;i++)assertEquals(i,inlay(mark(i),9));
    }

    @Test void contactPointsMatchTheHalls(){
        assertTrue(FairDay.ORRERY.plan().at(0,11,0).is(LODESTONE));
        for(int s:new int[]{-9,9})for(int h:new int[]{28,29}){
            assertTrue(FairDay.STACKS.plan().at(0,h,s).is(CHISELED_BOOKSHELF));
        }
        assertTrue(FairDay.LILY.plan().at(0,17,-7).is(LODESTONE));
        assertTrue(FairDay.ORGAN.plan().at(0,3,0).is(LODESTONE));
    }

    @Test void bothRidersRemainInsideTheCheckedVolumeAtEveryHeading(){
        var p=new Vec3(1205,77,-313);
        var hull=space(p);
        for(int i=0;i<360;i++){
            var front=perch(p,i,true);
            var rear=perch(p,i,false);
            assertTrue(front.distanceTo(rear)>1);
            for(var foot:new Vec3[]{front,rear})for(double x:new double[]{-.3,.3})for(double z:new double[]{-.3,.3}){
                assertTrue(hull.contains(foot.add(x,0,z)));
                assertTrue(hull.contains(foot.add(x,1.84,z)));
            }
        }
        assertEquals(181,steer(175,-179),.001);
        assertEquals(-7.5,steer(0,-120),.001);
        assertEquals(Vec3.ZERO,step(13,12,false,true,99));
        assertEquals(Vec3.ZERO,step(13,12,true,false,MOOR));
        for(boolean sea:new boolean[]{true,false}){
            assertTrue(step(0,-90,sea,false,110).y>.48);
            assertTrue(step(0,0,sea,false,MOOR+1).z<.051);
            assertTrue(rest(sea)>span(sea));
        }
    }
}
