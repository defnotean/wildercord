package dev.wildercord.client.wildlife;

import dev.wildercord.wildlife.EmberSign;
import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CinderGestureTest {
    @BeforeAll static void init() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private record Pose(float roll, float ear, float nose, float pitch, float brush) {}
    private Pose read(ModelPart root, CinderfoxModel model, EmberSign s) {
        var state = new WildlifeRenderState();
        state.sit = s.rest();
        state.bow = s.bow();
        state.bank = s.bank();
        state.alert = s.flick();
        state.watch = s.watch();
        model.setupAnim(state);
        var head = root.getChild("head");
        return new Pose(head.zRot, head.getChild("left_ear").xRot, head.z, head.xRot,
                root.getChild("tail").getChild("brush").yRot);
    }
    @Test void eachEarCanTiltUnderTheBrushAndTheNoseCanReach() {
        var root = CinderfoxModel.createLayer().bakeRoot();
        var model = new CinderfoxModel(root);
        for (float sit : new float[]{0, 1}) {
            var neutral = new EmberSign(0, 0, 0, 0, sit);
            var start = read(root, model, neutral);
            var left = read(root, model, new EmberSign(1, 0, 1, 1, sit));
            var right = read(root, model, new EmberSign(1, 0, -1, -1, sit));
            assertTrue(left.roll > 0 && right.roll < 0);
            assertTrue(left.ear < right.ear - .24);
            assertTrue(left.pitch > start.pitch + .22);
            assertTrue(left.brush > right.brush + .4);
            assertTrue(read(root, model, new EmberSign(0, 1, 0, 0, sit)).nose < start.nose - .49);
            assertEquals(start, read(root, model, neutral));
        }
    }
}
