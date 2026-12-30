package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.Utterance;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A training bout, with real steps and two willing partners. Either
 * can leave at any time. Nobody takes damage. Only settled results save.
 * No entities are spawned and no chunk is kept loaded for a lesson. */
public final class SectSparring {
    private static final int FIRST=12,LAST=15;
    private SectMember peer;
    private FencingPass pass;
    private LiftBind bind;
    private BladeSweep slipping;
    private AABB entered;
    private long stepped=Long.MIN_VALUE,agreement=Long.MIN_VALUE,restUntil;
    private PracticeTalk talk;
    // Per fencer. The observer and the other schools do not consume
    // this pupil's previous take when their own weapons meet.
    final FenceSound.Steel steel=new FenceSound.Steel();
    private int said=-1,spoken,leadNext=-1;
    private long sampleAt=Long.MIN_VALUE;
    private FencingGround floor=FencingGround.FLAT;
    private BlockPos sampled;
    private int axis;
    private String stop="";
    /** Last halted pass, transient. Both partners report the same side
     * and clock for the observer who is tracing an interrupted lesson. */
    public String lastStop(){return stop;}
    private void halt(SectMember m,long now,String why,Vec3 wanted){
        stop=why+" seat="+m.seat()+" age="+(now-m.matchStart())+" code="+m.matchCode()+
            " at="+m.position()+" target="+wanted+" grounded="+m.onGround();
        if(peer!=null)peer.sparring().stop=stop;
        leave(m,now);
    }
    public boolean reviewing(){return talk!=null;}
    public FencingGround ground(SectMember m){
        int code=m.matchCode()>>23&3;
        long now=m.level().getGameTime();
        if(sampleAt!=now || code!=axis || !m.matchMark().equals(sampled)){
            axis=code;
            sampleAt=now;
            sampled=m.matchMark();
            floor=FencingGround.read(m.level(),sampled,m.matchCode());
        }
        return floor;
    }
    private int rounds,wins;
    private long lastCredit=Long.MIN_VALUE,next;
    private int contacts;
    private int lastWinner=-1,lastTurn;
    public int lastTurn(){return lastTurn;}
    private int clientCode=-1;
    private FencingPass observed;

    public int rounds(){return rounds;}
    public int wins(){return wins;}
    public int contacts(){return contacts;}
    public int lastWinner(){return lastWinner;}

    public static boolean onPlatform(int seat){return seat>=FIRST && seat<=LAST;}

    public FencingPass observed(SectMember m){
        if(m.matchStart()==0 || SectCompany.lesson(m.matchCode()) || !onPlatform(m.seat()))return null;
        int code=m.matchCode();
        if(observed==null || code!=clientCode){
            clientCode=code;
            observed=new FencingPass(m.school(),m.seat()&~1,code);
        }
        return observed;
    }

    private static BlockPos mark(SectMember m){return m.post(SectRole.Period.DRILL);}
    private static boolean available(SectMember m){
        var plan=m.plan();
        return !m.busy() && m.isAlive() && !m.isRemoved() && !m.isPassenger() && !m.isSleeping()
            && m.getHealth()>m.getMaxHealth()*.60 && m.hurtTime==0 && m.getTarget()==null
            && !m.life().hungry() && !m.life().tired() && !SpareLesson.resting(m) && m.wrist()==0
            && plan.duty()==SectDuty.DRILL && plan.place()==SectDay.Place.MARK
            && plan.beat()==SectDay.Beat.NONE;
    }

    private boolean ready(SectMember m,long now){
        var p=Vec3.atBottomCenterOf(mark(m));
        return now>=next && talk==null && peer==null && !m.coach.waiting() && m.resident() && available(m)
            && (m.duty()==SectDuty.DRILL || m.duty()==SectDuty.WATCH && now<=restUntil+2)
            && m.distanceToSqr(p)<.64 && Math.abs(m.getY()-p.y)<=.51 && m.onGround();
    }

    private void meet(SectMember m,PracticeTalk scene,long now){
        talk=scene;
        said=-1;
        spoken=0;
        m.betweenPasses(true);
        m.getNavigation().stop();
        listen(m,now);
    }

