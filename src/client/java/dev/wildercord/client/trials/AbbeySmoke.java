package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A fine trail of incense leaves the outer vent of the hanging censer.
 * Work in the cleric's frame so that a rising wisp keeps its own vertical
 * even when the three chains tip the bowl. */
public final class AbbeySmoke {
    private static final Identifier HAZE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int PUFFS=17;

    private AbbeySmoke(){}

    @FunctionalInterface
    interface Plume {
        void put(float x,float y,float z,float radius,int alpha);
    }

    static float strength(double distanceSq){
        return Math.clamp((float)((256-distanceSq)/192),0F,1F);
    }

    static Vector3f face(Matrix4f head,float yaw,float pitch){
        // Same final gaze applied by BedrockGeoRig.resident. The circle
        // includes the eyes, brows and lips of all four local faces.
        return head.rotateY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(-pitch))
            .transformPosition(new Vector3f(0,3.15F,-3.54F));
    }

    static Vector3f vent(Matrix4f censer){
        // The outer cut-out in the lid sits between the two front chains.
        return censer.transformPosition(new Vector3f(-1.164F,-8.236F,-.841F));
    }

    static float clearance(Vector3f eye,Vector3f face,float x,float y,float z,float radius){
        // Put the two sight lines at the same distance from the viewer.
        // Allow for the diagonal of a wisp as well as the whole expression.
        // Suppress the trail entirely if the camera enters either volume.
        float length=eye.distance(x,y,z);
        float reach=eye.distance(face);
        if(length<4*radius || reach<8)return 0;
        float scale=reach/length;
        float apart=face.distance(eye.x+(x-eye.x)*scale,eye.y+(y-eye.y)*scale,eye.z+(z-eye.z)*scale);
        float gap=apart-4.07F-1.53F*radius*scale;
        return Math.clamp(gap*.6F,0F,1F);
    }

    static void trail(Vector3f vent,Vector3f face,Vector3f eye,float ticks,float speed,
                      float visibility,Plume out){
        float wind=Math.clamp(speed*3F,0F,1F);
        float rhythm=.057F*ticks;
        float phase=ticks%37/37;
        for(int i=0;i<PUFFS;i++){
            float f=(phase+i/(float)PUFFS)%1;
            float y=vent.y+10.54F*f;
            float wave=(float)Math.sin(10.31F*f-rhythm);
            float x=vent.x-(6.89F-1.324F*f)*f+(.317F+.963F*f)*wave*Math.min(1,6*f);
            float z=vent.z+f*(wind*3.27F+.73F*(float)Math.sin(6.78F*f-rhythm*.63F));
            float radius=.373F+.488F*f;
            float bloom=.87F+.13F*(float)Math.cos(16.7F*f-rhythm);
            float alpha=151*visibility*bloom*Math.min(1,12*f)*(1-f*f);
            alpha*=clearance(eye,face,x,y,z,radius);
            if(alpha>=5)out.put(x,y,z,radius,(int)alpha);
        }
    }

    public static void draw(PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig mesh,
                            String base,float age,String clip,float seconds,float weight,
                            float yaw,float pitch,float ticks,float speed,double distanceSq,int light){
        float visibility=strength(distanceSq);
        if(!(visibility>0))return;
        var bowl=mesh.optionalSocket("censer",base,age,clip,seconds,weight);
        if(bowl==null)return;
        var head=mesh.optionalSocket("head",base,age,clip,seconds,weight);
        if(head==null)return;
        var eye=new Matrix4f(stack.last().pose()).invert().getTranslation(new Vector3f());
        var source=vent(bowl);
        var expression=face(head,yaw,pitch);
        float length=(float)Math.hypot(eye.x-source.x,eye.z-source.z);
        if(!(length>.01F))return;
        float rightX=(source.z-eye.z)/length,rightZ=(eye.x-source.x)/length;
        sink.order(2).submitCustomGeometry(stack,RenderTypes.entityTranslucent(HAZE),(pose,ink)->
            trail(source,expression,eye,ticks,speed,visibility,(x,y,z,radius,alpha)->{
                int color=alpha<<24 | 0xffeddd;
                float dx=radius*rightX,dz=radius*rightZ;
                point(pose,ink,x+dx,y+radius,z+dz,color,light);
                point(pose,ink,x+dx,y-radius,z+dz,color,light);
                point(pose,ink,x-dx,y-radius,z-dz,color,light);
                point(pose,ink,x-dx,y+radius,z-dz,color,light);
            }));
    }

    private static void point(PoseStack.Pose pose,VertexConsumer ink,
                              float x,float y,float z,int color,int light){
        ink.addVertex(pose,x,y,z).setColor(color).setUv(.5F,.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
}
