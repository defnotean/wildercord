package dev.wildercord.cast;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField.Height;
import dev.wildercord.content.LightOption;
import dev.wildercord.content.SpellCircleOption;
import dev.wildercord.spell.Secrets;
import dev.wildercord.spell.SpellSigil;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.SpellCompiler;
import dev.wildercord.spell.SpellNumbers;
import dev.wildercord.spell.SpellPlan;
import dev.wildercord.spell.VisualElements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The ground stirs before a monster casts. Work from the opening groups only:
 * an echo or a linked spell may have a different origin by the time it fires.
 * Sampling is read-only and never rolls for a hit or consumes a cast.
 */
final class RuneWake {
	private RuneWake() {}

	record Mark(Omen material, int color, Vec3 origin, Vec3 extent, double width, boolean strip) {
		LightOption packet(int elapsed, int total) {
			return new LightOption(strip ? LightOption.SCAR : LightOption.FIELD, color & 0xffffff,
				(float) extent.x, (float) extent.y, (float) extent.z, (float) width, material.ordinal(),
				Height.FULL.ordinal(), -1F - elapsed, Math.clamp(total, 2, 160));
		}

		void show(ServerLevel level, int elapsed, int total) {
			var packet = packet(elapsed, total);
			if (Omen.valid(packet)) Sigils.send(level, packet, origin);
		}
	}

	record Medium(Omen material, int color) {
		Mark patch(Vec3 at, double radius) {
			return new Mark(material, color, at, Vec3.ZERO, radius, false);
		}

		Mark gust(Vec3 at, Vec3 look, double length, double angle) {
			return new Mark(material, color, at, new Vec3(0, Math.atan2(look.z, look.x), -Math.toRadians(angle)), length, false);
		}

		Mark path(Vec3 start, Vec3 end, double half) {
			if (end.subtract(start).horizontalDistanceSqr() < .01) return patch(start, half);
			return new Mark(material, color, start, end.subtract(start), half, true);
		}
	}

	static Omen material(SpellPlan.Group g) {
		if (g.effects.isEmpty()) return Omen.CRYSTAL;
		RuneDef first = g.effects.getFirst().effect;
		return switch (first.path()) {
			case "venom" -> Omen.VENOM;
			case "rootsnare" -> Omen.BRIAR;
			case "aftershock" -> Omen.FAULT;
			case "windcut", "dismantle" -> Omen.SQUALL;
			case "sonic_boom" -> Omen.RESONANCE;
			case "hex", "blind" -> Omen.SHADE;
			case "blackflame" -> Omen.OBSIDIAN;
			case "chill" -> Omen.HOARFROST;
			case "pull", "banish" -> Omen.RIFT;
			case "ember" -> Omen.CINDER;
			case "explode" -> Omen.MAGMA;
			default -> {
				var elements = VisualElements.of(List.of(first));
				yield switch (elements.isEmpty() ? "" : elements.getFirst()) {
					case "wind" -> Omen.GALE;
					case "life" -> Omen.BLOOM;
					case "earth" -> Omen.SPIRE;
					case "void" -> Omen.NIGHTFALL;
					case "fire" -> Omen.KILN;
					case "frost" -> Omen.ICE;
					case "storm" -> Omen.STORM;
					case "blood" -> Omen.BLOOD;
					case "time" -> Omen.TIME;
					default -> switch (g.shape.path()) {
						case "blitz" -> Omen.FISSURE;
						case "barrage" -> Omen.RIVET;
						case "domain" -> Omen.ECLIPSE;
						case "rain", "comet" -> Omen.METEOR;
						default -> Omen.CRYSTAL;
					};
				};
			}
		};
	}

	static boolean due(int elapsed, int total) {
		return elapsed >= 0 && elapsed < total && elapsed % Omen.REFRESH == 0;
	}

	static void sun(ServerLevel level, Mob owner, Vec3 look, int elapsed, int total) {
		if (!due(elapsed, total)) return;
		hand(level, owner, Secrets.SUNFALL.runes(), look, elapsed, total, .55F, Secrets.SUNFALL.color());
		new Medium(Omen.SUN, 0xff8a30).patch(ground(level, owner, look),
			SecretSpells.SUN_RADIUS).show(level, elapsed, total);
	}

	private static void hand(ServerLevel level, Mob mob, List<RuneDef> spell, Vec3 look, int elapsed, int total, float radius, int color) {
		var ids = spell.stream().limit(SpellSigil.MAX_RUNES).map(RuneDef::id).toList();
		Sigils.send(level, new SpellCircleOption(ids, color & 0xffffff, radius, Sigils.yaw(look), Sigils.pitch(look),
			total + 2, 0, elapsed, SpellCircleOption.WINDUP), Runebound.hands(mob, look, radius));
	}

	static void warn(ServerLevel level, Mob owner, List<RuneDef> spell, Vec3 look, int elapsed, int total) {
		if (!due(elapsed, total) || spell.isEmpty()) return;
		hand(level, owner, spell, look, elapsed, total, Runebound.TELEGRAPH_RADIUS, Runebound.elementColor(spell));
		var compiled = SpellCompiler.compile(spell);
		if (compiled.isEmpty()) return;
		for (var group : compiled.root().groups)
			for (var sign : signs(level, owner, group, look))
				sign.show(level, elapsed, total);
	}

