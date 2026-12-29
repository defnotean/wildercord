package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Knock;
import static dev.wildercord.content.WildercordSounds.house;
import dev.wildercord.world.sites.oathhold.Petition;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.aura.world.SectDuty.*;
import static java.lang.Math.*;

/** A short gathering, hosted by the person the player chose. Other
 * visitors and regular duties have priority. Invitations never survive
 * a chunk unload. Only finishing the gathering can spend the day's visit. */
final class SchoolCircle {
    private static final class Place {
        final SectMember member;
        final BlockPos at;
        final int order;
        int finish;
        float bearing;
        Place(SectMember member,BlockPos at,int order){this.member=member;this.at=at;this.order=order;}
        boolean ready(){return at.closerToCenterThan(member.position(),1.16);}
    }
    private static final int[][] STONES={{3,0},{2,2},{0,3},{-2,2},{-3,0},{-2,-2},{0,-3},{2,-2}};
    private static final int[][] MARKS={{5,0},{3,3},{0,5},{-3,3},{-5,0},{-3,-3},{0,-5},{3,-3}};
    // Six staggered starts, the longest actual form (216), then room
    // to return to guard. The player's response window stays 31 ticks.
    static final int BELL=248,END=BELL+43;
    private SchoolCompany story;
    private long lease;
    private final SectMember lead;
    private final ServerPlayer guest;
    private final Petition road;
    private final boolean drills;
    private final long invitation,day;
    private final List<Place> seats=new ArrayList<>(6);
    private long called=-1,start=-1;
    private boolean wasDown,bowed;

    private SchoolCircle(SectMember lead,ServerPlayer guest,Petition road,boolean drills){
        this.lead=lead;
        this.guest=guest;
        this.road=road;
        this.drills=drills;
        this.invitation=lead.level().getGameTime();
        this.day=Friendship.day(lead);
    }

    private static boolean free(SectMember m,boolean practice){
        if(!Knock.peaceful(m) || m.isRemoved() || !m.resident() || SpareLesson.reserved(m)
            || m.company().busy() || m.onDuty(m.level().getOverworldClockTime()))return false;
        if(practice && (m.life().hungry() || m.life().tired() || m.wrist()!=0 || SpareLesson.resting(m)))return false;
        var p=m.plan();
        if(p.beat()!=SectDay.Beat.NONE)return false;
        return switch(p.duty()){
            case SLEEP,SNOOZE,PREPARE,COOK,SERVE,DELIVER,PROVISIONS,EAT,FETCH,DRAW_WATER,WATER,FISH,HUNT,STALK,TAKE,CREEL,HAUL -> false;
            default -> true;
        };
    }

    static @Nullable String invite(SectMember m,ServerPlayer p,Petition r,boolean drills){
        if(m.inCircle() || !free(m,drills))return "I need a break first. Look for me on the practice ground or after class.";
        if(!Knock.peaceful(p) || !Knock.free(p,m))return "Finish with your friend first. I can wait.";
        var group=new SchoolCircle(m,p,r,drills);
        if(group.neighbours(p.level()).isEmpty())return "We need a classmate. Try the practice ground when the class is free.";
        // The rest of the school keeps its schedule while the player
        // reads. Pick the actual participants only after the page closes.
        m.circle=group;
        return null;
    }

    private List<SectMember> neighbours(ServerLevel level){
        return level.getEntitiesOfClass(SectMember.class,lead.getBoundingBox().inflate(14,1.25,14),
            m->m!=lead && !m.busy() && lead.school()==m.school() && lead.campus()==m.campus()
                && lead.address()==m.address() && m.distanceToSqr(lead)<14*14 && free(m,drills)
                && (!drills || m.rank().sword()) && m.hasLineOfSight(lead));
    }

