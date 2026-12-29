package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.HearingBook.*;
import static dev.wildercord.world.sites.oathhold.HearingInvite.*;
import static org.junit.jupiter.api.Assertions.*;

class HearingBookTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private final UUID tray=new UUID(17,813),cloth=new UUID(46,91),usher=new UUID(987,1),
        guest=new UUID(342,78),other=new UUID(73,98);

    @Test void allEightHearingsKeepTheOriginalTwoPrivateClaims(){
        var words=new HashSet<String>();
        var keys=new HashSet<String>();
        var cast=new HashSet<Integer>();
        int personal=0;
        for(var road:Petition.ALL){
            var story=HearingLines.forRoad(road);
            assertSame(road,story.petition());
            assertNotEquals(story.near(),story.far());
            for(var line:HearingLines.Line.values()){
                var role=story.role(line.who);
                cast.add(role.id());
                assertTrue(keys.add(story.key(line)));
                assertTrue(words.add(story.text(line)),story.text(line));
                assertTrue(story.text(line).length()>=10 && story.text(line).length()<153);
                assertEquals(road.side,role.side());
                assertEquals(role.usher(),line.who==2);
                if(!role.usher())assertEquals(road.claim(role.drill()).name(),role.name());
                if(line.personal()){
                    assertEquals(road.claim(role.drill()).purpose(),story.text(line));
                    personal++;
                }
            }
        }
        assertEquals(144,words.size());assertEquals(18,cast.size());assertEquals(16,personal);
    }
    @Test void changingThePublicRehearsalDoesNotPledgeAPlayersGrant(){
        for(var arch:Petition.ALL){
            var a=HearingLines.forRoad(arch).role(0);
            var b=HearingLines.forRoad(arch).role(1);
            var roll=CourtRoll.EMPTY;
            for(int route=JOIN;route<=ACKNOWLEDGE;route++){
                assertSame(roll,CourtVoice.step(roll,a,route));
                assertSame(roll,acknowledged(roll,a,route,false));
                if(route!=ACKNOWLEDGE)assertSame(roll,acknowledged(roll,a,route,true));
            }
            var only=acknowledged(roll,a,ACKNOWLEDGE,true);
            assertTrue(only.heard(arch,false));assertFalse(only.heard(arch,true));
            assertSame(only,only.pledge(arch,true));
            var second=acknowledged(only,b,ACKNOWLEDGE,true);
            assertTrue(second.both(arch));assertFalse(second.offered(arch));
            var accepted=CourtVoice.step(second,a,CourtVoice.LESSON);
            assertTrue(accepted.offered(arch) && accepted.drill(arch));
            assertFalse(accepted.delivered(arch));
            assertEquals(0,accepted.count());assertEquals(0,accepted.available());
            for(var entry:new CourtRoll[]{roll,only,second,accepted})for(var actor:new CourtGuest[]{a,b}){
                var original=CourtVoice.words(actor,entry,0);
                assertSame(original,append(original,false,false,false));
                for(var page:new dev.wildercord.folk.FolkTalk.Page[]{
                    append(original,true,false,false),append(original,false,true,true)}){
                    assertEquals(original.menu(),page.menu().subList(0,original.menu().size()));
                    assertTrue(page.menu().size()<=6);
                    assertEquals(original.remember(),page.remember());
                    assertEquals(original.words(),page.words());
                }
            }
        }
    }
    @Test void anEarlyCloseAndASecondVisitorCantConfirmAnEarlierProposal(){
        var session=GuestTurn.free(61).ask(guest,tray,70,1500);
        var plan=session.quote(guest,tray,CLOSE,81);
        assertTrue(plan.accepts(guest,tray,CLOSE,plan.version(),91));
        assertFalse(plan.accepts(guest,cloth,CLOSE,plan.version(),91));
        assertFalse(plan.accepts(other,tray,CLOSE,plan.version(),91));
        assertFalse(plan.accepts(guest,tray,CLOSE,plan.version(),plan.expires()));
        var released=plan.release();
        assertFalse(released.accepts(guest,tray,CLOSE,plan.version(),99));
        var next=released.ask(other,cloth,112,1500).quote(other,cloth,FAR,114);
        assertFalse(next.accepts(guest,tray,CLOSE,plan.version(),122));
        assertTrue(next.accepts(other,cloth,FAR,next.version(),122));
        assertEquals(FAR,HearingSession.weigh(55,60,0,50,56));
        assertEquals(CLOSE,HearingSession.weigh(55,60,19,50,56));
    }
    private static HearingBook again(HearingBook b){
        var data=CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        for(String key:new String[]{"visitor","grant","offered","host","school","friend","reward"})
            assertFalse(data.getAsJsonObject().has(key));
        var copy=CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
        assertEquals(b,copy);
        return copy;
    }
    @Test void presentingAndSeeingTheTrialAreTwoRecoverableSteps(){
        for(var arch:Petition.ALL)for(int mode:new int[]{CLOSE,FAR}){
            var pact=again(new HearingBook(arch.road.slot,tray,cloth,usher,mode,AGREED,19));
            assertTrue(pact.present(arch.road.slot,tray,cloth,usher));
            assertFalse(pact.present(arch.road.slot,cloth,tray,usher));
            assertFalse(pact.present(arch.road.slot,tray,cloth,other));
            assertSame(pact,pact.advance(TESTED,18));
            assertSame(pact,pact.advance(SEEN,22));
            var trial=again(pact.advance(TESTED,21));
            assertEquals(TESTED,trial.stage());
            assertSame(trial,trial.advance(TESTED,21));
            var witness=again(trial.advance(SEEN,27));
            assertEquals(34,witness.due());
            assertSame(witness,witness.advance(RECALLED,33));
            var done=again(witness.advance(RECALLED,36));
            assertEquals(mode,done.plan());assertFalse(done.ready(772));
        }
        var duplicate=new HearingBook(1,tray,tray,usher,CLOSE,AGREED,9);
        assertTrue(CODEC.encodeStart(JsonOps.INSTANCE,duplicate).isError());
    }
    @Test void everyOriginalApproachAndBothSightLinesStayOnAnOpenLane(){
        for(var q:Petition.ALL){
            var story=HearingLines.forRoad(q);
            long first=HearingRoute.opens(q)+24000L*22;
            assertFalse(HearingRoute.service(q,first-1));
            assertTrue(HearingRoute.service(q,first));
            assertFalse(HearingRoute.service(q,first+636));
            for(var other:Petition.ALL)if(other!=q && other.side==q.side)assertFalse(HearingRoute.service(other,first));
            var witness=story.role(2);
            var p=witness.post();
            var home=new BlockPos(p.lx(),p.ly(),p.lz());
            var route=HearingRoute.at(witness,home,q);
            var offset=HearingRoute.at(witness,home.offset(-83,76,434),q);
            double aisle=HearingRoute.aisle(witness,home);
            for(boolean far:new boolean[]{false,true}){
                assertTrue(route.mark(2,far).distanceTo(route.mark(0,far))<5.1);
                assertTrue(route.mark(2,far).distanceTo(route.mark(0,far))>1.7);
                for(int part=0;part<3;part++){
                    var f=story.role(part);
                    assertEquals(new BlockPos(f.post().lx(),17,f.post().lz()),route.position(f));
                    var start=Vec3.atBottomCenterOf(route.position(f));
                    var stop=route.mark(part,far);
                    assertTrue(offset.mark(part,far).distanceToSqr(stop.add(-83,76,434))<1e-8);
                    for(int t=0;t<618;t+=19){
                        var walk=f.step(t);
                        trace(start.add(walk.dx(),0,walk.dz()),stop,part,aisle);
                    }
                    if(f.usher())trace(stop,start,part,aisle);
                }
            }
        }
    }
    private static void trace(Vec3 at,Vec3 goal,int id,double aisle){
        for(int t=0;t<355;t++){
            var next=id==2?HearingRoute.next(at,goal,aisle):goal;
            at=at.add(NavePath.stride(at,next,id==2?.133:.092));
            for(double x:new double[]{at.x-.34,at.x+.34})for(double z:new double[]{at.z-.34,at.z+.34}){
                var block=BlockPos.containing(x,17,z);
                int a=block.getX(),b=block.getZ();
                for(int y=1;y<=2;y++){
                    var part=OathholdGreatHall.plan().at(a,y,b);
                    if(part==null)part=SovereignSteps.plan().at(a,y+16,b);
                    if(part!=null && !part.isAir())fail(block+" "+part);
                }
            }
            if(at.distanceToSqr(goal)<.00008)return;
        }
        fail("Stalled at "+at+" before "+goal);
    }
}
