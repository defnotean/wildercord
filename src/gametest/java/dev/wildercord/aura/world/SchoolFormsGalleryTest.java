package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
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
        @Override public void tick() {
            super.tick();
            if(damageCooldownTime>0) damageCooldownTime--;
        }
        @Override public boolean isInvulnerableTo(ServerLevel level, DamageSource source) { return false; }
    }

    private static volatile SchoolFormsGalleryTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var test=active;
            if(test!=null && test.level.getServer()==server && (test.current!=null || test.special!=null) && test.failure==null && !test.recovered) {
                try { if(test.special!=null) test.specialTick(); else test.observe(); } catch(AssertionError error) { test.failure=error.getMessage(); }
            }
        });
    }

    private ServerLevel level;
    private Vec3 origin;
    private SwordMaster master;
    private Challenger target;
    private SchoolForms.Form current;
    private int hits, misses;
    private Vec3 locked;
    private float yaw;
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
                Vec3 camera=origin.add(5.2,1.45,6.28),focus=origin.add(0,1.18,2.1);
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
                    if(MastersPackB.owns(school) || ElementalMasters.owns(school) || MethodsAMasters.owns(school)
                            || school==MastersRules.EMBER || school==MastersRules.STONE) {
                        // A fifth exhibition move may exceed the original
                        // trial's aura. Start a second normal duel so all
                        // real admission and payment checks still apply.
                        world.getServer().runOnServer(server -> {
                            current=null;
                            master.discard();
                            target.discard();
                            create(school);
                            current=null;
                        });
                        world.getServer().waitFor(server -> master.started() && master.onGround(),72);
                        if(MastersPackB.owns(school)) signature(c,world,school);
                        else terrain(c,world,school);
                    }
                } finally {
                    world.getServer().runOnServer(server -> {
                        current=null;
                        if(master!=null) { master.discard(); master=null; }
                        if(target!=null) { target.discard(); target=null; }
                    });
                }
            }
            check(hits==32 && misses==32,"Expected both confirmed hits and dodges");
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
        int picture=Math.round(f.combo().impact(0)*.58F);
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

    private void terrain(ClientGameTestContext c,TestSingleplayerContext world,int school) {
        MastersRules.Move kind=school==MastersRules.EMBER?MastersRules.Move.KILN_RING
            :school==MastersRules.STONE?MastersRules.Move.STONE_FAULT_MARCH
            :MethodsAMasters.owns(school)?MethodsAMasters.signature(school):ElementalMasters.signatureMove(school);
        int[] ticks=switch(kind) {
            case STONE_FAULT_MARCH -> new int[]{StoneMarchRules.TELL,StoneMarchRules.SECOND,StoneMarchRules.THIRD};
            case RIME_LATTICE -> new int[]{RimeLatticeRules.freezeAt(0),RimeLatticeRules.freezeAt(1),RimeLatticeRules.freezeAt(2)};
            case THUNDER_CHAIN -> new int[]{ThunderChainRules.strikeAt(0),ThunderChainRules.strikeAt(1),ThunderChainRules.strikeAt(2)};
            case TIDE_UNDERTOW_RING,IRON_ANVIL_VERDICT,DUNE_SHIFTING_SANDS -> MethodsASignatureRules.beats(kind);
            default -> new int[]{kind.tell};
        };
        world.getServer().runOnServer(server -> {
            current=null;
            master.snapTo(origin.x,origin.y,origin.z,0,0);
            // Match the normal vertical settling speed. A zero-length first step can clear onGround.
            master.setDeltaMovement(0,-.0784,0);
            target.teleportTo(level,origin.x,origin.y,origin.z+3.86,Set.of(),180,0,false);
            target.setDeltaMovement(Vec3.ZERO);
            target.setHealth(HEALTH);
            began=level.getGameTime();
            check(master.beginSignatureForTest(level,target,began),"Cannot begin "+kind);
            check(master.attackAnimation()==kind.ordinal()+1,"Wrong field "+kind);
        });
        for(int tick:ticks) {
            world.getServer().waitFor(server -> {
                check(master.attackAnimation()==kind.ordinal()+1,kind+" interrupted at "+(level.getGameTime()-began)+" position="+master.position()
                        +" velocity="+master.getDeltaMovement()+" grounded="+master.onGround()+" next="+master.attackAnimation());
                return level.getGameTime()-began>=tick-4;
            },72);
            c.takeScreenshot(TestScreenshotOptions.of("terrain_"+kind.name().toLowerCase(java.util.Locale.ROOT)
                +"_"+tick).disableCounterPrefix());
        }
        world.getServer().waitFor(server -> level.getGameTime()-began>=ticks[ticks.length-1]+1,55);
        world.getServer().runOnServer(server -> {
            check(master.isAlive() && target.isAlive(),kind+" actor lost");
            check(!master.state(AuraFighter.WINDUP),kind+" windup persisted through recovery");
            System.out.println("MASTER_TERRAIN "+kind+" beats="+ticks.length+" hp="+target.getHealth());
        });
    }

    private MastersRules.Move special;
    private int beat;
    private float before;

    private void signature(ClientGameTestContext c,TestSingleplayerContext world,int school) {
        var kind=MastersPackB.signature(school);
        world.getServer().runOnServer(server -> {
            current=null;
            special=kind;
            master.snapTo(origin.x,origin.y,origin.z,0,0);
            master.setDeltaMovement(Vec3.ZERO);
            target.teleportTo(level,origin.x,origin.y,origin.z+2.31,Set.of(),180,0,false);
            target.setDeltaMovement(Vec3.ZERO);
            target.setHealth(HEALTH);
            began=level.getGameTime();
            check(master.beginSignatureForTest(level,target,began),"Cannot begin "+kind);
            yaw=master.edgeYaw();
            before=HEALTH;
            beat=0;
            recovered=false;
        });
        int[] ticks=switch(kind) {
            case CRIMSON_FRENZY -> CrimsonFrenzyRules.BEATS;
            case HOURGLASS_REWIND -> new int[]{13,27};
            default -> new int[]{14,20,26,32};
        };
        for(int tick:ticks) {
            world.getServer().waitFor(server -> {
                check(failure==null,failure);
                return level.getGameTime()-began>=tick-4;
            },65);
            c.takeScreenshot(TestScreenshotOptions.of("signature_"+kind.name().toLowerCase(java.util.Locale.ROOT)
                +"_"+tick).disableCounterPrefix());
        }
        world.getServer().waitFor(server -> {
            check(failure==null,failure);
            return recovered;
        },65);
        world.getServer().runOnServer(server -> {
            check(beat==ticks.length,kind+" missing contacts");
            special=null;
        });
    }

    private void specialTick() {
        int t=(int)(level.getGameTime()-began);
        boolean stars=special==MastersRules.Move.STARLIT_CONSTELLATION;
        int planned=stars?StarlitConstellationRules.burst(beat):special==MastersRules.Move.CRIMSON_FRENZY
            ?CrimsonFrenzyRules.BEATS[beat]:beat==0?13:27;
        if(t<planned && !stars) {
            check(master.edgeTick()==planned && master.edgeYaw()==yaw,special+" changed its preview");
            check(target.getHealth()==before,special+" struck early "+t);
        }
        if(t==planned) {
            if(!stars) {
                boolean contact=target.getHealth()<before;
                check(contact==(beat%2==0),special+" hit="+contact+" at "+t);
                before=target.getHealth();
            }
            beat++;
            if(t==special.tell) {
                check(!master.state(AuraFighter.WINDUP),special+" stuck in windup");
                recovered=true;
            } else if(!stars) {
                yaw=master.edgeYaw();
                var d=Vec3.directionFromRotation(0,yaw).scale(beat%2==0?2.31:4.2);
                target.teleportTo(level,origin.x+d.x,origin.y,origin.z+d.z,Set.of(),180,0,false);
                target.setDeltaMovement(Vec3.ZERO);
            }
            System.out.println("MASTER_SIGNATURE "+special+" beat="+beat+" health="+target.getHealth());
        }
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
            check(master.edgeTick()==combo.impact(0) && master.edgeTell()==combo.impact(0),key+" missing intent");
            locked=master.edgeFoot();
            yaw=master.edgeYaw();
            var aim=Vec3.directionFromRotation(0,yaw);
            // Leave the opponent at the committed mark for two forms.
            // Then move beyond the end or to the other side of the blade.
            int variant=combo.id()%4;
            expected=variant<2;
            if(!expected) {
                var destination=variant==2 ? locked.add(aim.scale(4.47))
                    : locked.add(aim.scale(2.92)).add(aim.z*3,0,-aim.x*3);
                target.teleportTo(level,destination.x,destination.y,destination.z,Set.of(),180,0,false);
                target.setDeltaMovement(Vec3.ZERO);
            }
            armed=true;
        }
        long age=level.getGameTime()-began;
        check(master.isAlive() && master.technique()==combo.id() && !master.isNoAi(),key+" interrupted at "+age);
        if(age<combo.impact(0)) {
            check(target.getHealth()==HEALTH,key+" early damage");
            check(master.edgeTick()==combo.impact(0) && master.edgeFoot().distanceToSqr(locked)<.001
                && master.edgeYaw()==yaw,key+" preview chased a dodge at "+age+" "+locked+" / "+master.edgeFoot());
        }
        if(age==combo.impact(0)) {
            check(master.position().distanceToSqr(locked)<.0025,key+" missed its plant "+locked+" "+master.position());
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
