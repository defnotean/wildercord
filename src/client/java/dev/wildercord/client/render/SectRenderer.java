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
        view.setData(REMARK,new Voice(member.words(),member.person().height*2.1F+
            (member.guestAtFire()!=0?.16F:.38F)+(1-t)*.14F,alpha,member.plate()!=0 || member.pages()!=0));
    }

    /** Normal depth-tested lettering. No chat log and no names through
     * walls. The pointer is drawn just over the person who has the turn. */
    @Override public void submit(HumanoidRenderState view,PoseStack pose,SubmitNodeCollector out,CameraRenderState camera){
        super.submit(view,pose,out,camera);
        var remark=view.getData(REMARK);
        if(remark==null || remark.opacity()<.09F)return;
        SpokenLine.submit(view,pose,out,camera,remark.words(),remark.lift(),
            remark.opacity(),remark.sharing()?111:157,0x132a32,false);
    }

    @Override public Identifier getTextureLocation(HumanoidRenderState v){
        return dev.wildercord.Wildercord.id("textures/entity/folk/novice.png");
    }
}
