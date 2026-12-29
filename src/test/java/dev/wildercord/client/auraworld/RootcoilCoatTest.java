package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.SerpentSpine;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RootcoilCoatTest {
    private static float[] points(double[][] chain) {
        float[] p=new float[chain.length*3];
        for(int i=0;i<chain.length;i++)
            for(int j=0;j<3;j++)p[i*3+j]=(float)chain[i][j];
        return p;
    }

    private static void frame(float[] p) {
        int n=p.length/3;
        var side=SerpentRenderer.frames(p,n);
        for(int i=0;i<n;i++) {
            int a=Math.max(0,i-1)*3,b=Math.min(n-1,i+1)*3;
            var t=new Vector3f(p[a]-p[b],p[a+1]-p[b+1],p[a+2]-p[b+2]);
            if(t.length()<1.e-6F)t.set(0,0,1);
            t.normalize();
            var s=new Vector3f(side[i]);
            assertEquals(1,s.length(),.00001,"frame length "+i);
            assertEquals(0,s.dot(t),.00001,"frame tangent "+i);
            if(i>=SerpentSpine.neckJoints() && Math.abs(t.y)<.329F)
                assertTrue(s.cross(t).y>.94F,"upper scales turned under joint "+i);
        }
    }

    @Test void leavesStayUppermostOnTheGroundAfterTheClimb() {
        frame(points(SerpentSpine.coiled()));
        for(int i=0;i<=24;i++)
            frame(points(SerpentSpine.uncoil(i/24F,new double[]{0,.12,5.5})));
        // A compact turn exiting the helix and a repeated joint at
        // the tip still leave a finite, orthogonal frame.
        float[] bent=new float[SerpentSpine.JOINTS*3];
        for(int i=0;i<SerpentSpine.JOINTS;i++){
            double a=i*.71;
            bent[i*3]=(float)Math.sin(a);
            bent[i*3+1]=Math.max(0,(i-24)*.58F);
            bent[i*3+2]=(float)Math.cos(a);
        }
        System.arraycopy(bent,bent.length-6,bent,bent.length-3,3);
        frame(bent);
        for(int i=0;i<SerpentSpine.JOINTS;i++){
            bent[i*3]=bent[i*3+2]=0;
            bent[i*3+1]=i;
        }
        frame(bent);
    }

    @Test void visibleSurfaceFacesAwayFromTheSpine() {
        var state=new SerpentRenderState();
        state.joints=new float[3*SerpentSpine.JOINTS];
        state.lights=new int[SerpentSpine.JOINTS];
        for(int i=0;i<SerpentSpine.JOINTS;i++)state.joints[3*i+2]=(float)(i*SerpentSpine.SEG);
        var side=SerpentRenderer.frames(state.joints,SerpentSpine.JOINTS);
        var capture=new Surface();
        SerpentRenderer.body(state,side,new PoseStack().last(),capture,0);
        assertEquals(8*4*(SerpentSpine.JOINTS-1),capture.vertices);
    }

    private static final class Surface implements VertexConsumer {
        final Vector3f[] corners={new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f()};
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z) {
            corners[vertices++%4].set(x,y,z);
            return this;
        }
        @Override public VertexConsumer setNormal(float x,float y,float z) {
            if(vertices%4==0){
                var u=new Vector3f(corners[2]).sub(corners[0]);
                var v=new Vector3f(corners[3]).sub(corners[1]);
                assertTrue(u.cross(v).dot(x,y,z)>0,"inward face "+vertices/4);
            }
            return this;
        }
        @Override public VertexConsumer setColor(int color){return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }
}
