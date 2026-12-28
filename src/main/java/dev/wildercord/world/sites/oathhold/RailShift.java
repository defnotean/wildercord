package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;

/** The pillow and the foot may be in different chunks. A missing bed
 * or a visitor borrowing it must never move the visitor or start a
 * second sleeper there. The day clock, not time since spawning, owns
 * each change of watch. */
final class RailShift {
    private RailShift(){}
    interface Tenant extends Procession {
        BlockPos pillow(BlockPos home);
        boolean asleep(long time);
        Direction head();
    }
    private static boolean ready(OathholdCitizen a,BlockPos head,Direction facing,boolean occupied){
        var level=a.level();
        var foot=head.relative(facing.getOpposite());
        if(!level.hasChunkAt(head) || !level.hasChunkAt(foot))return false;
        var bed=level.getBlockState(head);
        var end=level.getBlockState(foot);
        return bed.getBlock() instanceof BedBlock && bed.is(end.getBlock()) &&
            bed.getValue(BedBlock.PART)==BedPart.HEAD && end.getValue(BedBlock.PART)==BedPart.FOOT &&
            bed.getValue(BedBlock.FACING)==facing &&
            end.getValue(BedBlock.FACING)==facing &&
            bed.getValue(BedBlock.OCCUPIED)==occupied;
    }

    static boolean rest(OathholdCitizen a,Tenant watch){
        if(!watch.asleep(a.level().getOverworldClockTime()))return false;
        var head=watch.pillow(a.workplace());
        if(!ready(a,head,watch.head(),false))return false;
        var step=head.relative(watch.head().getOpposite(),2);
        a.atLamp(false);
        var path=a.getNavigation();
        // Vanilla navigation can stop just over a block short of
        // a bed. Finish on foot after reaching the mouth of the bay.
        double dx=step.getX()+.5-a.getX(),dz=step.getZ()+.5-a.getZ();
        double range=Math.hypot(dx,dz);
        if(range>2.25 || Math.abs(step.getY()-a.getY())>.14){
            if(a.tickCount%23==0 || path.isDone() && a.tickCount%5==0)
                path.moveTo(step.getX()+.5,step.getY(),step.getZ()+.5,.58);
            return true;
        }
        path.stop();
        a.setXxa(0);a.setZza(0);
        if(range>.27){
            double stride=Math.min(.138,range)/range;
            double toe=stride+.30/range;
            if(StreetStep.paved(a.level(),a.getX()+dx*toe,step.getY(),a.getZ()+dz*toe)){
                a.move(net.minecraft.world.entity.MoverType.SELF,
                    new net.minecraft.world.phys.Vec3(dx*stride,0,dz*stride));
                float face=(float)Math.toDegrees(Math.atan2(-dx,dz));
                a.setYRot(face);a.setYHeadRot(face);a.setYBodyRot(face);
            }
        }else if(a.level().noCollision(a,a.getBoundingBox().move(dx,0,dz))){
            a.startSleeping(head);
        }
        return true;
    }
    static void wake(OathholdCitizen a,Tenant watch){
        var p=watch.pillow(a.workplace());
        if(!watch.asleep(a.level().getOverworldClockTime()) || !p.equals(a.getSleepingPos().orElse(null))
                || !ready(a,p,watch.head(),true)){
            a.stopSleeping();
            a.getNavigation().stop();
        }
    }
}
