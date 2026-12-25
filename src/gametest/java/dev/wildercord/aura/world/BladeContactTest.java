package dev.wildercord.aura.world;

import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/** The camera is the survival challenger. Keep the exact same enemy,
 * attack and distance for the standing and physical dodge controls.
 * Use actual crouch and jump inputs. No scripted damage or resized box. */
public final class BladeContactTest implements FabricClientGameTest {
    private static final float HEALTH=260;
    private static volatile BladeContactTest active;
    static {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var t=active;
            if(t!=null && t.level.getServer()==server && t.armed && !t.done) t.observe();
        });
    }
    private ServerPlayer player;
    private ServerLevel level;
    private Vec3 origin;
    private SwordMaster master;
    private SchoolForms.Form form;
    private boolean armed,dodge,done;
    private long began;
    private String failure;
    private int hits,counters;

    @Override public void runTest(ClientGameTestContext c) {
        var options=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        var oldTrails=MagicQuality.bladeTrails;
        String setting=System.getProperty("wildercord.masterRig");
        System.setProperty("wildercord.masterRig","true");
        try(var w=c.worldBuilder().create()) {
            c.waitTicks(35);
            for(var command:List.of("difficulty normal","gamerule spawn_mobs false","gamerule natural_health_regeneration false",
                    "gamerule advance_time false","time set 3000","weather clear"))
                w.getServer().runCommand(command);
            w.getServer().runOnServer(server -> {
                player=server.getPlayerList().getPlayers().getFirst();
                level=player.level();
                origin=new Vec3(player.getBlockX()+.5,181,player.getBlockZ()+.5);
                for(int x=-10;x<=10;x++) for(int z=-9;z<=12;z++) {
                    var here=BlockPos.containing(origin).offset(x,-1,z);
                    var material=x%4==0 || z%4==0?Blocks.POLISHED_BLACKSTONE_BRICKS:Blocks.DEEPSLATE_TILES;
                    level.setBlockAndUpdate(here,material.defaultBlockState());
                    if(Math.abs(x)==9 || z==-8 || z==11) {
                        for(int h=1;h<=(x%4==0 || z%4==0?4:1);h++)
                            level.setBlockAndUpdate(here.above(h),(h==4?Blocks.OCHRE_FROGLIGHT:
                                h==1?Blocks.POLISHED_DEEPSLATE:Blocks.DEEPSLATE_BRICKS).defaultBlockState());
                    }
                }
                player.setGameMode(GameType.SURVIVAL);
                player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH);
                reset();
                active=this;
            });
            c.runOnClient(mc -> {
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.fov().set(78);
            });
            w.getConnection().waitForChunksRender();
            c.waitTicks(30);
            for(int school=0;school<16;school++) play(c,w,1200+4*school,false,true);
            // The three differently angled high cuts are visible even
            // with optional blade trails disabled.
            c.runOnClient(mc -> { MagicQuality.bladeTrails=MagicQuality.Trails.OFF; });
            for(int id:new int[]{1219,1247,1249,1203,1208,1248}) {
                play(c,w,id,false,false);
                play(c,w,id,true,false);
            }
            check(hits==22 && counters==6,"Expected 22 standing controls and six escapes");
            System.out.println("SWORD_CONTACT_POV "+hits+" contacts "+counters+" input escapes");
        } finally {
            active=null;
            if(setting==null) System.clearProperty("wildercord.masterRig");
            else System.setProperty("wildercord.masterRig",setting);
            c.runOnClient(mc -> {
                MagicQuality.bladeTrails=oldTrails;
                MastersNpcCaptureProbe.end();
                options.restore(mc);
            });
        }
    }

    private void reset() {
        if(master!=null) master.discard();
        player.removeAllEffects();
        player.setHealth(HEALTH);
        player.setDeltaMovement(Vec3.ZERO);
        player.teleportTo(level,origin.x,origin.y,origin.z+4,Set.of(),180,9,false);
    }

    private void play(ClientGameTestContext c,TestSingleplayerContext w,int id,boolean evade,boolean natural) {
        var selected=SchoolForms.byId(id);
        boolean high=selected.beats().getFirst().plane()==SchoolForms.Plane.HIGH;
        String key=selected.combo().key()+(evade?"_dodge":natural?"_open":"_stand");
        w.getServer().runOnServer(server -> {
            armed=false;
            reset();
            form=selected;
            dodge=evade;
            failure=null;
            done=false;
            master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            check(master!=null,"Master registration");
            if(MethodsBMasters.owns(form.school())) master.setPackSchool(form.school());
            else master.setDiscipline(form.school());
            master.snapTo(origin.x,origin.y,origin.z,0,0);
            master.setYHeadRot(0);
            master.setYBodyRot(0);
            level.addFreshEntity(master);
        });
        c.waitTicks(12);
        w.getServer().runOnServer(server -> {
            master.mobInteract(player,InteractionHand.MAIN_HAND);
            master.mobInteract(player,InteractionHand.MAIN_HAND);
            check(SwordMaster.ready(player)==1,"Trial admission");
            master.setTarget(player);
        });
        w.getServer().waitFor(server->master.started(),20);
        if(!natural) w.getServer().runOnServer(server -> {
            check(master.beginNamedTechnique(selected.combo().key()),"Cannot start "+key);
        });
        w.getServer().waitFor(server->master.edgeTick()>0,60);
        w.getServer().runOnServer(server -> {
            check(master.technique()==id && master.edgeTick()==form.combo().impact(0),"Opener "+key+" got "+master.technique());
            began=level.getGameTime()-(long)master.attackElapsed(0);
            armed=true;
        });
        try {
            w.getServer().waitFor(server->remaining()<=7,40);
            if(evade) {
                if(high) c.getInput().holdKey(o->o.keyShift);
                else c.getInput().holdKey(o->o.keyJump);
            }
            w.getServer().waitFor(server->remaining()<=5,20);
            c.takeScreenshot(TestScreenshotOptions.of("sight_"+key).disableCounterPrefix());
            w.getServer().waitFor(server->done,30);
            check(failure==null,key+" "+failure);
        } finally {
            if(evade && high) c.getInput().releaseKey(o->o.keyShift);
            if(evade && !high) c.getInput().releaseKey(o->o.keyJump);
            w.getServer().runOnServer(server -> {
                armed=false;
                master.discard();
            });
        }
        c.waitTicks(6);
    }

    private long remaining() { return began+form.combo().impact(0)-level.getGameTime(); }

    private void observe() {
        if(remaining()>0) {
            if(player.getHealth()<HEALTH) { failure="Damage during intent";done=true; }
            return;
        }
        boolean contact=player.getHealth()<HEALTH;
        var bounds=player.getBoundingBox();
        String sig=form.combo().key()+" evade="+dodge+" delta="+(player.getY()-origin.y)
            +" height="+bounds.getYsize()+" hp="+player.getHealth()+" tick="+remaining();
        System.out.println("SWORD_CONTACT "+sig);
        if(remaining()!=0 || contact==dodge) failure=sig;
        else if(!dodge && (player.getLastDamageSource()==null || player.getLastDamageSource().getEntity()!=master))
            failure="Wrong source "+sig;
        else if(dodge && form.beats().getFirst().plane()==SchoolForms.Plane.FLOOR && player.getY()<origin.y+.65)
            failure="No jump "+sig;
        else if(dodge && form.beats().getFirst().plane()==SchoolForms.Plane.HIGH && bounds.getYsize()>1.51)
            failure="No crouch "+sig;
        else if(dodge) counters++;
        else hits++;
        done=true;
    }

    private static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
}
