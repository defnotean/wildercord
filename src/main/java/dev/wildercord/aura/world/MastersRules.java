package dev.wildercord.aura.world;

/**
 * The opt-in Masters of Tomorrow trials. These are starting tuning values, not a claim that a fight has been measured as
 * twenty times harder than a vanilla boss. Difficulty comes from committed patterns and punishable mistakes; it needs playtesting.
 */
public final class MastersRules {
	private MastersRules() {}

	public static final int EMBER = 0, GALE = 1, STONE = 2;
	public static final int MAX_PARTICIPANTS = 8;
	public static final int MAX_ENCOUNTERS = 8;
	public static final int PREPARE_TICKS = 600;
	public static final int INTRODUCTION_TICKS = 200, WAITING_TICKS = 1200, ENTRY_CIRCLE = 8;
	public static final int ABANDON_TICKS = 200;
	public static final int ENCOUNTER_TICKS = 20 * 60 * 20;
	public static final double ARENA_RADIUS = 24.0;
	public static final double PROJECTILE_RANGE = ARENA_RADIUS * 2 + 4;
	public static final double HEALTH = 2200.0;
	public static final double ARMOUR = 12.0;
	public static final int AIM_LOCK = 2;
	/** A Master's guard is a snap brace between flurries, not a long stand; and it is ready again soon after. */
	public static final int GUARD_TICKS = 12, GUARD_REST = 16;

	public static final double AURA_MAX = 100, ATTACK_COST = 12, GUARD_COST = 12, REDIRECT_COST = 20;
	public static final double TECHNIQUE_DAMAGE = 30;
	public static final int BREATH_TICKS = 24, REDIRECT_REST = 100, DODGE_TICKS = 4;
	/** A Master left uncut for {@link #REGEN_DELAY} ticks knits {@link #REGEN_SHARE} of its health back each second. */
	public static final int REGEN_DELAY = 60;
	public static final double REGEN_SHARE = 0.015;

	/** Health a Master of {@code maxHealth} regains this tick, {@code sinceCut} ticks after it last lost any. */
	public static float regen(float maxHealth, long sinceCut) {
		return sinceCut < REGEN_DELAY || !(maxHealth > 0) ? 0 : (float) (maxHealth * REGEN_SHARE / 20);
	}

	/** The share of what armour, Protection and Resistance would take off a Master's cut that its blade goes through anyway. */
	public static final double PIERCE = 0.45;

	/** A cut of {@code before} that defences would bring to {@code after}, once a Master's blade has gone through its share of them. */
	public static float pierced(float before, float after) {
		return after >= before ? after : (float) (after + (before - after) * PIERCE);
	}

	/**
	 * Evasion: a Master slips any challenger's blow or shot while it has focus, and each slip spends one. Focus is deep and
	 * refills fast, more so the more challengers there are, so a crowd swinging at once mostly cuts air. Its openings are
	 * the real way in: its recovery after an attack, its breath, a stagger and a broken guard all leave it fully exposed.
	 */
	public static double evadeFocus(int count) {
		return 6 + 2 * (participants(count) - 1);
	}

	/** Focus regained each tick. */
	public static double evadeRegen(int count) {
		return 0.25 + 0.05 * (participants(count) - 1);
	}

	/** A slip during its own swing costs more: it is already committed. */
	public static final double EVADE_COST = 1, EVADE_COST_SWINGING = 2;
	/** Aura a Master draws back each tick outside its breath for every challenger past the first: a crowd cannot wait out its breaths. */
	public static double auraTrickle(int count) {
		return 0.06 * (participants(count) - 1);
	}
	/** A slip becomes a sidestep at most this often; the rest are leans in place. */
	public static final int SIDESTEP_REST = 10;

	/** A reservation already occupies its slot; opening its lobby must not count as a ninth encounter. */
	public static boolean canAdmitEncounter(int activeCount, boolean alreadyRegistered) {
		return alreadyRegistered || activeCount < MAX_ENCOUNTERS;
	}

