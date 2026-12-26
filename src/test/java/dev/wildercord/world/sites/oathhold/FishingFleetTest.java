package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FishingFleetTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=3;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void landingParty(){
        var plan=FishingFleet.PLAN;
        assertEquals(10,FisherRegister.DOCKS.size());
        assertEquals(20,FisherRegister.ALL.size());
        var names=new java.util.HashSet<String>();
        for(var d:FisherRegister.DOCKS){
            assertTrue(names.add(d.name()));
            for(int z=-1;z<=209-Math.abs(d.z());z++)clear(plan,d.X(5),1,d.Z(z));
            for(int u=1;u<=5;u++)clear(plan,d.X(u),1,d.Z(1));
            for(int v=-5;v<1;v++)clear(plan,d.X(1),1,d.Z(v));
            assertTrue(plan.at(d.x(),d.spar()+1,d.Z(-3)).is(OCHRE_FROGLIGHT));
            for(int u=4;u<=7;u++)assertNull(HarborPiers.PLAN.at(d.X(u),2,d.sign()*209));
        }
        for(var job:FisherRegister.ALL)clear(plan,job.lx(),job.ly()-1,job.lz());
    }

    @Test void wingedAnchor(){
        for(var gate:new CivicPlan[]{SeaGates.NORTH_GATE,SeaGates.SOUTH_GATE}){
            ShipyardTest.together("harbor",gate);
            for(int w=-4;w<=4;w++)for(int z=-6;z<=6;z++){
                assertTrue(gate.at(w,-2,z).is(WATER) && gate.at(w,-1,z).is(WATER));
                for(int h=0;h<9;h++)assertTrue(gate.at(w,h,z).isAir());
            }
            for(int s:new int[]{-1,1}){
                for(int t=0;t<=30;t++){
                    int y=24-Math.clamp(t-23,0,4);
                    clear(gate,0,y,t*s);
                }
                for(int y=25;y<=34;y++)clear(gate,-s*3,y,(y-10)*s);
                clear(gate,7,34,20*s);
                assertTrue(gate.at(10*s,30,0).is(SEA_LANTERN));
                assertFalse(gate.at(0,18,12*s).isAir());
            }
        }
    }
}
