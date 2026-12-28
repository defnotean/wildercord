package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class FourPillowsTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void proofAndListeningAreSeparateAndReversingCannotAddAPatch(){
        var k=Keepsake.COLLAR;
        var b=Quilt.NONE;
        assertEquals(0,b.strength());
        assertSame(b,b.sew(k,k.bit,true));
        b=b.tell(k);
        assertSame(b,b.sew(k,0,true));
        assertSame(b,b.sew(k,Keepsake.TORC.bit,true));
        assertEquals(0,b.size());
        b=b.sew(k,k.bit,true);
        assertTrue(b.wind());
        assertEquals(32,b.seconds());
        var front=b.sew(k,k.bit,false);
        assertFalse(front.wind());
        assertEquals(1,front.size());
        assertSame(front,front.sew(k,k.bit,false));
        assertEquals(FourPillows.find(k).first(),front.title());
        b=b.meet(Ward.STILL).meet(Ward.LOOM);
        int done=0;
        for(var w:Ward.ALL){
            for(int i=0;i<4;i++){
                var g=w.token(i);
                b=b.tell(g).sew(g,Quilt.MASK,i%2==0);
                assertEquals(i%2==0,b.wind());
                assertEquals(++done+1,b.size());
                assertEquals(done/4,b.houses());
                assertEquals(done/4*6+30+b.size()*2,b.seconds());
                assertEquals(1+(b.size()>=4?1:0)+(b.size()>=12?1:0)+(b.size()>=24?1:0)+(b.size()==45?1:0),b.strength());
            }
        }
        assertEquals(Quilt.MASK,b.sewn());
        assertEquals(186,b.seconds());
        var ops=com.mojang.serialization.JsonOps.INSTANCE;
        assertEquals(b,Quilt.CODEC.parse(ops,Quilt.CODEC.encodeStart(ops,b).getOrThrow()).getOrThrow());
        var collar=b.sew(k,Quilt.MASK,true);
        assertEquals(45,collar.size());
        assertTrue(collar.wind());
        assertEquals(k.slot,collar.lead());
        assertEquals(Quilt.NONE,new Quilt(0,-1,-1,12,58));
        assertEquals(Quilt.MASK,new Quilt(-1,-1,-1,9,62).sewn());
    }
    @Test void theNextWardIsTheOneHoldingNewsEvenOnAPartlyFinishedBlanket(){
        var b=Quilt.NONE;
        assertEquals(Ward.STILL,Ward.suggest(Ward.chart(b,0)));
        b=b.meet(Ward.STILL);
        assertEquals(Ward.LOOM,Ward.suggest(Ward.chart(b,0)));
        b=b.meet(Ward.LOOM);
        assertEquals(Ward.ROOT.stop(),Ward.suggest(Ward.chart(b,0)));
        for(var w:Ward.ALL){
            for(int i=0;i<4;i++){
                var g=w.token(i);
                long proof=g.bit|b.sewn();
                long page=Ward.chart(b,proof);
                assertEquals(w.stop(),Ward.suggest(page));
                assertTrue(Ward.stop(w.stop(),page).hint().contains(FourPillows.find(g).name()));
                assertEquals(Ward.STILL,Ward.suggest(Ward.chart(b,proof|Keepsake.COLLAR.bit)));
                b=b.tell(g).sew(g,proof,false);
            }
        }
        assertEquals(Ward.LOOM,Ward.suggest(Ward.chart(b,0)));
    }
    @Test void everyPageHasAnExitAndOnlyTheOwnerCanGiveTheOrderToSew(){
        var openings=new HashSet<String>();
        for(var f:WardFolk.ALL){
            long gifts=Quilt.MASK;
            var b=new Quilt(gifts,gifts,0,3,1);
            var first=WardVoice.words(f,Quilt.NONE,0,0);
            assertTrue(openings.add(first.words().getString()),f.name());
            assertTrue(first.menu().size()<=4);
            for(boolean have:new boolean[]{false,true}){
                int pages=0,seen=0,pending=1;
                while((pending&~seen)!=0){
                    int index=Integer.numberOfTrailingZeros(pending&~seen);
                    seen|=1<<index;
                    var page=WardVoice.words(f,have?b:Quilt.NONE,have?gifts:0,index);
                    assertTrue(page.words().getString().length()<233,f.name()+" "+page.words().getString());
                    assertTrue(page.menu().size()>=1 && page.menu().size()<=4);
                    for(var choice:page.menu()){
                        assertTrue(choice.next()>=0 && choice.next()<=11);
                        pending|=1<<choice.next();
                    }
                    pages++;
                }
                assertTrue(pages>=5);
                assertEquals(have && f.story()!=null,(seen&(1<<2))!=0);
                assertEquals(have && f.story()!=null,(seen&(1<<3))!=0);
                assertEquals(!f.gate() && !f.resident(),(seen&(1<<9))!=0);
            }
        }
        assertEquals(94,openings.size());
    }
    @Test void everyBossGivesOnePersonAChoice(){
        var words=new HashSet<String>();
        var keys=new HashSet<Keepsake>();
        int count=0;
        for(var f:WardFolk.ALL){
            assertTrue(words.add(f.name()),f.name());
            var line=f.story();
            if(line==null)continue;
            count++;
            assertTrue(keys.add(line.gift()));
            assertEquals(line.name(),f.name());
            assertEquals(f.place(),Ward.printed(line.gift()));
            for(String s:new String[]{line.before(),line.after(),line.face(),line.reverse(),line.first(),line.second()}){
                assertTrue(s.length()>5 && s.length()<163,s);
                assertTrue(words.add(s),s);
            }
        }
        assertEquals(45,count);
        for(var k:Keepsake.values()){
            boolean in=k.slot<29 || k.slot>=32;
            assertEquals(in,keys.contains(k));
            assertEquals(in,Ward.printed(k)>=0);
        }
    }
    @Test void elevenWardBooksAndElevenPatternsAreFixedToTheirOwnStreets(){
        var drawings=new HashSet<String>();
        var books=new HashSet<String>();
        var pages=new HashSet<String>();
        var structures=new HashSet<CivicPlan>();
        for(var w:Ward.ALL){
            var h=WardHouse.at(w.house);
            assertSame(w,h.ward());
            assertTrue(books.add(h.title()) && h.title().length()<26);
            assertEquals(3,h.pages().size());
            for(var p:h.pages())assertTrue(pages.add(p) && p.length()<168,p);
            assertTrue(drawings.add(h.glass()));
            for(var row:h.glass().split("/"))assertEquals(7,row.length());
            var building=Garrison.plan(w.house);
            assertTrue(structures.add(building));
            var entrance=w.at(WardHouse.READER,WardHouse.DOOR).subtract(w.at(0,0));
            for(int y=1;y<=2;y++){
                var b=building.at(entrance.getX(),y,entrance.getZ());
                assertTrue(b==null||b.isAir(),w.title);
            }
            var sign=w.at(0,17).subtract(w.at(0,0));
            assertTrue(building.at(sign.getX(),14,sign.getZ()).is(h.wood()));
        }
    }
    @Test void elevenRotatedHousesUseFourDifferentPillowsEach(){
        var beds=new HashSet<BlockPos>();
        var roofs=new HashSet<WallCourt>();
        for(var w:Ward.ALL){
            assertTrue(roofs.add(w.house));
            for(int i=0;i<4;i++){
                var f=WardFolk.get(w.first+i+1);
                var home=w.at(Ward.bed(i),11);
                var p=f.post();
                assertEquals(home,new BlockPos(p.lx(),p.ly(),p.lz()));
                assertEquals(w.at(Ward.bed(i),8),f.pillow(home));
                assertEquals(w.at(Ward.bed(i),9),f.pillow(home).relative(f.head().getOpposite()));
                assertTrue(beds.add(f.pillow(home)));
                int rest=0;
                for(int t=0;t<24000;t++){
                    if(f.asleep(t))rest++;
                    if(t>=3400 && t<=13000)assertFalse(f.asleep(t));
                    assertEquals(f.asleep(t),f.asleep(t-24000));
                }
                assertEquals(8300,rest);
            }
        }
        assertEquals(11,roofs.size());
        assertEquals(44,beds.size());
        assertEquals(11,WallCourt.COURTS.stream().filter(q->q.use()==WallCourt.Use.INFIRMARY).count());
    }
    @Test void everyBodyHasOneSafePlaceAndCanReachTheEndOfItsRoute(){
        var roster=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(94,WardFolk.ALL.size());
        for(var f:WardFolk.ALL){
            var p=f.post();
            assertEquals(1,roster.stream().filter(q->q.lx()==p.lx() && q.ly()==p.ly() && q.lz()==p.lz()).count(),f.name());
            assertTrue(roster.contains(p),f.name());
            assertSame(f,WardFolk.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,WardFolk.read(f.id(),p.archetype()));
            assertTrue(f.gate() || f.house().stop()==f.place());
            int bx=f.gate()?0:f.house().at(0,0).getX();
            int bz=f.gate()?0:f.house().at(0,0).getZ();
            var plan=f.gate()?NeedleGates.PLAN:Garrison.plan(f.house().house);
            double length=0;
            for(double t=0;t<496;t+=.625){
                var q=f.step(t);
                var next=f.step(t+1);
                double x=p.lx()+q.dx(),z=p.lz()+q.dz();
                for(double tx:new double[]{x-.328,x+.328})for(double tz:new double[]{z-.328,z+.328}){
                    int u=(int)round(tx)-bx,v=(int)round(tz)-bz;
                    if(f.gate() && abs(u)==201 && v==-40)fail("Walked through the gate lectern "+f.name());
                    if(!f.gate()){
                        var door=f.house().at(WardHouse.READER,WardHouse.DOOR);
                        if(bx+u==door.getX() && bz+v==door.getZ())fail("Visitor book "+f.name());
                    }
                    if(f.resident())for(int bed=0;bed<4;bed++)for(int slot=8;slot<=9;slot++){
                        var p0=f.house().at(Ward.bed(bed),slot);
                        if(bx+u==p0.getX() && bz+v==p0.getZ())fail("Walked through the bed "+f.name());
                    }
                    for(int y=1;y<=2;y++){
                        var b=plan.at(u,y,v);
                        if(b!=null && !b.isAir())fail(f.name()+" "+u+" "+y+" "+v+" "+b);
                    }
                }
                double d=hypot(next.dx()-q.dx(),next.dz()-q.dz());
                assertTrue(d<(f.slow()?.079:.148),f.name());
                assertTrue(q.work()>=0 && q.work()<=1);
                length=max(length,hypot(q.dx(),q.dz()));
                for(var other:WardFolk.ALL){
                    if(other.id()>=f.id() || other.place()!=f.place())continue;
                    var a=other.step(t);
                    if(abs(z-other.post().lz()-a.dz())>.683)continue;
                    if(abs(x-other.post().lx()-a.dx())<.683)fail(f.name()+" walked through "+other.name());
                }
            }
            assertTrue(length>.81 && length<p.tether(),f.name());
        }
    }
}
