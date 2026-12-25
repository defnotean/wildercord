package dev.wildercord.ocean;

import java.util.EnumSet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.ocean.AbyssalHunt.*;

class AbyssalHuntTest {
    @Test
    void timingAndAdmissionOfAllSevenAttacks() {
        assertNull(AbyssalHunt.byId(0));
        var all=EnumSet.noneOf(AbyssalHunt.class);
        for(int phase=1;phase<=3;phase++) {
            var local=EnumSet.noneOf(AbyssalHunt.class);
            for(int i=0;i<18;i++) {
                var a=AbyssalHunt.choose(phase,i,6);
                local.add(a);
                assertSame(a,AbyssalHunt.byId(a.id));
                assertFalse(EnumSet.of(BITE,BREACH,WHIP).contains(AbyssalHunt.choose(phase,i,19)));
            }
            assertEquals(phase==1?5:7,local.size());
            all.addAll(local);
        }
        assertEquals(7,all.size());
        var track=Track.aim(Vec3.ZERO,new Vec3(0,0,7));
        for(var a:all) {
            assertEquals(0,a.weight(0),.0001);
            assertEquals(0,a.weight(a.duration()),.0001);
            for(int i=0;i<a.count();i++) {
                int at=a.impact(i);
                assertTrue(a.warning(i)>=12);
                assertEquals(1,a.weight(at),.0001);
                assertEquals(1,a.clipTime(at),.0001);
                assertTrue(a.clipTime(at-1)<1);
                assertTrue(a.clipTime(at+1)>1);
                var field=a.field(track,track.mark().add(1,1,0),i);
                boolean escape=false,damage=false;
                for(int y=-12;y<=12;y++) for(int z=0;z<=15;z++) {
                    boolean hit=field.hits(new Vec3(0,y,z));
                    escape|=!hit;
                    damage|=hit;
                }
                assertTrue(escape && damage,a+" beat "+i);
            }
        }
    }

    @Test
    void aDiverCanDuckTheBeamRiseOverTheTailAndStayClearOfTheNet() {
        var t=Track.aim(Vec3.ZERO,new Vec3(0,0,6));
        var beam=HYDRO_BEAM.field(t,t.mark(),0);
        assertTrue(beam.hits(t.mark()));
        assertFalse(beam.hits(t.mark().add(0,-1.3,0)));
        assertFalse(beam.hits(new Vec3(0,0,25)));
        assertFalse(HYDRO_BEAM.field(t,t.mark(),1).hits(t.mark()));
        assertFalse(WHIP.field(t,t.mark(),0).hits(t.mark().add(0,1.72,0)));
        assertTrue(WHIP.field(t,t.mark(),1).hits(t.mark().add(0,1.72,0)));
        assertFalse(NET.field(t,t.mark(),0).hits(t.mark().add(2,0,0)));
        assertFalse(NET.field(t,t.mark(),1).hits(t.mark().add(0,2,0)));
        assertTrue(LANTERN.field(t,t.mark().add(4,0,0),1).hits(t.mark().add(4,0,0)));
        assertFalse(LANTERN.field(t,t.mark().add(4,0,0),2).hits(t.mark()));
    }

    @Test
    void straightUpStraightDownAndCoincidentRemainWellDefined() {
        for(var target:new Vec3[]{new Vec3(0,12,0),new Vec3(0,-8,0),Vec3.ZERO}) {
            var t=Track.aim(Vec3.ZERO,target);
            assertEquals(1,t.forward().length(),1.e-4);
            assertEquals(1,t.side().length(),1.e-4);
            assertEquals(1,t.vertical().length(),1.e-4);
            assertEquals(0,t.forward().dot(t.side()),1.e-4);
            for(var a:AbyssalHunt.values()) for(int i=0;i<a.count();i++)
                assertFalse(a.field(t,target,i).hits(new Vec3(47,46,47)));
        }
    }
}
