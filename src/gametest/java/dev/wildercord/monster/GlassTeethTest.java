package dev.wildercord.monster;

import dev.wildercord.Wildercord;
import dev.wildercord.client.monster.SandmawWyrmRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static dev.wildercord.monster.SandmawRules.*;

/** An observer sees all three gouts, then a simulated challenger
 * stays inside the mark. Inspect the actual renderer and loaded rig. */
public final class GlassTeethTest extends CombatGallery {
    private static final String PREFIX="animation.sandmaw_wyrm.";
    private int id,slot;
    private BedrockGeoRig mesh;
    private long start;
    private Vec3 aim;
    private int marked;

    @Override protected void record(){
        client.runOnClient(mc->{
            mesh=BedrockGeoRig.load(Wildercord.id("models/entity/overhaul/sandmaw_wyrm.geo.json"),
                Wildercord.id("animations/entity/overhaul/sandmaw_wyrm.animation.json"));
            var pose=mesh.socket("cowl",PREFIX+"idle",0,PREFIX+"plunge",1,1);
            var lip=pose.transformPosition(new Vector3f(0,9.25F,-20.4F)).mul(.91F/16);
            check(Math.hypot(lip.x,lip.z)<.001 && Math.abs(lip.y-.476)<.002,"Missed landing "+lip);
        });
        server(()->begin(SPIT));
        for(int volley=0;volley<3;volley++){
            int n=volley;
            client.waitFor(mc->{
                var wyrm=(SandmawWyrm)mc.level.getEntity(id);
                return wyrm!=null && wyrm.since(0)>=SPIT_TELL+n*SPIT_GOUT+2;
            },45);
            inspect(SPIT,n);
            shot("grit_fan_"+n);
        }
        server(()->{
            check(target.getHealth()<HEALTH,"No damage in live fan");
            clear();
            begin(GULP);
        });
        until(()->age()>=GULP_TELL+4,45);
        shot("grit_descend");
        until(()->age()>=GULP_TELL+GULP_PLUNGE+6,24);
        inspect(GULPED,0);
        shot("grit_catch");
        server(()->{
            check(marked>=4 && target.getHealth()<HEALTH,"No victim at the lip");
            clear();
        });
    }

    private int age(){return (int)(level.getGameTime()-start);}

    private void begin(int move) {
        slot=move;
        challenger(origin.add(0,0,move==SPIT?8:6.5));
        var wyrm=MonsterContent.SANDMAW_WYRM.create(level,EntitySpawnReason.COMMAND);
        check(wyrm!=null,"Missing wyrm");
        actor=wyrm;
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYBodyRot(0);actor.setYHeadRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        wyrm.posture(move==SPIT);
        id=actor.getId();
        start=level.getGameTime();
        aim=target.getEyePosition().subtract(origin.add(0,3.63*.85,1.12)).normalize();
        wyrm.begin(level,move,target);
        if(move==SPIT)camera(5.71,4.52,8.69,0,2.76,1.92);
        else camera(6.97,3.58,12.45,0,1.84,5.67);
    }

    @Override protected void verifyTick(){
        if(slot==GULP && ((SandmawWyrm)actor).move()==GULPED){
            check(actor.position().distanceTo(origin.add(0,0,6.5))<.12,"Gulp did not reach print");
            marked++;
        }
    }

    private void inspect(int move,int n){
        client.runOnClient(mc->{
            var wyrm=(SandmawWyrm)mc.level.getEntity(id);
            check(wyrm!=null && wyrm.move()==move,"Wrong client state for "+move);
            Object renderer=mc.getEntityRenderDispatcher().getRenderer(wyrm);
            check(renderer instanceof SandmawWyrmRenderer,"Unexpected wyrm renderer");
            var r=(SandmawWyrmRenderer)renderer;
            var view=r.createRenderState();
            r.extractRenderState(wyrm,view,0);
            var a=view.action;
            check(a!=null && a.weight()==1 && a.clip().equals(move==SPIT?"grit":"m9"),"Wrong jaws "+a);
            var matrix=mesh.socket("cowl",PREFIX+"idle",0,PREFIX+a.clip(),a.seconds(),1,a.shift());
            var point=matrix.transformPosition(new Vector3f(0,9.25F,move==SPIT?-12:-18)).mul(view.scale/16);
            double yaw=Math.toRadians(view.yaw);
            var center=new Vec3(-point.x,point.y,-point.z).yRot((float)-yaw);
            if(move==SPIT){
                var ray=matrix.transformDirection(new Vector3f(0,0,-1)).normalize();
                var direction=new Vec3(-ray.x,ray.y,-ray.z).yRot((float)-yaw);
                var target=aim.yRot((float)Math.toRadians((n-1)*SPIT_FAN));
                check(center.distanceTo(new Vec3(0,3.63*.85,1.12))<.003,"Nozzle offset "+center);
                check(direction.distanceTo(target)<.004,"Grit missed bearing "+direction+" vs "+target);
            }else check(center.distanceTo(new Vec3(0,2.73,1.42))<.003,"Teeth off hold "+center);
            System.out.println("GLASS_TEETH action="+a+" bearing="+view.yaw+" mouth="+center);
        });
    }
}
