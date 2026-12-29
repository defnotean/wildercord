package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Populates the 2,048x2,048 Oathhold megacity with more than 4,000 unique named {@link OathholdCitizen} inhabitants
 * across all 16 archetypes, 7 Adventurer's Guild Request Boards, and outer-ward Knight patrol squads.
 * Runs last in {@link OathholdSectorPiece} after all structures exist so every spawn is checked for wall clearance.
 */
public final class OathholdPopulation {
	private OathholdPopulation() {}

	public record PlannedSpawn(int lx, int ly, int lz, OathholdCitizenRules.Archetype archetype, int tether, float yaw) {}

	public static void build(OathholdCanvas c) {
		placeGuildBoards(c);
		emitCityCitizens(c.clipMinLx(), c.clipMaxLx(), c.clipMinLz(), c.clipMaxLz(),
			p -> c.spawnCitizen(p.lx(), p.ly(), p.lz(), p.archetype(), p.tether(), p.yaw()));
		spawnBoulevardKnightPatrols(c);
	}

	/** Dry-run count of all deterministic citizens planned across a full 2,048x2,048 city. */
	public static int countPlannedCitizens() {
		final int[] count = {0};
		int r = OathholdOrigin.HALF_SIZE;
		emitCityCitizens(-r, r - 1, -r, r - 1, p -> count[0]++);
		return count[0];
	}

	/** Dry-run list of sampled/all planned citizens for unit contract verification. */
	public static List<PlannedSpawn> sampleAllPlannedCitizens() {
		List<PlannedSpawn> all = new ArrayList<>(1024);
		int r = OathholdOrigin.HALF_SIZE;
		emitCityCitizens(-r, r - 1, -r, r - 1, all::add);
		return all;
	}

	private static void placeGuildBoards(OathholdCanvas c) {
		// Adventurers' Guild HQ (Copper Guildhall interior & plaza entrance)
		c.guildBoard(136, 1, 50, Direction.SOUTH);
		c.guildBoard(136, 1, 84, Direction.SOUTH);
		// Central Fountain Plaza
		c.guildBoard(-12, 2, 166, Direction.EAST);
		// Four Cardinal Outer Landmarks
		c.guildBoard(-544, 1, -6, Direction.EAST);
		c.guildBoard(537, 2, -2, Direction.EAST);
		c.guildBoard(0, 1, 540, Direction.SOUTH);
		c.guildBoard(0, 1, -538, Direction.NORTH);
	}

	private static void spawnBoulevardKnightPatrols(OathholdCanvas c) {
		for (int z : new int[]{-760, -360, 360, 760}) {
			c.spawnMob(-4, 1, z, AuraWorld.OATHBOUND_HALBERDIER, z > 0 ? 0.0F : 180.0F, true);
			c.spawnMob(4, 1, z + 8, AuraWorld.OATHBOUND_BASTION, z > 0 ? 180.0F : 0.0F, true);
		}
		for (int x : new int[]{-760, -360, 360, 760}) {
			// One on each approach. The former eastern posts are now
            // the call keys and the door to the south gangway.
            c.spawnMob(x == 760 ? 747 : x, x > 710 ? 2 : 1, -4, AuraWorld.OATHBOUND_BLADE_CHAMPION, x > 0 ? -90.0F : 90.0F, true);
			c.spawnMob(x == 760 ? 781 : x + 8, x > 710 ? 2 : 1, 4, AuraWorld.OATHBOUND_HALBERDIER, x > 0 ? 90.0F : -90.0F, true);
		}
	}

