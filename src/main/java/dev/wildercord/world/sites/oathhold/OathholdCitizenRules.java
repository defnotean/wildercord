package dev.wildercord.world.sites.oathhold;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Pure naming, role metadata, and contextual dialogue rules for the named {@link OathholdCitizen}
 * inhabitants of Oathhold.
 */
public final class OathholdCitizenRules {
	private OathholdCitizenRules() {}

	public enum Archetype {
		GUILD_RECEPTIONIST("guild_receptionist", "Guild Receptionist", false, true),
		GUILD_MASTER("guild_master", "Guild Master", false, true),
		BLACKSMITH("blacksmith", "Master Blacksmith", true, false),
		ALCHEMIST_HERBALIST("alchemist", "Apothecary Herbalist", true, false),
		BAKER_COOK("baker", "Master Baker", true, false),
		CLOTHIER_TAILOR("clothier", "Royal Clothier", true, false),
		FISHMONGER_SAILOR("fishmonger", "Harbor Fishmonger", true, false),
		SCHOLAR_SCRIBE("scholar", "Arcanum Scholar", true, false),
		JEWELER_BANKER("banker", "Exchange Bullionist", true, false),
		ARENA_PROMOTER("arena_promoter", "Colosseum Promoter", false, true),
		CARPENTER_MASON("artisan", "Master Builder", true, false),
		PRIEST_CLERIC("cleric", "Sanctuary Prelate", true, true),
		CITY_WATCHMAN("watchman", "Oathhold Watchman", false, false),
		STREET_SWEEPER("sweeper", "Street Sweeper", false, false),
		TOWNSFOLK("townsfolk", "Citizen", false, false),
		NOBLE_PATRON("noble", "Court Patrician", false, false);

		public final String id;
		public final String title;
		public final boolean merchant;
		public final boolean essential;

		Archetype(String id, String title, boolean merchant, boolean essential) {
			this.id = id;
			this.title = title;
			this.merchant = merchant;
			this.essential = essential;
		}

		public static Archetype ofId(String id) {
			for (Archetype a : values()) {
				if (a.id.equals(id)) return a;
			}
			return TOWNSFOLK;
		}

		public static Archetype byIndex(int idx) {
			Archetype[] all = values();
			return all[Math.floorMod(idx, all.length)];
		}
	}

	public record Identity(String fullName, String givenName, String title, Archetype archetype, int skinTone) {}

	private static final List<String> GIVEN_NAMES = List.of(
		"Aldric", "Bram", "Cedric", "Dorian", "Edric", "Faelan", "Garrick", "Halvor",
		"Ivor", "Jasper", "Kaelen", "Leoric", "Magnus", "Nolan", "Orin", "Percival",
		"Quentin", "Rowan", "Soren", "Theron", "Ulric", "Vance", "Warren", "Xander",
		"Yorick", "Zane", "Aeliana", "Brynna", "Clara", "Delia", "Elena", "Freya",
		"Giselle", "Helena", "Isolde", "Jocelyn", "Kira", "Lyra", "Mira", "Nadia",
		"Ophelia", "Petra", "Quinn", "Rosalind", "Sylvie", "Talia", "Una", "Valeria",
		"Wren", "Yvette", "Zora", "Alaric", "Cassian", "Corin", "Darius", "Evander",
		"Florian", "Gideon", "Hadrian", "Julian", "Lucian", "Matthias", "Ronan", "Tobias"
	);

