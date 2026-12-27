package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.SectSparring;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SandCard.*;

/** Three staggered exhibitions, first to two. Red calls a shared
 * exchange once both players are on their marks. A conversation
 * breaks the bind for both people. The score survives a broken pass.
 * A herald calling a challenger has priority over every exhibition. */
final class SandShift extends Goal {
    final OathholdCitizen actor;
    final SandFighter who;
    final int side;
    final BlockPos centre;
    private SandShift partner;
    private SandCard card;
    private SandCorner.Advice advice;
    private long draw=Long.MIN_VALUE,last=Long.MIN_VALUE,rest;
    private int score,stall;
    private boolean decided,spent;
    private UUID bow;
    private Set<UUID> bent;
    private int bind;
    SandShift(OathholdCitizen actor,SandFighter who){
        this.actor=actor;
        this.who=who;
        this.side=who.side();
        this.centre=who.floor(actor.workplace());
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return actor.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){
        actor.getNavigation().stop();
        interrupt();
    }

    boolean done(long turn){return turn==last;}
    void interrupt(){if(partner!=null)breakOff(actor.level().getGameTime()+18);}
    private void reset(long next){
        partner=null;
        card=null;
        advice=null;
        bent=null;
        bow=null;
        rest=next;
        actor.pair(rail(who));
    }
    private void breakOff(long next){
        if(partner!=null && partner.partner==this)partner.reset(next);
        reset(next);
    }

    static void clear(ServerLevel level,BlockPos centre){
        var area=new AABB(centre).inflate(38,7,38);
        for(var e:level.getEntitiesOfClass(OathholdCitizen.class,area,p->p.sand!=null && p.sand.centre.equals(centre)))
            e.sand.recall(level);
    }
    private void recall(ServerLevel level){
        interrupt();
        rest=level.getGameTime()+56;
        var h=actor.workplace();
        if(actor.distanceToSqr(Vec3.atBottomCenterOf(h))<.36 || actor.isPassenger())return;
        for(int i=0;i<6;i++){
            int dx=(i%3)*(side==0?1:-1);
            var to=h.offset(dx,0,i<3?0:who.post.lz()<0?1:-1);
            var spot=Vec3.atBottomCenterOf(to);
            if(!StreetStep.paved(level,spot.x,spot.y,spot.z))continue;
            var box=actor.getBoundingBox().move(spot.subtract(actor.position()));
            if(!level.noCollision(actor,box) || !level.getEntities(actor,box,e->e.isAlive() && e.isPickable()).isEmpty())continue;
            actor.getNavigation().stop();
            actor.setDeltaMovement(Vec3.ZERO);
            level.sendParticles(ParticleTypes.POOF,actor.getX(),actor.getY()+.8,actor.getZ(),12,.12,.35,.12,.03);
            actor.teleportTo(level,spot.x,spot.y,spot.z,Set.of(),who.post.yaw(),0,false);
            return;
        }
    }

    @Override public void tick(){
        if(!(actor.level() instanceof ServerLevel level))return;
        long now=level.getGameTime();
        if(TournamentRound.inUse(level,centre)){
            if(now>=rest)recall(level);
            actor.getNavigation().stop();
            face(who.post.yaw());
            return;
        }
        long slot=when(now,who);
        if(slot!=draw){
            interrupt();
            draw=slot;
            score=0;
            spent=false;
        }
        if(partner!=null){
            fence(level,now);
            return;
        }
        boolean on=slot!=Long.MIN_VALUE && !done(slot) && now-slot*INTERVAL<SPAN-182;
        if(!on){
            walk(level,actor.workplace(),.206,who.post.yaw());
            return;
        }
        int lane=lane(slot);
        var foot=mark(centre,lane,side);
        walk(level,foot,.247,side==0?-90:90);
        if(side==0 && now>=rest && actor.tickCount%4==0 && ready(foot))start(level,now,lane);
    }

