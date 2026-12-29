package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.GroundDance.*;
import static dev.wildercord.world.sites.oathhold.GroundDay.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class GroundDayTest {
    static final UUID J=new UUID(5,8),W=new UUID(2,7),P=new UUID(37,2),Q=new UUID(18,3);
    static final BlockPos ORIGIN=new BlockPos(-4163,94,6021);
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static GroundDay first(boolean steady){
        return GroundDay.first(ORIGIN,J,W,7190,2817,steady).advance(7,3420);
    }
    private static GroundDay reload(GroundDay d){
        var json=CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow();
        var loaded=CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(d,loaded);
        return loaded;
    }
    @Test void theTwoPerformersAreAlreadyHere(){
        var performers=StreetChorus.ALL.stream().filter(GroundDance::actor).toList();
        assertEquals(2,performers.size());
        var june=performers.getFirst();var willow=performers.getLast();
        assertFalse(actor(null));
        assertFalse(voice((StreetChorus)null,"willow/please"));
        assertTrue(voice(june,"june/lower"));
        assertFalse(voice(june,"willow/please"));
        assertTrue(voice(willow,"willow/please"));
        assertFalse(voice(willow,"june/lower"));
        assertEquals("June Orchard",june.name());
        assertEquals("Willow Gold",willow.name());
        assertEquals(LanternStory.WHEEL,willow.story());
        assertTrue(ChorusVoice.aside(willow).contains("ground"));
        assertTrue(ChorusVoice.aside(june).contains("old wheel"));
        assertEquals(-696,june.post().lx());assertEquals(3,june.post().lz());
        assertEquals(-712,willow.post().lx());assertEquals(3,willow.post().lz());
        assertEquals(ORIGIN.offset(-704,0,1),GroundEnd.gold(ORIGIN));
        assertEquals(ORIGIN.offset(-706,1,3),GroundEnd.startAt(ORIGIN,true));
        assertEquals(ORIGIN.offset(-702,1,3),GroundEnd.startAt(ORIGIN,false));
    }
    @Test void footingUsesTheGoldSurfaceEvenWhenTheCameraLeavesUsJustBelowIt(){
        var tile=GroundEnd.gold(new BlockPos(0,169,0)).above();
        var feet=new net.minecraft.world.phys.Vec3(-703.5,169.99999999523163,1.5);
        assertEquals(tile.below(),BlockPos.containing(feet));
        assertTrue(GroundEnd.onStud(feet,tile));
        assertTrue(GroundEnd.onStud(feet.add(0,.00000001,0),tile));
        assertFalse(GroundEnd.onStud(feet.add(0,.001,0),tile));
        assertFalse(GroundEnd.onStud(feet.add(0,-1,0),tile));
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
            assertEquals(dx==0 && dz==0,GroundEnd.onStud(feet.add(dx,0,dz),tile));
        var other=GroundEnd.gold(ORIGIN).above();
        assertTrue(GroundEnd.onStud(net.minecraft.world.phys.Vec3.atBottomCenterOf(other),other));
    }
    @Test void sealedLettersAreAnOptionalIdeaAndDoNotChooseForTheVisitor(){
        var d=first(true);
        var shy=d.advance(3,5633);
        assertSame(shy,shy.choose(RED,P,8040,5633));
        assertSame(d,d.choose(RED,LifeHistory.NONE,8040,5633));
        assertSame(d,d.choose(RED,P,33700,5633));
        for(int role:new int[]{SLEEVE,CHIME,QUIET,RED}){
            var chosen=reload(d.choose(role,P,8040,5633));
            assertNotEquals(d.stamp(),chosen.stamp());
            assertSame(chosen,chosen.choose(ANCHOR,Q,8065,5660));
            assertTrue(chosen.owns(P));assertFalse(chosen.owns(Q));
            assertEquals(switch(role){
                case SLEEVE->SLOW;case CHIME->HIGH;case QUIET->LOW;default->SCARLET;
            },pattern(chosen));
        }
    }
    @Test void missingTheAppointmentDoesNotInventAnyDanceAndCanBeRepaired(){
        var booked=reload(first(true).choose(ANCHOR,P,8300,4124));
        assertEquals(35400,booked.due());
        assertSame(booked,booked.hold(P,33699));
        assertSame(booked,booked.hold(Q,34001));
        assertSame(booked,booked.performed(34010,4598));
        assertSame(booked,booked.hold(P,35400));
        var late=reload(booked.resolve(277999));
        assertEquals(MISSED,late.pledge());assertEquals(NEW,late.confidence());
        assertSame(late,late.resolve(34000));
        assertSame(late,late.hold(P,34001));
        assertEquals(BREAK,next(late));
        var stopped=reload(late.performed(298641,7189));
        assertEquals(STALLED,stopped.confidence());
        assertSame(stopped,stopped.apology(Q));
        assertFalse(stopped.practice(322641));
        assertTrue(stopped.practice(346641));
        var heard=reload(stopped.apology(P));
        assertTrue(heard.practice(322641));
        assertSame(heard,heard.apology(P));
        assertEquals(STALLED,heard.confidence());
        var back=reload(heard.performed(322641,8210));
        assertEquals(LEARNING,back.confidence());
        assertEquals(AGAIN,pattern(back));
        var leading=reload(back.performed(346641,9742));
        assertEquals(LEADING,leading.confidence());
        assertEquals(MISSED,leading.pledge());
        assertTrue(leading.sorry());
    }
    @Test void rehearsalsNeedSeparateDaysEvenIfTheVisitorNeverAppears(){
        for(boolean brave:new boolean[]{true,false}){
            var d=reload(first(brave));
            assertEquals(brave?HIGH:SLOW,pattern(d));
            assertEquals(LifeHistory.NONE,d.guest());
            assertSame(d,d.performed(10126,3431));
            var day=reload(d.performed(34026,4281));
            assertEquals(LEARNING,day.confidence());
            assertSame(day,day.performed(35657,4491));
            assertSame(day,day.performed(10110,4522));
            var done=reload(day.performed(58026,4671));
            assertEquals(LEADING,done.confidence());
            assertSame(done,done.performed(82021,5311));
            assertFalse(done.encoreTime(73000));
        }
        var won=first(true).choose(ANCHOR,P,8300,4124).hold(P,35399);
        assertEquals(HELD,won.pledge());assertSame(won,won.resolve(35400));
        assertEquals(PRACTISE,next(won));assertEquals(MARK,pattern(won));
    }
    @Test void aQuietTurnCanBeSeenOncePerMorningAfterBothRehearsals(){
        var chosen=first(false).choose(QUIET,P,8070,3341);
        assertSame(chosen,chosen.encore(25032));
        var two=chosen.performed(34013,3951).performed(58517,4141);
        assertEquals(LEADING,two.confidence());
        assertSame(two,two.encore(72919));
        var dusk=reload(two.encore(73321));
        assertNotEquals(two,dusk);
        assertFalse(dusk.encoreTime(73352));
        assertFalse(dusk.encoreTime(49204));
        assertTrue(dusk.encoreTime(97132));
    }
    @Test void diametricallyOppositeStepsKeepBothDancersAndTheGuestClear(){
        for(int mode:new int[]{PRACTISE,BREAK,LEAD,ENCORE})for(int colour=PLAIN;colour<=UNSURE;colour++){
            long cue=cue(mode,colour,3_455_517_123L);
            assertEquals(3_455_517_123L,start(cue));
            assertEquals(mode,motion(cue));assertEquals(colour,colour(cue));
            var last=place(true,cue,0);
            for(int t=0;t<=LENGTH;t++){
                var a=place(true,cue,t);var b=place(false,cue,t);
                assertTrue(hypot(a.x()-last.x(),a.z()-last.z())<.195);
                assertTrue(hypot(a.x()-b.x(),a.z()-b.z())>1.41);
                assertTrue(hypot(a.x()+703.5,a.z()-1.5)>.81);
                assertTrue(a.z()>2.25 && a.z()<4.01);
                last=a;
            }
            assertEquals(-705.5,last.x(),.001);
            assertEquals(3.5,last.z(),.001);
        }
    }
}
