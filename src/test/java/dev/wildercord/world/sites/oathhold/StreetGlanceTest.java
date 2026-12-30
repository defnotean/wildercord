package dev.wildercord.world.sites.oathhold;

import net.minecraft.util.Mth;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class StreetGlanceTest {
    @Test void theClockCannotCorruptTheSeatOrVisitor(){
        for(int id:new int[]{1,-1,173,2_000_000,Integer.MIN_VALUE})
            for(float yaw:new float[]{0,-91.37F,89.94F,1857F,-365.2F})
                for(boolean seat:new boolean[]{false,true}){
                    long now=(1L<<35)-3;
                    long cue=StreetGlance.start(id,now,yaw,seat);
                    assertEquals(id,StreetGlance.visitor(cue));
                    assertEquals(seat,StreetGlance.seated(cue));
                    assertEquals(0,Mth.wrapDegrees(StreetGlance.bearing(cue)-yaw),.045);
                    assertEquals(28,StreetGlance.elapsed(cue,now+28));
                    assertEquals(0,StreetGlance.elapsed(cue,now-3));
                }
        assertFalse(StreetGlance.seated(0));
    }
}
