package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.UUID;

import static dev.wildercord.aura.world.MasterCrossing.*;
import static dev.wildercord.aura.world.MasterCrossing.Result.*;
import static org.junit.jupiter.api.Assertions.*;

final class MasterCrossingTest {
    private static final UUID GUEST=new UUID(13,45);
    private static final Vec3 FRONT=new Vec3(0,0,1);

    @Test void contactSignalsKeepTheirSideWhenTheWorldClockIsLarge(){
        long now=125_000_000_023L;
        for(var kind:Result.values())for(int side:new int[]{1,-1}){
            long signal=pack(now,kind,side);
            assertEquals(now,started(signal));
            assertEquals(kind,result(signal));
            var shot=motion(signal,now+1,.5F,SchoolCadence.DAWN);
            assertEquals(side,shot.side());
            assertSame(shot,shot.forRig(false));
            assertEquals(-side,shot.forRig(true).side());
            assertEquals(shot,shot.forRig(true).forRig(true));
            assertSame(Reaction.NONE,Reaction.NONE.forRig(true));
            assertEquals(kind,shot.result());
            assertSame(Reaction.NONE,motion(signal,now-1,.9F,SchoolCadence.DAWN));
            assertSame(Reaction.NONE,motion(signal,now+16,0,SchoolCadence.DAWN));
            assertSame(Reaction.NONE,motion(signal,now,Float.NaN,SchoolCadence.DAWN));
        }
        assertEquals(CLEAR,pack(-1,FLANK,1));
        assertEquals(CLEAR,pack(Long.MAX_VALUE,GIVE,-1));
        assertSame(Reaction.NONE,motion(CLEAR,100,.3F,SchoolCadence.DAWN));
    }

    @Test void wristsCatchBeforeTheKneesSinkAndOnlyATurnRisesThroughIt(){
        for(var school:SchoolCadence.values())for(var kind:Result.values()){
            float grip=0,sink=0,rise=0;
            int wristAt=0,hipAt=0,highAt=0;
            for(int i=0;i<64;i++){
                var move=motion(pack(12,kind,1),12+i/4,(i%4)*.25F,school);
                assertTrue(move.stop()>=0 && move.stop()<=1 && move.press()>=0 && move.press()<=1);
                assertTrue(Math.abs(move.arc())<=1 && move.rise()>=0 && move.rise()<=1);
                if(move.stop()>grip){grip=move.stop();wristAt=i;}
                if(move.press()>sink){sink=move.press();hipAt=i;}
                if(move.rise()>rise){rise=move.rise();highAt=i;}
            }
            assertTrue(sink>.68F);
            if(kind==FLANK)assertEquals(0,grip);
            else assertTrue(grip>.67F && wristAt<hipAt);
            if(kind==TURN)assertTrue(rise>.98F && hipAt<highAt);
            else assertEquals(0,rise);
        }
    }

    @Test void everySchoolHasItsOwnTwoSidedAnswerAndKeepsTheExistingBudget(){
        var profiles=new HashSet<Answers>();
        for(var style:SchoolReading.values()){
            var plan=answers(style);
            assertTrue(profiles.add(plan),style.toString());
            int school=style.ordinal();
            var left=plan.choose(school,1,0,0,3,100);
            var right=plan.choose(school,-1,0,0,3,100);
            assertNotNull(left);
            assertNotNull(right);
            assertNotEquals(left.id(),right.id());
            var reserve=plan.choose(school,1,left.id(),right.id(),3,100);
            assertNotNull(reserve);
            for(var pick:new SchoolForms.Form[]{left,right,reserve}){
                assertEquals(school,pick.school());
                assertTrue(pick.combo().impact(0)>=9);
                assertTrue(pick.combo().recovery()>=7);
            }
            assertNotEquals(left.id(),reserve.id());
            assertNotEquals(right.id(),reserve.id());
            assertNull(plan.choose(school,1,0,0,3,MastersRules.ATTACK_COST));
            assertNull(plan.choose(school,1,0,0,3,Double.NaN));
            assertNull(plan.choose(school,1,0,0,10,100));
        }
        assertEquals(MastersRules.SCHOOLS,profiles.size());
    }

    @Test void theCounterWaitsForTheBraceAndCannotFollowAFlankOrAnotherVisitor(){
        for(int when=100;when<=107;when++){
            var reply=turned(GUEST,FRONT,-1,when,112);
            assertTrue(reply.ready()>=when+11 && reply.ready()>112);
            var visitor=new Vec3(-.3,0,2.63);
            var style=SchoolReading.DAWN;
            assertNull(reply.choose(style,GUEST,visitor,reply.ready()-1,0,0,100));
            assertEquals(1258,reply.choose(style,GUEST,visitor,reply.ready(),0,0,100).id());
            assertNull(reply.choose(style,new UUID(13,46),visitor,reply.ready(),0,0,100));
            assertNull(reply.choose(style,GUEST,visitor,reply.ready()+6,0,0,100));
            for(var d:new Vec3[]{visitor.scale(-1),new Vec3(2.9,0,2.8),new Vec3(0,0,5),
                    Vec3.ZERO,new Vec3(0,1.4,2),new Vec3(0,Double.NaN,2)})
                assertFalse(reply.follows(GUEST,d,reply.ready()),d.toString());
        }
    }

    @Test void theCatchAllowsAPlantedAnswerBeforeIntentAppears(){
        var vectors=new HashSet<Vec3>();
        for(var school:SchoolCadence.values()){
            var centre=recoil(school,Vec3.ZERO,FRONT);
            assertTrue(vectors.add(centre));
            assertTrue(centre.z>.12 && centre.z<.2 && centre.y>0 && centre.y<.05);
            assertEquals(0,centre.x,1.e-10);
            var contact=new Vec3(.72,1.06,2.5);
            var push=recoil(school,contact,FRONT);
            assertEquals(centre.z,push.horizontalDistance(),1.e-8);
            assertEquals(push.z*contact.x,push.x*contact.z,1.e-8);
            var reply=turned(GUEST,FRONT,1,10,20);
            assertTrue(reply.ready()>=10+REEL+4);
            assertTrue(reply.follows(GUEST,contact.add(push),reply.ready()));
        }
    }

    @Test void bothSidesRotateWithTheOriginalBearing(){
        for(int angle=0;angle<360;angle++){
            var n=FRONT.yRot((float)Math.toRadians(angle));
            var lateral=new Vec3(n.z,0,-n.x);
            for(int side:new int[]{-1,1}){
                var delta=n.scale(2).add(lateral.scale(side*.3));
                assertEquals(side,hand(n,delta));
                var reply=turned(GUEST,n,side,72,80);
                assertTrue(reply.follows(GUEST,delta,84));
                assertFalse(reply.follows(GUEST,lateral.scale(side*2),84));
                assertFalse(reply.follows(GUEST,n.scale(-2),84));
            }
        }
    }
}
