package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GuildHand;
import java.util.HashSet;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuildToolsTest {
    @Test void toolsAndWristsShareAReachablePointEvenDuringTheTurn(){
        var trades=new HashSet<>();
        int[] seen=new int[6];
        for(var f:GuildHand.ALL){
            if(f.duty()==0)trades.add(f.square().trade());
            double far=0;
            for(double t=0;t<f.period();t+=5.634){
                var a=f.step(t);
                var p=LampHands.at(f,t,a.yaw(),1,true,t*.149,a.work()>.1?0:.76);
                var pose=p.joints();
                for(int s:new int[]{-1,1}){
                    var hand=p.hand(s);
                    var anchor=pose.get("body").transform(new Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    double distance=hand.distance(anchor);
                    if(!(distance>1.44 && distance<8.75))fail(f+" at "+t+" reach "+distance);
                    far=Math.max(far,distance);
                }
                // The old work clock alone used to make a silent actor talk.
                if(f.speaking(t))assertEquals(0,pose.get("mouth").x,1e-6);
            }
            assertTrue(far>=5);
            seen[f.duty()]++;
        }
        assertArrayEquals(new int[]{157,157,157,157,157,157},seen);
        assertEquals(32,trades.size());
    }
}
