package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;

class CanalFlowerTest {
    @org.junit.jupiter.api.BeforeAll static void init(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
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


    @Test void allSixteenOpenAndLiveOnTheRoad(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(1,2,3);
        var faces=new java.util.HashSet<Long>();
        for(var a:GardenStreet.ALL)for(int k=1;k<=2;k++){
            count.point=0;
            CanalFlower.head(d,a,k==2,35,2);
            assertTrue(faces.add(count.point),a.name);
            long first=count.point;
            count.point=0;
            CanalFlower.head(d,a,k==2,79,2);
            assertNotEquals(first,count.point);
            for(int n=0;n<3;n++){
                count.vertices=0;
                GardenView.garden(d,a.bed(0),true,true,k|12,false,54,175,n,true);
                assertTrue(count.vertices>100 && count.vertices<18000,a.name+" "+n+" "+count.vertices);
                assertEquals(home,d.pos(1,2,3));
                count.vertices=0;
                GardenView.canopy(d,((101L<<9)|(11<<5))|(a.index()*2L+k),172,false,true);
                assertTrue(count.vertices>900 && count.vertices<21000,a.name+" "+count.vertices);
                assertEquals(home,d.pos(1,2,3));
            }
        }
        assertEquals(16,faces.size());
    }
    @Test void bothBailsFollowTheWristAndOnlyFillAtAMeeting(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(1,2,3);
        for(var f:Gardener.ALL){
            long shared=2*f.period()+Gardener.MEET-f.local(0);
            assertEquals(Gardener.MEET,f.local(shared));
            var h=WateringHands.at(f,shared+14,90,.95F,shared,true,0,0);
            assertEquals(1,h.pour());
            assertEquals(f.keeper(),h.full());
            assertEquals(0,WateringHands.at(f,shared+14,90,.95F,-1,true,0,0).pour());
            for(var q:h.joints().values())assertTrue(q.isFinite());
            count.vertices=0;
            h.draw(d,2,127);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>300 && count.vertices<5500);
        }
    }

