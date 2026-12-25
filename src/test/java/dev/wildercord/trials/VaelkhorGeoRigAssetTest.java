package dev.wildercord.trials;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Verifies the generated Vaelkhor Bedrock rig, animations, textures, and worldgen files stay intact. */
class VaelkhorGeoRigAssetTest {
	private static Path res(String rel) {
		Path p = Path.of("src/main/resources", rel);
		return Files.exists(p) ? p : Path.of("../src/main/resources", rel);
	}

	@Test
	void crownBellGauntletsAndHalberdAreIndependent() throws IOException {
		JsonObject geo = JsonParser.parseString(Files.readString(res("assets/wildercord/models/entity/trials/vaelkhor.geo.json"))).getAsJsonObject();
		var bones = geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
		assertEquals(50, bones.size(), "Cathedral with a separate striking edge");
		var names = new java.util.HashSet<String>();
		for (var bone : bones) names.add(bone.getAsJsonObject().get("name").getAsString());
		assertTrue(names.containsAll(java.util.List.of("edge","cathedral","great_bell","clapper","palm_left","palm_right","halberd","standard")));
		int cubes = 0;
		for (var el : bones) {
			var b = el.getAsJsonObject();
			if (b.get("name").getAsString().equals("edge")) {
				assertEquals("halberd", b.get("parent").getAsString());
				assertEquals(24, b.getAsJsonArray("cubes").size(), "Keep the haft out of the contact mesh");
			}
			if (b.has("cubes")) cubes += b.getAsJsonArray("cubes").size();
		}
		assertEquals(302, cubes, "Cathedral crown, hanging bell, cloak, gauntlets and weapon");

		JsonObject anims = JsonParser.parseString(Files.readString(res("assets/wildercord/animations/entity/trials/vaelkhor.animation.json")))
			.getAsJsonObject().getAsJsonObject("animations");
		for (String clip : List.of(
			"animation.vaelkhor.idle",
			"animation.vaelkhor.stride",
			"animation.vaelkhor.halberd_cleave",
			"animation.vaelkhor.bell_toll_conduit",
			"animation.vaelkhor.leyline_cataclysm"
		)) {
			assertTrue(anims.has(clip), "Missing animation clip: " + clip);
		}
		assertTrue(Files.exists(res("assets/wildercord/textures/entity/trials/vaelkhor.png")));
		assertTrue(Files.exists(res("assets/wildercord/textures/entity/trials/vaelkhor_glow.png")));
		assertTrue(Files.exists(res("data/wildercord/worldgen/structure/trial_leyline_sanctum.json")));
	}
}
