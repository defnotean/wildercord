package dev.wildercord.cast;

import dev.wildercord.player.Spellbook;
import dev.wildercord.player.Spellbooks;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.spell.ExciseRules;
import dev.wildercord.spell.Feats;
import dev.wildercord.spell.LessonPackRules.Lesson;
import dev.wildercord.spell.MasterStudyRules;
import dev.wildercord.spell.RelayRules;
import dev.wildercord.spell.ReweaveRules;
import dev.wildercord.spell.Runes;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.spell.RelayInputRules.*;

/** Separate paid actions on a disposable arena. The server receives fresh
 * input edges directly. Key binding and storage have their own suites. */
public final class LessonSoundTest extends BuildingGallery {
    private ServerPlayer caster;
    private Mob witness;
    private TrainingDummy dummy;
    private SoundCheck watch;
    private StreetSoundRoll film;
    private String label;
    private int frame;
    private long nonce;

    @Override protected void record() {
        square("lesson_sounds",15);
        world.getServer().runCommand("difficulty normal");
        server(() -> {
            caster=level.getServer().getPlayerList().getPlayers().getFirst();
            RelayCircleTest.prepare(caster,Runes.HARM);
        });
        client.waitTicks(25);
        client.takeScreenshot(TestScreenshotOptions.of("lesson_listener").disableCounterPrefix());
        try (var check=new SoundCheck(client); var camera=new StreetSoundRoll(client)) {
            watch=check;
            film=camera;
            gate();
            lifeline(false);
            lifeline(true);
            conduit();
            reweave();
            relay(true);
            relay(false);
            excise(true);
            excise(false);
        }
    }

    private void equip(String id,List<String> row,String feat,String study) {
        label=id;
        server(() -> {
            if (witness!=null) { witness.discard(); witness=null; }
            if (dummy!=null) { dummy.discard(); dummy=null; }
            LessonPackCasting.retire(caster);
            ReweaveFields.cancel(caster);
            RelayCircleTest.reset(caster,Runes.HARM);
            caster.setAttached(WildercordAttachments.CIRCLES,18);
            caster.setAttached(WildercordAttachments.GRIMOIRE,List.of("feat:"+feat,study));
            Spellbooks.set(caster,new Spellbook(row,List.of(row),0,true));
            Spellbooks.setMana(caster,200);
            RelayCircleTest.aim(caster,new Vec3(.5,149.97,3.5));
        });
        client.waitTicks(8);
        watch.clear();
    }

    private void waitForSound(int ticks) {
        for (int i=0;i<ticks;i++) {
            client.waitTicks(1);
            client.runOnClient(mc -> {
                watch.poll(mc);
                if (film.enabled()) film.render(mc,String.format(Locale.ROOT,"lessons_%04d",frame++),label);
            });
            film.throttle();
        }
    }

    private void verify(String forbidden,String... ordered) {
        var attempted=watch.requested();
        var heard=watch.active().stream().map(SoundCheck.Cue::key).toList();
        System.out.println("LESSON "+label+" channels "+heard+" requested "+attempted);
        if (forbidden!=null) check(!attempted.contains("matter_"+forbidden),label+" spurious "+forbidden);
        int last=-1;
        for (String name : ordered) {
            int index=heard.indexOf("matter_"+name);
            check(index>last,label+" missing or out of order "+name+" "+heard);
            last=index;
        }
        check(Collections.frequency(attempted,"matter_"+ordered[0])==1,label+" opening played twice "+attempted);
        check(!attempted.contains("minecraft:block.amethyst_block.chime"),label+" stock duplicate");
    }

    private void tap() {
        LessonPackCasting.input(caster,UP,0,++nonce);
        LessonPackCasting.input(caster,DOWN,0,++nonce);
    }

    private void place(Lesson lesson) {
        caster.setAttached(LessonPackState.rest(lesson),0L);
        tap();
        check(LessonPackCasting.standing(caster,lesson),label+" not placed "+LessonPackCasting.lastRefusal(caster));
    }

    private void gate() {
        var kind=Lesson.TOLLGATE;
        equip("gate",kind.ids,kind.feat,kind.study);
        server(() -> place(kind));
        waitForSound(7);
        server(() -> {
            var at=caster.getAttached(LessonPackState.VIEW).at();
            witness=EntityTypes.VINDICATOR.create(level,EntitySpawnReason.COMMAND);
            witness.setNoAi(true);
            witness.addTag("wildercord.rolled");
            witness.snapTo(at.x,at.y,at.z,0,0);
            level.addFreshEntity(witness);
        });
        waitForSound(7);
        server(() -> check(witness.hasEffect(MobEffects.SLOWNESS),"Gate never tolled"));
        verify(null,"knock","gong");
    }

    private void lifeline(boolean cancel) {
        var kind=Lesson.LIFELINE;
        equip(cancel?"line_lifted":"line_reeled",kind.ids,kind.feat,kind.study);
        server(() -> {
            var ally=EntityTypes.WOLF.create(level,EntitySpawnReason.MOB_SUMMONED);
            ally.tame(caster);
            ally.setNoAi(true);
            ally.snapTo(.5,150,6.5,0,0);
            level.addFreshEntity(ally);
            witness=ally;
            RelayCircleTest.aim(caster,ally.getBoundingBox().getCenter());
            place(kind);
        });
        waitForSound(cancel?8:23);
        server(() -> {
            if (cancel) LessonPackCasting.input(caster,CANCEL,0,++nonce);
            else tap();
            check(!LessonPackCasting.standing(caster,kind),label+" still threaded");
            check((caster.distanceTo(witness)>3)==cancel,label+" unexpected location");
        });
        waitForSound(8);
        verify(cancel?"breath":"stop","latch",cancel?"stop":"breath");
    }

