package dev.wildercord.client.auraworld;

import com.google.gson.JsonArray;
import java.io.IOException;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A tailored piece joins two independent, chamfered sections. Bake the
 * eight flanks and three strips at each end once, in the same vertex
 * format as the original combat rig. */
final class MasterCarving {
    private MasterCarving() {}

    private static final int[] SIDE={0,2,1,3};
    private static final float[] EDGE={0,.21F,.79F,1};

    static float[] bake(JsonArray cube,Vector3f center,float height,Quaternionf rotation) throws IOException {
        var low=ring(cube,34,center,-height*.5F,rotation,false);
        var high=ring(cube,41,center,height*.5F,rotation,false);
        float[] mesh=new float[14*MasterRig.QUAD];
        for(int i=0;i<8;i++){
            int n=(i+1)&7;
            // A stitched motif stays on the broad face. The seam takes
            // the darker selvage from the following side.
            panel(cube,mesh,i,SIDE[n/2],0,0,(i&1)==0?1:.18F,1,
                    low[i],high[i],high[n],low[n]);
        }
        for(int i=0;i<3;i++){
            int a=(8-i)&7,b=7-i,c=i+2,d=i+1;
            panel(cube,mesh,8+i,4,0,EDGE[i],1,EDGE[i+1],high[a],high[b],high[c],high[d]);
            panel(cube,mesh,11+i,5,0,1-EDGE[i+1],1,1-EDGE[i],low[b],low[a],low[d],low[c]);
        }
        return mesh;
    }

    /**
     * At a distance only the narrow bevels can disappear. Keep both ends
     * of the taper, the fabric grain, the tilt of the edges and all six
     * charts. A box around the whole panel loses the cut of the cloth.
     */
    static float[] distant(JsonArray cube,Vector3f center,float height,Quaternionf rotation) throws IOException {
        var low=ring(cube,34,center,-height*.5F,rotation,true);
        var high=ring(cube,41,center,height*.5F,rotation,true);
        float[] mesh=new float[6*MasterRig.QUAD];
        for(int i=0;i<4;i++){
            int n=(i+1)&3;
            panel(cube,mesh,i,SIDE[i],0,0,1,1,low[i],high[i],high[n],low[n]);
        }
        panel(cube,mesh,4,4,0,0,1,1,high[0],high[3],high[2],high[1]);
        panel(cube,mesh,5,5,0,0,1,1,low[3],low[0],low[1],low[2]);
        return mesh;
    }

    private static Vector3f[] ring(JsonArray values,int i,Vector3f center,float y,
                                   Quaternionf turn,boolean distant) throws IOException {
        float x=values.get(i).getAsFloat(),z=values.get(i+1).getAsFloat();
        float w=values.get(i+2).getAsFloat()*.5F,d=values.get(i+3).getAsFloat()*.5F;
        float r=values.get(i+4).getAsFloat();
        float rise=values.get(i+5).getAsFloat(),fall=values.get(i+6).getAsFloat();
        if(!(w>r && d>r && r>0 && Float.isFinite(x+y+z+w+d+rise+fall)))
            throw new IOException("Invalid Swordmaster section");
        // Split the silhouette error between the broad sides and the
        // diagonal corner. Each side recedes by r / (2 + sqrt(2)).
        float u=w-r*.29289322F,v=d-r*.29289322F;
        var section=distant ? new Vector3f[]{
            new Vector3f(-u,0,-v),new Vector3f(u,0,-v),new Vector3f(u,0,v),new Vector3f(-u,0,v)
        } : new Vector3f[]{
            new Vector3f(r-w,0,-d),new Vector3f(w-r,0,-d),new Vector3f(w,0,r-d),new Vector3f(w,0,d-r),
            new Vector3f(w-r,0,d),new Vector3f(r-w,0,d),new Vector3f(-w,0,d-r),new Vector3f(-w,0,r-d)
        };
        for(var p:section)p.add(x,y+rise*p.x+fall*p.z,z).rotate(turn).add(center);
        return section;
    }

    private static void panel(JsonArray values,float[] mesh,int index,int chart,
                              float left,float base,float right,float top,
                              Vector3f a,Vector3f b,Vector3f c,Vector3f d) throws IOException {
        int k=10+chart*4;
        float x=values.get(k).getAsInt(),y=values.get(k+1).getAsInt();
        float w=values.get(k+2).getAsInt(),h=values.get(k+3).getAsInt();
        if(x<0 || y<0 || w<1 || h<1 || x+w>512 || y+h>512)throw new IOException("Invalid fitting UV");
        int offset=index*MasterRig.QUAD;
        float u=(x+.02F)/512,v=(y+.02F)/512,du=(w-.04F)/512,dv=(h-.04F)/512;
        vertex(mesh,offset,   a,u+left*du,v+(1-base)*dv);
        vertex(mesh,offset+5, b,u+left*du,v+(1-top)*dv);
        vertex(mesh,offset+10,c,u+right*du,v+(1-top)*dv);
        vertex(mesh,offset+15,d,u+right*du,v+(1-base)*dv);
        var normal=new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
        if(!normal.isFinite())throw new IOException("Degenerate tailoring panel");
        mesh[offset+20]=normal.x;
        mesh[offset+21]=normal.y;
        mesh[offset+22]=normal.z;
    }

    private static void vertex(float[] mesh,int k,Vector3f p,float u,float v){
        mesh[k]=p.x;
        mesh[k+1]=p.y;
        mesh[k+2]=p.z;
        mesh[k+3]=u;
        mesh[k+4]=v;
    }
}
