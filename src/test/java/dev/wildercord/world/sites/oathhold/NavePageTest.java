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
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static dev.wildercord.world.sites.oathhold.NavePage.*;
import static dev.wildercord.world.sites.oathhold.NaveStory.Line.*;
import static org.junit.jupiter.api.Assertions.*;

class NavePageTest {
    @Test void anAdjacentLampRoundLeavesRoomForEitherConversationAllDay(){
        for(int row=1;row<8;row++){
            var carrier=NaveStory.of(row).role(BEARER);
            var other=NaveStory.of(row-1).role(BEARER);
            var post=other.post();
            var aisle=NavePath.at(other,new BlockPos(post.lx(),post.ly(),post.lz()));
            var p=carrier.post();
            var home=Vec3.atBottomCenterOf(new BlockPos(p.lx(),p.ly(),p.lz()));
            double first=0,last=0;
            for(int tick=0;tick<carrier.period();tick++){
                var step=carrier.step(tick);
                var pos=home.add(step.dx(),0,step.dz());
                first=Math.min(first,step.dz());
                last=Math.max(last,step.dz());
                for(boolean desk:new boolean[]{false,true})for(boolean lamp:new boolean[]{false,true})
                    assertTrue(pos.distanceTo(aisle.spot(desk,lamp))>1.4,carrier.name());
            }
            assertTrue(first< -5.5 && last>3.4);
        }
    }

    @Test void theAisleAllowsABrushButPassingThePageStillNeedsAnExactMark(){
        var mark=new Vec3(152.6,186,-98.5);
        var jostled=new Vec3(152.606881372,186,-98.463670035);
        assertTrue(NavePath.within(jostled,mark,true));
        assertFalse(NavePath.within(jostled,mark,false));
        assertTrue(NavePath.within(jostled.add(NavePath.stride(jostled,mark,.048)),mark,false));
        assertFalse(NavePath.within(mark.add(.121,0,0),mark,true));
        assertFalse(NavePath.within(mark.add(0,.0625,0),mark,true));
        assertFalse(NavePath.within(mark.add(0,0,-.3),mark,true));
    }

    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private final UUID singer=new UUID(17,138),lamp=new UUID(19,948),reader=new UUID(988,3),
        visitor=new UUID(90,7),other=new UUID(98,71),paper=new UUID(13,9);

