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
        if(type!=0 && t>=BITE+6 && t<CAST-6){
            float flap=Mth.sin(1.34F*t),turn=.68F*Mth.sin(.65F*t)+.17F;
            int back=type==1?0xff936338:0xff456b68;
            int side=type==1?0xffd8ac74:0xffe56055;
            var body=new Vector3f(cork).add(.3F*flap,-5,0);
            box(body,turn,0,.7F,0,2.93F,5.4F,4.61F,side);
            box(body,turn,0,1.2F,1.8F,2.61F,5.44F,1.8F,back);
            box(body,turn,0,1.1F,-2,2.5F,5.29F,1.19F,0xffffe2ab);
            box(body,turn,0,-2.46F,.24F,1.87F,2.72F,2.61F,back);
            box(body,turn,flap*1.34F,-4.17F,.34F,1.07F,1.84F,4.37F,side);
            for(int d=-1;d<=1;d+=2){
                box(body,turn,d*1.56F,2.19F,-.63F,.36F,.96F,.91F,0xff172028);
                box(body,turn,d*2,-.88F,-.31F,1.11F,1.44F,1.76F,back);
            }
        }
    }

    private void box(Vector3f root,float angle,float x,float y,float z,float w,float h,float d,int color){
        var a=new Vector3f[8];
        for(int k=0;k<8;k++){
            a[k]=new Vector3f(x+((k&1)-.5F)*w,y+((k>>1&1)-.5F)*h,z+((k>>2&1)-.5F)*d)
                .rotateY(angle).add(root);
        }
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
