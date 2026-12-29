package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.SlippingSteel;
import dev.wildercord.aura.Aura;
import dev.wildercord.aura.world.RoadForm.Cut;
import dev.wildercord.aura.world.RoadForm.Figure;
import dev.wildercord.aura.world.RoadForm.Kind;
import dev.wildercord.monster.MageHunter;
import net.minecraft.world.damagesource.DamageSource;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.Vec3;

/** One target, one locked heading, at most one real weapon hit. Wards,
 * knockouts, armour, mana drain and alliances still belong to the mob.
 * No attack or target is reconstructed on loading a saved world. */
public final class RoadCombat {
    public record Channel(EntityDataAccessor<Long> clock,EntityDataAccessor<Integer> action,
                          EntityDataAccessor<Float> yaw,EntityDataAccessor<Long> deflect){
        public void init(SynchedEntityData.Builder builder){
            builder.define(clock,0L);
            builder.define(action,0);
            builder.define(yaw,0F);
            builder.define(deflect,0L);
        }
    }

    /** Leave vanilla pathfinding, perception, door handling and target
     * selection intact. Never execute the vanilla instant melee swing. */
    public static class Approach extends MeleeAttackGoal {
        private final BooleanSupplier free;
        private final java.util.function.Supplier<RoadCombat> link;
        public Approach(PathfinderMob mob,double speed,boolean follow,
                        BooleanSupplier free,java.util.function.Supplier<RoadCombat> link){
            super(mob,speed,follow);
            this.free=free;
            this.link=link;
        }
        @Override public boolean canUse(){return free.getAsBoolean() && super.canUse();}
        @Override public boolean canContinueToUse(){return free.getAsBoolean() && super.canContinueToUse();}
        @Override public void tick(){
            if(!link.get().busy())super.tick();
        }
        @Override protected void checkAndPerformAttack(LivingEntity target){
            if(isTimeToAttack() && link.get().open(target))resetAttackCooldown();
        }
    }

    private static final Cut[] CUTS=Cut.values();
    private final PathfinderMob mob;
    private final Channel key;
    private RoadForm plan;
    private RoadRecovery recovery;
    private RoadGuard reception;
    private int lastCode=-1;
    private Figure lastFigure;
    private LivingEntity opponent;
    private final Contact effect=new Contact();
    private boolean spent;
    private int bracedBy=-1;
    private RoadReply reply;
    private long ready;
    private int number;

    public RoadCombat(PathfinderMob owner,Channel key){this.mob=owner;this.key=key;}

    /** Only the actual damage call gets the measured location. Never
     * look up the last probe on a target; multiple arms may test it. */
    static final class Contact {
        private int id;
        private BladeSweep.Touch point;
        private boolean emitted;
        private Answer answer=Answer.NONE;

        void begin(int target,BladeSweep.Touch hit){
            clear();
            id=target;
            point=hit;
        }
        Vec3 take(int target){
            if(point==null || target!=id || emitted)return null;
            emitted=true;
            return point.point();
        }
        Vec3 admit(int target,Answer defence){
            if(point==null || target!=id || answer!=Answer.NONE || defence==Answer.NONE)return null;
            answer=defence;
            return point.point();
        }
        Answer answer(){return answer;}
        void clear(){
            emitted=false;
            answer=Answer.NONE;
            point=null;
        }
    }

    enum Answer { NONE, SHIELD, GUARD, PARRY }

    /** Called by vanilla only after positive item absorption. A raised
     * shield on the far side of a traveller never reaches this callback. */
    public void blocked(LivingEntity target,DamageSource source){
        if(target==opponent && source.getDirectEntity()==mob && source.getEntity()==mob)
            effect.admit(target.getId(),Answer.SHIELD);
    }

