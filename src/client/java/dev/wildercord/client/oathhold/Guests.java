package dev.wildercord.client.oathhold;

import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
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
            actor.body.resident(base,(float)clock,next,(float)gesture,(float)strength,(float)gaze,(float)nod,
                clip.equals("promise")?"":"unarmed",0,p,ink,
                LightCoordsUtil.pack(15,12),OverlayTexture.NO_OVERLAY,-1));
        stack.popPose();
    }

    private static final Archetype[] CAR={FISHMONGER_SAILOR,CLOTHIER_TAILOR,SCHOLAR_SCRIBE,
        GUILD_RECEPTIONIST,CARPENTER_MASON,NOBLE_PATRON,TOWNSFOLK,BAKER_COOK,ALCHEMIST_HERBALIST};
    // One worker looks after the front step and two travellers use
    // the rear bench. Four real seats in the middle are always clear.
    static void tram(LevelRenderContext c,int car,double t,double phase){
        for(int i=0;i<3;i++){
            int j=car*3+i,seed=j*2779+633;
            var job=i==0?CAR[car%2==0?0:3]:CAR[(j*7+2)%CAR.length];
            var actor=actor(CityDress.rig(job,seed));
            var stack=c.poseStack();
            stack.pushPose();
            double time=t+53.24*j;
            if(i==0)stack.translate(-.729,0,3.417);
            else stack.translate(i==1?-.942:.942,.414,-2.951);
            double call=span(phase,0,19,64,87);
            double facing=i==0?180-82*call:i==1?9:-8;
            RenderCompat.rotateDegrees(stack,Axis.YP,(float)(180+facing));
            float size=CityDress.height(job,seed)/16;
            stack.scale(size,size,size);
            var base=actor.base+(i==0?"idle":i==1?"study":"drink");
            String motion=i==0?actor.base+"greet":null;
            int shades=CityDress.palette(seed>>6,seed);
            String kit=i==0?"unarmed":"bedside";
            c.submitNodeCollector().order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(actor.coat),(p,ink)->
                actor.body.resident(base,(float)time/20,motion,(float)phase/61,motion==null?0:(float)call,
                    (float)sin(time*.046)*14,(float)cos(.06*time)*5,
                    kit,shades,p,ink,LightCoordsUtil.pack(14,14),OverlayTexture.NO_OVERLAY,-1));
            stack.popPose();
        }
    }

    // One guest of the expedition. Reuse his clothes and his
    // seated riding pose without moving the keeper away from other visitors.
    static void passenger(com.mojang.blaze3d.vertex.PoseStack stack,
            net.minecraft.client.renderer.SubmitNodeCollector collector,float yaw,float t,float tilt){
        var who=actor(DawnWitness.TAM.rig());
        float scale=DawnWitness.TAM.scale()/16;
        stack.pushPose();
        RenderCompat.rotateDegrees(stack,Axis.YP,-yaw);
        stack.translate(0,1.118,0);
        RenderCompat.rotateDegrees(stack,Axis.XP,tilt*.72F);
        stack.translate(.097,-.592,-1.121);
        RenderCompat.rotateDegrees(stack,Axis.YP,180);
        stack.scale(scale,scale,scale);
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(who.coat),(p,ink)->
            who.body.resident(who.base+"homeward",t/20,null,0,0,0,0,
                "unarmed",0,p,ink,LightCoordsUtil.pack(15,14),OverlayTexture.NO_OVERLAY,-1));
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
    static Vector3f invite(LevelRenderContext c,DawnWitness face,double x,double y,double z,double a,double t,boolean fire){
        var who=actor(face.rig());
        double phase=t+face.ordinal()*24.767;
        String clip=fire?"supper":"wedding_guest";
        double look=fire?sin(phase*.048)*4:cos(phase*.037)*11;
        float scale=face.scale()/16;
        submit(c,who,scale,x,y,z,a,clip,t/20,null,0,0,look,1.91*sin(phase*.099));
        if(!fire || t<105 || t>154)return null;
        var hand=who.body.socket("grip_right",who.base+clip,(float)(t/20),null,0,0);
        return hand.transformPosition(new Vector3f(-1.044F,1.493F,-2.132F)).mul(scale)
            .rotateY((float)toRadians(180+a)).add((float)x,(float)y,(float)z);
    }
}
