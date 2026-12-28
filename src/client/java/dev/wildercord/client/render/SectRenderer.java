package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.compat.RenderCompat;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** Vanilla supplies shadows, labels and light. The resident layer owns the costume. */
public final class SectRenderer extends MobRenderer<SectMember,HumanoidRenderState,HumanoidModel<HumanoidRenderState>> {
    public SectRenderer(EntityRendererProvider.Context context){
        super(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),.37F);
    }

    @Override public HumanoidRenderState createRenderState(){return new HumanoidRenderState();}

    private record Voice(Component words,float lift,float opacity,boolean sharing){}
    private static final RenderStateDataKey<Voice> REMARK=RenderStateDataKey.create(()->"wildercord:remark");

    @Override public void extractRenderState(SectMember member,HumanoidRenderState view,float partial){
        super.extractRenderState(member,view,partial);
        long left=member.speechEnd()-member.level().getGameTime();
        var mc=Minecraft.getInstance();
        if(left<=0 || view.isInvisible || view.distanceToCameraSq>225 || member.isSleeping()
                || mc.gui.hud.isHidden() || mc.gui.screen() instanceof ConversationScreen)return;
        float t=Math.min(1,(left-partial)/8);
        float alpha=t*Math.clamp((15-(float)Math.sqrt(view.distanceToCameraSq))*.38F,0,1);
        view.setData(REMARK,new Voice(member.words(),member.person().height*2.1F+.38F+(1-t)*.14F,alpha,member.plate()!=0 || member.pages()!=0));
    }

    /** Normal depth-tested lettering. No chat log and no names through
     * walls. The pointer is drawn just over the person who has the turn. */
    @Override public void submit(HumanoidRenderState view,PoseStack pose,SubmitNodeCollector out,CameraRenderState camera){
        super.submit(view,pose,out,camera);
        var remark=view.getData(REMARK);
        if(remark==null || remark.opacity()<.09F)return;
        Font font=Minecraft.getInstance().font;
        var lines=font.split(remark.words(),remark.sharing()?111:157);
        int opacity=Math.round(remark.opacity()*255);
        int color=opacity<<24 | 0xffeed4;
        int paper=Math.round(remark.opacity()*224)<<24 | 0x132a32;
        pose.pushPose();
        pose.translate(0,remark.lift(),0);
        RenderCompat.rotate(pose,camera.orientation);
        pose.scale(.0195F,-.0195F,.0195F);
        float y=-10*lines.size()-6;
        for(var line:lines){
            out.submitText(pose,-font.width(line)*.5F,y,line,false,Font.DisplayMode.NORMAL,
                LightCoordsUtil.FULL_BRIGHT,color,paper,0);
            y+=10;
        }
        out.submitText(pose,-3,-5,Component.literal("◆").getVisualOrderText(),false,Font.DisplayMode.NORMAL,
            LightCoordsUtil.FULL_BRIGHT,opacity<<24 | 0xffba61,0,0);
        pose.popPose();
    }

    @Override public Identifier getTextureLocation(HumanoidRenderState v){
        return dev.wildercord.Wildercord.id("textures/entity/folk/novice.png");
    }
}
