package dev.wildercord.wildlife;

import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.ThistleField;
import dev.wildercord.player.WildercordAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import static dev.wildercord.folk.Temperament.Trait.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * A thistle hedgehog: a small round forager of the meadows, plains and forests, brown-quilled with a cream face, a twitching
 * black nose and, more often than not, something caught in its quills (a thistle bloom, a leaf, a berry). It snuffles about
 * the grass and sneezes now and then. Run at it, or let something hostile come close, or hit it, and it curls into a ball of
 * quills; struck curled up it takes little and pricks back. After a while it peeks out, then uncurls.
 * <p>Sweet berries tempt it and breed it (its young are tiny hoglets). Feed one and it trusts you a while: hearts, it potters
 * after you, won't curl up at your running, and often brings you something it foraged. Now and then a handful tames it for
 * good: then it follows its owner (or sits, told to), never curls up at them, and brings them something every few minutes.
 */
public class ThistleHedgehog extends TamableAnimal {
	/** Curled with this many ticks to go, 0 when it isn't. */
	private static final EntityDataAccessor<Integer> CURL = SynchedEntityData.defineId(ThistleHedgehog.class, EntityDataSerializers.INT);
	/** The entity event its sneeze is sent as. */
	private static final byte SNEEZE = 70;
	private static final Item[] GIFTS = {Items.SWEET_BERRIES, Items.BROWN_MUSHROOM, Items.RED_MUSHROOM, Items.DANDELION, Items.APPLE, Items.BEETROOT_SEEDS};

	private static final EntityDataAccessor<Long> FORAGE = SynchedEntityData.defineId(ThistleHedgehog.class, EntityDataSerializers.LONG);
	private @Nullable ThistlePouch pouch;
	private long nextOffer, awaySince = -1;
	private boolean guiding;
	public long forageCue() { return entityData.get(FORAGE); }
	ThistlePouch pouch() { return pouch; }
	private void signal(int kind, int ticks) {
		boolean right = Life.trait(this, CURIOSITY) >= Life.trait(this, CAUTION);
		entityData.set(FORAGE, ThistlePose.cue(level().getGameTime(), kind, right, ticks));
	}

	/** Client: how far it is curled (1 tight, less while peeking out) and how far into a sneeze, eased, this tick's and last. */
	public float curl, curlO, sneeze, sneezeO;

