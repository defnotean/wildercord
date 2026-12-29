package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.MastersRules.Move;
import static dev.wildercord.aura.world.SignatureSound.Accent;

/** Twelve signature executors and a broken ice chain. The local listener
 * is a real spectator. The challenger is a server FakePlayer. Compare the
 * active channels with the locations shown before the target steps away. */
public final class SignatureHearingTest extends CombatGallery {
    private record Note(String key,Vec3 at,int age) {}
    private final List<Note> expected=new ArrayList<>();
    private static final Vec3 FORWARD=new Vec3(0,0,1);
    private volatile long began=-1;
    private volatile boolean done;
    private SwordMaster master;
    private Move kind;
    private String method,scene;
    private Vec3 entry,impact;
    private int school,last,image,beat;
    private float health;
    private boolean abort;

    @Override protected void record() {
        server(() -> camera(-3.65,.88,7.25,0,1.1,3.1));
        client.waitTicks(7);
        shot("signature_hearing");
        try(var rig=new MasterLens(client);var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            int total=0;
            for(int n=0;n<MastersRules.SCHOOLS;n++) {
                if(n==MastersRules.GALE || MethodsBMasters.owns(n)) continue;
                listen(watch,film,n,false);
                total++;
            }
            check(total==12,"incomplete second phrase coverage "+total);
            listen(watch,film,MastersRules.RIME,true);
            System.out.println("Signature channels: twelve admitted specials and an interrupted ice chain");
        }
    }

    private void enroll(int index,boolean interrupted) {
        school=index;
        method=MastersRules.schoolId(school);
        abort=interrupted;
        kind=school==MastersRules.EMBER?Move.KILN_RING:school==MastersRules.STONE?Move.STONE_FAULT_MARCH:
            ElementalMasters.owns(school)?ElementalMasters.signatureMove(school):
            MastersPackB.owns(school)?MastersPackB.signature(school):MethodsAMasters.signature(school);
        scene=kind.name().toLowerCase(Locale.ROOT)+(abort?"_stopped":"");
        began=-1;
        done=false;
        expected.clear();
        challenger(origin.add(0,0,4));
        master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        check(master!=null,scene+" missing master");
        actor=master;
        master.setDiscipline(school);
        master.snapTo(origin.x,origin.y,origin.z,0,0);
        level.addFreshEntity(master);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        check(SwordMaster.ready(target)==1,scene+" trial refused");
        master.setTarget(target);
    }

