package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;

/** The same public clock runs the cars and the platforms. No tickets
 * or citizens are sent into an unloaded station. */
final class SwanShift extends Goal {
    private final OathholdCitizen who;
    final SwanFolk office;
    private final int at,side;
    private final BlockPos home;
    private BlockPos last;
    private int step;

    SwanShift(OathholdCitizen person,SwanFolk posting){
        who=person;
        office=posting;
        at=posting.route();
        var p=posting.post();
        side=posting.work()==SwanFolk.Work.CART?cartSide(p.lz()):side(at);
        home=person.workplace().offset(-p.lx(),-p.ly(),-p.lz());
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return who.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){who.getNavigation().stop();last=null;}

    private void walk(int x,int y,int z,double dx,double dy,double dz,double speed){
        var to=home.offset(x,y,z);
        if(!to.equals(last)){
            who.getNavigation().stop();
            last=to;step=0;
        }
        var spot=Vec3.atBottomCenterOf(to);
        double r=who.distanceToSqr(spot);
        if(r>.59){
            if(r<1.732 && abs(spot.y-who.getY())<.264){
                who.getNavigation().stop();
                who.getMoveControl().setWantedPosition(spot.x,spot.y,spot.z,.329);
            }else if(step++%46==0 && who.level().hasChunkAt(to))
                who.getNavigation().moveTo(spot.x,spot.y,spot.z,speed);
            return;
        }
        who.getNavigation().stop();
        who.getLookControl().setLookAt(spot.x+dx,spot.y+1.514+dy,spot.z+dz,24,24);
        who.setYRot(Mth.rotLerp(.146F,who.getYRot(),(float)toDegrees(atan2(-dx,dz))));
        who.setYBodyRot(who.getYRot());
    }
    @Override public void tick(){
        long now=who.level().getGameTime();
        int due=in(now,at),j=phase(now),z=SwanLine.stop(at).z;
        var post=office.post();
        switch(office.work()){
            case BOOTH->{
                int k=floorMod(now+at*27,575);
                int seat=k<124?-1:k<394?0:1;
                walk(platform(at),1,z+seat,-side*3,k<120?-.812:0,-seat,.351);
                if(k==328 || k==77 || due==18)who.triggerWorkSwing();
            }
            case PLATFORM->{
                int gap=floorMod(now+at*29,410);
                boolean ready=due<22 || gap<257;
                walk(platform(at)+(ready?0:side),Y+1,z+(ready?-3:3),-4*side,0,ready?2:-2,.492);
                if(due==13 || due==0 && j==HOLD-22)who.triggerWorkSwing();
            }
            case PURSER->{
                boolean call=due<84 || due>GAP-HOLD-121;
                int target=call?z:z+SwanLine.stop(at).stairs()*13;
                walk(call?X+5*side:X+4*side,1,target,call?2*side:-3*side,call?.083:0,
                    call?0:SwanLine.stop(at).stairs()*3,.622);
                if(due==79 || due==12)who.triggerWorkSwing();
            }
            case CART->{
                boolean open=floorMod(now+post.lz(),409)<294;
                walk(post.lx(),1,post.lz()+(open?0:2),open?-2*side:side,-.364,open?1:-2,.337);
                if(floorMod(now+post.lz(),409)==342)who.triggerWorkSwing();
            }
            case PASSER->{
                int order=office.sequence(),m=floorMod(now+87L*at+order*183,756+order*53);
                int k=m<172?0:m<267?1:m<458?2:m<562?1:0;
                int homeZ=post.lz(),delta=z-homeZ;
                int x=k==0?post.lx():X+side*(k==1?order+1:5);
                int foot=k==0?homeZ:k==1?homeZ+delta/2:z+(order==0?-2:order==1?2:0);
                boolean crossing=order==2 && m>=584 && m<=774;
                if(crossing){x=X-4*side;foot=homeZ+3;}
                walk(x,1,foot,(crossing?-side:side)*(k==0?4:2),k==0 && due<37?6:.123,k==1?signum(delta):0,.445+.042*order);
                if(m==294 || m==543)who.triggerWorkSwing();
            }
            default->{}
        }
    }
}
