package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class GamesRoadTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void neverCoverTheCanalOrTheEastRoad(){
        for(var r:GamesRoad.values()){
            var p=ChampionsWay.plan(r);
            int[] size=p.bounds();
            assertArrayEquals(new int[]{-622,r.z(0)-(r.day()?11:10),-529,r.z(0)+(r.day()?10:11)},size);
            for(int u=-10;u<=11;u++)for(int v=r.first();v<=r.last();v++){
                int x=r.x(v),z=r.z(u);
                assertNotNull(p.at(x,0,z));
                assertEquals(r,GamesRoad.near(x,z));
                if(Math.abs(u)>2 && Math.abs(x+612)>2)continue;
                for(int k=1;k<=5;k++)assertNull(p.at(x,k,z),"lane at "+x+","+k+","+z);
            }
            assertTrue(p.at(r.x(0),18,r.z(0)).is(SEA_LANTERN));
            assertTrue(p.at(r.x(16),1,r.z(-7)).is(SEA_LANTERN));
            assertTrue(p.at(r.x(16),2,r.z(-3)).is(GOLD_BLOCK));
            for(int i=-6;i<=6;i++)for(int j=-2;j<=2;j++)for(int y=2;y<=4;y++)
                assertNull(p.at(r.x(16+i),y,r.z(-7+j)),"blocked stage at "+i+" "+j);
        }
    }
    @Test void aFootingForEveryWitness(){
        var planned=new HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        var cells=new HashSet<BlockPos>();
        int wrong=0;
        for(var person:GamesRoad.PEOPLE){
            assertTrue(planned.contains(person));
            int x=person.lx(),z=person.lz();
            var r=GamesRoad.near(x,z);
            assertNotNull(r);
            var p=ChampionsWay.plan(r);
            assertTrue(cells.add(new BlockPos(x,person.ly(),z)));
            assertNotNull(p.at(x,0,z));
            for(int y=person.ly();y<person.ly()+3;y++){
                if(p.at(x,y,z)==null || p.at(x,y,z).isAir())continue;
                System.out.println(person+" blocked at "+y+" by "+p.at(x,y,z));
                wrong++;
            }
        }
        assertEquals(0,wrong);
        assertEquals(62,cells.size());
        assertTrue(cells.size()<64);
    }

    @Test void allSchoolsSendOneVisitor(){
        var school=new HashSet<Integer>();
        var names=new HashSet<String>();
        for(int i=0;i<GamesRoad.PEOPLE.size();i++){
            var pupil=GamesGuest.find(i);
            if(pupil==null)continue;
            assertTrue(school.add(pupil.school()));
            assertTrue(names.add(pupil.name()));
            var signal=TrialPair.pack(i,0,0);
            assertEquals(i,TrialPair.officer(signal));
            assertEquals(0,TrialPair.start(signal));
        }
        assertEquals(16,names.size());
        assertEquals(16,school.size());
    }

    @Test void turnsAndBladesAreShared(){
        assertEquals(62,GamesVoice.voices());
        var tales=new HashSet<String>();
        int i=0;
        for(var address:GamesRoad.PEOPLE){
            int index=GamesRoad.position(address.lx(),address.ly(),address.lz(),address.archetype());
            assertEquals(i++,index);
            assertTrue(tales.add(GamesVoice.story(index)));
            assertEquals(GamesRoad.position(index)<2,GamesRoad.onStage(index));
            var r=GamesRoad.road(index);
            assertEquals(r,GamesRoad.near(address.lx(),address.lz()));
            if(!GamesRoad.onStage(index))continue;
            var schools=new HashSet<Integer>();
            var lessons=new HashSet<Integer>();
            var leaders=new HashSet<Integer>();
            int seat=GamesRoad.position(index);
            for(int k=0;k<12;k++){
                var pair=TrialPair.of(r,k);
                var pass=pair.pass();
                var sig=TrialPair.pack(index,k,3219652891L);
                assertEquals(index,TrialPair.officer(sig));
                assertEquals(k,TrialPair.round(sig));
                assertEquals(3219652891L,TrialPair.start(sig));
                schools.add(pair.school());
                lessons.add(pass.style());
                leaders.add(pass.leader());
                var mark=TrialPair.mark(TrialPair.floor(BlockPos.ZERO,r),seat);
                assertEquals(new BlockPos(address.lx(),2,address.lz()),mark);
                assertFalse(pair.call(-1));
                assertFalse(pair.call(1));
                int sparks=0;
                var last=net.minecraft.world.phys.Vec3.atBottomCenterOf(mark);
                for(int t=0;t<=pass.duration();t++){
                    var beat=pass.cue(t);
                    if(beat!=null && beat.cue()==dev.wildercord.aura.world.FencingPass.Cue.CROSS){
                        assertTrue(pair.call(t));
                        assertTrue(pair.call(t+8));
                        sparks++;
                    }
                    var step=pair.place(mark,seat,pass.sample(t));
                    assertTrue(last.distanceToSqr(step)<1.25);
                    assertTrue(Math.abs(step.z-mark.getZ()-.5)<2.18);
                    assertTrue(Math.abs(step.x-mark.getX()-.5)<2.4);
                    last=step;
                }
                assertTrue(sparks>=2);
                assertFalse(pair.call(pass.duration()));
                assertEquals(net.minecraft.world.phys.Vec3.atBottomCenterOf(mark),last);
            }
            assertEquals(2,schools.size());
            assertTrue(lessons.size()>=4);
            assertEquals(2,leaders.size());
        }
    }
}
