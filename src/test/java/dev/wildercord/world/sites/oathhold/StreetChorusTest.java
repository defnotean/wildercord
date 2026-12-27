package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.StreetChorus.*;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class StreetChorusTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void everyPlayerHasANamedPartAndTheirOwnStory(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var voices=new HashSet<String>();
        var looks=new HashSet<String>();
        var cuts=new HashSet<String>();
        var stories=new HashSet<LanternStory>();
        assertEquals(40,ALL.size());
        for(var f:ALL){
            var a=f.post();
            assertTrue(names.add(f.name()),f.name());
            assertSame(f,StreetChorus.get(f.id()));
            assertSame(f,StreetChorus.at(a.lx(),a.ly(),a.lz(),a.archetype()));
            assertSame(f,StreetChorus.read(f.id(),a.archetype()));
            assertNull(StreetChorus.read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            assertNull(StreetChorus.at(a.lx(),a.ly()+1,a.lz(),a.archetype()));
            assertEquals(1,census.stream().filter(b->a.lx()==b.lx() && a.lz()==b.lz() && a.ly()==b.ly()).count(),f.name());
            var who=OathholdCitizenRules.identityFor(a.lx(),1,a.lz(),a.archetype());
            int dress=CityDress.outfit(who,a.lx(),1,a.lz());
            assertTrue(looks.add(CityDress.rig(a.archetype(),dress)+"/"+CityDress.palette(who.skinTone(),dress)),f.name());
            int costume=f.costume().wear(dress);
            assertEquals(CityDress.palette(who.skinTone(),dress),CityDress.palette(who.skinTone(),costume));
            assertTrue(cuts.add(CityDress.rig(f.costume().coat(),costume)),f.name());
            if(f.part()==Part.CROWN)assertTrue(stories.add(f.story()));
            assertTrue(voices.add(ChorusVoice.aside(f)));
            var invite=ChorusVoice.menu(f,0,false,false,false);
            assertEquals(3,invite.menu().size());
            assertTrue(ChorusVoice.menu(f,1,false,false,false).menu().isEmpty());
            var s=f.story();
            assertTrue(ChorusVoice.menu(f,2,false,false,false).words().getString().contains(s.invitation));
            assertTrue(ChorusVoice.menu(f,2,true,false,true).words().getString().contains("desk"));
            for(boolean version:new boolean[]{false,true}){
                String answer=s.reply(version);
                assertFalse(ChorusVoice.menu(f,4,true,false,version).words().getString().contains(answer));
                assertTrue(ChorusVoice.menu(f,4,true,true,version).words().getString().contains(answer));
            }
        }
        assertEquals(LanternStory.ALL.size(),stories.size());
        assertNull(StreetChorus.get(41));
        assertNull(StreetChorus.get(0));
    }
    @Test void fourClearPathsInBothWanderingAndSetPiece(){
        for(boolean show:new boolean[]{false,true})for(int j=0;j<10;j++){
            double[] x=new double[4],z=new double[4];
            for(int t=0;t<(show?214:800);t++)for(int i=0;i<4;i++){
                var f=StreetChorus.get(4*j+i+1);
                var m=show?f.show(t):f.move(t);
                assertTrue(Double.isFinite(m.x()+m.z()+m.sweep()+m.high()+m.yaw()));
                assertTrue(hypot(m.x(),m.z())<8);
                double u=f.post().lx()+m.x(),v=f.post().lz()+m.z();
                assertTrue(min(abs(u),abs(v))>=2.2 && min(abs(u),abs(v))<=3.6);
                for(int k=0;k<i;k++)assertTrue(hypot(x[k]-u,z[k]-v)>1.242);
                if(t>0)assertTrue(hypot(x[i]-u,z[i]-v)<.204);
                x[i]=u;
                z[i]=v;
            }
        }
    }
}
