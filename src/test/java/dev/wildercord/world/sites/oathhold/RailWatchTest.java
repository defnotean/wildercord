package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.WatchLights.*;
import static dev.wildercord.world.sites.oathhold.RailWatch.*;
import static org.junit.jupiter.api.Assertions.*;

final class RailWatchTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void allTwelveBedsHaveOneOwnerAndOneAwakeVoiceAtEveryHour(){
        var beds=new HashSet<BlockPos>();
        for(int i=0;i<6;i++){
            var a=RailWatch.get(i+1);
            var b=RailWatch.get(i+7);
            assertEquals(a.ship(),b.ship());
            assertNotEquals(a.late(),b.late());
            int asleep=0,other=0;
            for(int hour=0;hour<24000;hour++){
                if(a.asleep(hour))asleep++;
                if(b.asleep(hour))other++;
                if(a.asleep(hour) && b.asleep(hour))fail(a.name());
            }
            assertEquals(8800,asleep);
            assertEquals(8800,other);
            for(var f:List.of(a,b)){
                var p=f.post();
                var pillow=f.pillow(new BlockPos(p.lx(),p.ly(),p.lz()));
                assertEquals(-173,pillow.getZ());
                assertEquals(bunk(i),pillow.getX());
                assertTrue(beds.add(pillow));
                assertFalse(f.asleep(0) || f.asleep(12000));
                assertNotEquals(f.asleep(6000),f.asleep(18000));
            }
        }
        assertEquals(12,beds.size());
    }

    @Test void everyWatchCanWalkAndTurnAtTheBenchWithoutCrossingAFootboard(){
        var city=OathholdPopulation.sampleAllPlannedCitizens();
        var distinct=new HashSet<String>();
        var plan=OrderKeep.PLAN;
        for(var w:RailWatch.ALL){
            var a=w.post();
            assertTrue(distinct.add(w.name()));
            assertEquals(1,city.stream().filter(e->e.lx()==a.lx() && e.ly()==a.ly() && e.lz()==a.lz()).count());
            assertSame(w,at(a.lx(),a.ly(),a.lz(),a.archetype()));
            assertSame(w,RailWatch.read(w.id(),a.archetype()));
            assertNull(RailWatch.read(w.id(),a.archetype()==OathholdCitizenRules.Archetype.TOWNSFOLK?
                OathholdCitizenRules.Archetype.BLACKSMITH:OathholdCitizenRules.Archetype.TOWNSFOLK));
            if(w.berth())for(int z=-29;z<=-26;z++){
                int x=a.lx()-X;
                int floor=a.ly()-17;
                assertNotNull(plan.at(x,floor,z));
                for(int h=1;h<=2;h++){
                    var above=plan.at(x,floor+h,z);
                    assertTrue(above==null || above.isAir(),"blocked approach "+w.name());
                }
            }
            boolean moved=false,working=false,reply=false;
            var before=w.step(-1);
            for(int tick=0;tick<525;tick++){
                var q=w.step(tick);
                moved|=hypot(q.dx(),q.dz())>1;
                working|=q.work()>.9;
                reply|=w.speaking(tick);
                if(hypot(q.dx(),q.dz())>=a.tether())fail("tether "+w);
                if(hypot(q.dx()-before.dx(),q.dz()-before.dz())>.1481)fail("speed "+w);
                before=q;
                for(double cx:new double[]{-.35,.35})for(double cz:new double[]{-.35,.35}){
                    int x=(int)round(a.lx()-X+q.dx()+cx),z=(int)round(a.lz()-Z+q.dz()+cz);
                    int y=a.ly()-17;
                    var base=plan.at(x,y,z);
                    if(base==null || base.isAir())fail(w.name()+" over a drop "+x+" "+y+" "+z);
                    for(int k=1;k<=2;k++){
                        var b=plan.at(x,y+k,z);
                        if(b!=null && !b.isAir())fail(w.name()+" at "+x+" "+y+" "+z+" in "+b);
                    }
                }
            }
            assertTrue(moved && working && reply);
        }
        assertEquals(18,distinct.size());
    }

    @Test void pairsMeetFaceToFaceAndTakeTurnsSpeaking(){
        for(int id:new int[]{1,3,5,7,9,11,13,15,17}){
            var a=RailWatch.get(id);
            var b=RailWatch.get(id+1);
            int speeches=0;
            for(int t=0;t<500;t++){
                var p=a.step(t);
                var q=b.step(t);
                double gap=b.post().lx()+q.dx()-a.post().lx()-p.dx();
                if(gap<1.52)fail(a.name()+" passes through "+b.name());
                if(a.speaking(t) || b.speaking(t)){
                    assertNotEquals(a.speaking(t),b.speaking(t));
                    assertEquals(p.dz(),q.dz(),.001);
                    if(gap>3.14)fail("speaking at "+gap);
                    speeches++;
                }
            }
            assertTrue(speeches>50);
        }
    }

    @Test void eitherWatchCanComeFirstAndTheSameBoatCannotPayTwice(){
        var logs=new HashSet<BlockPos>();
        for(int i=0;i<6;i++)assertTrue(logs.add(logAt(BlockPos.ZERO,i)));
        for(int order=0;order<64;order++){
            int page=0,xp=0;
            for(int i=0;i<6;i++){
                int id=i+1+((order&1<<i)==0?0:6);
                int first=i%2==0?write(page,id):page|1<<i;
                assertEquals(0,reward(page,first));
                assertEquals(lit(page),lit(first));
                int next=write(first,id)|1<<i;
                xp+=reward(first,next);
                assertEquals(i+1,Integer.bitCount(lit(next)));
                int twin=write(next,id>6?id-6:id+6);
                assertEquals(0,reward(next,twin));
                assertEquals(twin,write(twin,id));
                assertEquals(twin,toggle(toggle(twin)));
                assertEquals(lit(twin),lit(toggle(twin)));
                page=twin;
            }
            assertEquals(480,xp);
            assertEquals(WatchLights.ALL,lit(page));
            assertTrue(hidden(toggle(page)));
            assertEquals(page,write(page,13));
            assertEquals(page,write(page,0));
        }
    }

    @Test void differentPeopleTellBothSidesAndNeverStrandAReader(){
        var lines=new HashSet<String>();
        for(var w:RailWatch.ALL){
            assertTrue(lines.add(w.memory()));
            assertTrue(lines.add(w.answer()));
            for(int n:new int[]{0,1<<3,63,1<<12,262143,524287})for(int k=0;k<7;k++){
                var page=RailVoice.words(w,n,k,6200);
                assertFalse(page.words().getString().isBlank());
                assertTrue(page.menu().size()>=1 && page.menu().size()<=3);
                if(page.words().getString().length()>197)fail(page.words().getString());
            }
        }
    }
}
