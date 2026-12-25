package dev.wildercord.trials;

import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import java.util.List;

/** Neutral daylight turntable. Checks client presence, then records a front three-quarter view. */
public final class RegaliaGalleryTest implements FabricClientGameTest {
    private static final List<String> ROSTER = List.of(
        "archivist","cinder_warden","thalassor","vaelkhor","nyxara","kharvok",
        "tide_scribe","star_eater","storm_conductor","root_guardian","gravekeeper",
        "ashen_stag","drowned_bell_warden","frost_wyrmling","lantern_bearer","hollow_matron",
        "mojito","glass_cartographer","reed_crowned_ferryman","hollow_bell","kiln_widow",
        "rootcoil_serpent","sandmaw_wyrm","timbermaul_bear","shrine_cat","sword_master",
        "oathbound_bastion","oathbound_banner_marshal","oathbound_blade_champion","oathbound_halberdier");

    @Override public void runTest(ClientGameTestContext c) {
        boolean hidden = c.computeOnClient(mc -> mc.gui.hud.isHidden());
        try (var w = c.worldBuilder().create()) {
            c.waitTicks(30);
            var server = w.getServer();
            for (var command : List.of("gamerule spawn_mobs false","time set 3000","weather clear",
                    "fill -16 180 -16 16 180 16 polished_deepslate",
                    "fill -16 181 -12 16 199 -12 gray_concrete",
                    "fill -16 181 -11 16 181 -11 sea_lantern",
                    "gamemode creative @a","tp @a 0 181 7 180 0")) server.runCommand(command);
            c.waitTicks(24);
            c.runOnClient(mc -> {
                if (!hidden) mc.gui.hud.toggle();
                mc.gui.toastManager().clear();
            });
            for (String name : ROSTER) {
                int id = server.computeOnServer(s -> {
                    var level = s.overworld();
                    var type = BuiltInRegistries.ENTITY_TYPE.getValue(Wildercord.id(name));
                    if (type == null || !(type.create(level, EntitySpawnReason.COMMAND) instanceof Mob mob))
                        throw new AssertionError("Cannot display " + name);
                    mob.snapTo(0,181,0,21,0);
                    mob.setYBodyRot(21);
                    mob.setYHeadRot(21);
                    mob.setNoAi(true);
                    mob.setNoGravity(true);
                    mob.setInvulnerable(true);
                    mob.setPersistenceRequired();
                    if (!level.addFreshEntity(mob)) throw new AssertionError(name);
                    return mob.getId();
                });
                c.waitTicks(8);
                double height = c.computeOnClient(mc -> {
                    var mob = mc.level.getEntity(id);
                    if (mob == null) throw new AssertionError("Missing client entity " + name);
                    return (double)mob.getBbHeight();
                });
                double distance = switch(name) {
                    case "thalassor","rootcoil_serpent","reed_crowned_ferryman" -> 10;
                    case "kharvok","vaelkhor","nyxara" -> 9;
                    default -> Math.clamp(height*1.55, 3, 9);
                };
                double pitch = Math.toDegrees(Math.atan2(1.62-height*.54,distance));
                server.runCommand("tp @a 0 181 " + distance + " 180 " + pitch);
                c.waitTicks(8);
                c.takeScreenshot(TestScreenshotOptions.of("regalia_"+name).disableCounterPrefix());
                server.runOnServer(s -> {
                    var mob = s.overworld().getEntity(id);
                    if (mob != null) mob.discard();
                });
                c.waitTicks(2);
            }
        } finally {
            c.runOnClient(mc -> { if (mc.gui.hud.isHidden()!=hidden) mc.gui.hud.toggle(); });
        }
    }
}
