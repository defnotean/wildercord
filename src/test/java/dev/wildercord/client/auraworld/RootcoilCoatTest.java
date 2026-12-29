package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.aura.world.SerpentSpine;
import dev.wildercord.aura.world.SerpentRules;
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

    @Test void rearedBendsDoNotMoveTheFangsOrRollTheBellyOutOfSight() {
        int tell=17;
        var lift=SerpentSpine.pose(SerpentRules.HOOD_SPRAY,tell-.01F,tell);
        var spit=SerpentSpine.pose(SerpentRules.HOOD_SPRAY,tell,tell);
        assertArrayEquals(new double[]{-.42,4.6,.73},lift.neck()[0],1e-8);
        assertArrayEquals(new double[]{0,3.4,2.4},spit.neck()[0],1e-8);
        assertEquals(1,lift.pitch());
        assertEquals(.86,lift.jaw());
        assertEquals(20,spit.pitch());
        assertEquals(1,spit.jaw());
        var lifted=SerpentSpine.neck(lift.neck());
        assertTrue(lifted[1][0]<-.70 && lifted[lifted.length-3][0]>.85);
        for(int step=0;step<=40;step++) {
            var path=SerpentSpine.blend(lift.neck(),spit.neck(),step/40.);
            var neck=SerpentSpine.neck(path);
            int n=neck.length;
            assertArrayEquals(path[0],neck[0],1e-8);
            assertArrayEquals(new double[]{0,.75,-1.4},neck[n-1],1e-8);
            for(int yaw=-180;yaw<180;yaw+=30) {
                var state=new SerpentRenderState();
                state.lights=new int[n];
                double[][] world=new double[n][];
                for(int i=0;i<n;i++)world[i]=SerpentSpine.toWorld(neck[i],yaw);
                state.joints=points(world);
                double a=Math.toRadians(yaw);
                state.headX=(float)-Math.sin(a);
                state.headZ=(float)Math.cos(a);
                var sides=SerpentRenderer.frames(state.joints,n);
                SerpentRenderer.liftNeck(state,sides);
                for(int i=1;i<n-1;i++){
                    var s=new Vector3f(sides[i]);
                    var t=new Vector3f((float)(world[i-1][0]-world[i+1][0]),
                        (float)(world[i-1][1]-world[i+1][1]),(float)(world[i-1][2]-world[i+1][2])).normalize();
                    assertEquals(1,s.length(),1.e-5);
                    assertEquals(0,s.dot(t),1.e-5);
                    if(i<=n-4 && t.y>.69F)
                        assertTrue(s.cross(t).dot(state.headX,0,state.headZ)<-.60F,"belly rolled "+step+" at "+i);
                }
                var mesh=new Surface();
                SerpentRenderer.body(state,sides,new PoseStack().last(),mesh,0);
                assertEquals(8*4*(n-1),mesh.vertices);
            }
        }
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
