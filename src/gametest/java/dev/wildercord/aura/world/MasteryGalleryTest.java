package dev.wildercord.aura.world;

import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.client.auraworld.BladeStand;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/** Record the three idle angles, then raise and break each guard
 * on the server. The normal entity renderer sees the synchronized school. The two
 * bands on the wall give the same size cues on every capture. */
public final class MasteryGalleryTest implements FabricClientGameTest {
    private ServerLevel level;
    private Vec3 origin;
    private SwordMaster master;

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
                for(int x=-10;x<=10;x++) for(int z=-10;z<=10;z++)
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,-1,z),
                        (x%4==0 || z%4==0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_DEEPSLATE).defaultBlockState());
                observer.setGameMode(GameType.SPECTATOR);
                for(int x=-10;x<=10;x++) for(int y=0;y<=12;y++) {
                    var block=y==0 || y==2?Blocks.POLISHED_DEEPSLATE:Blocks.CONCRETE.gray();
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,y,-10),block.defaultBlockState());
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(10,y,x),block.defaultBlockState());
                    level.setBlockAndUpdate(BlockPos.containing(origin).offset(-10,y,x),block.defaultBlockState());
                    // Leave the spectator's sightline clear beyond the rail.
                    if(Math.abs(x)>2 || y>4)
                        level.setBlockAndUpdate(BlockPos.containing(origin).offset(x,y,10),block.defaultBlockState());
                }
                camera(observer,0);
            });
            c.runOnClient(mc -> {
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.fov().set(43);
            });
            c.waitTicks(10);
            world.getConnection().waitForChunksRender();
            world.getServer().runOnServer(server -> camera(server.getPlayerList().getPlayers().getFirst(),0,5.73,2.11));
            c.waitTicks(5);
            for(int i=0;i<MastersRules.SCHOOLS;i++){
                String school=MastersRules.schoolId(i);
                c.runOnClient(mc->BladeStand.hang(school,origin));
                c.waitTicks(5);
                c.runOnClient(mc->BladeStand.verify());
                c.takeScreenshot(TestScreenshotOptions.of("stand_"+school).disableCounterPrefix());
            }
            c.runOnClient(mc->BladeStand.clear());
            for(int n=0;n<MastersRules.SCHOOLS;n++) {
                int school=n;
                String key=MastersRules.schoolId(n);
                world.getServer().runOnServer(server -> {
                    if(master!=null) master.discard();
                    master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
                    if(master==null) throw new AssertionError("Missing sword master");
                    if(MethodsBMasters.owns(school)) master.setPackSchool(school);
                    else master.setDiscipline(school);
                    master.setNoAi(true);
                    master.snapTo(origin.x,origin.y,origin.z,0,0);
                    master.setYHeadRot(0);
                    master.setYBodyRot(0);
                    master.holdPose(0);
                    level.addFreshEntity(master);
                    camera(server.getPlayerList().getPlayers().getFirst(),0,3.57,1.18);
                });
                c.waitTicks(9);
                c.runOnClient(mc->{
                    if(!(mc.level.getEntity(master.getId()) instanceof SwordMaster view)
                            || !view.method().id().equals(key) || view.state(AuraFighter.DRAWN))
                        throw new AssertionError(key+" posed fitting");
                });
                c.takeScreenshot(TestScreenshotOptions.of("robe_"+key).disableCounterPrefix());
                // Leave the front and guard comparisons at their historical FOV.
                // The fitted angle keeps the shoulder, the near ear and the
                // mouth of the scabbard visible at the same time.
                int angle=switch(key) {
                    case "stone","dawn","thunder" -> -5;
                    case "gale","crimson","ember","iron" -> -18;
                    case "echo","verdant","hollow","venom" -> -11;
                    default -> -14;
                };
                c.runOnClient(mc->mc.options.fov().set(33));
                world.getServer().runOnServer(server->camera(server.getPlayerList().getPlayers().getFirst(),
                        angle,4.23,1.125));
                c.waitTicks(6);
                c.takeScreenshot(TestScreenshotOptions.of("cut_"+key).disableCounterPrefix());
                world.getServer().runOnServer(server->camera(server.getPlayerList().getPlayers().getFirst(),
                        angle,1.762,1.763));
                c.waitTicks(6);
                c.runOnClient(mc->{
                    if(!(mc.level.getEntity(master.getId()) instanceof SwordMaster face)
                            || !face.method().id().equals(key) || face.state(AuraFighter.DRAWN))
                        throw new AssertionError(key+" changed during close view");
                });
                c.takeScreenshot(TestScreenshotOptions.of("brow_"+key).disableCounterPrefix());
                // Straddle the real 24 block change in detail. The camera,
                // distance test and fitted skin are the ordinary game ones.
                for(boolean far:new boolean[]{false,true}){
                    world.getServer().runOnServer(server->camera(server.getPlayerList().getPlayers().getFirst(),
                            0,far?24.76:23.22,1.119));
                    c.waitTicks(6);
                    c.runOnClient(mc->{
                        if(!(mc.level.getEntity(master.getId()) instanceof SwordMaster shown)
                                || !shown.method().id().equals(key)
                                || (mc.player.getEyePosition().distanceToSqr(shown.position())>24*24)!=far)
                            throw new AssertionError(key+" wrong viewing distance");
                    });
                    c.takeScreenshot(TestScreenshotOptions.of((far?"beyond_":"within_")+key).disableCounterPrefix());
                }
                c.runOnClient(mc->mc.options.fov().set(43));
                world.getServer().runOnServer(server->{
                    master.holdPose(AuraFighter.BOW | AuraFighter.DRAWN);
                    camera(server.getPlayerList().getPlayers().getFirst(),-13,6.79,1.91);
                });
                c.waitFor(mc->mc.level.getEntity(master.getId()) instanceof SwordMaster view
                    && view.pose(AuraFighter.BOW,0)>.96F && view.pose(AuraFighter.DRAWN,0)>.96F,19);
                c.waitTicks(3);
                c.takeScreenshot(TestScreenshotOptions.of("salute_"+key).disableCounterPrefix());
                world.getServer().runOnServer(server->master.holdPose(AuraFighter.DRAWN));
                for(String view : List.of("guard","side","front","face","turn")) {
                    world.getServer().runOnServer(server -> camera(server.getPlayerList().getPlayers().getFirst(),
                        switch(view) { case "guard" -> -33; case "side" -> -83; case "turn" -> 136; default -> 0; },
                        view.equals("face") || view.equals("turn") ? 4.36 : 6.93,
                        view.equals("face") || view.equals("turn") ? 1.38 : 1.86));
                    c.waitTicks(view.equals("guard")?12:5);
                    c.runOnClient(mc -> {
                        var visible=mc.level.getEntity(master.getId());
                        if(!(visible instanceof SwordMaster m) || !m.method().id().equals(key)
                                || !m.state(AuraFighter.DRAWN) || m.attackAnimation()!=0)
                            throw new AssertionError("Expected "+key+" at rest with weapon drawn");
                    });
                    c.takeScreenshot(TestScreenshotOptions.of(view+"_"+key).disableCounterPrefix());
                }
                world.getServer().runOnServer(server -> {
                    camera(server.getPlayerList().getPlayers().getFirst(),-21);
                    if(!master.raiseGuard()) throw new AssertionError(key+" could not guard");
                });
                c.waitFor(mc -> mc.level.getEntity(master.getId()) instanceof SwordMaster view
                    && view.pose(AuraFighter.GUARD,0)>.95F,18);
                c.takeScreenshot(TestScreenshotOptions.of("block_"+key).disableCounterPrefix());
                world.getServer().runOnServer(server ->
                    master.guardBroken(level,server.getPlayerList().getPlayers().getFirst()));
                c.waitFor(mc -> mc.level.getEntity(master.getId()) instanceof SwordMaster view
                    && !view.state(AuraFighter.GUARD) && view.pose(AuraFighter.STAGGER,0)>.95F,18);
                c.waitTicks(3);
                c.takeScreenshot(TestScreenshotOptions.of("break_"+key).disableCounterPrefix());
            }
            // A real admission with the shorter gauntlet countdown. Let
            // the server set the salute and lower it before damage opens.
            world.getServer().runOnServer(server->{
                master.discard();
                var guest=server.getPlayerList().getPlayers().getFirst();
                guest.teleportTo(level,origin.x,origin.y,origin.z,Set.of(),-90,0,false);
                guest.setGameMode(GameType.SURVIVAL);
                master=SwordMaster.gauntletTrial(guest,MastersRules.EMBER);
                if(master==null)throw new AssertionError("Admission to the short round");
                master.snapTo(master.getX(),master.getY(),master.getZ(),90,0);
                master.setYHeadRot(90);
                master.setYBodyRot(90);
            });
            c.waitFor(mc->mc.level.getEntity(master.getId()) instanceof SwordMaster view && view.pose(AuraFighter.BOW,0)>.95f,40);
            c.takeScreenshot(TestScreenshotOptions.of("answered").disableCounterPrefix());
            world.getServer().runOnServer(server->{
                if(master.started() || master.attackAnimation()!=0 || !master.state(AuraFighter.BOW))
                    throw new AssertionError("Hostile preparation");
            });
            c.waitFor(mc->mc.level.getEntity(master.getId()) instanceof SwordMaster view && view.pose(AuraFighter.BOW,0)<.01f,40);
            c.waitTicks(21);
            world.getServer().runOnServer(server->{
                if(!master.started() || master.state(AuraFighter.BOW))throw new AssertionError("Salute survived opening");
                master.discard();
            });
        } finally {
            if(previous==null) System.clearProperty("wildercord.masterRig");
            else System.setProperty("wildercord.masterRig",previous);
            c.runOnClient(mc -> { BladeStand.clear(); MastersNpcCaptureProbe.end(); saved.restore(mc); });
        }
    }

    private void camera(ServerPlayer observer,double angle) {
        camera(observer,angle,6.93,1.86);
    }

    private void camera(ServerPlayer observer,double angle,double distance,double height) {
        double a=Math.toRadians(angle);
        Vec3 camera=origin.add(distance*Math.sin(a),height-observer.getEyeHeight(),distance*Math.cos(a));
        Vec3 look=origin.add(0,height,0).subtract(camera.add(0,observer.getEyeHeight(),0));
        float yaw=(float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        observer.teleportTo(level,camera.x,camera.y,camera.z,Set.of(),yaw,pitch,false);
    }
}