	/** The middle group on the original name roll, Aeliana through Zora. */
    static boolean feminine(String name) {
		int split = name.indexOf(' ');
		String first = split > 0 ? name.substring(0, split) : name;
		if(name.equals("Sen Bellis") || name.equals("Blue Jo") || name.equals("Nessa Plover") || name.equals("Pip Venn") || name.equals("Lou Marden"))return true;
        if(switch(name){
            case "Kisa Blue","Simra Pear","Lani Gable","Isla Gale","Hua Pei","Esme Tal",
                "Ines Kite","Nedda Crow","Yara Dunn","Ada Oast","Zuri Cope","Melia Horn",
                "Suki Birch","Dava Ris","Greta Noll","Mira Salt","Nori Cairn","Cloe Dene",
                "Rita Vale","Tavi Pink","Cerys Nail","Pia Needle","Anwen Lark","Ama Atlas",
                "Bina Sorrel","Kim Nell","Nisa Gale","Nasrin Noon","Pola Crumb","Eda Moss",
                "Peri Ford","Mona Peel","Helga Cord","Elsa Cord","Lise Ward","Fara Bess",
                "Tess Gilt","Alba Moon","Ami Rose","Dara Finch","Rima Rye","Etta Gull",
                "Rue Cress","Ronya Burl","Hana Pool","Jun Merino","Nao Ember","Thea Loam",
                "Flora Wick","Jo Vane","Wren Flue","Irma Dill","Inez Bud","Cora Glass",
                "Hester Pin","Tari Finch","Dorit Bell","Karin Knot","Asha Deep","Lula Hem",
                "Nima Pike","Dora Shuttle","Sabine Frock","Rae Plum","Carla Root","Mabel Wing",
                "Iris Thimble" -> true;
            case "Nell Joy","Elspeth Wicks","Liza Rill","May Blythe","Alice Brooks","Joy Tern",
                "Rose Dew","Edith Kettle","Ivy Rain","Nora Press","Hilda Cask","Bea Morton",
                "Lina Canton","Vera Starr","Iris Clark","Enid Clay","Frida Rowe" -> true;
            default -> false;
        })return true;
		int seat = GIVEN_NAMES.indexOf(first);
        if(seat>=0)return seat>=26 && seat<=50;
        // Casting for named players outside the original register.
        // Keep the register unchanged so existing generated names, the
        // middle-name check and older saved styles keep their meaning.
        return switch(first){
            case "Willa","Veda","Laurie","Mimi","Dawn","Bryn","Alba","Marie","Flor",
            "Suri","Cora","Bea","Honour","Ivy","Viola","Fleur","Jori","Senna",
            "Edda","Ada","Bess","Tilly","Enna","Sile","Hana","Tamsin","Della",
            "Adela","Nesta","Saskia","Cara","Lowri","Eve","Ida","Pearl","Iona",
            "Hilary","Edie","Hettie","Pippa","Christabel","Nessa","Myra","Nell","Wilhelmina",
            "Imogen","Fern","Mae","Jinny","Barra","Syl","Skye","Durra","Gwen",
            "Mari","Sera","Carly","Noa","Anya","Meg","Eris","Lea","Elke",
            "June","Lacey","Rain","Bryony","Tempest","Wind","Ena","Sabine","Leah",
            "Willow","Plum","Marnie","Ava","Autumn","Brie","Xiu","An","Uma",
            "Avis","Lin","Harlow","Starling","Hattie","Maeva","Fenella","Lotus","Sonia",
            "Lena","Elia","Sylvia","Suzie","Pen","Kaye","Lisa","Cleo","Nova",
            "Jia","Fei","Hazel","Freda","Jess","Briar","Yara","Hope","Bette",
            "Raine","Rose","Iris","Shay","Emma","Astrid","Joan","Kim","Fay",
            "Del","Oona","Rue","Paige","Moira","Mia","Tash","Raven" -> true;
            default -> false;
        };
	}

