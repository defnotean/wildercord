package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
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

/** Use Minecraft's tick step to film one accepted encounter per school.
 * The integrated server still moves, attacks, charges aura, attributes
 * damage and advances recovery. No render state or animation is injected.
 * Captures include a short guard at the start of each school. */
public final class MasterReelTest implements FabricClientGameTest {
    private static final float HEALTH=200;
    private static final class Challenger extends FakePlayer {
        Challenger(ServerLevel level) { super(level,new GameProfile(UUID.randomUUID(),"DuelPartner")); }
        @Override public void tick() {
            super.tick();
            if(damageCooldownTime>0) damageCooldownTime--;
        }
        @Override public boolean isInvulnerableTo(ServerLevel level, DamageSource source) { return false; }
    }

    private ServerLevel level;
    private Vec3 origin;
    private SwordMaster master;
    private Challenger target;
    private ServerPlayer observer;
    private long time;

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
                observer=server.getPlayerList().getPlayers().getFirst();
                level=observer.level();
                origin=new Vec3(observer.getBlockX()+.5,181,observer.getBlockZ()+.5);
                for(int x=-16;x<=16;x++) for(int z=-16;z<=16;z++)
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,-1,z),
                        (x%4==0 || z%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState());
                observer.setGameMode(GameType.SPECTATOR);
                for(int h=0;h<11;h++) for(int x=-14;x<=14;x++) for(int side : new int[]{-14,14}) {
                    var block=h==0 || h==4?Blocks.DEEPSLATE_BRICKS:Blocks.CONCRETE.gray();
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,h,side),block.defaultBlockState());
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(side,h,x),block.defaultBlockState());
                }
                camera(0);
            });
            c.runOnClient(mc -> {
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.fov().set(44);
            });
            c.waitTicks(16);
            world.getConnection().waitForChunksRender();
            for(int n=0;n<MastersRules.SCHOOLS;n++) {
                int school=n;
                try {
                    world.getServer().runOnServer(server -> create(school));
                    c.runOnClient(mc -> mc.options.fov().set(lens(school)));
                    c.waitTicks(14);
                    record(c,world,school);
                } finally {
                    world.getServer().runOnServer(server -> {
                        server.tickRateManager().setFrozen(false);
                        if(master!=null) { master.discard(); master=null; }
                        if(target!=null) { target.discard(); target=null; }
                    });
                }
            }
        } finally {
            if(previous==null) System.clearProperty("wildercord.masterRig");
            else System.setProperty("wildercord.masterRig",previous);
            c.runOnClient(mc -> { MastersNpcCaptureProbe.end(); saved.restore(mc); });
        }
    }

    private static int lens(int school) {
        return switch(school) {
            case MastersRules.EMBER, MastersRules.STONE, MethodsBMasters.DAWN -> 49;
            case ElementalMasters.THUNDER, MastersPackB.CRIMSON, MethodsAMasters.IRON -> 46;
            case ElementalMasters.RIME, ElementalMasters.HOLLOW, MethodsAMasters.DUNE -> 38;
            case MastersRules.GALE, MethodsBMasters.VENOM -> 40;
            default -> 44;
        };
    }

    private void camera(int school) {
        // The lens stays put for the complete phrase. Keep lateral
        // passes and deep lunges in the shot.
        double side=switch(school) {
            case MastersRules.GALE, MethodsAMasters.DUNE, MethodsBMasters.ECHO -> -6.45;
            case MastersPackB.CRIMSON -> 7.45;
            case ElementalMasters.THUNDER,MethodsAMasters.IRON -> -7.35;
            default -> -5.83;
        };
        double x=switch(school) {
            case MastersRules.GALE,MethodsAMasters.DUNE -> 1.06;
            case MastersPackB.CRIMSON -> -1.85;
            default -> 0;
        };
        double z=switch(school) {
            case MastersPackB.CRIMSON, MethodsAMasters.IRON -> 3.21;
            case ElementalMasters.THUNDER -> 2.55;
            default -> 1.17;
        };
        Vec3 camera=origin.add(side,1.34,z+5.25),focus=origin.add(x,1.64,z);
        Vec3 look=focus.subtract(camera.add(0,observer.getEyeHeight(),0));
        float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        observer.teleportTo(level,camera.x,camera.y,camera.z,Set.of(),yaw,pitch,false);
    }

    private void create(int school) {
        camera(school);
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
        master.setYHeadRot(0);
        master.setYBodyRot(0);
        master.setNoAi(true);
        level.addFreshEntity(master);
    }

    private void record(ClientGameTestContext c, TestSingleplayerContext w,int school) {
        String id=MastersRules.schoolId(school);
        var form=SchoolForms.byId(SchoolForms.FIRST+4*school);
        var combo=form.combo();
        w.getServer().runOnServer(server -> {
            server.tickRateManager().setFrozen(true);
            time=level.getGameTime();
        });
        c.waitTicks(3);
        int accepted=-1;
        int last=-1;
        for(int n=0;n<combo.duration()+52;n++) {
            if(n==12) w.getServer().runOnServer(server -> {
                master.setNoAi(false);
                master.mobInteract(target,InteractionHand.MAIN_HAND);
                master.mobInteract(target,InteractionHand.MAIN_HAND);
                check(SwordMaster.ready(target)==1,"Enrolment "+id);
                master.setTarget(target);
            });
            w.getServer().runOnServer(server -> {
                time=level.getGameTime();
                if(!server.tickRateManager().stepGameIfPaused(1))
                    throw new AssertionError(id+" cannot advance a frame");
            });
            w.getServer().waitFor(server -> level.getGameTime()>time,12);
            int active=w.getServer().computeOnServer(server -> {
                check(level.getGameTime()==time+1,id+" skipped a server frame");
                check(master.isAlive() && target.isAlive(),id+" actors lost");
                if(master.attackAnimation()==0) return -1;
                check(master.technique()==combo.id(),id+" unexpected opener "+master.technique());
                return (int)master.attackElapsed(0);
            });
            if(active>=0 && accepted<0) accepted=n;
            if(accepted>=0) check(active==n-accepted,id+" expected "+(n-accepted)+" got "+active);
            int frame=n;
            // A tick step runs the server once, but the client may still
            // be stepping (or be one tick ahead after a periodic clock
            // update). Let it settle, then transmit the actual level time.
            c.waitTicks(1);
            c.waitFor(mc -> !mc.level.tickRateManager().runsNormally() &&
                !mc.level.tickRateManager().isSteppingForward(),12);
            long stamp=w.getServer().computeOnServer(server -> {
                long tick=level.getGameTime();
                observer.connection.send(new ClientboundSetTimePacket(tick,java.util.Map.of()));
                return tick;
            });
            c.waitFor(mc -> {
                if(mc.level.getGameTime()!=stamp) return false;
                var entity=mc.level.getEntity(master.getId());
                if(!(entity instanceof SwordMaster m) || !m.method().id().equals(id)) return false;
                return active<0 || m.technique()==combo.id() && m.attackElapsed(0)==active;
            },15);
            c.takeScreenshot(TestScreenshotOptions.of("motion_"+id+"_"+String.format(java.util.Locale.ROOT,"%03d",frame))
                .disableCounterPrefix());
            last=active;
            if(active==combo.duration()-1) break;
        }
        check(accepted>=0,id+" did not attack");
        check(last==combo.duration()-1,id+" filmed only through "+last);
        System.out.println("SWORD_REEL "+id+" "+accepted+" "+combo.key()+" "+combo.duration()
            +" "+java.util.Arrays.toString(combo.impacts()));
    }

    private static void check(boolean ok,String why) { if(!ok) throw new AssertionError(why); }
}
