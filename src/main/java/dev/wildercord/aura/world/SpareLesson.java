package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.oathhold.Knock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.aura.world.FallenChalk.*;
import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.SectDuty.*;

/** The chipped stone at the west edge of Ember's court. It can happen
 * once per school, including when nobody is playing the messenger. */
final class SpareLesson {
    private static final String[] WHISPERS={
        "cuff/crack","pebble/chip","cuff/broom","pebble/turn","cuff/know","pebble/hand",
        "cuff/quiet","pebble/book","cuff/sheet","pebble/stood","pebble/teach","cuff/alone","pebble/cover"
    };
    private @Nullable ServerPlayer caller;
    private long waitUntil;
    private boolean asked;
    static boolean cast(SectMember m){
        return (m.person()==INNER || m.person()==WANDERER || m.person()==INSTRUCTOR)
            && m.resident() && MastersRules.schoolId(m.school()).equals("ember");
    }
    static boolean reserved(SectMember m){
        var roll=FallenChalk.get(m);
        if(roll==null)return false;
        long time=m.level().getOverworldClockTime();
        return appointment(roll,m.person(),time)!=null;
    }
    static boolean resting(SectMember m){
        if(m.person()!=INNER)return false;
        var roll=FallenChalk.get(m);
        return roll!=null && roll.phase()<WELL;
    }
    static SectDay.Plan duty(SectMember m,SectDay.Plan original,long clock){
        var roll=FallenChalk.get(m);
        if(roll==null)return original;
        var task=appointment(roll,m.person(),clock);
        if(task!=null)return task;
        if(m.person()==INNER && roll.phase()<WELL && original.duty()==DRILL)
            return SectDay.doAt(WATCH,-17,3,-1,0);
        return original;
    }
    static SectDay.@Nullable Plan appointment(FallenChalk r,SectCast who,long clock){
        int t=Math.floorMod(clock,24000);
        long day=Math.floorDiv(clock,24000L);
        if(r.phase()==EVENING && day==r.day() && t>=13900 && t<15900 && who==INSTRUCTOR)
            return SectDay.doAt(VIGIL,-22,4,1,0);
        if(r.phase()!=SUBSTITUTE || day!=r.day()+1 || t<1560 || t>=4770)return null;
        return switch(who){
            case INNER->SectDay.doAt(WATCH,-17,-1,-1,0);
            case INSTRUCTOR->SectDay.doAt(WATCH,-19,-4,0,1);
            case WANDERER->SectDay.doAt(DRILL,-21,-1,1,0);
            default->null;
        };
    }
    static boolean owns(SectMember m){
        var r=FallenChalk.get(m);
        return r!=null && r.phase()==EVENING && r.day()==Friendship.day(m);
    }
    static boolean episode(SectMember m,SectMember partner,SectDay.Plan plan,long clock){
        if(plan.event()!=SectDay.Incident.BOUT || !cast(m))return false;
        var r=FallenChalk.get(m);
        long day=Math.floorDiv(clock,24000L);
        if(r!=null && (r.day()!=day || r.phase()!=EVENING))return false;
        if(m.person()!=INNER)return true; // One conductor. Both bodies must be here.
        if(!together(m,partner))return true;
        ServerLevel world=(ServerLevel)m.level();
        if(r==null)r=start(m.address(),day).save(world);
        long now=world.getGameTime();
        int i=r.turn();
        if(now<r.after() || i>=WHISPERS.length || i>=9 && plan.beat()!=SectDay.Beat.REPAIR)return true;
        if(Utterance.speaking(m) || Utterance.speaking(partner))return true;
        var key=WHISPERS[i];
        var who=key.startsWith("cuff/")?m:partner;
        var other=who==m?partner:m;
        int gap=Utterance.begin(who,other,null,key,i>=5 && i<12?Utterance.QUIET:Utterance.STREET);
        if(gap==0)return true;
        int bit=0;
        if(i==0)Life.remember(m,partner,Event.INJURY,"court.low_catch");
        if(i==7){
            bit=ARGUED;
            m.friends().resolve(WANDERER,day,false);
            partner.friends().resolve(INNER,day,false);
            Life.remember(partner,m,Event.RIVAL,"court.attendance");
        }
        if(i==12){
            bit=ARRANGED;
            m.friends().resolve(WANDERER,day,true);
            partner.friends().resolve(INNER,day,true);
            Life.remember(m,partner,Event.PROMISE,"court.stand_in");
            Life.remember(partner,m,Event.PROMISE,"court.stand_in");
        }
        r.signal(i+1,now+gap+(i==5?15:6),bit).save(world);
        return true;
    }
    private static boolean together(SectMember a,SectMember b){
        return !a.busy() && !b.busy() && !a.isSleeping() && !b.isSleeping() && a.matchStart()==0 && b.matchStart()==0
            && a.distanceToSqr(b)<25 && a.hasLineOfSight(b) && b.hasLineOfSight(a);
    }
    private static @Nullable SectMember ready(SectMember leader,SectCast seat){
        for(var m:leader.level().getEntitiesOfClass(SectMember.class,leader.getBoundingBox().inflate(5.4),
                m->m.person()==seat && m.address()==leader.address() && m.campus()==leader.campus())){
            if(!m.isAlive() || !together(leader,m) || Utterance.speaking(m))continue;
            var task=appointment(FallenChalk.get(leader),seat,leader.level().getOverworldClockTime());
            if(task!=null && m.duty()==task.duty() && m.positionFor(task).closerToCenterThan(m.position(),1.23))return m;
        }
        return null;
    }
    /** Progress depends on who can see the platform, even with a
     * frozen daylight cycle. A blockade can prevent the lesson. */
    private static void teach(SectMember m,ServerLevel world,FallenChalk r,long now){
        if(m.person()!=WANDERER || now<r.after() || r.seen(FINISHED) || m.duty()!=DRILL ||
                !m.local(-21,-1).closerToCenterThan(m.position(),1.16) || Utterance.speaking(m))return;
        var watcher=ready(m,INNER);
        var coach=ready(m,INSTRUCTOR);
        if(coach==null)return;
        int bit;
        String key;
        if(!r.seen(ON_HAND)){
            if(watcher==null)return;
            bit=ON_HAND;key="slate/watch";
        }else if(!r.seen(DEMONSTRATED)){bit=DEMONSTRATED;key="pebble/step";}
        else if(!r.seen(TAUGHT)){bit=TAUGHT;key="slate/flat";}
        else{
            if(watcher==null)return;
            Life.remember(watcher,m,Event.COVERED,"court.first_class");
            Life.remember(m,watcher,Event.TRAINED,"court.first_class");
            Life.remember(coach,m,Event.FIRST_SUCCESS,"court.first_class");
            watcher.friends().adjust(WANDERER,6);
            m.friends().adjust(INNER,3);
            m.life().improve(102,now);
            m.updateFitness();
            watcher.life().catchBreath(12);
            watcher.updateFitness();
            r.mark(FINISHED|WATCHED).save(world);
            return;
        }
        int length=Utterance.begin(bit==DEMONSTRATED?m:coach,bit==ON_HAND?watcher:bit==DEMONSTRATED?coach:m,
            bit==ON_HAND?m:watcher,key,Utterance.STREET);
        if(length>0)r.signal(r.turn(),now+length+(bit==TAUGHT?114:32),bit).save(world);
    }
    private void end(SectMember m){
        if(caller==null)return;
        Knock.finish(caller,m);
        caller=null;
        m.getNavigation().stop();
        m.reconsider();
    }
    void leave(SectMember m){
        end(m);
        Utterance.stop(m);
    }
    boolean tick(SectMember m,ServerLevel world,long now){
        if(!cast(m) || caller==null && (m.tickCount+m.seat())%13!=0)return false;
        var r=FallenChalk.get(m);
        if(m.person()==INNER)m.wrist(r==null || r.phase()>=WELL?0:r.hasCloth()?2:1);
        if(r==null)return false;
        if(m.busy() || m.isSleeping() || m.onDuty(world.getOverworldClockTime())){
            end(m);
            return false;
        }
        if(r.phase()==SUBSTITUTE){
            teach(m,world,r,now);
            return false;
        }
        if(m.person()!=INNER)return false;
        if(r.phase()>=CLOSED && !r.seen(REMEMBERED)){
            if(r.reply()==Reply.KEPT || r.reply()==Reply.TOLD || r.reply()==Reply.WAITED){
                var event=r.reply()==Reply.KEPT?Event.KEPT:r.reply()==Reply.WAITED?Event.FORGOT:Event.REVEALED;
                Life.remember(m,r.messenger(),event,"court.a_day",null,1);
            }
            r=r.mark(REMEMBERED).save(world);
        }
        if(r.phase()!=WELL || r.seen(RETURNED) && caller==null || !SectCompany.free(m)){
            end(m);
            return false;
        }
        if(caller==null){
            if(r.reply()!=Reply.KEPT && !r.hasCloth())return false;
            var note=r;
            var local=world.players().stream().filter(p->rider(p,note)).filter(p->p.distanceToSqr(m)<256)
                .min(java.util.Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
            if(local==null || !Knock.begin(local,m))return false;
            caller=local;
            asked=false;
            waitUntil=now+290;
        }
        if(now>=waitUntil || !Knock.peaceful(caller) || caller.isRemoved() || caller.level()!=world
            || m.distanceToSqr(caller)>19*19 || !m.hasLineOfSight(caller) || FolkTalk.inConversation(caller)){
            end(m);return false;
        }
        m.getLookControl().setLookAt(caller,35,22);
        if(m.distanceToSqr(caller)>9){
            if(asked){end(m);return false;}
            m.attend(TRAVEL);
            if(m.tickCount%17==0)m.getNavigation().moveTo(caller,.89);
        }else{
            m.getNavigation().stop();
            m.attend(SPEAK);
            var dir=caller.position().subtract(m.position());
            var facing=(float)Math.toDegrees(Math.atan2(-dir.x,dir.z));
            m.face(net.minecraft.util.Mth.rotLerp(.21F,m.getYRot(),facing));
            if(!asked && !Utterance.listening(caller)){
                if(Utterance.begin(m,caller,null,"cuff/lesson",Utterance.PRIVATE)>0){
                    asked=true;
                    waitUntil=now+148;
                    r.mark(RETURNED).save(world);
                }
            }
        }
        return true;
    }
    private static boolean rider(ServerPlayer p,FallenChalk r){
        return r.friend(p.getUUID()) && !r.hurtBy(p.getUUID());
    }
}