	private static final List<String> SURNAMES = List.of(
		"Ashvale", "Blackwood", "Brightstone", "Copperfield", "Dawnforge", "Eldermere", "Fairwind", "Goldweaver",
		"Greymantle", "Hartford", "Ironbrow", "Keepwatch", "Larkspur", "Meadowbrook", "Nightingale", "Oakenshield",
		"Pendleton", "Quarryman", "Redcloak", "Silverton", "Stormharbor", "Thornwall", "Underhill", "Valemont",
		"Waverider", "Whitlock", "Ambercrest", "Barleycorn", "Briggs", "Caelum", "Dewdrop", "Emberfall",
		"Fletcher", "Galewatch", "Hearthstone", "Inkbinder", "Javelin", "Kestrel", "Lancaster", "Mariner",
		"Northgate", "Oakhaven", "Pebblebrook", "Quickstep", "Rosenwald", "Stonehelm", "Tidewater", "Windsong"
	);

	/** Deterministically derives a persistent unique identity for the citizen placed at {@code (lx, ly, lz)}. */
	public static Identity identityFor(int lx, int ly, int lz, Archetype archetype) {
		Identity named = Census.ROLL.get(new Place(lx, ly, lz, archetype));
		return named == null ? original(lx, ly, lz, archetype) : named;
	}

	private record Place(int x, int y, int z, Archetype office) {}

	/** Retain the original pair for the first match. A second given name
	 * distinguishes relatives, including relatives in different professions.
	 * Existing saves still deserialize their own names. */
	private static class Census {
		static final Map<Place, Identity> ROLL = roster();

		private static Map<Place, Identity> roster() {
			var names = new HashSet<String>();
			var map = new HashMap<Place, Identity>();
			for (var at : OathholdPopulation.sampleAllPlannedCitizens()) {
				var who = original(at.lx(), at.ly(), at.lz(), at.archetype());
				if (!names.add(who.givenName())) {
					String[] parts = who.givenName().split(" ", 2);
					boolean woman = feminine(parts[0]);
					int seed = mix(at.lx() * 3727 + at.lz() * 7717 + at.ly());
					for (int i = 0; i < GIVEN_NAMES.size(); i++) {
						String middle = GIVEN_NAMES.get(Math.floorMod(seed + i, GIVEN_NAMES.size()));
						if (middle.equals(parts[0]) || feminine(middle) != woman) continue;
						String personal = parts[0] + " " + middle + " " + parts[1];
						if (!names.add(personal)) continue;
						who = new Identity(personal + " — " + who.title(), personal, who.title(), who.archetype(), who.skinTone());
						break;
					}
				}
				map.put(new Place(at.lx(), at.ly(), at.lz(), at.archetype()), who);
			}
			return Map.copyOf(map);
		}
	}

