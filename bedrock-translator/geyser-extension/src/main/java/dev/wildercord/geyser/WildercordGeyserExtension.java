package dev.wildercord.geyser;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.geysermc.event.subscribe.Subscribe;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.component.GeometryComponent;
import org.geysermc.geyser.api.block.custom.component.MaterialInstance;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomBlocksEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomItemsEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineResourcePacksEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserPostInitializeEvent;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.pack.PathPackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipFile;

/**
 * Registers Wildercord's translated custom items and solid block overrides in Geyser so Java +
 * Bedrock + Console players share the exact same items, runes, weapons, and sanctuaries.
 */
public final class WildercordGeyserExtension implements Extension {
	private static final String BUNDLED_MAPPINGS = "/wildercord-geyser-mappings.json";
	private static final String AUDIO_INDEX = "/wildercord-geyser-audio.json";
	private volatile JsonObject cachedMappings;

	@Subscribe
	public void onDefineCustomItems(GeyserDefineCustomItemsEvent event) {
		JsonObject mappings = loadMappings();
		if (mappings == null) {
			logger().error("Could not load Wildercord Geyser mappings!");
			return;
		}
		int itemCount = registerItemSection(event, mappings.getAsJsonObject("items"));
		int runeCount = registerItemSection(event, mappings.getAsJsonObject("runes"));
		logger().info("Registered " + itemCount + " Wildercord items and " + runeCount + " rune icons for Bedrock/Console clients.");
	}

	@Subscribe
	public void onDefineCustomBlocks(GeyserDefineCustomBlocksEvent event) {
		JsonObject mappings = loadMappings();
		if (mappings == null || !mappings.has("blocks")) {
			return;
		}
		int registered = 0;
		JsonObject blocks = mappings.getAsJsonObject("blocks");
		for (Map.Entry<String, JsonElement> entry : blocks.entrySet()) {
			try {
				JsonObject spec = entry.getValue().getAsJsonObject();
				String carrierState = str(spec, "javaCarrierState", "");
				String defaultTexture = str(spec, "defaultTexture", "");
				if (!carrierState.startsWith("minecraft:note_block[") || defaultTexture.isEmpty()) {
					continue;
				}
				String shortName = entry.getKey().contains(":") ? entry.getKey().substring(entry.getKey().indexOf(':') + 1) : entry.getKey();
				String safeName = "wildercord_" + shortName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
				String displayName = str(spec, "displayName", shortName);
				int light = spec.has("lightEmission") ? Math.clamp(spec.get("lightEmission").getAsInt(), 0, 15) : 0;

				CustomBlockComponents.Builder compBuilder = CustomBlockComponents.builder()
					.displayName(displayName)
					.geometry(GeometryComponent.builder().identifier("minecraft:geometry.full_block").build())
					.materialInstance("*", MaterialInstance.builder()
						.texture(defaultTexture)
						.renderMethod("opaque")
						.faceDimming(true)
						.ambientOcclusionExponent(1.0F)
						.build());
				if (light > 0) {
					compBuilder.lightEmission(light);
				}

				CustomBlockData blockData = CustomBlockData.builder()
					.name(safeName)
					.includedInCreativeInventory(false)
					.components(compBuilder.build())
					.build();

				event.register(blockData);
				event.registerOverride(carrierState, blockData.defaultBlockState());
				registered++;
			} catch (Exception ex) {
				logger().warning("Skipping custom block " + entry.getKey() + ": " + ex.getMessage());
			}
		}
		logger().info("Registered " + registered + " Wildercord custom blocks for Bedrock/Console clients.");
	}

	@Subscribe
	public void onDefineResourcePacks(GeyserDefineResourcePacksEvent event) {
		JsonObject mappings = loadMappings();
		String expectedUuid = mappings != null ? str(mappings, "rpUuid", "") : "";
		if (expectedUuid.isBlank()) {
			logger().warning("Cannot identify the Wildercord resource pack. Check the extension mappings.");
			return;
		}
		for (var pack : event.resourcePacks()) {
			if (expectedUuid.equalsIgnoreCase(String.valueOf(pack.uuid()))) {
				inspectAudio(pack);
				return;
			}
		}
		logger().warning("Missing Wildercord Bedrock resource pack (" + expectedUuid + "). "
			+ "Copy wildercord-bedrock-rp.mcpack into Geyser's packs/ directory for textures and sounds.");
	}

