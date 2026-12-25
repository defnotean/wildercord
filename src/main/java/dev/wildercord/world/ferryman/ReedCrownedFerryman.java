package dev.wildercord.world.ferryman;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField.Height;
import dev.wildercord.lore.LoreJournal;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static dev.wildercord.world.ferryman.FerrymanRules.*;

/** A deliberately challenged, moored guardian. Every impact is one server event following a fixed tell. */
public final class ReedCrownedFerryman extends PathfinderMob implements Enemy {
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Float> AIM = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> MARK_X = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> MARK_Z = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> ACROSS = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> SECOND = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> MARK_X2 = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> MARK_Z2 = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> PAIRED = SynchedEntityData.defineId(ReedCrownedFerryman.class, EntityDataSerializers.BOOLEAN);
	private final ServerBossEvent bar = new ServerBossEvent(getUUID(), getType().getDescription(), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos mooring, bell;
	private UUID lockedTarget;
	private final Set<UUID> contributors = new LinkedHashSet<>(), announced = new HashSet<>();
	private boolean active, impacted;
	private int completed, quiet;
	private long readyAt;

	public ReedCrownedFerryman(EntityType<? extends ReedCrownedFerryman> type, Level level) {
		super(type, level); setPersistenceRequired(); setNoGravity(true); xpReward = 0;
	}
	public static AttributeSupplier.Builder createAttributes() {
		return createMobAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 5)
			.add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 1);
	}
	@Override protected void registerGoals() {}
	@Override public boolean canBreatheUnderwater() { return true; }
	@Override public boolean isPushable() { return false; }
	@Override protected void doPush(Entity other) {}
	@Override public boolean removeWhenFarAway(double distance) { return false; }
	@Override protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b); b.define(MOVE, IDLE); b.define(BEGAN, 0L); b.define(AIM, 0F);
		b.define(MARK_X, 0F); b.define(MARK_Z, 0F); b.define(ACROSS, false); b.define(SECOND, false);
		b.define(MARK_X2, 0F); b.define(MARK_Z2, 0F); b.define(PAIRED, false);
	}
	public int move() { return entityData.get(MOVE); }
	public float elapsed(float partial) { return level().getGameTime() - entityData.get(BEGAN) + partial; }
	public float aim() { return entityData.get(AIM); }
	public float markX() { return entityData.get(MARK_X); }
	public float markZ() { return entityData.get(MARK_Z); }
	public float markX2() { return entityData.get(MARK_X2); }
	public float markZ2() { return entityData.get(MARK_Z2); }
	public boolean pairedMark() { return entityData.get(PAIRED); }
	public boolean acrossX() { return entityData.get(ACROSS); }
	public boolean secondPhase() { return entityData.get(SECOND); }
	public boolean active() { return active; }
	public BlockPos mooring() { return mooring; }
	public boolean belongsTo(BlockPos pos) { return pos.equals(bell); }
	public void bind(BlockPos at, BlockPos source) { mooring = at.immutable(); bell = source.immutable(); hold(); }
	private void hold() {
		if (mooring == null) return;
		var at = Vec3.atBottomCenterOf(mooring); setPos(at); setDeltaMovement(Vec3.ZERO); getNavigation().stop();
	}
	private boolean eligible(ServerPlayer player) {
		if (mooring == null || player.level() != level() || !player.isAlive() || player.isCreative() || player.isSpectator()) return false;
		var d = player.position().subtract(Vec3.atBottomCenterOf(mooring)); return within(d.x, d.y, d.z);
	}
	public boolean challenge(ServerPlayer player) {
		if (active || !isAlive() || !eligible(player)) return false;
		active = true; quiet = completed = 0; contributors.clear(); retire(); entityData.set(SECOND, false);
		bar.setColor(BossEvent.BossBarColor.GREEN); readyAt = level().getGameTime() + START; setHealth(getMaxHealth()); return true;
	}
	private void retire() { entityData.set(MOVE, IDLE); announced.clear(); lockedTarget = null; }
	private void rest() {
		retire(); active = false; quiet = completed = 0; contributors.clear(); entityData.set(SECOND, false);
		bar.removeAllPlayers(); setHealth(getMaxHealth());
	}
	@Override protected void customServerAiStep(ServerLevel server) {
		super.customServerAiStep(server); if (!isAlive()) return; hold();
		if (bell != null && server.getBlockEntity(bell) instanceof CrossingBellEntity crossing && crossing.slain()) { discard(); return; }
		if (!active) return;
		if (server.getDifficulty() == Difficulty.PEACEFUL || !dev.wildercord.aura.world.Guardians.enabled()) { rest(); return; }
		var players = server.players().stream().filter(this::eligible).limit(MAX_CHALLENGERS).toList();
		for (var old : List.copyOf(bar.getPlayers())) if (!players.contains(old)) bar.removePlayer(old);
		for (var player : players) bar.addPlayer(player);
		bar.setProgress(getHealth() / getMaxHealth());
		if (players.isEmpty()) {
			retire(); if (++quiet >= QUIET_RESET) rest(); return;
		}
		quiet = 0;
		long now = server.getGameTime();
		if (move() != IDLE) {
			if (impacted) {
				if (elapsed(0) >= tell(move()) + recovery(move())) { retire(); readyAt = now; }
				return;
			}
			// A group keeps the announced impact alive: it re-aims at the nearest warned challenger and
			// is called off only when no warned challenger remains on the crossing.
			var target = nearestAnnounced(players);
			if (target == null) { retire(); readyAt = now + RETIRE; return; }
			lockedTarget = target.getUUID();
			if (elapsed(0) >= tell(move())) { impact(server, players); return; }
		} else if (now >= readyAt) begin(server, players);
	}
	/** The nearest still-eligible player among those the current tell was announced against. */
	private ServerPlayer nearestAnnounced(List<ServerPlayer> players) {
		return players.stream().filter(p -> announced.contains(p.getUUID()))
			.min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(null);
	}
	private void begin(ServerLevel server, List<ServerPlayer> players) {
		impacted = false;
		var target = players.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElseThrow();
		boolean second = second(getHealth(), getMaxHealth());
		if (second && !secondPhase()) { completed = 0; entityData.set(SECOND, true); bar.setColor(BossEvent.BossBarColor.YELLOW); }
		int move = nextMove(completed, secondPhase());
		var d = target.position().subtract(position());
		entityData.set(AIM, (float)Math.atan2(d.x, d.z));
		entityData.set(MARK_X, (float)Math.clamp(d.x, -ARENA + ANCHOR_RADIUS, ARENA - ANCHOR_RADIUS));
		entityData.set(MARK_Z, (float)Math.clamp(d.z, -ARENA + ANCHOR_RADIUS, ARENA - ANCHOR_RADIUS));
		// Phase two anchors two oarsmen at once when a group holds the crossing.
		boolean paired = move == ANCHOR && secondPhase() && pairedAnchor(players.size());
		if (paired) {
			var secondD = players.stream().sorted(Comparator.comparingDouble(p -> p.distanceToSqr(this))).skip(1).findFirst()
				.orElse(target).position().subtract(position());
			entityData.set(MARK_X2, (float)Math.clamp(secondD.x, -ARENA + ANCHOR_RADIUS, ARENA - ANCHOR_RADIUS));
			entityData.set(MARK_Z2, (float)Math.clamp(secondD.z, -ARENA + ANCHOR_RADIUS, ARENA - ANCHOR_RADIUS));
		} else {
			entityData.set(MARK_X2, entityData.get(MARK_X)); entityData.set(MARK_Z2, entityData.get(MARK_Z));
		}
		entityData.set(PAIRED, paired);
		entityData.set(ACROSS, secondPhase() && (completed / 3) % 2 == 0);
		entityData.set(BEGAN, server.getGameTime()); entityData.set(MOVE, move);
		setYRot((float)-Math.toDegrees(aim())); setYHeadRot(getYRot()); yBodyRot = getYRot();
		lockedTarget = target.getUUID(); announced.clear(); for (var player : players) announced.add(player.getUUID());
		bar.setName(Component.translatable("boss.wildercord.ferryman.status", getType().getDescription(), Component.translatable("boss.wildercord.ferryman." + key(move))));
		server.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1, move == WAKE ? .55F : .9F);
		announce(server,false);
	}
	private void announce(ServerLevel level,boolean hit) {
		var at=position();
		int time=hit?7:tell(move())+1, tint=0x80DBC4;
		switch (move()) {
			case SWEEP -> Omen.SURGE.fan(level,at,new Vec3(Math.sin(aim()),0,Math.cos(aim())),0,SWEEP_REACH,
				Math.toDegrees(SWEEP_HALF_ANGLE),Height.FULL,tint,time,hit);
			case ANCHOR -> {
				Omen.CHAIN.field(level,at.add(markX(),0,markZ()),0,ANCHOR_RADIUS,Height.FULL,tint,time,hit);
				if(pairedMark())Omen.CHAIN.field(level,at.add(markX2(),0,markZ2()),0,ANCHOR_RADIUS,Height.FULL,tint,time,hit);
			}
			case WAKE -> {
				var across=acrossX()?new Vec3(1,0,0):new Vec3(0,0,1);
				var outward=new Vec3(-across.z,0,across.x);
				for(int side:new int[]{-1,1}) {
					var bank=at.add(outward.scale(side*(ARENA+SAFE_HALF_WIDTH)*.5));
					Omen.TIDE.path(level,bank.subtract(across.scale(ARENA)),bank.add(across.scale(ARENA)),
						(ARENA-SAFE_HALF_WIDTH)*.5,Height.FULL,tint,time,hit);
				}
			}
		}
	}

	private void impact(ServerLevel server, List<ServerPlayer> players) {
		announce(server,true);
		int move = move();
		for (var player : players) {
			var d = player.position().subtract(position());
			if (!announced.contains(player.getUUID()) || !hits(move, d.x, d.y, d.z, aim(), markX(), markZ(), markX2(), markZ2(), pairedMark(), acrossX())) continue;
			if (player.hurtServer(server, damageSources().mobAttack(this), damage(move)) && move == ANCHOR) {
				var pull = position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(.35);
				player.push(pull.x, .08, pull.z); player.needsSync = true;
			}
		}
		server.playSound(null, blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.5F, .65F);
		completed++; impacted = true; announced.clear();
		bar.setName(getType().getDescription());
	}
	@Override public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
		if (!active || !(source.getEntity() instanceof ServerPlayer player) || !eligible(player) || !(amount > 0)) return false;
		// Record before a lethal hit invokes die; failed damage is removed afterwards unless already earned.
		boolean had = contributors.contains(player.getUUID());
		if (contributors.size() < MAX_CHALLENGERS) contributors.add(player.getUUID());
		boolean accepted = super.hurtServer(server, source, amount);
		if (!accepted && !had) contributors.remove(player.getUUID());
		return accepted;
	}
	@Override public void die(DamageSource source) {
		retire(); bar.removeAllPlayers();
		if (level() instanceof ServerLevel server && bell != null && server.getBlockEntity(bell) instanceof CrossingBellEntity crossing && crossing.complete(getUUID())) {
			var methods = dev.wildercord.aura.BreathingMethods.BUILT_IN;
			for (var player : server.players()) if (contributors.contains(player.getUUID()) && eligible(player)) {
				var compass = new ItemStack(Items.COMPASS);
				compass.set(DataComponents.CUSTOM_NAME, Component.translatable("item.wildercord.crossing_compass"));
				compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(server.dimension(), bell)), false));
				giveOrDrop(player, compass);
				giveOrDrop(player, new ItemStack(dev.wildercord.aura.world.AuraWorld.AURA_SHARD, 2));
				if (sharedVictory(contributors.size())) {
					// A crossing kept by more than one pair of hands shares its second count.
					giveOrDrop(player, new ItemStack(dev.wildercord.aura.world.AuraWorld.AURA_SHARD));
					player.sendSystemMessage(Component.translatable("message.wildercord.ferryman.shared"), true);
				}
				giveOrDrop(player, new ItemStack(dev.wildercord.content.WildercordItems.MANA_CRYSTAL, 2));
				giveOrDrop(player, new ItemStack(dev.wildercord.content.WildercordItems.TORN_PAGE, 1));
				giveOrDrop(player, new ItemStack(dev.wildercord.content.Reagents.WILDBLOOM_PETAL, 3));
				if (!methods.isEmpty()) {
					var method = methods.get(server.getRandom().nextInt(methods.size()));
					giveOrDrop(player, dev.wildercord.aura.world.ManualPageItem.of(dev.wildercord.aura.world.AuraWorld.MANUAL_PAGE, method.id()));
				}
				player.giveExperiencePoints(180); LoreJournal.record(player, "learned:last_crossing", true);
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
		if (mooring != null) out.store("mooring", BlockPos.CODEC, mooring);
		if (bell != null) out.store("crossing_bell", BlockPos.CODEC, bell);
	}
	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in); mooring = in.read("mooring", BlockPos.CODEC).orElse(null); bell = in.read("crossing_bell", BlockPos.CODEC).orElse(null);
		// A reload requires another deliberate ring. A saved mid-tell attack cannot become an invisible impact.
		if (getHealth()>0) rest(); else { retire(); active=false; }
		hold();
	}
}
