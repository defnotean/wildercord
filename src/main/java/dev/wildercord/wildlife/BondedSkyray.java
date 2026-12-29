package dev.wildercord.wildlife;

import dev.wildercord.content.MoteOption;
import dev.wildercord.folk.FamiliarGround;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * A bonded skyray (see {@link SkyMountRules}): one called down by a Skyray Bridle to carry its owner. Ridden, it flies
 * where its rider looks; left alone, it hovers a little while and then goes back to the sky. Only its owner may climb on,
 * and its rider can't strike it. Brought down, its bridle rests for five minutes.
 */
public class BondedSkyray extends Skyray implements Life.Journal {
	private boolean boarding;
	private @Nullable UUID first;

	private @Nullable ServerPlayer rider() {
		return owner==null || !(level() instanceof ServerLevel level)?null:level.getServer().getPlayerList().getPlayer(owner);
	}
	private @Nullable SkyBond active(){
		var p=rider();
		var bond=p==null?null:SkyBond.get(p);
		return bond!=null && bond.active(p.getUUID(),getUUID())?bond:null;
	}
	@Override public boolean writable(){return isAlive() && !isRemoved() && active()!=null;}
	@Override public UUID individual(){return first==null?getUUID():first;}
	@Override public LifeHistory story(){
		var bond=active();
		return bond==null?Life.embedded(this):bond.history();
	}
	@Override public void story(LifeHistory change){
		var bond=active();
		if(bond!=null && !isRemoved() && isAlive())bond.learn(change).save(rider());
	}
	public @Nullable FamiliarGround route(){
		var bond=active();
		return bond==null?null:bond.route().orElse(null);
	}
	public void rememberLanding(FamiliarGround next){
		var bond=active();
		if(bond!=null && !isRemoved() && isAlive() && bond.keeper().equals(next.rider()))
			bond.landed(next).save(rider());
	}
	private @Nullable UUID owner;
	/** Ticks since anyone rode it. */
	private int unridden;

	public BondedSkyray(EntityType<? extends BondedSkyray> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Skyray.createAttributes().add(Attributes.MAX_HEALTH, 40.0);
	}

	public @Nullable UUID owner() {
		return owner;
	}

	public void setOwner(@Nullable UUID owner) {
		if(!java.util.Objects.equals(this.owner,owner))first=null;
		this.owner = owner;
	}

	/**
	 * Calls {@code player}'s skyray down and puts them on it, sending off any other of theirs nearby. Returns null when they
	 * can't be carried now (already riding something).
	 */
	public static @Nullable BondedSkyray call(ServerLevel level, ServerPlayer player) {
		if (player.isPassenger() || player.level()!=level || !player.isAlive() || player.isSpectator()) return null;
		var before=SkyBond.get(player);
		// Earlier saves have only the physical ray and its owner.
		var former=before==null?level.getEntitiesOfClass(BondedSkyray.class,player.getBoundingBox().inflate(256),
				r->player.getUUID().equals(r.owner) && r.isAlive()):java.util.List.<BondedSkyray>of();
		if(former.size()==1)before=SkyBond.meet(player,former.getFirst());
		BondedSkyray ray = MountContent.BONDED_SKYRAY.create(level, EntitySpawnReason.MOB_SUMMONED);
		if (ray == null) {
			return null;
		}
		ray.snapTo(player.getX(), player.getY() + 0.2, player.getZ(), player.getYRot(), 0);
		ray.setOwner(player.getUUID());
		if(!level.addFreshEntity(ray))return null;
		ray.boarding=true;
		try {
			if(!player.startRiding(ray)){
				ray.discard();
				return null;
			}
		} finally {ray.boarding=false;}
		var next=before==null?SkyBond.meet(player,ray):before.called(ray.getUUID());
		ray.first=next.first();
		next.save(player);
		if(before==null){
			Life.remember(ray,player,LifeHistory.Event.MET,"storm_bridle");
			Life.remember(player,ray,LifeHistory.Event.MET,"storm_bridle");
		}
		// Never summon a chunk to retire an earlier body. A sleeping
		// one will recognise the newer call when it next becomes active.
		if(before!=null)for(var world:level.getServer().getAllLevels()){
			if(world.getEntity(before.current()) instanceof BondedSkyray old && old!=ray
					&& player.getUUID().equals(old.owner) && !old.isVehicle())old.leave(world);
		}
		for(var old:former)if(!old.isRemoved() && !old.isVehicle())old.leave(level);
		level.sendParticles(new MoteOption(MoteOption.GLOW, 0xA8D0FF, 0.12F, 40, 0, 0.01F, 0, 0.04F), ray.getX(), ray.getY() + 0.3, ray.getZ(),
			24, 1.2, 0.3, 1.2, 0);
		net.minecraft.sounds.SoundEvent call = Wildlife.sound("skyray_call");
		if (call != null) {
			level.playSound(null, ray.getX(), ray.getY(), ray.getZ(), call, SoundSource.NEUTRAL, 1.5F, 1.1F);
		}
		return ray;
	}

	/** Goes back to the sky. */
	public void leave(ServerLevel level) {
		level.sendParticles(new MoteOption(MoteOption.GLOW, 0xA8D0FF, 0.12F, 40, 0, 0.03F, 0, 0.04F), getX(), getY(), getZ(), 16, 1.0, 0.2, 1.0, 0);
		ejectPassengers();
		discard();
	}

	// ------------------------------------------------------------------ flight

