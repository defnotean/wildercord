package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.SectSparring;
import dev.wildercord.aura.world.FencingGround;
import dev.wildercord.aura.world.PracticeLane;
import dev.wildercord.aura.world.SwordMesh;
import java.util.EnumSet;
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

/** A paired demonstration, not a projection. Either pupil can be
 * interrupted for a conversation. Both then have to reach their
 * starting marks and see one another before the next demonstration. */
final class GamesShift extends Goal {
    final OathholdCitizen member;
    final GamesRoad road;
    final int index,slot;
    private final boolean fencer;
    private GamesShift partner;
    private int number,age;
    private long next,arrived=Long.MIN_VALUE;
    private BlockPos last;

    GamesShift(OathholdCitizen person,int i){
        member=person;index=i;
        road=GamesRoad.road(index);slot=GamesRoad.position(index);
        fencer=GamesRoad.onStage(index);
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return member.freeForWork();}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){last=null;age=0;}
    void interrupt(){
        if(partner!=null)breakOff(member.level().getGameTime(),45);
    }
    boolean crossing(long now){
        if(slot!=0 || !active() || partner==null || !partner.active() || partner.partner!=this)return false;
        long a=member.game(),b=partner.member.game(),start=TrialPair.start(a);
        if(start==0 || start!=TrialPair.start(b) || TrialPair.round(a)!=TrialPair.round(b)
                || partner.member.level()!=member.level() || !member.hasLineOfSight(partner.member))return false;
        return TrialPair.of(road,TrialPair.round(a)).call((int)(now-start));
    }
    @Override public void stop(){
        member.getNavigation().stop();
        interrupt();
    }
    @Override public void tick(){
        if(!(member.level() instanceof ServerLevel level))return;
        long now=level.getGameTime();
        if(!fencer){around(now);return;}
        if(partner==null){
            at(member.workplace(),slot==0?3:-3,0);
            if(slot==0 && now>=next && member.tickCount%5==0)begin(level,now);
        }
        if(partner!=null)fence(level,now);
    }

    private void at(BlockPos target,int dx,int dz){
        if(!target.equals(last)){
            member.getNavigation().stop();
            last=target;age=0;
        }
        Vec3 spot=Vec3.atBottomCenterOf(target);
        double d=member.distanceToSqr(spot);
        if(d<.108){
            member.getNavigation().stop();
            face(member,(float)toDegrees(atan2(-dx,dz)));
            member.getLookControl().setLookAt(spot.x+dx,spot.y+1.36,spot.z+dz);
        }else if(d<1.61 && abs(member.getY()-spot.y)<.34){
            member.getNavigation().stop();
            member.getMoveControl().setWantedPosition(spot.x,spot.y,spot.z,.36);
        }else if(age++%37==0 && member.level().hasChunkAt(target))
            member.getNavigation().moveTo(spot.x,spot.y,spot.z,.526);
    }
    private static void face(OathholdCitizen c,float yaw){
        c.setYRot(Mth.rotLerp(.319F,c.getYRot(),yaw));
        c.setYBodyRot(c.getYRot());
    }

    private void around(long now){
        int q=floorMod(now+29L*index,616);
        var post=member.workplace();
        if(slot>=21){
            stroll(now);
        }else if(slot<=9){
            var counter=road.row().get(slot-2);
            int side=counter.bank()*road.side;
            int end=road.side*(index%2==1?1:-1);
            int x=q<240?0:q<405?end:q<512?-end:0;
            int z=q>=405 && q<512?side:q>=540?-side:0;
            at(post.offset(x,0,z),x,2*(z==side?side:-side));
            if(q==158 || q==447)member.triggerWorkSwing();
        }else if(slot<13){
            int lean=q>363 && q<520?road.side:0;
            at(post.offset(lean,0,0),lean,road.side*3);
        }else if(slot==13){
            at(post,road.side*(q>402?-2:2),road.side*2);
        }else if(slot<=16){
            at(post,road.x(GamesRoad.STAGE)-GamesRoad.PEOPLE.get(index).lx(),-road.side*4);
        }else{
            int k=q<288?0:q<425?1:q<538?2:1;
            at(post.offset(k*2*road.side,0,0),k==0?0:-road.side,slot==17?-road.side:road.side);
        }
    }
    private void stroll(long now){
        int who=slot-21;
        int s=GamesRoad.bank(who);
        int home=GamesRoad.meet(road,who);
        // One pair comes along from the harbour. The others go between
        // the stalls and the mat. Each travels on their side of the carpet.
        int other=switch(who){
            case 0->20;
            case 1->12;
            case 2->17;
            case 3->25;
            case 4->31;
            case 5->32;
            case 6->10;
            case 7->-7;
            default->home-Integer.signum(home)*13;
        };
        int elapsed=floorMod(now+((who*223+29*index)%791),764+13*who);
        int v=elapsed<121?home:elapsed<189?(2*home+other)/3:elapsed<431?other:
            elapsed<592?(home+other)/2:home;
        boolean nearShop=(v==home || v==other) && Math.abs(v)>=9 && elapsed%127<72;
        int u=s*(nearShop?4:elapsed<431?3:2);
        int look=nearShop?(who%2==0?1:-1):who%2==1?1:-1;
        at(member.workplace().offset(road.side*(home-v),0,road.side*(u-3*s)),
            nearShop?0:road.side*(elapsed<431?1:-1),look*road.side*3);
        if(elapsed==112 || elapsed==364)member.triggerWorkSwing();
    }

    private boolean ready(){
        return partner==null && active() && member.onGround() &&
            member.distanceToSqr(Vec3.atBottomCenterOf(member.workplace()))<.15;
    }
    private boolean active(){return member.isAlive() && !member.isRemoved() && member.freeForWork();}
    private void begin(ServerLevel level,long now){
        next=now+20;
        if(!ready())return;
        BlockPos other=member.workplace().east(3);
        var floor=member.workplace().offset(1,-1,0);
        if(!level.hasChunkAt(floor) || !level.getBlockState(floor).is(Blocks.SEA_LANTERN))return;
        var peers=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(other).inflate(.63),
            c->c.games!=null && c.games.index==index+1 && c.workplace().equals(other) &&
                c.games.ready() && member.hasLineOfSight(c));
        if(peers.size()!=1)return;
        var foe=peers.getFirst().games;
        if(foe.next>now || PracticeLane.occupied(level,member,foe.member))return;
        int round=floorMod(number++,12);
        join(foe,round,now+6);
        foe.join(this,round,now+6);
        respond(level,1,Vec3.atCenterOf(floor).add(0,1,0));
    }
    private void join(GamesShift other,int round,long start){
        partner=other;
        member.getNavigation().stop();
        member.pair(TrialPair.pack(index,round,start));
    }
    private void reset(long now,int delay){
        partner=null;next=now+delay;arrived=Long.MIN_VALUE;
        member.pair(TrialPair.pack(index,0,0));
        last=null;
    }
    private void breakOff(long now,int delay){
        if(partner!=null && partner.partner==this)partner.reset(now,delay);
        reset(now,delay);
    }
    private void respond(ServerLevel level,int beat,Vec3 here){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,member.getBoundingBox().inflate(11,4,8),
            c->c.games!=null && !c.games.fencer && c.freeForWork());
        for(var guest:crowd){
            if(guest.games.slot>=13 && guest.games.slot<=17 || beat==3 || floorMod(guest.style(),3)==0)
                guest.watchBout(here,beat);
        }
    }

    private void fence(ServerLevel level,long now){
        long signal=member.game();
        var trial=TrialPair.of(road,TrialPair.round(signal));
        int dt=(int)(now-TrialPair.start(signal));
        if(!active() || !partner.active() || partner.partner!=this ||
                partner.member.level()!=level || !member.hasLineOfSight(partner.member)){
            breakOff(now,49);return;
        }
        if(dt>trial.pass().duration()){breakOff(now,32);return;}
        boolean leading=slot==trial.pass().leader();
        if((leading && PracticeLane.occupied(level,member,partner.member))
                || !PracticeLane.clear(level,member,partner.member,member.workplace(),trial.bearingCode(slot),
                    trial.pass(),dt,leading,TrialPair.pupil(road,slot).height,
                    SwordMesh.practice(TrialPair.house(road,slot),2),FencingGround.FLAT)){
            breakOff(now,46);return;
        }
        var step=trial.pass().sample(dt);
        var target=trial.place(member.workplace(),slot,step);
        var below=BlockPos.containing(target).below();
        Vec3 delta=target.subtract(member.position());
        if(delta.lengthSqr()>1.25 || !level.hasChunkAt(below) ||
                !level.getBlockState(below).entityCanStandOn(level,below,member)){
            breakOff(now,41);return;
        }
        member.getNavigation().stop();
        member.setXxa(0);
        member.setZza(0);
        member.setDeltaMovement(Vec3.ZERO);
        member.move(MoverType.SELF,delta.multiply(1,0,1));
        if(member.distanceToSqr(target)>.055){breakOff(now,45);return;}
        face(member,trial.bearing(slot));
        arrived=now;
        if(dt<0 || partner.arrived!=now)return;
        // Both collision boxes arrived and both edges cleared the crowd.
        // The second tick can belong to either performer.
        (leading?this:partner).call(level,trial,dt);
    }
    private void call(ServerLevel level,TrialPair trial,int dt){
        var beat=trial.pass().cue(dt);
        if(beat==null)return;
        switch(beat.cue()){
            case MISS->member.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.41F,1.371F);
            case CROSS->{
                var meet=beat.meet();
                var contact=SectSparring.world(member.workplace(),trial.bearingCode(slot),meet.x(),meet.y(),meet.z());
                level.playSound(null,contact.x,contact.y,contact.z,SoundEvents.CHAIN_HIT,SoundSource.NEUTRAL,.62F,1.691F);
                level.sendParticles(ParticleTypes.CRIT,contact.x,contact.y,contact.z,6,.073,.072,.072,.071);
                respond(level,2,contact);
            }
            case YIELD->{
                member.playSound(SoundEvents.SHIELD_BLOCK.value(),.361F,1.121F);
                respond(level,3,member.getEyePosition());
            }
            default->{}
        }
    }
}
