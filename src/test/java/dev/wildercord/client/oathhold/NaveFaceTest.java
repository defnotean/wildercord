package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.BridgeTurn;
import dev.wildercord.world.sites.oathhold.GateHours;
import java.util.HashSet;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.world.sites.oathhold.Procession;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.NaveTurn;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import static dev.wildercord.world.sites.oathhold.NaveTurn.*;

class NaveFaceTest {
    static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<21);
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


    private final Map<String,Map<String,Vector3f>> meshes=new HashMap<>();

    static Map<String,Vector3f> pivots(String style){
        var resource="/assets/wildercord/models/entity/folk/"+style+".geo.json";
        var found=NaveFaceTest.class.getResourceAsStream(resource);
        assertNotNull(found,resource);
        try(var reader=new InputStreamReader(found,StandardCharsets.UTF_8)){
            var rig=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("minecraft:geometry")
                .get(0).getAsJsonObject().getAsJsonArray("bones");
            var bones=new HashMap<String,Vector3f>();
            for(var section:rig){
                var bone=section.getAsJsonObject();
                var p=bone.getAsJsonArray("pivot");
                if(p!=null)bones.put(bone.get("name").getAsString(),new Vector3f(
                    p.get(0).getAsFloat(),p.get(1).getAsFloat(),p.get(2).getAsFloat()));
            }
            return bones;
        }catch(java.io.IOException bad){throw new AssertionError(style,bad);}
    }
    static Vector3f wrist(LampHands h,int side,Map<String,Vector3f> mesh){
        var pose=FencerFit.civic(h.joints(),mesh.get("arm_right").x,mesh.get("leg_right").x);
        var joints=pose.angles();
        var tag=side==1?"right":"left";
        var spine=joints.get("body");
        var arm=new Quaternionf(spine).mul(joints.get("arm_"+tag));
        var fore=new Quaternionf(arm).mul(joints.get("fore_"+tag));
        var socket=mesh.get("arm_"+tag);
        var elbow=mesh.get("fore_"+tag);
        var palm=mesh.get("grip_"+tag);
        var chest=mesh.get("body");
        var shift=pose.shifts().getOrDefault("arm_"+tag,new Vector3f());
        return new Vector3f(socket).sub(chest).add(shift).rotate(spine)
            .add(chest).add(0,h.lift(),0)
            .add(new Vector3f(elbow).sub(socket).rotate(arm))
            .add(new Vector3f(palm).sub(elbow).rotate(fore));
    }
    private void frame(Procession f,int style,int age,int state){
        var role=f.post().archetype();
        var rig=CityDress.rig(role,style);
        var mesh=meshes.computeIfAbsent(rig,NaveFaceTest::pivots);
        float height=CityDress.height(role,style|(style*2<<10));
        var h=LampHands.at(f,32100+age,0,height,true,0,0,false,state);
        assertTrue(NaveHands.live(h));
        assertTrue(h.joints().get("mouth").equals(new Quaternionf(),.001F),"invented speech");
        var neck=new Vector3f(mesh.get("head")).sub(mesh.get("body"));
        assertTrue(neck.distance(0,11.01F,0)<.02,rig);
        for(int s:new int[]{-1,1}){
            double distance=wrist(h,s,mesh).distance(h.hand(s));
            assertTrue(distance<.013,()->f.name()+" "+rig+" at "+age+" hand "+s+" missed by "+distance);
        }
        if(f instanceof LoftFolk && (action(state)==GIVE || action(state)==TAKE) && age==CONTACT){
            var mid=h.hand(-1).lerp(h.hand(1),.5F);
            var position=NaveHands.fold(h,mid).mul(height/16);
            assertTrue(position.distance(0,(float)HEIGHT,(float)-REACH)<.001,rig);
        }
    }
    @Test void bothPalmsFollowTheActualModelsOfTheEightGateAndCathedralCrews(){
        int frames=0;
        for(var f:LoftFolk.ALL)if(f.nave()){
            for(int style=0;style<4;style++)for(int gesture=LISTEN;gesture<=KEEP;gesture++){
                var cue=cue(32100,gesture,SPAN);
                for(int t:new int[]{0,7,22,35,36,37,58,75}){
                    frame(f,style,t,pose(cue,32100+t,0));
                    frames++;
                }
            }
        }
        assertEquals(4608,frames);
        for(var f:GateHours.ALL)if(f.atDrum()){
            for(int style=0;style<4;style++)for(int method=1;method<=3;method++){
                var cue=BridgeTurn.cue(32100,69,method,true,true,true);
                for(int t:new int[]{1,18,28,35,44,57,68}){
                    frame(f,style,t,BridgeTurn.frame(cue,32100+t));
                    frames++;
                }
            }
        }
        assertEquals(6624,frames);
    }
    @Test void oneSheetAndOneHandAtTheExactTimeOfTransfer(){
        long from=cue(170,GIVE,SPAN),to=cue(170,TAKE,SPAN);
        for(int tick=0;tick<SPAN*16;tick++){
            var time=170+tick/16.;
            int a=pose(from,time,0),b=pose(to,time,0);
            assertNotEquals(hasSlip(a),hasSlip(b));
            assertEquals(tick<CONTACT*16,hasSlip(a));
            assertEquals(reach(a),reach(b));
        }
        assertEquals(0,pose(from,170+SPAN,0));
        assertEquals(0,pose(to,169,0));
        assertEquals(SOLO,mark(pose(-1,999,SOLO)));
        assertEquals(SHARED,mark(pose(from,999,SHARED)));
    }
    @Test void foldsTabsRibbonsAndTheMendedExpressionShareTheSamePaintStack(){
        var ink=new Count();
        var pen=new FairPaint(new PoseStack().last(),ink,true);
        var origin=pen.pos(2,3,4);
        for(var f:LoftFolk.ALL)if(f.nave()){
            var looks=new HashSet<Long>();
            for(int badge=0;badge<=2;badge++){
                for(int move=LISTEN;move<=KEEP;move++){
                    int p=pose(cue(800,move,SPAN),843,badge);
                    var h=LampHands.at(f,843,0,1,true,0,0,false,p);
                    ink.vertices=0;ink.point=0;
                    NaveHands.perform(pen,h,281,2);
                    assertEquals(origin,pen.pos(2,3,4));
                    h.draw(pen,2,15728880);
                    assertEquals(origin,pen.pos(2,3,4));
                    assertTrue(ink.vertices>=200 && ink.vertices<13500,f.name()+" "+ink.vertices);
                    if(move==LISTEN)looks.add(ink.point);
                }
            }
            if(f.trade().pew())assertEquals(3,looks.size(),f.name());
        }
    }
}
