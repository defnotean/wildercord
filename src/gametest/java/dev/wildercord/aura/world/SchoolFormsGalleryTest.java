package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** One live duel per school. AI chooses the opener. Reposition between
 * exchanges and request each of the remaining three forms by its real name.
 * Record hit and dodge receipts on the server independently of render FPS. */
public final class SchoolFormsGalleryTest implements FabricClientGameTest {
    private static final float HEALTH=200;
    private static final class Challenger extends FakePlayer {
        Challenger(ServerLevel level) { super(level,new GameProfile(UUID.randomUUID(),"DuelPartner")); }
        @Override public boolean isInvulnerableTo(ServerLevel level, DamageSource source) { return false; }
    }

    private static volatile SchoolFormsGalleryTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var test=active;
            if(test!=null && test.level.getServer()==server && test.current!=null && test.failure==null && !test.recovered) {
                try { test.observe(); } catch(AssertionError error) { test.failure=error.getMessage(); }
            }
        });
    }

    private ServerLevel level;
    private Vec3 origin;
    private SwordMaster master;
    private Challenger target;
    private SchoolForms.Form current;
    private int hits, misses;
    private boolean armed, receipt, expected, recovered;
    private long began;
    private String failure;

    @Override public void runTest(ClientGameTestContext c) {
        var saved=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        String previous=System.getProperty("wildercord.masterRig");
        System.setProperty("wildercord.masterRig","true");
        try (var world=c.worldBuilder().create()) {
            c.waitTicks(30);
            for(String command : List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000",
                    "weather clear")) world.getServer().runCommand(command);
            world.getServer().runOnServer(server -> {
                ServerPlayer observer=server.getPlayerList().getPlayers().getFirst();
                level=observer.level();
                origin=new Vec3(observer.getBlockX()+.5,181,observer.getBlockZ()+.5);
                for(int x=-16;x<=16;x++) for(int z=-16;z<=16;z++)
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,-1,z),
                        (x%4==0 || z%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState());
                observer.setGameMode(GameType.SPECTATOR);
                Vec3 camera=origin.add(6.2,3.2,6.2),focus=origin.add(0,.74,1.9);
                Vec3 look=focus.subtract(camera.add(0,observer.getEyeHeight(),0));
                float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
                float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
                observer.teleportTo(level,camera.x,camera.y,camera.z,Set.of(),yaw,pitch,false);
                active=this;
            });
            c.runOnClient(mc -> {
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.fov().set(47);
            });
            c.waitTicks(10);
            world.getConnection().waitForChunksRender();
            for(int n=0;n<MastersRules.SCHOOLS;n++) {
                int school=n;
                try {
                    world.getServer().runOnServer(server -> create(school));
                    for(int i=0;i<4;i++) capture(c,world,SchoolForms.byId(SchoolForms.FIRST+4*n+i),i);
                } finally {
                    world.getServer().runOnServer(server -> {
                        current=null;
                        if(master!=null) { master.discard(); master=null; }
                        if(target!=null) { target.discard(); target=null; }
                    });
                }
            }
            check(hits+misses==64 && hits>=16 && misses>=16,"Expected both confirmed hits and dodges");
            System.out.println("School forms first beats confirmed "+hits+" hits and "+misses+" dodges");
        } finally {
            active=null;
            if(previous==null) System.clearProperty("wildercord.masterRig");
            else System.setProperty("wildercord.masterRig",previous);
            c.runOnClient(mc -> { MastersNpcCaptureProbe.end(); saved.restore(mc); });
        }
    }

    private void create(int school) {
        target=new Challenger(level);
        target.setGameMode(GameType.SURVIVAL);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH);
        target.setHealth(HEALTH);
        target.snapTo(origin.x,origin.y,origin.z+4,180,0);
        target.setYHeadRot(180);
        target.setYBodyRot(180);
        level.addNewPlayer(target);
        master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
        check(master!=null,"Expected registered Sword Master");
        if(MethodsBMasters.owns(school)) master.setPackSchool(school);
        else master.setDiscipline(school);
        master.snapTo(origin.x,origin.y,origin.z,0,0);
        level.addFreshEntity(master);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        master.mobInteract(target,InteractionHand.MAIN_HAND);
        check(SwordMaster.ready(target)==1,"Trial acceptance");
        master.setTarget(target);
        start(SchoolForms.byId(SchoolForms.FIRST+4*school));
    }

    private void start(SchoolForms.Form form) {
        current=form;
        receipt=armed=recovered=false;
        if(form.id()%4==0) return;
        master.snapTo(origin.x,origin.y,origin.z,0,0);
        master.setDeltaMovement(Vec3.ZERO);
        target.teleportTo(level,origin.x,origin.y,origin.z+4,Set.of(),180,0,false);
        target.setDeltaMovement(Vec3.ZERO);
        target.removeAllEffects();
        target.setHealth(HEALTH);
        master.setTarget(target);
        check(master.beginNamedTechnique(form.combo().key()),"Could not start "+form.combo().key());
    }

    private void capture(ClientGameTestContext c, TestSingleplayerContext world, SchoolForms.Form f,int slot) {
        if(slot!=0) world.getServer().runOnServer(server -> start(f));
        int picture=Math.round(f.combo().impact(0)*.52F);
        world.getServer().waitFor(server -> {
            check(failure==null,failure);
            return armed && level.getGameTime()-began>=picture;
        },90);
        c.takeScreenshot(TestScreenshotOptions.of("duel_"+f.combo().key()).disableCounterPrefix());
        world.getServer().waitFor(server -> {
            check(failure==null,failure);
            return level.getGameTime()-began>=f.combo().impact(0);
        },60);
        c.takeScreenshot(TestScreenshotOptions.of("hit_"+f.combo().key()).disableCounterPrefix());
        world.getServer().waitFor(server -> {
            check(failure==null,failure);
            return level.getGameTime()-began>=f.combo().lastImpact()+2;
        },80);
        c.takeScreenshot(TestScreenshotOptions.of("release_"+f.combo().key()).disableCounterPrefix());
        world.getServer().waitFor(server -> {
            check(failure==null,failure);
            return receipt && recovered;
        },80);
    }

    private void observe() {
        var combo=current.combo();
        String key=combo.key();
        if(!armed) {
            if(!master.state(AuraFighter.WINDUP)) return;
            check(master.started() && master.challengerCount()==1 && master.canHarmParticipant(target),key+" enrolment");
            check(master.technique()==combo.id() && master.attackAnimation()==MasterAnimationRules.TECHNIQUE,
                key+" saw attack "+master.attackAnimation()+" / "+master.technique());
            check(master.attackElapsed(0)<=1 && master.attackTellTicks()==combo.lastImpact(),key+" clock");
            began=level.getGameTime()-(long)master.attackElapsed(0);
            var beat=current.beats().getFirst();
            var foot=switch(beat.anchor()) {
                case BASE, FOOT -> origin;
                case AIM, MARK -> origin.add(0,0,4);
            };
            var cue=new StrikeCue(foot,new Vec3(0,0,1),beat.field());
            // Move the challenger once after commitment. In every second
            // and third exchange seek an exposed and safe point respectively.
            if(combo.id()%4==1 || combo.id()%4==2) {
                boolean want=combo.id()%4==1;
                double best=Double.POSITIVE_INFINITY;
                Vec3 destination=null;
                for(int i=-32;i<=32;i++) for(int j=-18;j<=36;j++) {
                    double x=i*.25,z=j*.25;
                    Vec3 at=origin.add(x,0,z);
                    if(at.distanceToSqr(origin)<2.89 || at.distanceToSqr(target.position())>=best) continue;
                    if(beat.field().hits(-x,at.z-foot.z,0,false)!=want) continue;
                    destination=at;
                    best=at.distanceToSqr(target.position());
                }
                check(destination!=null,key+" missing counter space");
                target.teleportTo(level,destination.x,destination.y,destination.z,Set.of(),180,0,false);
                target.setDeltaMovement(Vec3.ZERO);
            }
            expected=cue.hits(target);
            armed=true;
        }
        long age=level.getGameTime()-began;
        check(master.isAlive() && master.technique()==combo.id() && !master.isNoAi(),key+" interrupted at "+age);
        if(age<combo.impact(0)) check(target.getHealth()==HEALTH,key+" early damage");
        if(age==combo.impact(0)) {
            boolean hit=target.getHealth()<HEALTH;
            check(expected==hit,key+" expected hit "+expected+" got "+hit+" at "+target.position());
            if(hit) {
                check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==master,key+" source");
                hits++;
            } else misses++;
            receipt=true;
        }
        check(master.state(AuraFighter.WINDUP)==(age<combo.lastImpact()),key+" windup at "+age);
        if(age==combo.duration()-1) recovered=true;
    }

    private static void check(boolean ok,String why) { if(!ok) throw new AssertionError(why); }
}
