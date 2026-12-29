package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.RiverHand;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FlyTurn.*;
import static org.junit.jupiter.api.Assertions.*;

class FlyHandsTest {
    private static LampHands frame(RiverHand who,int style,int pattern,int move,double t){
        var role=who.post().archetype();
        float height=CityDress.height(role,style|(style*2<<10));
        int state=pose(cue(3270,move,SPAN,pattern),3270+t,0);
        return LampHands.at(who,3270+t,0,height,true,0,0,false,state);
    }
    @Test void verifyEveryMakerAndObserverAgainstTheirActualWardrobe(){
        var models=new HashMap<String,Map<String,Vector3f>>();
        int frames=0;
        for(var bank:RiverHand.ALL)if(bank.station()==1 || bank.station()==2 || bank.station()==11){
            var moves=bank.station()==11?new int[]{SAY,OBSERVE}:new int[]{WAIT,LISTEN,SAY,TIE,bank.station()==1?POUR:FEEL};
            for(int style=0;style<4;style++)for(int pattern=1;pattern<=2;pattern++){
                var rig=CityDress.rig(bank.post().archetype(),style);
                var model=models.computeIfAbsent(rig,NaveFaceTest::pivots);
                for(int move:moves)for(double t:new double[]{0,13,28.125,39,52.5,KNOT,61.75,86,109.5}){
                    var h=frame(bank,style,pattern,move,t);
                    assertTrue(FlyHands.live(h));
                    assertTrue(h.joints().get("mouth").equals(new Quaternionf(),.001F));
                    for(int side:new int[]{-1,1}){
                        double missed=NaveFaceTest.wrist(h,side,model).distance(h.hand(side));
                        assertTrue(missed<.013,()->bank.name()+" "+rig+" at "+move+"+"+t+" wrist "+side+" missed by "+missed);
                    }
                    if((move==TIE || move==POUR || move==FEEL) && t==KNOT){
                        var at=FlyHands.eye(h,h.hand(1)).mul(h.size()/16);
                        double drop=move==FEEL && pattern==2?.255*h.size()/16:0;
                        assertTrue(at.distance(0,(float)(HEIGHT-drop),(float)-REACH)<.0001);
                    }
                    frames++;
                }
            }
        }
        assertEquals(3456,frames);
    }
    @Test void handPaintAndEightDifferentKnotsShareOneBalancedStack(){
        var ink=new NaveFaceTest.Count();
        var pen=new FairPaint(new PoseStack().last(),ink,true);
        var origin=pen.pos(2,3,4);
        var samples=new HashSet<Long>();
        for(int k=0;k<4;k++)for(int i:new int[]{1,2,11})for(int style=1;style<=2;style++){
            var person=RiverHand.get(k*32+i+1);
            var h=frame(person,1,style,i==1?POUR:i==2?FEEL:OBSERVE,KNOT);
            ink.vertices=0;ink.point=0;ink.pigment=0;
            NaveHands.perform(pen,h.wearing(FlyHands.face(h,281)),281,2);
            h.draw(pen,2,15728880);
            assertEquals(origin,pen.pos(2,3,4));
            assertTrue(ink.vertices>=240 && ink.vertices<12500,person.name()+" "+ink.vertices);
            if(i==2)assertTrue(samples.add(ink.pigment*19+ink.point));
        }
        assertEquals(8,samples.size());
    }
    @Test void cueRespectsSubticksAndIdleKnotsOutliveTheFirstLesson(){
        long start=(1L<<38)-8;
        for(int pattern=1;pattern<=2;pattern++){
            var call=cue(start,TIE,SPAN,pattern);
            assertEquals(0,motion(pose(call,start-1,pattern)));
            assertEquals(pattern,style(pose(call,start+SPAN,pattern)));
            assertEquals(0,motion(pose(call,start+SPAN,pattern)));
            for(int i=0;i<SPAN*8;i++){
                int frame=pose(call,start+i/8.,0);
                assertEquals(i/8.,age(frame));
                assertEquals(pattern,style(frame));
                assertEquals(TIE,motion(frame));
                assertEquals(i==KNOT*8,dip(frame)==1);
                assertTrue(bring(frame)>=0 && bring(frame)<=1);
            }
        }
    }
}
