package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.StreetCook;
import dev.wildercord.cooking.SchoolDish;
import org.joml.Vector3f;
import java.util.HashSet;

class StreetKitchenTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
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
    }


    @Test void differentFoodFromTheRingAllTheWayDownToThePlate(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n);
        var origin=d.pos(1,2,3);
        int[] max={0,0,0};
        for(int detail=0;detail<=2;detail++){
            var menu=new HashSet<Long>();
            for(var dish:SchoolDish.ALL){
                var f=StreetCook.people().stream().filter(g->g.dish()==dish).findFirst().orElseThrow();
                n.point=n.pigment=0;
                MenuCarving.serve(d,dish,detail);
                assertTrue(menu.add(n.point),"duplicate mould "+dish);
                assertEquals(origin,d.pos(1,2,3));
                var signs=new HashSet<Long>();
                for(int bells=0;bells<4;bells++){
                    n.vertices=0;
                    n.point=n.pigment=0;
                    StreetKitchen.draw(d,f,201.71,detail,bells,detail==1);
                    assertTrue(signs.add(n.point),"missing progress "+dish);
                    assertEquals(origin,d.pos(1,2,3));
                    assertEquals(0,n.vertices%4);
                    assertTrue(n.vertices<(detail==0?6900:detail==1?17000:24600),dish+" "+detail+" "+n.vertices);
                    max[detail]=Math.max(max[detail],n.vertices);
                }
            }
        }
        System.out.println("KITCHENS peak "+java.util.Arrays.toString(max));
    }
    private static void checkHands(LampHands p,FairPaint d,Count n){
        var origin=d.pos(1,2,3);
        var pose=p.joints();
        assertTrue(pose.size()>=12 && pose.values().stream().allMatch(q->q.isFinite()));
        for(int side:new int[]{-1,1}){
            var hand=p.hand(side);
            var a=pose.get("body").transform(new Vector3f(side*6.25F,9.85F,.12F)).add(0,11.4F+p.lift(),0);
            double r=hand.distance(a);
            if(!(r>1.44 && r<8.75))fail(p+" "+r);
        }
        n.vertices=0;
        p.draw(d,2,0);
        assertEquals(origin,d.pos(1,2,3));
        assertEquals(0,n.vertices%4);
        assertTrue(n.vertices<5500,"hands "+n.vertices);
    }
    @Test void gesturesAndUtensilsFollowTheWristAtTheCallAndAtBothBites(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        for(var meal:SchoolDish.ALL){
            var f=StreetCook.people().stream().filter(g->g.dish()==meal).findFirst().orElseThrow();
            int calls=0;
            for(int j=0;j<f.period();j+=3){
                double t=1600.38+j;
                var p=LampHands.at(f,t,f.step(t).yaw(),.91F,true,t*.6,j%2==0?.989:0);
                checkHands(p,d,n);
                if(f.calls(t)){
                    var high=p.hand(f.id()%3==1?-1:1);
                    assertTrue(high.y>21.4,"wave "+high);
                    calls++;
                }
            }
            assertTrue(calls>10);
            for(boolean second:new boolean[]{false,true}){
                var pupil=new CookHands.Diner(meal.school,meal,second,f.post());
                for(int t=0;t<=112;t++){
                    var p=LampHands.at(pupil,t,112F,1.084F,true,0,0);
                    checkHands(p,d,n);
                    int u=t-(second?10:0);
                    if(u==31 || u==72){
                        var hand=p.hand(pupil.id()%3==1?-1:1);
                        assertTrue(hand.y>p.lift()+22.54F,"bite "+hand);
                        assertTrue(CookHands.chew(pupil.local(t))>.986);
                        assertTrue(n.vertices>=200);
                    }
                    if(u==102)assertEquals(0,n.vertices);
                }
            }
        }
    }
}
