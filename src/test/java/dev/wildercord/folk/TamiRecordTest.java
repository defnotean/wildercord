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
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.TamiRecord.*;
import static dev.wildercord.folk.TamiRecord.Kind.*;
import static dev.wildercord.folk.TamiRecord.Supply.*;
import static org.junit.jupiter.api.Assertions.*;

final class TamiRecordTest {
    private static final BlockPos BED=new BlockPos(-51,76,40),DOOR=BED.offset(780,-13,172);
    private static final Friend COURIER=new Friend(new UUID(81,2),"Orla Red"),
        COOK=new Friend(new UUID(82,3),"Fern Weir"),OTHER=new Friend(new UUID(83,4),"Orla Red");

    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static TamiRecord active(Kind kind){
        return draw(BED,kind,true).witness(DOOR,COURIER)
            .tap(DOOR,2,80).tap(DOOR,1,110).fit(DOOR,COOK,5,140);
    }

    @Test void oneDoorBothFacesAndTwoDifferentPeople(){
        var sketch=draw(BED,SHELTER,false);
        assertSame(sketch,sketch.tap(DOOR,1,42));
        var job=sketch.witness(DOOR,COURIER);
        assertSame(job,job.witness(DOOR.east(),OTHER));
        assertSame(job,job.tap(DOOR.above(),1,44));
        assertSame(job,job.tap(DOOR,3,44));
        assertSame(job,job.fit(DOOR,COOK,4,57));
        var half=job.tap(DOOR,1,62);
        assertSame(half,half.tap(DOOR,2,63));
        assertSame(half,half.tap(DOOR,1,97));
        assertSame(half,half.fit(DOOR,COOK,4,88));
        var ready=half.tap(DOOR,2,122);
        assertSame(ready,ready.fit(DOOR,COURIER,4,144));
        assertSame(ready,ready.fit(DOOR.west(),COOK,4,144));
        var promised=ready.fit(DOOR,COOK,4,144);
        assertTrue(promised.live());
        assertSame(promised,promised.fit(DOOR,OTHER,5,280));
        assertSame(promised,promised.report(BED.south(7)));
        assertTrue(promised.report(BED).reported());
    }

    @Test void theMessengerStepsOutOfTheLineOfTravelOnlyOnTheirOwnLanding(){
        var here=Vec3.atBottomCenterOf(DOOR);
        for(var in:Direction.Plane.HORIZONTAL){
            var step=new Vec3(in.getStepX(),0,in.getStepZ());
            var across=new Vec3(-step.z,0,step.x);
            assertTrue(TamiDoor.obstructs(in,here.subtract(step.scale(2)),DOOR));
            assertTrue(TamiDoor.obstructs(in,here.add(step).add(across.scale(.6)),DOOR));
            assertFalse(TamiDoor.obstructs(in,here.add(0,4,0),DOOR));
            assertFalse(TamiDoor.obstructs(in,here.add(step.scale(2)),DOOR));
            assertFalse(TamiDoor.obstructs(in,here.add(across.scale(1.7)),DOOR));
        }
    }
    @Test void frontAndHallAreGeometricInEveryRotation(){
        var here=Vec3.atBottomCenterOf(DOOR);
        for(var in:Direction.Plane.HORIZONTAL){
            var step=new Vec3(in.getStepX(),0,in.getStepZ());
            assertEquals(1,TamiDoor.side(in,here.subtract(step.scale(2)),DOOR));
            assertEquals(2,TamiDoor.side(in,here.add(step.scale(2)),DOOR));
            for(var off:List.of(step.scale(.25),step.scale(4),step.add(0,1.3,0),
                    step.add(in.getStepZ()*1.7,0,in.getStepX()*1.7)))
                assertEquals(0,TamiDoor.side(in,here.add(off),DOOR));
        }
    }

    @Test void anotherJobAndAnotherCounterCannotIssueSupplies(){
        for(var kind:Kind.values()){
            var job=active(kind);
            for(var pay:Supply.values()){
                assertSame(job,job.issue(OTHER.id(),pay,false,5,333));
                assertSame(job,job.issue(COOK.id(),pay,false,5,10));
                var next=job.issue(COOK.id(),pay,false,5,333);
                assertEquals(kind==pay.kind,next!=job);
            }
        }
    }

    @Test void neitherSunriseNorTimeAloneDoublesAClaim(){
        var job=active(STEP).issue(COOK.id(),REINS,false,7,520);
        assertFalse(job.ready(7,5800));
        assertFalse(job.ready(8,1700));
        assertFalse(job.ready(6,3400));
        assertTrue(job.ready(8,1720));
        assertSame(job,job.issue(COOK.id(),COMPASS,true,7,2800));
        assertEquals(COMPASS,job.issue(COOK.id(),COMPASS,true,8,1720).last().orElseThrow().supply());
    }

    @Test void onePrepaidShareSurvivesLaterOrdersAndCannotBeClaimedByANamesake(){
        var meal=active(STEP).issue(COOK.id(),COMPASS,true,7,999);
        assertSame(meal,meal.thank(OTHER.id(),8,2540));
        assertSame(meal,meal.thank(COURIER.id(),7,2540));
        var food=meal.issue(COOK.id(),REINS,false,9,4500);
        assertTrue(food.due(9,4501));
        assertEquals(COMPASS,food.parcel().orElseThrow().gift().supply());
        var paid=food.thank(COURIER.id(),10,4601);
        assertNotSame(food,paid);
        assertFalse(paid.due(12,6800));
        assertSame(paid,paid.thank(COURIER.id(),12,6800));
        assertSame(paid,paid.issue(COOK.id(),REINS,true,11,6600));
        assertNotSame(paid,paid.issue(COOK.id(),REINS,false,11,6600));
    }

    @Test void reloadPreservesEvidenceAndRejectsMissingSteps(){
        var draft=draw(BED,LINE,false);
        var half=draft.witness(DOOR,COURIER).tap(DOOR,2,80);
        var made=active(LINE).issue(COOK.id(),FLARES,true,4,981);
        for(var order:List.of(draft,half,active(LINE),made,made.thank(COURIER.id(),10,4820).report(BED))){
            var data=CODEC.encodeStart(JsonOps.INSTANCE,order).getOrThrow();
            assertEquals(order,CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        }
        var missing=CODEC.encodeStart(JsonOps.INSTANCE,made).getOrThrow().getAsJsonObject();
        missing.remove("last");
        assertTrue(CODEC.parse(JsonOps.INSTANCE,missing).error().isPresent());
        var forgery=CODEC.encodeStart(JsonOps.INSTANCE,made).getOrThrow().getAsJsonObject();
        forgery.getAsJsonObject("inn").addProperty("sides",1);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,forgery).error().isPresent());
    }

    @Test void allThreeChoicesAndEveryParcelHaveDistinctResponses()throws Exception{
        var lang=JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var all=new HashSet<String>();
        for(var k:Kind.values())for(String line:List.of("role","choose","plan","cost","fit","start","later","bow","up","share"))
            assertTrue(all.add(lang.get("company.wildercord.latch."+line+"."+k.id()).getAsString()));
        for(var s:Supply.values())for(String line:List.of("name","recipe","take","thanks","after","note"))
            assertTrue(all.add(lang.get("company.wildercord.latch."+line+"."+s.id()).getAsString()));
    }
}
