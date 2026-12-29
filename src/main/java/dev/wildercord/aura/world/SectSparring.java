package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A training bout, with real steps and two willing partners. Either
 * can leave at any time. Nobody takes damage. Only settled results save.
 * No entities are spawned and no chunk is kept loaded for a lesson. */
public final class SectSparring {
    private static final int FIRST=12,LAST=15;
    private SectMember peer;
    private FencingPass pass;
    private long stepped=Long.MIN_VALUE,replyAt;
    private SectMember talkTo;
    private String answer;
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
    private static boolean willing(SectMember m){
        var plan=m.plan();
        return !m.busy() && m.isAlive() && !m.isRemoved() && !m.isPassenger() && !m.isSleeping()
            && m.getHealth()>m.getMaxHealth()*.60 && m.hurtTime==0 && m.getTarget()==null
            && !m.life().hungry() && !m.life().tired() && m.duty()==SectDuty.DRILL
            && plan.duty()==SectDuty.DRILL && plan.place()==SectDay.Place.MARK
            && plan.beat()==SectDay.Beat.NONE;
    }

    private boolean ready(SectMember m,long now){
        return now>=next && peer==null && m.resident() && willing(m)
            && mark(m).closerToCenterThan(m.position(),.86) && m.onGround();
    }

    private static boolean occupied(ServerLevel level,SectMember m,SectMember n){
        // School spectators can stand beside the square. The strip
        // between the partners belongs to anyone who walks into it.
        var a=m.position().add(0,.83,0);
        var b=n.position().add(0,.83,0);
        var strip=new AABB(a,b).inflate(.51,.66,.51);
        for(var e:level.getEntitiesOfClass(LivingEntity.class,strip,
                e->e!=m && e!=n && !e.isSpectator() && e.isAlive() && !e.isPassenger())){
            var box=e.getBoundingBox().inflate(.38,.65,.38);
            if(box.contains(a) || box.contains(b) || box.clip(a,b).isPresent())return true;
        }
        return false;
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
        if(v.getY()!=0 || v.getX()*v.getX()+v.getZ()*v.getZ()!=9 || !m.hasLineOfSight(n) || occupied(level,m,n))return;
        int card=v.getZ()>0?0:v.getX()<0?1:v.getZ()<0?2:3;
        int code=ExchangeRead.OPEN|FencingPass.deal(m.school(),rounds,m.campus(),m.seat(),m.power(),n.power());
        long start=now+5;
        var match=new FencingPass(m.school(),m.seat(),code);
        join(m,n,match,start,code | card<<23);
        n.sparring().join(n,m,match,start,code | ((card+2)&3)<<23);
    }

    private void join(SectMember m,SectMember n,FencingPass match,long start,int code){
        peer=n;
        pass=match;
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
        if(talkTo!=null){
            if(!willing(m) || !willing(talkTo) || now>=replyAt+65 || !talkTo.isAlive() ||
                    talkTo.level()!=level || m.distanceToSqr(talkTo)>20 || !m.hasLineOfSight(talkTo)){
                talkTo=null;answer=null;
            }else{
                m.getLookControl().setLookAt(talkTo,15,20);
                if(answer!=null && now>=replyAt){
                    if(talkTo.speechEnd()<=now && m.speechEnd()<=now)m.tell(Component.literal(answer),replyAt+59);
                    answer=null;
                }
                return true;
            }
        }
        if(peer==null)begin(m,level,now);
        if(peer==null)return false;
        int age=(int)(now-m.matchStart());
        if(peer.level()!=level || peer.sparring().peer!=m || !willing(m) || !willing(peer)
                || !m.hasLineOfSight(peer) || Math.abs(m.getY()-m.matchMark().getY())>.34){
            leave(m,now);
            return false;
        }
        if(m.seat()==pass.leader() && occupied(level,m,peer)){
            leave(m,now);
            return false;
        }
        if(age>pass.duration()){
            if(!pass.answered()){leave(m,now);return false;}
            var n=peer;
            long day=Math.floorDiv(level.getOverworldClockTime(),24000);
            finish(m,now,day);
            n.sparring().finish(n,now,day);
            leave(m,now);
            return false;
        }
        int code=m.matchCode();
        boolean lead=m.seat()==pass.leader();
        var motion=pass.sample(age);
        var at=world(m.matchMark(),code,motion.x(lead),0,motion.z(lead));
        var below=BlockPos.containing(at).below();
        var delta=at.subtract(m.position()).multiply(1,0,1);
        if(!level.hasChunkAt(below) || !level.getBlockState(below).entityCanStandOn(level,below,m)
                || delta.lengthSqr()>1.25){
            leave(m,now);
            return false;
        }
        m.face(bearing(code));
        m.setXxa(0);
        m.setZza(0);
        m.setDeltaMovement(Vec3.ZERO);
        m.move(MoverType.SELF,delta);
        if(m.distanceToSqr(at)>.055){
            leave(m,now);
            return false;
        }
        stepped=now;
        // One report, after both roots have actually arrived. The actor
        // that ticked first must not announce an interrupted crossing.
        if(age>=0 && peer.sparring().stepped==now){
            var front=lead?m:peer;
            front.sparring().punctuate(front,level,age);
        }
        return true;
    }

    private void punctuate(SectMember m,ServerLevel level,int age){
        var beat=pass.cue(age);
        if(beat!=null && beat.cue()==FencingPass.Cue.CROSS){
            if(!pass.answered()){
                var decision=ExchangeRead.assess(m,peer,pass,age);
                if(decision==null){leave(m,level.getGameTime());return;}
                int code=decision.apply(m.matchCode());
                var continuation=new FencingPass(m.school(),m.seat()&~1,code);
                pass=continuation;
                peer.sparring().pass=continuation;
                m.match(code,m.matchStart(),m.matchMark());
                peer.match(decision.apply(peer.matchCode()),peer.matchStart(),peer.matchMark());
            }else if(ExchangeRead.grip(m,pass,age,true)==null || ExchangeRead.grip(peer,pass,age,false)==null){
                leave(m,level.getGameTime());return;
            }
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
            String note=ExchangeRead.after(reply,won,m.seat()==pass.leader());
            talkTo=peer;
            replyAt=now+69;
            if(won)m.tell(Component.literal(note),now+63);
            else answer=note;
            // The pupil on the receiving end has more to learn.
            m.life().improve(won?17:31,now);
            m.friends().adjust(peer.person(),2);
            m.updateFitness();
        }
    }

    void leave(SectMember m,long now){
        if(talkTo!=null){
            var other=talkTo.sparring();
            if(other.talkTo==m){other.talkTo=null;other.answer=null;}
            talkTo=null;answer=null;
        }
        if(peer==null)return;
        var other=peer;
        if(other.sparring().peer==m)other.sparring().release(other,now);
        release(m,now);
    }

    private void release(SectMember m,long now){
        m.match(0,0,BlockPos.ZERO);
        peer=null;
        pass=null;
        next=now+(talkTo!=null?135:23)+(rounds%4)*4;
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
