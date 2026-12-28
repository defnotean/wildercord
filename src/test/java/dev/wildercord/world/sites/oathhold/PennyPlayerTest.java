package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class PennyPlayerTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void eachSideHasAllEightPlaysAndEveryActorHasAnAddress(){
        var roster=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var houses=new HashSet<String>();
        var seats=new HashSet<BlockPos>();
        assertEquals(44,ShowStreet.ALL.size());
        assertEquals(176,PennyPlayer.ALL.size());
        for(var road:GateRoad.values())assertEquals(8,ShowStreet.ALL.stream()
            .filter(s->s.ring() && s.road()==road).map(ShowStreet::play).distinct().count());
        for(var s:ShowStreet.ALL)assertTrue(houses.add(s.house()));
        for(var f:PennyPlayer.ALL){
            assertTrue(names.add(f.name()));
            var p=f.post();
            assertTrue(seats.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,roster.stream().filter(b->p.lx()==b.lx() && p.lz()==b.lz() && p.ly()==b.ly()).count(),f.name());
            assertSame(f,PennyPlayer.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,PennyPlayer.read(f.id(),p.archetype()));
            assertSame(f,f.player(f.role()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
        }
    }

    @Test void eachStreetHasEightRecognizablePuppeteers(){
        for(var r:GateRoad.values()){
            var shapes=new HashSet<String>();
            var cloth=new HashSet<OathholdCitizenRules.Archetype>();
            var faces=new HashSet<Integer>();
            var cuts=new HashSet<Integer>();
            for(var s:ShowStreet.ALL)if(s.ring() && s.road()==r){
                var jobs=new HashSet<OathholdCitizenRules.Archetype>();
                for(int i=1;i<=4;i++){
                    var a=PennyPlayer.get(s.index()*4+i);
                    assertTrue(jobs.add(a.coat()));
                    var p=a.post();
                    var who=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
                    int code=CityDress.outfit(who,p.lx(),p.ly(),p.lz());
                    assertEquals(OathholdCitizenRules.feminine(a.name())?1:0,code&1);
                    if(i==1){
                        assertTrue(shapes.add(CityDress.rig(a.coat(),code)));
                        cloth.add(a.coat());faces.add(who.skinTone());cuts.add(code&1);
                    }
                }
            }
            assertEquals(8,cloth.size());
            assertTrue(faces.size()>=2);
            assertEquals(2,cuts.size());
        }
        for(var sister:LanternFamily.ALL)if(sister.head()){
            var p=sister.post();
            assertEquals(1,CityDress.outfit(OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()),
                p.lx(),p.ly(),p.lz())&1);
        }
    }

    @Test void wholePlayIsWithinWalkingPaceEvenAcrossTheTurn(){
        double min=10,fastest=0;
        double[] x=new double[4],z=new double[4];
        for(var a:ShowStreet.ALL){
            for(int t=-1;t<=PennyPlayer.PERIOD;t++)for(int i=0;i<4;i++){
                var f=PennyPlayer.get(4*a.index()+1+i);
                var p=f.post();
                var q=f.step(t);
                double u=p.lx()+q.dx(),v=p.lz()+q.dz();
                if(t>=0)fastest=max(fastest,hypot(x[i]-u,z[i]-v));
                assertTrue(hypot(q.dx(),q.dz())<p.tether());
                x[i]=u; z[i]=v;
                for(int j=0;j<i;j++)min=min(min,hypot(x[j]-u,z[j]-v));
                int y=p.ly();
                assertEquals(a.floor(),y);
                double lane=u*a.road().x(0,1)+v*a.road().z(0,1)-a.depth();
                assertTrue(abs(lane)>1.62);
                double along=u*a.road().x(1,0)+v*a.road().z(1,0)-a.block();
                assertTrue(abs(along)<20*a.scale());
            }
        }
        System.out.println("PENNY tightest "+min+" fastest "+fastest);
        assertTrue(min>.92,Double.toString(min));
        assertTrue(fastest<.148,Double.toString(fastest));
    }

    @Test void theEndsOfEachStreetStayInSightEvenAsTheCartMovesAway(){
        // All four roads are rotations. Sweep a full cycle on one
        // of each length. The other troupes shift only the phase.
        for(boolean pier:List.of(false,true)){
            var q=ShowStreet.ALL.stream().filter(s->s.quay()==pier).findFirst().orElseThrow();
            int reach=(int)round(20*q.scale());
            double[] x=new double[4],z=new double[4];
            double worst=0;
            for(int t=0;t<PennyPlayer.PERIOD;t++){
                for(int i=0;i<4;i++){
                    var f=PennyPlayer.get(q.index()*4+i+1);
                    var a=f.step(t);
                    x[i]=f.post().lx()+a.dx();
                    z[i]=f.post().lz()+a.dz();
                }
                for(int u=-reach;u<=reach;u++)for(int v=-3;v<=3;v++){
                    double best=Double.POSITIVE_INFINITY;
                    for(int i=0;i<4;i++){
                        double r=q.x(u,v)-x[i],s=q.z(u,v)-z[i];
                        best=min(best,r*r+s*s);
                    }
                    worst=max(worst,best);
                }
            }
            assertTrue(worst<(pier?12*12:19*19),"furthest from cast "+sqrt(worst));
        }
    }

    @Test void theVersionComesFromTheReadersAnswer(){
        for(var s:ShowStreet.ALL){
            var gift=Keepsake.at(s.play());
            assertEquals(s.play(),gift.letter);
            assertEquals(0,s.ending(gift.bit));
            for(boolean other:List.of(false,true)){
                long mail=Keepsake.answer(gift.bit,s.play(),other);
                assertEquals(other?2:1,s.ending(mail));
                for(var b:ShowStreet.ALL)if(b.play()!=s.play())assertEquals(0,b.ending(mail));
            }
        }
    }
}
