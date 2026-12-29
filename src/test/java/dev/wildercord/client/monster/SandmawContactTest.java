package dev.wildercord.client.monster;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.monster.SandmawRules.*;
import static org.junit.jupiter.api.Assertions.*;

class SandmawContactTest {
    private static final float PIXEL=.91F/16;

    @Test void theFanPivotsAtOnePointDuringAllThreeGouts() {
        for(float base:new float[]{-179,-58,0,19,178,368})for(float pitch:new float[]{-85,-13,0,36,89}) {
            var lock=new Vector3f(base,base,pitch);
            var fixed=new Vector3f(0,0,1.12F).rotateY((float)-Math.toRadians(base));
            for(boolean roused:new boolean[]{false,true}) {
                float duration=(roused?2*SPIT_GOUT:0)+8;
                for(float at=0;at<=duration;at+=.25F) {
                    var result=SandmawWyrmRenderer.grit(lock,roused,at);
                    var action=result.action();
                    assertEquals("grit",action.clip());
                    assertEquals(1,action.weight());
                    assertEquals(pitch,action.seconds()*360-90,.0001);
                    var shift=action.shift();
                    assertEquals("foot",shift.joint());
                    var point=new Vector3f(shift.x(),shift.y(),shift.z()).mul(PIXEL).add(0,0,-1.12F)
                        .rotateY((float)Math.toRadians(180-result.yaw()));
                    assertEquals(0,point.distance(fixed),.00019);
                    if(at%SPIT_GOUT<=8) {
                        double off=roused?((int)(at/SPIT_GOUT)-1)*SPIT_FAN:0;
                        assertEquals(base-off,result.yaw(),.0001);
                    }
                }
                var end=SandmawWyrmRenderer.grit(lock,roused,duration+12).action();
                assertEquals(0,end.weight());
                assertEquals(0,Math.abs(end.shift().x()));
                assertEquals(0,Math.abs(end.shift().z()));
            }
        }
    }

    @Test void aGulpFinishesInsideTheMarkBeforeTheNextState() {
        for(int tell:new int[]{GULP_TELL,ROUSED_GULP_TELL}) {
            int land=tell+GULP_PLUNGE;
            assertTrue(SandmawWyrmRenderer.gulp(land-2,tell).seconds()<1);
            for(float t=land-1;t<=land;t+=.125F) {
                var action=SandmawWyrmRenderer.gulp(t,tell);
                assertEquals("plunge",action.clip());
                assertEquals(1,action.weight());
                assertTrue(action.seconds()>=1 && action.seconds()<1.1F);
            }
        }
    }
}