	public ThistleHedgehog(EntityType<? extends ThistleHedgehog> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.22);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(CURL, 0);
		builder.define(FORAGE, 0L);
	}

	public int curlLeft() {
		return entityData.get(CURL);
	}

	public boolean curled() {
		return curlLeft() > 0;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new Curled());
		goalSelector.addGoal(1, new FloatGoal(this));
		goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		goalSelector.addGoal(4, new TemptGoal(this, 1.0, this::isFood, false));
		goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.15, 5.0F, 2.0F));
		goalSelector.addGoal(5, new FollowTruster());
		goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
		goalSelector.addGoal(6, new SearchTogether());
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.SWEET_BERRIES);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			curlO = curl;
			int left = curlLeft();
			// Sitting, it half curls and peeks out, the way it does uncurling.
			float to = left > 0 ? HedgehogRules.peeking(left) ? 0.55F : 1 : isInSittingPose() ? 0.55F : 0;
			curl = WildlifeRules.approach(curl, to, left > 0 && !HedgehogRules.peeking(left) ? 0.3F : 0.1F);
			sneezeO = sneeze;
			sneeze = Math.max(0, sneeze - 0.12F);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		long now = level.getGameTime();
		int left = curlLeft();
		if (left > 0) {
			entityData.set(CURL, left - 1);
			if (left == 1) {
				playSound(SoundEvents.ARMADILLO_UNROLL_FINISH, 0.6F, 1.5F);
			}
		} else if (tickCount % 5 == 0 && startled(level)) {
			curlUp();
		} else if (!guiding && random.nextInt(HedgehogRules.SNEEZE_ODDS) == 0) {
			level.broadcastEntityEvent(this, SNEEZE);
			playSound(SoundEvents.PANDA_SNEEZE, 0.5F, 1.9F + random.nextFloat() * 0.2F);
		}
		gift(level, now);
	}

	/** Someone running close by (who it doesn't trust), or something hostile right beside it. */
	private boolean startled(ServerLevel level) {
		for (Player player : level.players()) {
			if (!player.isSpectator() && HedgehogRules.startles(player.isSprinting(), distanceTo(player), trusts(player))) {
				return true;
			}
		}
		return !level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.5), e -> e instanceof Enemy && e.isAlive()).isEmpty();
	}

	private void curlUp() {
		if (!curled()) {
			playSound(SoundEvents.ARMADILLO_ROLL, 0.7F, 1.5F);
		}
		entityData.set(CURL, HedgehogRules.CURL_TICKS);
		entityData.set(FORAGE, 0L);
		getNavigation().stop();
	}

	private UUID keeper() {
		return isTame() && getOwnerReference() != null ? getOwnerReference().getUUID() : LifeHistory.NONE;
	}

	private boolean fresh(long now) {
		return pouch != null && !hasAttached(WildercordAttachments.SPIRIT_UNTIL) && pouch.valid(isTame(), keeper(), now);
	}

	private boolean trusts(Player player) {
		return isTame() ? isOwnedBy(player) : fresh(level().getGameTime()) && player.getUUID().equals(pouch.keeper());
	}

	private @Nullable Player truster() {
		if (isTame()) {
			return getOwner() instanceof Player owner && owner.isAlive() && !owner.isSpectator() ? owner : null;
		}
		if (!fresh(level().getGameTime())) return null;
		Player player = level().getPlayerByUUID(pouch.keeper());
		return player != null && player.isAlive() && !player.isSpectator() ? player : null;
	}

	private void schedule(UUID friend, boolean first) {
		awaySince = -1;
		pouch = ThistlePouch.plan(friend, isTame(), level().getGameTime(), first,
				random.nextDouble(), random.nextDouble(), random.nextDouble());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		long now = level().getGameTime();
		if (fresh(now)) out.store(ThistlePouch.KEY, ThistlePouch.CODEC, pouch);
		if (curled()) out.putLong("thistle_startled_until", now + curlLeft());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		long now = level().getGameTime();
		pouch = in.read(ThistlePouch.KEY, ThistlePouch.CODEC).orElse(null);
		if (!fresh(now)) pouch = null;
		guiding = false;
		nextOffer = 0;
		awaySince = -1;
		entityData.set(FORAGE, 0L);
		entityData.set(CURL, ThistlePouch.curlRemaining(in.getLongOr("thistle_startled_until", -1L), now));
	}

	private static String subject(int item) {
		return switch (item) {
			case HedgehogRules.DANDELION -> "thistle.dandelion";
			case HedgehogRules.BROWN_MUSHROOM -> "thistle.brown";
			case HedgehogRules.RED_MUSHROOM -> "thistle.red";
			case HedgehogRules.BERRIES -> "thistle.berries";
			case HedgehogRules.SEEDS -> "thistle.seeds";
			default -> "thistle.apple";
		};
	}

	private void gift(ServerLevel level, long now) {
		if (!fresh(now)) {
			pouch = null;
			if (!isTame() || keeper().equals(LifeHistory.NONE) || hasAttached(WildercordAttachments.SPIRIT_UNTIL)) return;
			schedule(keeper(), false);
		}
		if (!guiding && pouch.patch().isPresent() && !pouch.left() && tickCount % 17 == 0) {
			Player near = truster();
			if (near != null && near.level() == level && distanceToSqr(near) < 64) awaySince = -1;
			else if (awaySince < 0 || awaySince > now) awaySince = now;
			else if (now - awaySince >= 80) pouch = pouch.apart();
		}
		if (!pouch.ready(now) || curled() || guiding || hurtTime > 0 || isOnFire()) return;
		Player player = truster();
		if (player == null || player.isInvisible() || player.level() != level ||
				distanceTo(player) > HedgehogRules.GIFT_REACH || !hasLineOfSight(player) || !player.hasLineOfSight(this)) return;
		var brought = pouch;
		pouch = brought.after(now, random.nextDouble(), random.nextDouble(), random.nextDouble());
		if (brought.find() < 0) return;
		var drop = spawnAtLocation(level, new ItemStack(GIFTS[brought.find()]));
		if (drop == null || drop.isRemoved()) return;
		drop.setTarget(player.getUUID());
		Life.remember(this, player, LifeHistory.Event.GIFT, subject(brought.find()));
		Life.remember(player, this, LifeHistory.Event.GIFT, subject(brought.find()));
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.5, getZ(), 6, 0.3, 0.2, 0.3, 0);
		playSound(SoundEvents.FOX_SNIFF, 0.8F, 1.7F);
		if (brought.shown() && player instanceof ServerPlayer p)
			Aside.to(p, this, getName().getString(), "A nudge at your boot. The very thing you looked for together.", true);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean curled = curled();
		// Struck curled up, by something close enough to touch it: the quills prick back.
		if (curled && source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker && attacker != this) {
			attacker.hurtServer(level, damageSources().thorns(this), HedgehogRules.PRICK);
			playSound(SoundEvents.THORNS_HIT, 0.6F, 1.4F);
		}
		boolean hit = super.hurtServer(level, source, HedgehogRules.blunted(amount, curled));
		if (hit && isAlive()) {
			curlUp();
		}
		return hit;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (isTame()) {
			if (!isOwnedBy(player)) {
				return super.mobInteract(player, hand);
			}
			// Its owner: berries heal it while it's hurt; otherwise it breeds as any animal, or sits and gets up again.
			if (isFood(held) && getHealth() < getMaxHealth()) {
				if (!level().isClientSide()) {
					feed(player, hand, held, 1.0F, HedgehogRules.BERRY_HEAL);
					entityData.set(CURL, 0);
				}
				return InteractionResult.SUCCESS;
			}
			InteractionResult result = super.mobInteract(player, hand);
			if (!result.consumesAction()) {
				setOrderedToSit(!isOrderedToSit());
				return InteractionResult.SUCCESS;
			}
			return result;
		}
		if (!isFood(held)) {
			return super.mobInteract(player, hand);
		}
		InteractionResult result = super.mobInteract(player, hand);
		if (!level().isClientSide()) {
			if (!result.consumesAction()) {
				held.consume(1, player);
			}
			// Fed, it trusts you: it uncurls, and hearts. Now and then it takes to you for good.
			entityData.set(CURL, 0);
			playSound(SoundEvents.FOX_EAT, 0.7F, 1.6F);
			if (HedgehogRules.tames(random.nextDouble())) {
				tame(player);
				setPersistenceRequired();
				getNavigation().stop();
				level().broadcastEntityEvent(this, (byte) 7);
			} else {
				level().broadcastEntityEvent(this, (byte) 18);
			}
			if (!hasAttached(WildercordAttachments.SPIRIT_UNTIL)) {
				schedule(player.getUUID(), true);
				if (isTame() && player instanceof ServerPlayer p)
					Aside.to(p, this, getName().getString(), "A busy nose. Crouch empty-handed and look at a dandelion or mushroom close by.", true);
			}
		}
		return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == SNEEZE) {
			sneeze = 1;
			sneezeO = 1;
			double yaw = Math.toRadians(getYRot());
			level().addParticle(ParticleTypes.SNEEZE, getX() - Math.sin(yaw) * 0.5, getY() + 0.2, getZ() + Math.cos(yaw) * 0.5, 0, 0, 0);
			return;
		}
		super.handleEntityEvent(id);
	}

	// ------------------------------------------------------------------ breeding: a hoglet

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		if (!(getType().create(level, EntitySpawnReason.BREEDING) instanceof ThistleHedgehog hoglet)) {
			return null;
		}
		// A tame pair's hoglet is its owner's too.
		if (isTame()) {
			hoglet.setOwnerReference(getOwnerReference());
			hoglet.setTame(true, true);
		}
		return hoglet;
	}

	// ------------------------------------------------------------------ sound: snuffles, squeaks

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return curled() ? null : SoundEvents.FOX_SNIFF;
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RABBIT_HURT;
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return SoundEvents.RABBIT_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 1.5F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.5F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	/** A crouching guest can show the animal a patch. If both come
	 * back to it another day, the animal can ask first. Sitting,
	 * courting, following, swimming and rolling up all take priority. */
	private final class SearchTogether extends Goal {
		private ThistleField field;
		private ThistlePouch outing;
		private ServerPlayer visitor;
		private long began, started = -1;
		private int duration, patience;
		private boolean asked, joined, arrived, finished;

		SearchTogether() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
		@Override public boolean requiresUpdateEveryTick() { return true; }

		private boolean possible(ServerPlayer p) {
			return isAlive() && !isBaby() && !isPassenger() && !isVehicle() && !isLeashed()
				&& !isOrderedToSit() && !isInSittingPose() && !curled() && hurtTime == 0
				&& !isOnFire() && !isInWater() && onGround() && getTarget() == null
				&& !p.isRemoved() && p.isAlive() && !p.isSpectator() && !p.isInvisible()
				&& !p.isUsingItem() && !p.isSleeping() && !p.isPassenger() && p.onGround()
				&& !p.isSprinting() && !p.isOnFire() && p.hurtTime == 0
				&& p.getMainHandItem().isEmpty() && p.getOffhandItem().isEmpty()
				&& p.level() == level() && distanceToSqr(p) <= 19 && p.hasLineOfSight(ThistleHedgehog.this) && hasLineOfSight(p);
		}
		@Override public boolean canUse() {
			if (!(level() instanceof ServerLevel l) || l.getGameTime() < nextOffer || !fresh(l.getGameTime())
					|| !pouch.pending() || pouch.shown()) return false;
			nextOffer = l.getGameTime() + 11;
			if (!(truster() instanceof ServerPlayer p) || !possible(p) || !p.isShiftKeyDown() && !pouch.left()) return false;
			var site = ThistleField.nearby(l, ThistleHedgehog.this, p, pouch.patch().orElse(null), pouch.plant());
			if (site == null) return false;
			visitor = p;
			outing = pouch;
			field = site;
			return true;
		}

		@Override public void start() {
			began = level().getGameTime();
			guiding = true;
			arrived = joined = asked = finished = false;
			started = -1;
			boolean remembered = outing.known(field.spot(), field.plant());
			var friendship = Life.toward(ThistleHedgehog.this, visitor.getUUID());
			duration = ThistlePouch.sniff(Life.trait(ThistleHedgehog.this, CURIOSITY),
					Life.trait(ThistleHedgehog.this, CAUTION), remembered ? outing.visits() : 0, friendship.trust());
			patience = ThistlePouch.waitFor(Life.trait(ThistleHedgehog.this, PATIENCE), friendship.familiarity());
			getNavigation().stop();
		}

		@Override public boolean canContinueToUse() {
			return !finished && level() instanceof ServerLevel l && pouch == outing && fresh(l.getGameTime())
				&& l.getGameTime() - began <= patience + duration + 60 && truster() == visitor && possible(visitor)
				&& (visitor.isShiftKeyDown() || !joined && outing.left() && outing.known(field.spot(), field.plant()))
				&& field.present(l, ThistleHedgehog.this, visitor);
		}

		@Override public void tick() {
			if (!(level() instanceof ServerLevel l) || !canContinueToUse()) { finished = true; return; }
			long now = l.getGameTime();
			var at = field.spot().pos();
			getLookControl().setLookAt(at.getX() + .5, at.getY() + .14, at.getZ() + .5, 27, 19);
			var edge = field.edge();
			if (distanceToSqr(edge) > .24) {
				if (arrived || now - began > 76 || !field.safe(l, ThistleHedgehog.this)) { finished = true; return; }
				getMoveControl().setWantedPosition(edge.x, edge.y, edge.z, .83);
				return;
			}
			arrived = true;
			if (!visitor.isShiftKeyDown()) {
				if (!outing.known(field.spot(), field.plant()) || now - began > patience) { finished = true; return; }
				getLookControl().setLookAt(visitor, 31, 22);
				if (!asked) {
					asked = true;
					signal(ThistlePose.CALL, patience);
					playSound(SoundEvents.FOX_SNIFF, .45F, 1.53F);
					Aside.to(visitor, ThistleHedgehog.this, getName().getString(),
							"The same patch as last time. A nose swings back towards you. Crouch to look together.", true);
				}
				return;
			}
			if (!joined) {
				joined = true;
				started = now;
				signal(ThistlePose.SEARCH, duration);
				playSound(SoundEvents.FOX_SNIFF, .58F, 1.7F);
			}
			if (now - started < duration) return;
			if (!field.safe(l, ThistleHedgehog.this)) { finished = true; return; }
			pouch = outing.show(field.spot(), field.plant());
			awaySince = -1;
			if (pouch == outing) { finished = true; return; }
			String memory = subject(field.plant());
			Life.remember(ThistleHedgehog.this, visitor, LifeHistory.Event.SHARED, memory);
			Life.remember(visitor, ThistleHedgehog.this, LifeHistory.Event.SHARED, memory);
			getLookControl().setLookAt(visitor, 27, 22);
			signal(ThistlePose.FOUND, 33);
			playSound(SoundEvents.FOX_SNIFF, .5F, 1.88F);
			Aside.to(visitor, ThistleHedgehog.this, getName().getString(), pouch.visits() == 1 ?
					"One paw pats the earth. The plant is still there." :
					"A much quicker search this time. One ear turns your way.", true);
			finished = true;
		}
		@Override public void stop() {
			guiding = false;
			if (pouch == outing || curled()) entityData.set(FORAGE, 0L);
			nextOffer = level().getGameTime() + (asked && !joined ? 600 : 47);
			field = null;
			visitor = null;
			outing = null;
		}
	}

	/** Curled up: it doesn't move, look about or jump until it uncurls. */
	private final class Curled extends Goal {
		Curled() {
			setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return curled();
		}

		@Override
		public void start() {
			getNavigation().stop();
		}

		@Override
		public void tick() {
			setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
		}
	}

	/** Trusting someone, it potters along after them. */
	private final class FollowTruster extends Goal {
		private @Nullable Player player;

		FollowTruster() {
			setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			player = truster();
			return player != null && !isTame() && !isBaby() && distanceTo(player) > HedgehogRules.FOLLOW_FAR && distanceTo(player) < 24;
		}

		@Override
		public boolean canContinueToUse() {
			return player != null && truster() == player && distanceTo(player) > HedgehogRules.FOLLOW_NEAR && distanceTo(player) < 24;
		}

		@Override
		public void stop() {
			player = null;
			getNavigation().stop();
		}

		@Override
		public void tick() {
			if (player == null) {
				return;
			}
			getLookControl().setLookAt(player, 30, 30);
			if (tickCount % 10 == 0) {
				getNavigation().moveTo(player, 1.15);
			}
		}
	}
}
