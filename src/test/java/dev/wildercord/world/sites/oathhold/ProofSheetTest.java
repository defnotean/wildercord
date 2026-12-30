package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.ProofPromise.*;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;
import static org.junit.jupiter.api.Assertions.*;

final class ProofSheetTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void listenerHandsAndQuietDecisionsHoldTheFloorUntilTheTurnEnds(){
        for(long t:new long[]{803, (1L<<40)-65})for(int action=ProofPulse.WAIT;action<=ProofPulse.OFFER;action++){
            long verse=ProofPulse.cue(t,action,91,2);
            assertFalse(ProofPulse.engaged(verse,t-.125));
            assertTrue(ProofPulse.engaged(verse,t));
            assertTrue(ProofPulse.engaged(verse,t+90.75));
            assertFalse(ProofPulse.engaged(verse,t+91));
            assertFalse(ProofPulse.engaged(-1,t));
            assertEquals(3,ProofPulse.badge(ProofPulse.read(verse,t+91.,3)));
        }
    }
    @Test void walkingDirectionsNameTheCourierOnlyWhenSomeoneElseIsTalking(){
        for(int yard:new int[]{5,10}){
            var group=GuildSquare.get(yard);
            var courier=GuildHand.assigned(group,4);
            var apprentice=GuildHand.assigned(group,1);
            String hour=yard==5?"08:05":"09:17";
            assertTrue(ProofInvite.rendezvous(courier).startsWith("Meet me at "+hour));
            assertTrue(ProofInvite.rendezvous(apprentice).startsWith("Meet "+courier.name()+" at "+hour));
        }
    }

    @Test void aVisitIsPersonalOnlyAfterTheLessonAndCanBeIgnoredWithoutSpendingTheDrawing(){
        var invited=seat(7);
        var paper=ProofSheet.agree(5,seat(1),seat(4),seat(5),ProofSheet.FIRST,0).sign(0)
            .deliver(1,seat(2)).tryOut(2,seat(0),seat(3)).collect(3,seat(4));
        assertFalse(ProofCall.later(paper,120000+5100));
        var taught=paper.teach(4);
        assertFalse(ProofCall.later(taught,96000+11190));
        assertFalse(ProofCall.later(taught,120000+16100));
        assertTrue(ProofCall.later(taught,120000+5100));
        var original=ProofPromise.CODEC.encodeStart(JsonOps.INSTANCE,
            new ProofPromise(invited,KEPT,1,7,false)).getOrThrow().getAsJsonObject();
        original.remove("shown");
        var visitor=ProofPromise.CODEC.parse(JsonOps.INSTANCE,original).getOrThrow();
        assertTrue(visitor.waitingToShow(invited));
        assertSame(visitor,visitor.offered(seat(6)));
        assertFalse(new ProofPromise(invited,MISSED,1,0,false).waitingToShow(invited));
        var called=restore(ProofPromise.CODEC,visitor.offered(invited));
        assertTrue(called.shown());
        assertFalse(called.waitingToShow(invited));
        assertFalse(called.book());
        assertSame(called,called.printed(seat(6)));
        assertTrue(called.printed(invited).book());
        assertEquals(KEPT,called.printed(invited).state());
        for(int sign:new int[]{1,-1}){
            var goal=ProofCall.beside(Vec3.ZERO,new Vec3(7,0,0),sign);
            assertEquals(1.83,goal.x,.001);
            assertEquals(sign*.66,goal.z,.001);
        }
    }
    private static UUID seat(int i){return new UUID(521,i);}
    private static <T> T restore(Codec<T> c,T item){
        return c.parse(JsonOps.INSTANCE,c.encodeStart(JsonOps.INSTANCE,item).getOrThrow()).getOrThrow();
    }
    @Test void eachBenchKnowsOnlyWhatHasReachedIt(){
        for(var square:GuildSquare.ALL)for(int pattern=FIRST;pattern<=SECOND;pattern++){
            var draft=agree(square.number(),seat(1),seat(4),seat(5),pattern,-1);
            assertTrue(draft.valid());assertSame(draft,draft.sign(-2));
            assertFalse(agree(square.number(),seat(1),seat(1),seat(5),pattern,0).valid());
            var signed=draft.sign(-1);
            assertEquals(0,signed.due());
            assertFalse(signed.trip(-1));assertTrue(signed.trip(0));
            assertSame(signed,signed.deliver(-1,seat(2)));
            assertSame(signed,signed.deliver(0,seat(4)));
            var lodged=signed.deliver(0,seat(2));
            assertFalse(lodged.trip(1));assertTrue(lodged.trip(2));
            assertSame(lodged,lodged.tryOut(0,seat(0),seat(3)));
            assertSame(lodged,lodged.tryOut(1,seat(2),seat(3)));
            var proof=lodged.tryOut(3,seat(0),seat(3));
            assertSame(proof,proof.collect(3,seat(4)));
            assertSame(proof,proof.collect(4,seat(1)));
            var home=proof.collect(4,seat(4));
            var done=home.teach(5);
            assertEquals(TAUGHT,done.stage());assertSame(done,done.teach(6));
            assertEquals(NONE,signed.actor(2));assertEquals(NONE,lodged.actor(0));
            assertEquals(signed.pattern(),done.pattern());
            for(var episode:List.of(draft,signed,lodged,proof,home,done)){
                assertEquals(episode,restore(ProofSheet.CODEC,episode));
                assertTrue(signed.same(episode));
                assertTrue(episode.owns(GuildHand.assigned(square,1),seat(1)));
                assertFalse(episode.owns(GuildHand.assigned(square,5),seat(1)));
            }
            assertEquals(6,ProofCopy.pages(done).size());
            assertTrue(ProofCopy.pages(done).get(4).getString().contains(ProofStory.of(square).answer(pattern)));
        }
        assertEquals(FIRST,decide(13,89,17,-11,true));
        assertEquals(SECOND,decide(81,14,83,14,false));
    }
    @Test void thirtyTwoStoriesAcrossTheActualSixWorkersAtEverySquare(){
        var names=new HashSet<String>();var keys=new HashSet<String>();var text=new HashSet<String>();
        var titles=new HashSet<String>();
        int cast=0;
        for(var g:GuildSquare.ALL){
            var work=ProofStory.of(g);
            assertTrue(work.title().length()<=32);titles.add(work.title());
            assertNotEquals(work.choice(FIRST),work.choice(SECOND));
            assertNotEquals(work.teach(FIRST),work.teach(SECOND));
            assertNotEquals(work.answer(FIRST),work.answer(SECOND));
            for(var part:ProofStory.Line.values()){
                names.add(part.role(g).name());assertTrue(keys.add(part.key(g)));
                assertFalse(part.words(g).isBlank());text.add(part.words(g));
                assertTrue(part.words(g).length()<108,part.key(g));
                var line=dev.wildercord.folk.Speech.get(part.key(g));
                if(line!=null){
                    cast++;
                    assertTrue(part.voiced(g),part.key(g)+" "+part.role(g).name()+" "+part.words(g));
                    assertFalse(line.words().isBlank());
                }
                if(g.number()==2 || g.number()==5 || g.number()==10 || g.number()==157)
                    assertNotNull(line,part.key(g));
            }
            for(int seat=0;seat<6;seat++){
                var f=GuildHand.assigned(g,seat);
                for(int route=101;route<=116;route++)assertSame(GuildLetters.EMPTY,GuildLetters.EMPTY.visit(f,route));
            }
        }
        assertEquals(32,titles.size());assertEquals(942,names.size());
        assertEquals(3140,keys.size());assertEquals(640,text.size());
        assertTrue(cast>=80);
    }
    @Test void aWrongSpeakerCannotAcceptOrPrintForACompanion(){
        var start=GuestTurn.free(705).ask(seat(6),seat(4),30,400);
        var ink=start.quote(seat(6),seat(4),1,36);
        assertTrue(ink.accepts(seat(6),seat(4),1,ink.version(),40));
        assertFalse(ink.accepts(seat(6),seat(5),1,ink.version(),40));
        assertFalse(ink.accepts(seat(7),seat(4),1,ink.version(),40));
        assertFalse(ink.accepts(seat(6),seat(4),2,ink.version(),40));
        assertFalse(ink.accepts(seat(6),seat(4),1,start.version(),40));
        assertFalse(ink.accepts(seat(6),seat(4),1,ink.version(),252));
        assertFalse(ink.release().accepts(seat(6),seat(4),1,ink.version(),41));
    }
    @Test void aMissedWalkTakesAnotherWholeTripToMend(){
        var guest=seat(6);
        var help=new ProofPromise(guest,HELPED,5,0,false);
        var promise=help.promise(5);
        assertSame(promise,promise.meet(5,seat(7),START));
        assertSame(promise,promise.meet(4,guest,START));
        assertSame(promise,promise.meet(5,guest,DESK));
        assertEquals(MISSED,promise.meet(5,guest,START).meet(5,guest,DESK).result(5).state());
        var began=promise.meet(5,guest,START).meet(5,guest,MIDDLE);
        assertEquals(began,restore(ProofPromise.CODEC,began));
        var missed=began.result(6);
        assertEquals(MISSED,missed.state());assertSame(missed,missed.printed(guest));
        var apology=missed.promise(7);
        assertEquals(0,apology.legs());assertEquals(AGAIN,apology.state());assertFalse(apology.earned());
        assertEquals(CLOSED,apology.result(7).state());
        for(var trip:List.of(promise,apology)){
            long day=trip.appointment();
            var arrived=trip.meet(day,guest,START).meet(day,guest,MIDDLE).meet(day,guest,DESK);
            assertFalse(arrived.result(day+1).earned());
            var done=arrived.result(day);
            assertEquals(day==5?KEPT:MENDED,done.state());
            assertSame(done,done.printed(seat(7)));
            var medal=done.printed(guest);
            assertTrue(medal.book());assertSame(medal,medal.printed(guest));
            assertEquals(medal,restore(ProofPromise.CODEC,medal));
        }
    }
    @Test void allHeldAppointmentsArePossibleOnTheActualRounds(){
        for(var g:GuildSquare.ALL){
            for(int role:new int[]{0,1}){
                var lead=GuildHand.assigned(g,role);
                var first=lead.peer(role==0?2:4);
                var second=lead.peer(role==0?3:5);
                boolean possible=false;
                for(long t=1264;t<1264+lead.period()+13;t++){
                    if(Math.floorMod(t+lead.id(),13)!=0 || lead.local(t)<.323 || lead.local(t)>.397)continue;
                    var at=relative(lead,t);
                    if(relative(first,t).distanceTo(at)<3.8 && relative(second,t).distanceTo(at)<3.8 &&
                        at.distanceTo(new Vec3(0,0,lead.side()*14.657))<.35)possible=true;
                }
                assertTrue(possible,g.name());
            }
            int opens=ProofStreet.morning(g);
            assertTrue(ProofStreet.shift(g,-48000+opens,true));
            assertFalse(ProofStreet.shift(g,opens-1,true));
            assertFalse(ProofStreet.shift(g,ProofStreet.opens(g),true));
            assertTrue(ProofStreet.shift(g,ProofStreet.opens(g),false));
        }
    }
    private static Vec3 relative(GuildHand f,long t){
        var q=f.step(t);
        return new Vec3(f.post().lx()-f.square().x()+q.dx(),0,f.post().lz()-f.square().z()+q.dz());
    }
    @Test void inspectEveryCrossingAtTwoOriginsIncludingAZeroAndNegativeAltitude(){
        var longWay=new HashSet<String>();
        for(var centre:List.of(BlockPos.ZERO,new BlockPos(42009,-25,-31917)))for(var g:GuildSquare.ALL){
            var route=ProofStreet.at(g,centre);
            assertNotNull(route,g.name());
            if(route.lane()>0)longWay.add(g.name());
            var points=route.way();
            assertEquals(2*ProofPulse.REACH,route.counter(true).distanceTo(route.counter(false)),.00001);
            var sweep=GuildHand.assigned(g,4);
            assertEquals(centre,ProofStreet.centre(sweep,ProofStreet.post(sweep,centre)));
            assertEquals(Vec3.atBottomCenterOf(ProofStreet.post(sweep,centre)),points.getFirst());
            var plan=CraftMarket.plan(g);
            var start=points.getFirst();
            for(var goal:points){
                double steps=Math.max(1,Math.ceil(start.distanceTo(goal)*10));
                for(int sample=0;sample<=steps;sample++){
                    var here=start.lerp(goal,sample/steps);
                    for(double dx:new double[]{-.31,.31})for(double dz:new double[]{-.31,.31}){
                        var local=BlockPos.containing(here.add(dx,0,dz)).subtract(centre);
                        int x=local.getX(),z=local.getZ();
                        assertNotNull(plan.at(x,0,z));
                        for(int y=1;y<3;y++){
                            var b=plan.at(x,y,z);
                            if(b!=null && !b.isAir())fail(g.name()+" blocked "+x+","+z+" "+b);
                        }
                    }
                }
                start=goal;
            }
        }
        assertEquals(Set.of("The Mail Train","Engine House"),longWay);
    }
}
