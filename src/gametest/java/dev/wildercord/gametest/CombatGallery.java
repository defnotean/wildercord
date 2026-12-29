package dev.wildercord.gametest;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** A new, isolated singleplayer world with a fixed observer and a server
 * combatant. Record damage at the end of each real game tick, including
 * ticks with no rendered frames. Only gallery tests use the fixture. */
public abstract class CombatGallery implements FabricClientGameTest {
    protected static final float HEALTH=300;
    protected static final class Challenger extends FakePlayer {
        Challenger(ServerLevel level) { super(level,new GameProfile(UUID.randomUUID(),"TrialPartner")); }
        // Fabric's FakePlayer.tick() is empty. Match the ordinary
        // ServerPlayer.tick() countdown, once per world tick. Never
        // clear immunity immediately or between contacts.
        @Override public void tick() {
            super.tick();
            if(damageCooldownTime>0) damageCooldownTime--;
        }
        @Override public boolean isInvulnerableTo(ServerLevel level,DamageSource source) { return false; }
    }
    private static volatile CombatGallery active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var test=active;
            if(test!=null && test.level.getServer()==server && test.actor!=null && test.failure==null) {
                try { test.verifyTick(); }
                catch(AssertionError error) { test.failure=error; }
            }
        });
    }

    protected ClientGameTestContext client;
    protected TestSingleplayerContext world;
    protected ServerLevel level;
    protected ServerPlayer observer;
    protected BlockPos center;
    protected Vec3 origin;
    protected Mob actor;
    protected Challenger target;
    private AssertionError failure;

    protected abstract void record();
    protected abstract void verifyTick();

    @Override public final void runTest(ClientGameTestContext c) {
        client=c;
        var saved=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try (var session=c.worldBuilder().create()) {
            world=session;
            c.waitTicks(30);
            for(String command : List.of("difficulty normal","gamerule spawn_mobs false",
                    "gamerule natural_health_regeneration false","gamerule advance_time false","time set 3000",
                    "weather clear")) session.getServer().runCommand(command);
            session.getServer().runOnServer(server -> {
                observer=server.getPlayerList().getPlayers().getFirst();
                level=observer.level();
                center=new BlockPos(observer.getBlockX(),181,observer.getBlockZ());
                origin=Vec3.atBottomCenterOf(center);
                prepareArena();
                observer.setGameMode(GameType.SPECTATOR);
                camera(-7.5,4.1,12.5,0,1.52,2.22);
                active=this;
            });
            c.runOnClient(mc -> {
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.fov().set(52);
            });
            c.waitTicks(15);
            session.getConnection().waitForChunksRender();
            try {
                record();
                server(this::failIfNeeded);
            } finally {
                active=null;
                server(this::clear);
            }
        } finally {
            active=null;
            c.runOnClient(mc -> { MastersNpcCaptureProbe.end(); saved.restore(mc); });
        }
    }

    protected void prepareArena() {
        for(int x=-22;x<=22;x++) for(int z=-22;z<=22;z++)
            level.setBlockAndUpdate(center.offset(x,-1,z),(x%5==0 || z%5==0
                    ? Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState());
        for(int h=0;h<=18;h++) for(int u=-22;u<=22;u++) for(int side : new int[]{-22,22}) {
            var block=h==0 || h==6?Blocks.DEEPSLATE_BRICKS:Blocks.CONCRETE.gray();
            level.setBlockAndUpdate(center.offset(u,h,side),block.defaultBlockState());
            level.setBlockAndUpdate(center.offset(side,h,u),block.defaultBlockState());
        }
    }

    protected final void camera(double x,double y,double z,double fx,double fy,double fz) {
        Vec3 camera=origin.add(x,y,z),focus=origin.add(fx,fy,fz);
        Vec3 look=focus.subtract(camera.add(0,observer.getEyeHeight(),0));
        float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        observer.teleportTo(level,camera.x,camera.y,camera.z,Set.of(),yaw,pitch,false);
    }

    protected final void challenger(Vec3 at) {
        target=new Challenger(level);
        target.setGameMode(GameType.SURVIVAL);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH);
        target.setHealth(HEALTH);
        target.snapTo(at.x,at.y,at.z,180,0);
        target.setYHeadRot(180);
        target.setYBodyRot(180);
        // Match a real join. The observing client otherwise discards
        // the spawn as an unknown player, hiding the receiving pose.
        observer.connection.send(net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
            .createPlayerInitializing(List.of(target)));
        level.addNewPlayer(target);
    }

    protected final void moveTarget(Vec3 at) {
        target.teleportTo(level,at.x,at.y,at.z,Set.of(),180,0,false);
        target.setDeltaMovement(Vec3.ZERO);
    }

    protected final void clear() {
        if(actor!=null) { actor.discard(); actor=null; }
        if(target!=null) {
            target.discard();
            observer.connection.send(new net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket(List.of(target.getUUID())));
            target=null;
        }
    }

    protected final void server(Runnable todo) {
        world.getServer().runOnServer(server -> todo.run());
    }

    private void failIfNeeded() { if(failure!=null) throw failure; }

    protected final void until(BooleanSupplier predicate,int limit) {
        world.getServer().waitFor(server -> {
            failIfNeeded();
            return predicate.getAsBoolean();
        },limit);
    }

    protected final void shot(String key) {
        client.takeScreenshot(TestScreenshotOptions.of(key).disableCounterPrefix());
    }

    protected static void check(boolean ok,String why) { if(!ok) throw new AssertionError(why); }
}
