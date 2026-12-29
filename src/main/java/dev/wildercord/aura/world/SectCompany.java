package dev.wildercord.aura.world;

import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.aura.world.TrainingNotes.Outcome;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;

/** A visitor can invite one of the residents to take a walk or spar.
 * Only settled memories persist. Nothing here can hit a bystander,
 * spend durability or draw a creature away from home after logout. */
public final class SectCompany {
    public enum Activity {WALK, PRACTICE, RECITAL, RIBBON}
    private RibbonLesson dance;
    private static final int LESSON=1<<29;
    private static final RoadForm.Cut[] MOVES=RoadForm.Cut.values();
    private Activity job;
    private ServerPlayer guest;
    private int score,round;
    private long begin=-1,turn,expires,next;
    private boolean crouched,guard,contact;
    private AABB origin;
    private boolean crossed;
    private long lease;
    private TrainingNotes.Mark focus,previous;
    private ReturnLesson returns;
    private long attended;
    private CourtWalk walk;
    private float yaw;
    private RoadForm form;
    private LessonSpace room;
    private java.util.List<RoadForm.Cut> sequence;
    private double distance;
    private int line,eating;
    void snack(){eating=56;}

    public boolean busy(){return guest!=null;}
    public boolean with(ServerPlayer visitor){return guest==visitor;}
    public boolean walking(){return job==Activity.WALK;}
    public int score(){return score;}
    public int round(){return round;}
    public static boolean lesson(int code){return (code&LESSON)!=0;}
    public static RoadForm move(SectMember pupil,int code){
        var person=new RoadForm.Figure(RoadForm.Kind.TEACHER,pupil.school(),code>>4&3,pupil.seat());
        return new RoadForm(person,MOVES[(code&15)%MOVES.length],code>>6&7,false,0);
    }

    private static Component text(String key,Object... args){
        return Component.translatable("sect.wildercord.company."+key,args);
    }
    private void overlay(String key,Object... args){
        guest.sendOverlayMessage(text(key,args).copy().withColor(0xFFE5A3));
    }

    static boolean free(SectMember m){
        if(!m.resident() || m.outing.active() || SpareLesson.reserved(m) || SpareLesson.resting(m) || m.life().hungry() || m.life().tired() || m.isSleeping())return false;
        if(m.gathering().active(m.level().getOverworldClockTime()))return false;
        var p=m.plan();
        if(p.beat()!=SectDay.Beat.NONE)return false;
        return switch(p.duty()){
            case COOK, SERVE, PREPARE, DELIVER, PROVISIONS, EAT, SLEEP -> false;
            default -> true;
        };
    }
    boolean catchLesson(SectMember m,ServerPlayer p){
        if(!reserve(m,p,Activity.PRACTICE))return false;
        sequence=java.util.List.of(RoadForm.Cut.SCYTHE,RoadForm.Cut.ASCEND,RoadForm.Cut.RIPOSTE);
        return true;
    }
    boolean returnLesson(SectMember m,ServerPlayer p){
        var memory=Friendship.of(p,m);
        if(!memory.shared(Part.PRACTICE) || !ReturnLesson.armed(p) || TrainingNotes.last(m,p)==null
                || !reserve(m,p,Activity.PRACTICE))return false;
        returns=new ReturnLesson(previous,ReturnLesson.Report.parse(memory.practiceNote()));
        attended=-1;
        return true;
    }
    boolean ribbon(SectMember m,ServerPlayer p,int style){
        return Friendship.of(p,m).affinity()>=8 && EighthTurn.knows(EighthTurn.card(p),style)
            && reserve(m,p,Activity.RIBBON,style);
    }
    boolean reserve(SectMember m,ServerPlayer p,Activity kind){
        return kind!=Activity.RIBBON && reserve(m,p,kind,-1);
    }
    private boolean reserve(SectMember m,ServerPlayer p,Activity kind,int style){
        if(busy() || !free(m) || kind!=Activity.WALK && kind!=Activity.RIBBON && !m.rank().sword())return false;
        if(m.level()!=p.level() || p.isRemoved() || p.distanceToSqr(m)>49 || !m.hasLineOfSight(p)
                || m.talkingWithAnother(p) || !Knock.peaceful(m) || !Knock.peaceful(p))return false;
        if(kind==Activity.RECITAL){
            int ending=CourtHistories.read(p,m).ending();
            if(ending<1)return false;
            sequence=CourtLesson.of(m.school()).form(ending);
        }else sequence=null;
        if(kind!=Activity.RIBBON && !Knock.reserve(p,m,240))return false;
        lease=kind==Activity.RIBBON?0:m.level().getGameTime()+240;
        dance=kind==Activity.RIBBON?new RibbonLesson(style):null;
        guest=p;
        job=kind;
        score=round=line=0;
        turn=begin=-1;
        expires=m.level().getGameTime()+FolkTalk.TIMEOUT;
        distance=0;
        walk=null;
        focus=null;
        previous=kind==Activity.PRACTICE?TrainingNotes.last(m,p):null;
        return true;
    }