    private static RoadCombat directAttack(LivingEntity target,DamageSource source){
        var direct=source.getDirectEntity();
        if(direct==null || direct!=source.getEntity())return null;
        var attack=direct instanceof AuraFighter a?a.crossing():direct instanceof MageHunter h?h.crossing():null;
        return attack!=null && attack.opponent==target?attack:null;
    }

    static Vec3 parried(LivingEntity target,DamageSource source){
        var attack=directAttack(target,source);
        return attack!=null && attack.effect.answer()==Answer.PARRY?attack.effect.point.point():null;
    }

    /** The guard itself decides admission, including timing, facing,
     * guard breaks and costs. A rejected blow or a projectile cannot
     * borrow a melee contact. */
    public static Vec3 guarded(LivingEntity target,DamageSource source,boolean perfect){
        var attack=directAttack(target,source);
        if(attack==null)return null;
        var point=attack.effect.admit(target.getId(),perfect?Answer.PARRY:Answer.GUARD);
        if(point!=null && target instanceof AuraFighter defender && !(target instanceof SwordMaster))
            defender.crossing().receive(attack.effect.point,perfect);
        return point;
    }

    private Vec3 localImpact(BladeSweep.Touch hit){
        var then=WeaponPath.observe(mob).getBottomCenter();
        var at=then.lerp(mob.position(),hit.t());
        return hit.point().subtract(at).yRot((mob.yBodyRot-180)*FighterRig.RAD).scale(16/mob.getScale());
    }

    private void receive(BladeSweep.Touch hit,boolean parry){
        var stamp=RoadGuard.pack(mob.level().getGameTime(),hit.t(),localImpact(hit),parry);
        mob.getEntityData().set(key.deflect,stamp);
    }

    Vec3 effect(net.minecraft.world.entity.Entity target){
        return target==opponent?effect.take(target.getId()):null;
    }

    public long start(){return mob.getEntityData().get(key.clock)-1;}
    public long guardContact(){return mob.getEntityData().get(key.deflect);}
    public long recoil(){return RoadGuard.time(guardContact());}
    public RoadGuard reception(){
        long mark=guardContact();
        if(mark>=0)return null;
        var who=figure();
        if(reception==null || reception.signal!=mark || !reception.who.equals(who))reception=new RoadGuard(who,mark);
        return reception;
    }
    public boolean busy(){return start()>=0;}
    public float yaw(){return mob.getEntityData().get(key.yaw);}
    public int count(){return number;}
    public boolean struck(){return spent;}
    public Figure figure(){
        if(mob instanceof AuraFighter fighter)
            return new Figure(mob instanceof FallenKnight?Kind.CROWN:Kind.TEACHER,RoadForm.school(fighter.method().id()));
        return new Figure(Kind.HUNTER,RoadForm.school("hollow"));
    }

    public RoadForm current(){
        if(!busy())return null;
        int code=mob.getEntityData().get(key.action)&0xffff;
        var actor=figure();
        if(code!=lastCode || !actor.equals(lastFigure)){
            lastCode=code;
            lastFigure=actor;
            plan=new RoadForm(actor,CUTS[(code&15)%CUTS.length],code>>5&7,(code&16)!=0,code>>8&255);
        }
        return plan;
    }

    /** Action bits 0..15 identify the committed form, bits 16..30 the
     * contact and bit 31 an interrupted load. A new form clears all three. */
    public int reaction(){return busy()?mob.getEntityData().get(key.action)>>>16:0;}
    public RoadRecovery recovery(){
        int signal=reaction();
        if(signal==0)return null;
        var form=current();
        if(recovery==null || recovery.form!=form || recovery.signal!=signal)
            recovery=new RoadRecovery(form,signal);
        return recovery;
    }

    private void signal(int mark){
        var data=mob.getEntityData();
        data.set(key.action,(data.get(key.action)&0xffff)|(mark<<16));
    }

