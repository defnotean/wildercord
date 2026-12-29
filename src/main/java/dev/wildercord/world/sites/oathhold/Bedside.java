package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;

/** A resident learns about a missing or occupied bed at home. Leave
 * the approach to a sleeping visitor open if there is room. Any
 * temporary place is a real step inside this resident's own room. */
final class Bedside {
    enum State { CLEAR, TAKEN, MISSING, BLOCKED }
    private State reason;
    private final BlockPos head;
    private @Nullable Walk back;
    private long check;
    private int clear;
    private boolean resting;
    static State bedding(OathholdCitizen person,BlockPos head,Direction facing){
        var level=person.level();
        var foot=head.relative(facing.getOpposite());
        if(!level.hasChunkAt(head) || !level.hasChunkAt(foot))return State.BLOCKED;
        var a=level.getBlockState(head);
        var b=level.getBlockState(foot);
        if(!(a.getBlock() instanceof BedBlock) || a.getBlock()!=b.getBlock()
                || a.getValue(BedBlock.PART)!=BedPart.HEAD || b.getValue(BedBlock.PART)!=BedPart.FOOT
                || a.getValue(BedBlock.FACING)!=facing || b.getValue(BedBlock.FACING)!=facing)return State.MISSING;
        return a.getValue(BedBlock.OCCUPIED) || b.getValue(BedBlock.OCCUPIED)?State.TAKEN:State.CLEAR;
    }
    static State inspect(OathholdCitizen person,BlockPos head,Direction facing){
        var state=bedding(person,head,facing);
        if(state!=State.CLEAR)return state;
        var level=person.level();
        var foot=head.relative(facing.getOpposite());
        if(!level.getBlockState(head.above()).getCollisionShape(level,head.above()).isEmpty()
                || !level.getBlockState(foot.above()).getCollisionShape(level,foot.above()).isEmpty())return State.BLOCKED;
        var mattress=new AABB(head).minmax(new AABB(foot)).deflate(.051).expandTowards(0,.46,0);
        return level.getEntitiesOfClass(LivingEntity.class,mattress,
            m->m!=person && !m.isSpectator() && m.isAlive()).isEmpty()?State.CLEAR:State.TAKEN;
    }
    static boolean inRoom(Walk path,int k,int pillow){
        int mark=path.step(k);
        int dx=x(mark)-x(pillow),dz=z(mark)-z(pillow);
        return k>0 && k>=path.last()-3 && !path.stair(k) && !path.slab(k) && !path.door(k)
            && y(mark)==y(pillow) && dx*dx+dz*dz<=13;
    }
    private static boolean safe(OathholdCitizen p,BlockPos here){
        var l=p.level();
        if(!l.hasChunkAt(here) || !l.getBlockState(here.below()).isCollisionShapeFullBlock(l,here.below())
                || !l.getBlockState(here).isAir() || !l.getBlockState(here.above()).isAir())return false;
        for(var d:Direction.Plane.HORIZONTAL)if(l.getBlockState(here.relative(d)).getBlock() instanceof DoorBlock)return false;
        var box=p.getBoundingBox().move(Vec3.atBottomCenterOf(here).subtract(p.position()));
        return l.noCollision(p,box) && l.getEntitiesOfClass(LivingEntity.class,box.inflate(.15),
            other->other!=p && other.isAlive() && !other.isSpectator()).isEmpty();
    }
    private static boolean see(OathholdCitizen actor,Vec3 eye,BlockPos head){
        var target=Vec3.atCenterOf(head).add(0,.259,0);
        return eye.distanceToSqr(target)<19 && actor.level().clip(new ClipContext(eye,target,
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor)).getType()==HitResult.Type.MISS;
    }
    Bedside(OathholdCitizen actor,Home room,BlockPos base,State state,long now){
        reason=state==State.CLEAR?State.BLOCKED:state;
        head=at(base,room.pillow);
        check=now+36;
        var path=room.sleep;
        var marks=new ArrayList<BlockPos>(4);
        for(int i=path.last();i>0 && inRoom(path,i,room.pillow);i--){
            int m=path.step(i);
            var spot=at(base,m);
            if(!safe(actor,spot) || !see(actor,Vec3.atBottomCenterOf(spot).add(0,actor.getEyeHeight(),0),head))break;
            marks.add(new BlockPos(x(m),y(m),z(m)));
            if(marks.size()==3)break;
        }
        if(marks.size()>1)back=new Walk(marks,1,0);
    }
    String reason(){
        return switch(reason){
            case TAKEN->"There’s someone in my bed. Let them rest. I’ll wait over here until it’s free.";
            case MISSING->"My bed’s gone. The pillow used to be right here. I’ll get what rest I can.";
            default->"I can’t get into bed. There’s hardly room to turn round. I’ll stay up a little longer.";
        };
    }
    boolean settled(){return resting;}
    State state(){return reason;}
    /** A brief gap while someone is crossing the room isn't permission
     * to lie down. Check again on the physical approach before sleeping. */
    static int consecutive(int prior,State current,boolean visible){
        return visible && current==State.CLEAR?Math.min(2,prior+1):0;
    }
    @Nullable Task waitForRoom(AfterWork day,Home home,BlockPos base,double pace,long now){
        var actor=day.actor;
        if(actor.position().distanceToSqr(Vec3.atCenterOf(head))>20.25 || Math.abs(actor.getY()-head.getY())>1.22)
            return null;
        if(back!=null){
            var next=at(base,back.end());
            if(safe(actor,next)){
                var progress=day.feet.go(base,back,false,pace*.81);
                if(progress==AlongTheStreet.Progress.WALKING)return LEAVE;
            }
            actor.getNavigation().stop();day.feet.loseWay();
            back=null;
        }
        resting=true;
        if(now>=check){
            check=now+37+Math.floorMod(actor.style(),19);
            if(see(actor,actor.getEyePosition(),head)){
                var actual=inspect(actor,head,home.head);
                if(actual!=State.CLEAR)reason=actual;
                clear=consecutive(clear,actual,true);
                if(clear>=2)return null;
                day.feet.look(head.getX()+.5-actor.getX(),head.getZ()+.5-actor.getZ(),.62F);
                actor.getLookControl().setLookAt(head.getX()+.5,head.getY()+.64,head.getZ()+.5,39,21);
            }else clear=0;
        }
        return clear>0?WATCH:RECOVER;
    }
}
