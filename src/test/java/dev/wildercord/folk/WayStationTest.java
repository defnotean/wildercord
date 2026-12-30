package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.WayFavor.*;
import static dev.wildercord.folk.WayRole.Duty;
import static org.junit.jupiter.api.Assertions.*;

final class WayStationTest {
    private static final UUID GUEST=new UUID(190,24),OTHER=new UUID(274,52);
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void tendingTheStoveMeansBesideItWithoutClimbingOnTop(){
        var floor=new net.minecraft.core.BlockPos(8,169,-2);
        var fire=floor.north();
        var spot=new WayStation(floor,fire,0);
        assertTrue(spot.arrived(net.minecraft.world.phys.Vec3.atBottomCenterOf(floor).add(0,.125,0)));
        assertFalse(spot.arrived(new net.minecraft.world.phys.Vec3(8.950313,170,-2.474953)));
        assertFalse(spot.arrived(net.minecraft.world.phys.Vec3.atBottomCenterOf(floor.below())));
        for(var duty:List.of(Duty.CRAFT,Duty.SETUP)){
            for(int spread=0;spread<=10;spread++){
                int front=WayStation.score(duty,floor,floor,floor,2,spread,false);
                int back=WayStation.score(duty,floor,fire.north(),floor,2,0,false);
                assertTrue(front<back);
                assertTrue(WayStation.score(duty,floor,fire.east(),floor,1,0,false)<front);
            }
        }
        assertTrue(WayStation.score(Duty.VISIT,floor,fire.north(),floor,2,0,false)
            <WayStation.score(Duty.VISIT,floor,floor,floor,2,0,false));
    }

    @Test void theLastStepIsNecessaryEvenOnAnUnfundedShift(){
        var floor=new net.minecraft.core.BlockPos(-1,169,5);
        var bench=new WayStation(floor,floor.east(),1);
        var stopped=new net.minecraft.world.phys.Vec3(-1.921,169,5.802);
        var edge=net.minecraft.world.phys.Vec3.atBottomCenterOf(floor).add(-.79,0,0);
        assertFalse(bench.arrived(stopped));
        assertTrue(bench.ready(Duty.VISIT,edge));
        for(var duty:List.of(Duty.CRAFT,Duty.SETUP)){
            assertFalse(bench.ready(duty,stopped));
            assertFalse(bench.ready(duty,edge));
            assertTrue(bench.ready(duty,net.minecraft.world.phys.Vec3.atBottomCenterOf(floor)));
        }
        assertEquals(-1,WayRole.HOSTESS.workplace(net.minecraft.resources.Identifier.withDefaultNamespace("cauldron")));
        assertTrue(WayRole.HOSTESS.workplace(net.minecraft.resources.Identifier.withDefaultNamespace("water_cauldron"))>=0);
    }

    @Test void aVisitorCanBreakTheMotionWithoutUndoingTheSewing(){
        var fingers=new WayLife.BenchWork();
        var guest=request(GUEST,"cairnkeeper",Phase.SUPPLIED,3770);
        for(int i=0;i<=7;i++)assertEquals(8*i,fingers.tend(guest,i*8));
        assertEquals(56,fingers.tend(guest,216));
        assertEquals(56,fingers.tend(guest,216));
        for(int i=1;i<=7;i++)assertEquals(56+8*i,fingers.tend(guest,216+8*i));
        assertEquals(112,fingers.done());
        assertEquals(0,fingers.tend(request(OTHER,"cairnkeeper",Phase.SUPPLIED,3770),280));
        assertEquals(0,fingers.tend(guest,288));
        assertEquals(8,fingers.tend(guest,296));
        assertEquals(0,fingers.tend(request(GUEST,"cairnkeeper",Phase.SUPPLIED,3771),304));
        fingers.clear();
        assertEquals(0,fingers.tend(guest,312));
    }

    @Test void benchReservationExpiresAndYieldsToDangerAndTrading(){
        assertTrue(WayLife.stay(63,64,true,false));
        assertFalse(WayLife.stay(64,64,true,false));
        assertFalse(WayLife.stay(71,64,true,false));
        assertFalse(WayLife.stay(63,64,true,true));
        assertFalse(WayLife.stay(63,64,false,false));
    }

    @Test void walkTheLastStepBeforeTakingTheTool(){
        var floor=new net.minecraft.core.BlockPos(4,169,-2);
        var tool=new WayStation(floor,floor.north(),1);
        var edge=new net.minecraft.world.phys.Vec3(3.5300483898922854,169.,-1.528134212024871);
        assertTrue(tool.inReach(edge));
        var mid=net.minecraft.world.phys.Vec3.atBottomCenterOf(floor);
        assertTrue(tool.arrived(mid.add(0,0,.86)));
        assertFalse(tool.inReach(mid.add(0,0,.86)));
        assertFalse(tool.inReach(mid.add(0,1,0)));
        assertTrue(tool.inReach(mid));
    }

    @Test void seventeenDistinctRolesKeepTheirPlaceInBothExistingRenderTables(){
        assertEquals(17,WayRole.ALL.length);
        int i=0;
        for(var r:LocalFolk.values())if(r!=LocalFolk.NONE)assertEquals(r.id,WayRole.ALL[i++].id);
        for(var r:HarborPerson.values())assertEquals(r.id,WayRole.ALL[i++].id);
        assertEquals(17,i);
        for(var r:WayRole.ALL){
            assertSame(r,WayRole.named(r.id));
            assertNotNull(RoadBook.job(r.id),r.id);
            assertNotSame(Items.AIR,r.supply);
            assertFalse(r.call(GUEST).isBlank());
            assertEquals(r.call(GUEST),r.call(new UUID(190,24)));
        }
        assertNull(WayRole.named("miller"));
    }

