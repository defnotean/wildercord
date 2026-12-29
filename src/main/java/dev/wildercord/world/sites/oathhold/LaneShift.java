package dev.wildercord.world.sites.oathhold;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.Act.*;
import static java.lang.Math.*;

/** Go out to the side window, meet the neighbour, take a turn on the
 * outdoor seat, and go back to work. A clock can advance without a
 * loaded partner. It must never produce an invisible conversation. */
final class LaneShift extends Goal {
    private final OathholdCitizen mob;
    private BlockPos target;
    private long nextScan,asked=-1;
    private OathholdCitizen other;
    WindowCall call;
    private int pathAge;
    private boolean onPavement;
    private long lastRound=Long.MIN_VALUE;
    private int lastPhase=-1;

    LaneShift(OathholdCitizen m){
        mob=m;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }

    private boolean live(){
        var trip=mob.errand;
        if(trip==null || !mob.freeForWork())return false;
        var level=mob.level();
        if(!open(level.getOverworldClockTime()))return false;
        boolean nearby=false;
        for(var p:level.players())if(p.distanceToSqr(mob)<96*96){nearby=true;break;}
        if(!nearby)return false;
        var at=trip.marker(mob.workplace(),level.getGameTime());
        return level.hasChunkAt(at) && level.getBlockState(at).is(Blocks.CHISELED_TUFF_BRICKS)
            && level.getBlockState(at.offset(-trip.side(),0,0)).is(RoyalMasonry.BRASS);
    }

    @Override public boolean canUse(){
        if(mob.errand==null || mob.tickCount<nextScan)return false;
        nextScan=mob.tickCount+29+(mob.getId()&7);
        return mob.errand.phase(mob.level().getGameTime())<END && live();
    }

