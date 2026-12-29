package dev.wildercord.aura.world;

import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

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
    private boolean crouched,parried,struck;
    private float yaw;
    private RoadForm form;
    private java.util.List<RoadForm.Cut> sequence;
    private double distance;
    private net.minecraft.world.phys.Vec3 prior;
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
    boolean ribbon(SectMember m,ServerPlayer p,int style){
        return Friendship.of(p,m).affinity()>=8 && EighthTurn.knows(EighthTurn.card(p),style)
            && reserve(m,p,Activity.RIBBON,style);
    }
    boolean reserve(SectMember m,ServerPlayer p,Activity kind){
        return kind!=Activity.RIBBON && reserve(m,p,kind,-1);
    }
    private boolean reserve(SectMember m,ServerPlayer p,Activity kind,int style){
        if(busy() || !free(m) || kind!=Activity.WALK && kind!=Activity.RIBBON && !m.rank().sword())return false;
        dance=kind==Activity.RIBBON?new RibbonLesson(style):null;
        if(kind==Activity.RECITAL){
            int ending=CourtHistories.read(p,m).ending();
            if(ending<1)return false;
            sequence=CourtLesson.of(m.school()).form(ending);
        }else sequence=null;
        guest=p;
        job=kind;
        score=round=line=0;
        turn=begin=-1;
        expires=m.level().getGameTime()+FolkTalk.TIMEOUT+40;
        distance=0;
        prior=m.position();
        return true;
    }

    private void done(SectMember m,boolean success){
        m.quiet();
        if(dance!=null){
            dance.finish(m,guest,m.level().getGameTime(),success);
            dance=null;
        }else if(success){
            boolean walk=job==Activity.WALK;
            if(Friendship.record(guest,m,walk?Part.WALK:Part.PRACTICE,walk?12:7+score*4,score)){
                if(walk)m.friends().adjust(m.person().friend(),2);
                else{
                    m.life().lesson(m.level().getGameTime());
                    m.life().improve(75+score*51,m.level().getGameTime());
                }
                m.updateFitness();
                overlay(walk?"end_walk":"end",score,m.strength());
            }else overlay(walk?"again_walk":"again",score);
        }else if(guest.isAlive() && !guest.isRemoved())overlay("cancel");
        if(lesson(m.matchCode()))m.match(0,0,BlockPos.ZERO);
        m.getNavigation().stop();
        m.reconsider();
        guest=null;
        job=null;
        form=null;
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
        respond(m.level().getGameTime());
        return true;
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
                    prior=m.position();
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
        distance+=Math.min(.47,m.position().distanceTo(prior));
        prior=m.position();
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
        }
        m.getLookControl().setLookAt(guest,22,19);
        if(line<3 && (line==0 || distance>=line*6) && now-begin>=line*100 && m.distanceToSqr(guest)<40){
            var words=switch(line++){
                case 0 -> text("walk_open",guest.getName());
                case 1 -> text("walk."+m.person().rig(),m.person().friend().nameIn(m.campus()));
                default -> text("walk_home");
            };
            guest.sendSystemMessage(m.getName().copy().append("  ").append(words));
            m.tell(words,now+84);
        }
        if(line>=3 && now>=begin+292 && m.distanceToSqr(guest)<20)done(m,true);
    }

    private void beginTurn(SectMember m,long now){
        yaw=(float)Math.toDegrees(Math.atan2(m.getX()-guest.getX(),guest.getZ()-m.getZ()));
        m.face(yaw);
        m.attend(SectDuty.DRILL);
        turn=now+3;
        int grade=DiscipleForm.of(m.person()).grade(m.strength());
        int level=Math.clamp(1+m.power()/17,1,5);
        int index=m.seat()+Friendship.of(guest,m).practices()*3+round;
        var kind=new RoadForm.Figure(RoadForm.Kind.TEACHER,m.school());
        var cut=sequence!=null?sequence.get(round):kind.decide(index,round==1 && m.distanceToSqr(guest)>6,round==2 && score>0,false);
        int code=LESSON|cut.ordinal()|grade<<4|level<<6;
        form=move(m,code);
        m.match(code,turn,m.blockPosition());
        struck=parried=false;
        overlay("read",round+1);
    }

    private void respond(long now){
        if(form==null || struck || parried)return;
        int t=(int)(now-turn);
        if(t<form.launch-5){overlay("soon");return;}
        if(t>form.contact+1)return;
        parried=true;
        overlay("caught");
    }

    private void practice(SectMember m,ServerLevel level,long now){
        double range=m.distanceToSqr(guest);
        boolean sight=m.hasLineOfSight(guest);
        if(range>6*6 || !sight || Math.abs(guest.getY()-m.getY())>1.08){
            done(m,false);
            return;
        }
        m.getLookControl().setLookAt(guest,38,14);
        if(form==null){
            if(now<next)return;
            if(round>=3){
                done(m,true);
                return;
            }
            if(range>2.62*2.62 || range<.85){
                if(now%16==0)overlay("closer");
                return;
            }
            if(now<begin+21){
                m.attend(SectDuty.BOW);
                if(now==begin)overlay("bow");
                return;
            }
            beginTurn(m,now);
            return;
        }
        m.face(yaw);
        int t=(int)(now-turn);
        if(t==form.launch-5){
            overlay("now");
            FenceSound.at(level,m.position().add(0,1,0),FenceSound.Cut.GRIP,false,.44,1.11);
        }
        boolean key=guest.isShiftKeyDown();
        if(key && !crouched)respond(now);
        crouched=key;
        if(t==form.launch)FenceSound.at(level,m.position().add(0,1,0),FenceSound.lesson(form.cut),false,.49,1.08);
        if(t==form.contact && parried){
            var hit=WeaponPath.meet(m,form.sweep(t,yaw,0,0),m.position(),guest);
            if(hit!=null)FenceSound.at(level,hit.point(),FenceSound.Cut.GLANCE,false,.56,1.09);
        }
        if(!struck && !parried && form.dangerous(t) &&
                WeaponPath.meet(m,form.sweep(t,yaw,0,0),m.position(),guest)!=null){
            struck=true;
            FenceSound.at(level,guest.position().add(0,1,0),FenceSound.Cut.CHECK,false,.22,1.06);
            overlay("point");
        }
        if(t==form.finish+1){
            boolean fair=range<=13;
            if(!struck && fair)score++;
            overlay(!fair?"boundary":struck?"tag":parried?"guard":"evade",score,round+1);
        }
        if(t>=form.length){
            round++;
            form=null;
            m.match(0,0,BlockPos.ZERO);
            m.attend(SectDuty.LISTEN);
            next=now+23;
        }
    }
}
