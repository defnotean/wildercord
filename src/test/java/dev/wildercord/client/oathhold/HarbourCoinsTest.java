package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CopperSwing;
import dev.wildercord.world.sites.oathhold.Mummer;
import org.junit.jupiter.api.Test;

import static dev.wildercord.client.oathhold.HarbourCoins.*;
import static org.junit.jupiter.api.Assertions.*;

class HarbourCoinsTest {
    @Test void bothSideGalleriesClearTheTallestSingerAndTheirHeadwear(){
        for(int side=-1;side<=1;side++){
            double floor=ClockChoir.height(side)-.51*ClockChoir.size(side);
            for(var m:Mummer.ALL)if(m.choir()){
                float scale=dev.wildercord.world.sites.oathhold.CityDress.height(m.home().archetype(),7<<10);
                assertTrue(floor>1+scale*34/16.+.59,m.title());
            }
        }
    }
    @Test void everyoneHasACutForTheirMark(){
        var roles=new java.util.HashSet<String>();
        for(var m:Mummer.ALL){
            String stem=MasquePose.costume(m);
            assertTrue(roles.add(stem));
            for(String part:new String[]{"models","textures","animations"}){
                String suffix=part.equals("textures")?".png":part.equals("models")?".geo.json":".animation.json";
                assertNotNull(getClass().getResource("/assets/wildercord/"+part+"/entity/folk/"+stem+suffix),stem+suffix);
            }
        }
        assertEquals(36,roles.size());
    }
    @Test void oneTangentPerRimOnTheSoundTick(){
        for(int tie=0;tie<=2;tie++){
            int state=4|tie;
            for(int side:new int[]{-1,1}){
                int touches=0;
                for(int i=-200;i<=800;i++){
                    double time=i/20.,a=angle(state,side,time);
                    double edge=PIN+Math.sin(a)*length(state,side)-radius(side);
                    assertTrue(edge>=STOP-1e-9,"coin inside stop");
                    if(Math.abs(edge-STOP)<1e-9){
                        touches++;
                        double y=.048+Math.cos(a)*length(state,side);
                        assertTrue(y>.048 && y<.31);
                        assertEquals(side<0?1:2,CopperSwing.contact(state,Math.round(time)));
                    }
                }
                assertEquals(1,touches);
            }
        }
    }
    @Test void speakingWithTheCoinsClearOfTheEyes(){
        var carrier=Mummer.of(-1,7);
        double least=1;
        for(float size:new float[]{.912F,1.09F})for(int t=0;t<Mummer.CYCLE;t+=2){
            for(int side:new int[]{-1,1}){
                var p=MasquePose.at(carrier,t,180,size,2,side*39,null,0,0,1);
                var links=p.joints();
                var body=links.get("body");
                var neck=body.transform(new org.joml.Vector3f(0,11.01F,0)).add(0,14.18F+p.lift(),0);
                var eye=new org.joml.Vector3f(1.955F,3.28F,-3.72F)
                    .rotate(new org.joml.Quaternionf(body).mul(links.get("head")))
                    .add(neck).mul(size/16F);
                var point=p.striker();
                var shaft=p.top();
                assertEquals(point.x,shaft.x+(point.y+.238-shaft.y)*p.lead()+ARM,.0001);
                double clearance=point.x-PIN-radius(-1)-length(2,-1)*Math.sin(angle(2,-1,t))-eye.x;
                least=Math.min(least,clearance-Math.abs(eye.z-point.z)*.79);
            }
        }
        assertTrue(least>.029,"inner rim at "+least+" blocks from the spectacles");
    }
    @Test void theLargerCopperRingsLowAndATurnChangesTheForce(){
        assertTrue(pitch(-1)*1.2<pitch(1));
        assertTrue(pitch(-1)>.78 && pitch(1)<1.12);
        for(int tie=0;tie<=2;tie++)for(int side:new int[]{-1,1}){
            float quiet=1,loud=0;
            for(int start=0;start<241;start++){
                int state=4|tie|(start<<3);
                long beat=start+(side<0?0:CopperSwing.gap(state));
                float heard=gain(state,side,beat);
                quiet=Math.min(heard,quiet);loud=Math.max(heard,loud);
            }
            assertTrue(quiet>.83 && loud<.98 && loud-quiet>.028,quiet+" to "+loud);
        }
    }
    @Test void sameClockAffectsOnlyTheRightPole(){
        int pulse=4|1;
        for(var person:Mummer.ALL){
            var a=MasquePose.at(person,0,40,1,0,0,null,0);
            var b=MasquePose.at(person,0,40,1,pulse,0,null,0);
            assertEquals(person==Mummer.of(-1,7),a.top().distance(b.top())>.0001);
            assertTrue(b.striker().isFinite());
        }
        assertTrue(MasquePose.articulated(Mummer.of(-1,8)));
        assertFalse(MasquePose.articulated(Mummer.of(1,8)));
    }
}
