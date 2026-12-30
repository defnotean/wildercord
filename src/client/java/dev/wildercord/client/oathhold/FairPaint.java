package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

/** One batch for an entire pitch. The x axis goes right as you face the
 * window, y up and z toward the house. Coordinates are in blocks. */
final class FairPaint {
    private final PoseStack.Pose pose;
    private final VertexConsumer ink;
    private final boolean cull;
    private boolean preserveFace;
    // Reversing one axis reverses triangle winding. On painted relief,
    // the game's two-sided lighting would darken the reflected half.
    // Most scenery faces +Z. Hand-held props and faces are modelled
    // facing -Z, like a player's eyes. Keep that side in the key light.
    private boolean towardsCamera;
    void faceLight(boolean toward){towardsCamera=toward;}
    void preserveFaces(){preserveFace=true;}
    private boolean reversed(){return preserveFace && mat.determinant3x3()<0;}
    private int light=LightCoordsUtil.FULL_BRIGHT;
    private final Matrix4fStack mat=new Matrix4fStack(20);
    private final Vector3f[] corners=new Vector3f[8];
    private final Vector3f across=new Vector3f(),up=new Vector3f(),along=new Vector3f();

    FairPaint(PoseStack.Pose pose,VertexConsumer ink){
        this(pose,ink,false);
    }
    FairPaint(PoseStack.Pose pose,VertexConsumer ink,boolean cull){
        this.pose=pose;this.ink=ink;this.cull=cull;
        for(int i=0;i<8;i++)corners[i]=new Vector3f();
    }

    private int wash;
    /** Brass or enamel duotone, with dark cuts and a luminous rim. */
    void silhouette(int ink){wash=ink;}
    private int shade(int rgb){
        if(wash==0)return rgb|0xff000000;
        int tint=wash&0xffffff;
        int l=((rgb&255)+((rgb>>8)&255)*2+((rgb>>16)&255))/4;
        int shadow=(tint&255)<160?0x491128:0x1b1f6a;
        int color=l<54?shadow:l<=137?tone(shadow,256-(l-54)*3)+tone(tint,(l-54)*3):
            brighten(tint,Math.min(256,(l-137)*3));
        return (wash&0xff000000)|color;
    }
    void lit(int value){light=value;}
    void stallLight(boolean evening){
        light=evening?LightCoordsUtil.pack(12,3):LightCoordsUtil.pack(11,15);
    }

    FairPaint push(double x,double y,double z){
        mat.pushMatrix().translate((float)x,(float)y,(float)z);
        return this;
    }
    FairPaint scale(double s){mat.scale((float)s);return this;}
    FairPaint scale(double x,double y,double z){
        mat.scale((float)x,(float)y,(float)z);
        return this;
    }
    FairPaint yaw(double a){mat.rotateY((float)a);return this;}
    FairPaint rotate(org.joml.Quaternionfc q){mat.rotate(q);return this;}
    FairPaint lean(double a){mat.rotateZ((float)a);return this;}
    FairPaint tip(double a){mat.rotateX((float)a);return this;}
    void pop(){mat.popMatrix();}

    Vector3f pos(double x,double y,double z){
        return mat.transformPosition(new Vector3f((float)x,(float)y,(float)z));
    }

    void box(double x,double y,double z,double w,double h,double d,int color){
        float x0=(float)(x-w*.5),y0=(float)(y-h*.5),z0=(float)(z-d*.5);
        mat.transformPosition(corners[0].set(x0,y0,z0));
        mat.transformDirection(across.set((float)w,0,0));
        mat.transformDirection(up.set(0,(float)h,0));
        mat.transformDirection(along.set(0,0,(float)d));
        corners[1].set(corners[0]).add(across);
        corners[2].set(corners[0]).add(up);
        corners[3].set(corners[2]).add(across);
        for(int i=0;i<4;i++)corners[i+4].set(corners[i]).add(along);
        quad(4,5,7,6,towardsCamera?tone(color,164):color);
        quad(0,2,3,1,towardsCamera?color:tone(color,164));
        quad(0,1,5,4,tone(color,132));
        quad(2,6,7,3,brighten(color,38));
        quad(0,4,6,2,tone(color,218));
        quad(1,3,7,5,tone(color,188));
    }

