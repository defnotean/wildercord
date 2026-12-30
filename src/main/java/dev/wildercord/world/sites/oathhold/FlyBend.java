package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Both stations already walk the same clear paving. Keep their
 * approaches disjoint and leave a space between them at the water. */
record FlyBend(int bend,BlockPos post) {
    static final double REACH=.663;
    static final int HOURS=1710;
    static int opens(int bend){return switch(bend){case 0->1100;case 1->3800;case 2->7100;default->10400;};}
    static boolean hour(int bend,long sky){
        int age=floorMod(sky,24000)-opens(bend);
        return age>=0 && age<HOURS;
    }
    static boolean reserved(RiverHand hand,long sky,FlyBook page){
        if(!FlyStory.teaches(hand) || page!=null && !page.ready(NavePath.day(sky)))return false;
        // Allow a real walk back from a meal before the first customer.
        return hour(hand.bend(),sky) || hour(hand.bend(),sky+360);
    }
    static FlyBend at(RiverHand role,BlockPos workplace){
        var a=role.post();
        var b=FlyStory.ALL.get(role.bend()).actor(false).post();
        return new FlyBend(role.bend(),workplace.offset(b.lx()-a.lx(),0,b.lz()-a.lz()));
    }
    int dx(){return RiverHand.x(bend,1,0);}
    int dz(){return RiverHand.z(bend,1,0);}
    Vec3 point(double along,double out,double height){
        return Vec3.atBottomCenterOf(post).add(dx()*along-dz()*out,height,dz()*along+dx()*out);
    }
    Vec3 mark(boolean tier){
        return point(6+(tier?1:-1)*REACH,0,0);
    }
    BlockPos tierPost(){return post.offset(12*dx(),0,12*dz());}
    double u(Vec3 here){return dx()*(here.x-post.getX()-.5)+dz()*(here.z-post.getZ()-.5);}
    double v(Vec3 here){return dx()*(here.z-post.getZ()-.5)-dz()*(here.x-post.getX()-.5);}
    BlockPos outerPost(){return BlockPos.containing(point(-4,20,0));}
    Vec3 observer(){return point(-1.25,19.10,0);}
    boolean onBank(Vec3 feet){
        return abs(u(feet))<4.3 && v(feet)>17.6 && v(feet)<22.87 && abs(feet.y-post.getY())<1.21;
    }
    boolean testing(Vec3 floatAt){
        return abs(u(floatAt))<7 && v(floatAt)>2.55 && v(floatAt)<17.55 &&
            abs(floatAt.y-post.getY()+1)<1.43;
    }
    Vec3 pool(){return point(8,6,-1);}
    boolean water(ServerLevel level){
        var face=BlockPos.containing(pool());
        if(!level.getChunkSource().hasChunk(face.getX()>>4,face.getZ()>>4))return false;
        return level.getBlockState(face.below()).is(Blocks.WATER) && level.getBlockState(face).isAir();
    }
    private static double pace(boolean tier){return tier?.094:.079;}
    void walk(OathholdCitizen actor,Vec3 target,boolean tier){
        NavePath.hold(actor);
        var stride=NavePath.stride(actor.position(),target,pace(tier));
        if(stride.lengthSqr()<.00002)return;
        NavePath.look(actor,target);
        actor.atLamp(false);
        var to=actor.position().add(stride);
        if(StreetStep.paved(actor.level(),to.x,to.y,to.z) &&
            actor.level().noCollision(actor,actor.getBoundingBox().move(stride)))actor.move(MoverType.SELF,stride);
    }
}
