package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeatherFolkTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theCastCanWorkBothSidesOfTheLane(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        for(var f:FeatherFolk.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertSame(f,FeatherFolk.at(p.lx(),1,p.lz(),p.archetype()));
            assertEquals(1,census.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertSame(f,FeatherFolk.read(f.id(),p.archetype()));
            assertSame(f,FeatherFolk.get(FeatherFolk.get(f.mate()).mate()));
            for(int t=0;t<332;t++){
                var q=f.step(t);
                assertEquals(q.dx(),f.step(t+332).dx(),1e-6);
                assertEquals(q.dz(),f.step(t+332).dz(),1e-6);
                assertTrue(Math.hypot(q.dz(),q.dx())<p.tether());
                assertTrue(f.call(t)==0 || f.hear(t)==0);
                assertTrue(Math.hypot(q.dx()-f.step(t+1).dx(),q.dz()-f.step(t+1).dz())<.14);
                for(var g:FeatherFolk.ALL)if(g.id()>f.id()){
                    var r=g.step(t);
                    assertTrue(Math.hypot(p.lx()+q.dx()-g.post().lx()-r.dx(),p.lz()+q.dz()-g.post().lz()-r.dz())>1.051);
                }
            }
        }
    }
    @Test void eightPairsRememberTheRightLines(){
        var lines=new HashSet<String>();
        int seats=0;
        for(var f:FeatherFolk.ALL){
            var start=VisitorBook.EMPTY;
            String here=LeafVoices.key(f.id()),other=LeafVoices.key(f.mate());
            assertTrue(lines.add(LeafVoices.call(f,0)));
            assertTrue(lines.add(LeafVoices.call(f,332)));
            if(f.seated())seats++;
            assertEquals(2,LeafVoices.scene(f,0,start).menu().size());
            assertEquals(2,LeafVoices.scene(f,0,start.with(other,1)).menu().size());
            assertEquals(3,LeafVoices.scene(f,0,start.with(other,2)).menu().size());
            var both=start.with(here,3).with(other,2);
            for(int n=0;n<=3;n++){
                var page=LeafVoices.scene(f,n,both);
                String line=page.words().getString();
                assertTrue(lines.add(line));
                assertTrue(line.length()<176,line);
                assertEquals(n==3?7:3,page.remember());
            }
        }
        assertEquals(3,seats);
        assertEquals(16,FeatherFolk.ALL.size());
    }
}