    @Test void twoPrivateLinesAndThreeRecognisableVoicesPerPew(){
        var texts=new HashSet<String>();
        var titles=new HashSet<String>();
        var names=new HashSet<String>();
        var ids=new HashSet<String>();
        int whispers=0;
        for(int row=0;row<8;row++){
            var scene=NaveStory.of(row);
            assertTrue(titles.add(scene.title()));
            for(var who:new LoftFolk.Trade[]{CHOIR,READER,BEARER}){
                var f=scene.role(who);
                assertSame(scene,NaveStory.of(f));
                assertSame(who,f.trade());
                assertTrue(names.add(f.name()));
                assertEquals(3,LoftVoice.tell(f,0,0,false,"").menu().size());
            }
            String name=scene.shortName(CHOIR);
            for(var word:NaveStory.Line.values()){
                String text=scene.text(word);
                assertTrue(ids.add(scene.key(word)));
                assertTrue(texts.add(text),text);
                assertTrue(text.length()>8 && text.length()<150,text);
                if(word.privateWord()){
                    whispers++;
                    assertEquals(CHOIR,word.who);
                }
            }
            for(var line:new NaveStory.Line[]{UNSIGNED,BEFORE,EVIDENCE,COMMON})
                assertFalse(scene.text(line).contains(name),scene.text(line));
            assertTrue(scene.text(INTRODUCTION).contains(name));
            assertTrue(scene.text(PERSONAL).contains(name));
        }
        assertEquals(160,ids.size());
        assertEquals(16,whispers);
        assertEquals(24,names.size());
    }
    @Test void guestConsentStaysWithTheSingerAndOneVisitor(){
        var no=GuestTurn.free(789);
        var ask=no.ask(visitor,singer,910,1210);
        assertTrue(ask.holds(visitor,singer,915));
        var quote=ask.quote(visitor,singer,NaveRelay.ASK_NAME,927);
        assertSame(quote,quote.ask(other,singer,930,1100));
        assertSame(quote,quote.quote(other,singer,NaveRelay.ASK_ALL,930));
        assertFalse(quote.accepts(other,singer,NaveRelay.ASK_NAME,quote.version(),934));
        assertFalse(quote.accepts(visitor,lamp,NaveRelay.ASK_NAME,quote.version(),934));
        assertFalse(quote.accepts(visitor,singer,NaveRelay.ASK_NAME,ask.version(),934));
        assertFalse(quote.accepts(visitor,singer,NaveRelay.ASK_NAME,quote.version(),quote.expires()));
        var change=quote.quote(visitor,singer,NaveRelay.ASK_ALL,952);
        assertFalse(change.accepts(visitor,singer,NaveRelay.ASK_NAME,quote.version(),954));
        assertTrue(change.accepts(visitor,singer,NaveRelay.ASK_ALL,change.version(),954));
        assertFalse(change.release().accepts(visitor,singer,NaveRelay.ASK_ALL,change.version(),955));
        assertFalse(NaveRelay.willingToSign(20,80,0,38));
        assertFalse(NaveRelay.willingToSign(35,56,0,0));
        assertTrue(NaveRelay.willingToSign(35,56,0,38));
        assertTrue(NaveRelay.willingToSign(35,56,11,0));
        assertEquals(MARGIN_MARK,NaveRelay.revision(false,99,10,24));
        assertEquals(MARGIN_MARK,NaveRelay.revision(true,10,82,-9));
        assertEquals(PERSONAL_MARK,NaveRelay.revision(true,58,82,0));
    }
    @Test void datedFromTheActualHandoffNoMagicDeliveryAtMidnight(){
        for(int row=0;row<8;row++)for(boolean signed:new boolean[]{false,true}){
            var first=make(row,singer,lamp,paper,signed,83);
            assertSame(first,first.advance(OUTWARD,reader,83,PLAIN));
            assertSame(first,first.advance(UNREAD,singer,83,PLAIN));
            var taken=reload(first).advance(OUTWARD,singer,84,PLAIN);
            assertEquals(85,taken.due());
            assertSame(taken,taken.advance(UNREAD,reader,84,PLAIN));
            assertSame(taken,taken.advance(UNREAD,singer,87,PLAIN));
            assertSame(taken,taken.advance(UNREAD,lamp,87,PLAIN));
            var waiting=reload(taken).advance(UNREAD,reader,91,PLAIN);
            assertEquals(reader,waiting.holder());
            assertSame(waiting,waiting.advance(WRITTEN,other,93,MARGIN_MARK));
            assertSame(waiting,waiting.advance(WRITTEN,reader,93,PLAIN));
            if(!signed)assertSame(waiting,waiting.advance(WRITTEN,reader,93,PERSONAL_MARK));
            var marked=reload(waiting).advance(WRITTEN,reader,98,signed?PERSONAL_MARK:MARGIN_MARK);
            var back=reload(marked).advance(RETURNING,reader,99,0);
            assertEquals(100,back.due());
            assertSame(back,back.advance(HOME,singer,99,0));
            assertSame(back,back.advance(HOME,other,120,0));
            var home=reload(back).advance(HOME,singer,120,0);
            assertEquals(singer,home.holder());
            assertEquals(signed?PERSONAL_MARK:MARGIN_MARK,home.change());
            var settled=reload(home).advance(SETTLED,singer,123,0);
            assertEquals(130,settled.due());
            assertSame(settled,settled.advance(FINISHED,singer,129,0));
            var done=reload(settled).advance(FINISHED,singer,130,0);
            assertFalse(reload(done).ready(Long.MAX_VALUE));
            assertEquals(paper,done.paper());
        }
        var confidence=new Confidence(visitor,paper);
        var personal=Confidence.CODEC.encodeStart(JsonOps.INSTANCE,confidence).getOrThrow();
        var kept=Confidence.CODEC.parse(JsonOps.INSTANCE,personal).getOrThrow();
        assertTrue(kept.belongs(visitor));
        assertFalse(kept.belongs(other));
        assertFalse(kept.belongs(NONE));
        var invalid=new NavePage(7,singer,lamp,reader,paper,false,PERSONAL_MARK,SETTLED,113);
        assertTrue(CODEC.encodeStart(JsonOps.INSTANCE,invalid).isError());
    }
    private static NavePage reload(NavePage page){
        var fields=CODEC.encodeStart(JsonOps.INSTANCE,page).getOrThrow();
        assertFalse(fields.getAsJsonObject().has("visitor"));
        assertFalse(fields.toString().contains(NaveStory.of(page.row()).text(SECRET)));
        var copy=CODEC.parse(JsonOps.INSTANCE,fields).getOrThrow();
        assertEquals(page,copy);
        return copy;
    }
    @Test void onlyTheAppointedAisleMustKeepTheReaderAndBearerAtWork(){
        for(var f:LoftFolk.ALL){
            long opens=NavePath.opens(f.street().ordinal())+24000L;
            assertFalse(NavePath.reserved(f,opens-301));
            assertEquals(f.nave(),NavePath.reserved(f,opens-300));
            assertEquals(f.nave(),NavePath.reserved(f,opens));
            assertEquals(f.nave(),NavePath.reserved(f,opens+1229));
            assertFalse(NavePath.reserved(f,opens+1230));
        }
    }
    @Test void realReturnLanesNeverCrossThePilgrimsLightsOrAnotherPost(){
        for(int row=0;row<8;row++){
            var scene=NaveStory.of(row);
            var bearer=scene.role(BEARER);
            var post=bearer.post();
            var place=new BlockPos(post.lx(),post.ly(),post.lz());
            var path=NavePath.at(bearer,place);
            var moved=NavePath.at(bearer,place.offset(-231,92,715));
            assertEquals(path.centre().offset(-231,92,715),moved.centre());
            for(var f:new LoftFolk[]{scene.role(CHOIR),scene.role(READER),bearer}){
                var a=f.post();
                var loc=new BlockPos(a.lx(),a.ly(),a.lz());
                assertEquals(path,NavePath.at(f,loc));
                boolean carries=f==bearer;
                for(boolean desk:new boolean[]{false,true}){
                    if(!carries && desk!=(f.trade()==READER))continue;
                    var goal=path.spot(desk,carries);
                    var home=Vec3.atBottomCenterOf(loc);
                    assertTrue(home.distanceTo(goal)<a.tether(),f.name());
                    for(int phase=0;phase<f.period();phase+=31){
                        var placeInRound=f.step(phase);
                        var at=home.add(placeInRound.dx(),0,placeInRound.dz());
                        walk(path,at,goal,carries);
                    }
                    if(carries)walk(path,goal,new Vec3(home.x,home.y,path.centre().getZ()+.5),true);
                }
            }
            long opens=NavePath.opens(row)+13*24000L;
            assertFalse(NavePath.service(row,opens-1));
            assertTrue(NavePath.service(row,opens));
            assertFalse(NavePath.service(row,opens+1230));
            for(int i=0;i<8;i++)if(i!=row)assertFalse(NavePath.service(i,opens));
        }
    }
    private static void walk(NavePath path,Vec3 at,Vec3 goal,boolean bearer){
        for(int ticks=0;ticks<268;ticks++){
            var to=bearer?path.next(at,goal):goal;
            at=at.add(NavePath.stride(at,to,bearer?NavePath.LAMP_STEP:NavePath.CHOIR_STEP));
            for(int j=0;j<3;j++)assertFalse(LoftWatch.onLight(at,new BlockPos(150,16,LoftWatch.altar(j))));
            for(double x:new double[]{at.x-.302,at.x+.302})for(double z:new double[]{at.z-.302,at.z+.302}){
                var tile=BlockPos.containing(x,17,z);
                for(int y=1;y<=2;y++){
                    var b=MothLoft.PLAN.at(tile.getX(),y,tile.getZ());
                    assertTrue(b==null || b.isAir(),()->tile+" "+b);
                }
            }
            if(at.distanceToSqr(goal)<.00008)return;
        }
        fail("Could not reach "+goal+" from "+at);
    }
}
