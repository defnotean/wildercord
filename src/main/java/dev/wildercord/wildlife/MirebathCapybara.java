package dev.wildercord.wildlife;

import dev.wildercord.cast.Fx;
import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.pathfinder.Path;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/**
 * A mirebath capybara: a big, round, unhurried rodent of the swamps and jungles, russet-brown, with a blunt square head, tiny
 * ears and no tail to speak of. Every so often it ambles off to the water and settles in for a long soak, sunk to its chin
 * with its eyes shut. Anyone who soaks in the water beside it soaks up its calm and slowly heals.
 * <p>Hand it an apple while it bathes and it balances it on its head; while it wears it, the bath also washes away poison,
 * hunger and nausea. Getting out, it eats the apple.
 * <p>Melon slices and sugar cane tempt it and breed it. Its young climb up onto any grown one's back and ride there a while.
 */
public class MirebathCapybara extends Animal {
	private static final EntityDataAccessor<Boolean> BATHING = SynchedEntityData.defineId(MirebathCapybara.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> APPLE = SynchedEntityData.defineId(MirebathCapybara.class, EntityDataSerializers.BOOLEAN);

	/** When its bath began and ended and how long this one lasts, how long it's sat still in the water, and when it climbed up to ride. */
	private long bathAt = -1;
	private long bathEndedAt = -1;
	private int bathLength = CapybaraRules.BATH_MIN;
	private int still;
	private long rideAt = -1;
	private static final EntityDataAccessor<Long> NOTICE = SynchedEntityData.defineId(MirebathCapybara.class, EntityDataSerializers.LONG);
	private long nextRide;
	private boolean carried, lingered, takingApple;
	private Optional<GlobalPos> pool = Optional.empty();
	private MirebathDays.@Nullable Company company;

	/** Client: how far settled into its bath and how far its apple's up, eased, this tick's and last. */
	public float bathe, batheO, apple, appleO;

	public MirebathCapybara(EntityType<? extends MirebathCapybara> type, Level level) {
		super(type, level);
		setPathfindingMalus(PathType.WATER, 0);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.2);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(BATHING, false);
		builder.define(APPLE, false);
		builder.define(NOTICE, 0L);
	}

	public boolean bathing() {
		return entityData.get(BATHING);
	}

	public boolean wearsApple() {
		return entityData.get(APPLE);
	}

	MirebathDays days() {
		return new MirebathDays(bathing() ? bathAt : -1, bathLength, bathEndedAt, wearsApple(), lingered,
			getVehicle() instanceof MirebathCapybara ? rideAt : -1, carried, pool).at(level().getGameTime());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		var day = days();
		if (day != MirebathDays.NONE) out.store("Mirebath", MirebathDays.CODEC, day);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		var day = in.read("Mirebath", MirebathDays.CODEC).orElse(MirebathDays.NONE).at(level().getGameTime());
		bathAt = day.began();
		bathLength = day.duration();
		bathEndedAt = day.last();
		lingered = day.lingered();
		rideAt = day.ride();
		carried = day.carried();
		pool = day.pool();
		still = 0;
		nextRide = 0;
		company = null;
		takingApple = false;
		entityData.set(NOTICE, 0L);
		entityData.set(BATHING, bathAt >= 0);
		entityData.set(APPLE, day.apple());
	}

	public float notice(float partial) {
		return isAlive() ? MirebathDays.wave(entityData.get(NOTICE), level().getGameTime(), partial) : 0;
	}