	private void inspectAudio(ResourcePack pack) {
		// An older pack can have the exact same UUID and version. Never fetch
		// a remote pack, unpack an encrypted archive or block joining on a warning.
		try (var stream = WildercordGeyserExtension.class.getResourceAsStream(AUDIO_INDEX)) {
			if (stream == null) {
				logger().warning("Found the Wildercord pack ID. Audio check skipped because the extension lacks its event index.");
				return;
			}
			if (!(pack.codec() instanceof PathPackCodec local)
				|| pack.contentKey() != null && !pack.contentKey().isBlank() || !Files.isRegularFile(local.path())) {
				logger().warning("Found the Wildercord pack ID. Audio checks require a local, unencrypted resource pack.");
				return;
			}
			try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				var audit = inspectPack(local.path(), JsonParser.parseReader(reader).getAsJsonObject());
				if (audit.complete()) {
					logger().info(audit.summary());
				} else {
					logger().warning(audit.summary() + " Update wildercord-bedrock-rp.mcpack from the same build as the extension."
						+ " For a silent pack use /wc cues plain.");
				}
			}
		} catch (Exception ex) {
			logger().warning("Found the Wildercord pack ID. Could not inspect its sound definitions. " + ex.getMessage());
		}
	}

	record AudioAudit(int events, int expected, int speech, int expectedSpeech, String firstMissing) {
		boolean complete() {
			return expected > 0 && events == expected && speech == expectedSpeech;
		}

		String summary() {
			return "Wildercord pack audio entries matched " + speech + "/" + expectedSpeech
				+ " recordings and " + events + "/" + expected + " sound events."
				+ (firstMissing.isEmpty() ? "" : " Check " + firstMissing + " first.");
		}
	}

	static AudioAudit inspectPack(Path path, JsonObject source) throws IOException {
		if (source == null || source.size() == 0) throw new IOException("Empty extension audio index");
		try (var archive = new ZipFile(path.toFile())) {
			var atlas = archive.getEntry("sounds/sound_definitions.json");
			var definitions = new JsonObject();
			if (atlas != null) {
				if (atlas.getSize() > 8L * 1024 * 1024) throw new IOException("Sound definitions too large");
				try (var reader = new InputStreamReader(archive.getInputStream(atlas), StandardCharsets.UTF_8)) {
					var metadata = JsonParser.parseReader(reader).getAsJsonObject();
					if (metadata.has("sound_definitions")) definitions = metadata.getAsJsonObject("sound_definitions");
				}
			}
			int events = 0, speech = 0, expectedSpeech = 0;
			String missing = "", missingSpeech = "";
			for (var entry : source.entrySet()) {
				String key = "wildercord." + entry.getKey();
				boolean voice = entry.getKey().startsWith("voice_");
				if (voice) expectedSpeech++;
				if (matches(archive, entry.getValue(), definitions.get(key), voice)) {
					events++;
					if (voice) speech++;
				} else {
					if (missing.isEmpty()) missing = key;
					if (voice && missingSpeech.isEmpty()) missingSpeech = key;
				}
			}
			return new AudioAudit(events, source.size(), speech, expectedSpeech, missingSpeech.isEmpty() ? missing : missingSpeech);
		}
	}

	private static String sample(JsonElement item) {
		if (item.isJsonObject()) return str(item.getAsJsonObject(), "name", "");
		return item.isJsonPrimitive() ? item.getAsString() : "";
	}

	private static boolean matches(ZipFile archive, JsonElement expected, JsonElement actual, boolean voice) {
		if (actual == null || !actual.isJsonObject() || !expected.isJsonObject()) return false;
		try {
			var source = expected.getAsJsonObject().getAsJsonArray("sounds");
			var packed = actual.getAsJsonObject().getAsJsonArray("sounds");
			if (source == null || packed == null || source.isEmpty() || source.size() != packed.size()) return false;
			for (int i = 0; i < source.size(); i++) {
				String name = sample(source.get(i));
				String rel = name.startsWith("wildercord:") ? name.substring("wildercord:".length()) : name;
				String clip = "sounds/wildercord/" + rel;
				if (!clip.equals(sample(packed.get(i)))) return false;
				var audio = archive.getEntry(clip + ".ogg");
				if (audio == null || audio.getSize() < 4) return false;
				if (voice) {
					try (var stream = archive.getInputStream(audio)) {
						if (!"OggS".equals(new String(stream.readNBytes(4), StandardCharsets.US_ASCII))) return false;
					}
				}
			}
			return true;
		} catch (IOException | RuntimeException badEntry) {
			// An invalid entry should not hide the counts for the rest of the pack.
			return false;
		}
	}

	@Subscribe
	public void onPostInit(GeyserPostInitializeEvent event) {
		logger().info("Wildercord Geyser translator initialized.");
	}

	private int registerItemSection(GeyserDefineCustomItemsEvent event, JsonObject obj) {
		if (obj == null) {
			return 0;
		}
		int registered = 0;
		for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
			try {
				JsonObject spec = entry.getValue().getAsJsonObject();
				String javaCarrier = str(spec, "javaCarrier", "minecraft:paper");
				String bedrockId = str(spec, "bedrockId", entry.getKey());
				String itemModel = str(spec, "itemModel", entry.getKey());
				String icon = str(spec, "icon", "wildercord.rune");
				String displayName = str(spec, "displayName", entry.getKey());
				boolean handheld = spec.has("handheld") && spec.get("handheld").getAsBoolean();
				boolean allowOffhand = !spec.has("allowOffhand") || spec.get("allowOffhand").getAsBoolean();
				CreativeCategory category = parseCategory(str(spec, "creativeCategory", "ITEMS"));

				CustomItemDefinition def = CustomItemDefinition.builder(Identifier.of(bedrockId), Identifier.of(itemModel))
					.displayName(displayName)
					.bedrockOptions(CustomItemBedrockOptions.builder()
						.icon(icon)
						.displayHandheld(handheld)
						.allowOffhand(allowOffhand)
						.creativeCategory(category))
					.build();

				event.register(Identifier.of(javaCarrier), def);
				registered++;
			} catch (Exception ex) {
				logger().warning("Skipping custom item " + entry.getKey() + ": " + ex.getMessage());
			}
		}
		return registered;
	}

	private static CreativeCategory parseCategory(String raw) {
		return switch (raw.toUpperCase(Locale.ROOT)) {
			case "EQUIPMENT" -> CreativeCategory.EQUIPMENT;
			case "NATURE" -> CreativeCategory.NATURE;
			case "CONSTRUCTION" -> CreativeCategory.CONSTRUCTION;
			default -> CreativeCategory.ITEMS;
		};
	}

	private JsonObject loadMappings() {
		JsonObject cached = cachedMappings;
		if (cached != null) {
			return cached;
		}
		synchronized (this) {
			if (cachedMappings != null) {
				return cachedMappings;
			}
			Path override = dataFolder().resolve("wildercord-geyser-mappings.json");
			if (Files.isRegularFile(override)) {
				try (var reader = Files.newBufferedReader(override, StandardCharsets.UTF_8)) {
					cachedMappings = JsonParser.parseReader(reader).getAsJsonObject();
					return cachedMappings;
				} catch (Exception ex) {
					logger().warning("Failed reading override mappings at " + override + ": " + ex.getMessage());
				}
			}
			try (InputStream in = WildercordGeyserExtension.class.getResourceAsStream(BUNDLED_MAPPINGS)) {
				if (in != null) {
					try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
						cachedMappings = JsonParser.parseReader(reader).getAsJsonObject();
						return cachedMappings;
					}
				}
			} catch (Exception ex) {
				logger().error("Failed reading bundled mappings: " + ex.getMessage());
			}
			return null;
		}
	}

	private static String str(JsonObject obj, String key, String fallback) {
		JsonElement el = obj.get(key);
		return el != null && !el.isJsonNull() ? el.getAsString() : fallback;
	}
}
