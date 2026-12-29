package dev.wildercord.aura.world;

import dev.wildercord.aura.world.SectDay.Plan;
import dev.wildercord.aura.world.SectDay.Beat;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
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
        if(SpareLesson.reserved(actor) || p.beat()!=Beat.NONE || actor.gathering().active(clock) || actor.life().hungry())return false;
        return switch(p.duty()){
            case SLEEP, EAT, COOK, PREPARE, SERVE, DELIVER, WATER, PROVISIONS -> false;
            default -> true;
        };
    }

    private static int group(SectMember actor,int shift,long stamp){
        if(shift==3){
            for(int i=0;i<ROUTINE.length;i++)if(actor.person()==ROUTINE[i])return i;
            return -1;
        }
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
                && (shift==3?other.person()==PARTNER[order]:group(other,shift,stamp)<0));
        var choice=peers.stream().max(Comparator.comparingInt(m->
            actor.friends().preference(m.person(),stamp,actor.campus()))).orElse(null);
        if(choice==null){nextSearch=now+63;return;}
        int n=SectFriends.mix(stamp*307+actor.campus());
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
        var job=meeting.began<0?WAIT:meeting.speaks(actor,actor.level().getGameTime())?SOCIAL:LISTEN;
        return SectDay.doAt(job,place.x+(host?0:place.width),place.z,host?1:-1,0);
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
        final String topic;
        final int trust;
        long began=-1;

        Talk(SectMember first,SectMember second,Spot spot,long slot,long now){
            this.first=first;
            this.second=second;
            this.spot=spot;
            this.slot=slot;
            expires=now+1830;
            var book=first.friends();
            int n=Math.floorMod(SectFriends.mix(first.campus()+slot*33+first.seat()*83L),12);
            if(first.life().tired()){
                topic="quiet";
                trust=6;
            }else if(book.meetings(second.person())==0 || n>=7){
                topic=first.person().rig();
                trust=5;
            }else if(n==0){
                topic="quarrel";
                trust=-4;
            }else if(n==1 || book.affinity(second.person())>=62){
                topic="confide";
                trust=7;
            }else{
                topic="news"+n;
                trust=4;
            }
        }

        void invite(){
            first.exchange().tried=second.exchange().tried=slot;
            first.exchange().meeting=second.exchange().meeting=this;
            first.reconsider();
            second.reconsider();
        }

        boolean invalid(ServerLevel level){
            return !first.isAlive() || !second.isAlive() || first.isRemoved() || second.isRemoved()
                || first.level()!=level || second.level()!=level || first.busy() || second.busy();
        }

        private int line(long now){return began<0 || now<began+FIRST?-1:(int)((now-began-FIRST)/VERSE);}

        boolean speaks(SectMember m,long now){
            int i=line(now);
            return i>=0 && i<LINES && (m==first)==(i%2==0);
        }

        void continueIfPresent(SectMember actor,long now){
            var other=actor==first?second:first;
            if(!first.local(spot.x,spot.z).closerToCenterThan(first.position(),1.42)
                    || !second.local(spot.x+spot.width,spot.z).closerToCenterThan(second.position(),1.42)
                    || first.distanceToSqr(second)>24 || !first.hasLineOfSight(second)){
                if(began>=0)close();
                return;
            }
            if(began<0)began=now;
            int line=line(now);
            if(line>=LINES){
                if(SectFriends.exchange(first.friends(),second.friends(),slot,trust,topic) && trust>0){
                    first.life().brighten(now);
                    second.life().brighten(now);
                }
                close();
                return;
            }
            if(speaks(actor,now)){
                long end=began+FIRST+(line+1)*VERSE-6;
                if(now<end)actor.say("pair."+topic+"."+line,other,end);
            }
        }

        void close(){
            first.exchange().meeting=second.exchange().meeting=null;
            first.quiet();
            second.quiet();
            first.reconsider();
            second.reconsider();
        }
    }
}
