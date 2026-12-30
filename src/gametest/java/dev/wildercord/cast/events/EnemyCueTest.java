package dev.wildercord.cast.events;

import dev.wildercord.cast.CastLock;
import dev.wildercord.cast.RuneBolt;
import dev.wildercord.cast.Runebound;
import dev.wildercord.cast.feel.MaterialSound;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.spell.Runes;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;

/** A server combatant faces a live fire or Blackflame cast. A second, nearby
 * client listener must receive one warning and just the outcome that happened. */
public final class EnemyCueTest extends CombatGallery {
    private enum Outcome { RELEASE, INTERRUPT, COVER }
    private Outcome outcome;
    private String label;
    private boolean leader;
    private volatile long began;
    private int warning, frame;
    private volatile boolean done;
    private boolean fired;

    @Override protected void record() {
        server(() -> camera(-2.9, .45, 4.3, 0, 1.1, 1.3));
        client.waitTicks(12);
        shot("enemy_listener");
        try (var watch = new SoundCheck(client); var film = new StreetSoundRoll(client)) {
            for (boolean herald : List.of(false,true)) {
                for (var end : Outcome.values()) {
                    leader = herald;
                    outcome = end;
                    label = (herald ? "herald_" : "adept_") + end;
                    watch.clear();
                    server(this::enter);
                    for (int i=0; !done && i<165; i++) {
                        client.waitTicks(1);
                        client.runOnClient(mc -> {
                            watch.poll(mc);
                            if (began >= 0 && film.enabled()) {
                                String name = String.format(Locale.ROOT, "intent_%04d", frame++);
                                film.render(mc, name, label);
                            }
                        });
                        film.throttle();
                    }
                    until(() -> done, 4);
                    client.waitTicks(2);
                    verify(watch);
                    server(() -> { wall(false); clear(); });
                    client.waitTicks(8);
                }
            }
            // Isolate the unvoiced custom-spell fallback from the six live
            // casts above. Preserve the normal server mixer and listener.
            watch.clear();
            var foreign = List.of("other:unknown", "wildercord:fire");
            for (boolean broken : List.of(false,true)) {
                server(() -> {
                    check(!MaterialSound.intent(level,origin,List.of(),broken),"empty recipe");
                    for(int i=0;i<2;i++)
                        check(MaterialSound.intent(level,origin,foreign,broken),"missing cord");
                });
                for(int i=0;i<8;i++){
                    client.waitTicks(1);
                    client.runOnClient(mc -> watch.poll(mc));
                }
            }
            var pair=watch.active().stream().filter(a->a.key().startsWith("matter_")).toList();
            check(pair.stream().map(SoundCheck.Cue::key).toList().equals(List.of("matter_cinch","matter_unravel"))
                    && pair.stream().allMatch(a->a.source().distanceTo(origin)<.224),"custom cord "+pair);
            System.out.println("ENEMY CHANNELS unscored "+pair);
        }
    }

    private void enter() {
        done = fired = false;
        began = -1;
        challenger(origin.add(0,0,5.12));
        if (leader) actor = EventActors.make(level,EventLeader.HERALD,false);
        else {
            actor = EntityTypes.VINDICATOR.create(level,EntitySpawnReason.COMMAND);
            actor.setNoAi(true);
            Runebound.bind(actor,List.of(Runes.BOLT,Runes.FIRE),true);
        }
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);
        actor.setYHeadRot(0);
        actor.setOnGround(true);
        actor.setPersistenceRequired();
        check(level.addFreshEntity(actor),label+" spawn");
        actor.setTarget(target);
        if (!leader) return;
        var role = EventLeader.HERALD;
        int id = 1;
        while (id <= role.count() && !role.move(id).rune()) id++;
        check(id <= role.count(),"No Herald Cord");
        warning = role.move(id).warning();
        began = level.getGameTime();
        EventDuel.of(actor).begin(level,id,target);
        check(Runebound.casting(actor),label+" never committed");
    }

    private void wall(boolean up) {
        for (int x=-1; x<=1; x++) for (int y=0; y<4; y++)
            level.setBlockAndUpdate(center.offset(x,y,3),
                (up ? Blocks.POLISHED_BASALT : Blocks.AIR).defaultBlockState());
    }

    @Override protected void verifyTick() {
        if (done) return;
        if (began < 0) {
            if (!Runebound.casting(actor)) return;
            began = level.getGameTime();
            warning = (int)(actor.getAttached(WildercordAttachments.RUNE_MARKS).castAt() - began);
            check(warning > 7,label+" missing clock");
        }
        int age = (int)(level.getGameTime() - began);
        if (age == warning - 7) {
            check(Runebound.casting(actor),label+" dropped early");
            if (outcome == Outcome.COVER) wall(true);
            if (outcome == Outcome.INTERRUPT) {
                CastLock.interrupt(actor,36);
                check(!Runebound.casting(actor) && !Runebound.interrupt(actor),label+" still preparing");
            }
        }
        var bolts = level.getEntitiesOfClass(RuneBolt.class,actor.getBoundingBox().inflate(12),b->b.getOwner()==actor);
        if (!bolts.isEmpty()) {
            check(!fired && age == warning && outcome == Outcome.RELEASE,label+" projectile on tick "+age);
            fired = true;
            for (var bolt : bolts) bolt.discard();
        }
        if (age < warning + 6) return;
        check(fired == (outcome == Outcome.RELEASE) && !Runebound.casting(actor),label+" outcome");
        check(target.getHealth()==HEALTH,label+" unexpected damage");
        done = true;
    }

    private void verify(SoundCheck watch) {
        String opening = leader ? "matter_vacuum" : "matter_light";
        String last = outcome == Outcome.RELEASE ? "matter_flare" : "matter_wick";
        var played = watch.active();
        var attempts = watch.requested();
        var keys = played.stream().map(SoundCheck.Cue::key).toList();
        System.out.println("ENEMY CHANNELS "+label+" "+keys+" requested "+attempts);
        for (String cue : List.of(opening,last)) {
            check(Collections.frequency(attempts,cue)==1,label+" duplicate or absent "+cue+" "+attempts);
            check(keys.contains(cue),label+" no channel "+cue+" "+keys);
        }
        var cue = played.get(keys.indexOf(opening));
        check(cue.source().distanceTo(origin.add(0,1,.9))<1.1 && Math.abs(cue.source().x-origin.x)>.3,
            label+" expected off-centre hand "+cue);
        check(keys.indexOf(opening)<keys.indexOf(last),label+" outcome before warning");
        for (String wrong : List.of(outcome == Outcome.RELEASE ? "matter_wick" : "matter_flare",
                "minecraft:entity.evoker.prepare_attack", "minecraft:block.amethyst_block.resonate",
                "minecraft:block.bell.use"))
            check(!attempts.contains(wrong),label+" spurious "+wrong+" "+attempts);
    }
}
