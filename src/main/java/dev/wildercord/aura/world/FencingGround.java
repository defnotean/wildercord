package dev.wildercord.aura.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * A small patch of the ring, in the same coordinates as the blade.
 * Both the server and the renderer sample the actual collision shapes.
 * Keep this immutable once a frame has been extracted. No world reads
 * are needed during submission or when tracing an earlier pose.
 */
public final class FencingGround {
    public static final FencingGround FLAT=new FencingGround(null);
    private final float[] heights;
    FencingGround(float[] values){heights=values;}

    static FencingGround read(Level level,BlockPos mark,int code){
        float[] floor=null;
        for(int row=0;row<5;row++)for(int col=0;col<5;col++){
            int x=(col-2)*16,z=(row-2)*16+24;
            var p=BlockPos.containing(SectSparring.world(mark,code,x,0,z));
            boolean loaded=level.hasChunkAt(p);
            var under=p.below();
            if(loaded && level.getBlockState(p).isAir()
                    && level.getBlockState(under).isCollisionShapeFullBlock(level,under))continue;
            if(floor==null)floor=new float[100];
            for(int a=0;a<2;a++)for(int b=0;b<2;b++){
                Vec3 q=SectSparring.world(mark,code,x+a*8-4,0,z+b*8-4);
                floor[20*row+10*b+2*col+a]=loaded?top(level,p,q.x-p.getX(),q.z-p.getZ()):Float.NaN;
            }
        }
        return floor==null?FLAT:new FencingGround(floor);
    }

    private static float top(Level level,BlockPos p,double x,double z){
        var state=level.getBlockState(p);
        if(!state.getFluidState().isEmpty())return Float.NaN;
        float y=highest(state.getCollisionShape(level,p).toAabbs(),x,z);
        if(y==0){
            var base=p.below();
            var surface=level.getBlockState(base);
            if(!surface.getFluidState().isEmpty())return Float.NaN;
            y=highest(surface.getCollisionShape(level,base).toAabbs(),x,z)-16;
        }
        // The feet may change levels over a half step. A hole, fence,
        // wall or full changed course of stone ends the exchange.
        return Math.abs(y)<=8?y:Float.NaN;
    }

    static float highest(java.util.List<AABB> boxes,double x,double z){
        double y=0;
        for(AABB box:boxes)if(x>=box.minX && x<box.maxX && z>=box.minZ && z<box.maxZ)
            y=Math.max(y,box.maxY*16);
        return (float)y;
    }

    float height(float x,float z){
        if(heights==null)return 0;
        int i=(int)Math.floor((x+40)/8),j=(int)Math.floor((z+16)/8);
        return i<0 || i>=10 || j<0 || j>=10?Float.NaN:heights[j*10+i];
    }
    float stance(float x,float z,float half){
        if(heights==null)return 0;
        float mid=height(x,z);
        float a=Math.max(height(x-half,z-half),height(x+half,z-half));
        float b=Math.max(height(x-half,z+half),height(x+half,z+half));
        return Math.max(mid,Math.max(a,b));
    }
    float sole(float x,float z,float scale){
        // Toe extends in the local direction of travel.
        return stance(x,z-.77F*scale,1.49F*scale)/scale;
    }

    private float under(float x,float z){
        float y=height(x,z);
        return Float.isFinite(y)?y:0;
    }
    /** Only tilt a free point over the stones underneath it. Never
     * snap a crossing to an invented higher point to force a hit. */
    Matrix4f clear(SwordMesh steel,Matrix4f grip,FencingPass.Motion m,boolean lead,float scale){
        if(heights==null || grip.m21()<=0)return steel.contact(grip);
        float top=0;
        for(int i=1;i<=6;i++){
            float d=steel.reach()*i/6;
            float x=m.x(lead)+(grip.m30()-grip.m20()*d)*scale;
            float z=m.z(lead)+(grip.m32()-grip.m22()*d)*scale;
            top=Math.max(top,under(x,z)/scale);
        }
        if(top==0)return steel.contact(grip);
        // Work relative to the local floor. Reuse the same corner test
        // and pitch limit as flat-ground attacks.
        var out=steel.contact(grip.translateLocal(0,-top,0));
        return out.translateLocal(0,top,0);
    }
}
