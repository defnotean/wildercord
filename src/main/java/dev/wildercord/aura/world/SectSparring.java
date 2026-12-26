package dev.wildercord.aura.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
    private int rounds,wins;
    private long lastCredit=Long.MIN_VALUE,next;
    private int contacts;
    private int lastWinner=-1;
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
            && !m.life().hungry() && !m.life().tired() && m.duty()==SectDuty.DRILL
            && plan.duty()==SectDuty.DRILL && plan.place()==SectDay.Place.MARK
            && plan.beat()==SectDay.Beat.NONE;
    }

    private boolean ready(SectMember m,long now){
        return now>=next && peer==null && m.resident() && willing(m)
            && mark(m).closerToCenterThan(m.position(),.86) && m.onGround();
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
        int card=v.getZ()>0?0:v.getX()<0?1:v.getZ()<0?2:3;
        int code=FencingPass.deal(m.school(),rounds,m.campus(),m.seat(),m.power(),n.power());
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
        if(peer==null)begin(m,level,now);
        if(peer==null)return false;
        int age=(int)(now-m.matchStart());
        if(peer.level()!=level || peer.sparring().peer!=m || !willing(m) || !willing(peer)
                || !m.hasLineOfSight(peer) || Math.abs(m.getY()-m.matchMark().getY())>.34){
            leave(m,now);
            return false;
        }
        if(age>pass.duration()){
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
        if(lead && age>=0){
            var beat=pass.cue(age);
            if(beat!=null)punctuate(m,level,beat);
        }
        return true;
    }

    private void punctuate(SectMember m,ServerLevel level,FencingPass.Beat beat){
        if(beat.cue()==FencingPass.Cue.CROSS){
            var point=beat.meet();
            Vec3 v=world(m.matchMark(),m.matchCode(),point.x(),point.y(),point.z());
            contacts++;
            peer.sparring().contacts++;
            level.playSound(null,v.x,v.y,v.z,SoundEvents.CHAIN_HIT,SoundSource.NEUTRAL,
                .32F,.94F+Math.min(.64F,(m.power()+peer.power())*.004F));
            level.playSound(null,v.x,v.y,v.z,SoundEvents.TRIDENT_HIT,SoundSource.NEUTRAL,.24F,1.54F);
        }else if(beat.cue()==FencingPass.Cue.MISS){
            m.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.32F,1.33F);
        }else if(beat.cue()==FencingPass.Cue.CHECK || beat.cue()==FencingPass.Cue.HEEL){
            peer.playSound(SoundEvents.SHIELD_BLOCK.value(),.23F,1.18F);
        }else if(beat.cue()==FencingPass.Cue.YIELD){
            var yielding=pass.winner()==m.seat()?peer:m;
            var block=level.getBlockState(yielding.blockPosition().below());
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,block),
                yielding.getX(),yielding.getY()+.08,yielding.getZ(),6,.17,.04,.17,.056);
            yielding.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK,.19F,.97F);
        }
    }

    private void finish(SectMember m,long now,long day){
        rounds++;
        lastWinner=pass.winner();
        boolean won=m.seat()==lastWinner;
        if(won)wins++;
        if(day>lastCredit){
            lastCredit=day;
            // The pupil on the receiving end has more to learn.
            m.life().improve(won?17:31,now);
            m.friends().adjust(peer.person(),2);
            m.updateFitness();
        }
    }

    void leave(SectMember m,long now){
        if(peer==null)return;
        var other=peer;
        if(other.sparring().peer==m)other.sparring().release(other,now);
        release(m,now);
    }

    private void release(SectMember m,long now){
        m.match(0,0,BlockPos.ZERO);
        peer=null;
        pass=null;
        next=now+19+(rounds%4)*4;
        m.reconsider();
    }

    void write(ValueOutput out){
        out.putInt("SparringRounds",rounds);
        out.putInt("SparringWins",wins);
        out.putInt("SparringVictor",lastWinner);
        out.putInt("SparringClashes",contacts);
        out.putLong("SparringCredit",lastCredit);
    }
    void read(ValueInput in){
        rounds=Math.max(0,in.getIntOr("SparringRounds",0));
        wins=Math.clamp(in.getIntOr("SparringWins",0),0,rounds);
        lastWinner=in.getIntOr("SparringVictor",-1);
        contacts=Math.max(0,in.getIntOr("SparringClashes",0));
        lastCredit=in.getLongOr("SparringCredit",Long.MIN_VALUE);
    }
}
