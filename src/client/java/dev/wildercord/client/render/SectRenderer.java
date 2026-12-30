package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;

/** Vanilla supplies shadows, labels and light. The resident layer owns the costume. */
public final class SectRenderer extends MobRenderer<SectMember,HumanoidRenderState,HumanoidModel<HumanoidRenderState>> {
    public SectRenderer(EntityRendererProvider.Context context){
        super(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),.37F);
    }

    @Override public HumanoidRenderState createRenderState(){return new HumanoidRenderState();}

    private record Voice(Component words,float lift,float opacity,float size,boolean sharing,boolean visible){}
    private static final RenderStateDataKey<Voice> REMARK=RenderStateDataKey.create(()->"wildercord:remark");

    @Override public void extractRenderState(SectMember member,HumanoidRenderState view,float partial){
        super.extractRenderState(member,view,partial);
        long left=member.speechEnd()-member.level().getGameTime();
        var mc=Minecraft.getInstance();
        if(left<=0 || dev.wildercord.client.oathhold.StreetVoices.captioning(member.getId())
                || view.isInvisible || view.distanceToCameraSq>225 || member.isSleeping()
                || mc.gui.hud.isHidden() || mc.gui.screen() instanceof ConversationScreen)return;
        float t=Math.min(1,(left-partial)/8);
        float alpha=t*Math.clamp((15-(float)Math.sqrt(view.distanceToCameraSq))*.38F,0,1);
        view.setData(REMARK,new Voice(member.words(),member.person().height*2.1F+
            (member.guestAtFire()!=0?.16F:.38F)+(1-t)*.14F,alpha,member.person().height,
            member.plate()!=0 || member.pages()!=0,view.distanceToCameraSq<12 && mc.player!=null
                && mc.getCameraEntity()==mc.player && mc.player.hasLineOfSight(member)));
    }

    /** Normal depth-tested lettering. No chat log and no names through
     * walls. Keep words off the speaker's face even across a small table. */
    @Override public void submit(HumanoidRenderState view,PoseStack pose,SubmitNodeCollector out,CameraRenderState camera){
        super.submit(view,pose,out,camera);
        var remark=view.getData(REMARK);
        if(remark==null || remark.opacity()<.09F)return;
        float lift=remark.lift();
        int wrap=remark.sharing()?111:157;
        if(view.distanceToCameraSq>16){
            SpokenLine.submit(view,pose,out,camera,remark.words(),lift,remark.opacity(),wrap,0x132a32,false);
            return;
        }
        var point=camera.orientation.transformInverse(new Vector3f((float)(view.x-camera.pos.x),
            (float)(view.y+lift-camera.pos.y),(float)(view.z-camera.pos.z)));
        var p=camera.projectionMatrix;
        if(point.z>=0)return;
        if(point.y>1.45F*(-point.z/Math.abs(p.m11()))){
            // The player may be crouched over a bowl, looking slightly
            // down. Get the anchor in the viewport before wrapping.
            float lower=remark.size()*1.92F;
            point.add(camera.orientation.transformInverse(new Vector3f(0,lower-lift,0)));
            lift=lower;
        }
        float w=-point.z/Math.abs(p.m00()),h=-point.z/Math.abs(p.m11());
        if(point.y>h*.51F)wrap=Math.min(104,wrap);
        var font=Minecraft.getInstance().font;
        var lines=font.split(remark.words(),wrap);
        int width=0;
        for(var line:lines)width=Math.max(width,font.width(line));
        var at=SchoolCaption.place(point.x,point.y,w,h,remark.size(),width,lines.size(),remark.visible());
        var shift=camera.orientation.transform(new Vector3f(at.shift(),0,0));
        pose.pushPose();
        try{
            pose.translate(shift.x,shift.y,shift.z);
            SpokenLine.submit(view,pose,out,camera,remark.words(),lift,remark.opacity(),wrap,0x132a32,at.close());
        }finally{pose.popPose();}
    }

    @Override public Identifier getTextureLocation(HumanoidRenderState v){
        return dev.wildercord.Wildercord.id("textures/entity/folk/novice.png");
    }
}
