package dev.wildercord.aura.world;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import dev.wildercord.client.auraworld.BellWardenRenderer;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.gametest.CombatGallery;
import java.util.ArrayList;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.joml.Vector3f;

import static dev.wildercord.aura.world.BellWardenRules.*;

/** Use a real observer, an ordinary server Warden and a simulated challenger.
 * The first mark sits on a raised slab. Dodge it, then deliberately remain
 * on a second, farther mark. Finish by watching a lodged clapper. */
public final class BellLandingTest extends CombatGallery {
    private static final String ANIM="animation.drowned_bell_warden.";
    private static final float UNIT=1.01F/16;
    private int id,slot,held;
    private long began;
    private float gap,height;
    private boolean evaded;
    private BedrockGeoRig mesh;

    @Override protected void record(){
        client.runOnClient(mc->{
            mesh=BedrockGeoRig.load(Wildercord.id("models/entity/overhaul/drowned_bell_warden.geo.json"),
                Wildercord.id("animations/entity/overhaul/drowned_bell_warden.animation.json"));
            for(int i=0;i<=4*STUCK_TICKS;i++)
                checkPin(new BeastRig.Action("stuck",i/80F,1));
            checkPin(new BeastRig.Action("m16",1,1));
        });
        for(boolean raised:new boolean[]{true,false}){
            server(()->{
                for(int x=-1;x<=1;x++)for(int z=2;z<=4;z++)
                    level.setBlockAndUpdate(center.offset(x,0,z),
                        (raised?Blocks.DEEPSLATE_TILE_SLAB:Blocks.AIR).defaultBlockState());
                evaded=raised;
                gap=raised?2.83F:4.32F;
                height=raised?.5F:0;
                start(COVER);
            });
            until(()->age()>=11,32);
            shot(raised?"bell_hoist":"bell_reach");
            until(()->age()>=COVER_TELL+6,38);
            client.runOnClient(mc->{
                var action=actual((DrownedBellWarden)mc.level.getEntity(id),COVER,mc.getEntityRenderDispatcher());
                check(action.clip().equals("cover") && action.shift()!=null,"Missing fixed cover");
                check(action.seconds()>=1 && action.seconds()<2.19,"Missed drop window "+action);
                var at=mesh.socket("bell",ANIM+"idle",0,ANIM+"cover",action.seconds(),1,action.shift())
                    .transformPosition(new Vector3f(0,-21.14F,0)).mul(UNIT);
                check(at.distance(new Vector3f(0,height,-gap))<.013F,"Hood off server mark at "+at);
                checkDraw(action);
            });
            shot(raised?"bell_landing_raised":"bell_landing_flat");
            until(()->age()>=COVER_TELL+COVER_HOLD,42);
            server(()->{
                check(((DrownedBellWarden)actor).move()!=COVER,"Cover failed to end");
                clear();
            });
        }
        server(()->{
            gap=4.23F;
            height=0;
            start(HAMMER);
        });
        until(()->held>=6,112);
        client.runOnClient(mc->{
            var a=actual((DrownedBellWarden)mc.level.getEntity(id),STUCK,mc.getEntityRenderDispatcher());
            check(a.clip().equals("stuck") && a.shift()==null,"Missing embedded clapper");
            checkPin(a);
        });
        shot("bell_lodged");
        until(()->held>=21,35);
        shot("bell_strain");
        until(()->held==STUCK_TICKS && ((DrownedBellWarden)actor).move()!=STUCK,38);
        server(this::clear);
    }

    private BeastRig.Action actual(DrownedBellWarden entity,int move,
                                    net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher){
        check(entity!=null && entity.move()==move,"Client missing Warden action "+move);
        Object renderer=dispatcher.getRenderer(entity);
        check(renderer instanceof BellWardenRenderer,"Unexpected Warden renderer");
        var actual=(BellWardenRenderer)renderer;
        var view=actual.createRenderState();
        actual.extractRenderState(entity,view,0);
        check(view.scale==1.01F && view.action!=null && view.action.weight()==1,"No full pose "+move);
        return view.action;
    }

