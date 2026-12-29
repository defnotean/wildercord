package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.TournamentRound;
import dev.wildercord.cast.Fx;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.Sigils;
import dev.wildercord.cast.feel.Feels;
import dev.wildercord.compat.McEntities;
import dev.wildercord.content.WildercordSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import dev.wildercord.world.sites.oathhold.OathholdLaw;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * The Oathbound Banner-Marshal — Knight #4 (Way of the Sovereign Banner), an ivory-white and burnished-gold commander
 * wearing an emerald surcoat, golden laurel wreath, winged pauldrons, glowing chest Sun-Core, Sovereign War-Banner,
 * Sovereign Sunblade, and octagonal Solar Aegis Shield.
 *
 * <p>All timings, command aura radius, shield arc, and judgment pillar falloff live in {@link OathboundBannerMarshalRules}.</p>
 */
public final class OathboundBannerMarshal extends PathfinderMob implements Enemy, OathForm.Knight {
	@Override public OathForm.House house() { return OathForm.House.MARSHAL; }
	@Override public float answer(float partial) { return guardCountered() ? guardCounterElapsed(partial) : -1; }
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Integer> TELL = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> GUARD_COUNTERED = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Long> GUARD_COUNTER_BEGAN = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Boolean> EMPOWERED = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> PREVIEW_ELAPSED = SynchedEntityData.defineId(OathboundBannerMarshal.class, EntityDataSerializers.FLOAT);

	private static final int HEX_SOLAR = 0xFFE066;

	private final MoveDeck deck = new MoveDeck(OathboundBannerMarshalRules.MEMORY);
	private final long[] lastUsed = new long[32];
	private final OathCourse course = new OathCourse();

	private float aim;
	private int moveTicksLeft;
	private int gapTicks = 10;
	private boolean decreeFired;

	{
		Arrays.fill(lastUsed, -9999L);
	}

	public OathboundBannerMarshal(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
		xpReward = OathboundBannerMarshalRules.XP_REWARD;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, OathboundBannerMarshalRules.MAX_HEALTH)
			.add(Attributes.ARMOR, OathboundBannerMarshalRules.ARMOR)
			.add(Attributes.ARMOR_TOUGHNESS, OathboundBannerMarshalRules.ARMOR_TOUGHNESS)
			.add(Attributes.KNOCKBACK_RESISTANCE, OathboundBannerMarshalRules.KNOCKBACK_RESISTANCE)
			.add(Attributes.MOVEMENT_SPEED, OathboundBannerMarshalRules.MOVEMENT_SPEED)
			.add(Attributes.ATTACK_DAMAGE, OathboundBannerMarshalRules.CLEAVE_DAMAGE)
			.add(Attributes.FOLLOW_RANGE, OathboundBannerMarshalRules.FOLLOW_RANGE);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(MOVE, OathboundBannerMarshalRules.SOVEREIGN_MARCH);
		builder.define(BEGAN, 0L);
		builder.define(TELL, 0);
		builder.define(GUARD_COUNTERED, false);
		builder.define(GUARD_COUNTER_BEGAN, 0L);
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
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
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

	public boolean guardCountered() {
		return entityData.get(GUARD_COUNTERED);
	}