    private void face(float yaw){
        float angle=Mth.rotLerp(.42F,actor.getYRot(),yaw);
        actor.setYRot(angle);actor.setYBodyRot(angle);actor.setYHeadRot(angle);
    }
    private void halt(){
        actor.getNavigation().stop();
        actor.setXxa(0);
        actor.setZza(0);
        actor.setDeltaMovement(Vec3.ZERO);
    }
    private void walk(ServerLevel level,BlockPos to,double speed,float yaw){
        var seek=Vec3.atBottomCenterOf(to);
        var delta=seek.subtract(actor.position());
        double r=delta.horizontalDistance();
        if(r<.036 && abs(delta.y)<.16){
            stall=0;
            halt();
            face(yaw);
            return;
        }
        double s=min(speed,r)/max(.001,r);
        var look=delta.scale(s+.32/max(.001,r)).add(actor.position());
        if(abs(delta.y)>.18 || r>43 || !StreetStep.paved(level,look.x,seek.y,look.z) || stall>6){
            if(actor.tickCount%22==0){
                stall=0;
                if(level.hasChunkAt(to))actor.getNavigation().moveTo(seek.x,seek.y,seek.z,.58);
            }
            return;
        }
        halt();
        var prev=actor.position();
        actor.move(MoverType.SELF,delta.multiply(s,0,s));
        stall=actor.distanceToSqr(prev)<.0001?stall+1:0;
        face(r>.22?(float)toDegrees(atan2(-delta.x,delta.z)):yaw);
    }
    private boolean active(){
        return actor.isAlive() && !actor.isRemoved() && actor.freeForWork() && actor.hurtTime==0;
    }
    private boolean ready(BlockPos foot){
        // A horizontal move with zero vertical velocity can leave the
        // collision flag unset. Check support under the actual feet.
        return partner==null && active() && abs(actor.getY()-foot.getY())<.024
            && actor.distanceToSqr(Vec3.atBottomCenterOf(foot))<.018
            && StreetStep.paved(actor.level(),actor.getX(),foot.getY(),actor.getZ());
    }

