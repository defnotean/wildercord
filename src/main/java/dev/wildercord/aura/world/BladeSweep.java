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
        this.faces=blade.weapon();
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
        return crosses(foot,target,target,new Box(target,target,false));
    }

    /** A witness on the rendered surface, including the interpolated
     * weapon socket. Parameter t runs from 0 to 1 inside this game tick. */
    public record Touch(Vec3 point,Vec3 socket,double t){}

    public @org.jspecify.annotations.Nullable Touch touch(Vec3 foot,AABB then,AABB now) {
        var half=new Box(then,now,true);
        return crosses(foot,then,now,half)?half.contact:null;
    }

    private boolean crosses(Vec3 foot,AABB then,AABB target,Box half){
        // Subtract world positions in double precision. Move BOTH
        // participants to the same instant, including a moving target
        // that ends the tick wholly on the other side of the blade.
        Vec3 begin=then.getCenter().subtract(foot);
        Vec3 end=target.getCenter().subtract(foot);
        if(!Double.isFinite(begin.lengthSqr()+end.lengthSqr()+half.x+half.y+half.z)
                || beyond(begin.x,end.x,half.x+radius) || beyond(begin.y,end.y,half.y+radius)
                || beyond(begin.z,end.z,half.z+radius))return false;
        float[] prior=null,now=new float[steel.length];
        for(int index=0;index<frames.size();index++) {
            var joint=frames.get(index);
            double u=frames.size()==1?1:(double)index/(frames.size()-1);
            if(half.precise)half.frame(now,foot,joint,u);
            float a=joint.m30()-(float)(begin.x+(end.x-begin.x)*u);
            float b=joint.m31()-(float)(begin.y+(end.y-begin.y)*u);
            float c=joint.m32()-(float)(begin.z+(end.z-begin.z)*u);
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

    private static boolean beyond(double a,double b,double radius){
        return a>radius && b>radius || a< -radius && b< -radius;
    }

    /** The three box normals, triangle plane, and nine edge cross products
     * form the separating axes for an axis-aligned box and a triangle. */
    private static final class Box {
        final float x,y,z;
        final boolean precise;
        final AABB start,end;
        double before,after;
        float[] latest;
        Vec3 socket,previous;
        Touch contact;
        Box(AABB a,AABB b,boolean precise){
            x=(float)(.5*Math.max(a.getXsize(),b.getXsize()));
            y=(float)(.5*Math.max(a.getYsize(),b.getYsize()));
            z=(float)(.5*Math.max(a.getZsize(),b.getZsize()));
            this.precise=precise;
            start=a;
            end=b;
        }
        void frame(float[] vertices,Vec3 foot,Matrix4f m,double u){
            latest=vertices;
            before=after;
            after=u;
            previous=socket;
            socket=foot.add(m.m30(),m.m31(),m.m32());
        }

        // Clip only SAT-positive triangles. Carry time along every edge.
        // A crouching head or a rising shoulder changes the corresponding
        // box plane at the same rate. Never combine two poses into one box.
        private record Sample(Vec3 relative,double t) {
            Sample mix(Sample b,double weight){
                return new Sample(relative.lerp(b.relative,weight),t+(b.t-t)*weight);
            }
        }
        private Sample sample(float[] v,int i){
            return new Sample(new Vec3(v[i],v[i+1],v[i+2]),v==latest?after:before);
        }
        private double inside(Sample p,int axis,int sign){
            var v=p.relative;
            double a,b,d;
            if(axis==0){a=start.getXsize();b=end.getXsize();d=v.x;}
            else if(axis==1){a=start.getYsize();b=end.getYsize();d=v.y;}
            else {a=start.getZsize();b=end.getZsize();d=v.z;}
            return .5*(a+(b-a)*p.t)-sign*d;
        }
        private boolean witness(float[] a,int i,float[] b,int j,float[] c,int k){
            // Three original vertices and at most one more per plane.
            Sample[] polygon=new Sample[10],out=new Sample[10];
            polygon[0]=sample(a,i);
            polygon[1]=sample(b,j);
            polygon[2]=sample(c,k);
            int count=3;
            for(int axis=0;axis<3;axis++)for(int sign=-1;sign<=1;sign+=2){
                Sample last=polygon[count-1];
                double d=inside(last,axis,sign);
                int n=0;
                for(int q=0;q<count;q++){
                    Sample p=polygon[q];
                    double e=inside(p,axis,sign);
                    if((d<0)!=(e<0))out[n++]=last.mix(p,d/(d-e));
                    if(e>=0)out[n++]=p;
                    last=p;
                    d=e;
                }
                if(n==0)return false;
                count=n;
                var swap=polygon;
                polygon=out;
                out=swap;
            }
            Sample p=polygon[0];
            for(int q=1;q<count;q++)if(polygon[q].t<p.t)p=polygon[q];
            Vec3 anchor=previous==null || before==after?socket:previous.lerp(socket,(p.t-before)/(after-before));
            Vec3 center=start.getCenter().lerp(end.getCenter(),p.t);
            contact=new Touch(center.add(p.relative),anchor,p.t);
            return true;
        }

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
                && !outside(cx-bx,cy-by,cz-bz,bx,by,bz,ax,ay,az)
                && (!precise || witness(a,i,b,j,c,k));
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