    private void conduit() {
        var kind=Lesson.CONDUIT;
        equip("rod",kind.ids,kind.feat,kind.study);
        server(() -> place(kind));
        waitForSound(8);
        server(this::tap);
        waitForSound(3);
        server(() -> {
            check(LessonPackCasting.sparking(caster),"No spark");
            LessonPackCasting.cancelSpark(caster);
            LessonPackCasting.cancelSpark(caster);
        });
        waitForSound(8);
        verify("clear","chime","static","arc");
        watch.clear();
        server(this::tap);
        waitForSound(14);
        server(() -> check(!LessonPackCasting.standing(caster,kind) && caster.getZ()>2,"No arrival"));
        verify("arc","static","clear");
    }

    private void dummy() {
        dummy=new TrainingDummy(WildercordEntities.TRAINING_DUMMY,level);
        dummy.snapTo(.5,150,6.5,180,0);
        dummy.setNoGravity(true);
        level.addFreshEntity(dummy);
    }

    private void reweave() {
        equip("rewrite",ReweaveRules.IDS,Feats.TIDE_SCRIBE,MasterStudyRules.REWEAVE);
        server(() -> {
            dummy();
            ReweaveFields.input(caster,DOWN,0,++nonce);
            check(caster.getAttached(ReweaveState.VIEW).phase()==ReweaveState.DISC,"No disc");
        });
        waitForSound(5);
        server(() -> {
            RelayCircleTest.aim(caster,dummy.getBoundingBox().getCenter());
            ReweaveFields.input(caster,UP,0,++nonce);
            ReweaveFields.input(caster,DOWN,0,++nonce);
            check(caster.getAttached(ReweaveState.VIEW).phase()==ReweaveState.WARNING,"No rewrite");
        });
        waitForSound(30);
        server(() -> check(dummy.hitSequence()==1,"Expected one rewritten beat"));
        verify(null,"spring","shimmer","glint");
    }

    private void relay(boolean cancel) {
        equip(cancel?"relay_stopped":"relay_sent",List.of(RelayRules.ID,Runes.FROST.id()),Feats.ARCHIVIST,MasterStudyRules.RELAY);
        server(() -> {
            dummy();
            RelayCircleTest.directDown(caster);
            check(RelayCircles.pending(caster),"No relay");
        });
        waitForSound(8);
        server(() -> {
            RelayCircleTest.aim(caster,dummy.getBoundingBox().getCenter());
            RelayCircleTest.directDown(caster);
            check(RelayCircles.committed(caster),"No relay warning");
        });
        waitForSound(2);
        if (cancel) server(() -> check(RelayCircles.interrupt(caster),"Lost interrupt"));
        waitForSound(16);
        server(() -> check(dummy.hitSequence()==(cancel?0:1),label+" wrong impacts "+dummy.hitSequence()));
        verify(cancel?"crunch":"breath","arc","rime",cancel?"breath":"crunch");
    }

    private void excise(boolean cancel) {
        equip(cancel?"cut_released":"cut_held",ExciseRules.IDS,Feats.ROOT_GUARDIAN,MasterStudyRules.EXCISE);
        server(() -> {
            dummy();
            witness=EntityTypes.WITCH.create(level,EntitySpawnReason.COMMAND);
            witness.setNoAi(true);
            witness.addTag("wildercord.rolled");
            witness.snapTo(8.5,150,6.5,90,0);
            witness.setTarget(dummy);
            level.addFreshEntity(witness);
            var delta=dummy.position().subtract(witness.getEyePosition());
            witness.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
            witness.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));
            Runebound.cast(level,witness,List.of(Runes.ZONE,Runes.VENOM),1);
            var emitter=NativeZoneEmitters.snapshot().stream().filter(e->e.cast.caster==witness).findFirst().orElseThrow();
            RelayCircleTest.aim(caster,emitter.core);
            check(NativeZoneEmitters.select(caster)==emitter,"Cannot aim at the Zone");
        });
        waitForSound(5);
        watch.clear();
        server(() -> {
            caster.setAttached(ExciseState.REST,0L);
            ExciseCasting.input(caster,UP,0,++nonce);
            ExciseCasting.input(caster,DOWN,0,++nonce);
            check(ExciseCasting.pending(caster),"Did not commit "+label);
        });
        waitForSound(6);
        if (cancel) server(() -> ExciseCasting.input(caster,UP,0,++nonce));
        waitForSound(cancel?5:14);
        server(() -> check(caster.getAttached(ExciseState.VIEW).phase()==(cancel?ExciseState.CANCELLED:ExciseState.CUT),
            "Wrong Excise status "+label));
        verify(cancel?"switch":"stop","vine",cancel?"stop":"switch");
        waitForSound(14);
    }
}
