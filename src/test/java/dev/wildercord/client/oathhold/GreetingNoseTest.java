package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.client.pet.CinnamonModel;
import dev.wildercord.client.pet.CinnamonRenderState;
import dev.wildercord.pet.GreetingNose.Dog;
import dev.wildercord.pet.RuskGreeting;
import net.minecraft.SharedConstants;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.BabyWolfModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GreetingNoseTest {
    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    // Locate the centre of the front of the most forward head box in
    // its own space. Use the baked animation to carry it into the street.
    private static Vec3 read(ModelPart root,float yaw,float scale){
        var pose=new PoseStack();
        pose.scale(scale,scale,scale);
        pose.rotateDegrees(Axis.YP,180-yaw);
        pose.scale(-1,-1,1);
        pose.translate(0,-1.501,0);
        var at=new Vector3f();
        float[] depth={0};
        root.visit(pose,(matrix,path,i,cube)->{
            if(!path.startsWith("/head") || cube.minZ>=depth[0])return;
            depth[0]=cube.minZ;
            at.set((cube.minX+cube.maxX)/32,(cube.minY+cube.maxY)/32,cube.minZ/16).mulPosition(matrix.pose());
        });
        assertTrue(depth[0]<0);
        return new Vec3(at.x,at.y,at.z);
    }
    @Test void aWolfTiltsAboutItsOwnNeckAtEitherAge(){
        for(boolean young:new boolean[]{true,false}){
            var root=young?BabyWolfModel.createBodyLayer().bakeRoot():
                AdultWolfModel.createBodyLayer(CubeDeformation.NONE).getRoot().bake(64,32);
            var model=young?new BabyWolfModel(root):new AdultWolfModel(root);
            var shape=young?Dog.PUP:Dog.WOLF;
            var state=new WolfRenderState();
            for(float body:new float[]{-176,-55,0,139})for(float yaw:new float[]{-53,-20,0,27,61})
            for(float pitch:new float[]{-37,0,24})for(float tilt:new float[]{0,.16F,.32F}){
                state.yRot=yaw;
                state.xRot=pitch;
                state.headRollAngle=tilt;
                model.setupAnim(state);
                var actual=read(root,body,1);
                var goal=shape.tip(body,body+yaw,pitch,tilt,1);
                assertTrue(actual.distanceTo(goal)<.001,()->shape+" "+actual+" expected "+goal);
            }
        }
    }
    @Test void eyesAndNoseMeetDifferentHeights(){
        for(float pitch:new float[]{-25,-8,0,16,31}){
            double height=RuskGreeting.nose(0,0,pitch).y;
            assertEquals(pitch,Math.toDegrees(RuskGreeting.pitchForHeight(height)),.001);
        }
        for(var shape:Dog.values())for(float roll:new float[]{0,.16F,.29F}){
            for(float pitch:new float[]{-26,-6,16,31}){
                var point=shape.tip(0,0,pitch,roll,1);
                assertEquals(pitch,Math.toDegrees(shape.reachPitch(point.y,roll,1)),.001);
            }
            assertTrue(Math.abs(shape.reachPitch(8,roll,1))<.7);
            assertTrue(Math.abs(shape.reachPitch(-8,roll,1))<.7);
        }
    }

    @Test void cinnamonsNoseRespectsHerOwnScale(){
        var root=CinnamonModel.createLayer().bakeRoot();
        var model=new CinnamonModel(root);
        var state=new CinnamonRenderState();
        for(float size:new float[]{1,1.5F,3})for(float body:new float[]{-172,11,126})
        for(float yaw:new float[]{-35,0,41})for(float pitch:new float[]{-30,0,21}){
            state.xRot=pitch;
            state.yRot=yaw;
            state.scale=size;
            model.setupAnim(state);
            var actual=read(root,body,size);
            var goal=Dog.CINNAMON.tip(body,body+yaw,pitch,0,size);
            assertTrue(actual.distanceTo(goal)<.001,()->actual+" expected "+goal);
        }
    }
}
