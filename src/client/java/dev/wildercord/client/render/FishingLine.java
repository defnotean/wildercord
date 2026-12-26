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
import org.joml.Vector3f;
import static dev.wildercord.world.sites.oathhold.QuayAngler.*;

/** Tie the slack line to the last animated joint of the reed. A fixed
 * length in world space would miss both the short and tall anglers.
 * All points submitted below are in the same local frame as the hands. */
final class FishingLine {
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private final PoseStack.Pose pose;
    private final VertexConsumer ink;
    private final int light;
    private FishingLine(PoseStack.Pose pose,VertexConsumer ink,int light){
        this.pose=pose;this.ink=ink;this.light=light;
    }
    static void draw(PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig actor,String base,float clock,
                     String clip,float seconds,float weight,int take,float scale,int light){
        if(scale<.001F)return;
        var tip=actor.socket("rod_eye",base,clock,clip,seconds,weight).getTranslation(new Vector3f());
        var hand=actor.socket("grip_left",base,clock,clip,seconds,weight).getTranslation(new Vector3f());
        float ticks=seconds*20;
        sink.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),
            (transform,out)->new FishingLine(transform,out,light).cast(tip,hand,ticks,take,1/scale));
    }
    private static float ramp(float t,float start,float end){
        float k=Mth.clamp((t-start)/(end-start),0,1);
        return k*k*(3-2*k);
    }

    private void cast(Vector3f tip,Vector3f hand,float t,int type,float block){
        float cast=ramp(t,THROW,WET);
        float lift=ramp(t,BITE+6,LAND);
        float released=cast*(1-lift);
        float wiggle=Mth.sin(.47F*t);
        float nip=type==0?0:ramp(t,73,77)*(1-ramp(t,77,82))*.15F
            +ramp(t,BITE-5,BITE)*(1-ramp(t,BITE+2,BITE+8))*.36F;
        float water=(-1.05F+.05F*wiggle-nip)*block;
        var end=new Vector3f(tip.x,tip.y-9+wiggle,tip.z+3*Mth.sin(t*.23F));
        var cork=end.lerp(new Vector3f(.43F*Mth.sin(t*.09F)*block,water,-6*block),cast);
        cork.y+=4.6F*cast*(1-cast)*block;
        cork.lerp(hand,lift);
        cork.y+=lift*(1-lift)*3.49F*block;
        if(t>LAND)cork.y+=.91F;
        var last=tip;
        float slack=1.1F+released*(t<BITE?6.2F:.4F);
        for(int j=1;j<=18;j++){
            float u=j/18F;
            var pt=new Vector3f(tip).lerp(cork,u);
            pt.y-=4*u*(1-u)*slack;
            pt.x+=u*(1-u)*2.2F*Mth.sin(u*3+.21F*t);
            strand(last,pt,.117F,0xff3b2b24);
            strand(new Vector3f(last).add(0,.1F,0),new Vector3f(pt).add(0,.1F,0),.062F,0xffd6bd92);
            last=pt;
        }
        box(cork,.6F,0,0,0,1.94F,1.37F,1.94F,0xffe94721);
        box(cork,.6F,0,-1.26F,0,1.66F,1.35F,1.66F,0xfffff5cd);
        box(cork,.6F,0,.89F,0,.65F,1.5F,.65F,0xff2a2023);
        if(type!=0 && t>=BITE+6 && t<CAST-6)catchFish(cork,t,type==1);
    }

    /** A three-link spine. Rotate about each joint, including the fork,
     * so the tail stays attached even on the fastest part of the lift. */
    private void catchFish(Vector3f cork,float t,boolean cod){
        float struggle=.2F+.8F*(1-ramp(t,LAND+3,LAND+18));
        float angle=.45F+.78F*Mth.sin(t*.33F);
        float tilt=.16F+.5F*struggle*Mth.sin(t*.79F);
        float spine=tilt+.56F*struggle*Mth.sin(t*.79F-.97F);
        float wave=spine+.6F*struggle*Mth.sin(t*.79F-1.6F);
        var head=new Vector3f(cork).add(0,-1.72F,0);
        var neck=joint(head,angle,tilt,3);
        var tail=joint(neck,angle,spine,4);
        int back=cod?0xff7a5130:0xff325458,skin=cod?0xffbf8751:0xffbd3935;
        int scale=cod?0xffebbb7c:0xffff7361;
        int fin=cod?0xff986537:0xff5a8a78;
        int glint=0xffffebc6;
        segment(head,angle,tilt,0,-1.8F,0,2.7F,3,3.8F,skin);
        segment(head,angle,tilt,0,-.63F,-.51F,2.1F,1.4F,2.36F,scale);
        segment(head,angle,tilt,0,-1.95F,1.52F,2.6F,2.75F,1.2F,back);
        segment(head,angle,tilt,0,-1.56F,-1.67F,2.52F,2.53F,1.12F,glint);
        segment(neck,angle,spine,0,-1.05F,0,2.78F,3.34F,3.98F,scale);
        segment(neck,angle,spine,0,-1.5F,1.72F,2.55F,3.82F,1.08F,back);
        segment(neck,angle,spine,0,-1.05F,-1.79F,2.52F,3,1.03F,glint);
        segment(neck,angle,spine,0,-1.49F,2.33F,.64F,1.87F,1.52F,fin);
        segment(neck,angle,spine,0,-3.34F,0,1.84F,2.32F,2.48F,skin);
        segment(neck,angle,spine,0,-3.54F,1.17F,1.76F,1.93F,.64F,back);
        segment(tail,angle,wave,0,-.87F,0,1.18F,2.42F,2.62F,fin);
        for(int d=-1;d<=1;d+=2){
            segment(head,angle,tilt,d*1.32F,-1.22F,-.51F,.36F,1.04F,1.09F,glint);
            segment(head,angle,tilt,d*1.51F,-1.19F,-.49F,.21F,.76F,.68F,0xff111d23);
            segment(head,angle,tilt,d*1.35F,-2.36F,.17F,.32F,.7F,2.98F,back);
            segment(neck,angle,spine,d*1.39F,-.93F,.56F,.21F,2.59F,1.22F,skin);
            segment(neck,angle,spine,d*1.53F,-1.34F,1,.2F,.62F,.58F,glint);
            segment(neck,angle,spine,d*1.71F,-1.47F,-.98F,.9F,1.86F,1.37F,fin);
            segment(tail,angle,wave,0,-1.92F,d*1.44F,.84F,1.61F,1.76F,skin);
            segment(tail,angle,wave,0,-2.65F,d*1.88F,.68F,.82F,1.26F,back);
        }
    }

    private static Vector3f joint(Vector3f root,float yaw,float lean,float length){
        return new Vector3f(0,-length,0).rotateZ(lean).rotateY(yaw).add(root);
    }

    private void segment(Vector3f root,float angle,float lean,float x,float y,float z,float w,float h,float d,int color){
        var a=new Vector3f[8];
        for(int k=0;k<8;k++){
            a[k]=new Vector3f(x+((k&1)-.5F)*w,y+((k>>1&1)-.5F)*h,z+((k>>2&1)-.5F)*d)
                .rotateZ(lean).rotateY(angle).add(root);
        }
        faces(a,color);
    }

    private void box(Vector3f root,float angle,float x,float y,float z,float w,float h,float d,int color){
        segment(root,angle,0,x,y,z,w,h,d,color);
    }

    private void faces(Vector3f[] a,int color){
        quad(a[0],a[2],a[3],a[1],color);
        quad(a[4],a[5],a[7],a[6],color);
        quad(a[0],a[1],a[5],a[4],color);
        quad(a[2],a[6],a[7],a[3],color);
        quad(a[0],a[4],a[6],a[2],color);
        quad(a[1],a[3],a[7],a[5],color);
    }

    private void strand(Vector3f a,Vector3f b,float r,int tint){
        var direction=new Vector3f(b).sub(a);
        if(direction.lengthSquared()<.0001F)return;
        var across=new Vector3f(direction).cross(0,1,0);
        if(across.lengthSquared()<.001F)across.set(1,0,0);
        across.normalize(r);
        var cross=new Vector3f(direction).cross(across).normalize(r);
        strip(a,b,across,tint);
        strip(a,b,cross,tint);
    }
    private void strip(Vector3f a,Vector3f b,Vector3f span,int tint){
        var u=new Vector3f(a).add(span);
        var v=new Vector3f(b).add(span);
        var w=new Vector3f(b).sub(span);
        var x=new Vector3f(a).sub(span);
        quad(u,v,w,x,tint);
        quad(x,w,v,u,tint);
    }
    private void quad(Vector3f a,Vector3f b,Vector3f c,Vector3f d,int color){
        point(a,color);point(b,color);point(c,color);point(d,color);
    }
    private void point(Vector3f p,int color){
        ink.addVertex(pose,p.x,p.y,p.z).setColor(color).setUv(.5F,.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
}
