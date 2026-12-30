package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.pet.RuskGreeting;
import net.minecraft.SharedConstants;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.pet.RuskHound.*;
import static org.junit.jupiter.api.Assertions.*;

class RuskCoatTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class Drawing implements VertexConsumer {
        int vertices;
        Vec3 point;
        java.util.List<Vec3> mesh;
        double closest=1;
        long shape,pigment;
        float left=10,right=-10,bottom=10,top=-10;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite coat");
            left=Math.min(left,x);right=Math.max(right,x);
            bottom=Math.min(bottom,y);top=Math.max(top,y);
            shape=31*shape+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            if(point!=null)closest=Math.min(closest,point.distanceToSqr(x,y,z));
            if(mesh!=null)mesh.add(new Vec3(x,y,z));
            vertices++;
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
        FairPaint paint(){return new FairPaint(new PoseStack().last(),this);}
    }

    private static Drawing pose(int act,int trust,int age){
        var s=new RuskRenderer.State();
        s.act=act;
        s.beads=trust;
        s.ageInTicks=age;
        s.t=age;
        s.sit=act==WAIT || act==PAW?1:0;
        s.hunt=act==FOLLOW_NOSE?1:0;
        s.offer=act==GREET?Math.min(1,age*.16F):0;
        s.step=age*.34F;
        s.speed=act==WALK || act==FOLLOW_NOSE?1:0;
        var drawing=new Drawing();
        var d=drawing.paint();
        RuskRenderer.moving(d,s);
        assertEquals(0,d.pos(0,0,0).length(),1e-6,"unbalanced push");
        return drawing;
    }

    @Test void greetedHandAndDrawnNoseAgreeThroughBodyAndHeadTurns(){
        for(int yaw=-180;yaw<180;yaw+=31)for(int turn:new int[]{-75,-26,0,28,80}){
            for(int pitch:new int[]{-51,-17,1,21,62}){
                var s=new RuskRenderer.State();
                s.offer=1;
                s.act=GREET;
                s.head=(float)RuskGreeting.turn(yaw,yaw+turn);
                s.pitch=(float)Math.toRadians(pitch);
                s.ageInTicks=409+pitch;
                var drawing=new Drawing();
                drawing.point=RuskGreeting.nose(yaw,yaw+turn,pitch);
                var d=drawing.paint();
                d.push(0,RuskGreeting.FLOOR,0).yaw(Math.toRadians(-yaw)).scale(RuskGreeting.SCALE);
                RuskRenderer.moving(d,s);
                d.pop();
                assertTrue(drawing.closest<.0013,"visible nose at "+yaw+"/"+turn+"/"+pitch+" gap "+Math.sqrt(drawing.closest));
            }
        }
    }
    @Test void theTailCurlsOutBesideHisSeatedSilhouette(){
        Drawing sit=pose(WAIT,0,0);
        assertTrue(sit.left<-.34 && sit.right>.53);
        assertEquals(0,sit.bottom,.02);
        assertTrue(sit.top>1.5 && sit.top<1.8);
        Drawing ribbon=pose(WAIT,3,0);
        Drawing family=pose(WAIT,7,0);
        assertNotEquals(sit.pigment,ribbon.pigment);
        assertTrue(sit.vertices<ribbon.vertices && ribbon.vertices<family.vertices);
    }

    @Test void theCurlHasOneContinuousSpineThroughTheWhiteTip(){
        // A row of overlapping capped cylinders looks closed from the
        // side until he wags. Count connected skins and shared edges.
        record Edge(Vec3 a,Vec3 b){}
        for(int tick=0;tick<55;tick+=3)for(int posture=0;posture<3;posture++){
            var frame=new Drawing();
            frame.mesh=new java.util.ArrayList<>();
            var paint=frame.paint();
            new RuskCoat(paint).tail(tick,posture==1?1:0,.8,posture==2,Math.sin(tick));
            var graph=new java.util.HashMap<Vec3,java.util.Set<Vec3>>();
            var seams=new java.util.HashMap<Edge,Integer>();
            for(int i=0;i<frame.vertices;i++){
                var a=frame.mesh.get(i);
                var b=frame.mesh.get(i%4==3?i-3:i+1);
                assertTrue(a.distanceToSqr(b)>1.e-9);
                graph.computeIfAbsent(a,key->new java.util.HashSet<>()).add(b);
                graph.computeIfAbsent(b,key->new java.util.HashSet<>()).add(a);
                var edge=new Edge(a,b);
                if(seams.containsKey(new Edge(b,a)))edge=new Edge(b,a);
                seams.merge(edge,1,Integer::sum);
            }
            assertTrue(seams.values().stream().allMatch(count->count==2),"open edge at "+tick);
            var points=new java.util.ArrayDeque<Vec3>();
            points.add(frame.mesh.getFirst());
            int linked=0;
            while(!points.isEmpty()){
                var near=graph.remove(points.removeFirst());
                if(near==null)continue;
                points.addAll(near);
                linked++;
            }
            // Every point in the coat, including both colours and the
            // lifted tufts, must remain on a single closed surface.
            assertTrue(linked>=80 && graph.isEmpty(),"split tail at "+tick);
            for(int i=0;i<frame.vertices;i+=4){
                var a=frame.mesh.get(i);
                var b=frame.mesh.get(i+1).subtract(a);
                var c=frame.mesh.get(i+2).subtract(a);
                var d=frame.mesh.get(i+3).subtract(a);
                assertTrue(b.cross(c).dot(c.cross(d))>0,"fold at "+tick+" "+i+" "+posture);
            }
            assertEquals(0,paint.pos(0,0,0).length(),1e-6);
        }
    }

    @Test void noDroppedMeshesDuringActivities(){
        for(int act:new int[]{WALK,FOLLOW_NOSE,WAIT,PAW,MEAL,SWIM,ALERT,SHAKE,CARRY,PRESENT,GREET}){
            for(int tick=0;tick<=104;tick+=4){
                var p=pose(act,7,tick);
                assertEquals(0,p.vertices%4);
                assertTrue(p.vertices>3000 && p.vertices<12000,act+" at "+tick+" vertices "+p.vertices);
                assertTrue(p.top<2 && p.bottom>-.29,act+" at "+tick+" bottom "+p.bottom);
            }
        }
    }

    @Test void onlyTheWaitingDogOffersTheBlanket(){
        Drawing before=new Drawing(),after=new Drawing(),away=new Drawing();
        Rusk.sit(before.paint(),7,67,false,true);
        Rusk.sit(after.paint(),7,67,true,true);
        Rusk.sit(away.paint(),7,67,true,false);
        assertNotEquals(before.shape,after.shape);
        assertTrue(away.vertices<after.vertices/4);
        assertTrue(away.top<3.3);
    }
}
