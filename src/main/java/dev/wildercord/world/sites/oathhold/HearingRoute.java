package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** An usher walks the clear aisle to a summons. The two petitioners
 * step in from their own ends of the desk. Nobody leaves the hall or
 * shortcuts through the recesses in order to resume an appointment. */
record HearingRoute(BlockPos middle,Petition arch){
    static int opens(Petition arch){return 2810+arch.road.slot*1260;}
    static boolean service(Petition arch,long sky){
        int offset=floorMod(sky,24000)-opens(arch);
        return offset>=0 && offset<636;
    }
    static HearingRoute at(CourtGuest host,BlockPos post,Petition arch){
        var a=host.post();
        return new HearingRoute(post.offset(-a.lx(),0,arch.z-a.lz()),arch);
    }
    BlockPos position(CourtGuest actor){
        var a=actor.post();
        return middle.offset(a.lx(),0,a.lz()-arch.z);
    }
    Vec3 centre(){return Vec3.atBottomCenterOf(middle);}
    Vec3 mark(int actor,boolean far){
        double x=actor==2?(far?2.08:3.76):arch.outside()?5.78:6.33;
        return centre().add(x*arch.side,0,actor==2?0:actor==0?.91:-.91);
    }
    static Vec3 next(Vec3 feet,Vec3 goal,double axis){
        // Cross to the public aisle first. The full lane is clear on
        // both sides of the mosaic, through the steps and the charter.
        if(abs(goal.z-feet.z)<.012)return goal;
        if(abs(axis-feet.x)>.012)return new Vec3(axis,feet.y,feet.z);
        return new Vec3(axis,feet.y,goal.z);
    }
    static void move(OathholdCitizen actor,Vec3 goal,int part,double axis){
        NavePath.hold(actor);actor.atLamp(false);
        var here=actor.position();
        var at=part==2?next(here,goal,axis):goal;
        var stride=NavePath.stride(here,at,part==2?.133:.092);
        NavePath.look(actor,at);
        var check=here.add(stride);
        if(StreetStep.paved(actor.level(),check.x,goal.y,check.z)
            && actor.level().noCollision(actor,actor.getBoundingBox().move(stride)))actor.move(MoverType.SELF,stride);
    }
    static double aisle(CourtGuest usher,BlockPos post){
        return post.getX()+.5-usher.post().lx()+usher.side()*3.43;
    }
    static boolean returning(OathholdCitizen who,CourtGuest role){
        var home=who.workplace();
        var goal=Vec3.atBottomCenterOf(home);
        double dx=abs(who.getX()-goal.x),dz=abs(who.getZ()-goal.z);
        if(dx<=.18 && dz<=6.84 || abs(who.getY()-goal.y)>.04 || dz>28 || dx>4)return false;
        move(who,goal,2,aisle(role,home));
        return true;
    }
}