	private static Identity original(int lx, int ly, int lz, Archetype archetype) {
		int h1 = mix(lx * 73856093 ^ ly * 19349663 ^ lz * 83492791 ^ (archetype.ordinal() * 265443576));
		int h2 = mix(lz * 73856093 ^ lx * 19349663 ^ (ly + 17) * 83492791 ^ (archetype.ordinal() * 1103515245));
		String given = GIVEN_NAMES.get(Math.floorMod(h1, GIVEN_NAMES.size()));
		String surname = SURNAMES.get(Math.floorMod(h2, SURNAMES.size()));
		String combined = given + " " + surname;
		// The 64 first names consume the low six bits. Skin tone
		// must be independent of both the given name and its group.
		int skinTone = (h1 >>> 12) & 3;
        var willow=WillowFolk.at(lx,ly,lz,archetype);
        if(willow!=null)return new Identity(willow.name()+" — "+willow.part().title,willow.name(),willow.part().title,archetype,skinTone);
        var window=SillFolk.at(lx,ly,lz,archetype);
        if(window!=null){
            String name=window.name(),job=window.job().title;
            return new Identity(name+" — "+job,name,job,archetype,skinTone);
        }
        var workerAtBench=BenchHand.at(lx,ly,lz,archetype);
        if(workerAtBench!=null){
            String name=workerAtBench.name(),job=workerAtBench.job().title;
            return new Identity(name+" — "+job,name,job,archetype,skinTone);
        }
        var cook=Teahouse.at(lx,ly,lz,archetype);
        if(cook!=null)return new Identity(cook.name()+" — "+cook.part().title,cook.name(),cook.part().title,archetype,skinTone);
        var plume=FeatherFolk.at(lx,ly,lz,archetype);
        if(plume!=null)return new Identity(plume.name()+" — "+plume.part().title,plume.name(),plume.part().title,archetype,skinTone);
        var guest=Visitors.at(lx,ly,lz,archetype);
        if(guest!=null)return new Identity(guest.name()+" — "+guest.job().title,guest.name(),guest.job().title,archetype,skinTone);
        var crew=RescueCrew.at(lx,ly,lz,archetype);
        if(crew!=null)return new Identity(crew.name()+" — "+crew.job().title,crew.name(),crew.job().title,archetype,skinTone);
        var glove=CurioHands.at(lx,ly,lz,archetype);
        if(glove!=null)return new Identity(glove.name()+" — "+glove.job().title,glove.name(),glove.job().title,archetype,skinTone);
        var field=FieldHand.at(lx,ly,lz,archetype);
        if(field!=null)return new Identity(field.name()+" — "+field.job().title,field.name(),field.job().title,archetype,skinTone);
        var tilt=TiltFolk.at(lx,ly,lz,archetype);
        if(tilt!=null)return new Identity(tilt.name()+" — "+tilt.office().title,tilt.name(),tilt.office().title,archetype,skinTone);
        var pond=Fishmonger.at(lx,ly,lz,archetype);
        if(pond!=null)return new Identity(pond.name()+" — "+pond.job().title,pond.name(),pond.job().title,archetype,skinTone);
        var glass=ShoreFolk.at(lx,ly,lz,archetype);
        if(glass!=null)return new Identity(glass.name()+" — "+glass.office().title,glass.name(),glass.office().title,archetype,skinTone);
        var rig=FogHand.at(lx,ly,lz,archetype);
        if(rig!=null)return new Identity(rig.name()+" — "+rig.job().title,rig.name(),rig.job().title,archetype,skinTone);
        var yard=YardHand.at(lx,ly,lz,archetype);
        if(yard!=null)return new Identity(combined+" — "+yard.title(),combined,yard.title(),archetype,skinTone);
        var penny=PennyPlayer.at(lx,ly,lz,archetype);
        if(penny!=null)return new Identity(penny.name()+" — "+penny.role().office,penny.name(),
            penny.role().office,archetype,skinTone);
        var paper=LanternFamily.at(lx,ly,lz,archetype);
        if(paper!=null)return new Identity(paper.name()+" — "+paper.role().office,paper.name(),
            paper.role().office,archetype,skinTone);
        var troupe=SunTroupe.at(lx,ly,lz,archetype);
        if(troupe!=null)return new Identity(troupe.name()+" — "+troupe.role().office,troupe.name(),
            troupe.role().office,archetype,skinTone);
        var rider=Outrider.at(lx,ly,lz,archetype);
        if(rider!=null)return new Identity(rider.name()+" — "+rider.kit().office,rider.name(),
            rider.kit().office,archetype,skinTone);
        var founder=BellFoundry.at(lx,ly,lz,archetype);
        if(founder!=null)return new Identity(founder.name()+" — "+founder.job().office,founder.name(),
            founder.job().office,archetype,skinTone);
        var keeper=GateHours.at(lx,ly,lz,archetype);
        if(keeper!=null)return new Identity(keeper.name()+" — "+keeper.job().office,keeper.name(),
            keeper.job().office,archetype,skinTone);
		var named = DawnWitness.at(lx, ly, lz, archetype);
        if(named!=null)return new Identity(named.name+" — "+named.title,named.name,named.title,archetype,skinTone);
		return new Identity(combined + " — " + archetype.title, combined, archetype.title, archetype, skinTone);
	}

