package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.player.Spellbooks;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.spell.Runes;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.MastersRules.Move;

/** Original AI counter cadence. A native spectator listens to a simulated
 * challenger. No attack, damage, pose or warning is injected. The pursuit
 * scene gives the server challenger an equipped cord and a live cast. */
public final class ReplyHearingTest extends CombatGallery {
    private record Note(String key,Vec3 source) {}
    private final List<Note> expected=new ArrayList<>();
    private volatile boolean done;
    private volatile long began;
    private long reset;
    private int school,image;
    private String method,scene;
    private Move kind;
    private SwordMaster master;
    private Vec3 release,wake;
    private BlockPos cover;
    private boolean interrupted;

    @Override protected void record() {
        server(() -> camera(-3.18,.92,6.1,0,1.03,2.79));
        client.waitTicks(7);
        shot("reply_hearing");
        try(var lens=new MasterLens(client);var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            listen(watch,film,MastersRules.GALE,Move.CROSSWIND_REPRISE,false);
            listen(watch,film,MastersRules.STONE,Move.STONE_FRACTURE,false);
            for(boolean stop:List.of(false,true)) {
                listen(watch,film,MastersRules.GALE,Move.PURSUIT_BREAK,stop);
                listen(watch,film,MastersRules.EMBER,Move.CINDER_WAKE,stop);
            }
        }
    }

