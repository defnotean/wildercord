package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SwordMesh;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A forged sword in the hand's local frame. A blade runs down -Z, the
 * cutting edge is on the Y axis and the bevel comes out of the X axis.
 * Lengths and the contact solver both use model pixels (16 per block). */
record MasterBlade(float[] weapon, float[] edge, float[] points, float reach, SwordMesh mesh, Identifier atlas) {
    private static final Identifier ATLAS=Wildercord.id("textures/entity/master_rig/armory.png");
    private static final Identifier HONED=Wildercord.id("textures/entity/master_rig/honed.png");
    private static final Identifier MIST=Wildercord.id("textures/entity/aura/haze.png");
    private static final int QUAD=4*5+3;
    static final Map<String,MasterBlade> ARSENAL=read();

    private static Map<String,MasterBlade> read() {
        var models=new HashMap<String,MasterBlade>();
        SwordMesh.SCHOOL.forEach((name,mesh)->models.put(name,bake(mesh,HONED)));
        return Map.copyOf(models);
    }

    /** Bake the solid pass and the luminous inlay from the common blade. */
    static MasterBlade bake(SwordMesh mesh) { return bake(mesh,ATLAS); }

    private static MasterBlade bake(SwordMesh mesh,Identifier sheet) {
        int row=mesh.row();
        float[] xyz=mesh.positions();
        var skin=new float[mesh.faceCount()*QUAD];
        var hot=new float[skin.length];
        int count=0,lit=0;
        var across=new Vector3f();
        var along=new Vector3f();
        for(int f=0;f<mesh.faceCount();f++) {
            int material=mesh.material(f);
            int base=count;
            for(int c=0;c<4;c++) {
                int id=mesh.point(f,c)*3;
                skin[count++]=xyz[id];
                skin[count++]=xyz[id+1];
                skin[count++]=xyz[id+2];
                skin[count++]=(material*32+(c==1 || c==2?30.5F:1.5F))/512;
                // A tooth, facet or inlay does not reset the highlights at
                // its boundary. Sample at the vertex's physical blade height.
                skin[count++]=sheet==HONED
                    ?(row*256+192.5F-4*xyz[id+1])/4096F
                    :(row*32+(c<=1?30.5F:1.5F))/512;
            }
            across.set(skin[base+5]-skin[base],skin[base+6]-skin[base+1],skin[base+7]-skin[base+2]);
            along.set(skin[base+15]-skin[base],skin[base+16]-skin[base+1],skin[base+17]-skin[base+2]);
            across.cross(along);
            if(across.lengthSquared()<1E-12F) {
                count=base;
                continue;
            }
            across.normalize();
            skin[count++]=across.x;
            skin[count++]=across.y;
            skin[count++]=across.z;
            if(material>=8 && material<=10) {
                System.arraycopy(skin,base,hot,lit,QUAD);
                lit+=QUAD;
            }
        }
        return new MasterBlade(Arrays.copyOf(skin,count),Arrays.copyOf(hot,lit),xyz,mesh.reach(),mesh,sheet);
    }

    float lowest(Matrix4f grip) { return mesh.lowest(grip); }
    Matrix4f contact(Matrix4f grip) { return mesh.contact(grip); }

    void submit(PoseStack stack,SubmitNodeCollector collector,Matrix4f joint,int order,int color,int light,int overlay) {
        if((color>>>24)<4 || Math.abs(joint.determinant3x3())<1E-6F) return;
        var type=order==1?RenderTypes.eyes(atlas)
            :(color>>>24)==255?RenderTypes.entityCutout(atlas):RenderTypes.entityTranslucent(atlas);
        boolean mirror=stack.last().pose().determinant3x3()*joint.determinant3x3()<0;
        collector.order(order).submitCustomGeometry(stack,type,(pose,buffer)->
            emit(order==1?edge:weapon,pose,buffer,joint,mirror,color,light,overlay));
    }

    /** The preview is the actual faceted model. Silvered ridges and a
     * translucent fuller keep the blade readable on bright and dark ground. */
    void intent(PoseStack stack,SubmitNodeCollector collector,Matrix4f grip,int hue,int silver,float alpha,Vector3f observer) {
        if(alpha<=.012F) return;
        var type=RenderTypes.entityTranslucentEmissive(MIST);
        boolean mirror=stack.last().pose().determinant3x3()*grip.determinant3x3()<0;
        collector.order(2).submitCustomGeometry(stack,type,(pose,buffer)->{
            var vertex=new Vector3f();
            var normal=new Vector3f();
            var transform=grip.normal(new Matrix3f());
            int[] tints=new int[SwordMesh.MATERIALS];
            for(int i=0;i<tints.length;i++) {
                boolean rim=i==3 || i==9 || i==6 || i==14;
                boolean core=i==8 || i==10 || i==12;
                float opacity=rim?1:core?.84F:i==0 || i==7?.36F:.56F;
                int rgb=rim?silver:core?0xffffff:hue;
                tints[i]=Math.clamp(Math.round(255*opacity*alpha),0,255)<<24 | (rgb&0xffffff);
            }
            for(int q=0;q<weapon.length;q+=QUAD) {
                normal.set(weapon[q+20],weapon[q+21],weapon[q+22]);
                transform.transform(normal).normalize();
                int color=tints[(int)(weapon[q+3]*SwordMesh.MATERIALS)];
                for(int c=0;c<4;c++) {
                    int k=q+5*(mirror?3-c:c);
                    grip.transformPosition(weapon[k],weapon[k+1],weapon[k+2],vertex);
                    float f=veil(vertex,observer);
                    int mist=(Math.round((color>>>24)*f)<<24)|(color&0xffffff);
                    buffer.addVertex(pose,vertex.x,vertex.y,vertex.z).setColor(mist)
                        .setUv(.5F,.5F).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .setLight(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT).setNormal(pose,normal.x,normal.y,normal.z);
                }
            }
        });
    }

    /** Fade where a future edge would cross the eye. This is purely
     * local to the spectator. Keep the distant half of a thrust visible. */
    static float veil(Vector3f point,Vector3f observer) {
        float t=Math.clamp((point.distance(observer)-8)/19,0,1);
        return t*t*(3-2*t);
    }

    private static void emit(float[] data,PoseStack.Pose pose,VertexConsumer buffer,Matrix4f joint,
                             boolean mirror,int color,int light,int overlay) {
        var vertex=new Vector3f();
        var normal=new Vector3f();
        var transform=joint.normal(new Matrix3f());
        for(int q=0;q<data.length;q+=QUAD) {
            normal.set(data[q+20],data[q+21],data[q+22]);
            transform.transform(normal).normalize();
            for(int c=0;c<4;c++) {
                int k=q+5*(mirror?3-c:c);
                joint.transformPosition(data[k],data[k+1],data[k+2],vertex);
                buffer.addVertex(pose,vertex.x,vertex.y,vertex.z).setColor(color)
                    .setUv(data[k+3],data[k+4]).setOverlay(overlay).setLight(light)
                    .setNormal(pose,normal.x,normal.y,normal.z);
            }
        }
    }
}