	public float guardCounterElapsed(float partialTick) {
		if (!guardCountered()) {
			return 0.0F;
		}
		return Math.max(0.0F, (float) (level().getGameTime() - entityData.get(GUARD_COUNTER_BEGAN)) + partialTick);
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
	public void poseForPreview(int move, int tellTicks, float fixedElapsed, boolean guardCounter) {
		entityData.set(MOVE, move);
		entityData.set(TELL, tellTicks);
		entityData.set(BEGAN, level().getGameTime() - (long) fixedElapsed);
		entityData.set(PREVIEW_ELAPSED, fixedElapsed);
		entityData.set(GUARD_COUNTERED, guardCounter);
		entityData.set(GUARD_COUNTER_BEGAN, level().getGameTime());
		moveTicksLeft = Math.max(0, OathboundBannerMarshalRules.moveDuration(move, empowered()) - (int) fixedElapsed);
		aim = getYRot();
	}

	/** Starts a live combat move from AI or test harnesses. */
	public void startMove(ServerLevel level, int nextMove, @Nullable LivingEntity target) {
		boolean emp = empowered();
		int tell = OathboundBannerMarshalRules.tellTicks(nextMove, emp);
		int duration = nextMove == OathboundBannerMarshalRules.STAGGERED
			? OathboundBannerMarshalRules.STAGGER_AXE_TICKS
			: OathboundBannerMarshalRules.moveDuration(nextMove, emp);
		startMoveWithDuration(level, nextMove, tell, duration, target);
	}

	private void startMoveWithDuration(ServerLevel level, int nextMove, int tell, int duration, @Nullable LivingEntity target) {
		entityData.set(PREVIEW_ELAPSED, -1.0F);
		entityData.set(MOVE, nextMove);
		entityData.set(TELL, tell);
		entityData.set(BEGAN, level.getGameTime());
		entityData.set(GUARD_COUNTERED, false);
		entityData.set(GUARD_COUNTER_BEGAN, 0L);
		moveTicksLeft = duration;
		decreeFired = false;
		course.reset();
		OathCourse.plant(this);

		if (target != null && nextMove != 0) {
			aim = yawTo(target.position());
			face(aim);
		} else {
			aim = getYRot();
		}

		if (nextMove != OathboundBannerMarshalRules.SOVEREIGN_MARCH && nextMove != OathboundBannerMarshalRules.STAGGERED) {
			lastUsed[nextMove] = level.getGameTime();
			deck.played(nextMove);
		}

		Vec3 chest = chestPos();
		switch (nextMove) {
			case OathboundBannerMarshalRules.DECREE_OF_THE_STANDARD -> {
				Feels.sound(level, chest, "aura_bell_warden_shell", 1.25F, 1.15F);
			}
			case OathboundBannerMarshalRules.SOLAR_AEGIS_GUARD -> {
				Feels.sound(level, chest, "aura_guard", 1.15F, 0.95F);
				sound(level, chest, SoundEvents.SHIELD_BLOCK.value(), 1.0F, 0.85F);
			}
			case OathboundBannerMarshalRules.RADIANT_SUNBLADE_CLEAVE ->
				Feels.sound(level, chest, "duelist_knight_windup", 1.1F, 1.05F);
			case OathboundBannerMarshalRules.SOVEREIGN_JUDGMENT -> {
				Feels.sound(level, chest, "duelist_knight_windup", 1.3F, 0.88F);
			}
			case OathboundBannerMarshalRules.STAGGERED ->
				sound(level, chest, SoundEvents.SHIELD_BREAK.value(), 1.3F, 0.85F);
			default -> {
				OathboundTechnique tech = OathboundBannerMarshalRules.technique(nextMove);
				if (tech != null) {
					Feels.sound(level, chest, "aura_bell_warden_shell", 1.1F, 1.1F);
				}
			}
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		KnightBeat.wake(this,level);
		if(isSleeping())return;

		if (!empowered() && OathboundBannerMarshalRules.empowered(getHealth(), getMaxHealth())) {
			entityData.set(EMPOWERED, true);
			Feels.sound(level, chestPos(), "duelist_clash", 1.3F, 0.95F);
			Sigils.flash(level, chestPos(), 0xFFFFE066, 2.2F);
		}

		LivingEntity target = getTarget();
		if (target != null && !target.isAlive()) {
			setTarget(null);
			target = null;
		}

		int move = move();
		if (move != OathboundBannerMarshalRules.SOVEREIGN_MARCH) {
			tickActiveMove(level, move, target);
			return;
		}

		if (gapTicks > 0) {
			gapTicks--;
		}
		if (target == null) {
			return;
		}

		double dist = distanceTo(target);
		if (dist > 3.2 || !hasLineOfSight(target)) {
			getNavigation().moveTo(target, 1.04);
			if (tickCount % 12 == 0 && onGround()) {
				Feels.sound(level, position(), "duelist_knight_step", 0.80F, 0.86F + random.nextFloat() * 0.1F);
			}
		} else {
			getNavigation().stop();
		}
		turnToward(yawTo(target.position()), 12.0F);

		if (gapTicks <= 0 && dist <= 9.0) {
			int next = OathCourse.close(this, target, yawTo(target.position()), level.getGameTime(), lastUsed, deck.last());
			if (next == 0) next = chooseMove(level, dist);
			if (next > 0) {
				startMove(level, next, target);
			}
		}
	}

	private int chooseMove(ServerLevel level, double dist) {
		long now = level.getGameTime();
		boolean emp = empowered();
		int[] moves = OathboundBannerMarshalRules.COMBAT_MOVES;
		double[] weights = new double[moves.length];
		boolean woundedOrAllies = getHealth() < getMaxHealth() * 0.85F || !nearbyAlliedKnights(level).isEmpty();

		for (int i = 0; i < moves.length; i++) {
			int m = moves[i];
			if (now - lastUsed[m] < OathboundBannerMarshalRules.moveCooldown(m, emp)) {
				continue;
			}
			weights[i] = switch (m) {
				case OathboundBannerMarshalRules.DECREE_OF_THE_STANDARD -> woundedOrAllies ? 1.4 : 0.45;
				case OathboundBannerMarshalRules.SOLAR_AEGIS_GUARD -> dist <= 4.5 ? 1.55 : 0.4;
				case OathboundBannerMarshalRules.RADIANT_SUNBLADE_CLEAVE -> dist <= 4.3 ? 2.1 : 0.0;
				case OathboundBannerMarshalRules.SOVEREIGN_JUDGMENT -> dist <= 5.8 ? (emp ? 1.85 : 1.35) : 0.0;
				default -> {
					OathboundTechnique tech = OathboundBannerMarshalRules.technique(m);
					if (tech == null || (tech.empoweredOnly() && !emp) || !tech.inRange(dist)) {
						yield 0.0;
					}
					yield 1.4 + random.nextDouble() * 0.5;
				}
			};
		}
		return deck.pick(moves, weights, random.nextDouble());
	}

	private List<LivingEntity> nearbyAlliedKnights(ServerLevel level) {
		AABB box = new AABB(position(), position()).inflate(OathboundBannerMarshalRules.DECREE_RADIUS);
		return level.getEntitiesOfClass(LivingEntity.class, box, e ->
			e.isAlive()
				&& (e == this || (!entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG)
					&& !e.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG)))
				&& (e == this
					|| e instanceof FallenKnight
					|| e instanceof OathboundBastion
					|| e instanceof OathboundBladeChampion
					|| e instanceof OathboundHalberdier
					|| e instanceof OathboundBannerMarshal)
				&& OathboundBannerMarshalRules.inDecreeAura(e.getX() - getX(), e.getZ() - getZ()));
	}

