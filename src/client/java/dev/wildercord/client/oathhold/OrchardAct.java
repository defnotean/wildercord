package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/** Direct the head and upper back over the authored basket and spoon action.
 * The loaded arms stay in the same frame of the work clip, including the
 * second grip and its fingertips. Never borrow another villager's face. */
public final class OrchardAct {
    private OrchardAct(){}
    private static final RenderStateDataKey<SpeakingPose> ACT=RenderStateDataKey.create(()->"wildercord:orchard_voice");
    private static final Identifier PIXEL=Wildercord.id("textures/entity/aura/haze.png");
    public static void capture(LivingEntity actor,LivingEntityRenderState v){
        if(v.distanceToCameraSq>24*24 || actor.isSleeping())return;
        var role=StreetVoices.pose(actor,v.bodyRot,12);
        if(role!=null)v.setData(ACT,role);
    }
    public static boolean submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector,
                                 BedrockGeoRig rig,Identifier skin,String base,float age,String action,
                                 float seconds,float weight,float yaw,float pitch,int light,int overlay){
        var role=v.getData(ACT);
        if(role==null)return false;
        var root=rig.optionalSocket("root",base,age,action,seconds,weight);
        var body=rig.optionalSocket("body",base,age,action,seconds,weight);
        var head=rig.optionalSocket("head",base,age,action,seconds,weight);
        if(root==null || body==null || head==null)return false;
        var shoulder=body.getNormalizedRotation(new Quaternionf());
        var aimed=role.spine(new Quaternionf(shoulder));
        // A full bow would tip the willow basket and drive the apron through the feet.
        shoulder.slerp(aimed,.26F);
        var glance=head.getNormalizedRotation(new Quaternionf())
            .rotateY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(-pitch));
        var face=role.head(glance);
        var local=Map.of("body",root.getNormalizedRotation(new Quaternionf()).conjugate().mul(shoulder),
            "head",new Quaternionf(shoulder).conjugate().mul(face));
        var at=rig.posedSocket("head",local,base,age,action,seconds,weight);
        var expression=role.face(3);
        int detail=v.distanceToCameraSq<13*13?2:1;
        float ticks=v.ageInTicks;
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->rig.performance(local,base,age,action,seconds,weight,"",0,pose,ink,light,overlay));
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(PIXEL),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            d.push(at.m30(),at.m31(),at.m32()).rotate(at.getNormalizedRotation(new Quaternionf()));
            expression.pella(d,ticks,detail);
            d.pop();
        });
        return true;
    }
}
