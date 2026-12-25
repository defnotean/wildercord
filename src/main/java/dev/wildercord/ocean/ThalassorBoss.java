package dev.wildercord.ocean;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Abyssal Trench Citadel guardian. Telegraphs volumes in the water,
 * remembers a diver's depth and brings escorts into later phases.
 */
public class ThalassorBoss extends Monster {
	private static final EntityDataAccessor<Float> DIVE_PITCH = SynchedEntityData.defineId(ThalassorBoss.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> JAW_OPEN = SynchedEntityData.defineId(ThalassorBoss.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> ATTACK_MODE = SynchedEntityData.defineId(ThalassorBoss.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ATTACK_TICKS = SynchedEntityData.defineId(ThalassorBoss.class, EntityDataSerializers.INT);

	private final ServerBossEvent bossEvent = new ServerBossEvent(
		getUUID(),
		getType().getDescription(),
		BossEvent.BossBarColor.BLUE,
		BossEvent.BossBarOverlay.NOTCHED_10
	);

	private @Nullable BlockPos arenaCenter;
	private int actionCooldown = 40;
	private int completed,lastPhase,beat;
	private @Nullable AbyssalHunt hunt;
	private AbyssalHunt.@Nullable Track track;
	private @Nullable DepthField field;
	private int summonCooldown = 140;

	public ThalassorBoss(EntityType<? extends ThalassorBoss> type, Level level) {
		super(type, level);
		this.xpReward = 250;
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.85F, 1.0F, false);
		setPathfindingMalus(PathType.WATER, 0.0F);
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, OceanRules.THALASSOR_MAX_HP)
			.add(Attributes.ARMOR, OceanRules.THALASSOR_ARMOR)
			.add(Attributes.ATTACK_DAMAGE, OceanRules.THALASSOR_MELEE_DAMAGE)
			.add(Attributes.MOVEMENT_SPEED, 0.36)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DIVE_PITCH, 0.0f);
		builder.define(JAW_OPEN, 0.0f);
		builder.define(ATTACK_MODE, 0);
		builder.define(ATTACK_TICKS, 0);
	}

	public float divePitch() { return entityData.get(DIVE_PITCH); }

	public float getJawOpen() {
		return entityData.get(JAW_OPEN);
	}

	public int getAttackMode() {
		return entityData.get(ATTACK_MODE);
	}

	public int getAttackTicks() {
		return entityData.get(ATTACK_TICKS);
	}

	public void setArenaCenter(@Nullable BlockPos pos) {
		this.arenaCenter = pos;
	}

