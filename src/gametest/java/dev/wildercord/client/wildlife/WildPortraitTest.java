package dev.wildercord.client.wildlife;

import dev.wildercord.Wildercord;
import dev.wildercord.wildlife.LumenStag;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static java.lang.Math.*;

/** Daylight views of the registered animals, followed by a young animal
 * and its characteristic response. No dummy renderer or client models. */
public final class WildPortraitTest implements FabricClientGameTest {
    private record Study(String name,float yaw,double focus,double distance,double incline) {}
    private static final List<Study> STUDIES=List.of(
        new Study("lumen_stag",-41,1.22,2.55,3),
        new Study("rimehare",53,.39,.96,6),
        new Study("thistle_hedgehog",-55,.31,.77,5),
        new Study("glimmerwing",180,1.23,.56,84),
        new Study("cinderfox",46,.56,1.53,4),
        new Study("mossback_tortoise",-63,.7,2.26,7)
    );

    private static void face(Mob mob,float angle) {
        mob.setYRot(angle);
        mob.setYBodyRot(angle);
        mob.setYHeadRot(angle);
    }

    private static void record(ClientGameTestContext c,Consumer<String> command,
                               Study study,String frame,double mult,double center,double pitch) {
        double range=study.distance*mult;
        double tilt=toRadians(pitch);
        // Rotate the observer instead of forcing the head to turn on
        // a stationary body. Keep the stag's muzzle in the portrait.
        double bearing=frame.equals("front")?study.yaw:0;
        double offset=frame.equals("plate")?(study.name.equals("lumen_stag")?.61:.37):0;
        double x=-sin(toRadians(bearing))*range*cos(tilt)-sin(toRadians(study.yaw))*offset;
        double z=cos(toRadians(bearing))*range*cos(tilt)+cos(toRadians(study.yaw))*offset;
        // sin(180°) is tiny but nonzero. A scientific-notation coordinate
        // left the observer at the previous long shot of the moth.
        command.accept(String.format(Locale.ROOT,"tp @a %.6f %.6f %.6f %.2f %.2f",
            x,181+center+sin(tilt)*range-1.62,z,180+bearing,pitch));
        c.waitTicks(7);
        if(frame.startsWith("wings_")){
            // Wait for natural extension. A glide can last longer than
            // one wingbeat. Keep the shot even if it continues to glide.
            for(int i=0;i<23;i++){
                if(c.computeOnClient(mc->{
                    float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                    for(var e:mc.level.entitiesForRendering()){
                        if(e instanceof dev.wildercord.wildlife.Glimmerwing moth) {
                            double phase=moth.flapPhaseO+(moth.flapPhase-moth.flapPhaseO)*partial;
                            return abs(WildMotion.foreAngle(phase,moth.flapStrength))<.36;
                        }
                    }
                    return false;
                }))break;
                c.waitTicks(1);
            }
        }
        c.takeScreenshot(TestScreenshotOptions.of("field_"+study.name+"_"+frame).disableCounterPrefix());
    }