    @Override public boolean canContinueToUse(){
        var trip=mob.errand;
        if(trip==null || !mob.freeForWork() || trip.phase(mob.level().getGameTime())>=END)return false;
        return mob.tickCount%20!=0 || live();
    }

    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        pathAge=0;
        target=null;
        lastPhase=-1;
        onPavement=false;
        other=null;
        mob.getNavigation().stop();
    }
    @Override public void stop(){
        if(call!=null)call.end();
        if(other!=null && other.isAlive() && act(other.walkAbout())==CHAT
            && begin(other.walkAbout())==begin(mob.walkAbout()))other.walkAbout(0);
        mob.walkAbout(0);
        other=null;
        if(mob.errand!=null)mob.getNavigation().stop();
    }

    private void cueNow(long now,Act what){
        var trip=mob.errand;
        var l=trip.lane(now);
        long old=mob.walkAbout();
        if(act(old)==what && craft(old)==l.trade() && storyId(old)==trip.story(now))return;
        mob.walkAbout(cue(now,what,l.trade(),trip.story(now),trip.keeper()));
    }

    private boolean approach(BlockPos at,double dx,double dz,boolean sitting,double speed){
        double x=at.getX()+.5+dx,y=at.getY()+(sitting?.5:0),z=at.getZ()+.5+dz;
        if(!at.equals(target)){target=at;pathAge=0;}
        double range=hypot(x-mob.getX(),z-mob.getZ());
        if(abs(mob.getY()-y)<.22 && range<(sitting?.195:.278)){
            mob.getNavigation().stop();
            pathAge=0;
            return true;
        }
        if(range<1.57 && abs(mob.getY()-y)<.72){
            mob.getNavigation().stop();
            mob.getMoveControl().setWantedPosition(x,y,z,range<.72?.31:.424);
        }else if(pathAge==0 || pathAge%43==0 || mob.getNavigation().isDone() && pathAge%17==0){
            mob.getNavigation().moveTo(x,at.getY(),z,speed);
        }
        pathAge++;
        return false;
    }
    private void face(double x,double y,double z){
        mob.getLookControl().setLookAt(x,y,z,35,24);
        float yaw=(float)toDegrees(atan2(mob.getX()-x,z-mob.getZ()));
        mob.setYRot(Mth.rotLerp(.29F,mob.getYRot(),yaw));
        mob.setYBodyRot(mob.getYRot());
    }
    private boolean talking(long now){
        if(call!=null){
            if(!call.tick(now))return false;
            mob.getNavigation().stop();
            var focus=call.focus(mob);
            face(focus.getX(),focus.getEyeY(),focus.getZ());
            return true;
        }
        if(act(mob.walkAbout())!=CHAT)return false;
        long start=begin(mob.walkAbout());
        if(now-start>=TURNS*CHANGE+48 || now<start || other==null || !other.isAlive()
                || !other.freeForWork() || act(other.walkAbout())!=CHAT
                || begin(other.walkAbout())!=start || mob.distanceToSqr(other)>8.6){
            mob.walkAbout(0);
            other=null;
            return false;
        }
        mob.getNavigation().stop();
        face(other.getX(),other.getEyeY(),other.getZ());
        return true;
    }
    private void speak(LaneTrip trip,Lane l,long now){
        if(!trip.keeper() || asked==trip.round(now) || mob.tickCount%5!=0)return;
        var list=mob.level().getEntitiesOfClass(OathholdCitizen.class,mob.getBoundingBox().inflate(2.92,1,2.92));
        for(var b:list){
            var guest=b.errand;
            if(guest==null || guest.keeper() || !guest.lane(now).equals(l) || !b.freeForWork()
                || act(b.walkAbout())!=BROWSE || !mob.hasLineOfSight(b) || b.distanceToSqr(mob)>7.1)continue;
            var shift=b.windowShift;
            if(shift==null || shift.call!=null)continue;
            asked=trip.round(now);
            if(WindowCall.meet(mob,b,l,now))return;
            other=b;shift.other=mob;
            mob.walkAbout(cue(now,CHAT,l.trade(),trip.story(now),true));
            b.walkAbout(cue(now,CHAT,l.trade(),trip.story(now),false));
            return;
        }
    }

    @Override public void tick(){
        var trip=mob.errand;
        if(trip==null)return;
        long now=mob.level().getGameTime();
        long hour=mob.level().getOverworldClockTime();
        int t=trip.phase(now);
        var l=trip.lane(now);
        var home=mob.workplace();
        int s=trip.side();
        if(lastRound!=trip.round(now) || t<lastPhase){
            lastRound=trip.round(now);
            onPavement=false;
            target=null;
        }
        lastPhase=t;
        if(talking(now))return;
        boolean seller=trip.keeper();
        double pace=.556+(mob.style()&3)*.035;
        if(t>=BACK){
            if(approach(home,0,0,false,pace)){
                cueNow(now,REST);
                face(home.getX()+.5,home.getY()+1.3,home.getZ()+.5+(seller?-s:s)*4);
            }else cueNow(now,trip.delivery(now,hour,mob.archetype(),true));
            return;
        }

        // The unobstructed strip runs the length of each building. Take
        // the nearer corner before turning into the lane on long errands.
        if(!onPavement && !seller){
            int cornerZ=Lane.center(l.z())+19*s;
            var corner=home.offset(l.x(2)-trip.x(),0,cornerZ-trip.z());
            if(mob.distanceToSqr(corner.getX()+.5,corner.getY(),corner.getZ()+.5)>5.2
                   && mob.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(trip.standingAt(home,l)))>134 && pathAge<148){
                cueNow(now,trip.delivery(now,hour,mob.archetype(),false));
                approach(corner,0,0,false,pace);
                return;
            }
        }
        onPavement=true;
        if(t>=TEA && trip.settles(now)){
            var seat=trip.spot(home,l,1,-3);
            var state=mob.level().getBlockState(seat);
            if(state.is(Blocks.QUARTZ_SLAB) || state.is(Blocks.SPRUCE_SLAB)){
                if(approach(seat,.269*s,0,true,pace)){
                    face(mob.getX()+4*s,mob.getY()+1.21,mob.getZ()-.23);
                    cueNow(now,t>=BACK-18?RISE:switch(l.trade().ward()){
                        case 1->READ;
                        case 2->BREAK;
                        default->SIP;
                    });
                }else cueNow(now,REST);
                return;
            }
        }
        if(t>=TEA){
            if(mob.archetype()==OathholdCitizenRules.Archetype.STREET_SWEEPER){
                var paving=trip.spot(home,l,2,3);
                if(approach(paving,0,0,false,pace)){
                    face(mob.getX()+s*3,mob.getY()+.19,mob.getZ()+1.25);
                    cueNow(now,SWEEP);
                }else cueNow(now,REST);
            }else if(approach(home,0,0,false,pace)){
                cueNow(now,REST);
            }else cueNow(now,trip.delivery(now,hour,mob.archetype(),true));
            return;
        }

        var stop=trip.standingAt(home,l);
        if(!approach(stop,-.074*s,trip.station()*.125*s,false,pace)){
            cueNow(now,trip.delivery(now,hour,mob.archetype(),false));return;
        }
        var desk=trip.spot(home,l,1,0);
        face(desk.getX()+.5,desk.getY()+1.157,desk.getZ()+.5);
        cueNow(now,seller?COUNTER:BROWSE);
        // Let a pair that has walked from the far corner finish before tea.
        if(t>=OUT-112 && t<=BACK-TURNS*CHANGE-232)speak(trip,l,now);
    }
}
