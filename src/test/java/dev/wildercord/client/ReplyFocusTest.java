package dev.wildercord.client;

import static dev.wildercord.client.ReplyFocus.Mode.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

final class ReplyFocusTest {
    @Test void renderedCursorCanReclaimAReplyWithoutAMouseCallback(){
        var focus=new ReplyFocus();
        assertEquals(POINTER,focus.at(0,0));
        focus.claim(KEYS,201.5,120.4);
        assertEquals(KEYS,focus.at(201,120));
        assertEquals(POINTER,focus.at(119,209));
        assertEquals(POINTER,focus.at(201,120));
    }
    @Test void stationaryHoverCannotHideAPageOrStealKeyboardNavigation(){
        var focus=new ReplyFocus();
        focus.claim(READING,119.9,209.3);
        for(int tick=0;tick<100;tick++)assertEquals(READING,focus.at(119,209));
        focus.claim(KEYS,119.5,209.4);
        assertEquals(KEYS,focus.at(119,209));
        assertEquals(POINTER,focus.at(119,210));
        focus.claim(READING,119.5,210);
        assertEquals(POINTER,focus.at(120,210));
        focus.claim(KEYS,120,210);
        focus.reset();
        assertEquals(POINTER,focus.at(120,210));
    }
}