    @Test void theGuideBeatsItsWingsAndRestoresTheMatrix(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(1,2,3);
        var frames=new java.util.HashSet<Long>();
        for(int i=0;i<12;i++){
            count.point=count.vertices=0;
            GardenView.butterfly(d,9+i*.25,0x66aaff);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>200 && count.vertices<5200,"wings "+count.vertices);
            assertTrue(frames.add(count.point));
        }
    }

    @Test void bookAndLampsFollowTheHands(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var origin=d.pos(1,2,3);
        var tools=new java.util.HashSet<Long>();
        for(var f:LoftFolk.ALL){
            for(int i=0;i<6;i++){
                count.vertices=0;count.point=0;
                var hands=LampHands.at(f,i*72.61f,90,1,true,i*.436,i*.153);
                for(var q:hands.joints().values())assertTrue(q.isFinite());
                hands.draw(d,2,112);
                assertEquals(origin,d.pos(1,2,3));
                assertTrue(count.vertices>50 && count.vertices<11700,f.work()+" "+count.vertices);
            }
            tools.add(count.point);
        }
        assertTrue(tools.size()>63,"poses "+tools.size());
    }
    @Test void eightFlocksAndTheDescendingWindowStayFinite(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var rest=d.pos(1,1,1);
        long seed=0xddddddddL;
        long pose=0;
        for(int j=0;j<4;j++)for(int age:new int[]{0,18,40,69,97,123,165,191,241,266}){
            count.point=0;count.vertices=0;
            long flight=201L<<9|j+1;
            LoftLights.vigil(d,7,seed,1,j+(age>=40?1:0),flight,200+age,LoftWatch.altar(Math.min(j,2)));
            assertEquals(rest,d.pos(1,1,1));
            assertTrue(count.vertices>800 && count.vertices<82000,"vertices "+count.vertices);
            assertEquals(0,count.vertices%4);
            assertNotEquals(pose,count.point);
            pose=count.point;
        }
    }

    @Test void theWorkingWaterfront(){
        var poses=new java.util.HashSet<Long>();
        var gestures=java.util.EnumSet.noneOf(RiverHand.Job.class);
        for(var f:RiverHand.ALL){
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count,true);
            var root=d.pos(1,1,1);
            gestures.add(f.job());
            for(int i=0;i<7;i++){
                count.vertices=0;
                var hands=LampHands.at(f,f.period()*i/7.,-41,1,true,i+4.21,i*.16);
                for(var q:hands.joints().values())assertTrue(q.isFinite());
                hands.draw(d,i%3,112);
                assertEquals(root,d.pos(1,1,1));
                assertTrue(count.vertices>40 && count.vertices<12500,f.job()+" "+count.vertices);
            }
            poses.add(count.point);
        }
        assertEquals(RiverHand.Job.values().length,gestures.size());
        assertTrue(poses.size()>=108,"poses "+poses.size());
    }

    @Test void sixHundredTicksOfTheRiver(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var root=d.pos(1,1,1);
        var shapes=new java.util.HashSet<Long>();
        for(int k=0;k<4;k++){
            count.vertices=0;
            for(int wave=0;wave<7;wave++){
                count.vertices=0;
                RiverWatch.bank(d,k,987+9*wave,1);
            }
            assertEquals(root,d.pos(1,1,1));
            assertTrue(count.vertices>1000 && count.vertices<25000,"shoal "+count.vertices);
            int high=0;
            var last=RiverWatch.position(k,0,null);
            for(int t=0;t<600;t++){
                var q=RiverWatch.position(k,t,null);
                if(q.height()>5)high++;
                assertTrue(Math.max(q.x(),q.z())>23.12 && Math.max(q.x(),q.z())<36);
                assertTrue(Math.abs(last.height()-q.height())<1.13);
                assertTrue(Math.hypot(last.x()-q.x(),last.z()-q.z())<.901);
                last=q;
            }
            assertTrue(high>16);
            for(int i=0;i<=Towline.length(k);i++){
                var r=new SailBook.Cast(net.minecraft.core.BlockPos.ZERO,k,i,401);
                for(int age:new int[]{0,6,17,41,62,105,167,200}){
                    var q=RiverWatch.position(k,401+age,r);
                    var next=Towline.point(Towline.lengthwise(r.mark()),1.781);
                    if(age==62){
                        assertEquals(next.x(),q.x(),1e-6);
                        assertEquals(next.z(),q.z(),1e-6);
                    }
                    count.point=0;count.vertices=0;
                    RiverWatch.swim(d,k,q,401+age,age%3,r.over());
                    assertEquals(root,d.pos(1,1,1));
                    assertTrue(count.vertices>1200 && count.vertices<43000,"vertices "+count.vertices);
                    assertEquals(0,count.vertices%4);
                }
            }
            count.point=0;
            RiverFish.draw(d,k,44,2);
            assertTrue(shapes.add(count.point));
        }
    }

    @Test void theMailAndTheTwoWings(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var root=d.pos(1,1,1);
        var seen=new java.util.HashSet<Long>();
        for(var f:PostFolk.ALL){
            count.point=0;count.vertices=0;
            var h=LampHands.at(f,733.37,-43,1,true,2.78,.29);
            for(var q:h.joints().values())assertTrue(q.isFinite());
            h.draw(d,2,223);
            assertTrue(count.vertices>240 && count.vertices<7200,"mail "+f.job()+" "+count.vertices);
            assertEquals(root,d.pos(1,1,1));
            seen.add(count.point);
        }
        assertTrue(seen.size()>221);
        for(var a:PostRoad.ALL)for(int detail=0;detail<3;detail++){
            count.vertices=0;
            PostVista.lane(d,a,982+detail,detail,true,true);
            assertTrue(count.vertices>96 && count.vertices<9800,"lane "+a.kind()+" "+count.vertices);
            assertEquals(root,d.pos(1,1,1));
        }
        for(int i=0;i<=40;i++){
            long last=count.point;
            count.vertices=0;
            BrassWing.bird(d,0x2b6fe2,481+i,i/40.,true,2);
            assertEquals(root,d.pos(1,1,1));
            assertNotEquals(last,count.point);
            assertTrue(count.vertices>1000 && count.vertices<11300,"swift "+count.vertices);
        }
    }

    @Test void wingMakersUseTheirOwnHands(){
        var c=new Count();
        var d=new FairPaint(new PoseStack().last(),c,true);
        var home=d.pos(1,2,3);
        var silhouettes=new java.util.HashSet<Long>();
        for(var f:WingMaker.ALL){
            for(int i=0;i<4;i++){
                c.vertices=0;c.point=0;
                var h=LampHands.at(f,314+i*78.7,-31,1,true,3.47,.31);
                for(var q:h.joints().values())assertTrue(q.isFinite());
                h.draw(d,i%3,182);
                assertEquals(home,d.pos(1,2,3));
                assertTrue(c.vertices>260 && c.vertices<9200,"apron "+f.name()+" "+c.vertices);
                silhouettes.add(c.point);
            }
        }
        assertTrue(silhouettes.size()>215);
    }

    @Test void workingHammerAndEverySchoolPair(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(1,2,3);
        var shapes=new java.util.HashSet<Long>();
        var twin=new TwinBook(5,245,net.minecraft.core.BlockPos.ZERO,java.util.List.of(),-1);
        for(int i=0;i<16;i++){
            count.point=0;
            count.vertices=0;
            WingShop.badge(d,741,i,true,2);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>1800 && count.vertices<18200,"perch "+count.vertices);
            assertTrue(shapes.add(count.point));
        }
        for(int k=0;k<3;k++)for(int j=0;j<83;j+=4){
            double t=245+j;
            count.vertices=0;
            TravellingWings.ride(d,j,t,0x3fffa6,true,j%8==0);
            TravellingWings.sit(d,0x39a539,t,j*.01,false,true,k);
            BirdsongWalk.goods(d,j/4%4,t,k!=0);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices<52000,"flight "+count.vertices);
            for(var key:WingYard.Bench.ALL){
                count.vertices=0;
                WingShop.bench(d,key,t,k,twin);
                assertEquals(home,d.pos(1,2,3));
                assertTrue(count.vertices>520 && count.vertices<53700,key.name()+" "+count.vertices);
            }
        }
    }

    @Test void eightKittensAndEveryOverheadRope(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(1,2,3);
        var shapes=new java.util.HashSet<Long>();
        for(var a:WashLane.ALL)for(int k=0;k<3;k++){
            count.point=0;count.vertices=0;
            WashLines.show(d,a,182.317,k,null,255<<8);
            if(k>0)MarketPacks.shop(d,a,312,k);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>187 && count.vertices<(k==0?5600:23400),a+" "+count.vertices);
            if(k==2)shapes.add(count.point);
        }
        assertTrue(shapes.size()>255);
        for(var a:CatInTheBasket.ALL)for(int j=0;j<65;j++){
            count.point=0;count.vertices=0;
            BasketCat.draw(d,a,231.071+j,j/65.,1-j/65.,j%3);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>735 && count.vertices<3177,"coat "+count.vertices);
        }
        for(var f:WashDay.ALL)for(int j=0;j<4;j++){
            count.point=0;count.vertices=0;
            var h=LampHands.at(f,j*75.64,-28,1,true,2.54,.23);
            for(var joint:h.joints().values())assertTrue(joint.isFinite());
            h.draw(d,j%3,178);
            assertEquals(home,d.pos(1,2,3));
            assertTrue(count.vertices>294 && count.vertices<7812,f.name()+" "+count.vertices);
        }
    }

    @Test void sleepingCatLeavesThePillowClear(){
        var head=new net.minecraft.core.BlockPos(116,77,233);
        for(var f:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var foot=BasketCat.foot(head,f);
            assertEquals(head.relative(f.getOpposite()),net.minecraft.core.BlockPos.containing(foot));
            assertTrue(foot.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(head))>1.15);
        }
    }
}