    private void listen(SectMember m,long now){
        int phase=talk.phase(now);
        m.getLookControl().setLookAt(talk.other(m),18,20);
        boolean speaking=m==talk.speaker(phase);
        m.attend(speaking?SectDuty.SOCIAL:SectDuty.LISTEN);
        if(speaking && said!=phase){
            var part=talk.line(phase);
            long until=talk.until(phase)-part.tail();
            // Both residents must have been present from the beginning of
            // the line. A late tick cannot grant an unheard rematch.
            if(now>talk.until(phase)-part.ticks()+1)return;
            said=phase;
            spoken|=1<<phase;
            if(part.key()!=null)Utterance.begin(m,talk.other(m),null,part.key(),Utterance.QUIET);
            m.tell(Component.literal(part.words()),until);
        }
    }
    private boolean conversation(SectMember m,ServerLevel level,long now){
        var n=talk.other(m);
        if(n.level()!=level || n.sparring().talk!=talk || !available(m) || !available(n)
                || m.distanceToSqr(n)>20 || !m.hasLineOfSight(n) || PracticeLane.occupied(level,m,n)){
            leave(m,now);
            return false;
        }
        if(now<talk.end()){
            listen(m,now);
            return true;
        }
        var scene=talk;
        // If a chunk was paused while a reply was due, there was no
        // agreement. Neither student can spend the other's unheard turn.
        boolean heard=scene.heard(scene.first().sparring().spoken,scene.second().sparring().spoken);
        stopTalking(m,scene,now,heard);
        n.sparring().stopTalking(n,scene,now,heard);
        return false;
    }
    private void stopTalking(SectMember m,PracticeTalk scene,long now,boolean heard){
        if(talk!=scene)return;
        talk=null;
        m.betweenPasses(false);
        if(said>=0){
            var part=scene.line(said);
            if(part.key()!=null)Utterance.stopIf(m,part.key());
            if(m.speechEnd()==scene.until(said)-part.tail())m.quiet();
        }
        if(heard && scene.agreed()){
            agreement=Math.floorDiv(m.level().getOverworldClockTime(),24000);
            next=now+5;
            if(scene.coaching())leadNext=scene.second().seat();
        }else{
            agreement=Long.MIN_VALUE;
            leadNext=-1;
            next=now+(heard?520:56);
            restUntil=next;
        }
        m.reconsider();
    }

    private void begin(SectMember m,ServerLevel level,long now){
        if((m.seat()&1)!=0 || now<next || !ready(m,now))return;
        next=now+24;
        var partners=level.getEntitiesOfClass(SectMember.class,m.getBoundingBox().inflate(4),
            n->n.seat()==m.seat()+1 && n.campus()==m.campus() && n.school()==m.school()
                && n.address()==m.address() && n.sparring().ready(n,now));
        if(partners.size()!=1)return;
        var n=partners.getFirst();
        BlockPos v=mark(n).subtract(mark(m));
        if(v.getY()!=0 || v.getX()*v.getX()+v.getZ()*v.getZ()!=9 || !m.hasLineOfSight(n))return;
        if(PracticeLane.occupied(level,m,n)){
            next=restUntil=now+24;
            n.sparring().next=n.sparring().restUntil=next;
            return;
        }
        long day=Math.floorDiv(level.getOverworldClockTime(),24000);
        var a=ExchangeRead.profile(m,n);
        var b=ExchangeRead.profile(n,m);
        if(day!=agreement || day!=n.sparring().agreement || !ExchangeRead.accepts(a) || !ExchangeRead.accepts(b)){
            if(!ExchangeRead.accepts(a) && !ExchangeRead.accepts(b)){
                next=restUntil=now+260;
                n.sparring().next=n.sparring().restUntil=next;
                return;
            }
            var ask=PracticeTalk.ask(m,n,now,a,b);
            meet(m,ask,now);
            n.sparring().meet(n,ask,now);
            return;
        }
        int card=v.getZ()>0?0:v.getX()<0?1:v.getZ()<0?2:3;
        int code=ExchangeRead.OPEN|FencingPass.deal(m.school(),rounds,m.campus(),m.seat(),m.power(),n.power());
        code=ExchangeRead.approach(code,a,b,m.seat(),leadNext);
        // Take the read once, before either pupil advances. Both observers
        // receive the same decision through the existing match field.
        if(LowBrace.ready(m,n,a) && LowBrace.ready(n,m,b))code|=LowBrace.TOGETHER;
        long start=now+5;
        var match=new FencingPass(m.school(),m.seat(),code);
        join(m,n,match,start,code | card<<23);
        n.sparring().join(n,m,match,start,code | ((card+2)&3)<<23);
    }

