package dev.wildercord.client;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import static dev.wildercord.client.HouseMix.Channel.*;
import static org.junit.jupiter.api.Assertions.*;

class HouseMixTest {
    @Test void preferenceRoundTripPreservesDirectSpeech() {
        var mix=new HouseMix.Levels();
        mix.soft=true;
        mix.set(CHATTER,0);
        mix.set(SPEECH,80);
        var saved=HouseMix.Levels.read(mix.write());
        assertEquals(.8F,saved.gain(SPEECH),1e-5);
        assertEquals(0,saved.gain(CHATTER));
        assertTrue(saved.gain(COMBAT)<saved.gain(SPEECH));
        assertTrue(saved.gain(MAGIC)>0);
        assertEquals(100,saved.get(MAGIC));
    }
    @Test void badSettingsDoNotPoisonLaterChannels() {
        Properties p=new Properties();
        p.setProperty("street","off");
        p.setProperty("speech","500");
        p.setProperty("items","-1");
        p.setProperty("music","20");
        var levels=HouseMix.Levels.read(p);
        assertEquals(100,levels.get(STREET));
        assertEquals(100,levels.get(SPEECH));
        assertEquals(0,levels.get(ITEMS));
        assertEquals(20,levels.get(MUSIC));
    }
    @Test void combatDoesNotChangeTheOtherControls() {
        assertEquals(COMBAT,HouseMix.channel("yard_cut","yard"));
        assertEquals(MAGIC,HouseMix.channel("matter_ash","matter"));
        assertEquals(ITEMS,HouseMix.channel("house_coin","house"));
        assertEquals(STREET,HouseMix.channel("house_oar","house"));
        assertEquals(MUSIC,HouseMix.channel("barque","music"));
        assertEquals(CREATURES,HouseMix.channel("wisp_ambient",""));
    }
}
