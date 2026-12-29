package dev.wildercord.aura;

import dev.wildercord.cast.Cast;
import dev.wildercord.cast.SecretSpells;
import dev.wildercord.cast.feel.RuneSound;
import dev.wildercord.player.Heart;
import dev.wildercord.spell.Runes;
import dev.wildercord.spell.Secrets;
import dev.wildercord.spell.SpellCompiler;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Call the actual secret and carried-slash dispatchers. This exercises
 * timing, delivery and sound, not unlocking, payment or key bindings. */
public final class SecretSoundTest extends BuildingGallery {
    private ServerPlayer player;
    private Mob actor;
    private SoundCheck watch;
    private StreetSoundRoll film;
    private int frame;

    @Override protected void record() {
        square("secret_hand",18);
        time(13200);
        view("from_hand",0,1.62,5,0,.15,-1);
        server(() -> {
            player = level.getServer().getPlayerList().getPlayers().getFirst();
            player.setGameMode(GameType.SURVIVAL);
        });
        world.getServer().runCommand("difficulty normal");
        client.waitTicks(10);
        try (var channels = new SoundCheck(client); var camera = new StreetSoundRoll(client)) {
            watch=channels;
            film=camera;
            for (var secret : Secrets.ALL) exercise(secret);
            setup();
            server(() -> SecretSpells.cast(new Cast(player),Secrets.TEMPEST_STEP));
            listen(12,"no_path");
            verify("no_path","matter_notch");
            check(!watch.requested().contains("matter_short"),"Tempest fired with no target");
            setup();
            server(() -> {
                var runes=List.of(Runes.SELF,Runes.HEAL,Runes.BOLT,Runes.FROST);
                var root=SpellCompiler.compile(runes).root();
                var cast=new Cast(player,1,Heart.Bonuses.NONE,false,null,new Cast.Info(root,runes.size(),"",runes));
                var held=new Spellblade.Held(cast,root,level.getGameTime()+80,0x9fe4ff,c->{});
                AuraSlash.fly(player,4,false,1,1,0,held);
            });
            listen(25,"spellblade");
            verify("spellblade","matter_crunch","aura_slash");
            check(!watch.requested().contains("aura_spellblade"),"Draw replayed on release");
        }
    }

    private void setup() {
        server(() -> {
            if (actor!=null) { actor.discard(); actor=null; }
            player.teleportTo(level,.5,169,5.5,Set.of(),180,13,false);
            player.setDeltaMovement(Vec3.ZERO);
            player.setHealth(player.getMaxHealth());
        });
        client.waitTicks(8);
        watch.clear();
    }

    private void exercise(Secrets.Secret secret) {
        setup();
        String id=secret.id();
        server(() -> {
            actor=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            actor.addTag("wildercord.rolled");
            actor.setNoAi(true);
            actor.snapTo(.5,169,.5,0,0);
            check(level.addFreshEntity(actor),id+" target");
            SecretSpells.cast(new Cast(secret==Secrets.REBIRTH ? actor : player),secret);
        });
        if (secret==Secrets.REBIRTH) {
            listen(12,id);
            server(() -> {
                actor.hurtServer(level,level.damageSources().generic(),actor.getMaxHealth()*3);
                check(actor.isAlive() && actor.getHealth()==actor.getMaxHealth(),"Rebirth failed");
            });
        }
        listen(switch (id) {
            case "petal_storm" -> 166;
            case "sunfall" -> 115;
            case "zero_hour","singularity" -> 92;
            case "starlight_cascade" -> 74;
            default -> 32;
        },id);
        String release=RuneSound.held(secret.runes().stream().map(r->r.id()).toList()).at(RuneSound.Stage.RELEASE);
        String response=switch (id) {
            case "glacial_lance" -> "matter_short";
            case "sunfall","singularity" -> "matter_slam";
            case "horizon_cut" -> "wind_slash";
            case "petal_storm" -> "life_petals";
            case "tempest_step" -> "storm_zap";
            case "zero_hour" -> "time_stop";
            case "rebirth" -> "matter_heart";
            case "tectonic_rise" -> "matter_fracture";
            case "starlight_cascade" -> "arcane_starfall";
            default -> throw new AssertionError("Add a response check for "+id);
        };
        verify(id,release,response);
        if (secret.id().equals("glacial_lance"))
            check(Collections.frequency(watch.requested(), "matter_shelf")==1,
                    "Frozen target must have one audible ice crack " + watch.requested());
    }

    private void listen(int count,String id) {
        for (int i=0;i<count;i++) {
            client.waitTicks(1);
            client.runOnClient(mc -> {
                watch.poll(mc);
                if (film.enabled()) film.render(mc,String.format(Locale.ROOT,"secrets_%04d",frame++),id);
            });
            film.throttle();
            if (!film.enabled() && i==6)
                client.takeScreenshot(TestScreenshotOptions.of("secret_"+id+"_"+count).disableCounterPrefix());
        }
    }

    private void verify(String id,String lead,String... responses) {
        var attempted=watch.requested();
        var heard=watch.active().stream().map(SoundCheck.Cue::key).toList();
        System.out.println("SECRET "+id+" active "+heard+" requested "+attempted);
        check(Collections.frequency(attempted,lead)==1 && heard.contains(lead),id+" expected one "+lead+" "+heard);
        for (var response : responses) check(heard.contains(response),id+" missing "+response+" "+heard);
        for (String stray : List.of("minecraft:item.trident.throw","minecraft:block.beacon.activate",
                "minecraft:entity.warden.sonic_charge","minecraft:entity.warden.sonic_boom",
                "minecraft:block.amethyst_block.resonate","minecraft:item.mace.smash_ground"))
            check(!attempted.contains(stray),id+" stock layer "+stray);
    }
}
