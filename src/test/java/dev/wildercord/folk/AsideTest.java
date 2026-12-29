package dev.wildercord.folk;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AsideTest {
    private final UUID a=new UUID(3,4),b=new UUID(5,6);
    private final Aside offer=new Aside(22,a,130,"Keva","Care to walk?",true);
    @Test void boundsClockAndEntity(){
        assertTrue(offer.live(138,22,a,15));
        assertFalse(offer.live(130,21,a,8));
        assertFalse(offer.live(130,22,b,1));
        assertFalse(offer.live(102,22,a,1));
        assertFalse(offer.live(130+offer.ticks(),22,a,1));
        assertFalse(offer.live(132,22,a,257));
        assertFalse(offer.live(132,22,a,Double.NaN));
        assertEquals(156,new Aside(23,b,130,"Des","a".repeat(234),true).ticks());
        assertFalse(new Aside(23,b,130,"Des","Watch the step.",false).live(130,23,b,122));
    }
    @Test void incomingAndOverheard(){
        var overheard=new Aside(23,b,132,"Des","You're early.",false);
        var answer=new Aside(23,b,132,"Des","This way.",true);
        var old=new Aside(22,a,118,"Keva","What was that?",true);
        assertFalse(offer.replace(offer,134));
        assertFalse(old.replace(answer,140));
        assertFalse(overheard.replace(offer,136));
        assertTrue(answer.replace(offer,136));
        assertTrue(answer.replace(overheard,136));
    }
}
