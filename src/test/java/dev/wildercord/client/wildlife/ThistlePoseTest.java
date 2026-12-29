package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThistlePoseTest {
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private float nose(ModelPart root){
        var stack=new PoseStack();
        var body=root.getChild("body");
        var head=body.getChild("head");
        body.translateAndRotate(stack);
        head.translateAndRotate(stack);
        head.getChild("snout").translateAndRotate(stack);
        var pose=stack.last().pose();
        float lowest=pose.transformPosition(new Vector3f(0,-.5f/16,-4f/16)).y*16;
        for(float x:new float[]{-1.5f,1.5f})for(float z:new float[]{-3,0})
            lowest=Math.max(lowest,pose.transformPosition(new Vector3f(x/16,1.5f/16,z/16)).y*16);
        return lowest;
    }
    @Test void threePawsStayPlantedAndTheNoseStaysAboveTheSoil(){
        var root=ThistleHedgehogModel.createLayer().bakeRoot();
        var model=new ThistleHedgehogModel(root);
        var s=new WildlifeRenderState();
        for(boolean right:new boolean[]{true,false}){
            s.watch=1;s.reachRight=right;s.dig=1;s.alert=.24f;s.bow=.49f;s.xRot=68;
            for(int y:new int[]{-40,0,40})for(int i=0;i<=64;i++){
                s.yRot=y;s.ageInTicks=i;
                model.setupAnim(s);
                assertTrue(nose(root)<23.98,"muzzle below ground at "+i+" yaw "+y+" low "+nose(root));
                var lifted=root.getChild(right?"front_right_leg":"front_left_leg");
                var planted=root.getChild(right?"front_left_leg":"front_right_leg");
                assertTrue(lifted.y<21.6f);
                assertEquals(22,planted.y);
                assertEquals(0,planted.xRot,1e-6);
                assertEquals(22,root.getChild("hind_right_leg").y);
                assertEquals(22,root.getChild("hind_left_leg").y);
                assertTrue((right?1:-1)*root.getChild("body").x>0);
            }
        }
        model.setupAnim(new WildlifeRenderState());
        assertEquals(22,root.getChild("front_right_leg").y);
        assertEquals(22,root.getChild("front_left_leg").y);
        assertEquals(0,root.getChild("body").x);
        assertEquals(0,root.getChild("body").getChild("head").zRot);
    }
    @Test void anEmergencyCurlOverridesTheSearchImmediately(){
        var root=ThistleHedgehogModel.createLayer().bakeRoot();
        var model=new ThistleHedgehogModel(root);
        var s=new WildlifeRenderState();
        s.watch=1;s.reachRight=true;s.dig=1;s.bow=.41f;s.hide=1;
        model.setupAnim(s);
        assertEquals(1.9f,root.getChild("body").getChild("head").xRot,1e-5);
        assertEquals(0,root.getChild("front_right_leg").xRot,1e-6);
        assertEquals(0,root.getChild("body").x);
    }
}
