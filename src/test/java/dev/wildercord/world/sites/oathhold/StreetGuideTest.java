package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FestivalStage.*;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.*;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;
import static org.junit.jupiter.api.Assertions.*;

class StreetGuideTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void aVoiceFollowsTheNearestDrumAndAStaticPinNeverMoves(){
        for(var b:BellMould.ALL)for(var g:GateLivery.ALL){
            long proof=b.proof.bit;
            var drum=BellMould.face(g);
            long seen=StreetGuide.bells(0,proof,drum);
            assertEquals(b.slot,BELLS.suggest(seen));
            var pinned=new MarinerChart.Pin(BELLS,b.slot);
            var moving=new MarinerChart.Pin(BELLS,-1);
            assertEquals(b.die(),moving.place(seen).local());
            long first=StreetGuide.bells(b.cut(),0,drum);
            assertTrue(moving.place(first).hint().contains(b.boss));
            long ready=StreetGuide.bells(b.cut(),proof,drum.offset(11,-26,-4));
            assertEquals(drum,moving.place(ready).local());
            assertEquals(b.die(),pinned.place(ready).local());
            assertFalse(pinned.place(ready).done());
            assertTrue(moving.place(ready).hint().contains(b.house.title));
            assertEquals("0 / 5",BELLS.tally(ready));
            long voice=StreetGuide.bells(b.cast(b.cut(),proof,4),proof,drum);
            assertEquals("1 / 5",BELLS.tally(voice));
            assertTrue(pinned.place(voice).done());
            assertNotEquals(b.slot,moving.index(voice));
        }
        for(int n:new int[]{0xff,0xff|FifthBell.KEY,0xff|FifthBell.LATCH}){
            assertEquals(12,BELLS.suggest(n));
            var q=BELLS.stop(12,n);
            assertEquals(FifthBell.open(n),q.done());
            assertEquals(n==255?"4 / 5":"5 / 5",BELLS.tally(n));
            assertTrue(q.name().contains("Nessa"));
        }
    }

    @Test void helpersGiveActualAddressesForWorkAndRememberWhoSigned(){
        int n=0;
        for(var g:Outfit.ALL){
            assertEquals(g.ordinal(),CREWS.suggest(n));
            for(int j=0;j<6;j++){
                var f=g.member(j);
                n=MusterBook.name(n,f);
                var stop=CREWS.stop(g.ordinal(),n);
                assertEquals(g.desk(),stop.local());
                assertTrue(stop.hint().contains(f.name()));
                assertFalse(stop.done());
                int job=n|(g.ordinal()+1)<<21;
                var at=CREWS.stop(CREWS.suggest(job),job);
                assertEquals(g==Outfit.WAKE?StreetGuide.ANVIL:StreetGuide.BOARD,at.local());
                assertTrue(at.hint().toLowerCase(java.util.Locale.ROOT).contains(switch(g){
                    case WAKE -> "six blows";case ROSE -> "poppies";case DANDELION -> "cobwebs";
                }));
            }
            for(int k=0;k<3;k++)n=earn(n,g,g.first.id);
            assertTrue(CREWS.stop(g.ordinal(),n).done());
        }
        assertEquals("9 / 9",CREWS.tally(n));
        assertEquals("9 / 9",CREWS.tally(spend(n,Outfit.DANDELION)));
    }

    @Test void winnersWhoHaveNotMetIvyAlwaysSeeTheDancersBeforeAPerfectRematch(){
        var moving=new MarinerChart.Pin(FEATHER,-1);
        assertEquals(copper(false,0),moving.place(0).local());
        assertEquals(copper(true,0),moving.place(GAME).local());
        assertEquals(0,moving.index(LION));
        int won=GAME|LION;
        assertEquals(2,moving.index(won));
        assertFalse(moving.place(won).done());
        assertEquals(0,moving.index(won|TOLD));
        assertEquals(1,moving.index(won|TOLD|STAR));
        int n=won|TOLD|STAR|MOON;
        assertEquals(2,moving.index(n));
        assertTrue(moving.place(n).hint().contains("minute"));
        assertEquals("3 / 3",FEATHER.tally(n));
    }

    @Test void theChartFollowsBothHalvesOfTheSong(){
        for(int s:new int[]{-1,1}){
            var m=MoonThief.read(null);
            var pin=new MarinerChart.Pin(KOI,-1);
            assertEquals(MoonScale.cup(-1),pin.place(0).local());
            assertEquals(MoonScale.cup(-s),pin.place(StreetGuide.carp(m.learn(s))).local());
            m=m.learn(-s).learn(s);
            for(int i=0;i<4;i++){
                assertEquals(2,pin.index(StreetGuide.carp(m)));
                assertEquals((i+2)+" / 8",KOI.tally(StreetGuide.carp(m)));
                m=m.visit(net.minecraft.resources.Identifier.parse("water"+i));
            }
            int ink=StreetGuide.carp(m);
            assertEquals(s>0?4:3,pin.index(ink));
            assertEquals("6 / 8",KOI.tally(ink));
            int once=StreetGuide.carp(m.sing(s));
            assertEquals(s<0?4:3,pin.index(once));
            assertEquals("7 / 8",KOI.tally(once));
            int done=StreetGuide.carp(m.sing(s).sing(-s));
            for(int i=0;i<KOI.size;i++)assertTrue(KOI.stop(i,done).done());
            assertEquals("8 / 8",KOI.tally(done));
            assertEquals(MoonScale.cup(-s),pin.place(done).local());
        }
    }

    @Test void theGuardBorrowsFirstThenReturnsToSparAndToChangeSmiths(){
        var p=new MarinerChart.Pin(TILT,-1);
        assertEquals(7,p.index(0));
        int n=64;
        for(int i=0;i<6;i++){
            assertEquals(i,p.index(n));
            assertEquals(LanceClock.start(i),p.place(n).local());
            assertFalse(p.place(n).done());
            assertEquals(i+" / 8",TILT.tally(n));
            n=LionShield.record(n,i);
            assertTrue(TILT.stop(i,n).done());
        }
        assertEquals(6,p.index(n));assertEquals("Kit Pike",p.place(n).name());
        n=LionShield.request(n);
        assertEquals(7,p.index(n));assertEquals("7 / 8",TILT.tally(n));
        for(boolean f:new boolean[]{false,true}){
            n=LionShield.forge(n,f);
            assertEquals(f?7:8,p.index(n));
            assertEquals("8 / 8",TILT.tally(n));
            for(int i=0;i<9;i++)assertTrue(TILT.stop(i,n).done());
        }
    }

    @Test void evenTheLongestHintsStayWithinThePrintedCard(){
        for(var r:STREET)for(int i=0;i<r.size;i++){
            for(int n=0;n<=255;n++)for(int high=0;high<4;high++){
                long ink=n|(long)high<<21;
                var stop=r.stop(i,ink);
                assertTrue(stop.hint().length()<=165,stop.hint());
                assertEquals(stop.local(),r.stop(i,0).local());
            }
        }
    }

    @Test void theSwallowAlwaysBringsAnUnboundStudyHomeFirst(){
        var pin=new MarinerChart.Pin(WILD,-1);
        var page=CampBook.NEW.visit(WildCamp.FOX);
        assertEquals(4,pin.index(page.chart()));
        int j=0;
        for(var c:WildCamp.ALL.reversed()){
            page=page.trace(c,new BlockPos(1301,89,-413),net.minecraft.resources.Identifier.parse("minecraft:plains"));
            int n=page.chart();
            assertEquals(c.slot(),pin.index(n));
            var target=pin.place(n);
            var keeper=FieldHand.guide(c);
            var p=keeper.post();
            assertEquals(new BlockPos(p.lx(),p.ly(),p.lz()),target.local());
            assertTrue(target.hint().contains(keeper.name()));
            assertFalse(target.done());
            assertEquals(++j+" / 12",WILD.tally(n));
            page=page.print(c);
            assertTrue(WILD.stop(c.slot(),page.chart()).done());
            assertEquals(++j+" / 12",WILD.tally(page.chart()));
        }
        for(var c:WildCamp.ALL){
            var f=page.choose(c);
            assertEquals(c.slot(),pin.index(f.chart()));
            assertTrue(pin.place(f.chart()).hint().contains(c.gift));
            assertTrue(pin.place(f.fold(true).chart()).hint().contains("open"));
            for(int i=0;i<256;i++)assertTrue(WILD.stop(c.slot(),i+(i<<8)).hint().length()<=165);
        }
    }
    @Test void theOtherHalfCanComeFirst(){
        var pin=new MarinerChart.Pin(GLOVES,-1);
        var b=SecondHand.NEW;
        int boat=1<<CanalCrew.STONE_LOACH.ordinal();
        int boy=1<<(10+5);
        int keeper=1<<(4+5);
        assertEquals(0,pin.index(0));
        assertEquals(1,pin.index(StreetGuide.gloves(b.record(-1,3),0)));
        assertEquals(0,pin.index(StreetGuide.gloves(b.record(1,4),boy)));
        b=b.record(-1,4).record(1,3);
        assertEquals(2,pin.index(StreetGuide.gloves(b,0)));
        b=b.knot(SecondHand.RED);
        assertEquals(3,pin.index(StreetGuide.gloves(b,0)));
        assertEquals(3,pin.index(StreetGuide.gloves(b,boy)));
        assertEquals(4,pin.index(StreetGuide.gloves(b,boat)));
        int both=StreetGuide.gloves(b,boy|boat);
        assertEquals(both,StreetGuide.gloves(b,keeper|boat));
        assertEquals(2,pin.index(both));
        assertEquals("5 / 6",GLOVES.tally(both));
        assertFalse(GLOVES.stop(2,both).done());
        int news=StreetGuide.gloves(b.deliver(keeper|boat),boy|boat);
        assertEquals("6 / 6",GLOVES.tally(news));
        for(int i=0;i<GLOVES.size;i++)assertTrue(GLOVES.stop(i,news).done());
    }
}
