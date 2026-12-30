package dev.wildercord.client.wildlife;

import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReefPostureTest {
    @BeforeAll static void init() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private record Pose(float left, float right, float roll, float beak, float tip) {}
    private Pose read(ModelPart body) {
        return new Pose(body.getChild("front_left_flipper").yRot, body.getChild("front_right_flipper").yRot,
                body.zRot, body.getChild("neck").z, body.getChild("front_left_flipper").zRot);
    }

    @Test void eachShoulderOffersItsOwnSideAndTheNeckDrawsBack() {
        var root = ReefbackTurtleModel.createLayer().bakeRoot();
        var model = new ReefbackTurtleModel(root);
        var body = root.getChild("body");
        var s = new WildlifeRenderState();
        s.swim = 1;
        s.flapPhase = 1.45F;
        model.setupAnim(s);
        var rest = read(body);
        s.alert = 1; s.watch = 1;
        model.setupAnim(s);
        assertTrue(read(body).beak() < rest.beak() - 1);
        s.alert = s.watch = 0;
        s.bank = 1;
        model.setupAnim(s);
        var left = read(body);
        s.bank = -1;
        model.setupAnim(s);
        var right = read(body);
        assertTrue(left.roll() > 0 && right.roll() < 0);
        assertTrue(left.left() < -.6 && right.right() > .6);
        assertEquals(left.left(), -right.right(), .001);
        assertTrue(Math.abs(rest.tip()) > Math.abs(left.tip()));
        assertEquals(rest.beak(), left.beak(), .001);
        s.bank = 0;
        model.setupAnim(s);
        assertEquals(rest, read(body));
    }

    @Test void movingFasterAtOldAgePreservesFlipperPhase() {
        var root = ReefbackTurtleModel.createLayer().bakeRoot();
        var model = new ReefbackTurtleModel(root);
        var s = new WildlifeRenderState();
        s.ageInTicks = 950721;
        s.swim = 1;
        s.flapPhase = 2;
        model.setupAnim(s);
        var before = read(root.getChild("body"));
        s.walkAnimationSpeed = 1;
        model.setupAnim(s);
        assertEquals(before.tip(), read(root.getChild("body")).tip(), .00001);
    }
}