    private void done(SectMember m,boolean success){
        if(returns!=null && returns.report()==null)success=false;
        m.quiet();
        if(dance!=null){
            dance.finish(m,guest,m.level().getGameTime(),success);
            dance=null;
        }else if(success){
            boolean walk=job==Activity.WALK;
            boolean daily=Friendship.record(guest,m,walk?Part.WALK:Part.PRACTICE,walk?12:7+score*4,score);
            if(daily){
                if(walk)this.walk.remember(m,guest);
                else{
                    m.life().lesson(m.level().getGameTime());
                    m.life().improve(75+score*51,m.level().getGameTime());
                }
                m.updateFitness();
                overlay(walk?"end_walk":"end",score,m.strength());
            }else overlay(walk?"again_walk":"again",score);
            if(!walk){
                var report=returns==null?null:returns.report();
                TrainingNotes.save(m,guest,report==null?focus:report.last(),report,daily);
                if(report!=null){
                    guest.sendOverlayMessage(Component.literal("Returns  ·  "+returns.count()+" / 3"));
                    String review=report.recall();
                    if(returns.count()>0)review+=" "+ReturnLesson.credit(m.person());
                    guest.sendSystemMessage(m.getName().copy().append("   ").append(review));
                }
            }
        }else if(guest.isAlive() && !guest.isRemoved())overlay("cancel");
        if(lesson(m.matchCode()))m.match(0,0,BlockPos.ZERO);
        m.getNavigation().stop();
        m.reconsider();
        if(lease>0 && !guest.isRemoved())Knock.finish(guest,m);
        lease=0;
        walk=null;
        previous=focus=null;
        returns=null;
        origin=null;
        guest=null;
        job=null;
        form=null;
        room=null;
        sequence=null;
        begin=turn=-1;
    }

    boolean use(SectMember m,ServerPlayer p){
        if(!busy())return false;
        if(guest!=p){
            p.sendOverlayMessage(text("together"));
            return true;
        }
        if(job==Activity.RIBBON){
            done(m,false);
            return true;
        }
        if(job==Activity.WALK){
            done(m,distance>=12 && begin>=0 && m.level().getGameTime()-begin>=100);
            return false;
        }
        if(returns!=null){
            if(!ReturnLesson.armed(p))done(m,false);
            else returns.use(m,p,m.level().getGameTime());
        }
        else respond(m,m.level().getGameTime());
        return true;
    }

    /** Runs before the conversation's early return. A reader may take
     * the full page timeout, but cannot keep a place from another room. */
    void hold(SectMember m,ServerLevel level,long now){
        if(lease==0)return;
        if(guest.level()!=level || guest.isRemoved() || !Knock.peaceful(guest) || !Knock.peaceful(m)
                || returns!=null && !ReturnLesson.armed(guest) || now>=lease || !Knock.free(guest,m)
                || begin<0 && (now>=expires || guest.distanceToSqr(m)>36 || !guest.hasLineOfSight(m)
                    || FolkTalk.inConversation(guest) && !FolkTalk.listening(guest,m))
                || now+80>=lease && !Knock.reserve(guest,m,240)){
            done(m,false);
            return;
        }
        if(now+80>=lease)lease=now+240;
    }

