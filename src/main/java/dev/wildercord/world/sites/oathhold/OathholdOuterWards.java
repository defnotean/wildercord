package dev.wildercord.world.sites.oathhold;

/**
 * Populates the entire 1,920x1,920 Outer Metropolitan Wards with 1:1 boulevards, raised sidewalks,
 * ring-canal promenades & moored cargo barges, patrol-ring supply depots, and 4 color-distinct
 * regional urban quadrants matching the Master Map and street concept renders.
 */
public final class OathholdOuterWards {
	private OathholdOuterWards() {}

	public static void build(OathholdCanvas c) {
		Boulevards.place(c);
		Lockside.place(c);
		buildOuterPatrolRing(c);
		buildUrbanGrid(c);
	}

	private static void buildOuterPatrolRing(OathholdCanvas c) {
		if (!c.intersects(-942, -942, 942, 942)) return;
		for (int p = -912; p <= 912; p += 32) {
			if (Math.abs(p) <= 24) continue;
			for (int s : new int[]{-934, 934}) {
				OathholdStreetscape.ornateStreetLamp(c, p, 1, s, false);
				if (s < 0 || Math.abs(p) >= 210) OathholdStreetscape.ornateStreetLamp(c, s, 1, p, true);
				if (Math.floorMod(p, 96) == 0) {
					OathholdStreetscape.cargoCluster(c, p + 4, 1, s, p);
					if (!(s > 0 && Math.abs(p) <= 240)) {
						OathholdStreetscape.merchantWagon(c, s - (s > 0 ? 4 : -4), 1, p + 6, true, p + s);
					}
				}
			}
		}
	}

	private static void buildUrbanGrid(OathholdCanvas c) {
		int startGridX = Math.max(-912, Math.floorDiv(c.clipMinLx() - 52, 48) * 48);
		int endGridX = Math.min(864, Math.floorDiv(c.clipMaxLx() + 4, 48) * 48);
		int startGridZ = Math.max(-912, Math.floorDiv(c.clipMinLz() - 52, 48) * 48);
		int endGridZ = Math.min(864, Math.floorDiv(c.clipMaxLz() + 4, 48) * 48);

		for (int gx = startGridX; gx <= endGridX; gx += 48) {
			for (int gz = startGridZ; gz <= endGridZ; gz += 48) {
				int x0 = gx + 4, x1 = gx + 44, z0 = gz + 4, z1 = gz + 44;
				if (!c.intersects(x0 - 4, z0 - 4, x1 + 4, z1 + 4)) continue;
				if (overlapsMajorFeature(x0, z0, x1, z1)) continue;

				WardStreets.build(c, WardPlan.at(x0, z0));
			}
		}
	}

	public static boolean overlapsMajorFeature(int x0, int z0, int x1, int z1) {
		return OathholdOrigin.overlapsMajorFeature(x0, z0, x1, z1);
	}
}
