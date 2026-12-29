package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.TournamentRound;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.feel.Feels;
import dev.wildercord.compat.McEntities;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.monster.MonsterMagic;
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import dev.wildercord.world.sites.oathhold.GuardDetail;
import dev.wildercord.world.sites.oathhold.KnightBeat;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

/**
 * The Oathbound Bastion — Knight #1 (Way of the Bulwark), an unbroken champion knight clad in obsidian-iron and gold plate,
 * fur mantle, navy quilted tabard, crowned greathelm, carrying a towering Sun-Anvil Greatshield and radiant Flanged Greatmace.
 *
 * <p>All timings, damage numbers, and shield geometry live in {@link OathboundBastionRules}.</p>
 */
public final class OathboundBastion extends PathfinderMob implements Enemy, OathForm.Knight {
	@Override public OathForm.House house() { return OathForm.House.BASTION; }
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Integer> TELL = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> BARRIER = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> EMPOWERED = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> PREVIEW_ELAPSED = SynchedEntityData.defineId(OathboundBastion.class, EntityDataSerializers.FLOAT);

	private static final int HEX_GOLD = 0xFFD048;

	private final MoveDeck deck = new MoveDeck(OathboundBastionRules.MEMORY);
	private final long[] lastUsed = new long[32];
	private final OathCourse course = new OathCourse();

	private float aim;
	private int moveTicksLeft;
	private int gapTicks = 10;
	private long recentDamageWindowEnd;
	private float recentDamage;

	{
		Arrays.fill(lastUsed, -9999L);
	}

