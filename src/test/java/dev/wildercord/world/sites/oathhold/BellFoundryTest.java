package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class BellFoundryTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void keepTheOriginalRollAndAddTwentyThreeDistinctPairs(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(46,BellFoundry.ALL.size());
        var homes=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        var partners=new HashSet<Integer>();
        for(var f:BellFoundry.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertTrue(homes.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,census.stream().filter(h->h.lx()==p.lx() && h.ly()==p.ly() && h.lz()==p.lz()).count(),f.name());
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            assertSame(f,BellFoundry.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,BellFoundry.read(f.id(),p.archetype()));
            assertNull(BellFoundry.read(f.id(),OathholdCitizenRules.Archetype.GUILD_MASTER));
            assertSame(f,f.other().other());
            assertNotEquals(f.first(),f.other().first());
            assertSame(f.house(),f.other().house());
            assertEquals(f.district(),f.other().district());
            assertEquals(f.period(),f.other().period());
            assertEquals(f.offset(),f.other().offset());
            partners.add(f.pair());
        }
        assertEquals(23,partners.size());
    }
    @Test void decisionsTravelBetweenWitnessesInEitherOrderButNotBetweenVisitors(){
        var verdicts=new HashSet<String>();
        var calls=new HashSet<String>();
        for(var f:BellFoundry.ALL){
            var key=FounderVoice.key(f);
            var empty=dev.wildercord.folk.VisitorBook.EMPTY;
            var a=FoundryStories.of(f);
            assertEquals(0,FounderVoice.words(f,2,empty).remember());
            assertEquals(0,FounderVoice.words(f,5,empty).remember());
            var b=empty.with(key,FounderVoice.words(f,1,empty).remember());
            assertEquals(f.first()?1:2,b.find(key));
            assertEquals(0,FounderVoice.words(f,3,b).remember());
            assertEquals(0,FounderVoice.words(f.other(),4,b).remember());
            assertTrue(calls.add(FounderVoice.call(f,304-f.offset())));
            if(f.first())assertTrue(calls.add(FounderVoice.call(f,363-f.offset())));
            var c=b.with(key,FounderVoice.words(f.other(),1,b).remember());
            assertEquals(3,c.find(key));
            assertEquals(5,FounderVoice.words(f,0,c).menu().size());
            for(int n:new int[]{3,4}){
                var answer=FounderVoice.words(f,n,c);
                String line=answer.words().getString();
                assertEquals(n==3?a.accepted():a.declined(),line);
                if(f.first())assertTrue(verdicts.add(line));
                var done=c.with(key,answer.remember());
                assertEquals(line,FounderVoice.words(f.other(),0,done).words().getString());
                for(int route=0;route<=5;route++)assertEquals(0,FounderVoice.words(f,route,done).remember());
                assertEquals(0,empty.find(key));
            }
        }
        assertEquals(46,verdicts.size());
        assertEquals(69,calls.size());
    }
    @Test void allFourPatternMakersLeaveRoomToReachTheHotWax(){
        for(var b:BellMould.ALL){
            var wax=b.founder().other();
            for(int t=0;t<wax.period();t++){
                if(!b.hot(t) || b.since(t)>=14)continue;
                var a=wax.step(t);
                double space=wax.post().lz()+a.dz()-b.die().getZ();
                assertTrue(space>.64,b+" "+t+" "+space);
            }
        }
    }
    @Test void everyPairArrivesBeforeSpeakingAndBothMembersLeave(){
        for(var f:BellFoundry.ALL){
            var p=f.post();
            var mate=f.other();
            var last=f.step(-1);
            double length=0;
            int calls=0;
            for(int t=0;t<f.period();t++){
                var a=f.step(t);var b=mate.step(t);
                double gap=hypot(p.lx()+a.dx()-mate.post().lx()-b.dx(),p.lz()+a.dz()-mate.post().lz()-b.dz());
                assertTrue(gap>=1.42,()->"collision "+f+" "+gap);
                assertTrue(hypot(a.dx(),a.dz())+.363<p.tether(),f.name());
                double d=hypot(a.dx()-last.dx(),a.dz()-last.dz());
                assertTrue(d<.147,()->"stride "+d+" "+f.name());
                length+=d;
                last=a;
                if(f.call(t)>.1){
                    calls++;
                    assertEquals(0,mate.call(t));
                    assertEquals(1,f.meet(t));
                    assertTrue(gap<3,f.name());
                    assertTrue(d<.001,f.name());
                }
                if(f.tap(t)>.99)assertTrue(f.meet(t)>.9);
            }
            assertTrue(calls>=48);
            assertTrue(length>4.61,f.name());
        }
    }
    @Test void twoFeetClearThePostAndTheChairIncludingTheReturnTurn(){
        var west=new CivicPlan(BellCourt::walk);
        var used=new HashSet<BlockPos>();
        for(var f:BellFoundry.ALL){
            if(f.job().road())continue;
            var g=f.house().steps();
            var plan=f.job().gallery()?west:PalaceFalls.plan(g);
            for(int t=0;t<f.period();t++){
                var q=f.step(t);var p=f.post();
                for(double x:new double[]{-.341,.341})for(double z:new double[]{-.341,.341}){
                    var toe=BlockPos.containing(p.lx()+q.dx()+x+.5,p.ly(),p.lz()+q.dz()+z+.5);
                    if(!used.add(toe))continue;
                    int a=toe.getX(),b=toe.getZ();
                    if(!f.job().gallery()){
                        a-=g.x(0);
                        b+=128;
                    }
                    for(int y=1;y<=2;y++){
                        var block=plan.at(a,y,b);
                        assertTrue(block==null || block.isAir(),()->f+" "+toe+" "+block);
                    }
                }
            }
        }
        assertTrue(used.size()>330);
    }
}