    /** Compare three consecutive submissions using the real render path.
     * Only the bell and its descendants may move. An unshifted actor
     * drawn just after it must not inherit the preceding translation. */
    private void checkDraw(BeastRig.Action a){
        var original=draw(a,null);
        var moved=draw(a,a.shift());
        var next=draw(a,null);
        check(original.equals(next),"Translation escaped the draw");
        check(original.size()==moved.size(),"Changed visible branch size");
        int changes=0;
        var d=new Vector3f(a.shift().x(),a.shift().y(),a.shift().z());
        float low=Float.POSITIVE_INFINITY;
        for(int i=0;i<original.size();i++){
            var old=original.get(i);
            var now=moved.get(i);
            if(old.equals(now))continue;
            changes++;
            low=Math.min(low,now.y);
            check(old.add(d).distance(now)<.001,"Local translation changed a surface");
        }
        check(changes>256 && changes<original.size()/2,"Unexpected shifted vertex count "+changes);
        check(Math.abs(low*UNIT-height)<.02,"Lowest shifted surface at "+low*UNIT);
        System.out.println("WARDEN_HOOD changed="+changes+" total="+original.size()+
            " low="+low*UNIT+" distance="+gap+" height="+height+" clip="+a);
    }

    private ArrayList<Vector3f> draw(BeastRig.Action a,BedrockGeoRig.Shift correction){
        var sink=new Surface();
        mesh.poseAndSubmit(ANIM+"idle",0,ANIM+a.clip(),a.seconds(),1,null,correction,
                new PoseStack().last(),sink,0,0,-1);
        return sink.points;
    }

    private void checkPin(BeastRig.Action a){
        var here=mesh.socket("tongue",ANIM+"idle",0,ANIM+a.clip(),a.seconds(),1)
            .transformPosition(new Vector3f(0,-17.29F,0)).mul(UNIT);
        check(here.distance(new Vector3f(0,-.58F*UNIT,-3.4F))<.001F,"Clapper slipped "+a+" at "+here);
    }

    private int age(){return (int)(level.getGameTime()-began);}

    private void start(int move){
        challenger(origin.add(0,height,gap));
        var warden=Guardians.BELL_WARDEN.create(level,EntitySpawnReason.COMMAND);
        check(warden!=null,"No Warden");
        warden.bind(center,0,BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19)));
        warden.snapTo(origin.x,origin.y,origin.z,0,0);
        warden.setYBodyRot(0);warden.setYHeadRot(0);
        level.addFreshEntity(warden);
        warden.setTarget(target);
        actor=warden;
        id=actor.getId();
        began=level.getGameTime();
        slot=move;
        warden.begin(level,move,target,false);
        camera(-5.23,1.27,9.82,0,2.32,2.3);
    }

    @Override protected void verifyTick(){
        var warden=(DrownedBellWarden)actor;
        if(slot==COVER){
            if(age()==3 && evaded)moveTarget(origin.add(6,0,3));
            if(age()<COVER_TELL)check(target.getHealth()==HEALTH,"Early bell hit");
            if(age()==COVER_TELL){
                var drop=warden.landing();
                check(Math.abs(drop.x()-gap)<.001 && Math.abs(drop.y()-height)<.001,"Wrong mark "+drop);
                check(evaded==(target.getHealth()==HEALTH),"Unexpected cover admission");
                System.out.println("WARDEN_LAND age="+age()+" server="+drop+" health="+target.getHealth());
                camera(-5.31,.31,gap+4.63,0,1.82,2.3);
            }
        }else if(slot==HAMMER && warden.move()==STUCK){
            held++;
            if(held==1)camera(2.61,-.85,actor.getZ()-origin.z+8.31,0,1.11,actor.getZ()-origin.z+3.4);
        }
    }

    private static final class Surface implements VertexConsumer {
        final ArrayList<Vector3f> points=new ArrayList<>();
        @Override public VertexConsumer addVertex(float x,float y,float z){points.add(new Vector3f(x,y,z));return this;}
        @Override public VertexConsumer setColor(int n){return this;}
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public VertexConsumer setUv(float a,float b){return this;}
        @Override public VertexConsumer setUv1(int a,int b){return this;}
        @Override public VertexConsumer setUv2(int a,int b){return this;}
        @Override public VertexConsumer setUv3(float a,float b){return this;}
        @Override public VertexConsumer setNormal(float a,float b,float c){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }
}
