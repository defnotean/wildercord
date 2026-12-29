package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.folk.KeeperGreeting;
import dev.wildercord.wildlife.DormousePosture;
import net.minecraft.SharedConstants;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.Bootstrap;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class DormousePostureTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final long START=(1L<<37)+975;
    private static long stamp(int style){return ((START+1)<<2)|style;}
    private static float lift(int style,int tick){return DormousePosture.attention(stamp(style),START+tick,0);}

    @Test void headDoesNotDropBetweenTwoScentSamples(){
        assertEquals(1,KeeperGreeting.pulse(stamp(3),START+10,0),1e-5);
        assertEquals(0,KeeperGreeting.pulse(stamp(3),START+20,0),1e-5);
        assertEquals(.76,KeeperGreeting.pulse(stamp(3),START+29,0),1e-5);
        for(int tick=8;tick<=30;tick++)assertEquals(1,lift(3,tick),1e-6);
        assertTrue(lift(1,10)<lift(2,10) && lift(2,10)<lift(3,10));
        assertTrue(lift(1,12)>.65);
        assertEquals(0,lift(1,23));
        assertEquals(1,lift(2,19));
    }
    @Test void staleStampsCannotWakeTheMouseAndThereIsNoSingleFrameSnap(){
        assertEquals(0,DormousePosture.attention(0,1,.5F));
        assertEquals(0,lift(0,10));
        for(int style=1;style<=3;style++){
            assertEquals(0,lift(style,-1));
            assertEquals(0,lift(style,0));
            assertEquals(0,lift(style,38));
            assertEquals(0,lift(style,9704));
            float last=0;
            for(int frame=0;frame<160;frame++){
                float next=DormousePosture.attention(stamp(style),START+frame/4,(frame%4)/4F);
                assertTrue(next>=0 && next<=1);
                assertEquals(last,next,.05F);
                last=next;
            }
        }
    }
    private static Vector3f point(ModelPart body,ModelPart part,float x,float y,float z){
        var pose=new PoseStack();
        body.translateAndRotate(pose);
        part.translateAndRotate(pose);
        return pose.last().pose().transformPosition(new Vector3f(x/16,y/16,z/16)).mul(16);
    }

    @Test void eyesAndMuzzleRiseToTheKeeperThenResetOnAnUnrelatedMouse(){
        var root=MossveilDormouseModel.createLayer().bakeRoot();
        var model=new MossveilDormouseModel(root);
        var body=root.getChild("belly");
        var head=body.getChild("head");
        var s=new MossveilDormouseState();
        s.curl=1;s.yRot=19;s.xRot=-25;
        model.setupAnim(s);
        float sleep=point(body,head,0,0,-6).y;
        assertTrue(head.getChild("eye_0").yScale<.4);
        s.attention=1;
        model.setupAnim(s);
        assertEquals(Math.toRadians(-25),body.xRot+head.xRot,.001);
        assertEquals(Math.toRadians(19),head.yRot,.001);
        var raised=point(body,head,0,0,-6);
        assertTrue(sleep-raised.y>5);
        assertTrue(raised.x< -1);
        for(int i=0;i<2;i++){
            var eye=head.getChild("eye_"+i);
            assertEquals(1,eye.yScale);
            assertTrue(eye.z-.5F < -4 && Math.abs(eye.x)+.5F>3);
        }
        s.xRot=-88;s.yRot=-164;
        model.setupAnim(s);
        assertEquals(-.76,body.xRot+head.xRot,.001);
        assertEquals(-.94,head.yRot,.001);
        model.setupAnim(new MossveilDormouseState());
        assertEquals(0,head.xRot);
        assertEquals(0,head.yRot);
        assertEquals(1,body.getChild("paw_0").y);
        assertEquals(1,head.getChild("eye_1").yScale);
    }

    @Test void allFourSolesMeetTheFloorWhileTheSeatedAnimalShiftsItsWeight(){
        var root=MossveilDormouseModel.createLayer().bakeRoot();
        var model=new MossveilDormouseModel(root);
        var body=root.getChild("belly");
        var s=new MossveilDormouseState();s.curl=1;
        for(int tick=0;tick<=38;tick++){
            s.ageInTicks=tick*2;s.attention=lift(3,tick);
            model.setupAnim(s);
            for(int i=0;i<4;i++){
                var paw=body.getChild("paw_"+i);
                float sole=0;
                for(int x:new int[]{-1,1})for(float z:new float[]{-2.4F,1.5F})
                    sole=Math.max(sole,point(body,paw,x,2,z).y);
                assertEquals(24,sole,.002,"tick "+tick+" paw "+i);
            }
        }
    }
}
