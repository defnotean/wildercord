package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;

class SwanLineTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theTicketAndTheCarAgree(){
        for(int i=0;i<12;i++){
            var p=SwanArcade.PLAN;
            var pad=landing(BlockPos.ZERO,i);
            assertTrue(p.at(pad.getX(),Y,pad.getZ()).is(SEA_LANTERN));
            for(int k=0;k<3;k++)assertNull(p.at(pad.getX(),Y+1+k,pad.getZ()));
            for(boolean far:new boolean[]{true,false}){
                var at=counter(BlockPos.ZERO,i,far);
                assertEquals(i,locate(at.getX(),at.getY(),at.getZ()));
                assertTrue(p.at(at.getX(),at.getY(),at.getZ()).is(far?GOLD_BLOCK:LAPIS_BLOCK));
                int end=(i+legs(i,far))%12;
                if(far)assertEquals(5,end%6);
            }
            assertTrue(car(i*PACE,i)>=0);
            assertEquals(-1,car(i*PACE-1,i));
            assertEquals(1,in(i*PACE-1,i));
            assertEquals(0,car(i*PACE+HOLD-1,i));
            assertEquals(-1,car(i*PACE+HOLD,i));
            for(int t=0;t<DAY;t++){
                int cabin=car(t,i);
                if(cabin!=-1){
                    var at=sample(t,0,cabin);
                    assertEquals(i,at.from());
                    assertEquals(track(i),at.x(),1e-6);
                    assertEquals(stop(i).z,at.z(),1e-6);
                    assertEquals(0,in(t,i));
                }else assertTrue(in(t,i)>0 && car(t+in(t,i),i)>=0);
            }
        }
    }

    @Test void bothRailsLeavePassengersAndPedestriansClear(){
        var p=SwanArcade.PLAN;
        for(int z=-224;z<=224;z++)for(int x=X-3;x<=X+3;x++)for(int y=1;y<=8;y++)
            assertNull(p.at(x,y,z),"footway "+x+" "+y+" "+z);
        for(int s:new int[]{1,-1})for(int z=-4;z<=4;z++)for(int x=480;x<=534;x++)for(int y=2;y<9;y++)
            assertNull(p.at(x,y,120*s+z),"passage "+x+" "+y+" "+(120*s+z));
        for(int k=0;k<4;k++){
            var last=sample(0,0,0).seat(BlockPos.ZERO,k);
            for(int t=0;t<=DAY;t++){
                var a=sample(t,0,0);
                var seat=a.seat(BlockPos.ZERO,k);
                assertTrue(seat.distanceTo(last)<1.11);
                last=seat;
                for(int side:new int[]{-1,1}){
                    var foot=BlockPos.containing(seat.add(.37*side,0,.37*side));
                    for(int y=-1;y<4;y++)assertNull(p.at(foot.getX(),foot.getY()+y,foot.getZ()),"car "+t+" "+foot);
                }
            }
        }
    }

    @Test void independentPostsAlongTheLine(){
        var p=SwanArcade.PLAN;
        var seen=new java.util.HashSet<Integer>();
        for(var a:SwanFolk.POSTS){
            int x=a.lx(),y=a.ly(),z=a.lz();
            var who=SwanFolk.at(x,y,z,a.archetype());
            assertNotNull(who);
            assertTrue(seen.add(who.key()));
            assertEquals(who,SwanFolk.read(who.key(),a.archetype()));
            for(int n=0;n<=2;n++)assertNull(p.at(x,y+n,z),a+" + "+n);
        }
        assertEquals(80,seen.size());
        // The boulevard is drawn over the street after the Swan Line.
        var curb=Boulevards.plan(GateRoad.EAST);
        for(var a:SwanFolk.POSTS){
            if(Math.abs(a.lz())>46)continue;
            for(int y=a.ly();y<a.ly()+2;y++){
                var b=curb.at(a.lx(),y,a.lz());
                assertTrue(b==null || b.isAir(),"hidden behind curb "+a);
            }
        }
    }

    @Test void theMissingLengthNeedsTwoWitnessesAndAPairOfAdjacentStamps(){
        var hett=SwanFolk.at(482,1,-66,OathholdCitizenRules.Archetype.JEWELER_BANKER);
        var willow=SwanFolk.at(518,2,-89,OathholdCitizenRules.Archetype.CARPENTER_MASON);
        var pell=SwanFolk.at(855,9,-150,OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE);
        assertNotNull(willow);
        assertNotNull(pell);
        assertTrue(hett.hett());
        assertEquals(0,CrossingBook.visit(0,pell,3));
        assertEquals(0,CrossingBook.visit(0,hett,6));
        int start=CrossingBook.visit(0,willow,3);
        assertEquals(0,CrossingBook.punch(start,1,2)&CrossingBook.MEASURED);
        int lesson=CrossingBook.visit(start,pell,3);
        assertEquals(lesson,CrossingBook.visit(lesson,hett,5));
        for(int j=0;j<12;j++){
            int page=CrossingBook.punch(lesson,j,next(j));
            assertEquals(j==1 || j==9,(page&CrossingBook.MEASURED)!=0);
            int through=CrossingBook.punch(lesson,j,(j+legs(j,true))%12);
            assertEquals(0,through&CrossingBook.MEASURED);
        }
        int filled=lesson;
        for(int i=0;i<5;i++)filled=CrossingBook.punch(filled,i,i+1);
        assertEquals(63,filled&63);
        int lead=filled|CrossingBook.LEAD;
        for(int j=5;j<=6;j++){
            int end=CrossingBook.visit(lead,hett,j);
            assertEquals(j==5?CrossingBook.NAMED:CrossingBook.PRIVATE,end&CrossingBook.ANSWER);
            assertEquals(end,CrossingBook.visit(end,hett,11-j));
        }
        for(int i=0;i<4;i++){
            assertEquals(-1,CrossingBook.step(1<<i,i,false));
            assertEquals((i+1)%4,CrossingBook.step(15,i,false));
            assertEquals((i+3)%4,CrossingBook.step(15,i,true));
        }
        var stories=new java.util.HashSet<String>();
        for(var person:SwanFolk.POSTS){
            var f=SwanFolk.at(person.lx(),person.ly(),person.lz(),person.archetype());
            assertTrue(stories.add(SwanVoice.tale(f).answer()));
        }
        assertEquals(80,stories.size());
        assertTrue(stories.add(SwanVoice.tale(willow).answer()));
        assertTrue(stories.add(SwanVoice.tale(pell).answer()));
    }

    @Test void checkPopulationInActualChunkClips(){
        var expected=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        assertEquals(OathholdPopulation.countPlannedCitizens(),expected.size());
        assertTrue(expected.containsAll(SwanFolk.POSTS));
        for(int offset:new int[]{0,1,8,15}){
            var clips=new java.util.HashSet<OathholdPopulation.PlannedSpawn>();
            for(int x=-1040+offset;x<1024;x+=16)for(int z=-1040+offset;z<1024;z+=16)
                OathholdPopulation.emitCityCitizens(x,x+15,z,z+15,clips::add);
            var missed=new java.util.HashSet<>(expected);
            missed.removeAll(clips);
            assertTrue(missed.isEmpty(),"Unplaced posts at offset "+offset+" "+missed);
            assertEquals(expected.size(),clips.size());
        }
    }

    @Test void aCarNeverLosesItsGuidewayOverCarvedMetal(){
        var p=SwanArcade.PLAN;
        var motif=dev.wildercord.world.ArchitecturalDetail.Motif.VAULT;
        int relieved=0;
        for(int k=0;k<DAY;k++){
            var frame=sample(k,.522F,2);
            int x=track(frame.from())+1,z=Math.clamp((int)Math.round(frame.z()),-END,END);
            var raw=p.at(x,GUIDEWAY,z);
            var block=dev.wildercord.world.ArchitecturalDetail.inlay(motif,raw,x,GUIDEWAY,z);
            if(raw!=block)relieved++;
            assertTrue(rail(block),frame.toString());
        }
        assertTrue(relieved>0);
        for(int v:CARTS){
            int u=X+9*cartSide(v);
            assertTrue(truck(dev.wildercord.world.ArchitecturalDetail.inlay(motif,p.at(u,1,v),u,1,v)));
        }
        assertFalse(rail(AIR.defaultBlockState()));
        assertFalse(truck(STONE.defaultBlockState()));
    }
}
