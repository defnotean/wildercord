package dev.wildercord;

import dev.wildercord.combat.ClipChange;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Mojito still uses the jointed Java model. The others share an authored
 * skeleton player and a separate motion history per actor. */
class BossBlendTest {
    private static final Path DIR=Path.of("src/client/java/dev/wildercord/client");

    @Test void mojitoRestartsFromTheLastPose() throws Exception {
        String source=Files.readString(DIR.resolve("auraworld/MojitoModel.java"));
        assertTrue(source.contains("blender=new PoseBlend(posed);"));
        assertTrue(source.contains("if(s.blend<1){"));
        assertFalse(source.contains("new PartPose["));
        assertTrue(source.contains("blender.store();") && source.contains("blender.mix(k);"));
        String actor=Files.readString(DIR.resolve("auraworld/MojitoRenderer.java"));
        assertTrue(actor.contains("s.elapsed<") && actor.contains("shownElapsed-1"));
    }

    @Test void allRenderLayersReceiveTheSameHandoff() throws Exception {
        for(String boss:List.of("AshenStag","BellWarden","FrostWyrmling","HollowMatron","LanternBearer","Gravekeeper")){
            String source=Files.readString(DIR.resolve("auraworld/"+boss+"Renderer.java"));
            assertTrue(source.contains("extends EncounterRenderer<"),boss);
        }
        String base=Files.readString(DIR.resolve("render/EncounterRenderer.java"));
        assertTrue(base.contains("transitions.computeIfAbsent(e,"));
        String beast=Files.readString(DIR.resolve("render/BeastRig.java"));
        assertEquals(3,beast.lines().filter(l->l.contains("mesh.poseAndSubmit(base,time,clip,t,w,from,")).count());
        String rig=Files.readString(DIR.resolve("trials/BedrockGeoRig.java"));
        assertTrue(rig.contains("slerp(outgoing") && rig.contains("Mth.lerp(from.amount"));
        assertTrue(rig.contains("if(outgoing==null)") && rig.contains("lastFrom==from"));
    }

    @Test void consecutiveSlashesEaseOutOfTheirOwnLastFrame(){
        var history=new ClipChange();
        assertNull(history.advance(12,true,"cut",1.6F,.93F));
        var start=history.advance(12.25F,false,"cut",.04F,.2F);
        assertEquals(0,start.amount());
        assertEquals(new ClipChange.Frame(12,true,"cut",1.6F,.93F),start.previous());
        var mid=history.advance(13.5F,false,"cut",.32F,.7F);
        assertEquals(start.previous(),mid.previous());
        assertEquals(.5F,mid.amount(),1e-6);
        assertNull(history.advance(14.75F,false,"cut",.73F,1));
        assertNull(history.advance(15,false,"cut",.72F,1),"small packet correction");
        assertEquals("cut",history.advance(16,false,"thrust",0,0).previous().clip());
        assertNull(history.advance(16.2F,false,"thrust",1F,1),"never delay contact");
        assertEquals("thrust",history.advance(17,false,null,0,0).previous().clip());
    }

    @Test void gapsTimeTravelAndSeparateActorsDoNotLeakEarlierPoses(){
        var first=new ClipChange();
        var second=new ClipChange();
        assertNull(first.advance(0,false,"wind",1,1));
        assertNull(second.advance(1,true,"cut",.1F,1));
        assertNull(first.advance(6,true,"cut",.16F,1));
        assertNull(first.advance(3,false,"wind",.04F,1));
        assertNull(first.advance(4,false,"thrust",1,1));
        assertEquals("cut",second.advance(1.4F,false,"wind",.12F,1).previous().clip());
    }
}