    private void start(ServerLevel level,long now,int lane){
        if(!level.hasChunkAt(centre) || !level.getBlockState(centre).is(Blocks.GOLD_BLOCK))return;
        var other=mark(centre,lane,1);
        var peers=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(other).inflate(.42),p->
            p.sand!=null && p.sand.draw==draw && p.sand.who==blue(draw) && p.sand.centre.equals(centre)
            && p.sand.ready(other) && p.sand.rest<=now && !p.sand.done(draw) && actor.hasLineOfSight(p));
        if(peers.size()!=1)return;
        var rival=peers.getFirst().sand;
        // Resuming after a partial chunk unload starts a clean score.
        if(rival.score!=score)score=rival.score=0;
        var a=SandCorner.Advice.listen(level,centre,who);
        var b=SandCorner.Advice.listen(level,centre,rival.who);
        var pass=SandCard.draw(draw,score,now+6,a.call(),b.call(),a.bonus(),b.bonus());
        if(now+pass.pass().duration()+8>draw*INTERVAL+SPAN)return;
        join(rival,pass,a);
        rival.join(this,pass,b);
        if(score==0)actor.playSound(SoundEvents.BELL_BLOCK,.43F,1.34F+.12F*lane);
    }
    private void join(SandShift other,SandCard bout,SandCorner.Advice tips){
        partner=other;
        card=bout;
        advice=tips;
        bow=null;
        bent=tips.seconds().isEmpty() || spent?null:new HashSet<>();
        bind=bout.firstBind();
        decided=false;
        actor.pair(card.pack(side));
        halt();
    }

    /** One clean bow per team per bout. Holding sneak before the
     * bind cannot trigger a signal. Wait for both corners before
     * selecting the answer so entity tick order never decides a tie. */
    private void bow(ServerLevel level,int age){
        if(bent==null || bow!=null || age>bind+10)return;
        for(var p:level.players()){
            var id=p.getUUID();
            if(!advice.seconds().contains(id))continue;
            if(!p.isShiftKeyDown()){bent.remove(id);continue;}
            if(!bent.add(id) || age<bind-2 || !SandCorner.present(p,centre)
                    || SandCorner.read(p).coach()!=who || !p.hasLineOfSight(actor))continue;
            var to=actor.getEyePosition().subtract(p.getEyePosition()).normalize();
            if(p.getLookAngle().dot(to)<.69)continue;
            bow=id;
            break;
        }
    }
    private void signal(ServerLevel level,boolean opposed){
        if(bow==null)return;
        advice.heard(level,bow,opposed);
        level.sendParticles(ParticleTypes.WAX_ON,actor.getX(),actor.getY()+2.26,actor.getZ(),9,.19,.13,.16,.051);
        actor.playSound(SoundEvents.BELL_BLOCK,.476F,1.68F);
    }
    private void listen(ServerLevel level,int age){
        if(age<=bind+10){
            bow(level,age);
            partner.bow(level,age);
        }else if(age==bind+11 && (bow!=null || partner.bow!=null)){
            var reply=card.signal(bow!=null,partner.bow!=null);
            signal(level,partner.bow!=null);
            partner.signal(level,bow!=null);
            if(reply==card)return;
            card=partner.card=reply;
            actor.pair(reply.pack(0));
            partner.actor.pair(reply.pack(1));
        }
    }

    private void fence(ServerLevel level,long now){
        int age=(int)(now-card.start());
        var pass=card.pass();
        if(!active() || !partner.active() || partner.partner!=this || partner.actor.level()!=level ||
                !actor.hasLineOfSight(partner.actor) || partner.draw!=draw || partner.card!=card){
            breakOff(now+33);return;
        }
        if(age>pass.duration()){
            breakOff(now+8);return;
        }
        var step=pass.sample(age);
        var spot=card.place(centre,side,step);
        var delta=spot.subtract(actor.position());
        if(delta.lengthSqr()>1.31 || !StreetStep.paved(level,spot.x,spot.y,spot.z)){
            breakOff(now+31);return;
        }
        halt();
        actor.move(MoverType.SELF,delta.multiply(1,0,1));
        if(actor.distanceToSqr(spot)>.047){breakOff(now+26);return;}
        face(card.bearing(side));
        if(age<0 || side!=0)return;
        listen(level,age);
        var prev=pass.cue(age-1);
        if(!decided && prev!=null && prev.cue()==FencingPass.Cue.YIELD)point(level);
        var beat=pass.cue(age);
        if(beat==null)return;
        switch(beat.cue()){
            case MISS->actor.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.46F,1.31F);
            case HEEL,CHECK->actor.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK,.39F,1.07F);
            case CROSS->{
                int lead=pass.leader();
                var hit=beat.meet();
                var at=SectSparring.world(mark(centre,card.lane(),lead),card.bearingCode(lead),hit.x(),hit.y(),hit.z());
                level.playSound(null,at.x,at.y,at.z,SoundEvents.CHAIN_HIT,SoundSource.NEUTRAL,.69F,1.26F+.055F*(age%7));
                level.sendParticles(ParticleTypes.CRIT,at.x,at.y,at.z,6,.074,.07,.072,.054);
            }
            case YIELD->actor.playSound(SoundEvents.SHIELD_BLOCK.value(),.39F,1.1F);
            default->{}
        }
    }
    private void point(ServerLevel level){
        decided=true;
        score=partner.score=card.after();
        spent|=bow!=null;
        partner.spent|=partner.bow!=null;
        int win=card.pass().winner();
        var best=win==0?actor:partner.actor;
        var at=best.getEyePosition();
        boolean finalTouch=card.finalTouch();
        if(finalTouch){
            last=partner.last=draw;
            advice.finish(level,centre,win==0);
            partner.advice.finish(level,centre,win==1);
            var colour=win==0?ParticleTypes.CHERRY_LEAVES:ParticleTypes.SOUL_FIRE_FLAME;
            level.sendParticles(colour,at.x,at.y+1.16,at.z,13,.56,.2,.54,.031);
            best.playSound(SoundEvents.BELL_BLOCK,.73F,win==0?1.53F:1.22F);
        }
        var seats=new AABB(centre).inflate(54,30,54);
        for(var guest:level.getEntitiesOfClass(OathholdCitizen.class,seats,p->p.freeForWork() && (p.stand()!=null
                ?p.stand().favourite()==card.red() || p.stand().favourite()==card.blue()
                :p.getY()>centre.getY()+8 && (card.lane()==0 || (p.getZ()-centre.getZ())*row(card.lane())>0)))){
            var stand=guest.stand();
            if(stand!=null)guest.watchBout(at,stand.favourite()==card.side(win)?3:2);
            else if(finalTouch || floorMod(guest.style()+score,3)==0)guest.watchBout(at,finalTouch?3:2);
        }
    }
}
