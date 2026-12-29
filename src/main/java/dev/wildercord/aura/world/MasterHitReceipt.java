package dev.wildercord.aura.world;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

/** Scoped observation for Master spellbreaks and Driving Cut. Damage and every defence remain authoritative. */
public final class MasterHitReceipt {
	private MasterHitReceipt() {}
	private static final ThreadLocal<Pending> CURRENT = new ThreadLocal<>();

	public record Result(float netHealthLost, float healthLost, float absorptionLost, boolean observed) {
		public boolean damaging() { return observed && MasterPursuitRules.resolvedDamage(healthLost, absorptionLost); }
	}

	private static final class Pending {
		final LivingEntity attacker;
		final LivingEntity target;
		DamageSource source;
		float healthLost, absorptionLost;
		boolean observed, observing, blocked, blade;
		float net;
		Pending(LivingEntity attacker, LivingEntity target) { this.attacker = attacker; this.target = target; }
	}

	/** Bind the exact projected source before element reactions can trigger other nested damage. */
	public static void source(LivingEntity attacker, LivingEntity target, DamageSource source) {
		dev.wildercord.aura.StoneHingeReceipt.masterSource(attacker, target, source);
		Pending pending = CURRENT.get();
		if (pending != null && pending.attacker == attacker && pending.target == target && pending.source == null) pending.source = source;
	}

	/** An opaque token used only by the native Player.actuallyHurt observation hook. */
	public static final class Observation {
		private final Pending pending;
		private final float health, absorption;
		private Observation(Pending pending) {
			this.pending = pending;
			health = pending.target.getHealth(); absorption = pending.target.getAbsorptionAmount();
		}
	}

	/** Snapshot immediately before the matching native damage operation, after earlier element/ward reactions. */
	public static Observation begin(LivingEntity target, DamageSource source) {
		Pending pending = CURRENT.get();
		if (pending == null || pending.observed || pending.observing || target != pending.target || source != pending.source) return null;
		pending.observing = true;
		return new Observation(pending);
	}

	/** Capture before death prevention, totems or AFTER_DAMAGE healing can conceal a real wound. Never changes damage. */
	public static void finish(Observation observation) {
		if (observation == null) return;
		Pending pending = observation.pending;
		pending.observing = false;
		pending.observed = true;
		pending.healthLost = Math.max(0, observation.health - Math.max(0, pending.target.getHealth()));
		pending.absorptionLost = Math.max(0, observation.absorption - pending.target.getAbsorptionAmount());
	}

	/** Nested measurements have their own scope; rejected hits cannot inherit another receipt, even after exceptions. */
	public static Result measure(LivingEntity attacker, LivingEntity target, Supplier<Float> damage) {
		return measured(resolve(attacker, target, damage, false));
	}

	/** Scope a physical strike only after the same moving weapon met this
	 * target. A simultaneous crescent or hazard from that master can share
	 * its actor and its tick, but can never borrow the damage source. */
	static Result blade(SwordMaster master, LivingEntity target, Supplier<Float> damage) {
		return measured(resolve(master, target, damage, WeaponPath.contact(master, target) != null));
	}

	static <T,S> boolean matchesBlade(boolean blade, T target, T actual, S bound, S source) {
		return blade && target != null && target == actual && bound != null && bound == source;
	}

	/** Only a paid perfect guard can take this response, once per source. */
	public static boolean parried(LivingEntity target, DamageSource source) {
		Pending hit = CURRENT.get();
		if (hit == null || hit.observing || hit.observed
			|| !matchesBlade(hit.blade, hit.target, target, hit.source, source)
			|| source.getEntity() != hit.attacker || source.getDirectEntity() != hit.attacker) return false;
		hit.blade = false;
		return true;
	}

	private static Result measured(Pending hit) {
		return new Result(hit.net, hit.healthLost, hit.absorptionLost, hit.observed);
	}

	/** Only a native block of this very damage source counts. Resistance,
	 * invulnerability, a failed attack or simultaneous spell is not a block. */
	static void shield(LivingEntity target, DamageSource source) {
		Pending hit = CURRENT.get();
		if (hit != null && hit.target == target && source == hit.source) hit.blocked = true;
	}

	record Contact(float net, boolean blocked) {}

	static Contact melee(LivingEntity attacker, LivingEntity target, Supplier<Float> damage) {
		Pending hit = resolve(attacker, target, damage, false);
		return new Contact(hit.net, hit.blocked && hit.net == 0 && hit.healthLost == 0 && hit.absorptionLost == 0);
	}

	private static Pending resolve(LivingEntity attacker, LivingEntity target, Supplier<Float> damage, boolean blade) {
		Pending previous = CURRENT.get(), pending = new Pending(attacker, target);
		pending.blade = blade;
		CURRENT.set(pending);
		try {
			pending.net = damage.get();
			return pending;
		} finally {
			if (previous == null) CURRENT.remove();
			else CURRENT.set(previous);
		}
	}
}
