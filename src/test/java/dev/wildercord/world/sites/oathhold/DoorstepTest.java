package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.*;

class DoorstepTest {
    private static final UUID A=new UUID(192,34),B=new UUID(766,11),P=new UUID(444,21);
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void bothPartiesMustRecogniseTheSameRound(){
        var a=new TwoLoaves(B,"Bram",691,true,7800,24600,1700,DUE,P);
        var b=new TwoLoaves(A,"Rita",691,false,7800,24600,1700,DUE,P);
        var json=CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow();
        assertEquals(a,CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        assertTrue(a.opposite(b,A,B));
        assertFalse(a.opposite(b,P,B));
        assertFalse(a.opposite(new TwoLoaves(A,"Rita",691,false,7800,24600,1700,DUE,LifeHistory.NONE),A,B));
        assertFalse(a.opposite(new TwoLoaves(A,"Rita",300,false,7800,24600,1700,DUE,P),A,B));
        assertFalse(a.opposite(b.close(GIVEN),A,B));
        assertFalse(a.round(24599));assertTrue(a.round(24600));assertTrue(a.round(26299));
    }
    @Test void elapsedDaysRecordDelaysButCannotCreateAVisit(){
        var round=new TwoLoaves(A,"Rita",8,false,8645,24600,1700,DUE,P);
        var retry=round.advance(26300);
        assertEquals(LATE,retry.state());assertEquals(48600,retry.meet());
        assertFalse(retry.round(26201));assertTrue(retry.round(48607));
        assertSame(retry,retry.advance(48200));
        assertEquals(MISSED,retry.advance(50300).state());
        assertEquals(MISSED,round.advance(250000).state());
        assertEquals(MISSED,round.advance(200).state());
        assertEquals(GIVEN,round.close(GIVEN).advance(266666).state());
        assertFalse(round.close(AVOIDING).active());
        assertFalse(round.close(GIVEN).recent(250000));
    }
    @Test void meetingsFollowRealRoutesAndOverlappingWorkHours(){
        int checked=0,available=0,watches=0;
        for(var h:CivicRoads.all()){
            var next=h.friend();
            if(h.lease() || next==null || next.lease())continue;
            var a=CityHours.make(h,new UUID(4,h.post),48,29,72,false,Archetype.ofId(h.role).essential);
            var b=CityHours.make(next,new UUID(24,next.post),36,24,29,false,Archetype.ofId(next.role).essential);
            int span=allowance(h.visit.last());
            long when=fit(a,b,8447,span);
            checked++;
            if(a.watch()){watches++;assertEquals(-1,when);}
            if(when<0)continue;
            available++;
            assertTrue(when>8447 && when<8447+4*24000);
            assertFalse(a.sleeping(when));assertFalse(b.sleeping(when));
            assertFalse(a.sleeping(when+span));assertFalse(b.sleeping(when+span));
            assertTrue(canBreak(a,when,span) && canBreak(b,when,span));
        }
        System.out.println("Doors with a booked route "+checked+" available "+available+" watch "+watches);
        assertTrue(checked>500 && available>300 && watches>0);
    }
    @Test void handoffPairsOnlyTheRightTwoActorsOnOneClock(){
        for(long t:new long[]{37,0x3fff_fff8L,(1L<<34)+253,Long.MAX_VALUE-80}){
            int self=12,peer=Integer.MAX_VALUE;
            long a=BreadPass.cue(peer,t,BreadPass.Turn.OFFER);
            long b=BreadPass.cue(self,t,BreadPass.Turn.ACCEPT);
            assertTrue(BreadPass.matched(a,b,self,peer));
            assertFalse(BreadPass.matched(a,b,self,248));
            assertFalse(BreadPass.matched(a,a,peer,peer));
            assertFalse(BreadPass.matched(a,BreadPass.cue(self,t+1,BreadPass.Turn.ACCEPT),self,peer));
            assertFalse(BreadPass.matched(a,BreadPass.cue(self,t,BreadPass.Turn.LISTEN),self,peer));
            for(int k=0;k<=BreadPass.END;k++)assertEquals(k,BreadPass.age(a,t+k));
            assertEquals(BreadPass.CONTACT,BreadPass.age(b,t+24));
        }
        assertTrue(BreadPass.inReach(new net.minecraft.world.phys.Vec3(1,.5,.26)));
        assertFalse(BreadPass.inReach(new net.minecraft.world.phys.Vec3(1,1,0)));
        assertFalse(BreadPass.inReach(new net.minecraft.world.phys.Vec3(1.9,0,.26)));
        assertFalse(BreadPass.inReach(net.minecraft.world.phys.Vec3.ZERO));
    }
    @Test void connectedTurnsHaveDistinctOpeningsAndBoundedCaptions(){
        var questions=new HashSet<String>();
        for(var role:Archetype.values()){
            var exchange=DayBook.of(role);
            for(int topic=0;topic<2;topic++){
                assertTrue(questions.add(exchange.line(topic,0)));
                for(int j=0;j<4;j++){
                    String text=exchange.line(topic,j);
                    assertTrue(!text.isBlank() && text.length()<145);
                }
            }
            assertFalse(exchange.ambition().isBlank());
            int job=role.ordinal();
            for(int salt=-176;salt<201;salt++){
                int k=Doorstep.choose(salt,true,job,0,29,71);
                int other=Doorstep.choose(salt,true,job,1+job*3+k,29,71);
                assertNotEquals(k,other);
                assertNotEquals(2,Doorstep.choose(salt,false,job,0,91,91));
            }
        }
        assertEquals(32,questions.size());
        var lines=new HashSet<String>();
        for(int k=0;k<1000;k++)lines.add(DayBook.temperament(new UUID(3,k),Temperament.NEW));
        assertEquals(16,lines.size());
    }
}
