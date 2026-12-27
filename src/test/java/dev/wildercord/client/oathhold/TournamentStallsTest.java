package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.GamesRoad;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TournamentStallsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            return this;
        }
        @Override public VertexConsumer setColor(int n){return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    @Test void keepTheShopsOnTheGroundWhenLookingAtTheSeal(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        for(var r:GamesRoad.values())for(int j=0;j<4;j++){
            d.push(-42,3,27).yaw(-r.side*Math.PI*.5);
            var first=d.pos(3,4,1);
            boolean night=j%2==0,fine=j<2;
            n.vertices=0;
            GoldenBirds.draw(d,r.day(),92*j,fine,night);
            assertEquals(first,d.pos(3,4,1));
            TwoColours.street(d,r,27*j,0,13,night);
            TwoColours.ring(d,r.day(),17*j,night);
            TwoColours.court(d,r.day(),59*j);
            assertEquals(first,d.pos(3,4,1));
            for(var trade:GamesRoad.Trade.values()){
                SupperStalls.shop(d,r.day(),trade,j*71.352,fine,night);
                assertEquals(first,d.pos(3,4,1));
            }
            assertTrue(n.vertices>10000 && n.vertices<260000,"street mesh "+n.vertices);
            assertEquals(0,n.vertices%4);
            d.pop();
        }
    }
}
