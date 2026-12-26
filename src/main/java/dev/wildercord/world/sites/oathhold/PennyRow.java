package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** People with season tickets. The front row moves aside between
 * performances. The back row hangs back until the curtains open. */
record PennyRow(boolean boat,int u,int row) {
    static @Nullable PennyRow at(int x,int y,int z){
        if(y!=1 || z!=202)return null;
        boolean boat=x>0;
        int u=(boat?80:-80)-x;
        return switch(Math.abs(u)){
            case 9 -> new PennyRow(boat,u,1);
            case 4,3 -> u==4 || u==-3?new PennyRow(boat,u,0):null;
            default -> null;
        };
    }

    private int delay(){return switch(u){case -9 -> 11; case -3 -> 2; case 4 -> 6; default -> 14;};}

    /** Place the pairs on opposite sides of the aisle. Leave both
     * sides of the bell clear even in the interval. */
    BlockPos spot(BlockPos home,int t){
        int side=Integer.signum(u);
        if(t<delay() || t>=466+delay())return home.offset(u-(row==1?7:2)*side,0,-1);
        if(row==1 && t<49+delay())return home.offset(u-7*side,0,-1);
        int seat=row==1?6*side:3*side;
        return home.offset(u-seat,0,t>=186+delay() && t<397+delay()?1:0);
    }

    long beat(long start,int t,long answered){
        int at=delay();
        if(t>=401+at)return ((start+401+at)<<2)|(answered>=0?3:row==1?1:2);
        if(answered>=at){
            return ((start+t-answered+at)<<2)|(row==1?2:3);
        }
        if(t>=320+at)return ((start+320+at)<<2)|2;
        if(t>=168+at)return ((start+168+at)<<2)|1;
        if(t>=78+at)return ((start+78+at)<<2)|(row==1?1:2);
        return Math.max(1,start+at)<<2;
    }

    static final class Attend extends Goal {
        private final OathholdCitizen mob;
        private BlockPos destination;
        Attend(OathholdCitizen mob){
            this.mob=mob;
            setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        }
        @Override public boolean canUse(){
            if(mob.ticket==null || !mob.freeForWork() || !(mob.level() instanceof ServerLevel level))return false;
            BlockPos home=mob.workplace(),sill=home.offset(mob.ticket.u,1,3);
            return level.hasChunkAt(sill) && level.getBlockState(sill).is(Blocks.GILDED_BLACKSTONE);
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            var seat=mob.ticket;
            if(seat==null)return;
            long now=mob.level().getGameTime();
            int phase=Playbill.phase(seat.boat,now);
            var home=mob.workplace();
            var target=seat.spot(home,phase);
            if(!target.equals(destination)){
                destination=target;
                mob.getNavigation().stop();
            }
            var center=Vec3.atBottomCenterOf(target);
            if(mob.distanceToSqr(center)>.247){
                if(mob.getNavigation().isDone() || mob.tickCount%27==0)
                    mob.getNavigation().moveTo(center.x,center.y,center.z,.42);
            }else mob.getNavigation().stop();

            var origin=home.offset(seat.u-(seat.boat?80:-80),-1,-202);
            long answer=Playbill.answer(origin,seat.boat,now);
            long beat=seat.beat(now-phase,phase,answer);
            mob.theatreBeat(beat<0?4:beat);
            boolean girl=phase>=135+seat.delay() && phase<317+seat.delay();
            double x=origin.getX()+(seat.boat?80:-80)+.5+(girl?3.356:answer>=0?-1.66:-3.4);
            double z=home.getZ()+6.15;
            double y=home.getY()+(girl?6.54:4.818);
            mob.getLookControl().setLookAt(x,y,z,21,18);
            float to=(float)Math.toDegrees(Math.atan2(mob.getX()-x,z-mob.getZ()));
            if(mob.getNavigation().isDone()){
                mob.setYRot(Mth.rotLerp(.209F,mob.getYRot(),to));
                mob.setYBodyRot(mob.getYRot());
            }
        }
        @Override public void stop(){
            if(mob.ticket!=null && mob.freeForWork())mob.getNavigation().stop();
            destination=null;
            mob.theatreBeat(0);
        }
    }
}
