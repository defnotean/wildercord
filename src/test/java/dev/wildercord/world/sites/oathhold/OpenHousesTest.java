package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpenHousesTest {
    @Test void allNineKindsStayInTheirOriginalPremises(){
        var plots=new HashSet<String>();
        int[] count=new int[9];
        int seen=0;
        for(var f:OpenHouses.ALL){
            assertEquals(seen++,f.id());
            int gx=Math.floorDiv(f.cx(),32)*32,gz=Math.floorDiv(f.cz(),32)*32;
            int seat=(f.cx()-gx==8?0:1)+(f.cz()-gz==8?0:2);
            assertFalse(OathholdOrigin.overlapsInnerLandmark(gx+3,gz+3,gx+29,gz+29));
            assertFalse(gx==32 && gz==64);
            int h=OathholdOrigin.hash(gx,11,gz);
            assertTrue(h>=20);
            assertEquals(seat==0?h%5:(h%9+seat*2)%9,f.trade().ordinal());
            assertEquals(seat<2,f.north());
            assertEquals(f,OpenHouses.house(f.id(),gx,gz,h,seat));
            assertTrue(f.colour()>=0 && f.colour()<3);
            count[f.job()]++;
            for(int u=-5;u<=5;u++)for(int v=-1;v<=2;v++){
                assertTrue(plots.add(f.x(u)+","+f.z(v)));
                assertEquals(f.x(u)+.5,f.east(u));
                assertEquals(f.z(v)+.5,f.south(v));
            }
        }
        assertEquals(88,seen);
        assertArrayEquals(new int[]{11,15,11,11,8,10,7,9,6},count);
        assertEquals(88*11*4,plots.size());
    }
}
