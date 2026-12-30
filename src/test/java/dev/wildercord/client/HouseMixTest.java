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
    @Test void audibleNeighboursLeaveSpaceInTheRainThenGiveItBack() {
        var bed=new HouseMix.Rain();
        assertEquals(0,HouseMix.Rain.weight(0,0));
        assertEquals(0,HouseMix.Rain.weight(49,1));
        assertTrue(HouseMix.Rain.weight(36,1)<HouseMix.Rain.weight(16,1));
        assertTrue(HouseMix.Rain.weight(9,.16F)<HouseMix.Rain.weight(9,.8F));
        bed.tick(1);
        assertEquals(.87F,bed.apply("weather.rain",1),1e-6);
        for(int i=0;i<90;i++)bed.tick(1);
        assertEquals(.53F,bed.apply("weather.rain",1),1e-6);
        assertEquals(.053F,bed.apply("weather.rain.above",.1F),1e-6);
        assertEquals(.74F,bed.apply("entity.lightning_bolt.thunder",.74F));
        for(int i=0;i<10;i++)bed.tick(0);
        assertEquals(.53F,bed.apply("weather.rain",1),1e-6);
        for(int i=0;i<15;i++)bed.tick(0);
        assertEquals(1,bed.apply("weather.rain",1));
        bed.tick(1);
        bed.clear();
        assertEquals(1,bed.apply("weather.rain",1));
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
