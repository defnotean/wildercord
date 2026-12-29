package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import dev.wildercord.client.auraworld.HollowMatronRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.joml.Vector3f;

import static dev.wildercord.aura.world.HollowMatronRules.*;

/** Move the simulated challenger past a committed bite and watch a
 * real Matron strain against the two punctures for the full opening. */
public final class MatronSnagTest extends CombatGallery {
    private int id;
    private int held;
    private long began;
    private BedrockGeoRig mesh;

    @Override protected void record() {
        client.runOnClient(mc -> {
            mesh=BedrockGeoRig.load(Wildercord.id("models/entity/overhaul/hollow_matron.geo.json"),
                Wildercord.id("animations/entity/overhaul/hollow_matron.animation.json"));
            for(int k=0;k<=4*STUCK_TICKS;k++)checkAnchors("m20",k/80F);
            for(int move:new int[]{SPIT,REEL}){
                var face=mesh.socket("head","animation.hollow_matron.idle",0,
                    "animation.hollow_matron.m"+move,1,1);
                var outlet=face.transformPosition(new Vector3f(0,-4.3F,-12.28F)).mul(.805F/16);
                var expected=new Vector3f(0,move==SPIT?1.3F:.9F,-1.4F);
                check(outlet.distance(expected)<.001F,"Web outlet "+move+" at "+outlet);
            }
        });
        server(this::start);
        until(()->age()>=14,35);
        shot("matron_draw");
        until(()->held>=7,80);
        client.runOnClient(mc -> {
            var spider=(HollowMatron)mc.level.getEntity(id);
            check(spider!=null && spider.move()==STUCK,"Client lost the snag");
            Object renderer=mc.getEntityRenderDispatcher().getRenderer(spider);
            check(renderer instanceof HollowMatronRenderer,"Unexpected Matron renderer");
            var actual=(HollowMatronRenderer)renderer;
            var state=actual.createRenderState();
            actual.extractRenderState(spider,state,0);
            check(state.action!=null && state.action.clip().equals("m20"),"No stuck pose on client");
            check(state.action.weight()==1 && state.scale==.805F,"Unexpected bind or scale");
            checkAnchors(state.action.clip(),state.action.seconds());
            System.out.println("MATRON_STUCK clip="+state.action+" feet="+spider.position());
        });
        shot("matron_caught");
        until(()->held>=20,45);
        shot("matron_pull");
        until(()->held==STUCK_TICKS && ((HollowMatron)actor).move()!=STUCK,45);
        server(()->{
            check(target.getHealth()==HEALTH,"The target should have escaped the bite");
            check(held==STUCK_TICKS,"Unexpected duration "+held);
            clear();
        });
    }

    private void checkAnchors(String clip,float time) {
        for(int s:new int[]{-1,1}){
            String name=s<0?"fang_left":"fang_right";
            var pose=mesh.socket(name,"animation.hollow_matron.idle",time,
                "animation.hollow_matron."+clip,time,1);
            var tip=pose.transformPosition(new Vector3f(-2.47F*s,-11.1F,-5.2F));
            var target=new Vector3f(2.41F*s,-.49F,-1.4F*16/.805F);
            check(tip.distance(target)<.023F,name+" at "+time+" moved to "+tip);
        }
    }

    private int age(){return (int)(level.getGameTime()-began);}

    private void start(){
        challenger(origin.add(0,0,4.13));
        var spider=Guardians.HOLLOW_MATRON.create(level,EntitySpawnReason.COMMAND);
        check(spider!=null,"Missing Matron");
        var arena=BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,17,19));
        spider.bind(center.above(10),center.getY(),center.getY()+15,0,arena);
        spider.setNoGravity(false);
        spider.snapTo(origin.x,origin.y,origin.z,0,0);
        spider.setYBodyRot(0);
        spider.setYHeadRot(0);
        level.addFreshEntity(spider);
        spider.setTarget(target);
        actor=spider;
        id=spider.getId();
        began=level.getGameTime();
        spider.begin(level,BITE,target,false);
        camera(-3.81,1.81,8.53,0,1.46,2.17);
    }

    @Override protected void verifyTick(){
        var spider=(HollowMatron)actor;
        if(age()==4)moveTarget(origin.add(11,0,-3));
        if(spider.move()==STUCK){
            held++;
            if(held==1){
                double z=actor.getZ()-origin.z;
                camera(-3.64,-.69,z+5.63,0,1.26,z+1.17);
            }
        }
        check(target.getHealth()==HEALTH,"Bite reached escaped challenger at "+age());
    }
}
