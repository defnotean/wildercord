package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The only melee contact surface is the swept steel. Every corner comes
 * from the same indexed vertices used to draw this school's blade. Each
 * strip of the stroke joins corresponding edges between two consecutive
 * poses, never the convex hull of the whole arc. Open forks stay open.
 *
 * All math here stays relative to the entity. Keep the world coordinates
 * in doubles until after subtracting the master, even near the world border.
 */
public final class BladeSweep {
    private final float[] steel;
    private final int[] faces;
    private final List<Matrix4f> frames;
    private final float radius;

    public BladeSweep(SwordMesh blade,List<Matrix4f> frames,float scale) {
        if(frames.isEmpty() || !Float.isFinite(scale) || scale<=0) throw new IllegalArgumentException();
        this.steel=blade.vertices();
        this.faces=blade.steel();
        this.frames=List.copyOf(frames);
        radius=scale*(blade.reach()+48)/16;
    }

    /** A cutting bone of a Bedrock rig with its own indexed geometry. */
    BladeSweep(float[] points,int[] indices,List<Matrix4f> frames,float radius) {
        if(frames.isEmpty() || points.length==0 || indices.length==0 || !(radius>0))
            throw new IllegalArgumentException("Empty weapon sweep");
        this.steel=points;
        this.faces=indices;
        this.frames=List.copyOf(frames);
        this.radius=radius;
    }

    public boolean hits(Vec3 foot,AABB target) {
        Vec3 offset=target.getCenter().subtract(foot);
        float w=(float)target.getXsize()*.5F,h=(float)target.getYsize()*.5F,d=(float)target.getZsize()*.5F;
        if(!Double.isFinite(offset.lengthSqr()+w+h+d) || Math.abs(offset.x)>w+radius
                || Math.abs(offset.z)>d+radius || Math.abs(offset.y)>h+radius) return false;
        var half=new Box(w,h,d);
        float[] prior=null,now=new float[steel.length];
        for(var joint:frames) {
            float a=joint.m30()-(float)offset.x,b=joint.m31()-(float)offset.y,c=joint.m32()-(float)offset.z;
            for(int i=0;i<steel.length;i+=3) {
                float x=steel[i],y=steel[i+1],z=steel[i+2];
                now[i]=joint.m00()*x+joint.m10()*y+joint.m20()*z+a;
                now[i+1]=joint.m01()*x+joint.m11()*y+joint.m21()*z+b;
                now[i+2]=joint.m02()*x+joint.m12()*y+joint.m22()*z+c;
            }
            for(int f=0;f<faces.length;f+=4) {
                int p=faces[f],q=faces[f+1],r=faces[f+2],s=faces[f+3];
                if(half.triangle(now,p,now,q,now,r) || (s!=r && half.triangle(now,p,now,r,now,s))) return true;
                if(prior!=null && (half.strip(prior,now,p,q) || half.strip(prior,now,q,r)
                        || (s!=r && half.strip(prior,now,r,s)) || half.strip(prior,now,s,p))) return true;
            }
            float[] reuse=prior;
            prior=now;
            now=reuse==null?new float[steel.length]:reuse;
        }
        return false;
    }

    /** The three box normals, triangle plane, and nine edge cross products
     * form the separating axes for an axis-aligned box and a triangle. */
    private record Box(float x,float y,float z) {
        boolean strip(float[] a,float[] b,int u,int v) {
            return triangle(a,u,a,v,b,v) || triangle(a,u,b,v,b,u);
        }

        boolean triangle(float[] a,int i,float[] b,int j,float[] c,int k) {
            float ax=a[i],bx=b[j],cx=c[k];
            if((ax>x && bx>x && cx>x) || (ax< -x && bx< -x && cx< -x)) return false;
            float ay=a[i+1],by=b[j+1],cy=c[k+1];
            if((ay>y && by>y && cy>y) || (ay< -y && by< -y && cy< -y)) return false;
            float az=a[i+2],bz=b[j+2],cz=c[k+2];
            if((az>z && bz>z && cz>z) || (az< -z && bz< -z && cz< -z)) return false;
            float ux=bx-ax,uy=by-ay,uz=bz-az,vx=cx-ax,vy=cy-ay,vz=cz-az;
            float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
            if(Math.abs(nx*ax+ny*ay+nz*az)>x*Math.abs(nx)+y*Math.abs(ny)+z*Math.abs(nz)+1E-7F) return false;
            return !outside(ux,uy,uz,ax,ay,az,cx,cy,cz)
                && !outside(vx,vy,vz,ax,ay,az,bx,by,bz)
                && !outside(cx-bx,cy-by,cz-bz,bx,by,bz,ax,ay,az);
        }

        private boolean outside(float u,float v,float w,float a,float b,float c,float p,float q,float r) {
            // Both ends of the tested edge have identical projection.
            return apart(v*c-w*b,v*r-w*q,z*Math.abs(v)+y*Math.abs(w))
                || apart(w*a-u*c,w*p-u*r,x*Math.abs(w)+z*Math.abs(u))
                || apart(u*b-v*a,u*q-v*p,y*Math.abs(u)+x*Math.abs(v));
        }

        private static boolean apart(float a,float b,float radius) {
            return a>radius && b>radius || a< -radius && b< -radius;
        }
    }
}
