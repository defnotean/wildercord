package dev.wildercord.world.sites.oathhold;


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
		HighStreet.place(c);
	}

	private static void buildColosseum(OathholdCanvas c) {
		TournamentGround.place(c);
		RedStables.place(c);
		BluePavilions.place(c);
		ChampionsWay.place(c);
        RopeYards.place(c);
	}

	private static void buildImperialHarbor(OathholdCanvas c) {
		if (!c.intersects(479, -290, 954, 290)) return;

		EastQuay.place(c);
		SwanArcade.place(c);
		HarborPiers.place(c);
		ImperialFleet.place(c);
		HarborLights.place(c);
		Drydock.place(c);
		SailLoft.place(c);
		ShellBaths.place(c);
		HerringHall.place(c);
		NetHouses.place(c);
		CrossingPier.place(c);
		FishingFleet.place(c);
        SignalHouse.place(c);
        BoatChapel.place(c);
        WindStreet.place(c);
        TideLanding.place(c);
        RescueHouse.place(c);
        KingfisherGate.place(c);
	}

	private static void buildKingsExchangeSquare(OathholdCanvas c) {
		KingsExchange.place(c);
	}

	private static void buildSovereignAbbey(OathholdCanvas c) {
		SovereignAbbey.place(c);
        WinterGarden.place(c);
	}
}
