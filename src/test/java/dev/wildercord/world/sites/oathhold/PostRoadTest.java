package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostRoadTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void allTablesHaveAThroughRoad(){
        assertEquals(144,PostRoad.ALL.size());
        var positions=new HashSet<BlockPos>();
        for(var a:PostRoad.ALL){
            var p=a.plan();
            for(int x=-3;x<=3;x++)for(int z=-12;z<12;z++){
                var world=a.local(x,0,z);
                assertTrue(positions.add(world),"overlap "+world);
                var local=world.subtract(a.local(0,0,0));
                var stone=p.at(local.getX(),0,local.getZ());
                assertNotNull(stone);
                if(x==2 && z==0)assertTrue(stone.is(Blocks.GOLD_BLOCK));
                if(Math.abs(x)<3)for(int i=1;i<4;i++)
                    assertNull(p.at(local.getX(),i,local.getZ()),"cart");
            }
        }
    }
    @Test void lettersFindARealClerk(){
        var names=new HashSet<String>();
        var first=new HashSet<String>();
        var words=new HashSet<String>();
        var jobs=new HashSet<PostFolk.Job>();
        for(var f:RiverHand.ALL)names.add(f.name());
        for(var f:LoftFolk.ALL)names.add(f.name());
        for(var f:Gardener.ALL)names.add(f.name());
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(288,PostFolk.ALL.size());
        for(var p:PostFolk.ALL){
            assertTrue(names.add(p.name()),p.name());
            assertTrue(first.add(p.name().split(" ")[0]),p.name());
            var story=PostOffice.story(p.id());
            assertTrue(words.add(story),p.name());
            assertEquals(story,CourierVoice.letter(p,0,0,0).words().getString());
            var at=p.post();
            assertSame(p,PostFolk.at(at.lx(),1,at.lz(),at.archetype()));
            assertSame(p,PostFolk.read(p.id(),at.archetype()));
            assertSame(p,p.partner().partner());
            assertEquals(1,all.stream().filter(q->q.lx()==at.lx() && q.ly()==1 && q.lz()==at.lz()).count());
            int k=p.road().road();
            var firstRun=CourierVoice.take(0,p);
            var target=CourierVoice.to(firstRun);
            assertEquals(k,target.road().road());
            assertTrue(Math.abs(target.road().station()-p.road().station())>=3);
            assertEquals(firstRun,CourierVoice.take(firstRun,p.partner()));
            assertEquals(firstRun,CourierVoice.give(firstRun,p.partner(),false));
            assertEquals(3,CourierVoice.letter(target,2,firstRun,0).menu().size());
            var a=CourierVoice.give(firstRun,target,true);
            var b=CourierVoice.give(firstRun,target,false);
            assertNotEquals(CourierVoice.letter(p,2,a,0).words(),CourierVoice.letter(p,2,b,0).words());
            assertEquals(b,CourierVoice.give(b,target,true));
            assertEquals(b,CourierVoice.take(b,p));
            assertTrue(CourierVoice.done(a,k));
            assertFalse(CourierVoice.alternate(b,k));
            assertTrue(CourierVoice.alternate(a,k));
            assertNull(CourierVoice.to(b));
            assertEquals(1,CourierVoice.count(a));
            jobs.add(p.job());
        }
        assertEquals(PostFolk.Job.values().length,jobs.size());
    }
    @Test void bothWorkersReachThePressTogether(){
        for(var a:PostFolk.ALL){
            var before=a.step(-1);
            int meeting=0;
            for(int j=0;j<a.period();j++){
                var q=a.step(j);
                assertTrue(Math.hypot(q.dx()-before.dx(),q.dz()-before.dz())<.141);
                assertTrue(Math.hypot(q.dx(),q.dz())<a.post().tether()-.472);
                if(a.sorting(j)>.98){
                    assertTrue(Math.hypot(q.dx()+a.post().lx()-a.road().x0(),
                        q.dz()+a.post().lz()-a.road().z0())<1.94);
                    assertTrue(a.partner().sorting(j)>.98);
                    meeting++;
                }
                before=q;
            }
            assertTrue(meeting>=76,"sync "+meeting);
        }
    }
}
