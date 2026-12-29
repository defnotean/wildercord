package dev.wildercord.client.auraworld;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** A measuring stand in the test world. It presents the exact geometry
 * used in combat, broadside at actual scale. No item icon or cast model. */
public final class BladeStand {
    private record Exhibit(Vec3 origin,MasterBlade sword) {}
    private static volatile Exhibit show;
    private static boolean installed;
    private static volatile int frames;

    public static void hang(String school,Vec3 origin){
        if(!installed){
            LevelRenderEvents.COLLECT_SUBMITS.register(BladeStand::submit);
            installed=true;
        }
        var blade=MasterBlade.ARSENAL.get(school);
        if(blade==null)throw new AssertionError(school);
        show=new Exhibit(origin.add(0,1.21,0),blade);
        frames=0;
    }

    private static void submit(LevelRenderContext context){
        var exhibit=show;
        if(exhibit==null)return;
        var stack=context.poseStack();
        var p=exhibit.origin.subtract(context.levelState().cameraRenderState.pos);
        stack.pushPose();
        try{
            stack.translate(p.x,p.y,p.z);
            stack.scale(1/16f,1/16f,1/16f);
            var broadside=new Matrix4f().set(0,0,1,0, -1,0,0,0, 0,-1,0,0, 0,0,0,1);
            var collector=context.submitNodeCollector();
            exhibit.sword.submit(stack,collector,broadside,0,-1,0xF000F0,OverlayTexture.NO_OVERLAY);
            frames++;
        }finally{stack.popPose();}
    }

    public static void verify(){
        if(show==null || frames<1)throw new AssertionError("Empty sword stand");
    }

    public static void clear(){show=null;}
}