    /** Called only after actual damage from the answering blade. The
     * striker may still be loading a follow-up. A flinch is not a hit
     * with their weapon and cannot refund its cooldown. */
    private void interrupt(BladeSweep.Touch hit){
        if(!busy() || spent || reaction()!=0 || !mob.isAlive())return;
        int age=(int)(mob.level().getGameTime()-start());
        int mark=RoadRecovery.interrupt(current(),age,hit.t(),localImpact(hit));
        if(mark!=0)signal(mark);
    }

    private void start(LivingEntity target,Cut move,int wave){
        long now=mob.level().getGameTime();
        int level=mob instanceof AuraFighter f?Math.clamp(f.stage(),1,5):1;
        boolean near=mob.distanceTo(target)<(mob instanceof AuraFighter?1.38:1.95);
        int code=move.ordinal()|(near?16:0)|(level<<5)|(Math.clamp(wave,0,255)<<8);
        opponent=target;
        spent=false;
        reply=null;
        bracedBy=-1;
        var data=mob.getEntityData();
        data.set(key.action,code);
        data.set(key.yaw,towards(target));
        data.set(key.clock,now+1);
        anchor();
        mob.getNavigation().stop();
        mob.setXxa(0);
        mob.setZza(0);
    }

    private boolean eligible(LivingEntity target,boolean fromGuard){
        if(target==null || !target.isAlive() || target.isRemoved() || target.level()!=mob.level()
                || !mob.isAlive() || mob.isNoAi() || mob.isPassenger() || !mob.canAttack(target))return false;
        if(mob instanceof AuraFighter f){
            if(f.guarding()!=fromGuard || f.staggered() || f.state(AuraFighter.YIELD) || f.state(AuraFighter.DASH))return false;
            if(mob instanceof Duelist d && !DuelistDuels.fighting(d))return false;
        }
        return true;
    }

    boolean open(LivingEntity target){
        return open(target,false);
    }

    private boolean open(LivingEntity target,boolean fromGuard){
        long now=mob.level().getGameTime();
        if(busy() || now<ready || !eligible(target,fromGuard) || !mob.hasLineOfSight(target)
                || mob instanceof AuraFighter f && f.slashAt>0)return false;
        double d=mob.distanceTo(target);
        var who=figure();
        if(d>(who.kind()==Kind.HUNTER?2.71:who.kind()==Kind.CROWN?3.24:2.94))return false;
        boolean earned=reply!=null && reply.belongsTo(target.getId(),now,guardContact());
        if(fromGuard){
            if(!earned || !(mob instanceof FallenKnight knight))return false;
            knight.dropGuard();
        }
        Cut cut=who.decide(number++,d>2.36,earned,bracedBy==target.getId());
        start(target,cut,0);
        ready=now+Math.max(current().length,mob instanceof Duelist pupil?AuraWorldRules.duelistAttackTicks(pupil.stage()):21);
        if(mob.level() instanceof ServerLevel world)
            FenceSound.at(world,mob.position().add(0,1,0),FenceSound.Cut.GRIP,true,
                .39F,who.kind()==Kind.CROWN?.81F:1.18F);
        return true;
    }

    /** Only a direct blow from this opponent earns the next exchange.
     * A confirmed blade meeting additionally permits a short return from
     * guard. Projectiles and reflected crescents keep their usual effects. */
    void turn(long now,DamageSource source){
        if(parried(mob,source)==null)mob.getEntityData().set(key.deflect,now+1);
        var direct=source.getDirectEntity();
        reply=direct instanceof LivingEntity striker && direct!=mob && direct==source.getEntity()
                && !source.is(Aura.DAMAGE) && mob.getTarget()==striker?
            new RoadReply(striker.getId(),now,guardContact()):null;
    }

    void interruptReply(){reply=null;}

    /** A short opening, never a free hit. Use ordinary reach, readiness,
     * facing and LOS before relinquishing the guard. The reply still has
     * its own readable load, fixed heading, sweep and recovery. */
    boolean returnFromGuard(LivingEntity target,long now){
        return reply!=null && mob instanceof FallenKnight knight && target==mob.getTarget()
            && reply.initiative(target.getId(),now,guardContact(),knight.rank())
            && mob.onGround() && knight.facing(target.position()) && open(target,true);
    }

