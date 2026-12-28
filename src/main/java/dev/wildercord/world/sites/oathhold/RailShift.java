package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;

/** The pillow and the foot may be in different chunks. A missing bed
 * or a visitor borrowing it must never move the visitor or start a
 * second sleeper there. The day clock, not time since spawning, owns
 * each change of watch. */
final class RailShift {
    private RailShift(){}
    private static boolean ready(OathholdCitizen a,BlockPos head,boolean occupied){
        var level=a.level();
        var foot=head.south();
        if(!level.hasChunkAt(head) || !level.hasChunkAt(foot))return false;
        var bed=level.getBlockState(head);
        var end=level.getBlockState(foot);
        return bed.getBlock() instanceof BedBlock && bed.is(end.getBlock()) &&
            bed.getValue(BedBlock.PART)==BedPart.HEAD && end.getValue(BedBlock.PART)==BedPart.FOOT &&
            bed.getValue(BedBlock.FACING)==net.minecraft.core.Direction.NORTH &&
            end.getValue(BedBlock.FACING)==net.minecraft.core.Direction.NORTH &&
            bed.getValue(BedBlock.OCCUPIED)==occupied;
    }

    static boolean rest(OathholdCitizen a,RailWatch watch){
        if(!watch.asleep(a.level().getOverworldClockTime()))return false;
        var head=watch.pillow(a.workplace());
        if(!ready(a,head,false))return false;
        var step=head.south(2);
        a.atLamp(false);
        var path=a.getNavigation();
        if(!step.closerToCenterThan(a.position(),1.22)){
            if(a.tickCount%23==0 || path.isDone() && a.tickCount%5==0)
                path.moveTo(step.getX()+.5,step.getY(),step.getZ()+.5,.58);
        }else{
            path.stop();
            a.setXxa(0);a.setZza(0);
            a.startSleeping(head);
        }
        return true;
    }
    static void wake(OathholdCitizen a,RailWatch watch){
        var p=watch.pillow(a.workplace());
        if(!watch.asleep(a.level().getOverworldClockTime()) || !p.equals(a.getSleepingPos().orElse(null))
                || !ready(a,p,true)){
            a.stopSleeping();
            a.getNavigation().stop();
        }
    }
}
