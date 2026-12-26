package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Four colossal Outer Metropolitan Landmarks at 600-950 blocks from the center:
 * Great Oathbound Tournament Colosseum & Tent Concourse (West), Bustling Imperial Harbor Quay,
 * Lighthouses & the six ships (East), Grand King's Square & Exchange (South), and High Sovereign Abbey (North).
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

		HarborPiers.place(c);
		ImperialFleet.place(c);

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

		HarborLights.place(c);
	}

	private static void buildKingsExchangeSquare(OathholdCanvas c) {
		KingsExchange.place(c);
	}

	private static void buildSovereignAbbey(OathholdCanvas c) {
		SovereignAbbey.place(c);
	}
}
