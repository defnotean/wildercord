package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Reserve the space people actually need, including the free side of a
 * cut. A spectator can still stand next to the mat. This only cancels a
 * bout and never applies damage or changes how hostile weapons collide. */
public final class PracticeLane {
    private PracticeLane(){}
    private static boolean visitor(LivingEntity e,LivingEntity a,LivingEntity b){
        return e!=a && e!=b && !e.isSpectator() && e.isAlive();
    }
    static boolean across(Vec3 a,Vec3 b,AABB visitor){
        var box=visitor.inflate(.38,.65,.38);
        return box.contains(a) || box.contains(b) || box.clip(a,b).isPresent();
    }
    public static boolean occupied(ServerLevel level,LivingEntity m,LivingEntity n){
        var a=m.position().add(0,.83,0);
        var b=n.position().add(0,.83,0);
        var strip=new AABB(a,b).inflate(.51,.66,.51);
        for(var e:level.getEntitiesOfClass(LivingEntity.class,strip,v->visitor(v,m,n))){
            if(across(a,b,e.getBoundingBox()))return true;
        }
        return false;
    }

    /** Pixel to world relative to the inlay, retaining world-border
     * precision. Same bearing, scale, and origin as SparringView. */
    static Matrix4f frame(FencingPass.Motion m,boolean lead,int code,float h,SwordMesh steel,FencingGround ground){
        var weapon=FighterRig.pose(m,lead,h,steel,false,ground).weapon();
        return new Matrix4f().rotateY((180-SectSparring.bearing(code))*FighterRig.RAD)
            .translate(m.x(lead)/16,0,(m.z(lead)-24)/16).scale(h/16).mul(weapon);
    }
    static boolean aligned(FencingPass.Motion motion,boolean lead,float h,Vec3 origin,BlockPos anchor,
                           int code,SwordMesh steel,Matrix4f frame){
        var a=motion.from().meet();
        if(a==null || !motion.bound() && motion.since()>0)return true;
        var b=motion.bound()?motion.to().meet():a;
        float t=motion.amount(),sign=lead?1:-1;
        var target=SectSparring.world(anchor,code,
            sign*FencingPass.Motion.mix(a.x(),b.x(),t),FencingPass.Motion.mix(a.y(),b.y(),t),
            sign*FencingPass.Motion.mix(a.z(),b.z(),t)).subtract(origin);
        var socket=frame.getTranslation(new Vector3f());
        var here=new Vector3f((float)target.x,(float)target.y,(float)target.z);
        float station=socket.distance(here)*16/h;
        return station>4 && station<steel.reach() &&
            frame.transformPosition(steel.centerline(station)).distance(here)<.024F*h/16;
    }

    /** The same four substeps are used for onlookers and terrain. Once
     * the blade has left a bind, the guard or pommel may still be moving
     * across a stair or over the side of the platform. */
    static BladeSweep path(FencingPass pass,int age,boolean lead,int code,float h,
                           SwordMesh steel,FencingGround floor,Matrix4f end){
        if(age<=0)return new BladeSweep(steel,List.of(end),h);
        var frames=List.of(frame(pass.sample(age-1),lead,code,h,steel,floor),
            frame(pass.sample(age-.75F),lead,code,h,steel,floor),
            frame(pass.sample(age-.5F),lead,code,h,steel,floor),
            frame(pass.sample(age-.25F),lead,code,h,steel,floor),end);
        return new BladeSweep(steel,frames,h);
    }

    static boolean obstructed(ServerLevel level,LivingEntity wielder,Vec3 origin,
                              BladeSweep sweep,AABB bounds){
        if(!Double.isFinite(bounds.minX+bounds.minY+bounds.minZ+bounds.maxX+bounds.maxY+bounds.maxZ))return true;
        if(!level.hasChunksAt(BlockPos.containing(bounds.minX,bounds.minY,bounds.minZ),
                              BlockPos.containing(bounds.maxX,bounds.maxY,bounds.maxZ)))return true;
        for(var shape:level.getBlockCollisions(wielder,bounds)){
            for(var box:shape.toAabbs()){
                // A grazing floor contact is allowed. Use the real stair,
                // rail or low beam geometry, including its gaps.
                if(bounds.intersects(box) && sweep.hits(origin,box.deflate(1.e-5)))return true;
            }
        }
        return false;
    }

    public static boolean clear(ServerLevel level,LivingEntity m,LivingEntity n,BlockPos anchor,int code,
                                FencingPass pass,int age,boolean lead,float h,SwordMesh steel,FencingGround floor){
        return clearance(level,m,n,anchor,code,pass,age,lead,h,steel,floor)!=null;
    }

    /** Reuse the tested swath for a training slip once both pupils
     * have moved. The same turns, floor and grade must govern it. */
    static @org.jspecify.annotations.Nullable BladeSweep clearance(ServerLevel level,LivingEntity m,
            LivingEntity n,BlockPos anchor,int code,FencingPass pass,int age,boolean lead,float h,
            SwordMesh steel,FencingGround floor){
        var origin=Vec3.atBottomCenterOf(anchor);
        var motion=pass.sample(age);
        var now=frame(motion,lead,code,h,steel,floor);
        if(!aligned(motion,lead,h,origin,anchor,code,steel,now))return null;
        var swath=path(pass,age,lead,code,h,steel,floor,now);
        var bounds=swath.bounds(origin);
        if(obstructed(level,m,origin,swath,bounds))return null;
        // Only a genuine stride can carry a bystander across the lane.
        // Don't interrupt practice for the path of a teleport.
        for(var bystander:level.getEntitiesOfClass(LivingEntity.class,bounds.inflate(4.12),v->visitor(v,m,n))){
            var box=bystander.getBoundingBox().inflate(.12);
            var step=bystander.position().subtract(bystander.xo,bystander.yo,bystander.zo);
            var old=step.lengthSqr()>16?box:box.move(step.scale(-1));
            if(!bounds.intersects(old.minmax(box)))continue;
            if(swath.touch(origin,old,box)!=null)return null;
        }
        return swath;
    }
}
