package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The only melee contact surface is the swept steel. Every corner comes
 * from the same indexed vertices used to draw this school's blade. Each
 * face travels between two consecutive poses. The full arc never
 * becomes a convex hull. Open forks stay open.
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

    /** Query only the terrain crossed by this tick's actual poses. The
     * convex box is a broad phase, never a substitute for the metal.
     * Interpolated vertices lie between these endpoint extrema. */
    AABB bounds(Vec3 foot){
        float minX=Float.POSITIVE_INFINITY,minY=minX,minZ=minX;
        float maxX=Float.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
        for(var m:frames)for(int i=0;i<steel.length;i+=3){
            float x=steel[i],y=steel[i+1],z=steel[i+2];
            float u=m.m00()*x+m.m10()*y+m.m20()*z+m.m30();
            float v=m.m01()*x+m.m11()*y+m.m21()*z+m.m31();
            float w=m.m02()*x+m.m12()*y+m.m22()*z+m.m32();
            minX=Math.min(minX,u);maxX=Math.max(maxX,u);
            minY=Math.min(minY,v);maxY=Math.max(maxY,v);
            minZ=Math.min(minZ,w);maxZ=Math.max(maxZ,w);
        }
        return new AABB(foot.x+minX,foot.y+minY,foot.z+minZ,
                foot.x+maxX,foot.y+maxY,foot.z+maxZ);
    }

    /** Read-only witnesses for material and air feedback. Do not expose
     * the mutable matrices or resample a different animation for sound. */
    int frameCount() { return frames.size(); }

    Vec3 vertex(Vec3 foot,int frame,int offset) {
        var m=frames.get(frame);
        float x=steel[offset],y=steel[offset+1],z=steel[offset+2];
        return foot.add(m.m00()*x+m.m10()*y+m.m20()*z+m.m30(),
            m.m01()*x+m.m11()*y+m.m21()*z+m.m31(),
            m.m02()*x+m.m12()*y+m.m22()*z+m.m32());
    }

    public boolean hits(Vec3 foot,AABB target) {
        return crosses(foot,target,target,new Box(target,target,false));
    }

    /** A witness on the rendered surface, including the interpolated
     * weapon socket. Parameter t runs from 0 to 1 inside this game tick.
     * The point belongs to the earliest meeting in that interval. */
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
                // A grip, guard and blade can all pass the target in one
                // subframe. The order of the exported quads must not move
                // the hit forward in time. Boolean queries can stop early.
                if(half.facet(prior,now,p,q,r) && !half.precise)return true;
                if(s!=r && half.facet(prior,now,p,r,s) && !half.precise)return true;
            }
            if(half.contact!=null)return true;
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

        boolean facet(float[] prior,float[] now,int i,int j,int k){
            if(prior!=null && moves(prior,now,i,j,k))return true;
            return (contact==null || contact.t>=after) && triangle(now,i,now,j,now,k);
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
        private boolean witness(Sample first,Sample second,Sample third){
            // Three original vertices and at most one more per plane.
            Sample[] polygon=new Sample[10],out=new Sample[10];
            polygon[0]=first;
            polygon[1]=second;
            polygon[2]=third;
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
            if(contact!=null && contact.t<p.t)return true;
            Vec3 anchor=previous==null || before==after?socket:previous.lerp(socket,(p.t-before)/(after-before));
            Vec3 center=start.getCenter().lerp(end.getCenter(),p.t);
            // A body can already overlap multiple fittings when a pass
            // opens. Prefer the nearest actual point to the hand. Stable
            // coordinate ties keep the same witness after mesh reordering.
            Vec3 point=center.add(p.relative);
            for(int q=0;q<count;q++)if(polygon[q].t==p.t && polygon[q]!=p){
                Vec3 candidate=center.add(polygon[q].relative);
                if(nearer(anchor,candidate,point))point=candidate;
            }
            if(contact==null || contact.t>p.t || nearer(anchor,point,contact.point))
                contact=new Touch(point,anchor,p.t);
            return true;
        }

        private static boolean nearer(Vec3 hand,Vec3 a,Vec3 b){
            double x=hand.distanceToSqr(a),y=hand.distanceToSqr(b);
            if(x!=y)return x<y;
            if(a.x!=b.x)return a.x<b.x;
            if(a.y!=b.y)return a.y<b.y;
            return a.z<b.z;
        }

        // Test a whole moving face. The perimeter alone misses a small
        // target which starts and ends outside the blade but passes through
        // the interior of one broad facet. A four-corner strip can also
        // claim contact at the wrong time when the edge changes direction.
        private Passage pass;

        boolean moves(float[] a,float[] b,int i,int j,int k){
            if(separated(a,b,i,j,k,x) || separated(a,b,i+1,j+1,k+1,y)
                    || separated(a,b,i+2,j+2,k+2,z))return false;
            if(pass==null)pass=new Passage();
            return pass.scan(a,b,i,j,k);
        }

        private static boolean separated(float[] a,float[] b,int i,int j,int k,float half){
            return a[i]>half && a[j]>half && a[k]>half && b[i]>half && b[j]>half && b[k]>half
                || a[i]<-half && a[j]<-half && a[k]<-half && b[i]<-half && b[j]<-half && b[k]<-half;
        }

        /**
         * Conservative advancement in the target's moving frame. Project
         * the triangle and box onto the thirteen SAT axes of the instant.
         * On any fixed separating axis, all three distances to the box
         * support plane are affine until the next sample. No contact is
         * possible before at least one vertex can reach that plane.
         * Rebuild the axes there. A hit must pass all axes at ONE time.
         */
        private final class Passage {
            private final double[] base=new double[9],v=new double[9],p=new double[9];
            private double hx,hy,hz,dx,dy,dz,next;

            private void corner(float[] a,float[] b,int i,int slot){
                for(int n=0;n<3;n++) {
                    base[slot+n]=a[i+n];
                    v[slot+n]=b[i+n]-base[slot+n];
                }
            }

            private boolean scan(float[] a,float[] b,int i,int j,int k){
                corner(a,b,i,0);
                corner(a,b,j,3);
                corner(a,b,k,6);
                double span=after-before;
                double ex=.5*(end.getXsize()-start.getXsize());
                double ey=.5*(end.getYsize()-start.getYsize());
                double ez=.5*(end.getZsize()-start.getZsize());
                dx=span*ex; dy=span*ey; dz=span*ez;
                double t=0;
                for(int iteration=0;iteration<48;iteration++){
                    double u=before+t*span;
                    if(contact!=null && u>contact.t)return false;
                    hx=.5*start.getXsize()+u*ex;
                    hy=.5*start.getYsize()+u*ey;
                    hz=.5*start.getZsize()+u*ez;
                    for(int n=0;n<9;n++)p[n]=base[n]+t*v[n];
                    next=0;
                    plane(1,0,0);
                    plane(0,1,0);
                    plane(0,0,1);
                    if(t+next>1+1e-11)return false;
                    double ax=p[3]-p[0],ay=p[4]-p[1],az=p[5]-p[2];
                    double bx=p[6]-p[0],by=p[7]-p[1],bz=p[8]-p[2];
                    plane(ay*bz-az*by,az*bx-ax*bz,ax*by-ay*bx);
                    edges(ax,ay,az);
                    edges(bx,by,bz);
                    edges(bx-ax,by-ay,bz-az);
                    if(next==0){
                        if(!precise || witness(at(0,u),at(3,u),at(6,u)))return true;
                        // The separating plane and the clipping pass can
                        // round to opposite sides of a coplanar corner.
                        next=1e-10;
                    }
                    if(t>=1 || t+next>1+1e-11)return false;
                    t=Math.min(1,t+Math.max(next,1e-12));
                }
                // Never award a collision on iteration exhaustion.
                return false;
            }

            private Sample at(int i,double time){
                return new Sample(new Vec3(p[i],p[i+1],p[i+2]),time);
            }

            private void edges(double a,double b,double c){
                plane(0,-c,b);
                plane(c,0,-a);
                plane(-b,a,0);
            }

            private double project(double[] w,int i,double a,double b,double c){
                return w[i]*a+w[i+1]*b+w[i+2]*c;
            }

            private void plane(double a,double b,double c){
                double r=Math.abs(a)*hx+Math.abs(b)*hy+Math.abs(c)*hz;
                double i=project(p,0,a,b,c);
                double j=project(p,3,a,b,c);
                double k=project(p,6,a,b,c);
                double epsilon=1e-12*(Math.abs(a)+Math.abs(b)+Math.abs(c));
                double side;
                if(i>r+epsilon && j>r+epsilon && k>r+epsilon)side=1;
                else if(i< -r-epsilon && j< -r-epsilon && k< -r-epsilon)side=-1;
                else return;
                double growth=Math.abs(a)*dx+Math.abs(b)*dy+Math.abs(c)*dz;
                double ea=growth-side*project(v,0,a,b,c);
                double eb=growth-side*project(v,3,a,b,c);
                double ec=growth-side*project(v,6,a,b,c);
                double wait=Double.POSITIVE_INFINITY;
                if(ea>0)wait=(side*i-r)/ea;
                if(eb>0)wait=Math.min(wait,(side*j-r)/eb);
                if(ec>0)wait=Math.min(wait,(side*k-r)/ec);
                next=Math.max(next,wait);
            }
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
                && (!precise || witness(sample(a,i),sample(b,j),sample(c,k)));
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
