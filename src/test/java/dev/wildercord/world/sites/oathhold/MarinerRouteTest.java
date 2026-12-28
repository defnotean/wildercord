package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LampBook.*;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.*;
import static org.junit.jupiter.api.Assertions.*;

class MarinerRouteTest {
    @BeforeAll static void bootstrap(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void allPrintedStopsLeadToDifferentAddresses(){
        var codes=new HashSet<Integer>();
        var keys=new HashSet<String>();
        var addresses=new HashSet<BlockPos>();
        assertEquals(16,COINS.size());
        assertEquals(27,ALL.size());
        assertEquals(java.util.List.of(BELLS,CREWS,FEATHER,WINDOWS,KOI,TILT,GLOVES,DOGS),STREET);
        for(var r:ALL){
            assertTrue(keys.add(r.key));
            assertTrue(codes.add(r.code));
            assertEquals(r,byCode(r.code));
            assertTrue(r.size>0 && r.size<=31);
            assertEquals(-1,focus(new MarinerChart.Pin(r,-1).push(mark(0,0))));
            for(int j=0;j<r.size;j++){
                var stop=r.stop(j,0);
                var p=stop.local();
                assertTrue(addresses.add(p),r+" duplicate address "+p);
                boolean drum=r==BELLS && j>=4 && j<12;
                int limit=drum?OathholdOrigin.OUTER_WALL_R+2:952;
                assertTrue(Math.abs(p.getX())<=limit && Math.abs(p.getZ())<=limit);
                assertTrue(drum?p.getY()==29:p.getY()>=-6 && p.getY()<=17);
                assertFalse(stop.name().isBlank() || stop.hint().isBlank());
                assertTrue(stop.hint().length()<=165,stop.hint());
                assertFalse(stop.done(),stop.name());
            }
            assertThrows(IndexOutOfBoundsException.class,()->r.stop(-1,0));
            assertThrows(IndexOutOfBoundsException.class,()->r.stop(r.size,0));
        }
        assertEquals(262,addresses.size());
    }
    @Test void chartAndRegisterShareOneBirdAndKeepTheLettersAndWind(){
        for(int sent=0;sent<=SENT;sent++){
            int book=turn(SEEN|sent);
            for(var r:ALL)for(int i=-1;i<r.size;i++){
                var pin=new MarinerChart.Pin(r,i);
                int code=pin.push(mark(book,5));
                assertEquals(pin,MarinerChart.pin(code));
                assertEquals(i<0?r.suggest(0):i,pin.index(0));
                assertEquals(book,mark(code,-1));
                assertEquals(-1,focus(code));
                assertEquals(sent,code&SENT);
                assertEquals(Integer.bitCount(sent),number(code));
                assertTrue(quiet(code));
                assertEquals(wind(book),wind(code));
                assertNull(MarinerChart.pin(mark(code,3)));
                assertEquals(3,focus(mark(code,3)));
                assertEquals(pin,MarinerChart.pin(seal(code,2,SENT)));
            }
        }
        assertEquals(new MarinerChart.Pin(BOAT,-1),MarinerChart.pin(15<<16));
        assertNull(MarinerChart.pin(15<<16|18<<20));
        assertEquals(new MarinerChart.Pin(BASKET,-1),MarinerChart.pin(1<<26));
        assertEquals(new MarinerChart.Pin(SUPPER,-1),MarinerChart.pin(1<<26|1<<16));
        assertEquals(new MarinerChart.Pin(SUPPER,15),MarinerChart.pin(1<<26|1<<16|16<<20));
        assertNull(MarinerChart.pin(1<<26|1<<16|17<<20));
        assertEquals(new MarinerChart.Pin(POST,-1),MarinerChart.pin(1<<26|2<<16));
        assertEquals(new MarinerChart.Pin(POST,7),MarinerChart.pin(1<<26|2<<16|8<<20));
        assertNull(MarinerChart.pin(1<<26|2<<16|9<<20));
        assertEquals(new MarinerChart.Pin(BELLS,-1),MarinerChart.pin(1<<26|3<<16));
        assertEquals(new MarinerChart.Pin(CREWS,4),MarinerChart.pin(1<<26|4<<16|5<<20));
        assertEquals(new MarinerChart.Pin(FEATHER,2),MarinerChart.pin(1<<26|5<<16|3<<20));
        assertEquals(new MarinerChart.Pin(WINDOWS,-1),MarinerChart.pin(1<<26|6<<16));
        assertEquals(new MarinerChart.Pin(KOI,4),MarinerChart.pin(1<<26|7<<16|5<<20));
        assertNull(MarinerChart.pin(1<<26|7<<16|6<<20));
        assertEquals(new MarinerChart.Pin(TILT,-1),MarinerChart.pin(1<<26|8<<16));
        assertEquals(new MarinerChart.Pin(TILT,8),MarinerChart.pin(1<<26|8<<16|9<<20));
        assertNull(MarinerChart.pin(1<<26|8<<16|10<<20));
        assertEquals(new MarinerChart.Pin(WILD,-1),MarinerChart.pin(1<<26|9<<16));
        assertEquals(new MarinerChart.Pin(WILD,5),MarinerChart.pin(1<<26|9<<16|6<<20));
        assertNull(MarinerChart.pin(1<<26|9<<16|7<<20));
        assertEquals(new MarinerChart.Pin(GLOVES,-1),MarinerChart.pin(1<<26|10<<16));
        assertEquals(new MarinerChart.Pin(GLOVES,4),MarinerChart.pin(1<<26|10<<16|5<<20));
        assertNull(MarinerChart.pin(1<<26|10<<16|6<<20));
        assertEquals(new MarinerChart.Pin(DOGS,-1),MarinerChart.pin(1<<26|11<<16));
        assertEquals(new MarinerChart.Pin(DOGS,6),MarinerChart.pin(1<<26|11<<16|7<<20));
        assertNull(MarinerChart.pin(1<<26|11<<16|8<<20));
        assertNull(MarinerChart.pin(1<<26|12<<16));
        assertNull(MarinerChart.pin(1<<26|13<<20));
        assertNull(MarinerChart.pin(1<<26|1<<25|3<<20));
        assertEquals(new MarinerChart.Pin(BASKET,11),MarinerChart.pin(1<<26|12<<20));
        assertNull(MarinerChart.pin(MOTH.code<<16|31<<20));
        assertThrows(IllegalArgumentException.class,()->new MarinerChart.Pin(SAND,-2));
        assertThrows(IllegalArgumentException.class,()->new MarinerChart.Pin(SAND,16));
    }
    @Test void pinsOnTheReverseAreReservedForTheEightSchools(){
        for(int i=0;i<8;i++){
            var pin=new MarinerChart.Pin(COURT,i,true);
            assertEquals("map court "+(i+1)+" school",pin.command());
            int flags=turn(732);
            assertEquals(flags,mark(pin.push(flags),-1));
            assertEquals(pin,MarinerChart.pin(pin.push(flags)));
            var prior=new MarinerChart.Pin(SAND,i);
            assertEquals(prior,MarinerChart.pin(prior.push(pin.push(flags))));
            assertNull(MarinerChart.pin(prior.push(0)|(1<<25)));
            assertNull(MarinerChart.pin(mark(pin.push(flags),1)));
        }
        assertThrows(IllegalArgumentException.class,()->new MarinerChart.Pin(COURT,-1,true));
        assertThrows(IllegalArgumentException.class,()->new MarinerChart.Pin(COURT,8,true));
        assertThrows(IllegalArgumentException.class,()->new MarinerChart.Pin(BRASS,0,true));
        assertNull(MarinerChart.pin((1<<25)|(COURT.code<<16)));
        assertNull(MarinerChart.pin((1<<25)|(COURT.code<<16)|(10<<20)));
    }

    @Test void diveEitherBankFirstWithoutSkippingAnUncollectedPiece(){
        assertEquals(1,CHAIN.suggest(0));
        for(int s:new int[]{-1,1}){
            int base=s<0?0:6;
            int n=SoundingBook.ashore(0,s);
            assertEquals(base+2,CHAIN.suggest(n));
            for(int i:new int[]{2,0,1}){
                var f=LostSoundings.FINDS.get(base/2+i);
                assertEquals(f.at(),CHAIN.stop(base+2+i,n).local());
                assertFalse(CHAIN.stop(base+2+i,n).done());
                n=SoundingBook.recover(n,f);
                assertTrue(CHAIN.stop(base+2+i,n).done());
            }
            assertEquals(base+5,CHAIN.suggest(n));
            n=SoundingBook.ashore(n,s);
            assertEquals(s<0?7:1,CHAIN.suggest(n));
        }
        assertEquals(12,CHAIN.suggest(1023));
        assertTrue(CHAIN.stop(12,1023).done());
        assertEquals(Lifeline.BOX,SLEEVE.stop(SLEEVE.suggest(0),0).local());
        for(int n=0;n<16;n++){
            int next=SLEEVE.suggest(n);
            if(n==0)continue;
            if(!Lifeline.qualified(n)){
                assertEquals(3+Lifeline.next(n),next);
                assertEquals(new BlockPos(921,2,Lifeline.station(next-3)),SLEEVE.stop(next,n).local());
            }else{
                assertEquals(6,next);
                assertTrue(SLEEVE.stop(6,n).hint().contains("25 seconds"));
                assertTrue(SLEEVE.stop(6,16|n).hint().contains("45 seconds"));
            }
        }
    }

    @Test void followTheActualRecipientAndEachPanBeforeTheRoseGarden(){
        for(var hand:PostFolk.ALL){
            int n=CourierVoice.take(0,hand);
            var to=CourierVoice.to(n);
            assertEquals(hand.road().road(),MAIL.suggest(n));
            var p=MAIL.stop(MAIL.suggest(n),n);
            assertTrue(p.name().contains(to.name()));
            assertEquals(to.post().lx(),p.local().getX());
            assertEquals(to.post().lz(),p.local().getZ());
        }
        for(int i=0;i<6;i++){
            int meal=FamilySupper.order(0,i);
            for(int step=0;step<4;step++){
                assertEquals(i,TABLE.suggest(meal));
                var t=FamilySupper.next(meal);
                assertEquals(FamilySupper.pot(BlockPos.ZERO,CrewSeat.get(i+1).side(),t),TABLE.stop(i,meal).local());
                meal=FamilySupper.stir(meal,t);
            }
            assertEquals(12,TABLE.suggest(meal));
            assertTrue(TABLE.stop(i,meal).done());
            meal=FamilySupper.pack(meal);
            assertEquals(i+6,TABLE.suggest(meal));
            assertTrue(TABLE.stop(i+6,FamilySupper.give(meal,i,true)).done());
        }
    }

    @Test void keepTheRightFlagsAndHighBitsAtEveryCorner(){
        for(var f:SandFighter.ALL){
            var val=new SandCorner(0).choose(f,SandCard.LEAD).result(f,true);
            assertEquals(f.ordinal(),SAND.suggest(val.value()));
            assertFalse(SAND.stop(f.ordinal(),val.value()).done());
            assertTrue(SAND.stop(f.ordinal(),val.receive(f).value()).done());
        }
        for(int i=0;i<31;i++){
            var f=BarrowFolk.ALL.get(i*3);
            long n=BarrowBook.advance(0,f,1);
            assertEquals(i,CARTS.suggest(n));
            assertTrue(CARTS.stop(i,n).hint().contains(f.person(1).name()));
            assertTrue(CARTS.stop(i,BarrowBook.advance(n,f.person(1),3)).done());
        }
        for(int i=0;i<4;i++){
            for(int step=0;step<Towline.length(i);step++){
                int post=Towline.post(i,step);
                int n=(i+1)<<12 | (post+3)<<16;
                assertEquals(i,SAIL.suggest(n));
                assertEquals(Towline.place(BlockPos.ZERO,i,post),SAIL.stop(i,n).local());
            }
        }
        for(int i=0;i<8;i++){
            var cat=CatInTheBasket.ALL.get(i);
            assertEquals(i,CATS.suggest(NineLives.ask(0,cat)));
            var a=GardenStreet.ALL.get(i);
            long n=SeedBook.seed(0,a,1);
            assertEquals(i,GARDENS.suggest(n));
            assertEquals(a.bed(a.length()/2).well(BlockPos.ZERO),GARDENS.stop(i,n).local());
        }
        assertEquals(2,BRASS.suggest(3));
        assertEquals(3,BRASS.suggest(4));
        assertTrue(BRASS.stop(3,5).done());
        for(var f:Manifest.ALL){
            int n=(1<<16|1)*f.flag();
            assertEquals(f.ordinal(),VOYAGES.suggest(n));
            assertTrue(VOYAGES.stop(f.ordinal(),n|f.flag()<<8).done());
        }
    }
}
