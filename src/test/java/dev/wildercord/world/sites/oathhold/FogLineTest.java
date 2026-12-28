package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import java.util.HashSet;
import java.util.ArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class FogLineTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void threeSpecificKnotsOnEachBankAndNothingButTheWheelWillRaiseTheRay(){
        int both=0;
        var plates=new HashSet<BlockPos>();
        for(int s:new int[]{-1,1}){
            var plan=FogLoom.plan(s);
            int n=both,mask=0;
            for(int i=0;i<4;i++){
                var p=KnotBook.station(s,i);
                assertTrue(plates.add(p));
                assertTrue(plan.at(p.getX(),1,p.getZ()).is(FogLoom.DRUM));
                assertTrue(plan.at(p.getX()-1,0,p.getZ()).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK));
                assertEquals(i,KnotBook.next(n,s));
                if(i==3)break;
                assertEquals(n,KnotBook.turn(n,s,3,false));
                int k=KnotBook.target(s,i);
                mask|=1<<k;
                int back=KnotBook.turn(n,s,i,true);
                assertEquals(3,KnotBook.wound(back,s,i));
                assertEquals(n,KnotBook.turn(back,s,i,false));
                for(int a=0;a<k;a++)n=KnotBook.turn(n,s,i,false);
                assertTrue(KnotBook.match(n,s,i));
            }
            assertEquals(14,mask);
            both=KnotBook.turn(n,s,3,false);
            assertTrue(KnotBook.raised(both,s));
            assertTrue(KnotBook.lit(both));
            assertEquals(both,KnotBook.turn(both,s,0,true));
            assertEquals(both,KnotBook.turn(both,s,3,false));
            assertEquals(s>0,KnotBook.both(both));
            for(int z=223;z<=289;z++)for(int x=944;x<=948;x++)for(int y=1;y<=7;y++){
                assertNull(plan.at(x,y,z*s),x+" "+y+" "+z);
            }
            assertNull(plan.at(951,1,s*222));
        }
        assertEquals(0,KnotBook.turn(0,0,3,false));
        assertEquals(0,KnotBook.turn(0,1,4,false));
        assertNotEquals(KnotBook.target(1,0),KnotBook.target(-1,0));
    }

    @Test void twelveDistinctWitnessesOnEachWall(){
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var lines=new HashSet<String>();
        assertEquals(24,FogHand.ALL.size());
        for(var f:FogHand.ALL){
            var p=f.post();
            assertTrue(posts.contains(p));
            assertEquals(1,posts.stream().filter(g->g.lx()==p.lx() && g.lz()==p.lz() && g.ly()==p.ly()).count());
            assertTrue(names.add(f.name()));
            assertSame(f,FogHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,FogHand.read(f.id(),p.archetype()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            for(int page=0;page<2;page++){
                var a=RiggerVoice.scene(f,page,0,false,false);
                String line=a.words().getString();
                assertTrue(lines.add(line));
                assertTrue(line.length()<=159,line);
                if(page==0)assertEquals(3,a.menu().size());
            }
            assertTrue(RiggerVoice.call(f).length()<32);
            var tile=new ArrayList<OathholdPopulation.PlannedSpawn>();
            OathholdPopulation.emitCityCitizens(p.lx(),p.lx(),p.lz(),p.lz(),tile::add);
            assertTrue(tile.contains(p));
        }
        assertNull(FogHand.get(25));
        assertNull(FogHand.get(0));
    }

    @Test void keepMovingTogetherAndStayWithinReach(){
        double speed=0;
        for(var a:FogHand.ALL){
            var p=a.post();
            var plan=FogLoom.plan(a.side());
            for(int i=0;i<FogHand.PERIOD;i++){
                var v=a.step(i);
                var w=a.step(i+1);
                double x=p.lx()+v.dx(),z=p.lz()+v.dz();
                for(double dx:new double[]{-.31,.31})for(double dz:new double[]{-.31,.31})
                    for(int y=1;y<=2;y++)assertNull(plan.at((int)round(x+dx),y,(int)round(z+dz)),()->a+" at "+x+","+z);
                assertTrue(hypot(v.dx(),v.dz())<p.tether()-.5);
                for(var b:FogHand.ALL)if(b.id()>a.id() && b.side()==a.side()){
                    var j=b.step(i);
                    double gap=hypot(x-b.post().lx()-j.dx(),z-b.post().lz()-j.dz());
                    assertTrue(gap>.697,()->a+" near "+b+" gap "+gap);
                }
                speed=max(speed,hypot(v.dx()-w.dx(),v.dz()-w.dz()));
            }
        }
        System.out.println("FOG hands step "+speed);
        assertTrue(speed<=.148);
    }

    @Test void aSurvivorsLineKeepsBothBendsAndOneSpareBreath(){
        var trail=new ReturnCord.Path();
        assertFalse(trail.swim(BlockPos.ZERO));
        var air=new BlockPos(5,24,5);
        trail.surface(air,true);
        var out=new ArrayList<BlockPos>();
        for(int k=1;k<=4;k++)out.add(air.below(k));
        for(int k=1;k<=4;k++)out.add(air.below(4).east(k));
        for(int k=1;k<=5;k++)out.add(air.below(4).east(4).north(k));
        for(var v:out){
            assertTrue(trail.swim(v));
            assertFalse(trail.swim(v));
            assertFalse(trail.breathe(0));
        }
        var seen=trail.light();
        assertTrue(seen.shore());
        assertEquals(air,seen.turns().getFirst());
        assertEquals(out,seen.turns().subList(1,14));
        assertThrows(UnsupportedOperationException.class,()->seen.turns().clear());
        for(int k=11;k>=8;k--){
            assertTrue(trail.swim(out.get(k)));
            if(k>8)assertFalse(trail.breathe(12));
        }
        assertEquals(14,seen.turns().size());
        assertEquals(10,trail.light().turns().size());
        assertFalse(trail.breathe(100));
        assertTrue(trail.breathe(99));
        assertFalse(trail.breathe(12));
        for(boolean refill:new boolean[]{false,true}){
            trail.surface(air,refill);
            for(var v:out)trail.swim(v);
            trail.swim(out.get(9));trail.swim(out.get(8));trail.swim(out.get(7));
            assertEquals(refill,trail.breathe(69));
        }
        assertTrue(trail.swim(new BlockPos(34,90,378)));
        assertNull(trail.light());
        assertFalse(trail.breathe(0));
    }

    @Test void neverJoinAnUnseenGapOrLabelCutStringAsAir(){
        var trail=new ReturnCord.Path();
        trail.surface(BlockPos.ZERO,true);
        for(int k=1;k<490;k++){
            assertTrue(trail.swim(new BlockPos(k,0,0)));
            assertTrue(trail.light().turns().size()<=18);
        }
        for(int k=488;k>=111;k--)trail.swim(new BlockPos(k,0,0));
        assertFalse(trail.light().shore());
        assertTrue(trail.light().turns().size()<18);
        trail.clear();
        assertNull(trail.light());
    }
}
