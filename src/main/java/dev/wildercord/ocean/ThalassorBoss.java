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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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
 * Thalassor, Abyssal Sovereign: 14-segment serpentine trench leviathan guarding the Abyssal Trench Citadel.
 * Progresses through 3 distinct phases (Patrol, Maelstrom + Escort Summons, Sovereign Fury Swept Hydro-Beam)
 * and respawns via its arena's Sovereign Altar.
 */
public class ThalassorBoss extends Monster {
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
	private int activeAttackTicks;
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
		builder.define(JAW_OPEN, 0.0f);
		builder.define(ATTACK_MODE, 0);
		builder.define(ATTACK_TICKS, 0);
	}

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
		goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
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
			Vec3 back = Vec3.atCenterOf(arenaCenter).add(0.0, 4.0, 0.0).subtract(position()).normalize().scale(0.5);
			setDeltaMovement(back);
		}

		int phase = OceanRules.thalassorPhase(getHealth(), getMaxHealth());
		if (actionCooldown > 0) actionCooldown--;
		if (summonCooldown > 0) summonCooldown--;

		LivingEntity target = getTarget();
		if (activeAttackTicks > 0) {
			activeAttackTicks--;
			entityData.set(ATTACK_TICKS, entityData.get(ATTACK_TICKS) + 1);
			int mode = getAttackMode();
			if (mode == 1) {
				entityData.set(JAW_OPEN, 1.0f);
				if (target != null && target.isAlive() && activeAttackTicks % 8 == 0) {
					fireHydroBeam(server, target);
				}
			} else if (mode == 2 && activeAttackTicks % 6 == 0) {
				pulseMaelstromVortex(server);
			}
			if (activeAttackTicks == 0) {
				entityData.set(ATTACK_MODE, 0);
				entityData.set(ATTACK_TICKS, 0);
				entityData.set(JAW_OPEN, 0.0f);
			}
			return;
		}

		if (target == null || !target.isAlive()) return;

		if (phase >= 2 && summonCooldown <= 0) {
			summonCooldown = phase == 3 ? 220 : 300;
			int existing = server.getEntitiesOfClass(Monster.class, getBoundingBox().inflate(32.0),
				e -> e instanceof SirenVeilJelly || e instanceof CoralSpineMako).size();
			if (existing < 4) {
				for (int i = 0; i < 2; i++) {
					Monster minion = (i == 0 ? OceanEntities.SIREN_VEIL_JELLY : OceanEntities.CORAL_SPINE_MAKO)
						.create(server, EntitySpawnReason.MOB_SUMMONED);
					if (minion != null) {
						minion.setPos(getX() + (i == 0 ? 4.0 : -4.0), getY() + 1.0, getZ());
						server.addFreshEntity(minion);
					}
				}
			}
		}

		if (actionCooldown <= 0 && hasLineOfSight(target)) {
			if (phase >= 2 && random.nextInt(3) == 0) {
				entityData.set(ATTACK_MODE, 2);
				entityData.set(ATTACK_TICKS, 0);
				activeAttackTicks = 36;
				actionCooldown = phase == 3 ? 75 : 110;
				playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.5f, 0.6f);
			} else {
				entityData.set(ATTACK_MODE, 1);
				entityData.set(ATTACK_TICKS, 0);
				activeAttackTicks = phase == 3 ? 40 : 28;
				actionCooldown = phase == 3 ? 65 : 95;
				playSound(SoundEvents.GUARDIAN_ATTACK, 1.4f, 0.55f);
			}
		}
	}

	private void fireHydroBeam(ServerLevel server, LivingEntity target) {
		Vec3 from = getEyePosition();
		Vec3 to = target.getEyePosition();
		for (int i = 1; i <= 10; i++) {
			Vec3 pt = from.lerp(to, i / 10.0);
			server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pt.x, pt.y, pt.z, 2, 0.12, 0.12, 0.12, 0.01);
		}
		if (from.distanceToSqr(to) <= 24.0 * 24.0) {
			float dmg = OceanRules.THALASSOR_BEAM_DAMAGE * OceanRules.abyssalDamageMultiplier(OceanItems.wornSuitPieces(target));
			target.hurtServer(server, server.damageSources().indirectMagic(this, this), dmg);
		}
	}

	private void pulseMaelstromVortex(ServerLevel server) {
		for (Player p : server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(OceanRules.THALASSOR_VORTEX_RADIUS))) {
			if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
			double[] pull = OceanRules.computePullVector(p.getX(), p.getY(), p.getZ(), getX(), getY(), getZ(), 0.7);
			p.push(pull[0], 0.08, pull[2]);
			dev.wildercord.compat.McEntities.syncVelocity(p);
			float dmg = 6.0f * OceanRules.abyssalDamageMultiplier(OceanItems.wornSuitPieces(p));
			p.hurtServer(server, server.damageSources().indirectMagic(this, this), dmg);
		}
		server.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.0, getZ(), 20, 3.5, 1.0, 3.5, 0.12);
	}

	@Override
	public boolean doHurtTarget(ServerLevel server, Entity target) {
		float before = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
		boolean hit = super.doHurtTarget(server, target);
		if (hit && activeAttackTicks == 0) {
			entityData.set(ATTACK_MODE, 3);
			entityData.set(ATTACK_TICKS, 0);
			activeAttackTicks = 28;
		}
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
