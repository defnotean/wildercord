package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.BenchHand.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class BenchHandTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void sixNeighboursPerStreetWithUniqueWorkplacesAndOutfits(){
        assertEquals(288,ALL.size());
        var names=new HashSet<String>();
        var appearance=new HashSet<String>();
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        var streets=new HashSet<String>();
        int end=all.indexOf(SillFolk.ALL.getFirst().post());
        assertEquals(ALL.stream().map(BenchHand::post).toList(),all.subList(end-ALL.size(),end));
        for(var l:GuildLane.ALL){
            var blends=new HashSet<Integer>();
            var sex=new HashSet<Boolean>();
            assertTrue(streets.add(LittleGuilds.get(l).street()));
            for(int i=0;i<6;i++){
                var f=get(6*l.id()+1+i);
                var p=f.post();
                var job=p.archetype();
                var id=OathholdCitizenRules.identityFor(p.lx(),1,p.lz(),job);
                int look=CityDress.outfit(id,p.lx(),1,p.lz());
                assertEquals(id.givenName(),f.name());
                assertTrue(names.add(f.name()));
                assertTrue(appearance.add(job+"/"+id.skinTone()+"/"+(look&1023)));
                blends.add(id.skinTone());sex.add((look&1)!=0);
                assertSame(f,at(p.lx(),1,p.lz(),job));
                assertNull(at(p.lx(),2,p.lz(),job));
                assertNull(read(f.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
                assertSame(f,read(f.id(),job));
                assertTrue(TradeWalk.PLANS.get(l.id()).at(p.lx(),0,p.lz())!=null);
                assertEquals(1,all.stream().filter(q->q.lx()==p.lx() && q.ly()==1 && q.lz()==p.lz()).count());
            }
            assertEquals(2,sex.size(),"casting "+l);
            assertTrue(blends.size()>=2,"skin tones "+l);
        }
        System.out.println("TRADES census "+all.size()+" distinct "+names.size()+" styles "+appearance.size());
    }

    @Test void everyStepStaysOnTheKerbAndEveryRunnerReachesBothDoors(){
        int stops=0,moving=0;
        double min=4,max=0;
        for(var f:ALL){
            var l=f.lane();
            var met=new HashSet<Integer>();
            for(int tick=0;tick<384;tick++){
                var p=f.post();
                var v=f.step(tick);
                var last=f.step(tick-1);
                var dx=p.lx()+v.dx();
                var dz=p.lz()+v.dz();
                var pace=hypot(v.dx()-last.dx(),v.dz()-last.dz());
                max=max(max,pace);
                if(pace>.025)moving++;
                assertTrue(hypot(v.dx(),v.dz())<p.tether() && pace<.148);
                assertTrue(abs(v.yaw()-last.yaw())<17);
                double side=(dx-l.x(0,0))*(-l.az())+(dz-l.z(0,0))*l.ax();
                assertTrue(abs(side)>=1.923 && abs(side)<=2.12);
                int x=(int)round(dx),z=(int)round(dz);
                var plan=TradeWalk.PLANS.get(l.id());
                assertNotNull(plan.at(x,0,z));
                assertNull(plan.at(x,1,z));assertNull(plan.at(x,2,z));
                var g=f.colleague(tick);
                var w=g.step(tick);
                double ux=g.post().lx()+w.dx()-dx,uz=g.post().lz()+w.dz()-dz;
                double gap=hypot(ux,uz);
                min=min(min,gap);
                if(f.runner()){
                    var near=f.neighbour(f.seat()-4);
                    var far=f.neighbour(f.seat()-2);
                    for(int interrupted=-1;interrupted<3;interrupted++){
                        // Stop just the near worker, just the far worker
                        // or the runner. The other end can still trade.
                        boolean first=near==g && (interrupted==-1 || interrupted==1);
                        boolean second=far==g && (interrupted==-1 || interrupted==0);
                        int count=(near.holding(tick,first)?1:0)+(far.holding(tick,second)?1:0)
                            +(f.holding(tick,first || second)?1:0);
                        assertEquals(1,count);
                    }
                }
                assertEquals(f.runner(),f.holding(tick,false));
                if(f.receive(tick)>.992){
                    assertSame(f,g.colleague(tick));
                    assertEquals(1.346,gap,.001);
                    assertEquals(f.receive(tick),g.receive(tick),.0001);
                    double a=toRadians(v.yaw());
                    assertTrue((-sin(a)*ux+cos(a)*uz)/gap>.99);
                    met.add(g.id());
                }
            }
            assertEquals(f.runner()?2:1,met.size());
            stops+=met.size();
        }
        System.out.println("TRADES contacts "+stops+" moving "+moving+" closest "+min+" fastest "+max);
        assertTrue(min>1.08 && max>.11);
        assertEquals(384,stops);
    }
}
