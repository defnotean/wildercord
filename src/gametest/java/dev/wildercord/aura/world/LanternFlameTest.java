package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import dev.wildercord.client.auraworld.LanternBearerRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.gametest.CombatGallery;
import java.util.List;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static dev.wildercord.aura.world.LanternBearerRules.*;

/** Night graveyard, simulated challenger and ordinary observing client.
 * Check the socket in the loaded mesh and the actual emitted poses. */
public final class LanternFlameTest extends CombatGallery {
    private static final String ANIM="animation.lantern_bearer.";
    private int id,slot,releases;
    private long began;
    private BedrockGeoRig mesh;

    @Override protected void record(){
        world.getServer().runCommand("time set midnight");
        client.waitTicks(8);
        client.runOnClient(mc->mesh=BedrockGeoRig.load(
                Wildercord.id("models/entity/overhaul/lantern_bearer.geo.json"),
                Wildercord.id("animations/entity/overhaul/lantern_bearer.animation.json")));
        server(()->start(WISPS));
        until(()->age()>=11,32);
        checkAct(WISPS,"orbit");
        shot("flame_thrown");
        until(()->age()>=21,25);
        checkAct(WISPS,"orbit");
        shot("flame_orbit");
        until(()->age()>=WISP_TELL+(WISP_COUNT_ROUSED-1)*WISP_EVERY+1,36);
        server(()->{
            check(releases==WISP_COUNT_ROUSED,"Missing client-bound wisp source "+releases);
            clear();
        });
        server(()->start(GRAVES));
        until(()->age()>=GRAVE_TELL+7,48);
        checkAct(GRAVES,"grave");
        shot("flame_spade");
        server(this::clear);
        server(()->start(HOOK));
        until(()->age()>=HOOK_TELL+8,43);
        checkAct(SNAGGED,"snag");
        shot("flame_caught");
        server(()->{
            check(target.getHealth()==HEALTH,"Missed hook struck the challenger");
            clear();
        });
        server(()->start(RITE));
        until(()->age()>=16,35);
        checkAct(RITE,"rite");
        shot("flame_high");
        until(()->age()>=28,31);
        checkAct(RITE,"rite");
        shot("flame_rite");
        server(this::clear);
    }

    private void checkAct(int move,String name){
        client.runOnClient(mc->{
            var e=(LanternBearer)mc.level.getEntity(id);
            check(e!=null && e.move()==move,"Lost bearer state "+move);
            Object renderer=mc.getEntityRenderDispatcher().getRenderer(e);
            check(renderer instanceof LanternBearerRenderer,"Unexpected bearer renderer");
            var r=(LanternBearerRenderer)renderer;
            var state=r.createRenderState();
            r.extractRenderState(e,state,0);
            var act=state.action;
            check(act!=null && act.clip().equals(name) && act.weight()==1,"Wrong pose "+act);
            var local=mesh.socket("beacon",ANIM+"idle",0,ANIM+name,act.seconds(),1,act.shift())
                .transformPosition(new Vector3f()).mul(state.scale/16);
            double angle=Math.toRadians(state.yaw);
            double c=Math.cos(angle),s=Math.sin(angle);
            var actual=new Vec3(-c*local.x+s*local.z,local.y+state.offset,-s*local.x-c*local.z);
            var expected=e.lamp().subtract(e.position());
            check(actual.distanceTo(expected)<.003,"Fire drifted "+actual+" vs "+expected);
            if(move==WISPS){
                double phase=e.elapsed(0)*.9;
                var top=new Vec3(Math.cos(phase)*1.1,4.1,Math.sin(phase)*1.1);
                check(actual.distanceTo(top)<.003,"Cage off orbit "+actual+" vs "+top);
            }else if(move==GRAVES){
                var point=mesh.socket("staff",ANIM+"idle",0,ANIM+name,act.seconds(),1)
                    .transformPosition(new Vector3f(0,-37.49F,0)).mul(state.scale/16);
                var grave=new Vector3f(0,-.56F*state.scale/16,-1.1F);
                check(point.distance(grave)<.003F,"Spade missed the grave "+point);
            }else if(move==RITE){
                check(Math.abs(actual.y-4.3)<.002,"Lantern not raised "+actual);
            }
            System.out.println("LANTERN_FLAME action="+act+" rendered="+actual+" fire="+expected);
        });
    }

    private int age(){return (int)(level.getGameTime()-began);}

    private void start(int move){
        slot=move;
        challenger(origin.add(0,0,move==WISPS?6:4));
        var bearer=Guardians.LANTERN_BEARER.create(level,EntitySpawnReason.COMMAND);
        check(bearer!=null,"Missing bearer");
        var field=BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19));
        bearer.bind(center,0,field,center.above(7),List.of());
        bearer.setRoused(move==WISPS);
        bearer.snapTo(origin.x,origin.y,origin.z,0,0);
        bearer.setYHeadRot(0);bearer.setYBodyRot(0);
        level.addFreshEntity(bearer);
        bearer.setTarget(target);
        actor=bearer;
        id=actor.getId();
        began=level.getGameTime();
        bearer.begin(level,move,target,false);
        if(move==RITE || move==WISPS)camera(-3.17,1.76,8.84,0,2.61,.71);
        else if(move==GRAVES)camera(-3.31,.43,6.41,0,1.81,1.17);
        else camera(4.31,1.14,9,0,1.47,2.81);
    }

    @Override protected void verifyTick(){
        if(slot==HOOK && age()==4)moveTarget(origin.add(5,0,3));
        int tick=age()-WISP_TELL;
        if(slot!=WISPS || tick<0 || tick%WISP_EVERY!=0 || tick/WISP_EVERY>=WISP_COUNT_ROUSED)return;
        var e=(LanternBearer)actor;
        double angle=age()*.9;
        var original=e.position().add(1.1*Math.cos(angle),4.1,1.1*Math.sin(angle));
        check(e.lamp().distanceTo(original)<.001,"Wisp spawn diverged from the flame");
        releases++;
    }
}