    private boolean call(ServerLevel level,long now){
        var pupils=neighbours(level);
        pupils.sort(Comparator.comparingDouble(m->m.distanceToSqr(lead)));
        var home=lead.blockPosition();
        var floor=new ArrayList<BlockPos>();
        for(var d:drills?MARKS:STONES){
            var pos=home.offset(d[0],0,d[1]);
            if(!level.hasChunkAt(pos) || !level.getBlockState(pos.below()).isSolidRender()
                || pos.closerToCenterThan(guest.position(),1.1))continue;
            if(level.getBlockState(pos).getCollisionShape(level,pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level,pos.above()).isEmpty()
                && level.getFluidState(pos).isEmpty())floor.add(pos);
        }
        seats.add(new Place(lead,home,0));
        int attempts=0;
        for(var m:pupils){
            if(floor.isEmpty() || seats.size()==6 || attempts>=16)break;
            floor.sort(Comparator.comparingDouble(q->q.distToCenterSqr(m.position())));
            for(int i=0;i<min(2,floor.size());i++){
                var q=floor.get(i);
                attempts++;
                Path path=m.getNavigation().createPath(q,0);
                if(path==null || !path.canReach())continue;
                m.circle=this;
                m.reconsider();
                seats.add(new Place(m,q,seats.size()));
                floor.remove(i);
                m.getNavigation().moveTo(path,.72);
                break;
            }
        }
        if(seats.size()<2 || !Knock.reserve(guest,lead,100))return false;
        lease=now+100;
        called=now;
        lead.tell(Component.literal(drills?"Leave room for your partner.":"There's room for one more."),now+64);
        lead.playSound(drills?house("cloth",SoundEvents.WOOL_STEP):house("lid",SoundEvents.WOOD_HIT),.35F,.95F);
        return true;
    }

    private void release(SectMember member){
        if(member.circle!=this)return;
        member.circle=null;
        member.quiet();
        member.getNavigation().stop();
        member.reconsider();
    }
    private void close(){
        if(lease>0 && !guest.isRemoved())Knock.finish(guest,lead);
        lease=0;
        for(var place:seats)release(place.member);
        release(lead);
        seats.clear();
    }
    void interrupt(SectMember m){
        if(m==lead)close();
        else{
            release(m);
            seats.removeIf(s->s.member==m);
        }
    }
    private void report(String note){guest.sendOverlayMessage(Component.literal(note).withColor(0xffdf82));}
    private boolean valid(ServerLevel level,long now){
        return lead.circle==this && lead.level()==level && !lead.isRemoved() && Knock.peaceful(lead)
            && Knock.peaceful(guest) && !guest.isRemoved() && guest.level()==level && Knock.free(guest,lead)
            && guest.distanceToSqr(lead)<=144 && day==Friendship.day(lead)
            && now-invitation<FolkTalk.TIMEOUT+480 && (called<0 || now-called<450);
    }

    /** Only the leader changes group state. Participants may be ticked
     * before or after the caller, including when someone walks away. */
    boolean tick(SectMember m,ServerLevel level,long now){
        if(!valid(level,now)){close();return false;}
        if(m==lead){
            if(called<0 && (!free(lead,drills) || !call(level,now))){
                report("Everyone needs room to gather. Try again outside.");
                close();
                return false;
            }
            if(now+32>=lease){
                if(!Knock.reserve(guest,lead,100)){close();return false;}
                lease=now+100;
            }
            for(int i=seats.size()-1;i>0;i--){
                var s=seats.get(i);
                if(s.member.circle!=this || s.member.level()!=level || !Knock.peaceful(s.member) || s.member.isRemoved()
                    || (start>=0 || now-called>=143) && (!s.ready() || !s.member.hasLineOfSight(lead)
                        || !lead.hasLineOfSight(s.member))){
                    release(s.member);
                    seats.remove(i);
                }
            }
            if(seats.size()<2 || !seats.getFirst().ready()){
                report("Let's meet again when the class is free.");
                close();
                return false;
            }
            if(start<0 && now-called>=28 && seats.stream().allMatch(Place::ready)){
                start=now;
                wasDown=guest.isShiftKeyDown();
                story=new SchoolCompany(lead,guest,seats.stream().skip(1).map(s->s.member).toList(),drills);
                for(var s:seats){
                    s.member.quiet();
                    if(drills && s.member.rank().sword()){
                        int delay=18+s.order*2;
                        s.finish=delay+s.member.classStart(now+delay);
                        s.bearing=facing(s);
                    }
                }
            }
            if(start>=0 && conduct(level,now))return false;
        }
        for(var s:seats)if(s.member==m){
            move(s,now);
            return true;
        }
        release(m);
        return false;
    }

    int elapsed(long now){return start<0?-1:(int)(now-start);}

