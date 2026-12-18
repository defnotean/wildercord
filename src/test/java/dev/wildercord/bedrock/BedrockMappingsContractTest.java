package dev.wildercord.bedrock;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Pure-Java contract tests for {@link BedrockMappings} helpers without Minecraft bootstrap. */
class BedrockMappingsContractTest {
	@Test
	void pendingMenuRowsClampAndClearSafely() {
		UUID id = UUID.randomUUID();
		assertEquals(1, BedrockMappings.consumePendingMenuRows(id, 0));
		assertEquals(6, BedrockMappings.consumePendingMenuRows(id, 99));
		BedrockMappings.setPendingMenuRows(id, 12);
		assertEquals(6, BedrockMappings.consumePendingMenuRows(id, 3));
		assertEquals(3, BedrockMappings.consumePendingMenuRows(id, 3));

		BedrockMappings.setPendingMenuRows(id, 2);
		BedrockMappings.clearPendingMenuRows(id);
		assertEquals(4, BedrockMappings.consumePendingMenuRows(id, 4));

		BedrockMappings.setPendingMenuRows(id, 5);
		BedrockMappings.clearAllPendingMenuRows();
		assertEquals(3, BedrockMappings.consumePendingMenuRows(id, 3));
	}

	@Test
	void mappingsResourceLoadsNonEmptySections() {
		BedrockMappings map = BedrockMappings.ensureLoaded();
		assertTrue(map.itemCount() > 0);
		assertTrue(map.runeCount() > 0);
		assertTrue(map.blockCount() > 0);
		assertTrue(map.entityCount() > 0);
		assertTrue(map.particleCount() > 0);
	}
}