	static void emitCityCitizens(int minX, int maxX, int minZ, int maxZ, Consumer<PlannedSpawn> out) {
		int ay = OathholdOrigin.ACROPOLIS_Y;

		// 1. Fixed Inner Citadel, Guild HQ, Acropolis & Four Outer Landmark rosters (~150 named inhabitants)
		List<PlannedSpawn> landmarks = List.of(
			// The old keeper meets the mail boat at the gardens above the outer moat.
			new PlannedSpawn(FigIsland.KEEPER_X, FigIsland.DECK + 1, FigIsland.KEEPER_Z,
				OathholdCitizenRules.Archetype.PRIEST_CLERIC, 5, 180.0F),
			// Adventurers' Guild HQ (Copper Guildhall [118..154, 46..80])
			new PlannedSpawn(136, 1, 53, OathholdCitizenRules.Archetype.GUILD_MASTER, 8, 0.0F),
			new PlannedSpawn(126, 1, 52, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 4, 0.0F),
			new PlannedSpawn(136, 1, 52, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 4, 0.0F),
			new PlannedSpawn(146, 1, 52, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 4, 0.0F),
			new PlannedSpawn(126, 1, 74, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 4, 180.0F),
			new PlannedSpawn(146, 1, 74, OathholdCitizenRules.Archetype.BLACKSMITH, 5, 180.0F),
			new PlannedSpawn(136, 1, 74, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 5, 180.0F),
			new PlannedSpawn(130, 11, 49, OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE, 6, 0.0F),
			new PlannedSpawn(142, 11, 75, OathholdCitizenRules.Archetype.NOBLE_PATRON, 6, 180.0F),
			new PlannedSpawn(124, 1, 63, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 6, -90.0F),
			new PlannedSpawn(148, 1, 63, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 90.0F),
			new PlannedSpawn(132, 1, 64, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, -45.0F),
			new PlannedSpawn(140, 1, 61, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 45.0F),
			new PlannedSpawn(134, 1, 86, OathholdCitizenRules.Archetype.STREET_SWEEPER, 8, 0.0F),
			new PlannedSpawn(120, 1, 86, OathholdCitizenRules.Archetype.TOWNSFOLK, 10, 90.0F),
			new PlannedSpawn(148, 1, 86, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 10, -90.0F),

			// Fountain Plaza
			new PlannedSpawn(-7, 2, 176, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 6, 90.0F),
			new PlannedSpawn(-4, 1, 196, OathholdCitizenRules.Archetype.TOWNSFOLK, 10, 0.0F),
			new PlannedSpawn(4, 1, 164, OathholdCitizenRules.Archetype.TOWNSFOLK, 10, 180.0F),
			new PlannedSpawn(-10, 1, 172, OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 90.0F),
			new PlannedSpawn(10, 1, 182, OathholdCitizenRules.Archetype.NOBLE_PATRON, 10, -90.0F),
			new PlannedSpawn(-18, 1, 178, OathholdCitizenRules.Archetype.BAKER_COOK, 4, 90.0F),
			new PlannedSpawn(18, 1, 178, OathholdCitizenRules.Archetype.CLOTHIER_TAILOR, 4, -90.0F),

			// Central Canal Promenade & Bridges
			new PlannedSpawn(-14, 1, 70, OathholdCitizenRules.Archetype.TOWNSFOLK, 10, 90.0F),
			new PlannedSpawn(14, 1, 100, OathholdCitizenRules.Archetype.NOBLE_PATRON, 10, -90.0F),
			new PlannedSpawn(-14, 1, 36, OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 90.0F),
			new PlannedSpawn(14, 1, 14, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 10, -90.0F),
			new PlannedSpawn(-16, 1, 134, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 10, 0.0F),
			new PlannedSpawn(16, 1, 44, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 10, -90.0F),
			new PlannedSpawn(-8, 3, 56, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 90.0F),
			new PlannedSpawn(8, 3, 116, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, -90.0F),

			// Grand Market Hall & Bazaar Square
			new PlannedSpawn(-102, 1, 60, OathholdCitizenRules.Archetype.BAKER_COOK, 6, 0.0F),
			new PlannedSpawn(-90, 1, 60, OathholdCitizenRules.Archetype.CLOTHIER_TAILOR, 6, 0.0F),
			new PlannedSpawn(-78, 1, 60, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 6, 0.0F),
			new PlannedSpawn(-66, 1, 60, OathholdCitizenRules.Archetype.CARPENTER_MASON, 6, 0.0F),
			new PlannedSpawn(-106, 1, 100, OathholdCitizenRules.Archetype.BAKER_COOK, 5, 0.0F),
			new PlannedSpawn(-88, 1, 100, OathholdCitizenRules.Archetype.CLOTHIER_TAILOR, 5, 0.0F),
			new PlannedSpawn(-70, 1, 100, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 5, 0.0F),
			new PlannedSpawn(-54, 1, 100, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 0.0F),
			new PlannedSpawn(-106, 1, 128, OathholdCitizenRules.Archetype.JEWELER_BANKER, 5, 180.0F),
			new PlannedSpawn(-88, 1, 128, OathholdCitizenRules.Archetype.CARPENTER_MASON, 5, 180.0F),
			new PlannedSpawn(-70, 1, 128, OathholdCitizenRules.Archetype.BAKER_COOK, 5, 180.0F),
			new PlannedSpawn(-54, 1, 128, OathholdCitizenRules.Archetype.CLOTHIER_TAILOR, 5, 180.0F),
			new PlannedSpawn(-98, 1, 114, OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 0.0F),
			new PlannedSpawn(-76, 1, 114, OathholdCitizenRules.Archetype.TOWNSFOLK, 10, 45.0F),
			new PlannedSpawn(-60, 1, 114, OathholdCitizenRules.Archetype.NOBLE_PATRON, 10, -45.0F),
			new PlannedSpawn(-46, 1, 122, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 10, -90.0F),

			// Great Forge & Blacksmiths' Yard
			new PlannedSpawn(-160, 1, 72, OathholdCitizenRules.Archetype.BLACKSMITH, 6, -90.0F),
			new PlannedSpawn(-148, 1, 68, OathholdCitizenRules.Archetype.BLACKSMITH, 6, 90.0F),
			new PlannedSpawn(-154, 1, 40, OathholdCitizenRules.Archetype.BLACKSMITH, 6, 0.0F),
			new PlannedSpawn(-144, 1, 40, OathholdCitizenRules.Archetype.CARPENTER_MASON, 6, 180.0F),
			new PlannedSpawn(-132, 1, 72, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, -90.0F),
			new PlannedSpawn(-166, 1, 48, OathholdCitizenRules.Archetype.STREET_SWEEPER, 8, 90.0F),

			// Grand Inn & Beer Garden
			new PlannedSpawn(60, 1, 120, OathholdCitizenRules.Archetype.BAKER_COOK, 6, 0.0F),
			new PlannedSpawn(56, 1, 108, OathholdCitizenRules.Archetype.TOWNSFOLK, 6, 180.0F),
			new PlannedSpawn(52, 1, 141, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 0.0F),
			new PlannedSpawn(60, 1, 142, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 180.0F),
			new PlannedSpawn(46, 6, 112, OathholdCitizenRules.Archetype.NOBLE_PATRON, 6, 0.0F),
			new PlannedSpawn(64, 6, 114, OathholdCitizenRules.Archetype.TOWNSFOLK, 6, 180.0F),

			// Upper Acropolis Great Hall, Esplanade, Barracks, Arcanum & Cathedral
			new PlannedSpawn(0, ay + 1, -68, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, 0.0F),
			new PlannedSpawn(-8, ay + 1, -58, OathholdCitizenRules.Archetype.STREET_SWEEPER, 8, 90.0F),
			new PlannedSpawn(8, ay + 1, -58, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, -90.0F),
			new PlannedSpawn(-35, ay + 1, -57, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 8, 0.0F),
			new PlannedSpawn(35, ay + 1, -57, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 0.0F),
			new PlannedSpawn(76, ay + 1, -118, OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE, 8, 0.0F),
			new PlannedSpawn(84, ay + 1, -130, OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE, 8, 180.0F),
			new PlannedSpawn(74, ay + 1, -66, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 8, 90.0F),
			new PlannedSpawn(86, ay + 1, -60, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, -90.0F),
			new PlannedSpawn(146, ay + 1, -175, OathholdCitizenRules.Archetype.PRIEST_CLERIC, 6, 0.0F),
			new PlannedSpawn(154, ay + 1, -114, OathholdCitizenRules.Archetype.PRIEST_CLERIC, 6, 180.0F),
			new PlannedSpawn(148, ay + 1, -124, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 180.0F),
			new PlannedSpawn(-119, ay + 1, -125, OathholdCitizenRules.Archetype.BLACKSMITH, 8, 0.0F),
			new PlannedSpawn(-142, ay + 1, -124, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, 90.0F),
			new PlannedSpawn(-84, ay + 1, -60, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, 0.0F),

			// West Colosseum & Concourse
			new PlannedSpawn(-545, 1, 0, OathholdCitizenRules.Archetype.ARENA_PROMOTER, 5, 90.0F),
			new PlannedSpawn(-584, 1, 0, OathholdCitizenRules.Archetype.ARENA_PROMOTER, 6, -90.0F),
			new PlannedSpawn(-550, 1, -24, OathholdCitizenRules.Archetype.BAKER_COOK, 5, 90.0F),
			new PlannedSpawn(-550, 1, 24, OathholdCitizenRules.Archetype.BLACKSMITH, 5, 90.0F),
			new PlannedSpawn(-542, 1, 14, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 180.0F),
			new PlannedSpawn(-542, 1, -14, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 0.0F),
			new PlannedSpawn(-664, 1, -46, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 45.0F),
			new PlannedSpawn(-556, 1, -46, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, -45.0F),

			// East Harbor Quay & Piers
			new PlannedSpawn(539, 2, 0, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 6, 90.0F),
			new PlannedSpawn(545, 2, -92, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(545, 2, -62, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(545, 2, -32, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(545, 2, 32, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(545, 2, 62, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(545, 2, 92, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 5, 90.0F),
			new PlannedSpawn(538, 2, 14, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 90.0F),
			new PlannedSpawn(538, 2, -14, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 90.0F),
			new PlannedSpawn(552, 2, 20, OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 0.0F),
			new PlannedSpawn(586, 2, 0, OathholdCitizenRules.Archetype.CARPENTER_MASON, 10, -90.0F),
			new PlannedSpawn(624, 2, 120, OathholdCitizenRules.Archetype.FISHMONGER_SAILOR, 10, 90.0F),
			new PlannedSpawn(624, 2, -120, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 10, 90.0F),

			// South King's Square & Imperial Exchange
			new PlannedSpawn(-24, 1, 556, OathholdCitizenRules.Archetype.JEWELER_BANKER, 6, 0.0F),
			new PlannedSpawn(0, 1, 570, OathholdCitizenRules.Archetype.JEWELER_BANKER, 6, 180.0F),
			new PlannedSpawn(24, 1, 556, OathholdCitizenRules.Archetype.JEWELER_BANKER, 6, 0.0F),
			new PlannedSpawn(-40, 1, 570, OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE, 6, 180.0F),
			new PlannedSpawn(-12, 1, 612, OathholdCitizenRules.Archetype.NOBLE_PATRON, 10, 45.0F),
			new PlannedSpawn(12, 1, 644, OathholdCitizenRules.Archetype.CLOTHIER_TAILOR, 10, -135.0F),
			new PlannedSpawn(-26, 1, 614, OathholdCitizenRules.Archetype.BAKER_COOK, 5, 0.0F),
			new PlannedSpawn(26, 1, 614, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 5, 0.0F),
			new PlannedSpawn(-26, 1, 650, OathholdCitizenRules.Archetype.CARPENTER_MASON, 5, 180.0F),
			new PlannedSpawn(26, 1, 650, OathholdCitizenRules.Archetype.STREET_SWEEPER, 8, 180.0F),
			new PlannedSpawn(0, 1, 594, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, 180.0F),

			// North Sovereign Abbey & Cloister Garth
			new PlannedSpawn(-4, 1, -654, OathholdCitizenRules.Archetype.PRIEST_CLERIC, 6, 0.0F),
			new PlannedSpawn(6, 1, -634, OathholdCitizenRules.Archetype.PRIEST_CLERIC, 6, 180.0F),
			new PlannedSpawn(-12, 1, -640, OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE, 6, 90.0F),
			new PlannedSpawn(-10, 1, -582, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 8, 90.0F),
			new PlannedSpawn(10, 1, -582, OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST, 8, -90.0F),
			new PlannedSpawn(0, 1, -544, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 8, 0.0F),
			new PlannedSpawn(12, 1, -568, OathholdCitizenRules.Archetype.NOBLE_PATRON, 8, 180.0F)
		);
		for (PlannedSpawn s : landmarks) {
			if (s.lx() >= minX && s.lx() <= maxX && s.lz() >= minZ && s.lz() <= maxZ) {
				out.accept(s);
			}
		}

		// 2. Lower City non-landmark Townhouse Blocks (~24 blocks -> ~48 citizens)
		for (int gx = -192; gx <= 160; gx += 32) {
			for (int gz = -32; gz <= 160; gz += 32) {
				int x0 = gx + 3, x1 = gx + 29, z0 = gz + 3, z1 = gz + 29;
				if (x1 < minX || x0 > maxX || z1 < minZ || z0 > maxZ) continue;
				if (OathholdOrigin.overlapsInnerLandmark(x0, z0, x1, z1)) continue;
				int h = OathholdOrigin.hash(gx, 11, gz);
				OathholdCitizenRules.Archetype shopRole = switch (h % 5) {
					case 0 -> OathholdCitizenRules.Archetype.BAKER_COOK;
					case 1 -> OathholdCitizenRules.Archetype.CLOTHIER_TAILOR;
					case 2 -> OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST;
					case 3 -> OathholdCitizenRules.Archetype.BLACKSMITH;
					default -> OathholdCitizenRules.Archetype.CARPENTER_MASON;
				};
				out.accept(new PlannedSpawn(gx + 10, 1, gz + 16, shopRole, 8, 0.0F));
				out.accept(new PlannedSpawn(gx + 22, 1, gz + 15, (h & 1) == 0
					? OathholdCitizenRules.Archetype.TOWNSFOLK : OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 180.0F));
			}
		}

		// 3. Outer Imperial Causeway Sidewalks (N/S & E/W, step 64)
		for (int c = -896; c <= 896; c += 64) {
			int ac = Math.abs(c);
			if (ac < 268 || (ac >= 530 && ac <= 684)) continue;
			int feet = ac % 48 == 0 ? 1 : 2;
			if (minX <= 12 && maxX >= -12 && c >= minZ && c <= maxZ) {
				int h = OathholdOrigin.hash(0, 31, c);
				out.accept(new PlannedSpawn(-8, feet, c, h % 3 == 0
					? OathholdCitizenRules.Archetype.STREET_SWEEPER : OathholdCitizenRules.Archetype.TOWNSFOLK, 12, 90.0F));
				out.accept(new PlannedSpawn(8, feet, c, h % 4 == 0
					? OathholdCitizenRules.Archetype.CITY_WATCHMAN : OathholdCitizenRules.Archetype.NOBLE_PATRON, 12, -90.0F));
			}
			if (minZ <= 12 && maxZ >= -12 && c >= minX && c <= maxX && c < 490) {
				int h = OathholdOrigin.hash(c, 33, 0);
				out.accept(new PlannedSpawn(c, feet, -8, h % 3 == 0
					? OathholdCitizenRules.Archetype.CITY_WATCHMAN : OathholdCitizenRules.Archetype.TOWNSFOLK, 12, 0.0F));
				out.accept(new PlannedSpawn(c, feet, 8, h % 4 == 0
					? OathholdCitizenRules.Archetype.STREET_SWEEPER : OathholdCitizenRules.Archetype.TOWNSFOLK, 12, 180.0F));
			}
		}

		// 4. Outer Ring Canal Promenades
		for (int p = -608; p <= 608; p += 96) {
			if (Math.abs(p) <= 76) continue;
			for (int s : new int[]{-641, 641}) {
				if (p >= minX && p <= maxX && s >= minZ && s <= maxZ && p < 496) {
					out.accept(new PlannedSpawn(p, 1, s, (Math.abs(p) & 64) == 0
						? OathholdCitizenRules.Archetype.FISHMONGER_SAILOR : OathholdCitizenRules.Archetype.TOWNSFOLK, 12, 0.0F));
				}
				if (s >= minX && s <= maxX && p >= minZ && p <= maxZ && (s < 0 || Math.abs(p) >= 270)) {
					out.accept(new PlannedSpawn(s, 1, p, OathholdCitizenRules.Archetype.NOBLE_PATRON, 12, 90.0F));
				}
			}
		}

		// 5. Outer Metropolitan Urban Blocks (48x48 city islands -> four or five posts each)
		int startGx = Math.max(-912, Math.floorDiv(minX - 48, 48) * 48);
		int endGx = Math.min(864, Math.floorDiv(maxX + 48, 48) * 48);
		int startGz = Math.max(-912, Math.floorDiv(minZ - 48, 48) * 48);
		int endGz = Math.min(864, Math.floorDiv(maxZ + 48, 48) * 48);

		for (int gx = startGx; gx <= endGx; gx += 48) {
			for (int gz = startGz; gz <= endGz; gz += 48) {
				int x0 = gx + 4, x1 = gx + 44, z0 = gz + 4, z1 = gz + 44;
				if (x1 < minX || x0 > maxX || z1 + 1 < minZ || z0 - 1 > maxZ) continue;
				if (OathholdOrigin.overlapsMajorFeature(x0, z0, x1, z1)) continue;

				int cx = (x0 + x1) / 2, cz = (z0 + z1) / 2;
				int h = OathholdOrigin.hash(x0, 77, z0);
				boolean east = cx >= 0;
				boolean north = cz < 0;

				OathholdCitizenRules.Archetype merchantRole = quadrantMerchant(east, north, h);
				OathholdCitizenRules.Archetype secondaryRole = quadrantSecondary(east, north, h);

				if (h < 18) {
					// Original counters and watch. Register additional apprentices last.
					out.accept(new PlannedSpawn(cx - 4, 2, cz + 6, OathholdCitizenRules.Archetype.GUILD_RECEPTIONIST, 8, 0.0F));
					out.accept(new PlannedSpawn(cx + 4, 2, cz + 6, merchantRole, 8, 0.0F));
					out.accept(new PlannedSpawn(cx - 4, 2, cz - 6, OathholdCitizenRules.Archetype.STREET_SWEEPER, 10, 180.0F));
					out.accept(new PlannedSpawn(cx + 4, 2, cz - 6, OathholdCitizenRules.Archetype.CITY_WATCHMAN, 10, 180.0F));
				} else {
					// Raised y=1 Urban Island: shopkeeper in alley/plaza front (y=2), sweeper, citizen & guard/patron
					out.accept(new PlannedSpawn(x0 + 8, 2, cz - 4, merchantRole, 8, 0.0F));
					out.accept(new PlannedSpawn(x1 - 8, 2, cz + 4, secondaryRole, 10, 180.0F));
					out.accept(new PlannedSpawn(cx - 2, 2, z1 + 1, OathholdCitizenRules.Archetype.TOWNSFOLK, 12, 0.0F));
					out.accept(new PlannedSpawn(cx + 5, 2, z0 - 1, (h & 3) == 0
						? OathholdCitizenRules.Archetype.CITY_WATCHMAN
						: ((h & 1) == 0 ? OathholdCitizenRules.Archetype.STREET_SWEEPER : OathholdCitizenRules.Archetype.NOBLE_PATRON),
						12, 180.0F));
				}
			}
		}

		// Enroll the waterfront last. Keep the order of earlier inhabitants
		// when resolving duplicate names and outfits.
		if (minX <= 6 && maxX >= -6 && maxZ >= 11 && minZ <= 135) {
			for (var crew : CanalCrew.values()) {
				int x = 6 * crew.side;
				if (x < minX || x > maxX || crew.z < minZ || crew.z > maxZ) continue;
				out.accept(new PlannedSpawn(x, 1, crew.z, crew.craft, 4, -90.0F * crew.side));
			}
		}
		if (minX <= 50 && maxX >= 50 && minZ <= 83 && maxZ >= 83)
			out.accept(new PlannedSpawn(50, 1, 83, OathholdCitizenRules.Archetype.BLACKSMITH, 5, 90.0F));
		if (minX <= 42 && maxX >= 42 && minZ <= 82 && maxZ >= 82)
			out.accept(new PlannedSpawn(42, 1, 82, OathholdCitizenRules.Archetype.TOWNSFOLK, 6, -90.0F));

		// Older first-lot inhabitants used to be spawned by the schematic
		// itself. Register each once so names, appearance and posts are unique.
		for (int gx = startGx; gx <= endGx; gx += 48) {
			for (int gz = startGz; gz <= endGz; gz += 48) {
				int x = gx + 24, z = gz + 28;
				if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
				if (OathholdOrigin.overlapsMajorFeature(gx + 4, gz + 4, gx + 44, gz + 44)) continue;
				if (WardPlan.at(gx + 4, gz + 4).householder())
					out.accept(new PlannedSpawn(x, 2, z, OathholdCitizenRules.Archetype.TOWNSFOLK, 8, 180.0F));
			}
		}
		if (minX <= 668 && maxX >= -668 && minZ <= 668 && maxZ >= -668
			&& (minX <= -594 || maxX >= 594 || minZ <= -594 || maxZ >= 594)) {
			for (var b : RingReach.ALL) {
				if (b.x(0,0)+36<minX || b.x(0,0)-36>maxX || b.z(0,0)+36<minZ || b.z(0,0)-36>maxZ) continue;
				for (var p : b.people()) {
					if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
				}
			}
		}
		if (minX <= 191 && maxX >= -191 && maxZ >= -36 && minZ <= -1) {
			for (var p : ParadeCast.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		for (var p : RingReach.HANDS) {
			if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
		}
		if (minX <= -529 && maxX >= -622 && minZ <= 95 && maxZ >= -95 && (minZ <= -74 || maxZ >= 74)) {
			for (var p : GamesRoad.PEOPLE) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= -538 && maxX >= -686 && minZ <= 76 && maxZ >= -76) {
			for (var f : SandFighter.ALL) {
                var p=f.post;
                if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
            }
            for (var f : SandStand.ALL) {
                var p=f.post();
                if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
            }
            for (var p : TournamentSeats.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 73 && maxX >= -73 && minZ <= -534 && maxZ >= -674) {
			for (var p : AbbeyChapter.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 73 && maxX >= -73 && minZ <= 674 && maxZ >= 534) {
			for (var p : ExchangeStaff.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 884 && maxX >= 580 && minZ <= 211 && maxZ >= -211) {
			for (var p : ShipCompany.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX<=946 && maxX>=820 && maxZ>=-211 && minZ<=-6) {
			for (var p : HarborSignal.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
        if(minX<=82 && maxX>=-147 && minZ<=93 && maxZ>=-73){
            for(var leg:BowlRoad.ROW){
                var p=leg.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=495 && maxX>=-173 && minZ<=122 && maxZ>=-84){
            for(var r:CrewSeat.ALL){
                var p=r.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=29 && maxX>=-29 && minZ<=-685 && maxZ>=-690){
            for(var r:Listener.ALL){
                var p=r.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=64 && maxX>=-64 && (minZ<=Mummer.MARKET && maxZ>=Mummer.MARKET ||
                minZ<=Mummer.ABBEY && maxZ>=Mummer.ABBEY)){
            for(var role:Mummer.ALL){
                var p=role.home();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=96 && maxX>=-96 && (minZ<=666 && maxZ>=642 || minZ<=-642 && maxZ>=-666)){
            for(var berth:BoatClub.ALL){
                var p=berth.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=110 && maxX>=-124 && minZ<=92 && maxZ>=2){
            for(var bench:GlassFolk.ALL){
                var p=bench.post;
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
		if(minX<=500 && maxX>=479 && minZ<=224 && maxZ>=-224){
			for(var p:SwanFolk.POSTS)
				if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
		}
		if (minX<=555 && maxX>=500 && maxZ>=-221 && minZ<=221) {
			for (var p : QuayFolk.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX<=786 && maxX>=592 && minZ<=260 && maxZ>=215) {
			for (var p : SlipCrew.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if ((minX<=578 && maxX>=488 && maxZ>=-287 && minZ<=-222) || (minX<=917 && maxX>=787 && maxZ>=223 && minZ<=287)) {
			for (var p : ShoreTrades.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 946 && maxX >= 925 && ((minZ <= -230 && maxZ >= -284) || (minZ <= 284 && maxZ >= 230))) {
			for (var p : WindHands.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX<=923 && maxX>=483 && ((minZ<=-222 && maxZ>=-288) || (minZ<=288 && maxZ>=222))) {
			for (var p : BerthFolk.SHORE) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 791 && maxX >= 567 && minZ <= 207 && maxZ >= -207) {
			for (var p : FisherRegister.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
        if(minX<=947 && maxX>=555 && minZ<=290 && maxZ>=-290){
            for(var hand:DockHand.ALL){
                var p=hand.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=665 && maxX>=-665 && minZ<=665 && maxZ>=-665 &&
            (minX<=-597 || maxX>=597 || minZ<=-597 || maxZ>=597)){
            for(var local:WashDay.ALL){
                var p=local.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=-26 && maxX>=-194 && minZ<=130 && maxZ>=30){
            for(var maker:WingMaker.ALL){
                var p=maker.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=672 && maxX>=-672 && minZ<=672 && maxZ>=-672 &&
            (minX<=-668 || maxX>=668 || minZ<=-668 || maxZ>=668)){
            for(var courier:PostFolk.ALL){
                var p=courier.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((minX< -572 || maxX>572) && (minZ< -572 || maxZ>572)
            && minX<=672 && maxX>=-672 && minZ<=672 && maxZ>=-672){
            for(var hand:RiverHand.ALL){
                var p=hand.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=184 && maxX>=12 && minZ<=-51 && maxZ>=-211){
            for(var lamp:LoftFolk.ALL){
                var p=lamp.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((minX<=587 && maxX>=-587 && minZ<=587 && maxZ>=-587)
            && (minX<=-581 || maxX>=581 || minZ<=-581 || maxZ>=581)){
            for(var worker:Gardener.ALL){
                var p=worker.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
		if ((minX <= 30 && maxX >= -30) || (minZ <= 30 && maxZ >= -30)) {
			for (var p : GateRoad.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
            for(var f:GateHours.ALL)if(f.extra()){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
		}
		if ((minX <= 49 && maxX >= -49) || (minZ <= 49 && maxZ >= -49)) {
            if((minX<=3 && maxX>=-3) || (minZ<=3 && maxZ>=-3)){
                for(var role:StreetChorus.ALL){
                    var p=role.post();
                    if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
                }
                for(var role:BarrowFolk.ALL){
                    var p=role.post();
                    if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
                }
            }
			for (var p : Frontage.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (maxX >= 220 || minX <= -220 || maxZ >= 220 || minZ <= -220) {
			for (var p : BeaconPost.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
        if(maxX>=914 || minX<=-914 || minZ<=-914 || maxZ>=914 ||
                minZ<=-11 && maxZ>=-43 && (minX<=-188 || maxX>=188)){
            for(var a:WardFolk.NEW){
                var p=a.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(maxX>=-196 && minX<=98 && minZ<=153 && maxZ>=5){
            for(var f:ButtonFolk.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if (maxX >= 914 || minX <= -914 || maxZ >= 914 || minZ <= -914) {
            for(var runner:RingRunner.ALL){
                var p=runner.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
			for (var p : WallCourt.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 289 && maxX >= -289 && minZ <= 289 && maxZ >= -289) {
			for (var p : WillowBank.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 182 && maxX >= -182 && minZ <= -153 && maxZ >= -211) {
			for (var p : RoseWalk.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if ((minX <= 212 && maxX >= -212 && minZ <= -44 && maxZ >= -212)) {
			for (var p : WaterStair.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if ((maxZ >= 0 && minZ <= 212 && (maxZ >= 193 || maxX >= 193 || minX <= -193))) {
			for (var p : FairPitch.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 95 && maxX >= -95 && ((minZ <= 717 && maxZ >= 669) || (minZ <= -669 && maxZ >= -717))) {
			for (var p : OuterWorkshop.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= -46 && maxX >= -92 && minZ <= -60 && maxZ >= -190) {
			for (var p : OrderSeat.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= -640 && maxX >= -720 && minZ <= 98 && maxZ >= -98) {
			for (var p : PaddockHands.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX<=931 && maxX>=758 && minZ<=10 && maxZ>=-10) {
			for (var p : PierWatch.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 95 && maxX >= -95 && minZ <= -540 && maxZ >= -620) {
			for (var p : GarthHands.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 47 && maxX >= -47 && minZ <= 698 && maxZ >= 663) {
			for (var p : SupperGuests.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
		if (minX <= 96 && maxX >= -96 && minZ <= 621 && maxZ >= 535) {
			for (var p : MintCourt.ALL) {
				if (p.lx() >= minX && p.lx() <= maxX && p.lz() >= minZ && p.lz() <= maxZ) out.accept(p);
			}
		}
        if(minX<=946 && maxX>=922 && ((minZ<=100 && maxZ>=23) || (minZ<=-23 && maxZ>=-100) || (minZ<=209 && maxZ>=137))){
            for(var hand:BellCrew.ALL){
                var p=hand.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=-103 && maxX>=-161 && minZ<=-132 && maxZ>=-168){
            for(var resident:RailWatch.ALL){
                var p=resident.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=11 && maxX>=-11 && minZ<=-61 && maxZ>=-172){
            for(var visitor:CourtGuest.ALL){
                var p=visitor.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=-45 && maxX>=-108 && minZ<=-47 && maxZ>=-98){
            for(var hand:RamHand.ALL){
                var p=hand.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        // Append only, including on the full-city roll. A square's
        // original four residents keep their name, face and place.
        for(int gx=startGx;gx<=endGx;gx+=48){
            for(int gz=startGz;gz<=endGz;gz+=48){
                var square=GuildSquare.at(gx+24,gz+24);
                if(square==null)continue;
                for(int i=0;i<GuildHand.PAIR;i++){
                    var p=GuildHand.assigned(square,i).post();
                    if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
                }
            }
        }
        if(minX<=644 && maxX>=624 && minZ<=-223 && maxZ>=-260){
            for(var craft:GateCrew.ALL){
                var p=craft.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        // Index each stretch once, from the block north or west of it.
        // A clip can fall wholly on a kerb without touching either house.
        for(int gx=startGx;gx<=endGx;gx+=48)for(int gz=startGz;gz<=endGz;gz+=48){
            for(int axis=0;axis<=1;axis++){
                var carrier=Roundsman.street(gx+24+axis*24,gz+48-axis*24);
                if(carrier==null)continue;
                var p=carrier.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        // Herring Hall buyers joined the census after the street
        // rounds. Keep every earlier name and all its directions.
        if(minX<=770 && maxX>=654 && minZ<=-250 && maxZ>=-258){
            for(var p:BerthFolk.BIDDERS)
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        // The kitchens open onto the outside of the old guild
        // squares. Index by plot, not by all kitchens on every chunk.
        for(int gx=startGx;gx<=endGx;gx+=48)for(int gz=startGz;gz<=endGz;gz+=48){
            var workshop=GuildSquare.at(gx+24,gz+24);
            if(workshop==null)continue;
            for(int corner=0;corner<4;corner++){
                var p=StreetCook.at(workshop,corner).post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((minX<=11 && maxX>=-11) || (minZ<=5 && maxZ>=-5)){
            for(var f:SunBearer.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((maxX>=178 && minX<=288 || maxX>=-288 && minX<=-178) && maxZ>=-215 && minZ<=67){
            for(var f:BellFoundry.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(maxX>=119 && minX<=155 && maxZ>=36 && minZ<=41){
            for(var f:Outrider.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        for(var f:RelayHand.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        if(maxX>=-289 && minX<=552 && maxZ>=-722 && minZ<=722){
            for(var s:ShowStreet.ALL){
                if(s.x(0,0)+21<minX || s.x(0,0)-21>maxX || s.z(0,0)+21<minZ || s.z(0,0)-21>maxZ)continue;
                for(int i=0;i<4;i++){
                    var p=PennyPlayer.ALL.get(4*s.index()+i).post();
                    if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
                }
            }
        }
        if(minX<=45 && maxX>=-45 && minZ<=-263 && maxZ>=-273){
            for(var f:LanternFamily.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((minX<=45 && maxX>=-45 || minZ<=45 && maxZ>=-45) &&
                (maxX>=297 || minX<=-297 || maxZ>=297 || minZ<=-297)){
            for(var f:YardHand.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if((minX<=41 && maxX>=-41 && (maxZ>=920 || minZ<=-920)) ||
            minX<=-920 && minZ<=41 && maxZ>=-41){
            for(var f:FieldHand.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        for(var f:WillowFolk.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        for(var f:Teahouse.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        for(var f:FeatherFolk.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        for(var f:Visitors.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        for(var f:RescueCrew.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        for(var f:CurioHands.ALL){
            var p=f.post();
            if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
        }
        if(minX<=-255 && maxX>=-281 && minZ<=45 && maxZ>=-45){
            for(var f:TiltFolk.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=279 && maxX>=257 && minZ<=45 && maxZ>=-45){
            for(var f:Fishmonger.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=951 && maxX>=950 && minZ<=215 && maxZ>=-215){
            for(var f:ShoreFolk.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=950 && maxX>=945 && minZ<=286 && maxZ>=-286){
            for(var f:FogHand.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=44 && maxX>=-44 && minZ<=274 && maxZ>=262){
            for(var f:SunTroupe.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        // Preserve the order of the older home positions in the census.
        if(minX<=35 && maxX>=-35 || minZ<=35 && maxZ>=-35){
            for(var f:BenchHand.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
        if(minX<=192 && maxX>=-192 && minZ<=192 && maxZ>=0){
            for(var f:SillFolk.ALL){
                var p=f.post();
                if(p.lx()>=minX && p.lx()<=maxX && p.lz()>=minZ && p.lz()<=maxZ)out.accept(p);
            }
        }
	}

	/** Verifies all 16 archetypes appear across a full generated Oathhold city. */
	public static Set<OathholdCitizenRules.Archetype> coveredArchetypes() {
		Set<OathholdCitizenRules.Archetype> seen = EnumSet.noneOf(OathholdCitizenRules.Archetype.class);
		for (PlannedSpawn s : sampleAllPlannedCitizens()) {
			seen.add(s.archetype());
		}
		return seen;
	}

	static OathholdCitizenRules.Archetype quadrantMerchant(boolean east, boolean north, int h) {
		if (!east && north) {
			return (h & 1) == 0 ? OathholdCitizenRules.Archetype.BLACKSMITH : OathholdCitizenRules.Archetype.CARPENTER_MASON;
		}
		if (east && north) {
			return (h % 3 == 0) ? OathholdCitizenRules.Archetype.ALCHEMIST_HERBALIST : OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE;
		}
		if (!east) {
			return switch (h % 3) {
				case 0 -> OathholdCitizenRules.Archetype.BAKER_COOK;
				case 1 -> OathholdCitizenRules.Archetype.CLOTHIER_TAILOR;
				default -> OathholdCitizenRules.Archetype.JEWELER_BANKER;
			};
		}
		return (h % 3 == 0) ? OathholdCitizenRules.Archetype.CARPENTER_MASON : OathholdCitizenRules.Archetype.FISHMONGER_SAILOR;
	}

	static OathholdCitizenRules.Archetype quadrantSecondary(boolean east, boolean north, int h) {
		if (!east && north) return OathholdCitizenRules.Archetype.BLACKSMITH;
		if (east && north) return OathholdCitizenRules.Archetype.SCHOLAR_SCRIBE;
		if (!east) return OathholdCitizenRules.Archetype.BAKER_COOK;
		return (h & 1) == 0 ? OathholdCitizenRules.Archetype.TOWNSFOLK : OathholdCitizenRules.Archetype.FISHMONGER_SAILOR;
	}
}
