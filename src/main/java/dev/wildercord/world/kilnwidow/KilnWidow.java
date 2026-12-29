package dev.wildercord.world.kilnwidow;

import dev.wildercord.aura.world.ShrineSound;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.lore.LoreJournal;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;

import static dev.wildercord.world.kilnwidow.KilnWidowRules.*;

/** An opt-in, plinth-anchored ceramic kiln guardian in the Emberwood Kiln Court. Every impact follows a fixed tell. */
public final class KilnWidow extends PathfinderMob implements Enemy {
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(KilnWidow.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(KilnWidow.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Float> AIM = SynchedEntityData.defineId(KilnWidow.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> SECOND = SynchedEntityData.defineId(KilnWidow.class, EntityDataSerializers.BOOLEAN);
	private final ServerBossEvent bar = new ServerBossEvent(getUUID(), getType().getDescription(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos plinth, heartstone;
	private UUID lockedTarget;
	private final Set<UUID> contributors = new LinkedHashSet<>(), announced = new HashSet<>();
	private boolean active;
	private EncounterExchange exchange;
	private int completed, quiet;
	private long readyAt;
	private long nextRattle;
	private static final ShrineSound SOUND = ShrineSound.WIDOW;

	public KilnWidow(EntityType<? extends KilnWidow> type, Level level) {
		super(type, level);
		setPersistenceRequired();
		setNoGravity(true);
		xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		SOUND.prepare();
		return createMobAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 5)
			.add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 1);
	}

	@Override protected void registerGoals() {}
	@Override public boolean isPushable() { return false; }
	@Override protected void doPush(Entity other) {}
	@Override public boolean removeWhenFarAway(double distance) { return false; }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(MOVE, IDLE); b.define(BEGAN, 0L); b.define(AIM, 0F);
		b.define(SECOND, false);
	}

	public int move() { return entityData.get(MOVE); }
	public int activeMove() { return move(); }
	public long moveBeganAt() { return entityData.get(BEGAN); }
	public float elapsed(float partial) { return level().getGameTime() - entityData.get(BEGAN) + partial; }
	public float aim() { return entityData.get(AIM); }
	public float aimRadians() { return aim(); }
	public boolean secondPhase() { return entityData.get(SECOND); }
	public boolean isSecondPhase() { return secondPhase(); }
	public boolean active() { return active; }
	public BlockPos plinth() { return plinth; }
	public BlockPos heartstonePos() { return heartstone; }
	public boolean belongsTo(BlockPos pos) { return pos.equals(heartstone); }

	public void bind(BlockPos at, BlockPos source) {
		plinth = at.immutable();
		heartstone = source.immutable();
		hold();
	}

	private void hold() {
		if (plinth == null) return;
		var at = Vec3.atBottomCenterOf(plinth.above());
		setPos(at);
		setDeltaMovement(Vec3.ZERO);
		getNavigation().stop();
	}

	private boolean eligible(ServerPlayer player) {
		if (plinth == null || player.level() != level() || !player.isAlive() || player.isCreative() || player.isSpectator()) return false;
		var d = player.position().subtract(Vec3.atBottomCenterOf(plinth.above()));
		return within(d.x, d.y, d.z);
	}

	public boolean challenge(ServerPlayer player) {
		if (active || !isAlive() || !eligible(player)) return false;
		active = true;
		quiet = completed = 0;
		contributors.clear();
		retire();
		entityData.set(SECOND, false);
		bar.setColor(BossEvent.BossBarColor.RED);
		readyAt = level().getGameTime() + START;
		setHealth(getMaxHealth());
		return true;
	}

	private void retire() {
		entityData.set(MOVE, IDLE);
		announced.clear();
		lockedTarget = null;
		exchange = null;
		bar.setName(getType().getDescription());
	}

	private void rest() {
		retire();
		active = false;
		quiet = completed = 0;
		contributors.clear();
		entityData.set(SECOND, false);
		bar.removeAllPlayers();
		setHealth(getMaxHealth());
	}

	@Override protected void customServerAiStep(ServerLevel server) {
		super.customServerAiStep(server);
		if (!isAlive()) return;
		hold();
		if (heartstone != null && server.getBlockEntity(heartstone) instanceof KilnHeartstoneEntity entity && entity.slain()) {
			discard();
			return;
		}
		if (!active) return;
		if (server.getDifficulty() == Difficulty.PEACEFUL || !dev.wildercord.aura.world.Guardians.enabled()) {
			rest();
			return;
		}
		var players = server.players().stream().filter(this::eligible).limit(MAX_CHALLENGERS).toList();
		for (var old : List.copyOf(bar.getPlayers())) if (!players.contains(old)) bar.removePlayer(old);
		for (var player : players) bar.addPlayer(player);
		bar.setProgress(getHealth() / getMaxHealth());
		if (players.isEmpty()) {
			retire();
			if (++quiet >= QUIET_RESET) rest();
			return;
		}
		quiet = 0;
		long now = server.getGameTime();
		if (move() != IDLE) {
			if (exchange == null || elapsed(0) >= exchange.pattern().duration()) {
				retire();
				readyAt = now;
				return;
			}
			if (lockedTarget == null) return; // recovery
			var target = players.stream().filter(p -> p.getUUID().equals(lockedTarget)).findFirst().orElse(null);
			if (target == null) { retire(); readyAt = now + RETIRE; return; }
			var hit = exchange.advance(server, this, target, (long) elapsed(0));
			if (hit != null) impact(server, players, hit);
		} else if (now >= readyAt) begin(server, players, IDLE);
	}

	void begin(ServerLevel server, List<ServerPlayer> players, int requested) {
		var target = players.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElseThrow();
		boolean second = second(getHealth(), getMaxHealth());
		if (second && !secondPhase()) {
			completed = 0;
			entityData.set(SECOND, true);
			bar.setColor(BossEvent.BossBarColor.YELLOW);
		}
		int move = requested == IDLE ? nextMove(completed, secondPhase()) : requested;
		var plan = Objects.requireNonNull(Firing.of(move, secondPhase()));
		var d = target.position().subtract(position());
		entityData.set(AIM, (float) Math.atan2(d.x, d.z));
		entityData.set(BEGAN, server.getGameTime());
		entityData.set(MOVE, move);
		setYRot((float) -Math.toDegrees(aim()));
		setYHeadRot(getYRot());
		yBodyRot = getYRot();
		lockedTarget = target.getUUID();
		announced.clear();
		for (var player : players) announced.add(player.getUUID());
		bar.setName(Component.translatable("boss.wildercord.kiln_widow.status", getType().getDescription(), Component.translatable("boss.wildercord.kiln_widow." + key(move))));
		exchange = new EncounterExchange(plan, server, this, target, position(), ARENA, 0xFFB359);
		SOUND.open(server, this, aim(), plan);
	}

	private void impact(ServerLevel server, List<ServerPlayer> players, EncounterExchange.Contact hit) {
		SOUND.release(server, this, aim(), exchange.pattern(), hit);
		boolean heard = false;
		for (var player : players) {
			if (!announced.contains(player.getUUID()) || !hit.hits(player)) continue;
			if (player.hurtServer(server, damageSources().mobAttack(this), hit.damage(damage(move())))) {
				hit.impact(this, player);
				if (!heard) SOUND.received(server, this, player, hit);
				heard = true;
			}
		}
		if (hit.index() + 1 == exchange.pattern().beats().size()) {
			completed++;
			lockedTarget = null;
			announced.clear();
			bar.setName(getType().getDescription());
		}
	}

	@Override public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
		if (!active || !(source.getEntity() instanceof ServerPlayer player) || !eligible(player) || !(amount > 0)) return false;
		boolean had = contributors.contains(player.getUUID());
		if (contributors.size() < MAX_CHALLENGERS) contributors.add(player.getUUID());
		boolean accepted = super.hurtServer(server, source, amount);
		if (!accepted && !had) contributors.remove(player.getUUID());
		if (accepted && isAlive() && server.getGameTime() >= nextRattle) {
			nextRattle = server.getGameTime() + 10;
			SOUND.react(server, this, false);
		}
		return accepted;
	}

	@Override protected SoundEvent getHurtSound(DamageSource source) { return null; }
	@Override protected SoundEvent getDeathSound() { return null; }

	@Override public void die(DamageSource source) {
		if (!dead && level() instanceof ServerLevel server) SOUND.react(server, this, true);
		retire();
		bar.removeAllPlayers();
		if (level() instanceof ServerLevel server && heartstone != null && server.getBlockEntity(heartstone) instanceof KilnHeartstoneEntity entity && entity.complete(getUUID())) {
			var methods = dev.wildercord.aura.BreathingMethods.BUILT_IN;
			for (var player : server.players()) if (contributors.contains(player.getUUID()) && eligible(player)) {
				var compass = KilnWidowContent.compassTo(server, heartstone);
				giveOrDrop(player, compass);
				giveOrDrop(player, new ItemStack(dev.wildercord.aura.world.AuraWorld.AURA_SHARD, 2));
				giveOrDrop(player, new ItemStack(dev.wildercord.content.WildercordItems.MANA_CRYSTAL, 2));
				giveOrDrop(player, new ItemStack(dev.wildercord.content.WildercordItems.TORN_PAGE, 1));
				giveOrDrop(player, new ItemStack(dev.wildercord.content.Reagents.CINDER_ASH, 3));
				if (!methods.isEmpty()) {
					var method = methods.get(server.getRandom().nextInt(methods.size()));
					giveOrDrop(player, dev.wildercord.aura.world.ManualPageItem.of(dev.wildercord.aura.world.AuraWorld.MANUAL_PAGE, method.id()));
				}
				player.giveExperiencePoints(180);
				LoreJournal.record(player, "learned:kiln_widow", true);
			}
		}
		super.die(source);
	}
	private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) dev.wildercord.compat.McEntities.drop(player, stack, false);
	}

	@Override public void remove(RemovalReason reason) { bar.removeAllPlayers(); super.remove(reason); }
	@Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bar.removePlayer(player); }

	@Override protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		if (plinth != null) out.store("plinth", BlockPos.CODEC, plinth);
		if (heartstone != null) out.store("kiln_heartstone", BlockPos.CODEC, heartstone);
	}

	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		plinth = in.read("plinth", BlockPos.CODEC).orElse(null);
		heartstone = in.read("kiln_heartstone", BlockPos.CODEC).orElse(null);
		if (getHealth() > 0) rest(); else { retire(); active = false; }
		hold();
	}
}
