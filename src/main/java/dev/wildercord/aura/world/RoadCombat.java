package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.SlippingSteel;
import dev.wildercord.aura.world.RoadForm.Cut;
import dev.wildercord.aura.world.RoadForm.Figure;
import dev.wildercord.aura.world.RoadForm.Kind;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
    private int lastCode=-1;
    private Figure lastFigure;
    private LivingEntity opponent;
    private boolean spent,shield;
    private long replyUntil,ready;
    private int number;

    public RoadCombat(PathfinderMob owner,Channel key){this.mob=owner;this.key=key;}

    public long start(){return mob.getEntityData().get(key.clock)-1;}
    public long recoil(){return mob.getEntityData().get(key.deflect)-1;}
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
        int code=mob.getEntityData().get(key.action);
        var actor=figure();
        if(code!=lastCode || !actor.equals(lastFigure)){
            lastCode=code;
            lastFigure=actor;
            plan=new RoadForm(actor,CUTS[(code&15)%CUTS.length],code>>5&7,(code&16)!=0,code>>8&255);
        }
        return plan;
    }

    private void start(LivingEntity target,Cut move,int wave){
        long now=mob.level().getGameTime();
        int level=mob instanceof AuraFighter f?Math.clamp(f.stage(),1,5):1;
        boolean near=mob.distanceTo(target)<(mob instanceof AuraFighter?1.38:1.95);
        int code=move.ordinal()|(near?16:0)|(level<<5)|(Math.clamp(wave,0,255)<<8);
        opponent=target;
        spent=false;
        var data=mob.getEntityData();
        data.set(key.action,code);
        data.set(key.yaw,towards(target));
        data.set(key.clock,now+1);
        anchor();
        mob.getNavigation().stop();
        mob.setXxa(0);
        mob.setZza(0);
    }

    private boolean eligible(LivingEntity target){
        if(target==null || !target.isAlive() || target.isRemoved() || target.level()!=mob.level()
                || !mob.isAlive() || mob.isNoAi() || mob.isPassenger() || !mob.canAttack(target))return false;
        if(mob instanceof AuraFighter f){
            if(f.guarding() || f.staggered() || f.state(AuraFighter.YIELD) || f.state(AuraFighter.DASH))return false;
            if(mob instanceof Duelist d && !DuelistDuels.fighting(d))return false;
        }
        return true;
    }

    boolean open(LivingEntity target){
        long now=mob.level().getGameTime();
        if(busy() || now<ready || !eligible(target) || !mob.hasLineOfSight(target)
                || mob instanceof AuraFighter f && f.slashAt>0)return false;
        double d=mob.distanceTo(target);
        var who=figure();
        if(d>(who.kind()==Kind.HUNTER?2.71:who.kind()==Kind.CROWN?3.24:2.94))return false;
        Cut cut=who.decide(number++,d>2.36,replyUntil>now,shield);
        replyUntil=0;
        shield=false;
        start(target,cut,0);
        ready=now+Math.max(current().length,mob instanceof Duelist pupil?AuraWorldRules.duelistAttackTicks(pupil.stage()):21);
        mob.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(),.56F,who.kind()==Kind.CROWN?.81F:1.22F);
        return true;
    }

    /** A parry leaves the upper hand for the next exchange. */
    void turn(long now){
        mob.getEntityData().set(key.deflect,now+1);
        replyUntil=now+48;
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
        ready=replyUntil=0;
        shield=spent=false;
        number=0;
    }

    /** Stop at doors, walls and ledges. Movement never forces a block
     * through the client's hitbox, teleports, or cancels knockback. */
    private void step(ServerLevel level,RoadForm form,int tick){
        var motion=form.sample(tick);
        var prior=form.sample(tick-1);
        float x=(motion.x(true)-prior.x(true))/16,z=(motion.z(true)-prior.z(true))/16;
        if(!mob.onGround() || x*x+z*z<1.e-7F)return;
        Vec3 delta=new Vec3(x,0,z).yRot((180-yaw())*FighterRig.RAD);
        var box=mob.getBoundingBox().move(delta);
        if(!level.hasChunkAt(BlockPos.containing(box.getCenter())) || !level.noCollision(mob,box)
                || level.noCollision(mob,box.move(0,-.47,0)))return;
        mob.move(MoverType.SELF,delta);
    }

    public boolean tick(ServerLevel world){
        if(!busy())return false;
        var form=current();
        int t=(int)(world.getGameTime()-start());
        boolean wave=form.cut==Cut.WAVE;
        if(t<0 || t>form.length || !eligible(opponent) || !wave && mob.getTarget()!=opponent){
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
        if(t==form.launch)WeaponPath.observe(opponent);
        Vec3 from=mob.position();
        step(world,form,t);
        if(t==form.launch || t==form.finish+1){
            var under=mob.getBlockStateOn();
            if(!under.isAir() && mob.onGround())world.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK,under),mob.getX(),mob.getY()+.08,mob.getZ(),5,.12,.04,.12,.036);
            if(t==form.launch)world.playSound(null,mob.getX(),mob.getY()+1,mob.getZ(),SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.HOSTILE,.68F,form.actor.kind()==Kind.CROWN?.66F:form.actor.kind()==Kind.HUNTER?.79F:1.27F);
        }
        if(!spent && form.dangerous(t) && mob.hasLineOfSight(opponent) && mob.distanceToSqr(opponent)<26){
            Vec3 d=mob.position().subtract(from);
            if(SlippingSteel.contact(mob,form.sweep(t,yaw(),d.x,d.z),mob.position(),opponent,form.finish-t)){
                spent=true;
                var caught=opponent;
                boolean braced=caught.isBlocking() || caught instanceof AuraFighter f && f.guarding();
                boolean hit=mob.doHurtTarget(world,caught);
                if(braced){
                    shield=true;
                    mob.getEntityData().set(key.deflect,world.getGameTime()+1);
                }else if(hit)world.sendParticles(ParticleTypes.CRIT,caught.getX(),caught.getY()+.98,caught.getZ(),4,.12,.14,.12,.13);
            }
        }
        return true;
    }
}