    private void join(SectMember m,SectMember n,FencingPass match,long start,int code){
        peer=n;
        pass=match;
        leadNext=-1;
        restUntil=0;
        m.attend(SectDuty.DRILL);
        m.getNavigation().stop();
        m.match(code,start,mark(m));
        m.face(bearing(code));
    }

    public static float bearing(int code){return (code>>23&3)*90F;}

    /** Origin is the center of the two floor inlays. Axes rotate with
     * the school. Each student has +X on their own weapon side. */
    public static Vec3 world(BlockPos anchor,int code,double x,double y,double z){
        return switch(code>>23&3){
            case 0 -> Vec3.atBottomCenterOf(anchor).add(-x/16,y/16,(24-z)/16);
            case 1 -> Vec3.atBottomCenterOf(anchor).add((z-24)/16,y/16,-x/16);
            case 2 -> Vec3.atBottomCenterOf(anchor).add(x/16,y/16,(z-24)/16);
            default -> Vec3.atBottomCenterOf(anchor).add((24-z)/16,y/16,x/16);
        };
    }

    boolean tick(SectMember m,ServerLevel level,long now){
        if(!onPlatform(m.seat()))return false;
        if(talk!=null)return conversation(m,level,now);
        if(peer==null && now<restUntil && available(m)){
            m.attend(SectDuty.WATCH);
            return true;
        }
        if(peer==null)begin(m,level,now);
        if(peer==null)return talk!=null;
        int age=(int)(now-m.matchStart());
        if(peer.level()!=level || peer.sparring().peer!=m || !available(m) || !available(peer)
                || m.duty()!=SectDuty.DRILL || peer.duty()!=SectDuty.DRILL
                || !m.hasLineOfSight(peer) || Math.abs(m.getY()-m.matchMark().getY())>.58){
            halt(m,now,"partner unavailable",peer.position());
            return false;
        }
        // Initiative changes during a lesson. Check the gap once, before
        // either pupil advances, regardless of this tick's entity order.
        boolean first=peer.sparring().stepped!=now;
        if(first && PracticeLane.occupied(level,m,peer)){
            halt(m,now,"occupied",peer.position());
            return true;
        }
        if(age>pass.duration()){
            if(!pass.answered() || stepped!=now-1 || peer.sparring().stepped!=now-1
                    || pass.catchAt()>=0 && (bind==null || !bind.complete(pass))){
                halt(m,now,"missed answer or step",peer.position());
                return true;
            }
            return settle(m,level,now);
        }
        int code=m.matchCode();
        boolean lead=m.seat()==pass.leader();
        var motion=pass.sample(age);
        var floor=ground(m);
        float h=m.person().height;
        float y=floor.stance(motion.x(lead),motion.z(lead),m.getBbWidth()*8-.001F);
        var at=world(m.matchMark(),code,motion.x(lead),y,motion.z(lead));
        var delta=at.subtract(m.position());
        var steel=SwordMesh.practice(m.school(),DiscipleForm.of(m.person()).grade(m.strength()));
        if(!Float.isFinite(y) || Math.abs(delta.y)>.52 || delta.horizontalDistanceSqr()>1.25){
            halt(m,now,"unsupported stride",at);
            return true;
        }
        if(!FighterRig.planted(motion,lead,h,floor)){
            halt(m,now,"unsupported foot",at);
            return true;
        }
        var swath=PracticeLane.clearance(level,m,peer,m.matchMark(),code,pass,age,lead,h,steel,floor);
        if(swath==null){
            halt(m,now,"weapon clearance",at);
            return true;
        }
        // The swept interval ends on this tick. Include the final
        // release frame, which already samples the recovery pose.
        boolean slip=age>0 && pass.sample(age-1).slipping();
        slipping=slip?swath:null;
        entered=slip?m.getBoundingBox():null;
        m.face(bearing(code));
        m.setXxa(0);
        m.setZza(0);
        m.setDeltaMovement(Vec3.ZERO);
        // The root is driven horizontally each tick, so vanilla's
        // grounded auto-step may be unavailable at the carpet lip.
        // Clear the rise before crossing that lip, and descend only
        // after the rear foot has cleared it. The collision mover owns
        // every step, including a blocked rise under a low ceiling.
        if(delta.y>.001){
            m.move(MoverType.SELF,new Vec3(0,delta.y,0));
            if(m.getY()<at.y-.001){
                halt(m,now,"low ceiling",at);
                return true;
            }
        }
        m.move(MoverType.SELF,delta.multiply(1,0,1));
        if(at.y<m.getY()-.001 || delta.y>.001)
            m.move(MoverType.SELF,new Vec3(0,Math.min(0,at.y-m.getY())-.001,0));
        if(m.distanceToSqr(at)>.055){
            halt(m,now,"blocked root",at);
            return true;
        }
        stepped=now;
        // One report, after both roots have actually arrived. The actor
        // that ticked first must not announce an interrupted crossing.
        if(age>=0 && !first){
            var front=lead?m:peer;
            front.sparring().punctuate(front,level,age);
        }
        return true;
    }

