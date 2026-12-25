package dev.wildercord.client.fx;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Cast;
import dev.wildercord.cast.CastEngine;
import dev.wildercord.cast.RuneBolt;
import dev.wildercord.cast.WildercordEntities;
import dev.wildercord.content.SpellCircleOption;
import dev.wildercord.presentation.RuneMotion;
import dev.wildercord.presentation.RuneStroke;
import dev.wildercord.spell.RuneColors;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.RuneFamily;
import dev.wildercord.spell.Runes;
import dev.wildercord.spell.SpellCompiler;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.phys.Vec3;

/** Extract every rune in the Minecraft client, pose each release for review,
 * then run live projectiles in the integrated server. The staged render
 * sweep is not intended to prove all spell combinations or mechanics. */
public final class InscriptionGalleryTest implements FabricClientGameTest {
    private static final class Quads extends QuadParticleRenderState {
        private final RuneFigure figure;
        private int count, leads, fragments;
        Quads(RuneFigure figure) { this.figure = figure; }

        @Override public void add(SingleQuadParticle.Layer layer, float x, float y, float z,
                float qx, float qy, float qz, float qw, float size,
                float u0, float u1, float v0, float v1, int argb, int light) {
            if (!Float.isFinite(x+y+z+qx+qy+qz+qw+size) || size<=0) throw new AssertionError("Bad quad");
            if (matches(figure.lead(),u0,u1,v0,v1)) leads++;
            if (matches(figure.fragment(),u0,u1,v0,v1)) fragments++;
            count++;
            super.add(layer,x,y,z,qx,qy,qz,qw,size,u0,u1,v0,v1,argb,light);
        }

        private static boolean matches(TextureAtlasSprite sprite, float u0, float u1, float v0, float v1) {
            return sprite.getU0()==u0 && sprite.getU1()==u1 && sprite.getV0()==v0 && sprite.getV1()==v1;
        }

        void check(String id) {
            if (isEmpty() || leads<1 || fragments<1 || count>1024)
                throw new AssertionError(id + " quads=" + count + " lead=" + leads + " fragments=" + fragments);
        }
    }

    private static RuneBolt moving(Minecraft mc, RuneDef rune) {
        var bolt = new RuneBolt(WildercordEntities.RUNE_BOLT,mc.level);
        bolt.snapTo(0,185.62,5,0,0);
        bolt.setDeltaMovement(.38,.13,.5);
        bolt.setOwner(mc.player);
        bolt.getEntityData().set(RuneBolt.DATA_COLOR, RuneColors.of(rune));
        bolt.getEntityData().set(RuneBolt.DATA_EFFECTS, rune.id());
        return bolt;
    }

    private static void checkAll(Minecraft mc, List<RuneDef> runes) {
        var camera = mc.gameRenderer.mainCamera();
        var atlas = mc.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
        int bolts = 0;
        if (runes.size()!=RuneStroke.count() || runes.size()!=RuneMotion.size())
            throw new AssertionError("Registry mismatch " + runes.size());
        for (var rune : runes) {
            var figure = RuneFigure.find(rune.id());
            if (figure==null || figure.lead()==atlas.missingSprite() || figure.fragment()==atlas.missingSprite()
                    || atlas.getSprite(Wildercord.id("circle/"+rune.path()+"_mark")) == atlas.missingSprite())
                throw new AssertionError(rune.id());
            for (boolean release : List.of(false,true)) {
                var option = SpellCircleOption.trace(rune.id(),RuneColors.of(rune),.58F,release);
                var particle = new SpellCircleParticle(mc.level,0,185.62,5,option);
                for (int i=0; i<4; i++) particle.tick();
                var state = new Quads(figure);
                particle.extract(state,camera,.5F);
                state.check(rune.id() + (release ? " release" : " cast"));
            }
            if (rune.family()==RuneFamily.EFFECT) {
                var comet = new BoltComets.Comet(mc.level, moving(mc,rune));
                for (int i=0; i<3; i++) comet.tick();
                var state = new Quads(figure);
                comet.extract(state,camera,.5F);
                state.check(rune.id() + " flight");
                bolts++;
            }
        }
        Wildercord.LOGGER.info("INSCRIPTION_SWEEP runes={} flights={} atlas=ok actualUV=ok",runes.size(),bolts);
    }

    // Pin only the gallery's age. The regular renderer and atlas do all the drawing.
    private static final class Still extends SpellCircleParticle {
        Still(Minecraft mc, RuneDef rune, double x, double y, float size, boolean release, int frame) {
            super(mc.level,x,y,5,SpellCircleOption.trace(rune.id(),RuneColors.of(rune),size,release));
            this.age = frame;
        }
        @Override public void tick() {}
        @Override public void extract(QuadParticleRenderState state, net.minecraft.client.Camera camera, float partial) {
            super.extract(state,camera,.5F);
        }
    }

    private static void panel(ClientGameTestContext c, List<RuneDef> list,
                              String name, int columns, boolean release, int frame) {
        var posed = new ArrayList<Still>();
        c.runOnClient(mc -> {
            int i = 0;
            for (var rune : list) {
                double spacing = columns==5 ? 2.18 : 1.93;
                double x = ((columns-1)/2.0 - i%columns) * spacing;
                double y = 185.52 + ((columns==5 ? .5 : 1) - i/columns) * (columns==5 ? 2.9 : 2.12);
                var particle = new Still(mc,rune,x,y,columns==5?.59F:.43F,release,frame);
                mc.particleEngine.add(particle);
                posed.add(particle);
                i++;
            }
        });
        c.waitTicks(4);
        c.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
        c.runOnClient(mc -> posed.forEach(Still::remove));
    }