    private void move(Place s,long now){
        var m=s.member;
        if(!s.ready()){
            m.attend(TRAVEL);
            if(m.getNavigation().isDone() && (now-called)%16==0)
                m.getNavigation().moveTo(s.at.getX()+.5,s.at.getY(),s.at.getZ()+.5,.79);
            return;
        }
        m.getNavigation().stop();
        int time=elapsed(now);
        int beat=time-s.order*2;
        var voice=story==null?null:story.focus(m,now);
        Vec3 goal=voice!=null?voice.position():m==lead?guest.position():lead.position();
        float yaw=(float)toDegrees(atan2(m.getX()-goal.x,goal.z-m.getZ()));
        boolean practice=drills && s.finish>0 && time<s.finish;
        if(practice && beat>=4)yaw=s.bearing;
        m.face(Mth.rotLerp(.28F,m.getYRot(),yaw));
        if(start<0 || beat<0)m.attend(WAIT);
        else if(beat<18 || time>=BELL && time<BELL+31)m.attend(BOW);
        else if(time>=BELL)m.attend(LISTEN);
        else if(practice)m.attend(DRILL);
        else if(story.speaking(m,now) && (drills || time>=60))m.attend(SOCIAL);
        else if(drills)m.attend(voice==null?WATCH:LISTEN);
        else{
            int lift=m==lead?32:32+(m.seat()*7+s.order*3)%16;
            if(beat<lift)m.attend(m==lead || s.order==1?SERVE:LISTEN);
            else if(beat<109+s.order*3){
                m.attend(EAT);
                if(beat==lift+1)m.playSound(house("cups",SoundEvents.WOOD_HIT),.16F,.94F+.07F*(s.order%3));
                if(beat==lift+21)m.playSound(SoundEvents.GENERIC_EAT.value(),.12F,.91F+.04F*(m.seat()%6));
            }else m.attend(voice==null?WAIT:LISTEN);
        }
    }

    /** No pursuit during an exercise. Pick an open lane once, turn into
     * it while opening the stance, then hold it until the recovery. */
    private float facing(Place seat){
        var self=seat.member;
        float aim=self.getYRot();
        double score=Double.NEGATIVE_INFINITY;
        for(int k=0;k<16;k++){
            double angle=k*PI/8;
            double dx=-sin(angle),dz=cos(angle);
            var end=self.position().add(dx*2.55,1.3,dz*2.55);
            var level=self.level();
            var block=BlockPos.containing(end);
            if(!level.hasChunkAt(block) || !level.getBlockState(block).getCollisionShape(level,block).isEmpty())continue;
            double room=end.distanceToSqr(guest.position().add(0,1.3,0))*.82;
            for(var neighbour:seats)if(neighbour!=seat)
                room=min(room,end.distanceToSqr(neighbour.member.position().add(0,1.3,0)));
            if(self!=lead){
                var out=self.position().subtract(lead.position()).normalize();
                room+=8*(dx*out.x+dz*out.z);
            }
            if(room>score){score=room;aim=(float)toDegrees(angle);}
        }
        return aim;
    }

    static boolean salute(int beat,boolean down,boolean prior){return beat>=BELL && beat<BELL+31 && down && !prior;}
    private boolean conduct(ServerLevel level,long now){
        int beat=elapsed(now);
        if(beat==BELL-48)report("Tap Sneak at the bell to bow with the class.");
        story.tick(now,beat);
        if(beat==BELL){
            lead.playSound(house("toll",SoundEvents.BELL_BLOCK),.76F,.94F+(lead.school()%5)*.028F);
            report("Bow together!");
            for(var s:seats){
                var m=s.member;
                level.sendParticles(ParticleTypes.END_ROD,m.getX(),m.getY()+2,m.getZ(),5,.24,.11,.24,.018);
            }
        }
        boolean down=guest.isShiftKeyDown();
        if(!bowed && salute(beat,down,wasDown) && guest.hasLineOfSight(lead) && guest.distanceToSqr(lead)<=64){
            bowed=true;
            var pupil=seats.get(1).member;
            pupil.tell(Component.literal(drills?"Just like that.":"To the hands that made it."),now+46);
            pupil.playSound(house("cloth",SoundEvents.WOOL_STEP),.26F,1.05F);
        }
        wasDown=down;
        if(beat<END)return false;
        var roll=CourtRoll.of(guest);
        var next=roll.visit(road,lead.getUUID(),day);
        if(next!=roll){
            next.save(guest);
            for(var s:seats){
                var m=s.member;
                if(drills)m.life().improve(bowed?125:75,now);
                else m.life().feed(bowed?12:8,now);
                story.remember(m);
                m.life().brighten(now);
                m.updateFitness();
                if(lead!=m){
                    m.friends().adjust(lead.person(),bowed?3:1);
                    lead.friends().adjust(m.person(),bowed?3:1);
                }
            }
            Friendship.record(guest,lead,Friendship.Part.CLASS,bowed?7:3,0);
            if(drills)guest.addEffect(new MobEffectInstance(MobEffects.HASTE,bowed?1800:900,0));
            else guest.getFoodData().eat(bowed?9:6,.74F);
            report((bowed?"A bow returned. ":"")+(drills?"Trained with ":"Shared supper with ")+seats.size()+" friends.");
        }
        close();
        return true;
    }
}
