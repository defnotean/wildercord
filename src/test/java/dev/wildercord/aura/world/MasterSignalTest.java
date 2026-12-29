package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.MastersRules.Move.*;
import static org.junit.jupiter.api.Assertions.*;

final class MasterSignalTest {
    private static final String KEY="boss.wildercord.master.";

    @Test void rosterAndCountdownOnlyPublishWhenSomethingActuallyChanges(){
        var signal=new MasterSignal();
        assertEquals(KEY+"prepare",signal.lobby(0,1,15));
        assertNull(signal.lobby(0,1,15));
        assertEquals(KEY+"prepare",signal.lobby(0,2,15));
        assertEquals(KEY+"prepare",signal.lobby(0,2,14));
        assertEquals(KEY+"prepare",signal.lobby(1,2,14));
        assertNull(signal.lobby(1,2,14));
        assertEquals(KEY+"ready",signal.rest(1,false,false,false,false,false));
        assertEquals(KEY+"prepare",signal.lobby(1,2,14));
    }

    @Test void staleRecoveryAndGuardCannotSurviveEvenTheFirstTickOfAnyForm(){
        for(int school=0;school<16;school++){
            var signal=new MasterSignal();
            for(int i=0;i<SchoolForms.PER_SCHOOL;i++){
                var form=MasterTechniques.byId(SchoolForms.FIRST+school*SchoolForms.PER_SCHOOL+i);
                assertNotNull(form);
                assertEquals(KEY+"recover",signal.rest(school,false,false,false,false,true));
                assertEquals(form.translationKey(),signal.attack(school,TECHNIQUE,form,false,false,false));
                for(int tick=1;tick<form.lastImpact();tick++)
                    assertNull(signal.attack(school,TECHNIQUE,form,false,false,false));
                assertEquals(KEY+"guard",signal.rest(school,false,false,false,true,true));
                assertEquals(form.translationKey(),signal.attack(school,TECHNIQUE,form,false,false,false));
            }
        }
    }

    @Test void everyCommittedReplyAndInterruptionHasItsOwnBoundary(){
        var signal=new MasterSignal();
        assertEquals(KEY+"technique",signal.attack(0,TECHNIQUE,null,false,false,false));
        assertEquals(KEY+"sweep",signal.attack(0,SWEEP,null,false,false,false));
        assertNull(signal.attack(0,SWEEP,null,false,false,false));
        assertEquals(KEY+"pursuit_break",signal.attack(0,PURSUIT_BREAK,null,false,false,false));
        assertEquals(KEY+"pursuit_strike",signal.attack(0,PURSUIT_BREAK,null,true,false,false));
        assertEquals(KEY+"crosswind_reprise",signal.attack(1,CROSSWIND_REPRISE,null,false,false,false));
        assertEquals(KEY+"crosswind_reply",signal.attack(1,CROSSWIND_REPRISE,null,false,true,false));
        assertEquals(KEY+"stone_fracture",signal.attack(2,STONE_FRACTURE,null,false,false,false));
        assertEquals(KEY+"fracture_reply",signal.attack(2,STONE_FRACTURE,null,false,false,true));
        assertEquals(KEY+"broken",signal.rest(2,true,true,true,true,true));
        assertEquals(KEY+"afterburn",signal.rest(2,false,true,false,false,true));
        assertEquals(KEY+"breathing",signal.rest(2,false,false,true,false,true));
        assertEquals(KEY+"recover",signal.rest(2,false,false,false,false,true));
        assertNull(signal.rest(2,false,false,false,false,true));
        assertEquals(KEY+"ready",signal.rest(2,false,false,false,false,false));
        assertEquals(KEY+"ready",signal.rest(3,false,false,false,false,false));
    }
}
