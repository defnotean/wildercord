package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Flecks of warm vapour over the herbalist's mortar. Take the origin
 * at the surface of the food. Once clear of the rim they rise
 * vertically, independent of the bowl's pitch. */
final class TeaSteam {
    private TeaSteam(){}
    private static final Identifier HAZE=Wildercord.id("textures/entity/aura/haze.png");

    static void draw(PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig actor,
                     String base,float clock,String clip,float seconds,float weight,
                     float ticks,double distanceSq,int light){
        if(distanceSq>=16*16 || weight<=.04F)return;
        float visibility=Math.min(1,(float)((256-distanceSq)/192))*weight;
        var origin=actor.socket("steam",base,clock,clip,seconds,weight).getTranslation(new Vector3f());
        curl(stack,sink,origin,visibility,ticks,light);
    }

    static float panHeat(float t,float seconds,boolean work){
        // The egg leaves the skillet from .28 to .62. Suppress the
        // wisps while it is in flight, feathering both ends of the cut.
        if(!work || seconds<=0)return 1;
        float phase=t/seconds;
        return Mth.clamp(Math.max(.28F-phase,phase-.62F)*12F,0,1);
    }

    static float bellows(float t){
        // A puff leaves the spout just after each compression and
        // disperses before the bellows open again.
        float age=t<2.498F?t-1.982F:t-2.548F;
        if(age<=0 || age>=.49F)return 0;
        return Math.min(1,age/.081F)*Math.min(1,(.49F-age)/.333F);
    }

    static void smoker(PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig actor,
                       String base,float clock,String clip,float seconds,float weight,
                       float ticks,double distanceSq,int light){
        if(distanceSq>=14*14 || weight<=.04F)return;
        float pulse=bellows(seconds);
        if(pulse<=0)return;
        var nozzle=actor.optionalSocket("smoke_socket",base,clock,clip,seconds,weight);
        if(nozzle==null)return;
        var origin=nozzle.getTranslation(new Vector3f());
        float visibility=weight*Math.min(1,(float)((196-distanceSq)/108));
        curl(stack,sink,origin,pulse*visibility,ticks,light);
    }

    static void pan(PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig actor,
                    String base,float clock,String clip,float seconds,float weight,
                    float ticks,double distanceSq,int light){
        if(distanceSq>=14*14)return;
        float visibility=.86F*Math.min(1,(float)((196-distanceSq)/135))*
            panHeat(seconds,dev.wildercord.folk.LocalFolk.COOK.seconds,"animation.cook.work".equals(clip));
        if(visibility<.04F)return;
        var yolk=actor.optionalSocket("egg",base,clock,clip,seconds,weight);
        if(yolk==null)return;
        var origin=yolk.transformPosition(new Vector3f(.07F,1.34F,-.12F));
        curl(stack,sink,origin,visibility,ticks,light);
    }

    private static void curl(PoseStack stack,SubmitNodeCollector sink,Vector3f origin,
                             float visibility,float ticks,int light){
        var eye=new Matrix4f(stack.last().pose()).invert().transformPosition(new Vector3f()).sub(origin);
        float length=(float)Math.hypot(eye.x,eye.z);
        if(!(length>.001F))return;
        float rightX=-eye.z/length,rightZ=eye.x/length;
        sink.order(2).submitCustomGeometry(stack,RenderTypes.entityTranslucent(HAZE),(pose,ink)->{
            for(int i=0;i<14;i++){
                float f=(ticks*.0183F+i/14F)%1;
                float rise=f*8.67F;
                float wave=Mth.sin(1.031F*rise-ticks*.046F);
                float curl=(.31F+.77F*f)*wave;
                float x=origin.x+curl-f*.55F;
                float z=origin.z+.37F*Mth.sin(.66F*rise-ticks*.033F);
                float y=origin.y+rise;
                float radius=.292F+f*.393F;
                float drift=.76F+.24F*Mth.sin(.078F*ticks-1.62F*rise);
                int alpha=(int)(129*visibility*drift*Math.min(1,9*f)*(1-f*f));
                if(alpha<5)continue;
                int color=alpha<<24 | 0xffeee1;
                float dx=radius*rightX,dz=radius*rightZ;
                point(pose,ink,x+dx,y+radius,z+dz,color,light);
                point(pose,ink,x+dx,y-radius,z+dz,color,light);
                point(pose,ink,x-dx,y-radius,z-dz,color,light);
                point(pose,ink,x-dx,y+radius,z-dz,color,light);
            }
        });
    }

    private static void point(PoseStack.Pose pose,VertexConsumer ink,float x,float y,float z,int color,int light){
        ink.addVertex(pose,x,y,z).setColor(color).setUv(.5F,.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
}
