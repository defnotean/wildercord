package dev.wildercord.aura.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Only a teacher's invited visitor uses this. Walk once towards the
 * place the student was standing at the introduction. Don't chase the
 * student, call a combat goal or materialise on the other side of a wall. */
final class MasterArrival {
    private final Vec3 welcome,from,axis;
    private final MasterApproach step;
    private final long expires;
    private long next,inspect;
    private boolean moving,stopped,paused;

    MasterArrival(SwordMaster master,ServerPlayer pupil,long now){
        step=MasterApproach.of(MastersRules.schoolId(master.school()));
        from=master.position();
        welcome=pupil.position();
        axis=welcome.subtract(from).multiply(1,0,1).normalize();
        next=now+step.waitTicks();
        expires=now+118;
        float yaw=(float)Math.toDegrees(Math.atan2(-axis.x,axis.z));
        master.setYRot(yaw);
        master.setYBodyRot(yaw);
        master.setYHeadRot(yaw);
    }

    void settle(SwordMaster master){
        if(!stopped)master.getNavigation().stop();
        moving=false;
        stopped=true;
    }

    void visit(SwordMaster master,ServerLevel level,Player pupil,long now){
        if(pupil==null || !pupil.isAlive() || pupil.isSpectator() || pupil.level()!=level
                || !master.hasLineOfSight(pupil) || pupil.distanceToSqr(master)>12*12){
            settle(master);
            return;
        }
        master.getLookControl().setLookAt(pupil,32,22);
        if(stopped)return;
        if(now>=expires || pupil.position().distanceToSqr(welcome)>2.5*2.5
                || master.distanceToSqr(pupil)<2.43*2.43 || master.position().distanceToSqr(from)>7*7){
            settle(master);
            return;
        }
        if(now<next)return;
        if(moving){
            var path=master.getNavigation().getPath();
            if(path==null || path.isDone()){
                settle(master);
                return;
            }
            if(now>=inspect){
                inspect=now+3;
                // A spectator can arrive after the path was found.
                // Yield the path instead of pushing through them.
                var ahead=path.getNextEntityPos(master);
                if(!safe(master,level,BlockPos.containing(ahead))){
                    settle(master);
                    return;
                }
            }
            // Echo, for example, plants both feet to let the little
            // bells fall quiet before taking the final pair of steps.
            if(!paused && step.pause()>0 && master.position().subtract(from).dot(axis)>=2.16){
                paused=true;
                moving=false;
                master.getNavigation().stop();
                next=now+step.pause();
            }
            return;
        }
        Vec3 goal=welcome.subtract(axis.scale(step.space()));
        Vec3 off=new Vec3(-axis.z,0,axis.x).scale(step.side());
        if(walk(master,level,pupil,goal.add(off)) ||
                Math.abs(step.side())>.5 && walk(master,level,pupil,goal)){
            moving=true;
        }else settle(master);
    }

    private boolean walk(SwordMaster master,ServerLevel level,Player pupil,Vec3 goal){
        BlockPos base=BlockPos.containing(goal);
        for(int height:new int[]{0,1,-1}){
            var pos=base.offset(0,height,0);
            if(!safe(master,level,pos))continue;
            var end=Vec3.atBottomCenterOf(pos);
            if(end.distanceToSqr(pupil.position())<2.15*2.15 || end.distanceToSqr(master.position())<.5)continue;
            var nav=master.getNavigation();
            var path=nav.createPath(pos,0);
            if(path==null || !path.canReach() || path.getNodeCount()<2 || path.getNodeCount()>10)continue;
            boolean clear=true;
            for(int j=path.getNextNodeIndex();j<path.getNodeCount();j++){
                var at=path.getEntityPosAtNode(master,j);
                if(at.distanceToSqr(welcome)<2*2 || at.distanceToSqr(from)>7*7
                        || !safe(master,level,BlockPos.containing(at))){
                    clear=false;
                    break;
                }
            }
            if(clear && nav.moveTo(path,step.pace()))return true;
        }
        return false;
    }

    private boolean safe(SwordMaster master,ServerLevel level,BlockPos pos){
        if(!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos))return false;
        var floor=level.getBlockState(pos.below());
        if(!floor.isFaceSturdy(level,pos.below(),Direction.UP) || floor.is(Blocks.MAGMA_BLOCK)
                || floor.is(BlockTags.CAMPFIRES) || !level.getFluidState(pos).isEmpty()
                || level.getBlockState(pos).is(BlockTags.FIRE))return false;
        var body=master.getBoundingBox().move(Vec3.atBottomCenterOf(pos).subtract(master.position()));
        return level.noCollision(master,body)
                && level.getEntitiesOfClass(LivingEntity.class,body.inflate(.17,0,.17),
                    e->e!=master && e.isAlive() && !e.isSpectator()).isEmpty();
    }
}