    private void continueWith(SectMember m,ExchangeRead.Decision decision){
        int code=decision.apply(m.matchCode());
        if(m.matchCode()==code)return;
        pass=new FencingPass(m.school(),m.seat()&~1,code);
        peer.sparring().pass=pass;
        m.match(code,m.matchStart(),m.matchMark());
        peer.match(decision.apply(peer.matchCode()),peer.matchStart(),peer.matchMark());
    }

    private boolean holdLine(SectMember m,int age){
        if(pass.catchAt()<0 || age<pass.catchAt())return true;
        if(age==pass.catchAt())bind=peer.sparring().bind=new LiftBind();
        if(bind==null)return false;
        if(age>pass.freeAt())return bind.complete(pass);
        if(!bind.follow(pass,age,m,peer))return false;
        if(age==pass.loadAt()){
            var a=ExchangeRead.profile(m,peer);
            var b=ExchangeRead.profile(peer,m);
            if(!ExchangeRead.accepts(a) || !ExchangeRead.accepts(b))return false;
            boolean drive=bind.press(pass,a,b);
            continueWith(m,new ExchangeRead.Decision(ExchangeRead.Turn.RISE,drive,
                (m.matchCode()&ExchangeRead.EARLY)!=0));
        }
        return true;
    }

    private boolean cleared(SectMember m){
        var before=peer.sparring().entered;
        return slipping!=null && before!=null &&
            slipping.touch(Vec3.atBottomCenterOf(m.matchMark()),before,peer.getBoundingBox())==null;
    }

