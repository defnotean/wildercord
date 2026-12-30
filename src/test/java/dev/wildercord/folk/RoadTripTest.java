package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.RoadTrip.*;
import static org.junit.jupiter.api.Assertions.*;

final class RoadTripTest {
    @Test void walkCanStepOntoThePlannedBlockButNotLeaveForAnotherWorkplace(){
        var counter=new BlockPos(13,169,10);
        assertTrue(RoadTrail.toward(counter,counter));
        assertTrue(RoadTrail.toward(counter,counter.above()));
        assertFalse(RoadTrail.toward(counter,counter.above(2)));
        assertFalse(RoadTrail.toward(counter,new BlockPos(8,170,8)));
        assertFalse(RoadTrail.toward(null,counter));
        assertFalse(RoadTrail.clearedDoor(RoadTrail.Stop.INN,counter,counter.south()));
        assertTrue(RoadTrail.clearedDoor(RoadTrail.Stop.INN,counter,counter));
        assertTrue(RoadTrail.clearedDoor(RoadTrail.Stop.WAGON,counter,counter.south()));
        assertFalse(RoadTrail.atCounter(counter,counter.north(),169.5));
        assertFalse(RoadTrail.atCounter(counter,counter,169.5));
        assertTrue(RoadTrail.atCounter(counter,counter,169.0625));
        assertTrue(RoadTrail.atCounter(counter,counter,169));
    }
    @Test void anOldRunnerOnlyNeedsTheLastFractionOfHeadroom(){
        assertFalse(RoadSill.needsRoom(1.95,0));
        assertFalse(RoadSill.needsRoom(1.8,.0625));
        assertTrue(RoadSill.needsRoom(1.95,.0625));
        assertFalse(RoadSill.needsRoom(1.95,.125));
        assertFalse(RoadSill.needsRoom(2.04,.0625));
    }
    @Test void aBenchOwnsTheLastStepOnlyWhileTheWorkerIsAvailable(){
        var visit=RoadTrip.begin(GUEST,"netweaver",LEVEL,HOME,HOME.east(),HOME.east(2),Place.TABLE,Activity.BENCH,15,false);
        assertTrue(visit.tending(15,true,false));
        assertTrue(visit.move(Leg.HERE,19).tending(20,true,false));
        assertTrue(visit.move(Leg.MAKING,30).tending(31,true,false));
        assertFalse(visit.tending(17,false,false));
        assertFalse(visit.tending(17,true,true));
        assertFalse(visit.tending(visit.expires(),true,false));
        assertFalse(visit.tending(14,true,false));
        assertFalse(visit.move(Leg.BACK,40).tending(41,true,false));
        assertFalse(RoadTrip.begin(GUEST,"netweaver",LEVEL,HOME,HOME.east(),HOME.east(2),
            Place.TABLE,Activity.PICNIC,15,false).tending(17,true,false));
    }
    @Test void theTentMayLeaveOnlyAnEndOfTheBenchAccessible(){
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var across=side.getClockWise();
            var centre=HOME.relative(side,3);
            var logs=java.util.Set.of(centre,centre.relative(across),centre.relative(across,-1));
            for(var at:logs){
                assertTrue(RoadSurvey.assay(at,logs::contains,HOME::equals));
                assertFalse(RoadSurvey.assay(at,logs::contains,p->false));
                assertFalse(RoadSurvey.assay(at,p->logs.contains(p) && !centre.equals(p),HOME::equals));
                assertFalse(RoadSurvey.assay(at,logs::contains,HOME.relative(side)::equals));
            }
            assertFalse(RoadSurvey.assay(centre.relative(across,2),p->true,HOME::equals));
        }
    }
    @Test void theCopperCapDistinguishesThePavilionFromLooseLogs(){
        var top=dev.wildercord.world.dungeons.Joinery.RUSSET;
        assertTrue(RoadSurvey.teachingPost(Blocks.CHERRY_LOG,Blocks.CHERRY_LOG,Blocks.CHERRY_LOG));
        assertTrue(RoadSurvey.teachingPost(Blocks.MANGROVE_LOG,Blocks.MANGROVE_LOG,top));
        assertFalse(RoadSurvey.teachingPost(Blocks.MANGROVE_LOG,Blocks.AIR,top));
        assertFalse(RoadSurvey.teachingPost(Blocks.MANGROVE_LOG,Blocks.MANGROVE_LOG,Blocks.AIR));
        assertFalse(RoadSurvey.teachingPost(Blocks.OAK_LOG,Blocks.OAK_LOG,top));
    }

    private static final UUID PERSON=new UUID(9,8),GUEST=new UUID(3,4);
    private static final String LEVEL="minecraft:overworld";
    private static final BlockPos HOME=new BlockPos(-182,67,33);
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private RoadTrip go(Activity activity){
        return RoadTrip.begin(GUEST,"miller",LEVEL,HOME,HOME.north(5),HOME.north(6),
            activity==Activity.BENCH?Place.TABLE:Place.RIVER,activity,103,activity==Activity.WALK);
    }

    private void save(RoadTrip trip){
        var data=RoadTrip.CODEC.encodeStart(JsonOps.INSTANCE,trip).getOrThrow();
        assertEquals(trip,RoadTrip.CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        assertTrue(trip.fits("miller",LEVEL));
        assertFalse(trip.fits("factor",LEVEL));
        assertFalse(trip.fits("miller","minecraft:the_nether"));
        data.getAsJsonObject().addProperty("leg","FORGED");
        assertTrue(RoadTrip.CODEC.parse(JsonOps.INSTANCE,data).error().isPresent());
    }

    @Test void noShortcutsBeforeArrivalAndNoReplayingCompletedStops(){
        for(var activity:Activity.values()){
            var first=go(activity);
            save(first);
            assertFalse(first.accepts(PERSON,104));
            assertFalse(first.accepts(GUEST,102));
            assertFalse(first.accepts(GUEST,first.expires()));
            assertSame(first,first.move(Leg.HERE,first.expires()));
            assertSame(first,first.move(Leg.HERE,101));
            assertSame(first,first.move(Leg.EATING,104));
            assertSame(first,first.move(Leg.MAKING,104));
            var visit=first.move(Leg.HERE,200);
            save(visit);
            assertEquals(Leg.HERE,visit.leg());
            assertNotEquals(id(activity),visit.memory());
            assertEquals("road.miller."+id(activity)+"."+id(visit.place()),visit.memory());
            assertSame(visit,visit.move(Leg.OUT,210));
            var active=switch(activity){
                case BENCH -> visit.move(Leg.MAKING,211);
                case PICNIC -> visit.move(Leg.EATING,211);
                case WALK -> visit;
            };
            assertEquals(activity==Activity.BENCH,active.leg()==Leg.MAKING);
            assertEquals(activity==Activity.PICNIC,active.leg()==Leg.EATING);
            if(activity!=Activity.BENCH)assertSame(visit,visit.move(Leg.MAKING,212));
            if(activity!=Activity.PICNIC)assertSame(visit,visit.move(Leg.EATING,212));
            save(active);
            var home=active.move(Leg.BACK,390);
            save(home);
            assertFalse(home.accepts(GUEST,394));
            assertSame(home,home.move(Leg.HERE,411));
            assertEquals(390+HOMEWARD,home.expires());
            assertEquals(first.expires()+HOMEWARD,first.move(Leg.BACK,first.expires()+67).expires());
        }
        assertFalse(RoadTrip.begin(GUEST,"miller",LEVEL,HOME,HOME.east(17),HOME.east(18),
            Place.SKY,Activity.WALK,0,false).fits("miller",LEVEL));
        assertFalse(RoadTrip.begin(GUEST,"miller",LEVEL,HOME,HOME,HOME.south(7),
            Place.TABLE,Activity.BENCH,0,false).fits("miller",LEVEL));
    }

    @Test void partnerAndDateArePrivateAndBounded(){
        var path=go(Activity.WALK);
        var pair=new Appointment(PERSON,path.started(),path.expires());
        var data=Appointment.CODEC.encodeStart(JsonOps.INSTANCE,pair).getOrThrow();
        assertEquals(pair,Appointment.CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        assertTrue(pair.forWorker(PERSON,path,150));
        assertFalse(pair.forWorker(GUEST,path,150));
        assertFalse(pair.forWorker(PERSON,path,path.expires()));
        assertFalse(new Appointment(PERSON,106,path.expires()).forWorker(PERSON,path,150));
        for(long clock:List.of(-1L,0L,21L,23999L,24000L,71000001L)){
            var date=RoadCall.morning(PERSON,GUEST,"miller",LEVEL,clock);
            assertEquals(0,Math.floorMod(date.dawn(),24000));
            assertTrue(date.dawn()>clock && date.dawn()<=clock+24000);
            assertFalse(date.ready(clock));
            assertTrue(date.ready(date.dawn()));
            assertTrue(date.ready(date.dawn()+5999));
            assertFalse(date.ready(date.until()));
            var json=RoadCall.CODEC.encodeStart(JsonOps.INSTANCE,date).getOrThrow();
            assertEquals(date,RoadCall.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        }
    }

    @Test void sixteenDifferentProjectsHaveOrdinaryIngredients(){
        var results=new HashSet<>();
        for(var role:RoadHand.values()){
            var job=RoadCraft.forHand(role);
            assertTrue(results.add(job.output()),role.id);
            assertTrue(job.count()>0 && !job.parts().isEmpty());
            for(var part:job.parts()){
                assertTrue(part.cost()>0 && part.cost()<=9);
                assertNotSame(Items.AIR,part.material());
            }
        }
        assertEquals(16,results.size());
        var grain=RoadCraft.forHand(RoadHand.MILLER);
        assertSame(Items.BREAD,grain.output());
        assertEquals(List.of(new RoadCraft.Part(Items.WHEAT,3)),grain.parts());
        assertEquals(List.of(new RoadCraft.Part(Items.APPLE,1),new RoadCraft.Part(Items.BREAD,1)),RoadCraft.FOOD);
    }

    @Test void translatedLinesFollowTheActualTrade() throws Exception {
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        for(String action:List.of("mark","opening","aside","answer","meal","step","finish","recognize","invite")){
            var lines=new HashSet<String>();
            for(var role:RoadHand.values()){
                String key="company.wildercord."+role.id+"."+action;
                assertTrue(lang.has(key),key);
                String line=lang.get(key).getAsString();
                assertTrue(lines.add(line) && !line.isBlank() && line.length()<=240,key);
            }
        }
        for(var place:Place.values()){
            assertTrue(lang.has("company.wildercord.place."+id(place)));
            if(place!=Place.TABLE)assertTrue(lang.has("company.wildercord.arrived."+id(place)));
        }
    }
}
