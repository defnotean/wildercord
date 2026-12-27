package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.SwordMesh;
import org.joml.Vector3f;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SandCard.*;
import static org.junit.jupiter.api.Assertions.*;

class SandCardTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void coloursAndStations(){
        var names=new HashSet<String>();
        var uniforms=new HashSet<Object>();
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(MastersRules.SCHOOLS,SandFighter.ALL.size());
        for(var f:SandFighter.ALL){
            assertTrue(names.add(f.name));
            assertTrue(uniforms.add(f.rig));
            assertTrue(f.rig.rank.sword());
            assertEquals(f.name().toLowerCase(java.util.Locale.ROOT),f.school());
            assertFalse(f.hello.equals(f.thanks));
            var post=f.post;
            assertEquals(1,all.stream().filter(k->k.lx()==post.lx() && k.lz()==post.lz() && k.ly()==post.ly()).count());
            assertSame(f,SandFighter.at(post.lx(),1,post.lz(),post.archetype()));
            assertEquals(new BlockPos(-612,0,0),f.floor(new BlockPos(post.lx(),1,post.lz())));
            assertSame(f,SandCard.fighter(rail(f)));
            assertNull(SandCard.read(rail(f)));
        }
        assertNull(SandCard.fighter(TrialPair.pack(18,7,6433246L)));
    }
    @Test void everyOpponentEveryCourtNoDuplicateBookings(){
        var pairs=new HashSet<String>();
        for(int n=0;n<192;n++){
            assertTrue(pairs.add(red(n).name+blue(n).name+lane(n)));
            for(var f:SandFighter.ALL){
                long now=n*INTERVAL+137;
                long future=next(now,f);
                assertTrue(future>n && future<=n+10);
                assertTrue(red(future)==f || blue(future)==f);
                long slot=when(now,f);
                int used=0;
                for(int i=n-2;i<=n;i++)if(red(i)==f || blue(i)==f)used++;
                assertEquals(used==0?0:1,used);
                if(used==0)assertEquals(Long.MIN_VALUE,slot);
                else assertTrue(slot<=n && slot>=n-2 && (red(slot)==f || blue(slot)==f));
            }
        }
        assertEquals(192,pairs.size());
    }
    @Test void initiativeAndDisplay(){
        long time=38246548903L;
        for(int n=0;n<64;n++)for(int answer:new int[]{-1,1}){
            for(int score:new int[]{0,1,4,5}){
                var card=draw(n,score,time,answer,0,16,0);
                assertEquals(answer==1?0:1,card.pass().leader());
                assertEquals(answer==1?1:0,draw(n,score,time,0,answer,0,17).pass().leader());
                assertEquals(card.points(card.pass().winner())==1,card.finalTouch());
                assertEquals(1+(score&3)+(score>>2),(card.after()&3)+(card.after()>>2));
                for(int seat=0;seat<2;seat++){
                    long wire=card.pack(seat);
                    assertSame(card.side(seat),fighter(wire));
                    var got=read(wire);
                    assertEquals(card.score(),got.score());
                    assertEquals(card.lane(),got.lane());
                    assertSame(card.red(),got.red());
                    assertSame(card.blue(),got.blue());
                    assertEquals(card.code(),got.code());
                    assertEquals(card.start(),got.start());
                    assertEquals(card.pass().beats(),got.pass().beats());
                }
            }
        }
    }
    @Test void bowAtTheBindOnlyChangesTheFinish(){
        int reversals=0;
        for(int n=0;n<192;n++){
            var a=draw(n,5,340,0,0,0,0);
            assertSame(a,a.signal(true,true));
            assertSame(a,a.signal(false,false));
            var b=a.signal(a.pass().winner()!=0,a.pass().winner()!=1);
            int finish=a.firstBind()+11;
            assertEquals(1-a.pass().winner(),b.pass().winner());
            assertEquals(b.start(),a.start());
            assertEquals(a.pass().duration(),b.pass().duration());
            assertEquals(a.pass().leader(),b.pass().leader());
            for(int i=0;i<=finish+5;i++)assertEquals(a.pass().sample(i),b.pass().sample(i));
            for(int k=0;k<2;k++)assertEquals(b.pass().beats(),read(b.pack(k)).pass().beats());
            reversals++;
        }
        assertEquals(192,reversals);
    }
    @Test void circleLeavesRoomForEveryPassAndItsReply(){
        var middle=BlockPos.ZERO;
        var variety=new HashSet<Integer>();
        int close=0;
        for(int n=0;n<192;n++){
            int score=0;
            int time=171;
            while(true){
                var card=draw(n,score,239L,0,0,0,0);
                var pass=card.pass();
                variety.add(pass.style());
                time+=pass.duration()+20;
                int cross=0,yield=0;
                for(int side=0;side<2;side++){
                    var start=Vec3.atBottomCenterOf(mark(middle,lane(n),side));
                    var last=start;
                    for(int t=0;t<=pass.duration();t++){
                        var m=pass.sample(t);
                        var next=card.place(middle,side,m);
                        var tile=BlockPos.containing(next);
                        assertTrue(last.distanceToSqr(next)<1.3);
                        assertTrue(Math.abs(next.z-start.z)<2.2);
                        assertTrue(Math.abs(next.x-start.x)<2.4);
                        var p=TournamentGround.PLAN;
                        assertNotNull(p.at(tile.getX(),0,tile.getZ()));
                        for(int y=1;y<=2;y++){
                            var b=p.at(tile.getX(),y,tile.getZ());
                            assertTrue(b==null || b.isAir());
                        }
                        last=next;
                        var q=pass.cue(t);
                        if(q==null)continue;
                        if(q.cue()==FencingPass.Cue.CROSS)cross++;
                        if(q.cue()==FencingPass.Cue.YIELD)yield++;
                    }
                    assertEquals(start,last);
                }
                assertEquals(2,yield);
                assertTrue(cross>=4);
                score=card.after();
                if(card.finalTouch())break;
                if(score==5)close++;
            }
            assertTrue(time<SPAN,"time "+time);
        }
        assertEquals(12,variety.size());
        assertTrue(close>30);
    }
    @Test void theInlaidSwordsMeetAtEveryMixedSchoolBind(){
        int samples=0;
        for(int n=0;n<192;n++)for(int opening:new int[]{LEAD,WAIT})
                for(int score:new int[]{0,1,5})for(int winner=0;winner<2;winner++){
            var card=draw(n,score,340,opening,0,0,0).signal(winner==0,winner==1);
            var pass=card.pass();
            for(int seat=0;seat<2;seat++){
                var f=card.side(seat);
                var steel=SwordMesh.practice(f.ordinal(),f.grade());
                float h=f.rig.height;
                boolean lead=pass.leader()==seat;
                for(float t=0;t<=pass.duration();t+=.5F){
                    var m=pass.sample(t);
                    if(m.from().meet()==null || !m.bound() && m.since()!=0)continue;
                    var grip=FighterRig.pose(m,lead,h,steel,false).weapon();
                    var meeting=FighterRig.crossing(m.from().meet(),m,lead,h);
                    if(m.bound())meeting.lerp(FighterRig.crossing(m.to().meet(),m,lead,h),m.amount());
                    var hand=grip.getTranslation(new Vector3f());
                    float reach=hand.distance(meeting);
                    var point=grip.transformPosition(steel.centerline(reach));
                    String context=f.name+" at "+t+" in "+pass.style()+" reach "+reach+"/"+steel.reach();
                    assertTrue(reach>4 && reach<steel.reach(),context);
                    assertEquals(0,point.distance(meeting),.015F,context);
                    assertTrue(steel.lowest(grip)>=-.02F,context);
                    samples++;
                }
            }
        }
        assertTrue(samples>200000);
    }
    @Test void everyVisitorHasOneFragmentOfAFightersStory(){
        var stories=new HashSet<String>();
        var endings=new HashSet<String>();
        var book=dev.wildercord.folk.VisitorBook.EMPTY;
        for(var f:SandFighter.ALL){
            assertTrue(endings.add(TerraceVoice.answer(f)));
            int heard=0;
            assertEquals(0,TerraceVoice.count(book,f));
            for(var h:SandStand.ALL)if(h.favourite()==f){
                String line=TerraceVoice.remark(h);
                assertTrue(line.length()>35 && line.length()<=154 && stories.add(line),line);
                book=book.with("gallery."+h.id(),1);
                assertEquals(++heard,TerraceVoice.count(book,f));
            }
            assertEquals(6,heard);
        }
        assertEquals(96,stories.size());
    }
    @Test void onlyOneSecondAndEveryPennantOnce(){
        var book=new SandCorner(0L);
        assertNull(book.coach());
        for(var f:SandFighter.ALL){
            book=book.choose(f,f.attack?LEAD:WAIT);
            assertTrue(book.favours(f));
            assertSame(f,book.coach());
            assertSame(book,book.result(SandFighter.ALL.get(f.ordinal()^1),true));
            book=book.result(f,false);
            assertTrue(book.seen(f));assertFalse(book.earned(f));assertFalse(book.taken(f));
            assertSame(book,book.receive(f));
            book=book.result(f,true).choose(null,0);
            assertTrue(book.earned(f));assertFalse(book.taken(f));
            assertNull(book.coach());
            book=book.receive(f);
            assertTrue(book.taken(f));assertSame(book,book.receive(f));
            assertEquals(f.ordinal()+1,book.total());
        }
        for(var f:SandFighter.ALL)assertTrue(book.seen(f) && book.taken(f) && book.earned(f));
    }
}
