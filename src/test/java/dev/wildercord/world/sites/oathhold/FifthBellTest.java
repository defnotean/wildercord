package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class FifthBellTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void ferrymanUsesTheMooringInTheNextChunkEvenAtNegativeCoordinates(){
        for(int x:new int[]{-17,-1,0,41})for(int z:new int[]{-4,0,3}){
            var c=new net.minecraft.world.level.ChunkPos(x,z);
            var q=SiteSearch.mooring(c,63);
            assertEquals(new BlockPos(x*16+17,64,z*16+17),q);
            assertEquals(x+1,q.getX()>>4);
            assertEquals(z+1,q.getZ()>>4);
        }
    }
    @Test void arrivalNamesTheActualMeansOfWakingEachEncounter(){
        assertTrue(BellMould.WREN.entrance().contains("Kiln Heartstone"));
        assertTrue(BellMould.MOTH.entrance().contains("Listening Belfry"));
        assertTrue(BellMould.LILY.entrance().contains("Crossing Bell"));
        assertTrue(BellMould.HERON.entrance().contains("storm and wind"));
    }
    @Test void fourDifferentWaysOutAndEveryLittleHammerGetsATurn(){
        var sites=new HashSet<String>();
        var gifts=new HashSet<String>();
        var sockets=new HashSet<BlockPos>();
        for(var b:BellMould.ALL){
            assertEquals(b.slot,b.ordinal());
            assertEquals(b.name(),b.house.name());
            assertEquals(b.founder().house(),b.house);
            assertEquals(BellFoundry.Role.FOUNDER,b.founder().job());
            assertTrue(sites.add(b.lair));
            assertTrue(gifts.add(b.proof.source));
            assertTrue(sockets.add(b.die()));
            assertTrue(sockets.add(b.lintel()));
            int hot=0,hits=0;
            for(int tick=0;tick<554;tick++){
                if(b.since(tick)==0){
                    hits++;
                    assertEquals(1,b.founder().tap(tick));
                }
                if(b.hot(tick))hot++;
                assertTrue(b.due(tick)<398 && b.due(tick)>=0);
                assertEquals(0,b.since(tick+b.due(tick)));
                assertEquals(b.hot(tick),b.hot(tick-554));
                assertEquals(b.hot(tick),b.hot(tick+554L*10000000L));
                assertEquals(4.5,FifthBell.age(((long)tick<<2)|b.slot,tick+4.5,b.slot));
                assertFalse(Double.isFinite(FifthBell.age(-1,tick,b.slot)));
            }
            assertEquals(2,hits);
            assertEquals(106,hot);
        }
        for(var g:GateLivery.ALL){
            var face=BellMould.face(g);
            assertEquals(g,BellMould.closest(face));
            assertTrue(sockets.add(face));
            assertTrue(sockets.add(BellMould.axle(g)));
            assertEquals(4,face.distSqr(BellMould.axle(g)));
        }
        assertEquals(24,sockets.size());
    }

    @Test void noTurnsOutOfThinAir(){
        for(int i=0;i<256;i++)for(int mask=0;mask<16;mask++){
            long record=0;
            for(var b:BellMould.ALL)if((mask&b.cut())!=0)record|=b.proof.bit;
            int available=i&mask&~(i>>4)&15;
            var next=FifthBell.next(i,record);
            if(available==0)assertNull(next);
            else assertEquals(Integer.lowestOneBit(available),next.cut());
            for(var b:BellMould.ALL){
                int n=b.cast(i,record,5);
                if((available&b.cut())!=0){
                    assertEquals(2,b.mark(n));
                    assertEquals(1+FifthBell.voices(i),FifthBell.voices(n));
                    assertEquals(b.right,b.detail(n));
                }else assertEquals(i,n);
                assertEquals(n,b.cast(n,record,4));
            }
        }
    }

    @Test void twentyFourOrdersAndAllEightyOnePossibleHistories(){
        var scores=new HashSet<Integer>();
        for(var a:BellMould.ALL)for(var b:BellMould.ALL)if(a!=b)
            for(var c:BellMould.ALL)if(c!=a && c!=b)
                for(var d:BellMould.ALL)if(d!=a && d!=b && d!=c){
                    for(int i=0;i<81;i++){
                        int n=0;
                        for(var m:List.of(a,b,c,d)){
                            assertFalse(FifthBell.open(FifthBell.fit(n,FifthBell.KEY)));
                            int choice=i/(int)pow(3,m.slot)%3;
                            n=m.cast(n|m.cut(),m.proof.bit,choice+3);
                            assertEquals(choice,m.mark(n));
                        }
                        assertEquals(4,FifthBell.voices(n));
                        int key=FifthBell.fit(n,FifthBell.KEY),latch=FifthBell.fit(n,FifthBell.LATCH);
                        assertTrue(FifthBell.open(key));
                        assertEquals(n,FifthBell.fit(n,0));
                        assertEquals(latch,FifthBell.fit(latch,FifthBell.KEY));
                        assertEquals(key,FifthBell.fit(key,FifthBell.LATCH));
                        assertNotEquals(FifthBell.after(key),FifthBell.after(latch));
                        for(var m:BellMould.ALL){
                            assertEquals(i/(int)pow(3,m.slot)%3,m.mark(n));
                            assertEquals(m.detail(latch),m.detail(key));
                            assertEquals(n,m.cast(n,-1L,4));
                        }
                        scores.add(n);
                    }
                }
        assertEquals(81,scores.size());
    }

    @Test void personalCallUsesElapsedTicksAndNeverTheDaylightClock(){
        int n=0xff,open=FifthBell.fit(n,FifthBell.LATCH);
        assertEquals(4800,WatchCall.remaining(0,0,n));
        assertEquals(1,WatchCall.remaining(4810,11,n));
        assertEquals(0,WatchCall.remaining(4811,11,n));
        assertEquals(0,WatchCall.remaining(0,-1,n));
        assertEquals(0,WatchCall.remaining(3501,1101,open));
        assertEquals(1,WatchCall.remaining(3500,1101,open));
        assertEquals(12,WatchCall.range(n));
        assertEquals(18,WatchCall.range(open));
    }
}
