package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Four colossal Outer Metropolitan Landmarks at 600-950 blocks from the center:
 * Great Oathbound Tournament Colosseum & Tent Concourse (West), Bustling Imperial Harbor Quay,
 * Lighthouse & 6 Galleons (East), Grand King's Square & Exchange (South), and High Sovereign Abbey (North).
 */
public final class OathholdOuterLandmarks {
	private OathholdOuterLandmarks() {}

	public static void build(OathholdCanvas c) {
		buildColosseum(c);
		buildImperialHarbor(c);
		buildKingsExchangeSquare(c);
		buildSovereignAbbey(c);
	}

	private static void buildColosseum(OathholdCanvas c) {
		TournamentGround.place(c);
	}

	private static void buildImperialHarbor(OathholdCanvas c) {
		if (!c.intersects(498, -262, 954, 262)) return;

		// Stone Harbor Promenade Quay (x 536..555, top surface y = 1) with sparse flush dock lamps
		c.fillWeatheredStone(536, -1, -220, 555, 1, 220);
		for (int x : new int[]{540, 552}) {
			for (int z = Math.max(-220, c.clipMinLz()); z <= Math.min(220, c.clipMaxLz()); z++) {
				if (Math.floorMod(z, 16) == 8) {
					c.set(x, 1, z, OathholdCanvas.OCHRE_LIGHT);
				}
			}
		}
		for (int z = Math.max(-216, c.clipMinLz()); z <= Math.min(216, c.clipMaxLz()); z++) {
			boolean onPier = Math.abs(z) <= 6 || Math.abs(z - 120) <= 6 || Math.abs(z + 120) <= 6;
			if (!onPier) {
				if (Math.floorMod(z, 8) == 0) {
					boolean hasLamp = Math.floorMod(z, 24) == 0;
					c.set(555, 2, z, OathholdCanvas.TUFF_BRICKS);
					c.set(555, 3, z, hasLamp ? OathholdCanvas.LANTERN : OathholdCanvas.slab(Blocks.STONE_BRICK_SLAB, false));
				} else {
					c.set(555, 2, z, OathholdStreetscape.horizontalChain(true));
				}
			}
			if (Math.floorMod(z, 24) == 0 && !onPier) {
				OathholdStreetscape.ornateStreetLamp(c, 553, 2, z, true);
				OathholdStreetscape.cargoCluster(c, 549, 2, z + 4, z);
				OathholdStreetscape.parkBench(c, 552, 2, z - 4, Direction.EAST);
			}
		}

		// Striped Maritime & Fishmonger Stalls along quay (includes x=542, z=-32 -> canopy & hanging lantern at y=4!)
		BlockState[] harborA = {
			Blocks.WOOL.cyan().defaultBlockState(),
			Blocks.WOOL.blue().defaultBlockState(),
			Blocks.WOOL.orange().defaultBlockState()
		};
		BlockState wWhite = Blocks.WOOL.white().defaultBlockState();
		int[] stallZ = {-180, -148, -92, -62, -32, 32, 62, 92, 148, 180};
		for (int i = 0; i < stallZ.length; i++) {
			int sz = stallZ[i];
			OathholdStreetscape.marketStall(c, 542, 2, sz, harborA[i % harborA.length], wWhite, 620 + i);
		}
		// Dockside timber piles, raw ore stacks & cargo wagons
		c.fill(546, 2, -48, 551, 3, -45, OathholdCanvas.SPRUCE_LOG);
		c.fill(547, 2, 45, 550, 3, 47, Blocks.RAW_IRON_BLOCK.defaultBlockState());
		c.fill(548, 2, 48, 550, 3, 49, OathholdCanvas.GOLD);
		OathholdStreetscape.merchantWagon(c, 547, 2, -78, true, 651);
		OathholdStreetscape.merchantWagon(c, 547, 2, 78, true, 652);

		for (int pz : new int[]{-120, 0, 120}) {
			c.fillWeatheredStone(555, -2, pz - 6, 710, 1, pz + 6);
			c.fill(556, 1, pz - 4, 708, 1, pz + 4, OathholdCanvas.SPRUCE);
			for (int x = 570; x <= 685; x += 24) {
				OathholdStreetscape.ornateStreetLamp(c, x, 2, pz - 5, false);
				OathholdStreetscape.ornateStreetLamp(c, x, 2, pz + 5, false);
				OathholdStreetscape.cargoCluster(c, x + 6, 2, pz - 4, x + pz);
			}
			OathholdStreetscape.merchantWagon(c, 608, 2, pz, false, 670 + pz);
			// Towering Timber Harbor Cargo Crane near tip of pier
			c.fill(694, 2, pz - 1, 695, 15, pz - 1, OathholdCanvas.DARK_OAK_LOG);
			c.fill(694, 14, pz - 1, 704, 14, pz - 1, OathholdCanvas.DARK_OAK);
			c.fill(703, 9, pz - 1, 703, 13, pz - 1, OathholdCanvas.CHAIN);
			c.fill(702, 7, pz - 2, 704, 8, pz, OathholdCanvas.SPRUCE);
		}

		// Admiralty Harbor Guildhall + Dockside Harbor Tavern & patio tables
		OathholdBuildings.build(c, 0, 504, -24, 534, 24, 3,
			Blocks.CUT_COPPER_STAIRS.waxed().weathered(), Blocks.CUT_COPPER_SLAB.waxed().weathered(),
			true, OathholdBuildings.Theme.MARITIME_SE, true, 601);
		OathholdBuildings.build(c, 0, 506, 30, 532, 54, 2,
			Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB,
			false, OathholdBuildings.Theme.MARITIME_SE, false, 603);
		c.chest(518, 2, 0, Direction.EAST, OathholdSites.LOOT_MARKET, 602L);
		for (int ptz : new int[]{-16, -8, 8, 16, 36, 46}) {
			OathholdStreetscape.patioTable(c, 538, 2, ptz, Blocks.CARPET.cyan().defaultBlockState(), wWhite);
		}
		c.spawnMob(551, 2, -12, AuraWorld.OATHBOUND_BASTION, 90.0F, true);
		c.spawnMob(551, 2, 12, AuraWorld.OATHBOUND_HALBERDIER, 90.0F, true);

		// Central Breakwater Imperial Lighthouse between the galleons & NE Headland Beacon
		buildHarborLighthouse(c, 840, -16);
		buildHarborLighthouse(c, 928, -158);

		// Six 3-Mast Sailing Galleons with Emerald-Cross white sails moored across Harbor Basin!
		int[][] galleons = {{626, -58}, {626, 58}, {760, -58}, {760, 58}, {844, -150}, {844, 150}};
		for (int[] g : galleons) {
			buildGalleon(c, g[0], g[1]);
		}
	}

