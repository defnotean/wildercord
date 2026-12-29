package dev.wildercord.aura.world;

import dev.wildercord.trials.TrialScore;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrialLandmarkTest {
    @Test void allTwentySevenRigClipsHaveBoundedMarkersWhichTurnWithTheBody() {
        for(var score:TrialScore.values()) {
            assertTrue(TrialLandmark.prepare(score),score.name());
            for(int slot=0;slot<=8;slot++) for(int t=0;t<=100;t++) {
                var at=TrialLandmark.offset(score,slot,0,t+357,t);
                var rotated=TrialLandmark.offset(score,slot,83,t+357,t);
                var id=score+" "+slot+" tick "+t;
                assertTrue(Double.isFinite(at.lengthSqr()) && at.y>.1 && at.y<6 && at.horizontalDistance()<5,id);
                assertEquals(0,at.yRot((float)Math.toRadians(-83)).distanceTo(rotated),.001,id);
                if(t==0 && slot>=2) assertEquals(TrialLandmark.offset(score,0,0,t+357,0),at,id);
            }
        }
    }

    @Test void breathingAndTravellingMoveTheSourceEvenBeforeAnAttack() {
        for(var score:TrialScore.values()) for(int slot:List.of(0,1)) {
            var start=TrialLandmark.offset(score,slot,13,0,0);
            double farthest=0;
            for(int t=1;t<100;t++)
                farthest=Math.max(farthest,start.distanceTo(TrialLandmark.offset(score,slot,13,t,t)));
            assertTrue(farthest>.01,score+" locked to body origin "+slot+" "+farthest);
        }
    }

    @Test void strideAlternatesBetweenRealClawsCloseToTheGround() {
        var first=TrialLandmark.foot(0,0);
        double moved=0;
        for(int t=0;t<56;t++) {
            var point=TrialLandmark.foot(0,t);
            assertTrue(Math.abs(point.y)<.02 && point.horizontalDistance()>1.4,"Lost contact "+t+" "+point);
            moved=Math.max(moved,first.distanceTo(point));
        }
        assertTrue(moved>2,"Repeated the same foot");
    }

    @Test void unknownActionsHaveSafeRestPositionsAndNoLookupsIntoOtherScenarios() {
        for(var score:TrialScore.values()) {
            var expected=TrialLandmark.rest(score,90);
            assertTrue(expected.y>2 && expected.y<3.3);
            assertEquals(expected,TrialLandmark.offset(score,-1,90,4,30));
            assertEquals(expected,TrialLandmark.offset(score,9,90,4,30));
        }
        assertTrue(TrialLandmark.rest(TrialScore.VAELKHOR,90).x<-.6);
    }
}
