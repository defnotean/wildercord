package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WillowFolkTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theCastCanWorkBothSidesOfTheLane(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        for(var f:WillowFolk.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertSame(f,WillowFolk.at(p.lx(),1,p.lz(),p.archetype()));
            assertEquals(1,census.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertSame(f,WillowFolk.read(f.id(),p.archetype()));
            assertSame(f,WillowFolk.get(WillowFolk.get(f.mate()).mate()));
            for(int t=0;t<240;t++){
                var q=f.step(t);
                assertEquals(q.dx(),f.step(t+240).dx(),1e-6);
                assertEquals(q.dz(),f.step(t+240).dz(),1e-6);
                assertTrue(Math.abs(q.dz())<.43);
                assertTrue(f.call(t)==0 || f.hear(t)==0);
                assertTrue(Math.hypot(q.dx()-f.step(t+1).dx(),q.dz()-f.step(t+1).dz())<.14);
                for(var g:WillowFolk.ALL)if(g.id()>f.id()){
                    var r=g.step(t);
                    assertTrue(Math.hypot(p.lx()+q.dx()-g.post().lx()-r.dx(),p.lz()+q.dz()-g.post().lz()-r.dz())>1.21);
                }
            }
        }
    }
    @Test void carryOnlyWhatTheOtherPlayerToldYou(){
        var lines=new HashSet<String>();
        for(var f:WillowFolk.ALL){
            var start=VisitorBook.EMPTY;
            var stranger=WillowVoices.scene(f,0,start);
            assertEquals(2,stranger.menu().size());
            assertTrue(lines.add(stranger.words().getString()));
            assertTrue(lines.add(WillowVoices.call(f,0)));
            assertTrue(lines.add(WillowVoices.call(f,240)));
            String who="willow/"+f.id();
            String other="willow/"+f.mate();
            var friend=start.with(who,1);
            var answer=WillowVoices.scene(f,2,friend);
            assertEquals(3,answer.remember());
            assertEquals(2,WillowVoices.scene(f,0,friend.with(other,f.id()==8?2:1)).menu().size());
            var told=friend.with(who,3).with(other,f.id()==8?1:2);
            var returning=WillowVoices.scene(f,0,told);
            assertNotEquals(stranger.words(),returning.words());
            assertEquals(3,returning.menu().size());
            assertEquals(7,WillowVoices.scene(f,3,told).remember());
            assertEquals(7,WillowVoices.scene(f,1,told.with(who,7)).remember());
            assertEquals(0,start.find(who));
        }
    }
}
