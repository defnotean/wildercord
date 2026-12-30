package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** A real walk around the display. A boiler at two of the engine
 * squares takes up the whole west lane. Use the promenade on the
 * other side in those plans. Check each actual footfall as well. */
record ProofStreet(GuildSquare square,BlockPos centre,int lane){
    static final double REACH=.673;
    static final long DAY=24000;
    static int morning(GuildSquare g){return 900+floorMod(239*g.number()+183*g.trim(),5450);}
    static int opens(GuildSquare g){return morning(g)+1940;}
    static long day(long sky){return floorDiv(sky,DAY);}
    static boolean shift(GuildSquare g,long sky,boolean delivery){
        int age=floorMod(sky,24000)-(delivery?morning(g):opens(g));
        return age>=0 && age<(delivery?1940:3120);
    }
    static BlockPos centre(GuildHand f,BlockPos at){
        return at.offset(f.square().x()-f.post().lx(),0,f.square().z()-f.post().lz());
    }
    static BlockPos post(GuildHand f,BlockPos core){
        return core.offset(f.post().lx()-f.square().x(),0,f.post().lz()-f.square().z());
    }
    private static boolean free(CivicPlan plan,int x,int z){
        var floor=plan.at(x,0,z);
        if(floor==null || floor.isAir())return false;
        for(int y=1;y<3;y++){
            var state=plan.at(x,y,z);
            if(state!=null && !state.isAir())return false;
        }
        return true;
    }
    private static boolean clear(CivicPlan plan,int x){
        int side=x<0?6:8;
        for(int z=-side;z<=side;z++)if(!free(plan,x,z))return false;
        for(int sign=-1;sign<=1;sign+=2){
            for(int i=min(-4,x);i<=max(-4,x);i++)if(!free(plan,i,sign*side))return false;
            for(int z=6;z<=side;z++)if(!free(plan,-4,z*sign) || x>0 && !free(plan,-3,z*sign))return false;
        }
        return true;
    }
    static @Nullable ProofStreet at(GuildSquare square,BlockPos core){
        var plan=CraftMarket.plan(square);
        for(int i=-5;i>=-16;i--)if(clear(plan,i))return new ProofStreet(square,core,i);
        for(int i=5;i<=16;i++)if(clear(plan,i))return new ProofStreet(square,core,i);
        return null;
    }
    Vec3 at(double x,double z){return Vec3.atBottomCenterOf(centre).add(x,0,z);}
    private int approach(){return lane<0?-1:1;}
    Vec3 counter(boolean sweep){return at(-4+(sweep?1:-1)*approach()*REACH,6);}
    List<Vec3> way(){
        if(lane<0)return List.of(at(-4,-6),at(lane,-6),at(lane,0),at(lane,6),counter(true));
        return List.of(at(-4,-6),at(-4,-8),at(lane,-8),at(lane,0),at(lane,8),at(-4+REACH,8),counter(true));
    }
    static boolean touching(OathholdCitizen a,Vec3 at){return a.position().distanceToSqr(at)<.00008;}
    static boolean walk(OathholdCitizen a,Vec3 goal,double pace){
        NavePath.hold(a);
        if(touching(a,goal))return true;
        var stride=NavePath.stride(a.position(),goal,pace);
        var next=a.position().add(stride);
        NavePath.look(a,goal);
        a.atLamp(false);
        if(StreetStep.paved(a.level(),next.x,next.y,next.z) &&
            a.level().noCollision(a,a.getBoundingBox().move(stride)))a.move(MoverType.SELF,stride);
        return touching(a,goal);
    }
}
