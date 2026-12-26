package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FirstLaugh.*;
import static org.junit.jupiter.api.Assertions.*;

class FirstLaughRulesTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void underTheKeel(){
        var paint=new Vec3(2,6.5,0);
        assertTrue(watching(new Vec3(2,2.6,0),new Vec3(0,1,0),paint));
        assertTrue(watching(new Vec3(3,2.6,0),new Vec3(0,1,0),paint));
        assertFalse(watching(new Vec3(3,2.6,0),new Vec3(0,0,1),paint));
        assertFalse(watching(new Vec3(2,7.5,0),new Vec3(0,-1,0),paint));
        assertFalse(watching(new Vec3(7,2.6,0),new Vec3(-.707,.707,0),paint));
    }

    @Test void separateThePaintingAndLine(){
        var w=DawnWitness.TOB;
        var wings=greeting(w,GIFT,"");
        var ink=greeting(w,GIFT|JOKE,"");
        assertNotEquals(ink,wings);
        assertEquals(ink,greeting(w,GIFT|JOKE|WAVE,""));
        assertEquals(wings,greeting(w,GIFT|WAVE,""));
        assertEquals("hello",greeting(w,SEEN|JOKE,"hello"));
    }
}