    void thread(Vector3f a,Vector3f b,double radius,int color){
        along.set(b).sub(a);
        if(along.lengthSquared()<1e-7F)return;
        across.set(along).cross(0,1,0);
        if(across.lengthSquared()<1e-6F)across.set(1,0,0);
        across.normalize((float)radius);
        up.set(along).cross(across).normalize((float)radius);
        strip(a,b,across,color);
        strip(a,b,up,color);
    }
    /** A rule on a page or the rib of a scale model. Width is in the
     * model's own units, including when the page is tucked under an arm. */
    void stroke(double x,double y,double z,double u,double v,double d,double width,int color){
        Carving.rod(this,color,width,x,y,z,u,v,d);
    }
    /** For world-space cords with constant radius between moving endpoints. */
    void line(double x,double y,double z,double u,double v,double d,double radius,int color){
        thread(pos(x,y,z),pos(u,v,d),radius,color);
    }
    private void strip(Vector3f a,Vector3f b,Vector3f span,int color){
        corners[0].set(a).add(span);
        corners[1].set(b).add(span);
        corners[2].set(b).sub(span);
        corners[3].set(a).sub(span);
        quad(0,1,2,3,color);
        if(cull)quad(0,3,2,1,color);
    }

    private void quad(int a,int b,int c,int d,int color){
        if(reversed()){int old=a;a=c;c=old;}
        point(corners[a],color);point(corners[b],color);
        point(corners[c],color);point(corners[d],color);
    }
    /** One upward-facing rectangle. Reuse the corner vectors for
     * fine needlework laid flat against the fabric. */
    void patch(double x,double y,double z,double w,double depth,int c){
        float a=(float)(x-w*.5),b=(float)(x+w*.5),top=(float)(z-depth*.5),bottom=(float)(z+depth*.5);
        mat.transformPosition(corners[0].set(a,(float)y,top));
        mat.transformPosition(corners[1].set(a,(float)y,bottom));
        mat.transformPosition(corners[2].set(b,(float)y,bottom));
        mat.transformPosition(corners[3].set(b,(float)y,top));
        quad(0,1,2,3,c);
    }

    void panel(Vector3f a,Vector3f b,Vector3f c,Vector3f d,int color){
        if(reversed()){var old=a;a=c;c=old;}
        point(a,color);point(b,color);point(c,color);point(d,color);
    }

    /** A printed face in a separate texture pass. Share the exact
     * movement of the metal it is attached to. */
    void print(double width,double z,float u0,float v0,float u1,float v1){
        double r=width*.5;
        printed(pos(-r,-r,z),u0,v1);printed(pos(r,-r,z),u1,v1);
        printed(pos(r,r,z),u1,v0);printed(pos(-r,r,z),u0,v0);
    }
    private void printed(Vector3f p,float u,float v){
        ink.addVertex(pose,p.x,p.y,p.z).setColor(0xffffffff).setUv(u,v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
    private void point(Vector3f p,int color){
        ink.addVertex(pose,p.x,p.y,p.z).setColor(shade(color)).setUv(.5F,.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
    static int tone(int c,int k){
        return (((c&0xff00ff)*k>>8)&0xff00ff) | (((c&0x00ff00)*k>>8)&0x00ff00);
    }
    static int brighten(int c,int k){return 0xffffff-tone(0xffffff-c,256-k);}

    static double step(double t,double a,double b){
        double r=Math.clamp((t-a)/(b-a),0,1);
        return r*r*(3-2*r);
    }
    static double span(double t,double a,double b,double c,double d){
        return step(t,a,b)*(1-step(t,c,d));
    }
}