    private void punctuate(SectMember m,ServerLevel level,int age){
        // A planned miss can be spoiled by a clipped step or a shove.
        // Neither actor scores, flashes or sounds an impact on that pass.
        if((slipping!=null || peer.sparring().slipping!=null) &&
                (!cleared(m) || !peer.sparring().cleared(peer))){
            halt(m,level.getGameTime(),"partner entered cut",peer.position());
            return;
        }
        var beat=pass.cue(age);
        if(beat!=null && beat.cue()==FencingPass.Cue.CROSS){
            if(!pass.answered()){
                var decision=ExchangeRead.assess(m,peer,pass,age);
                if(decision==null){halt(m,level.getGameTime(),"first crossing",peer.position());return;}
                continueWith(m,decision);
            }else if(ExchangeRead.grip(m,pass,age,true)==null || ExchangeRead.grip(peer,pass,age,false)==null){
                halt(m,level.getGameTime(),"later crossing",peer.position());return;
            }
        }
        if(!holdLine(m,age)){
            halt(m,level.getGameTime(),"lost bind or support",peer.position());
            return;
        }
        FenceSound.drill(level,m,peer,pass,age);
        if(beat==null)return;
        if(beat.cue()==FencingPass.Cue.CROSS){
            contacts++;
            peer.sparring().contacts++;
        }else if(beat.cue()==FencingPass.Cue.YIELD){
            var yielding=pass.winner()==m.seat()?peer:m;
            var block=level.getBlockState(yielding.blockPosition().below());
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,block),
                yielding.getX(),yielding.getY()+.08,yielding.getZ(),6,.17,.04,.17,.056);
        }
    }

    private boolean settle(SectMember m,ServerLevel level,long now){
        var n=peer;
        long day=Math.floorDiv(level.getOverworldClockTime(),24000);
        var reply=ExchangeRead.turn(m.matchCode());
        boolean stop=reply==ExchangeRead.Turn.RESET;
        boolean review=day>lastCredit && day>n.sparring().lastCredit;
        if(!stop){
            finish(m,now,day);
            n.sparring().finish(n,now,day);
        }
        var winner=m.seat()==pass.winner()?m:n;
        var scene=stop || review?PracticeTalk.review(winner,winner==m?n:m,now,reply,
            winner.seat()==pass.leader()):null;
        // Normal completion keeps the lesson. Only interruption clears
        // both turns. There is no third swing under a teacher's reply.
        release(m,now,false);
        n.sparring().release(n,now,false);
        if(scene==null)return false;
        meet(m,scene,now);
        n.sparring().meet(n,scene,now);
        return true;
    }

    private void finish(SectMember m,long now,long day){
        rounds++;
        lastWinner=pass.winner();
        boolean won=m.seat()==lastWinner;
        if(won)wins++;
        lastTurn=pass.turn();
        if(day>lastCredit){
            lastCredit=day;
            var reply=ExchangeRead.turn(m.matchCode());
            Life.remember(m,peer,won?LifeHistory.Event.WON:LifeHistory.Event.DEFEAT,
                    "practice_"+reply.name().toLowerCase(java.util.Locale.ROOT));
            // The pupil on the receiving end has more to learn.
            m.life().improve(won?17:31,now);
            m.friends().adjust(peer.person(),2);
            m.updateFitness();
        }
    }

    void leave(SectMember m,long now){
        if(talk!=null){
            var scene=talk;
            var n=scene.other(m);
            n.sparring().stopTalking(n,scene,now,false);
            stopTalking(m,scene,now,false);
        }
        if(peer==null)return;
        var other=peer;
        if(other.sparring().peer==m)other.sparring().release(other,now,true);
        release(m,now,true);
    }

    private void release(SectMember m,long now,boolean interrupted){
        m.match(0,0,BlockPos.ZERO);
        peer=null;
        pass=null;
        bind=null;
        slipping=null;
        entered=null;
        stepped=Long.MIN_VALUE;
        next=now+(interrupted?23:42)+(rounds%4)*4;
        if(interrupted){
            restUntil=next;
            m.attend(SectDuty.WATCH);
        }
        m.reconsider();
    }

    void write(ValueOutput out){
        out.putInt("SparringTurn",lastTurn);
        out.putInt("SparringRounds",rounds);
        out.putInt("SparringWins",wins);
        out.putInt("SparringVictor",lastWinner);
        out.putInt("SparringClashes",contacts);
        out.putLong("SparringCredit",lastCredit);
    }
    void read(ValueInput in){
        lastTurn=Math.clamp(in.getIntOr("SparringTurn",0),0,7);
        rounds=Math.max(0,in.getIntOr("SparringRounds",0));
        wins=Math.clamp(in.getIntOr("SparringWins",0),0,rounds);
        lastWinner=in.getIntOr("SparringVictor",-1);
        contacts=Math.max(0,in.getIntOr("SparringClashes",0));
        lastCredit=in.getLongOr("SparringCredit",Long.MIN_VALUE);
    }
}
