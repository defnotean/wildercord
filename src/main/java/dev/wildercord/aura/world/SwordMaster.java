package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.SlippingSteel;
import dev.wildercord.aura.AuraFx;
import dev.wildercord.aura.AuraGuard;
import dev.wildercord.aura.AuraFxRules;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.BreathingMethods;
import dev.wildercord.aura.CastHitRules;
import dev.wildercord.aura.Stance;
import dev.wildercord.aura.Crescents;
import dev.wildercord.cast.RuneBolt;
import dev.wildercord.cast.Statuses;
import dev.wildercord.cast.feel.Feels;
import dev.wildercord.player.WildercordAttachments;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * An explicitly challenged endgame swordsman, separate from the travelling teachers. Only players who opt in can be
 * targeted. Sixteen schools use different committed patterns; every strike has a tell, a locked aim and an exposed recovery.
 * Encounters are deliberately temporary: quitting, leaving the arena or restarting never leaves a hostile boss in a town.
 */
public final class SwordMaster extends AuraFighter implements Enemy {
	private static final EntityDataAccessor<Integer> DATA_ATTACK = SynchedEntityData.defineId(SwordMaster.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> DATA_ATTACK_BEGIN = SynchedEntityData.defineId(SwordMaster.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Float> DATA_ATTACK_AIM_PITCH = SynchedEntityData.defineId(SwordMaster.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> DATA_TECHNIQUE = SynchedEntityData.defineId(SwordMaster.class, EntityDataSerializers.INT);
	private static final Set<SwordMaster> ACTIVE = new LinkedHashSet<>();
	private record Introduction(UUID teacher, long until) {}
	private static final Map<UUID, Introduction> INTRODUCTIONS = new HashMap<>();
	private final Set<UUID> participants = new LinkedHashSet<>();
	private final Map<UUID, Long> invitations = new HashMap<>();
	private final MasterSignal signal = new MasterSignal();
	private final ServerBossEvent bar = new ServerBossEvent(getUUID(), getType().getDescription(),
		BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
	private BlockPos home;
	private UUID challenger, waitingFor;
	private long waitingUntil;
	private MasterArrival arrival;
	private long begins, expires, recoverUntil, attackAt, redirectReadyAt, erasedFxAt, dodgeUntil, breathingUntil, approachStarted;
	private double aura = MastersRules.AURA_MAX;
	private Vec3 dodgeDirection = Vec3.ZERO;
	/** Evasion focus (see {@link MastersRules#evadeFocus}); negative until the trial begins and it fills. */
	private double evadeFocus = -1;
	private boolean auraFixed;
	private long sidestepReadyAt;
	private int discipline, sequence, partySize = 1, quiet;
	private boolean guardNext;
	/** When it last lost health; regeneration waits {@link MastersRules#REGEN_DELAY} after it. */
	private long lastCut;
	private final MasterRespite respite = new MasterRespite();
	private MastersRules.Move attack;
	private Vec3 lockedAim, lockedOrigin;
	private EmberAfterburn afterburn;
	private EmberKiln kiln;
	private long kilnReadyAt;
	// ---- masters-a pack: the Rime, Thunder, Verdant and Hollow signature in flight
	private ElementalSignature signature;
	private long signatureReadyAt;
	private StoneMarch march;
	private long marchReadyAt;
	// ---- masters-b pack
	private MastersPackBSignature packB;
	private long packBReadyAt;
	// ---- methods-a pack
	private MethodsASignature methodsA;
	private long methodsAReadyAt;
	private MethodsASignatureRules.Receipt methodsAReceipt = MethodsASignatureRules.Receipt.NONE;
	private MasterPursuit pursuit;
	private long pursuitReadyAt;
	private GaleReprise reprise;
	private StoneFracture fracture;
	private long fractureReadyAt;
	private long repriseReadyAt;
	private MasterOrdinaryPlanner ordinaryPlanner;
	private boolean ordinaryReleaseConsumed;
	private MasterTechniques.Technique technique;
	// The integer footprint and fractional offset retain sub-pixel
	// precision even on a distant trial at the world border.
	private static final EntityDataAccessor<BlockPos> EDGE_BLOCK = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.BLOCK_POS);
	private static final EntityDataAccessor<org.joml.Vector3fc> EDGE_OFFSET = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.VECTOR3);
	private static final EntityDataAccessor<Float> EDGE_YAW = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> EDGE_TICK = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> EDGE_VOLLEY = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> EDGE_TELL = SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.INT);
	private SwordApproach approach;
	private Vec3 firstMark;
	private SchoolExchange exchange;
	private int lastForm, priorForm;
	/** Temporary training observations belong to this encounter only.
	 * A change of opponent can never transfer the previous pupil's habits. */
	private final Map<UUID,SecondIntention.Visitor> readings=new HashMap<>();
	private UUID showing;
	private long untilDraw;
	private int drewOn=-1;
	private boolean hitThisBeat;
	private MasterPressure.Route pressureRoute;
	private boolean gauntlet;
	private static final EntityDataAccessor<Long> PROBE =
		SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Boolean> IN_TRIAL =
		SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.BOOLEAN);
	/** Never set for a summon, command trial or part of a gauntlet.
	 * A late observer joins the same presentation on the server clock. */
	private static final EntityDataAccessor<Long> UNCLASP =
		SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.LONG);
	private long latchSound=-1;
	public long unclasp(){return entityData.get(UNCLASP);}
	private static final EntityDataAccessor<Long> GUARD_TOUCH =
		SynchedEntityData.defineId(SwordMaster.class,EntityDataSerializers.LONG);
	private MasterCrossing.Reply guardReply;
	private final MasterRiposte ripostes=new MasterRiposte();

	int returnRank(ServerPlayer visitor){
		return ripostes.landedAt(visitor.getUUID(),level().getGameTime());
	}

	void turnedBy(ServerPlayer visitor){
		if(isNoAi() || !techniques || !canHarmParticipant(visitor))return;
		ripostes.caught(visitor.getUUID(),level().getGameTime(),visitor.getLastHurtByMobTimestamp());
		visitor.sendOverlayMessage(Component.translatable("message.wildercord.master.caught"));
	}

	/** Use the main, fully charged weapon stroke. The ordinary guard,
	 * evade, armour, hurt timer and defeat checks still run exactly once. */
	public boolean returnBlow(ServerPlayer player,DamageSource source,float strength,float force,
			float total,java.util.function.Function<Float,Boolean> hurt){
		if(!source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) ||
			source.getDirectEntity()!=player || source.getEntity()!=player || isNoAi() ||
			!canHarmParticipant(player) || !player.isWithinEntityInteractionRange(this,0) ||
			!player.hasLineOfSight(this))return hurt.apply(total);
		long now=level().getGameTime();
		boolean open=attack==null && !guarding() && !state(DASH) &&
			(now<recoverUntil || now<breathingUntil || staggered() || Stance.opened(this));
		var stroke=ripostes.weigh(player.getUUID(),now,player.getLastHurtByMobTimestamp(),
			open,strength,force,getMaxHealth(),partySize);
		if(stroke==null)return hurt.apply(total);
		float hp=getHealth();
		boolean admitted=hurt.apply(total+stroke.bonus());
		if(admitted && getHealth()<hp){
			ripostes.landed(stroke);
			player.sendOverlayMessage(Component.translatable("message.wildercord.master.returned",stroke.rank()));
			if(level() instanceof ServerLevel server){
				var mark=getBoundingBox().getCenter();
				Vec3 toward=player.getEyePosition().subtract(mark).normalize();
				FenceSound.at(server,mark.add(toward.scale(.28)),FenceSound.Cut.GLANCE,true,.67,pace().pitch);
				server.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,mark.x,mark.y,mark.z,
					4+stroke.rank()*3,.21,.36,.21,.073);
			}
		}
		return admitted;
	}

	public long guardContact(){return entityData.get(GUARD_TOUCH);}

	private int currentPhase(){return MastersRules.phase(getHealth(),getMaxHealth());}
	private SchoolReading lesson(){return SchoolReading.of(school());}

	private void notice(LivingEntity p,long now){
		if(!techniques || !(p instanceof ServerPlayer player) || !participant(p) || !hasLineOfSight(p))return;
		var book=readings.computeIfAbsent(p.getUUID(),k->new SecondIntention.Visitor(
			MasterRematch.arrive(player,school(),now,gauntlet && k.equals(challenger))));
		var hand=p.getMainHandItem();
		boolean shot=hand.is(Items.BOW) || hand.is(Items.CROSSBOW);
		book.observe(now,position(),p.position(),p.getHealth(),p.isBlocking(),shot,p.onGround());
		book.pressure.footwork.watch(now,p.position(),p.getHealth());
	}
	SecondIntention.Habit habit(LivingEntity target){
		var book=readings.get(target.getUUID());
		return book==null?SecondIntention.Habit.NONE:book.habit(level().getGameTime());
	}
	int probes(LivingEntity target){
		var b=readings.get(target.getUUID());
		return b==null?0:b.tests();
	}

	Vec3 readMark(LivingEntity p,int tell,boolean flight){
		var book=readings.get(p.getUUID());
		if(!techniques || sequence==0 || book==null)return p.position();
		int ticks=flight?tell+(int)Math.round(distanceTo(p)/slashSpeed()):tell;
		return book.mark(position(),p.position(),level().getGameTime(),ticks,lesson(),currentPhase(),flight);
	}

	Vec3 readOpening(LivingEntity visitor,MasterTechniques.Technique opening){
		var teacher=readings.get(visitor.getUUID());
		var original=readMark(visitor,opening.impact(0),false);
		if(!techniques || sequence==0 || teacher==null)return original;
		return teacher.pressure.anticipate(level().getGameTime(),opening,position(),visitor.position(),
			original,lesson(),currentPhase());
	}

	Vec3 readTurn(LivingEntity visitor,SchoolForms.Beat beat,Vec3 bearing,double range,Vec3 mark){
		var book=readings.get(visitor.getUUID());
		if(!techniques || sequence==0 || book==null)return mark;
		return book.pivot(position(),visitor.position(),level().getGameTime(),beat,bearing,lesson(),range,mark);
	}

	/** A runner gets a real approach after a crescent. Both navigation
	 * goals come from the same observation. Nothing controls a paid
	 * attack until a fresh, legal opening succeeds below. */
	private boolean pressRunner(ServerLevel level,LivingEntity target,SecondIntention seen,long now){
		if(!techniques || seen==null || !onGround() || !hasLineOfSight(target)
				|| Math.abs(getY()-target.getY())>1.25
				|| pressureRoute!=null && pressureRoute.close(distanceTo(target))){
			stopRoute();
			return false;
		}
		if(pressureRoute==null){
			if(approachStarted!=0 || !seen.pressure.fence(now,distanceTo(target),target.getY()-getY(),seen.habit(now)))
				return false;
			var route=seen.pressure.pursuit(lesson(),position(),target.position(),seen.across(),
				seen.outward(),currentPhase());
			if(!safeMotion(level,route.first().subtract(position())) || !safeMotion(level,route.second().subtract(position())))
				return false;
			pressureRoute=route;
			approachStarted=now;
			endOrdinaryPhrase();
		}
		int age=(int)(now-approachStarted);
		var mark=pressureRoute.point(age);
		if(!pressureRoute.advance(age) || !safeMotion(level,mark.subtract(position()))){
			stopRoute();
			return false;
		}
		if(age==0 || age==pressureRoute.turn()){
			var step=pressureRoute;
			if(!getNavigation().moveTo(mark.x,mark.y,mark.z,step.speed())){
				stopRoute();
				return false;
			}
			if(age==0){
				if(seen.pressure.firstApproach() && target instanceof ServerPlayer p)
					p.sendOverlayMessage(Component.translatable("message.wildercord.master.foot").withColor(auraColor()));
				seen.pressure.advanced();
			}
			FenceSound.at(level,position(),age==0?FenceSound.Cut.PLANT:FenceSound.Cut.PIVOT,true,.51,pace().pitch);
		}else if(age>pressureRoute.turn() && getNavigation().isDone()){
			stopRoute();
			return false;
		}
		getLookControl().setLookAt(target,28,28);
		return true;
	}

	private void stopRoute(){
		if(pressureRoute==null)return;
		pressureRoute=null;
		getNavigation().stop();
	}

	private void abandonPressure(){
		guardReply=null;
		stopRoute();
		if(getTarget()!=null){
			var notes=readings.get(getTarget().getUUID());
			if(notes!=null){
				notes.pressure.cancel();
				notes.rematch.cancel();
			}
		}
	}

	private void fold(){
		if(showing!=null){
			showing=null;
			entityData.set(PROBE,0L);
		}
	}
	/** A false draw spends time, never produces steel, and is easy
	 * to interrupt. Even a player baited into a step will see a full
	 * second warning when the actual attack commits. */
	private boolean tempt(LivingEntity p,long now){
		if(!techniques || attack!=null || pressureRoute!=null || guardReply!=null || !(p instanceof ServerPlayer visitor))return false;
		if(showing!=null){
			if(!showing.equals(p.getUUID()) || now>=untilDraw || !hasLineOfSight(p) ||
					p.hasAttached(WildercordAttachments.CHARGE)){
				fold();return false;
			}
			getNavigation().stop();
			return true;
		}
		var book=readings.get(p.getUUID());
		if(book==null || drewOn==sequence || lastForm==0 || attackAnimation()!=0 ||
				p.hasAttached(WildercordAttachments.CHARGE) || !hasLineOfSight(p) ||
				!book.draw(lesson(),now,sequence,currentPhase(),distanceTo(p)))return false;
		var manner=dev.wildercord.folk.Life.history(this).nature();
		int wait=lesson().delay(currentPhase(),MasterVictories.progress(visitor).cleared(school()),
			manner.value(getUUID(),dev.wildercord.folk.Temperament.Trait.PATIENCE),
			manner.value(getUUID(),dev.wildercord.folk.Temperament.Trait.PRIDE),
			getRandom().nextInt(5));
		showing=p.getUUID();drewOn=sequence;untilDraw=now+wait;
		book.showed(now);
		faceTarget(p);
		getNavigation().stop();
		// No projected body, common attack sound, damage or cast banner.
		entityData.set(PROBE,(now<<6)|wait);
		Feels.sound((ServerLevel)level(),position(),"aura_breath",.59F,pace().pitch*.83F);
		return true;
	}
	public int falseDraw(){return entityData.get(PROBE)==0?0:lessonForView().offer();}
	private SchoolReading lessonForView(){return SchoolReading.of(SchoolCadence.of(method().id()).ordinal());}
	public float chamber(float partial){
		long timing=entityData.get(PROBE);
		if(timing==0)return 0;
		float t=(level().getGameTime()-(timing>>6)+partial)/(timing&63);
		if(t<=0 || t>=1)return 0;
		float f=Math.clamp(Math.min(t/.43F,(1-t)/.28F),0,1);
		return f*f*(3-2*f);
	}

	private int techniqueStrike;
	private long techniqueBegan;
	private final java.util.ArrayDeque<Integer> recentTechniques = new java.util.ArrayDeque<>();
	/** Scripted signature fixtures pin exact ordinary exchanges; live fights always draw combos. */
	private boolean techniques = true;
	private int packSchool = -1;

	public SwordMaster(EntityType<? extends SwordMaster> type, Level level) {
		super(type, level);
		xpReward = 0; // Repeatable practice must not become a free experience farm.
		setPersistenceRequired();
		setDropChance(EquipmentSlot.MAINHAND, 0);
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
		setStage(AuraRules.SOVEREIGN);
		setDiscipline(MastersRules.EMBER);
		setState(DRAWN, true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ATTACK, 0);
		builder.define(PROBE,0L);
		builder.define(IN_TRIAL,false);
		builder.define(UNCLASP,-1L);
		builder.define(GUARD_TOUCH,MasterCrossing.CLEAR);
		builder.define(DATA_ATTACK_BEGIN, 0L);
		builder.define(DATA_ATTACK_AIM_PITCH, 0F);
		builder.define(DATA_TECHNIQUE, 0);
		builder.define(EDGE_BLOCK,BlockPos.ZERO);
		builder.define(EDGE_OFFSET,new org.joml.Vector3f());
		builder.define(EDGE_YAW,0F);
		builder.define(EDGE_TICK,0);
		builder.define(EDGE_VOLLEY,1);
		builder.define(EDGE_TELL,0);
	}

	/** 0 is idle; otherwise the move's ordinal plus one. IDs 1–4 remain the original four attacks. Server-authored. */
	/** Immutable future pose for a tracking client. The tick is relative to
	 * the accepted combo clock. Never extrapolate from walk animation. */
	public int edgeTick() { return entityData.get(EDGE_TICK); }
	public int edgeTell() { return entityData.get(EDGE_TELL); }
	public java.util.List<Double> volley() { return MastersRules.volleyAngles(entityData.get(EDGE_VOLLEY)); }
	public float edgeYaw() { return entityData.get(EDGE_YAW); }
	public Vec3 edgeFoot() {
		var rest=entityData.get(EDGE_OFFSET);
		return Vec3.atLowerCornerOf(entityData.get(EDGE_BLOCK)).add(rest.x(),rest.y(),rest.z());
	}

	private void offer(SwordApproach path,int tick) {
		approach=path;
		var block=BlockPos.containing(path.landing());
		entityData.set(EDGE_BLOCK,block);
		entityData.set(EDGE_OFFSET,path.landing().subtract(Vec3.atLowerCornerOf(block)).toVector3f());
		entityData.set(EDGE_YAW,path.yaw());
		entityData.set(EDGE_TELL,path.tell());
		entityData.set(EDGE_TICK,tick);
		turnToEdge();
	}

	private void turnToEdge() {
		float yaw=edgeYaw();
		setYRot(yaw);
		setYHeadRot(yaw);
		setYBodyRot(yaw);
	}

	void plantReply(Vec3 aim,int window) {
		offer(SwordApproach.planted(position(),aim,pace(),window),attackTellTicks());
	}

	void lockSignature(Vec3 aim,int tick,int window) {
		offer(SwordApproach.planted(position(),aim,pace(),window),tick);
	}

	private void clearSteel() {
		entityData.set(EDGE_TICK,0);
		approach=null;
	}

	/** One non-tracking step per tick. A blocked step loses its remaining
	 * distance. Never recover it by clipping, jumping, or teleporting. */
	private void advanceSteel(ServerLevel level,long now) {
		if(approach==null) return;
		int remaining=(int)(attackAt-now);
		var delta=approach.step(remaining);
		if(delta.lengthSqr()>1.0E-9 && safeMotion(level,delta)) {
			move(net.minecraft.world.entity.MoverType.SELF,delta);
		}
		setDeltaMovement(0,getDeltaMovement().y,0);
		if(position().distanceToSqr(approach.at(remaining))>.0025) {
			// An unexpected obstruction during the last part of a tell
			// cancels contact instead of moving a committed danger.
			if(remaining<5) clearSteel();
			else offer(SwordApproach.planted(position(),approach.aim(),pace(),remaining),edgeTick());
		}
		if(approach!=null) {
			turnToEdge();
			if(remaining==2 && now-lastFootfall>2) MasterSound.plant(level,this,approach);
		}
	}

	// A vanilla step on the same landing already sounded its material.
	private long lastFootfall=-10;
	@Override
	protected void playStepSound(BlockPos pos,net.minecraft.world.level.block.state.BlockState state) {
		if(level() instanceof ServerLevel server) lastFootfall=server.getGameTime();
		super.playStepSound(pos,state);
	}

	BladeSweep steel() {
		if(edgeTick()<=0 || position().distanceToSqr(edgeFoot())>.0025) return null;
		return BladeMotion.of(this,edgeTick()).sweep(edgeYaw(),getScale(),getMainArm()==net.minecraft.world.entity.HumanoidArm.LEFT);
	}

	MasterFootwork.Counts departures(LivingEntity target){
		var book=readings.get(target.getUUID());
		return book==null?MasterFootwork.Counts.NONE:book.pressure.footwork.counts();
	}

	int rememberedExchanges(LivingEntity target,boolean responses){
		var book=readings.get(target.getUUID());
		return book==null?0:responses?book.rematch.continuations():book.rematch.tests();
	}

	MasterPressure.Result trialNotes(LivingEntity target){
		var book=readings.get(target.getUUID());
		return book==null?MasterPressure.Result.NONE:book.pressure.results();
	}

	boolean replyTouches(ServerPlayer player) {
		var contact=steel();
		return contact!=null && WeaponPath.meet(this,contact,position(),player)!=null;
	}

	private void commitStrike(LivingEntity target) {
		var combo=technique;
		var strike=combo.strikes().get(techniqueStrike);
		var signature=MethodsBMasters.signature(combo.key());
		int impact=combo.impact(techniqueStrike);
		if(exchange!=null) {
			offer(exchange.line(this,target,techniqueStrike),impact);
			return;
		}
		// Toll repeats the first exact bearing and Coil returns to the
		// first footprint. Other cuts read the opponent anew between hits.
		boolean repeat=signature==MethodsBSignatureRules.Signature.TOLL
			|| signature==MethodsBSignatureRules.Signature.COIL;
		if(repeat && techniqueStrike>0 && approach!=null) {
			offer(SwordApproach.planted(position(),approach.aim(),pace(),strike.tell()),impact);
		} else {
			var mark=repeat || techniqueStrike==0?firstMark:readMark(target,strike.tell(),false);
			double drive=strike.step()*1.8;
			var path=SwordApproach.plan(position(),mark,flatLook(),pace(),strike.tell(),
				0,drive,Math.max(0,distanceTo(target)-2.66)+drive,strike.mirrored());
			offer(path,impact);
		}
	}

	public int attackAnimation() { return entityData.get(DATA_ATTACK); }

	/** Accepted crescent elevation in degrees (positive down), held through its entire recovery. */
	public float attackAimPitch() { return entityData.get(DATA_ATTACK_AIM_PITCH); }

	/** Package-private: lets a scripted fixture hold the Master to its plain single-strike pattern. */
	void plainOrdinaryOnly() { techniques = false; }

	/** The named combo being performed, or zero between techniques. */
	public int technique() { return entityData.get(DATA_TECHNIQUE); }

	private MasterTechniques.Technique syncedTechnique() {
		return attackAnimation() == MastersRules.Move.TECHNIQUE.ordinal() + 1 ? MasterTechniques.byId(technique()) : null;
	}

	public float attackElapsed(float partial) {
		return attackAnimation() == 0 ? 0 : Math.max(0, level().getGameTime() - entityData.get(DATA_ATTACK_BEGIN) + partial);
	}

	// A late-tracking client knows the synced method even when it has no
	// copy of the server-only discipline and pack school fields.
	private SchoolCadence pace() { return SchoolCadence.of(method().id()); }

	public int attackTellTicks() {
		MasterTechniques.Technique combo = syncedTechnique();
		if (combo != null) return combo.lastImpact();
		int move = attackAnimation() - 1;
		return move < 0 || move >= MastersRules.Move.values().length ? 0 : pace().tell(MastersRules.Move.values()[move]);
	}

	/** The hit occupies the first recovery tick; visual recovery is the remaining ticks. */
	public int attackActiveTicks() { return attackAnimation() == 0 ? 0 : 1; }

	public int attackRecoveryTicks() {
		MasterTechniques.Technique combo = syncedTechnique();
		if (combo != null) return combo.recovery() - 1;
		int move = attackAnimation() - 1;
		return move < 0 || move >= MastersRules.Move.values().length ? 0 : pace().recovery(MastersRules.Move.values()[move]) - 1;
	}

	public static void init() {
		MasterVictories.init();
		MasterRematch.init();
		ServerLivingEntityEvents.AFTER_DAMAGE.register((target,source,base,taken,blocked)->{
			if(!blocked && taken>0 && target instanceof ServerPlayer visitor && source.getEntity() instanceof SwordMaster master)
				master.ripostes.interrupt(visitor.getUUID());
			if(blocked && base>0 && source.getDirectEntity() instanceof SwordMaster)
				MasterHitReceipt.shield(target,source);
		});
		// Vanilla only unloads saved entities through setRemoved; temporary trials need this chunk hook too.
		// CHUNK_UNLOAD runs outside the entity manager's tracking-change iteration, so discarding is safe here.
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
			for (SwordMaster master : new ArrayList<>(ACTIVE)) {
				if (master.level() == level && master.chunkPosition().equals(chunk.getPos())) master.discard();
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			for (SwordMaster master : new ArrayList<>(ACTIVE)) master.closeEncounter();
			INTRODUCTIONS.clear();
		});
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, MastersRules.HEALTH)
			.add(Attributes.ARMOR, MastersRules.ARMOUR).add(Attributes.MOVEMENT_SPEED, 0.38)
			.add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.FOLLOW_RANGE, MastersRules.ARENA_RADIUS)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.65);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		// No vanilla MeleeAttackGoal: it would bypass the visible commitment and recovery.
	}

	public void setDiscipline(int value) {
		discipline = MastersRules.discipline(value);
		if (ElementalMasters.owns(discipline)) setMethod(ElementalMasters.method(discipline)); else // ---- masters-a pack
		setMethod(MastersPackB.owns(discipline) ? MastersPackB.method(discipline) // ---- masters-b pack
			: MethodsAMasters.owns(discipline) ? MethodsAMasters.method(discipline) : switch (discipline) { // ---- methods-a pack
			case MastersRules.GALE -> BreathingMethods.GALE;
			case MastersRules.STONE -> BreathingMethods.STONE;
			default -> BreathingMethods.EMBER;
		});
		// The school's own blade on the master's sword. It never drops, so the look cannot leave the fight.
		ItemStack sword = getMainHandItem();
		if (sword.is(Items.NETHERITE_SWORD))
			sword.set(net.minecraft.core.component.DataComponents.ITEM_MODEL, dev.wildercord.Wildercord.id("master_blade/" + method().id()));
	}

	/** The school shown and credited: Ember, Gale or Stone, or a {@link MethodsBMasters} school. */
	public int school() { return packSchool >= 0 ? packSchool : discipline; }

	/** The last quiet exchange ends before the first move becomes legal. */
	static boolean saluting(int school,long remaining){
		int length=switch(MastersRules.schoolId(school)){
			case "stone","dawn","hourglass" -> 39;
			case "rime","verdant","iron" -> 33;
			case "thunder","venom","crimson" -> 17;
			default -> 26;
		};
		return remaining>19 && remaining<=19+length;
	}

	/** An Echo, Dawn or Venom Master: its base school's rhythm, with its own method, blade, techniques and signature. */
	void setPackSchool(int school) {
		setDiscipline(MethodsBMasters.base(school));
		packSchool = school;
		BreathingMethods.byId(MethodsBMasters.id(school)).ifPresent(this::setMethod);
		ItemStack sword = getMainHandItem();
		if (sword.is(Items.NETHERITE_SWORD))
			sword.set(net.minecraft.core.component.DataComponents.ITEM_MODEL, dev.wildercord.Wildercord.id("master_blade/" + method().id()));
	}

	/** Starts a bounded trial on safe, loaded ground without changing blocks or enrolling bystanders. */
	public static int challenge(ServerPlayer player, int discipline) {
		// The command is a shortcut past the teacher, not past progression: the same Form / Circle VIII gate applies.
		if (!readyForTrial(player)) return refuse(player, "teacher_unready");
		return spawn(player, discipline, true);
	}

	/** A Gauntlet's next Master (0.13): a trial like {@link #challenge}'s, but it draws after a moment instead of a lobby. */
	static SwordMaster gauntletTrial(ServerPlayer player, int school) {
		if (spawn(player, school, true) == 0) return null;
		SwordMaster master = ACTIVE.stream().filter(m -> !m.isRemoved() && player.getUUID().equals(m.challenger)).findFirst().orElse(null);
		if (master != null) {
			master.gauntlet=true;
			master.begins = player.level().getGameTime() + GauntletRules.OPENING_TICKS;
		}
		return master;
	}

	/** The Survival teacher offers a separate, temporary master; accepting this invitation never starts combat. */
	public static int introduce(ServerPlayer player, Duelist teacher) {
		if (!mayEnter(player) || teacher.inDuel() || teacher.leaving() || teacher.tournament != null) return refuse(player, "teacher_busy");
		if (!readyForTrial(player)) return refuse(player, "teacher_unready");
		long now = player.level().getGameTime();
		INTRODUCTIONS.entrySet().removeIf(entry -> entry.getValue().until() < now);
		Introduction previous = INTRODUCTIONS.remove(player.getUUID());
		if (previous == null || !previous.teacher().equals(teacher.getUUID())) {
			if (INTRODUCTIONS.size() < 64) INTRODUCTIONS.put(player.getUUID(), new Introduction(teacher.getUUID(), now + MastersRules.INTRODUCTION_TICKS));
			player.sendSystemMessage(Component.translatable("message.wildercord.master.teacher_offer"));
			return 0;
		}
		int packB = MastersPackB.school(teacher.method()); // ---- masters-b pack
		if (packB >= 0) return spawn(player, packB, false);
		int methodsA = MethodsAMasters.school(teacher.method()); // ---- methods-a pack
		if (methodsA >= 0) return spawn(player, methodsA, false);
		int elemental = ElementalMasters.schoolOf(teacher.method()); // ---- masters-a pack
		int school = elemental >= 0 ? elemental : teacher.method().equals(BreathingMethods.GALE) ? MastersRules.GALE
			: teacher.method().equals(BreathingMethods.STONE) ? MastersRules.STONE : MastersRules.EMBER;
		// ---- methods-b pack: an Echo, Dawn or Venom teacher (or student) sends for that school's Master.
		int pack = MethodsBMasters.forMethod(teacher.method().id());
		if (pack < 0) pack = MethodsBMasters.forMethod(dev.wildercord.aura.Aura.data(player).method());
		if (pack >= 0) school = pack;
		return spawn(player, school, false);
	}

	public static boolean readyForTrial(ServerPlayer player) {
		return dev.wildercord.aura.Aura.stage(player) >= AuraRules.FORM || dev.wildercord.player.Heart.active(player) >= MastersRules.ENTRY_CIRCLE;
	}

	private static int spawn(ServerPlayer player, int discipline, boolean enroll) {
		ServerLevel level = player.level();
		ACTIVE.removeIf(Entity::isRemoved);
		if (!mayEnter(player) || level.getDifficulty() == Difficulty.PEACEFUL) {
			return refuse(player, "unavailable");
		}
		if (!MastersRules.canAdmitEncounter(ACTIVE.size(), false) || ACTIVE.stream().anyMatch(master -> master.participants.contains(player.getUUID())
			|| master.level() == level && master.distanceToSqr(player) < 64 * 64)) {
			return refuse(player, "occupied");
		}
		SwordMaster master = AuraWorld.SWORD_MASTER.create(level, EntitySpawnReason.TRIGGERED);
		if (master == null) {
			return refuse(player, "obstructed");
		}
		Vec3 start = player.position();
		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4;
			BlockPos feet = BlockPos.containing(start.add(Math.cos(angle) * 8, 0, Math.sin(angle) * 8));
			if (!level.hasChunkAt(feet) || !level.getWorldBorder().isWithinBounds(feet.getX(), feet.getZ())) {
				continue;
			}
			if (!level.getBlockState(feet.below()).isSolidRender() || level.getBlockState(feet.below()).is(BlockTags.FIRE)
				|| !level.getFluidState(feet).isEmpty()) {
				continue;
			}
			master.snapTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0, 0);
			if (!level.noCollision(master, master.getBoundingBox()) || !master.hasLineOfSight(player)) {
				continue;
			}
			if (MethodsBMasters.owns(discipline)) master.setPackSchool(discipline); // ---- methods-b pack
			else master.setDiscipline(discipline);
			if (enroll) {
				master.prepare(player);
			} else {
				master.waitingFor = player.getUUID();
				master.waitingUntil = level.getGameTime() + MastersRules.WAITING_TICKS;
				master.setState(DRAWN,false);
				master.entityData.set(UNCLASP,Long.MAX_VALUE);
				master.arrival=new MasterArrival(master,player,level.getGameTime());
				ACTIVE.add(master);
			}
			if (!level.addFreshEntity(master)) {
				ACTIVE.remove(master);
				return refuse(player, "obstructed");
			}
			player.sendSystemMessage(Component.translatable(enroll ? "message.wildercord.master.challenge" : "message.wildercord.master.teacher_arrived", MasterVictories.schoolName(master.school())));
			return 1;
		}
		return refuse(player, "obstructed");
	}

	/** Explicit consent for another player, only during the thirty-second preparation. */
	public static int join(ServerPlayer player) {
		if (!mayEnter(player) || ACTIVE.stream().anyMatch(master -> master.participants.contains(player.getUUID()))) {
			return refuse(player, "unavailable");
		}
		SwordMaster master = ACTIVE.stream().filter(m -> !m.isRemoved() && m.lobbyOpen() && m.level() == player.level()
			&& m.home != null && player.distanceToSqr(Vec3.atCenterOf(m.home)) <= MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS)
			.min(Comparator.comparingDouble(m -> m.distanceToSqr(player))).orElse(null);
		if (master == null || master.participants.size() >= MastersRules.MAX_PARTICIPANTS) {
			return refuse(player, "no_trial");
		}
		master.participants.add(player.getUUID());
		player.sendSystemMessage(Component.translatable("message.wildercord.master.joined"));
		return 1;
	}

	/** The original challenger may close the lobby early after everyone has opted in. */
	public static int ready(ServerPlayer player) {
		SwordMaster master = ACTIVE.stream().filter(m -> !m.isRemoved() && m.lobbyOpen() && m.level() == player.level()
			&& player.getUUID().equals(m.challenger) && m.participant(player)).findFirst().orElse(null);
		if (master == null) return refuse(player, "no_trial");
		master.begins = player.level().getGameTime();
		player.sendSystemMessage(Component.translatable("message.wildercord.master.ready"));
		return 1;
	}

	private static boolean mayEnter(ServerPlayer player) {
		return player.isAlive() && !player.isSpectator() && !player.isCreative()
			&& !DuelistDuels.inDuel(player) && !dev.wildercord.duel.Duels.inDuel(player) && !dev.wildercord.aura.Spars.sparring(player);
	}

	private static int refuse(ServerPlayer player, String reason) {
		player.sendSystemMessage(Component.translatable("message.wildercord.master." + reason));
		return 0;
	}

	private void prepare(ServerPlayer challenger) {
		if(arrival!=null){
			arrival.settle(this);
			arrival=null;
			setState(DRAWN,true);
			long now=level().getGameTime();
			entityData.set(UNCLASP,now);
			latchSound=now+Math.round(.23f*MasterApproach.drawTicks(MastersRules.schoolId(school())));
		}
		this.challenger = challenger.getUUID();
		waitingFor = null;
		waitingUntil = 0;
		home = challenger.blockPosition().immutable();
		begins = level().getGameTime() + MastersRules.PREPARE_TICKS;
		expires = begins + MastersRules.ENCOUNTER_TICKS;
		participants.add(challenger.getUUID());
		ACTIVE.add(this);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		// A main-hand greeting used to consume right click on the
		// client before an off-hand shield could come back up.
		if (hand != InteractionHand.MAIN_HAND || MasterPressure.raiseHere(started(),
				player.getMainHandItem().is(Items.SHIELD),player.getOffhandItem().is(Items.SHIELD)))
			return InteractionResult.PASS;
		if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;
		if (home == null && waitingFor != null && !waitingFor.equals(player.getUUID())) {
			refuse(server, "reserved");
			return InteractionResult.SUCCESS;
		}
		if(arrival!=null){
			if(!server.isAlive() || server.isSpectator() || server.level()!=level()
					|| server.distanceToSqr(this)>16 || !hasLineOfSight(server))return InteractionResult.PASS;
			arrival.settle(this);
		}
		// A private question does not spend an invitation, enroll the
		// visitor or interrupt another person's live trial.
		if (!started() && (home == null || lobbyOpen()) && server.isShiftKeyDown() && server.getMainHandItem().isEmpty()) {
			if (server.isAlive() && !server.isSpectator() && server.level() == level()
					&& server.distanceToSqr(this) <= 16 && hasLineOfSight(server))
				MasterLesson.show(server, school());
			return InteractionResult.SUCCESS;
		}
		if (started() || home != null && !lobbyOpen() || participants.contains(player.getUUID())) {
			refuse(server, started() || home != null && !lobbyOpen() ? "in_progress" : "waiting");
			return InteractionResult.SUCCESS;
		}
		if (!mayEnter(server) || level().getDifficulty() == Difficulty.PEACEFUL) {
			refuse(server, "unavailable");
			return InteractionResult.FAIL;
		}
		long now = level().getGameTime();
		invitations.entrySet().removeIf(entry -> entry.getValue() < now);
		Long invitation = invitations.remove(player.getUUID());
		if (invitation == null) {
			if (invitations.size() < 16) invitations.put(player.getUUID(), now + 200);
			var greeting = Component.translatable("message.wildercord.master.dialogue", MasterVictories.schoolName(school()));
			if (MasterLesson.book(server).find(school(),now).isPresent())
				greeting.append(" ").append(Component.translatable("message.wildercord.master.lesson.offer").withColor(0xB6E3E1));
			server.sendSystemMessage(greeting);
			return InteractionResult.SUCCESS;
		}
		ACTIVE.removeIf(Entity::isRemoved);
		if (ACTIVE.stream().anyMatch(m -> m != this && m.participants.contains(player.getUUID()))
			|| home == null && !MastersRules.canAdmitEncounter(ACTIVE.size(), ACTIVE.contains(this))) {
			refuse(server, "occupied");
			return InteractionResult.FAIL;
		}
		if (home == null) {
			prepare(server);
			server.sendSystemMessage(Component.translatable("message.wildercord.master.challenge", MasterVictories.schoolName(school())));
		} else if (participants.size() < MastersRules.MAX_PARTICIPANTS
			&& server.distanceToSqr(Vec3.atCenterOf(home)) <= MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS) {
			participants.add(player.getUUID());
			server.sendSystemMessage(Component.translatable("message.wildercord.master.joined"));
		} else {
			refuse(server, "no_trial");
		}
		return InteractionResult.SUCCESS;
	}

	/** The party size is captured once; leaving or dying never lowers the remaining challenge. */
	public double postureMultiplier() {
		return MastersRules.postureMultiplier(partySize);
	}

	public boolean canHarmParticipant(Entity entity) {
		return started() && isAlive() && !isRemoved() && entity instanceof LivingEntity living && participant(living);
	}

	/** Incoming attacks and control effects share the same enrollment boundary, including a challenger's summons. */
	public boolean acceptsHarmFrom(Entity entity) {
		ServerPlayer owner = MasterVictories.owner(entity);
		return started() && isAlive() && !isRemoved() && owner != null && participant(owner);
	}

	/** Active trials reject outside or unattributed influence; self-authored mechanics and enrolled sources remain valid. */
	public boolean acceptsInfluence(Entity source) {
		return !started() || source == this || acceptsHarmFrom(source);
	}

	@Override
	public boolean addEffect(MobEffectInstance effect, Entity source) {
		// Spellbane: no spell's effect takes, harmful or kind.
		if (underSpell()) {
			if (level() instanceof ServerLevel server) erased(server);
			return false;
		}
		Entity responsible = source != null ? source : dev.wildercord.cast.Effects.applying();
		if (!acceptsInfluence(responsible)) return false;
		return super.addEffect(effect, source);
	}

	@Override
	public void heal(float amount) {
		// Vanilla instant/regeneration healing has no owner argument. Unattributed healing cannot alter an active trial.
		if (underSpell()) return;
		if (acceptsInfluence(dev.wildercord.cast.Effects.applying())) super.heal(amount);
	}

	/** Read-only encounter information for UI and contract tests. */
	public boolean started() { return entityData.get(IN_TRIAL); }
	public int challengerCount() { return started() ? partySize : participants.size(); }
	public Set<UUID> challengers() { return Set.copyOf(participants); }
	public double auraRemaining() { return aura; }

	boolean marchPending() { return march != null; }
	boolean canBeginMarch(long now) {
		return canBeginKiln(now) && now >= breathingUntil && !state(DASH);
	}
	boolean canMaintainMarch(StoneMarch instance) {
		return march == instance && attack == MastersRules.Move.STONE_FAULT_MARCH && canMaintainAfterburn() && !isNoAi();
	}

	boolean kilnPending() { return kiln != null; }
	// ---- masters-a pack: signature ownership hooks
	boolean signaturePending() { return signature != null; }
	boolean canBeginSignature(long now) { return canBeginKiln(now); }
	boolean canMaintainSignature(ElementalSignature instance) {
		return signature == instance && attack == instance.move() && canMaintainAfterburn() && !isNoAi();
	}
	/** Test seam: admits this school's signature against the target now, with every live admission check. */
	boolean beginSignatureForTest(ServerLevel level, ServerPlayer target, long now) {
		// Stage a quiet second phrase slot: any ordinary exchange in flight is cancelled and the body is stopped in place.
		if (attack != null) cancelAttack();
		dropGuard(); guardNext = false;
		recoverUntil = now; dodgeUntil = now;
		getNavigation().stop(); setDeltaMovement(0, getDeltaMovement().y, 0);
		sequence = 1; signatureReadyAt = 0;
		setTarget(target);
		if (MastersPackB.owns(discipline)) {
			int slot=discipline==MastersPackB.CRIMSON?3:discipline==MastersPackB.HOURGLASS?2:1;
			return beginPackSignature(level,target,slot,now);
		}
		if (discipline==MastersRules.EMBER) return beginKiln(level,target,now);
		if (discipline==MastersRules.STONE) {
			sequence=3;
			var opening=StoneMarch.prepare(this,target,discipline,sequence,aura,now,marchReadyAt);
			return opening!=null && tryBeginMarch(level,target,now,opening);
		}
		if (MethodsAMasters.owns(discipline)) return beginWave(level,target,now);
		return tryBeginSignature(level, target, now);
	}
	private boolean tryBeginSignature(ServerLevel level, ServerPlayer player, long now) {
		ElementalSignature opening = ElementalSignature.prepare(this, player, discipline, sequence, aura, now, signatureReadyAt);
		if (opening == null) return false;
		beginAttack(level, player, opening.move(), now);
		signature = opening;
		signatureReadyAt = now + ElementalMasters.SIGNATURE_COOLDOWN;
		recoverUntil = Math.max(recoverUntil, opening.endsAt());
		guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		if (!opening.tick(now)) cancelAttack();
		return true;
	}
	boolean canBeginKiln(long now) { return canBeginReprise(now) && !guardNext && afterburn == null; }
	boolean canMaintainKiln(EmberKiln instance) {
		return kiln == instance && attack == MastersRules.Move.KILN_RING && canMaintainAfterburn() && !isNoAi();
	}

	// ---- methods-a pack
	boolean methodsAPending() { return methodsA != null; }
	boolean canMaintainMethodsA(MethodsASignature instance) {
		return methodsA == instance && attack == instance.kind() && canMaintainAfterburn() && !isNoAi();
	}
	/** What the last Tide, Iron or Dune signature did: beats run, landed and evaded. NONE before the first. */
	public MethodsASignatureRules.Receipt methodsAReceipt() { return methodsAReceipt; }

	// ---- masters-b pack
	private boolean beginKiln(ServerLevel level,ServerPlayer player,long now) {
		EmberKiln opening = packSchool >= 0 ? null : EmberKiln.prepare(this, player, discipline, sequence, aura, now, kilnReadyAt);
		if (opening != null) {
			beginAttack(level, player, MastersRules.Move.KILN_RING, now);
			kiln = opening;
			kilnReadyAt = now + EmberKilnRules.COOLDOWN;
			// Reserve the complete timeline at admission. Interruption cannot shorten the promised punish window.
			recoverUntil = Math.max(recoverUntil, opening.endsAt());
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			if (!opening.tick(now)) cancelAttack();
			return true;
		}
		return false;
	}

	private boolean beginWave(ServerLevel level,ServerPlayer player,long now) {
		MethodsASignature opening = MethodsASignature.prepare(this, player, discipline, sequence, aura, now, methodsAReadyAt);
		if (opening != null) {
			beginAttack(level, player, opening.kind(), now);
			methodsA = opening;
			methodsAReadyAt = now + MethodsAMasters.cooldown(opening.kind());
			recoverUntil = Math.max(recoverUntil, opening.endsAt());
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			if (!opening.tick(now)) cancelAttack();
			return true;
		}
		return false;
	}

	boolean beginPackSignature(ServerLevel level,ServerPlayer player,int slot,long now) {
		MastersPackBSignature opening=MastersPackBSignature.prepare(this,player,discipline,slot,aura,now,packBReadyAt);
		if(opening==null) return false;
		beginAttack(level,player,opening.kind(),now);
		packB=opening;
		packBReadyAt=now+MastersPackB.cooldown(opening.kind());
		recoverUntil=Math.max(recoverUntil,opening.endsAt());
		guardReadyAt=Math.max(guardReadyAt,recoverUntil);
		if(!opening.tick(now)) cancelAttack();
		return true;
	}

	boolean packBPending() { return packB != null; }
	boolean canMaintainPackB(MastersPackBSignature instance) {
		return packB == instance && attack == instance.kind() && canMaintainAfterburn() && !isNoAi();
	}

	boolean afterburnPending() { return afterburn != null; }
	boolean pursuitPending() { return pursuit != null; }
	boolean reprisePending() { return reprise != null; }
	boolean fracturePending() { return fracture != null; }

	boolean canBeginFracture(long now) { return canBeginReprise(now) && now >= guardReadyAt; }
	boolean canMaintainFracture() { return canMaintainAfterburn() && !isNoAi() && attack == MastersRules.Move.STONE_FRACTURE; }

	/** Stone's brace has frontal reduction, but never adds an unannounced perfect-guard retaliation. */
	@Override
	public boolean perfectNow() {
		return !(fracture != null && fracture.bracing(level().getGameTime())) && super.perfectNow();
	}

	boolean canBeginReprise(long now) {
		return canMaintainAfterburn() && !isNoAi() && attack == null && now >= recoverUntil
			&& now >= dodgeUntil && !guarding();
	}

	boolean canMaintainReprise() { return canMaintainAfterburn() && !isNoAi() && attack == MastersRules.Move.CROSSWIND_REPRISE; }

	boolean canMaintainPursuit() { return canMaintainAfterburn() && attack == MastersRules.Move.PURSUIT_BREAK; }

	boolean pursuitInsideArena(net.minecraft.world.phys.AABB body) {
		return home != null && MasterPursuitRules.insideArena(body.minX, body.maxX, body.minZ, body.maxZ,
			home.getX() + .5, home.getZ() + .5, MastersRules.ARENA_RADIUS)
			&& Math.abs(body.minY - home.getY()) <= 1;
	}

	/** A wake may never outlive its master, arena or last eligible challenger, even when ticked independently. */
	boolean canMaintainAfterburn() {
		return started() && isAlive() && !isRemoved() && home != null && level() instanceof ServerLevel level
			&& level.getGameTime() < expires && level.getDifficulty() != Difficulty.PEACEFUL && !staggered() && !Stance.opened(this)
			&& distanceToSqr(Vec3.atCenterOf(home)) <= MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS
			&& Math.abs(getY() - home.getY()) <= 8
			&& participants.stream().anyMatch(id -> level.getPlayerByUUID(id) instanceof LivingEntity living && participant(living));
	}

	/** A nearby duelling partner can press while another one circles out.
	 * The lookup is capped by the eight admitted UUIDs and is only needed
	 * while wounded. Outsiders and opponents behind cover cannot pin us. */
	private boolean pressed(ServerLevel level) {
		if (staggered() || Stance.opened(this)) return true;
		for (UUID id : participants) {
			if (level.getPlayerByUUID(id) instanceof ServerPlayer peer
					&& MasterRespite.close(distanceToSqr(peer), peer.getY() - getY())
					&& participant(peer) && hasLineOfSight(peer)) return true;
		}
		return false;
	}

	private boolean lobbyOpen() {
		return home != null && !started() && level().getGameTime() < begins;
	}

	private boolean enrolled(ServerPlayer player) {
		return mayEnter(player) && player.level() == level();
	}

	private boolean participant(LivingEntity entity) {
		return entity instanceof ServerPlayer player && participants.contains(player.getUUID()) && mayEnter(player)
			&& player.level() == level() && home != null
			&& player.distanceToSqr(Vec3.atCenterOf(home)) <= MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS;
	}

	/** Pausing AI cancels its current warning instead of allowing an unwarned release on the resume tick. */
	@Override
	public void setNoAi(boolean noAi) {
		if (noAi && !isNoAi()) {
			ripostes.committed();
			cancelAttack();
			if (home != null && level() instanceof ServerLevel level) publishSignal(level.getGameTime());
		}
		super.setNoAi(noAi);
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return started() && participant(target) && super.canAttack(target);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!isAlive()) return;
		long now = level.getGameTime();
		decide(level, now);
		if (home == null || !isAlive() || isRemoved()) return;
		// Resolve the warning after all branches, including three-tick cuts
		// and the last beat of a technique. Check the roster every ten ticks.
		publishSignal(now);
		if (now % 10 == 0) {
			for (ServerPlayer player : new ArrayList<>(bar.getPlayers())) {
				if (!participant(player)) bar.removePlayer(player);
			}
			for (ServerPlayer player : level.players()) {
				if (participant(player)) bar.addPlayer(player);
			}
			bar.setProgress(getHealth() / getMaxHealth());
		}
	}

	Component announced() { return bar.getName(); }

	private void publishSignal(long now) {
		Component activity;
		if (!started()) {
			long seconds = Math.max(0, (begins - now + 19) / 20);
			String key = signal.lobby(school(), participants.size(), seconds);
			if (key == null) return;
			activity = Component.translatable(key, participants.size(), MastersRules.MAX_PARTICIPANTS, seconds);
		} else {
			String key = attack == null
				? signal.rest(school(), staggered(), afterburn != null, now < breathingUntil, guarding(), now < recoverUntil)
				: signal.attack(school(), attack, technique, pursuit != null && pursuit.strikeWarned(),
					reprise != null && reprise.replyWarned(), fracture != null && fracture.replyWarned());
			if (key == null) return;
			activity = Component.translatable(key);
		}
		bar.setName(Component.translatable("boss.wildercord.master.status", MasterVictories.schoolName(school()), activity));
	}

	private void decide(ServerLevel level, long now) {
		// Spellbane comes before anything else: whatever the Master is doing, no spell reaches it.
		eraseBolts(level, now);
		if (started()) {
			double most = MastersRules.evadeFocus(partySize);
			evadeFocus = evadeFocus < 0 ? most : Math.min(most, evadeFocus + MastersRules.evadeRegen(partySize));
		}
		if (started() && !auraFixed && now >= breathingUntil && Double.isFinite(aura) && aura >= 0) aura = Math.min(MastersRules.AURA_MAX, aura + MastersRules.auraTrickle(partySize));
		if (attackAnimation() != 0 && now >= entityData.get(DATA_ATTACK_BEGIN) + attackTellTicks() + attackActiveTicks() + attackRecoveryTicks()) {
			clearSteel();
			entityData.set(DATA_ATTACK, 0);
			entityData.set(DATA_ATTACK_AIM_PITCH, 0F);
			entityData.set(DATA_TECHNIQUE, 0);
		}
		if (home == null) {
			if (waitingUntil > 0 && now >= waitingUntil) discard();
			else if(arrival!=null && waitingFor!=null)arrival.visit(this,level,level.getPlayerByUUID(waitingFor),now);
			return;
		}
		// Stepping out of the arena only pauses a fighter (participant() is checked at every hit); leaving the level, dying or
		// turning to another duel is what drops them from the roster.
		if (participants.removeIf(id -> !(level.getPlayerByUUID(id) instanceof ServerPlayer player) || !enrolled(player))) {
			endOrdinaryPhrase();
			readings.keySet().retainAll(participants);
			ripostes.prune(participants);
		}
		// Braking belongs before every interruption/abandonment early return, including losing the current target.
		if (state(DASH) && (now >= dodgeUntil || participants.isEmpty() || staggered() || Stance.opened(this)
			|| getTarget() == null || !participant(getTarget()))) stopDodge(now);
		if (now >= expires || level.getDifficulty() == Difficulty.PEACEFUL
			|| distanceToSqr(Vec3.atCenterOf(home)) > MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS
			|| Math.abs(getY() - home.getY()) > 8) {
			discard();
			return;
		}
		if(!started()){
			boolean greet=!participants.isEmpty() && saluting(school(),begins-now);
			if(greet!=state(BOW)){
				setState(BOW,greet);
				FenceSound.at(level,position().add(0,1.16,0),greet?FenceSound.Cut.GRIP:FenceSound.Cut.PLANT,
					true,.41,pace().pitch);
			}
		}
		if (participants.isEmpty()) {
			cancelAttack();
			getNavigation().stop();
			if (++quiet >= MastersRules.ABANDON_TICKS) discard();
			return;
		}
		if (!started()) {
			quiet = 0;
			getNavigation().stop();
			long unhook=unclasp();
			if(latchSound>=0 && now>=latchSound){
				if(now-latchSound<4)FenceSound.at(level,position().add(0,1,0),FenceSound.Cut.DRAW,false,.47,pace().pitch);
				latchSound=-1;
			}
			// Ready closes admission at once. Honour the weight of the
			// last part of the draw before beginning a damaging action.
			if (now < begins || unhook>=0 && now-unhook<MasterApproach.drawTicks(MastersRules.schoolId(school()))) return;
			if(unhook>=0)entityData.set(UNCLASP,-1L);
			removeAllEffects(); // Staging buffs cannot be smuggled into the locked encounter.
			entityData.set(IN_TRIAL,true);
			partySize = MastersRules.participants(participants.size());
			ordinaryPlanner = new MasterOrdinaryPlanner(discipline, MasterOrdinaryPlanner.encounterSeed(getUUID(), challenger));
			getAttribute(Attributes.MAX_HEALTH).setBaseValue(MastersRules.health(partySize));
			dev.wildercord.monster.Tempering.lockTrial(this);
			setHealth(getMaxHealth());
			lastCut = now;
			// One short line per challenger: the school's key counterplay, then the shared pursuit rule.
			String lesson = discipline == MastersRules.EMBER ? "ember_lesson" : discipline == MastersRules.GALE ? "gale_lesson"
				: discipline == MastersRules.STONE ? "stone_lesson"
				: ElementalMasters.owns(discipline) ? ElementalMasters.lesson(discipline) // ---- masters-a pack
				: MastersPackB.owns(discipline) ? MastersPackB.id(discipline) + "_lesson" // ---- masters-b pack
				: MethodsAMasters.owns(discipline) ? MethodsAMasters.id(discipline) + "_lesson" : null; // ---- methods-a pack
			if (packSchool >= 0) lesson = MethodsBMasters.lessonKey(packSchool); // ---- methods-b pack
			for (ServerPlayer player : level.players()) if (participant(player)) {
				Component pursuit = Component.translatable("message.wildercord.master.pursuit_lesson");
				player.sendSystemMessage(lesson == null ? pursuit
					: Component.translatable("message.wildercord.master." + lesson).append(" ").append(pursuit));
			}
			recoverUntil = now + 20;
		}
		if (isAlive() && getHealth() < getMaxHealth()) {
			float knit = respite.recover(now, lastCut, getMaxHealth(), pressed(level));
			if (knit > 0) setHealth(Math.min(getMaxHealth(), getHealth() + knit));
		}
		tickGuard(now);
		tickStagger(now);
		if (staggered() || Stance.opened(this)) {
			cancelAttack();
			dropGuard();
			getNavigation().stop();
			recoverUntil = Math.max(recoverUntil, now + 10);
			return;
		}
		if (afterburn != null && !afterburn.tick(now)) afterburn = null;
		LivingEntity target = getTarget();
		if (target == null || !participant(target)) {
			target = level.players().stream().filter(this::participant).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
			setTarget(target);
		}
		if (ordinaryPlanner != null) {
			ordinaryPlanner.observe(target == null ? null : target.getUUID(), Set.copyOf(participants));
			if (target != null && !hasLineOfSight(target)) endOrdinaryPhrase();
		}
		if (target == null) {
			// Enrollment outlives a fighter leaving the arena. End any paid action even
			// when nobody remains in range to drive its normal attack tick.
			cancelAttack();
			dropGuard();
			getNavigation().stop();
			if (++quiet >= MastersRules.ABANDON_TICKS) discard();
			return;
		}
		quiet = 0;
		notice(target,now);
		if(guardReply!=null && (!guardReply.follows(target.getUUID(),target.position().subtract(position()),now)
				|| !hasLineOfSight(target))){
			// Let the missed turn carry the shoulder past the opponent.
			recoverUntil=Math.max(recoverUntil,guardReply.ready()+5);
			guardReply=null;
		}
		if (showing!=null && (now<dodgeUntil || guarding() || now<recoverUntil))fold();
		if (attack != null) {
			tickAttack(level, now, target);
			return;
		}
		if (now < dodgeUntil) {
			endOrdinaryPhrase();
			getNavigation().stop();
			// Ground or obstacles may have changed since the initial probe.
			if (safeMotion(level, dodgeDirection.scale(0.65))) {
				setDeltaMovement(dodgeDirection.scale(0.65).add(0, getDeltaMovement().y, 0));
			} else {
				dodgeUntil = now;
				setDeltaMovement(0, getDeltaMovement().y, 0);
			}
			return;
		}
		if (state(DASH)) {
			// Braking ends the measured, collision-checked step; residual momentum may not carry it past its safe path.
			setDeltaMovement(0, getDeltaMovement().y, 0);
			setState(DASH, false);
			// The step is the draw. The reply still pays its full cost and
			// can only use an eligible attack with a complete warning.
			var counter=pace().counter();
			var legal=ordinaryEligibility(level,target,now);
			if(!legal.contains(counter)) counter=MastersRules.Move.SWEEP;
			if(legal.contains(counter) && MasterMoveCatalog.legacy().forMove(counter).availableIn(discipline)) {
				beginAttack(level,target,counter,now);
				return;
			}
		}
		if (now < recoverUntil) {
			getNavigation().stop();
			if (now < breathingUntil) {
				endOrdinaryPhrase();
				aura = Math.min(MastersRules.AURA_MAX, aura + MastersRules.AURA_MAX / MastersRules.BREATH_TICKS);
			}
			return;
		}
		if (!Double.isFinite(aura) || aura < 0 || aura > MastersRules.AURA_MAX) { endOrdinaryPhrase(); return; }
		if (aura < MastersRules.ATTACK_COST + MastersRules.GUARD_COST) {
			endOrdinaryPhrase();
			dropGuard();
			recoverUntil = breathingUntil = now + MastersRules.BREATH_TICKS;
			Feels.sound(level, position(), "aura_breath", 1, 0.8F);
			return;
		}
		if (guarding()) {
			endOrdinaryPhrase();
			getNavigation().stop();
			return;
		}
		// Look for an admitted casting opening only while entirely free. Never retarget an accepted dash.
		for (ServerPlayer caster : level.players().stream().filter(this::participant)
			.sorted(Comparator.comparingDouble((ServerPlayer player) -> distanceToSqr(player)).thenComparing(Entity::getUUID)).toList()) {
			MasterPursuit opening = MasterPursuit.prepare(this, caster, discipline, aura, now, pursuitReadyAt);
			if (opening != null) {
				guardNext = false;
				setTarget(caster);
				beginAttack(level, caster, MastersRules.Move.PURSUIT_BREAK, now);
				pursuit = opening;
				pursuitReadyAt = now + MasterPursuitRules.school(discipline).cooldown();
				pursuit.tick(now);
				return;
			}
		}
		if (guardNext) {
			endOrdinaryPhrase();
			if (target instanceof ServerPlayer player) {
				StoneFracture opening = packSchool >= 0 ? null : StoneFracture.prepare(this, player, discipline, sequence, aura, now, fractureReadyAt);
				if (opening != null) {
					guardNext = false;
					beginAttack(level, player, MastersRules.Move.STONE_FRACTURE, now);
					fracture = opening;
					fractureReadyAt = now + StoneFractureRules.COOLDOWN;
					fracture.tick(now);
					return;
				}
			}
			faceTarget(target);
			if (raiseGuard()) { guardNext = false; aura -= MastersRules.GUARD_COST; return; }
			// A faster exchange can make the brace due before the last guard has cooled; hold for it rather than skip it.
			if (now < guardReadyAt && !guarding() && !staggered()) { getNavigation().stop(); return; }
			guardNext = false;
		}
		if (target instanceof ServerPlayer player) {
			GaleReprise opening = packSchool >= 0 ? null : GaleReprise.prepare(this, player, discipline, sequence, aura, now, repriseReadyAt);
			if (opening != null) {
				beginAttack(level, player, MastersRules.Move.CROSSWIND_REPRISE, now);
				reprise = opening;
				repriseReadyAt = now + GaleRepriseRules.COOLDOWN;
				reprise.tick(now);
				return;
			}
		}
		if(tempt(target,now))return;
		double targetHeight = target.getBoundingBox().getCenter().y - slashOrigin().y;
		// Each school opens with its own form and reads distance before
		// mixing blade work into the remainder of its pattern.
		boolean wantsField=pace().usesField(sequence,distanceTo(target),currentPhase());
		var seen=readings.get(target.getUUID());
		// Crossing into nominal range need not discard a committed
		// second step. Stop for a real opening, a wall or a reversal.
		if(pressureRoute!=null && pressRunner(level,target,seen,now))return;
		if(seen!=null && (seen.testShown() || seen.pressure.ready(now) ||
				seen.rematch.wants(seen.habit(now),currentPhase(),now) || (seen.missed() && sequence%3!=0 &&
				seen.habit(now)!=SecondIntention.Habit.NONE)))wantsField=true;
		if ((lastForm==0 || distanceTo(target)>6 && wantsField) && beginSchoolForm(level,target,now)) return;
		if(pressRunner(level,target,seen,now))return;
		if (Math.abs(targetHeight) <= 2.5 && distanceTo(target) > 6 && sequence % 3 != 0) {
			if (approachStarted == 0) approachStarted = now;
			if (now - approachStarted < 20) {
				endOrdinaryPhrase();
				getNavigation().moveTo(target, pace().closingSpeed());
				return;
			}
		}
		if (!hasLineOfSight(target)) {
			endOrdinaryPhrase();
			getNavigation().moveTo(target, pace().closingSpeed()*.78);
			return;
		}
		MastersRules.Move next = MastersRules.needsCrescent(distanceTo(target), targetHeight) ? MastersRules.Move.CRESCENT
			: target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4 ? MastersRules.Move.BREAK_CAST
			: packSchool < 0 && EmberWakeRules.next(discipline, sequence, MastersRules.phase(getHealth(), getMaxHealth()), distanceTo(target)) ? MastersRules.Move.CINDER_WAKE
			: MastersRules.move(discipline, sequence, MastersRules.phase(getHealth(), getMaxHealth()), distanceTo(target));
		// Only an ordinary Ember slot can admit the ring; due guards, casts, Wake and ranged responses win first.
		if (!MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4)
			&& next != MastersRules.Move.CINDER_WAKE && target instanceof ServerPlayer player) {
			if (beginKiln(level,player,now)) return;
		}
		if (!MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4)
			&& next != MastersRules.Move.CINDER_WAKE && target instanceof ServerPlayer player) {
			StoneMarch opening = packSchool >= 0 ? null : StoneMarch.prepare(this, player, discipline, sequence, aura, now, marchReadyAt);
			if (opening != null && tryBeginMarch(level, player, now, opening)) return;
		}
		// ---- masters-a pack: Rime, Thunder, Verdant and Hollow signatures take the same ordinary slot as the Kiln.
		if (ElementalMasters.owns(discipline) && !MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4)
			&& next != MastersRules.Move.CINDER_WAKE && target instanceof ServerPlayer player
			&& tryBeginSignature(level, player, now)) return;
		// ---- masters-b pack: one ordinary slot in four may open the school's signature instead.
		if (!MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4)
			&& target instanceof ServerPlayer player) {
			if (beginPackSignature(level, player, sequence, now)) return;
		}
		// ---- methods-a pack: one ordinary slot in four may open the school's signature instead.
		if (!MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4)
			&& target instanceof ServerPlayer player) {
			if (beginWave(level,player,now)) return;
		}
		// A turned blade earns one choice on the first free beat. All
		// specialist, cast and range requirements above still win.
		if (guardReply!=null && now>=guardReply.ready()) {
			var reply=guardReply;
			guardReply=null;
			if(techniques && ordinaryPlanner!=null && target==getTarget() && canHarmParticipant(target)
					&& !target.hasAttached(WildercordAttachments.CHARGE)
					&& !MastersRules.needsCrescent(distanceTo(target),targetHeight) && next!=MastersRules.Move.CINDER_WAKE){
				var follow=reply.choose(lesson(),target.getUUID(),target.position().subtract(position()),now,lastForm,priorForm,aura);
				if(follow!=null && openForm(level,target,now,follow))return;
			}
		}
		// Echo, Dawn and Venom have named blade signatures in the normal
		// draw instead of standalone executors. Give a repeated, observed
		// habit one chance to elicit that signature before another field.
		if (techniques && packSchool>=0 && sequence>=2 && lastForm!=0 && seen!=null && ordinaryPlanner!=null
				&& !MastersRules.needsCrescent(distanceTo(target),targetHeight)
				&& !target.hasAttached(WildercordAttachments.CHARGE) && getTarget()==target && canHarmParticipant(target)
				&& Math.abs(target.getY()-getY())<=1.35 && !seen.pressure.ready(now)) {
			var offer=seen.rematch.signature(seen.habit(now),currentPhase(),now,distanceTo(target),aura,recentTechniques);
			if (offer!=null && startTechnique(level,target,offer,now,true)) return;
		}
		// Preserve the specialist signatures above. Mix a blade technique
		// between field techniques, with occasional plain cuts or parries.
		if (next!=MastersRules.Move.CINDER_WAKE && next!=MastersRules.Move.BREAK_CAST && distanceTo(target)<=6
				&& wantsField && beginSchoolForm(level,target,now)) return;
		if (techniques && ordinaryPlanner != null && ordinaryPlanner.state().successfulDecisions() >= 2 && (next == MastersRules.Move.SWEEP || next == MastersRules.Move.THRUST) && getRandom().nextInt(4) != 0
			&& !(target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4) && beginTechnique(level, target, now)) return;
		// Only the ordinary pattern fallback varies. Every earlier executor and priority retains its native admission.
		if (ordinaryPlanner != null && ordinaryPlanner.state().successfulDecisions() > 0
			&& !MastersRules.needsCrescent(distanceTo(target), targetHeight)
			&& (next == MastersRules.Move.SWEEP || next == MastersRules.Move.THRUST || next == MastersRules.Move.CRESCENT)) {
			var eligible = ordinaryEligibility(level, target, now);
			if (eligible.isEmpty()) return;
			var proposal = ordinaryPlanner.propose(next, eligible, aura);
			if (proposal.move() != null) {
				tryBeginOrdinary(level, target, now, proposal);
				return; // A declined/stale proposal never pays or recursively redraws.
			}
			ordinaryPlanner.neutral(proposal);
			if (!eligible.contains(next)) return;
		}
		beginAttack(level, target, next, now);
	}

	/** This is the server's allowlist, not graph-authored eligibility. Recomputed immediately before the one payment. */
	private Set<MastersRules.Move> ordinaryEligibility(ServerLevel level, LivingEntity target, long now) {
		if (ordinaryPlanner == null || ordinaryPlanner.school() != discipline || now != level.getGameTime()
			|| !canMaintainAfterburn() || isNoAi() || target == null || target != getTarget() || !participant(target)
			|| attack != null || afterburn != null || now < recoverUntil || now < breathingUntil || now < dodgeUntil
			|| state(DASH) || guarding() || guardNext || !Double.isFinite(aura)
			|| aura < MastersRules.ATTACK_COST + MastersRules.GUARD_COST || aura > MastersRules.AURA_MAX
			|| !hasLineOfSight(target)) return Set.of();
		Set<UUID> valid = participants.stream().filter(id -> level.getPlayerByUUID(id) instanceof LivingEntity living && participant(living))
			.collect(java.util.stream.Collectors.toUnmodifiableSet());
		if (!ordinaryPlanner.contextMatches(target.getUUID(), valid) || !valid.equals(participants)) return Set.of();
		double distance = distanceTo(target), height = target.getBoundingBox().getCenter().y - slashOrigin().y;
		if (target.hasAttached(WildercordAttachments.CHARGE) && distance <= 4
			|| packSchool < 0 && EmberWakeRules.next(discipline, sequence, MastersRules.phase(getHealth(), getMaxHealth()), distance)) return Set.of();
		// Preparing these candidates is read-only. A stale graph ticket cannot steal a newly legal priority opening.
		for (UUID id : valid) if (level.getPlayerByUUID(id) instanceof ServerPlayer player
			&& MasterPursuit.prepare(this, player, discipline, aura, now, pursuitReadyAt) != null) return Set.of();
		if (packSchool < 0 && target instanceof ServerPlayer player
			&& (GaleReprise.prepare(this, player, discipline, sequence, aura, now, repriseReadyAt) != null
			|| EmberKiln.prepare(this, player, discipline, sequence, aura, now, kilnReadyAt) != null
			|| StoneMarch.prepare(this, player, discipline, sequence, aura, now, marchReadyAt) != null
			|| ElementalSignature.prepare(this, player, discipline, sequence, aura, now, signatureReadyAt) != null)) return Set.of(); // ---- masters-a pack
		if (target instanceof ServerPlayer player // ---- masters-b pack
			&& MastersPackBSignature.prepare(this, player, discipline, sequence, aura, now, packBReadyAt) != null) return Set.of();
		if (target instanceof ServerPlayer player // ---- methods-a pack
			&& MethodsASignature.prepare(this, player, discipline, sequence, aura, now, methodsAReadyAt) != null) return Set.of();
		return MasterOrdinaryPlanner.spatialCandidates(distance, height);
	}

	/** An accepted proposal is paid exactly once on the server thread after all priority and geometry rechecks. */
	private boolean tryBeginMarch(ServerLevel level, ServerPlayer target, long now, StoneMarch opening) {
		if (discipline != MastersRules.STONE || target != getTarget() || !opening.ready(target, sequence, aura, now, marchReadyAt)
			|| MastersRules.needsCrescent(distanceTo(target), target.getBoundingBox().getCenter().y - slashOrigin().y)
			|| target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target) <= 4) return false;
		for (UUID id : participants) if (level.getPlayerByUUID(id) instanceof ServerPlayer player
			&& MasterPursuit.prepare(this, player, discipline, aura, now, pursuitReadyAt) != null) return false;
		beginAttack(level, target, MastersRules.Move.STONE_FAULT_MARCH, now);
		march = opening;
		marchReadyAt = now + StoneMarchRules.COOLDOWN;
		recoverUntil = Math.max(recoverUntil, opening.endsAt());
		guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		if (!opening.tick(now)) cancelAttack();
		return true;
	}

	private boolean tryBeginOrdinary(ServerLevel level, LivingEntity target, long now, MasterOrdinaryPlanner.Proposal proposal) {
		if (ordinaryPlanner == null || !ordinaryPlanner.current(proposal) || proposal.move() == null
			|| !ordinaryEligibility(level, target, now).contains(proposal.move())) return false;
		beginAttack(level, target, proposal.move(), now, proposal);
		return true;
	}

	private void endOrdinaryPhrase() { if (ordinaryPlanner != null) ordinaryPlanner.endPhrase(); }

	@Override public void setTarget(LivingEntity target) {
		if (getTarget() != target) {
			endOrdinaryPhrase();
			abandonPressure();
			approachStarted=0;
		}
		super.setTarget(target);
	}

	private void beginAttack(ServerLevel level, LivingEntity target, MastersRules.Move move, long now) {
		beginAttack(level, target, move, now, null);
	}

	private void beginAttack(ServerLevel level, LivingEntity target, MastersRules.Move move, long now, MasterOrdinaryPlanner.Proposal proposal) {
		guardReply=null;
		ripostes.committed();
		dropGuard();
		clearSteel();
		fold();
		var notes=readings.get(target.getUUID());
		if(notes!=null)notes.answered();
		hitThisBeat=false;
		attack = move;
		ordinaryReleaseConsumed = false;
		entityData.set(DATA_ATTACK, move.ordinal() + 1);
		entityData.set(DATA_ATTACK_BEGIN, now);
		approachStarted = 0;
		pressureRoute=null;
		if(notes!=null && move!=MastersRules.Move.CRESCENT)notes.pressure.committed(false,now);
		setDeltaMovement(0, getDeltaMovement().y, 0);
		aura -= move == MastersRules.Move.CINDER_WAKE ? EmberWakeRules.COST
			: move == MastersRules.Move.PURSUIT_BREAK ? MasterPursuitRules.school(discipline).cost()
			: move == MastersRules.Move.CROSSWIND_REPRISE ? GaleRepriseRules.COST
			: move == MastersRules.Move.STONE_FRACTURE ? StoneFractureRules.COST
			: move == MastersRules.Move.KILN_RING ? EmberKilnRules.COST
			: move == MastersRules.Move.STONE_FAULT_MARCH ? StoneMarchRules.COST
			: ElementalMasters.signature(move) ? ElementalMasters.cost(move) // ---- masters-a pack
			: MastersPackB.signature(move) ? MastersPackB.cost(move) // ---- masters-b pack
			: MethodsAMasters.signature(move) ? MethodsAMasters.cost(move) // ---- methods-a pack
			: move == MastersRules.Move.TECHNIQUE && technique != null ? technique.cost() : MastersRules.ATTACK_COST;
		attackAt = now + (move == MastersRules.Move.TECHNIQUE && technique != null ? technique.impact(0) : pace().tell(move));
		if (ordinaryPlanner != null) {
			if (proposal == null) ordinaryPlanner.admittedExternal(move);
			else if (!ordinaryPlanner.admitted(proposal)) throw new IllegalStateException("Checked ordinary proposal expired during admission");
			if (move == MastersRules.Move.SWEEP || move == MastersRules.Move.THRUST || move == MastersRules.Move.CRESCENT) {
				// A paid ordinary warning reserves its whole punish window, including cancellation or a skipped release.
				recoverUntil = Math.max(recoverUntil, attackAt + pace().recovery(move));
				guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			}
		}
		if(notes!=null && target instanceof ServerPlayer visitor && canHarmParticipant(visitor)
				&& hasLineOfSight(visitor)){
			notes.rematch.observe(visitor,now,notes.habit(now));
			notes.pressure.footwork.warn(now,attackAt,position(),visitor.position(),visitor.getHealth());
		}
		lockedAim = null;
		lockedOrigin = null;
		faceTarget(target);
		if (move==MastersRules.Move.CINDER_WAKE) {
			lockedAim=flatLook();
			lockedOrigin=position();
			plantReply(lockedAim,move.tell);
		} else if(move==MastersRules.Move.SWEEP || move==MastersRules.Move.THRUST || move==MastersRules.Move.BREAK_CAST) {
			lockedAim=flatLook();
			lockedOrigin=position();
			int tell=pace().tell(move);
			var path=SwordApproach.plan(position(),readMark(target,tell,false),lockedAim,pace(),tell,0,
				move==MastersRules.Move.THRUST?1.85:.75,Math.max(0,distanceTo(target)-2.45),false);
			offer(path,tell);
		}
		syncAnimationPitch(move == MastersRules.Move.CRESCENT ? target.getBoundingBox().getCenter().subtract(slashOrigin()) : Vec3.ZERO);
		setState(WINDUP, true);
		getNavigation().stop();
		MasterSound.open(level,this,move,exchange!=null);
		AuraFx.banner(this, Component.translatable("boss.wildercord.master." + (move == MastersRules.Move.TECHNIQUE && technique != null
			? "technique." + technique.key() : move.name().toLowerCase(java.util.Locale.ROOT))),
			move == MastersRules.Move.KILN_RING ? Component.translatable("message.wildercord.master.kiln_hint")
				: move == MastersRules.Move.STONE_FAULT_MARCH ? Component.translatable("message.wildercord.master.march_hint")
				: ElementalMasters.signature(move) ? Component.translatable(ElementalMasters.hintKey(move)) // ---- masters-a pack
				: MethodsAMasters.signature(move) ? Component.translatable(MethodsAMasters.hint(move)) // ---- methods-a pack
				: move == MastersRules.Move.TECHNIQUE && exchange != null ? Component.translatable(exchange.form.hintKey())
				: move == MastersRules.Move.TECHNIQUE && technique != null && packSchool >= 0 ? MethodsBMasters.hint(technique) // ---- methods-b pack
				: packBHint(move), auraColor(), AuraFxRules.BannerKind.ART);
	}

	// ---- masters-b pack: these schools always name the answer under the attack's name.
	private Component packBHint(MastersRules.Move move) {
		if (!MastersPackB.owns(discipline)) return Component.empty();
		String key = move == MastersRules.Move.TECHNIQUE && technique != null ? MastersPackB.answer(technique.strikes().get(0).shape())
			: MastersPackB.answer(move);
		return key == null ? Component.empty() : Component.translatable(key);
	}

	private void tickAttack(ServerLevel level, long now, LivingEntity target) {
		getNavigation().stop();
		boolean ordinary = ordinaryPlanner != null
			&& (attack == MastersRules.Move.SWEEP || attack == MastersRules.Move.THRUST || attack == MastersRules.Move.CRESCENT);
		if (ordinary && ordinaryReleaseConsumed && now == attackAt) return;
		if (attack == MastersRules.Move.TECHNIQUE) {
			tickTechnique(level, now, target);
			return;
		}
		if (ordinary && now > attackAt) {
			int recovery = attack.recovery;
			cancelAttack();
			recoverUntil = Math.max(recoverUntil, now + recovery);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return; // A missed ordinary release expires harmlessly instead of delivering a late, stale warning.
		}
		if (attack == MastersRules.Move.STONE_FAULT_MARCH) {
			StoneMarch running = march;
			if (running != null && running.tick(now)) return;
			if (attack != MastersRules.Move.STONE_FAULT_MARCH || march != running) return;
			if (running == null || !running.released()) cancelAttack();
			else {
				march = null; attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + StoneMarchRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		// ---- masters-a pack: an elemental signature resolves exactly like the Kiln.
		if (attack != null && ElementalMasters.signature(attack)) {
			ElementalSignature running = signature;
			MastersRules.Move held = attack;
			if (running != null && running.tick(now)) return;
			if (attack != held || signature != running) return;
			if (running == null || !running.released()) cancelAttack();
			else {
				signature = null; attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + ElementalMasters.MIN_RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (MethodsAMasters.signature(attack)) { // ---- methods-a pack
			MethodsASignature running = methodsA;
			if (running != null && running.tick(now)) return;
			if (!MethodsAMasters.signature(attack) || methodsA != running) return;
			if (running != null) methodsAReceipt = running.receipt();
			int recovery = running == null ? attack.recovery : running.recovery();
			if (running == null || !running.released()) cancelAttack();
			else {
				methodsA = null; attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + recovery);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (MastersPackB.signature(attack)) { // ---- masters-b pack
			MastersPackBSignature running = packB;
			if (running != null && running.tick(now)) return;
			if (!MastersPackB.signature(attack) || packB != running) return;
			int recovery = running == null ? attack.recovery : running.recovery();
			if (running == null || !running.released()) cancelAttack();
			else {
				packB = null; attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + recovery);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (attack == MastersRules.Move.KILN_RING) {
			EmberKiln running = kiln;
			if (running != null && running.tick(now)) return;
			if (attack != MastersRules.Move.KILN_RING || kiln != running) return;
			if (running == null || !running.released()) cancelAttack();
			else {
				kiln = null; attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + EmberKilnRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (attack == MastersRules.Move.STONE_FRACTURE) {
			StoneFracture running = fracture;
			if (running != null && running.tick(now)) return;
			if (attack != MastersRules.Move.STONE_FRACTURE) return;
			boolean released = running != null && running.released();
			if (!released) cancelAttack();
			else {
				fracture = null;
				attack = null;
				setState(WINDUP, false);
				guardNext = false; // This form already paid for and completed its scheduled brace.
				sequence++;
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, now + StoneFractureRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (attack == MastersRules.Move.CROSSWIND_REPRISE) {
			GaleReprise running = reprise;
			if (running != null && running.tick(now)) return;
			if (attack != MastersRules.Move.CROSSWIND_REPRISE) return;
			boolean released = running != null && running.released();
			if (!released) cancelAttack();
			else {
				reprise = null;
				attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = now + GaleRepriseRules.RECOVERY;
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if (attack == MastersRules.Move.PURSUIT_BREAK) {
			MasterPursuit running = pursuit;
			if (running != null && running.tick(now)) return;
			if (attack != MastersRules.Move.PURSUIT_BREAK) return; // A damage callback may already cancel it.
			boolean released = running != null && running.released();
			if (!released) cancelAttack();
			else {
				pursuit = null;
				attack = null;
				setState(WINDUP, false);
				guardNext = MastersRules.guardAfter(discipline, ++sequence);
				retargetBetweenAttacks(level);
			}
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = now + MasterPursuitRules.RECOVERY;
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			return;
		}
		if(attack==MastersRules.Move.CRESCENT) {
			int lock=Math.min(8,Math.max(4,pace().tell(attack)-2));
			if(lockedAim==null) {
				faceTarget(target);
				Vec3 toward=target.getBoundingBox().getCenter().subtract(slashOrigin());
				if(now>=attackAt-lock){
					toward=toward.add(readMark(target,lock,true).subtract(target.position()));
				}
				syncAnimationPitch(toward);
				if(now>=attackAt-lock) {
					lockedAim=toward.lengthSqr()>1.0E-6?toward.normalize():flatLook();
					entityData.set(EDGE_VOLLEY,partySize);
					plantReply(lockedAim.multiply(1,0,1).normalize(),lock);
				}
			}
		} else advanceSteel(level,now);
		if (now < attackAt) return;
		if (attack == MastersRules.Move.CINDER_WAKE && now != attackAt) {
			cancelAttack();
			recoverUntil = now + EmberWakeRules.RECOVERY;
			return;
		}
		MastersRules.Move released = attack;
		if (ordinary) ordinaryReleaseConsumed = true; // Consume before native damage callbacks can re-enter AI.
		Vec3 aim = lockedAim == null ? flatLook() : lockedAim;
		Vec3 origin = released == MastersRules.Move.CINDER_WAKE && lockedOrigin != null ? lockedOrigin : position();
		setState(WINDUP, false);
		dev.wildercord.compat.McEntities.swing(this, InteractionHand.MAIN_HAND, true);
		if (released == MastersRules.Move.CRESCENT) {
			var notes=readings.get(target.getUUID());
			if(notes!=null)notes.pressure.committed(true,now);
			MasterSound.crescent(level,this,slashOrigin());
			AuraFx.trail(this, AuraFxRules.Stroke.SWEEP, false, auraColor(), stage(), 1.2F);
			Set<UUID> struck = new HashSet<>();
			for (double angle : volley()) {
				Crescents.launch(this, slashOrigin(), rotate(aim, angle), auraColor(), slashDamage(), 1.0, slashSpeed(), slashRange(), slashWidth(),
					AuraRules.SLASH_TARGETS, false, mayCut(), (flight, foe) -> {
						// Extra lanes add positioning pressure, never overlapping damage on the same player.
						return struck.add(foe.getUUID()) ? projected(foe, flight.damage()) : 0;
					});
			}
		} else {
			var contact=steel();
			AuraFx.trail(this, (released == MastersRules.Move.SWEEP || released == MastersRules.Move.CINDER_WAKE) ? AuraFxRules.Stroke.SWEEP : AuraFxRules.Stroke.THRUST, false, auraColor(), stage(), 1.2F);
			var sound=MasterSound.release(level,this,contact,switch(released) {
				case THRUST -> FenceSound.Cut.THRUST;
				case BREAK_CAST -> FenceSound.Cut.CUT;
				default -> FenceSound.Cut.SWING;
			},0,released==MastersRules.Move.BREAK_CAST?1.2:.71);
			for (ServerPlayer player : new ArrayList<>(level.players())) {
				if (attack != released || !canMaintainAfterburn()) {
					if (attack == released) cancelAttack();
					return;
				}
				if (!participant(player)) continue;
				if (contact!=null && SlippingSteel.contact(this,contact,position(),player,0)
					&& (released == MastersRules.Move.CINDER_WAKE ? EmberAfterburn.clear(level, this, origin.add(0, .9, 0), player.getBoundingBox().getCenter()) : hasLineOfSight(player))) {
					if (released == MastersRules.Move.BREAK_CAST) {
						var charge = player.getAttached(WildercordAttachments.CHARGE);
						MasterHitReceipt.Result hit = MasterHitReceipt.blade(this, player,
							() -> projected(player, MastersRules.damage(partySize, school(), released)));
						if (CastHitRules.response(hit.damaging(), charge,
							player.getAttached(WildercordAttachments.CHARGE)) == CastHitRules.Response.INTERRUPT)
							Statuses.interrupt(player); // Shared immunity prevents repeated masters from locking out a caster.
						if(hit.damaging()) sound.hit(level,this,player,.71);
					} else if(bladeHit(player, MastersRules.damage(partySize, school(), released))>0)
						sound.hit(level,this,player,.71);
				}
			}
			if(attack==released) sound.finish(level,this,target);
		}
		if (attack != released) return; // Preserve cancellation recovery and do not hit later roster entries.
		if (released == MastersRules.Move.CINDER_WAKE && canMaintainAfterburn()) {
			afterburn = new EmberAfterburn(this, origin, aim, partySize, now);
			afterburn.tick(now);
			AuraFx.banner(this, Component.translatable("boss.wildercord.master.afterburn"),
				Component.translatable("message.wildercord.master.afterburn_hint"), auraColor(), AuraFxRules.BannerKind.ART);
		}
		attack = null;
		lockedAim = null;
		lockedOrigin = null;
		recoverUntil = now + pace().recovery(released);
		guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		guardNext = MastersRules.guardAfter(discipline, ++sequence);
		retargetBetweenAttacks(level);
	}


	/** School forms and blade techniques share the payment, banner, strike,
	 * interruption and recovery rules. Each step commits at its tell. */
	private boolean beginSchoolForm(ServerLevel level, LivingEntity target, long now) {
		if (!techniques || ordinaryPlanner == null || getTarget() != target || !canHarmParticipant(target)
				|| !hasLineOfSight(target) || Math.abs(target.getY()-getY())>1.35
				|| target.hasAttached(WildercordAttachments.CHARGE) && distanceTo(target)<=4) return false;
		int phase=MastersRules.phase(getHealth(),getMaxHealth());
		Vec3 toward=position().subtract(target.position()).multiply(1,0,1).normalize();
		Vec3 travel=target.getKnownMovement();
		int proposal=pace().reply(distanceTo(target),travel.dot(toward)>.09,
			Math.abs(travel.x*toward.z-travel.z*toward.x)>.075,!target.onGround(),
			sequence,phase,getRandom().nextInt(SchoolForms.PER_SCHOOL));
		var book=readings.get(target.getUUID());
		if(book!=null && book.habit(now)!=SecondIntention.Habit.NONE && lastForm!=0){
			int prior=(lastForm-SchoolForms.FIRST)%SchoolForms.PER_SCHOOL;
			proposal=lesson().selection(book.habit(now),phase,book.missed(),prior)-phase;
		}
		if(book!=null && target instanceof ServerPlayer visitor){
			var visit=book.rematch;
			var recalled=visit.choose(book.habit(now),phase,now,lastForm,priorForm,distanceTo(target),aura);
			if(recalled!=null){
				if(!openForm(level,target,now,recalled.form()))return false;
				if(technique==recalled.form().combo() && getTarget()==target){
					visit.committed(recalled,book.pressure.results());
					if(!recalled.response() && visit.tests()==1)
						visitor.sendSystemMessage(Component.translatable(visit.line(),MasterVictories.schoolName(school())).withColor(auraColor()));
				}
				return true;
			}
		}
		var choice=SchoolForms.choose(school(),distanceTo(target),aura,phase,lastForm,priorForm,proposal);
		if (choice==null) return false;
		if(book!=null && lastForm!=0){
			var answer=book.pressure.answer(choice.combo(),now);
			if(answer!=MasterPressure.Exit.UNKNOWN){
				// Still choose among the legal forms. The response may be
				// another clear miss if the challenger changes direction.
				var counter=SchoolForms.choose(school(),distanceTo(target),aura,phase,lastForm,priorForm,
					lesson().answer(answer,phase)-phase);
				if(counter!=null && counter.id()!=choice.id()){
					book.pressure.changed();
					choice=counter;
				}
			}
		}
		return openForm(level,target,now,choice);
	}

	private boolean openForm(ServerLevel level, LivingEntity target, long now, SchoolForms.Form choice) {
		if (choice.school()!=school() || !canHarmParticipant(target) || !hasLineOfSight(target)
				|| aura<choice.combo().cost()+MastersRules.GUARD_COST) return false;
		faceTarget(target);
		exchange=new SchoolExchange(choice,this,target);
		priorForm=lastForm;
		lastForm=choice.id();
		startTechnique(level,target,choice.combo(),now);
		return true;
	}

	/** Picks one of the school's named combos the target is in reach of, avoiding the last few. Paid in beginAttack. */
	private boolean beginTechnique(ServerLevel level, LivingEntity target, long now) {
		if (ordinaryPlanner == null || target != getTarget() || !participant(target) || !hasLineOfSight(target)) return false;
		double distance = distanceTo(target);
		boolean late = MastersRules.phase(getHealth(), getMaxHealth()) >= 1;
		var options = MasterTechniques.forSchool(school()).stream()
			.filter(combo -> distance <= combo.openingReach() && !recentTechniques.contains(combo.id())
				&& aura >= combo.cost() + MastersRules.GUARD_COST)
			.toList();
		if (options.isEmpty()) return false;
		// Later phases lean on the longer chains, but a single heavy blow still turns up.
		var weighted = new ArrayList<MasterTechniques.Technique>();
		for (var combo : options) for (int i = 0; i < (late ? combo.strikes().size() : 1) + MethodsBMasters.extraWeight(combo); i++) weighted.add(combo);
		return startTechnique(level, target, weighted.get(getRandom().nextInt(weighted.size())), now);
	}

	/** Package-private for fixtures: begins one of this Master's own techniques by key, as the live pick would. */
	boolean beginNamedTechnique(String key) {
		if (!(level() instanceof ServerLevel level) || !(getTarget() instanceof LivingEntity target)) return false;
		for (var form : SchoolForms.all()) if (form.school()==school() && form.combo().key().equals(key)) {
			cancelAttack();
			return openForm(level,target,level.getGameTime(),form);
		}
		for (var combo : MasterTechniques.forSchool(school())) if (combo.key().equals(key)) {
			cancelAttack();
			return startTechnique(level, target, combo, level.getGameTime());
		}
		return false;
	}

	private boolean startTechnique(ServerLevel level, LivingEntity target, MasterTechniques.Technique chosen, long now) {
		return startTechnique(level,target,chosen,now,false);
	}

	private boolean startTechnique(ServerLevel level,LivingEntity target,MasterTechniques.Technique chosen,long now,boolean deliberate) {
		technique = chosen;
		firstMark=exchange==null?readOpening(target,chosen):null;
		techniqueStrike = 0;
		techniqueBegan = now;
		recentTechniques.addLast(technique.id());
		while (recentTechniques.size() > 6) recentTechniques.removeFirst();
		entityData.set(DATA_TECHNIQUE, technique.id());
		beginAttack(level, target, MastersRules.Move.TECHNIQUE, now);
		commitStrike(target);
		var detail=readings.get(target.getUUID());
		if(techniques && detail!=null && target instanceof ServerPlayer p){
			if(packSchool>=0 && MethodsBMasters.signature(chosen.key())!=null)
				detail.rematch.playedSignature(currentPhase(),detail.pressure.results(),deliberate);
			detail.pressure.warning(now,chosen,position(),p.position());
			if(exchange!=null && chosen.strikes().size()>1 && raisedShield(p) && detail.pressure.bind(now,chosen.impact(0))){
				p.sendOverlayMessage(Component.translatable("message.wildercord.master.bind").withColor(0xFFCE78));
				// The hand tightens in preparation. Only an actual catch can sound a bind.
				if(!isSilent()) FenceSound.at(level,position().add(0,1.24,0),FenceSound.Cut.GRIP,true,.65,pace().pitch);
				AuraFx.burst(level,this,position().add(0,1.19,0),flatLook(),0xFFD185,1.04F,
					AuraFx.Burst.RING | AuraFx.Burst.SPARKS);
			}
		}
		recoverUntil = Math.max(recoverUntil, now + technique.duration());
		guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		return true;
	}

	private static boolean raisedShield(ServerPlayer p){
		return p.isBlocking() && p.getUseItem().is(Items.SHIELD) && !AuraGuard.guarding(p);
	}

	/** Called only from landed weapon sweeps. A field or an airborne
	 * crescent uses projected directly, even during the same tick. */
	float bladeHit(ServerPlayer player, double damage) {
		if (!AuraGuard.guarding(player)) return projected(player, damage);
		return MasterHitReceipt.blade(this, player, () -> projected(player, damage)).netHealthLost();
	}

	private float meetSteel(ServerLevel level,ServerPlayer p,double damage,
			MasterTechniques.Technique combo,SchoolExchange pattern,long now){
		int index=techniqueStrike;
		boolean raised=raisedShield(p);
		var shield=p.getUseItem();
		var hit=MasterHitReceipt.melee(this,p,!raised && AuraGuard.guarding(p),()->projected(p,damage));
		if(pattern!=null)MasterLesson.remember(p,pattern.review.contact(p.getUUID(),index,hit,now));
		var book=readings.get(p.getUUID());
		if(!raised || !hit.blocked() || book==null || attack!=MastersRules.Move.TECHNIQUE || technique!=combo
				|| getTarget()!=p || !canHarmParticipant(p) || !raisedShield(p) || p.getUseItem()!=shield
				|| p.getCooldowns().isOnCooldown(shield))return hit.net();
		int follow=techniqueStrike==0 && combo.strikes().size()>1?combo.strikes().get(1).tell():0;
		int rest=book.pressure.blocked(now,follow);
		MasterSound.shield(level,this,p,rest);
		if(rest>0){
			// The held shield won this clash. The next warning still has
			// its full length, no damage is awarded and movement stays free.
			p.stopUsingItem();
			p.getCooldowns().addCooldown(shield,rest);
			p.sendOverlayMessage(Component.translatable("message.wildercord.master.turned").withColor(0xFFB969));
		}
		return hit.net();
	}

	/** One authoritative contact per beat. Movement and the future sword
	 * commit together. A callback can still cancel the rest of the chain. */
	private void tickTechnique(ServerLevel level,long now,LivingEntity target) {
		var combo=technique;
		if(combo==null || techniqueStrike>=combo.strikes().size()
				|| exchange!=null && exchange.form.combo()!=combo || now>attackAt) {
			cancelAttack();
			return;
		}
		advanceSteel(level,now);
		if(now<attackAt) return;
		var strike=combo.strikes().get(techniqueStrike);
		var signature=MethodsBMasters.signature(combo.key());
		var pattern=exchange;
		var contact=steel();
		boolean metTarget=false;
		setState(WINDUP,false);
		dev.wildercord.compat.McEntities.swing(this,InteractionHand.MAIN_HAND,true);
		var trail=pattern!=null?pattern.trail():strike.shape()==MasterTechniques.Shape.LANE?
			AuraFxRules.Stroke.THRUST:AuraFxRules.Stroke.SWEEP;
		AuraFx.trail(this,trail,strike.mirrored(),auraColor(),stage(),strike.heavy()?1.43F:1.21F);
		var sound=MasterSound.release(level,this,contact,MasterSound.cut(strike),
			techniqueStrike,strike.heavy()?1.2:.71);
		double damage=MastersRules.damage(partySize,discipline,MastersRules.Move.TECHNIQUE)*strike.damage();
		if(contact!=null) for(var player:new ArrayList<>(level.players())) {
			if(attack!=MastersRules.Move.TECHNIQUE || technique!=combo) return;
			if(!canHarmParticipant(player) || !SlippingSteel.contact(this,contact,position(),player,0) || !hasLineOfSight(player)) continue;
			// Averting the eyes and finding the coil's opening can still
			// defeat the enchantment. Neither can add uncut victims.
			if(signature!=null && !MethodsBMasters.permits(signature,this,player)) continue;
			if(player==target)metTarget=true;
			float lost=player==target && techniques && (pattern!=null || raisedShield(player))
				?meetSteel(level,player,damage,combo,pattern,now):bladeHit(player,damage);
			if(player==target && lost>0)hitThisBeat=true;
			if(lost>0) sound.hit(level,this,player,strike.heavy()?1.2:.71);
			if(lost>0 && technique==combo && canHarmParticipant(player)) {
				if(signature!=null) MethodsBMasters.afflict(signature,this,player);
				if(pattern!=null) pattern.afterHit(this,player);
			}
		}
		if(attack!=MastersRules.Move.TECHNIQUE || technique!=combo) return;
		sound.finish(level,this,target);
		if(techniques && pattern!=null && target instanceof ServerPlayer visitor)
			MasterLesson.remember(visitor,pattern.review.finish(visitor.getUUID(),techniqueStrike,
				contact!=null && hasLineOfSight(visitor) && canHarmParticipant(visitor),now));
		var study=readings.get(target.getUUID());
		if(study!=null){
			study.pressure.impact(metTarget,hitThisBeat);
			study.last(hitThisBeat);
			if(techniqueStrike==0 && contact!=null && hasLineOfSight(target) && canHarmParticipant(target))
				study.pressure.finish(now,target.position(),metTarget);
		}
		hitThisBeat=false;
		if(++techniqueStrike<combo.strikes().size()) {
			if(techniques && sequence>0 && pattern!=null && study!=null && study.missed()
				&& study.habit(now)!=SecondIntention.Habit.NONE
				&& lesson().withdraw(techniqueStrike,distanceTo(target),pattern.form.range(),currentPhase(),true)){
				// Fold instead of chasing a failed entry. Keep the paid
				// recovery and leave the planned close of the form open.
				cancelAttack();
				guardNext=MastersRules.guardAfter(discipline,++sequence);
				retargetBetweenAttacks(level);
				return;
			}
			if(!canHarmParticipant(target) || !hasLineOfSight(target)) {
				cancelAttack();
				return;
			}
			setState(WINDUP,true);
			attackAt=techniqueBegan+combo.impact(techniqueStrike);
			commitStrike(target);
			if(pattern==null && MastersPackB.owns(discipline))
				AuraFx.banner(this,Component.translatable("boss.wildercord.master.technique."+combo.key()),
					Component.translatable(MastersPackB.answer(combo.strikes().get(techniqueStrike).shape())),auraColor(),AuraFxRules.BannerKind.ART);
		} else {
			exchange=null;
			finishTechnique(level,now,combo);
		}
	}

	private void finishTechnique(ServerLevel level, long now, MasterTechniques.Technique combo) {
		var book=getTarget()==null?null:readings.get(getTarget().getUUID());
		if(book!=null)book.rematch.finished(now,book.pressure.results());
		technique = null;
		techniqueStrike = 0;
		attack = null;
		recoverUntil = Math.max(recoverUntil, now + combo.recovery());
		guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		guardNext = MastersRules.guardAfter(discipline, ++sequence);
		retargetBetweenAttacks(level);
	}

	/** Retarget only between committed attacks, giving every enrolled player readable pressure. */
	private void retargetBetweenAttacks(ServerLevel level) {
		if (partySize > 1) {
			var available = level.players().stream().filter(this::participant).sorted(Comparator.comparing(Entity::getUUID)).toList();
			if (!available.isEmpty()) setTarget(available.get(Math.floorMod(sequence, available.size())));
		}
	}

	private static Vec3 rotate(Vec3 direction, double degrees) {
		double radians = Math.toRadians(degrees);
		return new Vec3(direction.x * Math.cos(radians) - direction.z * Math.sin(radians), direction.y,
			direction.x * Math.sin(radians) + direction.z * Math.cos(radians));
	}

	/**
	 * Spellbane: a Master erases every spell sent at it. Each tick, every bolt closing on it within reach comes apart, from
	 * any side and whether or not it guards, at no cost; while it guards it may first send one back at its caster.
	 */
	private void eraseBolts(ServerLevel level, long now) {
		for (RuneBolt bolt : level.getEntitiesOfClass(RuneBolt.class, getBoundingBox().inflate(MastersRules.SPELLBANE_RANGE))) {
			boolean redirected = started() && guarding() && now >= redirectReadyAt && aura >= MastersRules.REDIRECT_COST
				&& bolt.getOwner() instanceof LivingEntity owner && participant(owner) && bolt.swordRedirect(this);
			if (redirected) {
				aura -= MastersRules.REDIRECT_COST;
				redirectReadyAt = now + MastersRules.REDIRECT_REST;
				AuraFx.trail(this, AuraFxRules.Stroke.SWEEP, false, auraColor(), stage(), 0.8F);
				Feels.sound(level, position(), "aura_perfect_guard", 1, 0.8F);
			} else if (bolt.spellbane(this)) {
				erased(level);
			}
		}
	}

	/** Whether a spell is being worked on it right now (its own redirected magic aside): spellbane turns all of it away. */
	public boolean underSpell() {
		dev.wildercord.cast.Cast cast = dev.wildercord.cast.Effects.applyingCast();
		return cast != null && cast.caster != this;
	}

	/** Whether this blow is magic: a spell landing or resolving, a relay, or magic damage of any kind. */
	private boolean spellHit(DamageSource source) {
		return underSpell() || dev.wildercord.cast.SpellDefence.landingSpell() || source instanceof dev.wildercord.cast.RelayDamageSource
			|| source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC);
	}

	/** A spell erased: a flick of the blade and a ring, at most once every few ticks however much magic comes apart at once. */
	public void erased(ServerLevel level) {
		long now = level.getGameTime();
		if (now < erasedFxAt) return;
		erasedFxAt = now + 4;
		AuraFx.trail(this, AuraFxRules.Stroke.SWEEP, false, auraColor(), stage(), 0.8F);
		Feels.sound(level, position(), "aura_perfect_guard", 1, 1.3F);
	}

	private boolean safeMotion(ServerLevel level, Vec3 offset) {
		Vec3 next = position().add(offset);
		BlockPos feet = BlockPos.containing(next);
		return home != null && level.hasChunkAt(feet) && level.getWorldBorder().isWithinBounds(next.x, next.z)
			&& next.distanceToSqr(Vec3.atCenterOf(home)) <= MastersRules.ARENA_RADIUS * MastersRules.ARENA_RADIUS
			&& level.noCollision(this, getBoundingBox().expandTowards(offset))
			&& level.getFluidState(feet).isEmpty() && level.getFluidState(feet.below()).isEmpty()
			&& level.getBlockState(feet.below()).isSolidRender() && !level.getBlockState(feet).is(BlockTags.FIRE)
			&& !level.getBlockState(feet.below()).is(BlockTags.FIRE);
	}

	/**
	 * Evasion: whether it slips this challenger's blow or shot. Its openings always let the blow through: the recovery after
	 * an attack, its breath, a stagger and a broken guard. Otherwise each slip spends focus, and mid-sidestep it is already gone.
	 */
	private boolean evaded(ServerLevel level, DamageSource source) {
		long now = level.getGameTime();
		if (!started() || home == null || !(source.getEntity() instanceof LivingEntity by) || !participant(by)) return false;
		if (staggered() || showing!=null || attack == null && now < recoverUntil) return false;
		if (now < dodgeUntil) {
			slip(level, false);
			return true;
		}
		double cost = attack != null ? MastersRules.EVADE_COST_SWINGING : MastersRules.EVADE_COST;
		if (evadeFocus < cost) return false;
		evadeFocus -= cost;
		slip(level, attack == null && now >= sidestepReadyAt && sidestep(level, by, now));
		return true;
	}

	/** Use the school's exit angle, then its reflection, then straight back. */
	private boolean sidestep(ServerLevel level, LivingEntity from, long now) {
		Vec3 away = position().subtract(from.position());
		Vec3 flat = new Vec3(away.x, 0, away.z);
		flat = flat.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, getYRot()).multiply(1, 0, 1).normalize() : flat.normalize();
		double angle=pace().sidestepAngle(sequence);
		for (Vec3 way : new Vec3[] {rotate(flat,angle),rotate(flat,-angle),flat}) {
			if (!safeMotion(level, way.scale(0.65)) || position().add(way.scale(.65)).distanceToSqr(from.position())<1.2) continue;
			endOrdinaryPhrase();
			getNavigation().stop();
			stopRoute();
			dodgeDirection = way;
			dodgeUntil = now + MastersRules.DODGE_TICKS;
			sidestepReadyAt = now + MastersRules.SIDESTEP_REST;
			setState(DASH, true);
			return true;
		}
		return false;
	}

	/** A slipped blow: a blur where it stood, and a swish (a step's footfall when it moved). */
	private void slip(ServerLevel level, boolean stepped) {
		AuraFx.trail(this, AuraFxRules.Stroke.SWEEP, false, auraColor(), stage(), 0.5F);
		Feels.sound(level, position(), stepped ? "aura_step" : "aura_slash", 0.7F, pace().pitch*(stepped?1.19F:1.52F));
	}

	/** For game tests that measure what a landed blow does: spends its focus and ends any sidestep so the next blow can't be slipped. */
	void spendEvadeFocus() {
		evadeFocus = 0;
		dodgeUntil = 0;
	}

	/** For game tests that count exact aura payments: the crowd's trickle would blur them. */
	void fixAura() {
		auraFixed = true;
	}

	private void stopDodge(long now) {
		dodgeUntil = now;
		setDeltaMovement(0, getDeltaMovement().y, 0);
		setState(DASH, false);
	}

	private void cancelAttack() {
		abandonPressure();
		fold();
		clearSteel();
		endOrdinaryPhrase();
		if (march != null) {
			march.stop();
			recoverUntil = Math.max(recoverUntil, Math.max(march.endsAt(), level().getGameTime() + StoneMarchRules.RECOVERY));
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			setDeltaMovement(0, getDeltaMovement().y, 0);
		}
		march = null;
		if (kiln != null) {
			kiln.stop();
			recoverUntil = Math.max(recoverUntil, Math.max(kiln.endsAt(), level().getGameTime() + EmberKilnRules.RECOVERY));
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			setDeltaMovement(0, getDeltaMovement().y, 0);
		}
		kiln = null;
		if (signature != null) { // ---- masters-a pack
			signature.stop();
			recoverUntil = Math.max(recoverUntil, Math.max(signature.endsAt(), level().getGameTime() + ElementalMasters.MIN_RECOVERY));
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			setDeltaMovement(0, getDeltaMovement().y, 0);
		}
		signature = null;
		if (packB != null) { // ---- masters-b pack
			packB.stop();
			recoverUntil = Math.max(recoverUntil, Math.max(packB.endsAt(), level().getGameTime() + packB.recovery()));
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			setDeltaMovement(0, getDeltaMovement().y, 0);
		}
		packB = null;
		if (methodsA != null) { // ---- methods-a pack
			methodsA.stop();
			methodsAReceipt = methodsA.receipt();
			recoverUntil = Math.max(recoverUntil, Math.max(methodsA.endsAt(), level().getGameTime() + methodsA.recovery()));
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
			setDeltaMovement(0, getDeltaMovement().y, 0);
		}
		methodsA = null;
		if (fracture != null) {
			dropGuard();
			setDeltaMovement(0, getDeltaMovement().y, 0);
			guardNext = false;
			recoverUntil = Math.max(recoverUntil, level().getGameTime() + StoneFractureRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		}
		fracture = null;
		if (reprise != null) {
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, level().getGameTime() + GaleRepriseRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		}
		reprise = null;
		if (pursuit != null) {
			setDeltaMovement(0, getDeltaMovement().y, 0);
			recoverUntil = Math.max(recoverUntil, level().getGameTime() + MasterPursuitRules.RECOVERY);
			guardReadyAt = Math.max(guardReadyAt, recoverUntil);
		}
		pursuit = null;
		if (exchange!=null) {
			exchange=null;
			setDeltaMovement(0,getDeltaMovement().y,0);
		}
		technique = null;
		techniqueStrike = 0;
		entityData.set(DATA_TECHNIQUE, 0);
		entityData.set(DATA_ATTACK, 0);
		entityData.set(DATA_ATTACK_AIM_PITCH, 0F);
		if (state(DASH)) stopDodge(level().getGameTime());
		attack = null;
		lockedAim = null;
		lockedOrigin = null;
		afterburn = null;
		setState(WINDUP, false);
	}

	/** Animation reads this synchronized direction; it never tracks a target independently after aim lock. */
	private void syncAnimationPitch(Vec3 direction) {
		float pitch = (float) -Math.toDegrees(Math.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)));
		entityData.set(DATA_ATTACK_AIM_PITCH, Float.isFinite(pitch) ? pitch : 0F);
	}

	/** Slow effects still hinder footwork, but cannot become an indefinitely renewable full-body stagger. */
	@Override
	public boolean staggered() {
		return level().getGameTime() < staggerUntil || Stance.opened(this);
	}

	/** Shared Statuses.interrupt owns the per-target immunity; this is the master's genuinely interruptible window. */
	public boolean interruptWindup() {
		long now = level().getGameTime();
		if (!started() || !isAlive() || underSpell() || !acceptsInfluence(dev.wildercord.cast.Effects.applying())
			|| !MastersRules.interruptible(attack != null, now, attackAt)) return false;
		cancelAttack();
		dropGuard();
		guardNext = false;
		staggerUntil = now + 12;
		recoverUntil = Math.max(recoverUntil, now + 20);
		getNavigation().stop();
		publishSignal(now);
		return true;
	}

	/** A Master's blade goes through {@link MastersRules#PIERCE} of what armour, Protection and Resistance would stop. */
	@Override
	public float projected(LivingEntity target, double damage) {
		if (!started() || !participant(target)) return 0;
		return MasterHitReceipt.projected(this, target, () -> super.projected(target, damage));
	}

	// Spellbane: no push, pull, launch, swap, flame or frost of a spell moves or marks a Master.
	@Override
	public void setDeltaMovement(Vec3 motion) {
		if (!underSpell()) super.setDeltaMovement(motion);
	}

	@Override
	public void push(double x, double y, double z) {
		if (!underSpell()) super.push(x, y, z);
	}

	@Override
	public boolean teleportTo(ServerLevel level, double x, double y, double z, Set<net.minecraft.world.entity.Relative> relatives, float yRot, float xRot,
			boolean resetCamera) {
		return !underSpell() && super.teleportTo(level, x, y, z, relatives, yRot, xRot, resetCamera);
	}

	@Override
	public void teleportTo(double x, double y, double z) {
		if (!underSpell()) super.teleportTo(x, y, z);
	}

	@Override
	public void setRemainingFireTicks(int ticks) {
		if (!underSpell() || ticks <= getRemainingFireTicks()) super.setRemainingFireTicks(ticks);
	}

	@Override
	public void setTicksFrozen(int ticks) {
		if (!underSpell() || ticks <= getTicksFrozen()) super.setTicksFrozen(ticks);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, damage);
		// Spellbane: magic never lands on a Master, from any side, guard or none. Only blade and aura reach it.
		if (spellHit(source)) {
			erased(level);
			return false;
		}
		if (!acceptsHarmFrom(source.getEntity())) return false;
		// A master already planted behind the guard cannot slip this
		// same melee blow as well. Respect the existing facing, first
		// parry, late block and axe break. Leave an active signature
		// (including Stone Fracture), spells and missiles on their paths.
		ServerPlayer striker=damage>0?guardStriker(source):null;
		if (striker==null && evaded(level,source)) return false;
		if (striker!=null && !hasLineOfSight(striker)) return false;
		Vec3 front=striker==null?Vec3.ZERO:flatLook();
		boolean met=striker!=null && facing(striker.position());
		int hand=striker==null?0:MasterCrossing.hand(front,striker.position().subtract(position()));
		float through = guarded(level, source, damage);
		if (through <= 0) {
			if(met && through<0){
				long now=level.getGameTime();
				entityData.set(GUARD_TOUCH,MasterCrossing.pack(now,MasterCrossing.Result.TURN,hand));
				if(techniques && getTarget()==striker && !staggered() && canHarmParticipant(striker)){
					guardReply=MasterCrossing.turned(striker.getUUID(),front,hand,now,guardUntil);
					recoverUntil=Math.max(recoverUntil,guardReply.ready());
				}
			}
			return false;
		}
		boolean broken=met && !guarding();
		if(broken)entityData.set(GUARD_TOUCH,MasterCrossing.pack(level.getGameTime(),MasterCrossing.Result.BREAK,hand));
		StoneFracture braced = fracture;
		boolean rear = braced != null && braced.rearHit(source, level.getGameTime());
		float health = getHealth(), absorption = getAbsorptionAmount();
		boolean hurt = super.hurtServer(level, source, through);
		boolean wounded=getHealth()<health || getAbsorptionAmount()<absorption;
		if(wounded)guardReply=null;
		if(striker!=null && !broken && isAlive() && wounded){
			long now=level.getGameTime();
			var result=met?MasterCrossing.Result.GIVE:MasterCrossing.Result.FLANK;
			entityData.set(GUARD_TOUCH,MasterCrossing.pack(now,result,hand));
			if(met)FenceSound.at(level,position().add(0,1.23,0).add(front.scale(.72)),FenceSound.Cut.GLANCE,true,.63,pace().pitch);
			recoverUntil=Math.max(recoverUntil,now+(met?8:11));
		}
		if (getHealth() < health) {
			lastCut = level.getGameTime();
			if (striker==null && source.getEntity() instanceof ServerPlayer visitor && attack==null && lastCut<recoverUntil){
				var book=readings.get(visitor.getUUID());
				if(book!=null)book.punished(lastCut);
			}
			if(showing!=null){
				fold();
				recoverUntil=Math.max(recoverUntil,lastCut+8);
				guardReadyAt=Math.max(guardReadyAt,recoverUntil);
			}
		}
		if (rear && fracture == braced && wounded) cancelAttack();
		// A melee break can arrive after this tick's decision has run.
		if ((broken || wounded) && isAlive() && !isRemoved()) publishSignal(level.getGameTime());
		return hurt;
	}

	private ServerPlayer guardStriker(DamageSource source){
		return attack==null && guarding() && source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
			&& source.getEntity() instanceof ServerPlayer p && source.getDirectEntity()==p?p:null;
	}

	@Override
	protected void stagger(DamageSource source,LivingEntity attacker){
		if(!techniques || guardStriker(source)!=attacker || !canHarmParticipant(attacker)){
			super.stagger(source,attacker);
			return;
		}
		var impulse=MasterCrossing.recoil(pace(),attacker.position().subtract(position()),flatLook());
		dev.wildercord.monster.MonsterMagic.shove(attacker,impulse);
		staggerFor(attacker,MasterCrossing.REEL);
	}

	@Override
	protected void guardBroken(ServerLevel level, Player by) {
		super.guardBroken(level, by);
		cancelAttack();
		guardNext = false;
		recoverUntil = Math.max(recoverUntil, level.getGameTime() + 30);
	}

	@Override protected double slashDamage() { return MastersRules.damage(partySize, school(), MastersRules.Move.CRESCENT); }
	@Override protected double slashSpeed() { return discipline == MastersRules.GALE ? 1.5 : 1.25; }
	@Override protected double slashRange() { return MastersRules.PROJECTILE_RANGE; }
	@Override protected double slashWidth() { return 2.5; }
	@Override protected Predicate<Entity> mayCut() { return entity -> entity instanceof LivingEntity living && participant(living); }
	@Override public boolean shouldBeSaved() { return false; }
	@Override public boolean removeWhenFarAway(double distance) { return false; }
	@Override protected int guardTicks() { return MastersRules.GUARD_TICKS; }
	@Override protected int guardRest() { return MastersRules.GUARD_REST; }

	/** Legacy arithmetic for integrations. Native defences use the exact source via {@link BossDamage#pierce}. */
	public static float pierce(float before, float after) {
		return MasterHitReceipt.projecting() ? MastersRules.pierced(before, after) : after;
	}

	@Override
	public void die(DamageSource source) {
		cancelAttack();
		if (level() instanceof ServerLevel level) {
			ServerPlayer finisher = MasterVictories.owner(source.getEntity());
			if (finisher == null) finisher = MasterVictories.owner(source.getDirectEntity());
			boolean legitimate = MasterVictoryRules.legitimate(started(), !isNoAi(), source.is(DamageTypeTags.BYPASSES_INVULNERABILITY),
				finisher != null && participant(finisher));
			Set<UUID> present = new HashSet<>();
			for (ServerPlayer player : level.players()) if (participant(player)) present.add(player.getUUID());
			Set<UUID> credited = legitimate ? MasterVictoryRules.credit(participants, present) : Set.of();
			for (ServerPlayer player : level.players()) {
				if (!participant(player)) continue;
				player.sendSystemMessage(Component.translatable("message.wildercord.master.victory", MasterVictories.schoolName(school())));
				if (credited.contains(player.getUUID())) {
					boolean first = MasterVictories.award(player, school()); // ---- methods-b pack: a pack Master credits its own school's bit
					dev.wildercord.aura.BladeSmithing.reward(player, first);
				}
			}
			MasterGauntlet.felled(this, credited);
		}
		super.die(source);
		closeEncounter();
	}

	@Override
	public void onRemoval(RemovalReason reason) {
		// setRemoved is final and bypasses remove on native unload paths.
		closeEncounter();
		super.onRemoval(reason);
	}

	/** Terminal, idempotent cleanup; death awards must read the accepted roster before this runs. */
	private void closeEncounter() {
		cancelAttack();
		dropGuard();
		getNavigation().stop();
		setTarget(null);
		slashTarget = null;
		slashAim = null;
		participants.clear();
		readings.clear();
		invitations.clear();
		challenger = null;
		waitingFor = null;
		waitingUntil = 0;
		arrival = null;
		home = null;
		bar.removeAllPlayers();
		ACTIVE.remove(this);
	}
}