	/** A complete windup always precedes harm, and every attack has a guaranteed recovery. */
	public enum Move {
		SWEEP(3, 3, 30), THRUST(4, 4, 42), CRESCENT(4, 4, 36), BREAK_CAST(3, 3, 28),
		CINDER_WAKE(EmberWakeRules.TELL, EmberWakeRules.RECOVERY, EmberWakeRules.CUT_DAMAGE),
		PURSUIT_BREAK(MasterPursuitRules.TELL, MasterPursuitRules.RECOVERY, MasterPursuitRules.DAMAGE),
		CROSSWIND_REPRISE(GaleRepriseRules.TELL, GaleRepriseRules.RECOVERY, GaleRepriseRules.DAMAGE),
		STONE_FRACTURE(StoneFractureRules.TELL, StoneFractureRules.RECOVERY, StoneFractureRules.DAMAGE),
		KILN_RING(EmberKilnRules.TELL, EmberKilnRules.RECOVERY, EmberKilnRules.DAMAGE),
		STONE_FAULT_MARCH(StoneMarchRules.TELL, StoneMarchRules.END - StoneMarchRules.TELL, StoneMarchRules.DAMAGE),
		/** One of the hundred named combos in {@link MasterTechniques}; its own timeline and reach replace these placeholders. */
		TECHNIQUE(MasterTechniques.FIRST_TELL, 6, TECHNIQUE_DAMAGE),
		// ---- masters-a pack
		RIME_LATTICE(RimeLatticeRules.TELL, RimeLatticeRules.END - RimeLatticeRules.TELL, RimeLatticeRules.DAMAGE),
		THUNDER_CHAIN(ThunderChainRules.TELL, ThunderChainRules.END - ThunderChainRules.TELL, ThunderChainRules.DAMAGE),
		VERDANT_BLOOM(VerdantBloomRules.TELL, VerdantBloomRules.RECOVERY, VerdantBloomRules.DAMAGE),
		HOLLOW_PULL(HollowPullRules.TELL, HollowPullRules.RECOVERY, HollowPullRules.DAMAGE),
		// ---- masters-b pack: appended so every older wire id (ordinal + 1) keeps its meaning.
		STARLIT_CONSTELLATION(StarlitConstellationRules.TELL, StarlitConstellationRules.RECOVERY, StarlitConstellationRules.DAMAGE),
		HOURGLASS_REWIND(HourglassRewindRules.TELL, HourglassRewindRules.RECOVERY, HourglassRewindRules.DAMAGE),
		CRIMSON_FRENZY(CrimsonFrenzyRules.TELL, CrimsonFrenzyRules.RECOVERY, CrimsonFrenzyRules.DAMAGE),
		// ---- methods-a pack: appended so every older wire id (ordinal + 1) keeps its meaning.
		TIDE_UNDERTOW_RING(MethodsASignatureRules.UNDERTOW, MethodsASignatureRules.RECOVERY, MethodsASignatureRules.DAMAGE),
		IRON_ANVIL_VERDICT(MethodsASignatureRules.SHOCK, MethodsASignatureRules.RECOVERY, MethodsASignatureRules.DAMAGE),
		DUNE_SHIFTING_SANDS(MethodsASignatureRules.STORM, MethodsASignatureRules.RECOVERY, MethodsASignatureRules.DAMAGE);

		public final int tell, recovery;
		public final double damage;

		Move(int tell, int recovery, double damage) {
			this.tell = tell;
			this.recovery = recovery;
			this.damage = damage;
		}
	}

	private static final Move[][] PATTERNS = {
		{Move.SWEEP, Move.CRESCENT, Move.THRUST, Move.SWEEP},
		{Move.CRESCENT, Move.THRUST, Move.CRESCENT, Move.SWEEP},
		{Move.THRUST, Move.SWEEP, Move.THRUST, Move.CRESCENT},
		// ---- masters-a pack (Rime, Thunder, Verdant, Hollow)
		{Move.THRUST, Move.SWEEP, Move.SWEEP, Move.THRUST},
		{Move.THRUST, Move.CRESCENT, Move.THRUST, Move.SWEEP},
		{Move.SWEEP, Move.SWEEP, Move.THRUST, Move.CRESCENT},
		{Move.SWEEP, Move.THRUST, Move.CRESCENT, Move.THRUST}
	};