    private void enroll(int index,Move action,boolean stop) {
        began=-1;
        reset=-1;
        done=false;
        interrupted=stop;
        release=null;
        cover=null;
        expected.clear();
        kind=action;
        school=index;
        method=MastersRules.schoolId(index);
        scene=kind.name().toLowerCase(Locale.ROOT)+(stop?"_stopped":"");
        challenger(origin.add(0,0,action==Move.PURSUIT_BREAK?5.65:action==Move.CINDER_WAKE?4.72:4));
        master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        check(master!=null,scene+" no master");
        actor=master;
        master.plainOrdinaryOnly();
        master.setDiscipline(index);
        master.snapTo(origin.x,origin.y,origin.z,0,0);
        check(!level.getBlockState(center.below()).isAir(),"missing floor");
        master.setOnGround(true);
        master.setDeltaMovement(0,-.0784,0);
        level.addFreshEntity(master);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        check(SwordMaster.ready(target)==1,scene+" trial refused");
        master.setTarget(target);
        if(action==Move.PURSUIT_BREAK) {
            long now=level.getGameTime();
            Spellbooks.setCord(target,new ItemStack(WildercordItems.ECHO_CORD));
            Spellbooks.setMana(target,100);
            var runes=List.of(Runes.SPARK.id(),Runes.WINDCUT.id());
            target.setAttached(WildercordAttachments.CHARGE,
                new WildercordAttachments.Charge(0,now-8,runes,100,1,0,now+92,false));
            check(MasterPursuit.liveCharge(target,now),scene+" missing server cast");
        }
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int index,Move action,boolean stop) {
        watch.clear();
        server(() -> enroll(index,action,stop));
        for(int i=0;!done && i<145;i++) {
            client.waitTicks(1);
            client.runOnClient(mc -> {
                watch.poll(mc);
                if(film.enabled() && began>=0)
                    film.render(mc,String.format(Locale.ROOT,"reply_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(() -> done,5);
        client.waitTicks(2);
        compare(watch);
        server(() -> {
            target.removeAttached(WildercordAttachments.CHARGE);
            clear();
            if(cover!=null) level.removeBlock(cover,false);
        });
        client.waitTicks(6);
    }

    private boolean enter(long now) {
        if(reset==now) {
            check(!master.state(AuraFighter.WINDUP),scene+" opening has not finished");
            target.setHealth(HEALTH);
            moveTarget(origin.add(0,0,4));
            master.setTarget(target);
        }
        if(!master.state(AuraFighter.WINDUP)) return false;
        if(master.attackAnimation()!=kind.ordinal()+1) {
            Move first=school==MastersRules.GALE?Move.CRESCENT:Move.THRUST;
            check((kind==Move.CROSSWIND_REPRISE || kind==Move.STONE_FRACTURE)
                && master.attackAnimation()==first.ordinal()+1,scene+" unexpected attack "+master.attackAnimation());
            if(reset<0) {
                var tempo=SchoolCadence.of(method);
                reset=now-(long)master.attackElapsed(0)+tempo.tell(first)+tempo.recovery(first)-1;
            }
            return false;
        }
        check(master.attackElapsed(0)<=1,scene+" missed the opening");
        began=now-(long)master.attackElapsed(0);
        expected.add(new Note(AuraFx.family(method).art(),master.position().add(0,1.06,0)));
        return true;
    }

    private void commit() {
        var sweep=master.steel();
        check(sweep!=null,scene+" no blade during the promise");
        var path=MasterSound.path(SwordMesh.SCHOOL.get(method),sweep,master.position());
        var peak=MasterSound.fastest(path);
        check(peak!=null,scene+" no movement");
        release=peak.at();
        var aim=Vec3.directionFromRotation(0,master.edgeYaw());
        if(kind==Move.CINDER_WAKE) {
            wake=master.position().add(aim.scale((EmberWakeRules.START+EmberWakeRules.RANGE)*.5)).add(0,.15,0);
        } else {
            expected.add(new Note(SchoolReading.of(school).cue(),master.position().add(0,1.14,0)));
            if(interrupted) {
                target.removeAttached(WildercordAttachments.CHARGE);
                return;
            }
            // Put the challenger on the committed line. Resolve both
            // proximity and damage against the actual first steel touch.
            for(double d:new double[]{2.08,2.31,1.89,2.62,1.68,2.81}) {
                var at=master.position().add(aim.scale(d));
                var box=target.getBoundingBox().move(at.subtract(target.position()));
                if(sweep.hits(master.position(),box.deflate(.04))) {
                    moveTarget(at);
                    return;
                }
            }
            throw new AssertionError(scene+" no reachable part of the committed steel");
        }
    }

    @Override protected void verifyTick() {
        if(done) return;
        long now=level.getGameTime();
        if(began<0 && !enter(now)) return;
        int age=(int)(now-began);
        if(age<kind.tell) {
            if(release==null && master.edgeTick()>0) commit();
            check(target.getHealth()==HEALTH,scene+" premature hit");
            return;
        }
        if(kind==Move.PURSUIT_BREAK && interrupted) {
            check(release!=null && target.getHealth()==HEALTH && WeaponPath.contact(master,target)==null,
                scene+" a withdrawn cast took a hit");
            done=true;
            return;
        }
        if(age==kind.tell) {
            check(release!=null,scene+" release was never committed");
            expected.add(new Note(AuraFx.family(method).swing(),release));
            var touch=WeaponPath.contact(master,target);
            if(kind!=Move.CINDER_WAKE) {
                check(touch!=null && target.getHealth()<HEALTH,scene+" physical miss at "+target.position());
                expected.add(new Note("yard_check",touch.point()));
                done=true;
                return;
            }
            check(touch==null && target.getHealth()==HEALTH,scene+" initial blade reached the distant lane");
            expected.add(new Note(SchoolReading.of(school).cue(),wake));
            if(interrupted) {
                cover=BlockPos.containing(origin.add(0,0,1));
                level.setBlockAndUpdate(cover,Blocks.STONE.defaultBlockState());
            }
        }
        if(age==kind.tell+EmberWakeRules.AFTERBURN_TELL) {
            check((target.getHealth()==HEALTH)==interrupted,scene+" unexpected wake damage "+target.getHealth());
            if(!interrupted) expected.add(new Note(AuraFx.family(method).impact(),wake));
            done=true;
        }
    }

    private boolean relevant(String id) {
        return id.equals("aura_slash") || id.equals("duelist_knight_windup") ||
            id.equals(AuraFx.family(method).swing()) || id.equals(AuraFx.family(method).art()) ||
            id.equals(AuraFx.family(method).impact()) || id.equals(SchoolReading.of(school).cue()) ||
            id.equals("yard_check") || id.startsWith("yard_pass_") || id.startsWith("yard_scrape_");
    }

    private void compare(SoundCheck watch) {
        var ordered=expected.stream().map(Note::key).toList();
        var all=watch.requested().stream().filter(this::relevant).toList();
        var available=watch.active().stream().filter(c -> relevant(c.key())).toList();
        int sent=all.indexOf(ordered.getFirst());
        int heard=available.stream().map(SoundCheck.Cue::key).toList().indexOf(ordered.getFirst());
        check(sent>=0 && heard>=0,scene+" missing lead "+all);
        check(all.subList(sent,all.size()).equals(ordered),scene+" requested "+all+" expected "+ordered);
        var notes=available.subList(heard,available.size());
        check(notes.stream().map(SoundCheck.Cue::key).toList().equals(ordered),scene+" heard "+notes);
        for(int i=0;i<notes.size();i++) {
            var actual=notes.get(i);
            check(actual.source().distanceTo(expected.get(i).source())<.25,scene+" moved "+actual+" vs "+expected);
            System.out.println("REPLY "+scene+" "+expected.get(i)+" channel "+actual);
        }
    }
}
