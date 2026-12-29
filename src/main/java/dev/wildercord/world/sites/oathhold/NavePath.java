package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import static java.lang.Math.*;

/** The choir faces the lamp at the end of its own pew. The bearer
 * changes aisles south of the row, clear of the three kneeling lights.
 * Coordinates derive from the assigned post, including in older cities. */
record NavePath(BlockPos centre) {
    // The bronze posts start 2.5 blocks off centre. Leave space
    // for both shoulders through the turn, including the approach.
    static final double LAMP=2.10,BOOK=3.41,GAP=BOOK-LAMP,LANE=1.94;
    static final double CHOIR_STEP=.074,LAMP_STEP=.117;
    static NavePath at(LoftFolk role,BlockPos post){
        var s=NaveStory.of(role);
        var a=role.post();
        var left=s.role(CHOIR).post();
        var right=s.role(READER).post();
        int x=(left.lx()+right.lx())/2,z=left.lz();
        return new NavePath(post.offset(x-a.lx(),0,z-a.lz()));
    }
    // Neighbouring rows are five services apart. One adjacent pair
    // cannot both be waiting for the floor at the same time.
    static int opens(int row){return 1300+Math.floorMod(5*row,8)*1360;}
    static boolean service(int row,long sky){
        int since=floorMod(sky,24000)-opens(row);
        return since>=0 && since<1230;
    }
    static long day(long sky){return Math.floorDiv(sky,24000);}
    Vec3 spot(boolean desk,boolean carrying){
        return Vec3.atBottomCenterOf(centre).add((desk?1:-1)*(carrying?LAMP:BOOK),0,0);
    }
    /** Use the same aisle both on the way out and when interrupted.
     * Never send the bearer diagonally across a kneeling place. */
    Vec3 next(Vec3 feet,Vec3 target){
        double origin=centre.getX()+.5;
        double across=(feet.x-origin)*signum(target.x-origin);
        if(across>=1.94)return target;
        double lane=centre.getZ()+.5+LANE;
        if(abs(feet.z-lane)>.015)return new Vec3(feet.x,target.y,lane);
        return new Vec3(target.x,target.y,lane);
    }
    static Vec3 stride(Vec3 feet,Vec3 mark,double length){
        var v=new Vec3(mark.x-feet.x,0,mark.z-feet.z);
        return v.lengthSqr()<=length*length?v:v.normalize().scale(length);
    }
    static void look(OathholdCitizen who,Vec3 target){
        float aim=(float)toDegrees(atan2(who.getX()-target.x,target.z-who.getZ()));
        float yaw=Mth.rotLerp(.31F,who.getYRot(),aim);
        who.setYRot(yaw);who.setYHeadRot(yaw);who.setYBodyRot(yaw);
    }
    static void hold(OathholdCitizen actor){
        actor.getNavigation().stop();
        actor.setXxa(0);actor.setZza(0);
    }
    void move(OathholdCitizen who,Vec3 goal,boolean lamp){
        hold(who);
        if(who.position().distanceToSqr(goal)<.00008){
            who.atLamp(true);
            return;
        }
        var step=lamp?next(who.position(),goal):goal;
        var by=stride(who.position(),step,lamp?LAMP_STEP:CHOIR_STEP);
        look(who,step);who.atLamp(false);
        var check=who.position().add(by);
        var level=who.level();
        if(StreetStep.paved(level,check.x,goal.y,check.z)
            && level.noCollision(who,who.getBoundingBox().move(by)))who.move(MoverType.SELF,by);
    }
    static boolean returning(OathholdCitizen carrier,LoftFolk f){
        var post=carrier.workplace();
        if(abs(carrier.getX()-post.getX()-.5)<.03 || abs(carrier.getY()-post.getY())>.08 ||
            carrier.distanceToSqr(Vec3.atBottomCenterOf(post))>f.post().tether()*f.post().tether())return false;
        var path=at(f,post);
        var target=new Vec3(post.getX()+.5,post.getY(),path.centre.getZ()+.5);
        path.move(carrier,target,true);
        return true;
    }
}