	private static Vec3 ground(ServerLevel level, Mob owner, Vec3 look) {
		return CastEngine.ground(level, CastEngine.aim(level, owner, look, CastEngine.AIM_RANGE));
	}

	/** All the simultaneous copies of an area spell use the same spread as delivery. */
	static List<Mark> areas(SpellPlan.Group g, Medium m, Vec3 feet, Vec3 aimed) {
		double radius;
		double spread;
		Vec3 origin = aimed;
		switch (g.shape.path()) {
			case "burst" -> {
				origin = feet;
				radius = spread = SpellNumbers.burstRadius(g);
			}
			case "mine" -> {
				radius = SpellNumbers.mineRadius(g);
				spread = 2;
			}
			case "zone" -> radius = spread = SpellNumbers.zoneRadius(g);
			case "pillar" -> radius = spread = SpellNumbers.pillarRadius(g);
			case "ring" -> { return List.of(m.patch(feet, SpellNumbers.ringRadius(g))); }
			case "nova" -> { return List.of(m.patch(feet, SpellNumbers.novaRadius(g))); }
			case "domain" -> { return List.of(m.patch(feet, SpellNumbers.domainRadius(g))); }
			case "totem" -> { return List.of(m.patch(aimed, SpellNumbers.totemRadius(g))); }
			case "rain" -> { return List.of(m.patch(aimed, SpellNumbers.rainRadius(g))); }
			default -> { return List.of(); }
		}
		return CastEngine.spread(origin, SpellNumbers.copies(g), spread).stream().map(at -> m.patch(at, radius)).toList();
	}

	static List<Mark> signs(ServerLevel level, Mob owner, SpellPlan.Group g, Vec3 look) {
		var m = new Medium(material(g), CastEngine.colorOf(g));
		Vec3 feet = owner.position();
		Vec3 eyes = owner.getEyePosition();
		Vec3 flat = look.horizontalDistanceSqr() < 1.e-4 ? new Vec3(1, 0, 0) : new Vec3(look.x, 0, look.z).normalize();
		String shape = g.shape.path();
		switch (shape) {
			case "burst", "domain", "ring", "nova" -> { return areas(g, m, feet, feet); }
			case "rain", "zone", "pillar", "mine", "totem" -> { return areas(g, m, feet, ground(level, owner, look)); }
			case "cone" -> { return List.of(m.gust(feet, flat, SpellNumbers.coneLength(g), 30)); }
			case "barrage" -> { return List.of(m.gust(feet, flat, 3.6, 40)); }
			case "blitz" -> { return List.of(m.path(feet, ShapeRunners.blitzPath(level, owner, look).end(), SpellNumbers.blitzWidth(g))); }
			case "wave" -> {
				double start = 1 + Math.min(14, SpellNumbers.waveSpeed(g));
				double half = SpellNumbers.waveWidth(g) / 2 + .5;
				return List.of(m.path(feet.add(flat.scale(start - half)), feet.add(flat.scale(15 + half)), half));
			}
			case "wall" -> {
				Vec3 mid = ground(level, owner, look);
				Vec3 side = new Vec3(-flat.z, 0, flat.x).scale(SpellNumbers.wallWidth(g) / 2);
				return List.of(m.path(mid.subtract(side), mid.add(side), .6));
			}
			case "self", "shield" -> { return List.of(); }
		}
		var signs = new ArrayList<Mark>();
		for (Vec3 dir : CastEngine.fan(look, SpellNumbers.copies(g))) {
			// Curving, homing and arcing missiles only stir the air where they leave
			// the caster. A trail to a guessed landing point would mislead a runner.
			double length = 3.2;
			double width = .46;
			Vec3 from = eyes;
			switch (shape) {
				case "beam" -> {
					var ray = CastEngine.beamPath(level, owner, g, eyes, dir, CastEngine.BEAM_RANGE);
					signs.add(m.path(feet, new Vec3(ray.stop().x, feet.y, ray.stop().z), .30));
					continue;
				}
				case "touch" -> length = Casters.entityReach(owner);
				case "lance" -> { length = SpellNumbers.LANCE_RANGE; width = SpellNumbers.lanceWidth(g); }
				case "ray" -> { length = SpellNumbers.RAY_RANGE; width = .30; }
				case "crescent" -> { length = 17; width = SpellNumbers.crescentWidth(g) / 2; from = eyes.add(0, -.3, 0); }
				case "orb" -> width = SpellNumbers.orbRadius(g);
				case "prism", "spark" -> width = .32;
				case "comet" -> width = .92;
			}
			Vec3 end = CastEngine.clip(level, owner, from, dir, length);
			signs.add(m.path(feet, new Vec3(end.x, feet.y + Math.min(0, end.y - feet.y), end.z), width));
		}
		return List.copyOf(signs);
	}
}