    boolean tick(SectMember m,ServerLevel level,long now){
        if(eating>0 && (!busy() || walking())){
            if(busy()){
                if(guest.isRemoved() || !guest.isAlive() || guest.level()!=level || guest.isSpectator()
                        || guest.distanceToSqr(m)>18*18){
                    done(m,false);
                }else{
                    if(begin>=0)begin++;
                    expires++;
                    if(walk!=null)walk.pause(m,guest);
                }
            }
            m.getNavigation().stop();
            m.attend(SectDuty.EAT);
            if(--eating%14==0)m.playSound(SoundEvents.GENERIC_EAT.value(),.32F,1.14F);
            return true;
        }
        eating=0;
        if(!busy())return false;
        if(guest.isRemoved() || !guest.isAlive() || guest.level()!=level || guest.isSpectator()
                || now>expires || guest.distanceToSqr(m)>18*18 || !free(m)){
            done(m,false);
            return false;
        }
        if(begin<0){
            begin=now;
            if(job==Activity.WALK)walk=new CourtWalk(m,guest);
            expires=now+(job==Activity.WALK?1460:610);
            next=begin;
            crouched=guest.isShiftKeyDown();
            m.getNavigation().stop();
        }
        if(dance!=null){
            boolean active=dance.active(m,guest,now);
            score=dance.points();
            if(!active)done(m,dance.complete());
        }else if(job==Activity.WALK)stroll(m,now);
        else practice(m,level,now);
        return busy();
    }

    private void stroll(SectMember m,long now){
        var origin=BlockPos.of(m.address());
        var place=guest.blockPosition().subtract(origin);
        if(Math.abs(m.across(place))>78 || Math.abs(m.inward(place))>43 || Math.abs(place.getY())>13){
            done(m,false);
            return;
        }
        distance=walk.advance(m,guest,now,line);
        var nav=m.getNavigation();
        if(m.distanceToSqr(guest)>6.25){
            if(now>=next){
                next=now+12;
                nav.moveTo(guest,m.stride()*1.29);
            }
            m.attend(SectDuty.TRAVEL);
        }else{
            nav.stop();
            m.attend(m.speechEnd()>now?SectDuty.SOCIAL:SectDuty.LISTEN);
            if(m.position().subtract(guest.position()).horizontalDistanceSqr()>.28){
                float to=(float)Math.toDegrees(Math.atan2(m.getX()-guest.getX(),guest.getZ()-m.getZ()));
                m.face(net.minecraft.util.Mth.rotLerp(.19F,m.getYRot(),to));
            }
        }
        m.getLookControl().setLookAt(guest,22,19);
        if(line<3 && (line==0 || distance>=line*6) && now-begin>=line*100 && m.distanceToSqr(guest)<40
                && m.hasLineOfSight(guest) && m.speechEnd()<=now)walk.speak(m,guest,now,line++);
        if(line>=3 && now>=begin+292 && m.distanceToSqr(guest)<20 && m.hasLineOfSight(guest))done(m,true);
    }

    private void beginTurn(SectMember m,ServerLevel world,long now){
        yaw=(float)Math.toDegrees(Math.atan2(m.getX()-guest.getX(),guest.getZ()-m.getZ()));
        m.face(yaw);
        int grade=DiscipleForm.of(m.person()).grade(m.strength());
        int level=Math.clamp(1+m.power()/17,1,5);
        int index=m.seat()+Friendship.of(guest,m).practices()*3+round;
        var kind=new RoadForm.Figure(RoadForm.Kind.TEACHER,m.school());
        if(returns!=null){
            returns.start();
            level=returns.level(level);
        }
        var cut=returns!=null?returns.opening(kind,m.seat()):sequence!=null?sequence.get(round):
            round==0 && previous!=null && previous.repeat()?previous.cut():
            kind.decide(index,round==1 && m.distanceToSqr(guest)>6,round==2 && score>0,false);
        int code=LESSON|cut.ordinal()|grade<<4|level<<6;
        var ready=move(m,code);
        if(LessonSpace.crowded(ready,m.position(),yaw,guest.getBoundingBox())){
            if(room==null || room.unused())room=new LessonSpace(m,world,guest);
            if(!room.moving()){
                m.attend(SectDuty.LISTEN);
                overlay("closer");
                room.waitForRoom(now);
            }
            return;
        }
        m.attend(SectDuty.DRILL);
        form=ready;
        turn=now+3;
        m.match(code,turn,m.blockPosition());
        guard=contact=crossed=false;
        origin=guest.getBoundingBox();
        overlay("read",round+1);
    }

    private void respond(SectMember m,long now){
        if(form==null || contact || guard)return;
        int t=(int)(now-turn);
        if(t<form.launch-5){overlay("soon");return;}
        if(!LessonGuard.window(form,t))return;
        guard=true;
        m.lessonHands(LessonGuard.raise(guest.getId(),t));
        guest.sendOverlayMessage(Component.literal("Guard set. Watch the edge."));
    }

