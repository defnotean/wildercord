package dev.wildercord;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Pure-Java contract tests validating advancements, worldgen structures/sets, and Bedrock mappings JSON. */
class DatapackAndAdvancementContractTest {
	private static final Path DATA = Path.of("src/main/resources/data/wildercord");
	private static final Path MAPPINGS = Path.of("src/main/resources/wildercord-bedrock-mappings.json");

	@Test
	void allAdvancementJsonFilesParse() throws IOException {
		Path advDir = DATA.resolve("advancement");
		assertTrue(Files.isDirectory(advDir), "Missing advancement directory");
		List<Path> files;
		try (Stream<Path> s = Files.walk(advDir)) {
			files = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
		}
		assertEquals(860, files.size(), "Advancement count changed; update docs and contract test together");
		for (Path file : files) {
			String text = Files.readString(file, StandardCharsets.UTF_8);
			JsonObject obj = JsonParser.parseString(text).getAsJsonObject();
			assertTrue(obj.has("criteria"), "Advancement missing criteria: " + file);
		}
	}

	@Test
	void allWorldgenStructuresAndStructureSetsMatchAndParse() throws IOException {
		Path structDir = DATA.resolve("worldgen/structure");
		Path setDir = DATA.resolve("worldgen/structure_set");
		assertTrue(Files.isDirectory(structDir), "Missing structure directory");
		assertTrue(Files.isDirectory(setDir), "Missing structure_set directory");
		List<Path> structs;
		List<Path> sets;
		try (Stream<Path> s = Files.list(structDir)) {
			structs = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
		}
		try (Stream<Path> s = Files.list(setDir)) {
			sets = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
		}
		assertEquals(93, structs.size(), "Structure count changed; update docs and contract test together");
		assertEquals(93, sets.size(), "Structure set count changed; update docs and contract test together");
		for (Path file : structs) {
			JsonObject obj = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
			assertTrue(obj.has("type"), "Structure missing type: " + file);
		}
		for (Path file : sets) {
			JsonObject obj = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
			assertTrue(obj.has("structures") && obj.has("placement"), "Structure set missing structures/placement: " + file);
		}
	}

	@Test
	void bedrockMappingsJsonContainsRequiredSections() throws IOException {
		assertTrue(Files.isRegularFile(MAPPINGS), "Missing wildercord-bedrock-mappings.json");
		JsonObject root = JsonParser.parseString(Files.readString(MAPPINGS, StandardCharsets.UTF_8)).getAsJsonObject();
		for (String key : List.of("items", "runes", "blocks", "entities", "particles")) {
			assertTrue(root.has(key) && root.get(key).isJsonObject(), "Bedrock mappings missing object section: " + key);
			assertTrue(root.getAsJsonObject(key).size() > 0, "Bedrock mappings section is empty: " + key);
		}
	}
}
