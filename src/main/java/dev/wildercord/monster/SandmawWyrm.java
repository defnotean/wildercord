package dev.wildercord.monster;

import dev.wildercord.aura.world.SandmawSound;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.LeapArc;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField.Height;
import net.minecraft.world.level.ClipContext;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.Targets;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.Runes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Sandmaw Wyrm: a great segmented worm of the deserts and badlands, the first of the biome elites (see
 * {@link EliteTier}), sand-hided and ring-mouthed. It lies under the sand and feels footsteps from far off, though barely
 * a sneak.
 *
 * <p>Under the sand it can't be struck; a furrow of sand trails it as it swims after its prey. Beneath them the ground
 * rumbles (step off it) and it bursts up, flinging all about; or, now and then, a furrow runs out at its prey from afar and
 * it breaches clean out along it, down across them, and lies beached a while after. Up, it never makes the same move twice
 * running (see {@link SandmawRules}): a crushing bite and its aftershock, a moving fan of grit, a lunge that swallows
 * whoever stands there, the sinkhole that drags everyone in toward its jaws, geysers sent up beneath its prey one after
 * another, a barrage of obsidian quills, shedding its plates, shearing with both mandibles and collapsing a shelf of sand.
 * Half beaten it lashes out, lifting the ground in two steps, and fights on roused.</p>
 *
 * <p>The move under way, when it began and how long its tell is are synced, and the client eases each move's pose in and out
 * ({@link #blend}); the old pose flags are still kept for the veil and the shadow.</p>
 */
public class SandmawWyrm extends EliteMonster {
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(SandmawWyrm.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> TELL = SynchedEntityData.defineId(SandmawWyrm.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(SandmawWyrm.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Boolean> ROUSED = SynchedEntityData.defineId(SandmawWyrm.class, EntityDataSerializers.BOOLEAN);
	// The bearing at the lip, the central ray and its elevation. Sent
	// once, so observers arriving during the second gout see the same aim.
	private static final EntityDataAccessor<org.joml.Vector3fc> GRIT =
		SynchedEntityData.defineId(SandmawWyrm.class, EntityDataSerializers.VECTOR3);
	private static final int MOVES = SandmawRules.SCREE + 1;
	private static final DustParticleOptions MAW = new DustParticleOptions(0xB0413E, 1.5F);
	private @Nullable EncounterExchange exchange;
	private @Nullable LeapArc arc;

	/** A geyser marked beneath someone, and when it goes up. */
	private record Geyser(Vec3 at, long when) {}

	private final MoveDeck deck = new MoveDeck(SandmawRules.MEMORY);
	private final Set<UUID> struck = new HashSet<>();
	private final List<Geyser> geysers = new ArrayList<>();
	private final float[] blend = new float[MOVES], blendO = new float[MOVES];
	private int left, down, up, rest, pressed, marked, gouts;
	private double hurtSinceRise, broke;
	private boolean lastBreach, again, roused;
	private long lastContactSound = Long.MIN_VALUE;
	private boolean gritLanded;
	private Vec3 dir = new Vec3(0, 0, 1), aim = new Vec3(0, 0, 1), spot = Vec3.ZERO, from = Vec3.ZERO, to = Vec3.ZERO;
	private @Nullable UUID swallowed;

	public SandmawWyrm(EntityType<? extends SandmawWyrm> type, Level level) {
		super(type, level, BossEvent.BossBarColor.YELLOW);
		this.xpReward = 30;
		setState(VEILED, true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		SandmawSound.prepare();
		EliteTier tier = SandmawRules.TIER;
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, tier.health)
			.add(Attributes.ARMOR, tier.armour)
			.add(Attributes.ARMOR_TOUGHNESS, tier.toughness)
			.add(Attributes.MOVEMENT_SPEED, 0.26)
			.add(Attributes.ATTACK_DAMAGE, tier.hit(6))
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	public EliteTier tier() {
		return SandmawRules.TIER;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(MOVE, SandmawRules.BURROW);
		builder.define(TELL, 0);
		builder.define(BEGAN, 0L);
		builder.define(ROUSED, false);
		builder.define(GRIT, new org.joml.Vector3f());
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public List<List<RuneDef>> runeboundSpells() {
		return List.of(List.of(Runes.RING, Runes.TREMOR), List.of(Runes.BOLT, Runes.BLIND), List.of(Runes.TOUCH, Runes.PUSH));
	}

	// ------------------------------------------------------------------ what the client sees

	/** The move under way (see {@link SandmawRules}). */
	public int move() {
		return entityData.get(MOVE);
	}

	public org.joml.Vector3fc gritBearing() {
		return entityData.get(GRIT);
	}

	static org.joml.Vector3fc gritBearing(Vec3 dir, Vec3 aim) {
		return new org.joml.Vector3f((float)Math.toDegrees(Math.atan2(-dir.x, dir.z)),
			(float)Math.toDegrees(Math.atan2(-aim.x, aim.z)),
			(float)Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance())));
	}

	/** How long the tell of the move under way was given. */
	public int tell() {
		return entityData.get(TELL);
	}

	/** Whether it has thrashed at half health and fights on roused. */
	public boolean roused() {
		return entityData.get(ROUSED);
	}

	/** Ticks since the move under way began. */
	public float since(float partial) {
		return (float) (level().getGameTime() - entityData.get(BEGAN)) + partial;
	}

	/** How far a move's pose has eased in on the client, 0 to 1. */
	public float blend(int move, float partial) {
		return move < 0 || move >= MOVES ? 0 : Mth.lerp(partial, blendO[move], blend[move]);
	}

	/** Whether it is under the sand right now, out of reach. */
	public boolean burrowed() {
		int move = move();
		long since = level().getGameTime() - entityData.get(BEGAN);
		return move == SandmawRules.BURROW || move == SandmawRules.RUMBLE
			|| move == SandmawRules.DIVE && since >= SandmawRules.DIVE_TICKS / 2
			|| move == SandmawRules.BREACH && since < tell();
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			int move = move();
			for (int i = 0; i < MOVES; i++) {
				blendO[i] = blend[i];
				blend[i] = Mth.approach(blend[i], i == move ? 1 : 0, 0.25F);
			}
			// Roused, the sand streams off it in a little storm of its own.
			if (roused() && !burrowed() && random.nextInt(2) == 0) {
				double a = random.nextDouble() * Math.PI * 2, r = 1 + random.nextDouble() * 2.5;
				level().addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
					getX() + Math.cos(a) * r, getY() + random.nextDouble() * getBbHeight(), getZ() + Math.sin(a) * r,
					-Math.sin(a) * 0.2, 0.02, Math.cos(a) * 0.2);
			}
		}
	}

	// ------------------------------------------------------------------ the hunt

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!isAlive()) {
			return;
		}
		LivingEntity target = getTarget();
		boolean hunting = target != null && target.isAlive() && Targets.canHarm(this, target)
			&& distanceTo(target) < SandmawRules.FEEL_RANGE * 2;
		if (!hunting && target != null) {
			setTarget(null);
			target = null;
		}
		if (left > 0) {
			left--;
		}
		if (tickCount % 20 == 0 && pressed > 0) {
			pressed--;
		}
		geysers(level);
		switch (move()) {
			case SandmawRules.BURROW -> burrow(level, target);
			case SandmawRules.RUMBLE -> rumble(level);
			case SandmawRules.ERUPT -> {
				hold();
				if (left == 0) {
					settle();
				}
			}
			case SandmawRules.DIVE -> diving(level);
			case SandmawRules.SLAM, SandmawRules.QUILLS, SandmawRules.SHEAR,
					SandmawRules.MOLT, SandmawRules.SCREE -> carapace(level,target);
			case SandmawRules.STUCK -> stuck(level);
			case SandmawRules.SPIT -> spit(level, target);
			case SandmawRules.GULP -> gulp(level, target);
			case SandmawRules.GULPED -> gulped(level);
			case SandmawRules.CHOKING -> choking(level);
			case SandmawRules.SINKHOLE -> sinkhole(level);
			case SandmawRules.GEYSER -> geyser(level, target);
			case SandmawRules.BREACH -> breach(level, target);
			case SandmawRules.BEACHED -> beached(level);
			case SandmawRules.THRASH -> thrash(level);
			default -> idle(level, target);
		}
		int move = move();
		if (!burrowed()) {
			up++;
		}
		long since = since();
		setState(VEILED, burrowed() || move == SandmawRules.DIVE);
		setState(WINDUP, move == SandmawRules.RUMBLE || telling(move, since));
		setState(GUARD, move == SandmawRules.ERUPT);
		setState(ACTING, !telling(move, since) && (move == SandmawRules.SLAM || move == SandmawRules.SPIT || move == SandmawRules.GULP
			|| move == SandmawRules.QUILLS || move == SandmawRules.BREACH));
		setState(ALT, move == SandmawRules.SPIT);
		setState(STUNNED, move == SandmawRules.STUCK || move == SandmawRules.CHOKING || move == SandmawRules.BEACHED);
	}

	/** Whether a move is still in its tell. */
	private boolean telling(int move, long since) {
		return since < tell() && (exchange!=null || move == SandmawRules.SPIT || move == SandmawRules.GULP
			|| move == SandmawRules.SINKHOLE || move == SandmawRules.GEYSER || move == SandmawRules.BREACH
			|| move == SandmawRules.THRASH);
	}

	private void pose(int move, int tell, int ticks) {
		exchange = null;
		arc = null;
		entityData.set(MOVE, move);
		entityData.set(TELL, tell);
		entityData.set(BEGAN, level().getGameTime());
		left = ticks;
		struck.clear();
		getNavigation().stop();
	}

	private long since() {
		return level().getGameTime() - entityData.get(BEGAN);
	}

	/** Between moves: a pause, quicker roused. */
	private void settle() {
		pose(SandmawRules.IDLE, 0, 0);
		rest = roused ? SandmawRules.ROUSED_REST : SandmawRules.REST;
	}

	/** Planted where it is. */
	private void hold() {
		getNavigation().stop();
		setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
	}

	private void face(Vec3 way) {
		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		setYRot(yaw);
		setYHeadRot(yaw);
		setYBodyRot(yaw);
	}

	/**
	 * Under the sand: feeling for footsteps, then swimming after them, a furrow of sand in its wake, to rise beneath; or, now and
	 * then, with its prey a way off, breaching out at them along a furrow instead.
	 */
	private void burrow(ServerLevel level, @Nullable LivingEntity target) {
		down++;
		if (target == null) {
			hold();
			if (tickCount % 10 == 0) {
				feel(level);
			}
			if (tickCount % 40 == 0) {
				sand(level, position(), 2, 0.4, 0.02);
			}
			return;
		}
		double across = target.position().subtract(position()).horizontalDistance();
		if (tickCount % 10 == 0 && SandmawRules.breaches(across, down, lastBreach, random.nextDouble())
			&& beginBreach(level, target, roused ? SandmawRules.ROUSED_BREACH_TELL : SandmawRules.BREACH_TELL, false)) {
			return;
		}
		if (SandmawRules.rises(across, down)) {
			lastBreach = false;
			warnRise(level);
			return;
		}
		if (getNavigation().isDone() || tickCount % 8 == 0) {
			getNavigation().moveTo(target, 1.4);
		}
		if (tickCount % 2 == 0) {
			sand(level, position(), 2, 0.3, 0.03);
			if (tickCount % 16 == 0 && getDeltaMovement().horizontalDistanceSqr() > .001)
				surface(level, position(), .35F, .85F);
		}
	}

	/** Whoever walks near enough, unless sneaking, it feels and hunts. */
	private void feel(ServerLevel level) {
		Player nearest = null;
		double best = Double.MAX_VALUE;
		for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(SandmawRules.FEEL_RANGE),
			p -> p.isAlive() && p.onGround() && Targets.canHarm(this, p))) {
			double distance = distanceTo(player);
			if (distance < best && SandmawRules.feels(distance, player.isShiftKeyDown())) {
				nearest = player;
				best = distance;
			}
		}
		if (nearest != null) {
			setTarget(nearest);
			down = 0;
		}
	}

	private void warnRise(ServerLevel level) {
		pose(SandmawRules.RUMBLE,SandmawRules.RUMBLE_TICKS,SandmawRules.RUMBLE_TICKS);
		sound(level, position().add(0,.12,0), "sandmaw_dig", 1.1F, .84F);
		Omen.DUNE.field(level,position(),0,SandmawRules.ERUPT_RADIUS+getBbWidth()/2,
			Height.FULL,0xffd98f,SandmawRules.RUMBLE_TICKS+1,false);
	}

	/** The ground rumbling where it is about to burst up: step off it. */
	private void rumble(ServerLevel level) {
		hold();
		sand(level, position(), 6, 0.8, 0.05);
		if (since() == 12) surface(level, position(), .84F, 1.12F);
		if (left == 0) {
			erupt(level);
		}
	}

	/** Bursting up out of the sand: all about it struck and flung. */
	private void erupt(ServerLevel level) {
		surfaced();
		pose(SandmawRules.ERUPT, 0, SandmawRules.ERUPT_TICKS);
		sand(level, position(), 40, 1.2, 0.25);
		sound(level, position().add(0,.17,0), "sandmaw_rise", 1.16F, .97F);
		double reach = SandmawRules.ERUPT_RADIUS + getBbWidth() / 2;
		Omen.DUNE.field(level,position(),0,reach,Height.FULL,0xffcd73,6,true);
		for (LivingEntity victim : prey(level, reach + 1)) {
			if (victim.position().subtract(position()).horizontalDistance() <= reach + victim.getBbWidth() / 2) {
				strike(level, victim, SandmawRules.ERUPT_DAMAGE, position(), 0.4, SandmawRules.ERUPT_LAUNCH);
			}
		}
	}

	/** Just come up: the count of how long and how hard it has been up starts again. */
	private void surfaced() {
		up = 0;
		hurtSinceRise = 0;
		down = 0;
	}

	/** Back under the sand. */
	private void dive(ServerLevel level) {
		pose(SandmawRules.DIVE, 0, SandmawRules.DIVE_TICKS);
		down = 0;
		up = 0;
		sound(level, position().add(0,.16,0), "sandmaw_dig", 1.03F, .94F);
	}

	private void diving(ServerLevel level) {
		hold();
		sand(level, position(), 4, 0.6, 0.04);
		if (since() == 10) surface(level, position(), .59F, .89F);
		if (left == 0) {
			pose(SandmawRules.BURROW, 0, 0);
			down = 0;
		}
	}

	/** Up, between moves: a pause, then the next move, chosen; or back under. Half beaten, the thrash, once. */
	private void idle(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		if (target == null) {
			if (up > 60) {
				dive(level);
			}
			return;
		}
		getLookControl().setLookAt(target, 30, 30);
		if (SandmawRules.thrashes(roused, getHealth(), getMaxHealth())) {
			shake(level);
			return;
		}
		if (rest > 0) {
			rest--;
			return;
		}
		if (SandmawRules.dives(up, hurtSinceRise, getMaxHealth())) {
			dive(level);
			return;
		}
		int move = SandmawRules.choose(deck, distanceTo(target), crowded(level), random.nextDouble());
		if (move < 0) {
			dive(level);
			return;
		}
		deck.played(move);
		begin(level, move, target);
	}

	/** Two or more about it, or being struck again and again. */
	private boolean crowded(ServerLevel level) {
		return pressed >= 3 || level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(5),
			p -> p.isAlive() && Targets.canHarm(this, p)).size() >= 2;
	}

	void begin(ServerLevel level, int move, LivingEntity target) {
		dir = flat(target.position().subtract(position()), dir);
		face(dir);
		var form=FaultSands.of(move,roused);
		if(form!=null) {
			pose(move,form.contact(0),form.duration());
			exchange=new EncounterExchange(form,level,this,target,position(),18,0xFFC584);
			SandmawSound.carapace(level, this, form, null);
			return;
		}
		switch (move) {
			case SandmawRules.RUMBLE -> warnRise(level);
			case SandmawRules.THRASH -> shake(level);
			case SandmawRules.BREACH -> {
				if(!beginBreach(level,target,roused?SandmawRules.ROUSED_BREACH_TELL:SandmawRules.BREACH_TELL,false))
					settle();
			}
			case SandmawRules.SPIT -> {
				gouts = roused ? 3 : 1;
				int tell = SandmawRules.SPIT_TELL;
				pose(move, tell, tell + gouts * SandmawRules.SPIT_GOUT + SandmawRules.SPIT_RECOVER);
				aim = target.getEyePosition().subtract(mouth()).normalize();
				entityData.set(GRIT, gritBearing(dir, aim));
				fanOfGrit(level,0,tell,false);
				sound(level, SandmawSound.resting(this), "sandmaw_breath", 1.26F, 1.12F);
			}
			case SandmawRules.GULP -> {
				int tell = roused ? SandmawRules.ROUSED_GULP_TELL : SandmawRules.GULP_TELL;
				var chosen=within(target.position(),SandmawRules.GULP_REACH);
				pose(move, tell, tell + SandmawRules.GULP_PLUNGE + 1);
				arc=localArc(level,chosen,2,SandmawRules.GULP_PLUNGE);
				spot=arc.to();
				bitePrint(level,tell+SandmawRules.GULP_PLUNGE+1,false);
				sound(level, SandmawSound.resting(this), "sandmaw_breath", 1.19F, .94F);
			}
			case SandmawRules.SINKHOLE -> {
				int pull = roused ? SandmawRules.ROUSED_SINK_PULL : SandmawRules.SINK_PULL;
				pose(move, SandmawRules.SINK_TELL, SandmawRules.SINK_TELL + pull + SandmawRules.SINK_RECOVER);
				Omen.DUNE.field(level,position(),0,SandmawRules.SINK_RADIUS,Height.FULL,0xEDAD6B,
					SandmawRules.SINK_TELL+pull+1,false);
				sound(level, position().add(0,.12,0), "sandmaw_dig", 1.17F, .76F);
			}
			case SandmawRules.GEYSER -> {
				int count = roused ? SandmawRules.ROUSED_GEYSER_COUNT : SandmawRules.GEYSER_COUNT;
				int every = roused ? SandmawRules.ROUSED_GEYSER_EVERY : SandmawRules.GEYSER_EVERY;
				marked = 0;
				pose(move, SandmawRules.GEYSER_TELL, SandmawRules.GEYSER_TELL + (count - 1) * every + SandmawRules.GEYSER_FUSE + SandmawRules.GEYSER_RECOVER);
				sound(level, position().add(0,.12,0), "sandmaw_dig", 1.12F, 1.12F);
			}
			default -> settle();
		}
	}

	/** The lower jaw throws up a second wave. Hooks, quills and
	 * armour plates telegraph their own height and separate returns. */
	private void carapace(ServerLevel level,@Nullable LivingEntity target) {
		hold();
		face(dir);
		if (exchange == null) { settle(); return; }
		var plan = exchange.pattern();
		if (since() >= plan.duration()) {
			if (move() == SandmawRules.SLAM) {
				pose(SandmawRules.STUCK,0,SandmawRules.STUCK_TICKS);
				sound(level, position().add(dir.scale(getBbWidth()/2+1.5)).add(0,.19,0), "sandmaw_choke", .91F, .89F);
			} else settle();
			return;
		}
		var hit = exchange.advance(level,this,target,since());
		if (hit == null) return;
		SandmawSound.carapace(level, this, plan, hit);
		for (var victim:prey(level,22)) {
			if (!hit.hits(victim) || !hasLineOfSight(victim)) continue;
			double power = FaultSands.force(move()) * hit.beat().share();
			if (victim.hurtServer(level,damageSources().mobAttack(this),tier().hit(power))) {
				hit.impact(this,victim);
				received(level, victim);
			}
		}
	}

	void posture(boolean hot) {
		roused = hot;
		entityData.set(ROUSED,hot);
	}

	/** Its head stuck fast in the sand, tugging at it: hit it now. */
	private void stuck(ServerLevel level) {
		hold();
		long s = since();
		Vec3 head = position().add(dir.scale(getBbWidth() / 2 + 1.5));
		if (s % 6 == 0) {
			sand(level, head, 8, 0.5, 0.08);
			// Keep the old pitch draw on every tug for the attack deck.
			float rate = .88F + random.nextFloat() * .2F;
			if (left > 0 && s % 12 == 0) surface(level, head, .55F, rate);
		}
		if (left == 0) {
			sand(level, head, 20, 0.8, 0.2);
			sound(level, head.add(0,.18,0), "matter_scree", .78F, 1.18F);
			settle();
		}
	}

	// ------------------------------------------------------------------ the spit

	/** Each pass through the sand has its own bearing, elevation and
	 * visible leading edge. It can hit only the part it has swept so far. */
	private void spit(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s=since(), into=s-tell();
		int k=into<0?0:(int)(into/SandmawRules.SPIT_GOUT);
		if(k>=gouts) {
			if(left==0)settle();
			return;
		}
		Vec3 gout=fanned(k);
		face(flat(gout,dir));
		if(into<0){
			if(into==-6)sound(level, mouth(), "matter_grains", .61F, 1.16F);
			return;
		}
		int frame=(int)(into%SandmawRules.SPIT_GOUT);
		if(frame==0){
			struck.clear();
			gritLanded=false;
			sound(level, mouth(), "sandmaw_spit", 1.13F, .93F+.095F*k);
			if(k+1<gouts) fanOfGrit(level,k+1,SandmawRules.SPIT_GOUT,false);
			fanOfGrit(level,k,8,true);
		}
		if(frame>=8)return;
		var mouth=mouth();
		double length=SandmawRules.SPIT_RANGE;
		for(int i=-3;i<=3;i++){
			Vec3 ray=gout.yRot((float)Math.toRadians(i*10));
			Vec3 rim=clip(level,mouth,mouth.add(ray.scale(length)));
			double d=Math.min(rim.distanceTo(mouth),length*(frame+1)/8);
			if(d<.1)continue;
			var p=mouth.add(ray.scale(d));
			sand(level,p,5,.14+d*.046,.09);
			// Use the actual central ray. Only its travelling front may
			// touch the obstacle, once per gout, on the near face.
			if(i==0 && !gritLanded && d<length-.01 && d>=length*frame/8
					&& p.distanceToSqr(rim)<.000001){
				gritLanded=true;
				var cell=BlockPos.containing(p.add(ray.scale(.02)));
				if(level.hasChunkAt(cell))
					sound(level,p.subtract(ray.scale(.03)),SandmawSound.material(level.getBlockState(cell)),.57F,1.14F);
			}
		}
		for(var victim:prey(level,length+2)){
			if(struck.contains(victim.getUUID()))continue;
			var to=victim.getEyePosition().subtract(mouth);
			double d=to.length();
			if(d>length*(frame+1)/8 || d<length*Math.max(0,frame-1)/8) continue;
			double dot=d<.0001?1:to.normalize().dot(gout);
			if(!SandmawRules.inSpit(d,dot) || !hasLineOfSight(victim))continue;
			struck.add(victim.getUUID());
			if(strike(level,victim,SandmawRules.SPIT_DAMAGE,mouth,.2,.1)){
				victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,25,0),this);
				victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,46,1),this);
			}
		}
	}

	private Vec3 clip(ServerLevel level,Vec3 from,Vec3 end) {
		return level.clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getLocation();
	}

	private void fanOfGrit(ServerLevel level,int index,int life,boolean hit) {
		// Fill the cone in slices. Clip every slice against solid ground.
		Vec3 start=mouth(),way=fanned(index);
		double half=Math.acos(SandmawRules.SPIT_CONE);
		for(int i=-4;i<=4;i++){
			Vec3 ray=way.yRot((float)(half*i/4));
			Vec3 end=clip(level,start,start.add(ray.scale(SandmawRules.SPIT_RANGE)));
			double d=end.distanceTo(start);
			if(d<.1)continue;
			Omen.DUNE.tube(level,start,end,Math.min(.81,.17+d*.055),0xFFC579,life+1,hit);
			if(d>1.5 && Math.abs(ray.y)<.46){
				Vec3 wind=ray.multiply(1,0,1);
				var at=floor(start.add(wind.scale(d*.68)));
				// Below the leading edge, loose drifts peel off the
				// ground. Stop at the same wall as the suspended grit.
				if(Math.abs(at.y-getY())<=3){
					double reach=Math.min(.88,d*.083);
					Omen.DUNE.path(level,at.subtract(wind.scale(reach)),at.add(wind.scale(reach)),
						reach*.71,Height.FULL,0xf8c785,life+1,hit);
				}
			}
		}
	}

	/** The way of a gout: one straight down the aim, or roused, three fanned across it. */
	private Vec3 fanned(int k) {
		double off = gouts == 1 ? 0 : (k - 1) * SandmawRules.SPIT_FAN;
		return aim.yRot((float) Math.toRadians(off));
	}

	// ------------------------------------------------------------------ the gulp

	/** Lower the landing point in half-block steps along the bearing
	 * until the whole body fits. The mark never follows a running player. */
	private LeapArc localArc(ServerLevel level,Vec3 chosen,double lift,int ticks) {
		var a=position();
		double length=a.subtract(chosen).horizontalDistance();
		for(double reach=length;reach>1;reach-=.5){
			var end=floor(a.lerp(chosen,reach/length));
			if(Math.abs(end.y-a.y)>4)continue;
			var plan=new LeapArc(a,end,lift,ticks);
			if(plan.clear(level,this))return plan;
		}
		return new LeapArc(a,a,0,ticks);
	}

	private void obstructed(ServerLevel level,boolean breach) {
		noPhysics=false;
		again=false;
		setDeltaMovement(Vec3.ZERO);
		pose(breach?SandmawRules.BEACHED:SandmawRules.CHOKING,0,
			breach?SandmawRules.BEACHED_TICKS:SandmawRules.CHOKING_TICKS);
		sound(level, getBoundingBox().getCenter(), "matter_stop", .94F, .84F);
		sand(level,position(),24,1,.12);
	}

	private void bitePrint(ServerLevel level,int life,boolean hit) {
		Omen.MAW.field(level,spot,0,SandmawRules.GULP_RADIUS,Height.FULL,0xF99859,life,hit);
		Omen.DUNE.field(level,spot,SandmawRules.GULP_RADIUS,SandmawRules.GULP_SPLASH,Height.FULL,
			0xFFCE83,life,hit);
	}

	private void gulp(ServerLevel level,@Nullable LivingEntity target) {
		long into=since()-tell();
		face(dir);
		if(into<0){
			hold();
			if(into==-5)sound(level, mouth(), "matter_snap", .72F, .86F);
			return;
		}
		if(into==0){
			noPhysics=true;
			sound(level, getBoundingBox().getCenter(), "matter_gust", .82F, .91F);
		}
		if(arc==null || !arc.advance(level,this,(int)into+1)){
			obstructed(level,false);
			return;
		}
		if(into<SandmawRules.GULP_PLUNGE)return;
		noPhysics=false;
		bitePrint(level,7,true);
		sound(level, spot.add(0,.22,0), "sandmaw_bite", 1.16F, .89F);
		sand(level, spot, 30, 1.2, 0.2);
		LivingEntity caught = null;
		double best = Double.MAX_VALUE;
		List<LivingEntity> near = prey(level,SandmawRules.GULP_SPLASH+2).stream().filter(this::hasLineOfSight).toList();
		for (LivingEntity victim : near) {
			Vec3 to = victim.position().subtract(spot);
			double across = to.horizontalDistance();
			if (SandmawRules.swallows(across, to.y) && across < best) {
				caught = victim;
				best = across;
			}
		}
		for (LivingEntity victim : near) {
			Vec3 to = victim.position().subtract(spot);
			if (victim != caught && to.horizontalDistance() <= SandmawRules.GULP_SPLASH + victim.getBbWidth() / 2 && Math.abs(to.y) < 2.5) {
				strike(level, victim, SandmawRules.GULP_SPLASH_DAMAGE, spot, 0.7, 0.4);
			}
		}
		if (caught != null) {
			swallowed = caught.getUUID();
			broke = 0;
			pose(SandmawRules.GULPED, 0, SandmawRules.GULP_HOLD);
			if (caught.hurtServer(level, damageSources().mobAttack(this), tier().hit(SandmawRules.GULP_CHEW)))
				received(level, caught);
		} else {
			pose(SandmawRules.CHOKING, 0, SandmawRules.CHOKING_TICKS);
		}
	}

	/** Whoever it has swallowed, if they are still there to hold. */
	private @Nullable LivingEntity swallowed(ServerLevel level) {
		return swallowed != null && level.getEntity(swallowed) instanceof LivingEntity victim && victim.isAlive()
			&& victim.distanceTo(this) <= 6 ? victim : null;
	}

	/** Where whoever it has swallowed is held. */
	private Vec3 maw() {
		return position().add(dir.scale(getBbWidth() / 2 + 0.3)).add(0, getBbHeight() - 1.4, 0);
	}

	/**
	 * Its prey held fast in its maw and chewed now and then, until it spits them out hard; struck hard enough meanwhile, by them
	 * or anyone, it chokes and lets them go.
	 */
	private void gulped(ServerLevel level) {
		hold();
		LivingEntity victim = swallowed(level);
		if (victim == null) {
			swallowed = null;
			settle();
			return;
		}
		face(dir);
		Vec3 maw = maw();
		if (since() == 6) sound(level, maw.add(0,.5,0), "sandmaw_swallow", 1.04F, .96F);
		victim.setDeltaMovement(maw.subtract(victim.position()).scale(0.5));
		victim.needsSync = true;
		victim.resetFallDistance();
		long s = since();
		if (s % 4 == 0) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
				maw.x, maw.y + 0.5, maw.z, 4, 0.6, 0.4, 0.6, 0.02);
		}
		if (s > 0 && s % SandmawRules.GULP_CHEW_EVERY == 0) {
			boolean accepted = victim.hurtServer(level, damageSources().mobAttack(this), tier().hit(SandmawRules.GULP_CHEW));
			victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0), this);
			if (accepted && left > 0)
				sound(level, maw.add(0,.5,0), "sandmaw_swallow", .83F, s == 20 ? 1.12F : .87F);
			level.sendParticles(MAW, maw.x, maw.y + 0.5, maw.z, 6, 0.4, 0.3, 0.4, 0);
		}
		if (left == 0) {
			spitOut(level, victim, SandmawRules.GULP_THROW, SandmawRules.GULP_THROW_UP);
			victim.hurtServer(level, damageSources().mobAttack(this), tier().hit(SandmawRules.GULP_SPAT));
			settle();
			rest = SandmawRules.GULP_RECOVER;
		}
	}

	private void spitOut(ServerLevel level, LivingEntity victim, double out, double lift) {
		swallowed = null;
		victim.setDeltaMovement(dir.x * out, lift, dir.z * out);
		victim.needsSync = true;
		Vec3 maw = maw();
		sound(level, maw.add(0,.5,0), "sandmaw_spit", 1.13F, .78F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
			maw.x, maw.y + 0.5, maw.z, 25, 0.6, 0.4, 0.6, 0.25);
	}

	/** Coughing up sand, or its prey: hit it now. */
	private void choking(ServerLevel level) {
		hold();
		long s = since();
		if (s % 3 == 0) {
			Vec3 mouth = mouth();
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
				mouth.x, mouth.y, mouth.z, 0, dir.x, -0.2, dir.z, 0.4);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
				mouth.x, mouth.y, mouth.z, 3, 0.3, 0.2, 0.3, 0.1);
		}
		if (s == 9 || s == 24)
			sound(level, mouth(), "sandmaw_choke", s == 9 ? .97F : .71F, s == 9 ? 1.07F : .88F);
		if (left == 0) {
			settle();
		}
	}

	// ------------------------------------------------------------------ the sinkhole

	/**
	 * Its head sunk in the sand, a wide ring marked about it, then drawing in: the sand all about slides toward its jaws and
	 * everyone on it with it, running only just outpacing it; at the end the jaws snap shut, the bite marked on the ground a
	 * moment before.
	 */
	private void sinkhole(ServerLevel level) {
		hold();
		long s = since();
		int tell = tell();
		int pull = roused ? SandmawRules.ROUSED_SINK_PULL : SandmawRules.SINK_PULL;
		if (s < tell) {
			if (s == 12) surface(level, position(), .72F, .86F);
			sand(level, position(), 3, 1, 0.05);
			return;
		}
		long into = s - tell;
		if (into < pull) {
			for (LivingEntity victim : prey(level, SandmawRules.SINK_RADIUS + 1)) {
				Vec3 to = victim.position().subtract(position());
				if (!SandmawRules.drags(to.horizontalDistance(), to.y)) {
					continue;
				}
				Vec3 in = new Vec3(-to.x, 0, -to.z).normalize();
				victim.setDeltaMovement(in.x * SandmawRules.SINK_DRAG, victim.getDeltaMovement().y, in.z * SandmawRules.SINK_DRAG);
				victim.needsSync = true;
			}
			Vec3 drift = null;
			if (s % 2 == 0) {
				BlockParticleOption grit = new BlockParticleOption(ParticleTypes.BLOCK, ground(level, position()));
				double turn = s * 0.15;
				for (int i = 0; i < 10; i++) {
					double a = turn + i * Math.PI * 2 / 10, r = 1.5 + random.nextDouble() * (SandmawRules.SINK_RADIUS - 1.5);
					double x = getX() + Math.cos(a) * r, z = getZ() + Math.sin(a) * r;
					if (i == 0 && s % 5 == 0) drift = new Vec3(x, getY()+.16, z);
					// Inward and round: the sand swirling down toward the jaws.
					level.sendParticles(grit, x, getY() + 0.1, z, 0, -Math.cos(a) - Math.sin(a) * 0.6, 0.05, -Math.sin(a) + Math.cos(a) * 0.6, 0.25);
				}
			}
			if (s % 5 == 0) {
				// Reuse the actual drifting grain without spending extra
				// random numbers or masking the last warning at the jaw.
				float rate = .79F + random.nextFloat() * .2F;
				if (drift != null && into < pull - SandmawRules.SINK_MARK)
					sound(level, drift, "matter_sand", .59F, rate);
			}
			if (into >= pull - SandmawRules.SINK_MARK) {
				if (into == pull - SandmawRules.SINK_MARK) {
					Omen.MAW.field(level,position(),0,SandmawRules.SINK_JAWS,Height.FULL,0xFFAA51,SandmawRules.SINK_MARK+1,false);
					sound(level, position().add(0,.21,0), "sandmaw_quills", .95F, 1.11F);
				}
			}
			return;
		}
		if (into == pull) {
			sound(level, position().add(0,.18,0), "sandmaw_bite", 1.22F, .81F);
			Omen.MAW.field(level,position(),0,SandmawRules.SINK_JAWS,Height.FULL,0xFF9957,7,true);
			sand(level, position(), 40, 1.5, 0.3);
			for (LivingEntity victim : prey(level, SandmawRules.SINK_JAWS + 1)) {
				Vec3 to = victim.position().subtract(position());
				if (SandmawRules.snaps(to.horizontalDistance(), to.y)) {
					strike(level, victim, SandmawRules.SINK_DAMAGE, position(), 0.4, 0.9);
				}
			}
		}
		if (s % 4 == 0) {
			sand(level, position(), 6, 0.8, 0.08);
		}
		if (left == 0) {
			settle();
		}
	}

	// ------------------------------------------------------------------ the geysers

	/**
	 * Its head driven into the sand, drumming, then geysers sent up one after another beneath its prey, each spot marked and
	 * bubbling a moment before it goes up: keep moving.
	 */
	private void geyser(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s = since();
		int tell = tell();
		int count = roused ? SandmawRules.ROUSED_GEYSER_COUNT : SandmawRules.GEYSER_COUNT;
		int every = roused ? SandmawRules.ROUSED_GEYSER_EVERY : SandmawRules.GEYSER_EVERY;
		if (target != null) {
			dir = flat(target.position().subtract(position()), dir);
			face(dir);
		}
		if (s < tell) {
			if (s % 3 == 0) {
				sand(level, position().add(dir.scale(getBbWidth() / 2 + 1)), 6, 0.6, 0.1);
			}
			if (s == 9) surface(level, position().add(dir.scale(getBbWidth()/2+1)), .76F, 1.07F);
			return;
		}
		long into = s - tell;
		if (into % every == 0 && marked < count) {
			marked++;
			if (target != null && target.position().subtract(position()).horizontalDistance() <= SandmawRules.GEYSER_REACH) {
				Vec3 at = floor(target.position());
				if (Math.abs(at.y - target.getY()) > 4) {
					at = target.position();
				}
				geysers.add(new Geyser(at, level.getGameTime() + SandmawRules.GEYSER_FUSE));
				Omen.DUNE.field(level,at,0,SandmawRules.GEYSER_RADIUS,Height.FULL,0xffce86,SandmawRules.GEYSER_FUSE+1,false);
				sound(level, at.add(0,.18,0), "matter_grains", .79F, .99F+.05F*(marked%3));
			}
		}
		if (left == 0) {
			settle();
		}
	}

	/** The geysers marked: bubbling until they go up, flinging whoever still stands on them. Whatever it is doing. */
	private void geysers(ServerLevel level) {
		if (geysers.isEmpty()) {
			return;
		}
		long now = level.getGameTime();
		geysers.removeIf(g -> {
			Vec3 at = g.at();
			long fuse = g.when() - now;
			if (fuse > 0) {
				sand(level, at, 2, 0.4, 0.05);
				return false;
			}
			if(fuse<0)return true;
			Omen.DUNE.field(level,at,0,SandmawRules.GEYSER_RADIUS,Height.FULL,0xFFD495,7,true);
			sound(level, at.add(0,.47,0), "matter_billow", .93F, roused ? 1.13F : .98F);
			BlockParticleOption grit = new BlockParticleOption(ParticleTypes.BLOCK, ground(level, at));
			for (double h = 0; h < 4; h += 0.5) {
				level.sendParticles(grit, at.x, at.y + h, at.z, 6, 0.3, 0.2, 0.3, 0.12);
			}
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
				at.x, at.y + 4, at.z, 16, 0.8, 0.4, 0.8, 0.02);
			level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.3, at.z, 8, 0.4, 0.1, 0.4, 0.05);
			double r = SandmawRules.GEYSER_RADIUS;
			for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2 + 2, 4, r * 2 + 2),
				e -> e != this && e.isAlive() && Targets.canHarm(this, e))) {
				Vec3 to = victim.position().subtract(at);
				if (to.horizontalDistance() <= r + victim.getBbWidth() / 2 && to.y > -1 && to.y < 2) {
					strike(level, victim, SandmawRules.GEYSER_DAMAGE, at, 0, SandmawRules.GEYSER_LAUNCH);
				}
			}
			return true;
		});
	}

	/**
	 * From under the sand, a furrow run out toward its prey and on past them, to breach clean out along it; fails, and returns
	 * false, if the far end is much higher or lower than here.
	 */
	private boolean beginBreach(ServerLevel level, LivingEntity target, int tell, boolean back) {
		Vec3 to = target.position().subtract(position());
		Vec3 way = flat(to, dir);
		Vec3 end = floor(position().add(way.scale(SandmawRules.breachLength(to.horizontalDistance()))));
		if(Math.abs(end.y-getY())>SandmawRules.BREACH_STEP)return false;
		var course=new LeapArc(position(),end,SandmawRules.BREACH_ARC,SandmawRules.BREACH_FLIGHT);
		if(!course.clear(level,this))return false;
		dir = way;
		from = position();
		this.to = end;
		lastBreach = true;
		again = back;
		pose(SandmawRules.BREACH, tell, tell + SandmawRules.BREACH_FLIGHT);
		arc=course;
		Omen.DUNE.path(level,from,end,1.5,Height.FULL,0xffca84,tell+SandmawRules.BREACH_FLIGHT,false);
		Omen.MAW.field(level,from,0,SandmawRules.BREACH_BURST,Height.FULL,0xffc577,tell+1,false);
		Omen.MAW.field(level,end,0,SandmawRules.BREACH_CRASH,Height.FULL,0xfca962,tell+SandmawRules.BREACH_FLIGHT,false);
		face(dir);
		sound(level, from.add(0,.16,0), "sandmaw_dig", 1.09F, back ? 1.21F : .93F);
		return true;
	}

	/**
	 * The furrow running out from where it lies toward its prey, following them until a moment before, the far end marked,
	 * then a burst of sand where it lies, and it breaches out along the furrow in a great arc, striking all along it, and
	 * crashes down at the far end. Roused, it dives straight back in and breaches back at them once more.
	 */
	private void breach(ServerLevel level, @Nullable LivingEntity target) {
		long s = since();
		int tell = tell();
		if (s < tell) {
			hold();
			face(dir);
			if (s == tell / 2 || s == tell - 4)
				surface(level, from.lerp(to, (double)s/tell), .76F, s == tell - 4 ? 1.17F : .93F);
			return;
		}
		long into = s - tell;
		if (into == 0) {
			if(arc==null || !arc.clear(level,this)){obstructed(level,true);return;}
			Omen.MAW.field(level,from,0,SandmawRules.BREACH_BURST,Height.FULL,0xffc577,7,true);
			noPhysics = true;
			surfaced();
			sound(level, from.add(0,.23,0), "sandmaw_rise", 1.19F, again ? 1.14F : .89F);
			sand(level, from, 40, 1.2, 0.3);
			for (LivingEntity victim : prey(level, SandmawRules.BREACH_BURST + 1)) {
				if (victim.position().subtract(from).horizontalDistance() <= SandmawRules.BREACH_BURST + victim.getBbWidth() / 2) {
					strike(level, victim, SandmawRules.BREACH_BURST_DAMAGE, from, 0.5, 0.6);
				}
			}
		}
		if(arc==null || !arc.advance(level,this,(int)into+1)){
			obstructed(level,true);
			return;
		}
		face(dir);
		if (into + 1 == SandmawRules.BREACH_FLIGHT / 2)
			sound(level, getBoundingBox().getCenter(), "matter_gust", .71F, .85F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
			getX(), getY() + 1, getZ(), 5, 0.5, 0.8, 0.5, 0.02);
		// Its long body trails behind it down to the furrow: whoever stands on the furrow where it passes is struck.
		for (LivingEntity victim : prey(level, 2.5)) {
			Vec3 off = victim.position().subtract(position());
			if (off.horizontalDistance()<=getBbWidth()/2+victim.getBbWidth()/2
				&& victim.getY()<getY()+getBbHeight() && victim.getY()+victim.getBbHeight()>getY()
				&& !struck.contains(victim.getUUID())) {
				struck.add(victim.getUUID());
				if (strike(level, victim, SandmawRules.BREACH_PASS_DAMAGE, position(), 0, 0.5)) {
					victim.setDeltaMovement(victim.getDeltaMovement().add(dir.x * 0.8, 0, dir.z * 0.8));
				}
			}
		}
		if (into + 1 < SandmawRules.BREACH_FLIGHT) {
			return;
		}
		noPhysics = false;
		Omen.MAW.field(level,to,0,SandmawRules.BREACH_CRASH,Height.FULL,0xfca962,6,true);
		sound(level, to.add(0,.18,0), "matter_slam", 1.16F, .87F);
		sand(level, to, 50, 1.5, 0.3);
		for (LivingEntity victim : prey(level, SandmawRules.BREACH_CRASH + 1)) {
			Vec3 off = victim.position().subtract(to);
			if (off.horizontalDistance() <= SandmawRules.BREACH_CRASH + victim.getBbWidth() / 2 && Math.abs(off.y) < 2.5) {
				strike(level, victim, SandmawRules.BREACH_CRASH_DAMAGE, to, 0.8, 0.6);
			}
		}
		if (roused && !again && target != null && beginBreach(level, target, SandmawRules.ROUSED_BREACH_TELL, true)) {
			return;
		}
		again = false;
		pose(SandmawRules.BEACHED, 0, SandmawRules.BEACHED_TICKS);
	}

	/** Lying beached where it came down, writhing to get back under: hit it now. */
	private void beached(ServerLevel level) {
		hold();
		long s = since();
		if (s % 4 == 0) {
			sand(level, position(), 6, 1.2, 0.08);
		}
		if (s == 7) sound(level, getBoundingBox().getCenter(), "sandmaw_choke", .93F, .84F);
		if (s == 23) surface(level, position(), .67F, .96F);
		if (left == 0) {
			settle();
		}
	}

	// ------------------------------------------------------------------ the thrash

	/** Half beaten: coiling, then a thrash that flings everyone near it away, and it fights on roused, quicker and fiercer. */
	private void shake(ServerLevel level) {
		pose(SandmawRules.THRASH,18,SandmawRules.THRASH_TICKS);
		Omen.MAW.field(level,position(),0,3.5,Height.FULL,0xffb772,19,false);
		sound(level, SandmawSound.resting(this), "sandmaw_quills", 1.21F, .74F);
	}

	private void thrash(ServerLevel level) {
		hold();
		long s=since();
		if(s==18 || s==32){
			boolean first=s==18;
			if(first) {
				posture(true);
				Omen.DUNE.field(level,position(),3.5,SandmawRules.THRASH_RADIUS,Height.FLOOR,0xffca83,15,false);
			}
			var material=first?Omen.MAW:Omen.DUNE;
			material.field(level,position(),first?0:3.5,first?3.5:SandmawRules.THRASH_RADIUS,
				first?Height.FULL:Height.FLOOR,0xffbe82,6,true);
			if(first)sound(level, getBoundingBox().getCenter(), "sandmaw_rise", 1.22F, .86F);
			else sound(level, position().add(dir.scale(4.27)).add(0,.19,0), "matter_fracture", 1.14F, .93F);
			for(var victim:prey(level,SandmawRules.THRASH_RADIUS+1)){
				var p=victim.position().subtract(position());
				double d=p.horizontalDistance();
				if(Math.abs(p.y)>2.5 || !hasLineOfSight(victim))continue;
				if(first?d<=3.5:d>=3.5 && d<=SandmawRules.THRASH_RADIUS && p.y<=.62)
					strike(level,victim,SandmawRules.THRASH_DAMAGE,position(),SandmawRules.THRASH_PUSH,.52);
			}
		}
		if(s%4==0){
			sand(level,position(),8,1.4,.15);
			if(s==8 || s==24)surface(level, position(), .77F, s==8?.93F:1.09F);
		}
		if(left==0){ deck.clear(); settle(); }
	}

	// ------------------------------------------------------------------ reach, sand and sound

	/** Whoever it may strike within a reach of it. */
	private List<LivingEntity> prey(ServerLevel level, double range) {
		return level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range, 3, range),
			e -> e != this && e.isAlive() && Targets.canHarm(this, e));
	}

	/** A blow from it, the victim thrown away from a point and up; whether it landed. */
	private boolean strike(ServerLevel level, LivingEntity victim, double damage, Vec3 at, double push, double lift) {
		if (!victim.hurtServer(level, damageSources().mobAttack(this), tier().hit(damage))) {
			return false;
		}
		received(level, victim);
		Vec3 away = flat(victim.position().subtract(at), dir).scale(push);
		victim.setDeltaMovement(victim.getDeltaMovement().add(away.x, lift, away.z));
		victim.needsSync = true;
		return true;
	}

	/** The way across the ground along a vector, or the fallback if it has none. */
	private static Vec3 flat(Vec3 v, Vec3 fallback) {
		Vec3 f = new Vec3(v.x, 0, v.z);
		return f.lengthSqr() < 1e-6 ? fallback : f.normalize();
	}

	private Vec3 mouth() {
		return position().add(dir.scale(getBbWidth() / 2)).add(0, getBbHeight() * 0.85, 0);
	}

	/** A point brought within a reach of it across the ground, set down on the ground. */
	private Vec3 within(Vec3 at, double reach) {
		Vec3 off = at.subtract(position());
		double across = off.horizontalDistance();
		return floor(across <= reach ? at : position().add(off.x * reach / across, 0, off.z * reach / across));
	}

	/** A point set down on the ground. */
	private Vec3 floor(Vec3 at) {
		return new Vec3(at.x, level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(at.x), Mth.floor(at.z)), at.z);
	}

	private BlockState ground(ServerLevel level, Vec3 at) {
		BlockState state = level.getBlockState(BlockPos.containing(at).below());
		return state.isAir() ? Blocks.SAND.defaultBlockState() : state;
	}

	private void surface(ServerLevel level, Vec3 at, float volume, float pitch) {
		if (!level.hasChunkAt(BlockPos.containing(at))) return;
		sound(level, at.add(0,.13,0), SandmawSound.material(ground(level, at)), volume, pitch);
	}

	private void sound(ServerLevel level, Vec3 at, String key, float volume, float pitch) {
		SandmawSound.play(level, this, at, key, volume, pitch);
	}

	private void received(ServerLevel level, LivingEntity victim) {
		// A full ring can land on a crowd. Keep one physical response
		// per tick, independent of the number of nearby listeners.
		if (lastContactSound == level.getGameTime()) return;
		lastContactSound = level.getGameTime();
		sound(level, victim.getBoundingBox().getCenter(),
			victim.getArmorValue() >= 8 ? "yard_plates" : "yard_check", .56F, .9F);
	}

	private void sand(ServerLevel level, Vec3 at, int count, double spread, double speed) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground(level, at)), at.x, at.y + 0.1, at.z, count, spread, 0.1, spread, speed);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		float dealt = SandmawRules.hurt(damage, burrowed(), move());
		if (dealt <= 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		float before = getHealth();
		boolean hit = super.hurtServer(level, source, dealt > 0 ? dealt : damage);
		if (hit) {
			float lost = Math.max(0, before - getHealth());
			hurtSinceRise += lost;
			pressed++;
			if (move() == SandmawRules.GULPED && isAlive()) {
				broke += lost;
				if (broke >= SandmawRules.GULP_BREAK) {
					LivingEntity victim = swallowed(level);
					if (victim != null) {
						spitOut(level, victim, 0.5, 0.4);
					}
					swallowed = null;
					pose(SandmawRules.CHOKING, 0, SandmawRules.CHOKING_TICKS);
				}
			}
			if (getTarget() == null && source.getEntity() instanceof LivingEntity attacker && Targets.canHarm(this, attacker)) {
				setTarget(attacker);
			}
		}
		return hit;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Roused", roused);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		roused = input.getBooleanOr("Roused", false);
		entityData.set(ROUSED, roused);
	}

	@Override
	public boolean isPickable() {
		return !burrowed() && super.isPickable();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	// ------------------------------------------------------------------ sounds

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return burrowed() ? null : WildercordSounds.kit("sandmaw_breath");
	}

	@Override
	public float getVoicePitch() {
		return 0.5F + random.nextFloat() * 0.1F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return level().isClientSide() ? null : WildercordSounds.kit("sandmaw_hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return level().isClientSide() ? null : WildercordSounds.kit("sandmaw_death");
	}

	/** Keep vanilla admission and its one pitch draw. Send our three
	 * voices through the server only, including the final death call. */
	@Override
	public void makeSound(@Nullable SoundEvent event) {
		if (event == null) return;
		String key;
		if (event == WildercordSounds.kit("sandmaw_breath")) key = "sandmaw_breath";
		else if (event == WildercordSounds.kit("sandmaw_hurt")) key = "sandmaw_hurt";
		else if (event == WildercordSounds.kit("sandmaw_death")) key = "sandmaw_death";
		else {
			super.makeSound(event);
			return;
		}
		if (!(level() instanceof ServerLevel server)) return;
		float pitch = .44F + getVoicePitch();
		boolean idle = key.equals("sandmaw_breath");
		if (idle && (move() != SandmawRules.IDLE || getTarget() != null)) return;
		Vec3 at = idle ? SandmawSound.resting(this)
			: burrowed() ? position().add(0,.12,0) : getBoundingBox().getCenter();
		sound(server, at, key, idle ? .61F : key.equals("sandmaw_death") ? 1.17F : .9F, pitch);
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState block) {
	}
}
