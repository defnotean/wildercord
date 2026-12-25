package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.aura.AuraFxRules;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.feel.Feels;
import dev.wildercord.combat.ChargePath;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField.Height;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;
import java.util.*;

/**
 * A blindfolded stone effigy keeping the Marchkeepers' buried blades. It opens with the drill it was taught, sweep, thrust and
 * guard, then fights as it likes and never throws the same blow twice running: the blade brought round low at whoever gets
 * behind it, a stillness while it listens and a leap on whatever it hears, the buried hands called up beneath anyone who stands
 * about, and a charge with the blade held crosswise. Half broken, it kneels for its rite and fights on roused.
 */
public final class Gravekeeper extends PathfinderMob implements Enemy {
	private static final EntityDataAccessor<Integer> MOVE=SynchedEntityData.defineId(Gravekeeper.class,EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> TELL=SynchedEntityData.defineId(Gravekeeper.class,EntityDataSerializers.INT);
	private static final EntityDataAccessor<Long> BEGAN=SynchedEntityData.defineId(Gravekeeper.class,EntityDataSerializers.LONG);
	private final ServerBossEvent bar=new ServerBossEvent(getUUID(),getType().getDescription(),BossEvent.BossBarColor.WHITE,BossEvent.BossBarOverlay.NOTCHED_10);
	private final MoveDeck deck=new MoveDeck(SwordTombRules.MEMORY);
	private final Map<UUID,Vec3> steps=new HashMap<>();
	private final Map<UUID,Long> grasped=new HashMap<>();
	private final List<Grasp> grasps=new ArrayList<>();
	private final Set<UUID> struck=new HashSet<>();
	/** A buried hand about to come up through the ground at a spot, and which wave of them it rose with. */
	private record Grasp(Vec3 at,long when,long wave){}
	private BlockPos reliquary,home;
	private int left,sequence,quiet,rest;
	private long waves;
	private Vec3 direction=new Vec3(0,0,1),leapFrom=Vec3.ZERO,leapTo=Vec3.ZERO,charge=Vec3.ZERO;
	private EncounterExchange dance;
	private boolean fought,roused;
	public Gravekeeper(EntityType<? extends Gravekeeper> type,Level level){super(type,level);xpReward=100;setPersistenceRequired();}
	public static AttributeSupplier.Builder createAttributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,700).add(Attributes.ARMOR,12).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.FOLLOW_RANGE,28).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
	public void bind(BlockPos altar,BlockPos arena){reliquary=altar.immutable();home=arena.immutable();}
	public BlockPos home(){return home;}
	public Vec3 attackDirection(){return direction;}
	public int move(){return entityData.get(MOVE);}
	/** How long the windup of the sweep or thrust under way was given. */
	public int tell(){return entityData.get(TELL);}
	public boolean roused(){return roused;}
	public float elapsed(float partial){return (float)(level().getGameTime()-entityData.get(BEGAN))+partial;}
	@Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MOVE,SwordTombRules.IDLE);b.define(TELL,SwordTombRules.WINDUP);b.define(BEGAN,0L);}
	@Override protected void registerGoals(){}
	private void pose(int move,int ticks){dance=null;entityData.set(MOVE,move);entityData.set(BEGAN,level().getGameTime());left=ticks;getNavigation().stop();}
	private long since(){return level().getGameTime()-entityData.get(BEGAN);}
	private void settle(){pose(SwordTombRules.IDLE,0);rest=roused?SwordTombRules.ROUSED_REST:SwordTombRules.REST;}
	private TombReliquaryEntity tomb(ServerLevel level){return reliquary!=null && level.hasChunkAt(reliquary) && level.getBlockEntity(reliquary) instanceof TombReliquaryEntity t && Objects.equals(t.guardian(),getUUID())?t:null;}
	private void reset(){
		setHealth(getMaxHealth());pose(SwordTombRules.IDLE,0);sequence=0;rest=0;roused=false;deck.clear();grasps.clear();grasped.clear();steps.clear();
		bar.setColor(BossEvent.BossBarColor.WHITE);
	}
	@Override protected void customServerAiStep(ServerLevel level){
		super.customServerAiStep(level);if(!isAlive())return;
		if(home==null)home=blockPosition();
		if(distanceToSqr(Vec3.atBottomCenterOf(home))>SwordTombRules.ARENA_RADIUS*SwordTombRules.ARENA_RADIUS || getY()<home.getY()-3 || getY()>home.getY()+7){
			teleportTo(home.getX()+.5,home.getY(),home.getZ()+.5);setDeltaMovement(Vec3.ZERO);pose(SwordTombRules.RECOVER,40);
		}
		if(tickCount%10==0){
			var center=Vec3.atCenterOf(home);
			bar.setProgress(getHealth()/getMaxHealth());bar.setName(Component.translatable("boss.wildercord.gravekeeper.status",getType().getDescription(),Component.translatable("boss.wildercord.gravekeeper.move."+move())));
			for(var p:new ArrayList<>(bar.getPlayers()))if(p.level()!=level || !p.isAlive() || p.distanceToSqr(center)>28*28)bar.removePlayer(p);
			for(var p:level.players())if(p.isAlive() && !p.isSpectator() && p.distanceToSqr(center)<24*24)bar.addPlayer(p);
			var target=level.players().stream().filter(p->p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(center)<20*20 && hasLineOfSight(p)).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
			setTarget(target);
			if(fought){var t=tomb(level);if(t!=null)for(var p:level.players())t.participant(p);}
		}
		grasp(level);
		var target=getTarget();
		if(target==null){quiet++;if(quiet==201)reset();}else quiet=0;
		if(left>0)left--;
		if(dance!=null){play(level,target);return;}
		switch(move()){
			case SwordTombRules.LISTEN->listen(level,target);
			case SwordTombRules.VERDICT->verdict(level);
			case SwordTombRules.HANDS->hands(level);
			case SwordTombRules.RAMPART->rampart(level,target);
			case SwordTombRules.IDLE->idle(level,target);
			default->{getNavigation().stop();face(direction);if(left==0)settle();}
		}
	}
	/** Between blows: a moment's pause, closing in, then the next blow, chosen. */
	private void idle(ServerLevel level,LivingEntity target){
		if(target==null){getNavigation().stop();return;}
		getLookControl().setLookAt(target,30,30);
		double d=distanceTo(target);
		if(rest>0){rest--;if(d>3)getNavigation().moveTo(target,1);else getNavigation().stop();return;}
		if(!roused && getHealth()<=getMaxHealth()*.5F){begin(level,SwordTombRules.RITE,target);return;}
		if(sequence<SwordTombRules.DRILL.length){if(d>6){getNavigation().moveTo(target,1);return;}begin(level,SwordTombRules.DRILL[sequence++],target);return;}
		var flat=target.position().subtract(position()).multiply(1,0,1);
		boolean behind=flat.lengthSqr()>1e-4 && flat.normalize().dot(ahead(getYRot()))<-.3;
		int move=SwordTombRules.choose(deck,d,behind,random.nextDouble());
		if(move<0){getNavigation().moveTo(target,1);return;}
		begin(level,move,target);
	}
	void begin(ServerLevel level,int move,LivingEntity target){
		if(move!=SwordTombRules.RITE)deck.played(move);
		struck.clear();
		var flat=target.position().subtract(position()).multiply(1,0,1);
		if(move==SwordTombRules.HEEL)direction=ahead(getYRot());
		else if(flat.lengthSqr()>1e-4)direction=flat.normalize();
		face(direction);
		if(WildDance.tomb(move,0)!=null){
			open(level,move,target,roused?SwordTombRules.ROUSED_WINDUP:SwordTombRules.WINDUP);return;
		}
		switch(move){
			case SwordTombRules.GUARD->{
				pose(move,SwordTombRules.GUARD_TICKS);
				Feels.sound(level,position(),"aura_tomb_brace",.8F,1);
				var side=new Vec3(-direction.z,0,direction.x);
				var at=position().add(direction.scale(.85));
				Omen.CHAIN.path(level,at.subtract(side),at.add(side),.31,Height.HIGH,0xBCA889,SwordTombRules.GUARD_TICKS,false);
			}
			case SwordTombRules.LISTEN->{
				pose(move,SwordTombRules.LISTEN_TELL+SwordTombRules.LISTEN_TICKS);steps.clear();
				sound(level,eyes(),SoundEvents.SCULK_CLICKING,1.6F,.6F);
			}
			case SwordTombRules.HANDS->{
				pose(move,SwordTombRules.HANDS_TELL+(waves()-1)*SwordTombRules.HANDS_EVERY+SwordTombRules.HANDS_RISE+4);
				sound(level,position(),SoundEvents.SOUL_ESCAPE.value(),2F,.5F);
			}
			case SwordTombRules.RAMPART->{
				pose(move,SwordTombRules.RAMPART_TELL+SwordTombRules.RAMPART_TICKS);
				ChargePath.warn(level,this,direction,.2,SwordTombRules.RAMPART_SPEED*SwordTombRules.RAMPART_TICKS+2,
						SwordTombRules.RAMPART_WIDTH,Omen.FAULT,0xD5BB8C,SwordTombRules.RAMPART_TELL+3);
				sound(level,position(),SoundEvents.ARMOR_EQUIP_NETHERITE.value(),1.6F,.6F);
			}
			default->pose(SwordTombRules.IDLE,0);
		}
	}
	private void open(ServerLevel level,int move,LivingEntity target,int tempo){
		var form=Objects.requireNonNull(WildDance.tomb(move,tempo));
		pose(move,form.duration());
		entityData.set(TELL,form.contact(0));
		dance=new EncounterExchange(form,level,this,target,Vec3.atBottomCenterOf(home),
				SwordTombRules.ARENA_RADIUS-1,0xDEBB8B,direction);
		switch(move){
			case SwordTombRules.RITE->Feels.sound(level,position(),"aura_tomb_awake",1.4F,.8F);
			case SwordTombRules.HEEL->sound(level,position(),SoundEvents.GRINDSTONE_USE,1.4F,.6F);
			default->Feels.sound(level,position(),move==SwordTombRules.SWEEP?"aura_tomb_sweep_ready":"aura_tomb_thrust_ready",1,1);
		}
	}

	private void play(ServerLevel level,LivingEntity target){
		getNavigation().stop();face(direction);
		int move=move();
		if(move==SwordTombRules.RITE && since()%3==0){
			level.sendParticles(ParticleTypes.WHITE_ASH,getX(),getY()+1,getZ(),22,5,1.5,5,0);
			if(since()%9==0)sound(level,eyes(),SoundEvents.SOUL_ESCAPE.value(),1.6F,.4F+since()*.01F);
		}
		var blow=dance.advance(level,this,target,since());
		if(blow!=null){
			boolean dig=move==SwordTombRules.THRUST;
			Feels.sound(level,position(),dig?"aura_tomb_thrust":"aura_tomb_sweep",1,blow.index()==0?.78F:1.14F);
			if(blow.index()>0)sound(level,position(),SoundEvents.DEEPSLATE_BREAK,1.5F,.53F);
			if(move!=SwordTombRules.RITE)
				AuraFx.trail(this,dig?AuraFxRules.Stroke.THRUST:AuraFxRules.Stroke.SWEEP,false,0xBDA879,4,1.1F);
			for(var p:prey(level))if(blow.hits(p) && hasLineOfSight(p) &&
					hit(level,p,blow.damage((float)SwordTombRules.damage(move)),0,position(),0))blow.impact(this,p);
		}
		if(left>0)return;
		if(move==SwordTombRules.RITE){
			roused=true;bar.setColor(BossEvent.BossBarColor.RED);
			Feels.sound(level,position(),"aura_tomb_awake",2F,1.2F);
			level.sendParticles(ParticleTypes.SOUL,getX(),getY()+1,getZ(),30,1.5,1,1.5,.1);
			deck.clear();settle();return;
		}
		int next=roused && target!=null?SwordTombRules.chain(move,distanceTo(target)):-1;
		if(next<0){pose(SwordTombRules.RECOVER,move==SwordTombRules.HEEL?SwordTombRules.HEEL_RECOVER:SwordTombRules.RECOVER_TICKS);return;}
		var flat=target.position().subtract(position()).multiply(1,0,1);if(flat.lengthSqr()>1e-4)direction=flat.normalize();
		face(direction);deck.played(next);open(level,next,target,SwordTombRules.CHAIN_WINDUP);
	}

	/** Footfalls stir the buried choir. A crouching player leaves no echo. */
	private void listen(ServerLevel level,LivingEntity target){
		getNavigation().stop();face(direction);
		long s=since();
		if(s%8==0)sound(level,eyes(),SoundEvents.SCULK_CLICKING,1.4F,.6F+random.nextFloat()*.2F);
		for(var p:prey(level)){
			var at=p.position();var was=steps.put(p.getUUID(),at);
			if(s%5==0 && !p.isShiftKeyDown()){
				level.sendParticles(ParticleTypes.SCULK_CHARGE_POP,at.x,at.y+.1,at.z,4,.24,.13,.24,.03);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,at)),at.x,at.y+.14,at.z,3,.3,.08,.3,.07);
			}
			if(was==null || s<SwordTombRules.LISTEN_TELL+SwordTombRules.LISTEN_GRACE)continue;
			var step=at.subtract(was);
			if(SwordTombRules.heard(Math.hypot(step.x,step.z),step.y,p.isShiftKeyDown())){hear(level,p);return;}
		}
		if(left==0){pose(SwordTombRules.LOST,SwordTombRules.LOST_TICKS);sound(level,eyes(),SoundEvents.SCULK_CLICKING_STOP,1.6F,.5F);}
	}
	/** It heard someone: its head snaps round to them and it drops into a crouch to leap. */
	private void hear(ServerLevel level,LivingEntity who){
		leapFrom=position();leapTo=ChargePath.stop(level,this,leapFrom,clamp(who.position()));
		Omen.BONE.field(level,leapTo,0,SwordTombRules.VERDICT_RADIUS,Height.FULL,0xD7C5A9,
				SwordTombRules.VERDICT_CROUCH+SwordTombRules.VERDICT_LEAP,false);
		var flat=leapTo.subtract(position()).multiply(1,0,1);if(flat.lengthSqr()>1e-4)direction=flat.normalize();face(direction);
		struck.clear();pose(SwordTombRules.VERDICT,SwordTombRules.VERDICT_CROUCH+SwordTombRules.VERDICT_LEAP+SwordTombRules.VERDICT_STUCK);
		sound(level,eyes(),SoundEvents.SCULK_CLICKING_STOP,2F,1.4F);Feels.sound(level,position(),"aura_tomb_brace",1.2F,1.3F);
		level.sendParticles(ParticleTypes.SCULK_CHARGE_POP,who.getX(),who.getY()+1,who.getZ(),12,.4,.6,.4,.05);
	}
	/** The first sound fixes the landing. A sidestep leaves the effigy buried. */
	private void verdict(ServerLevel level){
		getNavigation().stop();
		long s=since();int crouch=SwordTombRules.VERDICT_CROUCH,leap=SwordTombRules.VERDICT_LEAP;
		if(s<crouch){
			var flat=leapTo.subtract(position()).multiply(1,0,1);if(flat.lengthSqr()>1e-4)direction=flat.normalize();face(direction);
			level.sendParticles(ParticleTypes.SCULK_CHARGE_POP,leapTo.x,leapTo.y+.2,leapTo.z,2,.3,0,.3,0);
			leapFrom=position();
			return;
		}
		face(direction);
		if(s<crouch+leap){
			double t=(s-crouch+1)/(double)leap;
			var goal=leapFrom.lerp(leapTo,t).add(0,Math.sin(t*Math.PI)*3,0);
			move(MoverType.SELF,goal.subtract(position()));setDeltaMovement(Vec3.ZERO);
			if(s==crouch)sound(level,position(),SoundEvents.RAVAGER_STEP,1.6F,.6F);
			if(s==crouch+leap-1)land(level);
			return;
		}
		if(s%10==0){var at=position().add(direction.scale(1.6));sound(level,at,SoundEvents.GRAVEL_HIT,1.2F,.5F);level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,at)),at.x,at.y+.2,at.z,6,.3,.1,.3,.1);}
		if(left==0){
			var t=getTarget();
			if(roused && t!=null && SwordTombRules.chain(SwordTombRules.VERDICT,distanceTo(t))==SwordTombRules.HEEL)begin(level,SwordTombRules.HEEL,t);
			else settle();
		}
	}
	private void land(ServerLevel level){
		sound(level,position(),SoundEvents.ANVIL_LAND,1.6F,.5F);Feels.sound(level,position(),"aura_tomb_thrust",1.2F,.7F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,position())),getX(),getY()+.2,getZ(),40,1.2,.2,1.2,.2);
		level.sendParticles(ParticleTypes.POOF,getX(),getY()+.3,getZ(),12,1,.1,1,.04);
		AuraFx.groundScar(level,position().add(direction.scale(1.4)),SwordTombRules.VERDICT_RADIUS,70,2);
		double r=SwordTombRules.VERDICT_RADIUS;
		if(leapTo.distanceToSqr(position())>.85)return;
		Omen.BONE.field(level,leapTo,0,r,Height.FULL,0xD7C5A9,7,true);
		for(var p:prey(level)){
			var d=p.position().subtract(leapTo);
			if(d.x*d.x+d.z*d.z<=r*r && Math.abs(d.y)<2 && hasLineOfSight(p))
				hit(level,p,SwordTombRules.damage(SwordTombRules.VERDICT),.6,leapTo,.3);
		}
	}
	/**
	 * Hands of the buried: the blade raised point down and plunged into the ground, and it kneels over it; then wave on wave, a ring
	 * of grave dust and a wisp of soul-fire under each of its prey, and a moment later a hand of stone bursts up there.
	 */
	private void hands(ServerLevel level){
		getNavigation().stop();face(direction);
		long s=since(),now=level.getGameTime();
		if(s<SwordTombRules.HANDS_TELL){
			level.sendParticles(ParticleTypes.SOUL,getX(),getY()+.2,getZ(),2,.8,.1,.8,.02);
			if(s==SwordTombRules.HANDS_TELL-1){
				var at=position().add(direction.scale(1.2));
				sound(level,at,SoundEvents.ANVIL_LAND,1.4F,.4F);AuraFx.groundScar(level,at,1.2,70,2);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,at)),at.x,at.y+.2,at.z,20,.4,.1,.4,.15);
			}
			return;
		}
		long w=s-SwordTombRules.HANDS_TELL;
		if(w%SwordTombRules.HANDS_EVERY==0 && w/SwordTombRules.HANDS_EVERY<waves()){
			waves++;
			var flank=new Vec3(-direction.z,0,direction.x).scale((waves&1)==0?-2.75:2.75);
			for(var p:prey(level)){
				callHand(level,p.position(),now);
				callHand(level,clamp(p.position().add(flank)),now);
				if(roused)callHand(level,clamp(p.position().subtract(flank)),now);
			}
			sound(level,position(),SoundEvents.SOUL_ESCAPE.value(),1.8F,.6F);
		}
		if(s%4==0)level.sendParticles(ParticleTypes.SOUL,getX(),getY()+.3,getZ(),3,1.2,.1,1.2,.02);
		if(left==0)settle();
	}
	private int waves(){return SwordTombRules.HANDS_WAVES+(roused?1:0);}
	/** The buried hands, marked where they will come up and bursting up when their time comes; one to a wave for each of its prey. */
	private void callHand(ServerLevel level,Vec3 at,long now){
		grasps.add(new Grasp(at,now+SwordTombRules.HANDS_RISE,waves));
		Omen.BONE.field(level,at,0,SwordTombRules.GRASP_RADIUS,Height.FLOOR,0xACDEDE,SwordTombRules.HANDS_RISE+1,false);
	}

	private void grasp(ServerLevel level){
		if(grasps.isEmpty())return;
		long now=level.getGameTime();double r=SwordTombRules.GRASP_RADIUS;
		for(var it=grasps.iterator();it.hasNext();){
			var g=it.next();var at=g.at();long to=g.when()-now;
			if(to>0){
				level.sendParticles(ParticleTypes.SOUL,at.x,at.y+.1,at.z,1,.3,0,.3,.01);
				if(to==6)sound(level,at,SoundEvents.GRAVEL_BREAK,1F,.5F);
				continue;
			}
			it.remove();
			Omen.BONE.field(level,at,0,r,Height.FLOOR,0xACDEDE,7,true);
			level.sendParticles(new BlockParticleOption(ParticleTypes.DUST_PILLAR,Blocks.STONE.defaultBlockState()),at.x,at.y+.1,at.z,30,.4,.1,.4,.3);
			level.sendParticles(ParticleTypes.SOUL,at.x,at.y+.8,at.z,6,.3,.6,.3,.04);
			sound(level,at,SoundEvents.DEEPSLATE_BREAK,1.4F,.5F);
			for(var p:prey(level)){
				var d=p.position().subtract(at);
				if(d.x*d.x+d.z*d.z>r*r || d.y<-1 || d.y>1.5 || grasped.getOrDefault(p.getUUID(),-1L)==g.wave())continue;
				grasped.put(p.getUUID(),g.wave());
				if(hit(level,p,SwordTombRules.damage(SwordTombRules.HANDS),0,at,.7))p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,40,1,false,true),this);
			}
		}
	}
	/** A fault tears open along the charge. Lead it into a wall to stun the keeper. */
	private void rampart(ServerLevel level,LivingEntity target){
		getNavigation().stop();
		long s=since();int tell=SwordTombRules.RAMPART_TELL;
		Vec3 side=new Vec3(-direction.z,0,direction.x);
		if(s<tell){
			face(direction);
			if(s%6==0){sound(level,position(),SoundEvents.RAVAGER_STEP,1.4F,.5F);level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,position())),getX(),getY()+.1,getZ(),8,.6,.05,.6,.1);}
			if(s==tell-SwordTombRules.RAMPART_LOCK)sound(level,position(),SoundEvents.ARMOR_EQUIP_NETHERITE.value(),2F,.4F);
			return;
		}
		face(direction);
		long c=s-tell;
		if(c==0){charge=direction.scale(SwordTombRules.RAMPART_SPEED);Feels.sound(level,position(),"aura_tomb_thrust",1.4F,.6F);}
		var before=position();
		move(MoverType.SELF,new Vec3(charge.x,-.3,charge.z));setDeltaMovement(Vec3.ZERO);
		double went=position().subtract(before).multiply(1,0,1).length();
		if(c%2==0)sound(level,position(),SoundEvents.RAVAGER_STEP,1.6F,.7F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,ground(level,position())),getX(),getY()+.2,getZ(),4,.6,.1,.6,.15);
		level.sendParticles(ParticleTypes.CLOUD,getX(),getY()+.4,getZ(),2,.5,.2,.5,.02);
		for(var p:prey(level)){
			if(struck.contains(p.getUUID()))continue;
			var d=p.position().subtract(position());
			if(!SwordTombRules.rampart(d.dot(direction),d.dot(side),d.y) || !hasLineOfSight(p))continue;
			struck.add(p.getUUID());hit(level,p,SwordTombRules.damage(SwordTombRules.RAMPART),1.4,position().subtract(direction),.35);
		}
		if(c>1 && (horizontalCollision || went<SwordTombRules.RAMPART_SPEED*.3)){
			pose(SwordTombRules.WALLED,SwordTombRules.WALLED_TICKS);
			sound(level,position(),SoundEvents.ANVIL_LAND,2F,.4F);Feels.sound(level,position(),"aura_tomb_break",1.2F,.8F);
			var at=position().add(direction.scale(1.2));var wall=level.getBlockState(BlockPos.containing(at.x,getY()+1,at.z));if(wall.isAir())wall=Blocks.STONE.defaultBlockState();
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,wall),at.x,getY()+1.5,at.z,30,.6,.8,.6,.2);
			return;
		}
		if(left==0 || position().add(charge).subtract(Vec3.atBottomCenterOf(home)).multiply(1,0,1).length()>SwordTombRules.ARENA_RADIUS-1){
			// Pulled up short at the edge, or run out: a skid, turf flying.
			sound(level,position(),SoundEvents.GRAVEL_HIT,1.6F,.5F);
			level.sendParticles(ParticleTypes.POOF,getX(),getY()+.3,getZ(),10,.8,.1,.8,.03);
			var t=getTarget();
			if(!roused || t==null){pose(SwordTombRules.RECOVER,SwordTombRules.RAMPART_RECOVER);return;}
			var flat=t.position().subtract(position()).multiply(1,0,1);if(flat.lengthSqr()>1e-4)direction=flat.normalize();
			face(direction);deck.played(SwordTombRules.SWEEP);struck.clear();open(level,SwordTombRules.SWEEP,t,SwordTombRules.CHAIN_WINDUP);
		}
	}
	@Override public boolean hurtServer(ServerLevel level,DamageSource source,float damage){
		if(source.is(DamageTypes.FALL) || source.is(DamageTypes.IN_WALL))return false;
		boolean front=false,axe=false;
		var from=source.getDirectEntity();var origin=source instanceof dev.wildercord.cast.RelayDamageSource?source.getSourcePosition():from==null?null:from.position();if(origin!=null){var delta=origin.subtract(position()).multiply(1,0,1).normalize();front=delta.dot(direction)>.3;}
		if(source.getEntity() instanceof ServerPlayer p){
			axe=source.is(DamageTypes.PLAYER_ATTACK) && p.getMainHandItem().is(ItemTags.AXES);
			if(move()==SwordTombRules.GUARD && front && axe){pose(SwordTombRules.BROKEN,SwordTombRules.BROKEN_TICKS);Feels.sound(level,position(),"aura_tomb_break",1,1);}
		}
		float through=(float)(damage*SwordTombRules.multiplier(move(),front,axe));
		boolean hurt=super.hurtServer(level,source,through);
		if(hurt && source.getEntity() instanceof ServerPlayer p){
			fought=true;var t=tomb(level);if(t!=null)t.participant(p);
			// Struck while it listens, it knows exactly where its striker stands.
			if(move()==SwordTombRules.LISTEN && isAlive())hear(level,p);
		}
		return hurt;
	}
	@Override public void die(DamageSource source){
		if(level() instanceof ServerLevel server){var t=tomb(server);if(t!=null){if(source.getEntity() instanceof ServerPlayer killer && !killer.isCreative() && !killer.isSpectator())fought=true;if(fought)for(var p:server.players())t.participant(p);t.defeated(getUUID());}Guardians.reward(server,this,BossTier.APPRENTICE,bar,source);Feels.sound(server,position(),"aura_tomb_fall",1,1);bar.removeAllPlayers();}
		super.die(source);
	}
	@Override public void remove(RemovalReason reason){bar.removeAllPlayers();super.remove(reason);}
	@Override protected void addAdditionalSaveData(ValueOutput out){super.addAdditionalSaveData(out);if(home!=null)out.store("tomb_home",BlockPos.CODEC,home);if(reliquary!=null)out.store("reliquary",BlockPos.CODEC,reliquary);out.putBoolean("fought",fought);out.putBoolean("roused",roused);out.putInt("drill",sequence);}
	@Override protected void readAdditionalSaveData(ValueInput in){
		super.readAdditionalSaveData(in);home=in.read("tomb_home",BlockPos.CODEC).orElse(null);reliquary=in.read("reliquary",BlockPos.CODEC).orElse(null);fought=in.getBooleanOr("fought",false);
		roused=in.getBooleanOr("roused",false);sequence=Math.min(SwordTombRules.DRILL.length,Math.max(0,in.getIntOr("drill",0)));if(roused)bar.setColor(BossEvent.BossBarColor.RED);
		pose(SwordTombRules.RECOVER,40);
	}
	private List<ServerPlayer> prey(ServerLevel level){var c=home==null?position():Vec3.atCenterOf(home);return level.getEntitiesOfClass(ServerPlayer.class,new AABB(c,c).inflate(20,8,20),p->p.isAlive() && !p.isCreative() && !p.isSpectator());}
	private boolean hit(ServerLevel level,ServerPlayer p,double damage,double shove,Vec3 from,double lift){
		if(!p.hurtServer(level,level.damageSources().mobAttack(this),(float)damage))return false;
		if(shove>0)p.knockback(shove,from.x-p.getX(),from.z-p.getZ(),level.damageSources().mobAttack(this),0);
		if(lift>0)p.setDeltaMovement(p.getDeltaMovement().add(0,lift,0));
		p.needsSync=true;AuraFx.impact(this,p,0xBDA879,4,AuraFxRules.Weight.FULL);
		return true;
	}
	/** A spot pulled back inside the arena, if it lies too near the edge. */
	private Vec3 clamp(Vec3 at){
		var c=Vec3.atBottomCenterOf(home);var d=at.subtract(c).multiply(1,0,1);double most=SwordTombRules.ARENA_RADIUS-2;
		return d.length()>most?c.add(d.normalize().scale(most)).add(0,at.y-c.y,0):at;
	}
	private Vec3 eyes(){return position().add(0,getEyeHeight(),0);}
	private void sound(ServerLevel level,Vec3 at,SoundEvent s,float volume,float pitch){level.playSound(null,at.x,at.y,at.z,s,SoundSource.HOSTILE,volume,pitch);}
	private BlockState ground(ServerLevel level,Vec3 at){var s=level.getBlockState(BlockPos.containing(at.x,at.y-.5,at.z));return s.isAir()?Blocks.STONE.defaultBlockState():s;}
	private Vec3 ahead(float yaw){double r=Math.toRadians(yaw);return new Vec3(-Math.sin(r),0,Math.cos(r));}
	private void face(Vec3 way){float yaw=(float)Math.toDegrees(Math.atan2(-way.x,way.z));setYRot(yaw);yBodyRot=yaw;yHeadRot=yaw;}
}