	public static int discipline(int value) {
		if (ElementalMasters.owns(value)) return value; // ---- masters-a pack
		if (MastersPackB.owns(value)) return value; // ---- masters-b pack
		if (MethodsAMasters.owns(value)) return value; // ---- methods-a pack
		return Math.max(EMBER, Math.min(STONE, value));
	}

	public static int participants(int count) {
		return Math.max(1, Math.min(MAX_PARTICIPANTS, count));
	}

	/** Locked when the preparation ends; adding bystanders never changes an encounter. */
	public static double health(int count) {
		return HEALTH * (1 + 0.55 * (participants(count) - 1));
	}

	/** Use the visible school's count for the short strokes. Extra
	 * challengers add lanes, never extra force in one blade. A named
	 * technique still carries its own weight and its own contact rules. */
	public static double damage(int count, int school, Move move) {
		int footing = MethodsBMasters.owns(school) ? MethodsBMasters.base(school) : discipline(school);
		var cadence = SchoolCadence.of(schoolId(knownSchool(school) ? school : footing));
		return cadence.committed(move) * (footing == STONE ? 1.1 : 1);
	}

	public static double postureMultiplier(int count) {
		return 1 + 0.25 * (participants(count) - 1);
	}

	/** More challengers add visible attack lanes. One volley may still damage each player only once. */
	public static java.util.List<Double> volleyAngles(int count) {
		return switch (participants(count)) {
			case 1 -> java.util.List.of(0.0);
			case 2 -> java.util.List.of(-8.0, 8.0);
			case 3 -> java.util.List.of(-12.0, 0.0, 12.0);
			case 4 -> java.util.List.of(-18.0, 0.0, 18.0);
			default -> java.util.List.of(-28.0, -14.0, 0.0, 14.0, 28.0);
		};
	}

	/** Elevated/pillar targets use the same telegraphed linear projectile; they never demand impossible ground navigation. */
	public static boolean needsCrescent(double distance, double height) {
		return distance > 6 || Math.abs(height) > 2.5;
	}

	/** Phase changes reorder the pattern, rather than shortening a previously learned tell. */
	public static Move move(int discipline, int sequence, int phase, double distance) {
		if (distance > 6) {
			return Move.CRESCENT;
		}
		Move[] pattern = MastersPackB.owns(discipline) ? MastersPackB.pattern(discipline) // ---- masters-b pack
			: MethodsAMasters.owns(discipline) ? MethodsAMasters.pattern(discipline) : PATTERNS[discipline(discipline)]; // ---- methods-a pack
		return pattern[Math.floorMod(sequence + Math.max(0, Math.min(2, phase)), pattern.length)];
	}

	// ---- masters-a pack
	public static final int RIME = ElementalMasters.RIME, THUNDER = ElementalMasters.THUNDER, VERDANT = ElementalMasters.VERDANT,
		HOLLOW = ElementalMasters.HOLLOW;
	/** One past the highest school this table knows. */
	public static final int SCHOOLS = MethodsBMasters.VENOM + 1; // ---- methods-b pack: Echo, Dawn and Venom (13-15) follow methods-a's Tide, Iron and Dune (10-12)
	public static boolean knownSchool(int school) {
		return school >= EMBER && school <= STONE || ElementalMasters.owns(school) || MastersPackB.owns(school) // ---- masters-b pack
			|| MethodsAMasters.owns(school) // ---- methods-a pack
			|| MethodsBMasters.owns(school); // ---- methods-b pack
	}

	/** Stable method id for a saved school number; unknown future schools keep a distinct fallback. */
	public static String schoolId(int school) {
		if (ElementalMasters.owns(school)) return ElementalMasters.name(school);
		if (MastersPackB.owns(school)) return MastersPackB.id(school);
		if (MethodsAMasters.owns(school)) return MethodsAMasters.id(school);
		if (MethodsBMasters.owns(school)) return MethodsBMasters.id(school);
		return switch (school) {
			case EMBER -> "ember";
			case GALE -> "gale";
			case STONE -> "stone";
			default -> "school_" + school;
		};
	}

