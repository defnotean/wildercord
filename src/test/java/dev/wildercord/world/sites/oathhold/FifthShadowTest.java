package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.FifthShadow.*;

class FifthShadowTest {
    static Frame foot(double x,boolean duck){return new Frame(x,0,0,true,duck);}
    @Test void theActorHasToWaitForTheCurtain(){
        Take bow=null;
        for(int i=1;i<=10;i++){
            bow=act(BOW,bow,i,foot(.1,true));
            assertEquals(BOW,bow.next());
        }
        assertEquals(MOON,act(BOW,bow,11,foot(.111,true)).next());
        assertEquals(0,act(BOW,bow,11,foot(.111,false)).bow());
        assertEquals(1,act(BOW,bow,12,foot(.111,true)).bow());
        assertNull(act(BOW,bow,11,foot(1,true)));
        assertNull(act(BOW,bow,11,new Frame(0,-1,0,true,true)));
        assertNull(act(BOW,bow,11,new Frame(0,0,-.26,false,true)));
        assertNull(act(MOON,bow,11,new Frame(0,0,.312,false,false)));
        for(var part:new FifthShadow[]{STREET,HAT,DANCE,HAT_HOME,DANCE_HOME})
            assertNull(act(part,null,4,foot(0,true)));
    }
    @Test void aJumpNeedsItsTakeoffAndLanding(){
        for(var part:new FifthShadow[]{BOW,MOON,FINALE}){
            var old=act(part,null,0,foot(.2,false));
            assertNull(act(part,null,1,new Frame(.2,0,.42,false,false)));
            var twitch=act(part,old,1,new Frame(.2,0,.315,false,false));
            assertEquals(part,act(part,twitch,2,foot(.21,false)).next());
            int t=1;
            for(double y:new double[]{.42,.753,1.002,1.167,1.249,1.252,1.176,1.024,.796,.495,.126}){
                old=act(part,old,t++,new Frame(.198,.1,y,false,false));
                assertEquals(part,old.next());
            }
            assertEquals(part==BOW?BOW:part==MOON?CROSS:DANCE,act(part,old,t,foot(.202,false)).next());
            assertEquals(part,act(part,old,t+4,foot(.205,false)).next());
        }
    }
    @Test void walkThePlankFromTheLeftAndKeepYourFeet(){
        assertNull(act(CROSS,null,0,foot(0,false)));
        var old=act(CROSS,null,0,foot(-3,false));
        assertNull(act(CROSS,old,1,foot(3,false)));
        assertNull(act(CROSS,old,1,new Frame(-2.9,0,.42,false,false)));
        for(int i=1;i<=26;i++){
            old=act(CROSS,old,i,foot(-3+i*.2,false));
            assertEquals(CROSS,old.next());
        }
        assertEquals(FINALE,act(CROSS,old,27,foot(2.4,false)).next());
        assertNull(act(CROSS,old,28,foot(2.4,false)));
    }
    @Test void bothLastVersesEarnTheSameSingleGift(){
        for(var song:new FifthShadow[]{HAT,DANCE}){
            int xp=0;
            var part=STREET;
            for(var v:new FifthShadow[]{BOW,MOON,CROSS,FINALE,song,song.claim()}){
                assertEquals(v,read(v.ordinal()));
                assertEquals(0,v.award(v));
                xp+=v.award(part);
                part=v;
            }
            assertEquals(350,xp);
            assertTrue(part.earned());
            assertEquals(part,part.claim());
            assertEquals(song.dance(),part.dance());
            assertNotEquals(WillowVoices.line(WillowFolk.get(1),song),WillowVoices.line(WillowFolk.get(2),song));
            assertTrue(WillowVoices.line(WillowFolk.get(4),song).contains("Noll"));
            for(var f:WillowFolk.ALL)for(var scene:values()){
                String words=WillowVoices.line(f,scene);
                assertTrue(words.length()<=165,words);
            }
        }
        assertEquals(STREET,read(-1));
        assertEquals(STREET,read(values().length));
    }
}
