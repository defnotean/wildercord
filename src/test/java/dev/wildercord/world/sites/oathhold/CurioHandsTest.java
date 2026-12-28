package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class CurioHandsTest {
    @BeforeAll static void launch(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void tenNamesAndEnoughRoomToWork(){
        var persons=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        for(var f:CurioHands.ALL){
            var p=f.post();
            var plan=f.side()==0?RopeYards.WINDOWS:RopeYards.hallAt(f.side());
            assertTrue(names.add(f.name()));
            assertSame(f,CurioHands.get(f.id()));
            assertSame(f,CurioHands.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,CurioHands.read(f.id(),p.archetype()));
            assertTrue(persons.contains(p));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            var friend=CurioHands.get(f.mate());
            assertEquals(f.id(),friend.mate());
            boolean answer=false;
            for(int t=0;t<537;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.161,f.name());
                double x=p.lx()+a.dx(),z=p.lz()+a.dz();
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int u=(int)round(x+.366*i),v=(int)round(z+.366*j);
                    String id=f.name()+" at "+u+","+v;
                    if(f.side()!=0){
                        assertNotNull(plan.at(u,0,v),id);
                        assertFalse(abs(u-RailLesson.X)==4 && abs(v)==48,id);
                    }
                    for(int k=1;k<=2;k++)assertNull(plan.at(u,k,v),id);
                }
                var r=friend.step(t);
                double gap=hypot(x-friend.post().lx()-r.dx(),z-friend.post().lz()-r.dz());
                assertTrue(gap>.94,f.name());
                if(f.call(t)>.5 && gap<4.5)answer=true;
            }
            assertTrue(answer,f.name());
        }
        assertEquals(10,names.size());
    }
}