	public OathboundBastion(EntityType<? extends OathboundBastion> type, Level level) {
		super(type, level);
		this.xpReward = OathboundBastionRules.XP_REWARD;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, OathboundBastionRules.MAX_HEALTH)
			.add(Attributes.ARMOR, OathboundBastionRules.ARMOR)
			.add(Attributes.ARMOR_TOUGHNESS, OathboundBastionRules.ARMOR_TOUGHNESS)
			.add(Attributes.KNOCKBACK_RESISTANCE, OathboundBastionRules.KNOCKBACK_RESISTANCE)
			.add(Attributes.MOVEMENT_SPEED, OathboundBastionRules.MOVEMENT_SPEED)
			.add(Attributes.FOLLOW_RANGE, OathboundBastionRules.FOLLOW_RANGE)
			.add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(MOVE, OathboundBastionRules.IDLE_MARCH);
		builder.define(BEGAN, 0L);
		builder.define(TELL, 0);
		builder.define(BARRIER, 0.15F);
		builder.define(EMPOWERED, false);
		builder.define(PREVIEW_ELAPSED, -1.0F);
	}

    @Override public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand){
        if(hand==net.minecraft.world.InteractionHand.MAIN_HAND &&
                player instanceof net.minecraft.server.level.ServerPlayer guest && KnightBeat.walkWith(this,guest))
            return net.minecraft.world.InteractionResult.SUCCESS;
        return super.mobInteract(player,hand);
    }

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new OrderDrill(this));
		goalSelector.addGoal(2, new GuardDetail(this));
		goalSelector.addGoal(4, new KnightBeat(this));
		goalSelector.addGoal(6, new OathCourse.Stroll(this, 0.72));
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));

		targetSelector.addGoal(1, new GuardDetail.SelfDefence(this));
		targetSelector.addGoal(2, new OathholdLaw.LawEnforcementTargetGoal(this));
		targetSelector.addGoal(3, new OathholdLaw.CityMonsterDefenseGoal(this));
	}

	public int move() {
		return entityData.get(MOVE);
	}

	public int tell() {
		return entityData.get(TELL);
	}

	public float barrier() {
		return entityData.get(BARRIER);
	}

	public boolean empowered() {
		return entityData.get(EMPOWERED);
	}

	public float elapsed(float partialTick) {
		float preview = entityData.get(PREVIEW_ELAPSED);
		if (preview >= 0.0F) {
			return preview;
		}
		return (float) (level().getGameTime() - entityData.get(BEGAN)) + partialTick;
	}

	private long since() {
		return Math.max(0L, level().getGameTime() - entityData.get(BEGAN));
	}

	/** Holds an exact animation keyframe pose for studio/gametest screenshots while {@code NoAI} is enabled. */
	public void poseForPreview(int move, int tellTicks, float fixedElapsed, float barrier) {
		entityData.set(MOVE, move);
		entityData.set(TELL, tellTicks);
		entityData.set(BEGAN, level().getGameTime() - (long) fixedElapsed);
		entityData.set(PREVIEW_ELAPSED, fixedElapsed);
		entityData.set(BARRIER, barrier);
		moveTicksLeft = Math.max(0, OathboundBastionRules.moveDuration(move, empowered()) - (int) fixedElapsed);
		aim = getYRot();
	}

	/** Starts a live combat move from AI or test harnesses. */
	public void startMove(ServerLevel level, int nextMove, @Nullable LivingEntity target) {
		boolean emp = empowered();
		int tell = OathboundBastionRules.tellTicks(nextMove, emp);
		int duration = nextMove == OathboundBastionRules.STAGGERED
			? OathboundBastionRules.STAGGER_AXE_TICKS
			: OathboundBastionRules.moveDuration(nextMove, emp);
		startMoveWithDuration(level, nextMove, tell, duration, target);
	}

	private void startMoveWithDuration(ServerLevel level, int nextMove, int tell, int duration, @Nullable LivingEntity target) {
		entityData.set(PREVIEW_ELAPSED, -1.0F);
		entityData.set(MOVE, nextMove);
		entityData.set(TELL, tell);
		entityData.set(BEGAN, level.getGameTime());
		moveTicksLeft = duration;
		course.reset();
		OathCourse.plant(this);

		if (target != null && nextMove != 0) {
			aim = yawTo(target.position());
			face(aim);
		} else {
			aim = getYRot();
		}

		if (nextMove != OathboundBastionRules.IDLE_MARCH && nextMove != OathboundBastionRules.STAGGERED) {
			lastUsed[nextMove] = level.getGameTime();
			deck.played(nextMove);
		}

		Vec3 chest = chestPos();
		switch (nextMove) {
			case OathboundBastionRules.PHALANX_BRACE -> {
				entityData.set(BARRIER, 1.0F);
				Feels.sound(level, chest, "aura_bell_warden_shell", 1.1F, 1.15F);
				sound(level, chest, SoundEvents.SHIELD_BLOCK.value(), 1.0F, 0.8F);
			}
			case OathboundBastionRules.SHIELD_RAM -> {
				entityData.set(BARRIER, 0.85F);
				Feels.sound(level, chest, "aura_bell_warden_charge", 1.25F, 1.05F);
			}
			case OathboundBastionRules.ANVIL_SLAM -> {
				entityData.set(BARRIER, 0.35F);
				Feels.sound(level, chest, "duelist_knight_windup", 1.2F, 0.78F);
			}
			case OathboundBastionRules.SHIELD_BASH -> {
				entityData.set(BARRIER, 0.75F);
				Feels.sound(level, chest, "duelist_knight_windup", 1.0F, 0.95F);
			}
			case OathboundBastionRules.MACE_CLEAVE -> {
				entityData.set(BARRIER, 0.25F);
				Feels.sound(level, chest, "duelist_knight_windup", 1.1F, 0.88F);
			}
			case OathboundBastionRules.STAGGERED -> {
				entityData.set(BARRIER, 0.0F);
				sound(level, chest, SoundEvents.SHIELD_BREAK.value(), 1.3F, 0.85F);
			}
			default -> {
				OathboundTechnique tech = OathboundBastionRules.technique(nextMove);
				if (tech != null) {
					entityData.set(BARRIER, tech.archetype() == OathboundTechnique.Archetype.GUARD_BRACE ? 0.85F : 0.30F);
					Feels.sound(level, chest, "duelist_knight_windup", 1.2F, 0.9F);
				} else {
					entityData.set(BARRIER, empowered() ? 0.35F : 0.18F);
				}
			}
		}
	}

	private void enterStagger(ServerLevel level, int ticks) {
		startMoveWithDuration(level, OathboundBastionRules.STAGGERED, 0, ticks, null);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		KnightBeat.wake(this,level);
		if(isSleeping())return;
		if (!isAlive()) {
			return;
		}
		if (entityData.get(PREVIEW_ELAPSED) >= 0.0F) {
			entityData.set(PREVIEW_ELAPSED, -1.0F);
		}

		boolean nowEmpowered = OathboundBastionRules.empowered(getHealth(), getMaxHealth());
		if (nowEmpowered != empowered()) {
			entityData.set(EMPOWERED, nowEmpowered);
			if (nowEmpowered) {
				Feels.sound(level, chestPos(), "aura_bell_warden_knell", 1.3F, 1.25F);
			}
		}

		if (level.getGameTime() > recentDamageWindowEnd) {
			recentDamage = 0.0F;
		}

		LivingEntity target = getTarget();
		if (target != null && !target.isAlive()) {
			setTarget(null);
			target = null;
		}

		switch (move()) {
			case OathboundBastionRules.PHALANX_BRACE -> tickPhalanx(level, target);
			case OathboundBastionRules.STAGGERED -> tickStaggered(level);
			case OathboundBastionRules.IDLE_MARCH -> tickIdleMarch(level, target);
			default -> {
				still();
				face(aim);
				boolean wall = course.advance(level, this, aim);
				if (wall && move() == OathboundBastionRules.SHIELD_RAM) {
					dust(level, position(), 21, 0.85);
					sound(level, position(), SoundEvents.MACE_SMASH_GROUND, 1.18F, 0.64F);
					enterStagger(level, OathboundBastionRules.STAGGER_WALL_TICKS);
				} else if (--moveTicksLeft <= 0) {
					finishMove(level, move(), target);
				}
			}
		}
	}

	private void tickIdleMarch(ServerLevel level, @Nullable LivingEntity target) {
		entityData.set(BARRIER, empowered() ? 0.35F : 0.18F);
		if (getDeltaMovement().horizontalDistanceSqr() > 0.0005 && tickCount % 16 == 0) {
			Feels.sound(level, position(), "duelist_knight_step", 0.9F, 0.72F + random.nextFloat() * 0.1F);
		}
		if (target == null) {
			return;
		}
		getLookControl().setLookAt(target, 30.0F, 30.0F);
		double dist = distanceTo(target);
		if (dist > 2.6 || !hasLineOfSight(target)) {
			if (!getNavigation().moveTo(target, 1.05)) {
				getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
			}
		} else {
			getNavigation().stop();
			turnToward(yawTo(target.position()), 12.0F);
		}

		if (gapTicks > 0) {
			gapTicks--;
			return;
		}

		int next = OathCourse.close(this, target, yawTo(target.position()), level.getGameTime(), lastUsed, deck.last());
		if (next == 0) next = pickNextMove(level, target, dist);
		if (next > 0) {
			startMove(level, next, target);
		}
	}

	private int pickNextMove(ServerLevel level, LivingEntity target, double dist) {
		long now = level.getGameTime();
		boolean emp = empowered();
		double[] weights = new double[OathboundBastionRules.COMBAT_MOVES.length];
		for (int i = 0; i < OathboundBastionRules.COMBAT_MOVES.length; i++) {
			int m = OathboundBastionRules.COMBAT_MOVES[i];
			long sinceLast = now - lastUsed[m];
			weights[i] = switch (m) {
				case OathboundBastionRules.PHALANX_BRACE ->
					(dist <= 9.0 && sinceLast >= 90 && (recentDamage >= 12.0F || dist >= 4.2)) ? 1.8 : 0.0;
				case OathboundBastionRules.SHIELD_RAM ->
					(dist >= 5.0 && dist <= 14.0 && sinceLast >= (emp ? 70 : 100) && hasLineOfSight(target)) ? 2.4 : 0.0;
				case OathboundBastionRules.ANVIL_SLAM ->
					(dist <= 5.5 && sinceLast >= (emp ? 75 : 105)) ? 2.2 : 0.0;
				case OathboundBastionRules.SHIELD_BASH ->
					(dist <= 3.7 && sinceLast >= (emp ? 45 : 65)) ? 2.5 : 0.0;
				case OathboundBastionRules.MACE_CLEAVE ->
					(dist <= 4.0 && sinceLast >= (emp ? 40 : 55)) ? 2.6 : 0.0;
				default -> {
					OathboundTechnique tech = OathboundBastionRules.technique(m);
					if (tech == null || (tech.empoweredOnly() && !emp) || !tech.inRange(dist)
							|| sinceLast < (emp ? 26 : 38)) {
						yield 0.0;
					}
					yield 1.5 + random.nextDouble() * 0.5;
				}
			};
		}
		return deck.pick(OathboundBastionRules.COMBAT_MOVES, weights, random.nextDouble());
	}

	private void tickPhalanx(ServerLevel level, @Nullable LivingEntity target) {
		still();
		if (target != null) {
			turnToward(yawTo(target.position()), 8.0F);
			aim = getYRot();
		}
		entityData.set(BARRIER, 1.0F);
		if (since() % 6 == 0) {
			Vec3 front = chestPos().add(ahead(getYRot()).scale(1.15));
			OathGround.sign(house()).field(level, front.add(0,-1.2,0),0,.94,
				dev.wildercord.combat.StrikeField.Height.FLOOR, HEX_GOLD,7,false);
			level.sendParticles(ParticleTypes.WAX_ON, front.x, front.y, front.z, 2, 0.35, 0.45, 0.35, 0.02);
		}
		if (--moveTicksLeft <= 0) {
			finishMove(level, OathboundBastionRules.PHALANX_BRACE, target);
		}
	}

	private void tickStaggered(ServerLevel level) {
		still();
		entityData.set(BARRIER, 0.0F);
		if (moveTicksLeft % 6 == 0) {
			Vec3 top = chestPos().add(0, 1.1, 0);
			level.sendParticles(ParticleTypes.CRIT, top.x, top.y, top.z, 3, 0.35, 0.15, 0.35, 0.05);
		}
		if (--moveTicksLeft <= 0) {
			startMove(level, OathboundBastionRules.IDLE_MARCH, getTarget());
			gapTicks = 8;
		}
	}

	private void finishMove(ServerLevel level, int completedMove, @Nullable LivingEntity target) {
		// Below 50% HP, Shield-Bash occasionally chains straight into Anvil Slam.
		if (empowered() && completedMove == OathboundBastionRules.SHIELD_BASH && target != null
			&& target.isAlive() && distanceTo(target) <= 5.5 && random.nextDouble() < 0.45) {
			startMove(level, OathboundBastionRules.ANVIL_SLAM, target);
			return;
		}
		startMove(level, OathboundBastionRules.IDLE_MARCH, target);
		gapTicks = (empowered() ? OathboundBastionRules.MOVE_GAP_EMPOWERED : OathboundBastionRules.MOVE_GAP_TICKS) + random.nextInt(5);
	}

	@Override
	public ProjectileDeflection deflection(Projectile projectile) {
		if (!(level() instanceof ServerLevel server)) {
			return super.deflection(projectile);
		}
		boolean frontal = OathboundBastionRules.frontal(yawTo(projectile.position()) - getYRot());
		if (!OathboundBastionRules.deflectsProjectile(move(), frontal)) {
			return super.deflection(projectile);
		}
		Entity shooter = projectile.getOwner();
		double speed = Math.min(2.6, Math.max(0.9, projectile.getDeltaMovement().length()) * 1.15);
		Feels.sound(server, chestPos(), "aura_bell_warden_ring", 1.2F, 1.15F);
		sound(server, chestPos(), SoundEvents.SHIELD_BLOCK.value(), 1.1F, 1.1F);
		server.sendParticles(ParticleTypes.WAX_ON, chestPos().x, chestPos().y, chestPos().z, 10, 0.4, 0.4, 0.4, 0.08);
		return McEntities.projectileDeflection((turned, by, rng) -> {
			Vec3 back;
			if (shooter != null && shooter.isAlive() && shooter.level() == turned.level()) {
				back = shooter.getBoundingBox().getCenter().subtract(turned.position());
			} else {
				back = ahead(getYRot());
			}
			if (back.lengthSqr() < 1.0E-4) {
				back = ahead(getYRot());
			}
			turned.setOwner(this);
			turned.setDeltaMovement(back.normalize().scale(speed));
			McEntities.syncVelocity(turned);
		});
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (TournamentRound.blocked(this, source)) return false;
		if (damage <= 0 || source.is(DamageTypes.GENERIC_KILL)) {
			return super.hurtServer(level, source, damage);
		}
		if (source.is(DamageTypes.IN_WALL)) {
			return false;
		}

		Vec3 srcPos = source.getSourcePosition();
		if (srcPos == null && source.getDirectEntity() != null) {
			srcPos = source.getDirectEntity().position();
		}
		boolean frontal = srcPos != null && OathboundBastionRules.frontal(yawTo(srcPos) - getYRot());
		int curMove = move();

		// Belt-and-suspenders projectile block during Phalanx Brace for direct hurt calls.
		if (source.getDirectEntity() instanceof Projectile && OathboundBastionRules.deflectsProjectile(curMove, frontal)) {
			Feels.sound(level, chestPos(), "aura_bell_warden_ring", 1.1F, 1.15F);
			return false;
		}

		// Heavy axes shatter Phalanx Brace and stagger the Bastion.
		if (!source.is(DamageTypeTags.IS_EXPLOSION)
			&& source.getDirectEntity() instanceof LivingEntity attacker
			&& attacker.getMainHandItem().is(ItemTags.AXES)
			&& OathboundBastionRules.axeBreaksGuard(curMove, frontal)) {
			if (attacker instanceof Player player) {
				MonsterMagic.tell(player, Component.translatable("message.wildercord.aura_world.guard_broken", getDisplayName()).withColor(0xFFD54A));
			}
			enterStagger(level, OathboundBastionRules.STAGGER_AXE_TICKS);
			boolean brokenHit = super.hurtServer(level, source, damage);
			if (brokenHit) {
				level.sendParticles(ParticleTypes.CRIT, chestPos().x, chestPos().y, chestPos().z, 14, 0.5, 0.5, 0.5, 0.25);
			}
			return brokenHit;
		}

		boolean inAnvilRecovery = curMove == OathboundBastionRules.ANVIL_SLAM && since() >= tell();
		float scaled = damage * (float) OathboundBastionRules.damageMultiplier(curMove, frontal, inAnvilRecovery);
		if (curMove == OathboundBastionRules.PHALANX_BRACE && frontal) {
			sound(level, chestPos(), SoundEvents.SHIELD_BLOCK.value(), 1.0F, 0.9F);
			level.sendParticles(ParticleTypes.WAX_ON, chestPos().x, chestPos().y, chestPos().z, 6, 0.3, 0.4, 0.3, 0.05);
		}
		boolean hurt = super.hurtServer(level, source, scaled);
		if (hurt) {
			long now = level.getGameTime();
			recentDamage = (now <= recentDamageWindowEnd ? recentDamage : 0.0F) + scaled;
			recentDamageWindowEnd = now + 40L;
		}
		return hurt;
	}

	private Vec3 chestPos() {
		return position().add(0.0, getBbHeight() * 0.56, 0.0);
	}

	private void still() {
		OathCourse.plant(this);
		Vec3 v = getDeltaMovement();
		setDeltaMovement(0.0, Math.min(0.0, v.y), 0.0);
	}

	private void dust(ServerLevel level, Vec3 at, int count, double spread) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, floorState(level, at)),
			at.x, at.y + 0.1, at.z, count, spread, 0.1, spread, 0.15);
	}

	private BlockState floorState(ServerLevel level, Vec3 at) {
		BlockState state = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
		return state.isAir() ? Blocks.STONE_BRICKS.defaultBlockState() : state;
	}

	private void sound(ServerLevel level, Vec3 at, SoundEvent event, float vol, float pitch) {
		level.playSound(null, at.x, at.y, at.z, event, SoundSource.HOSTILE, vol, pitch);
	}

	private Vec3 ahead(float yaw) {
		double rad = Math.toRadians(yaw);
		return new Vec3(-Math.sin(rad), 0.0, Math.cos(rad));
	}

	private float yawTo(Vec3 at) {
		if (at.subtract(position()).horizontalDistanceSqr() <= .012) return getYRot();
		return (float) Math.toDegrees(Math.atan2(-(at.x - getX()), at.z - getZ()));
	}

	private void face(float yaw) {
		setYRot(yaw);
		yBodyRot = yaw;
		yHeadRot = yaw;
	}

	private void turnToward(float targetYaw, float maxStep) {
		face(getYRot() + Mth.clamp(Mth.wrapDegrees(targetYaw - getYRot()), -maxStep, maxStep));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return WildercordSounds.kit("duelist_knight_ambient");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return WildercordSounds.kit("duelist_knight_hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return WildercordSounds.kit("duelist_knight_death");
	}

	@Override
	public float getVoicePitch() {
		return 0.78F + random.nextFloat() * 0.08F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putBoolean("bastion_empowered", empowered());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		boolean emp = in.getBooleanOr("bastion_empowered", false)
			|| OathboundBastionRules.empowered(getHealth(), getMaxHealth());
		entityData.set(EMPOWERED, emp);
		entityData.set(MOVE, OathboundBastionRules.IDLE_MARCH);
		entityData.set(TELL, 0);
		entityData.set(PREVIEW_ELAPSED, -1.0F);
		entityData.set(BARRIER, emp ? 0.35F : 0.18F);
	}
}
