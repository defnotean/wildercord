package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TeahouseTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theCastCanWorkBothSidesOfTheLane(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        for(var f:Teahouse.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertSame(f,Teahouse.at(p.lx(),2,p.lz(),p.archetype()));
            assertEquals(1,census.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertSame(f,Teahouse.read(f.id(),p.archetype()));
            assertSame(f,Teahouse.get(Teahouse.get(f.mate()).mate()));
            for(int t=0;t<368;t++){
                var q=f.step(t);
                assertEquals(q.dx(),f.step(t+368).dx(),1e-6);
                assertEquals(q.dz(),f.step(t+368).dz(),1e-6);
                assertTrue(Math.hypot(q.dz(),q.dx())<p.tether());
                assertTrue(f.call(t)==0 || f.hear(t)==0);
                assertTrue(Math.hypot(q.dx()-f.step(t+1).dx(),q.dz()-f.step(t+1).dz())<.14);
                for(var g:Teahouse.ALL)if(g.id()>f.id()){
                    var r=g.step(t);
                    assertTrue(Math.hypot(p.lx()+q.dx()-g.post().lx()-r.dx(),p.lz()+q.dz()-g.post().lz()-r.dz())>1.001,f.name()+" and "+g.name()+" "+t);
                }
            }
        }
    }
    @Test void oneSharedCupCrossesTheStreetAndComesBack(){
        var poe=Teahouse.get(11);
        var fen=Teahouse.get(12);
        int changes=0;
        for(int t=1;t<=736;t++){
            assertTrue(poe.bowl(t,false));
            assertFalse(fen.bowl(t,false));
            assertNotEquals(poe.bowl(t,true),fen.bowl(t,true));
            if(poe.bowl(t,true)==poe.bowl(t-1,true))continue;
            changes++;
            assertEquals(1,poe.pass(t),.001);
            assertEquals(1,fen.pass(t),.001);
            var a=poe.step(t);var b=fen.step(t);
            assertEquals(0,a.dx()+poe.post().lx()-b.dx()-fen.post().lx(),.001);
            assertEquals(-1.406,a.dz()+poe.post().lz()-b.dz()-fen.post().lz(),.001);
        }
        assertEquals(4,changes);
    }
    @Test void sixPairsRememberTheRightLines(){
        var lines=new HashSet<String>();
        int seats=0;
        for(var f:Teahouse.ALL){
            var start=VisitorBook.EMPTY;
            String here=LunchVoices.key(f.id()),other=LunchVoices.key(f.mate());
            assertTrue(lines.add(LunchVoices.call(f,0)));
            assertTrue(lines.add(LunchVoices.call(f,368)));
            if(f.seated())seats++;
            assertEquals(2,LunchVoices.scene(f,0,start).menu().size());
            assertEquals(2,LunchVoices.scene(f,0,start.with(other,1)).menu().size());
            assertEquals(3,LunchVoices.scene(f,0,start.with(other,2)).menu().size());
            var both=start.with(here,3).with(other,2);
            for(int n=0;n<=3;n++){
                var page=LunchVoices.scene(f,n,both);
                String line=page.words().getString();
                assertTrue(lines.add(line));
                assertTrue(line.length()<176,line);
                assertEquals(n==3?7:3,page.remember());
            }
        }
        assertEquals(4,seats);
        assertEquals(12,Teahouse.ALL.size());
    }
}
