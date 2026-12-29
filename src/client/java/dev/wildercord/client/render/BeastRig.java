package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/** Resource identifiers and geometry belong to one renderer, so a resource
 * reload creates fresh bones and atlas bindings. No live entity is captured
 * by the three deferred geometry submissions. */
public final class BeastRig {
    private final String prefix;
    private final Identifier geo, animation, skin, eyes, glow;
    private BedrockGeoRig rig;

    public BeastRig(String name) {
        String stem="overhaul/"+name;
        prefix="animation."+name+".";
        geo=Wildercord.id("models/entity/"+stem+".geo.json");
        animation=Wildercord.id("animations/entity/"+stem+".animation.json");
        skin=Wildercord.id("textures/entity/"+stem+".png");
        glow=Wildercord.id("textures/entity/"+stem+"_glow.png");
        eyes=Wildercord.id("textures/entity/"+stem+"_eyes.png");
    }

    public record Action(String clip,float seconds,float weight,BedrockGeoRig.Shift shift) {
        public Action(String clip,float seconds,float weight) { this(clip,seconds,weight,null); }
    }

    /** Sample an attachment in model pixels on the same mesh and clock as submit. */
    org.joml.Matrix4f socket(String joint,boolean moving,float age,Action action) {
        if(rig==null)rig=BedrockGeoRig.load(geo,animation);
        return rig.socket(joint,prefix+(moving?"walk":"idle"),age/20F,
            action==null?null:prefix+action.clip,
            action==null?0:action.seconds,action==null?0:action.weight,action==null?null:action.shift);
    }

    public static Action beat(dev.wildercord.combat.EncounterPattern form,float age) {
        return new Action(form.clip(age),form.clipTime(age),form.weight(age));
    }

    public static Action move(int id,float age,int warning) {
        return new Action("m"+id,BedrockGeoRig.strikeTime(age,Math.max(1,warning)),Mth.clamp(age/3F,0,1));
    }

    private static int alpha(float brightness) {
        return (Math.clamp((int)(brightness*255),0,255)<<24)|0xffffff;
    }

    /** One full-bright translucent pass for a running apparition. */
    public void ghost(PoseStack stack,SubmitNodeCollector collector,float yaw,float size,float age,int argb) {
        echo(stack,collector,yaw,size,"walk",age/20,argb);
    }

    /** Project the future pose from the same animation that will play. */
    public void echo(PoseStack stack,SubmitNodeCollector collector,float yaw,float size,
                     String clip,float seconds,int argb) {
        echo(stack,collector,yaw,size,clip,seconds,argb,null,0);
    }

    public void echo(PoseStack stack,SubmitNodeCollector collector,float yaw,float size,
                     String clip,float seconds,int argb,String edge,int steel) {
        if(rig==null) rig=BedrockGeoRig.load(geo,animation);
        var mesh=rig;
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        float unit=size/16;
        stack.scale(unit,unit,unit);
        collector.order(3).submitCustomGeometry(stack,RenderTypes.entityTranslucent(skin),
            (pose,buffer)->mesh.intent(prefix+clip,seconds,pose,buffer,
                LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,argb,edge,steel));
        stack.popPose();
    }

    public void submit(PoseStack stack, SubmitNodeCollector collector,int light,float bodyYaw,
                       float size,boolean hurt,boolean moving,float age,Action action,float aura,float gaze) {
        submit(stack,collector,light,bodyYaw,size,hurt,moving,age,action,aura,gaze,1);
    }

    public void submit(PoseStack stack, SubmitNodeCollector collector,int light,float bodyYaw,
                       float size,boolean hurt,boolean moving,float age,Action action,float aura,float gaze,float opacity) {
        submit(stack,collector,light,bodyYaw,size,hurt,moving,age,action,aura,gaze,opacity,null);
    }

    public void submit(PoseStack stack, SubmitNodeCollector collector,int light,float bodyYaw,
                       float size,boolean hurt,boolean moving,float age,Action action,float aura,
                       float gaze,float opacity,dev.wildercord.combat.ClipChange.From old) {
        if(opacity<=0)return;
        var before=old==null?null:old.previous();
        var from=before==null?null:new BedrockGeoRig.From(prefix+(before.walk()?"walk":"idle"),
            before.age()/20F,before.clip()==null?null:prefix+before.clip(),
            before.sec(),before.weight(),old.amount());
        if(rig==null) rig=BedrockGeoRig.load(geo,animation);
        var mesh=rig;
        String base=prefix+(moving?"walk":"idle");
        float time=age/20F;
        int overlay=OverlayTexture.pack(OverlayTexture.u(0),OverlayTexture.v(hurt));
        String clip=action==null?null:prefix+action.clip;
        float t=action==null?0:action.seconds;
        float w=action==null?0:action.weight;
        var shift=action==null?null:action.shift;
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,180-bodyYaw);
        float unit=size/16;
        stack.scale(unit,unit,unit);
        collector.order(0).submitCustomGeometry(stack,opacity>=1?RenderTypes.entityCutout(skin):RenderTypes.entityTranslucent(skin),
            (pose,buffer)->mesh.poseAndSubmit(base,time,clip,t,w,from,shift,pose,buffer,light,overlay,alpha(opacity)));
        if(aura>.02F) collector.order(1).submitCustomGeometry(stack,RenderTypes.eyes(glow),
            (pose,buffer)->mesh.poseAndSubmit(base,time,clip,t,w,from,shift,pose,buffer,
                LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,alpha(aura*opacity)));
        if(gaze>.02F) collector.order(2).submitCustomGeometry(stack,RenderTypes.eyes(eyes),
            (pose,buffer)->mesh.poseAndSubmit(base,time,clip,t,w,from,shift,pose,buffer,
                LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,alpha(gaze*opacity)));
        stack.popPose();
    }
}
