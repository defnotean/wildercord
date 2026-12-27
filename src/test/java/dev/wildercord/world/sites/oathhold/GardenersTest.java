package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class GardenersTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    @Test void everyoneHasANeighbour(){
        var names=new HashSet<String>();
        var gossip=new HashSet<String>();
        var outfits=new HashSet<String>();
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(144,Gardener.ALL.size());
        assertNull(Gardener.get(0));
        assertNull(Gardener.get(145));
        for(var g:Gardener.ALL){
            assertSame(g,g.other().other());
            assertNotEquals(g.keeper(),g.other().keeper());
            assertSame(g.bed(),g.other().bed());
            assertTrue(names.add(g.name()));
            assertTrue(gossip.add(g.story()));
            var p=g.post();
            var role=p.archetype();
            assertEquals(1,posts.stream().filter(q->q.lx()==p.lx() && q.lz()==p.lz() && q.ly()==p.ly()).count(),g.name());
            assertSame(g,Gardener.at(p.lx(),p.ly(),p.lz(),role));
            assertNull(Gardener.at(p.lx(),p.ly()+1,p.lz(),role));
            assertSame(g,Gardener.read(g.id(),role));
            assertNull(Gardener.read(g.id(),OathholdCitizenRules.Archetype.CITY_WATCHMAN));
            var who=OathholdCitizenRules.identityFor(p.lx(),1,p.lz(),role);
            int dress=CityDress.outfit(who,p.lx(),1,p.lz());
            assertTrue(outfits.add(CityDress.rig(role,dress)+"/"+CityDress.palette(who.skinTone(),dress)),g.name());
            assertEquals(3,GardenVoice.menu(g,0,0,0,"",false).menu().size());
            assertTrue(GardenVoice.menu(g,4,0,0,"",false).words().getString().contains(g.other().name()));
            assertTrue(GardenVoice.menu(g,3,0,255,"Cady",true).words().getString().contains("Cady"));
        }
    }
    @Test void waterMeetsTheCan(){
        for(var f:Gardener.ALL){
            var p=f.post();
            var q=f.other().post();
            double travel=0;
            int meetings=0;
            for(int i=0;i<f.period();i++){
                var a=f.step(i);
                var b=f.step(i+1L);
                double d=Math.hypot(a.dx()-b.dx(),a.dz()-b.dz());
                assertTrue(d<.175);
                travel+=d;
                var c=f.other().step(i);
                double gap=Math.hypot(a.dx()+p.lx()-c.dx()-q.lx(),a.dz()+p.lz()-c.dz()-q.lz());
                assertTrue(gap>1.9);
                if(f.local(i)==Gardener.MEET){
                    assertSame(f.bed(),f.other().bed());
                    assertEquals(2.06,gap,.001);
                    meetings++;
                }
                assertTrue(Math.hypot(a.dx(),a.dz())<=p.tether());
            }
            assertEquals(1,meetings);
            assertTrue(travel>30);
        }
    }
    @Test void bothOrdersCarryOneCupAndGiveOneReward(){
        int j=0;
        long book=0;
        var messages=new HashSet<String>();
        for(var a:GardenStreet.ALL){
            j++;
            assertEquals(book,draw(book,a));
            assertEquals(book,plant(book,a,255));
            assertEquals(book,seed(book,a,3));
            long choice=seed(book,a,1);
            long p=draw(choice,a);
            assertEquals(choice,plant(choice,a,255));
            assertTrue(water(p,a));
            long stop=plant(p,a,0);
            assertFalse(water(stop,a));
            assertTrue(roots(state(stop,a)));
            assertFalse(bloom(state(stop,a)));
            assertEquals(stop,plant(stop,a,255^a.road.bit));
            long flower=plant(stop,a,a.road.bit);
            assertEquals(flower,plant(p,a,255));
            assertEquals(flower,plant(flower,a,0));
            assertEquals(flower,draw(flower,a));
            assertEquals(j,count(flower));
            for(var g:GardenStreet.ALL){
                if(g==a)continue;
                assertEquals(state(book,g),state(flower,g));
                if(state(book,g)!=0)continue;
                long take=draw(seed(p,g,1),g);
                assertFalse(water(take,a));
                assertEquals(take,plant(take,a,255));
            }
            for(int n=1;n<=2;n++){
                long now=seed(flower,a,n);
                int k=GardenShade.code(a,n==2);
                long active=GardenShade.start(now,k,983);
                assertEquals(983,GardenShade.started(active));
                assertEquals(j+5,GardenShade.beats(active));
                assertEquals(k,GardenShade.colour(active));
                assertEquals(0,GardenShade.start(stop,k,9));
                assertEquals(0,GardenShade.start(now,GardenShade.code(a,n==1),12));
                assertEquals(n==2,GardenShade.rain(k));
                assertTrue(messages.add(GardenVoice.afterwards(a,n==2)));
                assertSame(a,GardenShade.street(k));
                assertEquals(j,count(now));
            }
            book=flower;
        }
        assertEquals(8,count(book));
        assertNull(GardenShade.street(0));
        assertNull(GardenShade.street(17));
    }

    @Test void allMarkedBedsLeadFromTheKeeperToTheTapToTheFlower(){
        var h=new net.minecraft.core.BlockPos(2871,169,-3955);
        assertNull(Herbarium.bed(-1));
        assertNull(Herbarium.bed(0));
        assertNull(Herbarium.bed(73));
        for(var f:SeedBed.ALL){
            var a=f.street();
            var at=net.minecraft.world.phys.Vec3.atCenterOf(f.at(h,-17,1,-7));
            assertSame(f,Herbarium.bed(f.id()+1));
            assertSame(f,Herbarium.near(a,h,at));
            assertSame(a,Herbarium.first(h,at,null,0,0,0));
            assertSame(a,Herbarium.first(null,at,f,0,0,0));
            assertEquals(f.at(h,9,1,3),Herbarium.target(f,h,0));
            long packet=seed(0,a,2);
            assertEquals(f.well(h),Herbarium.target(f,h,packet));
            long filling=draw(packet,a);
            assertSame(a,Herbarium.first(null,at,null,filling,0,0));
            assertEquals(f.pot(h).above(),Herbarium.target(f,h,filling));
            long bud=plant(filling,a,0);
            assertEquals(f.pot(h).above(),Herbarium.target(f,h,bud));
            assertSame(a,Herbarium.first(null,at,null,bud,a.road.bit,0));
        }
    }
    @Test void onlyVoicesActuallyEncounteredAreInTheBook(){
        var b=new dev.wildercord.folk.VisitorBook(java.util.List.of("other/1=1","canal/-1=2","canal/3=0",
            "canal/0=1","canal/=3","canal/145=2","canal/999999999999999=1","canal/a=1"));
        assertTrue(Herbarium.met(b).isEmpty());
        for(var f:Gardener.ALL)b=b.with("canal/"+f.id(),1);
        var all=Herbarium.met(b.with("canal/24",2));
        assertEquals(144,all.size());
        assertEquals(24,all.getFirst());
        assertEquals(144,all.get(1));
        assertEquals(1,all.getLast());
    }
}
