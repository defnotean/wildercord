package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.wildlife.OtterRules;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OtterPawTest {
    @BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private Vector3f tip(BrookOtterModel model,ModelPart root,boolean right,int tick,float hold){
        var state=new WildlifeRenderState();
        state.ageInTicks=tick+(right?78:1);
        state.seed=right?15:870;
        state.onBack=1;
        state.hold=hold;
        state.reachRight=right;
        state.watch=OtterRules.HOLD_TICKS-tick;
        model.setupAnim(state);
        var body=root.getChild("body");
        var paw=body.getChild(right?"front_left_leg":"front_right_leg");
        var stack=new PoseStack();
        body.translateAndRotate(stack);
        paw.translateAndRotate(stack);
        return stack.last().pose().transformPosition(new Vector3f(0,2f/16,0)).mul(BrookOtterRenderer.SIZE);
    }
    @Test void directlyOpposingPawFacesMeetAcrossTheActualRenderedGap(){
        var root=BrookOtterModel.createLayer().bakeRoot();
        var model=new BrookOtterModel(root);
        double widest=0;
        for(int t=0;t<=OtterRules.HOLD_TICKS;t++){
            var lead=tip(model,root,true,t,1);
            var next=tip(model,root,false,t,1).add(-(float)OtterRules.HOLD_GAP,0,0);
            widest=Math.max(widest,next.distance(lead));
            assertEquals(-OtterRules.HOLD_GAP/2,lead.x,.001);
            assertEquals(lead.z,next.z,.001);
        }
        System.out.println("OTTER worst paw-face error "+widest+" blocks in 501 poses, common yaw and water height");
        assertTrue(widest<.001);
    }
    @Test void eachPawUnfoldsAndLetsGoWithoutChangingTheOtherOtter(){
        var root=BrookOtterModel.createLayer().bakeRoot();
        var model=new BrookOtterModel(root);
        for(boolean side:new boolean[]{false,true}){
            var open=tip(model,root,side,30,0);
            var last=open;
            for(int t=1;t<=10;t++){
                var now=tip(model,root,side,30,t/10f);
                assertTrue(now.distance(last)<.068);
                last=now;
            }
            assertTrue(open.distance(last)>.095);
            var closed=tip(model,root,side,30,0);
            assertEquals(0,open.distance(closed),.00001);
        }
    }
}
