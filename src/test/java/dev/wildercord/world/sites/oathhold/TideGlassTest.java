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

class TideGlassTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void allFourteenNamesHaveAPlaceAndTheLastIsVoluntary(){
        int n=0;
        var plaques=new HashSet<BlockPos>();
        var people=new HashSet<String>();
        var lines=new HashSet<String>();
        var homes=OathholdPopulation.sampleAllPlannedCitizens();
        for(int i=1;i<=14;i++){
            var f=ShoreFolk.get(i);
            var post=f.post();
            assertTrue(homes.contains(post));
            assertTrue(people.add(f.name()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName());
            assertSame(f,ShoreFolk.at(post.lx(),post.ly(),post.lz(),post.archetype()));
            assertSame(f,ShoreFolk.read(f.id(),post.archetype()));
            var q=BlankFare.plaque(i);
            assertTrue(plaques.add(q));
            assertTrue(FogLoom.plan(f.side()).at(q.getX(),1,q.getZ()).is(TideGlass.TILE));
            assertTrue(FogLoom.plan(f.side()).at(q.getX()-1,0,q.getZ()).is(RoyalMasonry.BRASS));
            for(int page=0;page<3;page++){
                var entry=CutterVoice.story(f,page,0).words().getString();
                assertTrue(lines.add(entry),entry);
                assertTrue(entry.length()<=155,entry);
            }
            int v=BlankFare.visit(n,i);
            if(i<=13){
                assertTrue(BlankFare.lit(v,i));
                assertEquals(i,BlankFare.count(v));
                assertEquals(v,BlankFare.visit(v,i));
            }else assertEquals(n,v);
            n=v;
        }
        assertEquals(13,BlankFare.count(n));
        assertEquals(0,BlankFare.sign(n));
        assertEquals(n,BlankFare.paint(n,true));
        n=BlankFare.hear(n,24);
        assertEquals(n,BlankFare.paint(n,true));
        assertEquals(n,BlankFare.hear(n,4));
        n=BlankFare.hear(n,8);
        int oar=BlankFare.paint(n,false);
        assertEquals(1,BlankFare.sign(oar));
        assertTrue(BlankFare.lit(oar,14));
        int boat=BlankFare.paint(oar,true);
        assertEquals(2,BlankFare.sign(boat));
        assertEquals(13,BlankFare.count(boat));
        assertEquals(boat,BlankFare.paint(boat,true));
        assertEquals(oar,BlankFare.paint(boat,false));
    }

    @Test void twoKnotsOnlyForAnOar(){
        for(int i=0;i<=2;i++){
            var a=new ReturnCord.Path();
            a.surface(BlockPos.ZERO,true);
            for(int j=1;j<=6;j++)a.swim(BlockPos.ZERO.below(j));
            a.swim(BlockPos.ZERO.below(5));a.swim(BlockPos.ZERO.below(4));
            assertEquals(i==1,a.breathe(82,i));
            a.swim(BlockPos.ZERO.below(3));a.swim(BlockPos.ZERO.below(2));
            assertEquals(i!=1,a.breathe(82,i));
            assertFalse(a.breathe(45,i));
        }
    }

    @Test void theVisitorsMeetAndLeaveTheStreetAndTheChainsClear(){
        for(int s:new int[]{-1,1}){
            var plan=FogLoom.plan(s);
            for(int z=150;z<=221;z++)for(int y=1;y<=4;y++)for(int x=949;x<=951;x++)
                assertNull(plan.at(x,y,s*z));
            for(int z:new int[]{158,162,174,178,190,194,206,210})for(int y=11;y<=14;y++)
                assertNull(plan.at(954,y,s*z));
        }
        for(var f:ShoreFolk.ALL){
            var p=f.post();
            double closest=99;
            for(int t=0;t<480;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<=.148);
                assertTrue(p.lx()+a.dx()<951.17 && p.lx()+a.dx()>949.25);
                assertTrue(hypot(a.dx(),a.dz())<p.tether()-.5);
                for(var g:ShoreFolk.ALL)if(f!=g){
                    var r=g.step(t);
                    double gap=hypot(p.lx()+a.dx()-g.post().lx()-r.dx(),p.lz()+a.dz()-g.post().lz()-r.dz());
                    assertTrue(gap>1.12);
                    closest=min(closest,gap);
                }
            }
            if(f.bay()<6)assertTrue(closest<1.5,"too far to pass the flower");
        }
    }
}