    @Test void differentPeopleTakeDifferentBreaksAndShelterChangesOnlyPublicErrands(){
        var needed=EnumSet.allOf(Duty.class);
        for(var job:WayRole.ALL){
            var seen=EnumSet.noneOf(Duty.class);
            int separate=0;
            for(int now=-2400;now<7*24000;now+=127){
                var plan=job.duty(GUEST,now,66,49,false);
                var wet=job.duty(GUEST,now,66,49,true);
                seen.add(plan);
                seen.add(wet);
                if(plan==Duty.CALL || plan==Duty.VISIT)assertEquals(Duty.COVER,wet);
                else assertEquals(plan,wet);
                if(job.duty(OTHER,now,66,49,false)!=plan)separate++;
            }
            assertEquals(needed,seen,job.id);
            assertTrue(separate>5,job.id);
        }
    }

    @Test void privateRefusalSurvivesTwoRoundTripsWithoutSpendingAnotherGuestsTurn(){
        var refusal=request(GUEST,"cook",Phase.DECLINED,2600);
        var task=request(OTHER,"cook",Phase.PROMISED,4800);
        var book=Book.EMPTY.change(refusal,2600).change(task,4800);
        assertSame(book,book.change(request(GUEST,"cook",Phase.SUPPLIED,5000),5000));
        for(int i=0;i<2;i++){
            var json=Book.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
            book=Book.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
            assertEquals(refusal,book.forGuest(GUEST));
            assertEquals(task,book.pending());
        }
        assertTrue(refusal.privateUntil(74599));
        assertFalse(refusal.privateUntil(74600));
        assertEquals(36000,task.until());
        assertEquals(12000,WayFavor.nextEvening(-10));
        var late=task.advance(Phase.MISSED,task.until());
        assertEquals(Phase.MISSED,book.change(late,36000).forGuest(OTHER).phase());
        assertNull(book.change(late,36000).pending());
        var paid=task.advance(Phase.SUPPLIED,8900);
        book=book.change(paid,8900);
        assertEquals(paid,book.pending());
        book=book.change(paid.advance(Phase.READY,9030),9030);
        assertNull(book.pending());
        assertEquals(refusal,book.forGuest(GUEST));
    }

    @Test void aFullBookDoesNotEvictSilenceOrDuplicateARealJob(){
        var book=Book.EMPTY;
        for(int i=0;i<LIMIT;i++){
            book=book.change(request(new UUID(8,i),"maiden",Phase.DECLINED,80),80);
        }
        assertEquals(LIMIT,book.entries().size());
        var next=request(OTHER,"maiden",Phase.SUPPLIED,100);
        assertSame(book,book.change(next,100));
        book=book.change(request(OTHER,"maiden",Phase.SUPPLIED,72080),72080);
        assertEquals(1,book.entries().size());
        var twice=new Book(List.of(next,next));
        assertTrue(Book.CODEC.encodeStart(JsonOps.INSTANCE,twice).error().isPresent());
        assertTrue(Book.CODEC.encodeStart(JsonOps.INSTANCE,
            new Book(List.of(next,request(GUEST,"maiden",Phase.PROMISED,200)))).error().isPresent());
    }

    @Test void eachConversationHasTwoIndependentFutureResultsAndAPrivateHelper(){
        for(var pair:WayHall.Pair.values()){
            assertNotEquals(pair.speaker,pair.partner);
            for(boolean a:List.of(true,false)){
                var scene=new WayHall.Note(pair,OTHER,GUEST,9,a,true);
                var json=WayHall.Note.CODEC.encodeStart(JsonOps.INSTANCE,scene).getOrThrow();
                assertEquals(scene,WayHall.Note.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
                assertEquals(pair.line(a?"after_a":"after_b"),scene.result());
            }
        }
        for(int day=0;day<15;day++){
            int inn=0,sea=0;
            for(var pair:WayHall.Pair.values())if(pair.available(day)){
                if(pair.speaker.inn())inn++;
                if(pair.speaker.coast())sea++;
            }
            assertEquals(1,inn);
            assertEquals(1,sea);
        }
    }

    @Test void allStoriesAndOutcomesAreWrittenIndividually() throws Exception{
        var all=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        String prefix="company.wildercord.way.";
        var lines=new HashSet<String>();
        for(var job:WayRole.ALL)for(String k:List.of("work","story","confidence","need","result")){
            String key=prefix+job.id+"."+k;
            assertTrue(all.has(key),key);
            assertTrue(lines.add(all.get(key).getAsString()),key);
        }
        for(var duty:Duty.values())assertTrue(all.has(prefix+"duty."+RoadTrip.id(duty)));
        for(var pair:WayHall.Pair.values())for(String step:List.of("0","1","2","3","ask","pick_a","pick_b",
                "do_a","do_b","answer_a","answer_b","after_a","after_b")){
            String key="company.wildercord."+pair.line(step);
            assertTrue(all.has(key),key);
            assertTrue(lines.add(all.get(key).getAsString()),key);
        }
        assertEquals(215,lines.size());
        assertTrue(lines.stream().allMatch(v->!v.isBlank() && v.length()<192));
    }
}
