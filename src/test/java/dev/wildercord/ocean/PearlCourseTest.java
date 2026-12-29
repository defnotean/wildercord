package dev.wildercord.ocean;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PearlCourseTest {
    private final UUID owner=new UUID(92,71);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private GlobalPos cache(int x){return GlobalPos.of(Level.OVERWORLD,new BlockPos(x,45,8));}
    private PearlCourse home(){return PearlCourse.EMPTY.forKeeper(owner);}
    private PearlCourse reload(PearlCourse data){
        var tag=PearlCourse.CODEC.encodeStart(NbtOps.INSTANCE,data).getOrThrow();
        return PearlCourse.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow();
    }
    @Test void onlyUnexpiredLeadResumesOnOriginalClock(){
        var first=home().pickedUp(cache(4),false,201);
        var returned=reload(first);
        assertEquals(first,returned);
        var lead=returned.marks().getFirst();
        assertTrue(lead.active(260));
        assertFalse(lead.active(261));
        assertEquals(0,returned.practice());
        assertSame(returned,returned.pickedUp(cache(4),false,1100));
        assertNotSame(returned,returned.pickedUp(cache(4),false,1101));
        assertSame(returned,returned.shared(lead,1101));
        assertSame(returned,returned.shared(lead,200));
    }
    @Test void sharedFindLastsThroughMultipleReloadsWithoutExtraCredit(){
        var first=home().pickedUp(cache(4),false,201);
        var lead=first.marks().getFirst();
        var shared=reload(reload(first.shared(lead,609)));
        assertEquals(1,shared.practice());
        assertFalse(shared.marks().getFirst().active(610));
        assertSame(shared,shared.shared(lead,610));
        assertSame(shared,shared.shared(shared.marks().getFirst(),610));
        assertSame(shared,shared.pickedUp(cache(4),false,24_608));
        assertNotSame(shared,shared.pickedUp(cache(4),false,24_609));
        assertNotSame(shared,shared.pickedUp(cache(4),true,700));
        var elsewhere=GlobalPos.of(Level.NETHER,cache(4).pos());
        assertFalse(shared.known(elsewhere,false,700));
    }
    @Test void noReadOrReplayBySomeoneElsesPet(){
        var lead=home().pickedUp(cache(4),false,201);
        var shared=lead.shared(lead.marks().getFirst(),210);
        var empty=shared.forKeeper(PearlCourse.NONE);
        assertTrue(empty.marks().isEmpty());
        assertSame(empty,empty.pickedUp(cache(4),false,899));
        assertTrue(empty.forKeeper(owner).marks().isEmpty());
        assertTrue(shared.forKeeper(new UUID(9,8)).marks().isEmpty());
        assertEquals(0,shared.forKeeper(new UUID(9,8)).practice());
        assertEquals(1,shared.practice());
    }
    @Test void warehouseOfUnansweredLeadsDoesNotEvictOneSharedTrip(){
        var first=home().pickedUp(cache(0),true,100);
        var book=first.shared(first.marks().getFirst(),108);
        for(int i=1;i<=35;i++)book=book.pickedUp(cache(i),false,150+i);
        assertEquals(PearlCourse.LIMIT,book.marks().size());
        assertTrue(reload(book).known(cache(0),true,344));
    }
    @Test void longExplorationsKeepSmallScentNotes()throws IOException{
        var book=home();
        for(int i=1;i<=800;i++){
            book=book.pickedUp(cache(i),true,350L*i);
            book=book.shared(book.marks().getFirst(),350L*i+7);
        }
        var again=reload(book);
        assertEquals(16,again.practice());
        assertEquals(PearlCourse.LIMIT,again.marks().size());
        assertFalse(again.known(cache(1),true,280_022));
        assertTrue(again.known(cache(800),true,280_022));
        var root=new CompoundTag();
        root.put("PearlCourse",PearlCourse.CODEC.encodeStart(NbtOps.INSTANCE,again).getOrThrow());
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(root,new DataOutputStream(bytes));
        System.out.println("PEARL "+again.marks().size()+" marks, raw NBT bytes="+bytes.size());
        assertTrue(bytes.size()<1400);
    }
    @Test void keenAndCarefulPupsDiveAtDifferentTimesAndCanLearn(){
        assertEquals(1,PearlCourse.manner(31,54,3,0));
        assertEquals(2,PearlCourse.manner(31,54,21,11));
        assertEquals(3,PearlCourse.manner(73,48,2,0));
        assertTrue(PearlCourse.waitTicks(1)>PearlCourse.waitTicks(3));
        assertTrue(PearlCourse.approachSpeed(3,9)>PearlCourse.approachSpeed(3,2));
        assertTrue(PearlCourse.approachSpeed(1,80)<PearlCourse.approachSpeed(3,0));
        for(int style=1;style<=3;style++){
            long clock=61_500_019_201L;
            long cue=PearlCourse.cue(clock,style);
            assertEquals(0,PearlCourse.pulse(cue,clock-1,.4F));
            assertTrue(PearlCourse.pulse(cue,clock+4,.3F)>0);
            assertEquals(PearlCourse.pulse(cue,clock+4,.3F),PearlCourse.pulse(PearlCourse.cue(30,style),34,.3F));
            assertEquals(0,PearlCourse.pulse(cue,clock+60,.1F));
        }
    }
    @Test void longRoutesHandNavigationLocalWaypoints(){
        Vec3 source=new Vec3(-137.5,62,3.1);
        assertSame(source,PearlRoute.waypoint(source,source));
        var nearby=source.add(0,-3,2);
        assertSame(nearby,PearlRoute.waypoint(source,nearby));
        for(int i=1;i<=225;i++){
            Vec3 far=source.add(i*-1.4,i*.28,i*.7);
            var step=PearlRoute.waypoint(source,far);
            assertTrue(step.distanceTo(source)<=11.00001);
            assertTrue(step.distanceTo(far)<source.distanceTo(far));
        }
    }
}
