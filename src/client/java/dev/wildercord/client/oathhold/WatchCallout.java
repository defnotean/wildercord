package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.aura.world.WatchWeapon;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** No mob reference crosses the extraction boundary. The authority for
 * phase, planted bearing and wrist motion is the same on either side. */
public record WatchCallout(WatchWeapon.Pose pose,float angle) {
    private static final RenderStateDataKey<WatchCallout> KEY=RenderStateDataKey.create(()->"wildercord:halberd");
    public static boolean read(OathholdCitizen guard,LivingEntityRenderState state,float partial){
        long cue=guard.guardCue();
        if(cue==0)return false;
        var action=WatchWeapon.Action.of(cue);
        float age=WatchWeapon.Action.age(guard.level().getGameTime(),cue)-1+partial;
        if(age>action.duration+5 || action==WatchWeapon.Action.NONE)return false;
        float yaw=switch(action){
            case SET,WALK->state.bodyRot;
            default->WatchWeapon.Action.bearing(cue);
        };
        float travel=Math.clamp(state.walkAnimationSpeed*3.17F,0,1);
        var pose=WatchWeapon.fromCue(cue,age,travel);
        state.setData(KEY,new WatchCallout(pose,yaw));
        return true;
    }
    public static boolean submit(LivingEntityRenderState state,PoseStack stack,SubmitNodeCollector collector,
                                 BedrockGeoRig mesh,Identifier skin,int dye,float height,int light,int overlay){
        var guard=state.getData(KEY);
        if(guard==null)return false;
        stack.pushPose();
        try{
            var pose=guard.pose;
            float unit=height*state.scale/16;
            RenderCompat.rotateDegrees(stack,Axis.YP,180-guard.angle);
            stack.scale(unit,unit,unit);
            stack.translate(0,pose.lift(),0);
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
                (root,out)->mesh.articulated(pose.body(),"guard",dye,root,out,light,overlay,-1));
        }finally{stack.popPose();}
        return true;
    }
}
