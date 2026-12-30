package dev.wildercord.monster;

import com.mojang.math.Transformation;
import dev.wildercord.cast.BlockFx;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.Targets;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.Runes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.LeapArc;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField.Height;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import dev.wildercord.aura.world.TimberSound;
import dev.wildercord.content.WildercordSounds;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Timbermaul Bear: a huge old brown bear of the taigas, moss and ferns grown in the fur of its back and shoulder hump,
 * its shoulders scarred; the second of the biome elites (see {@link EliteTier}), a champion. It ambles about its woods
 * and leaves be whoever leaves it be.
 *
 * <p>Whoever comes near, unless sneaking, it stands up tall and huffs at: a warning. Back away and it drops down and lets
 * them be a good while; come closer, wait it out, or strike it, and it charges. Fighting, it never makes the same move twice
 * running, and each has its own tell and its own way out (see {@link TimbermaulRules}): the rake, the snap, the crush, the
 * pounce, the charge, the rolling log and, at whoever gets behind it, the dig. Between moves it stands planted a moment,
 * the time to get round it. The first time it is hurt to half it rears and roars, throwing everyone back, and fights on
 * roused: quicker, its moves in pairs, and a hug that pins whoever it falls on.</p>
 */
public class TimbermaulBear extends EliteMonster {
	private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(TimbermaulBear.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> TELL = SynchedEntityData.defineId(TimbermaulBear.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(TimbermaulBear.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN = SynchedEntityData.defineId(TimbermaulBear.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Boolean> ROUSED = SynchedEntityData.defineId(TimbermaulBear.class, EntityDataSerializers.BOOLEAN);
	private static final int MOVES = TimbermaulRules.MOVES;
	private static final DustParticleOptions MOSS = new DustParticleOptions(0x5E7F3A, 1.1F), DAZE = new DustParticleOptions(0xF2D45C, 0.9F);
	private @Nullable EncounterExchange branch;
	private @Nullable LeapArc bound;
	/** The log it sends rolling: this long and this thick. */
	private static final float LOG_SPAN = (float) (2 * TimbermaulRules.LOG_WIDTH), LOG_GIRTH = 0.9F;

	/** A log rolling down its lane. */
	private static final class Log {
		final Display.BlockDisplay shown;
		final Vec3 from, way;
		final double startY;
		final Set<UUID> hit = new HashSet<>();
		Vec3 at;
		double rolled;

		Log(Display.BlockDisplay shown, Vec3 from, Vec3 way) {
			this.shown = shown;
			this.from = from;
			this.way = way;
			this.startY = from.y;
			this.at = from;
		}
	}

	private final MoveDeck deck = new MoveDeck(TimbermaulRules.MEMORY);
	private final Set<UUID> struck = new HashSet<>();
	private final List<Log> logs = new ArrayList<>();
	private final float[] blend = new float[MOVES], blendO = new float[MOVES];
	private int left, rest, pressed, logsLeft;
	private long calmUntil;
	private double broke;
	private boolean roused, again;
	private Vec3 dir = new Vec3(0, 0, 1), spot = Vec3.ZERO, from = Vec3.ZERO;
	private @Nullable LivingEntity wary;
	private @Nullable UUID pinned;

	public TimbermaulBear(EntityType<? extends TimbermaulBear> type, Level level) {
		super(type, level, BossEvent.BossBarColor.RED);
		TimberSound.prepare();
		this.xpReward = 40;
	}

	public static AttributeSupplier.Builder createAttributes() {
		EliteTier tier = TimbermaulRules.TIER;
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, tier.health)
			.add(Attributes.ARMOR, tier.armour)
			.add(Attributes.ARMOR_TOUGHNESS, tier.toughness)
			.add(Attributes.MOVEMENT_SPEED, 0.3)
			.add(Attributes.ATTACK_DAMAGE, tier.hit(TimbermaulRules.RAKE_DAMAGE))
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 32.0)
			.add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	public EliteTier tier() {
		return TimbermaulRules.TIER;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(MOVE, TimbermaulRules.IDLE);
		builder.define(TELL, 0);
		builder.define(SIDE, 1);
		builder.define(BEGAN, 0L);
		builder.define(ROUSED, false);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6) {
			@Override
			public boolean canUse() {
				return roaming() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return roaming() && super.canContinueToUse();
			}
		});
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F) {
			@Override
			public boolean canUse() {
				return roaming() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return roaming() && super.canContinueToUse();
			}
		});
		goalSelector.addGoal(7, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				return roaming() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return roaming() && super.canContinueToUse();
			}
		});
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public List<List<RuneDef>> runeboundSpells() {
		return List.of(List.of(Runes.TOUCH, Runes.REND), List.of(Runes.RING, Runes.TREMOR), List.of(Runes.SELF, Runes.WARCRY));
	}

	/** Whether it's ambling about its woods, fighting no one. */
	private boolean roaming() {
		return move() == TimbermaulRules.IDLE && getTarget() == null;
	}

	// ------------------------------------------------------------------ what the client sees

	/** The move under way (see {@link TimbermaulRules}). */
	public int move() {
		return entityData.get(MOVE);
	}

	/** How long the tell of the move under way was given. */
	public int tell() {
		return entityData.get(TELL);
	}

	/** Which side the rake comes from: 1 its right, -1 its left. */
	public int side() {
		return entityData.get(SIDE);
	}

	/** Whether it has roared at half health and fights on roused. */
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

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			int move = move();
			for (int i = 0; i < MOVES; i++) {
				blendO[i] = blend[i];
				blend[i] = Mth.approach(blend[i], i == move ? 1 : 0, 0.25F);
			}
			// Roused, its breath steams and moss shakes loose from its back.
			if (roused() && random.nextInt(3) == 0) {
				Vec3 look = ahead(yBodyRot);
				level().addParticle(ParticleTypes.CLOUD, getX() + look.x * 1.6, getY() + 1.5, getZ() + look.z * 1.6,
					look.x * 0.05, 0.02, look.z * 0.05);
			}
			if (roused() && random.nextInt(4) == 0) {
				level().addParticle(MOSS, getX() + (random.nextDouble() - 0.5) * 1.6, getY() + getBbHeight(),
					getZ() + (random.nextDouble() - 0.5) * 1.6, 0, -0.05, 0);
			}
		}
	}
	// ------------------------------------------------------------------ the fight

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!isAlive()) {
			return;
		}
		LivingEntity target = getTarget();
		if (target != null && (!target.isAlive() || !Targets.canHarm(this, target) || distanceTo(target) > TimbermaulRules.GIVE_UP)) {
			setTarget(null);
			target = null;
		}
		if (left > 0) {
			left--;
		}
		if (tickCount % 20 == 0 && pressed > 0) {
			pressed--;
		}
		logs(level);
		switch (move()) {
			case TimbermaulRules.FELL,TimbermaulRules.REND,TimbermaulRules.SPORES,TimbermaulRules.CROSSING,
					TimbermaulRules.SCATTER -> windthrow(level,target);
			case TimbermaulRules.BLUFF -> bluff(level, target);
			case TimbermaulRules.RAKE -> rake(level, target);
			case TimbermaulRules.SNAP -> snap(level, target);
			case TimbermaulRules.CRUSH -> crush(level, target);
			case TimbermaulRules.TOPPLED, TimbermaulRules.SPRAWLED, TimbermaulRules.DAZED -> lying(level);
			case TimbermaulRules.POUNCE -> pounce(level, target);
			case TimbermaulRules.CHARGE -> charge(level);
			case TimbermaulRules.LOG -> log(level, target);
			case TimbermaulRules.DIG -> dig(level);
			case TimbermaulRules.HUG -> hug(level, target);
			case TimbermaulRules.PINNED -> pinned(level);
			case TimbermaulRules.ROAR -> roar(level);
			default -> idle(level, target);
		}
		int move = move();
		boolean telling = since() < tell() && move != TimbermaulRules.BLUFF && move != TimbermaulRules.IDLE;
		setState(VEILED, roused);
		setState(WINDUP, telling);
		setState(ACTING, !telling && move != TimbermaulRules.IDLE && move != TimbermaulRules.BLUFF && !lyingDown(move));
		setState(ALT, move == TimbermaulRules.BLUFF || move == TimbermaulRules.ROAR);
		setState(STUNNED, lyingDown(move));
	}

	private static boolean lyingDown(int move) {
		return move == TimbermaulRules.TOPPLED || move == TimbermaulRules.SPRAWLED || move == TimbermaulRules.DAZED;
	}

	private void pose(int move, int tell, int ticks) {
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

	/** Back on all fours, standing planted a moment: the time to get round it. */
	private void settle() {
		pose(TimbermaulRules.IDLE, 0, 0);
		rest = roused ? TimbermaulRules.ROUSED_REST : TimbermaulRules.REST;
		again = false;
		noPhysics = false;
	}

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

	private void faceTo(LivingEntity target) {
		dir = flat(target.position().subtract(position()), dir);
		face(dir);
	}

	private boolean crowded(ServerLevel level) {
		return pressed >= 3 || level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(5),
			p -> p.isAlive() && Targets.canHarm(this, p)).size() >= 2;
	}

	// ------------------------------------------------------------------ before the fight

	/** Ambling about: noticing whoever comes near (or, calmed, only whoever comes right up to it). */
	private void roam(ServerLevel level) {
		if (tickCount % 5 != 0) {
			return;
		}
		boolean calm = level.getGameTime() < calmUntil;
		Player nearest = null;
		double best = Double.MAX_VALUE;
		for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(TimbermaulRules.NOTICE_RANGE),
			p -> p.isAlive() && Targets.canHarm(this, p))) {
			double distance = distanceTo(player);
			boolean near = calm ? TimbermaulRules.crowds(distance) : TimbermaulRules.notices(distance, player.isShiftKeyDown());
			if (distance < best && near && hasLineOfSight(player)) {
				nearest = player;
				best = distance;
			}
		}
		if (nearest == null) {
			return;
		}
		getNavigation().stop();
		if (calm) {
			fight(level, nearest);
		} else {
			wary = nearest;
			pose(TimbermaulRules.BLUFF, 0, 0);
			faceTo(nearest);
			voice(level,"bluff",1.16F,1);
		}
	}

	/** Standing up tall, huffing at whoever came near: they back off and are let be, or it charges. */
	private void bluff(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		if (target != null) {
			wary = null;
			settle();
			rest = 6;
			return;
		}
		if (wary == null || !wary.isAlive() || wary.level() != level || !Targets.canHarm(this, wary)) {
			wary = null;
			pose(TimbermaulRules.IDLE, 0, 0);
			return;
		}
		getLookControl().setLookAt(wary, 30, 30);
		long in = since();
		if (in % 20 == 0 && in > 0) {
			float effort=.98F+random.nextFloat()*.08F;
			if(in==20)voice(level,"breath",.71F,effort);
			else if(in==40)voice(level,"growl",.96F,effort);
		}
		double distance = distanceTo(wary);
		if (TimbermaulRules.letsGo(distance)) {
			wary = null;
			calmUntil = level.getGameTime() + TimbermaulRules.CALM_TICKS;
			pose(TimbermaulRules.IDLE, 0, 0);
		} else if (TimbermaulRules.crowds(distance) || in >= TimbermaulRules.BLUFF_TICKS) {
			fight(level, wary);
			wary = null;
		}
	}

	private void fight(ServerLevel level, LivingEntity victim) {
		setTarget(victim);
		settle();
		rest = 6;
		voice(level,"growl",1.19F,.93F);
	}

	/** Between moves: closing in, standing planted a moment, then the next move off the deck. */
	private void idle(ServerLevel level, @Nullable LivingEntity target) {
		if (target == null) {
			roam(level);
			return;
		}
		getLookControl().setLookAt(target, 30, 30);
		if (TimbermaulRules.roars(roused, getHealth(), getMaxHealth())) {
			faceTo(target);
			pose(TimbermaulRules.ROAR, TimbermaulRules.ROAR_TELL, TimbermaulRules.ROAR_TICKS);
			voice(level,"breath",1.24F,.79F);
			return;
		}
		if (rest > 0) {
			rest--;
			hold();
			face(dir);
			return;
		}
		double distance = distanceTo(target);
		double dot = dir.dot(flat(target.position().subtract(position()), dir));
		int move = TimbermaulRules.choose(deck, distance, TimbermaulRules.behind(dot), crowded(level), roused, random.nextDouble());
		if (move < 0 || !begin(level, target, move)) {
			if (tickCount % 10 == 0 || getNavigation().isDone()) {
				getNavigation().moveTo(target, roused ? TimbermaulRules.ROUSED_CHASE : TimbermaulRules.CHASE);
			}
			dir = ahead(getYRot());
			return;
		}
		deck.played(move);
	}

	void mood(boolean angry) {
		roused=angry;
		entityData.set(ROUSED,angry);
	}

	private void windthrow(ServerLevel level,@Nullable LivingEntity target) {
		hold();
		face(dir);
		if(branch==null || since()>=branch.pattern().duration()){
			branch=null;
			settle();
			return;
		}
		var contact=branch.advance(level,this,target,since());
		if(contact==null)return;
		TimberSound.branch(level,this,contact);
		for(var p:prey(level,22)){
			if(!contact.hits(p) || !hasLineOfSight(p))continue;
			if(hit(level,p,contact.beat().share()*(move()==TimbermaulRules.SPORES?7:9)))
				contact.impact(this,p);
		}
	}

	/** The first point where the whole trunk no longer fits, including
	 * a tree that catches just one end of the rolling log. */
	private boolean catches(ServerLevel level,Vec3 at,Vec3 way){
		Vec3 side=new Vec3(-way.z,0,way.x);
		for(int i=-5;i<=5;i++){
			var edge=at.add(side.scale(i*(TimbermaulRules.LOG_WIDTH-.24)/5));
			var box=new net.minecraft.world.phys.AABB(edge.x-.24,edge.y+.06,edge.z-.24,
				edge.x+.24,edge.y+LOG_GIRTH,edge.z+.24);
			if(level.getBlockCollisions(this,box).iterator().hasNext())return true;
		}
		return false;
	}

	private void crossing(ServerLevel level,Vec3 start,double length,double half,Omen look,int life,boolean low){
		var endpoint=start.add(dir.scale(length));
		for(double t=.5;t<length;t+=.5){
			var at=start.add(dir.scale(t));
			if((low && catches(level,at,dir)) || level.getBlockCollisions(this,
				new net.minecraft.world.phys.AABB(at.add(-.12,.74,-.12),at.add(.12,1.17,.12))).iterator().hasNext()){
				endpoint=at;
				break;
			}
		}
		look.path(level,start,endpoint,half,low?Height.FLOOR:Height.FULL,0xe89f4e,life,false);
	}

	private LeapArc leapTo(Vec3 end){
		return new LeapArc(position(),end,TimbermaulRules.POUNCE_ARC,TimbermaulRules.POUNCE_FLIGHT);
	}

	/** Starts a move off the deck, facing its prey (the dig keeps its back to them); false if it can't be made from here. */
	boolean begin(ServerLevel level,LivingEntity target,int move) {
		if (move != TimbermaulRules.DIG) {
			faceTo(target);
		}
		from = position();
		again = false;
		var form=Windthrow.of(move,roused);
		if(form!=null){
			pose(move,form.contact(0),form.duration());
			branch=new EncounterExchange(form,level,this,target,position(),21,roused?0xff934a:0xffc86e);
			TimberSound.warn(level,this);
			return true;
		}
		switch (move) {
			case TimbermaulRules.RAKE -> {
				entityData.set(SIDE, random.nextBoolean() ? 1 : -1);
				int tell = roused ? TimbermaulRules.ROUSED_RAKE_TELL : TimbermaulRules.RAKE_TELL;
				pose(move, tell, tell + TimbermaulRules.RAKE_SWEEP + TimbermaulRules.RAKE_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.SNAP -> {
				int tell = roused ? TimbermaulRules.ROUSED_SNAP_TELL : TimbermaulRules.SNAP_TELL;
				pose(move, tell, tell + TimbermaulRules.SNAP_LUNGE + TimbermaulRules.SNAP_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.CRUSH -> {
				int tell = roused ? TimbermaulRules.ROUSED_CRUSH_TELL : TimbermaulRules.CRUSH_TELL;
				pose(move, tell, tell + TimbermaulRules.CRUSH_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.POUNCE -> {
				var goal=leap(level,target);
				if(goal==null)return false;
				spot=goal;
				int tell = roused ? TimbermaulRules.ROUSED_POUNCE_TELL : TimbermaulRules.POUNCE_TELL;
				pose(move, tell, tell + TimbermaulRules.POUNCE_FLIGHT + TimbermaulRules.POUNCE_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.CHARGE -> {
				if (!onGround()) {
					return false;
				}
				int tell = roused ? TimbermaulRules.ROUSED_CHARGE_TELL : TimbermaulRules.CHARGE_TELL;
				pose(move, tell, tell + TimbermaulRules.CHARGE_RUN + TimbermaulRules.CHARGE_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.LOG -> {
				int tell = roused ? TimbermaulRules.ROUSED_LOG_TELL : TimbermaulRules.LOG_TELL;
				logsLeft = roused ? 2 : 1;
				pose(move, tell, tell + TimbermaulRules.LOG_RECOVER + (roused ? TimbermaulRules.LOG_AGAIN : 0));
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.DIG -> {
				int tell = roused ? TimbermaulRules.ROUSED_DIG_TELL : TimbermaulRules.DIG_TELL;
				pose(move, tell, tell + TimbermaulRules.DIG_SPRAY + TimbermaulRules.DIG_RECOVER);
				TimberSound.warn(level,this);
			}
			case TimbermaulRules.HUG -> {
				spot = floor(position().add(dir.scale(TimbermaulRules.HUG_AHEAD)));
				pose(move, TimbermaulRules.HUG_TELL, TimbermaulRules.HUG_TELL + TimbermaulRules.HUG_FALL);
				TimberSound.warn(level,this);
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** The rake: a paw drawn back on one side and swept across its front; roused, the other paw backhands after. */
	private void rake(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s=since();
		int tell=tell(),side=side();
		if(target!=null && s<tell-10)faceTo(target);
		face(dir);
		if(s<tell) {
			// The first claw bends the spruce toward the outside of
			// the turn. The last print stays lit until the paw arrives.
			if(s==tell-10)for(int t=0;t<TimbermaulRules.RAKE_SWEEP;t++){
				var a=TimberRake.tip(position(),dir,side,t);
				var b=TimberRake.tip(position(),dir,side,t+1);
				Omen.CLAW.path(level,a.add(0,-.735,0),b.add(0,-.735,0),.47,Height.FULL,0xffb265,11+t,false);
			}
			return;
		}
		int into=(int)(s-tell);
		if(into<TimbermaulRules.RAKE_SWEEP){
			if(into==0){
				sound(level,TimberRake.tip(position(),dir,side,0),"timbermaul_claw",1.14F,side>0?1.06F:.94F);
			}
			var before=TimberRake.tip(position(),dir,side,into);
			var now=TimberRake.tip(position(),dir,side,into+1);
			Omen.CLAW.tube(level,before,now,.26,0xffcc78,4,true);
			Vec3 right=new Vec3(-dir.z,0,dir.x);
			for(var victim:prey(level,TimbermaulRules.RAKE_REACH+1)){
				if(struck.contains(victim.getUUID()) || !hasLineOfSight(victim)
						|| !TimberRake.clips(position(),dir,side,into,victim.getBoundingBox()))continue;
				if(hit(level,victim,TimbermaulRules.RAKE_DAMAGE)){
					struck.add(victim.getUUID());
					shove(victim,right.scale(-side*TimbermaulRules.RAKE_THROW).add(dir.scale(.3)),.3);
				}
			}
			return;
		}
		if (roused && !again && into == TimbermaulRules.RAKE_SWEEP + 2) {
			// The backhand: the other paw, from the side the first one ended on.
			again = true;
			entityData.set(SIDE, -side);
			pose(TimbermaulRules.RAKE, TimbermaulRules.RAKE_BACK_TELL,
				TimbermaulRules.RAKE_BACK_TELL + TimbermaulRules.RAKE_SWEEP + TimbermaulRules.RAKE_RECOVER);
			voice(level,"effort",.78F,1.17F);
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** The snap: head low and jaws open, a lunge down a short lane; roused, a second snap after. */
	private void snap(ServerLevel level, @Nullable LivingEntity target) {
		long s = since();
		int tell = tell();
		if (s < tell) {
			hold();
			if (target != null && s < tell - TimbermaulRules.SNAP_LOCK) {
				faceTo(target);
			}
			face(dir);
			from = position();
			if(s==tell-TimbermaulRules.SNAP_LOCK)crossing(level,from,TimbermaulRules.SNAP_LENGTH,
				TimbermaulRules.SNAP_WIDTH,Omen.CLAW,TimbermaulRules.SNAP_LOCK+TimbermaulRules.SNAP_LUNGE,false);
			return;
		}
		long into = s - tell;
		if (into < TimbermaulRules.SNAP_LUNGE) {
			face(dir);
			setDeltaMovement(dir.x * TimbermaulRules.SNAP_STRIDE, getDeltaMovement().y, dir.z * TimbermaulRules.SNAP_STRIDE);
			if (into == 0) {
				voice(level,"bite",1.18F,again?1.14F:.97F);
			}
			double travelled = position().subtract(from).dot(dir);
			double reach = Math.min(TimbermaulRules.SNAP_LENGTH, travelled + 2.5);
			Vec3 right = new Vec3(-dir.z, 0, dir.x);
			for (LivingEntity victim : prey(level, TimbermaulRules.SNAP_LENGTH + 2)) {
				Vec3 rel = victim.position().subtract(from);
				if(!struck.contains(victim.getUUID()) && hasLineOfSight(victim) && rel.dot(dir)>=travelled-.5
					&& TimbermaulRules.inLane(rel.dot(dir),rel.dot(right),reach,TimbermaulRules.SNAP_WIDTH)
					&& Math.abs(victim.getY() - getY()) < 2.5 && hit(level, victim, TimbermaulRules.SNAP_DAMAGE)) {
					struck.add(victim.getUUID());
					shove(victim, dir.scale(0.6), 0.25);
				}
			}
			return;
		}
		hold();
		if (roused && !again && into == TimbermaulRules.SNAP_LUNGE + 2) {
			again = true;
			pose(TimbermaulRules.SNAP, TimbermaulRules.SNAP_AGAIN_TELL,
				TimbermaulRules.SNAP_AGAIN_TELL + TimbermaulRules.SNAP_LUNGE + TimbermaulRules.SNAP_RECOVER);
			voice(level,"breath",.76F,1.13F);
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** The crush: reared up tall, then both forepaws brought down on a fan of ground before it; roused, it rears again. */
	private void crush(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s = since();
		int tell = tell();
		if (s < tell) {
			if(target!=null && s<tell-9){
				faceTo(target);
			}
			face(dir);
			if(s==tell-9)Omen.TAIGA.fan(level,position(),dir,0,TimbermaulRules.CRUSH_RADIUS,
				Math.toDegrees(Math.acos(TimbermaulRules.CRUSH_ARC)),Height.FULL,0xffce73,10,false);
			return;
		}
		if (s == tell) {
			Omen.CLAW.fan(level,position(),dir,0,TimbermaulRules.CRUSH_RADIUS,
				Math.toDegrees(Math.acos(TimbermaulRules.CRUSH_ARC)),Height.FULL,0xffb858,7,true);
			sound(level,position().add(dir.scale(1.04)).add(0,.12,0),"matter_slam",1.2F,.82F);
			surface(level,position().add(dir.scale(1.04)),.88F,.79F);
			for (int a = -60; a <= 60; a += 20) {
				for (double r = 1.5; r <= TimbermaulRules.CRUSH_RADIUS; r += 1.2) {
					dirt(level, arcAt(a, r), 3, 0.25, 0.12);
				}
			}
			Vec3 paws = position().add(dir.scale(1.6));
			level.sendParticles(ParticleTypes.POOF, paws.x, paws.y + 0.2, paws.z, 10, 0.6, 0.1, 0.6, 0.05);
			for (LivingEntity victim : prey(level, TimbermaulRules.CRUSH_RADIUS + 1)) {
				Vec3 to = victim.position().subtract(position());
				if (TimbermaulRules.inFan(to.horizontalDistance(), dir.dot(flat(to, dir))) && Math.abs(to.y) < 2.5
					&& hasLineOfSight(victim) && hit(level,victim,TimbermaulRules.CRUSH_DAMAGE)) {
					shove(victim, flat(to, dir).scale(0.4), TimbermaulRules.CRUSH_LIFT);
					victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, TimbermaulRules.CRUSH_SLOW, 1), this);
				}
			}
			return;
		}
		if (roused && !again && s == tell + 4) {
			again = true;
			pose(TimbermaulRules.CRUSH, TimbermaulRules.CRUSH_AGAIN_TELL, TimbermaulRules.CRUSH_AGAIN_TELL + TimbermaulRules.CRUSH_RECOVER);
			voice(level,"growl",1.03F,.98F);
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** Where a pounce at its prey would come down, if it can get there: else null. */
	private @Nullable Vec3 leap(ServerLevel level, LivingEntity target) {
		Vec3 at = within(target.position(), TimbermaulRules.pounceLength(distanceTo(target)));
		boolean clear=Math.abs(at.y-getY())<=3 && leapTo(at).clear(level,this);
		return clear ? at : null;
	}

	/** The pounce: haunches down, then a leap on a ring where its prey stood; a miss leaves it sprawled. Roused, it leaps twice. */
	private void pounce(ServerLevel level, @Nullable LivingEntity target) {
		long s = since();
		int tell = tell();
		if (s < tell) {
			hold();
			if (target != null && s < tell - TimbermaulRules.POUNCE_LOCK) {
				Vec3 at = leap(level, target);
				if (at != null) {
					spot = at;
				}
			}
			dir = flat(spot.subtract(position()), dir);
			face(dir);
			from = position();
			if(s==tell-TimbermaulRules.POUNCE_LOCK){
				bound=leapTo(spot);
				int life=TimbermaulRules.POUNCE_LOCK+TimbermaulRules.POUNCE_FLIGHT;
				Omen.CLAW.field(level,spot,0,TimbermaulRules.POUNCE_RADIUS,Height.FULL,0xffbb5d,life,false);
				Omen.TAIGA.field(level,from,0,1.46,Height.FLOOR,0xb4bf43,TimbermaulRules.POUNCE_LOCK,false);
			}
			if (s % 4 == 0) {
				dirt(level, position().subtract(dir.scale(0.8)), 4, 0.4, 0.05);
			}
			return;
		}
		long into = s - tell;
		if (into < TimbermaulRules.POUNCE_FLIGHT) {
			if (into == 0) {
				noPhysics = true;
				voice(level,"effort",1.06F,.93F);
				dirt(level, from, 14, 0.6, 0.15);
			}
			if(bound==null || !bound.advance(level,this,(int)into+1)){
				crash(level);
				return;
			}
			face(dir);
			if (into == TimbermaulRules.POUNCE_FLIGHT - 1) {
				land(level, target);
			}
			return;
		}
		hold();
		if (left == 0) {
			settle();
		}
	}

	/** Coming down from a pounce: whoever is under it struck, then a second leap (roused), a sprawl (missed) or a breath. */
	private void land(ServerLevel level, @Nullable LivingEntity target) {
		noPhysics = false;
		Omen.CLAW.field(level,spot,0,TimbermaulRules.POUNCE_RADIUS,Height.FULL,0xfca962,6,true);
		sound(level,spot.add(0,.16,0),"timbermaul_paw",1.12F,.84F);
		surface(level,spot,.95F,.89F);
		dirt(level, spot, 30, 1.2, 0.2);
		boolean caught = false;
		for (LivingEntity victim : prey(level, TimbermaulRules.POUNCE_RADIUS + 1)) {
			Vec3 to = victim.position().subtract(spot);
			if (TimbermaulRules.inRing(to.horizontalDistance(), to.y, TimbermaulRules.POUNCE_RADIUS)
				&& hasLineOfSight(victim) && hit(level,victim,TimbermaulRules.POUNCE_DAMAGE)) {
				shove(victim, flat(to, dir).scale(0.6), 0.4);
				caught = true;
			}
		}
		Vec3 next = roused && !again && target != null ? leap(level, target) : null;
		if (next != null) {
			again = true;
			spot = next;
			pose(TimbermaulRules.POUNCE, TimbermaulRules.POUNCE_AGAIN_TELL,
				TimbermaulRules.POUNCE_AGAIN_TELL + TimbermaulRules.POUNCE_FLIGHT + TimbermaulRules.POUNCE_RECOVER);
			voice(level,"effort",.94F,.87F);
		} else if (!caught) {
			pose(TimbermaulRules.SPRAWLED, 0, TimbermaulRules.SPRAWLED_TICKS);
			voice(level,"breath",.96F,.89F);
		}
	}

	/** The charge: pawing the ground, then a run down a long line; led into a tree or a wall it stands dazed. Roused, it runs back. */
	private void charge(ServerLevel level) {
		long s = since();
		int tell = tell();
		LivingEntity target = getTarget();
		if (s < tell) {
			hold();
			if (target != null && s < tell - TimbermaulRules.CHARGE_LOCK) {
				faceTo(target);
			}
			face(dir);
			from = position();
			if(s==tell-TimbermaulRules.CHARGE_LOCK)
				crossing(level,from,TimbermaulRules.CHARGE_LENGTH,TimbermaulRules.CHARGE_WIDTH,
					Omen.TAIGA,TimbermaulRules.CHARGE_LOCK+TimbermaulRules.CHARGE_RUN,false);
			if (s % 5 == 0) {
				// Pawing the ground, a forefoot dragged back.
				dirt(level, position().add(dir.scale(1.0)), 6, 0.3, 0.12);
				if(s%10==0)surface(level,position().add(dir),.63F,.92F);
			}
			return;
		}
		long into = s - tell;
		double run = position().subtract(from).dot(dir);
		if (into < TimbermaulRules.CHARGE_RUN && run < TimbermaulRules.CHARGE_LENGTH) {
			face(dir);
			setDeltaMovement(dir.x * TimbermaulRules.CHARGE_SPEED, getDeltaMovement().y, dir.z * TimbermaulRules.CHARGE_SPEED);
			if (into == 0) {
				voice(level,"growl",1.23F,1.07F);
			}
			if (into % 3 == 0) {
				dirt(level, position(), 6, 0.5, 0.1);
				paw(level,(into/3&1)==0,.81F);
			}
			Vec3 right = new Vec3(-dir.z, 0, dir.x);
			for (LivingEntity victim : prey(level, 3)) {
				Vec3 rel = victim.position().subtract(position());
				double along = rel.dot(dir), across = rel.dot(right);
				if (!struck.contains(victim.getUUID()) && along > -0.5 && along < 2.2 && Math.abs(across) <= TimbermaulRules.CHARGE_WIDTH
					&& Math.abs(rel.y)<2.5 && hasLineOfSight(victim) && hit(level,victim,TimbermaulRules.CHARGE_DAMAGE)) {
					struck.add(victim.getUUID());
					// Tossed off the side it stood to, and on along the way it runs.
					shove(victim, right.scale(across >= 0 ? 0.9 : -0.9).add(dir.scale(0.6)), 0.5);
				}
			}
			if (horizontalCollision && into > 2) {
				crash(level);
			}
			return;
		}
		hold();
		if (roused && !again && target != null && into <= TimbermaulRules.CHARGE_RUN + 1) {
			// A clean run, roused: it wheels about and runs back at them.
			again = true;
			faceTo(target);
			pose(TimbermaulRules.CHARGE, TimbermaulRules.CHARGE_AGAIN_TELL,
				TimbermaulRules.CHARGE_AGAIN_TELL + TimbermaulRules.CHARGE_RUN + TimbermaulRules.CHARGE_RECOVER);
			voice(level,"bluff",1.02F,1.16F);
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** Run headlong into a tree or a wall: bark and stone fly, leaves come down, and it stands dazed. */
	private void crash(ServerLevel level) {
		noPhysics=false;
		hold();
		Vec3 front = position().add(dir.scale(1.4)).add(0, 1, 0);
		BlockState struckBlock = level.getBlockState(BlockPos.containing(front));
		if (!struckBlock.isAir()) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, struckBlock), front.x, front.y, front.z, 30, 0.5, 0.6, 0.5, 0.2);
		}
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()),
			front.x, front.y + 2.5, front.z, 25, 1.2, 0.6, 1.2, 0.05);
		surface(level,front,.9F,.87F);
		sound(level,front.add(0,1,0),"matter_crush",1.21F,.86F);
		pose(TimbermaulRules.DAZED, 0, TimbermaulRules.DAZED_TICKS);
	}

	/** Toppled, sprawled or dazed: lying open, taking more from every blow. */
	private void lying(ServerLevel level) {
		hold();
		noPhysics = false;
		int move = move();
		if (move == TimbermaulRules.DAZED && tickCount % 3 == 0) {
			double a = tickCount * 0.5;
			level.sendParticles(DAZE, getX() + Math.cos(a) * 0.8, getY() + getBbHeight() + 0.3, getZ() + Math.sin(a) * 0.8, 1, 0, 0, 0, 0);
		}
		if (move == TimbermaulRules.TOPPLED && tickCount % 8 == 0) {
			dirt(level, position(), 4, 0.8, 0.05);
		}
		if (move == TimbermaulRules.SPRAWLED && tickCount % 10 == 0) {
			level.sendParticles(ParticleTypes.CLOUD, getX() + dir.x * 1.6, getY() + 0.5, getZ() + dir.z * 1.6, 2, 0.1, 0.05, 0.1, 0.01);
		}
		if (left == 0) {
			settle();
		}
	}

	/** The log: claws dug in under a fallen trunk, heaved up and sent rolling down a lane (jump it). Roused, a second one after. */
	private void log(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s = since();
		int tell = tell();
		long into = s - tell;
		// The lock comes before the first heave and, roused, again before the second.
		long until = into < 0 ? -into : TimbermaulRules.LOG_AGAIN - into;
		boolean aiming = into < 0 || (logsLeft > 0 && into > 0 && into < TimbermaulRules.LOG_AGAIN);
		if (aiming) {
			if (target != null && until > TimbermaulRules.LOG_LOCK) {
				faceTo(target);
			}
			face(dir);
			if(until==TimbermaulRules.LOG_LOCK)
				crossing(level,position().add(dir.scale(1.5)),TimbermaulRules.LOG_LENGTH,TimbermaulRules.LOG_WIDTH,
					Omen.TAIGA,TimbermaulRules.LOG_LOCK+28,true);
			if (s % 4 == 0) {
				if(s%12==0)sound(level,TimberSound.at(this,"paw_right"),"matter_strain",.53F,.87F);
				dirt(level, position().add(dir.scale(1.4)), 5, 0.6, 0.1);
			}
			return;
		}
		if (logsLeft > 0 && (into == 0 || into == TimbermaulRules.LOG_AGAIN)) {
			roll(level);
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** A trunk heaved up and sent rolling down the lane before it. */
	private void roll(ServerLevel level) {
		logsLeft--;
		Vec3 start = floor(position().add(dir.scale(1.5)));
		sound(level,start.add(0,.27,0),"matter_snap",1.07F,.88F);
		voice(level,"effort",.91F,.91F);
		dirt(level, start, 20, 1.0, 0.15);
		Display.BlockDisplay shown = EntityTypes.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		if (shown == null) {
			return;
		}
		shown.snapTo(start.x, start.y, start.z);
		shown.setBlockState(Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
		shown.setTransformation(logShape(dir, 0));
		shown.setPosRotInterpolationDuration(1);
		BlockFx.fresh(shown);
		level.addFreshEntity(shown);
		logs.add(new Log(shown, start, dir));
	}

	/** A log lying across the way it rolls, its foot on the ground beneath, turned so far about its own length. */
	private static Transformation logShape(Vec3 way, double roll) {
		Quaternionf turn = new Quaternionf().rotateY((float) Math.atan2(way.x, way.z)).rotateX((float) roll);
		Vector3f half = turn.transform(new Vector3f(LOG_SPAN / 2, LOG_GIRTH / 2, LOG_GIRTH / 2));
		Vector3f shift = new Vector3f(0, LOG_GIRTH / 2, 0).sub(half);
		return new Transformation(shift, turn, new Vector3f(LOG_SPAN, LOG_GIRTH, LOG_GIRTH), new Quaternionf());
	}

	/** The logs it has sent rolling: on down their lanes, bowling over whoever they meet, until they crash or run out. */
	private void logs(ServerLevel level) {
		for (var it = logs.iterator(); it.hasNext(); ) {
			Log log = it.next();
			log.rolled += TimbermaulRules.LOG_SPEED;
			Vec3 next = floor(log.from.add(log.way.scale(log.rolled)));
			if(!log.shown.isAlive() || next.y>log.startY+1.2 || log.rolled>=TimbermaulRules.LOG_LENGTH
					|| catches(level,next,log.way)){
				Vec3 at = log.at.add(0, 0.5, 0);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LOG.defaultBlockState()),
					at.x, at.y, at.z, 30, LOG_SPAN / 3, 0.3, LOG_SPAN / 3, 0.15);
				sound(level,at.add(0,.37,0),"matter_wood",1.02F,.86F);
				log.shown.discard();
				it.remove();
				continue;
			}
			log.at = next;
			log.shown.setPos(next.x, next.y, next.z);
			log.shown.setTransformationInterpolationDelay(0);
			log.shown.setTransformationInterpolationDuration(1);
			log.shown.setTransformation(logShape(log.way, log.rolled / (LOG_GIRTH / 2)));
			if (tickCount % 2 == 0) {
				dirt(level, next, 3, LOG_SPAN / 3, 0.05);
			}
			if (tickCount % 4 == 0) {
				surface(level,next,.61F,.84F);
			}
			Vec3 right = new Vec3(-log.way.z, 0, log.way.x);
			for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
				log.shown.getBoundingBox().inflate(TimbermaulRules.LOG_WIDTH + 0.5, 2.5, TimbermaulRules.LOG_WIDTH + 0.5),
				e -> e != this && e.isAlive() && Targets.canHarm(this, e))) {
				Vec3 rel = victim.position().subtract(log.from);
				if (!log.hit.contains(victim.getUUID())
					&& TimbermaulRules.bowls(rel.dot(log.way), rel.dot(right), victim.getY() - next.y, log.rolled)
					&& hit(level, victim, TimbermaulRules.LOG_DAMAGE)) {
					log.hit.add(victim.getUUID());
					shove(victim, log.way.scale(0.8), 0.4);
				}
			}
		}
	}

	private void dropLogs() {
		for (Log log : logs) {
			log.shown.discard();
		}
		logs.clear();
	}

	@Override
	public void remove(RemovalReason reason) {
		dropLogs();
		super.remove(reason);
	}

	/** The dig: its back on whoever got behind it, scrabbling, then earth flung back in a spray that blinds. */
	private void dig(ServerLevel level) {
		hold();
		long s = since();
		int tell = tell();
		LivingEntity target = getTarget();
		if(target!=null && s<tell-9){
			// It keeps its back to them as they go round, its rump square on them.
			dir = flat(position().subtract(target.position()), dir);
		}
		face(dir);
		double cone = roused ? TimbermaulRules.ROUSED_DIG_CONE : TimbermaulRules.DIG_CONE;
		int half = (int) Math.toDegrees(Math.acos(-cone));
		if (s < tell) {
			if(s==tell-9)Omen.TAIGA.fan(level,position(),dir.scale(-1),0,TimbermaulRules.DIG_RANGE,
				half,Height.FULL,0xcf9d5a,9+TimbermaulRules.DIG_SPRAY,false);
			if (s % 3 == 1) {
				dirt(level, position().add(dir.scale(1.2)), 5, 0.4, 0.1);
			}
			if (s % 5 == 0) {
				if(s%10==0)sound(level,TimberSound.at(this,"heel_left"),"matter_slide",.61F,.97F);
			}
			return;
		}
		long into = s - tell;
		if (into < TimbermaulRules.DIG_SPRAY) {
			if (into == 0) {
				sound(level,TimberSound.at(this,"heel_right"),"matter_grains",1.03F,.92F);
				surface(level,position().subtract(dir),.69F,.91F);
			}
			if (into % 2 == 0) {
				BlockParticleOption earth = new BlockParticleOption(ParticleTypes.BLOCK, ground(level, position()));
				for (int i = 0; i < 8; i++) {
					double a = Math.toRadians(180 + (random.nextDouble() * 2 - 1) * half);
					Vec3 way = arcAt(Math.toDegrees(a), 1).subtract(position());
					level.sendParticles(earth, getX() - dir.x * 1.2, getY() + 0.6, getZ() - dir.z * 1.2, 0,
						way.x, 0.25 + random.nextDouble() * 0.2, way.z, 0.6 + random.nextDouble() * 0.4);
				}
			}
			for (LivingEntity victim : prey(level, TimbermaulRules.DIG_RANGE + 1)) {
				Vec3 to = victim.position().subtract(position());
				if (!struck.contains(victim.getUUID()) && TimbermaulRules.inSpray(to.horizontalDistance(), dir.dot(flat(to, dir)), roused)
					&& Math.abs(to.y)<2.5 && hasLineOfSight(victim) && hit(level,victim,TimbermaulRules.DIG_DAMAGE)) {
					struck.add(victim.getUUID());
					shove(victim, flat(to, dir).scale(0.3), 0.1);
					victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0), this);
					victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
				}
			}
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	/** The hug, roused: reared up wide, then falling forward on whoever stands before it and pinning them. */
	private void hug(ServerLevel level, @Nullable LivingEntity target) {
		hold();
		long s = since();
		int tell = tell();
		if (s < tell) {
			if(target!=null && s<tell-10){
				faceTo(target);
				spot = floor(position().add(dir.scale(TimbermaulRules.HUG_AHEAD)));
			}
			face(dir);
			if(s==tell-10)Omen.CLAW.field(level,spot,0,TimbermaulRules.HUG_RADIUS,Height.FULL,
				0xffcf75,10+TimbermaulRules.HUG_FALL,false);
			return;
		}
		face(dir);
		if (s - tell == TimbermaulRules.HUG_FALL - 1) {
			surface(level,spot,1.12F,.78F);
			dirt(level, spot, 20, 1.0, 0.1);
			LivingEntity caught = null;
			double best = Double.MAX_VALUE;
			for (LivingEntity victim : prey(level, TimbermaulRules.HUG_AHEAD + TimbermaulRules.HUG_RADIUS + 1)) {
				Vec3 to = victim.position().subtract(spot);
				double across = to.horizontalDistance();
				if(across<best && TimbermaulRules.inRing(across,to.y,TimbermaulRules.HUG_RADIUS) && hasLineOfSight(victim)) {
					caught = victim;
					best = across;
				}
			}
			if (caught != null && hit(level, caught, TimbermaulRules.HUG_MAUL)) {
				pinned = caught.getUUID();
				broke = 0;
				pose(TimbermaulRules.PINNED, 0, TimbermaulRules.HUG_HOLD);
				voice(level,"growl",1.03F,.96F);
			} else {
				pose(TimbermaulRules.SPRAWLED, 0, TimbermaulRules.SPRAWLED_TICKS);
				voice(level,"breath",1.04F,.86F);
			}
			return;
		}
		if (left == 0) {
			settle();
		}
	}

	private @Nullable LivingEntity held(ServerLevel level) {
		return pinned != null && level.getEntity(pinned) instanceof LivingEntity victim && victim.isAlive() && victim.distanceTo(this) <= 6
			? victim : null;
	}

	/** Lying on whoever it caught: holding them and mauling now and then, until they strike it off them or it throws them. */
	private void pinned(ServerLevel level) {
		hold();
		face(dir);
		LivingEntity victim = held(level);
		if (victim == null) {
			pinned = null;
			pose(TimbermaulRules.SPRAWLED, 0, TimbermaulRules.SPRAWLED_TICKS / 2);
			return;
		}
		victim.setDeltaMovement(spot.subtract(victim.position()).scale(0.5));
		victim.needsSync = true;
		victim.resetFallDistance();
		if (broke >= TimbermaulRules.HUG_BREAK) {
			// Struck hard enough, it rolls off them, sprawled.
			pinned = null;
			shove(victim, dir.scale(0.3), 0.2);
			pose(TimbermaulRules.SPRAWLED, 0, TimbermaulRules.SPRAWLED_TICKS);
			voice(level,"effort",.84F,1.16F);
			return;
		}
		long s = since();
		if (s > 0 && s % TimbermaulRules.HUG_MAUL_EVERY == 0 && hit(level, victim, TimbermaulRules.HUG_MAUL)) {
			voice(level,"bite",.91F,1.12F);
			level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 0.5, victim.getZ(), 8, 0.3, 0.2, 0.3, 0.2);
		}
		if (left == 0) {
			pinned = null;
			shove(victim, dir.scale(TimbermaulRules.HUG_THROW), 0.5);
			voice(level,"effort",.85F,.85F);
			settle();
		}
	}

	/** The roar at half health: reared up, then a roar that throws everyone near back and weakens them; it fights on roused. */
	private void roar(ServerLevel level) {
		hold();
		face(dir);
		long s = since();
		if(s==1)Omen.TAIGA.field(level,position(),0,TimbermaulRules.ROAR_RADIUS,Height.FULL,
			0xffb560,TimbermaulRules.ROAR_TELL,false);
		if (s == TimbermaulRules.ROAR_TELL) {
			mood(true);
			Omen.CLAW.field(level,position(),0,TimbermaulRules.ROAR_RADIUS,Height.FULL,0xffb759,7,true);
			voice(level,"roar",1.44F,.95F);
			level.sendParticles(MOSS, getX(), getY() + 1.5, getZ(), 30, 1.6, 0.6, 1.6, 0.2);
			level.sendParticles(ParticleTypes.CLOUD, getX() + dir.x * 1.6, getY() + 2.2, getZ() + dir.z * 1.6, 20, 0.8, 0.4, 0.8, 0.1);
			for (LivingEntity victim : prey(level, TimbermaulRules.ROAR_RADIUS)) {
				if (victim.distanceTo(this) <= TimbermaulRules.ROAR_RADIUS) {
					shove(victim, flat(victim.position().subtract(position()), dir).scale(TimbermaulRules.ROAR_PUSH), 0.35);
					victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, TimbermaulRules.ROAR_WEAKNESS, 0), this);
				}
			}
		}
		if (left == 0) {
			deck.clear();
			settle();
		}
	}

	// ------------------------------------------------------------------ reach, marks and sound

	/** A point on the ground about it, at an angle off the way it faces (to its right positive) and a distance out. */
	private Vec3 arcAt(double degrees, double reach) {
		double a = Math.toRadians(degrees);
		Vec3 right = new Vec3(-dir.z, 0, dir.x);
		return floor(position().add(dir.scale(Math.cos(a) * reach)).add(right.scale(Math.sin(a) * reach)));
	}


	/** Whoever it may strike within a reach of it. */
	private List<LivingEntity> prey(ServerLevel level, double range) {
		return level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range, 3, range),
			e -> e != this && e.isAlive() && Targets.canHarm(this, e));
	}

	/** A blow from it, scaled to its tier; whether it landed. */
	private boolean hit(ServerLevel level, LivingEntity victim, double damage) {
		float hp=victim.getHealth(),ward=victim.getAbsorptionAmount();
		boolean admitted=victim.hurtServer(level, damageSources().mobAttack(this), tier().hit(damage));
		if(admitted && (victim.getHealth()<hp || victim.getAbsorptionAmount()<ward)){
			var mark=victim.getBoundingBox().getCenter();
			sound(level,mark,victim.getArmorValue()>0?"yard_plates":"yard_check",.84F,.91F);
		}
		return admitted;
	}

	/** Whoever it struck thrown across the ground and up. */
	private static void shove(LivingEntity victim, Vec3 push, double lift) {
		victim.setDeltaMovement(victim.getDeltaMovement().add(push.x, lift, push.z));
		victim.needsSync = true;
	}

	/** The way across the ground along a vector, or the fallback if it has none. */
	private static Vec3 flat(Vec3 v, Vec3 fallback) {
		Vec3 f = new Vec3(v.x, 0, v.z);
		return f.lengthSqr() < 1e-6 ? fallback : f.normalize();
	}

	/** The way across the ground at a yaw. */
	private static Vec3 ahead(double yaw) {
		double r = Math.toRadians(yaw);
		return new Vec3(-Math.sin(r), 0, Math.cos(r));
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
		return state.isAir() ? Blocks.PODZOL.defaultBlockState() : state;
	}

	private void sound(ServerLevel level,Vec3 at,String key,float gain,float pitch) {
		TimberSound.play(level,this,at,key,gain,pitch);
	}

	private void voice(ServerLevel level,String call,float gain,float pitch) {
		sound(level,TimberSound.at(this,"jaw"),"timbermaul_"+call,gain,pitch);
	}

	private void surface(ServerLevel level,Vec3 at,float gain,float pitch) {
		sound(level,at.add(0,.13,0),TimberSound.footing(ground(level,at)),gain,pitch);
	}

	private void paw(ServerLevel level,boolean left,float gain) {
		var foot=TimberSound.at(this,left?"paw_left":"paw_right");
		sound(level,foot,"timbermaul_paw",gain,left?.96F:1.04F);
	}

	private void dirt(ServerLevel level, Vec3 at, int count, double spread, double speed) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground(level, at)), at.x, at.y + 0.1, at.z, count, spread, 0.1, spread, speed);
	}

	// ------------------------------------------------------------------ blows

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		int move = move();
		boolean reared = (move == TimbermaulRules.CRUSH || move == TimbermaulRules.HUG) && since() < tell();
		float before = getHealth();
		boolean hit = super.hurtServer(level, source, TimbermaulRules.hurt(damage, move));
		if (!hit) {
			return false;
		}
		pressed++;
		if (isAlive() && TimbermaulRules.topples(damage, reared)) {
			// Struck hard while reared up tall, it goes over on its back.
			noPhysics = false;
			pose(TimbermaulRules.TOPPLED, 0, TimbermaulRules.TOPPLED_TICKS);
			sound(level,position().add(0,.23,0),"matter_slam",1.04F,.81F);
			dirt(level, position(), 24, 1.2, 0.15);
		} else if (move == TimbermaulRules.PINNED) {
			broke += Math.max(0, before - getHealth());
		}
		if (source.getEntity() instanceof LivingEntity attacker && Targets.canHarm(this, attacker)) {
			if (getTarget() == null) {
				setTarget(attacker);
			}
			wary = null;
		}
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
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

	// ------------------------------------------------------------------ sounds

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return WildercordSounds.kit("timbermaul_breath");
	}

	@Override
	public float getVoicePitch() {
		return .95F + random.nextFloat() * .1F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return level().isClientSide()?null:WildercordSounds.kit("timbermaul_hurt");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return level().isClientSide()?null:WildercordSounds.kit("timbermaul_death");
	}

	@Override
	public void makeSound(@Nullable SoundEvent sound) {
		if(sound==null)return;
		String name;
		if(sound==WildercordSounds.kit("timbermaul_breath"))name="breath";
		else if(sound==WildercordSounds.kit("timbermaul_hurt"))name="hurt";
		else if(sound==WildercordSounds.kit("timbermaul_death"))name="death";
		else{
			super.makeSound(sound);
			return;
		}
		if(!(level() instanceof ServerLevel level))return;
		float rate=getVoicePitch();
		boolean resting=name.equals("breath");
		if(resting && (move()!=TimbermaulRules.IDLE || getTarget()!=null))return;
		voice(level,name,resting?.58F:name.equals("death")?1.17F:.85F,rate);
	}

	@Override
	protected float getSoundVolume() {
		return 1.4F;
	}

	private boolean lead;

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		if(level() instanceof ServerLevel level && move()==TimbermaulRules.IDLE){
			lead=!lead;
			paw(level,lead,.46F);
		}
	}
}
