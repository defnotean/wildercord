package dev.wildercord.ocean;

import dev.wildercord.Wildercord;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Listen to the same production attacks as TrenchGalleryTest. Capture the
 * server's actual jaw and committed water volume alongside each mixer event.
 * Run separately so the base damage fixture still works without audio. */
public final class TrenchHearingTest extends TrenchGalleryTest {
    private record Expected(String key, Vec3 at, int tick) {}
    private final List<Expected> beats = new ArrayList<>();
    private AbyssalHunt dive;
    private boolean vocal, abort;
    private int image;

    @Override protected void record() {
        client.runOnClient(mc -> {
            for (var cue : HuntSound.values()) {
                check(WildercordSounds.kit(cue.key)!=null,"Missing registration "+cue.key);
                var entry = mc.getSoundManager().getSoundEvent(Wildercord.id(cue.key));
                check(entry!=null && entry.getWeight()>0 && entry.getSubtitle()!=null,"Missing voice "+cue.key);
                check(!entry.getSubtitle().getString().startsWith("subtitles."),"Missing subtitle "+cue.key);
            }
        });
        try (var watch = new SoundCheck(client); var film = new StreetSoundRoll(client)) {
            for (var hunt : AbyssalHunt.values()) {
                dive = hunt;
                server(() -> watchPoint(hunt));
                client.waitTicks(7);
                shot("hearing_"+hunt.clip);
                for (boolean hit : List.of(true,false)) {
                    watch.clear();
                    server(() -> { beats.clear(); spawn(hunt,hit); });
                    for (int i=0; !done && i<hunt.duration()+50; i++) listen(watch,film,hit,hunt.clip);
                    until(() -> done,5);
                    client.waitTicks(2);
                    compare(watch,hit);
                    server(this::clear);
                    client.waitTicks(6);
                }
            }
            // Remove the only eligible target between first contact and the
            // next draw. Neither another intake nor a second impact may leak.
            dive = AbyssalHunt.MAELSTROM;
            abort = true;
            watch.clear();
            server(() -> { beats.clear(); spawn(dive,true); });
            for (int i=0; !done && i<105; i++) listen(watch,film,true,"lost_target");
            until(() -> done,5);
            compare(watch,true);
            server(this::clear);
            client.waitTicks(8);
            voice(watch,film);
        }
    }

    private void listen(SoundCheck watch, StreetSoundRoll film, boolean record, String scene) {
        client.waitTicks(1);
        client.runOnClient(mc -> {
            watch.poll(mc);
            if (record && film.enabled()) {
                String name = String.format(Locale.ROOT,"trench_hearing_%04d",image++);
                film.render(mc,name,scene);
            }
        });
        film.throttle();
    }

    @Override protected void verifyTick() {
        if (vocal || done) return;
        if (abort && started && beat==1) {
            check(((ThalassorBoss)actor).getAttackMode()==0,"Hunting a spectator");
            if (++frame>=dive.duration()) done = true;
            return;
        }
        // Super advances to the next volume on the release tick.
        if (started && beat<dive.count() && frame+1==dive.impact(beat)) expect(true,frame+1);
        super.verifyTick();
        if (abort && beat==1) target.setGameMode(GameType.SPECTATOR);
        if (started && !done && beat<dive.count() && frame==HuntSound.drawAt(dive,beat)) expect(false,frame);
    }

    private void expect(boolean release,int age) {
        var cue = HuntSound.forBeat(dive,release);
        var at = cue.source(preview,actor.position().add(0,1.29,0));
        beats.add(new Expected(cue.key,at,age));
    }

    private void compare(SoundCheck watch,boolean hit) {
        var label = dive.clip+(abort?" stopped":hit?" hit":" escape");
        var wanted = beats.stream().map(Expected::key).toList();
        // A breath is legal again during recovery.
        var request = watch.requested().stream().filter(TrenchHearingTest::duringHunt).toList();
        var active = watch.active().stream().filter(c->duringHunt(c.key())).toList();
        var heard = active.stream().map(SoundCheck.Cue::key).toList();
        check(wanted.size()==(abort?2:dive.count()*2),label+" server missed a beat "+wanted);
        check(request.equals(wanted),label+" unexpected dispatch "+request+" expected "+wanted);
        check(heard.equals(wanted),label+" channels "+heard+" expected "+wanted);
        for (int i=0; i<beats.size(); i++) {
            var cue = active.get(i);
            var expected = beats.get(i);
            // Sound packet coordinates are quantized to eighths of a block.
            check(cue.source().distanceTo(expected.at())<.24,label+" displaced "+cue+" vs "+expected);
            if (i%2==1) check(cue.tick()>active.get(i-1).tick(),label+" missing lead "+cue);
            System.out.println("TRENCH "+label+" "+expected+" channel "+cue);
        }
    }

    private static boolean duringHunt(String key) {
        return key.startsWith("thalassor_") && !key.equals(HuntSound.BREATH.key);
    }

    private void voice(SoundCheck watch,StreetSoundRoll film) {
        vocal = true;
        watch.clear();
        server(() -> {
            challenger(origin.add(0,.4,6));
            var boss = OceanEntities.THALASSOR.create(level,EntitySpawnReason.COMMAND);
            check(boss!=null,"No Thalassor");
            actor = boss;
            boss.setArenaCenter(center);
            boss.snapTo(origin.x,origin.y,origin.z,0,0);
            boss.setTarget(target);
            check(level.addFreshEntity(boss),"Voice scene");
            boss.playAmbientSound();
        });
        for (int t=0; t<36; t++) {
            if (t==4) server(() -> actor.setHealth(actor.getMaxHealth()*.5F));
            if (t==11) server(() -> actor.setHealth(actor.getMaxHealth()*.16F));
            if (t==18) server(() -> check(actor.hurtServer(level,level.damageSources().generic(),5),"Injury rejected"));
            if (t==30) server(() -> {
                actor.hurtServer(level,level.damageSources().generic(),actor.getMaxHealth()*3);
                check(!actor.isAlive(),"Death rejected");
            });
            listen(watch,film,true,"voice");
        }
        var played = watch.active().stream().map(SoundCheck.Cue::key).toList();
        var requests = watch.requested();
        int previous = -1;
        for (var cue : List.of(HuntSound.BREATH,HuntSound.CALL,HuntSound.ROAR,HuntSound.HURT,HuntSound.DEATH)) {
            check(played.indexOf(cue.key)>previous,cue+" missing or out of order "+played);
            if (cue!=HuntSound.BREATH)
                check(Collections.frequency(requests,cue.key)==1,"Repeated "+cue+" "+requests);
            previous = played.indexOf(cue.key);
        }
        System.out.println("TRENCH voice "+played);
    }
}
