package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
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
    public static boolean occupied(ServerLevel level,LivingEntity m,LivingEntity n){
        var a=m.position().add(0,.83,0);
        var b=n.position().add(0,.83,0);
        var strip=new AABB(a,b).inflate(.51,.66,.51);
        for(var e:level.getEntitiesOfClass(LivingEntity.class,strip,v->visitor(v,m,n))){
            var box=e.getBoundingBox().inflate(.38,.65,.38);
            if(box.contains(a) || box.contains(b) || box.clip(a,b).isPresent())return true;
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
    private static Vec3 point(Vec3 origin,Vector3f model){
        return origin.add(model.x,model.y,model.z);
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

    public static boolean clear(ServerLevel level,LivingEntity m,LivingEntity n,BlockPos anchor,int code,
                                FencingPass pass,int age,boolean lead,float h,SwordMesh steel,FencingGround floor){
        var origin=Vec3.atBottomCenterOf(anchor);
        var now=frame(pass.sample(age),lead,code,h,steel,floor);
        var palm=point(origin,now.getTranslation(new Vector3f()));
        var tip=point(origin,now.transformPosition(steel.centerline(steel.reach())));
        if(!aligned(pass.sample(age),lead,h,origin,anchor,code,steel,now))return false;
        if(!level.hasChunkAt(BlockPos.containing(tip)) || !level.hasChunkAt(BlockPos.containing(palm)))return false;
        // Check the free point even when both actors can see over a wall.
        if(level.clip(new ClipContext(palm,tip,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m))
                .getType()!=HitResult.Type.MISS)return false;
        double reach=(steel.reach()+10)*h/16;
        var near=level.getEntitiesOfClass(LivingEntity.class,new AABB(palm,tip).inflate(reach),v->visitor(v,m,n));
        if(near.isEmpty())return true;
        Matrix4f middle=frame(pass.sample(age-.5F),lead,code,h,steel,floor);
        Matrix4f prior=frame(pass.sample(age-1),lead,code,h,steel,floor);
        var swath=new BladeSweep(steel,List.of(prior,middle,now),h);
        for(var bystander:near){
            var box=bystander.getBoundingBox().inflate(.12);
            var old=box.move(bystander.xo-bystander.getX(),bystander.yo-bystander.getY(),bystander.zo-bystander.getZ());
            if(swath.touch(origin,old,box)!=null)return false;
        }
        return true;
    }
}
