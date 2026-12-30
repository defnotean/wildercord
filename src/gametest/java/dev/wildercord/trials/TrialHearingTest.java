package dev.wildercord.trials;

import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Record real attacks with a native listener and a server challenger. Compare
 * the channel against the mark frozen BEFORE release, including a target
 * which steps aside between the first and second warnings. */
public final class TrialHearingTest extends TrialStage {
    private static final Set<String> FIELDS=TrialSound.FIELDS.values().stream()
        .flatMap(List::stream).collect(Collectors.toUnmodifiableSet());
    private static final Set<String> OLD=Set.of("minecraft:block.anvil.place","minecraft:block.anvil.land",
        "minecraft:entity.player.attack.sweep","minecraft:entity.player.attack.crit",
        "minecraft:entity.iron_golem.attack","minecraft:block.bell.use","minecraft:entity.generic.explode");
    private record Expected(String key,Vec3 at,int age) {}
    private final List<Expected> notes=new ArrayList<>();
    private EncounterPattern action;
    private Vec3 start,mark,forward;
    private StrikeCue held;
    private int slot,beat,image;
    private boolean interrupted;
    private volatile long began;
    private volatile boolean done;

    @Override protected void record() {
        server(() -> camera(-5.2,1.5,6.75,0,1.43,2));
        client.waitTicks(8);
        shot("trial_hearing");
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            int fields=0,contacts=0;
            for(var score:TrialScore.values()) for(int move:List.of(2,5,6,7,8)) {
                if(score.pattern(move)==null) continue;
                listen(watch,film,score,move,false);
                contacts+=beat;
                fields++;
            }
            check(fields==13 && contacts==32,"Missing trial sounds "+fields+"/"+contacts);
            // The first star has landed. The new mark is already visible, but
            // losing every eligible player must suppress both remaining beats.
            listen(watch,film,TrialScore.NYXARA,5,true);
            System.out.println("Trial field channels "+fields+" attacks, "+contacts+" releases and one abort");
        }
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,TrialScore score,int move,boolean abort) {
        watch.clear();
        server(() -> {
            notes.clear();
            action=score.pattern(move);
            interrupted=abort;
            slot=move;
            began=-1;
            beat=0;
            done=false;
            guardian(score,move,false);
        });
        var scene=action.clip()+(abort?"_interrupted":"");
        for(int i=0;!done && i<action.duration()+70;i++) {
            client.waitTicks(1);
            client.runOnClient(mc -> {
                watch.poll(mc);
                if(began>=0 && film.enabled())
                    film.render(mc,String.format(Locale.ROOT,"trial_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(() -> done,5);
        client.waitTicks(2);
        compare(watch,scene);
        server(this::clear);
        client.waitTicks(5);
    }

    @Override protected void verifyTick() {
        if(done) return;
        var clip=action.clip();
        check(actor.isAlive() && target.isAlive(),clip+" lost participant");
        if(began<0) {
            if(move()<2) return;
            check(move()==slot,clip+" chose "+move());
            began=level.getGameTime();
            start=actor.position();
            mark=target.position();
            forward=mark.subtract(start).multiply(1,0,1).normalize();
            hold();
            expect(0,0);
            if(action.beats().stream().anyMatch(b -> b.anchor()==EncounterPattern.Anchor.RETARGET))
                moveTarget(origin.add(4,0,3));
        }
        int age=(int)(level.getGameTime()-began);
        if(interrupted && beat==1) {
            check(move()==0,clip+" still attacking a spectator");
            done=age>=action.duration();
            return;
        }
        if(age>=action.duration()) {
            check(move()==0 && beat==action.beats().size(),clip+" did not recover");
            done=true;
            return;
        }
        check(move()==slot,clip+" stopped at "+age);
        if(beat>=action.beats().size() || age!=action.contact(beat)) return;
        expect(++beat,age);
        if(interrupted) target.setGameMode(GameType.SPECTATOR);
        else if(beat<action.beats().size()) hold();
    }

    private void hold() {
        var next=action.beats().get(beat);
        Vec3 at=switch(next.anchor()) {
            case START -> start;
            case ARENA -> origin;
            case MARK -> mark;
            case FOOT -> actor.position();
            case RETARGET -> new Vec3(target.getX(),actor.getY(),target.getZ());
        };
        var aim=next.anchor()==EncounterPattern.Anchor.RETARGET?at.subtract(actor.position()):forward;
        // advance() freezes the next warning during the attack. The
        // mob may still travel or be pushed before the end-tick observer
        // runs. Read the mark once here, never from the damage result.
        try {
            var field=actor.getClass().getDeclaredField("exchange");
            field.setAccessible(true);
            var exchange=(EncounterExchange)field.get(actor);
            check(exchange!=null && exchange.pattern()==action,"different field "+action.clip());
            held=exchange.warningCue();
        } catch(ReflectiveOperationException ex) { throw new AssertionError(ex); }
        check(held.field()==next.field(),"wrong shape "+action.clip()+" "+beat);
        if(next.anchor()==EncounterPattern.Anchor.FOOT) {
            var foot=held.origin();
            check(actor.getBoundingBox().inflate(.001).contains(foot) && Math.abs(foot.y-at.y)<.001,
                    "outside planted foot "+foot+" vs "+at);
            System.out.println("FROZEN "+action.clip()+" "+foot+" end of tick "+at);
        } else {
            check(at.distanceTo(held.origin())<.24,"wrong warning anchor "+at+" vs "+held.origin());
        }
        check(held.forward().dot(new StrikeCue(at,aim,next.field()).forward())>.99,
            "wrong warning direction "+action.clip());
    }

    private void expect(int note,int age) {
        notes.add(new Expected(TrialSound.FIELDS.get(action.clip()).get(note),TrialSound.source(held),age));
    }

    private void compare(SoundCheck watch,String scene) {
        var wanted=notes.stream().map(Expected::key).toList();
        var sent=watch.requested().stream().filter(id -> FIELDS.contains(id) || OLD.contains(id)).toList();
        var channels=watch.active().stream().filter(c -> FIELDS.contains(c.key())).toList();
        var heard=channels.stream().map(SoundCheck.Cue::key).toList();
        check(wanted.size()==(interrupted?2:action.beats().size()+1),scene+" missing expectation");
        check(sent.equals(wanted),scene+" attempted "+sent+" expected "+wanted);
        check(heard.equals(wanted),scene+" active "+heard+" expected "+wanted);
        for(int i=0;i<notes.size();i++) {
            var expected=notes.get(i);
            var actual=channels.get(i);
            // ClientboundSoundPacket writes signed eighth blocks,
            // truncated toward zero. Even one step of drift is a failure.
            var p=expected.at();
            var wire=new Vec3((int)(8*p.x)/8.,(int)(8*p.y)/8.,(int)(8*p.z)/8.);
            check(actual.source().distanceToSqr(wire)<1e-10,scene+" displaced "+actual+" vs "+expected);
            if(i>0) check(actual.tick()>channels.get(i-1).tick(),scene+" collapsed lead "+actual);
            System.out.println("TRIAL "+scene+" "+expected+" channel "+actual);
        }
    }
}
