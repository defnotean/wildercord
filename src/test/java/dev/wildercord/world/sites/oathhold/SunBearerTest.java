package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class SunBearerTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void onePairPerSchoolAndOnePermanentNameAndUniformPerAddress(){
        var names=new HashSet<String>();
        var roles=new HashSet<Integer>();
        var schools=new HashSet<SchoolDish>();
        var clothes=new HashSet<String>();
        var addresses=OathholdPopulation.sampleAllPlannedCitizens().stream()
            .collect(Collectors.groupingBy(p->p.lx()+" "+p.ly()+" "+p.lz(),Collectors.counting()));
        assertEquals(32,SunBearer.ALL.size());
        for(var f:SunBearer.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            var who=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            assertTrue(clothes.add(p.archetype()+"/"+who.skinTone()+"/"+CityDress.outfit(who,p.lx(),p.ly(),p.lz())));
            assertEquals(1L,addresses.get(p.lx()+" "+p.ly()+" "+p.lz()));
            assertSame(f,SunBearer.get(f.id()));
            assertSame(f,SunBearer.read(f.id(),p.archetype()));
            assertNull(SunBearer.read(f.id(),null));
            assertSame(f,SunBearer.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertNull(SunBearer.at(p.lx(),p.ly()+1,p.lz(),p.archetype()));
            int bits=ProcessionKind.encode(f);
            assertTrue(bits>ProcessionKind.COOK.base+StreetCook.people().size() && bits<ProcessionKind.WINGS.base);
            assertTrue(roles.add(bits));
            assertSame(f,ProcessionKind.decode(bits));
            assertSame(f,ProcessionKind.decode(bits|ProcessionKind.IN_STEP));
            assertSame(f,f.partner().partner());
            assertNotEquals(f.lantern(),f.partner().lantern());
            assertEquals(f.dish(),f.partner().dish());
            if(f.lantern())assertTrue(schools.add(f.dish()));
        }
        assertEquals(SchoolDish.ALL.size(),schools.size());
    }

    @Test void turnAtEachEndAndReturnToStepWithoutTeleporting(){
        for(var f:SunBearer.ALL){
            var other=f.partner();
            double far=0;
            int calls=0;
            for(int j=0;j<f.period();j++){
                double t=(1L<<34)+j+.418;
                var a=f.step(t);var b=f.step(t+1);var u=other.step(t);
                assertEquals(f.local(t),other.local(t),1.e-6);
                assertEquals(a.work(),u.work(),1.e-6);
                assertTrue(hypot(a.dx()-b.dx(),a.dz()-b.dz())<.148,"tether "+f.id()+" at "+j);
                assertTrue(abs(IEEEremainder(a.yaw()-b.yaw(),360))<12,"turn "+f.id()+" at "+j);
                double x=f.post().lx()+a.dx(),z=f.post().lz()+a.dz();
                double span=hypot(x-other.post().lx()-u.dx(),z-other.post().lz()-u.dz());
                assertTrue(span>=3.996);
                assertTrue(hypot(a.dx(),a.dz())<f.post().tether()-1);
                far=max(far,f.across()?abs(a.dx()):abs(a.dz()));
                if(f.call(t)>0){
                    assertEquals(0,other.call(t),1.e-6);
                    calls++;
                }
                if(f.toss(t)>.97)assertTrue(a.work()>.99);
            }
            assertTrue(calls>=84);
            assertEquals(f.reach(),far,1.e-4);
        }
        assertEquals(-1,RoadSalute.age(-1,0));
        for(long t:new long[]{0,1000,1L<<36})for(int i=0;i<2;i++){
            long stamp=t*2+i;
            assertEquals(-1,RoadSalute.age(stamp,t-1));
            assertEquals(0,RoadSalute.age(stamp,t));
            assertEquals(141.125,RoadSalute.age(stamp,t+141.125));
            assertEquals(-1,RoadSalute.age(stamp,t+142));
        }
    }

    @Test void allSixtyFourIntroductionsRememberTheChosenReplyOnBothSides(){
        var stories=new HashSet<String>();
        var calls=new HashSet<String>();
        var book=SecondHelping.EMPTY;
        for(var f:SunBearer.ALL){
            var g=f.partner();
            var encounter=HouseChants.of(f.dish());
            assertTrue(calls.add(SunVoice.call(f,book)));
            assertTrue(stories.add(f.lantern()?encounter.lampStory():encounter.wingStory()));
            for(int k=2;k<=3;k++){
                var h=VisitorBook.EMPTY;
                var story=SunVoice.words(f,h,book,SunVoice.STORY);
                assertEquals(k,story.menu().get(k-2).next());
                var send=SunVoice.words(f,h,book,k);
                assertTrue(send.words().getString().contains(g.name()));
                assertEquals(k,send.remember());
                h=h.with(SunVoice.key(f),send.remember());
                assertEquals(k,SunVoice.words(f,h,book,0).remember());
                assertEquals(0,SunVoice.completed(f,h));
                var receive=SunVoice.words(g,h,book,0);
                assertEquals(story.menu().get(k-2).text().getString(),receive.menu().getFirst().text().getString());
                var answer=SunVoice.words(g,h,book,receive.menu().getFirst().next());
                assertEquals(k==2?encounter.replyOne():encounter.replyTwo(),answer.words().getString());
                h=h.with(SunVoice.key(g),answer.remember());
                for(var part:new SunBearer[]{f,g}){
                    assertEquals(k+2,SunVoice.completed(part,h));
                    assertEquals(SunVoice.SHOW,SunVoice.words(part,h,book,0).menu().getFirst().next());
                    assertEquals(answer.words(),SunVoice.words(part,h,book,SunVoice.ANSWER).words());
                    assertEquals(0,SunVoice.completed(part,VisitorBook.EMPTY));
                    assertTrue(SunVoice.words(part,h,book,SunVoice.SHOW).menu().isEmpty());
                }
            }
        }
    }
}
