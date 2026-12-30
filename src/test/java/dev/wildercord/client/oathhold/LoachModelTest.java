package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import org.junit.jupiter.api.Test;
import dev.wildercord.world.sites.oathhold.SecondHand;
import static org.junit.jupiter.api.Assertions.*;

class LoachModelTest {
    static class Envelope extends NaveFaceTest.Count {
        float low=10,top=-10,width,depth;
        @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x,float y,float z){
            low=Math.min(low,y);
            top=Math.max(top,y);
            width=Math.max(width,Math.abs(x));
            depth=Math.max(depth,Math.abs(z));
            return super.addVertex(x,y,z);
        }
    }
    @Test void onlyTheTravellerReturningWithTheLetterSeesTheOtherRail(){
        var before=new Envelope();
        var after=new Envelope();
        var guest=new Envelope();
        LoachModel.draw(new FairPaint(new PoseStack().last(),before,true),3,true,true,SecondHand.NEW);
        LoachModel.draw(new FairPaint(new PoseStack().last(),after,true),3,true,true,
            new SecondHand(4,4,SecondHand.BRASS,false,false,true));
        LoachModel.draw(new FairPaint(new PoseStack().last(),guest,true),3,true,true,
            new SecondHand(4,4,SecondHand.BRASS,false,false,false));
        assertEquals(before.point,guest.point);
        assertNotEquals(guest.point,after.point);
        assertNotEquals(guest.pigment,after.pigment);
    }
    @Test void allPhasesClearTheBalconyTheCustomersAndTheRack(){
        for(var book:new SecondHand[]{SecondHand.NEW,new SecondHand(4,4,SecondHand.BRASS,false,false,true)})
        for(boolean rack:new boolean[]{false,true})for(boolean nearby:new boolean[]{false,true}){
            var frames=new java.util.HashSet<Long>();
            for(int n=0;n<64;n++){
                var prism=new Envelope();
                LoachModel.draw(new FairPaint(new PoseStack().last(),prism,true),n*3.57,nearby,rack,book);
                assertTrue(5.24+prism.low>4.36,"too low "+prism.low);
                assertTrue(prism.depth<1.182 && prism.width<3.13 && prism.top<3.893,
                    "clearances "+prism.width+" x "+prism.depth+" at "+prism.top);
                assertTrue(prism.vertices>=3900 && prism.vertices<(nearby?9500:7400),""+prism.vertices);
                frames.add(prism.point);
            }
            assertEquals(64,frames.size());
        }
    }
}
