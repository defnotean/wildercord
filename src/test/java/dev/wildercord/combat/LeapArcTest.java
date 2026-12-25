package dev.wildercord.combat;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LeapArcTest {
    @Test void clipsTheWholeShellEvenBetweenTicks(){
        var body=new AABB(-1.12,0,-1.12,1.12,3.63,1.12);
        var start=new Vec3(0,0,0);
        var end=new Vec3(0,0,7);
        var flight=new LeapArc(start,end,2,8);
        assertEquals(start,flight.at(0));
        assertEquals(end,flight.at(8));
        assertEquals(2,flight.at(4).y,1e-5);
        var post=new AABB(1,0,3.7,2,6,3.75);
        assertFalse(LeapArc.free(body,start,end,b->!post.intersects(b)));
        assertTrue(LeapArc.free(body,start,end,b->!post.move(.17,0,0).intersects(b)));
        var roof=new AABB(-4,5.45,1,4,6,6);
        assertFalse(LeapArc.free(body,flight.at(3),flight.at(4),b->!roof.intersects(b)));
        assertTrue(LeapArc.free(body,start,end,b->!roof.intersects(b)));
    }

    @Test void backsOffIfTheGateClosesInsideItsNose() {
        var body=new AABB(-1.12,0,-1.12,1.12,3.63,1.12);
        var flight=new LeapArc(Vec3.ZERO,new Vec3(0,0,6.5),2,8);
        var wall=new AABB(-4,0,3.5,4,7,4.5);
        var penultimate=flight.at(2);
        var now=flight.at(3);
        assertTrue(body.move(now).intersects(wall));
        var back=LeapArc.retreat(body,now,penultimate,b->!b.intersects(wall));
        assertTrue(back.z>penultimate.z && back.z<now.z);
        assertFalse(body.move(back).intersects(wall));
        assertEquals(now,LeapArc.retreat(body,now,penultimate,b->true));
        assertEquals(now,LeapArc.retreat(body,now,penultimate,b->false));
    }

    @Test void rejectsInvalidPaths() {
        assertThrows(IllegalArgumentException.class,()->new LeapArc(Vec3.ZERO,Vec3.ZERO,1,0));
        assertThrows(IllegalArgumentException.class,()->new LeapArc(Vec3.ZERO,new Vec3(0,0,91),0,10));
        assertThrows(IllegalArgumentException.class,()->new LeapArc(Vec3.ZERO,Vec3.ZERO,Double.NaN,20));
    }
}