    private static void flights(ClientGameTestContext c,
                                net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext world) {
        var server = world.getServer();
        c.runOnClient(mc -> {
            if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
        server.runCommand("fill -3 182 19 3 189 19 minecraft:deepslate_bricks");
        server.runCommand("setblock 0 185 18 minecraft:sea_lantern");
        server.runCommand("setblock 0 185 17 minecraft:target");
        c.waitTicks(12);
        for (var group : List.of(List.of(Runes.SELF,Runes.HEAL), List.of(Runes.BOLT,Runes.FIRE,Runes.AMPLIFY,Runes.FROST))) {
            server.runOnServer(s -> {
                var player = s.getPlayerList().getPlayers().getFirst();
                var root = SpellCompiler.compile(group).root();
                var cast = new Cast(player,1,dev.wildercord.player.Heart.Bonuses.NONE,false,null,
                    new Cast.Info(root,group.size(),"",group));
                dev.wildercord.cast.FormationVfx.send(cast,group);
            });
            c.waitTicks(5);
            c.takeScreenshot(TestScreenshotOptions.of("aim_"+group.getFirst().path()).disableCounterPrefix());
            c.waitTicks(25);
        }
        c.runOnClient(mc -> { if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
        server.runCommand("fill -3 182 17 3 189 19 minecraft:air");
        c.waitTicks(10);
        server.runOnServer(s -> {
            var player = s.getPlayerList().getPlayers().getFirst();
            CastEngine.cast(player, SpellCompiler.compile(List.of(Runes.BOLT,Runes.FROST)).root());
        });
        boolean observed = false;
        for (int i=0; i<25 && !observed; i++) {
            c.waitTicks(1);
            observed = c.computeOnClient(mc -> {
                for (var e : mc.level.entitiesForRendering()) {
                    if (e instanceof RuneBolt bolt && bolt.getOwner()==mc.player &&
                            bolt.getEntityData().get(RuneBolt.DATA_EFFECTS).equals(Runes.FROST.id())) return true;
                }
                return false;
            });
        }
        if (!observed) throw new AssertionError("No tracked Frost bolt after CastEngine release");
        c.waitTicks(3);
        c.takeScreenshot(TestScreenshotOptions.of("bolt_frost_live").disableCounterPrefix());
        c.waitTicks(30);

        var volley = List.of("fire","frost","lightning","push","heal","rend","haste","blink","harm","venom");
        server.runOnServer(s -> {
            var player = s.getPlayerList().getPlayers().getFirst();
            int i=0;
            for (var name : volley) {
                var rune = Runes.get("wildercord:"+name).orElseThrow();
                var group = SpellCompiler.compile(List.of(Runes.BOLT,rune)).root().groups.getFirst();
                var origin = new Vec3((2-i%5)*2.4,187.12-i/5*3.0,21);
                var bolt = RuneBolt.launch(new Cast(player),group,null,origin,new Vec3(0,0,-1),false);
                if (bolt==null || !rune.id().equals(bolt.getEntityData().get(RuneBolt.DATA_EFFECTS)))
                    throw new AssertionError(name);
                i++;
            }
        });
        c.waitTicks(9);
        c.takeScreenshot(TestScreenshotOptions.of("bolt_volley_live").disableCounterPrefix());
    }

    @Override public void runTest(ClientGameTestContext c) {
        var own = MagicQuality.own;
        var others = MagicQuality.others;
        var reduced = MagicQuality.reducedFlash;
        try (var world = c.worldBuilder().create()) {
            c.waitTicks(35);
            var server = world.getServer();
            server.runCommand("gamerule spawn_mobs false");
            server.runCommand("fill -10 183 -8 10 183 0 minecraft:barrier");
            server.runCommand("fill -32 166 26 32 205 26 minecraft:black_concrete");
            server.runCommand("tp @a 0.0 184 0.0 0 0");
            server.runCommand("time set midnight");
            var runes = Runes.all().stream().filter(r -> r.id().startsWith("wildercord:"))
                .sorted(Comparator.comparing(RuneDef::path)).toList();
            c.waitTicks(25);
            boolean hidden = c.computeOnClient(mc -> mc.gui.hud.isHidden());
            try {
                c.runOnClient(mc -> {
                    if (!hidden) mc.gui.hud.toggle();
                    mc.getWindow().setWindowed(1600,900);
                    mc.resizeGui();
                    mc.gui.toastManager().clear();
                    MagicQuality.own = MagicQuality.others = MagicQuality.Level.BALANCED;
                    MagicQuality.reducedFlash = false;
                    checkAll(mc,runes);
                });
                c.waitTicks(8);
                var examples = List.of("fire","frost","lightning","heal","rewind","shield","rend","haste","blink","push")
                    .stream().map(name -> Runes.get("wildercord:"+name).orElseThrow()).toList();
                panel(c,examples,"inscription_draw",5,false,3);
                panel(c,examples,"inscription_gallery",5,true,4);
                panel(c,examples,"inscription_settle",5,true,7);
                c.runOnClient(mc -> MagicQuality.reducedFlash = true);
                panel(c,examples,"inscription_reduced",5,true,4);
                c.runOnClient(mc -> MagicQuality.reducedFlash = false);
                for (int start=0; start<runes.size(); start+=18) {
                    panel(c, runes.subList(start, Math.min(start+18,runes.size())),
                        String.format(Locale.ROOT,"release_%02d",1+start/18),6,true,4);
                }
                flights(c,world);
            } finally {
                c.runOnClient(mc -> {
                    MagicQuality.own=own;
                    MagicQuality.others=others;
                    MagicQuality.reducedFlash=reduced;
                    if (mc.gui.hud.isHidden()!=hidden) mc.gui.hud.toggle();
                });
            }
        }
    }
}
