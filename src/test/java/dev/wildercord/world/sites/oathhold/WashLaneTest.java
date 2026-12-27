package dev.wildercord.world.sites.oathhold;

import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.NineLives.*;
import static java.lang.Math.*;

class WashLaneTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void twoBanksAndAllTheCutsBetweenPlots(){
        assertEquals(272,WashLane.ALL.size());
        assertEquals(272,WashDay.ALL.size());
        var streets=new HashSet<BlockPos>();
        int columns=0;
        for(var a:WashLane.ALL){
            var plan=a.plan();
            for(int u=-2;u<=2;u++)for(int v=-9;v<=9;v++){
                var p=a.local(u,0,v);
                int x=p.getX()-a.x(),z=p.getZ()-a.z();
                assertTrue(streets.add(p),a.toString());
                assertTrue(plan.at(x,0,z).isSolid());
                for(int y=1;y<=4;y++)assertNull(plan.at(x,y,z));
                columns++;
            }
            var marker=a.marker();
            assertTrue(plan.at(marker.getX()-a.x(),6,marker.getZ()-a.z()).is(RoyalMasonry.COPPER));
            var q=a.bowl();
            assertEquals(a.cat(),plan.at(q.getX()-a.x(),1,q.getZ()-a.z()).is(Blocks.GLAZED_TERRACOTTA.yellow()));
            assertEquals(a.district(),a.home().district());
            assertTrue(a.home().cat());
        }
        assertEquals(25840,columns);
    }
    @Test void anIndividualAtWorkInEachPassage(){
        var labels=new HashSet<String>();
        var trades=new int[8];
        var stories=new HashSet<String>();
        var work=new HashSet<String>();
        for(var r:LoftFolk.ALL)labels.add(r.name());
        for(var r:PostFolk.ALL)labels.add(r.name());
        for(var r:RiverHand.ALL)labels.add(r.name());
        for(var r:WingMaker.ALL)labels.add(r.name());
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:WashDay.ALL){
            var p=f.post();
            assertSame(f,WashDay.at(p.lx(),1,p.lz(),p.archetype()));
            assertSame(f,WashDay.read(f.id(),p.archetype()));
            assertNull(WashDay.at(p.lx(),2,p.lz(),p.archetype()));
            assertEquals(1,census.stream().filter(q->p.ly()==q.ly() && p.lx()==q.lx() && p.lz()==q.lz()).count());
            assertTrue(census.contains(p));
            assertTrue(labels.add(f.name()),f.name());
            trades[f.lane().craft().ordinal()]++;
            work.add(WashVoice.work(f));
            stories.add(WashVoice.neighbour(f));
            for(int j=0;j<6;j++)for(int k:new int[]{0,255,255<<8}){
                var page=WashVoice.words(f,k,j);
                assertFalse(page.words().getString().isBlank());
                assertTrue(page.menu().size()<=6);
            }
            var a=f.lane();
            var origin=a.local(a.hand()*2,1,-4);
            assertEquals(new BlockPos(p.lx(),1,p.lz()),origin);
            int busy=0;
            double walk=0;
            var last=f.step(-1);
            for(int j=0;j<f.period();j++){
                var q=f.step(j);
                assertTrue(Float.isFinite(q.yaw()));
                double dx=hypot(last.dx()-q.dx(),last.dz()-q.dz());
                assertTrue(dx<.144,"teleport "+f.name());
                walk+=dx;
                last=q;
                var pos=BlockPos.containing(origin.getX()+.5+q.dx(),1,origin.getZ()+.5+q.dz());
                assertNull(a.plan().at(pos.getX()-a.x(),1,pos.getZ()-a.z()));
                if(q.work()>.95)busy++;
            }
            assertTrue(busy>82 && walk>12,"day "+f.name()+" "+busy+" "+walk);
        }
        assertEquals(32,work.size());
        assertTrue(stories.size()>=249);
        for(int i:trades)assertTrue(i>=27);
    }
    @Test void eightSuppersAreIndependentAndOnePresentPerMorning(){
        assertEquals(8,WashLane.HOMES.size());
        assertEquals(8,WashLane.HOMES.stream().map(WashLane::craft).distinct().count());
        for(int part=0;part<2;part++){
            int j=part;
            assertEquals(8,WashDay.ALL.stream().filter(f->f.lane().cat()).map(f->f.name().split(" ")[j]).distinct().count());
        }
        int m=0;
        var homes=new HashSet<BlockPos>();
        for(var a:CatInTheBasket.ALL){
            assertTrue(homes.add(a.lane().bowl()));
            assertSame(a.lane().district(),GardenStreet.ALL.get(a.ordinal()));
            assertNotNull(found(a));
            int s=ask(m,a);
            assertEquals(s,ask(s,a));
            assertFalse(knows(s,a));
            assertTrue(meal(s,a));
            int count=0;
            for(int j=0;j<352;j++){
                assertEquals(m,supper(m,a,j));
                var r=a.ride(j);
                assertTrue(abs(r.along())<=2.121 && r.lift()>2 && r.lift()<5);
                assertTrue(abs(r.along()-a.ride(j+1).along())<.154);
                if(a.low(j)){
                    count++;
                    assertTrue(r.rest()>.996 && r.lift()<2.206);
                    int got=supper(s,a,j);
                    assertTrue(knows(got,a) && !meal(got,a));
                    assertEquals(got,supper(got,a,j));
                    assertEquals(got,ask(got,a));
                }else assertEquals(s,supper(s,a,j));
            }
            assertEquals(116,count);
            m=supper(s,a,199-137L*a.ordinal());
        }
        assertEquals(255,m);
        assertTrue(rested(1,2,100,1));
        assertFalse(rested(1,2,87,2));
        assertFalse(rested(1,2,19,1));
        assertFalse(rested(1,1,109,0));
        assertFalse(rested(1,2,99,3));
    }
}
