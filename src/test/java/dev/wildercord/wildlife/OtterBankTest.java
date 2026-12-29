package dev.wildercord.wildlife;

import java.util.UUID;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.wildlife.OtterRules.*;
import static org.junit.jupiter.api.Assertions.*;

class OtterBankTest {
    private final UUID a=new UUID(63,1),b=new UUID(41,2);
    @BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test void aTrustRecordAndHuntingRestExpireOnTheOriginalClock(){
        var visit=OtterBank.CLEAR.meal(a,120);
        assertTrue(visit.trusts(120));
        assertFalse(visit.trusts(119));
        assertFalse(visit.trusts(120+TRUST_TICKS));
        var breakTime=visit.chased(204).letGo(305,43);
        var tag=OtterBank.CODEC.encodeStart(NbtOps.INSTANCE,breakTime).getOrThrow();
        var again=OtterBank.CODEC.parse(NbtOps.INSTANCE,tag).getOrThrow().at(360);
        assertEquals(breakTime,again);
        assertEquals(a,again.visitor());
        assertTrue(again.pause()>360);
        assertEquals(204,again.hunt());
        assertSame(OtterBank.CLEAR,again.at(3600));
    }
    @Test void refeedingDoesNotResetRecentPayouts(){
        var first=OtterBank.CLEAR.meal(a,0);
        assertEquals(-GIFT_REST/2,first.gift());
        assertFalse(gifts(true,1,GIFT_REST/2-1-first.gift()));
        assertTrue(gifts(true,1,GIFT_REST/2-first.gift()));
        var again=first.brought(640).meal(b,645);
        assertEquals(b,again.visitor());
        assertEquals(640,again.gift());
        assertFalse(gifts(true,1,1245-again.gift()));
        assertSame(OtterBank.CLEAR,again.at(4500));
    }
    @Test void preferenceCanWinOverProximityAndFearCanTrumpEither(){
        assertTrue(OtterBank.wish(3.8,true,false,12,0,52)<OtterBank.wish(2,false,false,0,0,52));
        assertTrue(OtterBank.wish(3.8,true,false,12,34,52)>OtterBank.wish(2,false,false,0,0,52));
        assertFalse(OtterBank.willing(15,83,12,2,false));
        assertTrue(OtterBank.willing(15,83,12,2,true));
        assertFalse(OtterBank.willing(89,10,12,15,true));
        assertTrue(OtterBank.linger(84,83,true)>OtterBank.linger(84,83,false));
        assertTrue(OtterBank.linger(84,23,true)<OtterBank.linger(84,83,true));
    }
    @Test void knownParentsAreNotInterchangeableWithTheNearestAdult(){
        assertFalse(OtterBank.parent(true,false,.44,true));
        assertFalse(OtterBank.parent(true,true,.44,false));
        assertFalse(OtterBank.parent(true,true,1.4,true));
        assertTrue(OtterBank.parent(true,true,1.04,true));
        assertTrue(OtterBank.parent(false,false,.85,true));
    }
    @Test void reachingACommonHeadingRequiresActualMovementNotAPoseFlag(){
        for(int angle=-180;angle<180;angle+=15){
            var start=new Vec3(5,6,-2);
            var finish=start.add(new Vec3(5.85,0,0).yRot((float)Math.toRadians(angle)));
            float yaw=117,other=-73;
            var path=OtterGrip.between(start,finish,yaw);
            assertFalse(path.together(start,finish,yaw,other,false));
            int time=0;
            while(!path.together(start,finish,yaw,other,false) && time++<112){
                var one=path.paddle(start,finish,true,31);
                var two=path.paddle(finish,start,false,81);
                assertTrue(one.length()<.07 && two.length()<.09);
                double before=finish.distanceTo(start);
                start=start.add(one);
                finish=finish.add(two);
                assertTrue(finish.distanceTo(start)<before);
                yaw=path.turn(yaw,72);
                other=path.turn(other,22);
            }
            assertTrue(time>18 && time<=112);
            assertEquals(HOLD_GAP,start.distanceTo(finish),.023);
            assertFalse(path.together(start,finish.add(.17,0,0),yaw,other,true));
            assertFalse(path.together(start,finish.add(0,.31,0),yaw,other,true));
            assertFalse(path.together(start,finish,yaw,other+15,true));
        }
    }
    @Test void repeatedSecondsOnTheSurfaceConvergeWithoutPassingThroughThePartner(){
        var first=Vec3.ZERO;
        var second=new Vec3(1.3,.012,-2.4);
        var plan=OtterGrip.between(first,second,0);
        for(int step=0;step<500;step++){
            first=first.add(plan.paddle(first,second,true,72));
            second=second.add(plan.paddle(second,first,false,36));
            assertTrue(second.subtract(first).horizontalDistance()>=HOLD_GAP-.00001);
        }
        assertTrue(plan.together(first,second,plan.yaw(),plan.yaw()-360,false));
    }
}
