package dev.wildercord.wildlife;

import dev.wildercord.folk.LifeHistory;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.wildlife.MirebathDays.Visit.*;
import static org.junit.jupiter.api.Assertions.*;

class MirebathDaysTest {
    private final UUID guest=new UUID(95,134);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private MirebathDays restore(MirebathDays day){
        var tag=MirebathDays.CODEC.encodeStart(NbtOps.INSTANCE,day).getOrThrow();
        return MirebathDays.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow();
    }
    @Test void dryUnvisitedAndLongDriedAnimalsNeedNoExtraTag(){
        assertSame(MirebathDays.NONE,MirebathDays.NONE.at(801));
        var finished=new MirebathDays(-1,1800,110,true,true,-1,false,Optional.empty());
        assertFalse(finished.at(600).apple());
        assertFalse(finished.at(600).lingered());
        assertEquals(110,finished.at(1309).last());
        assertSame(MirebathDays.NONE,finished.at(1310));
        assertSame(MirebathDays.NONE,finished.at(56));
    }
    @Test void appleAndClockRemainPairedThroughRepeatedReopens()throws Exception{
        var home=Optional.of(GlobalPos.of(Level.OVERWORLD,new BlockPos(12,62,5)));
        var day=new MirebathDays(150,1700,-1,true,true,-1,false,home);
        var back=restore(restore(day.at(645))).at(1500);
        assertEquals(day,back);
        assertTrue(CapybaraRules.staysBathing(true,1849-back.began(),back.duration()));
        assertFalse(CapybaraRules.staysBathing(true,1850-back.began(),back.duration()));
        assertTrue(back.at(1902).apple(),"the waking actor must finish eating it exactly once");
        assertFalse(back.at(100).apple(),"future clock");
        var raw=new CompoundTag();
        raw.put("Mirebath",MirebathDays.CODEC.encodeStart(NbtOps.INSTANCE,back).getOrThrow());
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(raw,new DataOutputStream(bytes));
        System.out.println("MIREBATH paid bath and pool NBT="+bytes.size());
        assertTrue(bytes.size()<215);
    }
    @Test void passengerKeepsOriginalHopDownClockAndNoSecondBond(){
        var seat=restore(new MirebathDays(-1,1200,-1,false,false,180,true,Optional.empty())).at(500);
        assertTrue(seat.carried());
        assertFalse(CapybaraRules.hopsDown(true,779-seat.ride(),false));
        assertTrue(CapybaraRules.hopsDown(true,780-seat.ride(),false));
        assertTrue(CapybaraRules.hopsDown(true,501-seat.ride(),true));
        assertSame(MirebathDays.NONE,seat.at(63));
    }
    @Test void strangerNeedsThreeRealPulsesAndKnownGuestMustHaveLeft(){
        var visitors=new MirebathDays.Company();
        assertEquals(NONE,visitors.near(guest,20,false));
        assertEquals(NONE,visitors.near(guest,20,false));
        assertEquals(NONE,visitors.near(guest,40,false));
        assertEquals(NONE,visitors.near(guest,80,false),"missed a soak");
        assertEquals(NONE,visitors.near(guest,100,false));
        assertEquals(SOAK,visitors.near(guest,120,false));
        for(long t=140;t<620;t+=20)assertEquals(NONE,visitors.near(guest,t,true));
        assertEquals(RECOGNISE,visitors.near(guest,841,true));
        assertEquals(NONE,visitors.near(guest,861,true));
        assertEquals(RETURN,visitors.near(guest,881,true));
        var reopened=new MirebathDays.Company();
        assertEquals(RECOGNISE,reopened.near(guest,901,true));
        assertEquals(NONE,reopened.near(guest,921,true));
        assertEquals(SOAK,reopened.near(guest,941,true),"reloading is not proof of departure");
    }
    @Test void transientPoolAttendanceIsBounded(){
        var visitors=new MirebathDays.Company();
        for(int i=1;i<=511;i++)visitors.near(new UUID(73,i),90,false);
        assertEquals(8,visitors.count());
        assertEquals(RECOGNISE,visitors.near(guest,351,true));
        assertEquals(1,visitors.count());
    }
    @Test void parentsAndFamiliarCarriersHaveRealPriority(){
        var neutral=new LifeHistory.Tie(guest,0,0,0,0,0,0,0,0,10);
        var trusted=new LifeHistory.Tie(guest,18,27,5,22,0,0,27,0,10);
        var feared=new LifeHistory.Tie(guest,16,19,5,22,1,13,27,0,10);
        assertTrue(MirebathDays.score(true,neutral,5,2.4)>MirebathDays.score(false,trusted,90,.2));
        assertTrue(MirebathDays.score(false,trusted,37,1.9)>MirebathDays.score(false,neutral,55,1.1));
        assertEquals(Integer.MIN_VALUE,MirebathDays.score(true,feared,100,.3));
        assertTrue(MirebathDays.climbInterval(86,24)<MirebathDays.climbInterval(25,92));
    }
    @Test void aSlowBobAtTheSurfaceIsNotAJumpOutOfTheBath(){
        assertTrue(MirebathDays.surface(62.93,62.889,.04));
        assertFalse(MirebathDays.surface(63.25,62.889,.04));
        assertFalse(MirebathDays.surface(62.93,62.889,.32));
    }
    @Test void restDependsOnPatienceEnergyAndWhoIsThere(){
        int quiet=MirebathDays.length(40,22,.2);
        assertTrue(quiet>MirebathDays.length(40,92,.2));
        assertTrue(quiet<MirebathDays.length(94,22,.2));
        assertEquals(CapybaraRules.BATH_MAX,MirebathDays.extend(2380,95,60));
        assertTrue(MirebathDays.extend(quiet,78,45)>MirebathDays.extend(quiet,42,2));
        long now=11_654_021_995L;
        assertEquals(0,MirebathDays.wave(now+1,now,0));
        assertEquals(1,MirebathDays.wave(now+1,now+20,0));
        assertEquals(0,MirebathDays.wave(now+1,now+40,.7F));
    }
}
