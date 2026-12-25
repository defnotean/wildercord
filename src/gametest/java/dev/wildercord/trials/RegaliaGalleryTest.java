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

    // Exercise the combat model without starting a fight or changing any production visibility rules.
    private static void pose(Mob mob) {
        if (mob instanceof dev.wildercord.aura.world.RootcoilSerpent serpent)
            serpent.bind(new net.minecraft.core.BlockPos(0,181,0),0);
        if (mob instanceof dev.wildercord.monster.SandmawWyrm wyrm) wyrm.holdPose(0);
        int move;
        if (mob instanceof dev.wildercord.monster.SandmawWyrm) move = dev.wildercord.monster.SandmawRules.IDLE;
        else if (mob instanceof dev.wildercord.aura.world.LanternBearer) move = dev.wildercord.aura.world.LanternBearerRules.WATCH;
        else if (mob instanceof dev.wildercord.aura.world.DrownedBellWarden) move = dev.wildercord.aura.world.BellWardenRules.WATCH;
        else if (mob instanceof dev.wildercord.aura.world.AshenStag) move = dev.wildercord.aura.world.AshenStagRules.WATCH;
        else if (mob instanceof dev.wildercord.aura.world.Mojito) move = dev.wildercord.aura.world.MojitoRules.WATCH;
        else if (mob instanceof dev.wildercord.aura.world.HollowMatron) move = dev.wildercord.aura.world.HollowMatronRules.WATCH;
        else if (mob instanceof dev.wildercord.aura.world.FrostWyrmling) move = dev.wildercord.aura.world.FrostWyrmlingRules.WATCH;
        else return;
        try {
            var method = mob.getClass().getDeclaredMethod("pose",int.class,int.class,int.class);
            method.setAccessible(true);
            method.invoke(mob,move,0,100);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    @Override public void runTest(ClientGameTestContext c) {
        boolean hidden = c.computeOnClient(mc -> mc.gui.hud.isHidden());
        try (var w = c.worldBuilder().create()) {
            c.waitTicks(30);
            var server = w.getServer();
            for (var command : List.of("gamerule spawn_mobs false","time set 3000","weather clear",
                    "fill -16 180 -16 16 180 16 polished_deepslate",
                    "fill -16 181 -12 16 199 -12 gray_concrete",
                    "fill -16 181 -11 16 181 -11 sea_lantern",
                    "gamemode spectator @a","tp @a 0 181 7 180 0")) server.runCommand(command);
            c.waitTicks(24);
            c.runOnClient(mc -> {
                if (!hidden) mc.gui.hud.toggle();
                mc.gui.toastManager().clear();
            });
            var portraits = new java.util.ArrayList<>(ROSTER);
            portraits.addAll(List.of("giant_elder","giant_colossus","giant_matriarch","cat_odie","cat_freya","cat_kuro"));
            for (var school : List.of("gale","stone","rime","thunder","verdant","hollow","starlit",
                    "hourglass","crimson","tide","iron","dune","echo","dawn","venom")) portraits.add("master_"+school);
            for (String portrait : portraits) {
                boolean giant = portrait.startsWith("giant_");
                String name = portrait.startsWith("master_") ? "sword_master"
                    : portrait.startsWith("cat_") ? "shrine_cat" : portrait;
                int id = server.computeOnServer(s -> {
                    var level = s.overworld();
                    Mob mob;
                    if (giant) {
                        var kind = dev.wildercord.monster.GiantRules.Kind.valueOf(name.substring(6).toUpperCase(java.util.Locale.ROOT));
                        mob = dev.wildercord.monster.Giants.make(level,kind,new net.minecraft.world.phys.Vec3(0,181,0),1,false);
                        if (mob==null) throw new AssertionError("Cannot create " + name);
                        mob.setCustomName(null);
                    } else {
                        var type = BuiltInRegistries.ENTITY_TYPE.getValue(Wildercord.id(name));
                        if (type == null || !(type.create(level, EntitySpawnReason.COMMAND) instanceof Mob subject))
                            throw new AssertionError("Cannot display " + name);
                        mob = subject;
                    }
                    if (mob instanceof dev.wildercord.aura.world.SwordMaster master) {
                        String school = portrait.equals("sword_master") ? "ember" : portrait.substring(7);
                        master.setMethod(dev.wildercord.aura.BreathingMethods.byId(school).orElseThrow());
                        var blade = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD);
                        blade.set(net.minecraft.core.component.DataComponents.ITEM_MODEL,Wildercord.id("master_blade/"+school));
                        master.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, blade);
                    }
                    if (mob instanceof dev.wildercord.wildlife.ShrineCat cat) {
                        var key = portrait.equals("shrine_cat") ? "YUKI" : portrait.substring(4).toUpperCase(java.util.Locale.ROOT);
                        cat.configureGuardian(dev.wildercord.wildlife.ShrineCatRules.Variant.valueOf(key),
                            new net.minecraft.core.BlockPos(0,181,0),new net.minecraft.core.BlockPos(0,181,0));
                    }
                    mob.snapTo(0,181,0,21,0);
                    mob.setYBodyRot(21);
                    mob.setYHeadRot(21);
                    pose(mob);
                    mob.setNoAi(true);
                    mob.setNoGravity(true);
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
                    case "rootcoil_serpent" -> 12;
                    case "giant_elder","giant_colossus" -> 14;
                    case "giant_matriarch" -> 10;
                    case "glass_cartographer","hollow_bell" -> 4.25;
                    case "kiln_widow" -> 3.4;
                    case "mojito","frost_wyrmling" -> 6;
                    case "ashen_stag" -> 6.83;
                    case "thalassor","hollow_matron" -> 4.8;
                    case "sandmaw_wyrm" -> 4.1;
                    case "root_guardian" -> 5.4;
                    case "reed_crowned_ferryman" -> 6.8;
                    case "drowned_bell_warden" -> 6.03;
                    case "kharvok","vaelkhor","nyxara","timbermaul_bear" -> 4.7;
                    case "shrine_cat" -> 1.3;
                    case "cinder_warden" -> 3.7;
                    case "archivist","oathbound_halberdier" -> 4.4;
                    default -> Math.clamp(height*1.55, 3, 9);
                };
                double focus = switch (name) {
                    case "rootcoil_serpent" -> 4.4;
                    case "glass_cartographer","hollow_bell" -> 1.65;
                    case "kiln_widow" -> 1.24;
                    case "thalassor","timbermaul_bear" -> 1.05;
                    case "hollow_matron","reed_crowned_ferryman" -> 1.38;
                    case "ashen_stag" -> 2.72;
                    case "sandmaw_wyrm" -> 1.56;
                    case "oathbound_halberdier","archivist" -> 1.7;
                    default -> height*.54;
                };
                double eye = focus + switch(name) {
                    case "thalassor", "reed_crowned_ferryman" -> 1.8;
                    case "shrine_cat" -> .33;
                    default -> .71;
                };
                double pitch = Math.toDegrees(Math.atan2(eye-focus,distance));
                server.runCommand("tp @a 0.0 " + (181+eye-1.62) + " " + distance + " 180 " + pitch);
                c.waitTicks(8);
                c.takeScreenshot(TestScreenshotOptions.of("regalia_"+portrait).disableCounterPrefix());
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
