package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

import static java.lang.Math.*;

/** One circuit of the garden over the course of a day. The visitor
 * who meets Tam on the way can stop and talk there. */
final class GardenRound extends Goal {
    private final OathholdCitizen keeper;
    private BlockPos home,last;
    private int age;
    GardenRound(OathholdCitizen c){
        keeper=c;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return keeper.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){home=keeper.workplace();last=null;}
    @Override public void stop(){keeper.getNavigation().stop();}

    // Route in the local island frame. The landing faces north.
    private BlockPos here(int u,int v){return home.offset(4-u,0,9-v);}
    private void visit(int u,int v,int dx,int dz){
        var at=here(u,v);
        if(!at.equals(last)){
            keeper.getNavigation().stop();
            age=0;last=at;
        }
        double x=at.getX()+.5,z=at.getZ()+.5;
        double range=hypot(x-keeper.getX(),z-keeper.getZ());
        if(abs(at.getY()-keeper.getY())<.33 && range<.382){
            keeper.getNavigation().stop();
            double a=x-dx,b=z-dz;
            keeper.getLookControl().setLookAt(a,at.getY()+1.32,b,26,18);
            keeper.setYRot(Mth.rotLerp(.22F,keeper.getYRot(),
                (float)toDegrees(atan2(keeper.getX()-a,b-keeper.getZ()))));
            keeper.setYBodyRot(keeper.getYRot());
        }else if(range<1.39 && abs(at.getY()-keeper.getY())<.35){
            keeper.getNavigation().stop();
            keeper.getMoveControl().setWantedPosition(x,at.getY(),z,.381);
        }else if(age++%39==0 && keeper.level().hasChunkAt(at)){
            keeper.getNavigation().moveTo(x,at.getY(),z,.528);
        }
    }
    @Override public void tick(){
        int h=floorMod(keeper.level().getOverworldClockTime(),24000);
        if(h<3920)visit(4,9,0,5);
        else if(h<5510)visit(4,15,1,8);
        else if(h<7730)visit(9,8,0,-3);
        else if(h<9830)visit(12,3,2,2);
        else if(h<11340)visit(4,9,-4,-4);
        else if(h<13100)visit(-4,7,0,-1);
        else if(h<15250)visit(-12,5,0,-2);
        else if(h<16100)visit(4,9,1,4);
        else if(h<23000)visit(13,-7,3,0);
        else visit(13,-3,1,4);
    }
}
