package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;


class RescueCrewTest {
    @BeforeAll static void launch(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void sixPeopleShareTwoRunsWithNoCrossedPosts(){
        var persons=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        for(var f:RescueCrew.ALL){
            var p=f.post();
            var plan=f.bakery()?BreadHoist.LANE:FirstBellHouse.HOUSE;
            assertTrue(names.add(f.name()));
            assertSame(f,RescueCrew.get(f.id()));
            assertSame(f,RescueCrew.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,RescueCrew.read(f.id(),p.archetype()));
            assertTrue(persons.contains(p));
            assertEquals(1,persons.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count());
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            var runner=f.bakery()?PupTrot.TEACAKE:PupTrot.SLOOP;
            boolean meet=false;
            for(int t=0;t<runner.period;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.161,f.name()+" "+t);
                double x=p.lx()+a.dx(),z=p.lz()+a.dz();
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int u=(int)round(x+.362*i),v=(int)round(z+.362*j);
                    for(int k=1;k<=2;k++)assertNull(plan.at(u,k,v),f.name()+" at "+u+","+v);
                }
                var dog=runner.at(t);
                double r=hypot(x-dog.x(),z-dog.z());
                assertTrue(r>.853,f.name());
                if(f.work(t)>.9 && r<1.34)meet=true;
            }
            assertTrue(f.counter() || meet,f.name());
        }
        assertEquals(6,names.size());
    }
}
