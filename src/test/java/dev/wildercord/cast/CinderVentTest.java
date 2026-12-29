package dev.wildercord.cast;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static dev.wildercord.cast.CinderWardenRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** Follow the real pivots in the exported kiln, head and grille. */
class CinderVentTest {
	private final Map<String, Vector3f> pivots = new HashMap<>();
	private final JsonObject tracks;

	CinderVentTest() throws IOException {
		var geometry = resource("models/entity/overhaul/cinder_warden.geo.json")
			.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		for (var entry : geometry.getAsJsonArray("bones")) {
			var bone = entry.getAsJsonObject();
			pivots.put(bone.get("name").getAsString(), vec(bone.get("pivot")));
		}
		tracks = resource("animations/entity/overhaul/cinder_warden.animation.json")
			.getAsJsonObject("animations").getAsJsonObject("animation.cinder_warden.bellows").getAsJsonObject("bones");
	}

	private static JsonObject resource(String path) throws IOException {
		try (var in = CinderVentTest.class.getResourceAsStream("/assets/wildercord/" + path)) {
			assertNotNull(in, path);
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}

	private static Vector3f vec(JsonElement p) {
		var a = p.getAsJsonArray();
		return new Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat());
	}

	private static Vector3f sample(JsonObject keys, float t) {
		if (keys == null) return new Vector3f();
		float begin = 0;
		Vector3f before = null;
		for (var e : keys.entrySet()) {
			float end = Float.parseFloat(e.getKey());
			var after = vec(e.getValue());
			if (t <= end) {
				if (before == null) return after;
				return before.lerp(after, (t - begin) / (end - begin));
			}
			before = after;
			begin = end;
		}
		assertNotNull(before);
		return before;
	}

	private Matrix4f pose(float t) {
		var result = new Matrix4f();
		for (String name : new String[]{"haunches", "kiln", "brow", "grille"}) {
			var bone = tracks.getAsJsonObject(name);
			if (bone == null) continue;
			var pivot = pivots.get(name);
			var r = sample(bone.getAsJsonObject("rotation"), t);
			// Pure pitch means the shortest rotation arc has constant angular speed.
			assertEquals(0, r.y, .00001F);
			assertEquals(0, r.z, .00001F);
			result.translate(pivot).translate(sample(bone.getAsJsonObject("position"), t));
			result.rotateX((float) Math.toRadians(r.x)).translate(-pivot.x, -pivot.y, -pivot.z);
		}
		return result;
	}

	@Test void intakeAndRecoilFollowTheGrille() {
		for (int i = 0; i <= (BELLOWS_TELL + BREATH_TICKS + BELLOWS_RECOVER) * 4; i++) {
			float ticks = i * .25F;
			float t = ticks < BELLOWS_TELL ? ticks / BELLOWS_TELL : 1 + (ticks - BELLOWS_TELL) / 20;
			var origin = new Vector3f(pivots.get("grille")).add(0, -1, -11.37F);
			pose(t).transformPosition(origin).mul(.9F / 16);
			var outlet = bellowsOutlet(ticks);
			double error = Math.hypot(origin.y - outlet.height(), origin.z + outlet.forward());
			assertTrue(error < .013, "Drift at " + ticks + " ticks was " + error);
			assertEquals(0, origin.x, .0001F);
		}
	}

	@Test void allThreePulsesLeaveTheOpenMouth() {
		int pulses = 0;
		for (int i = 0; i < BREATH_TICKS; i++) {
			var outlet = bellowsOutlet(BELLOWS_TELL + i + 1);
			assertEquals(1.60660, outlet.height(), .0001);
			assertEquals(1.20576, outlet.forward(), .0001);
			var jet = pose(1 + (i + 1) / 20F).transformDirection(new Vector3f(0, 0, -1));
			assertEquals(-.12, jet.y / -jet.z, .0001);
			if (i % BREATH_EVERY == 0) pulses++;
		}
		assertEquals(3, pulses);
	}
}
