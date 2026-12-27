package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

import static dev.wildercord.world.sites.oathhold.MarketDay.Stop.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static java.lang.Math.*;

/** Natural walking, facing and a two-person conversation. Start the
 * clock only when both people have actually reached their places.
 * A sale, a question or trouble in the street always takes priority. */
final class MarketRounds extends Goal {
    final MarketDay day;
    private final OathholdCitizen me;
    private OathholdCitizen partner;
    private MarketDay.Stop task;
    private BlockPos counter,goal;
    private boolean ready;
    private long talked=Long.MIN_VALUE;
    private int walkTime;
    MarketRounds(OathholdCitizen c,MarketDay shift){
        me=c;day=shift;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return me.freeForWork();}
    @Override public boolean canContinueToUse(){return me.freeForWork();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        task=null;
        counter=me.workplace();
        me.getNavigation().stop();
    }
    @Override public void stop(){
        end();
        ready=false;
        me.getNavigation().stop();
    }
    private void end(){
        if(partner!=null && partner.market!=null && partner.market.partner==me){
            partner.market.partner=null;
            partner.walkAbout(0);
        }
        partner=null;
        me.walkAbout(0);
    }

    private void look(double x,double y,double z){
        me.getLookControl().setLookAt(x,y,z,29,19);
        float yaw=(float)toDegrees(atan2(me.getX()-x,z-me.getZ()));
        me.setYRot(Mth.rotLerp(.32F,me.getYRot(),yaw));
        me.setYBodyRot(me.getYRot());
    }

    private void meet(long now,long date){
        if(day.side()>0 || me.tickCount%5!=0 || talked==date)return;
        for(var guest:me.level().getEntitiesOfClass(OathholdCitizen.class,me.getBoundingBox().inflate(3,1,3))){
            var other=guest.market;
            if(other==null || other.task!=BREAK || !other.ready || other.partner!=null
                || other.day.side()<0 || other.day.front()!=day.front() || day.square()!=other.day.square()
                || !guest.freeForWork() || guest.distanceToSqr(me)>7.5 || !me.hasLineOfSight(guest))continue;
            partner=guest;
            other.partner=me;
            talked=other.talked=date;
            me.walkAbout(day.announcement(now));
            guest.walkAbout(other.day.announcement(now));
            return;
        }
    }

    private boolean walk(){
        double x=goal.getX()+.5,z=goal.getZ()+.5;
        double range=hypot(x-me.getX(),z-me.getZ()),dy=abs(goal.getY()-me.getY());
        if(range<.265 && dy<.3){
            if(!ready)me.getNavigation().stop();
            return true;
        }
        if(range<1.46 && dy<.62){
            me.getNavigation().stop();
            me.getMoveControl().setWantedPosition(x,goal.getY(),z,range>.68?.45:.233);
        }else if(walkTime++%22==0 && me.level().hasChunkAt(goal)){
            me.getNavigation().moveTo(x,goal.getY(),z,.514+.035*(me.style()&3));
        }
        return false;
    }
    @Override public void tick(){
        long now=me.level().getGameTime();
        long hour=me.level().getOverworldClockTime();
        var next=day.station(hour);
        if(next!=task){
            end();
            task=next;
            goal=day.where(counter,next);
            walkTime=0;
            ready=false;
            me.getNavigation().stop();
        }
        ready=walk();
        if(!ready){
            if(partner!=null)end();
            return;
        }
        if(task==BREAK){
            if(partner!=null && (!partner.isAlive() || !partner.freeForWork() || partner.market==null
                    || partner.market.partner!=me || me.distanceToSqr(partner)>8.15 ||
                    now-begin(me.walkAbout())>=CHANGE*TURNS || !me.hasLineOfSight(partner)))end();
            if(partner==null)meet(now,floorDiv(hour,24000L));
            if(partner!=null){
                look(partner.getX(),partner.getEyeY(),partner.getZ());
                return;
            }
        }
        // Watch the approach at work. Check the roof on the lamp
        // round. Look for the other stallholder during the break.
        double dx=switch(task){
            case DESK->.217*sin((now+me.getId()*72)*.031);
            case CALL->day.side()*2.7;
            case CLOSE->-day.side()*3.2;
            case BREAK->-day.side()*2;
        };
        double dz=task==BREAK?0:task==CLOSE?-1.3:3.1;
        double dy=task==CLOSE?2.12:task==CALL?-.77:.02;
        look(goal.getX()+.5+dx,me.getEyeY()+dy,goal.getZ()+.5+day.front()*dz);
    }
}
