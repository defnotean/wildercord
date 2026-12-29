package dev.wildercord.aura.world;

import dev.wildercord.aura.world.SectDay.Plan;
import dev.wildercord.aura.world.SectDay.Beat;
import dev.wildercord.folk.FolkTalk;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.aura.world.SectDuty.*;
import static dev.wildercord.aura.world.SectCast.*;

/** Invitations expire with the bell. A scene belongs to two actual
 * residents and only starts once both have walked up, can see each
 * other and are ready to talk. A visitor can interrupt either one. */
public final class SectExchange {
    public record Spot(int x,int z,int width){}
    static final Spot[] SPOTS={
        new Spot(-16,18,2), new Spot(-10,23,2),new Spot(58,12,3),new Spot(28,-23,2),
        new Spot(-11,-10,2),new Spot(7,-12,2),new Spot(-27,14,2),new Spot(38,-11,2),
        new Spot(-27,-10,2),new Spot(-24,24,2),new Spot(21,20,2),new Spot(8,20,2)
    };
    public static java.util.List<Spot> spots(){return java.util.List.of(SPOTS);}
    private static final SectCast[] ROUTINE={NOVICE,INSTRUCTOR,COPYIST,ANGLER};
    private static final SectCast[] PARTNER={RUNNER,ELDER,READER,GARDENER};
    private static final int FIRST=16, VERSE=84, LINES=4;
    private Talk meeting;
    boolean inConversation(){return meeting!=null;}
    CourtPeers.Pause bookmark(SectMember self){return meeting==null?null:meeting.bookmark(self);}
    private SchoolVisit visit(){return meeting==null?null:meeting.visitor;}
    boolean visiting(SectMember m,ServerPlayer player){
        var current=visit();
        return current!=null && current.owns(m,player);
    }
    boolean admits(SectMember m,ServerPlayer player){
        var current=visit();
        return current==null || current.owns(m,player);
    }
    long context(SectMember m){
        var current=visit();
        return current!=null && current.target==m?current.id:0;
    }
    boolean offer(SectMember m,ServerPlayer player){
        return meeting!=null && meeting.offer(m,player);
    }
    FolkTalk.Page answer(SectMember m,ServerPlayer p,int route){
        if(!visiting(m,p) || slot(m.level().getOverworldClockTime())!=meeting.slot
                || meeting.invalid((ServerLevel)m.level()))return SchoolVisit.gone();
        return visit().answer(route);
    }
    boolean finished(SectMember m,ServerPlayer player){
        if(!visiting(m,player))return false;
        meeting.resume(m.level().getGameTime());
        return true;
    }
    void aside(SectMember m,ServerPlayer player){
        if(visiting(m,player))meeting.close();
    }
    private long tried=Long.MIN_VALUE, incident=Long.MIN_VALUE;
    private long sceneStart;
    private long nextSearch;

    static int period(long time){
        int t=Math.floorMod(time,24000);
        if(t>=2810 && t<4620)return 0;
        if(t>=5710 && t<8100)return 1;
        if(t>=8760 && t<11690)return 2;
        if(t>=14320 && t<15840)return 3;
        if(t>=15840 && t<17890)return 4;
        return -1;
    }

    private static long slot(long time){return Math.floorDiv(time,24000L)*8+period(time);}

    private static boolean available(SectMember actor,long stamp,long clock){
        if(actor.exchange().meeting!=null || actor.isSleeping() || actor.busy() || !actor.isAlive()
            || actor.isRemoved() || !actor.resident() || !actor.friends().free(stamp))return false;
        var p=actor.plan();
        if(SpareLesson.reserved(actor) || p.beat()!=Beat.NONE || actor.gathering().active(clock) || actor.life().hungry()
                || actor.matchStart()!=0 || actor.sparring().reviewing() || actor.kitchen().working())return false;
        return switch(p.duty()){
            case SLEEP, EAT, COOK, PREPARE, SERVE, DELIVER, WATER, PROVISIONS, WATCH, BELL -> false;
            default -> true;
        };
    }

