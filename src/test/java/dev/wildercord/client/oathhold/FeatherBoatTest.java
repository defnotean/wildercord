package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.WingLesson;
import java.util.HashSet;

class FeatherBoatTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,colours;
        float left,right,high,low,nose,tail;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            left=Math.min(x,left);right=Math.max(x,right);
            high=Math.max(y,high);low=Math.min(y,low);
            nose=Math.max(z,nose);tail=Math.min(z,tail);
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){colours=colours*31+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    private static Count pose(double t,double open,int finish,boolean fine){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count);
        var before=d.pos(.1,.242,.777);
        FeatherBoat.draw(d,t,open,21*Math.sin(t*.391),finish,fine);
        assertEquals(before,d.pos(.1,.242,.777));
        assertEquals(0,count.vertices%4);
        assertTrue(count.vertices<=(fine?30000:17000),"vertices "+count.vertices);
        return count;
    }
    @Test void foldedWingsFitInTheCheckedLaneAndBothExtendWellPastTheGunwale(){
        int largest=0;
        for(boolean fine:new boolean[]{true,false})for(int i=0;i<96;i++){
            var folded=pose(i,0,0,fine);
            var open=pose(i,1,65536,fine);
            assertTrue(folded.left>=-1.077 && folded.right<=1.077,"x "+folded.left+" "+folded.right);
            assertTrue(open.left< -3.7 && open.right>3.7,"x "+open.left+" "+open.right);
            assertTrue(open.high>1.62 && open.nose>2.71 && open.tail<-2.4);
            var twist=pose(i*.5,i/95.,0,fine);
            largest=Math.max(largest,Math.max(open.vertices,twist.vertices));
        }
        System.out.println("TWELFTH BOAT assembly peak "+largest+" vertices");
    }
    @Test void aPairOfBasketsWithThreeDifferentLiningsFitsInsideTheExistingWings(){
        var dye=new HashSet<Long>();
        for(int i=0;i<4;i++){
            var folded=pose(2,0,i<<17,true);
            assertTrue(dye.add(folded.colours));
            assertTrue(folded.left>=-1.077 && folded.right<=1.077);
            assertEquals(pose(9,1,0,true).left,pose(9,1,i<<17,true).left,.01F);
            for(boolean fine:new boolean[]{true,false})for(int j=0;j<6;j++)
                pose(j*3,.585,i<<17|65536,fine);
        }
    }
    @Test void everyTradeAndEveryAnswerChangesItsPartAndHearingAllTheVoicesRaisesTwoFlags(){
        for(int i=0;i<4;i++){
            var colours=new HashSet<Long>();
            for(int j=0;j<16;j++)assertTrue(colours.add(pose(17,.781,j<<(4*i),true).colours));
        }
        assertTrue(pose(13,1,65536,true).vertices>pose(13,1,0,true).vertices);
        assertNotEquals(pose(22,1,0,true).point,pose(23,1,0,true).point);
    }
    @Test void eachCombinationOfPartsChangesTheSlipwayAndLeavesTheStackBalanced(){
        var changes=new HashSet<Long>();
        for(int i=0;i<32;i++){
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            var origin=d.pos(.72,.67,3.41);
            var plan=new WingLesson.Model(i,i<16?19:4095,i<16?42:65578,i<16?-1:3);
            SailLoft.draw(d,plan,40);
            assertTrue(changes.add(count.point),"missing a fitting "+i);
            assertEquals(origin,d.pos(.72,.67,3.41));
            assertEquals(0,count.vertices%4);
            assertTrue(count.vertices<34400,"table "+count.vertices);
            assertTrue(count.left> -2.49 && count.right<2.49 && count.high<2.5 && count.low>=-.02,"table bounds");
        }
    }
    @Test void everyWorkshopDemonstrationCoversThreeReachableTiles(){
        var shapes=new HashSet<Long>();
        for(int n:new int[]{43,30,106,126})for(int s:new int[]{1,-1}){
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            var a=new WingLesson.Turn(net.minecraft.core.BlockPos.ZERO,n*s,0,0,0);
            var origin=d.pos(3,.1,2);
            for(int t=0;t<122;t+=17){
                SailBench.draw(d,a,t+.5);
                assertEquals(origin,d.pos(3,.1,2));
            }
            assertTrue(count.left<-3.12 && count.right>3.12);
            assertTrue(count.high<1.45);
            assertTrue(shapes.add(count.point));
        }
    }
}
