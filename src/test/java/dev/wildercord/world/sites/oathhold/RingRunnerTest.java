package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.world.sites.oathhold.LongRound.Course;
import dev.wildercord.world.sites.oathhold.LongRound.Ledger;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class RingRunnerTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void assignedToTheRightCounterOnAllFourWalls(){
        assertEquals(134,RingRunner.ALL.size());
        var names=new HashSet<String>();
        var lines=new HashSet<String>();
        var posts=new HashSet<BlockPos>();
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        for(var f:RingRunner.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertTrue(lines.add(f.story().opening()));
            assertTrue(lines.add(f.story().reply()));
            assertTrue(posts.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertEquals(1,census.stream().filter(a->p.lx()==a.lx() && p.ly()==a.ly() && p.lz()==a.lz()).count());
            assertTrue(census.contains(p));
            assertSame(f,RingRunner.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,RingRunner.read(f.id(),p.archetype()));
            assertNull(RingRunner.read(f.id(),OathholdCitizenRules.Archetype.NOBLE_PATRON));
            assertNull(RingRunner.at(p.lx(),p.ly()+1,p.lz(),p.archetype()));
            assertEquals(1536+f.id(),ProcessionKind.encode(f));
        }
        assertEquals(268,lines.size());
    }

    @Test void fourStripesWithoutACornerOrAFerry(){
        var city=new BlockPos(5712,91,-3472);
        var receivers=new HashSet<RingRunner>();
        int courses=0;
        for(var f:RingRunner.ALL)for(int sign:new int[]{-1,1}){
            var leg=new Course(city,f.id(),sign,0,0);
            if(f.ahead(3*sign)==null){
                assertNull(leg.next());
                continue;
            }
            courses++;
            receivers.add(f.ahead(3*sign));
            var previous=leg.mark();
            for(int i=0;i<4;i++){
                var station=leg.next();
                assertSame(f.ahead(i*sign),station);
                assertSame(f,station.ahead(-i*sign));
                assertEquals(i==0?0:48,previous.distManhattan(leg.mark()));
                var here=Vec3.atBottomCenterOf(leg.mark().above());
                assertTrue(leg.onStripe(here));
                assertTrue(leg.onStripe(here.add(0,1.244,0)));
                assertFalse(leg.onStripe(here.add(0,3,0)));
                assertFalse(leg.onStripe(here.add(4,0,4)));
                if(i>0)assertFalse(leg.onStripe(Vec3.atBottomCenterOf(previous.above())));
                previous=leg.mark();
                var save=Course.CODEC.encodeStart(JsonOps.INSTANCE,leg).getOrThrow();
                assertEquals(leg,Course.CODEC.parse(JsonOps.INSTANCE,save).getOrThrow());
                leg=leg.cross(7000000016L+i*165);
                assertEquals(7000000016L,leg.start());
            }
            assertNull(leg.next());
        }
        assertEquals(220,courses);
        assertEquals(134,receivers.size());
        assertNull(new Course(city,0,1,0,0).next());
        assertNull(new Course(city,15,0,0,0).next());
        assertNull(new Course(city,99,2,2,0).next());
    }

    @Test void payOnceBySignAndRememberEveryAddress(){
        var book=Ledger.EMPTY;
        var xp=0;
        for(var f:RingRunner.ALL){
            var next=book.post(f,2188-f.id());
            assertTrue(next.delivered(f));
            assertEquals(0,next.gain(next.post(f,188)));
            assertEquals(next,next.post(f,8000));
            xp+=book.gain(next);
            book=next;
        }
        assertEquals(7,book.count());
        assertEquals(134,book.homes().size());
        assertEquals(2188-134,book.best());
        assertEquals(490,xp);
        assertEquals(book,Ledger.CODEC.parse(JsonOps.INSTANCE,Ledger.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow()).getOrThrow());
        assertEquals(0,Wayfarer.percent(2));
        assertEquals(10,Wayfarer.percent(3));
        assertEquals(10,Wayfarer.percent(6));
        assertEquals(20,Wayfarer.percent(7));
    }

    @Test void pausesAreTimedButAShortcutCannotEraseAPersonalBest(){
        var timer=new LongRound.Stopwatch(Vec3.ZERO);
        assertTrue(timer.keep(Vec3.ZERO,true));
        assertTrue(timer.keep(new Vec3(.63,1,.5),true));
        assertTrue(timer.keep(new Vec3(.63,1,.5),true));
        assertFalse(timer.keep(new Vec3(48,1,.5),true));
        assertFalse(timer.keep(Vec3.ZERO,false));
        var runner=RingRunner.get(9);
        var late=Ledger.EMPTY.post(runner,0);
        assertTrue(late.delivered(runner));
        assertEquals(0,late.best());
        assertEquals(663,late.post(runner,663).post(runner,0).best());
    }

    @Test void carriersCanStopOrAskForDirections(){
        for(var f:RingRunner.ALL){
            var way=f.ahead(3)==null?-1:1;
            var route=new Course(BlockPos.ZERO,f.id(),way,0,0);
            for(int i=0;i<=10;i++){
                for(var state:new Course[]{route,null,route.cross(0)}){
                    var page=RingVoice.words(f,Ledger.EMPTY,state,i);
                    assertTrue(page.menu().size()>=1 && page.menu().size()<=3);
                    assertTrue(page.words().getString().length()<197,page.words().getString());
                }
            }
            var first=RingVoice.words(f,Ledger.EMPTY,null,0);
            var reply=RingVoice.words(f,Ledger.EMPTY.post(f,600),null,0);
            assertEquals(f.story().opening(),first.words().getString());
            assertEquals(f.story().reply(),reply.words().getString());
        }
    }

    private static void free(CivicPlan plan,RingRunner f,double dx,double dz){
        var q=f.yard();
        int x=f.post().lx()-q.x(0,0)+(int)floor(.5+dx);
        int z=f.post().lz()-q.z(0,0)+(int)floor(.5+dz);
        if(plan.at(x,0,z)==null)fail("missed road "+f.id()+" "+x+" "+z);
        for(int i=1;i<=2;i++){
            var state=plan.at(x,i,z);
            if(state!=null && !state.isAir())fail("blocked "+f.id()+" "+x+" "+z+" "+state);
        }
    }

    @Test void aLateJoinAndInterruptedWalkBothRecoverWithoutCuttingThroughTheShop(){
        for(var f:RingRunner.ALL){
            var plan=Garrison.plan(f.yard());
            double dx=0,dz=0;
            double far=0;
            int home=0,street=0;
            for(int t=0;t<f.period()*3;t++){
                var target=f.step(t);
                var aim=f.catchUp(target,dx,dz);
                double x=aim.dx()-dx,z=aim.dz()-dz;
                var r=hypot(x,z);
                if(r>.003){
                    double speed=min(1,.148/r);
                    free(plan,f,dx+x*(speed+.341/r),dz+z*(speed+.341/r));
                    dx+=x*speed;dz+=z*speed;
                }
                free(plan,f,dx-.306,dz-.306);
                free(plan,f,dx+.306,dz+.306);
                far=max(far,hypot(dx,dz));
                if(t>=f.period()*2){
                    if(hypot(dx,dz)<.21)home++;
                    if(f.call(t) && hypot(target.dx()-dx,target.dz()-dz)<.28)street++;
                }
                if(t==f.period()+39)t+=217;
            }
            assertTrue(far<f.post().tether());
            assertTrue(home>30 && street>30,"stall "+f.id()+" home "+home+" road "+street);
        }
    }
}
