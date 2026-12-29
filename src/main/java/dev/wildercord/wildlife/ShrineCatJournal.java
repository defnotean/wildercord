package dev.wildercord.wildlife;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Durable per-owner identity registry for tamed {@link ShrineCat} companions ({@code Yuki}, {@code Odie},
 * {@code Freya}, {@code Kuro}), ensuring at most one canonical body exists per owner and variant.
 */
final class ShrineCatJournal extends SavedData {
	record Entry(UUID entityId, String dimension, BlockPos lastPos, boolean sitting, boolean loafing,
			boolean retired, boolean transferring, Optional<SuzuMemory> memory) {
		static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
			UUIDUtil.CODEC.fieldOf("entity").forGetter(Entry::entityId),
			Codec.STRING.fieldOf("dimension").forGetter(Entry::dimension),
			BlockPos.CODEC.fieldOf("last_pos").forGetter(Entry::lastPos),
			Codec.BOOL.optionalFieldOf("sitting", false).forGetter(Entry::sitting),
			Codec.BOOL.optionalFieldOf("loafing", false).forGetter(Entry::loafing),
			Codec.BOOL.optionalFieldOf("retired", false).forGetter(Entry::retired),
			Codec.BOOL.optionalFieldOf("transferring", false).forGetter(Entry::transferring),
			SuzuMemory.CODEC.optionalFieldOf("waiting").forGetter(Entry::memory)
		).apply(i, Entry::new));

		static Entry snapshot(ShrineCat cat) {
			return new Entry(
				cat.getUUID(),
				cat.level().dimension().identifier().toString(),
				cat.blockPosition().immutable(),
				cat.isOrderedToSit(),
				cat.isLoafing(),
				false,
				false,
				Optional.empty()
			);
		}

		Entry beginTransfer(ShrineCat cat) {
			return new Entry(
				entityId,
				cat.level().dimension().identifier().toString(),
				cat.blockPosition().immutable(),
				cat.isOrderedToSit(),
				cat.isLoafing(),
				false,
				true,
				Optional.empty()
			);
		}

		Entry retire(ShrineCat cat) {
			return new Entry(
				entityId,
				cat.level().dimension().identifier().toString(),
				cat.blockPosition().immutable(),
				cat.isOrderedToSit(),
				cat.isLoafing(),
				true,
				false,
				SuzuMemory.retire(cat)
			);
		}
	}

	private static final Codec<Map<String, Entry>> VARIANT_MAP_CODEC = Codec.unboundedMap(Codec.STRING, Entry.CODEC);
	private static final Codec<ShrineCatJournal> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.unboundedMap(UUIDUtil.STRING_CODEC, VARIANT_MAP_CODEC)
			.optionalFieldOf("companions", Map.of())
			.forGetter(ShrineCatJournal::encodeEntries)
	).apply(i, ShrineCatJournal::new));
	private static final SavedDataType<ShrineCatJournal> TYPE = new SavedDataType<>(
		Wildercord.id("shrine_cat_companions"),
		ShrineCatJournal::new,
		CODEC,
		null
	);

	private static final Map<UUID, EnumMap<ShrineCatRules.Variant, ShrineCat>> LIVE = new HashMap<>();

	private final Map<UUID, EnumMap<ShrineCatRules.Variant, Entry>> entries = new HashMap<>();

	ShrineCatJournal() {}

	private ShrineCatJournal(Map<UUID, Map<String, Entry>> raw) {
		for (var e : raw.entrySet()) {
			EnumMap<ShrineCatRules.Variant, Entry> byVar = new EnumMap<>(ShrineCatRules.Variant.class);
			for (var ve : e.getValue().entrySet()) {
				byVar.put(ShrineCatRules.Variant.byKey(ve.getKey()), ve.getValue());
			}
			if (!byVar.isEmpty()) {
				entries.put(e.getKey(), byVar);
			}
		}
	}

	private Map<UUID, Map<String, Entry>> encodeEntries() {
		Map<UUID, Map<String, Entry>> out = new HashMap<>(entries.size());
		for (var e : entries.entrySet()) {
			Map<String, Entry> byKey = new HashMap<>(e.getValue().size());
			for (var ve : e.getValue().entrySet()) {
				byKey.put(ve.getKey().key, ve.getValue());
			}
			out.put(e.getKey(), byKey);
		}
		return out;
	}

	static void init() {
		SuzuDay.init();
		ServerLifecycleEvents.SERVER_STARTING.register(server -> LIVE.clear());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LIVE.clear());
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof ShrineCat cat) {
				onEntityLoad(cat, level);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof ShrineCat cat) {
				onEntityUnload(cat, level);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ShrineCat cat && entity.level() instanceof ServerLevel level) {
				onAfterDeath(cat, level.getServer());
			}
		});
	}

	static ShrineCatJournal of(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	@Nullable Entry get(UUID owner, ShrineCatRules.Variant variant) {
		EnumMap<ShrineCatRules.Variant, Entry> byVar = entries.get(owner);
		return byVar == null ? null : byVar.get(variant);
	}

	void put(UUID owner, ShrineCatRules.Variant variant, Entry entry) {
		EnumMap<ShrineCatRules.Variant, Entry> byVar = entries.computeIfAbsent(owner, k -> new EnumMap<>(ShrineCatRules.Variant.class));
		if (!entry.equals(byVar.put(variant, entry))) {
			setDirty();
		}
	}

	static @Nullable UUID ownerUuid(ShrineCat cat) {
		EntityReference<LivingEntity> ref = cat.getOwnerReference();
		return ref == null ? null : ref.getUUID();
	}

	static boolean canTame(MinecraftServer server, UUID owner, ShrineCatRules.Variant variant) {
		pruneDeadLive(owner, variant);
		Entry entry = of(server).get(owner, variant);
		return ShrineCatIdentityRules.canTameVariant(entry == null ? null : entry.entityId(), entry != null && entry.retired());
	}

	static boolean matches(ShrineCat cat, UUID owner, ShrineCatRules.Variant variant) {
		return cat.isAlive() && !cat.isRemoved() && cat.isTame() && owner.equals(ownerUuid(cat))
			&& cat.getRole() == ShrineCatRules.ROLE_TAMED && cat.variant() == variant;
	}

	static boolean mayChange(ShrineCat cat, @Nullable UUID into) {
		if (into == null || into.equals(ownerUuid(cat)) || cat.getRole() != ShrineCatRules.ROLE_TAMED
			|| !(cat.level() instanceof ServerLevel level) || level.getEntity(cat.getUUID()) != cat) return true;
		Entry existing = of(level.getServer()).get(into, cat.variant());
		return existing == null || existing.retired() || existing.entityId().equals(cat.getUUID());
	}

	static void changed(ShrineCat cat, @Nullable UUID from) {
		UUID into = ownerUuid(cat);
		if (java.util.Objects.equals(from, into) || cat.getRole() != ShrineCatRules.ROLE_TAMED
			|| !(cat.level() instanceof ServerLevel level) || level.getEntity(cat.getUUID()) != cat) return;
		SuzuDay.clear(cat);
		if (from != null) release(level.getServer(), from, cat.variant(), cat);
		if (into != null) registerTamed(level.getServer(), into, cat);
	}

	// Handing over a living cat is not a death. Remove the old keeper's
	// call permission without leaving a retired body they can summon.
	static void release(MinecraftServer server, UUID owner, ShrineCatRules.Variant variant, ShrineCat cat) {
		removeLiveIfSame(owner, variant, cat);
		var journal = of(server);
		Entry entry = journal.get(owner, variant);
		if (entry == null || entry.retired() || !entry.entityId().equals(cat.getUUID())) return;
		var family = journal.entries.get(owner);
		family.remove(variant);
		if (family.isEmpty()) journal.entries.remove(owner);
		journal.setDirty();
	}

	static void registerTamed(MinecraftServer server, UUID owner, ShrineCat cat) {
		ShrineCatRules.Variant variant = cat.variant();
		if (!matches(cat, owner, variant)) return;
		var existing = of(server).get(owner, variant);
		if (existing != null && !existing.retired() && !existing.entityId().equals(cat.getUUID())) return;
		LIVE.computeIfAbsent(owner, k -> new EnumMap<>(ShrineCatRules.Variant.class)).put(variant, cat);
		of(server).put(owner, variant, Entry.snapshot(cat));
	}

	static @Nullable ShrineCat liveCat(UUID owner, ShrineCatRules.Variant variant) {
		pruneDeadLive(owner, variant);
		EnumMap<ShrineCatRules.Variant, ShrineCat> byVar = LIVE.get(owner);
		return byVar == null ? null : byVar.get(variant);
	}

	static void snapshotLive(MinecraftServer server, UUID owner, ShrineCat cat) {
		if (!matches(cat, owner, cat.variant())) return;
		ShrineCatJournal journal = of(server);
		Entry entry = journal.get(owner, cat.variant());
		if (entry == null || entry.entityId().equals(cat.getUUID())) {
			journal.put(owner, cat.variant(), Entry.snapshot(cat));
		}
	}

	private static void pruneDeadLive(UUID owner, ShrineCatRules.Variant variant) {
		EnumMap<ShrineCatRules.Variant, ShrineCat> byVar = LIVE.get(owner);
		if (byVar == null) return;
		ShrineCat live = byVar.get(variant);
		if (live == null) return;
		if (!live.isAlive() || live.isRemoved()) {
			byVar.remove(variant);
		} else if (!matches(live, owner, variant) && live.level() instanceof ServerLevel level) {
			release(level.getServer(), owner, variant, live);
		}
	}

	private static boolean removeLiveIfSame(UUID owner, ShrineCatRules.Variant variant, ShrineCat cat) {
		EnumMap<ShrineCatRules.Variant, ShrineCat> byVar = LIVE.get(owner);
		if (byVar == null) return false;
		if (byVar.get(variant) == cat) {
			byVar.remove(variant);
			return true;
		}
		return false;
	}

	private static void onEntityLoad(ShrineCat cat, ServerLevel level) {
		if (!cat.isTame() || !cat.isAlive() || cat.isRemoved()) return;
		UUID owner = ownerUuid(cat);
		if (owner == null) return;

		MinecraftServer server = level.getServer();
		ShrineCatJournal journal = of(server);
		ShrineCatRules.Variant variant = cat.variant();
		Entry entry = journal.get(owner, variant);

		ShrineCatIdentityRules.LoadResolution res = ShrineCatIdentityRules.resolveLoadedBody(
			cat.getUUID(),
			entry == null ? null : entry.entityId(),
			entry != null && entry.retired(),
			entry != null && entry.transferring()
		);
		if (res == ShrineCatIdentityRules.LoadResolution.DISCARD_DUPLICATE) {
			cat.discard();
			return;
		}

		EnumMap<ShrineCatRules.Variant, ShrineCat> byVar = LIVE.computeIfAbsent(owner, k -> new EnumMap<>(ShrineCatRules.Variant.class));
		ShrineCat previous = byVar.get(variant);
		if (previous != null && previous != cat && !previous.isRemoved()) {
			if (res == ShrineCatIdentityRules.LoadResolution.ADOPT_TRANSFER) {
				previous.discard();
			} else {
				cat.discard();
				return;
			}
		}
		byVar.put(variant, cat);
		journal.put(owner, variant, Entry.snapshot(cat));
	}

	private static void onEntityUnload(ShrineCat cat, ServerLevel level) {
		if (!cat.isTame()) return;
		UUID owner = ownerUuid(cat);
		if (owner == null) return;

		ShrineCatRules.Variant variant = cat.variant();
		boolean wasLive = removeLiveIfSame(owner, variant, cat);
		ShrineCatJournal journal = of(level.getServer());
		Entry entry = journal.get(owner, variant);
		if (entry == null || !entry.entityId().equals(cat.getUUID())) {
			return;
		}
		Entity.RemovalReason reason = cat.getRemovalReason();
		if (reason == Entity.RemovalReason.CHANGED_DIMENSION) {
			journal.put(owner, variant, entry.beginTransfer(cat));
		} else if (wasLive && (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED)
				&& ShrineCatIdentityRules.mayRetire(cat.getUUID(), entry.entityId(), entry.retired())) {
			journal.put(owner, variant, entry.retire(cat));
		} else if (!entry.retired() && !entry.transferring()) {
			journal.put(owner, variant, Entry.snapshot(cat));
		}
	}

	private static void onAfterDeath(ShrineCat cat, MinecraftServer server) {
		if (!cat.isTame()) return;
		UUID owner = ownerUuid(cat);
		if (owner == null) return;

		ShrineCatRules.Variant variant = cat.variant();
		removeLiveIfSame(owner, variant, cat);
		ShrineCatJournal journal = of(server);
		Entry entry = journal.get(owner, variant);
		if (entry != null && ShrineCatIdentityRules.mayRetire(cat.getUUID(), entry.entityId(), entry.retired())) {
			journal.put(owner, variant, entry.retire(cat));
		}
	}
}
