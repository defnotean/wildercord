package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.MarinerChart.Pin;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.*;
import static org.junit.jupiter.api.Assertions.*;

class SatchelRoadsTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyPocketHasAPrintedAddress(){
        int count=0,walks=0,ships=0,blades=0,wings=0,arches=0,cloth=0,bells=0;
        var streets=new HashSet<GardenStreet>();
        assertEquals(List.of(new Pin(VOYAGES,-1)),SatchelRoads.forGift(Keepsake.SATCHEL));
        for(var gift:Keepsake.values()){
            if(gift==Keepsake.SATCHEL)continue;
            var row=SatchelRoads.forGift(gift);
            assertTrue(!row.isEmpty() && row.size()<=5,gift.id);
            assertEquals(1,row.stream().filter(p->p.route()==GARDENS).count());
            assertEquals(row.size(),new HashSet<>(row).size());
            for(var pin:row){
                count++;
                assertEquals(pin,MarinerChart.pin(pin.push(0)));
                assertFalse(pin.place(0).name().isBlank());
                switch(pin.route()){
                    case VOYAGES -> {
                        ships++;
                        var m=Manifest.ALL.get(pin.stop());
                        assertSame(gift,m.proof);
                        assertEquals(m.ship,pin.place(0).name());
                    }
                    case GARDENS -> {
                        walks++;
                        var s=GardenStreet.ALL.get(pin.stop());
                        streets.add(s);
                        assertEquals(s.name,pin.place(0).name());
                        assertEquals(1<<s.index(),GlassRoad.proof(gift.bit));
                    }
                    case SAND -> {
                        blades++;
                        var f=SandFighter.ALL.get(pin.stop());
                        assertEquals("master_"+f.school(),gift.source);
                        assertTrue(pin.place(0).name().startsWith(f.name));
                        assertTrue(row.contains(new Pin(BRASS,-1)));
                    }
                    case COURT -> {
                        arches++;
                        var hearing=Petition.ALL.get(pin.stop());
                        assertTrue(hearing.road.tokens.subList(0,2).contains(gift));
                        assertTrue(gift.source.startsWith("master_"));
                        assertTrue(hearing.title.equals(pin.place(0).name()));
                    }
                    case BELLS -> {
                        bells++;
                        var mould=BellMould.ALL.get(pin.stop());
                        assertSame(gift,mould.proof);
                        assertEquals(mould.die(),pin.place(0).local());
                    }
                    case WARDS -> {
                        cloth++;
                        assertEquals(Ward.printed(gift),pin.stop());
                        assertEquals(pin,row.getLast());
                        assertEquals(FourPillows.find(gift).gift(),gift);
                    }
                    case BRASS -> {
                        wings++;
                        assertTrue(gift.source.startsWith("master_"));
                        assertEquals("map brass",pin.command());
                        assertEquals(0,pin.index(0));
                        assertEquals(3,pin.index(4));
                    }
                    default -> fail(pin.command());
                }
            }
        }
        assertEquals(151,count);
        assertEquals(4,bells);
        assertEquals(45,cloth);
        assertEquals(16,arches);
        assertEquals(47,walks);
        assertEquals(8,streets.size());
        assertEquals(7,ships);
        assertEquals(16,blades);
        assertEquals(16,wings);
    }

    @Test void theFirstPaymentIsThePilotsActualCargo(){
        var flier=SatchelRoads.forGift(Keepsake.FLUTE).getFirst();
        var bell=SatchelRoads.forGift(Keepsake.COLLAR).getFirst();
        assertEquals(new PilotBook.Fee(Items.DIAMOND,6),PilotBook.fee(Manifest.ALL.get(flier.stop())));
        assertEquals(new PilotBook.Fee(Items.ENCHANTED_GOLDEN_APPLE,1),PilotBook.fee(Manifest.ALL.get(bell.stop())));
        for(var m:Manifest.ALL){
            assertTrue(PilotBook.fee(m).count()>0);
            assertNotSame(Items.AIR,PilotBook.fee(m).item());
        }
    }

    @Test void aChartStopAndTheGardenRecordHaveDifferentNumbering(){
        assertEquals(List.of(new Pin(VOYAGES,1),new Pin(GARDENS,5),new Pin(WARDS,3)),
            SatchelRoads.forGift(Keepsake.FLUTE));
        var seed=SatchelRoads.forGift(Keepsake.FLUTE).get(1);
        assertEquals("Kestrel Row",seed.place(0).name());
        assertEquals("map gardens 6",seed.command());
        assertEquals("The little boat",SatchelRoads.forGift(Keepsake.BELL).getFirst().place(0).name());
        assertEquals("map voyages 5",SatchelRoads.forGift(Keepsake.COLLAR).getFirst().command());
        assertEquals(List.of(new Pin(GARDENS,3),new Pin(SAND,11),new Pin(BRASS,-1),new Pin(COURT,2),new Pin(WARDS,11)),
            SatchelRoads.forGift(Keepsake.IRON));
    }
}
