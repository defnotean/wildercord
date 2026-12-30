package dev.wildercord.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReplyKeysTest {
    private static KeyEvent press(int id){return new KeyEvent(id,0,0);}

    @Test void holdingThroughTheNextOfferCannotConfirmAnotherReply(){
        var keys=new ReplyKeys();
        for(int code=InputConstants.KEY_1;code<=InputConstants.KEY_6;code++)
            assertFalse(keys.repeat(press(code),true));
        for(int code=InputConstants.KEY_1;code<=InputConstants.KEY_6;code++){
            for(int n=0;n<30;n++)assertTrue(keys.repeat(press(code),true));
            assertTrue(keys.repeat(press(code),false));
            keys.release(code);
            assertFalse(keys.repeat(press(code),true));
        }
        keys.clear();
        assertFalse(keys.repeat(press(InputConstants.KEY_1),true));
    }
    @Test void focusReadingAndPageMovementRemainRepeatable(){
        var keys=new ReplyKeys();
        for(int code:new int[]{InputConstants.KEY_TAB,InputConstants.KEY_RIGHT,InputConstants.KEY_UP,
                InputConstants.KEY_PAGEDOWN,InputConstants.KEY_PAGEUP,InputConstants.KEY_SPACE})
            for(int i=0;i<5;i++)assertFalse(keys.repeat(press(code),true));
        assertTrue(keys.repeat(press(InputConstants.KEY_SPACE),false));
        keys.release(InputConstants.KEY_SPACE);
        for(int code:new int[]{InputConstants.KEY_SPACE,InputConstants.KEY_RETURN,InputConstants.KEY_L}){
            assertFalse(keys.repeat(press(code),false));
            assertTrue(keys.repeat(press(code),false));
            keys.release(code);
            assertFalse(keys.repeat(press(code),true));
        }
    }
    @Test void symbolsSpeakTheirPurposeAndAnswersKeepTheFullOriginalText(){
        var hint=Component.translatableWithFallback("talk.wildercord.close_hint","Close conversation (Esc)");
        assertSame(hint,ReplyKeys.spoken(-1,Component.literal("×"),hint));
        var line=Component.literal("Would you like to try again tomorrow?");
        assertEquals("6. "+line.getString(),ReplyKeys.spoken(5,line,null).getString());
        assertEquals("3. Size. Larger letters.",ReplyKeys.spoken(2,Component.literal("Size"),
            Component.literal("Larger letters.")).getString());
        assertSame(line,ReplyKeys.spoken(-1,line,null));
    }
}
