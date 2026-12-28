package dev.wildercord.aura.world;

import java.util.EnumSet;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RibbonLesson.*;
import static dev.wildercord.aura.world.RibbonLesson.Step.*;
import static org.junit.jupiter.api.Assertions.*;

class RibbonLessonTest {
    @Test void eightDifferentSequencesShowAllFourCues(){
        var patterns=new HashSet<String>();
        for(int style=0;style<8;style++){
            var s=new Start(273541,style);
            String pattern="";
            assertEquals(-1,s.round(s.first()-1));
            var taught=EnumSet.noneOf(Step.class);
            for(int n=0;n<4;n++){
                assertTrue(taught.add(s.cue(n)));
                pattern+=s.cue(n);
                assertEquals(n,s.round(s.beat(n)));
                assertEquals(n,s.round(s.beat(n+1)-1));
            }
            assertTrue(patterns.add(pattern));
            assertEquals(4,s.round(s.beat(4)));
        }
    }

    @Test void directionsAreExclusiveAndAJumpMustLeaveTheGround(){
        for(var move:Step.values()){
            assertFalse(move.accepts(0,0,false,false));
            assertEquals(move==LEFT,move.accepts(-.48,0,false,false));
            assertEquals(move==RIGHT,move.accepts(.65,0,false,false));
            assertEquals(move==BOW,move.accepts(-.82,0,true,false));
            assertEquals(move==SPRING,move.accepts(.52,.65,false,true));
            assertFalse(move.accepts(-.68,.36,false,true));
        }
    }
    @Test void theFirstLessonIsPersonalAndDoesNotUseAnotherInvitation(){
        var lines=new HashSet<String>();
        for(var role:SectCast.values()){
            assertTrue(lines.add(ending(role,true)));
            assertNotEquals(ending(role,true),ending(role,false));
            assertFalse(first(role).isBlank());
            var a=new Friendship.Memory(role.rig());
            var next=a.share(Friendship.Part.TURN,8,12,0);
            assertSame(next,next.share(Friendship.Part.TURN,6,12,0));
            assertFalse(next.available(Friendship.Part.TURN,11));
            assertTrue(next.available(Friendship.Part.WALK,12));
            assertTrue(next.available(Friendship.Part.PRACTICE,12));
            assertTrue(next.available(Friendship.Part.CATCH,12));
            assertEquals(0,next.practices());
            assertEquals(14,next.share(Friendship.Part.TURN,6,13,0).affinity());
        }
    }
}