    private static int group(SectMember actor,int shift,long stamp){
        if(shift==3){
            for(int i=0;i<ROUTINE.length;i++)if(actor.person()==ROUTINE[i])return i;
            return -1;
        }
        // At the study desks a pair can work out a genuine crossing
        // from this morning. An eligible listener may still be on the
        // water rota. Nobody is pulled away to fill a missing place.
        if(shift==1 && SectSparring.onPlatform(actor.seat()) && actor.sparring().lastTurn()>0)
            return (actor.seat()&1)==0?2+(actor.seat()-12)/2:-2;
        int first=Math.floorMod(SectFriends.mix(stamp*49+actor.campus()),SectCast.ROLL.size());
        int cohort=Math.floorMod((actor.seat()-first)*5,SectCast.ROLL.size());
        return cohort<(shift==4?4:2)?cohort:-1;
    }

    void tick(ServerLevel level,SectMember actor,long clock){
        long now=level.getGameTime();
        long stamp=slot(clock);
        int shift=period(clock);
        if(meeting!=null){
            if(meeting.slot!=stamp || shift<0 || meeting.invalid(level) || now>=meeting.expires){
                meeting.close();
            }else{
                meeting.continueIfPresent(actor,now);
                return;
            }
        }
        if(shift<0 || tried==stamp || now<nextSearch)return;
        nextSearch=now+20;
        int order=group(actor,shift,stamp);
        if(order<0){tried=stamp;return;}
        if(!available(actor,stamp,clock))return;
        // A full evening visit has its own destination. During a recess
        // choose a spot near both friends so most of it is spent talking.
        if(shift!=3 && !freeToWalk(actor,shift,clock))return;
        var peers=level.getEntitiesOfClass(SectMember.class,actor.getBoundingBox().inflate(147,18,147),
            other->other!=actor && other.address()==actor.address() && other.campus()==actor.campus()
                && available(other,stamp,clock)
                && (shift==3 || freeToWalk(other,shift,clock) && actor.distanceToSqr(other)<57*57)
                && (shift==3?other.person()==PARTNER[order]:shift==1 && order>=2?
                    other.seat()==(actor.seat()^1) && group(other,shift,stamp)==-2:group(other,shift,stamp)==-1));
        var choice=peers.stream().max(Comparator.comparingInt(m->
            actor.friends().preference(m.person(),stamp,actor.campus()))).orElse(null);
        if(choice==null){nextSearch=now+63;return;}
        int n=shift==1?4:SectFriends.mix(stamp*307+actor.campus());
        Spot place=shift==3?SPOTS[order]:nearby(actor,choice,n,order);
        var scene=new Talk(actor,choice,place,stamp,now);
        scene.invite();
    }

    private static boolean freeToWalk(SectMember member,int shift,long clock){
        int t=Math.floorMod(clock,24000);
        if(t>=switch(shift){case 0 -> 3950;case 1 -> 7370;case 2 -> 10950;default -> 17100;})return false;
        return member.duty()==member.plan().duty() && member.duty()!=DRILL;
    }

    static long cost(int x,int z,int ax,int az,int bx,int bz){
        long a=(x-ax)*(x-ax)+(z-az)*(z-az);
        long b=(x-bx)*(x-bx)+(z-bz)*(z-bz);
        return a+b+2*Math.max(a,b);
    }

    // Every pair has a disjoint set of meeting points, rotated by day.
    private static Spot nearby(SectMember a,SectMember b,int n,int order){
        var root=a.local(0,0);
        var first=a.blockPosition().subtract(root);
        var other=b.blockPosition().subtract(root);
        int ax=a.across(first),az=a.inward(first),bx=a.across(other),bz=a.inward(other);
        Spot best=SPOTS[4+Math.floorMod(n+order,8)];
        long min=Long.MAX_VALUE;
        for(int i=0;i<8;i+=4){
            var point=SPOTS[4+Math.floorMod(n+order+i,8)];
            long d=cost(point.x(),point.z(),ax,az,bx-point.width(),bz);
            if(d<min){best=point;min=d;}
        }
        return best;
    }

