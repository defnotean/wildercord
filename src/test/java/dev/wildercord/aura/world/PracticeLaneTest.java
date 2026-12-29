package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeLaneTest {
    private static final Vec3 HOME=new Vec3(-29_121_670.5,97,29_022_171.5);

    private static Vec3 at(Matrix4f pose,Vector3f point){
        var q=pose.transformPosition(new Vector3f(point));
        return HOME.add(q.x,q.y,q.z);
    }

    @Test void aMovingGuardAndPointCanHitStoneBetweenClearPoses(){
        int checks=0,isolated=0;
        for(int school=0;school<16;school++)for(int grade=0;grade<4;grade++)for(boolean lead:new boolean[]{true,false}){
            int card=(grade+(lead?0:2))&3;
            int code=16|7|58<<7|42<<14|card<<23;
            var pass=new FencingPass(school,12,code);
            float h=SectCast.at(lead?12:13).height;
            var steel=SwordMesh.practice(school,grade);
            var point=steel.centerline(steel.reach());
            // Pick the fastest beat of this particular pair and rank.
            var first=PracticeLane.frame(pass.sample(0),lead,code,h,steel,FencingGround.FLAT);
            Vec3 last=at(first,point);
            double best=-1;
            int time=0;
            for(int i=1;i<=pass.duration();i++){
                var frame=PracticeLane.frame(pass.sample(i),lead,code,h,steel,FencingGround.FLAT);
                Vec3 pos=at(frame,point);
                double speed=pos.distanceToSqr(last);
                if(speed>best){time=i;best=speed;}
                last=pos;
            }
            var before=PracticeLane.frame(pass.sample(time-1),lead,code,h,steel,FencingGround.FLAT);
            var after=PracticeLane.frame(pass.sample(time),lead,code,h,steel,FencingGround.FLAT);
            var previous=new BladeSweep(steel,List.of(before),h);
            var next=new BladeSweep(steel,List.of(after),h);
            var sweep=PracticeLane.path(pass,time,lead,code,h,steel,FencingGround.FLAT,after);
            var bounds=sweep.bounds(HOME).inflate(.00001);
            var vertices=steel.vertices();
            boolean caught=false;
            for(float sub:new float[]{.25F,.5F,.75F}){
                var pose=PracticeLane.frame(pass.sample(time-1+sub),lead,code,h,steel,FencingGround.FLAT);
                for(int i=0;i<vertices.length;i+=3){
                    var p=at(pose,new Vector3f(vertices[i],vertices[i+1],vertices[i+2]));
                    assertTrue(bounds.contains(p),"outside swept query");
                    if(caught || -vertices[i+2]<steel.reach()*.68F)continue;
                    var block=AABB.ofSize(p,.052,.042,.058);
                    if(previous.hits(HOME,block) || next.hits(HOME,block))continue;
                    assertTrue(sweep.hits(HOME,block),"missed free edge of "+school+" / "+grade+" at "+time);
                    var witness=sweep.touch(HOME,block,block);
                    assertNotNull(witness);
                    assertTrue(witness.t()>0 && witness.t()<1);
                    assertTrue(block.inflate(.00001).contains(witness.point()));
                    caught=true;
                }
            }
            if(caught)isolated++;
            checks++;
        }
        assertEquals(128,checks);
        assertTrue(isolated>=100,"isolated passes "+isolated);
    }

    @Test void theSpaceInsideABentPassRemainsARealOpening(){
        var steel=new float[]{0,0,0, 0,.05F,0, 0,.05F,1, 0,0,1};
        var sweep=new BladeSweep(steel,new int[]{0,3,6,9},List.of(new Matrix4f(),
            new Matrix4f().translation(.5F,1,0),new Matrix4f().translation(1,0,0)),4);
        var low=AABB.ofSize(HOME.add(.5,.2,.5),.125,.125,.5);
        var high=low.move(0,.8,0);
        assertTrue(sweep.bounds(HOME).intersects(low));
        assertFalse(sweep.hits(HOME,low));
        assertTrue(sweep.hits(HOME,high));
    }
}
