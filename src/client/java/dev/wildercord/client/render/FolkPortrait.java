package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectRole;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** A resident's profession, costume and performance are captured before
 * submission. No deferred draw holds a reference to a mob or a level. */
public final class FolkPortrait {
    private record Frame(String role,String dye,float scale,float yaw,float age,
                         String gesture,float t,float weight,float gaze) {}
    private static final RenderStateDataKey<Frame> KEY=RenderStateDataKey.create(()->"wildercord:resident");
    private final Map<String,BedrockGeoRig> models=new HashMap<>();
    private final Map<String,Identifier> skins=new HashMap<>();

    public static void extract(LivingEntity entity,LivingEntityRenderState v,float partial){
        if(entity.isInvisible() || !entity.isAlive() || entity.isBaby() || entity.isSleeping())return;
        Frame snap;
        if(entity instanceof SectMember m)snap=student(m,v,partial);
        else return;
        if(v.nameTagAttachment!=null)v.nameTagAttachment=v.nameTagAttachment.add(0,.42*snap.scale,0);
        v.setData(KEY,snap);
    }

    private static Frame student(SectMember m,LivingEntityRenderState v,float partial){
        var role=m.rank();
        String school=MastersRules.schoolId(m.school());
        String dye=m.school()==MastersRules.EMBER?"":"_"+school;
        int variant=role.student()?Math.floorMod(m.seat()/2,4):0;
        if(variant>0)dye+="_"+variant;
        long clock=m.level().getGameTime();
        float age=v.ageInTicks+m.seat()*15.3F;
        float t=Math.max(0,clock-m.changed()+partial);
        float w=Mth.clamp(t/5F,0,1);
        String act=null;
        float seconds=t/20;
        switch(m.action()){
            case SectMember.BOW -> {
                act="greet";
                w*=Mth.clamp((32-t)/5,0,1);
            }
            case SectMember.TALK -> act="talk";
            case SectMember.WORK -> {
                act=role.sword()?"form_"+school:"work";
                // A shared clock keeps both partners in step on late join.
                seconds=role.sword() || role==SectRole.INSTRUCTOR?
                    (Math.floorMod(clock,96)+partial)/20:age/20;
            }
            case SectMember.REST -> {act="vigil";seconds=age/20;}
        }
        if(v.walkAnimationSpeed>.12F || act==null)w=0;
        return new Frame(role.id(),dye,role.scale+(role.student()?(variant-1)*.016F:0),v.bodyRot,age,act,seconds,w,
            m.action()==SectMember.WORK || m.action()==SectMember.REST?0:1);
    }

    public static boolean present(LivingEntityRenderState state){return state.getData(KEY)!=null;}

    private BedrockGeoRig model(String name,boolean distant){
        return models.computeIfAbsent(distant?name+"_far":name,k->BedrockGeoRig.load(
            Wildercord.id("models/entity/folk/"+name+".geo.json"),
            Wildercord.id("animations/entity/folk/"+name+".animation.json"),distant));
    }

    public void submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        Frame s=v.getData(KEY);
        if(s==null)return;
        var mesh=model(s.role,v.distanceToCameraSq>24*24);
        var skin=skins.computeIfAbsent(s.role+s.dye,k->Wildercord.id("textures/entity/folk/"+k+".png"));
        var prefix="animation."+s.role+".";
        boolean moving=v.walkAnimationSpeed>.1F;
        float age=moving?v.walkAnimationPos*.16F:s.age/20F;
        String base=prefix+(moving?"walk":"idle");
        String action=s.gesture==null?null:prefix+s.gesture;
        float yaw=Mth.clamp(v.yRot,-46,46)*s.gaze;
        float pitch=Mth.clamp(v.xRot,-31,33)*s.gaze;
        int overlay=OverlayTexture.pack(OverlayTexture.u(0),OverlayTexture.v(v.hasRedOverlay));
        int light=v.lightCoords;
        stack.pushPose();
        try{
            RenderCompat.rotateDegrees(stack,Axis.YP,180-s.yaw);
            float unit=v.scale*s.scale/16;
            stack.scale(unit,unit,unit);
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
                (pose,buffer)->mesh.resident(base,age,action,s.t,s.weight,yaw,pitch,pose,buffer,light,overlay,-1));
        }finally{
            stack.popPose();
        }
    }
}