    Plan choose(SectMember actor,Plan original){
        if(meeting==null || original.beat()!=Beat.NONE || original.duty()==SLEEP)return original;
        var place=meeting.spot;
        boolean host=actor==meeting.first;
        var job=meeting.visitor!=null?LISTEN:meeting.began<0?WAIT:meeting.speaks(actor,actor.level().getGameTime())?SOCIAL:LISTEN;
        return SectDay.doAt(job,place.x+(host?0:place.width),place.z,host?1:-1,0);
    }

    boolean attending(SectMember actor){
        if(meeting==null || meeting.began<0)return false;
        var peer=meeting.first==actor?meeting.second:meeting.first;
        if(!peer.isAlive())return false;
        if(meeting.visitor!=null){
            actor.getLookControl().setLookAt(meeting.visitor.player,23,16);
            return true;
        }
        if(actor.position().subtract(peer.position()).horizontalDistanceSqr()>.20){
            float bearing=(float)Math.toDegrees(Math.atan2(actor.getX()-peer.getX(),peer.getZ()-actor.getZ()));
            actor.face(bearing);
        }
        actor.getLookControl().setLookAt(peer,26,14);
        return true;
    }

    void leave(SectMember actor){
        if(meeting!=null)meeting.close();
        actor.quiet();
    }

    void episode(SectMember actor,Plan plan,long time,SectMember other){
        if(other==null || plan.beat()==Beat.MISCHIEF || SpareLesson.episode(actor,other,plan,time))return;
        long day=Math.floorDiv(time,24000L);
        boolean repair=plan.beat()==Beat.REPAIR;
        long code=day*32+plan.event().ordinal()*2+(repair?1:0);
        long now=actor.level().getGameTime();
        if(code!=incident){
            incident=code;
            sceneStart=now;
        }
        long elapsed=now-sceneStart;
        if(elapsed>85 && actor.friends().resolve(other.person(),day,repair) && repair)
            actor.life().brighten(now);
        boolean pupil=SectDay.pair(plan.event()).pupil()==actor.person();
        int line=(int)(elapsed/VERSE);
        if(line>=0 && line<2 && (line==1)==pupil && elapsed%VERSE<VERSE-6){
            String id=plan.event().name().toLowerCase(Locale.ROOT);
            actor.say("episode."+id+"."+(repair?line+2:line),other,sceneStart+(line+1)*VERSE-5);
        }
    }

    private static final class Talk {
        final SectMember first,second;
        final long slot,expires;
        final Spot spot;
        CourtPeers.Scene story;
        CourtPeers.Hearing heard;
        SchoolVisit visitor;
        long began=-1;
        int phase=-2;

        Talk(SectMember first,SectMember second,Spot spot,long slot,long now){
            this.first=first;
            this.second=second;
            this.spot=spot;
            this.slot=slot;
            expires=now+1830;
            story=CourtPeers.pick(first,second,slot);
            heard=new CourtPeers.Hearing(story.resume());
        }

        void invite(){
            first.exchange().tried=second.exchange().tried=slot;
            first.exchange().meeting=second.exchange().meeting=this;
            first.reconsider();
            second.reconsider();
        }

        boolean offer(SectMember who,ServerPlayer player){
            if(visitor!=null)return visitor.owns(who,player);
            long now=who.level().getGameTime();
            int t=line(now);
            if(t<0 || t>=LINES || phase!=t || story.topic().startsWith("guest_")
                    || !SchoolVisit.near(first,second,player)
                    || !dev.wildercord.world.sites.oathhold.Knock.free(player,who))return false;
            var opening=story.reversed()?second:first;
            var listening=opening==first?second:first;
            if(((t&1)==0?opening:listening).speechEnd()<=now)return false;
            visitor=new SchoolVisit(who,player,opening,listening,story.topic(),t,now);
            first.quiet();
            second.quiet();
            first.reconsider();
            second.reconsider();
            return true;
        }

