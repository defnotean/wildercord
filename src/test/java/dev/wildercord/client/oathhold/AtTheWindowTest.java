package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import dev.wildercord.world.sites.oathhold.OpenHouses;

import dev.wildercord.world.sites.oathhold.SillFolk;

class AtTheWindowTest {
    private static java.io.InputStream file(String path){
        var stream=AtTheWindowTest.class.getResourceAsStream("/assets/wildercord/"+path);
        assertNotNull(stream,path);
        return stream;
    }
    private static com.google.gson.JsonObject json(String path)throws java.io.IOException{
        try(var data=file(path)){
            return com.google.gson.JsonParser.parseString(new String(data.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    @Test void everyOutfitHasAWorkingSkeletonAndTheFullDyeSheet()throws java.io.IOException{
        var roles=new HashSet<String>();
        for(var f:SillFolk.ALL)for(int n=0;n<4;n++)roles.add(f.rig(n));
        assertEquals(2*SillFolk.Job.values().length,roles.size());
        for(var name:roles){
            var mesh=json("models/entity/folk/"+name+".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var header=mesh.getAsJsonObject("description");
            assertEquals("geometry.wildercord."+name,header.get("identifier").getAsString());
            var bones=new HashSet<String>();
            for(var b:mesh.getAsJsonArray("bones"))
                assertTrue(bones.add(b.getAsJsonObject().get("name").getAsString()));
            for(var key:java.util.List.of("head","body","fine_face","shin_left","shin_right",
                    "grip_left","grip_right","fore_left","fore_right","foot_left","foot_right",
                    "static_fingers_right","static_fingers_left"))
                assertTrue(bones.contains(key),name+" lacks "+key);
            var who=SillFolk.ALL.stream().filter(f->f.rig(0).equals(name)||f.rig(1).equals(name)).findFirst().orElseThrow();
            for(var entry:mesh.getAsJsonArray("bones")){
                var b=entry.getAsJsonObject();
                var bone=b.get("name").getAsString();
                var pivot=b.getAsJsonArray("pivot");
                if(bone.startsWith("arm_") || bone.startsWith("fore_") || bone.startsWith("grip_")){
                    if(!bone.endsWith("left") && !bone.endsWith("right"))continue;
                    int sign=bone.endsWith("left")?-1:1;
                    assertEquals(AtTheWindow.shoulder(who)*sign,pivot.get(0).getAsFloat(),.001F,name+" "+bone);
                    assertEquals(bone.startsWith("arm_")?23.44F:bone.startsWith("fore_")?18.41F:13.56F,
                        pivot.get(1).getAsFloat(),.001F,name+" "+bone);
                }
            }
            var clips=json("animations/entity/folk/"+name+".animation.json").getAsJsonObject("animations");
            for(var key:java.util.List.of("idle","walk","work","greet","talk"))
                assertTrue(clips.has("animation."+name+"."+key),name+" lacks "+key);
            try(var png=file("textures/entity/folk/"+name+".png")){
                var sheet=javax.imageio.ImageIO.read(png);
                assertEquals(header.get("texture_width").getAsInt(),sheet.getWidth());
                assertEquals(header.get("texture_height").getAsInt(),sheet.getHeight());
            }
        }
    }

    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY=90,maxZ=-90,minZ=90,maxX,minX=90;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            minX=Math.min(minX,x);maxY=Math.max(maxY,y);minY=Math.min(minY,y);
            maxZ=Math.max(maxZ,z);minZ=Math.min(minZ,z);maxX=Math.max(maxX,Math.abs(x));
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){
            if(!(u>=0 && u<=1 && v>=0 && v<=1))fail("texture outside sheet");
            uv=31*uv+Float.floatToIntBits(u)-27*Float.floatToIntBits(v);return this;
        }
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }

    @Test void everyCounterAndShopperHasItsOwnPoseOnTheSameClock(){
        var jobs=new HashSet<SillFolk.Job>();
        var samples=new HashSet<Long>();
        double low=10,high=-10,reach=0;
        int busy=0;
        for(var f:SillFolk.ALL){
            boolean first=jobs.add(f.job());
            for(int i=0;i<30;i++){
                double t=i*16.45-f.phase(0);
                float u=.917F+i%7*.025F;
                var v=LampHands.at(f,t,0,u,i!=28,i*.8,f.buyer()?.614:.12,false,i<5?1:0);
                var joints=v.joints();
                for(var q:joints.values())assertTrue(q.isFinite());
                v=v.wearing(StreetFace.working(f,i%4,t));
                var out=new Count();
                var d=new FairPaint(new PoseStack().last(),out,true);
                var before=d.pos(.08,.09,.15);
                v.draw(d,i%3,0);
                assertEquals(before,d.pos(.08,.09,.15));
                assertTrue(out.vertices>=72 && out.vertices%4==0);
                if(first && i==14)assertTrue(samples.add(out.point));
                busy=Math.max(out.vertices,busy);
                if(AtTheWindow.sit(f,v.work(),v.speed())>0){
                    assertTrue(out.minY>=-.0001 && out.minY<.019,"feet of the stool "+out.minY);
                }else low=Math.min(low,out.minY);
                high=Math.max(high,out.maxY);
                reach=Math.max(reach,out.maxX);
                for(int side:new int[]{-1,1}){
                    assertTrue(f.breadth()>.957 && f.breadth()<1.043);
                    String suffix=side<0?"left":"right";
                    var joint=v.spine().transform(new org.joml.Vector3f(AtTheWindow.shoulder(f)*side,9.26F,.12F))
                        .add(0,14.18F+v.lift(),0);
                    var grip=v.hand(side);
                    float gap=joint.distance(grip);
                    assertTrue(gap>=1.479 && gap<=9.878,"reach "+f.name());
                    var upper=v.spine().mul(joints.get("arm_"+suffix));
                    var palm=new org.joml.Vector3f(0,-5.03F,-.12F).rotate(upper).add(joint)
                        .add(new org.joml.Vector3f(0,-4.85F,-.24F).rotate(upper.mul(joints.get("fore_"+suffix))));
                    assertEquals(0,palm.distance(grip),.001F,"tool separated from "+f.name());
                    var thigh=joints.get("leg_"+suffix);
                    var shin=new org.joml.Quaternionf(thigh).mul(joints.get("shin_"+suffix));
                    var ankle=new org.joml.Vector3f(0,-7.35F,0).rotate(thigh).add(0,v.lift()+14.54F,0)
                        .add(new org.joml.Vector3f(0,-5.73F,0).rotate(shin));
                    assertTrue(ankle.y>=1.459F,f.name());
                }
            }
            var d=new FairPaint(new PoseStack().last(),new Count(),true);
            var at=d.pos(.1,.3,.7);
            LampHands.portrait(f,40,0,1).draw(d,2,0);
            assertEquals(at,d.pos(.1,.3,.7));
        }
        System.out.println("WINDOWS poses "+samples.size()+" extents "+low+" to "+high+" width "+reach+" vertices "+busy);
        assertEquals(15,jobs.size());assertEquals(15,samples.size());
        assertTrue(low>.12 && high<2.642 && reach<1.07 && busy<8200);
    }
    @Test void theCarverNeverDragsHisStoolOrLiftsHisApronWithHisChest(){
        var carver=SillFolk.ALL.stream().filter(f->f.job()==SillFolk.Job.HORSE).findFirst().orElseThrow();
        var seat=carver.step(0);
        for(int i=0;i<810;i+=3){
            assertEquals(seat,carver.step(i));
            var h=LampHands.at(carver,i,0,1,true,0,0,false,1);
            assertEquals(-4.754F,h.lift(),.0001F);
            var joints=h.joints();
            var top=h.spine().mul(joints.get("shavings"));
            var hem=top.transform(new org.joml.Vector3f(0,-5.636F,0));
            assertEquals(-5.605F,hem.z,.008);
            var flap=top.mul(joints.get("turn_under")).transform(new org.joml.Vector3f(0,-2.6F,0));
            assertTrue(flap.y<-2.51 && Math.abs(flap.z)<.57);
            var away=LampHands.at(carver,i,0,1,false,0,1,false,0);
            assertFalse(away.joints().containsKey("shavings"));
            assertTrue(away.lift()>-2);
        }
    }
    @Test void theLineLeavesTheActualWristAndReachesTheSameWaterDuringSpeech(){
        var f=SillFolk.get(12);
        for(int take=0;take<3;take++){
            long code=dev.wildercord.world.sites.oathhold.QuayAngler.pack(20,0,take);
            for(int i=0;i<184;i++){
                double t=i+.25;
                var v=LampHands.at(f,t,180,.948F,false,0,0,false,SilkLine.cue(code,t+20));
                assertTrue(SilkLine.busy(v));
                assertEquals(t,SilkLine.pose(v).t());
                assertEquals(take,SilkLine.pose(v).fish());
                var talk=SpeakingPose.frame(dev.wildercord.folk.Speech.get("esme/bite"),671,true,-21,12,9);
                var active=v.perform(talk,1);
                for(int s:new int[]{-1,1})assertEquals(v.hand(s),active.hand(s));
                var out=new Count();
                var paint=new FairPaint(new PoseStack().last(),out,true);
                var at=paint.pos(.1,.7,.82);
                active.draw(paint,2,0);
                assertEquals(at,paint.pos(.1,.7,.82));
                assertTrue(out.vertices>136 && out.vertices<7200);
                if(i==87)assertEquals(-6,out.minZ*1.041,.18);
            }
        }
    }
    @Test void spinningPaperStaysClearOfFeetAndHeads(){
        for(var h:OpenHouses.ALL){
            var shapes=new HashSet<Long>();
            for(int i=0;i<30;i++){
                var out=new Count();
                var d=new FairPaint(new PoseStack().last(),out,true);
                var p=d.pos(1,2,3);
                WindowFavours.wheel(d,h,h.clock(20.561*i),i%2);
                assertEquals(p,d.pos(1,2,3));
                assertTrue(shapes.add(out.point));
                assertTrue(out.minY>3.13 && out.maxY<5.48 && out.minZ>1.321 && out.maxZ<2.763 && out.maxX<.73);
                assertTrue(out.vertices<2650);
            }
        }
    }
}