    void wave(LivingEntity target,int tell){
        start(target,Cut.WAVE,tell-(mob instanceof FallenKnight?4:3));
        ready=Math.max(ready,start()+current().length);
    }

    private float towards(LivingEntity other){
        return (float)Math.toDegrees(Math.atan2(mob.getX()-other.getX(),other.getZ()-mob.getZ()));
    }
    private void anchor(){
        float angle=yaw();
        mob.setYBodyRot(angle);
        mob.setYHeadRot(angle);
        mob.setYRot(angle);
    }
    public void cancel(){
        if(busy())mob.getEntityData().set(key.clock,0L);
        opponent=null;
    }
    public void reset(){
        cancel();
        ready=0;
        reply=null;
        bracedBy=-1;
        spent=false;
        mob.getEntityData().set(key.deflect,0L);
        number=0;
    }

    /** Stop at doors, walls and ledges. Movement never forces a block
     * through the client's hitbox, teleports, or cancels knockback. */
    private Vec3 advance(ServerLevel level,RoadForm form,int tick){
        var motion=form.sample(tick);
        var prior=form.sample(tick-1);
        float x=(motion.x(true)-prior.x(true))/16,z=(motion.z(true)-prior.z(true))/16;
        if(!mob.onGround() || x*x+z*z<1.e-7F)return Vec3.ZERO;
        Vec3 delta=new Vec3(x,0,z).yRot((180-yaw())*FighterRig.RAD);
        return room(level,delta)?delta:Vec3.ZERO;
    }

    private boolean room(ServerLevel level,Vec3 step){
        var box=mob.getBoundingBox().move(step);
        var at=BlockPos.containing(box.getCenter());
        return level.getChunkSource().getChunkNow(at.getX()>>4,at.getZ()>>4)!=null
            && level.noCollision(mob,mob.getBoundingBox().expandTowards(step))
            && level.getBlockCollisions(mob,box.move(0,-.47,0)).iterator().hasNext();
    }