        void resume(long now){
            var guest=visitor;
            if(guest==null)return;
            visitor=null;
            guest.release();
            var ending=guest.ending(first);
            if(ending==null){
                // Let the interrupted speaker start that line again.
                began=now-(guest.turn-pickup())*VERSE;
            }else{
                story=ending;
                heard=new CourtPeers.Hearing(0);
                began=now;
            }
            phase=-2;
            first.reconsider();
            second.reconsider();
        }

        private boolean occupied(SectMember m){
            return m.busy() && (visitor==null || visitor.target!=m || !m.holdingClass(visitor.player));
        }

        boolean invalid(ServerLevel level){
            return !first.isAlive() || !second.isAlive() || first.isRemoved() || second.isRemoved()
                || first.level()!=level || second.level()!=level || occupied(first) || occupied(second)
                || SpareLesson.reserved(first) || SpareLesson.reserved(second)
                || first.gathering().active(level.getOverworldClockTime()) || second.gathering().active(level.getOverworldClockTime())
                || first.isSleeping() || second.isSleeping();
        }

        private int pickup(){return Math.max(0,story.resume()-1);}
        private int line(long now){return began<0 || now<began+FIRST?-1:pickup()+(int)((now-began-FIRST)/VERSE);}

        boolean speaks(SectMember m,long now){
            int i=line(now);
            return i>=0 && i<LINES && (m==first)==((i%2==0)!=story.reversed());
        }

        void continueIfPresent(SectMember actor,long now){
            var other=actor==first?second:first;
            if(!first.local(spot.x,spot.z).closerToCenterThan(first.position(),1.42)
                    || !second.local(spot.x+spot.width,spot.z).closerToCenterThan(second.position(),1.42)
                    || first.distanceToSqr(second)>24 || !first.hasLineOfSight(second) || !second.hasLineOfSight(first)){
                if(began>=0)close();
                return;
            }
            if(visitor!=null){
                if(!visitor.reading(now) || !FolkTalk.listening(visitor.player,visitor.target)){
                    if(visitor.ending(first)!=null)resume(now);
                    else close();
                }
                return;
            }
            // Return one turn before the interruption so the reply
            // has context. Neither a missed line nor a clock jump awards
            // trust. The speaker and the listener both have to be present.
            if(began<0)began=now;
            int line=line(now);
            if(line>=LINES){
                if(heard.complete())story.settle(first,second,slot,now);
                close(heard.complete());
                return;
            }
            if(line!=phase){
                first.reconsider();
                second.reconsider();
                phase=line;
            }
            if(line<0)return;
            long end=began+FIRST+(line+1-pickup())*VERSE-6;
            if(now>=end)return;
            var speaker=speaks(actor,now)?actor:other;
            if(actor==speaker)actor.say("pair."+story.topic()+"."+line,other,end);
            if(now>=end-12 && speaker.speechEnd()==end)heard.heard(actor==first,line);
        }

        /** Snapshot only. An autosave neither closes a live exchange
         * nor claims the current slot before the final line is heard. */
        CourtPeers.Pause bookmark(SectMember self){
            if(self!=first && self!=second)return null;
            var answer=visitor==null?null:visitor.ending(first);
            var pending=answer!=null?answer:story;
            int turns=answer!=null?0:Math.min(LINES-1,heard.together());
            return pending.bookmark(self.friends(),(self==first?second:first).person(),self==first,slot,turns);
        }
        void close(){close(false);}
        private void close(boolean settled){
            var answer=visitor==null?null:visitor.ending(first);
            if(visitor!=null){
                visitor.release();
                visitor=null;
            }
            if(answer!=null)answer.pause(first.friends(),second.friends(),slot,0);
            else if(!settled)story.pause(first.friends(),second.friends(),slot,Math.min(LINES-1,heard.together()));
            first.exchange().meeting=second.exchange().meeting=null;
            first.quiet();
            second.quiet();
            first.reconsider();
            second.reconsider();
        }
    }
}
