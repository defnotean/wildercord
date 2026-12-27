package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.CourtRoll;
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
    private record Place(SectMember member,BlockPos at,int order){
        boolean ready(){return at.closerToCenterThan(member.position(),1.16);}
    }
    private static final int[][] STONES={{3,0},{2,2},{0,3},{-2,2},{-3,0},{-2,-2},{0,-3},{2,-2}};
    // The least experienced sleeper needs 164 ticks for a full form.
    // Leave everyone time to finish before the shared bow.
    static final int BELL=194,END=BELL+43;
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
        if(!m.isAlive() || m.isRemoved() || m.isSleeping() || m.isPassenger() || !m.resident()
            || m.company().busy() || m.onDuty(m.level().getOverworldClockTime()))return false;
        if(practice && (m.life().hungry() || m.life().tired()))return false;
        var p=m.plan();
        if(p.beat()!=SectDay.Beat.NONE)return false;
        return switch(p.duty()){
            case SLEEP,SNOOZE,PREPARE,COOK,SERVE,DELIVER,PROVISIONS,EAT,FETCH,DRAW_WATER,WATER,FISH,HUNT,STALK,TAKE,CREEL,HAUL -> false;
            default -> true;
        };
    }

    static @Nullable String invite(SectMember m,ServerPlayer p,Petition r,boolean drills){
        if(m.inCircle() || !free(m,drills))return "I need a break first. Look for me on the practice ground or after class.";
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
        for(var d:STONES){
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
        if(seats.size()<2)return false;
        called=now;
        lead.tell(Component.literal(drills?"Leave room for your partner.":"There's room for one more."),now+64);
        lead.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(),.55F,.91F);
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
        return lead.circle==this && lead.level()==level && !lead.isRemoved() && lead.isAlive()
            && guest.isAlive() && !guest.isRemoved() && guest.level()==level && !guest.isSpectator()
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
            for(int i=seats.size()-1;i>0;i--){
                var s=seats.get(i);
                if(s.member.circle!=this || s.member.level()!=level || !s.member.isAlive() || s.member.isRemoved()
                    || s.member.isPassenger() || s.member.isSleeping() || (start>=0 || now-called>=143) && !s.ready()){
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
                for(var s:seats)s.member.quiet();
                lead.tell(Component.literal(drills?"Watch the back foot.":"Pass the bowls this way."),now+48);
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
        Vec3 goal=m==lead?guest.position():lead.position();
        // Turn outwards into free space for the cut, then face the
        // instructor once more before bowing together.
        if(m!=lead && drills && beat>=18 && time<BELL)
            goal=m.position().scale(2).subtract(lead.position());
        double dx=goal.x-m.getX(),dz=goal.z-m.getZ();
        float yaw=(float)toDegrees(atan2(-dx,dz));
        m.face(Mth.rotLerp(.25F,m.getYRot(),yaw));
        if(start<0 || beat<0)m.attend(WAIT);
        else if(beat<18 || time>=BELL && time<BELL+31)m.attend(BOW);
        else if(time>=BELL)m.attend(LISTEN);
        else if(drills){
            if(!m.rank().sword())m.attend(beat%34<15?SPEAK:WATCH);
            else m.attend(DRILL);
        }else{
            m.attend(beat<37?SERVE:beat<104?EAT:beat<134?(s.order%2==0?SOCIAL:LISTEN):
                beat<168?(s.order%2==0?LISTEN:SOCIAL):WAIT);
            if(beat==47 || beat==87)m.playSound(SoundEvents.GENERIC_EAT.value(),.16F,1.16F);
        }
    }

    static boolean salute(int beat,boolean down,boolean prior){return beat>=BELL && beat<BELL+31 && down && !prior;}
    private boolean conduct(ServerLevel level,long now){
        int beat=elapsed(now);
        if(beat==BELL-48)report("Tap Sneak at the bell to bow with the class.");
        if(beat==96 || beat==132){
            var speaker=seats.get(beat==96?1:0).member;
            var line=beat==96?(drills?"Slowly, the turn again?":"Who left me the last one?"):
                (drills?"With me this time.":"I did. I remember your first day.");
            speaker.tell(Component.literal(line),now+36);
        }
        if(beat==BELL){
            lead.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(),.85F,1.42F);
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
            pupil.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(),.66F,1.81F);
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
