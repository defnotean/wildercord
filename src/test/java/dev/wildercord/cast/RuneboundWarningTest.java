package dev.wildercord.cast;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.OmenScatter;
import dev.wildercord.content.LightOption;
import dev.wildercord.content.SpellCircleOption;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.SpellCompiler;
import dev.wildercord.spell.SpellNumbers;
import dev.wildercord.spell.SpellPlan;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static dev.wildercord.spell.Runes.*;
import static org.junit.jupiter.api.Assertions.*;

class RuneboundWarningTest {
    private static final Vec3 FEET=new Vec3(2,64,10), GAZE=new Vec3(-6,65,15);
    private static final RuneWake.Medium INK=new RuneWake.Medium(Omen.INK,0x414166);

    private static SpellPlan.Group group(RuneDef... runes){
        return SpellCompiler.compile(List.of(runes)).root().groups.getFirst();
    }

    @Test void casterFieldsAndAimedFieldsUseDifferentAnchors(){
        for(var shape:List.of(DOMAIN,RING,NOVA,BURST,RAIN,PILLAR,MINE,TOTEM,ZONE)){
            var g=group(shape,HARM);
            var marks=RuneWake.areas(g,INK,FEET,GAZE);
            assertEquals(1,marks.size(),shape.path());
            var spot=marks.getFirst();
            assertEquals(List.of(DOMAIN,RING,NOVA,BURST).contains(shape)?FEET:GAZE,spot.origin(),shape.path());
            assertTrue(Omen.valid(spot.packet(0,28)));
        }
        var domain=group(DOMAIN,HEX,HARM);
        assertEquals(SpellNumbers.domainRadius(domain),RuneWake.areas(domain,INK,FEET,GAZE).getFirst().width());
        var zone=group(ZONE,VENOM,WIDEN);
        var width=RuneWake.areas(zone,INK,FEET,GAZE).getFirst().width();
        assertEquals(SpellNumbers.zoneRadius(zone),width);
        assertTrue(width>3);
    }

    @Test void splitMinesAndSplitRainUseSeparateDeliveryRules(){
        var mine=group(MINE,CHILL,SPLIT_MOD);
        var copies=RuneWake.areas(mine,INK,FEET,GAZE);
        assertTrue(copies.size()>1);
        assertEquals(CastEngine.spread(GAZE,SpellNumbers.copies(mine),2),copies.stream().map(RuneWake.Mark::origin).toList());
        for(var copy:copies)assertEquals(SpellNumbers.mineRadius(mine),copy.width());
        var rain=group(RAIN,SHOCK,SPLIT_MOD);
        assertEquals(List.of(INK.patch(GAZE,SpellNumbers.rainRadius(rain))),RuneWake.areas(rain,INK,FEET,GAZE));
    }

    @Test void tenEffectsAndDistinctMaterialsCanBeReadWithoutHue(){
        var surfaces=new HashSet<Omen>();
        for(var effect:List.of(FIRE,FROST,SHOCK,AFTERSHOCK,HARM,VENOM,SONIC_BOOM,BLACKFLAME,HEX,PUSH))
            assertTrue(surfaces.add(RuneWake.material(group(BOLT,effect))),effect.path());
        assertEquals(Omen.SQUALL,RuneWake.material(group(LANCE,WINDCUT)));
        assertEquals(Omen.BRIAR,RuneWake.material(group(WAVE,ROOTSNARE)));
        assertEquals(Omen.HOARFROST,RuneWake.material(group(MINE,CHILL)));
        assertNotEquals(RuneWake.material(group(BLITZ,HARM)),RuneWake.material(group(BARRAGE,HARM)));
    }

    @Test void theClockDoesNotRestartOrLeaveATrailOfOldTargets(){
        for(int total:List.of(12,17,22,28,32,57)){
            int next=0;
            for(int t=-1;t<=total;t++)if(RuneWake.due(t,total)){
                assertEquals(next,t);
                var p=INK.patch(FEET,4).packet(t,total);
                assertTrue(Omen.valid(p));
                assertEquals(t,Omen.windAge(p));
                next=Omen.expires(p);
                assertTrue(next>t && next<=t+4 && next<=total);
                assertTrue(new SpellCircleOption(List.of(BOLT.id()),234,.4F,0,0,total+2,0,t,SpellCircleOption.WINDUP).winding());
            }
            assertEquals(total,next);
        }
        for(int release=0;release<2;release++){
            var fixed=new LightOption(LightOption.FIELD,1,0,0,0,4,Omen.BRIAR.ordinal(),0,release,40);
            assertEquals(40,Omen.expires(fixed));
            assertEquals(0,Omen.windAge(fixed));
        }
        assertFalse(SpellCircleOption.trace(FIRE.id(),1,1,true).winding());
    }

    @Test void movingConesKeepTheirBlindSideAndRowsStayBounded(){
        var fan=INK.gust(FEET,new Vec3(0,0,-1),6,30).packet(12,28);
        for(var point:OmenScatter.sites(fan,165)){
            var p=point.position();
            assertTrue(p.z<0 && Math.abs(p.x)<=-p.z*Math.tan(Math.PI/6)+.0001);
        }
        var track=INK.path(FEET,GAZE,1.2).packet(20,28);
        assertTrue(track.stretch());
        assertTrue(Omen.valid(track));
        assertEquals(24,Omen.expires(track));
        assertFalse(INK.path(FEET,FEET,.5).packet(0,10).stretch());
    }
}
