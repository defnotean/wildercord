package dev.wildercord.trials;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.events.EventActors;
import dev.wildercord.client.render.EventMantle;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import dev.wildercord.cast.events.EventLeader;
import dev.wildercord.player.WildercordAttachments;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import java.util.List;
import static dev.wildercord.aura.world.MojitoRules.*;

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
            serpent.bind(new net.minecraft.core.BlockPos(0,181,0),mob.getYRot());
        if (mob instanceof dev.wildercord.monster.SandmawWyrm wyrm) wyrm.holdPose(0);
        int move;
        if (mob instanceof dev.wildercord.monster.SandmawWyrm) move = dev.wildercord.monster.SandmawRules.IDLE;
        else if (mob instanceof dev.wildercord.aura.world.RootcoilSerpent) move = dev.wildercord.aura.world.SerpentRules.HOOD_SPRAY;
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

    private static void sharedModels() {
        var tree = dev.wildercord.client.monster.BramblewalkerModel.createLayer().bakeRoot();
        var cat = dev.wildercord.client.monster.GloomstalkerModel.createLayer().bakeRoot();
        var shrine = dev.wildercord.client.wildlife.ShrineCatModel.createLayer().bakeRoot();
        var oak = new dev.wildercord.client.monster.BramblewalkerModel(tree);
        var ice = new dev.wildercord.client.monster.GloomstalkerModel(cat);
        var guard = new dev.wildercord.client.wildlife.ShrineCatModel(shrine);
        var state = new dev.wildercord.client.monster.MonsterRenderState();
        var role = new dev.wildercord.client.wildlife.ShrineCatRenderState();
        // Reuse each baked model between successive entities, including a return to the normal form.
        for (int i : new int[]{0,1,2,0}) {
            state.giant = i!=0;
            state.ashColossus = i==2;
            role.role = i==1 ? dev.wildercord.wildlife.ShrineCatRules.ROLE_GUARDIAN
                : dev.wildercord.wildlife.ShrineCatRules.ROLE_VILLAGE;
            oak.setupAnim(state);
            ice.setupAnim(state);
            guard.setupAnim(role);
            var body = tree.getChild("body");
            if (body.getChild("elder").visible != (i==1) || body.getChild("colossus").visible != (i==2)
                    || body.getChild("left_arm").getChild("knots").visible!=state.giant
                    || cat.getChild("body").getChild("snow").visible!=state.giant
                    || cat.getChild("front_left").getChild("socks").visible!=state.giant
                    || shrine.getChild("head").getChild("diadem").visible!=(i==1)
                    || shrine.getChild("body").getChild("ceremonial").visible!=(i==1))
                throw new AssertionError("Encounter details leaked into a different variant "+i);
        }
    }

    private static void checkGait() {
        var root = dev.wildercord.client.auraworld.MojitoModel.createLayer().bakeRoot();
        var model = new dev.wildercord.client.auraworld.MojitoModel(root);
        var hilt = root.getChild("body").getChild("neck").getChild("head").getChild("sword");
        var floor = root.getChild("fallen");
        var state = new dev.wildercord.client.auraworld.MojitoRenderState();
        for (int move=DORMANT;move<=PRANCE;move++) {
            state.move=move;
            state.tell=move==ZOOMIES?ZOOM_TELL:16;
            for (int n=0;n<=240;n++) {
                state.ageInTicks=state.elapsed=n*.5F;
                state.rise=rise(move,state.elapsed);
                state.thrown=move==FETCH && n>=32;
                state.side=move==FETCH?(n<32?0:n<60?1:3):(n%4==0?1:-1);
                state.walkAnimationSpeed=.78F;
                state.walkAnimationPos=n*.18F;
                model.setupAnim(state);
                boolean held=state.rise>=GRAB_AT/(float)RISE_TICKS && !state.thrown;
                if (hilt.visible!=held || floor.visible==held)
                    throw new AssertionError("Mojito lost or duplicated his blade at "+move+"."+n);
                if (move==CHOP && state.elapsed>=18 && state.elapsed<=29) {
                    var body=root.getChild("body");
                    var neck=body.getChild("neck");
                    var transform=new org.joml.Matrix4f();
                    for (var p : List.of(body,neck,neck.getChild("head"),hilt))
                        transform.translate(p.x,p.y,p.z).rotateZYX(p.zRot,p.yRot,p.xRot).scale(p.xScale,p.yScale,p.zScale);
                    float tip=transform.transformPosition(new org.joml.Vector3f(-31,0,0)).y;
                    if (Math.abs(tip-24.25F)>.12F) throw new AssertionError("Unplanted blade at "+state.elapsed+" is "+tip);
                }
                for (var part : root.getAllParts()) {
                    if (!Float.isFinite(part.x+part.y+part.z+part.xRot+part.yRot+part.zRot))
                        throw new AssertionError("Invalid limb transform "+move+"."+n);
                }
            }
        }
    }

    // Staged frames from a live client. Set the synced fields locally, keeping
    // the server passive so the neighboring shots cannot start an encounter.
    private static <T> void field(Mob dog, String key,T value) {
        try {
            var f=dog.getClass().getDeclaredField(key);
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            var data=(net.minecraft.network.syncher.EntityDataAccessor<T>) f.get(null);
            dog.getEntityData().set(data,value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(key,e);
        }
    }

    private static void spadeFrames(ClientGameTestContext c,int id,String angle) {
        int wind=dev.wildercord.aura.world.SwordTombRules.WINDUP;
        for(int move:List.of(dev.wildercord.aura.world.SwordTombRules.SWEEP,
                dev.wildercord.aura.world.SwordTombRules.THRUST)){
            var form=dev.wildercord.aura.world.WildDance.tomb(move,wind);
            if(form==null)throw new AssertionError("Missing tomb release");
            for(int beat=0;beat<2;beat++){
                int when=form.contact(beat);
                for(int offset:new int[]{-5,0,3}){
                    int sample=when+offset;
                    c.runOnClient(mc->{
                        var keeper=(dev.wildercord.aura.world.Gravekeeper)mc.level.getEntity(id);
                        field(keeper,"MOVE",move);
                        field(keeper,"BEGAN",mc.level.getGameTime()-sample+1);
                        field(keeper,"TELL",wind);
                    });
                    c.waitTicks(1);
                    var key="spade_"+angle+"_"+move+"_"+beat+"_"+sample;
                    c.runOnClient(mc->{
                        var keeper=(dev.wildercord.aura.world.Gravekeeper)mc.level.getEntity(id);
                        if(keeper.move()!=move)throw new AssertionError("Lost action "+key);
                        System.out.println("SPADE "+key+" observed "+keeper.elapsed(0));
                    });
                    c.takeScreenshot(TestScreenshotOptions.of(key).disableCounterPrefix());
                }
            }
        }
        c.runOnClient(mc->{
            var keeper=(dev.wildercord.aura.world.Gravekeeper)mc.level.getEntity(id);
            field(keeper,"MOVE",dev.wildercord.aura.world.SwordTombRules.IDLE);
            field(keeper,"BEGAN",mc.level.getGameTime());
        });
    }

    private static void stagFrames(ClientGameTestContext c,int id) {
        record Frame(String label,int move,int tell,int tick) {}
        for(var f:List.of(new Frame("sleep",0,0,9),new Frame("rise",1,0,14),new Frame("toss",4,18,12),
                new Frame("buck",5,16,16),new Frame("rear",6,26,19),new Frame("charge",7,19,15),
                new Frame("kindle",19,32,21),new Frame("spent",18,0,16))) {
            c.runOnClient(mc -> {
                var stag=(dev.wildercord.aura.world.AshenStag)mc.level.getEntity(id);
                field(stag,"MOVE",f.move());
                field(stag,"BEGAN",mc.level.getGameTime()-f.tick()+1);
                field(stag,"TELL",f.tell());
            });
            c.waitTicks(1);
            c.takeScreenshot(TestScreenshotOptions.of("stag_"+f.label()).disableCounterPrefix());
        }
    }

    private static void dogFrames(ClientGameTestContext c,int id) {
        record Frame(String label,int move,int tell,int tick,int side) {}
        for (var f : List.of(
                new Frame("sleep",DORMANT,0,0,0), new Frame("peek",RISE,0,8,0),
                new Frame("bite",RISE,0,19,0), new Frame("stretch",RISE,0,24,0), new Frame("sweep",SWEEP,SWEEP_TELL,10,1),
                new Frame("slash",SWEEP,SWEEP_TELL,17,1), new Frame("rear",CHOP,CHOP_TELL,12,0),
                new Frame("tug",CHOP,CHOP_TELL,21,0), new Frame("leap",POUNCE,POUNCE_TELL,22,0),
                new Frame("dig",DIG,DIG_TELL,21,0), new Frame("howl",HOWL,HOWL_TELL,27,0),
                new Frame("gallop",ZOOMIES,ZOOM_TELL,34,0), new Frame("skid",ZOOMIES,ZOOM_TELL,46,0),
                new Frame("prance",PRANCE,0,3,0), new Frame("volley",BOLTS,BOLT_TELL,15,0),
                new Frame("rest",FLOP,0,16,0))) {
            c.runOnClient(mc -> {
                var dog=(dev.wildercord.aura.world.Mojito)mc.level.getEntity(id);
                field(dog,"MOVE",f.move());
                field(dog,"BEGAN",mc.level.getGameTime()-f.tick()+1);
                field(dog,"TELL",f.tell());
                field(dog,"SIDE",f.side());
                dog.shownMove=-1;
                dog.prevMove=DORMANT;
            });
            c.waitTicks(1);
            c.takeScreenshot(TestScreenshotOptions.of("poodle_"+f.label()).disableCounterPrefix());
        }
    }

    @Override public void runTest(ClientGameTestContext c) {
        String previousRig = System.getProperty("wildercord.masterRig");
        boolean hidden = c.computeOnClient(mc -> mc.gui.hud.isHidden());
        try (var w = c.worldBuilder().create()) {
            c.waitTicks(30);
            c.runOnClient(mc -> { sharedModels(); checkGait(); });
            var server = w.getServer();
            for (var command : List.of("gamerule spawn_mobs false","time set 3000","weather clear",
                    "fill -23 180 -23 23 180 23 light_gray_terracotta",
                    "fill -23 181 -23 23 204 -23 light_gray_terracotta",
                    "fill -23 181 -23 -23 204 23 light_gray_terracotta",
                    "fill 23 181 -23 23 204 23 light_gray_terracotta",
                    "fill -23 181 23 23 204 23 light_gray_terracotta",
                    "gamemode spectator @a","tp @a 0 181 7 180 0")) server.runCommand(command);
            c.waitTicks(24);
            c.runOnClient(mc -> {
                if (!hidden) mc.gui.hud.toggle();
                mc.gui.toastManager().clear();
            });
            System.setProperty("wildercord.masterRig","false");
            var portraits = new java.util.ArrayList<>(ROSTER);
            for(var leader:EventLeader.values())portraits.add(leader.model);
            portraits.addAll(List.of("giant_elder","giant_colossus","giant_matriarch","cat_odie","cat_freya","cat_kuro"));
            for (var school : List.of("gale","stone","rime","thunder","verdant","hollow","starlit",
                    "hourglass","crimson","tide","iron","dune","echo","dawn","venom")) portraits.add("master_"+school);
            for (String portrait : portraits) {
                boolean giant = portrait.startsWith("giant_");
                String name = portrait.startsWith("master_") ? "sword_master"
                    : portrait.startsWith("cat_") ? "shrine_cat" : portrait;
                var leader = java.util.Arrays.stream(EventLeader.values())
                    .filter(role->role.model.equals(name)).findFirst().orElse(null);
                int id = server.computeOnServer(s -> {
                    var level = s.overworld();
                    Mob mob;
                    if (leader!=null){
                        mob=EventActors.make(level,leader,true);
                        if(leader==EventLeader.SHADOW){
                            var sword=new ItemStack(Items.IRON_SWORD);
                            if(!EventMantle.reflects(sword) || !EventMantle.reflects(new ItemStack(Items.FISHING_ROD))
                                || EventMantle.reflects(new ItemStack(Items.PLAYER_HEAD)) || EventMantle.reflects(ItemStack.EMPTY))
                                throw new AssertionError("Unsafe or missing shard reflection");
                            mob.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,sword);
                        }
                    }
                    else if (giant) {
                        var kind = dev.wildercord.monster.GiantRules.Kind.valueOf(name.substring(6).toUpperCase(java.util.Locale.ROOT));
                        mob = dev.wildercord.monster.Giants.make(level,kind,new net.minecraft.world.phys.Vec3(0,181,0),1,false);
                        if (mob==null) throw new AssertionError("Cannot create " + name);
                        mob.setCustomName(null);
                        mob.setCustomNameVisible(false);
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
                        cat.setCustomName(null);
                        cat.setCustomNameVisible(false);
                    }
                    float turn=switch(name) {
                        case "storm_conductor","tide_scribe" -> 0;
                        case "archivist","star_eater" -> 9;
                        case "thalassor" -> 26;
                        case "cinder_warden","gravekeeper" -> 13;
                        case "vaelkhor" -> 0;
                        case "nyxara" -> 0;
                        case "ashen_stag" -> 37;
                        case "hollow_bell","hollow_matron","glass_cartographer","reed_crowned_ferryman" -> 5;
                        case "frost_wyrmling" -> 19;
                        case "drowned_bell_warden" -> 12;
                        case "lantern_bearer" -> -5;
                        case "kiln_widow" -> 2;
                        case "rootcoil_serpent" -> -17;
                        case "sandmaw_wyrm" -> 34;
                        case "timbermaul_bear" -> 14;
                        case "giant_matriarch" -> 60;
                        case "tribulation_shadow","tribulation_herald" -> 7;
                        case "bandit_captain" -> 11;
                        case "riftcaller" -> -7;
                        case "shrine_cat" -> switch(portrait) {
                            case "cat_odie" -> 33;
                            case "cat_freya" -> -16;
                            case "cat_kuro" -> 41;
                            default -> 42;
                        };
                        case "oathbound_bastion","oathbound_banner_marshal" -> 9;
                        case "oathbound_halberdier" -> 5;
                        case "oathbound_blade_champion" -> 9;
                        case "giant_elder" -> 16;
                        case "giant_colossus" -> 0;
                        default -> 21;
                    };
                    mob.snapTo(0,181,0,turn,0);
                    mob.setYBodyRot(turn);
                    mob.setYHeadRot(turn);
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
                    if(leader!=null) {
                        var suit=mob.getAttached(WildercordAttachments.LEADER_POSE);
                        if(suit==null || suit.role()!=leader.ordinal())throw new AssertionError("Role "+leader);
                    }
                    return (double)mob.getBbHeight();
                });
                double distance = switch(name) {
                    case "rootcoil_serpent" -> 7.88;
                    case "tribulation_shadow","riftcaller" -> 4.64;
                    case "tribulation_herald","bandit_captain" -> 4.86;
                    case "giant_elder" -> 9.35;
                    case "giant_colossus" -> 9.47;
                    case "giant_matriarch" -> 5.94;
                    case "glass_cartographer" -> 4.25;
                    case "hollow_bell" -> 4.91;
                    case "kiln_widow" -> 5.2;
                    case "mojito" -> 7.8;
                    case "frost_wyrmling" -> 5.97;
                    case "lantern_bearer" -> 4.48;
                    case "ashen_stag" -> 5.92;
                    case "thalassor","hollow_matron" -> 4.8;
                    case "sandmaw_wyrm" -> 5.88;
                    case "reed_crowned_ferryman" -> 4.62;
                    case "drowned_bell_warden" -> 6.03;
                    case "kharvok" -> 5.56;
                    case "nyxara","vaelkhor" -> 5.16;
                    case "timbermaul_bear" -> 5.38;
                    case "shrine_cat" -> portrait.equals("cat_freya")?2.19:portrait.equals("cat_kuro")?2.81:2.55;
                    case "cinder_warden" -> 4.07;
                    case "tide_scribe","star_eater","storm_conductor" -> 4.55;
                    case "root_guardian" -> 4.55;
                    case "archivist","gravekeeper" -> 4.4;
                    case "oathbound_blade_champion" -> 4.3;
                    case "oathbound_banner_marshal" -> 4.79;
                    case "oathbound_bastion" -> 4.19;
                    case "oathbound_halberdier" -> 4.93;
                    default -> Math.clamp(height*1.55, 3, 9);
                };
                double focus = switch (name) {
                    case "rootcoil_serpent" -> 2.99;
                    case "tribulation_shadow","riftcaller" -> 1.31;
                    case "tribulation_herald","bandit_captain" -> 1.42;
                    case "glass_cartographer" -> 1.65;
                    case "hollow_bell" -> 1.8;
                    case "kiln_widow" -> 1.64;
                    case "timbermaul_bear" -> 1.41;
                    case "shrine_cat" -> portrait.equals("cat_kuro")?.86:portrait.equals("cat_odie")?.87:.966;
                    case "giant_elder" -> 3.70;
                    case "giant_colossus" -> 2.96;
                    case "giant_matriarch" -> 1.54;
                    case "nyxara" -> height*.54+.45;
                    case "vaelkhor" -> height*.54+.30;
                    case "thalassor" -> 1.4;
                    case "hollow_matron","reed_crowned_ferryman" -> 1.69;
                    case "ashen_stag" -> 2.72;
                    case "frost_wyrmling" -> 1.74;
                    case "sandmaw_wyrm" -> 1.95;
                    case "oathbound_halberdier" -> 1.21;
                    case "oathbound_blade_champion","oathbound_banner_marshal" -> 1.51;
                    case "archivist" -> 1.7;
                    default -> height*.54;
                };
                double eye = focus + switch(name) {
                    case "reed_crowned_ferryman" -> .57;
                    case "hollow_bell" -> -1.17;
                    case "rootcoil_serpent" -> .96;
                    case "sandmaw_wyrm" -> .26;
                    case "kiln_widow" -> .26;
                    case "frost_wyrmling" -> 1.08;
                    case "storm_conductor" -> .045;
                    case "thalassor","cinder_warden","archivist","tide_scribe","star_eater" -> .23;
                    case "shrine_cat" -> .167;
                    case "giant_colossus" -> 1.38;
                    case "giant_matriarch" -> .51;
                    default -> .71;
                };
                double pitch = Math.toDegrees(Math.atan2(eye-focus,distance));
                server.runCommand("tp @a 0.0 " + (181+eye-1.62) + " " + distance + " 180 " + pitch);
                c.waitTicks(8);
                // Align the natural breathing phase with each guardian's
                // original study. The clock and clips continue to run.
                if(name.equals("shrine_cat") || name.equals("tribulation_shadow")){
                    int period = switch(portrait){
                        case "shrine_cat" -> 81;
                        case "cat_odie" -> 107;
                        case "cat_kuro" -> 57;
                        case "cat_freya" -> 94;
                        default -> 63;
                    };
                    int beat = switch(portrait){
                        case "shrine_cat" -> 15;
                        case "cat_odie" -> 40;
                        case "cat_kuro" -> 10;
                        case "cat_freya" -> 18;
                        default -> 27;
                    };
                    c.waitFor(mc->{
                        var live=mc.level.getEntity(id);
                        return live!=null && Math.abs(live.tickCount%period-beat)<=2;
                    },147);
                }
                if(name.equals("vaelkhor")){
                    c.waitFor(mc->{
                        var live=mc.level.getEntity(id);
                        return live!=null && live.tickCount%92>=32 && live.tickCount%92<=36;
                    },149);
                }
                if(name.equals("storm_conductor") || name.equals("hollow_bell")){
                    c.waitFor(mc->{
                        var live=mc.level.getEntity(id);
                        if(live==null)return false;
                        double tick=live.tickCount%(name.equals("hollow_bell")?82:58.8);
                        return tick>=18 && tick<=21;
                    },115);
                }
                if(name.equals("giant_matriarch") || name.equals("giant_colossus") || name.equals("nyxara")){
                    int period=name.equals("giant_matriarch")?73:name.equals("nyxara")?43:85;
                    c.waitFor(mc->{
                        var live=mc.level.getEntity(id);
                        return live!=null && live.tickCount%period>=3 && live.tickCount%period<=5;
                    },135);
                }
                c.takeScreenshot(TestScreenshotOptions.of("regalia_"+portrait).disableCounterPrefix());
                if (name.equals("gravekeeper")) spadeFrames(c,id,"front");
                if (name.equals("shrine_cat")) {
                    // Keep one set of live views at foot to chest height. The
                    // raised paw, tail spiral and loose cloth change through idle.
                    for(int j=0;j<4;j++) {
                        c.waitTicks(6);
                        c.takeScreenshot(TestScreenshotOptions.of("stride_"+portrait+"_"+j).disableCounterPrefix());
                    }
                }
                if (name.equals("rootcoil_serpent") || name.equals("shrine_cat") || name.equals("hollow_bell") || leader!=null || giant || name.equals("root_guardian")){
                    double turn=Math.toRadians(name.equals("shrine_cat")?switch(portrait){
                        case "shrine_cat" -> -49;
                        case "cat_odie" -> -23;
                        case "cat_kuro" -> -10;
                        default -> 12;
                    }:-27);
                    double under=name.equals("hollow_bell")?.45:eye-.291;
                    double tilt=Math.toDegrees(Math.atan2(under-focus,distance));
                    server.runCommand("tp @a "+(Math.sin(turn)*distance)+" "+(181+under-1.62)+" "+
                        (Math.cos(turn)*distance)+" "+(180-Math.toDegrees(turn))+" "+tilt);
                    c.waitTicks(6);
                    c.takeScreenshot(TestScreenshotOptions.of("quarter_"+portrait).disableCounterPrefix());
                }
                // Use the same live creature at a player's eye height.
                // Then look back up the far flank for seams hidden by
                // the armour, wings or weapon in the painted view.
                double far=Math.min(15.0,Math.max(distance*1.92,8.5));
                double look=Math.toDegrees(Math.atan2(1.62-focus,far));
                server.runCommand("tp @a 0.0 181 "+far+" 180 "+look);
                c.waitTicks(5);
                c.takeScreenshot(TestScreenshotOptions.of("approach_"+portrait).disableCounterPrefix());
                double rad=Math.toRadians(111);
                double side=distance*(name.equals("sandmaw_wyrm")?1.57:1.23);
                double dip=Math.toDegrees(Math.atan2(eye-focus,side));
                server.runCommand("tp @a "+(Math.sin(rad)*side)+" "+(181+eye-1.62)+" "+
                    (Math.cos(rad)*side)+" 69 "+dip);
                c.waitTicks(6);
                c.runOnClient(mc->{
                    if(mc.level.getEntity(id)==null)throw new AssertionError("Lost "+portrait+" in profile");
                });
                c.takeScreenshot(TestScreenshotOptions.of("flank_"+portrait).disableCounterPrefix());
                if (name.equals("gravekeeper")) {
                    spadeFrames(c,id,"side");
                    // The coffin hides the outside of the tool arm from
                    // the lantern side. Look across the shovel hand too.
                    double other=Math.toRadians(-72);
                    server.runCommand("tp @a "+(Math.sin(other)*side)+" "+(181+eye-1.62)+" "+
                        (Math.cos(other)*side)+" -108 "+dip);
                    c.waitTicks(7);
                    spadeFrames(c,id,"tool");
                }
                if (name.equals("mojito") || name.equals("ashen_stag") || name.equals("sword_master")){
                    server.runCommand("tp @a 0.0 " + (181+eye-1.62) + " " + distance + " 180 " + pitch);
                    c.waitTicks(6);
                }
                if (name.equals("mojito")) dogFrames(c,id);
                if (name.equals("ashen_stag")) {
                    stagFrames(c,id);
                    double threeQuarter=Math.toRadians(-13);
                    server.runCommand("tp @a "+(Math.sin(threeQuarter)*distance)+" "+(181+eye-1.62)+" "+
                        (Math.cos(threeQuarter)*distance)+" -167 "+pitch);
                    c.waitTicks(7);
                    c.takeScreenshot(TestScreenshotOptions.of("stag_oblique").disableCounterPrefix());
                }
                if (name.equals("sword_master")) {
                    c.runOnClient(mc -> {
                        System.setProperty("wildercord.masterRig","true");
                        if (dev.wildercord.client.auraworld.MasterRig.get()==null
                            || !dev.wildercord.client.auraworld.MasterMotion.enabled())
                            throw new AssertionError("Missing player-facing master rig");
                    });
                    c.waitTicks(9);
                    c.takeScreenshot(TestScreenshotOptions.of("rig_"+portrait).disableCounterPrefix());
                    c.runOnClient(mc -> System.setProperty("wildercord.masterRig","false"));
                }
                server.runOnServer(s -> {
                    var mob = s.overworld().getEntity(id);
                    if (mob != null) mob.discard();
                });
                c.waitTicks(2);
            }
        } finally {
            if (previousRig == null) System.clearProperty("wildercord.masterRig");
            else System.setProperty("wildercord.masterRig",previousRig);
            c.runOnClient(mc -> { if (mc.gui.hud.isHidden()!=hidden) mc.gui.hud.toggle(); });
        }
    }
}