	private void notice(LivingEntity friend) {
		long now = level().getGameTime();
		long prior = entityData.get(NOTICE);
		if (prior > 0 && now - (prior - 1) < 100) return;
		getLookControl().setLookAt(friend, 23, 16);
		entityData.set(NOTICE, now + 1);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new Soak());
		goalSelector.addGoal(2, new PanicGoal(this, 1.4));
		goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		goalSelector.addGoal(4, new TemptGoal(this, 1.1, this::isFood, false));
		goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
		goalSelector.addGoal(6, new GoBathe());
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.MELON_SLICE) || stack.is(Items.SUGAR_CANE);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			batheO = bathe;
			appleO = apple;
			bathe = WildlifeRules.approach(bathe, bathing() ? 1 : 0, 0.06F);
			apple = WildlifeRules.approach(apple, wearsApple() ? 1 : 0, 0.25F);
		}
	}

	/** FloatGoal can lift the feet a fraction above open water.
	 * Do not treat that instant as leaving and eating the apple. */
	private boolean inPool(ServerLevel level) {
		if (isPassenger()) return false;
		if (isInWater()) return true;
		if (!bathing() && still == 0) return false;
		var feet = blockPosition();
		if (!level.getBlockState(feet).is(Blocks.WATER)) feet = feet.below();
		if (!level.getBlockState(feet).is(Blocks.WATER)) return false;
		double top = feet.getY() + level.getFluidState(feet).getHeight(level, feet);
		return MirebathDays.surface(getY(), top, getDeltaMovement().y);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		long now = level.getGameTime();
		if (isBaby() || isPassenger()) {
			ride(level, now);
		}
		boolean inWater = inPool(level);
		if (bathing()) {
			if (!CapybaraRules.staysBathing(inWater, now - bathAt, bathLength)) {
				endBath(level, now);
			} else if (tickCount % CapybaraRules.SOAK_EVERY == 0) {
				soak(level);
			}
			return;
		}
		boolean resting = inWater && getNavigation().isDone() && getDeltaMovement().horizontalDistanceSqr() < 0.004;
		still = resting ? still + 1 : 0;
		if (!isPassenger() && CapybaraRules.settles(inWater, still, bathEndedAt < 0 ? -1 : now - bathEndedAt)) {
			bathAt = now;
			lingered = false;
			bathLength = MirebathDays.length(Life.trait(this, Temperament.Trait.PATIENCE),
				Everyday.ground(this).energy(), getRandom().nextDouble());
			entityData.set(BATHING, true);
			getNavigation().stop();
			playSound(SoundEvents.GENERIC_SPLASH, 0.4F, 0.8F);
			Fx.send(level, ParticleTypes.SPLASH, getX(), getY() + 0.5, getZ(), 14, 0.4, 0.1, 0.4, 0.1);
		}
	}

	/** Out of the bath, and the apple, if it had one, eaten. */
	private void endBath(ServerLevel level, long now) {
		entityData.set(BATHING, false);
		bathEndedAt = now;
		bathAt = -1;
		lingered = false;
		company = null;
		still = 0;
		if (wearsApple()) {
			entityData.set(APPLE, false);
			heal(2);
			playSound(SoundEvents.GENERIC_EAT.value(), 0.6F, 1.1F);
			Fx.send(level, ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.8, getZ(), 6, 0.3, 0.2, 0.3, 0.01);
		}
	}

	/** Its calm reaches whoever's in the water beside it; with its apple up, the water washes them clean, too. */
	private void soak(ServerLevel level) {
		boolean cleansing = wearsApple();
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(CapybaraRules.SOAK_RANGE),
				e -> e != this && e.isAlive() && (e instanceof Player || e instanceof MirebathCapybara))) {
			if (e instanceof Player player && player.isSpectator()) {
				continue;
			}
			if (!CapybaraRules.soaks(true, e.isInWater(), distanceTo(e))) {
				continue;
			}
			e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, CapybaraRules.SOAK_TICKS, 0, true, true), this);
			boolean relieved = false;
			if (cleansing) {
				relieved = e.removeEffect(MobEffects.POISON);
				relieved |= e.removeEffect(MobEffects.HUNGER);
				relieved |= e.removeEffect(MobEffects.NAUSEA);
			}
			if (e instanceof ServerPlayer guest && !guest.isInvisible() && hasLineOfSight(guest))
				beside(level, guest, relieved);
		}
		if (getRandom().nextInt(3) == 0) {
			Fx.send(level, ParticleTypes.BUBBLE_POP, getX(), getY() + 0.6, getZ(), 3, 0.4, 0.05, 0.4, 0.01);
		}
	}

	private void rememberPool(ServerLevel level) {
		BlockPos feet = blockPosition();
		if (!level.getFluidState(feet).is(FluidTags.WATER)) feet = feet.below();
		if (level.getFluidState(feet).is(FluidTags.WATER)) pool = Optional.of(GlobalPos.of(level.dimension(), feet.immutable()));
	}

	/** These visits use the same nearby, in-water checks as the bath.
	 * A passing stranger never gets a permanent note just for walking by. */
	private void beside(ServerLevel level, ServerPlayer p, boolean relieved) {
		if (company == null) company = new MirebathDays.Company();
		long now = level.getGameTime();
		var tie = Life.toward(this, p.getUUID());
		boolean warm = tie.familiarity() >= 3 && tie.affection() >= 4 && tie.trust() > 0
			&& tie.fear() < 8 && tie.resentment() < 12;
		var visit = company.near(p.getUUID(), now, warm);
		if (relieved) {
			var before = Life.history(p).last(Life.identity(this), LifeHistory.Event.HELP);
			if (before == null || now - before.when() >= 24000)
				Life.remember(p, this, LifeHistory.Event.HELP, "apple_water");
		}
		if (visit == MirebathDays.Visit.RECOGNISE) {
			notice(p);
			return;
		}
		if (visit != MirebathDays.Visit.SOAK && visit != MirebathDays.Visit.RETURN) return;
		if (tie.fear() >= 8 || tie.resentment() >= 12) return;
		boolean back = visit == MirebathDays.Visit.RETURN;
		var event = back ? LifeHistory.Event.RETURN : LifeHistory.Event.SHARED;
		var previous = Life.history(this).last(p.getUUID(), event);
		if (previous != null && now - previous.when() < (back ? 2400 : 12000)) return;
		if (!Life.remember(this, p, event, back ? "back_in_the_reeds" : "chin_deep")) return;
		Life.remember(p, this, event, back ? "same_pool" : "a_quiet_soak");
		rememberPool(level);
		notice(p);
		if (warm && !lingered) {
			lingered = true;
			bathLength = MirebathDays.extend(bathLength, Life.trait(this, Temperament.Trait.SOCIABILITY), tie.affection());
		}
	}

	/** A youngster climbs up onto a grown one's back, and rides there a while. */
	private void ride(ServerLevel level, long now) {
		if (getVehicle() instanceof MirebathCapybara carrier) {
			if (CapybaraRules.hopsDown(isBaby(), rideAt < 0 ? CapybaraRules.RIDE_TICKS : now - rideAt,
					carrier.hurtTime > 0 || !carrier.isAlive())) {
				stopRiding();
				rideAt = -1;
				nextRide = now + 130;
				return;
			}
			if (!carried && now - rideAt >= 80) {
				carried = true;
				Life.remember(this, carrier, LifeHistory.Event.SHARED, "napped_on_your_back");
				Life.remember(carrier, this, LifeHistory.Event.SHARED, "carried_a_little_one");
				carrier.notice(this);
			}
			return;
		}
		if (isPassenger() || isLeashed() || hurtTime > 0 || !isBaby() || now < nextRide) return;
		int wait = MirebathDays.climbInterval(Life.trait(this, Temperament.Trait.PLAYFULNESS),
			Life.trait(this, Temperament.Trait.INDEPENDENCE));
		if (nextRide == 0) {
			nextRide = now + 15 + Math.floorMod(getUUID().hashCode(), wait);
			return;
		}
		nextRide = now + wait;
		MirebathCapybara best = null;
		int score = Integer.MIN_VALUE;
		var adults = new ArrayList<MirebathCapybara>(12);
		level.getEntities(CapybaraContent.MIREBATH_CAPYBARA, getBoundingBox().inflate(CapybaraRules.CLIMB_RANGE),
			e -> e != this && !e.isBaby() && e.isAlive() && !e.isPassenger() && !e.isVehicle()
				&& !e.isNoAi() && e.hurtTime == 0 && !e.isOnFire(), adults, 12);
		for (var adult : adults) {
			double d = distanceTo(adult);
			if (!CapybaraRules.climbs(isBaby(), isPassenger(), !adult.isVehicle(), d) || !hasLineOfSight(adult)) continue;
			var id = Life.identity(adult);
			int rank = MirebathDays.score(Life.history(this).raisedBy(id), Life.toward(this, id),
				Life.trait(adult, Temperament.Trait.COMPASSION), d);
			if (rank > score || rank == score && best != null && id.compareTo(Life.identity(best)) < 0) {
				best = adult;
				score = rank;
			}
		}
		if (best != null && startRiding(best)) {
			rideAt = now;
			carried = false;
			playSound(SoundEvents.ARMADILLO_LAND, 0.5F, 1.6F);
		}
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return !isVehicle() && passenger instanceof MirebathCapybara young && young.isBaby();
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return null;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		return new Vec3(0, dimensions.height() - (bathing() ? 0.2 : 0.06) * scale, 0.05 * scale)
			.yRot(-getYRot() * ((float) Math.PI / 180F));
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hit = super.hurtServer(level, source, amount);
		if (hit) {
			if (bathing()) {
				endBath(level, level.getGameTime());
			}
			ejectPassengers();
		}
		return hit;
	}

	private boolean present(ServerLevel level, ServerPlayer p) {
		return isAlive() && !isRemoved() && level.getEntity(getUUID()) == this
			&& p.level() == level && p.isAlive() && !p.isSpectator() && level.getEntity(p.getUUID()) == p
			&& p.distanceToSqr(this) <= 16 && p.hasLineOfSight(this);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (held.is(Items.APPLE) && bathing() && !wearsApple() && !isBaby()) {
			if (level() instanceof ServerLevel level) {
				if (!(player instanceof ServerPlayer p) || takingApple || !present(level, p)) return InteractionResult.FAIL;
				takingApple = true;
				try {
					int count = held.getCount();
					var body = position();
					var giver = p.position();
					held.consume(1, p);
					int spent = count - held.getCount();
					if (!present(level, p) || !bathing() || wearsApple() || isBaby() || !body.equals(position())
							|| !giver.equals(p.position()) || spent != (p.getAbilities().instabuild ? 0 : 1)
							|| held != p.getItemInHand(hand) && !(held.isEmpty() && p.getItemInHand(hand).isEmpty()))
						return InteractionResult.SUCCESS_SERVER;
					entityData.set(APPLE, true);
					rememberPool(level);
					Life.remember(this, p.getUUID(), LifeHistory.Event.GIFT, "apple_on_the_crown", null, spent);
					notice(p);
					playSound(SoundEvents.ARMADILLO_PEEK, 0.6F, 1.2F);
					Fx.send(level, ParticleTypes.HEART, getX(), getY() + 1.0, getZ(), 2, 0.2, 0.1, 0.2, 0.01);
				} finally {
					takingApple = false;
				}
			}
			return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return getType().create(level, EntitySpawnReason.BREEDING) instanceof MirebathCapybara young ? young : null;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.ARMADILLO_AMBIENT;
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ARMADILLO_HURT;
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return SoundEvents.ARMADILLO_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.ARMADILLO_STEP, 0.12F, 0.8F);
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 1.25F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 320;
	}

	/** In its bath it holds still, only turning its head now and then. */
	private final class Soak extends Goal {
		Soak() {
			setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return bathing();
		}

		@Override
		public void start() {
			getNavigation().stop();
		}

		@Override
		public void tick() {
			setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
		}
	}

	/** Dry a while, it ambles off to the nearest water it can find for a soak. */
	private final class GoBathe extends Goal {
		private @Nullable Path path;
		GoBathe() {
			setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (isBaby() || isPassenger() || isInWater() || isLeashed() || bathing() || isInLove()
					|| getRandom().nextInt(reducedTickDelay(pool.isPresent() ? 48 : 80)) != 0) return false;
			if (!CapybaraRules.wantsBath(bathEndedAt < 0 ? -1 : level().getGameTime() - bathEndedAt)) return false;
			var home = pool.orElse(null);
			int radius = CapybaraRules.WATER_SEARCH;
			if (home != null && home.dimension().equals(level().dimension())
					&& home.pos().distSqr(blockPosition()) <= radius * radius && find(home.pos())) return true;
			var origin = blockPosition();
			for (int i = 0; i < 24; i++) {
				var water = origin.offset(getRandom().nextInt(2 * radius + 1) - radius,
					getRandom().nextInt(6) - 3, getRandom().nextInt(2 * radius + 1) - radius);
				if (suitable(water)) return find(water);
			}
			return false;
		}

		private boolean suitable(BlockPos at) {
			return level().isInWorldBounds(at) && level().getWorldBorder().isWithinBounds(at) && level().hasChunkAt(at)
				&& level().getFluidState(at).is(FluidTags.WATER) && level().getBlockState(at.above()).isAir()
				&& !level().getBlockState(at).is(Blocks.BUBBLE_COLUMN)
				&& !level().getBlockState(at.below()).is(Blocks.MAGMA_BLOCK);
		}

		private boolean find(BlockPos at) {
			if (!suitable(at)) return false;
			path = getNavigation().createPath(at, 0);
			return path != null && path.canReach();
		}

		@Override
		public void start() {
			if (path != null) getNavigation().moveTo(path, 0.9);
		}

		@Override
		public boolean canContinueToUse() {
			return path != null && !getNavigation().isDone() && !isInWater() && !isLeashed()
				&& !isPassenger() && !isInLove() && suitable(path.getTarget());
		}

		@Override
		public void stop() {
			if (getNavigation().getPath() == path) getNavigation().stop();
			path = null;
		}
	}
}
