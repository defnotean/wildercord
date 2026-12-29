package dev.wildercord.cast;

import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static dev.wildercord.cast.CinderWardenRules.*;

/** Three live Bellows casts. A fresh server challenger steps into a
 * different fan each time and out again after the first admitted hit. */
public final class ForgeBellowsTest extends CombatGallery {
	private static final double[] TURNS = {-29, 29, 0};
	private int selected;
	private long start;
	private int received;
	private int observed;

	@Override protected void record() {
		client.runOnClient(mc -> {
			var rig = BedrockGeoRig.load(Wildercord.id("models/entity/overhaul/cinder_warden.geo.json"),
				Wildercord.id("animations/entity/overhaul/cinder_warden.animation.json"));
			for (int age = 3; age <= BELLOWS_TELL + BREATH_TICKS + BELLOWS_RECOVER; age++) {
				float time = BedrockGeoRig.strikeTime(age, BELLOWS_TELL);
				var frame = rig.socket("grille", "animation.cinder_warden.idle", 0,
					"animation.cinder_warden.bellows", time, 1);
				var mouth = frame.transformPosition(new Vector3f(0, -1, -11.37F)).mul(.9F / 16);
				var source = bellowsOutlet(age);
				double drift = Math.hypot(mouth.z + source.forward(), mouth.y - source.height());
				check(drift < .013 && Math.abs(mouth.x) < .001, "Grille drift at " + age + " of " + drift);
			}
		});
		for (int index = 0; index < TURNS.length; index++) {
			final int pulse = index;
			server(() -> cast(pulse));
			until(() -> age() >= BELLOWS_TELL - 5, 60);
			shot("forge_draw_" + index);
			until(() -> age() >= BELLOWS_TELL + 1 + pulse * BREATH_EVERY, 60);
			shot("forge_jet_" + index);
			until(() -> age() >= BELLOWS_TELL + BREATH_TICKS + 2, 60);
			server(() -> {
				check(received == 1, "Expected a single pulse in fan " + pulse);
				check(observed == 3, "Expected three separate discharges");
				clear();
			});
		}
	}

	private void cast(int pulse) {
		selected = pulse;
		observed = received = 0;
		challenger(origin.add(0, 0, 4.32));
		CinderWarden boss = DungeonEntities.CINDER_WARDEN.create(level, EntitySpawnReason.COMMAND);
		check(boss != null, "Missing Warden");
		boss.snapTo(origin.x, origin.y, origin.z, 0, 0);
		boss.setYHeadRot(0);
		boss.setYBodyRot(0);
		boss.setPersistenceRequired();
		level.addFreshEntity(boss);
		boss.home = center;
		boss.moveTarget = target;
		boss.setTarget(target);
		start = level.getGameTime();
		boss.beginMove(level, BELLOWS, target);
		actor = boss;
		camera(-5.87, 1.32, pulse == 1 ? -1.41 : 4.35, 0, 1.38, 1.03);
	}

	private int age() { return (int) (level.getGameTime() - start); }

	private static Vec3 forward(double yaw) {
		double r = Math.toRadians(yaw);
		return new Vec3(-Math.sin(r), 0, Math.cos(r));
	}

	@Override protected void verifyTick() {
		var boss = (CinderWarden) actor;
		int age = age();
		if (age == 2) moveTarget(origin.add(forward(TURNS[selected]).scale(4.53)));
		int k = age - BELLOWS_TELL - 1;
		if (k >= BREATH_TICKS) return;
		check(boss.currentMove() == BELLOWS, "Bellows interrupted at " + age);
		if (k >= 0 && k % BREATH_EVERY == 0) {
			int fan = k / BREATH_EVERY;
			var from = boss.bellowsSource().subtract(boss.position());
			var expected = forward(TURNS[fan]).scale(1.20576).add(0, 1.6066, 0);
			check(from.distanceTo(expected) < .006, "Jet " + fan + " at " + from + " wanted " + expected);
			observed++;
			System.out.println("FORGE " + fan + " grille=" + from + " hp=" + target.getHealth());
			if (fan == selected) {
				check(target.getHealth() < HEALTH, "Missed fan " + selected);
				check(target.getLastDamageSource() != null && target.getLastDamageSource().getEntity() == boss,
					"Unattributed pulse " + fan);
				received++;
			}
		}
		if (received == 0) check(target.getHealth() == HEALTH, "Early hit on fan " + selected + " at " + age);
		if (k == selected * BREATH_EVERY + 3) {
			target.clearFire();
			moveTarget(origin.add(0, 0, -5));
		}
	}
}