	public static String dialogue(Archetype archetype, OathholdQuestRules.Rank rank, boolean wanted, int lineIndex) {
		if (wanted) {
			return switch (archetype) {
				case CITY_WATCHMAN -> "Halt, lawbreaker! Sheathe your steel and settle your bounty in Emeralds, or the High Knights will detain you!";
				case PRIEST_CLERIC -> "Peace, wanderer. Sneak-speak to me with Emeralds in hand to pay restitution and clear your name with the Order.";
				default -> "Stay back! The Watch has posted a bounty notice on you across the square!";
			};
		}
		boolean highRank = rank.ordinal() >= OathholdQuestRules.Rank.B.ordinal();
		return switch (archetype) {
			case GUILD_RECEPTIONIST -> highRank
				? "Welcome back, Rank-" + rank.name() + " veteran! We have urgent A and S-tier commissions waiting behind the desk."
				: "Welcome to the Oathhold Adventurers' Guild! Check the Request Board for cleaning shifts, herb foraging, or Arena bouts.";
			case GUILD_MASTER -> "Rise from Copper Rank F through Orichalcum Rank S — every honest job strengthens the capital!";
			case ARENA_PROMOTER -> "Step onto the Colosseum sands in the West Ward! Accept an Arena Bout from the board, then speak to me to summon your foe.";
			case BLACKSMITH -> highRank
				? "An honor to hammer steel for a Rank-" + rank.name() + " hero! My finest ingots are discounted for Guild veterans."
				: "Need horseshoes hammered or steel traded? We keep the Great Forge blazing day and night.";
			case ALCHEMIST_HERBALIST -> "Dandelions, poppies, pink petals, and glow berries keep our infirmaries stocked — check the Guild for foraging jobs.";
			case BAKER_COOK -> "Fresh honey bread, hearty stew, and warm tarts straight from the ovens!";
			case CLOTHIER_TAILOR -> "Emerald surcoats and crisp linen tunics sewn right here off King's Way.";
			case FISHMONGER_SAILOR -> "Six galleons in East Harbor today! Fresh salmon and cod straight off the finger piers.";
			case SCHOLAR_SCRIBE -> "The Arcanum Dome holds star-charts older than the Outer Wall itself.";
			case JEWELER_BANKER -> "Every emerald and gold ingot in King's Exchange is weighed true against Royal Standards.";
			case CARPENTER_MASON -> "Oathhold stands two thousand blocks across, stone upon stone cleanly laid.";
			case PRIEST_CLERIC -> "May the Bell-Spire watch over your steps. Pay restitution here if you ever run afoul of city law.";
			case CITY_WATCHMAN -> highRank
				? "Hail, champion of Rank " + rank.name() + "! Keep the peace and the High Knights stand as your allies."
				: "The Oathbound High Knights patrol in peace — break no laws, strike no citizens, and their blades stay sheathed.";
			case STREET_SWEEPER -> "Sweep, scrub, rinse! Even the cleanest boulevard needs an apprentice broom when festival wagons roll through.";
			case NOBLE_PATRON -> (lineIndex & 1) == 0
				? "Nothing rivals a twilight stroll beside the Central Canal and Acropolis gardens!"
				: "Rumour in King's Square says the next S-Rank Colosseum bout will draw the whole Citadel.";
			case TOWNSFOLK -> switch (Math.floorMod(lineIndex, 3)) {
				case 0 -> "My cousin started at Copper Rank F sweeping cobwebs on the Canal Quay — now he duels in the Colosseum!";
				case 1 -> "Try sneaking up to talk shop or ask the Guild Receptionists for fresh daily requests.";
				default -> "Good day, traveller! Watch the wagons along the Imperial Causeway.";
			};
		};
	}

	private static int mix(int x) {
		x ^= x >>> 16;
		x *= 0x7feb352d;
		x ^= x >>> 15;
		x *= 0x846ca68b;
		x ^= x >>> 16;
		return x;
	}
}
