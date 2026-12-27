package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class LoftFolkTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void everyStreetSendsACompany(){
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var lines=new HashSet<String>();
        var looks=new HashSet<String>();
        var tasks=new HashSet<String>();
        for(var t:LoftFolk.Trade.values())assertTrue(tasks.add(LoftVoice.memory(t)));
        assertEquals(96,LoftFolk.ALL.size());
        assertNull(LoftFolk.get(0));
        assertNull(LoftFolk.get(97));
        for(var f:LoftFolk.ALL){
            var p=f.post();
            var role=p.archetype();
            assertEquals(17,p.ly());
            assertTrue(names.add(f.name()),f.name());
            assertTrue(lines.add(f.story()),f.name());
            assertEquals(1,all.stream().filter(q->q.lx()==p.lx() && q.lz()==p.lz() && q.ly()==p.ly()).count(),f.name());
            assertSame(f,LoftFolk.at(p.lx(),17,p.lz(),role));
            assertNull(LoftFolk.at(p.lx(),16,p.lz(),role));
            assertSame(f,LoftFolk.read(f.id(),role));
            assertNull(LoftFolk.read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            var who=OathholdCitizenRules.identityFor(p.lx(),17,p.lz(),role);
            int dress=CityDress.outfit(who,p.lx(),17,p.lz());
            assertTrue(looks.add(CityDress.rig(role,dress)+"/"+CityDress.palette(who.skinTone(),dress)),f.name());
            assertEquals(f.story(),LoftVoice.tell(f,0,0,false,"").words().getString());
            assertTrue(LoftVoice.tell(f,3,0,false,"Alex").words().getString().contains("Alex"));
        }
    }
    @Test void everyFootstepStaysClearOfTheNewWalls(){
        for(var f:LoftFolk.ALL){
            var p=f.post();
            double far=0,hours=0;
            var prev=f.step(-1);
            for(int j=0;j<f.period();j++){
                var q=f.step(j);
                var d=Math.hypot(q.dx()-prev.dx(),q.dz()-prev.dz());
                assertTrue(d<=.15,f.name()+" "+d);
                far=Math.max(far,Math.hypot(q.dx(),q.dz()));
                assertTrue(far<p.tether());
                hours+=q.work();
                for(int y=1;y<=2;y++){
                    var at=MothLoft.PLAN.at(p.lx()+(int)Math.round(q.dx()),y,p.lz()+(int)Math.round(q.dz()));
                    assertNull(at,f.name());
                }
                prev=q;
            }
            assertTrue(far>.8 && hours>30);
        }
    }
}