    public boolean tick(ServerLevel world){
        if(reply!=null || bracedBy!=-1){
            var target=mob.getTarget();
            if(target==null || !target.isAlive() || target.level()!=mob.level()
                    || mob instanceof AuraFighter f && f.staggered()){
                reply=null;
                bracedBy=-1;
            }else{
                if(reply!=null && !reply.belongsTo(target.getId(),world.getGameTime(),guardContact()))reply=null;
                if(bracedBy!=target.getId())bracedBy=-1;
            }
        }
        if(!busy())return false;
        var form=current();
        int t=(int)(world.getGameTime()-start());
        boolean wave=form.cut==Cut.WAVE;
        if(t<0 || t>form.length || !eligible(opponent,false) || !wave && mob.getTarget()!=opponent){
            cancel();
            return false;
        }
        mob.getNavigation().stop();
        mob.setXxa(0);
        mob.setZza(0);
        if(wave && t<=form.contact-AuraWorldRules.SLASH_LOCK)
            mob.getEntityData().set(key.yaw,towards(opponent));
        anchor();
        if(wave)return true;
        int response=reaction();
        if(RoadRecovery.interrupted(response)){
            if(t>RoadRecovery.end(form,response)){
                cancel();
                return false;
            }
            return true;
        }
        if(t==form.launch)WeaponPath.observe(opponent);
        Vec3 from=mob.position();
        var stride=spent?Vec3.ZERO:advance(world,form,t);
        WeaponPath.Landing landing=null;
        if(stride.lengthSqr()>0 && form.dangerous(t) && mob.distanceToSqr(opponent)<36){
            var blade=form.stride(t,yaw(),stride);
            landing=new WeaponPath.Landing(mob,opponent,blade,stride);
            // An interrupted stride also needs a supported landing.
            if(landing.stopped() && !room(world,landing.step)){
                stride=Vec3.ZERO;
                landing=null;
            }else stride=landing.step;
        }
        if(stride.lengthSqr()>0){
            var rival=opponent;
            mob.move(MoverType.SELF,stride);
            // A block callback can change the target or stagger this
            // fighter. Discarded samples cannot arm a counter or hit.
            if(!busy() || current()!=form || response!=reaction() || opponent!=rival
                    || mob.getTarget()!=rival || !eligible(rival,false))return true;
        }
        if(landing!=null && !landing.arrived(mob,opponent))return true;
        if(t==form.launch || !spent && t==form.finish+1){
            var under=mob.getBlockStateOn();
            if(!under.isAir() && mob.onGround())world.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK,under),mob.getX(),mob.getY()+.08,mob.getZ(),5,.12,.04,.12,.036);
            if(t==form.launch)FenceSound.at(world,mob.position().add(0,1,0),FenceSound.lesson(form.cut),true,
                .51F,form.actor.kind()==Kind.CROWN?.79F:form.actor.kind()==Kind.HUNTER?.96F:1.16F);
        }
        if(!spent && form.dangerous(t) && mob.hasLineOfSight(opponent) && mob.distanceToSqr(opponent)<26){
            var edge=landing==null?form.stride(t,yaw(),mob.position().subtract(from)):landing.blade;
            var touch=landing==null?WeaponPath.meet(mob,edge,from,opponent):landing.admit(mob,opponent);
            // Only a complete miss can award a slip. The untravelled
            // remainder of a checked cut never crosses an old footprint.
            if(landing!=null && landing.stopped() && touch==null)return true;
            SlippingSteel.observe(mob,edge,from,opponent,form.finish-t,touch!=null);
            if(touch!=null){
                spent=true;
                var caught=opponent;
                boolean plate=caught instanceof IronGolem || caught.getArmorValue()>=8;
                float health=caught.getHealth()+caught.getAbsorptionAmount();
                boolean hit;
                Answer answer;
                effect.begin(caught.getId(),touch);
                try{
                    hit=mob.doHurtTarget(world,caught);
                    answer=effect.answer();
                }finally{effect.clear();}
                boolean braced=answer!=Answer.NONE;
                boolean hurt=hit && caught.getHealth()+caught.getAbsorptionAmount()<health;
                if(braced){
                    bracedBy=caught.getId();
                    mob.getEntityData().set(key.deflect,world.getGameTime()+1);
                }
                var result=braced?RoadRecovery.Stop.BLOCK:!hurt?RoadRecovery.Stop.CHECK:
                    plate?RoadRecovery.Stop.PLATE:RoadRecovery.Stop.CUT;
                if(busy())signal(RoadRecovery.encode(t,touch.t(),result));
                if(hurt && !braced && form.cut==Cut.RIPOSTE){
                    if(caught instanceof FallenKnight knight)knight.crossing().interrupt(touch);
                    else if(caught instanceof MageHunter hunter)hunter.crossing().interrupt(touch);
                }
                if(hurt || braced){
                    var point=touch.point();
                    boolean hard=result==RoadRecovery.Stop.PLATE || result==RoadRecovery.Stop.BLOCK;
                    var cue=switch(answer){
                        case SHIELD->FenceSound.Cut.SHIELD;
                        case PARRY->FenceSound.Cut.STOP;
                        case GUARD->FenceSound.Cut.GLANCE;
                        case NONE->hard?FenceSound.Cut.PLATES:FenceSound.Cut.CHECK;
                    };
                    FenceSound.at(world,point,cue,true,braced?.32F:hard?.6F:.36F,
                        form.actor.kind()==Kind.CROWN?.88F:1.06F);
                    if(hard)world.sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y,point.z,4,.025,.035,.025,.06);
                }
            }
        }
        return true;
    }
}
