package dev.wildercord.client.oathhold;

import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.DawnWitness;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Reuse each resident's own model for an invitation. These performances
 * have no entity, collision, inventory or second workplace. */
final class Guests {
    private Guests(){}
    private record Actor(BedrockGeoRig body,Identifier coat,String base){}
    private static final Map<String,Actor> ROLES=new HashMap<>();
    private static Actor actor(String name){
        return ROLES.computeIfAbsent(name,k->new Actor(BedrockGeoRig.load(
            Wildercord.id("models/entity/folk/"+k+".geo.json"),Wildercord.id("animations/entity/folk/"+k+".animation.json")),
            Wildercord.id("textures/entity/folk/"+k+".png"),"animation."+k+"."));
    }
    private static void submit(LevelRenderContext c,Actor actor,float size,double x,double y,double z,double angle,
            String clip,double clock,String action,double gesture,double strength,double gaze,double nod){
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x,y,z);
        RenderCompat.rotateDegrees(stack,Axis.YP,(float)(180+angle));
        stack.scale(size,size,size);
        String base=actor.base+clip;
        String next=action==null?null:actor.base+action;
        c.submitNodeCollector().order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(actor.coat),(p,ink)->
            actor.body.resident(base,(float)clock,next,(float)gesture,(float)strength,(float)gaze,(float)nod,"",0,p,ink,
                LightCoordsUtil.pack(15,12),OverlayTexture.NO_OVERLAY,-1));
        stack.popPose();
    }

    static Vector3f dance(LevelRenderContext c,boolean bride,double t){
        var performer=actor(bride?"wedding_vera":"wedding_perrin");
        float scale=(bride?DawnWitness.VERA:DawnWitness.PERRIN).scale()/16;
        float time=(float)(t/20);
        submit(c,performer,scale,0,13,5,0,"promise",time,null,0,0,0,0);
        var hand=performer.body.socket(bride?"grip_right":"grip_left",performer.base+"promise",time,null,0,0);
        return hand.transformPosition(new Vector3f(0,-.287F,-.824F)).mul(-scale,scale,-scale).add(0,13,5);
    }
    static void invite(LevelRenderContext c,DawnWitness face,double x,double y,double z,double a,double t,boolean fire){
        var who=actor(face.rig());
        double phase=t+face.ordinal()*24.767;
        double talk=fire?span(t,32,39,108,116)+span(t,144,152,253,263)+span(t,273,285,322,332):0;
        double greet=fire?t-6:t-37-face.ordinal()%5*4;
        if(!fire && t>375)greet=t-398-face.ordinal()%7*6;
        if(fire && t>320)greet=t-325;
        double wave=span(greet,0,6,25,31);
        boolean hello=wave>.001;
        String clip=hello?"greet":talk>0?"talk":"idle";
        double time=hello?greet/20:phase/20;
        double weight=hello?wave:talk;
        double look=fire?sin(phase*.048)*8:cos(phase*.037)*11;
        submit(c,who,face.scale()/16,x,y,z,a,"idle",phase/20,clip,time,weight,look,
            3.71*sin(phase*.099)+(fire?3:1));
    }
}
