package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.aura.AuraFxRules;
import dev.wildercord.cast.Effects;
import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One owned, stationary Starlit, Hourglass or Crimson signature. The master stays planted for the whole form; every
 * beat is drawn before it lands and no challenger takes more than {@link MastersPackB#CHAIN_CAP} from one form.
 */
final class MastersPackBSignature {
	private final SwordMaster master;
	private final ServerLevel level;
	private final MastersRules.Move kind;
	private final long began;
	private final Vec3 origin;
	private final Set<UUID> roster;
	private final List<Vec3> stars;
	private final Map<UUID, Double> dealt = new HashMap<>();
	private float yaw;
	private Vec3 aim;
	private int beat, landed;
	private long lastTick = Long.MIN_VALUE;
	private boolean finished, released;

	private MastersPackBSignature(SwordMaster master, ServerLevel level, MastersRules.Move kind, long now, float yaw, List<Vec3> stars) {
		this.master = master; this.level = level; this.kind = kind; began = now; origin = master.position(); this.yaw = yaw;
		roster = master.challengers(); this.stars = List.copyOf(stars); aim = look(yaw);
	}

	static MastersPackBSignature prepare(SwordMaster master, ServerPlayer target, int school, int sequence, double aura, long now, long readyAt) {
		if (!MastersPackB.owns(school) || !(master.level() instanceof ServerLevel level) || !master.canBeginKiln(now)
			|| target == null || !master.canHarmParticipant(target) || !master.hasLineOfSight(target) || !master.onGround()) return null;
		double distance = master.distanceTo(target), height = target.getY() - master.getY();
		boolean eligible = switch (school) {
			case MastersPackB.STARLIT -> StarlitConstellationRules.eligible(school, sequence, distance, height, aura, now, readyAt);
			case MastersPackB.HOURGLASS -> HourglassRewindRules.eligible(school, sequence, distance, height, aura, now, readyAt);
			default -> CrimsonFrenzyRules.eligible(school, sequence, distance, height, aura, master.getHealth(), master.getMaxHealth(), now, readyAt);
		};
		if (!eligible || school!=MastersPackB.STARLIT && distance>3.06*master.getScale()) return null;
		Vec3 toward = target.position().subtract(master.position());
		float yaw = (float) Math.toDegrees(Math.atan2(-toward.x, toward.z));
		List<Vec3> stars = new ArrayList<>();
		if (school == MastersPackB.STARLIT) {
			Vec3 forward = look(yaw), right = new Vec3(-forward.z, 0, forward.x);
			for (int i = 0; i < StarlitConstellationRules.STARS; i++) {
				double[] offset = StarlitConstellationRules.offset(i);
				Vec3 star = target.position().add(forward.scale(offset[0])).add(right.scale(offset[1]));
				double r = StarlitConstellationRules.RADIUS;
				if (!master.pursuitInsideArena(new AABB(star.x - r, star.y, star.z - r, star.x + r, star.y + 1, star.z + r))) return null;
				stars.add(star);
			}
		}
		return new MastersPackBSignature(master, level, MastersPackB.signature(school), now, yaw, stars);
	}

	MastersRules.Move kind() { return kind; }

	boolean tick(long now) {
		if (finished) return false;
		if (!validOwner() || now != level.getGameTime() || now < began || now > began + kind.tell
			|| (lastTick == Long.MIN_VALUE ? now != began : now < lastTick || now > lastTick + 1)) return cancel();
		if (now == lastTick) return true;
		lastTick = now;
		int age = (int) (now - began);
		if (kind == MastersRules.Move.CRIMSON_FRENZY && age == 0) {
			// The price is paid up front and is never the blow that ends the trial.
			double price = CrimsonFrenzyRules.price(master.getMaxHealth());
			master.setHealth((float) Math.max(1, master.getHealth() - price));
		}
		if(age==0) {
			if(kind==MastersRules.Move.CRIMSON_FRENZY) lock(CrimsonFrenzyRules.BEATS[0],0);
			if(kind==MastersRules.Move.HOURGLASS_REWIND) lock(HourglassRewindRules.STRIKE,0);
		}
		hold();
		return switch (kind) {
			case STARLIT_CONSTELLATION -> starlit(age);
			case HOURGLASS_REWIND -> hourglass(age);
			default -> crimson(age);
		};
	}

	/** Face once per beat. Rewind keeps the same bearing for both thrusts. */
	private void lock(int impact,int start) {
		if(start>0 && kind==MastersRules.Move.CRIMSON_FRENZY
				&& master.getTarget() instanceof ServerPlayer player && roster.contains(player.getUUID())) {
			var d=player.position().subtract(origin);
			if(d.horizontalDistanceSqr()>.0001) {
				yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
				aim=look(yaw);
			}
		}
		master.lockSignature(aim,impact,impact-start);
	}

	private float cut(double damage,FenceSound.Cut kind,int index,double force) {
		var steel=new SignatureSound.Reply(level,master,kind,index,force);
		float lost=strike(steel::touches,damage,origin.add(0,1,0),steel);
		steel.finish();
		return lost;
	}

	private void hold() {
		master.getNavigation().stop(); master.getMoveControl().setWait(); master.setSpeed(0);
		master.xxa = 0; master.yya = 0; master.zza = 0;
		master.setDeltaMovement(0, master.getDeltaMovement().y, 0);
		master.setYRot(yaw); master.setYHeadRot(yaw); master.setYBodyRot(yaw);
		master.getLookControl().setLookAt(origin.x + aim.x * 8, master.getEyeY(), origin.z + aim.z * 8);
	}

	private boolean starlit(int age) {
		while (beat < StarlitConstellationRules.STARS && age >= StarlitConstellationRules.burst(beat)) {
			Vec3 star = stars.get(beat);
			beat++;
			Omen.STAR.field(level,star,0,StarlitConstellationRules.RADIUS,StrikeField.Height.FULL,
				master.auraColor(),7,true);
			SignatureSound.field(level,master,star,beat-1,null);
			swing();
			strike(player -> {
				Vec3 d = player.position().subtract(star);
				return StarlitConstellationRules.hits(d.x, d.z, d.y);
			}, StarlitConstellationRules.DAMAGE, star.add(0, 1, 0),null);
		}
		if (beat >= StarlitConstellationRules.STARS) return done();
		if(age==0) for(int i=0;i<stars.size();i++)
			Omen.STAR.field(level,stars.get(i),0,StarlitConstellationRules.RADIUS,StrikeField.Height.FULL,
				i==0?0xebeeff:0x9db7ff,StarlitConstellationRules.burst(i)+1,false);
		return true;
	}

	private boolean hourglass(int age) {
		if(beat==1 && age==HourglassRewindRules.REPLAY-HourglassRewindRules.LOCK)
			SignatureSound.replay(level,master,origin.add(0,1.15,0).add(aim.scale(.57)));
		if (beat == 0 && age >= HourglassRewindRules.STRIKE || beat == 1 && age >= HourglassRewindRules.REPLAY) {
			boolean replay = beat++ == 1;
			swing();
			cut(HourglassRewindRules.DAMAGE,FenceSound.Cut.THRUST,replay?1:0,replay?.87:.69);
			if (replay) return done();
			lock(HourglassRewindRules.REPLAY,age);
			return true;
		}

		return true;
	}

	private boolean crimson(int age) {
		if (beat < CrimsonFrenzyRules.BEATS.length && age == CrimsonFrenzyRules.BEATS[beat] - CrimsonFrenzyRules.LOCK) {
			AuraFx.banner(master, Component.translatable("boss.wildercord.master.crimson_frenzy"),
				Component.translatable(MastersPackB.answer(CrimsonFrenzyRules.SHAPES[beat])), master.auraColor(), AuraFxRules.BannerKind.ART);
		}
		if (beat < CrimsonFrenzyRules.BEATS.length && age >= CrimsonFrenzyRules.BEATS[beat]) {
			int current = beat++;
			var edge=switch(CrimsonFrenzyRules.SHAPES[current]) {
				case ARC_LOW -> FenceSound.Cut.RISE;
				case ARC_HIGH -> FenceSound.Cut.CUT;
				case LANE -> FenceSound.Cut.THRUST;
				default -> FenceSound.Cut.SWING;
			};
			swing();
			float lost=cut(CrimsonFrenzyRules.DAMAGE,edge,current,.64+.08*current);
			if(beat<CrimsonFrenzyRules.BEATS.length) lock(CrimsonFrenzyRules.BEATS[beat],age);
			if (lost > 0) {
				landed++;
				double heal = CrimsonFrenzyRules.heal(master.getMaxHealth());
				Effects.withSource(master, () -> master.heal((float) heal));
			}
		}
		if (beat >= CrimsonFrenzyRules.BEATS.length) return done();
		return true;
	}

	private float strike(java.util.function.Predicate<ServerPlayer> inside, double damage, Vec3 from,
			SignatureSound.@org.jspecify.annotations.Nullable Reply steel) {
		// Snapshot before any reaction so a callback cannot drag a safe challenger into the resolving beat.
		List<ServerPlayer> victims = roster.stream().sorted(Comparator.naturalOrder())
			.map(id -> level.getPlayerByUUID(id) instanceof ServerPlayer p ? p : null)
			.filter(p -> p != null && master.canHarmParticipant(p) && inside.test(p)
				&& EmberAfterburn.clear(level, master, from, p.position().add(0, .35, 0))).toList();
		float total = 0;
		for (ServerPlayer player : victims) {
			if (!master.canMaintainAfterburn() || !master.canHarmParticipant(player)) continue;
			double share = MastersPackB.capped(dealt.getOrDefault(player.getUUID(), 0.0), damage);
			if (share <= 0) continue;
			dealt.merge(player.getUUID(), share, Double::sum);
			float lost=Effects.withSource(master, () -> steel==null
				? master.projected(player, share) : master.bladeHit(player, share));
			total += lost;
			if(lost>0 && steel!=null) steel.hit(player);
		}
		return total;
	}


	private boolean done() { finished = true; released = true; return false; }
	private void swing() { dev.wildercord.compat.McEntities.swing(master, InteractionHand.MAIN_HAND, true); }

	private boolean validOwner() {
		return master.canMaintainPackB(this) && master.level() == level && roster.equals(master.challengers())
			&& master.position().distanceToSqr(origin) <= .0025;
	}

	boolean released() { return released; }
	/** Crimson stays open longer when none of its four beats landed. */
	int recovery() {
		return kind == MastersRules.Move.CRIMSON_FRENZY ? CrimsonFrenzyRules.recovery(landed) : kind.recovery;
	}
	long endsAt() { return began + kind.tell + kind.recovery; }
	void stop() { finished = true; }
	private boolean cancel() { stop(); return false; }

	private static Vec3 look(float yaw) {
		double r = Math.toRadians(yaw);
		return new Vec3(-Math.sin(r), 0, Math.cos(r));
	}
}
