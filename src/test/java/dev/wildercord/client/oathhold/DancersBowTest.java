package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.DancersBow;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DancersBowTest {
    @Test void fingersAreWhereTheDogSeesThemAcrossDifferentHeightsAndBearings(){
        for(int mark:new int[]{4,5,13,21,29,37,45,53,61})for(float size:new float[]{.91F,1,1.13F})
            for(float yaw=-180;yaw<180;yaw+=15)for(int t=24;t<=84;t+=4){
                var pose=MasquePose.at(DancersBow.REMI,t,yaw,size,mark,0,null,0,0,1);
                var hand=pose.palm(-1).mul(size/16F).rotateY((float)Math.toRadians(180-yaw));
                var actual=new Vec3(hand.x,hand.y,hand.z);
                var target=DancersBow.hand(Vec3.ZERO,yaw,size,mark);
                assertTrue(actual.distanceTo(target)<.0001,()->actual+" vs "+target);
                var tips=new Vector3f(-.614F,0,-1.034F).rotateX((float)DancersBow.WRIST_TIP)
                    .rotateY((float)DancersBow.WRIST_TURN).add(pose.palm(-1)).mul(size/16F)
                    .rotateY((float)Math.toRadians(180-yaw));
                var expected=DancersBow.fingers(Vec3.ZERO,yaw,size,mark);
                assertTrue(expected.distanceToSqr(new Vec3(tips.x,tips.y,tips.z))<1.e-8);
            }
    }
    @Test void bothWristsStayInReachThroughTheWholeBow(){
        for(int mark:new int[]{4,5,13,21,29,37,45,53,61}){
            Vector3f last=null;
            for(int beat=-10;beat<=450;beat++){
                double t=beat*.25;
                var pose=MasquePose.at(DancersBow.REMI,t,0,1,mark,0,null,0,0,1);
                var spine=pose.joints().get("body");
                for(int s:new int[]{1,-1}){
                    var socket=spine.transform(new Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+pose.lift(),0);
                    double k=s<0?DancersBow.reach(mark,t):0;
                    var wrist=pose.palm(s).add(.782F*s,(float)(.526*k),(float)(.281+.525*k));
                    double len=wrist.distance(socket);
                    assertTrue(len<=8.761 && len>=1.449,"mark "+mark+" arm "+s+" at "+t+" length "+len);
                    if(s<0){
                        if(last!=null)assertTrue(wrist.distance(last)<.45,"snap on "+mark+" at "+t+" span "+wrist.distance(last));
                        last=wrist;
                    }
                }
            }
        }
    }
}