	private static void buildHarborLighthouse(OathholdCanvas c, int lhx, int lhz) {
		if (!c.intersects(lhx - 14, lhz - 14, lhx + 14, lhz + 14)) return;
		c.fillWeatheredStone(lhx - 10, -4, lhz - 10, lhx + 10, 2, lhz + 10);
		for (int x = lhx - 9; x <= lhx + 9; x += 3) {
			for (int z = lhz - 9; z <= lhz + 9; z += 3) {
				c.set(x, 2, z, OathholdCanvas.OCHRE_LIGHT);
			}
		}
		for (int dy = 3; dy <= 44; dy++) {
			int r = Math.max(4, 9 - dy / 10);
			BlockState band = (dy / 5) % 2 == 0 ? OathholdCanvas.CALCITE : OathholdCanvas.STONE_BRICKS;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d <= r + 0.3 && d >= r - 1.5) {
						c.set(lhx + dx, dy, lhz + dz, band);
					}
				}
			}
		}
		c.fill(lhx - 3, 45, lhz - 3, lhx + 3, 50, lhz + 3, Blocks.STAINED_GLASS.yellow().defaultBlockState());
		c.fill(lhx - 2, 45, lhz - 2, lhx + 2, 50, lhz + 2, OathholdCanvas.SEA_LANTERN);
		c.fill(lhx - 1, 46, lhz - 1, lhx + 1, 49, lhz + 1, OathholdCanvas.OCHRE_LIGHT);
		c.ribbedDome(lhx, 51, lhz, 5, 5, OathholdCanvas.GOLD, OathholdCanvas.RAW_GOLD, OathholdCanvas.GOLD);
		c.flagPennant(lhx, 57, lhz);
	}

	private static void buildGalleon(OathholdCanvas c, int cx, int cz) {
		if (!c.intersects(cx - 28, cz - 14, cx + 30, cz + 14)) return;
		BlockState hull = OathholdCanvas.DARK_OAK;
		BlockState trim = OathholdCanvas.SPRUCE_LOG;
		BlockState deck = OathholdCanvas.SPRUCE;
		BlockState mast = OathholdCanvas.DARK_OAK_LOG;
		BlockState sailWhite = Blocks.WOOL.white().defaultBlockState();
		BlockState sailGreen = Blocks.WOOL.green().defaultBlockState();

		for (int dx = -22; dx <= 22; dx++) {
			int halfBeam = Math.max(1, (int) Math.round(7.5 * Math.sqrt(Math.max(0.0, 1.0 - (dx * dx) / 505.0))));
			for (int dz = -halfBeam; dz <= halfBeam; dz++) {
				for (int dy = -3; dy <= 3; dy++) {
					boolean edge = Math.abs(dz) >= halfBeam - 1 || dy <= -2 || Math.abs(dx) >= 20;
					if (edge) {
						c.set(cx + dx, dy, cz + dz, dy == 3 ? trim : hull);
					} else if (dy == 1) {
						c.set(cx + dx, dy, cz + dz, deck);
					} else if (dy > 1) {
						c.set(cx + dx, dy, cz + dz, OathholdCanvas.AIR);
					}
				}
			}
		}
		// Tiered sterncastle with cabin windows + forecastle + bowsprit
		c.fill(cx - 21, 4, cz - 5, cx - 10, 7, cz + 5, hull);
		c.fill(cx - 20, 8, cz - 4, cx - 11, 8, cz + 4, deck);
		c.set(cx - 21, 6, cz - 2, OathholdCanvas.OCHRE_LIGHT);
		c.set(cx - 21, 6, cz + 2, OathholdCanvas.OCHRE_LIGHT);
		c.fill(cx + 12, 4, cz - 4, cx + 19, 5, cz + 4, hull);
		c.fill(cx + 13, 6, cz - 3, cx + 18, 6, cz + 3, deck);
		c.fill(cx + 21, 5, cz, cx + 29, 5, cz, mast);
		c.chest(cx - 14, 2, cz, Direction.EAST, OathholdSites.LOOT_MARKET, cx * 5L + cz);

		// 3 Masts (Mizzen, Main at cx-2 preserving DARK_OAK_LOG probe at (758, by+18, -58), Foremast) with Emerald Cross Sails
		int[][] masts = {{cx - 14, 22, 4}, {cx - 2, 30, 7}, {cx + 10, 25, 6}};
		for (int[] m : masts) {
			int mx = m[0], topH = m[1], halfW = m[2];
			c.fill(mx, 2, cz, mx, topH, cz, mast);
			// Lower course sail + Upper topsail emblazoned with Emerald Cross
			int[][] tiers = (mx == cx - 14)
				? new int[][]{{11, 19, 4}}
				: new int[][]{{8, 16, halfW}, {18, topH - 3, Math.max(4, halfW - 1)}};
			for (int[] t : tiers) {
				int sy0 = t[0], sy1 = t[1], hw = t[2];
				int midY = (sy0 + sy1) / 2;
				for (int sy = sy0; sy <= sy1; sy++) {
					int bulge = (sy > sy0 + 1 && sy < sy1 - 1) ? 2 : 1;
					for (int sz = cz - hw; sz <= cz + hw; sz++) {
						boolean inCross = (Math.abs(sz - cz) <= 1 && Math.abs(sy - midY) <= 3)
							|| (sy == midY && Math.abs(sz - cz) <= Math.max(2, hw - 2));
						c.set(mx + bulge, sy, sz, inCross ? sailGreen : sailWhite);
					}
				}
			}
			c.flagPennant(mx, topH, cz);
		}
		c.set(cx - 19, 9, cz - 3, OathholdCanvas.LANTERN);
		c.set(cx - 19, 9, cz + 3, OathholdCanvas.LANTERN);
		c.set(cx + 16, 7, cz, OathholdCanvas.LANTERN);
	}

	private static void buildKingsExchangeSquare(OathholdCanvas c) {
		KingsExchange.place(c);
	}

	private static void buildSovereignAbbey(OathholdCanvas c) {
		SovereignAbbey.place(c);
	}
}
