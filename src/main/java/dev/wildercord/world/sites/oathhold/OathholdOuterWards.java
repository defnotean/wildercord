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
		ReturningGardens.place(c);
		Garrison.place(c);
		OsierQuay.place(c);
		buildUrbanGrid(c);
		FourWays.place(c);
		FirstLight.place(c);
		SixHours.place(c);
		RainGate.place(c);
        MasqueStreet.place(c);
        PostRoad.place(c);
        WashLane.place(c);
        GateStreet.place(c);
        SilkFair.place(c);
        FogLoom.place(c);
        BreadHoist.place(c);
        Turnkey.place(c);
        FeatherFair.place(c);
        EightLadles.place(c);
        TradeWalk.place(c);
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
