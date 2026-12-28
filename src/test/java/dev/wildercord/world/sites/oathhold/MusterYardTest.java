package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class MusterYardTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    static void room(int x,int z){
        for(int h=1;h<=2;h++){
            var at=MusterYard.PLAN.at(x,h,z);
            assertNull(at,x+" "+h+" "+z);
        }
    }
    @Test void threePitchesAndAnOpenStreet(){
        for(int x=100;x<=161;x++)for(int z=32;z<=36;z++)room(x,z);
        for(var a:Outfit.ALL){
            assertTrue(MusterYard.PLAN.at(a.x,1,40).is(CHISELED_COPPER.waxed().unaffected()));
            assertTrue(MusterYard.PLAN.at(a.x-5,1,38).is(POLISHED_TUFF));
        }
        for(var type:OathholdQuestRules.JobCategory.values())
            assertEquals(1,Outfit.ALL.stream().filter(a->a.knows(type.id)).count());
    }
    @Test void allEighteenArePeopleInTheirOwnRight(){
        var seen=new HashSet<String>();
        var homes=new HashSet<BlockPos>();
        var roll=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:Outrider.ALL){
            assertTrue(seen.add(f.name()));
            var p=f.post();
            assertTrue(homes.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,roll.stream().filter(a->p.lx()==a.lx() && p.ly()==a.ly() && p.lz()==a.lz()).count(),f.name());
            assertSame(f,Outrider.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,Outrider.read(f.id(),p.archetype()));
            assertSame(f,f.team().member(f.slot()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
        }
        assertEquals(18,homes.size());
    }
    @Test void bootsStayOnPavementAndTheFilesNeverPassThroughEachOther(){
        var touched=new HashSet<BlockPos>();
        for(var f:Outrider.ALL){
            var last=f.step(-1);var p=f.post();
            double total=0;
            int talk=0;
            for(int t=0;t<Outrider.CYCLE;t++){
                var q=f.step(t);
                double d=hypot(q.dx()-last.dx(),q.dz()-last.dz());
                total+=d;
                assertTrue(d<.146,f.kit()+" "+t+" step "+d);
                assertTrue(hypot(q.dx(),q.dz())+.39<p.tether());
                double x=p.lx()+q.dx(),z=p.lz()+q.dz();
                assertTrue(x>=99 && x<=161 && z>32 && z<42);
                if(f.team()==Outfit.WAKE && z>=36.36 && z<40)
                    assertTrue(abs(x)>1.34,"launch sightline "+f.name()+" "+x+", "+z+" tick "+t);
                if(f.call(t)>.04){
                    talk++;
                    assertEquals(1,f.stop(t));
                    assertTrue(d<.001,f.kit()+" "+t);
                }
                for(double a:new double[]{-.371,.371})for(double b:new double[]{-.371,.371}){
                    var at=BlockPos.containing(x+.5+a,1,z+.5+b);
                    if(touched.add(at))room(at.getX(),at.getZ());
                }
                for(var other:Outrider.ALL){
                    if(f.id()>=other.id())continue;
                    var next=other.step(t);
                    double gap=hypot(x-other.post().lx()-next.dx(),z-other.post().lz()-next.dz());
                    if(gap<1.092)fail(f.kit()+" meets "+other.kit()+" at "+t+" gap "+gap);
                    if(other.team()==f.team() && f.call(t)>0)assertEquals(0,other.call(t));
                }
                last=q;
            }
            assertTrue(talk>=32);
            assertTrue(total>(f.road()?15:10),f.kit()+" "+total);
        }
        assertTrue(touched.size()>141);
    }
}
