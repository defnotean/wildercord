package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WingLessonTest {
    @BeforeAll static void bootstrap(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final int[] WALK={43,30,106,126};
    private static WingLesson.Turn start(GuildSquare a,int s){
        return new WingLesson.Turn(new BlockPos(a.x(),2,a.z()+17*s),s*a.number(),0,0,0);
    }
    @Test void everyBranchHasBothBenchesAndAllSixWorkingKeys(){
        var keys=new HashSet<BlockPos>();
        var pieces=new HashSet<String>();
        for(var a:GuildSquare.ALL){
            var plan=CraftMarket.plan(a);
            pieces.add(Tailwind.piece(a));
            for(int side:SIDES){
                for(int i=-1;i<=1;i++){
                    int x=i*3*side,z=side*17;
                    var b=plan.at(x,1,z);
                    assertTrue(b.is(i<0?COPPER:i==0?CHISELED_QUARTZ_BLOCK:TEAL),a+" "+i+" "+b);
                    assertTrue(plan.at(x,0,z).is(LIT));
                    assertTrue(keys.add(new BlockPos(x+a.x(),2,z+a.z())));
                    var above=plan.at(x,2,z);
                    assertTrue(above==null || above.isAir(),a+" blocked by "+above);
                }
            }
        }
        assertEquals(32,pieces.size());
        assertEquals(942,keys.size());
        assertTrue(KingfisherGate.PLAN.at(0,10,-2).is(LODESTONE));
        assertTrue(KingfisherGate.PLAN.at(-1,10,-3).is(COPPER));
        assertTrue(KingfisherGate.PLAN.at(1,10,-3).is(BOND));
        assertTrue(KingfisherGate.PLAN.at(-1,10,-1).is(TEAL));
        assertTrue(KingfisherGate.PLAN.at(1,10,-1).is(BRASS));
    }
    @Test void theOtherTilesNeverBlockTheTopFromACrouch(){
        for(int side:new int[]{-1,1})for(double eyes:new double[]{1.27,1.62}){
            for(int key:new int[]{-3,0,3}){
                var at=new BlockPos(key,0,0);
                var ray=WingLesson.face(at);
                var eye=new net.minecraft.world.phys.Vec3(.5,eyes,.5+side*2.216);
                var touch=eye.lerp(ray,(eyes-1)/(eyes-ray.y));
                assertEquals(at,BlockPos.containing(touch.x,.99,touch.z));
                assertTrue(ray.distanceTo(eye)<4.5);
            }
        }
    }
    @Test void everyPatternIsPlayableFromEitherSideAndAPlayerCannotSkipTheLesson(){
        var seen=new HashSet<String>();
        for(var a:GuildSquare.ALL)for(int s:SIDES){
            var turn=start(a,s);
            var pattern=new StringBuilder();
            var keys=new HashSet<Integer>();
            assertEquals(s,turn.side());
            while(!turn.done()){
                int n=turn.step(),k=turn.key(n);
                keys.add(k);
                int first=7;
                while(first<240 && !turn.open(first))first++;
                assertTrue(first<240,a.toString());
                if(a.quarter()==1 && n==0){
                    for(int j=0;j<4;j++){
                        assertEquals(turn.key(j),turn.shown(12+j*turn.pulse()));
                        assertEquals(WingLesson.HIDDEN,turn.shown(9+(j+1)*turn.pulse()));
                    }
                }
                if(a.quarter()==1)assertEquals(WingLesson.HIDDEN,turn.shown(first));
                else assertEquals(k,turn.shown(first));
                assertSame(turn,turn.hit(k,turn.under(),turn.since()+3));
                assertSame(turn,turn.hit(k,turn.under(),turn.since()+601));
                var wrong=turn.hit(k==1?-1:1,turn.under(),turn.since()+first);
                assertTrue(wrong.step()<=n);
                if(a.quarter()==2)assertSame(turn,turn.hit(k,!turn.under(),turn.since()+first));
                pattern.append(k).append(turn.under()?'d':'u').append(first);
                turn=turn.hit(k,turn.under(),turn.since()+first);
                assertEquals(n+1,turn.step(),a.toString());
            }
            assertEquals(3,keys.size());
            assertSame(turn,turn.hit(0,false,turn.since()+120));
            seen.add(a.quarter()+":"+pattern);
        }
        assertTrue(seen.size()>=30,"patterns "+seen.size());
    }
    @Test void theLampReplayAndSlowTideChangeTheCuesAsWellAsTheTiming(){
        var lamp=start(GuildSquare.get(43),1);
        lamp=lamp.hit(lamp.key(0),false,120);
        assertEquals(1,lamp.step());
        lamp=lamp.hit(0,true,131);
        assertEquals(0,lamp.step());
        lamp=lamp.hit(0,true,145);
        assertEquals(36,lamp.pulse());
        assertEquals(lamp.key(2),lamp.shown(91));
        assertFalse(lamp.open(120));
        var tide=start(GuildSquare.get(126),1);
        assertTrue(tide.open(52));
        tide=tide.hit(tide.key(0),false,12);
        tide=tide.hit(tide.key(0),false,28);
        assertFalse(tide.open(52));
        assertTrue(tide.open(80));
        assertTrue(tide.open(240));
        assertFalse(tide.open(160));
    }
    @Test void theBirdFollowsRealLettersAndTheOldSailKeepsWorkingUntilRefitted(){
        var b=GuildLetters.EMPTY;
        var progress=Tailwind.EMPTY;
        int bits=5;
        assertEquals(1,Tailwind.suggest(progress.ink(b,bits)));
        for(int k=0;k<4;k++){
            var a=GuildSquare.get(WALK[k]);
            var apprentice=GuildHand.assigned(a,1);
            var owner=GuildHand.assigned(a,0);
            int index=12+k;
            assertEquals(index,Tailwind.suggest(progress.ink(b,7)));
            assertEquals(apprentice.post().lx(),Tailwind.stop(index,progress.ink(b,7)).local().getX());
            b=b.visit(apprentice,3);
            assertEquals(owner.post().lx(),Tailwind.stop(index,progress.ink(b,7)).local().getX());
            b=b.visit(owner,4);
            assertEquals(start(a,1).centre(),Tailwind.stop(index,progress.ink(b,7)).local());
            assertFalse(Tailwind.stop(index,progress.ink(b,7)).done());
            assertSame(progress,progress.rig(4095));
            progress=progress.add(a);
            assertEquals(progress,progress.add(a));
            assertTrue(Tailwind.stop(index,progress.ink(b,7)).done());
            assertEquals(k+1,progress.count());
        }
        assertSame(progress,progress.rig(bits));
        assertEquals(16,Tailwind.suggest(progress.ink(b,7)));
        var first=progress.rig(7);
        assertTrue(first.built());
        assertSame(first,first.rig(4095));
        assertEquals(3,Tailwind.suggest(first.ink(b,7)));
        assertEquals(16,Tailwind.suggest(first.ink(b,4095)));
        int style=first.livery(b,7);
        assertEquals(0x8888,style&0x8888);
        assertEquals(style|1<<16,first.livery(b,4095));
        var pending=first.add(GuildSquare.get(157));
        assertEquals(style,pending.livery(b,7));
        assertFalse(WingLesson.model(Tailwind.EMPTY,b,7,-1).ready());
        assertFalse(WingLesson.model(pending,b,2,-1).ready());
        var preview=WingLesson.model(pending,b,7,-1);
        assertEquals(15,preview.fittings());
        assertFalse(preview.fitted());
        assertTrue(preview.ready());
        assertEquals(pending.rig(7).livery(b,7),preview.ink());
        var ready=WingLesson.model(pending.rig(7),b,7,54);
        assertTrue(ready.fitted());
        assertEquals(11,ready.age(65));
        assertEquals(ready.ink(),preview.ink());
        assertEquals(16,Tailwind.suggest(pending.ink(b,7)));
        assertFalse(Tailwind.stop(16,pending.ink(b,4095)).done());
        assertTrue(Tailwind.stop(16,pending.rig(7).ink(b,7)).done());
        assertEquals(3,Tailwind.suggest(pending.rig(7).ink(b,7)));
        assertNotEquals(style,pending.rig(7).livery(b,7));
        var encoded=Tailwind.CODEC.encodeStart(JsonOps.INSTANCE,pending).getOrThrow();
        assertEquals(pending,Tailwind.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow());
        assertEquals(Tailwind.EMPTY,new Tailwind(-1,-1));
        assertFalse(new Tailwind(first.parts(),1).built());
    }
    @Test void aLetterInAnotherShopSupersedesThePrintedExample(){
        for(var a:GuildSquare.ALL){
            var b=GuildLetters.EMPTY.visit(GuildHand.assigned(a,1),2);
            var proof=b.visit(GuildHand.assigned(a,0),4);
            int n=switch(a.quarter()){case 0->13;case 1->12;case 2->14;default->15;};
            var pin=Tailwind.stop(n,Tailwind.EMPTY.ink(proof,0));
            assertEquals(start(a,1).centre(),pin.local());
            assertTrue(pin.hint().length()<=165,pin.hint());
        }
    }
}
