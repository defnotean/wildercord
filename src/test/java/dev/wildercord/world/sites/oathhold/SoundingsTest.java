package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LostSoundings.*;
import static dev.wildercord.world.sites.oathhold.SoundingBook.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class SoundingsTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void completeEitherShoreInEitherDirection(){
        for(int first:new int[]{-1,1})for(boolean outer:new boolean[]{false,true}){
            int n=0;
            for(int s:new int[]{first,-first}){
                int initial=n;
                var at=key(s,outer);
                assertEquals(s,bank(at));
                assertEquals(0,bank(at.above()));
                var f=nearest(n,s,at);
                assertNotNull(f);
                assertEquals(outer?91:43,abs(f.z()));
                assertEquals(n,recover(n,f));
                n=ashore(n,s);
                for(int j=0;j<3;j++){
                    assertNotNull(f);
                    int before=n;
                    n=recover(n,f);
                    assertEquals(j+1,count(n,s));
                    assertEquals(before|f.mask(),n);
                    assertEquals(n,recover(n,f));
                    assertFalse(settled(n,s));
                    if(j<2)assertEquals(n,ashore(n,s));
                    assertEquals(initial&group(-s),n&group(-s));
                    at=f.at();
                    f=nearest(n,s,at);
                }
                assertNull(f);
                assertEquals(key(s,!outer),pier(s,at));
                assertFalse(free(n));
                n=ashore(n,s);
                assertTrue(settled(n,s));
                assertEquals(n,ashore(n,s));
                assertEquals(s!=first,free(n));
            }
            assertEquals(1023,n);
        }
    }

    @Test void everySubsetHasAnUnambiguousNextFind(){
        for(int bits=0;bits<64;bits++)for(int s:new int[]{-1,1}){
            int n=bits|shore(s);
            assertEquals(count(n,s)==3,settled(ashore(n,s),s));
            for(var f:FINDS){
                if(f.side()!=s)assertEquals(n,recover(n,f));
                var next=nearest(n,s,f.at());
                if(count(n,s)==3)assertNull(next);
                else{
                    assertEquals(s,next.side());
                    assertEquals(0,n&next.mask());
                    for(var other:FINDS)if(other.side()==s && (n&other.mask())==0)
                        assertTrue(f.at().distSqr(other.at())>=f.at().distSqr(next.at()));
                }
            }
        }
    }

    @Test void realFittingsAndClearWater(){
        var p=TideLanding.PLAN;
        assertTrue(p.at(939,11,-84).is(SEA_LANTERN));
        assertTrue(p.at(938,24,84).is(SEA_LANTERN));
        for(int s:new int[]{-1,1}){
            for(boolean outer:new boolean[]{true,false}){
                var a=key(s,outer);
                assertTrue(p.at(a.getX(),2,a.getZ()).is(control(s)));
                assertTrue(p.at(a.getX(),1,a.getZ()).is(GOLD_BLOCK));
                assertTrue(p.at(a.getX()-2,0,a.getZ()).is(SEA_LANTERN));
                for(int i:new int[]{-1,1})for(int k=2;k<=5;k++){
                    int z=a.getZ()+k*i;
                    assertTrue(p.at(919,0,z).getBlock() instanceof StairBlock);
                    assertTrue(p.at(920,1,z).getBlock() instanceof StairBlock);
                }
            }
            int glow=0;
            for(int x=864;x<918;x++)for(int z=20;z<109;z++){
                for(int h=-3;h<=1;h++)assertNull(p.at(x,h,z*s));
                if(p.at(x,-8,z*s)!=null && p.at(x,-8,z*s).is(SEA_LANTERN))glow++;
            }
            assertTrue(glow>=16);
            for(int z=12;z<174;z++){
                int mid=(int)HarborFerry.channel(z);
                for(int x=mid-3;x<=mid+3;x++)for(int h=-3;h<=6;h++)assertNull(p.at(x,h,z*s));
            }
            for(int x=942;x<971;x++)for(int z=109;z<=131;z++)for(int h=-2;h<=3;h++)
                assertNull(p.at(x,h,z*s));
        }
        for(var f:FINDS){
            assertTrue(p.at(f.x(),-6,f.z()).is(PEARLESCENT_FROGLIGHT));
            assertTrue(p.at(f.x(),-7,f.z()).is(GOLD_BLOCK));
            assertNull(p.at(f.x(),-5,f.z()));
        }
        for(int x=556;x<=948;x++)for(int z=10;z<=209;z++){
            boolean ok=OathholdTerrain.fairwayLamp(x,z);
            assertEquals(ok,OathholdTerrain.fairwayLamp(x,-z));
            if(ok)assertTrue(OathholdTerrain.isHarborBasinWater(x,z));
        }
    }

    @Test void namedHandsWorkBothFloors(){
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        var plan=TideLanding.PLAN;
        Set<String> names=new HashSet<>(),memories=new HashSet<>(),friends=new HashSet<>();
        assertEquals(54,BellCrew.ALL.size());
        assertTrue(DockHand.ALL.size()<448);
        assertNull(BellCrew.get(0));
        assertNull(BellCrew.get(64));
        int up=0;
        for(var f:BellCrew.ALL){
            var p=f.post();
            if(f.rescue())plan=RescueHouse.PLAN;
            assertTrue(names.add(f.name()));
            assertTrue(all.contains(p));
            assertSame(f,BellCrew.get(f.id()));
            assertSame(f,BellCrew.read(f.id(),p.archetype()));
            assertNull(BellCrew.read(f.id(),null));
            assertSame(f,BellCrew.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertTrue(memories.add(DiverVoice.words(f,0,0).words().getString()));
            assertTrue(friends.add(DiverVoice.words(f,0,3).words().getString()));
            for(int route=1;route<=2;route++)assertNotEquals(
                DiverVoice.words(f,0,route).words(),DiverVoice.words(f,1023,route).words());
            double lo=100,hi=-100;
            for(int i=0;i<=600;i++){
                var at=f.step(i);
                assertTrue(Double.isFinite(at.dx()+at.dz()+at.yaw()+at.work()));
                int x=p.lx()+(int)round(at.dx()),z=p.lz()+(int)round(at.dz());
                var floor=plan.at(x,p.ly()-1,z);
                assertNotNull(floor);
                assertTrue(floor.isSolidRender());
                for(int y=p.ly();y<=p.ly()+1;y++){
                    var b=plan.at(x,y,z);
                    if(b!=null && !b.isAir())fail(f.name()+" meets "+b+" at "+new BlockPos(x,y,z));
                }
                double offset=hypot(at.dx(),at.dz());
                lo=min(lo,offset);hi=max(hi,offset);
            }
            if(p.ly()>2)up++;
            assertEquals(0,lo,.001);
            assertTrue(hi>=4 && hi<p.tether());
        }
        assertEquals(7,up);
    }
}