	private void tickActiveMove(ServerLevel level, int move, @Nullable LivingEntity target) {
		still();
		if (form().counter() && !entityData.get(GUARD_COUNTERED) && target != null && since() <= tell() + 12) {
			aim = Mth.rotLerp(0.25F, aim, yawTo(target.position()));
		}
		face(aim);
		if (move == OathboundBannerMarshalRules.DECREE_OF_THE_STANDARD) {
			if (!decreeFired && since() >= tell()) {
				decreeFired = true;
				OathGround.sign(house()).field(level, position(), 0, 3.25,
						dev.wildercord.combat.StrikeField.Height.FLOOR, house().tint, 14, true);
				rally(level, move);
			}
		} else if (move != OathboundBannerMarshalRules.STAGGERED) {
			course.advance(level, this, aim);
		}
		if (--moveTicksLeft <= 0) {
			entityData.set(MOVE, OathboundBannerMarshalRules.SOVEREIGN_MARCH);
			entityData.set(TELL, 0);
			entityData.set(GUARD_COUNTERED, false);
			gapTicks = empowered() ? OathboundBannerMarshalRules.MOVE_GAP_EMPOWERED : OathboundBannerMarshalRules.MOVE_GAP_TICKS;
		}
	}

	void rally(ServerLevel level, int move) {
		boolean decree = move == OathboundBannerMarshalRules.DECREE_OF_THE_STANDARD;
		if (!decree && move != OathboundBannerMarshalRules.RALLYING_CRY
				&& move != OathboundBannerMarshalRules.BANNER_PLANT
				&& move != OathboundBannerMarshalRules.SOLAR_FLARE) return;
		int ticks = decree ? OathboundBannerMarshalRules.DECREE_BUFF_TICKS : 100;
		for (LivingEntity ally : nearbyAlliedKnights(level)) {
			ally.heal(decree ? OathboundBannerMarshalRules.DECREE_HEAL : 6.0F);
			ally.addEffect(new MobEffectInstance(MobEffects.STRENGTH, ticks, 0, false, true), this);
			ally.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, ticks, 0, false, true), this);
			Sigils.flash(level, ally.position().add(0, ally.getBbHeight() * 0.6, 0), 0xFFFFE066, 1.4F);
		}
	}

	@Override
	public ProjectileDeflection deflection(Projectile projectile) {
		Entity owner = projectile.getOwner();
		double dx = owner != null ? owner.getX() - getX() : projectile.getX() - getX();
		double dz = owner != null ? owner.getZ() - getZ() : projectile.getZ() - getZ();
		if (OathboundBannerMarshalRules.guardActive(move(), since(), tell(), guardCountered())
				&& OathboundBannerMarshalRules.blocksFrontal(getYRot(), dx, dz)) {
			return McEntities.projectileDeflection((turned, by, rng) -> {
				Vec3 back = owner != null
					? owner.position().add(0.0, owner.getBbHeight() * 0.5, 0.0).subtract(turned.position())
					: ahead(getYRot()).add(0.0, 0.08, 0.0);
				if (back.lengthSqr() > 1.0e-5) {
					Vec3 vel = back.normalize().scale(Math.max(1.3, turned.getDeltaMovement().length()));
					turned.setDeltaMovement(vel);
					McEntities.syncVelocity(turned);
				}
				if (level() instanceof ServerLevel sl) {
					Fx.sound(sl, chestPos(), WildercordSounds.SHIELD_PARRY, 1.2F, 1.05F);
					Sigils.flash(sl, turned.position(), 0xFFFFE066, 1.3F);
				}
			});
		}
		return super.deflection(projectile);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (TournamentRound.blocked(this, source)) return false;
		if (amount <= 0.0F) {
			return false;
		}
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(level, source, amount);
		}

		boolean unblockable = source.is(DamageTypeTags.BYPASSES_SHIELD) || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC);
		Entity src = source.getEntity();
		double dx = src != null ? src.getX() - getX() : -Math.sin(Math.toRadians(getYRot()));
		double dz = src != null ? src.getZ() - getZ() : Math.cos(Math.toRadians(getYRot()));
		long el = since();
		int m = move();
		int t = tell();
		boolean countered = guardCountered();

		if (src instanceof LivingEntity attacker && attacker.getMainHandItem().is(ItemTags.AXES)
				&& OathboundBannerMarshalRules.axeBreaksGuard(m, el, t, countered, true, getYRot(), dx, dz)) {
			Sigils.flash(level, chestPos(), 0xFFFFD048, 1.8F);
			startMove(level, OathboundBannerMarshalRules.STAGGERED, null);
			return super.hurtServer(level, source, amount * 1.15F);
		}

		boolean guarded = !unblockable && OathboundBannerMarshalRules.guardActive(m, el, t, countered)
			&& OathboundBannerMarshalRules.blocksFrontal(getYRot(), dx, dz);
		double mult = OathboundBannerMarshalRules.damageMultiplier(m, el, t, countered, unblockable, getYRot(), dx, dz);
		float scaled = (float) Math.max(guarded ? 1.0 : 0.0, amount * mult);
		boolean applied = super.hurtServer(level, source, scaled);

		if (applied && guarded) {
			Fx.sound(level, chestPos(), WildercordSounds.SHIELD_PARRY, 1.2F, 1.0F);
			Sigils.flash(level, chestPos().add(ahead(getYRot()).scale(0.85)), 0xFFFFE066, 1.6F);
			entityData.set(GUARD_COUNTERED, true);
			entityData.set(GUARD_COUNTER_BEGAN, level.getGameTime());
			course.reset();
			moveTicksLeft = form().duration(OathForm.ANSWER_TELL);
			if (src instanceof LivingEntity attacker) {
				aim = yawTo(attacker.position());
				face(aim);
			}
		}
		return applied;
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
		return 0.84F + random.nextFloat() * 0.08F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putBoolean("marshal_empowered", empowered());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		boolean emp = in.getBooleanOr("marshal_empowered", false)
			|| OathboundBannerMarshalRules.empowered(getHealth(), getMaxHealth());
		entityData.set(EMPOWERED, emp);
		entityData.set(MOVE, OathboundBannerMarshalRules.SOVEREIGN_MARCH);
		entityData.set(TELL, 0);
		entityData.set(GUARD_COUNTERED, false);
		entityData.set(PREVIEW_ELAPSED, -1.0F);
	}
}
