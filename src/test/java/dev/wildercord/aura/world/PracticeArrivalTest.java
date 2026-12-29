package dev.wildercord.aura.world;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeArrivalTest {
    private static AABB person(Vec3 at){
        return AABB.ofSize(at.add(0,.145,0),.60,1.95,.60);
    }

    @Test void aVisitorBetweenPupilsIsSeenFromEitherSideBeforeTheNextStep(){
        var origin=new Vec3(29_100_000.5,120.83,-29_100_000.5);
        int paths=0;
        for(int school=0;school<16;school++)for(int side=0;side<4;side++)for(int lesson:new int[]{1,3,5,6,8}){
            var pass=new FencingPass(school,12+(side&2),lesson|(side&1)<<4|42<<7|82<<14);
            var key=pass.beats().stream().filter(b->b.cue()==FencingPass.Cue.MISS).findFirst().orElseThrow();
            var swing=pass.sample(key.tick()-.5F);
            var frame=pass.sample((float)Math.floor(swing.intentTime()));
            float turn=side*(float)Math.PI/2;
            var a=origin.add(new Vec3(frame.x(true),0,frame.z(true)).scale(1/16.).yRot(turn));
            var b=origin.add(new Vec3(-frame.x(false),0,-frame.z(false)).scale(1/16.).yRot(turn));
            var centre=a.lerp(b,.5);
            var visitor=person(centre);
            assertFalse(visitor.intersects(person(a)) || visitor.intersects(person(b)));
            assertTrue(PracticeLane.across(a,b,visitor));
            assertTrue(PracticeLane.across(b,a,visitor));
            var sideStep=b.subtract(a).normalize().cross(new Vec3(0,1,0)).scale(1.05);
            var onlooker=person(centre.add(sideStep));
            assertFalse(PracticeLane.across(a,b,onlooker));
            assertFalse(PracticeLane.across(b,a,onlooker));
            paths++;
        }
        assertEquals(320,paths);
    }
}
