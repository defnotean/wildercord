package dev.wildercord.spell;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Pure-Java unit tests for the bounded single-pass {@link LessonIdScan} scanner. */
class LessonIdScanTest {
	@Test
	void ordinarySpellProducesEmptyCleanResult() {
		LessonIdScan.Result r = LessonIdScan.scan(List.of(Runes.BOLT.id(), Runes.FIRE.id()));
		assertFalse(r.malformed());
		assertFalse(r.relay());
		assertFalse(r.reweave());
		assertFalse(r.excise());
		assertNull(r.pack());
		assertFalse(r.any());
	}

	@Test
	void detectsEachRestrictedLessonDirectly() {
		assertTrue(LessonIdScan.scan(List.of(RelayRules.ID)).relay());
		assertTrue(LessonIdScan.scan(List.of(ReweaveRules.ID)).reweave());
		assertTrue(LessonIdScan.scan(List.of(ExciseRules.ID)).excise());
		assertEquals(LessonPackRules.Lesson.TOLLGATE, LessonIdScan.scan(List.of(Runes.TOLLGATE.id())).pack());
		assertEquals(LessonPackRules.Lesson.LIFELINE, LessonIdScan.scan(List.of(Runes.LIFELINE.id())).pack());
		assertEquals(LessonPackRules.Lesson.CONDUIT, LessonIdScan.scan(List.of(Runes.CONDUIT.id())).pack());
	}

	@Test
	void rejectsNullAndOversizedDecodeBudgets() {
		assertTrue(LessonIdScan.scan(null).malformed());
		assertTrue(LessonIdScan.scan(java.util.Arrays.asList("wildercord:bolt", null)).malformed());
		String bogusKnot = Knots.PREFIX + "A".repeat(Knots.MAX_ID_LENGTH + 16);
		assertTrue(LessonIdScan.scan(List.of(bogusKnot)).malformed());
	}

	@Test
	void unwrapsLessonInsideKnot() {
		String knotId = Knots.id(List.of(Runes.BOLT, Runes.EXCISE), "");
		LessonIdScan.Result r = LessonIdScan.scan(List.of(knotId));
		assertFalse(r.malformed());
		assertTrue(r.excise());
		assertTrue(r.any());
	}
}