    private void start() {
        master.snapTo(origin.x,origin.y,origin.z,0,0);
        master.setDeltaMovement(0,-.0784,0);
        entry=origin.add(0,0,MastersPackB.owns(school)?2.31:3.86);
        moveTarget(entry);
        target.setHealth(HEALTH);
        health=HEALTH;
        began=level.getGameTime();
        check(master.beginSignatureForTest(level,target,began),scene+" admission failed");
        check(master.attackAnimation()==kind.ordinal()+1,scene+" wrong attack");
        expected.add(new Note(AuraFx.family(method).art(),origin.add(0,1.06,0),0));
        last=switch(kind) {
            case RIME_LATTICE -> RimeLatticeRules.freezeAt(RimeLatticeRules.PULSES-1);
            case THUNDER_CHAIN -> ThunderChainRules.strikeAt(ThunderChainRules.RODS-1);
            case STONE_FAULT_MARCH -> StoneMarchRules.THIRD;
            default -> kind.tell;
        };
        beat=0;
        if(physical()) arm();
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int index,boolean interrupted) {
        server(() -> enroll(index,interrupted));
        until(() -> master.started() && master.onGround(),80);
        client.waitTicks(2);
        watch.clear();
        server(this::start);
        for(int tick=0;!done && tick<last+22;tick++) {
            client.waitTicks(1);
            client.runOnClient(mc -> {
                watch.poll(mc);
                if(film.enabled())
                    film.render(mc,String.format(Locale.ROOT,"signature_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(() -> done,5);
        client.waitTicks(2);
        compare(watch);
        server(() -> { began=-1; clear(); });
        client.waitTicks(5);
    }

    private boolean physical() { return kind==Move.CRIMSON_FRENZY || kind==Move.HOURGLASS_REWIND; }

    private void arm() {
        int tick=kind==Move.CRIMSON_FRENZY?CrimsonFrenzyRules.BEATS[beat]:
            beat==0?HourglassRewindRules.STRIKE:HourglassRewindRules.REPLAY;
        check(master.edgeTick()==tick,scene+" missing committed blade "+tick);
        var sweep=master.steel();
        check(sweep!=null,scene+" steel unavailable during warning");
        var path=MasterSound.path(SwordMesh.SCHOOL.get(method),sweep,master.position());
        var peak=MasterSound.fastest(path);
        check(peak!=null,scene+" stationary steel");
        impact=peak.at();
        var hint=kind==Move.HOURGLASS_REWIND?FenceSound.Cut.THRUST:switch(beat) {
            case 0 -> FenceSound.Cut.RISE;
            case 1 -> FenceSound.Cut.CUT;
            case 2 -> FenceSound.Cut.THRUST;
            default -> FenceSound.Cut.SWING;
        };
        var cut=MasterSound.edge(hint,peak,path,master.edgeYaw(),SchoolCadence.of(method).pitch);
        String cue=beat%2==0?AuraFx.family(method).swing():cut.event;
        expected.add(new Note(cue,impact,tick));
    }

    private void blade(int age) {
        if(kind==Move.HOURGLASS_REWIND && age==HourglassRewindRules.REPLAY-HourglassRewindRules.LOCK)
            expected.add(expected.size()-1,new Note(Accent.REWIND.key(),origin.add(0,1.15,.57),age));
        int due=kind==Move.CRIMSON_FRENZY?CrimsonFrenzyRules.BEATS[beat]:
            beat==0?HourglassRewindRules.STRIKE:HourglassRewindRules.REPLAY;
        if(age<due) {
            check(target.getHealth()==health && master.edgeTick()==due,scene+" changed before "+due);
            return;
        }
        var touch=WeaponPath.contact(master,target);
        check((touch!=null)==(beat%2==0) && (target.getHealth()<health)==(touch!=null),
            scene+" contact mismatch "+age+" "+touch+" hp "+target.getHealth());
        if(touch!=null) expected.add(new Note("yard_check",touch.point(),age));
        health=target.getHealth();
        beat++;
        if(age<last) {
            arm();
            moveTarget(origin.add(Vec3.directionFromRotation(0,master.edgeYaw()).scale(beat%2==0?2.31:5.12)));
        }
    }

    @Override protected void verifyTick() {
        if(began<0 || done) return;
        int age=(int)(level.getGameTime()-began);
        if(age<=0) return;
        if(abort && age>RimeLatticeRules.freezeAt(0)) {
            check(target.getHealth()==health,scene+" attacked a withdrawn challenger");
        } else if(physical()) blade(age);
        else field(age);
        if(age>=last) done=true;
    }

    private void field(int age) {
        var landing=AuraFx.family(method).impact();
        var ready=SchoolReading.of(school).cue();
        switch(kind) {
            case KILN_RING -> {
                if(age!=last) return;
                boolean[] sectors=new boolean[EmberKilnRules.SECTORS];
                Arrays.fill(sectors,true);
                expected.add(new Note(landing,SignatureSound.kiln(origin,0,sectors),age));
            }
            case STONE_FAULT_MARCH -> {
                int step=StoneMarchRules.pulse(age);
                if(step>=0) expected.add(new Note(Accent.FAULT.key(),origin.add(0,.12,
                    (StoneMarchRules.start(step)+StoneMarchRules.end(step))*.5),age));
            }
            case RIME_LATTICE -> {
                int mark=RimeLatticeRules.markingPulse(age);
                if(mark>=0) {
                    var p=target.position().subtract(origin);
                    impact=SignatureSound.ice(origin,new double[]{p.x,p.z});
                    expected.add(new Note(ready,impact,age));
                    moveTarget(origin.add(mark%2==0?3.63:-3.63,0,3.86));
                }
                if(RimeLatticeRules.freezingPulse(age)>=0) {
                    expected.add(new Note(landing,impact,age));
                    if(abort) { health=target.getHealth(); target.setGameMode(GameType.SPECTATOR); }
                }
            }
            case THUNDER_CHAIN -> {
                int rod=ThunderChainRules.strikingRod(age);
                if(rod>=0) {
                    var pair=ThunderChainRules.rods(entry.x,entry.z,0,1)[rod];
                    expected.add(new Note(Accent.CONDUCTOR.key(),new Vec3(pair[0],entry.y+.1,pair[1]),age));
                }
            }
            case VERDANT_BLOOM -> {
                if(age==1) moveTarget(origin.add(4,0,0));
                if(age==last) expected.add(new Note(Accent.BLOOM.key(),entry,age));
            }
            case HOLLOW_PULL -> { if(age==last) expected.add(new Note(landing,origin,age)); }
            case STARLIT_CONSTELLATION -> {
                if(beat<StarlitConstellationRules.STARS && age==StarlitConstellationRules.burst(beat)) {
                    var offset=StarlitConstellationRules.offset(beat++);
                    expected.add(new Note(landing,entry.add(-offset[1],0,offset[0]),age));
                }
            }
            case TIDE_UNDERTOW_RING,IRON_ANVIL_VERDICT,DUNE_SHIFTING_SANDS -> {
                var beats=MethodsASignatureRules.beats(kind);
                int lock=kind==Move.IRON_ANVIL_VERDICT?MethodsASignatureRules.HAMMER_LOCK:
                    kind==Move.DUNE_SHIFTING_SANDS?MethodsASignatureRules.LANE_LOCK:0;
                if(lock>0 && age==beats[0]-lock) {
                    expected.add(new Note(ready,SignatureSound.wave(kind,0,origin,FORWARD,entry),age));
                    moveTarget(origin.add(4,0,0));
                }
                if(age==beats[beat]) {
                    String key=kind==Move.TIDE_UNDERTOW_RING && beat==1?Accent.UNDERTOW.key():landing;
                    expected.add(new Note(key,SignatureSound.wave(kind,beat++,origin,FORWARD,entry),age));
                }
            }
            default -> throw new AssertionError(scene);
        }
    }

    private boolean relevant(String key) {
        return key.equals("aura_slash") || key.equals("duelist_knight_windup") || key.startsWith("yard_")
            || key.startsWith("aura_"+method+"_") || key.equals(SchoolReading.of(school).cue())
            || Arrays.stream(Accent.values()).anyMatch(a -> a.event.equals(key));
    }

    private void compare(SoundCheck watch) {
        var wanted=expected.stream().map(Note::key).toList();
        var sent=watch.requested().stream().filter(this::relevant).toList();
        var heard=watch.active().stream().filter(c -> relevant(c.key())).toList();
        check(sent.equals(wanted),scene+" requested "+sent+" expected "+wanted);
        check(heard.stream().map(SoundCheck.Cue::key).toList().equals(wanted),scene+" active "+heard);
        for(int i=0;i<heard.size();i++) {
            var cue=heard.get(i);
            var note=expected.get(i);
            check(cue.source().distanceTo(note.at())<.25,scene+" displaced "+cue+" expected "+note);
            if(i>0 && note.age()>expected.get(i-1).age())
                check(cue.tick()>heard.get(i-1).tick(),scene+" collapsed lead "+heard);
            System.out.println("SIGNATURE "+scene+" "+note+" channel "+cue);
        }
    }
}