	public @Nullable BlockPos getArenaCenter() {
		return arenaCenter;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.85, 40));
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0f));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WaterBoundPathNavigation(this, level);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public void travel(Vec3 input) {
		if (isEffectiveAi() && isInWater()) {
			if (hunt!=null) {
				setDeltaMovement(Vec3.ZERO);
				holdBearing();
				return;
			}
			moveRelative(getSpeed(), input);
			move(MoverType.SELF, getDeltaMovement());
			setDeltaMovement(getDeltaMovement().scale(0.92));
		} else {
			super.travel(input);
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossEvent.removePlayer(player);
	}

	@Override
	public void onRemoval(Entity.RemovalReason reason) {
		super.onRemoval(reason);
		bossEvent.removeAllPlayers();
	}

	@Override
	protected void customServerAiStep(ServerLevel server) {
		super.customServerAiStep(server);
		bossEvent.setProgress(getHealth() / getMaxHealth());

		if (arenaCenter != null && position().distanceToSqr(Vec3.atCenterOf(arenaCenter)) > 40.0 * 40.0) {
			if (hunt != null) finishAction(25);
			var back = Vec3.atCenterOf(arenaCenter).add(0,4,0).subtract(position());
			getNavigation().stop();
			setDeltaMovement(back.normalize().scale(.48));
			return;
		}
		int phase = OceanRules.thalassorPhase(getHealth(), getMaxHealth());
		if (actionCooldown > 0) actionCooldown--;
		if (summonCooldown > 0) summonCooldown--;

		var target=getTarget();
		if (target==null || !eligible(target) || distanceToSqr(target)>42*42) {
			if (hunt!=null) finishAction(24);
			return;
		}

		if (hunt!=null) {
			advance(server,target,phase);
			return;
		}

		if (phase>=2 && summonCooldown<=0) summonEscort(server,phase);
		double range=distanceTo(target);
		if (phase!=lastPhase) {
			lastPhase=phase;
			completed=0;
		}
		if (actionCooldown<=0 && range<=21 && hasLineOfSight(target)) {
			startAction(server,target,AbyssalHunt.choose(phase,completed,range));
			return;
		}
		getLookControl().setLookAt(target,30,30);
		// Swim round an opponent during the opening between casts. Get
		// back in range before committing to the next line of sight.
		if (range>9 || !hasLineOfSight(target)) {
			if (tickCount%9==0 || getNavigation().isDone()) getNavigation().moveTo(target,1.15);
		} else if (isInWater()) {
			getNavigation().stop();
			var flat=target.position().subtract(position()).multiply(1,0,1).normalize();
			double side=(completed%2==0?1:-1)*(phase==3?.22:.14);
			var slide=new Vec3(-flat.z*side,Math.clamp((target.getY()-getY())*.06,-.11,.11),flat.x*side);
			setDeltaMovement(slide.add(flat.scale(range<4?-.15:.015)));
		}
	}

	private boolean eligible(LivingEntity living) {
		return living.level()==level() && living.isAlive() && !living.isSpectator()
			&& (!(living instanceof Player player) || !player.isCreative());
	}

	private void summonEscort(ServerLevel server,int phase) {
		summonCooldown = phase == 3 ? 220 : 300;
		int existing = server.getEntitiesOfClass(Monster.class, getBoundingBox().inflate(32.0),
			e -> e instanceof SirenVeilJelly || e instanceof CoralSpineMako).size();
		for (int i=0;i<Math.min(2,4-existing);i++) {
			Monster minion=(i==0?OceanEntities.SIREN_VEIL_JELLY:OceanEntities.CORAL_SPINE_MAKO)
				.create(server,EntitySpawnReason.MOB_SUMMONED);
			if (minion==null) continue;
			minion.setPos(getX()+(i==0?4:-4),getY()+1,getZ());
			if (server.getFluidState(minion.blockPosition()).is(net.minecraft.tags.FluidTags.WATER)
					&& server.noCollision(minion)) server.addFreshEntity(minion);
		}
	}

	private void startAction(ServerLevel server,LivingEntity target,AbyssalHunt action) {
		getNavigation().stop();
		setDeltaMovement(Vec3.ZERO);
		hunt=action;
		beat=0;
		track=AbyssalHunt.Track.aim(position().add(0,1.29,0),target.getBoundingBox().getCenter());
		entityData.set(ATTACK_MODE,action.id);
		entityData.set(ATTACK_TICKS,0);
		entityData.set(DIVE_PITCH,(float)Math.toDegrees(Math.asin(Math.clamp(track.forward().y,-1,1))));
		holdBearing();
		bossEvent.setName(getType().getDescription().copy().append("  ·  ")
			.append(net.minecraft.network.chat.Component.translatable("boss.wildercord.thalassor."+action.clip)));
		warn(server,target);
	}

	private void holdBearing() {
		var axis=track.forward();
		float yaw=(float)Math.toDegrees(Math.atan2(-axis.x,axis.z));
		setYRot(yaw);
		setYHeadRot(yaw);
		setYBodyRot(yaw);
	}

	private void warn(ServerLevel server,LivingEntity target) {
		field=hunt.field(track,target.getBoundingBox().getCenter(),beat);
		field.show(server,dev.wildercord.combat.Omen.water(hunt.clip),hunt.color,hunt.warning(beat)+1,false);
		playSound(switch(hunt) {
			case MAELSTROM,NET -> SoundEvents.ELDER_GUARDIAN_CURSE;
			case BREACH,WHIP -> SoundEvents.PLAYER_SPLASH;
			case LANTERN -> SoundEvents.AMETHYST_BLOCK_CHIME;
			case HYDRO_BEAM,BITE -> SoundEvents.GUARDIAN_ATTACK;
		},1.54F,.62F+beat*.17F);
	}

	private void advance(ServerLevel server,LivingEntity target,int phase) {
		int age=getAttackTicks()+1;
		entityData.set(ATTACK_TICKS,age);
		entityData.set(JAW_OPEN,hunt.weight(age));
		holdBearing();
		if (age<=hunt.impact(0) && isInWater()) {
			double now=(double)age/hunt.impact(0);
			double before=(double)(age-1)/hunt.impact(0);
			var by=path(now).subtract(path(before));
			// Normal collision wins over the authored rush.
			if (by.lengthSqr()>.00001 && server.getFluidState(BlockPos.containing(position().add(by)))
					.is(net.minecraft.tags.FluidTags.WATER)) move(MoverType.SELF,by);
		}
		if (beat<hunt.count() && age==hunt.impact(beat)) {
			release(server,target);
			if (++beat<hunt.count()) warn(server,target);
		}
		if (age>=hunt.duration()) {
			completed++;
			finishAction(switch(phase) { case 3 -> 10; case 2 -> 16; default -> 21; });
		}
	}

	private Vec3 path(double t) {
		double u=Math.clamp((t-.32)/.68,0,1);
		double drive=u*u*(3-2*u);
		return switch(hunt) {
			case BITE -> track.forward().scale(8.84*drive);
			case BREACH -> {
				Vec3 delta=track.mark().subtract(track.mouth());
				double dash=Math.min(1,10.6/Math.max(.001,delta.length()));
				yield delta.scale(drive*dash).add(0,-3.86*Math.sin(Math.PI*t)+1.2*drive,0);
			}
			case LANTERN -> new Vec3(0,1.6*Math.sin(Math.PI*t),0);
			case NET -> track.side().scale(Math.sin(Math.PI*t)*2.7);
			default -> Vec3.ZERO;
		};
	}

	private void release(ServerLevel server,LivingEntity target) {
		field.show(server,dev.wildercord.combat.Omen.water(hunt.clip),hunt.color,8,true);
		playSound(hunt==AbyssalHunt.BITE?SoundEvents.PLAYER_ATTACK_STRONG:SoundEvents.PLAYER_SPLASH,
			1.6F,.46F+beat*.13F);
		Vec3 at=hunt==AbyssalHunt.LANTERN?track.mark():track.mouth();
		server.sendParticles(ParticleTypes.BUBBLE_POP,at.x,at.y,at.z,24,1.7,.89,1.7,.14);
		// Include a non-player aggressor, without harming neutral wildlife
		// or our own escorts in the rest of the water column.
		for (LivingEntity living:server.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(39),
				e -> e!=this && (e==target || e instanceof Player) && eligible(e))) {
			if (!field.hits(living.getBoundingBox().getCenter()) || !hasLineOfSight(living)) continue;
			float dmg=hunt.damage(beat)*OceanRules.abyssalDamageMultiplier(OceanItems.wornSuitPieces(living));
			boolean accepted=hunt==AbyssalHunt.BITE?doHurtTarget(server,living)
				:living.hurtServer(server,server.damageSources().indirectMagic(this,this),dmg);
			if (!accepted || !living.isAlive()) continue;
			var current=switch(hunt) {
				case MAELSTROM -> track.mouth().subtract(living.getBoundingBox().getCenter()).normalize().scale(.72);
				case BREACH -> new Vec3(0,.67,0);
				case LANTERN -> new Vec3(0,-.38,0);
				case WHIP -> track.side().scale(beat==0?.77:-.77);
				case NET -> track.forward().scale(-.34);
				default -> track.forward().scale(.51);
			};
			living.push(current.x,current.y,current.z);
			dev.wildercord.compat.McEntities.syncVelocity(living);
		}
	}

	private void finishAction(int cooldown) {
		field=null;
		hunt=null;
		track=null;
		actionCooldown=cooldown;
		entityData.set(ATTACK_MODE,0);
		entityData.set(ATTACK_TICKS,0);
		entityData.set(JAW_OPEN,0F);
		entityData.set(DIVE_PITCH,0F);
		bossEvent.setName(getType().getDescription());
	}

	@Override
	public boolean doHurtTarget(ServerLevel server, Entity target) {
		float before = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
		boolean hit = super.doHurtTarget(server, target);
		if (hit && target instanceof LivingEntity living && before - living.getHealth() > 0.0F
				&& OceanItems.wornSuitPieces(living) >= 4) {
			float lost = before - living.getHealth();
			living.heal(lost * OceanRules.FULL_SUIT_ABYSSAL_DAMAGE_REDUCTION * 0.5f);
		}
		return hit;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ELDER_GUARDIAN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ELDER_GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ELDER_GUARDIAN_DEATH;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		Optional<BlockPos> savedArena = input.read("ArenaCenter", BlockPos.CODEC);
		arenaCenter = savedArena.orElse(null);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (arenaCenter != null) {
			output.store("ArenaCenter", BlockPos.CODEC, arenaCenter);
		}
	}
}
