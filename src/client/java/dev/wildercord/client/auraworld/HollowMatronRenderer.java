package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.HollowMatron;
import dev.wildercord.aura.world.WebDance;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import static dev.wildercord.aura.world.HollowMatronRules.*;

public final class HollowMatronRenderer extends EncounterRenderer<HollowMatron> {
    public HollowMatronRenderer(EntityRendererProvider.Context context) {
        super(context,"hollow_matron",0.805F,1.53F);
    }

    private final BeastRig silk=new BeastRig("silk_strand");
    private static final class Web extends View {
        float length;
    }

    @Override public View createRenderState() { return new Web(); }

    static BeastRig.Action snag(float age) {
        return new BeastRig.Action("m20",Math.clamp(age,0F,STUCK_TICKS)/20F,1);
    }

    @Override protected void animate(HollowMatron e,View s,float partial) {
        int move=e.move();
        float t=e.elapsed(partial);
        var web=(Web)s;
        web.length=0;
        float d=drop(move,t);
        s.glow=(e.roused()?.87F:.57F)+.13F*Mth.sin(s.ageInTicks*.16F);
        var form=WebDance.of(move,e.roused());
        if(form!=null){
            s.action=BeastRig.beat(form,t);
            if(move==BRISTLE)s.gaze=0;
        } else if(d<1) {
            s.action=new BeastRig.Action("bed",s.ageInTicks*.05F,1-d*d*(3-2*d));
            web.length=(float)(e.anchor()-s.y);
        } else if(move==STUCK) {
            // The fangs stay at the bite marks while her body wrenches free.
            s.action=snag(t);
        } else if(move==TUMBLE || move==RECOVER) {
            s.action=new BeastRig.Action("open",.75F+.09F*Mth.sin(t*.28F),Math.min(1,t/3));
        } else if(move!=WATCH && move!=DROP && move!=CLIMB) {
            s.action=BeastRig.move(move,t,Math.max(1,e.tell()));
            if(move==SKITTER || move==SCALE) s.walking=true;
        }
    }

    @Override public void submit(View s,PoseStack stack,SubmitNodeCollector out,CameraRenderState camera) {
        super.submit(s,stack,out,camera);
        float length=((Web)s).length-1.43F;
        if(length<=0 || s.deathTime>0 || s.isInvisible)return;
        stack.pushPose();
        stack.translate(0,1.43,0);
        stack.scale(1,length,1);
        silk.ghost(stack,out,0,1,s.ageInTicks,0xcaffebce);
        stack.popPose();
    }
}