	@Override
	protected boolean steered(ServerLevel level) {
		var p=rider();
		var bond=p==null?null:SkyBond.get(p);
		if(p!=null && bond==null){
			bond=SkyBond.meet(p,this);
			bond.save(p);
		}
		if(bond!=null){
			if(!bond.current().equals(getUUID())){
				if(!isVehicle())leave(level);
				return true;
			}
			first=bond.first();
		}
		if (isVehicle()) {
			unridden = 0;
			return true;
		}
		// Riderless, it holds where it is, rising and falling a little on the air.
		double motion=Math.sin(tickCount*.1)*.004;
		if(bond!=null){
			var landing=bond.route().flatMap(FamiliarGround::landing);
			boolean here=landing.isPresent() && landing.get().dimension().equals(level.dimension())
					&& distanceToSqr(Vec3.atCenterOf(landing.get().pos()))<=144;
			double attention=bond.attention()*(here?1:.4);
			if(attention>0 && p.level()==level && !p.isSpectator() && !p.isInvisible()
					&& p.isAlive() && distanceToSqr(p)<121 && hasLineOfSight(p)){
				var toward=p.position().subtract(position());
				if(toward.horizontalDistanceSqr()>1.44){
					float yaw=(float)Math.toDegrees(Math.atan2(-toward.x,toward.z));
					setYRot(Mth.approachDegrees(getYRot(),yaw,(float)(1.2+2.6*attention)));
					yBodyRot=yHeadRot=getYRot();
				}
				float nod=(float)(Math.sin(Math.clamp((unridden-6)/48.,0,1)*Math.PI)*(5+attention*10));
				setXRot(Mth.approachDegrees(getXRot(),nod,1.8F));
			}
			motion=bond.hover(level.getGameTime(),attention);
		}
		setDeltaMovement(getDeltaMovement().scale(0.8).add(0,motion,0));
		if (++unridden > SkyMountRules.LINGER_TICKS) {
			leave(level);
		}
		return true;
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
	}

	@Override
	protected void tickRidden(Player player, Vec3 input) {
		super.tickRidden(player, input);
		setRot(player.getYRot(), player.getXRot() * 0.4F);
		yRotO = yBodyRot = yHeadRot = getYRot();
		if (canSimulateMovement()) {
			double[] wanted = SkyMountRules.steer(player.getYRot(), player.getXRot(), player.zza, player.xxa);
			Vec3 v = getDeltaMovement();
			setDeltaMovement(SkyMountRules.ease(v.x, wanted[0]), SkyMountRules.ease(v.y, wanted[1]), SkyMountRules.ease(v.z, wanted[2]));
		}
	}

	/** Its course is set in {@link #tickRidden}; the ordinary movement only carries it along. */
	@Override
	protected Vec3 getRiddenInput(Player player, Vec3 input) {
		return Vec3.ZERO;
	}

	@Override
	protected float getRiddenSpeed(Player player) {
		return (float) SkyMountRules.SPEED;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!isVehicle() && player.getUUID().equals(owner) && !player.isSecondaryUseActive()) {
			if (!level().isClientSide()) {
				player.startRiding(this);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		if(!getPassengers().isEmpty() || !(passenger instanceof Player p))return false;
		if(level().isClientSide())return true;
		if(!p.getUUID().equals(owner) || p!=rider() || !p.isAlive() || p.isSpectator())return false;
		var bond=SkyBond.get((ServerPlayer)p);
		return boarding || bond==null || bond.active(owner,getUUID());
	}

	/** A rider stepping off in the air drifts down rather than falls. */
	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (!level().isClientSide() && passenger instanceof LivingEntity living && isAlive()) {
			living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SkyMountRules.SLOW_FALL_TICKS, 0, false, false, true));
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		Entity by = source.getEntity();
		if (by != null && (hasPassenger(by) || by.getUUID().equals(owner))) {
			return false;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void die(DamageSource source) {
		var ownerNow=rider();
		var claimed=ownerNow==null?null:SkyBond.get(ownerNow);
		boolean current=claimed==null || claimed.current().equals(getUUID());
		if(current && ownerNow!=null && ownerNow.level()==level() && distanceToSqr(ownerNow)<256
				&& ownerNow.hasLineOfSight(this))
			Life.remember(ownerNow,individual(),LifeHistory.Event.LOSS,"flight_cut_short",null,0);
		super.die(source);
		if (current && level() instanceof ServerLevel level && owner != null && level.getPlayerByUUID(owner) instanceof Player rider) {
			rider.getCooldowns().addCooldown(new ItemStack(MountContent.SKYRAY_BRIDLE), SkyMountRules.FALLEN_COOLDOWN);
		}
	}

	@Override
	public boolean removeWhenFarAway(double distanceSqr) {
		return false;
	}

	// ------------------------------------------------------------------ saving

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (owner != null) {
			output.putString("owner", owner.toString());
			output.putInt("idle_ticks",unridden);
			if(first!=null) output.store("first_flight",net.minecraft.core.UUIDUtil.CODEC,first);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		String id = input.getStringOr("owner", "");
		unridden=Math.clamp(input.getIntOr("idle_ticks",0),0,SkyMountRules.LINGER_TICKS);
		first=input.read("first_flight",net.minecraft.core.UUIDUtil.CODEC).orElse(null);
		try {
			owner = id.isEmpty() ? null : UUID.fromString(id);
		} catch (IllegalArgumentException e) {
			owner = null;
		}
	}
}