    private void practice(SectMember m,ServerLevel level,long now){
        double range=m.distanceToSqr(guest);
        boolean sight=m.hasLineOfSight(guest);
        // A higher-priority activity can interrupt the actor's day. It
        // must not skip a contact and later credit a three-pass session.
        boolean skipped=returns!=null && attended>=0 && now!=attended+1;
        attended=now;
        if(skipped || range>6*6 || !sight || Math.abs(guest.getY()-m.getY())>1.08
                || PracticeLane.occupied(level,m,guest)){
            done(m,false);
            return;
        }
        m.getLookControl().setLookAt(guest,38,14);
        if(form==null){
            if(room!=null && room.waiting(now))return;
            if(room!=null && room.moving()){
                m.face(yaw);
                room.step(m,level,guest);
                if(!room.moving()){
                    m.attend(SectDuty.LISTEN);
                    next=now+3;
                }
                return;
            }
            if(now<next){
                if(returns!=null && round<3 && now==next-10 && !returns.answered())
                    guest.sendOverlayMessage(Component.literal("Again. Same opening."));
                return;
            }
            if(round>=3){
                done(m,true);
                return;
            }
            if(range>2.62*2.62){
                if(now%16==0)overlay("closer");
                return;
            }
            if(now<begin+21){
                m.attend(SectDuty.BOW);
                if(now==begin)overlay("bow");
                return;
            }
            beginTurn(m,level,now);
            return;
        }
        m.face(yaw);
        int t=(int)(now-turn);
        if(t==form.launch-5){
            overlay("now");
            FenceSound.at(level,m.position().add(0,1,0),FenceSound.Cut.GRIP,false,.44,1.11);
        }
        boolean key=guest.isShiftKeyDown();
        if(key && !crouched)respond(m,now);
        crouched=key;
        if(t==form.launch){
            WeaponPath.observe(guest);
            FenceSound.at(level,m.position().add(0,1,0),FenceSound.lesson(form.cut),false,.49,1.08);
        }
        if(!contact && form.dangerous(t)){
            var sweep=form.sweep(t,yaw,0,0);
            var hit=WeaponPath.meet(m,sweep,m.position(),guest);
            // A sidestep earns a dodge only when that same edge crossed
            // the visitor's original stance. A short cut stays a miss.
            if(!crossed){
                var opening=sweep.touch(m.position(),origin,origin);
                crossed=returns==null?opening!=null:ReturnLesson.threat(m,opening);
            }
            if(hit!=null){
                contact=true;
                if(guard)m.lessonHands(LessonGuard.check(m,guest,form,t,hit));
                else m.match(LessonTouch.record(m.matchCode(),form,t,hit),m.matchStart(),m.matchMark());
                var crossing=LessonGuard.place(form,m.position(),yaw,m.lessonHands());
                boolean bound=crossing!=null;
                FenceSound.at(level,bound?crossing:hit.point(),bound?FenceSound.Cut.GLANCE:FenceSound.Cut.CHECK,
                    false,bound?.56:.22,bound?1.09:1.06);
                if(guard && !bound)guest.sendOverlayMessage(Component.literal("Good timing. I stopped at your sleeve."));
                else overlay(bound?"caught":"point");
            }
        }
        if(t==form.finish+1){
            boolean step=crossed && guest.position().subtract(origin.getBottomCenter()).horizontalDistanceSqr()>.24*.24;
            Outcome result=TrainingNotes.result(guard,contact,step,range<=13,LessonGuard.vertex(m.lessonHands())>=0);
            var mark=new TrainingNotes.Mark(form.cut,result);
            focus=TrainingNotes.remember(focus,mark);
            if(result.earned)score++;
            if(returns!=null){
                String tip=returns.review(mark,now,guest.position(),m.position());
                guest.sendOverlayMessage(Component.literal(tip));
            }else if(result==Outcome.SET || result==Outcome.SHORT || result==Outcome.CHECK){
                guest.sendOverlayMessage(Component.literal(mark.answer()+"  ·  "+score+" / "+(round+1)));
            }else{
                overlay(switch(result){
                    case OUT->"boundary";
                    case TOUCH->"tag";
                    case PARRY->"guard";
                    default->"evade";
                },score,round+1);
                m.tell(Component.literal(mark.answer()),now+form.length-form.finish+20);
            }
        }
        if(t>=form.length){
            round++;
            form=null;
            m.match(0,0,BlockPos.ZERO);
            m.attend(SectDuty.LISTEN);
            int breath=returns==null?0:Math.clamp(DiscipleForm.of(m.person()).period(m.strength())/6,7,25);
            next=now+23+breath;
        }
    }
}
