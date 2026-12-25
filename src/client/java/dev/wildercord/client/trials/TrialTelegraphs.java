package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.presentation.SafeColourRules;
import dev.wildercord.trials.TrialScore;
import dev.wildercord.trials.TrialStation;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * Arena machinery follows the server's exact objective offsets and state.
 * A free refuge unfolds outward. Stepping in lowers its vanes and changes
 * its light. Active blocks can be followed upstream from the boss, even
 * with reduced particles. Nothing is placed in the actual level.
 */
public final class TrialTelegraphs {
    private static final class Part {
        private final Identifier skin,glow,geometry,animation;
        private final String prefix;
        private BedrockGeoRig rig;

        Part(String name) {
            String path="trials/rite/"+name;
            prefix="animation."+name+".";
            geometry=Wildercord.id("models/entity/"+path+".geo.json");
            animation=Wildercord.id("animations/entity/"+path+".animation.json");
            skin=Wildercord.id("textures/entity/"+path+".png");
            glow=Wildercord.id("textures/entity/"+path+"_glow.png");
        }

        private void render(PoseStack local,VertexConsumer out,String clip,float progress,int light,int tint){
            if(rig==null)rig=BedrockGeoRig.load(geometry,animation);
            rig.poseAndSubmit(prefix+clip,progress,null,0,0,local,out,light,OverlayTexture.NO_OVERLAY,tint);
        }

        private void layer(PoseStack stack,SubmitNodeCollector collector,Paint paint,int light,int rgb) {
            int tint=MagicQuality.safeTelegraphs?SafeColourRules.safe(rgb):rgb;
            collector.order(2).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
                (pose,out)->paint.draw(local(pose),out,light,0xffffffff));
            collector.order(3).submitCustomGeometry(stack,RenderTypes.eyes(glow),
                (pose,out)->paint.draw(local(pose),out,LightCoordsUtil.FULL_BRIGHT,0xff000000|tint));
        }
    }

    @FunctionalInterface
    private interface Paint {
        void draw(PoseStack local, VertexConsumer out,int light,int tint);
    }

    private static PoseStack local(PoseStack.Pose base) {
        var frames=new PoseStack();
        frames.last().pose().set(base.pose());
        frames.last().normal().set(base.normal());
        return frames;
    }
    private final Part seat,marker,mote;
    private final TrialScore house;

    TrialTelegraphs(TrialScore theme){
        house=theme;
        var key=switch(theme){
            case KHARVOK -> "crucible";
            case NYXARA -> "umbra";
            case VAELKHOR -> "belfry";
        };
        seat=new Part(key+"_refuge");
        marker=new Part(key+"_beacon");
        mote=new Part(key+"_drift");
    }

    void draw(PoseStack stack,SubmitNodeCollector collector,EntityRenderState state,
              java.util.List<TrialStation> active,float age){
        for(var site:active){
            float x=(float)(site.floor().x-state.x);
            float y=(float)(site.floor().y-state.y);
            float z=(float)(site.floor().z-state.z);
            if(site.radius()==0)
                beacon(stack,collector,state.lightCoords,x,y,z,age,site.duration(),site.color());
            else
                refuge(stack,collector,state.lightCoords,x,y,z,site.radius(),site.held(),age,site.duration(),site.color());
        }
    }

    private void refuge(PoseStack stack,SubmitNodeCollector collector,int light,float x,float y,float z,
                float radius,boolean occupied,float age,int total,int signal){
        float u=Mth.clamp(age/total,0,1);
        stack.pushPose();
        stack.translate(x,y+.027,z);
        stack.scale(radius/16,.14F,radius/16);
        String clip=occupied?"held":"open";
        seat.layer(stack,collector,(frames,out,lamp,tint)->seat.render(frames,out,clip,u,lamp,tint),
            light,signal);
        stack.popPose();
    }

    private void beacon(PoseStack stack,SubmitNodeCollector collector,int light,float x,float y,float z,
                float age,int window,int color){
        float t=age/20;
        float u=Mth.clamp(age/window,0,1);
        float yaw=(float)Math.toDegrees(Math.atan2(x,z));
        stack.pushPose();
        stack.translate(x,y+.034,z);
        RenderCompat.rotateDegrees(stack,Axis.YP,yaw);
        stack.scale(.0625F,.0625F,.0625F);
        marker.layer(stack,collector,(frames,out,lamp,tint)->marker.render(frames,out,"call",t,lamp,tint),
            light,color);
        stack.popPose();

        double length=Math.hypot(x,z);
        if(length<2.1)return;
        boolean quiet=MagicQuality.others==MagicQuality.Level.MINIMAL || MagicQuality.reducedFlash;
        int count=Math.clamp((int)(length*(quiet?.33:.69)),3,quiet?7:15);
        float clock=age*(quiet?.016F:.024F+.009F*u);
        float speed=house==TrialScore.KHARVOK?.81F:house==TrialScore.NYXARA?1.24F:1;
        mote.layer(stack,collector,(frames,out,lamp,tint)->{
            for(int i=0;i<count;i++){
                float phase=(i+clock*speed)/count;
                phase-=Mth.floor(phase);
                float q=.078F+.87F*phase;
                float arc=Mth.sin(q*Mth.PI);
                float spin=age*.18F+phase*15;
                float deviation=house==TrialScore.NYXARA?.36F*arc*Mth.sin(spin):0;
                float rise=switch(house){
                    case KHARVOK -> 2.09F-1.44F*arc;
                    case NYXARA -> 1.88F+.51F*arc+.22F*arc*Mth.cos(spin);
                    case VAELKHOR -> 1.93F-.93F*arc+.19F*Mth.sin(spin);
                };
                float size=(.046F+.012F*arc)*Mth.clamp(Math.min(phase,1-phase)*7,.32F,1);
                frames.pushPose();
                frames.translate(x*q-z/length*deviation,rise+q*y,z*q+x/length*deviation);
                RenderCompat.rotateDegrees(frames,Axis.YP,yaw);
                if(house==TrialScore.KHARVOK){
                    RenderCompat.rotateDegrees(frames,Axis.XP,90-18*Mth.cos(q*Mth.PI));
                    RenderCompat.rotateDegrees(frames,Axis.YP,i%2*90);
                }else if(house==TrialScore.VAELKHOR)RenderCompat.rotateDegrees(frames,Axis.ZP,90*q);
                frames.scale(size,size,size);
                mote.render(frames,out,"travel",t+phase,lamp,tint);
                frames.popPose();
            }
        },light,color);
    }
}