	public static int phase(double health, double maximum) {
		if (!Double.isFinite(health) || !Double.isFinite(maximum) || maximum <= 0) {
			return 0;
		}
		return health / maximum <= 0.33 ? 2 : health / maximum <= 0.66 ? 1 : 0;
	}

	/** Stone braces after each attack; other schools after five. A guard is never raised during recovery. */
	public static boolean guardAfter(int discipline, int attacks) {
		return attacks > 0 && (discipline(discipline) == STONE || attacks % 5 == 0);
	}

	/** Spellbane: how close a bolt comes before a Master erases it, from any side, guard or none. */
	public static final double SPELLBANE_RANGE = 4.0;
	/** How squarely a bolt must be closing on a Master (cosine) to be erased; a bolt flying past is left alone. */
	public static final double SPELLBANE_INCOMING = 0.2;

	/**
	 * Spellbane: a Master erases every spell sent at it. A bolt within {@link #SPELLBANE_RANGE} closing on it at all
	 * ({@code incoming}, the cosine between its flight and the way to the Master) comes apart; there is no budget, cost or rest.
	 */
	public static boolean erasesBolt(double distance, double incoming) {
		return Double.isFinite(distance) && distance >= 0 && distance <= SPELLBANE_RANGE
			&& Double.isFinite(incoming) && incoming >= SPELLBANE_INCOMING;
	}

	/** A spell may punish an early tell, while the final locked two ticks remain a committed attack. */
	public static boolean interruptible(boolean winding, long now, long releaseAt) {
		return winding && now < releaseAt - AIM_LOCK;
	}

	/** The locked line is authoritative, so sidestepping after the tell begins works. */
	public static boolean hits(Move move, double forward, double side, double height) {
		if (!Double.isFinite(forward) || !Double.isFinite(side) || !Double.isFinite(height) || Math.abs(height) > 2.5) {
			return false;
		}
		return switch (move) {
			case SWEEP, CINDER_WAKE -> forward >= 0 && forward <= 4 && Math.abs(side) <= Math.min(3.0, 0.8 + forward * 0.8);
			case THRUST -> forward >= 0 && forward <= 6 && Math.abs(side) <= 0.8;
			case BREAK_CAST -> forward >= 0 && forward <= 4 && Math.abs(side) <= 0.8;
			case PURSUIT_BREAK -> MasterPursuitRules.hits(forward, side, height);
			case CROSSWIND_REPRISE -> GaleRepriseRules.hits(forward, side, height);
			case STONE_FRACTURE -> StoneFractureRules.hits(forward, side, height);
			case KILN_RING -> EmberKilnRules.hits(forward, side, height);
			case STONE_FAULT_MARCH -> StoneMarchRules.band(forward, side, height) >= 0;
			case CRESCENT -> false; // The shared Crescents flight owns collision.
			case TECHNIQUE -> false; // Each strike is measured by MasterTechniques.Strike.hits.
			// ---- masters-a pack
			case RIME_LATTICE, THUNDER_CHAIN, VERDANT_BLOOM, HOLLOW_PULL -> false; // ElementalSignature owns collision.
			// ---- masters-b pack
			case STARLIT_CONSTELLATION -> false; // Stars are measured from their own marked points.
			case HOURGLASS_REWIND -> HourglassRewindRules.hits(forward, side, height);
			case CRIMSON_FRENZY -> CrimsonFrenzyRules.hits(2, forward, side, height, false);
			// ---- methods-a pack: the second beat, measured from the planted origin (the executor resolves both beats).
			case TIDE_UNDERTOW_RING, IRON_ANVIL_VERDICT, DUNE_SHIFTING_SANDS -> MethodsASignatureRules.hits(move, 1, forward, side, height, true);
		};
	}
}
