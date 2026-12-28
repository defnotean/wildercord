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
    @Test void theLastGreenWindowSitsAboveAllElevenWaterStairTreads(){
        for(int z=-203;z<=-193;z++){
            for(int y=1;y<=4;y++){
                var tile=MothLoft.PLAN.at(184,y,z);
                assertTrue(tile!=null && tile.isAir(),"blocked at "+y+", "+z);
            }
            var glass=MothLoft.PLAN.at(184,6,z);
            assertNotNull(glass);
            assertFalse(glass.isAir());
        }
        for(int z:new int[]{-204,-192})assertFalse(MothLoft.PLAN.at(184,1,z).isAir());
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
    @Test void onlyARealBloomMatchesItsOwnCutting(){
        for(var f:GardenStreet.ALL)for(int variety=1;variety<=2;variety++){
            int stem=GardenShade.code(f,variety==2);
            long packet=seed(0,f,variety);
            long bud=plant(draw(packet,f),f,0);
            assertFalse(LoftWatch.fragrant(packet,stem));
            assertFalse(LoftWatch.fragrant(bud,stem));
            long grown=plant(bud,f,f.road.bit);
            for(int k=0;k<=17;k++)assertEquals(k==stem,LoftWatch.fragrant(grown,k));
        }
    }
    @Test void threeLightsAndOneReturn(){
        for(int n=1;n<=8;n++){
            for(int j=0;j<3;j++){
                assertEquals(j,LoftWatch.next(j,n));
                int z=LoftWatch.altar(j);
                assertSame(net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT,
                    MothLoft.PLAN.at(150,0,z).getBlock());
                for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL)assertTrue(
                    MothLoft.PLAN.at(150+dir.getStepX(),0,z+dir.getStepZ()).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK));
                var at=new net.minecraft.core.BlockPos(150,185,z);
                var step=net.minecraft.world.phys.Vec3.atBottomCenterOf(at.above());
                assertTrue(LoftWatch.onLight(step,at));
                assertTrue(LoftWatch.onLight(step.add(1,0,0),at));
                assertFalse(LoftWatch.onLight(step.add(1,0,1),at));
                assertFalse(LoftWatch.onLight(step.add(0,.2,0),at));
            }
            assertEquals(n==8?2:-1,LoftWatch.next(3,n));
            assertEquals(-1,LoftWatch.next(4,n));
            assertEquals(n==8?240:n>=4?120:60,LoftWatch.seconds(n));
        }
    }
}
