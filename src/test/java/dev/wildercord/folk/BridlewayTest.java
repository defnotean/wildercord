package dev.wildercord.folk;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Collections;
import java.util.List;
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
import static dev.wildercord.folk.RideHome.Style.*;
import static org.junit.jupiter.api.Assertions.*;

class BridlewayTest {
    private final UUID keeper=new UUID(215,34),rider=new UUID(773,786);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static BlockPos point(int x){return new BlockPos(x,68,40);}
    private Bridleway.Ride stretch(int stops){
        var out=new Bridleway.Ride(Level.OVERWORLD);
        for(int i=0;i<stops;i++)out.see(Level.OVERWORLD,point(i*3),10+8L*i,true,true,false);
        return out;
    }
    private Bridleway lesson(){return stretch(7).finish(keeper,14,null);}

    @Test void onlyOwnerAndEndsOfTheSameTrack(){
        var lesson=lesson();
        assertNotNull(lesson);
        var first=Vec3.atBottomCenterOf(point(0));
        var last=Vec3.atBottomCenterOf(point(18));
        assertEquals(1,lesson.direction(keeper,Level.OVERWORLD,first));
        assertEquals(-1,lesson.direction(keeper,Level.OVERWORLD,last));
        assertEquals(0,lesson.direction(rider,Level.OVERWORLD,first));
        assertEquals(0,lesson.direction(keeper,Level.NETHER,first));
        assertEquals(0,lesson.direction(keeper,Level.OVERWORLD,first.add(9,0,0)));
        assertEquals(0,lesson.direction(keeper,Level.OVERWORLD,last.add(0,4,0)));
        assertNull(stretch(7).finish(LifeHistory.NONE,14,null));
    }
    @Test void noBridgeAcrossUnsafeSamplesDimensionsOrMissingTime(){
        for(int i=0;i<7;i++){
            var trip=stretch(7);
            trip.see(i==0?Level.END:Level.OVERWORLD,
                i==1?point(21).above():i==2?point(37):point(21),i==3?104:i==4?42:66,
                i!=5,i!=6,false);
            trip.see(Level.OVERWORLD,point(24),74,true,true,true);
            assertNull(trip.finish(keeper,12,null),"case "+i);
        }
    }
    @Test void aRealContinuousDryStretchAfterTheFordCounts(){
        var trip=stretch(7);
        trip.see(Level.OVERWORLD,point(21),66,false,false,false);
        for(int i=0;i<6;i++)trip.see(Level.OVERWORLD,point(24+i*3),74+8L*i,true,true,i==5);
        var learned=trip.finish(keeper,14,null);
        assertNotNull(learned);
        assertEquals(point(24),learned.at(0));
        assertEquals(point(39),learned.at(5));
    }
    @Test void millingAtTheGateOrAClosedLoopIsNotAnInvitation(){
        var trip=stretch(4);
        assertNull(trip.finish(keeper,12,null));
        for(int i=0;i<120;i++)trip.see(Level.OVERWORLD,point(i%2==0?10:9),42+i*8L,true,true,false);
        assertNull(trip.finish(keeper,12,null));
        var home=stretch(7);
        for(int i=0;i<5;i++)home.see(Level.OVERWORLD,point(15-3*i),66+8L*i,true,true,false);
        assertNull(home.finish(keeper,16,null));
    }
    @Test void rejectBadSavedPointsAndUnreasonablyLongLists(){
        var lesson=lesson();
        var artificial=new Bridleway(keeper,lesson.start(),List.of(point(3).asLong(),point(6).asLong(),point(23).asLong()),0,-1);
        assertFalse(artificial.fits(keeper,Level.OVERWORLD));
        var longList=new Bridleway(keeper,GlobalPos.of(Level.OVERWORLD,point(0)),
                Collections.nCopies(911,point(6).asLong()),3,98);
        assertFalse(longList.fits(keeper,Level.OVERWORLD));
        assertTrue(Bridleway.CODEC.encodeStart(NbtOps.INSTANCE,longList).error().isPresent());
    }
    @Test void steadyPracticeExtendsTheRememberedStretch(){
        var same=stretch(600);
        int little=Bridleway.capacity(17,1),many=Bridleway.capacity(97,300);
        var first=same.finish(keeper,little,null);
        var next=same.finish(keeper,many,null);
        assertTrue(first.size()<next.size());
        assertEquals(Bridleway.LIMIT,next.size());
        assertEquals(point(599*3),next.at(next.size()-1));
        assertEquals(point((600-next.size())*3),next.at(0));
        assertEquals(10,Bridleway.capacity(-100,0));
    }
    @Test void subsequentLessonsChangeChecksWithoutTransferringPermission(){
        var one=lesson().walked(140);
        assertSame(one,one.walked(109));
        assertSame(one,one.walked(546));
        var many=one;
        for(int i=1;i<=31;i++)many=many.walked(140+407L*i);
        assertEquals(7,many.lessons());
        assertTrue(RideHome.pause(TEST_GROUND,38,one.lessons(),true)>RideHome.pause(TEST_GROUND,38,many.lessons(),true));
        var shared=stretch(10).finish(keeper,16,many);
        assertEquals(7,shared.lessons());
        var fresh=stretch(10).finish(rider,16,many);
        assertEquals(0,fresh.lessons());
        assertEquals(-1,fresh.last());
        assertFalse(fresh.fits(keeper,Level.OVERWORLD));
    }
    @Test void speciesAndTemperamentCanBothChangeLeadAndHesitation(){
        assertEquals(TEST_GROUND,RideHome.manner(true,false,false,70,18,5));
        assertEquals(CHECK_BACK,RideHome.manner(false,true,false,60,52,5));
        assertEquals(BOUND,RideHome.manner(false,true,false,60,52,12));
        assertEquals(SHOULDER,RideHome.manner(false,false,true,30,68,10));
        assertEquals(SCOUT,RideHome.manner(false,false,false,30,68,10));
        assertTrue(RideHome.space(BOUND,44)>RideHome.space(SHOULDER,44)+2);
        assertTrue(RideHome.pause(TEST_GROUND,56,1,true)>RideHome.pause(SCOUT,56,1,true));
        assertTrue(RideHome.corner(Vec3.ZERO,new Vec3(3,0,0),new Vec3(3,0,4)));
        assertFalse(RideHome.corner(Vec3.ZERO,new Vec3(3,0,0),new Vec3(7,0,1)));
    }
    @Test void followingIsAPairedActivity(){
        assertFalse(RideHome.reached(2,8,16));
        assertFalse(RideHome.reached(10,3,16));
        assertFalse(RideHome.reached(12,10,8));
        assertTrue(RideHome.reached(12,10,18));
    }
    @Test void compareActualSavedBytesAtTheLargestSize() throws Exception {
        var full=stretch(500).finish(keeper,18,null).walked(2000);
        var tag=Bridleway.CODEC.encodeStart(NbtOps.INSTANCE,full).getOrThrow();
        for(int i=0;i<4;i++){
            var roundTrip=Bridleway.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow();
            assertEquals(full,roundTrip);
            tag=Bridleway.CODEC.encodeStart(NbtOps.INSTANCE,roundTrip).getOrThrow();
        }
        var entry=new CompoundTag();
        entry.put("wildercord:walked_track",tag);
        var actual=new ByteArrayOutputStream();
        var empty=new ByteArrayOutputStream();
        NbtIo.write(entry,new DataOutputStream(actual));
        NbtIo.write(new CompoundTag(),new DataOutputStream(empty));
        int bytes=actual.size()-empty.size();
        System.out.println("TRACK 18 marks, full tag, uncompressed bytes="+bytes);
        assertTrue(bytes<=384);
    }
}
