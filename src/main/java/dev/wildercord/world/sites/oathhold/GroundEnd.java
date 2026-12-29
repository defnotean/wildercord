package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event;
import static dev.wildercord.world.sites.oathhold.GroundDance.*;
import static dev.wildercord.world.sites.oathhold.GroundDay.*;
import static dev.wildercord.world.sites.oathhold.BehindTheCurtain.face;
import static dev.wildercord.world.sites.oathhold.BehindTheCurtain.walk;
import static java.lang.Math.*;

/** June Orchard and Willow Gold at the old Wheel of Hours standard.
 * Their public entrance and the visitor's own Register always take
 * precedence over a rehearsal. No private letter is ever read here. */
public final class GroundEnd {
    private GroundEnd(){}
    private static final String STUD="lists/gold_stud", STEP="lists/left_foot", STOP="lists/not_ready";
    private record Anchor(long first,long last){}
    private static final class Data {
        static final AttachmentType<List<GroundDay>> DANCES=AttachmentRegistry.create(
            Wildercord.id("ground_end"),b->b.persistent(GroundDay.CODEC.listOf()));
        static final AttachmentType<Long> STEP=AttachmentRegistry.create(
            Wildercord.id("wheel_step"),b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static final AttachmentType<Anchor> STILL=AttachmentRegistry.create(Wildercord.id("staying_still"),b->{});
        static final AttachmentType<UUID> WHISPER=AttachmentRegistry.create(Wildercord.id("ground_whisper"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    public static long frame(OathholdCitizen a){return a.getAttachedOrElse(Data.STEP,0L);}
    private static void set(OathholdCitizen a,long cue){
        if(frame(a)!=cue)a.setAttached(Data.STEP,cue);
    }
    static BlockPos city(OathholdCitizen a){
        var post=a.chorus().post();
        return a.workplace().offset(-post.lx(),-post.ly(),-post.lz());
    }
    // One tile south of the lit centre. The outer corner is pale stone.
    static BlockPos gold(BlockPos city){return city.offset(-704,0,1);}
    static BlockPos startAt(BlockPos city,boolean silk){return city.offset(silk?-706:-702,1,3);}
    private static boolean hasFloor(ServerLevel level,BlockPos center){
        var at=gold(center);
        return level.hasChunkAt(at) && level.getBlockState(at).is(Blocks.GOLD_BLOCK)
            && StreetStep.paved(level,at.getX()+.5,at.getY()+1,at.getZ()+.5);
    }
    static @Nullable GroundDay find(ServerLevel level,BlockPos center){
        for(var d:level.getAttachedOrElse(Data.DANCES,List.of()))if(d.city().equals(center))return d;
        return null;
    }
    static GroundDay write(ServerLevel level,GroundDay next){
        var rows=new ArrayList<>(level.getAttachedOrElse(Data.DANCES,List.of()));
        rows.removeIf(row->row.city().equals(next.city()));
        rows.add(next);
        level.setAttached(Data.DANCES,List.copyOf(rows));
        return next;
    }
    static @Nullable GroundDay read(OathholdCitizen a){
        if(!actor(a.chorus()) || !(a.level() instanceof ServerLevel level))return null;
        var d=find(level,city(a));
        if(d==null || !(a.chorus().id()==WILLOW?d.willow():d.june()).equals(a.getUUID()))return null;
        var after=d.resolve(level.getOverworldClockTime());
        return d==after?d:write(level,after);
    }
    static @Nullable OathholdCitizen who(ServerLevel level,GroundDay d,boolean silk){
        if(level.getEntity(silk?d.willow():d.june()) instanceof OathholdCitizen actor && actor.isAlive()
            && actor.chorus()==StreetChorus.get(silk?WILLOW:JUNE) && city(actor).equals(d.city()))return actor;
        return null;
    }
    private static @Nullable OathholdCitizen findJune(ServerLevel level,BlockPos center){
        var role=StreetChorus.get(JUNE);
        var p=role.post();
        var at=center.offset(p.lx(),p.ly(),p.lz());
        for(var other:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(at).inflate(10,1,2),
            a->a.chorus()==role && at.equals(a.workplace()) && ready(a)))return other;
        return null;
    }
    static boolean ready(OathholdCitizen a){
        if(a==null || !a.isAlive() || a.isInvisible() || !Knock.peaceful(a) || !a.freeForWork()
            || a.activity()!=CityHours.Task.DUTY || abs(a.getY()-a.workplace().getY())>.33)return false;
        return a.chorusTime()<0 || a.level().getGameTime()-a.chorusTime()>=StreetChorus.DURATION;
    }
    static boolean together(OathholdCitizen a,@Nullable OathholdCitizen b){
        return b!=null && ready(b) && a.distanceToSqr(b)<29 && a.hasLineOfSight(b);
    }
    private static boolean whispering(OathholdCitizen a){
        if(!a.hasAttached(Data.WHISPER))return false;
        if(Utterance.speaking(a))return true;
        a.removeAttached(Data.WHISPER);
        return false;
    }
    static void stop(OathholdCitizen a){
        if(!actor(a.chorus()))return;
        a.removeAttached(Data.STILL);
        if(!whispering(a))Utterance.stop(a);
        long old=frame(a);
        if(motion(old)!=WALK)set(a,cue(WALK,PLAIN,0));
    }
    static void close(OathholdCitizen a,ServerPlayer p){
        if(!p.getUUID().equals(a.getAttached(Data.WHISPER)))return;
        a.removeAttached(Data.WHISPER);
        Utterance.stop(a);
    }
    static int whisper(OathholdCitizen a,ServerPlayer p,String key){
        if(whispering(a) && !p.getUUID().equals(a.getAttached(Data.WHISPER)))return 0;
        int n=Utterance.begin(a,p,null,key,Utterance.PRIVATE);
        if(n>0)a.setAttached(Data.WHISPER,p.getUUID());
        return n;
    }
    private static int say(OathholdCitizen a,OathholdCitizen to,String key,boolean soft){
        a.removeAttached(Data.WHISPER);
        int n=Utterance.begin(a,to,null,key,soft?Utterance.QUIET:Utterance.STREET);
        if(n>0)return n;
        var words=GroundTalk.voice(key).getString();
        for(var p:((ServerLevel)a.level()).players()){
            if(!p.isAlive() || p.distanceToSqr(a)>(soft?36:121) || !p.hasLineOfSight(a) || a.isInvisibleTo(p))continue;
            Aside.to(p,a,a.chorus().name(),words,false);
        }
        return clamp(20+words.length(),55,156);
    }
    private static final List<String> TALKING=List.of("june/torn","willow/edge","june/short","willow/please",
        "june/top","willow/shake","june/mouth","willow/crowd","june/lower","willow/start");

    /** Called by the existing MOVE/LOOK goal on this crossing. */
    static boolean step(OathholdCitizen a,StreetChorus role,boolean show){
        if(!actor(role) || !(a.level() instanceof ServerLevel level))return false;
        long now=level.getGameTime(),sky=level.getOverworldClockTime();
        int hour=floorMod(sky,CityHours.DAY);
        boolean silk=role.id()==WILLOW;
        var d=read(a);
        if(show || !ready(a)){
            if(show && frame(a)!=0L)Utterance.stop(a);
            reset(a,show?null:d);
            return false;
        }
        if(d==null || d.turn()<4 && sky>=d.tomorrow()){
            if(!silk || hour<BEGIN || hour>END || a.tickCount%23!=0)return false;
            var center=city(a);
            if(d==null && find(level,center)!=null || !hasFloor(level,center))return false;
            var b=findJune(level,center);
            if(b==null || b.distanceToSqr(a)>31*31 || !a.hasLineOfSight(b)
                || d!=null && !d.june().equals(b.getUUID()))return false;
            var tie=Life.toward(a,b.getUUID());
            boolean brave=Life.trait(a,Temperament.Trait.COURAGE)+tie.trust()-tie.fear()>55;
            d=write(level,GroundDay.first(center,b.getUUID(),a.getUUID(),sky,now,brave));
        }
        boolean opening=d.speaking(sky);
        int roleNow=motion(frame(a));
        boolean hold=now<d.next() && (roleNow==REST || roleNow==TALK || roleNow==WAITING);
        boolean practise=d.practice(sky);
        boolean morning=d.encoreTime(sky);
        if(!opening && !practise && !hold && !morning){
            reset(a,d);
            return false;
        }
        var b=who(level,d,!silk);
        if(b==null || b.distanceToSqr(a)>31*31 || !hasFloor(level,d.city())){
            reset(a,d);
            return false;
        }
        if(!ready(b)){
            // Keep a brief pause if the partner is answering a visitor.
            // Never perform half of a turn while the partner is away.
            if(!moving(frame(a)) && !b.isSleeping() && b.hurtTime==0 &&
                (b.chorusTime()<0 || now-b.chorusTime()>=StreetChorus.DURATION) &&
                b.distanceToSqr(a)<=22 && a.hasLineOfSight(b)){
                a.performance(false);
                face(a,b.getEyePosition());
                return true;
            }
            reset(a,d);
            return false;
        }
        if(moving(frame(a)) || moving(frame(b))){
            if(frame(a)==frame(b) && moving(frame(a)))return dance(level,d,a,b,silk,now,sky);
            reset(a,d);
            if(moving(frame(b)))reset(b,d);
        }
        if(hold && together(a,b)){
            a.performance(false);
            face(a,b.getEyePosition());
            return true;
        }
        var at=startAt(d.city(),silk);
        boolean placed=walk(a,at,.523,.046);
        // ChorusHands takes stride from the actual walk animation,
        // gated by the existing performance bit. Keep both feet moving
        // on the approach and plant them only on reaching the mark.
        a.performance(!placed);
        if(!placed)return true;
        face(a,b.getEyePosition());
        int motion=opening && d.turn()<9?TALK:WAITING;
        if(motion(frame(a))!=motion)set(a,cue(motion,opening?PLAIN:pattern(d),now));
        if(!silk || now<d.next() || !together(a,b)
            || b.position().distanceToSqr(Vec3.atBottomCenterOf(startAt(d.city(),false)))>.025
            || Utterance.speaking(a) || Utterance.speaking(b))return true;
        if(opening){
            int line=d.turn();
            if(line==6){
                Life.remember(a,b,Event.CONFIDENCE,STUD);
                Life.remember(b,a,Event.CONFIDENCE,STUD);
            }
            if(line==8){
                long cue=cue(WAITING,PLAIN,now+3);
                set(a,cue);set(b,cue);
            }
            String key=TALKING.get(line);
            int pause=key.startsWith("june/")?say(b,a,key,line>=4):say(a,b,key,line>=4);
            write(level,d.advance(line+1,now+pause+(line==5 || line==7?20:8)));
            return true;
        }
        if(d.pledge()==WAIT)return anchor(level,d,a,b,now,sky);
        if(hour>(morning?1520:CLOSE)-LENGTH-4)return true;
        int part=morning?ENCORE:next(d);
        long sync=cue(part,pattern(d),now+1);
        set(a,sync);set(b,sync);
        if(morning)return true;
        if(part==BREAK)return true;
        if(d.confidence()==STALLED)say(a,b,"willow/choice",true);
        else if(part==LEAD)say(a,b,"willow/first",false);
        else if(d.choice()==RED || d.pledge()==HELD)say(b,a,"june/mark",false);
        else say(b,a,"june/alone",true);
        return true;
    }
    private static void reset(OathholdCitizen a,@Nullable GroundDay d){
        if(a.hasAttached(Data.STILL))a.removeAttached(Data.STILL);
        int ink=d==null || d.confidence()==NEW?PLAIN:pattern(d);
        set(a,cue(WALK,ink,0));
    }
    // A spectator returning to their feet can settle a few billionths
    // of a block inside the top face. blockPosition then reports the
    // stud itself. Compare foot height, keeping both tile edges exact.
    static boolean onStud(Vec3 feet,BlockPos above){
        return floor(feet.x)==above.getX() && floor(feet.z)==above.getZ()
            && abs(feet.y-above.getY())<.00001;
    }
    /** Neither staging a visit nor peeking at the menu can keep the
     * promise. Stay on the actual mark for two uninterrupted seconds. */
    private static boolean anchor(ServerLevel level,GroundDay d,OathholdCitizen a,OathholdCitizen b,long now,long sky){
        var at=gold(d.city()).above();
        if(!d.onTime(sky) || !(level.getEntity(d.guest()) instanceof ServerPlayer p)
            || !SeventhPane.valid(p) || !p.onGround() || p.isInvisible() || !Knock.peaceful(p)
            || !onStud(p.position(),at) || p.isPassenger() || !p.hasLineOfSight(a) || !p.hasLineOfSight(b)
            || !a.hasLineOfSight(p) || !b.hasLineOfSight(p)){
            a.removeAttached(Data.STILL);
            return true;
        }
        var token=a.getAttached(Data.STILL);
        long first=token!=null && token.last()==now-1?token.first():now;
        if(now-first<40){
            a.setAttached(Data.STILL,new Anchor(first,now));
            a.getLookControl().setLookAt(p,35,18);
            return true;
        }
        a.removeAttached(Data.STILL);
        var held=d.hold(p.getUUID(),sky);
        if(held==d)return true;
        int span=whisper(a,p,"willow/here");
        if(span==0){
            Aside.to(p,a,a.chorus().name(),GroundTalk.voice("willow/here").getString(),true);
            span=76;
        }
        write(level,held.advance(LAST,now+span+9));
        Life.remember(a,p,Event.KEPT,STUD);
        Life.remember(b,p,Event.HELP,STUD);
        Life.remember(p,a,Event.KEPT,STUD);
        return true;
    }
    private static boolean dance(ServerLevel level,GroundDay d,OathholdCitizen a,OathholdCitizen b,
                                 boolean silk,long now,long sky){
        long cue=frame(a);
        long t=now-start(cue);
        if(t<0)return true;
        var turn=place(silk,cue,t);
        var peer=place(!silk,cue,t);
        double x=d.city().getX()+turn.x(),z=d.city().getZ()+turn.z(),y=d.city().getY()+1;
        Vec3 foot=new Vec3(x-a.getX(),0,z-a.getZ());
        if(t>LENGTH+2 || foot.lengthSqr()>.295*.295 || abs(y-a.getY())>.13 || !together(a,b)
            || !StreetStep.paved(level,x,y,z) || !level.noCollision(a,a.getBoundingBox().move(foot))){
            reset(a,d);reset(b,d);
            return false;
        }
        a.getNavigation().stop();
        a.setXxa(0);a.setZza(0);
        if(foot.lengthSqr()>.000001)a.move(MoverType.SELF,foot);
        float target=(float)toDegrees(atan2(turn.x()-peer.x(),peer.z()-turn.z()));
        float yaw=Mth.rotLerp(.51F,a.getYRot(),target);
        a.setYRot(yaw);a.setYHeadRot(yaw);a.setYBodyRot(yaw);
        a.performance(true);
        if(silk && motion(cue)==BREAK && t==36)say(a,b,"willow/no",true);
        if(!silk || t<LENGTH)return true;
        var end=Vec3.atBottomCenterOf(startAt(d.city(),false));
        if(b.position().distanceToSqr(end)>.016 || a.position().distanceToSqr(
            Vec3.atBottomCenterOf(startAt(d.city(),true)))>.016){
            reset(a,d);reset(b,d);
            return false;
        }
        if(motion(cue)==ENCORE){
            var after=d.encore(sky);
            write(level,after);
            reset(a,after);reset(b,after);
            return true;
        }
        var done=d.performed(sky,now);
        if(done==d){reset(a,d);reset(b,d);return false;}
        int wait;
        if(done.confidence()==STALLED){
            Life.remember(a,b,Event.COVERED,STOP);
            Life.remember(b,a,Event.CONFIDENCE,STOP);
            Life.remember(a,d.guest(),done.pledge()==MISSED?Event.FORGOT:Event.REFUSED,STUD,null,0);
            wait=say(b,a,"june/wait",true);
        }else if(done.confidence()==LEARNING){
            Life.remember(a,b,d.confidence()==STALLED?Event.REPAIR:Event.TRAINED,STEP);
            Life.remember(b,a,Event.TRAINED,STEP);
            if(done.sorry())Life.remember(a,d.guest(),Event.REPAIR,STUD,null,0);
            wait=say(b,a,"june/turn",true);
        }else{
            Life.remember(a,b,Event.FIRST_SUCCESS,STEP);
            Life.remember(b,a,Event.SHARED,STEP);
            wait=say(a,b,"willow/ready",done.choice()==QUIET);
        }
        write(level,done.advance(LAST,now+wait+16));
        long rest=cue(REST,pattern(done),now);
        set(a,rest);set(b,rest);
        return true;
    }
}
