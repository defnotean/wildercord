package dev.wildercord.ocean;

import dev.wildercord.folk.Everyday;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LumiBond;
import dev.wildercord.folk.LumiBond.Gesture;
import dev.wildercord.folk.LumiBond.Offer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Lumi-Seahorse: glowing aquamarine reef-coronet underwater steed. Can be tamed, saddled, and ridden
 * in full 3D yaw+pitch swimming with jump-activated Fin-Burst propulsion.
 */
public class LumiSeahorse extends AbstractHorse {
	private static final EntityDataAccessor<Integer> DASH_TICKS = SynchedEntityData.defineId(LumiSeahorse.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> SIGN = SynchedEntityData.defineId(LumiSeahorse.class, EntityDataSerializers.LONG);
	private LumiShoal company;
	private @Nullable Animal courting;
	private Offer offer = Offer.NONE;
	private boolean paying;
	private int dashCooldown;

	public LumiSeahorse(EntityType<? extends LumiSeahorse> type, Level level) {
		super(type, level);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.85F, 1.0F, false);
		setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createBaseHorseAttributes()
			.add(Attributes.MAX_HEALTH, OceanRules.LUMI_SEAHORSE_HP)
			.add(Attributes.MOVEMENT_SPEED, OceanRules.LUMI_SEAHORSE_SWIM_SPEED)
			.add(Attributes.JUMP_STRENGTH, 0.85);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DASH_TICKS, 0);
		builder.define(SIGN, 0L);
	}

	public int getDashTicks() {
		return entityData.get(DASH_TICKS);
	}

	@Override
	protected void randomizeAttributes(RandomSource random) {
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(OceanRules.LUMI_SEAHORSE_HP + random.nextInt(10));
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(OceanRules.LUMI_SEAHORSE_SWIM_SPEED + random.nextDouble() * 0.05);
		getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.8 + random.nextDouble() * 0.2);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new BreedGoal(this, 0.92) {
			@Override public boolean canUse() {
				return isInWater() && !isVehicle() && super.canUse() && partner != null && partner.isInWater()
					&& !partner.isVehicle() && hasLineOfSight(partner);
			}
			@Override public void start() {
				super.start();
				courting = partner;
			}
			@Override public void stop() {
				courting = null;
				super.stop();
			}
			@Override public boolean canContinueToUse() {
				return isInWater() && !isVehicle() && partner != null && partner.isInWater()
					&& !partner.isVehicle() && hasLineOfSight(partner) && super.canContinueToUse();
			}
		});
		company = new LumiShoal(this);
		goalSelector.addGoal(2, company);
		goalSelector.addGoal(4, new RandomSwimmingGoal(this, 0.9, 30) {
			@Override
			public boolean canUse() {
				return !isVehicle() && super.canUse();
			}
		});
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
	public boolean dismountsUnderwater() {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return seaFood(stack) || isTamed() && golden(stack);
	}

	static boolean seaFood(ItemStack stack) {
		return stack.is(Items.KELP) || stack.is(Items.SEAGRASS) || stack.is(Items.COD) || stack.is(Items.SEA_PICKLE);
	}

	private static boolean golden(ItemStack stack) {
		return stack.is(Items.GOLDEN_APPLE) || stack.is(Items.GOLDEN_CARROT);
	}

	public Item favorite() {
		return switch (LumiBond.favorite(Life.identity(this))) {
			case 0 -> Items.KELP;
			case 1 -> Items.SEAGRASS;
			case 2 -> Items.COD;
			default -> Items.SEA_PICKLE;
		};
	}

	Offer offer() {return offer;}
	boolean restingAfterHurt() {
		return hurtTime > 0 || getLastHurtByMob() != null && tickCount - getLastHurtByMobTimestamp() < 110;
	}
	boolean keeper(ServerPlayer p) {
		var ref = getOwnerReference();
		return isTamed() && ref != null && ref.getUUID().equals(p.getUUID());
	}
	private boolean present(ServerLevel level, ServerPlayer p) {
		return level() == level && p.level() == level && !isRemoved() && isAlive() && !isVehicle() && !isPassenger()
			&& !p.isRemoved() && p.isAlive() && !p.isSpectator() && !p.isInvisible() && p.getVehicle() == null
			&& level.getEntity(getUUID()) == this && level.getEntity(p.getUUID()) == p
			&& distanceToSqr(p) <= 12.25 && p.hasLineOfSight(this) && hasLineOfSight(p);
	}

	void display(Gesture how) {
		entityData.set(SIGN, LumiBond.sign(how, level().getGameTime()));
	}
	public boolean reachingForDiver() {
		long sign = entityData.get(SIGN);
		long age = level().getGameTime() - ((sign >>> 3) - 1);
		return (sign & 7) == Gesture.WAIT_FOR_RIDER.ordinal() + 1 && age >= 0 && age < 40;
	}
	public float greeting(float partial) {
		return isAlive() && getDashTicks() == 0 ? LumiBond.pose(entityData.get(SIGN), level().getGameTime(), partial) : 0;
	}

	/** Vanilla horse food handling knows none of the four sea foods.
	 * The first payment reserves a short visit with that particular diver. */
	private InteractionResult handFeed(ServerLevel level, ServerPlayer p, InteractionHand hand, ItemStack stack) {
		long now = level.getGameTime();
		boolean tame = isTamed();
		if (paying || !present(level, p) || restingAfterHurt() || getTarget() != null
				|| tame && !keeper(p) || !offer.ready(p.getUUID(), now)) return InteractionResult.FAIL;
		if (golden(stack)) {
			if (!tame || isBaby() || !isInWater() || getAge() != 0 || !canFallInLove()
					|| getHealth() < getMaxHealth()) return InteractionResult.FAIL;
			paying = true;
			try {
				return super.fedFood(p, stack);
			} finally {
				paying = false;
			}
		}
		if (!isBaby() && tame && getHealth() >= getMaxHealth() && Everyday.ground(this).food() > 48)
			return InteractionResult.FAIL;
		Item food = stack.getItem();
		boolean favorite = food == favorite();
		int before = stack.getCount();
		var next = !tame && !isBaby() ? offer.feed(p.getUUID(), now, favorite) : Offer.cooldown(now);
		var here = position();
		var visitor = p.position();
		paying = true;
		try {
			stack.consume(1, p);
			int spent = before - stack.getCount();
			if (spent != (p.getAbilities().instabuild ? 0 : 1) || !present(level, p)
					|| !position().equals(here) || !p.position().equals(visitor)
					|| p.getItemInHand(hand) != stack && !(stack.isEmpty() && p.getItemInHand(hand).isEmpty())
					|| tame != isTamed() || tame && !keeper(p)) return InteractionResult.SUCCESS_SERVER;
			offer = next;
			if (getHealth() < getMaxHealth()) heal(favorite ? 6 : 4);
			boolean first = false;
			if (isBaby()) ageUp(favorite ? 45 : 25);
			else if (!tame && LumiBond.readyToTrust(this, p, next)) {
				first = tameWithName(p);
				offer = Offer.cooldown(now);
			}
			if (!present(level, p) || !position().equals(here) || !p.position().equals(visitor)
					|| (first || tame) && !keeper(p)) return InteractionResult.SUCCESS_SERVER;
			LumiBond.paid(this, p, food, spent, next, first);
			display(first ? Gesture.TRUST : favorite ? Gesture.PLEASED : Gesture.TASTE);
			getLookControl().setLookAt(p, 22, 24);
			// tameWithName already sends the heart event.
			if (!first) level.sendParticles(favorite ? ParticleTypes.GLOW : ParticleTypes.BUBBLE,
				getX(), getEyeY(), getZ(), favorite ? 6 : 3, .16, .12, .16, .02);
			playSound(SoundEvents.DOLPHIN_PLAY, .42F, first ? 1.42F : favorite ? 1.17F : .88F);
			return InteractionResult.SUCCESS_SERVER;
		} finally {
			paying = false;
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		long now = level().getGameTime();
		if (offer.held(now) || offer.ready() > now) out.store("LumiVisit", Offer.CODEC, offer);
		if (dashCooldown > 0) out.putLong("LumiBurstReady", now + dashCooldown);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		long now = level().getGameTime();
		offer = in.read("LumiVisit", Offer.CODEC).orElse(Offer.NONE);
		if (!offer.held(now) || isTamed()) {
			offer = offer.ready() > now && offer.ready() - now <= LumiBond.PAUSE
				? new Offer(Offer.NONE.diver(), 0, offer.ready(), 0) : Offer.NONE;
		}
		dashCooldown = Math.clamp(in.getLongOr("LumiBurstReady", now) - now, 0, OceanRules.LUMI_SEAHORSE_DASH_COOLDOWN);
		entityData.set(SIGN, 0L);
		paying = false;
		if (company != null) company.reset();
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		boolean inventory = !isBaby() && isTamed() && player.isSecondaryUseActive();
		if (isVehicle() && isFood(player.getItemInHand(hand))) return InteractionResult.FAIL;
		if (!isVehicle() && !inventory) {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.isEmpty() && isFood(stack)) {
				if (level().isClientSide()) return InteractionResult.SUCCESS_SERVER;
				if (level() instanceof ServerLevel server && player instanceof ServerPlayer diver)
					return handFeed(server, diver, hand, stack);
				return InteractionResult.PASS;
			}
		}
		boolean free = !isVehicle();
		var action = super.mobInteract(player, hand);
		if (free && company != null && player instanceof ServerPlayer p && getControllingPassenger() == p)
			company.boarded(p);
		return action;
	}

	@Override
	protected void tickRidden(Player rider, Vec3 input) {
		super.tickRidden(rider, input);
		setRot(rider.getYRot(), rider.getXRot() * 0.5f);
		yBodyRot = yHeadRot = getYRot();
	}

	@Override
	public void travel(Vec3 input) {
		if (isAlive() && isVehicle() && getControllingPassenger() instanceof Player rider && isInWater()) {
			float strafe = rider.xxa * 0.5f;
			float forward = rider.zza;
			double vertical = 0.0;
			if (Math.abs(forward) > 0.05f) {
				vertical = -Math.sin(Math.toRadians(rider.getXRot())) * forward * 0.35;
			}
			setSpeed((float) getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.35f);
			moveRelative(getSpeed(), new Vec3(strafe, vertical, forward));
			move(MoverType.SELF, getDeltaMovement());
			setDeltaMovement(getDeltaMovement().scale(0.88));
			return;
		}
		if (isEffectiveAi() && isInWater()) {
			var partner = courting;
			Vec3 drift = getDeltaMovement();
			moveRelative(getSpeed(), input);
			if (partner != null && !isVehicle() && !partner.isVehicle() && partner.isAlive()
					&& isInLove() && partner.isInLove() && partner.isInWater()) {
				setDeltaMovement(LumiCourtship.approach(drift, getDeltaMovement(), partner.position().subtract(position())));
			}
			move(MoverType.SELF, getDeltaMovement());
			setDeltaMovement(getDeltaMovement().scale(0.9));
		} else {
			super.travel(input);
		}
	}

	@Override
	public void onPlayerJump(int jumpPower) {
		if (isInWater() && dashCooldown <= 0 && getControllingPassenger() instanceof Player rider) {
			double[] v = OceanRules.seahorseDashVelocity(rider.getYRot(), rider.getXRot());
			setDeltaMovement(v[0], v[1], v[2]);
			needsSync = true;
			dashCooldown = OceanRules.LUMI_SEAHORSE_DASH_COOLDOWN;
			if (!level().isClientSide()) {
				entityData.set(DASH_TICKS, 14);
				playSound(SoundEvents.DOLPHIN_SPLASH, 1.0f, 1.3f);
				if (level() instanceof ServerLevel server) {
					server.sendParticles(ParticleTypes.GLOW, getX(), getY() + 0.6, getZ(), 14, 0.3, 0.3, 0.3, 0.05);
				}
			}
			return;
		}
		super.onPlayerJump(jumpPower);
	}

	@Override
	public void tick() {
		super.tick();
		// The client also predicts jump input. Its cooldown must end.
		if (dashCooldown > 0) dashCooldown--;
		if (level() instanceof ServerLevel server) {
			if (company != null) company.observe(server);
			int dt = getDashTicks();
			if (dt > 0) entityData.set(DASH_TICKS, dt - 1);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel server) {
		super.customServerAiStep(server);
		long now = server.getGameTime();
		if (!isTamed() && offer.held(now)) {
			if (getLastHurtByMob() instanceof Player attacker && restingAfterHurt()
					&& offer.diver().equals(attacker.getUUID())) offer = Offer.NONE;
			else if (offer.ready() == now && !restingAfterHurt()
					&& server.getPlayerByUUID(offer.diver()) instanceof ServerPlayer p && present(server, p)
					&& (seaFood(p.getMainHandItem()) || seaFood(p.getOffhandItem()))) {
				getLookControl().setLookAt(p, 20, 18);
				display(Gesture.INVITE);
				server.sendParticles(p, ParticleTypes.BUBBLE, false, false, getX(), getEyeY(),
					getZ(), 4, .12, .08, .12, .02);
			}
		}
	}

	@Override
	public boolean canMate(Animal other) {
		return other != this && other instanceof LumiSeahorse mate && canParent() && mate.canParent();
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		LumiSeahorse foal = OceanEntities.LUMI_SEAHORSE.create(level, EntitySpawnReason.BREEDING);
		if (foal != null) {
			setOffspringAttributes(partner, foal);
		}
		return foal;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.DOLPHIN_AMBIENT_WATER;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.DOLPHIN_DEATH;
	}
}
