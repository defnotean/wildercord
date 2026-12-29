package dev.wildercord.ocean;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.util.EnumSet;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Pearl-Pup (Lantern Seal): tameable spotted amphibious pup carrying a glowing forehead pearl lure
 * that illuminates dark waters and sniffs out sunken treasure chests and barrels for its owner.
 */
public class PearlPup extends TamableAnimal {
	private static final EntityDataAccessor<Long> SCENT = SynchedEntityData.defineId(PearlPup.class, EntityDataSerializers.LONG);
	private static final AttachmentType<Scan> SCAN = AttachmentRegistry.create(Wildercord.id("pearl_pup_search"), b -> {});
	private static final class Scan {
		long last = -1;
		int used;
		boolean available(long now) {
			if (now != last) {
				last = now;
				used = 0;
			}
			if (used >= 2) return false;
			used++;
			return true;
		}
	}
	private int sniffTimer = 60;
	private PearlCourse course = PearlCourse.EMPTY;
	private PearlCourse.@Nullable Mark lead;
	private boolean resume;
	private long callUntil;

	public PearlPup(EntityType<? extends PearlPup> type, Level level) {
		super(type, level);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.75F, 1.0F, false);
		setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, OceanRules.PEARL_PUP_WILD_HP)
			.add(Attributes.MOVEMENT_SPEED, 0.28);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(SCENT, 0L);
	}

	public boolean isSniffing() {
		long cue = entityData.get(SCENT);
		long age = level().getGameTime() - ((cue >>> 2) - 1);
		return cue > 0 && age >= 0 && age < PearlCourse.WINDOW && isAlive() && isTame()
			&& !isNoAi() && !isInSittingPose();
	}

	public float lure(float partial) {
		return isSniffing() ? PearlCourse.pulse(entityData.get(SCENT), level().getGameTime(), partial) : 0;
	}

	@Override
	public boolean shouldTryTeleportToOwner() {
		return false;
	}

	/** Even a direct vanilla recall asks the follow goal for an earlier
	 * route. Never put the animal into an untested block by the keeper. */
	@Override
	public void tryToTeleportToOwner() {
		if (level() instanceof ServerLevel server && freeToFollow(getOwner())) callUntil = server.getGameTime() + 25;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		goalSelector.addGoal(2, new SwimFollowOwnerGoal(this, 1.15, 7.0F, 2.5F));
		goalSelector.addGoal(3, new FollowScent());
		goalSelector.addGoal(6, new RandomStrollGoal(this, 0.9, 60));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
	}

	/** Amphibious-safe follow-owner goal (vanilla FollowOwnerGoal rejects AmphibiousPathNavigation). */
	private static final class SwimFollowOwnerGoal extends Goal {
		private final PearlPup pup;
		private final double speedModifier;
		private final float startDistance;
		private final float stopDistance;
		private int timeToRecalcPath;
		private long retry;
		private @Nullable LivingEntity following;

		SwimFollowOwnerGoal(PearlPup pup, double speedModifier, float startDistance, float stopDistance) {
			this.pup = pup;
			this.speedModifier = speedModifier;
			this.startDistance = startDistance;
			this.stopDistance = stopDistance;
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity owner = pup.getOwner();
			long now = pup.level().getGameTime();
			float from = pup.callUntil > now ? stopDistance : startDistance;
			return pup.freeToFollow(owner) && now >= retry && pup.distanceToSqr(owner) >= (double) (from * from);
		}

		@Override
		public boolean canContinueToUse() {
			LivingEntity owner = pup.getOwner();
			return owner == following && pup.freeToFollow(owner) && !pup.getNavigation().isDone()
				&& pup.distanceToSqr(owner) > (double) (stopDistance * stopDistance);
		}

		@Override
		public void start() {
			following = pup.getOwner();
			pup.callUntil = 0;
			pup.getNavigation().stop();
			timeToRecalcPath = 0;
		}

		@Override
		public void stop() {
			following = null;
			pup.getNavigation().stop();
		}

		@Override
		public void tick() {
			LivingEntity owner = pup.getOwner();
			if (owner != following || !pup.freeToFollow(owner) || !(pup.level() instanceof ServerLevel level)) return;
			if (!PearlRoute.next(level, pup)) {
				pup.getNavigation().stop();
				retry = level.getGameTime() + 16;
				return;
			}
			pup.getLookControl().setLookAt(owner, 10.0F, pup.getMaxHeadXRot());
			if (--timeToRecalcPath <= 0) {
				timeToRecalcPath = adjustedTickDelay(10);
				if (!PearlRoute.travel(level, pup, owner.position(), speedModifier)) {
					pup.getNavigation().stop();
					retry = level.getGameTime() + 16;
				}
			}
		}
	}

	private boolean freeToFollow(@Nullable LivingEntity owner) {
		return isTame() && owner != null && owner.isAlive() && !owner.isRemoved()
			&& !owner.isSpectator() && owner.level() == level() && !isOrderedToSit()
			&& !isPassenger() && !isVehicle() && !isLeashed() && !isSleeping()
			&& hurtTime == 0 && getTarget() == null && !isOnFire() && !isInLava();
	}

	/** Lower priority than sit or follow, ahead of social and idle movement.
	 * The pup glances back for company at the find. It never opens the lid. */
	private final class FollowScent extends Goal {
		private int repath;
		FollowScent() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}
		@Override public boolean canUse() {
			var owner = getOwner();
			return lead != null && isSniffing() && freeToFollow(owner) && owner.getUUID().equals(course.keeper())
				&& distanceToSqr(owner) < 49 && level() instanceof ServerLevel level && live(level, lead);
		}
		@Override public boolean canContinueToUse() {
			return canUse();
		}
		@Override public void start() {
			getNavigation().stop();
			repath = 0;
		}
		@Override public void stop() {
			getNavigation().stop();
		}
		@Override public void tick() {
			var owner = getOwner();
			if (owner == null || lead == null || !(level() instanceof ServerLevel level)) return;
			Vec3 find = Vec3.atCenterOf(lead.at().pos());
			int age = (int)(level.getGameTime() - lead.when());
			int style = (int)(entityData.get(SCENT) & 3);
			boolean arrived = distanceToSqr(find) <= 4.0 && sees(PearlPup.this, lead.at().pos());
			if (arrived && age % 26 < 13) getLookControl().setLookAt(owner, 28, 24);
			else getLookControl().setLookAt(find.x, find.y, find.z, 24, 21);
			if (arrived || age < PearlCourse.waitTicks(style) || !PearlRoute.next(level, PearlPup.this)) {
				getNavigation().stop();
				return;
			}
			if (--repath <= 0) {
				repath = adjustedTickDelay(16);
				if (!PearlRoute.travel(level, PearlPup.this, find, PearlCourse.approachSpeed(style, course.practice())))
					getNavigation().stop();
			}
		}
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new AmphibiousPathNavigation(this, level);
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
			setDeltaMovement(getDeltaMovement().scale(0.9));
		} else {
			super.travel(input);
		}
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(OceanItems.KELP_WRAPPED_SASHIMI);
	}

	@Override
	protected void applyTamingSideEffects() {
		super.applyTamingSideEffects();
		if (getAttribute(Attributes.MAX_HEALTH) != null) {
			getAttribute(Attributes.MAX_HEALTH).setBaseValue(isTame() ? OceanRules.PEARL_PUP_TAMED_HP : OceanRules.PEARL_PUP_WILD_HP);
			setHealth(getMaxHealth());
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (!isTame() && isFood(held)) {
			if (!level().isClientSide()) {
				if (!player.getAbilities().instabuild) held.shrink(1);
				if (random.nextInt(2) == 0) {
					tame(player);
					setPersistenceRequired();
					navigation.stop();
					level().broadcastEntityEvent(this, (byte) 7);
				} else {
					level().broadcastEntityEvent(this, (byte) 6);
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (isTame() && isOwnedBy(player)) {
			if (isFood(held) && getHealth() < getMaxHealth()) {
				if (!level().isClientSide()) {
					if (!player.getAbilities().instabuild) held.shrink(1);
					heal(6.0f);
					level().broadcastEntityEvent(this, (byte) 7);
				}
				return InteractionResult.SUCCESS;
			}
			if (!level().isClientSide()) {
				setOrderedToSit(!isOrderedToSit());
				if (isOrderedToSit()) endSignal();
				navigation.stop();
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	private UUID keeperId() {
		var owner = getOwnerReference();
		return isTame() && owner != null ? owner.getUUID() : PearlCourse.NONE;
	}

	PearlCourse course() {
		return course.forKeeper(keeperId());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		var own = course();
		if (!own.marks().isEmpty()) out.store("PearlCourse", PearlCourse.CODEC, own);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		course = in.read("PearlCourse", PearlCourse.CODEC).orElse(PearlCourse.EMPTY).forKeeper(keeperId());
		endSignal();
		sniffTimer = 60;
		resume = !course.marks().isEmpty();
	}

	private void endSignal() {
		lead = null;
		if (entityData.get(SCENT) != 0) entityData.set(SCENT, 0L);
	}

	private void signal(ServerPlayer p, PearlCourse.Mark mark, boolean announce) {
		lead = mark;
		int style = PearlCourse.manner(Life.trait(this, Temperament.Trait.CURIOSITY),
			Life.trait(this, Temperament.Trait.CAUTION), Life.toward(this, p.getUUID()).trust(), course.practice());
		entityData.set(SCENT, PearlCourse.cue(mark.when(), style));
		if (announce) p.connection.send(new ClientboundSoundPacket(
			BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.DOLPHIN_PLAY), SoundSource.NEUTRAL,
			getX(), getEyeY(), getZ(), 0.47F + 0.08F * style, 1.02F + style * 0.12F, random.nextLong()));
	}

	private static boolean live(ServerLevel level, PearlCourse.Mark mark) {
		if (!level.dimension().equals(mark.at().dimension())) return false;
		var at = mark.at().pos();
		if (!level.hasChunkAt(at) || !level.isInWorldBounds(at)) return false;
		var box = level.getBlockEntity(at);
		return box != null && !box.isRemoved()
			&& (mark.barrel() ? box instanceof BarrelBlockEntity : box instanceof ChestBlockEntity);
	}

	private static boolean sees(LivingEntity observer, BlockPos at) {
		var hit = observer.level().clip(new ClipContext(observer.getEyePosition(), Vec3.atCenterOf(at),
			ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, observer));
		return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(at);
	}

	private void foundTogether(ServerLevel level, ServerPlayer p, long now) {
		for (var mark : course.marks()) {
			if (mark.shared() || !mark.fresh(now) || !mark.at().dimension().equals(level.dimension())) continue;
			var at = mark.at().pos();
			var centre = Vec3.atCenterOf(at);
			if (distanceToSqr(centre) > 6.25 || p.distanceToSqr(centre) > 20.25 || !live(level, mark)
					|| !hasLineOfSight(p) || !sees(this, at) || !sees(p, at)) continue;
			boolean first = course.practice() == 0 && Life.history(this).last(p.getUUID(), LifeHistory.Event.FIRST_SUCCESS) == null;
			course = course.shared(mark, now);
			String which = mark.barrel() ? "pearl_barrel" : "pearl_chest";
			Life.remember(this, p, first ? LifeHistory.Event.FIRST_SUCCESS : LifeHistory.Event.SHARED, which);
			Life.remember(p, this, LifeHistory.Event.SHARED, which);
			level.sendParticles(p, ParticleTypes.GLOW, false, false, at.getX() + 0.5, at.getY() + 1.05,
				at.getZ() + 0.5, 6, 0.15, 0.14, 0.15, 0.02);
			return;
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel server) {
		super.customServerAiStep(server);
		var owned = course();
		if (owned != course) {
			course = owned;
			callUntil = 0;
			endSignal();
			resume = false;
			sniffTimer = 60;
		}
		if (!(getOwner() instanceof ServerPlayer p) || !freeToFollow(p) || !p.getUUID().equals(course.keeper())
				|| server.getPlayerByUUID(course.keeper()) != p || p.distanceToSqr(this) > 256) {
			endSignal();
			return;
		}
		long now = server.getGameTime();
		if (resume) {
			// Only the unexpired portion of a pending signal can play.
			// A reload does not replay the sound or restart the clock.
			resume = false;
			for (var mark : course.marks()) {
				if (mark.active(now) && live(server, mark) && inRange(mark)) {
					signal(p, mark, false);
					break;
				}
			}
		}
		if (!course.marks().isEmpty() && (tickCount + getId()) % 5 == 0) foundTogether(server, p, now);
		if (lead != null) {
			if (!lead.active(now) || !live(server, lead) || !inRange(lead)) {
				endSignal();
				return;
			}
			if ((now - lead.when()) % 8 == 0) {
				Vec3 to = Vec3.atCenterOf(lead.at().pos()).subtract(getEyePosition()).normalize();
				server.sendParticles(p, ParticleTypes.GLOW, false, false,
					getX() + to.x * 1.5, getEyeY() + to.y * 1.5, getZ() + to.z * 1.5,
					2, 0.1, 0.1, 0.1, 0.02);
			}
			return;
		}
		if (sniffTimer > 0 && --sniffTimer > 0) return;
		if (!server.getAttachedOrCreate(SCAN, Scan::new).available(now)) return;
		sniffTimer = OceanRules.PEARL_PUP_SNIFF_INTERVAL;
		PearlCourse next = sniff(server, now);
		if (next != course) {
			course = next;
			signal(p, course.marks().getFirst(), true);
		}
	}

	private boolean inRange(PearlCourse.Mark mark) {
		int radius = OceanRules.PEARL_PUP_SNIFF_RADIUS;
		return mark.at().pos().distSqr(blockPosition()) <= radius * radius;
	}

	/** Inspect only already resident block entities. A 36-block nose
	 * sometimes reaches three chunks over, depending on the local origin. */
	private PearlCourse sniff(ServerLevel server, long now) {
		BlockPos origin = blockPosition();
		int r = OceanRules.PEARL_PUP_SNIFF_RADIUS;
		GlobalPos best = null;
		boolean barrel = false;
		double bestDist = r * r;
		for (int x = (origin.getX() - r) >> 4; x <= (origin.getX() + r) >> 4; x++) {
			for (int z = (origin.getZ() - r) >> 4; z <= (origin.getZ() + r) >> 4; z++) {
				LevelChunk chunk = server.getChunkSource().getChunkNow(x, z);
				if (chunk == null) continue;
				for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
					BlockEntity be = entry.getValue();
					if (be.isRemoved() || !(be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity)) continue;
					double d = entry.getKey().distSqr(origin);
					if (d > bestDist || d == bestDist && best != null && best.pos().compareTo(entry.getKey()) <= 0) continue;
					var spot = GlobalPos.of(server.dimension(), entry.getKey().immutable());
					boolean cask = be instanceof BarrelBlockEntity;
					if (course.known(spot, cask, now)) continue;
					bestDist = d;
					best = spot;
					barrel = cask;
				}
			}
		}
		return best == null ? course : course.pickedUp(best, barrel, now);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		PearlPup pup = OceanEntities.PEARL_PUP.create(level, EntitySpawnReason.BREEDING);
		if (pup != null && isTame() && getOwner() instanceof Player owner) {
			pup.tame(owner);
		}
		return pup;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.DOLPHIN_AMBIENT;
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
