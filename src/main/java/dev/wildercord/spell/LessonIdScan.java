package dev.wildercord.spell;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;

/**
 * Single-pass bounded inspector for restricted master-lesson rune IDs (Relay, Reweave, Excise,
 * and LessonPack). Shares one composite-decode budget across every check so unlearned or forged
 * Knot/Weave drafts cannot multiply base32 decode work across separate lesson predicates.
 */
public final class LessonIdScan {
	private LessonIdScan() {}

	private static final int MAX_DECODE_BYTES = Knots.MAX_ID_LENGTH * 8;
	private static final Set<String> PACK_IDS = Set.of(
		Runes.TOLLGATE.id(), Runes.LIFELINE.id(), Runes.CONDUIT.id()
	);

	public record Result(boolean malformed, boolean relay, boolean reweave, boolean excise, LessonPackRules.Lesson pack) {
		public boolean any() {
			return malformed || relay || reweave || excise || pack != null;
		}
	}

	/** Scans {@code ids} once under a single shared composite-decode budget. */
	public static Result scan(List<String> ids) {
		boolean relay = false;
		boolean reweave = false;
		boolean excise = false;
		LessonPackRules.Lesson pack = null;
		if (ids == null) {
			return new Result(true, false, false, false, null);
		}
		ArrayDeque<String> pending = new ArrayDeque<>();
		for (String id : ids) {
			if (id == null) {
				return new Result(true, relay, reweave, excise, pack);
			}
			pending.add(id);
		}
		int remaining = MAX_DECODE_BYTES;
		while (!pending.isEmpty()) {
			String id = pending.removeFirst();
			if (RelayRules.ID.equals(id)) {
				relay = true;
				continue;
			}
			if (ReweaveRules.ID.equals(id)) {
				reweave = true;
				continue;
			}
			if (ExciseRules.ID.equals(id)) {
				excise = true;
				continue;
			}
			if (PACK_IDS.contains(id)) {
				if (pack == null) {
					pack = LessonPackRules.byRune(id);
				}
				continue;
			}
			boolean knot = Knots.isKnot(id);
			boolean woven = WovenRunes.isWoven(id);
			if (!knot && !woven) {
				continue;
			}
			if (id.length() > Knots.MAX_ID_LENGTH || (remaining -= id.length()) < 0) {
				return new Result(true, relay, reweave, excise, pack);
			}
			byte[] bytes = Knots.decode(id.substring((knot ? Knots.PREFIX : WovenRunes.PREFIX).length()));
			if (bytes == null) {
				return new Result(true, relay, reweave, excise, pack);
			}
			String body = new String(bytes, StandardCharsets.UTF_8);
			if (knot) {
				int pipe = body.indexOf('|');
				if (pipe >= 0) {
					body = body.substring(0, pipe);
				}
			}
			if (body.isEmpty()) {
				return new Result(true, relay, reweave, excise, pack);
			}
			char sep = knot ? ',' : '\n';
			int start = 0;
			int len = body.length();
			while (start <= len) {
				int end = body.indexOf(sep, start);
				String part = end < 0 ? body.substring(start) : body.substring(start, end);
				if (part.isEmpty()) {
					return new Result(true, relay, reweave, excise, pack);
				}
				pending.addLast(knot && part.indexOf(':') < 0 ? "wildercord:" + part : part);
				if (end < 0) {
					break;
				}
				start = end + 1;
			}
		}
		return new Result(false, relay, reweave, excise, pack);
	}
}