    @Override public void runTest(ClientGameTestContext c) {
        boolean hidden=c.computeOnClient(mc->mc.gui.hud.isHidden());
        try(var world=c.worldBuilder().create()) {
            c.waitTicks(24);
            var server=world.getServer();
            Consumer<String> command=s->server.runCommand(s);
            for(String instruction:List.of("gamerule spawn_mobs false","time set 4000","weather clear",
                    "fill -14 180 -14 14 180 14 grass_block",
                    "fill -14 181 -14 14 197 -14 brown_terracotta",
                    "fill -14 181 -14 -14 197 14 brown_terracotta",
                    "fill 14 181 -14 14 197 14 brown_terracotta",
                    "gamemode spectator @a","tp @a 0 181 4 180 0"))command.accept(instruction);
            c.waitTicks(21);
            c.runOnClient(mc->{
                if(!hidden)mc.gui.hud.toggle();
                mc.gui.toastManager().clear();
            });
            for(var study:STUDIES) {
                int id=server.computeOnServer(s->{
                    var level=s.overworld();
                    var type=BuiltInRegistries.ENTITY_TYPE.getValue(Wildercord.id(study.name));
                    if(type==null || !(type.create(level,EntitySpawnReason.COMMAND) instanceof Mob mob))
                        throw new AssertionError("No such animal "+study.name);
                    mob.snapTo(0,study.name.equals("glimmerwing")?182.1:181,0,study.yaw,0);
                    face(mob,study.yaw);
                    mob.setNoAi(true);
                    mob.setNoGravity(true);
                    mob.setPersistenceRequired();
                    if(!level.addFreshEntity(mob))throw new AssertionError(study.name);
                    return mob.getId();
                });
                c.waitTicks(11);
                c.runOnClient(mc->{
                    if(!(mc.level.getEntity(id) instanceof Mob mob))
                        throw new AssertionError("Not tracked "+study.name);
                    var renderer=mc.getEntityRenderDispatcher().getRenderer(mob);
                    if(!(renderer instanceof WildlifeRenderer<?,?> animal)
                        || !animal.sculpted(new WildlifeRenderState()))
                        throw new AssertionError("Field mesh unavailable "+study.name);
                    var invisible=new WildlifeRenderState();
                    invisible.isInvisible=true;
                    if(animal.sculpted(invisible))throw new AssertionError("Visible invisible animal");
                });
                record(c,command,study,"profile",1,study.focus,study.incline);
                record(c,command,study,"distance",max(2.1,5.8/study.distance),study.focus,7);
                if(study.name.equals("lumen_stag"))record(c,command,study,"plate",.51,1.72,2);
                if(study.name.equals("cinderfox"))record(c,command,study,"plate",.68,.78,3);
                record(c,command,study,"front",1.13,study.focus,study.name.equals("glimmerwing")?21:study.incline);
                if(study.name.equals("mossback_tortoise")) {
                    for(var garden:dev.wildercord.wildlife.WildlifeRules.Garden.values()){
                        server.runOnServer(s->((dev.wildercord.wildlife.MossbackTortoise)s.overworld().getEntity(id)).setGarden(garden));
                        record(c,command,study,"grove_"+garden.ordinal(),1.08,study.focus,18);
                    }
                }
                if(study.name.equals("glimmerwing")) {
                    for(int i=0;i<3;i++) {
                        int variant=i;
                        server.runOnServer(s->((dev.wildercord.wildlife.Glimmerwing)s.overworld().getEntity(id)).setVariant(variant));
                        record(c,command,study,"wings_"+i,1.06,study.focus,82);
                        c.runOnClient(mc->{
                            var moth=(dev.wildercord.wildlife.Glimmerwing)mc.level.getEntity(id);
                            if(moth.variant()!=variant)throw new AssertionError("Lost palette "+variant);
                        });
                        c.waitTicks(2);
                        record(c,command,study,"turn_"+i,1.06,study.focus,71);
                    }
                }
                if(study.name.equals("rimehare")){
                    // A living visitor makes a still hare sit up. Keep
                    // their feet on the lawn and photograph that response.
                    command.accept("tp @a 0 181 3 180 18");
                    command.accept("gamemode creative @a");
                    c.waitTicks(13);
                    c.runOnClient(mc->{
                        var hare=(dev.wildercord.wildlife.Rimehare)mc.level.getEntity(id);
                        if(hare.alert<.94F)throw new AssertionError("Visitor not noticed "+hare.alert);
                    });
                    record(c,command,study,"listen",1.86,.68,32);
                    command.accept("gamemode spectator @a");
                    c.waitTicks(13);
                }
                if(study.name.equals("lumen_stag")) {
                    server.runOnServer(s->((LumenStag)s.overworld().getEntity(id)).setPoseState(LumenStag.GRAZING,46));
                    c.waitTicks(16);
                    record(c,command,study,"graze",1.14,.87,8);
                    server.runOnServer(s->((LumenStag)s.overworld().getEntity(id)).setPoseState(LumenStag.IDLE,0));
                    c.waitTicks(18);
                }
                if(server.computeOnServer(s->s.overworld().getEntity(id) instanceof net.minecraft.world.entity.TamableAnimal)) {
                    server.runOnServer(s->((net.minecraft.world.entity.TamableAnimal)s.overworld().getEntity(id)).setInSittingPose(true));
                    c.waitTicks(14);
                    record(c,command,study,"rest",1.12,study.focus,study.incline);
                    if(study.name.equals("cinderfox"))record(c,command,study,"cinder",.74,.68,4);
                    server.runOnServer(s->((net.minecraft.world.entity.TamableAnimal)s.overworld().getEntity(id)).setInSittingPose(false));
                    c.waitTicks(14);
                }
                if(server.computeOnServer(s->s.overworld().getEntity(id) instanceof Animal)) {
                    server.runOnServer(s->((Animal)s.overworld().getEntity(id)).setBaby(true));
                    c.waitTicks(7);
                    record(c,command,study,"young",.76,study.focus*.58,study.incline);
                }
                if(study.name.equals("lumen_stag")){
                    int antler=server.computeOnServer(s->{
                        var animal=(LumenStag)s.overworld().getEntity(id);
                        animal.setBaby(false);
                        var drop=animal.shed(s.overworld(),null);
                        if(drop==null || animal.shed(s.overworld(),null)!=null)
                            throw new AssertionError("Expected exactly one antler");
                        return drop.getId();
                    });
                    c.waitTicks(15);
                    c.runOnClient(mc->{
                        var stag=(LumenStag)mc.level.getEntity(id);
                        if(!stag.shedToday() || stag.bow<.9F || stag.isBaby())
                            throw new AssertionError("The antler fell without a bow");
                    });
                    record(c,command,study,"shed",1.09,.99,5);
                    server.runOnServer(s->{
                        var drop=s.overworld().getEntity(antler);
                        if(drop!=null)drop.discard();
                    });
                }
                if(study.name.equals("thistle_hedgehog")){
                    server.runOnServer(s->{
                        var hog=(dev.wildercord.wildlife.ThistleHedgehog)s.overworld().getEntity(id);
                        hog.setBaby(false);
                        // The server decrements the emergency curl in customServerAiStep.
                        hog.setNoAi(false);
                        hog.setNoGravity(false);
                        hog.hurtServer(s.overworld(),s.overworld().damageSources().generic(),1);
                    });
                    c.waitTicks(12);
                    c.runOnClient(mc->{
                        var hog=(dev.wildercord.wildlife.ThistleHedgehog)mc.level.getEntity(id);
                        if(hog.curl<.96F)throw new AssertionError("Did not curl "+hog.curl);
                    });
                    record(c,command,study,"curl",1,study.focus,study.incline);
                    for(int i=0;i<48 && server.computeOnServer(s->
                        ((dev.wildercord.wildlife.ThistleHedgehog)s.overworld().getEntity(id)).curlLeft()
                            >dev.wildercord.wildlife.HedgehogRules.PEEK_TICKS);i++)c.waitTicks(2);
                    c.waitTicks(7);
                    c.runOnClient(mc->{
                        var hog=(dev.wildercord.wildlife.ThistleHedgehog)mc.level.getEntity(id);
                        if(abs(hog.curl-.55F)>.02F)throw new AssertionError("Missing peek "+hog.curl);
                    });
                    record(c,command,study,"peek",1,study.focus,study.incline);
                }
                if(study.name.equals("mossback_tortoise")){
                    server.runOnServer(s->{
                        var animal=(Animal)s.overworld().getEntity(id);
                        animal.setBaby(false);
                        animal.hurtServer(s.overworld(),s.overworld().damageSources().generic(),1);
                    });
                    c.waitTicks(11);
                    record(c,command,study,"tucked",1.1,.56,study.incline);
                }
                server.runOnServer(s->s.overworld().getEntity(id).discard());
                c.waitTicks(5);
            }
        } finally {
            c.runOnClient(mc->{if(hidden!=mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        }
    }
}
