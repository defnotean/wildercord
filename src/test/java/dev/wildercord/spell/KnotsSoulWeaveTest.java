package dev.wildercord.spell;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Verifies Knots reject Soul Weaves (innate runes wrapped inside WovenRunes) and single-pass lesson scanning. */
class KnotsSoulWeaveTest {
	@Test
	void knotsRejectSoulWeaveContainingInnateRune() {
		RuneDef innate = Runes.BLOOD_THREAD;
		assertTrue(Runes.innate(innate));
		RuneDef weave = WovenRunes.bind(innate, Runes.FIRE);
		assertNotNull(Knots.problem(List.of(Runes.TOUCH, weave)));
		String forgedKnotId = Knots.id(List.of(Runes.TOUCH, weave), "forged");
		assertTrue(Knots.def(forgedKnotId).isEmpty());
	}

	@Test
	void singlePassLessonScanFlagsMalformedAndAllLessonKinds() {
		assertTrue(LessonIdScan.scan(List.of("wildercord:knot/!!!invalid!!!")).malformed());
		assertTrue(LessonIdScan.scan(List.of(RelayRules.ID)).relay());
		assertTrue(LessonIdScan.scan(List.of(ReweaveRules.ID)).reweave());
		assertTrue(LessonIdScan.scan(List.of(ExciseRules.ID)).excise());
		assertEquals(LessonPackRules.Lesson.TOLLGATE, LessonIdScan.scan(List.of(Runes.TOLLGATE.id())).pack());
		assertFalse(LessonIdScan.scan(List.of(Runes.BOLT.id(), Runes.FIRE.id())).any());
	}
}
